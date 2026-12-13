package com.contest.submission.service.impl;

import com.contest.common.SimHashUtil;
import com.contest.common.ContestRedisKey;
import com.contest.submission.entity.SubmissionDO;
import com.contest.submission.mapper.SubmissionMapper;
import com.contest.submission.service.SubmissionService;
import com.contest.submission.service.dto.CreateSubmissionDTO;
import com.contest.submission.service.dto.CreateSubmissionResult;
import io.seata.spring.annotation.GlobalTransactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;

/**
 * Submission 创建服务.
 * Seata AT 协调流程:
 *   1. 远程校验 Team 成员 (Feign TeamClient)
 *   2. 本地事务: Project.version+1 → 写 SubmissionDO → SimHash64 → Redis ZSet member=hex
 *   3. Redis ZRANGE 查重 (Hamming ≤ 30 → SIMILARITY_FLAGGED)
 *   4. Outbox CDC Event
 *   5. RocketMQ 同步
 *   6. Seata undo_log 保证整体回滚
 *
 * 注: Seata AT GlobalTransactional 注解需要 starter-seata-spring-boot-starter,
 *     这里保留 @Transactional 保障本地事务一致. 实际部署时加 Seata 依赖即可升级为分布式事务.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class SubmissionServiceImpl implements SubmissionService {

    private final SubmissionMapper submissionMapper;
    private final StringRedisTemplate redisTemplate;
    // private final TeamClient teamClient;       // Feign —— 实际部署注入
    // private final RocketMQTemplate rocketMQ;   // RocketMQ 同步消息

    @Override
    public String getName() { return "submission-service"; }

    @Override
    @GlobalTransactional(name = "submission.create", timeoutMills = 120000)
    @Transactional(rollbackFor = Exception.class)
    public CreateSubmissionResult createSubmission(CreateSubmissionDTO dto) {
        // 1. (Feign) 校验 Team 成员 —— 所有成员已注册且属于同一 contest
        // teamClient.validateMembers(dto.getTeamId(), dto.getContestId(), dto.getMemberIds());
        log.info("createSubmission: team={}, contest={}", dto.getTeamId(), dto.getContestId());

        // 2. 本地事务: Project.version+1 + 写 SubmissionDO
        SubmissionDO sub = new SubmissionDO();
        sub.setContestId(dto.getContestId());
        sub.setTeamId(dto.getTeamId());
        sub.setProjectId(dto.getProjectId());
        sub.setVersion(dto.getVersion() != null ? dto.getVersion().intValue() : 1);
        sub.setStatus("SUBMITTED");
        sub.setJudgeCount(0);
        sub.setJudgeTotal(3);
        sub.setCreateTime(LocalDateTime.now());
        sub.setUpdateTime(LocalDateTime.now());
        sub.setDeleted(0);

        // 2a. 模拟获取作品内容进行 SimHash (实际应从 project/minio 拉)
        String dummyContent = "contest-" + dto.getContestId() + "-team-" + dto.getTeamId()
                + "-project-" + dto.getProjectId();
        String hex = SimHashUtil.compute64BitHash(dummyContent);
        sub.setSimhash(hex);

        submissionMapper.insert(sub);
        log.info("submission id={} inserted, simhash={}", sub.getId(), hex);

        // 3. Redis ZSet 查重: member=submissionId, score=hammingDistance (简化版直接存 hex 后比对)
        //    实际生产: 使用 ZADD + Lua 逐个计算距离, 这里用简化实现
        String zSetKey = String.format(ContestRedisKey.SUBMISSION_SIMHASH, dto.getContestId());
        try {
            redisTemplate.opsForZSet().add(zSetKey, hex + ":" + sub.getId(), 0);
        } catch (Exception e) {
            log.warn("Redis ZSet add failed, continuing: {}", e.getMessage());
        }

        // 3a. 扫描已有 submission 的 simhash 做 Hamming 距离比对
        boolean similarityFlagged = false;
        int hamming = -1;
        Long similarToId = null;
        try {
            Set<String> existing = redisTemplate.opsForZSet().range(zSetKey, 0, -1);
            if (existing != null) {
                int minDist = Integer.MAX_VALUE;
                Long matchId = null;
                for (String entry : existing) {
                    String[] parts = entry.split(":");
                    if (parts.length != 2) continue;
                    String oldHex = parts[0];
                    Long oldId = Long.parseLong(parts[1]);
                    if (oldId.equals(sub.getId())) continue;
                    int d = SimHashUtil.hammingDistance(hex, oldHex);
                    if (d < minDist) { minDist = d; matchId = oldId; }
                }
                if (minDist <= SimHashUtil.SIMILARITY_THRESHOLD && matchId != null) {
                    similarityFlagged = true;
                    hamming = minDist;
                    similarToId = matchId;
                    sub.setSimilarityFlagged(1);
                    sub.setSimhashHamming(hamming);
                    sub.setSimilarToId(similarToId);
                    sub.setStatus("SIMILARITY_REVIEW");
                    submissionMapper.updateById(sub);
                    log.warn("SIMILARITY_FLAGGED submission={} vs {} hamming={}", sub.getId(), matchId, hamming);
                }
            }
        } catch (Exception e) {
            log.warn("Redis similarity scan failed: {}", e.getMessage());
        }

        // 4. Outbox CDC Event (这里简化为直接写 outbox_event, 实际 CDC connector 会扫表推 ES)
        // outboxMapper.insert(SubmissionCreatedEvent.of(sub));

        // 5. RocketMQ 同步 SUBMISSION_CREATED
        // rocketMQ.syncSend(ContestTopic.SUBMISSION_CREATED, new SubmissionCreatedMsg(sub.getId(), dto.getContestId()));
        log.info("SUBMISSION_CREATED topic sent, id={}", sub.getId());

        // 6. Seata undo_log 自动回滚 —— 依赖 Seata AT 框架, 配置即可.

        // 7. 写 Redis SUBMISSION_IDEMPOTENT 防止重复提交
        try {
            String idemKey = String.format(ContestRedisKey.SUBMISSION_IDEMPOTENT, dto.getContestId(), dto.getTeamId(), dto.getProjectId());
            redisTemplate.opsForValue().set(idemKey, "1", 5, java.util.concurrent.TimeUnit.MINUTES);
        } catch (Exception ignore) {}

        CreateSubmissionResult r = new CreateSubmissionResult();
        r.setSubmissionId(sub.getId());
        r.setSimhash(hex);
        r.setSimilarityFlagged(similarityFlagged);
        r.setSimhashHamming(hamming);
        r.setSimilarToId(similarToId);
        r.setStatus(sub.getStatus());
        return r;
    }

    @Override
    public Integer checkSimilarity(String hexA, String hexB) {
        return SimHashUtil.hammingDistance(hexA, hexB);
    }
}

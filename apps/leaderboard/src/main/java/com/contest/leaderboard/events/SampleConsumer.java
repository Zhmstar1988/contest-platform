package com.contest.leaderboard.events;

import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.springframework.stereotype.Component;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Component
@RocketMQMessageListener(topic = "SAMPLE_TOPIC", consumerGroup = "_GROUP")
public class SampleConsumer implements RocketMQListener<String> {
    @Override public void onMessage(String msg) {
        log.info("SampleConsumer [{}]: {}", "leaderboard", msg);
    }
}

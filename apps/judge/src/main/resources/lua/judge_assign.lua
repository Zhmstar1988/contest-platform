-- Balanced judge picker
-- KEYS[1] = JUDGE_LOADS:{contestId}
-- KEYS[2] = JUDGE_USED_THIS_TEAM:{contestId}:{teamId}    (可选, 约束 a: 跳过同队已分配 judge)
-- ARGV[1] = maxLoad = ceil(totalSubmissions / totalJudges)
-- ARGV[2..N] = judgeId candidates

local maxLoad = tonumber(ARGV[1])
local judgeIds = {}
for i = 2, #ARGV do
    judgeIds[#judgeIds + 1] = ARGV[i]
end

local minLoad = 999999
local picked = nil

for i = 1, #judgeIds do
    local jid = judgeIds[i]
    -- 跳过已分配到同 team (约束 a)
    if #KEYS >= 2 and redis.call('SISMEMBER', KEYS[2], jid) == 1 then
        goto continue
    end
    local load = tonumber(redis.call('ZSCORE', KEYS[1], jid) or '0')
    -- 负载已满 (约束 b)
    if load >= maxLoad then
        goto continue
    end
    if load < minLoad then
        minLoad = load
        picked = jid
    end
    ::continue::
end

if picked ~= nil then
    redis.call('ZINCRBY', KEYS[1], 1, picked)
    if #KEYS >= 2 then
        redis.call('SADD', KEYS[2], picked)
    end
end
return picked

-- Score submit idempotent: SETNX judge already scored this submission+duration
-- KEYS[1] = SCORE_SUBMITTED:{judgeId}:{submissionId}:{dimensionId}
local exists = redis.call('SETNX', KEYS[1], '1')
if exists == 0 then
    return -1
end
redis.call('EXPIRE', KEYS[1], 86400)
return 1

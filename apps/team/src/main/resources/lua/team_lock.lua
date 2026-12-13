-- Team invite 10s duplicate lock
-- KEYS[1] = TEAM_INVITE_LOCK:{contestId}:{inviteeUserId}
local exists = redis.call('SETNX', KEYS[1], 'locked')
if exists == 0 then
    return -1
end
redis.call('EXPIRE', KEYS[1], 10)
return 1

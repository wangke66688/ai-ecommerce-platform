-- 1.定义优惠券的id
local couponId=ARGV[1]
-- 2.定义用户的id
local userId=ARGV[2]
-- 3.定义库存的key
local stockKey='seckill:stock:'..couponId
-- 4.定义优惠券下单用户的key
local orderKey='seckill:order:'..couponId
local userOrderKey='UserCoupon:'..userId
-- 5.判断库存是否有余
if(tonumber(redis.call('get',stockKey))<=0) then
    --6.库存没有了,返回1
    return 1
    end
-- 7.库存还有的话判断用户是否重复下单,查找set中是否有用户id
if(redis.call('SISMEMBER',orderKey,userId)==1) then
    -- 8.查找到用户id,说明重复下单
    return 2
    end
-- 10.库存充足且用户没有重复下单,则执行库存扣减
redis.call('INCRBY',stockKey,-1)
-- 11.保存用户id到下单的set中
redis.call('SADD',orderKey,userId)
-- 11.保存优惠券id到用户id对应的key中
redis.call('SADD',userOrderKey,couponId)
return 0

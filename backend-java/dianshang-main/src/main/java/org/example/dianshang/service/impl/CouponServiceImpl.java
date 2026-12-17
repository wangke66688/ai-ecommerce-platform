package org.example.dianshang.service.impl;

import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import lombok.extern.slf4j.Slf4j;
import org.example.dianshang.common.Result;
import org.example.dianshang.entity.Coupon;
import org.example.dianshang.entity.UserCoupon;
import org.example.dianshang.mapper.CouponMapper;
import org.example.dianshang.rocketmq.Producer;
import org.example.dianshang.service.CouponService;
import org.example.dianshang.utils.UserHolder;
import org.example.dianshang.vo.CouponVo;
import org.example.dianshang.vo.MyCouponVo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.ClassPathResource;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.script.DefaultRedisScript;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

import static org.example.dianshang.utils.Constants.*;
@Slf4j
@Service
//使用myBatisPlus步骤3，impl实现类继承ServiceImpl<Mapper,entity>类
public class CouponServiceImpl  extends ServiceImpl<CouponMapper,Coupon> implements CouponService {
    @Autowired
    private StringRedisTemplate stringRedisTemplate;
    @Autowired
    private Producer producer;
    @Autowired
    private UserCouponServiceImpl userCouponService;
    //从scKill.lua文件中获取脚本信息封装到SECKILL_SCRIPT中
    private static final DefaultRedisScript<Long> SECKILL_SCRIPT;

    static {
        SECKILL_SCRIPT = new DefaultRedisScript<>();
        SECKILL_SCRIPT.setLocation(new ClassPathResource("Coupon.lua"));
        SECKILL_SCRIPT.setResultType(Long.class);
    }

    @Override
    //用户点击优惠券后,从redis中查询优惠券信息返回前端展示的接口
    public Result selectCoupon() {
        //从redis中取出所有的优惠券信息
        String couponIds = stringRedisTemplate.opsForValue().get(SECKILL_COUPON_IDS);
        if (couponIds == null || couponIds.isEmpty()) {
            return Result.success(new ArrayList<>());// 返回空列表
        }
        //将string类型的字符串转为long类型,用list存储
        List<Long> Idlist = JSON.parseArray(couponIds, Long.class);
        //判断list是否为空
        if (Idlist == null || Idlist.isEmpty()) {
            return Result.success(new ArrayList<>());// 返回空列表
        }
        //定义存储所有优惠券信息的list
        List<CouponVo> couponVoList = new ArrayList<>();
        //遍历list中存储的所有优惠券的id
        for (Long id : Idlist) {
            //根据优惠券id拼接成的key,去redis中查找对应的优惠券信息
            //使用map接收hash结构中的数据
            Map<Object, Object> couponData = stringRedisTemplate.opsForHash().entries(SECKILL_COUPON + id);
            //根据优惠券id拼接成的key,去redis中查找对应的优惠券库存信息
            String result = stringRedisTemplate.opsForValue().get(SECKILL_STOCK + id);
            //如果查询到的库存信息为空,那么将库存信息设为0,如果不为空,将string类型的库存信息转为Integer类型的
            Integer stock = (result == null) ? 0 : Integer.parseInt(result);
            //创建返回给前端的couponVo对象
            CouponVo couponVo = new CouponVo();
            couponVo.setId(id)
                    .setStock(stock)
                    .setName((String) couponData.get("name"))
                    //将map中取出的数据转为String类型的,再转为BigDecimal类型的
                    .setDiscount(new BigDecimal((String) couponData.get("discount")))
                    .setThreshold(new BigDecimal((String) couponData.get("threshold")))
                    //将map中取出的数据转为String类型的,再转为LocalDateTime类型的
                    .setEndTime(LocalDateTime.parse((String) couponData.get("endTime")))
                    .setStartTime(LocalDateTime.parse((String) couponData.get("startTime")));
            //存入集合中,返回给前端
            couponVoList.add(couponVo);
        }
        return Result.success(couponVoList);
    }

    @Override
//用户抢购优惠券,前端只需要传优惠券id即可
    public Result buyCoupon(Long couponId) {
        // 参数校验
        if (couponId == null) {
            return Result.fail("优惠券id不能为空");
        }
        //从threadLocal中获取用户的id
        Long userId = UserHolder.get().getId();

        //执行lua脚本
        try {
            Long result = stringRedisTemplate.execute(
                    SECKILL_SCRIPT,         // ① Lua 脚本
                    Collections.emptyList(),// ② KEYS 列表（空）
                    couponId.toString(),    // ARGV[1]
                    userId.toString()       // ARGV[2]
            );

            // lua 返回 null，说明脚本执行异常
            if (result == null) {
                log.error("Lua脚本执行返回null,couponId:{},userId:{}", couponId, userId);
                return Result.fail("系统繁忙，请重试");
            }

            int r = result.intValue();
            if (r == 1) {
                // result=1 说明库存没有了
                return Result.fail("抱歉,优惠券被抢光了");
            } else if (r == 2) {
                // result=2 说明重复抢购
                return Result.fail("请勿重复抢购");
            } else {
                // lua 脚本执行成功，使用生产者发送消息
                boolean isSend = producer.sendMessage(couponId, userId);
                if (isSend) {
                    // 消息发送成功，返回抢购成功
                    return Result.success("抢购成功");
                } else {
                    // 消息发送失败
                    log.error("发送MQ消息失败 couponId:{},userId:{}", couponId, userId);
                    return Result.fail("系统繁忙，请重试");
                }
            }
        } catch (Exception e) {
            log.error("抢券异常 couponId:{},userId:{}", couponId, userId, e);
            return Result.fail("系统繁忙，请重试");
        }
    }

    @Override
//用户查看自己的优惠券
    public Result checkCoupon() {
        // 1. 从threadLocal中获取用户id
        Long userId = UserHolder.get().getId();
        // 2. 根据userId去redis中查询
        Set<String> couponIdsStr = stringRedisTemplate.opsForSet().members(USER_COUPON_IDS + userId);
        if (couponIdsStr == null || couponIdsStr.isEmpty()) {
            return Result.success(new ArrayList<>());
        }

        // 3. 将 String 类型的 ID 转为 Long 类型的 List
        List<Long> couponIds = couponIdsStr.stream()
                .map(Long::valueOf)
                .collect(Collectors.toList());

        // 4. 一次性查出该用户所有的 user_coupon 记录 (IN 查询)
        List<UserCoupon> userCouponList = userCouponService.query()
                .eq("user_id", userId)
                .in("coupon_id", couponIds)
                .list();

        if (userCouponList.isEmpty()) {
            return Result.success(new ArrayList<>());
        }

        // 5. 一次性查出这些 ID 对应的 coupon 模板信息 (IN 查询)
        List<Coupon> couponList = query().in("id", couponIds).list();

        // 6. 把 couponList 转成 Map，方便后面通过 ID 快速匹配
        Map<Long, Coupon> couponMap = couponList.stream()
                .collect(Collectors.toMap(Coupon::getId, coupon -> coupon));

        // 7. 组装 MyCouponVo
        List<MyCouponVo> myCouponVoList = new ArrayList<>(userCouponList.size());
        LocalDateTime now = LocalDateTime.now();

        for (UserCoupon userCoupon : userCouponList) {
            Coupon coupon = couponMap.get(userCoupon.getCouponId());

            // 防止脏数据导致空指针
            if (coupon == null) {
                continue;
            }

            MyCouponVo myCouponVo = new MyCouponVo();
            myCouponVo.setCouponId(coupon.getId())
                    .setStatus(userCoupon.getStatus())
                    .setName(coupon.getName())
                    .setDiscount(coupon.getDiscount())
                    .setThreshold(coupon.getThreshold()) // 记得把门槛也带上
                    .setExpireTime(userCoupon.getExpireTime());

            //如果数据库是未使用(0)，但时间已过期，改为已过期(2)
            if (userCoupon.getStatus() == 0 && now.isAfter(userCoupon.getExpireTime())) {
                myCouponVo.setStatus(2);
            }

            myCouponVoList.add(myCouponVo);
        }

        return Result.success(myCouponVoList);
    }
}
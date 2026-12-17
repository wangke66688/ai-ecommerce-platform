package org.example.dianshang.rocketmq;

import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.example.dianshang.entity.Coupon;
import org.example.dianshang.entity.UserCoupon;
import org.example.dianshang.service.impl.CouponServiceImpl;
import org.example.dianshang.service.impl.UserCouponServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
@Slf4j
@Component
@RocketMQMessageListener(
        topic = "coupon-topic",                    // 主题
        consumerGroup = "coupon-consumer-group",   // 消费者组
        selectorExpression = "stock-deduct"        // tag（对应发送时的 :stock-deduct）
)
public class Consumer implements RocketMQListener<String> {
    @Autowired
    private CouponServiceImpl couponService;
    @Autowired
    private UserCouponServiceImpl userCouponService;
    @Override
    //从broker拉取消息
    @Transactional(rollbackFor = Exception.class)
    public void onMessage(String message) {
        //解析消息
        JSONObject msg = JSON.parseObject(message);
        Long couponId=msg.getLong("couponId");
        Long userId=msg.getLong("userId");
        if (couponId==null||userId==null){
            //消息有问题直接抛出异常让RocketMQListener自动执行消息重试
            throw new RuntimeException("消息字段缺失: " + message);
        }
        //处理消息之前先做冥等,先查 user_coupon,看看有几条记录,大于0说明已经插入了一条记录了,这次是重复消费
        //在user_coupon中给userId和couponId建立了唯一索引,所以只可能有1条或者0条信息
        Long count = userCouponService.query()
                .eq("user_id", userId)
                .eq("coupon_id", couponId)
                .count();
        if (count > 0) {
            log.info("重复消息，已处理过，跳过: userId={}, couponId={}", userId, couponId);
            return;   // 直接返回，不重试
        }
        //没问题后处理消息
        //先通过couponId查询优惠券对象
        Coupon coupon = couponService.getById(couponId);
        if (coupon==null){
            //优惠券不存在,抛出异常让消息重试
            throw new RuntimeException("优惠券不存在");
        }
        //优惠券存在,那么扣减库存
        boolean isSuccess= couponService.update().eq("id", couponId)
                .setSql("stock = stock-1")
                .ge("stock", 1)//库存大于0才扣减
                .update();
        //判断库存是否扣减成功
        if (!isSuccess){
            //不成功,直接抛出异常,让事务回滚
            throw new RuntimeException("扣减库存失败");
        }
        //库存修改成功,那么往user_coupon中插入userId和couponId
        //创建UserCoupon对象
        UserCoupon userCoupon=new UserCoupon();
        userCoupon.setUserId(userId)
                .setCouponId(couponId)
                .setReceiveTime(LocalDateTime.now())
                .setStatus(0)
                .setExpireTime((LocalDateTime.now().plusDays(coupon.getValidDays())));
        //保存到数据库
        boolean isSave = userCouponService.save(userCoupon);
        if (!isSave){
            //没保存成功,抛出异常让事务回滚
            throw new RuntimeException("数据库修改失败");
        }
    }
}

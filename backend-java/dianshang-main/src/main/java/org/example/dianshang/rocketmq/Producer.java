package org.example.dianshang.rocketmq;

import com.alibaba.fastjson2.JSON;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.client.producer.SendResult;
import org.apache.rocketmq.client.producer.SendStatus;
import org.apache.rocketmq.spring.core.RocketMQTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.Message;
import org.springframework.messaging.support.MessageBuilder;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

@Slf4j
@Component
public class Producer {
    @Autowired
    private RocketMQTemplate rocketMQTemplate;
    //lua脚本执行成功,发送消息更新数据库中的数据
    public boolean sendMessage(Long couponId,Long userId){
        if (couponId == null || userId == null) {
            log.warn("发送库存消息参数为空，couponId:{}, userId:{}", couponId, userId);
            return false;
        }
        //根据couponId和userId生成消息体
        Map<String,Long> map=new HashMap<>();
        map.put("couponId",couponId);
        map.put("userId",userId);
        String body = JSON.toJSONString(map);
        //构建消息
        Message<String> message= MessageBuilder.withPayload(body)
                .setHeader("couponId",couponId)
                .setHeader("userId",userId)
                .build();
        //拼接topic和tag
        String destination="coupon-topic:stock-deduct";
        //同步发送消息
        SendResult isSend = rocketMQTemplate.syncSend(destination, message);
        //判断消息是否发送成功
        if (isSend.getSendStatus() == SendStatus.SEND_OK){
            //发送成功返回true
            return true;
        }else {
            //发送失败返回false
            return false;
        }
    }
}

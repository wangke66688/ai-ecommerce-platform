package org.example.dianshang.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

import java.time.LocalDateTime;
//用户和优惠券的中间表
//记录了哪些用户抢到了哪些优惠券
@Data
@NoArgsConstructor
@AllArgsConstructor
@TableName("user_coupon")
@Accessors(chain = true)
public class UserCoupon {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long userId;
    private Long couponId;
    private Integer status;
    //领取时间
    private LocalDateTime receiveTime;
    //券的过期时间=领取时间加上有效时间
    private LocalDateTime expireTime;
    //使用时间,使用时再更新
    private LocalDateTime useTime;
}

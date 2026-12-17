package org.example.dianshang.vo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Accessors(chain = true)
//用户查看自己抢到的优惠券
public class MyCouponVo {

        private Long id;         // user_coupon 表的主键 id
        private Long couponId;   // 关联的 coupon 表 id
        private String name;
        private BigDecimal threshold;
        private BigDecimal discount;
        private Integer status;   // 0未用 1已用 2过期
        private LocalDateTime expireTime;//过期时间,

}

package org.example.dianshang.vo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

import java.math.BigDecimal;
import java.time.LocalDateTime;

//对应redis中存储的优惠券基本信息的类
@Data
@AllArgsConstructor
@NoArgsConstructor
@Accessors(chain = true)//开启创建对象的链式写法
public class CouponVo {
    private Long id;
    private String name;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private BigDecimal threshold;
    private BigDecimal discount;
    private Integer stock;
}

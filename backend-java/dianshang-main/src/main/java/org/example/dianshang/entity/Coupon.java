package org.example.dianshang.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

import java.math.BigDecimal;
import java.time.LocalDateTime;
//优惠券的实体类
@Data
@NoArgsConstructor
@AllArgsConstructor
@TableName("coupon")
@Accessors(chain = true)
public class Coupon {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String name;
    private Integer type;
    //满多少
    private BigDecimal threshold;
    //减多少
    private BigDecimal discount;
    //总共多少张
    private Integer total;
    //库存还有多少
    private Integer stock;
    //秒杀开始时间
    private LocalDateTime startTime;
    //秒杀结束时间
    private LocalDateTime endTime;
    //券的总共有效时间
    private Integer validDays;
    private Integer status;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}

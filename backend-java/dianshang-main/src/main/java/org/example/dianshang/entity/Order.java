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

//订单表的实体类
@Data
@NoArgsConstructor
@AllArgsConstructor
@TableName("orders")//数据库表名是 orders（复数），order 是 MySQL 保留字
@Accessors(chain = true)
public class Order {
    // 订单 id（主键自增）
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    // 下单用户 id
    private Long userId;

    // 订单总金额
    private BigDecimal totalAmount;

    // 订单状态：1进行中,2已完成
    private Integer status;

    // 收货人信息
    private String receiverName;
    private String receiverPhone;
    private String receiverAddress;

    // 时间
    private LocalDateTime createTime;
    private LocalDateTime payTime;
    private LocalDateTime updateTime;
}

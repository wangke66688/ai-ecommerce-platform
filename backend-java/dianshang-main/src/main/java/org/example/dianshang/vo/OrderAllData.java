package org.example.dianshang.vo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;


import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

//这是用于返回用户订单的信息类,包含订单的个人信息以及购买商品的信息
@Data
@AllArgsConstructor
@NoArgsConstructor
@Accessors(chain = true)//开启创建对象的链式写法
public class OrderAllData {
    //订单ID
    private Long orderId;
    //订单总金额
    private BigDecimal totalAmount;
    //订单创建和支付时间
    private LocalDateTime createTime;
    private LocalDateTime payTime;
    // 收件人信息
    private String receiverName;
    private String receiverPhone;
    private String receiverAddress;
    //购买的商品集合
    private List<OrderItemLight> items;
}

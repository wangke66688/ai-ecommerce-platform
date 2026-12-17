package org.example.dianshang.vo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
@Data
@NoArgsConstructor
@AllArgsConstructor
@Accessors(chain = true)//开启创建对象的链式写法
//用户点击订单后,会返回商品的详情加收件人的信息
public class OrderDetailVO {
    // 订单信息
    private Long id;
    private BigDecimal totalAmount;
    private Integer status;
    //用文字描述订单的状态,进行中,已完成等
    private String statusText;
    private LocalDateTime createTime;
    private LocalDateTime payTime;

    // 收件人信息
    private String receiverName;
    private String receiverPhone;
    private String receiverAddress;

    // 商品列表
    private List<OrderItemVO> items;
}

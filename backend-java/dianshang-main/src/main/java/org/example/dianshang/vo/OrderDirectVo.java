package org.example.dianshang.vo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Accessors(chain = true)//开启创建对象的链式写法
//用户点击直接购买,填入订单信息后,接收前端传入信息的类
public class OrderDirectVo {
    // ===== 商品信息 =====
    private Long productId;      // 商品 id
    private Long skuId;          // 规格 id
    private Integer quantity;    // 购买数量

    // ===== 收件人信息 =====
    private String receiverName;      // 收货人
    private String receiverPhone;     // 电话
    private String receiverAddress;   // 地址
}

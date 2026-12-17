package org.example.dianshang.vo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

import java.math.BigDecimal;
@Data
@AllArgsConstructor
@NoArgsConstructor
@Accessors(chain = true)//开启创建对象的链式写法
//查询订单时,返回给前端展示的商品信息
public class OrderItemVO {
    private Long productId;
    private Long skuId;
    private String productName;
    private String specName;
    private String mainImg;
    private BigDecimal price;
    private Integer quantity;
}

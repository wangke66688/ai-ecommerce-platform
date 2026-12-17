package org.example.dianshang.vo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

import java.math.BigDecimal;

//用户返回用户购买商品的简易信息
@Data
@AllArgsConstructor
@NoArgsConstructor
@Accessors(chain = true)//开启创建对象的链式写法
public class OrderItemLight {
    //购买的商品名
    private String productName;
    //商品规格
    private String specName;
    //商品单价
    private BigDecimal price;
    //商品数量
    private Integer quantity;
}

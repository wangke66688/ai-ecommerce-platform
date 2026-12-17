package org.example.dianshang.vo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Accessors(chain = true)//开启创建对象的链式写法
//返回给前端的购物车信息类
public class CartVo {
    //cart表的内容
    //购物车id
    private Long id;
    private Long productId;
    private Long skuId;
    private Integer quantity;
    private Integer selected;
    //product表的内容
    private String productName;
    private String mainImg;
    //sku表的内容
    //商品型号名
    private String specName;
    private BigDecimal price;
    private Integer stock;
}

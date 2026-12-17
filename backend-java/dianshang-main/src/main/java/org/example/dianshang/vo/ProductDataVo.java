package org.example.dianshang.vo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;
import org.example.dianshang.entity.ProductSku;

import java.math.BigDecimal;
import java.util.List;

//商品展示的详细信息
@Data
@AllArgsConstructor
@NoArgsConstructor
@Accessors(chain = true)//开启创建对象的链式写法
public class ProductDataVo {
    private Long id;
    private Long categoryId;
    private String name;
    private String title;
    //商品详情的文本
    private String detail;
    private String mainImg;
    private Integer sales;
    //商品的最小价格,从productSku表中获取
    private BigDecimal price;
    //多张轮播图
    //从productImg表中获取
    private List<String> images;
    //该商品的所有规格数据用于下单,也就是sku表
    private List<ProductSku> skuList;
}

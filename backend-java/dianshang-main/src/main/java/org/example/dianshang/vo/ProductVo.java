package org.example.dianshang.vo;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.AllArgsConstructor;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

//商品展示的粗略信息
@Data
@AllArgsConstructor
@NoArgsConstructor
@Accessors(chain = true)//开启创建对象的链式写法
public class ProductVo {
    //商品id
    private Long id;
    //商品对应的分类的id
    private Long categoryId;
    //商品名
    private String name;
    //商品简短的副标题
    private String title;
    // 注意：商品滚动列表页，一般不返回大段detail详情文本！列表只做简单展示，detail放到【商品详情接口】返回
    //商品的缩略图（列表页主图）
    private String mainImg;
    //商品的总销量
    private Integer sales;
    //商品的最小价格,从productSku表中获取
    private BigDecimal price;
}


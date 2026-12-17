package org.example.dianshang.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
//一个商品的不同规格和价格表
@Data
@TableName("product_sku")
public class ProductSku {
    //默认使用数据库的主键id自增,不用雪花算法
    @TableId(type = IdType.AUTO)
    private Long id;
    //所属商品的id
    private Long productId;
    //商品的规格（黑 / 白、128G/256G）
    private String specName;
    //该规格的商品价格
    private BigDecimal price;
    //该规格的商品库存
    private Integer stock;
    //该规格的商品的图片
    private String img;
    //该规格的商品销量
    private Integer sales;
    //该规格商品的状态
    private Integer status;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}


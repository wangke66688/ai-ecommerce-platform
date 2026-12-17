package org.example.dianshang.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;
//这个是单个商品的轮播图,存放了该商品的各种图片信息
@Data
@TableName("product_img")
public class ProductImg {
    //默认使用数据库的主键id自增,不用雪花算法
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long productId;
    private String url;
    private Integer sort;
    private LocalDateTime createTime;
}

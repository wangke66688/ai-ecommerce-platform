package org.example.dianshang.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;
//这是商品信息类
@Data
@TableName("product")
public class Product {
    //商品id
    //默认使用数据库的主键id自增,不用雪花算法
    @TableId(type = IdType.AUTO)
    private Long id;
    //商品对应的分类的id
    private Long categoryId;
    //商品名
    private String name;
    //商品简短的副标题
    private String title;
    //商品详情的文本
    private String detail;
    //商品的缩略图
    private String mainImg;
    //商品的总销量
    private Integer sales;
    //该商品的状态,上架或者下架
    private Integer status;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}


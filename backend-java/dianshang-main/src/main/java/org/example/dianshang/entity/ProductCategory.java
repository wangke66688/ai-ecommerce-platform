package org.example.dianshang.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

//这是商品分类有关的类
@Data
@TableName("product_category")
public class ProductCategory {
    //商品分类的id
    //默认使用数据库的主键id自增,不用雪花算法
    @TableId(type = IdType.AUTO)
    private Long id;
    //分类的名称
    private String name;
    //分类的排序
    private Integer sort;

    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}


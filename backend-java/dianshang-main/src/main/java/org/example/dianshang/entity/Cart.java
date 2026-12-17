package org.example.dianshang.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

import java.time.LocalDateTime;

//这是购物车类
@Data
@AllArgsConstructor
@NoArgsConstructor
@TableName("cart")
@Accessors(chain = true)//开启创建对象的链式写法
public class Cart {
    //默认使用数据库的主键id自增,不用雪花算法
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long userId;
    private Long productId;
    //商品的规格id
    private Long skuId;
    //商品的数量
    private Integer quantity;
    //用户是否勾选该商品付款,数据库默认值为1
    private Integer selected;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}

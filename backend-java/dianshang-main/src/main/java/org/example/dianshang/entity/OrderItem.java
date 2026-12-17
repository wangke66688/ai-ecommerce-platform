package org.example.dianshang.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

import java.math.BigDecimal;

//订单明细表的实体类
@Data
@NoArgsConstructor
@AllArgsConstructor
@TableName("order_items")
@Accessors(chain = true)
public class OrderItem {
    // 主键 id
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    // 所属订单 id
    private Long orderId;

    // 商品 id
    private Long productId;

    // 规格 id
    private Long skuId;

    // ===== 下单时的"快照"（防止商品改价/改名/下架）=====
    private String productName;    // 商品名
    private String specName;       // 规格名
    private String mainImg;        // 商品图
    private BigDecimal price;      // 单价（下单时的价格）

    // 数量
    private Integer quantity;
}

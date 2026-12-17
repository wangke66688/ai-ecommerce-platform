package org.example.dianshang.vo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
@AllArgsConstructor
@NoArgsConstructor
@Data
//滚动查询商品信息后,返回给前端的信息
public class ScrollVo {
    //返回分页查询返回的商品数据
    private List<ProductVo> records;
    // 返回给前端的此次查询的商品的最小score值
    private Long minScore;
    //返回给前端的此次查询的商品的偏移量,避免重复查询
    private Integer offset;

}

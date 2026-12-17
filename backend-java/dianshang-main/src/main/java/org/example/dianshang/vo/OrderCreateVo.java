package org.example.dianshang.vo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
@Data
@AllArgsConstructor
@NoArgsConstructor
//用于接收用户确认订单信息后传来的数据
public class OrderCreateVo {
    // 要结算的购物车项 id 列表
    private List<Long> cartIds;

    // 收货人姓名
    private String receiverName;

    // 收货人手机号
    private String receiverPhone;

    // 收货地址
    private String receiverAddress;
}

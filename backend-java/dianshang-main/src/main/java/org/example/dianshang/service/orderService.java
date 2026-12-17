package org.example.dianshang.service;


import com.baomidou.mybatisplus.extension.service.IService;
import org.example.dianshang.common.Result;
import org.example.dianshang.entity.Order;
import org.example.dianshang.vo.OrderCreateVo;
import org.example.dianshang.vo.OrderDirectVo;

//使用myBatisPlus步骤1,service继承IService<T>类
public interface orderService extends IService<Order> {
    //用户确认订单信息后传来的请求体,包含订单的id和用户填的收件人信息
    Result createOrder(OrderCreateVo orderCreateVo);
    //用户点击订单后,会返回订单详情和收货人信息给前端
    Result selectOrder();
    //用户点击立即购买,填入订单信息后,点击提交订单后,将订单信息传给后端来创建订单
    Result createDirect(OrderDirectVo orderDirectVo);
    //给AI使用的查询用户订单的接口
    Result selectOrderByAI(Long userId);
    //给AI使用的删除用户订单的接口
    Result deleteOrder(String orderId);
}

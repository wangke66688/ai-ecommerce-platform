package org.example.dianshang.controller;

import lombok.extern.slf4j.Slf4j;
import org.example.dianshang.common.Result;
import org.example.dianshang.service.impl.orderServiceImpl;
import org.example.dianshang.vo.OrderCreateVo;
import org.example.dianshang.vo.OrderDirectVo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController //@RestController = @Controller + @ResponseBody,
// @Controller将这个类交给IOC容器
// @ResponseBody将方法返回值转为json格式
@RequestMapping("/api/order")//定义父路径,代表这个类全部接口的公共前缀。
public class OrderController {
    @Autowired
    private orderServiceImpl orderService;
    @PostMapping("/create")
    //用户确认订单信息后传来的请求体,包含购物车的id和用户填的收件人信息
    public Result createOrder(@RequestBody OrderCreateVo orderCreateVo){
        return orderService.createOrder(orderCreateVo);
    }
    //用户点击订单详情后,会返回订单详情和收货人信息给前端
    @GetMapping("/select")
    public Result selectOrder(){
        return orderService.selectOrder();
    }
    //用户点击立即购买,填入订单信息后,点击提交订单后,将订单信息传给后端来创建订单-
    @PostMapping("/createDirect")
    public Result createDirect(@RequestBody OrderDirectVo orderDirectVo){
        return orderService.createDirect(orderDirectVo);
    }


}

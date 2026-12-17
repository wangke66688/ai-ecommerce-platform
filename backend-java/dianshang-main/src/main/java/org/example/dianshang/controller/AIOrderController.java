package org.example.dianshang.controller;

import lombok.extern.slf4j.Slf4j;
import org.example.dianshang.common.Result;
import org.example.dianshang.service.orderService;
import org.example.dianshang.utils.UserHolder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

//用于AI调用查用户订单,删除用户订单的Controller
@Slf4j
@RestController //@RestController = @Controller + @ResponseBody,
// @Controller将这个类交给IOC容器
// @ResponseBody将方法返回值转为json格式
@RequestMapping("/ai/order")//定义父路径,代表这个类全部接口的公共前缀。
public class AIOrderController {
    @Autowired
    private orderService orderService;
    //查询用户订单的方法
    @GetMapping("/selectOrder")
    public Result selectOrderByAI() {
        //从threadLocal中获取用户id
        Long userId = UserHolder.get().getId();
        //调用方法查询用户订单
        return orderService.selectOrderByAI(userId);
    }
    @DeleteMapping("/deleteOrder")
    public Result deleteOrder(@RequestParam("orderId") String orderId){
        return orderService.deleteOrder(orderId);
    }
}

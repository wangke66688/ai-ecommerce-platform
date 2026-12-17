package org.example.dianshang.controller;

import lombok.Generated;
import lombok.extern.slf4j.Slf4j;
import org.example.dianshang.common.Result;
import org.example.dianshang.service.impl.CouponServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController //@RestController = @Controller + @ResponseBody,
// @Controller将这个类交给IOC容器
// @ResponseBody将方法返回值转为json格式
@RequestMapping("/api/coupon")//定义父路径,代表这个类全部接口的公共前缀。
public class CouponController {
    @Autowired
    private CouponServiceImpl couponService;
    @GetMapping("/select")
    //用户点击优惠券后,从redis中查询优惠券信息返回前端展示的接口
    public Result selectCoupon(){
        return couponService.selectCoupon();
    }
    @PostMapping("/buy")
    //用户抢购优惠券,前端只需要传优惠券id即可
    public Result buyCoupon(@RequestParam Long couponId){
        return couponService.buyCoupon(couponId);
    }
    @GetMapping("/check")
    //用户查看自己的优惠券
    public Result checkCoupon(){
        return couponService.checkCoupon();
    }
}

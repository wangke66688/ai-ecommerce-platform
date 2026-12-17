package org.example.dianshang.service;

import com.baomidou.mybatisplus.extension.service.IService;
import org.example.dianshang.common.Result;
import org.example.dianshang.entity.Coupon;

//使用myBatisPlus步骤1,service继承IService<T>类
public interface CouponService extends IService<Coupon> {
    //用户点击优惠券后,从redis中查询优惠券信息返回前端展示的接口
    Result selectCoupon();
    //用户抢购优惠券,前端只需要传优惠券id即可
    Result buyCoupon(Long couponId);
    //用户查看自己的优惠券
    Result checkCoupon();
}

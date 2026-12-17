package org.example.dianshang.service;

import com.baomidou.mybatisplus.extension.service.IService;
import org.example.dianshang.common.Result;
import org.example.dianshang.entity.Cart;

//使用myBatisPlus步骤1,service继承IService<T>类
public interface cartService extends IService<Cart> {
    //根据用户id查询购物车
    Result selectCartByUserId();
    //用户添加商品到购物车
    Result addCart(Long productId,Long skuId,Integer quantity);
    //用户增加或减少购物车中同类型商品的数量
    Result updateQuantity(Integer quantity,Long cartId);
    //用户删除购物车中的商品的接口
    Result deleteCart(Long cartId);
}

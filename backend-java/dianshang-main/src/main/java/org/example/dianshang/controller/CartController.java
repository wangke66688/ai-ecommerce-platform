package org.example.dianshang.controller;

import lombok.extern.slf4j.Slf4j;
import org.apache.ibatis.annotations.Delete;
import org.example.dianshang.common.Result;
import org.example.dianshang.service.impl.cartServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController //@RestController = @Controller + @ResponseBody,
// @Controller将这个类交给IOC容器
// @ResponseBody将方法返回值转为json格式
@RequestMapping("/api/cart")//定义父路径,代表这个类全部接口的公共前缀。
public class CartController {
    @Autowired
    private cartServiceImpl cartService;
    //通过用户id查询购物车的接口
    @GetMapping("/select")
    public Result selectCartByUserId(){
        return cartService.selectCartByUserId();
    }
    //用户添加商品到购物车的接口
    @PostMapping("/add")
    public Result addCart(@RequestParam("productId")Long productId,
                          @RequestParam("skuId") Long skuId,
                          @RequestParam("quantity") Integer quantity){

        return cartService.addCart(productId,skuId,quantity);
    }
    //用户增加或减少购物车中同类型商品的数量
    @PostMapping("/updateQuantity")
    public Result updateQuantity(@RequestParam("quantity") Integer quantity,
                                 @RequestParam("cartId")Long cartId){
        return cartService.updateQuantity(quantity,cartId);
    }
    //用户删除购物车中的商品的接口
    @DeleteMapping("/deleteCart")
    public Result deleteCart(@RequestParam("cartId")Long cartId){
        return cartService.deleteCart(cartId);
    }
}

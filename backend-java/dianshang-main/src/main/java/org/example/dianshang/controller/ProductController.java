package org.example.dianshang.controller;

import lombok.extern.slf4j.Slf4j;
import org.example.dianshang.common.Result;
import org.example.dianshang.service.impl.productImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@RestController //@RestController = @Controller + @ResponseBody,
// @Controller将这个类交给IOC容器
// @ResponseBody将方法返回值转为json格式
@RequestMapping("/api/product")//定义父路径,代表这个类全部接口的公共前缀。
public class ProductController {
    @Autowired
    private productImpl productImpl;
    @GetMapping("/page")
    //平台的首页,分页展示每个商品的粗略信息,还是采用滚动查询
    public Result getProductByPage(
            //这是每页展示的商品数量,默认为8
            @RequestParam(value = "size",defaultValue = "6") Integer size,
            //上一次查询后的商品的最小的score值
            @RequestParam(value="minScore",required = false)Long minScore,
            //上一次查询后的本次查询要跳过的偏移量避免重复查询
            @RequestParam(value="offset",defaultValue = "0") Integer offset
    ){
        if (minScore==null){
            //第一次滚动查询时,肯定没有上一次返回的最小score值
            //直接将它设置为非常大
            minScore=Long.MAX_VALUE;
        }
        return productImpl.getProductByPage(size,minScore,offset);
    }
    @GetMapping("/productId")
    //用户点击商品后,进入商品的详情页面
    public Result getProductById(
            @RequestParam("productId")Long productId
    ){
        return productImpl.getProductById(productId);
    }
    @GetMapping("/search")
    //用户通过商品名搜索商品,分页给前端展示
    public Result searchProductWithName(@RequestParam("productName")String productName,
                                        @RequestParam("page")Integer page,
                                        @RequestParam("size")Integer size){
        return productImpl.searchProductWithName(productName,page,size);
    }


}

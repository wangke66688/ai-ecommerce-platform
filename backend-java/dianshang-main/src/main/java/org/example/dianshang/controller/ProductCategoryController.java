package org.example.dianshang.controller;

import lombok.extern.slf4j.Slf4j;
import org.example.dianshang.common.Result;
import org.example.dianshang.service.impl.productCategoryServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController //@RestController = @Controller + @ResponseBody,
// @Controller将这个类交给IOC容器
// @ResponseBody将方法返回值转为json格式
@RequestMapping("/api/category")//定义父路径,代表这个类全部接口的公共前缀。
public class ProductCategoryController {
    @Autowired
    private productCategoryServiceImpl productCategoryService;
    //展示商品分类的信息
    @GetMapping("/list")
    public Result productCategroy(){
        return productCategoryService.productCategroy();
    }
    @GetMapping("/scroll")
    //用户点击分类后,滚动展示该类的商品信息
    public Result getProductByPageWithCategory(
            //这是每页展示的商品数量,默认为8
            @RequestParam(value = "size",defaultValue = "8") Integer size,
            //这是前端传来的分类的categoryId
            @RequestParam(value="categoryId") Long categoryId,
            //上一次查询后的商品的最小的score值
            @RequestParam(value="minScore",required = false)Long minScore,
            //上一次查询后的本次查询要跳过的偏移量避免重复查询
            @RequestParam(value="offset",defaultValue = "0") Integer offset
    ){
        if(minScore==null){
            //第一次查询,没有上一次返回的最小score值
            //直接使用一个很大的值代替
            minScore = Long.MAX_VALUE;
        }
        return productCategoryService.getProductByPageWithCategory(size,categoryId,minScore,offset);
    }

}

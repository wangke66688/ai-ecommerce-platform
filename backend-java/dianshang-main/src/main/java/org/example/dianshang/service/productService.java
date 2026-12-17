package org.example.dianshang.service;

import com.baomidou.mybatisplus.extension.service.IService;
import org.example.dianshang.common.Result;
import org.example.dianshang.entity.Product;

//使用myBatisPlus步骤1,service继承IService<T>类
public interface productService extends IService<Product> {
        //采用滚动查询的方法,在首页展示商品数据
        Result getProductByPage(Integer size,Long minScore,Integer offset);
        //点击商品后,展示商品的详细信息
        Result getProductById(Long productId);
        //用户通过商品名搜索商品信息
        Result searchProductWithName(String productName,Integer page,Integer size);
}

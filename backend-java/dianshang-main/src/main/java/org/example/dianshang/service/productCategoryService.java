package org.example.dianshang.service;

import com.baomidou.mybatisplus.extension.service.IService;
import org.example.dianshang.common.Result;
import org.example.dianshang.entity.ProductCategory;
import org.example.dianshang.entity.User;
//使用myBatisPlus步骤1,service继承IService<T>类
public interface productCategoryService extends IService<ProductCategory> {
    //获取商品分类的列表
    Result productCategroy();
    //用户点击分类后,滚动分页展示该类的商品信息
    Result getProductByPageWithCategory(Integer size,Long categoryId,Long minScore,Integer offset);
}

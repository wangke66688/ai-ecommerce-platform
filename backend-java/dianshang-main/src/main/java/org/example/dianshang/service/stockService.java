package org.example.dianshang.service;

import com.baomidou.mybatisplus.extension.service.IService;
import org.example.dianshang.common.Result;
import org.example.dianshang.entity.ProductSku;

//扣减库存的service
//操作的是sku表的stock字段
public interface stockService  extends IService<ProductSku> {
    //扣减库存的方法
    boolean deductStock(Long skuId, Integer quantity);
}

package org.example.dianshang.service.impl;


import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.example.dianshang.entity.ProductSku;
import org.example.dianshang.mapper.ProductSkuMapper;
import org.example.dianshang.service.stockService;
import org.springframework.stereotype.Service;
//扣减库存的service
//操作的是sku表的stock字段
@Service
public class stockServiceImpl extends ServiceImpl<ProductSkuMapper, ProductSku>implements stockService {
    @Override
    //扣减库存的方法
    public boolean deductStock(Long skuId, Integer quantity) {
         boolean isSuccess=update().setSql("stock=stock-"+quantity)
                .eq("id", skuId)
                 .ge("stock",quantity)
                 .update();
        //判断是否扣减成功
        if(!isSuccess){
            //没扣减成功,返回false
            return false;
        }
        //扣减成功,返回true
        return true;
    }
}

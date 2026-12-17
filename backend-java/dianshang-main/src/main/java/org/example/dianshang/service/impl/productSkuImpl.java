package org.example.dianshang.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.example.dianshang.entity.ProductSku;
import org.example.dianshang.mapper.ProductSkuMapper;
import org.example.dianshang.service.productSkuService;
import org.springframework.stereotype.Service;

//使用myBatisPlus步骤3，impl实现类继承ServiceImpl<Mapper,entity>类
@Service
public class productSkuImpl  extends ServiceImpl<ProductSkuMapper, ProductSku>implements productSkuService {

}

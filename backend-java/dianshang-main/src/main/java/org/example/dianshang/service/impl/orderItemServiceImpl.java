package org.example.dianshang.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.example.dianshang.entity.OrderItem;
import org.example.dianshang.mapper.OrderItemMapper;
import org.springframework.stereotype.Service;

@Service
//使用myBatisPlus步骤3，impl实现类继承ServiceImpl<Mapper,entity>类
public class orderItemServiceImpl extends ServiceImpl<OrderItemMapper, OrderItem> {
}

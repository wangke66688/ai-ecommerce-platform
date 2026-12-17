package org.example.dianshang.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.example.dianshang.entity.UserCoupon;
import org.example.dianshang.mapper.UserCouponMapper;
import org.springframework.stereotype.Service;

@Service
//使用myBatisPlus步骤3，impl实现类继承ServiceImpl<Mapper,entity>类
public class UserCouponServiceImpl extends ServiceImpl<UserCouponMapper, UserCoupon> {
}

package org.example.dianshang;


import com.alibaba.fastjson2.JSON;
import org.apache.rocketmq.client.producer.DefaultMQProducer;
import org.example.dianshang.entity.Coupon;
import org.example.dianshang.entity.Product;
import org.example.dianshang.entity.ProductCategory;
import org.example.dianshang.entity.UserCoupon;
import org.example.dianshang.service.impl.CouponServiceImpl;
import org.example.dianshang.service.impl.UserCouponServiceImpl;
import org.example.dianshang.service.impl.productCategoryServiceImpl;
import org.example.dianshang.service.impl.productImpl;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.redis.core.StringRedisTemplate;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

import static org.example.dianshang.utils.Constants.*;

@SpringBootTest
class DianshangApplicationTests {
    @Autowired
    private StringRedisTemplate stringRedisTemplate;
    @Autowired
    private productCategoryServiceImpl productCategoryService;
    @Autowired
    private productImpl productImpl;
    @Autowired
    private CouponServiceImpl couponService;
    @Autowired
    private UserCouponServiceImpl userCouponService;
    @Test
    void contextLoads() {
    }
    //往redis中添加商品的分类信息
    @Test
    void productToRedis(){
        //从数据库中取出商品的分类列表
        List<ProductCategory> list = productCategoryService.list();
        //将商品分类列表转为json字符串
        String jsonString = JSON.toJSONString(list);
        stringRedisTemplate.opsForValue().set(CATEGORY_LIST,jsonString);
    }
    @Test
    //做商品分类查询时,以商品的分类id作为key,同类商品的id作为value存入redis
    void pageProductCategoryToRedis(){
        //从数据库中取出商品的分类列表
        List<ProductCategory> list = productCategoryService.list();
        //遍历list,拿到分类的对象
        for (ProductCategory productCategory:list) {
            //通过分类的id去数据库的product表查询product对象返回
            List<Product> products = productImpl.query().eq("category_id", productCategory.getId()).list();
            for (Product product : products) {
                // LocalDateTime 转毫秒时间戳,作为score存入zSet
                long scoreLong = product.getCreateTime().atZone(java.time.ZoneId.systemDefault())
                        .toInstant()
                        .toEpochMilli();
                double score = (double) scoreLong;
                stringRedisTemplate.opsForZSet().add(CATEGORY_ID + product.getCategoryId(), product.getId().toString(), score);
            }
        }
    }
    @Test
    //首页展示商品的粗略信息,采用滚动查询的方法
    void pageProductToRedis(){
        //从数据库中查询出所有商品的信息
        List<Product> list = productImpl.query().list();
        //遍历存储了商品的list集合,
        for (Product product:list){
            Long id=product.getId();
            // LocalDateTime 转毫秒时间戳,作为score存入zSet
            long scoreLong = product.getCreateTime().atZone(java.time.ZoneId.systemDefault())
                    .toInstant()
                    .toEpochMilli();
            double score = (double) scoreLong;
            //将所有商品的id和时间戳存入zSet
            stringRedisTemplate.opsForZSet().add(PRODUCT_ID,id.toString(),score);
        }
    }
    //秒杀前先做数据预热,将优惠券信息存入redis中
    @Test
    void CouponTest(){
        //将数据库中的所有优惠券全部取出,用list集合接收
        List<Coupon> list = couponService.query().list();
        //将优惠券的所有id存入redis的string中
        List<Long> ids = list.stream().map(Coupon::getId).collect(Collectors.toList());
        //使用json数组的方式,将所有优惠券的存入redis的string
        stringRedisTemplate.opsForValue().set(SECKILL_COUPON_IDS, JSON.toJSONString(ids));
        //遍历所有的优惠券,以优惠券的id作为key,将优惠券的库存信息,基本信息,以及抢购了该优惠券的用户id,存入不同的key中
        for (Coupon coupon:list){
            //以优惠券id为key,将优惠券的库存存入redis的string结构中
            stringRedisTemplate.opsForValue().set(SECKILL_STOCK+coupon.getId(),coupon.getStock().toString());
            //以优惠券id为key,将优惠券信息存入redis的hash结构中
            Map<String, String> map = new HashMap<>();
            map.put("startTime", coupon.getStartTime().toString());
            map.put("endTime", coupon.getEndTime().toString());
            map.put("threshold", coupon.getThreshold().toString());
            map.put("discount", coupon.getDiscount().toString());
            map.put("name", coupon.getName());
            stringRedisTemplate.opsForHash().putAll(SECKILL_COUPON+coupon.getId().toString(),map);

        }
        //从数据库中遍历存储了哪个优惠券被哪个用户购买的信息,用list接收
        List<UserCoupon> userCouponList = userCouponService.query().list();
        //遍历list,将用户的id存入redis的set中
        for (UserCoupon userCoupon:userCouponList){
            stringRedisTemplate.opsForSet().add(SECKILL_ORDER+userCoupon.getCouponId().toString(),userCoupon.getUserId().toString());
        }
    }
    @Test
    //以用户的id为key,将该用户的优惠券存入redis中
    void UserCoupon(){
        //从user-coupon表中取出所有对象
        List<UserCoupon> userCouponList = userCouponService.query().list();
        //判断有没有数据
        if (userCouponList.isEmpty()){
            return;
        }
        //有数据,获取用户id和优惠券id
        for (UserCoupon userCoupon:userCouponList){
            Long userId=userCoupon.getUserId();
            Long couponId=userCoupon.getCouponId();
            //存入redis
            stringRedisTemplate.opsForSet().add(USER_COUPON_IDS+userId,couponId.toString());
        }
    }
}

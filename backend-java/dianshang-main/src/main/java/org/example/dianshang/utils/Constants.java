package org.example.dianshang.utils;

public class Constants {
    //redis中保存用户发送的验证码的key
    public static final String LOGIN_CODE_KEY = "login:code:";
    //验证码的存在时间为2分钟
    public static final Long LOGIN_CODE_TTL = 120L;
    //用户的nickName的统一前缀
    public static final String USER_NICK_NAME_PREFIX = "user_";
    //用户登陆后,以login:token:+用户的token为key,value为userDTO,存入redis的hash
    public static final String LOGIN_USER_KEY = "login:token:";
    //用户token的存在时间为1小时
    public static final Long LOGIN_USER_TTL = 3600L;
    //商品的分类信息存储在redis中的key
    public static final String CATEGORY_LIST="category:list";
    //以商品分类的id为key,value为同类商品的id
    public static final String CATEGORY_ID="category:";
    //将所有商品的id存入redis的zSet结构的key
    public static final String PRODUCT_ID="productId";
    //将所有商品的信息存入redis的string结构的key
    public static final String PRODUCT_DATA="product:data:";
    //商品存入redis后设置的过期时间一个小时
    public static final Long PRODUCT_TTL=3600L;
    //解决缓存穿透往redis中存储null值的过期时间为5分钟
    public static final Long CACHE_PENETRATION=300L;
    //用户存入redis的购物车的key
    public static final String CART_USER="cart:user:";
    //用户存入redis的购物车的key的过期时间为5分钟
    public static final Long CART_USER_TTL=300L;
    //以优惠券的id为标识,存储在redis中该优惠券的库存的key
    //库存用的string结构
    public static final String SECKILL_STOCK="seckill:stock:";
    //以优惠券的id为标识,存储在redis中该优惠券购买用户的id
    //存储购买该优惠券的用户id,使用set结构
    public static final String SECKILL_ORDER="seckill:order:";
    //以优惠券的id为标识,存储在redis中该优惠券的信息
    //存储优惠券信息到redis中采用的是hash结构
    public static final String SECKILL_COUPON="seckill:coupon:";
    //在redis中存储了所有的优惠券id的key
    public static final String SECKILL_COUPON_IDS="seckill:coupon:ids";
    //以用户id为key,将该用户的优惠券存入redis对应的set中
    public static final String USER_COUPON_IDS="UserCoupon:";
}

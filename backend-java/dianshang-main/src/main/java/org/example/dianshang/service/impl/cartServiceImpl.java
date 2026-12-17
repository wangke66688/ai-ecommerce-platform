package org.example.dianshang.service.impl;

import cn.hutool.json.JSONUtil;
import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONArray;
import com.baomidou.mybatisplus.extension.conditions.query.QueryChainWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.example.dianshang.common.Result;
import org.example.dianshang.entity.Cart;
import org.example.dianshang.entity.Product;
import org.example.dianshang.entity.ProductSku;
import org.example.dianshang.mapper.CartMapper;
import org.example.dianshang.service.cartService;
import org.example.dianshang.utils.UserHolder;
import org.example.dianshang.vo.CartVo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.concurrent.TimeUnit;

import static org.example.dianshang.utils.Constants.CART_USER;
import static org.example.dianshang.utils.Constants.CART_USER_TTL;

@Service
//使用myBatisPlus步骤3，impl实现类继承ServiceImpl<Mapper,entity>类
public class cartServiceImpl extends ServiceImpl<CartMapper, Cart> implements cartService {
    @Autowired
    private productSkuImpl productSku;
    @Autowired
    private productImpl productImpl;
    @Autowired
    private StringRedisTemplate stringRedisTemplate;
    @Override
    //根据用户id查询购物车
    public Result selectCartByUserId() {
        List<CartVo> cartVoList=new ArrayList<>();
        //从threadLocal中获取用户id
        Long userId= UserHolder.get().getId();
        //根据用户id去redis中查询该用户的购物车信息
        String result = stringRedisTemplate.opsForValue().get(CART_USER + userId);
        //判断是否查到
        if (result==null)
        {
            //redis中没有信息
        //根据用户id去数据库cart表中查询购物车
        List<Cart> cartList = query().eq("user_id", userId).list();
        //判断有没有信息
        if (cartList==null||cartList.isEmpty()){
            //数据库中也没有信息返回错误信息
            //存一个null值到redis防止缓存
            stringRedisTemplate.opsForValue().set(CART_USER+userId,"null",CART_USER_TTL,TimeUnit.SECONDS);
            return Result.fail("该用户没有购物车信息");
        }
        //如果有信息,直接封装为cartVo对象
        else {
        //遍历cartList集合
            for (Cart cart:cartList){
        //根据cart表中的skuId去查询sku表中对应商品id的型号信息
                ProductSku sku = productSku.getById(cart.getSkuId());
                //根据cart表中的productId去product表中查询product对象
                Product product = productImpl.getById(cart.getProductId());
                //封装cartVo对象
                CartVo cartVo=new CartVo();
                cartVo.setId(cart.getId())
                        .setPrice(sku.getPrice())
                        .setQuantity(cart.getQuantity())
                        .setStock(sku.getStock())
                        .setMainImg(product.getMainImg())
                        .setSpecName(sku.getSpecName())
                        .setPrice(sku.getPrice())
                        .setSkuId(sku.getId())
                        .setProductName(product.getName())
                        .setSelected(cart.getSelected())
                        .setProductId(product.getId());
                //存入集合中
                cartVoList.add(cartVo);
            }
        }
        }
        else if (result.equals("null")){
            //查到了解决缓存穿透的null值
            //返回错误信息
            return Result.fail("该用户没有购物车信息");
        }
        else {
            //查询到了信息,直接取出来转为存储了cartVo对象的list返回给前端
            List<CartVo> cartVoList1 = JSON.parseArray(result, CartVo.class);
            return Result.success(cartVoList1);
        }
        //将cartVoList转为json格式的字符串
        String cartStr = JSONUtil.toJsonStr(cartVoList);
        //将cartVo存入redis
        stringRedisTemplate.opsForValue().set(CART_USER+userId,cartStr,CART_USER_TTL, TimeUnit.SECONDS);
        //返回给前端
        return Result.success(cartVoList);
    }

    @Override
    //用户添加商品到购物车
    public Result addCart(Long productId, Long skuId, Integer quantity) {
        //判端前端传来的参数是否为空
        if (productId==null||skuId==null){
            return Result.fail("productId和skuId不能为空");
        }
        //判断添加的商品的数量不能为空,默认置为1
        if (quantity==null||quantity<1){
            quantity=1;
        }
        //从threadLocal中获取用户id
        Long userId = UserHolder.get().getId();
        // 1. 校验 SKU 是否存在
        ProductSku sku = productSku.getById(skuId);
        if (sku == null) {
            return Result.fail("规格不存在");
        }

        // 2. 校验 SKU 是否属于这个商品
        if (!sku.getProductId().equals(productId)) {
            return Result.fail("商品与规格不匹配");
        }
        //判断cart库中是否含有该购物车信息,检查用户是否重复添加商品到购物车
        Cart result = query().eq("user_id", userId)
                .eq("sku_id", skuId).one();
        if (result!=null){
            //有重复的商品信息,那么直接让数据库中的quantity更新
            result.setQuantity(result.getQuantity()+quantity)
                    .setSelected(1)
                    .setUpdateTime(LocalDateTime.now());
            //存入数据库
            updateById(result);
        }
        //用户没有重复添加同一型号的商品到购物车
        else {
            //创建cart对象存储购物车信息
            Cart cart = new Cart();
            cart.setProductId(productId)
                    .setQuantity(quantity)
                    .setUserId(userId)
                    .setCreateTime(LocalDateTime.now())
                    .setUpdateTime(LocalDateTime.now())
                    .setSkuId(skuId)
                    .setSelected(1);
        //将cart对象存入cart表中
        boolean isSave = save(cart);
        if (!isSave){
            //没存储成功的话,返回错误信息
            return Result.fail("添加到购物车失败");
        }
        }
        //存储成功后,删除redis中该用户存储的所有购物车信息
        //用户查询购物车信息时,直接去数据库中查询出新的信息返回
        stringRedisTemplate.delete(CART_USER+userId);
        //返回成功信息
        return Result.success("添加到购物车成功");
    }

    @Override
    //用户增加或减少购物车中同类型商品的数量
    public Result updateQuantity(Integer quantity,Long cartId) {
        //从threadLocal中获取用户id
        Long userId = UserHolder.get().getId();
        //通过前端传来的cartId去数据库中查找到对应的cart对象
        Cart cart = getById(cartId);
        if (cart == null) {
            return Result.fail("购物车项不存在");
        }
        //判断查询出来的cart对象是不是该用户的
        if(!cart.getUserId().equals(userId)){
            //返回错误信息
            return Result.fail("禁止修改别的用户的购物车");
        }
        ProductSku sku = productSku.getById(cart.getSkuId());
        if (sku == null) {
            return Result.fail("规格不存在");
        }
        //获取cart中存的sku对应的库存
        Integer skuStock = sku.getStock();
        //判断该规格商品用户下单的数量加上用户购物车添加的商品数量是否超过总库存
        if(quantity > cart.getQuantity() && (quantity > skuStock)){
            //超过了总库存的数量,不能再加了
            return Result.fail("超过库存上限,请勿再添加");
        }
        else {
            //没有超过库存上限,允许添加
            cart.setQuantity(quantity);
            updateById(cart);
            //添加后更新redis中存储的购物信息
            stringRedisTemplate.delete(CART_USER+userId);
        }
        return Result.success("添加成功");
    }

    @Override
    //用户删除购物车中的商品的接口
    public Result deleteCart(Long cartId) {
        //从threadLocal中获取用户id
        Long userId = UserHolder.get().getId();
        //判断前端传来的购物车id是否正确
        if (cartId==null){
            //购物车id为空
            return Result.fail("没有该购物车信息");
        }
        else {
            //购物车id正确,那么结合用户id去数据库查询看看有没有数据
            Cart cart = query().eq("id", cartId)
                    .eq("user_id", userId).one();
            //判断有没有数据,且是不是该用户的购物车
            if (cart==null){
                return Result.fail("该用户没有购物车信息或者不是该用户的购物车");
            }
            else {
                //有数据且是该用户的购物车
                //直接删除数据库中的购物车数据
                removeById(cart.getId());
                //更新redis中存的数据
                stringRedisTemplate.delete(CART_USER+userId);
            }
        }
        //返回成功信息
        return Result.success("删除购物车成功");
    }
}

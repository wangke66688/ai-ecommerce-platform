package org.example.dianshang.service.impl;


import com.baomidou.mybatisplus.extension.conditions.query.QueryChainWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.example.dianshang.common.Result;
import org.example.dianshang.entity.*;
import org.example.dianshang.mapper.OrderMapper;
import org.example.dianshang.service.orderService;
import org.example.dianshang.utils.UserHolder;
import org.example.dianshang.vo.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import static org.example.dianshang.utils.Constants.CART_USER;

@Service
//使用myBatisPlus步骤3，impl实现类继承ServiceImpl<Mapper,entity>类
public class orderServiceImpl extends ServiceImpl<OrderMapper, Order> implements orderService {
    @Autowired
    private cartServiceImpl cartService;
    @Autowired
    private productSkuImpl productSku;
    @Autowired
    private productImpl productImpl;
    @Autowired
    private orderItemServiceImpl orderItemService;
    @Autowired
    private StringRedisTemplate stringRedisTemplate;
    @Autowired
    private stockServiceImpl stockService;
    @Transactional(rollbackFor = Exception.class)
    //因为同时修改了两张表的数据,所以要加事务
    @Override
    //用户确认订单信息后传来的请求体,包含订单的id和用户填的收件人信息
    public Result createOrder(OrderCreateVo orderCreateVo) {
        //判断前端传来的订单信息是否为空
        if (orderCreateVo==null){
            //为空直接返回错误信息
            return Result.fail("订单信息为空");
        }
        //从前端传来的订单信息中,获取购物车的id
        List<Long> cartIds=orderCreateVo.getCartIds();
        //从threadLocal中获取用户id
        Long userId = UserHolder.get().getId();
        //定义存储订单总金额的变量
        BigDecimal totalAmount=new BigDecimal("0");
        List<Cart> cartList=new ArrayList<>();
        //遍历cartIds去数据库查是否是该用户的购物车
        for (Long cartId:cartIds)
        {
            Cart cart = cartService.query()
                    .eq("id", cartId)
                    .eq("user_id", userId).one();
            //看看查询出来有没有数据
            if (cart==null){
                //校验失败抛异常，保证事务回滚
                throw new RuntimeException("该订单不是该用户的");
            }
            else {
                //有数据,说明是该用户的订单,直接创建订单
                //通过cart中存的skuId去数据库中查询出sku对象
                ProductSku sku = productSku.getById(cart.getSkuId());
                if (sku == null) {
                    throw new RuntimeException("商品不存在");
                }
                //判断该类型的商品库存是否充足
                if (cart.getQuantity()>sku.getStock()){
                    throw new RuntimeException("该类型的商品没库存了");
                }
                //累加订单的金额
                totalAmount = totalAmount.add(sku.getPrice()
                        //该规格商品的单价乘以数量
                        .multiply(BigDecimal.valueOf(cart.getQuantity())));
                cartList.add(cart);
            }
        }
            //创建Order订单表对象
            Order order=new Order();
            order.setStatus(1)
                    .setCreateTime(LocalDateTime.now())
                    .setUpdateTime(LocalDateTime.now())
                    .setUserId(userId)
                    .setTotalAmount(totalAmount)
                    .setReceiverName(orderCreateVo.getReceiverName())
                    .setReceiverAddress(orderCreateVo.getReceiverAddress())
                    .setReceiverPhone(orderCreateVo.getReceiverPhone())
                    .setPayTime(LocalDateTime.now());
            //存入数据库
            save(order);
            for (Cart cart1:cartList){
                //通过cart中存的skuId去数据库中查询出sku对象
                ProductSku sku = productSku.getById(cart1.getSkuId());
                //通过cart中存的productID去数据库中找出对应的product对象
                Product product = productImpl.getById(cart1.getProductId());
                //创建orderItem订单详细信息表对象
                OrderItem orderItem=new OrderItem();
                orderItem.setOrderId(order.getId())
                        .setPrice(sku.getPrice())
                        .setMainImg(product.getMainImg())
                        .setQuantity(cart1.getQuantity())
                        .setProductName(product.getName())
                        .setProductId(product.getId())
                        .setSkuId(sku.getId())
                        .setSpecName(sku.getSpecName());
                //存入数据库
                orderItemService.save(orderItem);
                //调用方法扣减库存
                boolean isSuccess = stockService.deductStock(cart1.getSkuId(), cart1.getQuantity());
                //判断是否扣减成功
                if(!isSuccess){
                    //没成功,抛异常让事务回滚
                    throw new RuntimeException("库存不足：" + cart1.getSkuId());
                }
            }
        //生成订单成功后,删除数据库购物车中的信息
        cartService.removeByIds(cartIds);
        //删除redis中购物车的信息
        stringRedisTemplate.delete(CART_USER+userId);
        //返回成功信息
        return Result.success("下单成功");
    }
    @Override
    //用户点击订单后,会返回订单详情和收货人信息给前端
    public Result  selectOrder() {
        //从threadLocal中获取用户id
        Long userId = UserHolder.get().getId();
        //定义存储OrderDetailVO的list,将用户的所有订单信息存入
        List<OrderDetailVO> orderDetailVOList = new ArrayList<>();
        //根据用户id去order表中查询出订单的基本信息
        List<Order> orders = query().eq("user_id", userId).list();
        //判断用户是否有订单数据
        if (orders == null || orders.isEmpty()) {
            //没订单返回空列表
            return Result.success(new ArrayList<OrderDetailVO>());
        }

        //收集所有订单id
        List<Long> orderIds = orders.stream().map(Order::getId).collect(Collectors.toList());
        //一次性查询出所有订单的明细
        List<OrderItem> allOrderItems = orderItemService.query().in("order_id", orderIds).list();
        //按照orderId分组，key是订单id，value是该订单的所有明细
        Map<Long, List<OrderItem>> itemMap = allOrderItems.stream()
                .collect(Collectors.groupingBy(OrderItem::getOrderId));

        //有订单信息,直接遍历
        for (Order order : orders) {
            //从分组map中取出该订单的明细
            List<OrderItem> orderItems = itemMap.getOrDefault(order.getId(), new ArrayList<>());
            //创建存储该用户下单的商品的OrderItemVO集合
            List<OrderItemVO> orderItemVOList = new ArrayList<>();
            //遍历存储商品信息的orderItems集合
            for (OrderItem orderItem : orderItems) {
                //创建OrderItemVO对象
                OrderItemVO orderItemVO = new OrderItemVO();
                orderItemVO.setQuantity(orderItem.getQuantity())
                        .setPrice(orderItem.getPrice())
                        .setSkuId(orderItem.getSkuId())
                        .setProductName(orderItem.getProductName())
                        .setMainImg(orderItem.getMainImg())
                        .setSpecName(orderItem.getSpecName())
                        .setProductId(orderItem.getProductId());
                //存入orderItems集合中
                orderItemVOList.add(orderItemVO);
            }
            //创建返回给前端的Vo对象
            OrderDetailVO orderDetailVO = new OrderDetailVO();
            //将order表中的内容,和orderItem表中的内容存入orderDetailVO中返回给前端
            orderDetailVO.setItems(orderItemVOList)
                    .setReceiverName(order.getReceiverName())
                    .setReceiverAddress(order.getReceiverAddress())
                    .setReceiverPhone(order.getReceiverPhone())
                    .setCreateTime(order.getCreateTime())
                    .setTotalAmount(order.getTotalAmount())
                    .setPayTime(order.getPayTime())
                    .setStatus(order.getStatus())
                    .setId(order.getId())
                    .setStatusText(order.getStatus() == 1 ? "进行中" : "已完成");
            //将订单存入orderDetailVOList中
            orderDetailVOList.add(orderDetailVO);
        }
        //将用户的所有订单返回给前端
        return Result.success(orderDetailVOList);
    }
    @Transactional(rollbackFor = Exception.class)
    //因为同时修改了两张表的数据,所以要加事务
    @Override
    //用户点击立即购买,填入订单信息后,点击提交订单后,将订单信息传给后端来创建订单
    public Result createDirect(OrderDirectVo orderDirectVo){
        //从threadLocal中获取用户id
        Long userId = UserHolder.get().getId();
        //判断前端传来订单的信息是否为空
        if (orderDirectVo==null){
            return Result.fail("订单信息不能为空");
        }
        //订单信息不为空,那么根据orderDirectVo存的skuId去sku表中查询出sku对象
        ProductSku sku = productSku.getById(orderDirectVo.getSkuId());
        //orderDirectVo存的productId去product表中查询出product对象
        Product product = productImpl.getById(orderDirectVo.getProductId());
        //判断是否有对应的商品信息和规格信息
        if (sku == null) {
            throw new RuntimeException("商品规格不存在");
        }
        if (product == null) {
            throw new RuntimeException("商品不存在");
        }
        //有商品信息和规格对应的商品信息
        //判断该规格的商品是否含有库存
        if(orderDirectVo.getQuantity()>sku.getStock())
        {
            throw new RuntimeException("该规格的商品没有库存了");
        }
        //计算订单的总金额
        BigDecimal totalAmount=new BigDecimal("0");
        //单价*数量
        totalAmount=totalAmount.add(sku.getPrice().multiply(BigDecimal.valueOf((orderDirectVo.getQuantity()))));
        //创建order对象
        Order order=new Order();
        order.setPayTime(LocalDateTime.now())
                .setUserId(userId)
                .setCreateTime(LocalDateTime.now())
                .setUpdateTime(LocalDateTime.now())
                .setReceiverPhone(orderDirectVo.getReceiverPhone())
                .setReceiverName(orderDirectVo.getReceiverName())
                .setReceiverAddress(orderDirectVo.getReceiverAddress())
                .setStatus(1)
                .setTotalAmount(totalAmount);
        //存入数据库
        save(order);
        //创建orderItem对象
        OrderItem orderItem=new OrderItem();
        orderItem.setSpecName(sku.getSpecName())
                .setOrderId(order.getId())
                .setQuantity(orderDirectVo.getQuantity())
                .setProductId(product.getId())
                .setMainImg(product.getMainImg())
                .setSkuId(sku.getId())
                .setPrice(sku.getPrice())
                .setProductName(product.getName());
        //存入数据库
        orderItemService.save(orderItem);
        //订单创建完成后,调用方法来扣减库存
        boolean isSuccess=stockService.deductStock(sku.getId(),orderDirectVo.getQuantity());
        //判断扣减是否成功
        if(!isSuccess){
            //没成功直接抛出异常让事务回滚
            throw new RuntimeException("扣减库存失败");
        }
        //扣减成功,返回成功信息
        return Result.success("创建订单成功");
    }
    //给AI使用的查询用户订单信息的接口
    public Result selectOrderByAI(Long userId){
        //先通过用户的Id查询出订单的个人信息
        //只查最近的 5 笔订单，别全量返回！(比如按创建时间倒序)
        List<Order> orderList = query()
                .eq("user_id", userId)
                .orderByDesc("create_time")
                .last("LIMIT 5") // 🌟 核心优化：限制数量，防止 Token 爆炸
                .list();
        if (orderList==null||orderList.isEmpty())
        {
            return Result.fail("该用户没有订单信息");
        }
        //创建一个集合存储查询出来的订单的商品信息
        List<OrderItem> orderItemList;
        //创建一个集合,用来存储用户订单的个人信息以及购买的商品信息
        List<OrderAllData> orderAllDataList =new ArrayList<>();
        //遍历orderList拿到每一个order_id
        for (Order order:orderList){
            //创建OrderAllData对象,先将用户的个人信息存入
            OrderAllData orderAllData=new OrderAllData();
            orderAllData.setReceiverAddress(order.getReceiverAddress())
                    .setReceiverName(order.getReceiverName())
                    .setReceiverPhone(order.getReceiverPhone())
                    .setTotalAmount(order.getTotalAmount())
                    .setCreateTime(order.getCreateTime())
                    .setPayTime(order.getPayTime())
                    .setOrderId(order.getId());
            //通过order_id去订单商品表中查询购买了哪些商品
            orderItemList=orderItemService.query().eq("order_id",order.getId()).list();
            //创建集合存储OrderItemLight对象
            List<OrderItemLight> orderItemLightList =new ArrayList<>();
            //遍历orderItemList
            for (OrderItem orderItem:orderItemList){
                OrderItemLight orderItemLight=new OrderItemLight();
                orderItemLight.setPrice(orderItem.getPrice())
                        .setQuantity(orderItem.getQuantity())
                        .setProductName(orderItem.getProductName())
                        .setSpecName(orderItem.getSpecName());
                orderItemLightList.add(orderItemLight);
            }
            orderAllData.setItems(orderItemLightList);
            orderAllDataList.add(orderAllData);
        }
            return Result.success(orderAllDataList);
    }
    //给AI使用的用于删除用户订单的接口
    public Result deleteOrder(String orderId){
        //先去数据库查询是否有该订单
        Order order = getById(orderId);
        if (order==null){
            return Result.fail("删除订单失败,没有该订单号对应的订单");
        }
        //有订单,那么直接删除
        boolean isDelete = removeById(orderId);
        if (!isDelete){
            return Result.fail("java后端删除数据库订单失败,请稍后重试");
        }
        //还要把order_items表中对应订单id的数据删除
        //先将对应订单id下的所有商品数据对象查询出来
        List<OrderItem> orderItems = orderItemService.query().eq("order_id", orderId).list();
        //遍历查询出来的所有商品数据对象
        for (OrderItem orderItem:orderItems){
            //根据id删除数据库表的订单对应的每个商品信息
            boolean result = orderItemService.removeById(orderItem.getId());
            if (!result){
                return Result.fail("java后端删除数据库订单失败,请稍后重试");
            }
        }
        return Result.success("删除订单成功");
    }
}


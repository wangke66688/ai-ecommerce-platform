package org.example.dianshang.service.impl;

import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson2.JSON;
import com.baomidou.mybatisplus.core.toolkit.CollectionUtils;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.example.dianshang.common.Result;
import org.example.dianshang.entity.Product;
import org.example.dianshang.entity.ProductImg;
import org.example.dianshang.entity.ProductSku;
import org.example.dianshang.mapper.ProductMapper;
import org.example.dianshang.service.productService;
import org.example.dianshang.vo.ProductDataVo;
import org.example.dianshang.vo.ProductVo;
import org.example.dianshang.vo.ScrollVo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.ZSetOperations;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.*;
import java.util.concurrent.TimeUnit;

import static org.example.dianshang.utils.Constants.*;

@Service
//使用myBatisPlus步骤3，impl实现类继承ServiceImpl<Mapper,entity>类
public class productImpl extends ServiceImpl<ProductMapper, Product> implements productService {
    @Autowired
    private StringRedisTemplate stringRedisTemplate;
    @Autowired
    private productSkuImpl productSkuImpl;
    @Autowired
    private productImgServiceImpl productImgServiceImpl;

    @Override
    //采用滚动查询的方法,在首页展示商品数据
    public Result getProductByPage(Integer size, Long minScore, Integer offset) {
        //根据key和前端传来的数据,去zSet中查询商品的id
        Set<ZSetOperations.TypedTuple<String>> typedTuples = stringRedisTemplate.opsForZSet().reverseRangeByScoreWithScores(
                PRODUCT_ID,//zSet的key名
                0,//直接查询minScore到score=0,的元素的值,因为zSet里面的数据是根据score从大到小排序的
                minScore,//上一次查询的数据中的最小的score值
                offset,//上次查询的数据中,有多少个的score值相同,这次直接跳过它们
                size//要截取查询结果的数量
        );
        if (typedTuples == null || typedTuples.isEmpty()) {
            //没有数据则返回空集合
            ScrollVo scrollVo = new ScrollVo();
            scrollVo.setRecords(Collections.emptyList());
            return Result.success(scrollVo);
        }
        //存储取出来的所有商品id的集合
        List<Long> productIds = new ArrayList<>(typedTuples.size());
        //定义变量存储查询出来的数据中最小的score值
        long mScore = 0;
        //定义查询出来的数据与最小的score值相同的数量
        //因为使用的是上次查询出来的最小score值,所以这次用该值作为最大值查询时,肯定有一个数据的score值与它一样,因为就是那个数据本身
        //所以初始化为1
        int offset1 = 1;
        //取出typedTuples集合中存储的商品的id和score值
        for (ZSetOperations.TypedTuple<String> typedTuple : typedTuples) {
            //取出查询结果中的id值并存入集合中
            Long productId = Long.valueOf(typedTuple.getValue());
            productIds.add(productId);
            //从大到小取出score值
            Long score = typedTuple.getScore().longValue();
            if (mScore == score) {
                //如果上次查询到的最小score值与这次查询出来的score值相等
                //说明遇到了相同score值的数据,下次查询时必须跳过它们
                offset1++;
            } else {
                //不相等,那么就把新查询出来的score值作为最小的score值
                mScore = score;
                //同时把offset1置为1
                offset1 = 1;
            }
        }
        //将存储了商品id的集合转为用逗号隔开的字符串
        String ids = StrUtil.join(",", productIds);
        //使用in(1,2,3)的方式去数据库中根据商品id查询出对应的商品对象
        List<Product> productList = query().in("id", productIds)
                .eq("status", 1) //只查上架商品
                //因为数据库的in不能保证查询返回的顺序,所以要拼接一个sql语句
                .last("order by field(id," + ids + ")")
                .list();
        //将查询到的商品数据的集合遍历,每个商品对象去除一些信息后,返回productVo给前端
        List<ProductVo> productVoList =new ArrayList<>();
        for (Product product : productList) {
            //根据商品的id去查询商品型号表
            List<ProductSku> productSkus = productSkuImpl.query().eq("product_id", product.getId()).list();
            //定义存储商品不同规格的价格表
            List<BigDecimal> productPrice=new ArrayList<>(productSkus.size());
           //遍历商品型号集合,拿到商品的价格集合
           for (ProductSku productSku:productSkus ){
               //将商品的不同型号的价格存入
               productPrice.add(productSku.getPrice());
           }
            //假设商品的最小价格为第一个
            BigDecimal minPrice=productPrice.get(0);
           //遍历商品不同类型价格表,找到最小价格
            for (int i = 1; i < productPrice.size(); i++) {
                //取出每一个价格
                BigDecimal price = productPrice.get(i);
                //如果第一个,minPrice比后面的还大,那么直接将后面较小的price赋值给它
                if (price.compareTo(minPrice) < 0) {
                    minPrice = price;
                }
            }
            ProductVo productVo = new ProductVo(
                    product.getId(),
                    product.getCategoryId(),
                    product.getName(),
                    product.getTitle(),
                    product.getMainImg(),
                    product.getSales(),
                    minPrice
            );
            //将productVo对象存入productVoList集合中保存
            productVoList.add(productVo);
        }
        //返回数据给前端
        ScrollVo result = new ScrollVo(
                productVoList,//滚动查询到的商品信息
                mScore,//本次查询最小的score值
                offset1//本次查询到的数据中,与最小的score值相同的数据个数,下次查询直接跳过
        );
        return Result.success(result);
    }

    @Override
    //用户点击商品后,展示商品的详细信息
    public Result getProductById(Long productId)
    {
        //创建存储了商品详细信息的productDataVo对象
        ProductDataVo productDataVo = new ProductDataVo();
        //定义存储product对象
        Product product ;
        //首先去redis中查询数据
        String result = stringRedisTemplate.opsForValue().get(PRODUCT_DATA + productId);
        if (result != null) {
            //判断数据是不是字符串null
            if ("null".equals(result)) {
                return Result.fail("商品不存在或者已经下架");
            }
            //缓存命中字符串null，直接反序列化返回，不访问数据库
            productDataVo = JSON.parseObject(result, ProductDataVo.class);
            return Result.success(productDataVo);
        }
        else {
            //如果redis中没有数据返回
            //那么根据id去数据库中查询
            product = getById(productId);
            //判断数据库中是否含有该id对应的商品数据
            if (product == null) {
                //数据库和redis中都没有,那么存入一个null到redis
                //避免缓存穿透
                stringRedisTemplate.opsForValue().set(PRODUCT_DATA + productId, "null", CACHE_PENETRATION, TimeUnit.SECONDS);
                //返回错误信息
                return Result.fail("商品不存在或者已经下架");
            } else {
                //如果数据库中有商品数据
                //根据传过来的商品id去sku表中查询商品对应的所有型号信息
                List<ProductSku> productskus = productSkuImpl.query()
                        .eq("product_id", productId)
                        .list();

                //商品的型号为空，商品不可售，写空占位
                if (CollectionUtils.isEmpty(productskus)) {
                    stringRedisTemplate.opsForValue().set(PRODUCT_DATA + productId, "null", CACHE_PENETRATION, TimeUnit.SECONDS);
                    return Result.fail("商品不存在或者已经下架");
                }
                //定义一个储存不同型号的商品价格的list集合
                List<BigDecimal> productPrice = new ArrayList<>();
                //遍历存储了商品型号对象的list
                for (ProductSku productSku : productskus) {
                    //拿出不同规格的商品的价格
                    BigDecimal price = productSku.getPrice();
                    //放入集合中
                    productPrice.add(price);
                }
                //遍历存储了商品价格的集合,找到最小的价格
                //假设最小价格为list中的第一个
                BigDecimal minPrice = productPrice.get(0);
                for (int i = 1; i < productPrice.size(); i++) {
                    //取出每一个价格
                    BigDecimal price = productPrice.get(i);
                    //如果第一个,minPrice比后面的还大,那么直接将后面较小的price赋值给它
                    if (price.compareTo(minPrice) < 0) {
                        minPrice = price;
                    }
                }
                //根据商品id去数据库中查询商品的轮播图信息的集合
                List<ProductImg> productImg = productImgServiceImpl.query()
                        .eq("product_id", productId).list();
                //定义存储商品轮播图的集合
                List<String> Img = new ArrayList<>();
                //遍历存储了商品轮播图信息的集合,拿到商品轮播图集合
                for (ProductImg productImg1 : productImg) {
                    Img.add(productImg1.getUrl());
                }
                //得到了商品的详细数据product,最小价格minPrice,商品的不同型号表productskus,商品轮播图集合
                //可以组装成ProductDataVo存入redis了
                productDataVo.setId(product.getId())
                        .setName(product.getName())
                        .setMainImg(product.getMainImg())
                        .setTitle(product.getTitle())
                        .setSales(product.getSales())
                        .setPrice(minPrice)
                        .setImages(Img)
                        .setDetail(product.getDetail())
                        .setSkuList(productskus);
                //productDataVo对象转为json字符串
                String Data = JSON.toJSONString(productDataVo);
                long ttl = PRODUCT_TTL + new Random().nextInt(300);
                //存入redis
                stringRedisTemplate.opsForValue().set(PRODUCT_DATA + productId, Data, ttl, TimeUnit.SECONDS);
            }

        }
        return Result.success(productDataVo);
    }

    @Override
    //用户通过商品名搜索商品信息
    public Result searchProductWithName(String productName,Integer page,Integer size) {
        //判断用户传入的商品信息是否为空
        if (productName==null||productName.isBlank()){
            return Result.fail("搜索商品名不能为空");
        }
        //用户传入的商品信息不为空
        int offset = (page - 1) * size;
        //直接去数据库进行模糊匹配
        //select *from product where name like("%手机%")
        // 按商品名模糊匹配，只查上架商品，按销量倒序，SQL 分页
        List<Product> productList = query()
                .like("name",productName)
                .eq("status", 1)
                .orderByDesc("sales")
                .last("LIMIT " + offset + ", " + size)
                .list();

        //定义返回给前端的数据
        List<ProductVo> productVoList=new ArrayList<>();
        //遍历查询到的商品信息集合
        for (Product product:productList){
            //根据商品的id去数据库中查询商品的型号,存入list
            List<ProductSku> productSkus = productSkuImpl.query().eq("product_id", product.getId()).list();
            //定义存储商品不同型号价格的list
            List<BigDecimal> productPrice=new ArrayList<>();
            //取出商品的价格存入list
            for(ProductSku productSku:productSkus){
                productPrice.add(productSku.getPrice());
            }
            //假设商品的最小价格为第一个
            BigDecimal minPrice=productPrice.get(0);
            //遍历商品不同类型价格表,找到最小价格
            for (int i = 1; i < productPrice.size(); i++) {
                //取出每一个价格
                BigDecimal price = productPrice.get(i);
                //如果第一个,minPrice比后面的还大,那么直接将后面较小的price赋值给它
                if (price.compareTo(minPrice) < 0) {
                    minPrice = price;
                }
            }
            //将product组装成productVo返回
            ProductVo productVo=new ProductVo();
            productVo.setName(product.getName())
                    .setId(product.getId())
                    .setSales(product.getSales())
                    .setPrice(minPrice)
                    .setTitle(product.getTitle())
                    .setMainImg(product.getMainImg())
                    .setCategoryId(product.getCategoryId());
            productVoList.add(productVo);
        }
        return Result.success(productVoList);
    }
}


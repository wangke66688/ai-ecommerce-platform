package org.example.dianshang.service.impl;


import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson2.JSON;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.example.dianshang.common.Result;
import org.example.dianshang.entity.Product;
import org.example.dianshang.entity.ProductCategory;
import org.example.dianshang.entity.ProductSku;
import org.example.dianshang.mapper.ProductCategoryMapper;
import org.example.dianshang.service.productCategoryService;
import org.example.dianshang.vo.ProductVo;
import org.example.dianshang.vo.ScrollVo;
import org.example.dianshang.vo.productCategroyVo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.ZSetOperations;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Set;

import static org.example.dianshang.utils.Constants.CATEGORY_ID;
import static org.example.dianshang.utils.Constants.CATEGORY_LIST;
//使用myBatisPlus步骤3，impl实现类继承ServiceImpl<Mapper,entity>类
@Service
public class productCategoryServiceImpl extends ServiceImpl<ProductCategoryMapper, ProductCategory> implements productCategoryService {
    @Autowired
    private StringRedisTemplate stringRedisTemplate;
    @Autowired
    private productImpl productImpl;
    @Autowired
    private productSkuImpl productSkuImpl;
    @Override
    //获取商品分类信息的列表
    public Result productCategroy() {
        //从redis中取出商品列表信息
        String result = stringRedisTemplate.opsForValue().get(CATEGORY_LIST);
        //判断是否有结果
        if (result==null){
            //没有结果返回错误信息
            return Result.fail("获取商品分类信息失败");
        }
        //将json的数据转为productCategroyVo对象存储在list中
        //productCategroyVo的作用是取出商品分类的部分信息返回给前端
        List<productCategroyVo> list = JSON.parseArray(result, productCategroyVo.class);
        //返回商品分类数据给前端
        return Result.success(list);
    }

    @Override
    //用户点击分类后,滚动分页展示该类的商品信息
    public Result getProductByPageWithCategory(Integer size,Long categoryId,Long minScore,Integer offset) {
        //拼接zSet的key
        String key=CATEGORY_ID+categoryId;
        //去zSet中查询该类商品的信息
        //将zSet中的数据按照score值从大到小排序,并返回数据和score值
        Set<ZSetOperations.TypedTuple<String>> typedTuples = stringRedisTemplate.opsForZSet().reverseRangeByScoreWithScores(
                key,
                0,//代表每次查询到score值为0的数据
                minScore,//从minScore开始查询,也就是查询到的score值在0到minScore之间
                offset,//上次查询的结果中,有多少数据的score值和查询到的最小的score相同的,这次就把他们跳过,避免重复查询
                size//这次要查询的数据量
        );
        //typedTuples中存的是查询返回的商品Id和对应的score值
        if(typedTuples==null||typedTuples.isEmpty()){
            //如果没有数据返回,说明没有该类的商品信息
            //直接返回空数据
            ScrollVo result=new ScrollVo();
            result.setRecords(Collections.emptyList());
            return Result.success(result);
        }
        //存储取出来的同类商品id的集合
        List<Long> productIds=new ArrayList<>(typedTuples.size());
        //定义一个变量来存储取出来的最小score,默认为0
        long mScore=0;
        //定义变量存储最小的score值相同的元素个数
        int offsets=1;
        //有数据,那么取出商品id和对应的score值
        for (ZSetOperations.TypedTuple<String> zSet:typedTuples){
            //取出商品id
            productIds.add(Long.valueOf(zSet.getValue()));
            //从大到小取出score
            long scores=zSet.getScore().longValue();
            if (mScore==scores){
                //如果最小的score与取出来的score相等
                //那么存储相等数量的值加1
                offsets++;
            }
            //不相等,因为是从大到小取出来的,把小的赋值给mScore,作为目前最小的score值
            else {
                mScore=scores;
                //相同的数量置为1
                offsets=1;
            }
        }
        //将存储了商品id的集合转为用逗号隔开的字符串
        String ids=StrUtil.join(",",productIds);
        //通过商品id去数据库中查询数据
        //使用in(1,2,3)的方式查询
        List<Product> productList = productImpl.query().in("id", productIds)
                .eq("status", 1) //只查上架商品
                //因为数据库的in不能保证查询返回的顺序,所以要拼接一个sql语句
                .last("order by field(id," + ids + ")")
                .list();
        //遍历商品信息的list,给它们用去除了一些信息的productVo类返回
        //创建存储productVo对象的集合
        List<ProductVo> productVoList=new ArrayList<>();
        for (Product product:productList){
            //根据商品的id去商品型号表中查询商品的型号信息
            List<ProductSku> productSkus = productSkuImpl.query().eq("product_id", product.getId()).list();
            //定义存储商品不同型号价格的list
            List<BigDecimal> productPrice=new ArrayList<>(productSkus.size());
            //遍历商品的型号list
            for(ProductSku productSku:productSkus){
                //将不同商品型号价格存入价格list
                productPrice.add(productSku.getPrice());
            }
            //假设最小价格为list中的第一个
            BigDecimal minPrice=productPrice.get(0);
            //遍历商品的价格list,找出商品的最小价格
            //遍历商品不同类型价格表,找到最小价格
            for (int i = 1; i < productPrice.size(); i++) {
                //取出每一个价格
                BigDecimal price = productPrice.get(i);
                //如果第一个,minPrice比后面的还大,那么直接将后面较小的price赋值给它
                if (price.compareTo(minPrice) < 0) {
                    minPrice = price;
                }
            }
            ProductVo productVo =new ProductVo(
                    product.getId(),
                    product.getCategoryId(),
                    product.getName(),
                    product.getTitle(),
                    product.getMainImg(),
                    product.getSales(),
                    minPrice);
            productVoList.add(productVo);
        }
        //拼装查询滚动查询返回的结果
        ScrollVo result=new ScrollVo();
        result.setOffset(offsets);
        result.setMinScore(mScore);
        result.setRecords(productVoList);
        return Result.success(result);
    }
}

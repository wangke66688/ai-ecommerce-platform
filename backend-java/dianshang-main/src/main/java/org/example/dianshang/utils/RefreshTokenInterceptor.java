package org.example.dianshang.utils;

import cn.hutool.core.bean.BeanUtil;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.example.dianshang.entity.UserDTO;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.web.servlet.HandlerInterceptor;

import java.util.Map;
import java.util.concurrent.TimeUnit;

import static org.example.dianshang.utils.Constants.LOGIN_USER_KEY;
import static org.example.dianshang.utils.Constants.LOGIN_USER_TTL;

//拦截器,拦截前端的所有请求
//把用户的token放入ThreadLocal中
//同时更新用户的token存在时间
public class RefreshTokenInterceptor implements HandlerInterceptor {
    //因为这个类没有加@Component注解,所以不会自动注入stringRedisTemplate,需要使用构造器注入
    private StringRedisTemplate stringRedisTemplate;
    public RefreshTokenInterceptor(StringRedisTemplate stringRedisTemplate){
        this.stringRedisTemplate=stringRedisTemplate;
    }

    @Override
    //重写HandlerInterceptor接口中的方法
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        // 放行前端浏览器的试探请求
        if ("OPTIONS".equalsIgnoreCase(request.getMethod())) {
            return true;
        }
        //获取请求头中的token
        String token=request.getHeader("token");
        //判断token是否为空
        if (token==null){
            //为空可能是没注册的用户
            //直接放行
            return true;
        }
        //token有值,以token为key,去redis中寻找对应的用户信息
        Map<Object,Object> map= stringRedisTemplate.opsForHash().entries(LOGIN_USER_KEY +token);
        //判断是否有用户信息
        if (map.isEmpty()){
            //可能是没注册的用户,放行
            return true;
        }
        //有用户信息,那么取出来,放到threadLocal中
        //将map集合中的userDTO转为java对象的userDTO
        UserDTO userDTO = BeanUtil.fillBeanWithMap(map, new UserDTO(), false);
        //将userDTO存入threadLocal
        UserHolder.save(userDTO);
        //更新token的存在时间
        stringRedisTemplate.expire(LOGIN_USER_KEY +token,LOGIN_USER_TTL , TimeUnit.SECONDS);
        //放行
        return true;
    }

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler, Exception ex) throws Exception {
        //用户的请求执行完后,释放threadLocal里面的资源,为下一次使用做准备
        UserHolder.remove();
    }
}

package org.example.dianshang.config;

import org.example.dianshang.utils.LoginInterceptor;
import org.example.dianshang.utils.RefreshTokenInterceptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

//两个拦截器的配置
@Configuration
public class InterceptorConfig implements WebMvcConfigurer {
    @Autowired
    private StringRedisTemplate stringRedisTemplate;

    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(new LoginInterceptor())
                .addPathPatterns("/**")  // 拦截所有请求
                //放行下面的请求
                .excludePathPatterns(
                        "/api/user/code",      // 发送验证码
                        "/api/user/login",     // 验证码登录
                        "/api/user/createWithNickName",  //创建用户
                        "/api/user/loginWithNickName"  ,  //账号密码登陆
                        "/api/category/list",//展示商品分类
                        "/api/category/scroll",//根据商品分类滚动查询商品信息
                        "/api/product/**",
                        "/api/coupon/select",
                        "/img/**"  // 放行图片静态资源

                ).order(1);//配置拦截顺序,这个拦截器后执行
        registry.addInterceptor(new RefreshTokenInterceptor(stringRedisTemplate))
                .addPathPatterns("/**")
                .order(0);//这个拦截器先执行
    }
}

package org.example.dianshang.utils;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.servlet.HandlerInterceptor;

//该拦截器主要是拦截需要使用到用户信息的请求
@Slf4j
public class LoginInterceptor implements HandlerInterceptor {

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        String uri = request.getRequestURI();
        //放行内部转发error，解决forward:/error exclude失效
        if("/error".equals(uri)){
            return true;
        }
        // 放行浏览器OPTIONS预检请求
        if ("OPTIONS".equalsIgnoreCase(request.getMethod())) {
            return true;
        }
        //从threadLocal中取出用户信息
        if(UserHolder.get()==null){
            //没有用户信息,那么禁止访问
            response.setStatus(401);
            log.error("没有token");
            return false;
        }
        //有用户信息,那么放行,让他访问接口
        return true;
    }
}

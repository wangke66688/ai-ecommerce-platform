package org.example.dianshang.controller;

import lombok.extern.slf4j.Slf4j;
import org.example.dianshang.common.Result;
import org.example.dianshang.service.impl.userServiceImpl;
import org.redisson.api.RedissonClient;
import org.redisson.config.SingleServerConfig;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.web.bind.annotation.*;

import java.util.concurrent.TimeUnit;

@Slf4j
@RestController //@RestController = @Controller + @ResponseBody,
// @Controller将这个类交给IOC容器
// @ResponseBody将方法返回值转为json格式
@RequestMapping("/api/user")//定义父路径,代表这个类全部接口的公共前缀。
public class UserController {

    @Autowired
    private userServiceImpl userService;

    @PostMapping("/code")
    //输入手机号后发送验证码的接口,前端将输入的手机号发来
    public Result sendCode(@RequestParam("phone") String phone)
    {
        return userService.sendCode(phone);
    }
    @PostMapping("/login")
    //用户携带手机号和验证码登陆
    public Result userLogin(@RequestParam("phone")String phone,
                            //用string接收验证码的原因是防止用Integer接收会使0丢失
                            @RequestParam("code") String code


    ){
        return userService.userLogin(phone,code);
    }
    //以用户名和密码创建新用户
    @PostMapping("/createWithNickName")
    public Result createWithNickName(@RequestParam("nickName")String nickName,
                                    @RequestParam("password")String password)
    {
        return userService.createWithNickName(nickName,password);
    }
    //以用户名和密码登陆
    @PostMapping("/loginWithNickName")
    public Result loginWithNickName(@RequestParam("nickName")String nickName,
                                    @RequestParam("password")String password){
        return userService.loginWithNickName(nickName,password);
    }
    //获取用户部分信息的接口
    @GetMapping("/Dto/msg")
    public Result getUserDtoMsg(){
        return userService.getUserDtoMsg();
    }
    //获取用户全部信息的接口
    @GetMapping("/msg")
    public Result getUserMsg(){
        return userService.getUserMsg();
    }

    //修改用户信息的接口
    @PostMapping("/updateUserData")
    public Result updateUserData(@RequestParam("phone")String phone,
                                 @RequestParam("nickName") String nickName,
                                 @RequestParam("password") String password,
                                 @RequestParam("icon")String icon){
        return userService.updateUserData(phone,nickName,password,icon);
    }


    //用户退出登陆
    @PostMapping("/loginout")
    public Result loginOut(@RequestHeader("authorization")String token){
        return userService.loginOut(token);
    }

    }




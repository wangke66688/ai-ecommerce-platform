package org.example.dianshang.service;

import com.baomidou.mybatisplus.extension.service.IService;
import org.example.dianshang.common.Result;
import org.example.dianshang.entity.User;

//使用myBatisPlus步骤1,service接口继承IService<T>类
public interface userService extends IService <User>{
    //输入手机号后发送验证码的接口,前端将输入的手机号发来
    Result sendCode(String phone);
    //用户携带手机号和验证码登陆
    Result userLogin(String phone,String code);
    //通过nickName和password创建用户
    Result createWithNickName(String nickName,String password);
    //通过用户名和密码登陆
    Result loginWithNickName(String nickName,String password);
    //获取用户部分信息
    Result getUserDtoMsg();
    //获取用户全部信息
    Result getUserMsg();
    //用户退出登陆
    Result loginOut(String token);
    //修改用户信息
    Result updateUserData(String phone,String nickName,String password,String icon);
}

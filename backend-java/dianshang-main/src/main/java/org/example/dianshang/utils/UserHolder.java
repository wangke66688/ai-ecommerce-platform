package org.example.dianshang.utils;

import org.example.dianshang.entity.UserDTO;

//用ThreadLocal存放userDTO对象
public class UserHolder {
    //创建ThreadLocal对象
    private static final ThreadLocal<UserDTO> tl=new ThreadLocal<>();
    //保存userDTO到ThreadLocal
    public static void save(UserDTO userDTO){
        tl.set(userDTO);
    }
    //从ThreadLocal中获取userDTO
    public static UserDTO get(){
        return tl.get();
    }
    //从ThreadLocal中移除userDTO
    public static void remove(){
        tl.remove();
    }
}

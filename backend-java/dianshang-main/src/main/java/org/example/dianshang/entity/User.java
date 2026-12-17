package org.example.dianshang.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

import java.time.LocalDateTime;

//对应数据库中的user表
@Data
@NoArgsConstructor
@AllArgsConstructor
@TableName("user")//对应数据库中的user表
@Accessors(chain = true)//开启创建对象的链式写法
public class User {
    //主键ID
    //默认使用数据库的主键id自增,不用雪花算法
    @TableId(type = IdType.AUTO)
    private Long id;
    //用户phone
    private String phone;
    //用户nickName
    private String nickName;
    //用户头像
    private String icon="";
    //用户的状态
    private Integer status;
    //用户创建时间
    private LocalDateTime createTime;
    //用户修改时间
    private LocalDateTime updateTime;
    //用户密码
    private String password;

}

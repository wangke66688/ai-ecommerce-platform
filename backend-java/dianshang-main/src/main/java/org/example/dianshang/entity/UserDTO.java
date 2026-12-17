package org.example.dianshang.entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

//去除了用户敏感信息的用户类
//只包含用户的id,nickName和头像icon
@Data
@NoArgsConstructor
@AllArgsConstructor
@Accessors(chain = true)//开启创建对象的链式写法
public class UserDTO {
    private Long id;
    private String nickName;
    private String icon;
}

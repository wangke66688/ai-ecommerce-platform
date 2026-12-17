package org.example.dianshang.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Update;
import org.example.dianshang.entity.User;
//不加@Mapper注解,在启动类上设置自动将mapper包下的所有接口识别为mapper
//使用myBatisPlus步骤2，mapper接口继承BaseMapper<T>类
public interface UserMapper extends BaseMapper<User> {
    //userMapper接口继承BaseMapper<User>自动拥有下面的方法
    // 根据id查询
    //getById(id)
    // 新增
    //save(user)
    // 更新
    //updateById(user)
    // 删除
    //removeById(id)
    // 查询所有
    //list()
    // 根据条件查询返回一条数据
    //Query().eq().one

    //更新用户数据
    @Update("update user set phone=#{phone},password=#{password},nick_name=#{nickName},icon=#{icon} where id=#{id}")
    int updateUserData(
            @Param("id") Long id,
            @Param("phone") String phone,
            @Param("password") String password,
            @Param("nickName") String nickName,
            @Param("icon") String icon
    );

}

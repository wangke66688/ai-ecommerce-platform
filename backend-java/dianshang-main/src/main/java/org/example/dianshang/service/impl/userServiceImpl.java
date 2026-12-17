package org.example.dianshang.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.lang.UUID;
import cn.hutool.core.util.RandomUtil;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.example.dianshang.common.Result;
import org.example.dianshang.entity.User;
import org.example.dianshang.entity.UserDTO;
import org.example.dianshang.mapper.UserMapper;
import org.example.dianshang.service.userService;
import org.example.dianshang.utils.RegexUtils;
import org.example.dianshang.utils.UserHolder;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;


import java.time.LocalDateTime;
import java.util.Map;
import java.util.concurrent.TimeUnit;

import static org.example.dianshang.utils.Constants.*;
//使用myBatisPlus步骤3，impl实现类继承ServiceImpl<Mapper,entity>类
@Service
public class userServiceImpl extends ServiceImpl<UserMapper, User> implements userService  {
    private static final Logger log = LoggerFactory.getLogger(userServiceImpl.class);
    @Autowired
    private  StringRedisTemplate stringRedisTemplate;
    @Autowired
    private UserMapper userMapper;

    public Result sendCode(String phone)//输入手机号后发送验证码的接口,前端将输入的手机号发来
    {   //判断用户输入的手机号是否为空
        if (phone==null||phone.isBlank()){
            return Result.fail("手机号不能为空");
        }
        //首先需要判断用户输入的手机号是否正确
        //调用utils工具包下的RegexUtils类的静态方法来校验
        else if (RegexUtils.isPhoneInvalid(phone)){
            //手机号不正确,返回错误信息给前端
            return Result.fail("手机号不正确");
        }
        //手机号正确,那么发送验证码
        //随机生成6位数的验证码
        String code= RandomUtil.randomNumbers(6);
        //生成验证码之后,将验证码保存在redis中,并设置两分钟的过期时间
        stringRedisTemplate.opsForValue().set(LOGIN_CODE_KEY+phone,code, LOGIN_CODE_TTL, TimeUnit.SECONDS);
        //在控制台输出验证码
        log.info("验证码是{}",code);
        //返回成功的信息给用户
        return Result.success();
    }

    @Override
    //用户携带手机号和验证码登陆
    public Result userLogin(String phone, String code) {
        //判读手机号和验证码是否为空
        if (phone==null||phone.isBlank()){
            return Result.fail("手机号不能为空");
        }else if (code==null||code.isBlank()){
            return Result.fail("验证码不能为空");
        }
        //先判断验证码是否过期
        //从redis中取出
        String redisCode = stringRedisTemplate.opsForValue().get(LOGIN_CODE_KEY+phone);
        //判断验证码是否过期
        if (redisCode==null||redisCode.isBlank()){
            return Result.fail("验证码已过期,请重新获取");
        }
        //验证码没过期,那么判断redis中的验证码和用户传来的验证码是否一致
        if (!code.equals(redisCode)){
            //不一致,返回错误信息
            return Result.fail("验证码错误,请重新输入");
        }
        //创建userDTO对象,去除user中的敏感信息后存储
        UserDTO userDTO=new UserDTO();
        //一致,那么去数据库中查询对应phone的用户对象
        User user = query().eq("phone", phone).one();
        if (user==null){
            //用户不存在数据库,那么是新用户,手动创建用户到数据库
            User u=new User()
                    .setPhone(phone)
                    //用户nickName采用user_+随机的10位字符串
                    .setNickName(USER_NICK_NAME_PREFIX+RandomUtil.randomString(10))
                    .setCreateTime(LocalDateTime.now())
                    .setUpdateTime(LocalDateTime.now())
                    .setStatus(1);
             save(u);
            //创建去除用户敏感信息的UserDTO类
                    userDTO.setIcon(u.getIcon())
                    .setId(u.getId())
                    .setNickName(u.getNickName());
        }else {
            //如果不是新用户,那么直接根据数据库返回的user对象来创建UserDTO
            userDTO.setNickName(user.getNickName())
                    .setIcon(user.getIcon())
                    .setId(user.getId());
        }
        //使用UUID生成token,true是去掉UUID中的下划线
        String token= UUID.randomUUID().toString(true);
        //将userDTO中的id,nickName,icon对应的值以key,value的形式存入map中
        //string对应id,nickName,icon,object对应每个元素的值
        Map<String,Object> map= BeanUtil.beanToMap(userDTO);
        //将userDTO的long类型的id转为string类型存入map
        String id=String.valueOf(userDTO.getId());
        //存入map中,让value全变成string类型的数据
        map.put("id",id);
        //以token作为key,存储了userDTO信息的map作为value存入redis的hash中
        stringRedisTemplate.opsForHash().putAll(LOGIN_USER_KEY +token,map);
        //设置token的有效期为1小时
        stringRedisTemplate.expire(LOGIN_USER_KEY +token,LOGIN_USER_TTL,TimeUnit.SECONDS);
        //将token返回给前端
        return Result.success((Object) token);
        }




    @Override
    //通过nickName和password创建用户
    public Result createWithNickName(String nickName, String password) {
        //判断前端传来的nickName和password是否为空
        if(nickName==null||nickName.isBlank()){
            return Result.fail("用户名不能为空");
        }
        if (password==null||password.isBlank()){
            return Result.fail("密码不能为空");
        }
        //首先通过前端传来的nickName去数据库中查找user对象
        User user = query().eq("nick_name", nickName).one();
        if(!(user==null)){
            //查询到用户,直接返回信息
            return Result.fail("该用户已经存在");
        }else {
            //没有查询到用户,通过用户的nickName和密码创建user对象
            User user1 = new User()
                    .setNickName(nickName)
                    .setPassword(password)
                    .setStatus(1)
                    .setCreateTime(LocalDateTime.now())
                    .setUpdateTime(LocalDateTime.now())
                    .setPhone("");

            //存入数据库
            save(user1);
        }
        return Result.success("创建用户成功");
    }
    @Override
    //通过用户名和密码登陆
    public Result loginWithNickName(String nickName, String password) {
        //判断前端传来的nickName和password是否为空
        if(nickName==null||nickName.isBlank()){
            return Result.fail("用户名不能为空");
        }
        if (password==null||password.isBlank()){
            return Result.fail("密码不能为空");
        }
        //去数据库中通过nickName查询是否含有该用户
        User user = query().eq("nick_name", nickName).one();
        if (user==null){
            //数据库中没有用户信息
            //提示创建用户
            return Result.fail("用户不存在,请重新创建");
        }
        //用户存在,那么校验密码是否正确
        if (!password.equals(user.getPassword())){
            //密码不正确
            return Result.fail("密码错误");
        }
        //用户名密码都正确,那么直接让他登陆,生成token存入redis
        //使用UUID生成token,true是去掉UUID中的下划线
        String token= UUID.randomUUID().toString(true);
        //创建该用户的userDto对象
        UserDTO userDTO=new UserDTO()
                .setId(user.getId())
                .setNickName(user.getNickName())
                .setIcon(user.getIcon());
        //将userDTO中的id,nickName,icon对应的值以key,value的形式存入map中
        //string对应id,nickName,icon,object对应每个元素的值
        Map<String,Object> map= BeanUtil.beanToMap(userDTO);
        //将userDTO的long类型的id转为string类型存入map
        String id=String.valueOf(userDTO.getId());
        //存入map中,让value全变成string类型的数据
        map.put("id",id);
        //以token作为key,存储了userDTO信息的map作为value存入redis的hash中
        stringRedisTemplate.opsForHash().putAll(LOGIN_USER_KEY +token,map);
        //设置token的有效期为1小时
        stringRedisTemplate.expire(LOGIN_USER_KEY +token,LOGIN_USER_TTL,TimeUnit.SECONDS);
        //将token返回给前端
        return Result.success((Object) token);
    }
    @Override
    //获取用户部分信息
    public Result getUserDtoMsg() {
        //从threadLocal中取出userDTO对象
        return Result.success(UserHolder.get());
    }

    @Override
    //获取用户全部信息
    public Result getUserMsg() {
        //从threadLocal中取出用户id
        Long id=UserHolder.get().getId();
        //通过id去数据库查询user对象返回
        User user=getById(id);
        //返回user对象
        return Result.success(user);
    }

    @Override
    //修改用户信息
    public Result updateUserData(String phone, String nickName, String password, String icon) {
        //从threadLocal中获取用户id
        Long id=UserHolder.get().getId();
        //将前端传来的数据更新到数据库中
        int result = userMapper.updateUserData(id, phone, password, nickName, icon);
        if(result==0){
            //数据库影响的行数为0,说明修改失败
            return Result.fail("更新信息失败");
        }
        //从数据库中取出保存的user
        User user=getById(id);
        UserDTO userDTO=new UserDTO()
                .setIcon(user.getIcon())
                .setNickName(user.getNickName())
                .setId(user.getId());
        //返回给前端
        return Result.success(userDTO);

    }

    @Override
    //用户退出登陆
    public Result loginOut(String token) {
        //用户退出登陆,前端传来用户的token
        //根据token直接删除redis中的userDTO信息
        Boolean isDelete = stringRedisTemplate.delete(LOGIN_USER_KEY + token);
        if (isDelete){
            //删除成功
            return Result.success("退出成功");
        }else
            return Result.fail("退出失败");

    }
}

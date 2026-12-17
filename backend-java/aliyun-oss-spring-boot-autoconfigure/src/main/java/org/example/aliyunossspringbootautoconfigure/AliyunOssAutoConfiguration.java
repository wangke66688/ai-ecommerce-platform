package org.example.aliyunossspringbootautoconfigure;

import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

//自动配置类,把这个类交给springIoc容器
@Configuration
@EnableConfigurationProperties(AliyunOssProperties.class)//该注解被@import注解,就可以传递类名,将该类的对象送给IOC管理
//为啥不直接将该类用@compent注解交给springIoc容器呢?
//因为这个模块将来是被其他模块调用的,而@compent默认是springboot扫描其他模块所在包及其子包的,而这个模块又不在调用它的模块的包内,所以扫描不到@compent注解失败
public class AliyunOssAutoConfiguration {
    @Bean
    public AliyunOssOperator aliyunOssOperator(AliyunOssProperties aliyunOssProperties){
        return new AliyunOssOperator(aliyunOssProperties);
    }
    //将方法的返回值改成bean交给IOC管理,以后就能从IOC中直接拿到该对象,然后调用里面的方法就可以使用阿里云的操作了
}

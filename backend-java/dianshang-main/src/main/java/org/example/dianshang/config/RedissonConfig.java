package org.example.dianshang.config;

import org.redisson.Redisson;
import org.redisson.api.RedissonClient;
import org.redisson.config.Config;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RedissonConfig {
    @Bean
    public RedissonClient redissonClient() {
        Config config=new Config();
        //这里只配置了单个节点,配置多个节点可以用useClusterServers
        config.useSingleServer().setAddress("redis://192.168.139.81:6379");
        //.setPassword("123456");因我的redis没有密码,所有不用再设置
        return Redisson.create(config);
    }
}

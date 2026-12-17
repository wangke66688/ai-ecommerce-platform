package org.example.dianshang;

import org.apache.ibatis.annotations.Mapper;
import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
@MapperScan("org.example.dianshang.mapper")//自动将mapper包下的所有接口识别为mapper接口
@SpringBootApplication
public class DianshangApplication {
    public static void main(String[] args) {
        SpringApplication.run(DianshangApplication.class, args);
    }

}

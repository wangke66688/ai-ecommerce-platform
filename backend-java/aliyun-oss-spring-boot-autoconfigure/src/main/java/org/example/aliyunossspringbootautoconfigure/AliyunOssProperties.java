package org.example.aliyunossspringbootautoconfigure;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@ConfigurationProperties(prefix = "aliyun.oss")
//这个注解的作用是能自动去主工程的yml配置文件中寻找对应的信息填入类中的属性
public class AliyunOssProperties {
    //配置在yml中的阿里云信息
    private String endpoint ;

    private String bucketName;

    private String region ;

    private String accesskeyid;

    private String accesskeysecret;

    public String getRegion() {
        return region;
    }

    public String getBucketName() {
        return bucketName;
    }

    public String getEndpoint() {
        return endpoint;
    }

    public void setBucketName(String bucketName) {
        this.bucketName = bucketName;
    }

    public void setRegion(String region) {
        this.region = region;
    }

    public void setEndpoint(String endpoint) {
        this.endpoint = endpoint;
    }

    public void setAccesskeyid(String accesskeyid) {
        this.accesskeyid = accesskeyid;
    }

    public void setAccesskeysecret(String accesskeysecret) {
        this.accesskeysecret=accesskeysecret;
    }
    public String getAccesskeyid(){
        return accesskeyid;
    }
    public String getAccesskeysecret(){
        return accesskeysecret;
    }

    @Override
    public String toString() {
        return "AliyunOssProperties{" +
                "endpoint='" + endpoint + '\'' +
                ", bucketName='" + bucketName + '\'' +
                ", region='" + region + '\'' +
                '}';
    }
}

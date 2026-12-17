package org.example.aliyunossspringbootautoconfigure;

import com.aliyun.oss.OSS;
import com.aliyun.oss.OSSClientBuilder;
import com.aliyun.oss.common.auth.DefaultCredentialProvider;

import java.io.ByteArrayInputStream;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.UUID;

public class AliyunOssOperator {
    private final AliyunOssProperties aliyunOssProperties;

    public AliyunOssOperator(AliyunOssProperties aliyunOssProperties) {
        this.aliyunOssProperties = aliyunOssProperties;
    }

    public String upload(byte[] content, String originalFilename) throws Exception {
        // 1. 获取配置
        String endpoint = aliyunOssProperties.getEndpoint();
        String accessKeyId = aliyunOssProperties.getAccesskeyid();
        String accessKeySecret = aliyunOssProperties.getAccesskeysecret();
        String bucketName = aliyunOssProperties.getBucketName();

        // 2. 生成文件名
        String dir = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy/MM"));
        String newFileName = UUID.randomUUID() + originalFilename.substring(originalFilename.lastIndexOf("."));
        String objectName = dir + "/" + newFileName;

        // 3. 【关键】直接用最简单的 OSSClient 构造方式
        // 不指定 V4 签名，让 SDK 自动选择最兼容的方式
        DefaultCredentialProvider credentialProvider = new DefaultCredentialProvider(accessKeyId, accessKeySecret);
        OSS ossClient = OSSClientBuilder.create()
                .endpoint(endpoint)
                .credentialsProvider(credentialProvider)
                .build();

        try {
            ossClient.putObject(bucketName, objectName, new ByteArrayInputStream(content));
        } finally {
            ossClient.shutdown();
        }

        // 4. 拼接返回路径（Bucket 名称放在域名里）
        String cleanEndpoint = endpoint.replace("https://", "").replace("http://", "");
        return "https://" + bucketName + "." + cleanEndpoint + "/" + objectName;
    }
}

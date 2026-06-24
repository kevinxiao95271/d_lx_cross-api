package com.lx.cross.common;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Data
@Component
@ConfigurationProperties(prefix = "minio")
public class MinioProperties {
    private String endpoint;
    private String accessKey;
    private String secretKey;
    private Buckets buckets = new Buckets();

    @Data
    public static class Buckets {
        private String files = "lx-files";
        private String code = "lx-code";
        private String video = "lx-video";
        private String cert = "lx-cert";
        private String website = "lx-website";
    }
}

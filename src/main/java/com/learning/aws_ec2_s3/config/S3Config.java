package com.learning.aws_ec2_s3.config;

import io.awspring.cloud.autoconfigure.s3.S3AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;

/**
 * S3 auto-configuration is only enabled when spring.cloud.aws.s3.enabled=true
 * and valid AWS credentials are provided.
 */
@Configuration
@ConditionalOnProperty(name = "spring.cloud.aws.s3.enabled", havingValue = "true", matchIfMissing = false)
@Import(S3AutoConfiguration.class)
public class S3Config {
}

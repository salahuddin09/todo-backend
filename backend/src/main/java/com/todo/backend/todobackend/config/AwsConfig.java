package com.todo.backend.todobackend.config;


import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.sqs.SqsClient;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.net.URI;

@Configuration
public class AwsConfig {

    @Bean
    public SqsClient sqsClient() {
        return SqsClient.builder()
                .endpointOverride(URI.create("http://elasticmq:9324"))  // ElasticMQ endpoint
                .region(Region.US_EAST_1)  // Required, even for local
                .build();
    }
}

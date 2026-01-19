package com.ps.java_samples.config;

import org.springframework.boot.tomcat.TomcatProtocolHandlerCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Configures the embedded Tomcat server to use virtual threads for request handling.
 * 
 * This demonstrates how Spring Boot can leverage Project Loom’s virtual thread model
 * for serving large numbers of concurrent HTTP requests efficiently.
 */
@Configuration
public class TomcatVirtualThreadConfig {

    @Bean
    public TomcatProtocolHandlerCustomizer<?> tomcatProtocolHandlerVirtualThreadExecutor() {
        return protocolHandler -> protocolHandler.setExecutor(
                java.util.concurrent.Executors.newVirtualThreadPerTaskExecutor());
    }
}
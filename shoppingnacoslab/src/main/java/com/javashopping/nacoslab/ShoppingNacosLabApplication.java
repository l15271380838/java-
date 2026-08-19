package com.javashopping.nacoslab;

import com.javashopping.nacoslab.learning.NacosLearningProperties;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;

@SpringBootApplication
@EnableConfigurationProperties(NacosLearningProperties.class)
public class ShoppingNacosLabApplication {

    public static void main(String[] args) {
        SpringApplication.run(ShoppingNacosLabApplication.class, args);
    }
}

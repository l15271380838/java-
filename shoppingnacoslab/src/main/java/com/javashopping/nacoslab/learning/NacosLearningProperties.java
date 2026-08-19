package com.javashopping.nacoslab.learning;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "learning.nacos")
public class NacosLearningProperties {

    private String demoMessage = "demo-message-not-loaded-from-nacos";

    public String getDemoMessage() {
        return demoMessage;
    }

    public void setDemoMessage(String demoMessage) {
        this.demoMessage = demoMessage;
    }
}

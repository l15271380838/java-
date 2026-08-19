package com.javashopping.mq.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "app.mq")
public class MqProperties {

    private boolean enabled = true;
    private long orderCancelDelaySeconds = 60;

    public boolean isEnabled() {
        return enabled;
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }

    public long getOrderCancelDelaySeconds() {
        return orderCancelDelaySeconds;
    }

    public void setOrderCancelDelaySeconds(long orderCancelDelaySeconds) {
        this.orderCancelDelaySeconds = orderCancelDelaySeconds;
    }

    public int getOrderCancelDelayMillis() {
        return Math.toIntExact(orderCancelDelaySeconds * 1000);
    }
}

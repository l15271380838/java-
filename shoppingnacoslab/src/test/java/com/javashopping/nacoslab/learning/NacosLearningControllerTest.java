package com.javashopping.nacoslab.learning;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;

@SpringBootTest(
        webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT,
        properties = {
                "spring.cloud.nacos.discovery.enabled=false",
                "spring.cloud.nacos.config.enabled=false",
                "learning.nacos.demo-message=test-message"
        }
)
class NacosLearningControllerTest {

    @Autowired
    private TestRestTemplate restTemplate;

    @Test
    void pingShouldExposeLearningMetadata() {
        NacosLearningController.PingResponse response =
                restTemplate.getForObject("/learn/nacos/ping", NacosLearningController.PingResponse.class);

        assertThat(response).isNotNull();
        assertThat(response.applicationName()).isEqualTo("shopping-nacos-lab");
        assertThat(response.registeredServiceName()).isEqualTo("shopping-nacos-lab");
        assertThat(response.activeProfiles()).isEqualTo(List.of("local"));
    }

    @Test
    void configShouldExposeResolvedDemoMessage() {
        NacosLearningController.ConfigResponse response =
                restTemplate.getForObject("/learn/nacos/config", NacosLearningController.ConfigResponse.class);

        assertThat(response).isNotNull();
        assertThat(response.applicationName()).isEqualTo("shopping-nacos-lab");
        assertThat(response.dataId()).isEqualTo("shopping-nacos-lab.yaml");
        assertThat(response.demoMessage()).isEqualTo("test-message");
    }
}

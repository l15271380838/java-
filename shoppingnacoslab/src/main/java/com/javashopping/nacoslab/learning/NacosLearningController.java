package com.javashopping.nacoslab.learning;

import java.util.Arrays;
import java.util.List;
import org.springframework.core.env.Environment;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/learn/nacos")
public class NacosLearningController {

    private final Environment environment;
    private final NacosLearningProperties nacosLearningProperties;

    public NacosLearningController(
            Environment environment,
            NacosLearningProperties nacosLearningProperties
    ) {
        this.environment = environment;
        this.nacosLearningProperties = nacosLearningProperties;
    }

    @GetMapping("/ping")
    public PingResponse ping() {
        String applicationName = applicationName();
        return new PingResponse(
                applicationName,
                serverPort(),
                activeProfiles(),
                applicationName
        );
    }

    @GetMapping("/ping2")
    public Ping2Response ping2() {
        String applicationName = applicationName();
        String url = environment.getProperty("mylcl.url", "url-not-loaded-from-nacos");
        return new Ping2Response(
                applicationName,
                serverPort(),
                activeProfiles(),
                applicationName,
                url
        );
    }

    @GetMapping("/config")
    public ConfigResponse config() {
        return new ConfigResponse(
                applicationName(),
                applicationName() + ".yaml",
                nacosLearningProperties.getDemoMessage()
        );
    }

    private String applicationName() {
        return environment.getProperty("spring.application.name", "shopping-nacos-lab");
    }

    private String serverPort() {
        return environment.getProperty("local.server.port",
                environment.getProperty("server.port", "8080"));
    }

    private List<String> activeProfiles() {
        String[] activeProfiles = environment.getActiveProfiles();
        if (activeProfiles.length > 0) {
            return Arrays.asList(activeProfiles);
        }
        return Arrays.asList(environment.getDefaultProfiles());
    }

    public record PingResponse(
            String applicationName,
            String serverPort,
            List<String> activeProfiles,
            String registeredServiceName
    ) {
    }
    public record Ping2Response(
            String applicationName,
            String serverPort,
            List<String> activeProfiles,
            String registeredServiceName,
            String url
    ) {
    }

    public record ConfigResponse(
            String applicationName,
            String dataId,
            String demoMessage
    ) {
    }
}

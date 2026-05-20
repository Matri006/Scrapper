package backend.academy.linktracker.ai;

import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.kafka.KafkaContainer;
import org.testcontainers.utility.DockerImageName;

@TestConfiguration(proxyBeanMethods = false)
public class TestcontainersConfiguration {

    @Container
    public static KafkaContainer kafka =
        new KafkaContainer(
            DockerImageName
                .parse("apache/kafka-native:3.8.0")
                .asCompatibleSubstituteFor("apache/kafka")
        );

    static {
        kafka.start();
    }

    @DynamicPropertySource
    static void overrideProperties(
        DynamicPropertyRegistry registry
    ) {
        registry.add(
            "spring.kafka.bootstrap-servers",
            kafka::getBootstrapServers
        );
    }
}

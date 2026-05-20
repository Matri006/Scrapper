package backend.academy.linktracker.ai.integrations;

import backend.academy.kafka.LinkUpdateEvent;
import org.apache.avro.io.BinaryEncoder;
import org.apache.avro.io.DatumWriter;
import org.apache.avro.io.EncoderFactory;
import org.apache.avro.specific.SpecificDatumWriter;
import org.apache.kafka.clients.producer.KafkaProducer;
import org.apache.kafka.clients.producer.Producer;
import org.apache.kafka.clients.producer.ProducerRecord;
import org.apache.kafka.common.serialization.ByteArraySerializer;
import org.apache.kafka.common.serialization.StringSerializer;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.kafka.core.KafkaTemplate;
import org.testcontainers.junit.jupiter.Testcontainers;
import backend.academy.linktracker.ai.TestcontainersConfiguration;
import java.io.ByteArrayOutputStream;
import java.util.List;
import java.util.Map;
import org.springframework.kafka.test.utils.KafkaTestUtils;

@SpringBootTest
@Import(TestcontainersConfiguration.class)
@Testcontainers
public class KafkaIntegrationTest {
    @Autowired
    private KafkaTemplate<String, Object> kafkaTemplate;

    @Test
    void shouldConsumeCorrectMessage() throws Exception {
        LinkUpdateEvent event =
            LinkUpdateEvent.newBuilder()
                .setId(1L)
                .setUrl("https://github.com/test/repo")
                .setDescription("valid integration message")
                .setAuthor("author")
                .setPriority("LOW")
                .setChatIds(List.of(1L))
                .build();
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        BinaryEncoder encoder =
            EncoderFactory.get().binaryEncoder(out, null);
        DatumWriter<LinkUpdateEvent> writer =
            new SpecificDatumWriter<>(LinkUpdateEvent.class);
        writer.write(event, encoder);
        encoder.flush();
        byte[] bytes = out.toByteArray();
        Map<String, Object> props =
            KafkaTestUtils.producerProps(
                TestcontainersConfiguration.kafka.getBootstrapServers()
            );
        Producer<String, byte[]> producer =
            new KafkaProducer<>(
                props,
                new StringSerializer(),
                new ByteArraySerializer()
            );



        producer.send(
            new ProducerRecord<>(
                "link.raw-updates",
                bytes
            )
        ).get();



        producer.close();
        Thread.sleep(3000);
    }

    @Test
    void shouldHandleInvalidMessage() throws Exception {
        Map<String, Object> props =
            KafkaTestUtils.producerProps(
                TestcontainersConfiguration.kafka.getBootstrapServers()
            );
        Producer<String, byte[]> producer =
            new KafkaProducer<>(
                props,
                new StringSerializer(),
                new ByteArraySerializer()
            );



        producer.send(
            new ProducerRecord<>(
                "link.raw-updates",
                "broken".getBytes()
            )
        );





        producer.flush();
        Thread.sleep(2000);
        producer.close();
    }
}

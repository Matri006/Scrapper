package backend.academy.linktracker.scrapper.configurations;

import org.apache.avro.Schema;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.ClassPathResource;
import java.io.IOException;

@Configuration
public class AvroConfig {
    @Bean
    public Schema linkUpdatedSchema() throws IOException{
        return new Schema.Parser().parse(new ClassPathResource("avro/link-update.avsc").getInputStream());
    }
}

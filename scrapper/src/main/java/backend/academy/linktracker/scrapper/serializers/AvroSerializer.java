package backend.academy.linktracker.scrapper.serializers;

import backend.academy.dto.requests.LinkUpdate;
import lombok.RequiredArgsConstructor;
import org.apache.avro.Schema;
import org.apache.avro.generic.GenericData;
import org.apache.avro.generic.GenericDatumWriter;
import org.apache.avro.generic.GenericRecord;
import org.apache.avro.io.BinaryEncoder;
import org.apache.avro.io.DatumWriter;
import org.apache.avro.io.EncoderFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;
import java.io.ByteArrayOutputStream;
import java.io.IOException;


@Service
@ConditionalOnProperty(name = "app.kafka.mode", havingValue = "avro")
@RequiredArgsConstructor
public class AvroSerializer implements MessageSerializer{
    private final Schema schema;

    @Override
    public byte[] serialize(LinkUpdate event) {
        try {
            GenericRecord record = new GenericData.Record(schema);
            record.put("id", event.getId());
            record.put("url", event.getDescription());
            record.put("description", event.getDescription());
            record.put("chatIds", event.getChatIds());

            ByteArrayOutputStream out = new ByteArrayOutputStream();
            DatumWriter<GenericRecord> writer = new GenericDatumWriter<>(schema);
            BinaryEncoder encoder = EncoderFactory.get().binaryEncoder(out, null);

            writer.write(record, encoder);
            encoder.flush();

            return out.toByteArray();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }

    }
}

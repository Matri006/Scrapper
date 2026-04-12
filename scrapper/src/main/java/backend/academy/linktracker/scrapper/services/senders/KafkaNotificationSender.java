package backend.academy.linktracker.scrapper.services.senders;

import backend.academy.linktracker.scrapper.dto.LinkUpdate;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Service
@ConditionalOnProperty(name = "app.notification.transport", havingValue = "kafka", matchIfMissing = true)
public class KafkaNotificationSender implements MessageSender {
    private final KafkaTemplate<String, LinkUpdate> kafkaTemplate;

    public KafkaNotificationSender(KafkaTemplate<String, LinkUpdate> kafkaTemplate){
        this.kafkaTemplate = kafkaTemplate;
    }

    @Override
    public void send(LinkUpdate event){
        kafkaTemplate.send("link-updates", event);
    }
 }

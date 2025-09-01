package cloudinary.groq.image.kafka.producer;


import cloudinary.groq.image.kafka.dto.ImageUploadedEvent;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Component
@Slf4j
public class ImageEventProducer {

    private final KafkaTemplate<String, ImageUploadedEvent> template;
    private final String topic;

    public ImageEventProducer(KafkaTemplate<String, ImageUploadedEvent> template,
                              @Value("${app.kafka.topic:images.uploaded}") String topic) {
        this.template = template;
        this.topic = topic;
    }

    public void publish(ImageUploadedEvent event) {
        try {
            template.send(topic, event);
            log.info("Evento publicado no Kafka: topic={}, nome={}, url={}",
                    topic, event.nome(), event.url());
        } catch (Exception e) {
            log.error("Falha ao publicar evento no Kafka. topic={}, err={}", topic, e.getMessage(), e);
            throw e;
        }
    }
}


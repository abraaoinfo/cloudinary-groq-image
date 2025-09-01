package cloudinary.groq.image.kafka.consumer;

import cloudinary.groq.image.entity.Image;
import cloudinary.groq.image.kafka.dto.ImageUploadedEvent;
import cloudinary.groq.image.repository.ImageRepository;
import cloudinary.groq.image.service.GroqService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@RequiredArgsConstructor
@Slf4j
public class ImageEventConsumer {

    private final ImageRepository repository;
    private final GroqService groq;

    @KafkaListener(topics = "${app.kafka.topic:images.uploaded}", groupId = "image-consumers")
    @Transactional
    public void consume(ImageUploadedEvent event) {
        if (event == null) {
            log.warn("Evento nulo recebido, ignorando.");
            return;
        }

        try {
            var enriched = groq.enhanceText(event.descricao());
            Image e = Image.builder()
                    .nome(event.nome())
                    .tipo(event.tipo())
                    .descricao(event.descricao())
                    .url(event.url())
                    .conteudo((enriched == null || enriched.isBlank()) ? event.descricao() : enriched)
                    .build();

            repository.save(e);
            log.info("Evento processado com sucesso: nome={}, url={}", e.getNome(), e.getUrl());
        } catch (Exception ex) {
            log.error("Erro ao processar evento Kafka: {}", ex.getMessage(), ex);
            throw ex;
        }
    }
}

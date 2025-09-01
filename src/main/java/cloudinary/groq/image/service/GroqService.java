package cloudinary.groq.image.service;

import cloudinary.groq.image.dtos.GroqChatCompletionResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.util.List;
import java.util.Map;

@Service
@Slf4j
public class GroqService {

    public static final String BEARER = "Bearer ";
    private final RestClient client;
    private final String apiKey;
    private final String baseUrl;


    public GroqService(
            @Value("${groq.api-key}") String apiKey,
            @Value("${groq.base-url}") String baseUrl

    ) {
        this.client = RestClient.create();
        this.apiKey = apiKey;
        this.baseUrl = baseUrl;
    }

    public String enhanceText(String description) {
        if (apiKey == null || apiKey.isBlank()) {
            log.warn("Groq API key ausente — retornando texto original");
            return description;
        }

        var body = Map.of(
                "model", "openai/gpt-oss-20b",
                "messages", List.of(
                        Map.of(
                                "role", "user",
                                "content", "Melhore esse texto '" + description + "'"
                        )
                )
        );

        try {
            var response = client.post()
                    .uri(baseUrl)
                    .header(HttpHeaders.AUTHORIZATION, BEARER + apiKey)
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(body)
                    .retrieve()
                    .toEntity(GroqChatCompletionResponse.class)
                    .getBody();

            if (response == null || response.choices() == null || response.choices().isEmpty()) {
                log.warn("Resposta Groq sem choices — retornando texto original");
                return description;
            }

            var msg = response.choices().get(0).message();
            if (msg == null || msg.content() == null || msg.content().isBlank()) {
                log.warn("Resposta Groq sem conteúdo — retornando texto original");
                return description;
            }

            log.info("Descrição enriquecida com sucesso pela Groq API");
            return msg.content();
        } catch (Exception e) {
            log.error("Erro ao chamar Groq API: {}", e.getMessage(), e);
            return description;
        }
    }
}

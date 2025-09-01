package cloudinary.groq.image.service;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;

import static org.hamcrest.Matchers.containsString;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.client.ExpectedCount.once;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.*;
import static org.springframework.test.web.client.response.MockRestResponseCreators.*;

class GroqServiceTest {

    private static final String BASE_URL = "https://api.groq.com/openai/v1/chat/completions";

    @Test
    void enhanceText_retornaOriginal_quandoApiKeyVazia() {
        GroqService service = new GroqService("", BASE_URL);

        String original = "texto original";
        String result = service.enhanceText(original);

        assertEquals(original, result);
    }

    @Test
    void enhanceText_retornaTextoEnriquecido_quandoRespostaValida() {
        RestClient.Builder builder = RestClient.builder();
        MockRestServiceServer server = MockRestServiceServer.bindTo(builder)
                .ignoreExpectOrder(true)
                .build();
        RestClient client = builder.build();

        GroqService service = new GroqService("test-key", BASE_URL);
        ReflectionTestUtils.setField(service, "client", client);

        // JSON compatível com seu record GroqChatCompletionResponse
        String json = """
            {
              "choices": [
                {
                  "message": {
                    "role": "assistant",
                    "content": "Texto melhorado!"
                  }
                }
              ]
            }
            """;

        server.expect(once(), requestTo(BASE_URL))
                .andExpect(method(HttpMethod.POST))
                .andExpect(header(HttpHeaders.AUTHORIZATION, "Bearer test-key"))
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(content().string(containsString("Melhore esse texto")))
                .andRespond(withSuccess(json, MediaType.APPLICATION_JSON));

        String result = service.enhanceText("alguma descrição");

        server.verify();
        assertEquals("Texto melhorado!", result);
    }

    @Test
    void enhanceText_retornaOriginal_quandoChoicesVazio() {
        RestClient.Builder builder = RestClient.builder();
        MockRestServiceServer server = MockRestServiceServer.bindTo(builder).build();
        RestClient client = builder.build();

        GroqService service = new GroqService("test-key", BASE_URL);
        ReflectionTestUtils.setField(service, "client", client);

        String jsonSemChoices = """
            { "choices": [] }
            """;

        server.expect(requestTo(BASE_URL))
                .andExpect(method(HttpMethod.POST))
                .andRespond(withSuccess(jsonSemChoices, MediaType.APPLICATION_JSON));

        String original = "keep me";
        String result = service.enhanceText(original);

        server.verify();
        assertEquals(original, result);
    }



    @Test
    void enhanceText_retornaOriginal_quandoErroHttp() {
        RestClient.Builder builder = RestClient.builder();
        MockRestServiceServer server = MockRestServiceServer.bindTo(builder).build();
        RestClient client = builder.build();

        GroqService service = new GroqService("test-key", BASE_URL);
        ReflectionTestUtils.setField(service, "client", client);

        server.expect(requestTo(BASE_URL))
                .andExpect(method(HttpMethod.POST))
                .andRespond(withServerError());

        String original = "falha não deve quebrar";
        String result = service.enhanceText(original);

        server.verify();
        assertEquals(original, result);
    }
}

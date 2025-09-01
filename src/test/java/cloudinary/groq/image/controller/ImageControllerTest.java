package cloudinary.groq.image.controller;



import cloudinary.groq.image.service.ImageService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.multipart.MultipartFile;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(ImageController.class)
class ImageControllerTest {

    @Autowired
    MockMvc mockMvc;

    @MockBean
    ImageService imageService;

    @Autowired
    ObjectMapper objectMapper;

    private MockMultipartFile mockFile(String filename, byte[] bytes) {
        return new MockMultipartFile(
                "file",                   // nome do part
                filename,                 // filename
                "image/png",              // content-type do part
                bytes
        );
    }

    private MockMultipartFile mockMeta(String name, String type, String descrption) throws Exception {
        // atenção: a chave correta é "descrption" (sem 'i')
        String json = """
                {
                  "name": %s,
                  "type": %s,
                  "descrption": %s
                }
                """.formatted(
                objectMapper.writeValueAsString(name),
                objectMapper.writeValueAsString(type),
                objectMapper.writeValueAsString(descrption)
        );
        return new MockMultipartFile(
                "meta",                   // nome do part que o controller espera
                "meta.json",
                MediaType.APPLICATION_JSON_VALUE,
                json.getBytes()
        );
    }

    @Test
    void upload_deveRetornar202_eBodyOk_quandoTudoValido() throws Exception {
        String name = "foto-praia";
        String type = "landscape";
        String descr = "por do sol";
        byte[] bytes = "conteudo".getBytes();
        String url = "https://cdn.example.com/fotos/123.png";

        when(imageService.handleUpload(any(MultipartFile.class), eq(name), eq(type), eq(descr)))
                .thenReturn(url);

        var req = multipart("/api/images/upload")
                .file(mockFile("foto.png", bytes))
                .file(mockMeta(name, type, descr))
                .contentType(MediaType.MULTIPART_FORM_DATA);

        mockMvc.perform(req)
                .andExpect(status().isAccepted())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.status").value("OK"))
                .andExpect(jsonPath("$.url").value(url));

        // verifica args enviados para o serviço (inclusive conteúdo do arquivo)
        ArgumentCaptor<MultipartFile> fileCaptor = ArgumentCaptor.forClass(MultipartFile.class);
        verify(imageService, times(1))
                .handleUpload(fileCaptor.capture(), eq(name), eq(type), eq(descr));
        assertArrayEquals(bytes, fileCaptor.getValue().getBytes());
    }

    @Test
    void upload_deveRetornar400_quandoCamposDoMetaVazios() throws Exception {
        var req = multipart("/api/images/upload")
                .file(mockFile("foto.png", "x".getBytes()))
                .file(mockMeta("", "", ""))      // viola @NotBlank em name/type/descrption
                .contentType(MediaType.MULTIPART_FORM_DATA);

        mockMvc.perform(req)
                .andExpect(status().isBadRequest());

        verifyNoInteractions(imageService);
    }

}


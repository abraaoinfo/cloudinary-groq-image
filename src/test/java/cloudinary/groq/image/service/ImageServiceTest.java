package cloudinary.groq.image.service;

import cloudinary.groq.image.kafka.dto.ImageUploadedEvent;
import cloudinary.groq.image.kafka.producer.ImageEventProducer;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.multipart.MultipartFile;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ImageServiceTest {

    @Mock
    private CloudinaryService cloudinary;

    @Mock
    private ImageEventProducer producer;

    @Mock
    private MultipartFile file;

    @Captor
    private ArgumentCaptor<ImageUploadedEvent> eventCaptor;

    @Nested
    @DisplayName("handleUpload")
    class HandleUpload {

        @Test
        @DisplayName("deve fazer upload e publicar o evento com os dados corretos")
        void shouldUploadAndPublishEvent() {
            // arrange
            String nome = "foto-perfil";
            String tipo = "AVATAR";
            String descricao = "Foto principal do usuário";
            String expectedUrl = "https://cdn.example.com/foto.jpg";

            when(file.getSize()).thenReturn(1_234L);
            when(cloudinary.upload(file, nome)).thenReturn(expectedUrl);

            ImageService service = new ImageService(cloudinary, producer);

            // act
            String url = service.handleUpload(file, nome, tipo, descricao);

            // assert
            assertEquals(expectedUrl, url);

            // a) ordem das chamadas: primeiro upload, depois publish
            InOrder inOrder = inOrder(cloudinary, producer);
            inOrder.verify(cloudinary).upload(file, nome);
            inOrder.verify(producer).publish(any(ImageUploadedEvent.class));

            // b) conteúdo do evento publicado
            verify(producer).publish(eventCaptor.capture());
            ImageUploadedEvent event = eventCaptor.getValue();
            assertEquals(nome, event.nome());
            assertEquals(tipo, event.tipo());
            assertEquals(descricao, event.descricao());
            assertEquals(expectedUrl, event.url());

            // c) nenhuma outra interação inesperada
            verifyNoMoreInteractions(cloudinary, producer);
        }

        @Test
        @DisplayName("deve propagar RuntimeException se o upload falhar")
        void shouldThrowIfUploadFails() {
            // arrange
            String nome = "foto-perfil";
            when(cloudinary.upload(file, nome)).thenThrow(new RuntimeException("Falha no Cloudinary"));

            ImageService service = new ImageService(cloudinary, producer);

            // act + assert
            assertThatThrownBy(() -> service.handleUpload(file, nome, "AVATAR", "desc"))
                    .isInstanceOf(RuntimeException.class)
                    .hasMessageContaining("Falha ao processar upload da imagem")
                    .hasCauseInstanceOf(RuntimeException.class);

            // garante que não houve publish quando o upload falha
            verify(cloudinary).upload(file, nome);
            verifyNoInteractions(producer);
        }

        @Test
        @DisplayName("deve propagar RuntimeException se a publicação do evento falhar")
        void shouldThrowIfPublishFails() {
            // arrange
            String nome = "foto-perfil";
            String expectedUrl = "https://cdn.example.com/foto.jpg";
            when(cloudinary.upload(file, nome)).thenReturn(expectedUrl);
            doThrow(new RuntimeException("Kafka indisponível"))
                    .when(producer).publish(any(ImageUploadedEvent.class));

            ImageService service = new ImageService(cloudinary, producer);

            // act + assert
            assertThatThrownBy(() -> service.handleUpload(file, nome, "AVATAR", "desc"))
                    .isInstanceOf(RuntimeException.class)
                    .hasMessageContaining("Falha ao processar upload da imagem")
                    .hasCauseInstanceOf(RuntimeException.class);

            // upload ocorreu, publish tentou e falhou
            verify(cloudinary).upload(file, nome);
            verify(producer).publish(any(ImageUploadedEvent.class));
        }
    }
}

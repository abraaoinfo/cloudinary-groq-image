package cloudinary.groq.image.service;

import com.cloudinary.Cloudinary;
import com.cloudinary.Uploader;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyMap;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CloudinaryServiceTest {

    @Mock Cloudinary cloudinary;
    @Mock Uploader uploader;

    @InjectMocks
    CloudinaryService service;

    @Test
    void upload_deveRetornarUrl_quandoSucesso() throws Exception {
        // arrange
        byte[] bytes = "img".getBytes();
        MultipartFile file = mock(MultipartFile.class);
        when(file.isEmpty()).thenReturn(false);
        when(file.getSize()).thenReturn((long) bytes.length);
        when(file.getBytes()).thenReturn(bytes);

        when(cloudinary.uploader()).thenReturn(uploader);
        String expectedUrl = "https://res.cloudinary.com/demo/image/upload/abc123.jpg";
        when(uploader.upload(any(byte[].class), anyMap())).thenReturn(Map.of("secure_url", expectedUrl));

        // act
        String url = service.upload(file, "foto1");

        // assert
        assertEquals(expectedUrl, url);
        verify(cloudinary).uploader();
        verify(uploader).upload(any(byte[].class), anyMap());
        verify(file).getBytes();
    }

    @Test
    void upload_deveLancarIAE_quandoFileNull() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> service.upload(null, "foto1"));
        assertTrue(ex.getMessage().contains("Arquivo"));
        // sem stubs aqui
    }

    @Test
    void upload_deveLancarIAE_quandoFileVazio() {
        MultipartFile file = mock(MultipartFile.class);
        when(file.isEmpty()).thenReturn(true);

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> service.upload(file, "foto1"));
        assertTrue(ex.getMessage().contains("Arquivo"));
        verify(file).isEmpty();
        // sem stubs aqui
    }

    @Test
    void upload_deveLancarIAE_quandoFilenameVazio() {
        MultipartFile file = mock(MultipartFile.class);
        when(file.isEmpty()).thenReturn(false);

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> service.upload(file, " "));
        assertTrue(ex.getMessage().contains("Nome do arquivo"));
        // sem stubs aqui
    }

    @Test
    void upload_deveLancarIllegalState_quandoNaoVierSecureUrl() throws Exception {
        byte[] bytes = "img".getBytes();
        MultipartFile file = mock(MultipartFile.class);
        when(file.isEmpty()).thenReturn(false);
        when(file.getSize()).thenReturn((long) bytes.length);
        when(file.getBytes()).thenReturn(bytes);

        when(cloudinary.uploader()).thenReturn(uploader);
        when(uploader.upload(any(byte[].class), anyMap())).thenReturn(Map.of());

        assertThrows(RuntimeException.class, () -> service.upload(file, "foto1"));
    }

    @Test
    void upload_deveEncapsularErrosEmRuntime_quandoCloudinaryFalhar() throws Exception {
        byte[] bytes = "img".getBytes();
        MultipartFile file = mock(MultipartFile.class);
        when(file.isEmpty()).thenReturn(false);
        when(file.getSize()).thenReturn((long) bytes.length);
        when(file.getBytes()).thenReturn(bytes);

        when(cloudinary.uploader()).thenReturn(uploader);
        when(uploader.upload(any(byte[].class), anyMap())).thenThrow(new IOException("boom"));

        RuntimeException ex = assertThrows(RuntimeException.class,
                () -> service.upload(file, "foto1"));
        assertTrue(ex.getMessage().contains("Erro ao enviar arquivo para Cloudinary"));
        assertNotNull(ex.getCause());
    }
}

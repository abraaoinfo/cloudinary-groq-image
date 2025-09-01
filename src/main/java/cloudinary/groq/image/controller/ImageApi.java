package cloudinary.groq.image.controller;

import cloudinary.groq.image.controller.ImageController.ImageUploadMeta;
import cloudinary.groq.image.controller.ImageController.UploadResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.multipart.MultipartFile;

@Tag(name = "Images", description = "Operações de upload de imagens")
public interface ImageApi {

    @Operation(
            summary = "Faz upload da imagem",
            description = """
            Recebe um arquivo (file) e metadados (meta) como JSON no multipart/form-data,
            publica evento no Kafka e retorna a URL no Cloudinary.
            """
    )
    ResponseEntity<UploadResponse> upload(
            @RequestPart("file") MultipartFile file,
            @RequestPart("meta") @Valid ImageUploadMeta meta
    ) throws Exception;
}
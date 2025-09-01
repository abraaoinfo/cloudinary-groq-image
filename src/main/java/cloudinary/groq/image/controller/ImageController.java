package cloudinary.groq.image.controller;


import cloudinary.groq.image.service.ImageService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/images")
@RequiredArgsConstructor
@Validated
public class ImageController implements ImageApi {

    private final ImageService service;
    @PostMapping(value = "/upload", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<UploadResponse> upload(@RequestPart("file") MultipartFile file, @RequestPart("meta")
     @Valid ImageUploadMeta meta) {
        String url = service.handleUpload(file, meta.name(), meta.type(), meta.descrption());
        return ResponseEntity.accepted().body(new UploadResponse("OK", url));
    }

    public record UploadResponse(String status, String url) {
    }

    public record ImageUploadMeta(@NotBlank String name, @NotBlank String type, @NotBlank String descrption) {
    }
}




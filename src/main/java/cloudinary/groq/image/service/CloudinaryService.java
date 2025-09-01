package cloudinary.groq.image.service;

import com.cloudinary.Cloudinary;
import com.cloudinary.utils.ObjectUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.util.Map;

@Service
@RequiredArgsConstructor
@Slf4j
public class CloudinaryService {

    private final Cloudinary cloudinary;

    public String upload(MultipartFile file, String filename) {
        if (file == null || file.isEmpty())
            throw new IllegalArgumentException("Arquivo não pode ser vazio");
        if (filename == null || filename.isBlank())
            throw new IllegalArgumentException("Nome do arquivo não pode ser vazio");

        try {
            log.debug("Upload Cloudinary iniciado: filename={}, size={} bytes", filename, file.getSize());

            Map<?, ?> result = cloudinary.uploader().upload(file.getBytes(), ObjectUtils.asMap(
                    "public_id", filename,
                    "overwrite", true,
                    "resource_type", "image"
            ));

            String url = (String) result.get("secure_url");
            if (url == null || url.isBlank())
                throw new IllegalStateException("URL do Cloudinary ausente");

            log.info("Upload Cloudinary concluído: filename={}, url={}", filename, url);
            return url;

        } catch (Exception e) {
            log.error("Falha no upload Cloudinary: {}", e.getMessage(), e);
            throw new RuntimeException("Erro ao enviar arquivo para Cloudinary", e);
        }
    }
}

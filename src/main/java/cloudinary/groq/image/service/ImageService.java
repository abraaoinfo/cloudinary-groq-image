package cloudinary.groq.image.service;



import cloudinary.groq.image.kafka.dto.ImageUploadedEvent;
import cloudinary.groq.image.kafka.producer.ImageEventProducer;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

@Service
@Slf4j
public class ImageService {

    private final CloudinaryService cloudinary;
    private final ImageEventProducer producer;

    public ImageService(CloudinaryService cloudinary, ImageEventProducer producer) {
        this.cloudinary = cloudinary;
        this.producer = producer;
    }

    public String handleUpload(MultipartFile file, String nome, String tipo, String descricao) {
        try {
            log.debug("Iniciando upload: nome={}, tipo={}, size={} bytes", nome, tipo, file.getSize());
            var url = cloudinary.upload(file, nome);

            producer.publish(new ImageUploadedEvent(nome, tipo, descricao, url));
            log.info("Upload concluído e evento publicado: nome={}, url={}", nome, url);

            return url;
        } catch (Exception e) {
            log.error("Erro ao processar upload: nome={}, err={}", nome, e.getMessage(), e);
            throw new RuntimeException("Falha ao processar upload da imagem", e);
        }
    }
}

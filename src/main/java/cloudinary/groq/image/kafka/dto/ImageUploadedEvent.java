package cloudinary.groq.image.kafka.dto;


public record ImageUploadedEvent(String nome, String tipo, String descricao, String url) {}

package cloudinary.groq.image.exception.dto;

import lombok.Builder;

public record ApiError(
        int status,
        String error,
        String message,
        String path
) {
    @Builder
    public ApiError {
    }
}
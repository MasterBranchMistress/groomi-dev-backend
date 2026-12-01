package org.groomi.groomidevbackend.shared_packages.aws.services;

import lombok.RequiredArgsConstructor;
import org.groomi.groomidevbackend.shared_packages.aws.dto.UploadProfilePhotoRequest;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;
import org.springframework.beans.factory.annotation.Value;

import java.io.IOException;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class S3StorageService {

    private final S3Client s3Client;

    @Value("${aws.s3.bucket-name}")
    private String bucketName;

    public String uploadFile(UploadProfilePhotoRequest request) {

        try {
            String contentType = request.getFile().getContentType();

            if (contentType == null ||
                    !List.of("image/jpeg", "image/png", "image/webp")
                            .contains(contentType)) {
                throw new IllegalArgumentException("Unsupported image type");
            }

            String extension = switch (contentType) {
                case "image/jpeg" -> ".jpg";
                case "image/png" -> ".png";
                case "image/webp" -> ".webp";
                default -> throw new IllegalArgumentException("Unsupported image type");
            };

            String key = request.getFolder() + "/" + UUID.randomUUID() + extension;
            String region = "us-east-2";
            String url = "https://" + bucketName
                    + ".s3." + region + ".amazonaws.com/"
                    + key;

            PutObjectRequest objectRequest = PutObjectRequest.builder()
                    .bucket(bucketName)
                    .key(key)
                    .contentType(contentType)
                    .build();

            s3Client.putObject(
                    objectRequest,
                    RequestBody.fromBytes(request.getFile().getBytes())
            );

            return url;

        } catch (IOException e) {
            throw new RuntimeException("Failed to read uploaded file", e);
        }
    }
}

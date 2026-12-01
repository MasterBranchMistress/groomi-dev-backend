package org.groomi.groomidevbackend.shared_packages.aws.dto;
import lombok.Data;
import org.springframework.web.multipart.MultipartFile;

@Data
public class UploadProfilePhotoRequest {
    MultipartFile file;
    String folder;
}

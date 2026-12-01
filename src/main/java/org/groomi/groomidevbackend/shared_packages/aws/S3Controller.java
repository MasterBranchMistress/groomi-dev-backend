package org.groomi.groomidevbackend.shared_packages.aws;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.groomi.groomidevbackend.shared_packages.aws.dto.UploadProfilePhotoRequest;
import org.groomi.groomidevbackend.shared_packages.aws.dto.UploadProfilePhotoResponse;
import org.groomi.groomidevbackend.shared_packages.aws.services.S3StorageService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/media")
@RequiredArgsConstructor
public class S3Controller {

    private final S3StorageService storageService;

    @PostMapping("/upload-photo")
    public ResponseEntity<UploadProfilePhotoResponse> uploadImage(
            @Valid @ModelAttribute UploadProfilePhotoRequest request
    ) {

        String key = storageService.uploadFile(request);

        return ResponseEntity.ok(
                new UploadProfilePhotoResponse("photo uploaded", key)
        );
    }
}

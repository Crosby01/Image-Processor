
package com.example.image.controller;

import com.example.image.util.WatermarkPreset;

import com.example.image.dto.ImageResponse;
import com.example.image.entity.Image;
import com.example.image.service.ImageProcessingService;
import com.example.image.service.ImageService;

import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

@RestController
@RequestMapping("/api/images")
public class ImageController {

        private final ImageService imageService;
        private final ImageProcessingService imageProcessingService;

        public ImageController(
                        ImageService imageService,
                        ImageProcessingService imageProcessingService) {

                this.imageService = imageService;
                this.imageProcessingService = imageProcessingService;
        }

        @PostMapping("/upload")
        public ResponseEntity<ImageResponse> uploadImage(
                        @RequestParam("file") MultipartFile file,
                        Authentication authentication) throws IOException {

                Image image = imageService.uploadImage(
                                file,
                                authentication.getName());

                ImageResponse response = new ImageResponse(
                                image.getId(),
                                image.getOriginalFilename(),
                                image.getContentType(),
                                image.getSize(),
                                image.getCreatedAt());

                return ResponseEntity.status(HttpStatus.CREATED).body(response);
        }

        @GetMapping
        public ResponseEntity<List<ImageResponse>> getUserImages(
                        @RequestParam String email) {

                List<ImageResponse> images = imageService.getUserImages(email);

                return ResponseEntity.ok(images);
        }

        @GetMapping("/{id}")
        public ResponseEntity<byte[]> getImage(
                        @PathVariable Long id,
                        @RequestParam String email) {

                Image image = imageService.getImageMetadata(id, email);
                byte[] imageData = imageService.getImage(id, email);

                return ResponseEntity.ok()
                                .contentType(MediaType.parseMediaType(
                                                image.getContentType()))
                                .body(imageData);
        }

        @GetMapping("/{id}/resize")
        public ResponseEntity<byte[]> resizeImage(
                        @PathVariable Long id,
                        @RequestParam String email,
                        @RequestParam int width,
                        @RequestParam int height) throws IOException {

                Image image = imageService.getImageMetadata(id, email);
                byte[] originalImage = imageService.getImage(id, email);

                byte[] resizedImage = imageProcessingService.resize(
                                originalImage,
                                width,
                                height);

                return ResponseEntity.ok()
                                .contentType(MediaType.parseMediaType(
                                                image.getContentType()))
                                .body(resizedImage);
        }


@GetMapping("/{id}/crop")
public ResponseEntity<byte[]> cropImage(
                @PathVariable Long id,
                @RequestParam String email,
                @RequestParam int x,
                @RequestParam int y,
                @RequestParam int width,
                @RequestParam int height) throws IOException {

        Image image = imageService.getImageMetadata(id, email);

        byte[] originalImage = imageService.getImage(id, email);

        byte[] croppedImage = imageProcessingService.crop(
                        originalImage,
                        x,
                        y,
                        width,
                        height);

        return ResponseEntity.ok()
                        .contentType(MediaType.parseMediaType(
                                        image.getContentType()))
                        .body(croppedImage);
}

@GetMapping("/{id}/rotate")
public ResponseEntity<byte[]> rotateImage(
                @PathVariable Long id,
                @RequestParam String email,
                @RequestParam int angle) throws IOException {

        Image image = imageService.getImageMetadata(id, email);

        byte[] originalImage = imageService.getImage(id, email);

        byte[] rotatedImage = imageProcessingService.rotate(
                        originalImage,
                        angle);

        return ResponseEntity.ok()
                        .contentType(MediaType.parseMediaType(
                                        image.getContentType()))
                        .body(rotatedImage);
}

@GetMapping("/{id}/compress")
public ResponseEntity<byte[]> compressImage(
                @PathVariable Long id,
                @RequestParam String email,
                @RequestParam float quality) throws IOException {

        Image image = imageService.getImageMetadata(id, email);

        byte[] originalImage = imageService.getImage(id, email);

        byte[] compressedImage = imageProcessingService.compress(
                        originalImage,
                        quality);

        return ResponseEntity.ok()
                        .contentType(MediaType.IMAGE_JPEG)
                        .body(compressedImage);
}

@GetMapping("/{id}/convert")
public ResponseEntity<byte[]> convertImage(
                @PathVariable Long id,
                @RequestParam String email,
                @RequestParam String format) throws IOException {

        Image image = imageService.getImageMetadata(id, email);

        byte[] originalImage = imageService.getImage(id, email);

        byte[] convertedImage = imageProcessingService.convertFormat(
                        originalImage,
                        format);

        String contentType = switch (format.toLowerCase()) {
                case "jpg", "jpeg" -> "image/jpeg";
                case "png" -> "image/png";
                case "gif" -> "image/gif";
                case "bmp" -> "image/bmp";
                default -> throw new IllegalArgumentException(
                                "Unsupported image format");
        };

        return ResponseEntity.ok()
                        .contentType(MediaType.parseMediaType(contentType))
                        .body(convertedImage);
}

@GetMapping("/{id}/flip")
public ResponseEntity<byte[]> flipImage(
                @PathVariable Long id,
                @RequestParam String email,
                @RequestParam String direction) throws IOException {

        Image image = imageService.getImageMetadata(id, email);
        byte[] originalImage = imageService.getImage(id, email);

        byte[] flippedImage = imageProcessingService.flip(
                        originalImage, direction);

        return ResponseEntity.ok()
                        .contentType(MediaType.parseMediaType(
                                        image.getContentType()))
                        .body(flippedImage);
}

@GetMapping("/{id}/watermark")
public ResponseEntity<byte[]> watermarkImage(
                @PathVariable Long id,
                @RequestParam String email,
                @RequestParam WatermarkPreset preset) throws IOException {

        Image image = imageService.getImageMetadata(id, email);
        byte[] originalImage = imageService.getImage(id, email);

        byte[] watermarkedImage = imageProcessingService.addWatermark(
                        originalImage,
                        preset);

        return ResponseEntity.ok()
                        .contentType(MediaType.IMAGE_PNG)
                        .body(watermarkedImage);
}

@GetMapping("/{id}/watermark/custom")
public ResponseEntity<byte[]> customWatermark(
                @PathVariable Long id,
                @RequestParam String email,
                @RequestParam String text) throws IOException {

        Image image = imageService.getImageMetadata(id, email);
        byte[] originalImage = imageService.getImage(id, email);

        byte[] watermarkedImage = imageProcessingService.addCustomWatermark(
                        originalImage,
                        text);

        return ResponseEntity.ok()
                        .contentType(MediaType.IMAGE_PNG)
                        .body(watermarkedImage);
}

}

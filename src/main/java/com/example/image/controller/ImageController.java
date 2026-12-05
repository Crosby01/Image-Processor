
package com.example.image.controller;

import com.example.image.dto.ImageMetadataResponse;
import com.example.image.dto.ImageResponse;
import com.example.image.entity.Image;
import com.example.image.service.ImageProcessingService;
import com.example.image.service.ImageService;
import com.example.image.util.ImageFilter;
import com.example.image.util.WatermarkPreset;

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
                                file, authentication.getName());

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
                        Authentication authentication) {

                return ResponseEntity.ok(
                                imageService.getUserImages(authentication.getName()));
        }

        @GetMapping("/{id}")
        public ResponseEntity<byte[]> getImage(
                        @PathVariable Long id,
                        Authentication authentication) {

                String email = authentication.getName();

                Image image = imageService.getImageMetadata(id, email);
                byte[] imageData = imageService.getImage(id, email);

                return ResponseEntity.ok()
                                .contentType(MediaType.parseMediaType(image.getContentType()))
                                .body(imageData);
        }

        @GetMapping("/{id}/resize")
        public ResponseEntity<byte[]> resizeImage(
                        @PathVariable Long id,
                        @RequestParam int width,
                        @RequestParam int height,
                        Authentication authentication) throws IOException {

                String email = authentication.getName();

                Image image = imageService.getImageMetadata(id, email);
                byte[] result = imageProcessingService.resize(
                                imageService.getImage(id, email), width, height);

                return ResponseEntity.ok()
                                .contentType(MediaType.parseMediaType(image.getContentType()))
                                .body(result);
        }

        @GetMapping("/{id}/crop")
        public ResponseEntity<byte[]> cropImage(
                        @PathVariable Long id,
                        @RequestParam int x,
                        @RequestParam int y,
                        @RequestParam int width,
                        @RequestParam int height,
                        Authentication authentication) throws IOException {

                String email = authentication.getName();

                Image image = imageService.getImageMetadata(id, email);
                byte[] result = imageProcessingService.crop(
                                imageService.getImage(id, email), x, y, width, height);

                return ResponseEntity.ok()
                                .contentType(MediaType.parseMediaType(image.getContentType()))
                                .body(result);
        }

        @GetMapping("/{id}/rotate")
        public ResponseEntity<byte[]> rotateImage(
                        @PathVariable Long id,
                        @RequestParam int angle,
                        Authentication authentication) throws IOException {

                String email = authentication.getName();

                Image image = imageService.getImageMetadata(id, email);
                byte[] result = imageProcessingService.rotate(
                                imageService.getImage(id, email), angle);

                return ResponseEntity.ok()
                                .contentType(MediaType.parseMediaType(image.getContentType()))
                                .body(result);
        }

        @GetMapping("/{id}/compress")
        public ResponseEntity<byte[]> compressImage(
                        @PathVariable Long id,
                        @RequestParam float quality,
                        Authentication authentication) throws IOException {

                String email = authentication.getName();

                imageService.getImageMetadata(id, email);
                byte[] result = imageProcessingService.compress(
                                imageService.getImage(id, email), quality);

                return ResponseEntity.ok()
                                .contentType(MediaType.IMAGE_JPEG)
                                .body(result);
        }

        @GetMapping("/{id}/convert")
        public ResponseEntity<byte[]> convertImage(
                        @PathVariable Long id,
                        @RequestParam String format,
                        Authentication authentication) throws IOException {

                String email = authentication.getName();

                imageService.getImageMetadata(id, email);
                byte[] result = imageProcessingService.convertFormat(
                                imageService.getImage(id, email), format);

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
                                .body(result);
        }

        @GetMapping("/{id}/flip")
        public ResponseEntity<byte[]> flipImage(
                        @PathVariable Long id,
                        @RequestParam String direction,
                        Authentication authentication) throws IOException {

                String email = authentication.getName();

                Image image = imageService.getImageMetadata(id, email);
                byte[] result = imageProcessingService.flip(
                                imageService.getImage(id, email), direction);

                return ResponseEntity.ok()
                                .contentType(MediaType.parseMediaType(image.getContentType()))
                                .body(result);
        }

        @GetMapping("/{id}/watermark")
        public ResponseEntity<byte[]> watermarkImage(
                        @PathVariable Long id,
                        @RequestParam WatermarkPreset preset,
                        Authentication authentication) throws IOException {

                String email = authentication.getName();

                imageService.getImageMetadata(id, email);
                byte[] result = imageProcessingService.addWatermark(
                                imageService.getImage(id, email), preset);

                return ResponseEntity.ok()
                                .contentType(MediaType.IMAGE_PNG)
                                .body(result);
        }

        @GetMapping("/{id}/watermark/custom")
        public ResponseEntity<byte[]> customWatermark(
                        @PathVariable Long id,
                        @RequestParam String text,
                        Authentication authentication) throws IOException {

                String email = authentication.getName();

                imageService.getImageMetadata(id, email);
                byte[] result = imageProcessingService.addCustomWatermark(
                                imageService.getImage(id, email), text);

                return ResponseEntity.ok()
                                .contentType(MediaType.IMAGE_PNG)
                                .body(result);
        }

        @GetMapping("/{id}/filter")
        public ResponseEntity<byte[]> filterImage(
                        @PathVariable Long id,
                        @RequestParam ImageFilter type,
                        Authentication authentication) throws IOException {

                String email = authentication.getName();

                imageService.getImageMetadata(id, email);
                byte[] result = imageProcessingService.applyFilter(
                                imageService.getImage(id, email), type);

                return ResponseEntity.ok()
                                .contentType(MediaType.IMAGE_PNG)
                                .body(result);
        }

        @GetMapping("/{id}/metadata")
        public ResponseEntity<ImageMetadataResponse> getImageMetadataDetails(
                        @PathVariable Long id,
                        Authentication authentication) throws IOException {

                ImageMetadataResponse metadata = imageService.getImageMetadataDetails(
                                id, authentication.getName());

                return ResponseEntity.ok(metadata);
        }
}

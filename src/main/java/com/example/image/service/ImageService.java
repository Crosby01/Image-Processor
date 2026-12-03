
package com.example.image.service;

import com.example.image.dto.ImageMetadataResponse;
import com.example.image.dto.ImageResponse;
import com.example.image.entity.Image;
import com.example.image.entity.User;
import com.example.image.repository.ImageRepository;
import com.example.image.repository.UserRepository;
import com.example.image.storage.SupabaseStorageService;

import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.util.List;

@Service
public class ImageService {

        private final ImageRepository imageRepository;
        private final UserRepository userRepository;
        private final SupabaseStorageService storageService;

        public ImageService(
                        ImageRepository imageRepository,
                        UserRepository userRepository,
                        SupabaseStorageService storageService) {

                this.imageRepository = imageRepository;
                this.userRepository = userRepository;
                this.storageService = storageService;
        }

        public Image uploadImage(MultipartFile file, String userEmail)
                        throws IOException {

                if (file == null || file.isEmpty()) {
                        throw new IllegalArgumentException("Image file cannot be empty");
                }

                if (file.getContentType() == null ||
                                !file.getContentType().startsWith("image/")) {
                        throw new IllegalArgumentException("Only image files are allowed");
                }

                User user = userRepository.findByEmail(userEmail)
                                .orElseThrow(() -> new IllegalArgumentException("User not found"));

                // Upload original image to Supabase and obtain its storage key.
                String storageKey = storageService.upload(file);

                // Save image metadata in PostgreSQL.
                Image image = new Image();
                image.setOriginalFilename(file.getOriginalFilename());
                image.setStorageKey(storageKey);
                image.setContentType(file.getContentType());
                image.setSize(file.getSize());
                image.setUser(user);

                return imageRepository.save(image);
        }

        public List<ImageResponse> getUserImages(String userEmail) {

                User user = userRepository.findByEmail(userEmail)
                                .orElseThrow(() -> new IllegalArgumentException("User not found"));

                return imageRepository.findByUser(user)
                                .stream()
                                .map(image -> new ImageResponse(
                                                image.getId(),
                                                image.getOriginalFilename(),
                                                image.getContentType(),
                                                image.getSize(),
                                                image.getCreatedAt()))
                                .toList();
        }

        public byte[] getImage(Long imageId, String userEmail) {

                Image image = getImageMetadata(imageId, userEmail);

                return storageService.download(image.getStorageKey());
        }

        public Image getImageMetadata(Long imageId, String userEmail) {

                User user = userRepository.findByEmail(userEmail)
                                .orElseThrow(() -> new IllegalArgumentException("User not found"));

                return imageRepository.findByIdAndUser(imageId, user)
                                .orElseThrow(() -> new IllegalArgumentException("Image not found"));
        }

        public ImageMetadataResponse getImageMetadataDetails(
                        Long imageId,
                        String userEmail) throws IOException {

                Image image = getImageMetadata(imageId, userEmail);
                byte[] imageData = storageService.download(image.getStorageKey());

                BufferedImage bufferedImage = ImageIO.read(
                                new ByteArrayInputStream(imageData));

                if (bufferedImage == null) {
                        throw new IllegalArgumentException("Unable to read image");
                }

                String format = image.getContentType()
                                .substring(image.getContentType().lastIndexOf("/") + 1);

                if (format.equalsIgnoreCase("jpeg")) {
                        format = "jpg";
                }

                return new ImageMetadataResponse(
                                image.getId(),
                                image.getOriginalFilename(),
                                image.getContentType(),
                                image.getSize(),
                                bufferedImage.getWidth(),
                                bufferedImage.getHeight(),
                                format,
                                image.getCreatedAt());
        }
}

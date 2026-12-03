
package com.example.image.service;

import com.example.image.util.WatermarkPreset;

import net.coobird.thumbnailator.Thumbnails;
import net.coobird.thumbnailator.filters.Flip;

import org.springframework.stereotype.Service;

import javax.imageio.ImageIO;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;

@Service
public class ImageProcessingService {

    public byte[] resize(byte[] originalImage, int width, int height)
            throws IOException {

        if (originalImage == null || originalImage.length == 0) {
            throw new IllegalArgumentException("Image cannot be empty");
        }

        if (width <= 0 || height <= 0) {
            throw new IllegalArgumentException(
                    "Width and height must be greater than zero");
        }

        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();

        Thumbnails.of(new ByteArrayInputStream(originalImage))
                .size(width, height)
                .toOutputStream(outputStream);

        return outputStream.toByteArray();
    }

    public byte[] crop(
            byte[] originalImage,
            int x,
            int y,
            int width,
            int height) throws IOException {

        if (originalImage == null || originalImage.length == 0) {
            throw new IllegalArgumentException("Image cannot be empty");
        }

        if (x < 0 || y < 0 || width <= 0 || height <= 0) {
            throw new IllegalArgumentException("Invalid crop dimensions");
        }

        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();

        Thumbnails.of(new ByteArrayInputStream(originalImage))
                .sourceRegion(x, y, width, height)
                .size(width, height)
                .keepAspectRatio(false)
                .toOutputStream(outputStream);

        return outputStream.toByteArray();
    }

    public byte[] rotate(byte[] originalImage, int angle)
            throws IOException {

        if (originalImage == null || originalImage.length == 0) {
            throw new IllegalArgumentException("Image cannot be empty");
        }

        if (angle != 90 && angle != 180 && angle != 270) {
            throw new IllegalArgumentException(
                    "Angle must be 90, 180, or 270 degrees");
        }

        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();

        Thumbnails.of(new ByteArrayInputStream(originalImage))
                .rotate(angle)
                .scale(1.0)
                .toOutputStream(outputStream);

        return outputStream.toByteArray();
    }

    public byte[] compress(byte[] originalImage, float quality)
            throws IOException {

        if (originalImage == null || originalImage.length == 0) {
            throw new IllegalArgumentException("Image cannot be empty");
        }

        if (quality <= 0 || quality > 1) {
            throw new IllegalArgumentException(
                    "Quality must be between 0.1 and 1.0");
        }

        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();

        Thumbnails.of(new ByteArrayInputStream(originalImage))
                .scale(1.0)
                .outputFormat("jpg")
                .outputQuality(quality)
                .toOutputStream(outputStream);

        return outputStream.toByteArray();
    }

    public byte[] convertFormat(byte[] originalImage, String format)
            throws IOException {

        if (originalImage == null || originalImage.length == 0) {
            throw new IllegalArgumentException("Image cannot be empty");
        }

        if (format == null || format.isBlank()) {
            throw new IllegalArgumentException("Format cannot be empty");
        }

        String outputFormat = format.toLowerCase();

        if (outputFormat.equals("jpeg")) {
            outputFormat = "jpg";
        }

        if (!outputFormat.equals("jpg")
                && !outputFormat.equals("png")
                && !outputFormat.equals("gif")
                && !outputFormat.equals("bmp")) {

            throw new IllegalArgumentException(
                    "Supported formats: jpg, png, gif, bmp");
        }

        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();

        Thumbnails.of(new ByteArrayInputStream(originalImage))
                .scale(1.0)
                .outputFormat(outputFormat)
                .toOutputStream(outputStream);

        return outputStream.toByteArray();
    }

    public byte[] flip(byte[] originalImage, String direction)
            throws IOException {

        if (originalImage == null || originalImage.length == 0) {
            throw new IllegalArgumentException("Image cannot be empty");
        }

        if (direction == null || direction.isBlank()) {
            throw new IllegalArgumentException(
                    "Flip direction cannot be empty");
        }

        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();

        var thumbnail = Thumbnails.of(
                new ByteArrayInputStream(originalImage));

        switch (direction.toLowerCase()) {
            case "horizontal" ->
                thumbnail.addFilter(Flip.HORIZONTAL);

            case "vertical" ->
                thumbnail.addFilter(Flip.VERTICAL);

            default -> throw new IllegalArgumentException(
                    "Direction must be horizontal or vertical");
        }

        thumbnail.scale(1.0)
                .toOutputStream(outputStream);

        return outputStream.toByteArray();
    }

    // Preset watermark
    public byte[] addWatermark(
            byte[] originalImage,
            WatermarkPreset preset) throws IOException {

        if (preset == null) {
            throw new IllegalArgumentException(
                    "Watermark preset is required");
        }

        return addCustomWatermark(originalImage, preset.name());
    }

    // Custom watermark
    public byte[] addCustomWatermark(
            byte[] originalImage,
            String watermarkText) throws IOException {

        if (originalImage == null || originalImage.length == 0) {
            throw new IllegalArgumentException("Image cannot be empty");
        }

        if (watermarkText == null || watermarkText.isBlank()) {
            throw new IllegalArgumentException(
                    "Watermark text cannot be empty");
        }

        if (watermarkText.length() > 100) {
            throw new IllegalArgumentException(
                    "Watermark text cannot exceed 100 characters");
        }

        BufferedImage original = ImageIO.read(
                new ByteArrayInputStream(originalImage));

        if (original == null) {
            throw new IllegalArgumentException("Invalid image");
        }

        BufferedImage watermarked = new BufferedImage(
                original.getWidth(),
                original.getHeight(),
                BufferedImage.TYPE_INT_ARGB);

        Graphics2D graphics = watermarked.createGraphics();

        try {
            graphics.drawImage(original, 0, 0, null);

            graphics.setColor(new Color(255, 0, 0, 100));

            int fontSize = Math.max(40, original.getWidth() / 8);

            graphics.setFont(new Font(
                    "Arial",
                    Font.BOLD,
                    fontSize));

            int textWidth = graphics.getFontMetrics()
                    .stringWidth(watermarkText);

            int textHeight = graphics.getFontMetrics().getHeight();

            int x = (original.getWidth() - textWidth) / 2;
            int y = (original.getHeight() + textHeight) / 2;

            graphics.rotate(
                    Math.toRadians(-35),
                    original.getWidth() / 2.0,
                    original.getHeight() / 2.0);

            graphics.drawString(watermarkText, x, y);

        } finally {
            graphics.dispose();
        }

        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();

        ImageIO.write(watermarked, "png", outputStream);

        return outputStream.toByteArray();
    }
}
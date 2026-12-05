
package com.example.image.service;

import com.example.image.util.ImageFilter;
import com.example.image.util.WatermarkPreset;
import org.junit.jupiter.api.Test;

import javax.imageio.ImageIO;
import java.awt.Color;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;

import static org.junit.jupiter.api.Assertions.*;

class ImageProcessingServiceTest {

    private final ImageProcessingService service = new ImageProcessingService();

    // Creates a generated test image.
    private byte[] createImage(int width, int height, Color color)
            throws Exception {

        BufferedImage image = new BufferedImage(
                width, height, BufferedImage.TYPE_INT_RGB);

        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                image.setRGB(x, y, color.getRGB());
            }
        }

        ByteArrayOutputStream output = new ByteArrayOutputStream();
        ImageIO.write(image, "png", output);

        return output.toByteArray();
    }

    // Converts returned bytes back into an image for inspection.
    private BufferedImage decode(byte[] bytes) throws Exception {
        return ImageIO.read(new ByteArrayInputStream(bytes));
    }

    // 1. RESIZE

    @Test
    void testResizeImage() throws Exception {
        byte[] original = createImage(100, 80, Color.BLUE);

        byte[] result = service.resize(original, 50, 50);

        BufferedImage image = decode(result);

        assertNotNull(image);
        assertEquals(50, image.getWidth());
        assertEquals(40, image.getHeight());
    }

    @Test
    void testResizeRejectsInvalidDimensions() throws Exception {
        byte[] original = createImage(100, 80, Color.BLUE);

        assertThrows(IllegalArgumentException.class,
                () -> service.resize(original, 0, 50));
    }

    // 2. CROP

    @Test
    void testCropImage() throws Exception {
        byte[] original = createImage(100, 80, Color.BLUE);

        byte[] result = service.crop(original, 10, 10, 30, 20);

        BufferedImage image = decode(result);

        assertNotNull(image);
        assertEquals(30, image.getWidth());
        assertEquals(20, image.getHeight());
    }

    @Test
    void testCropRejectsInvalidDimensions() throws Exception {
        byte[] original = createImage(100, 80, Color.BLUE);

        assertThrows(IllegalArgumentException.class,
                () -> service.crop(original, -1, 0, 30, 20));
    }

    // 3. ROTATE

    @Test
    void testRotateImage() throws Exception {
        byte[] original = createImage(100, 80, Color.BLUE);

        byte[] result = service.rotate(original, 90);

        BufferedImage image = decode(result);

        assertNotNull(image);
        assertEquals(80, image.getWidth());
        assertEquals(100, image.getHeight());
    }

    @Test
    void testRotateRejectsInvalidAngle() throws Exception {
        byte[] original = createImage(100, 80, Color.BLUE);

        assertThrows(IllegalArgumentException.class,
                () -> service.rotate(original, 45));
    }

    // 4. COMPRESS

    @Test
    void testCompressImage() throws Exception {
        byte[] original = createImage(100, 80, Color.BLUE);

        byte[] result = service.compress(original, 0.7f);

        BufferedImage image = decode(result);

        assertNotNull(image);
        assertEquals(100, image.getWidth());
        assertEquals(80, image.getHeight());

        // JPEG signature.
        assertEquals((byte) 0xFF, result[0]);
        assertEquals((byte) 0xD8, result[1]);
    }

    @Test
    void testCompressRejectsInvalidQuality() throws Exception {
        byte[] original = createImage(100, 80, Color.BLUE);

        assertThrows(IllegalArgumentException.class,
                () -> service.compress(original, 0));
    }

    // 5. FORMAT CONVERSION

    @Test
    void testConvertToJpeg() throws Exception {
        byte[] original = createImage(100, 80, Color.BLUE);

        byte[] result = service.convertFormat(original, "jpeg");

        BufferedImage image = decode(result);

        assertNotNull(image);
        assertEquals(100, image.getWidth());
        assertEquals(80, image.getHeight());
        assertEquals((byte) 0xFF, result[0]);
        assertEquals((byte) 0xD8, result[1]);
    }

    @Test
    void testConvertToBmp() throws Exception {
        byte[] original = createImage(100, 80, Color.BLUE);

        byte[] result = service.convertFormat(original, "bmp");

        BufferedImage image = decode(result);

        assertNotNull(image);
        assertEquals(100, image.getWidth());
        assertEquals(80, image.getHeight());
        assertEquals('B', (char) result[0]);
        assertEquals('M', (char) result[1]);
    }

    @Test
    void testConvertRejectsUnsupportedFormat() throws Exception {
        byte[] original = createImage(100, 80, Color.BLUE);

        assertThrows(IllegalArgumentException.class,
                () -> service.convertFormat(original, "webp"));
    }

    // 6. FLIP

    @Test
    void testHorizontalFlip() throws Exception {
        BufferedImage source = new BufferedImage(
                2, 1, BufferedImage.TYPE_INT_RGB);

        source.setRGB(0, 0, Color.RED.getRGB());
        source.setRGB(1, 0, Color.BLUE.getRGB());

        ByteArrayOutputStream output = new ByteArrayOutputStream();
        ImageIO.write(source, "png", output);

        byte[] result = service.flip(output.toByteArray(), "horizontal");

        BufferedImage flipped = decode(result);

        assertEquals(Color.BLUE.getRGB(), flipped.getRGB(0, 0));
        assertEquals(Color.RED.getRGB(), flipped.getRGB(1, 0));
    }

    @Test
    void testVerticalFlip() throws Exception {
        BufferedImage source = new BufferedImage(
                1, 2, BufferedImage.TYPE_INT_RGB);

        source.setRGB(0, 0, Color.RED.getRGB());
        source.setRGB(0, 1, Color.BLUE.getRGB());

        ByteArrayOutputStream output = new ByteArrayOutputStream();
        ImageIO.write(source, "png", output);

        byte[] result = service.flip(output.toByteArray(), "vertical");

        BufferedImage flipped = decode(result);

        assertEquals(Color.BLUE.getRGB(), flipped.getRGB(0, 0));
        assertEquals(Color.RED.getRGB(), flipped.getRGB(0, 1));
    }

    @Test
    void testFlipRejectsInvalidDirection() throws Exception {
        byte[] original = createImage(100, 80, Color.BLUE);

        assertThrows(IllegalArgumentException.class,
                () -> service.flip(original, "diagonal"));
    }

    // 7. WATERMARK

    @Test
    void testPresetWatermark() throws Exception {
        byte[] original = createImage(300, 200, Color.BLUE);

        byte[] result = service.addWatermark(
                original, WatermarkPreset.CONFIDENTIAL);

        BufferedImage image = decode(result);

        assertNotNull(image);
        assertEquals(300, image.getWidth());
        assertEquals(200, image.getHeight());
    }

    @Test
    void testCustomWatermark() throws Exception {
        byte[] original = createImage(300, 200, Color.BLUE);

        byte[] result = service.addCustomWatermark(
                original, "MY BRAND");

        BufferedImage image = decode(result);

        assertNotNull(image);
        assertEquals(300, image.getWidth());
        assertEquals(200, image.getHeight());
    }

    @Test
    void testWatermarkRejectsEmptyText() throws Exception {
        byte[] original = createImage(100, 80, Color.BLUE);

        assertThrows(IllegalArgumentException.class,
                () -> service.addCustomWatermark(original, " "));
    }

    @Test
    void testWatermarkRejectsNullPreset() throws Exception {
        byte[] original = createImage(100, 80, Color.BLUE);

        assertThrows(IllegalArgumentException.class,
                () -> service.addWatermark(original, null));
    }

    // 8. FILTERS

    @Test
    void testGrayscaleFilter() throws Exception {
        byte[] original = createImage(
                1, 1, new Color(100, 150, 200));

        byte[] result = service.applyFilter(
                original, ImageFilter.GRAYSCALE);

        Color pixel = new Color(decode(result).getRGB(0, 0));

        assertEquals(150, pixel.getRed());
        assertEquals(150, pixel.getGreen());
        assertEquals(150, pixel.getBlue());
    }

    @Test
    void testInvertFilter() throws Exception {
        byte[] original = createImage(
                1, 1, new Color(100, 150, 200));

        byte[] result = service.applyFilter(
                original, ImageFilter.INVERT);

        Color pixel = new Color(decode(result).getRGB(0, 0));

        assertEquals(155, pixel.getRed());
        assertEquals(105, pixel.getGreen());
        assertEquals(55, pixel.getBlue());
    }

    @Test
    void testSepiaFilter() throws Exception {
        byte[] original = createImage(
                1, 1, new Color(100, 150, 200));

        byte[] result = service.applyFilter(
                original, ImageFilter.SEPIA);

        Color pixel = new Color(decode(result).getRGB(0, 0));

        assertEquals(192, pixel.getRed());
        assertEquals(171, pixel.getGreen());
        assertEquals(133, pixel.getBlue());
    }

    @Test
    void testFilterRejectsNullFilter() throws Exception {
        byte[] original = createImage(100, 80, Color.BLUE);

        assertThrows(IllegalArgumentException.class,
                () -> service.applyFilter(original, null));
    }

    // 9. GENERAL VALIDATION

    @Test
    void testResizeRejectsEmptyImage() {
        assertThrows(IllegalArgumentException.class,
                () -> service.resize(new byte[0], 50, 50));
    }

    @Test
    void testCropRejectsEmptyImage() {
        assertThrows(IllegalArgumentException.class,
                () -> service.crop(new byte[0], 0, 0, 20, 20));
    }
}
package com.shopping.util;

import com.shopping.config.AppConfig;

import javax.swing.ImageIcon;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.UUID;

/**
 * Manages product image storage inside the local images/ folder and scaled Swing icons.
 */
public final class ImageUtil {

    private ImageUtil() {
    }

    /** Ensures the local images/ directory exists. */
    public static Path ensureImagesDir() throws IOException {
        Path dir = Path.of(AppConfig.IMAGES_DIR);
        if (!Files.exists(dir)) {
            Files.createDirectories(dir);
        }
        return dir;
    }

    /**
     * Copies a user-selected image file into images/ using a unique filename
     * and returns the relative path to store in MySQL (e.g. "images/prod_xxxx.png").
     */
    public static String saveProductImage(Path sourceFile) throws IOException {
        if (sourceFile == null || !Files.isRegularFile(sourceFile)) {
            throw new IOException("Selected image file does not exist.");
        }
        String fileName = sourceFile.getFileName().toString();
        if (!ValidationUtil.isSupportedImageFilename(fileName)) {
            throw new IOException("Unsupported image format. Use PNG, JPG, JPEG, or GIF.");
        }
        String ext = fileName.substring(fileName.lastIndexOf('.') + 1).toLowerCase();
        String targetName = "prod_" + UUID.randomUUID().toString().replace("-", "").substring(0, 12) + "." + ext;
        Path targetPath = ensureImagesDir().resolve(targetName);
        Files.copy(sourceFile, targetPath, StandardCopyOption.REPLACE_EXISTING);
        return AppConfig.IMAGES_DIR + "/" + targetName;
    }

    /** Deletes a stored product image safely (ignores missing or external paths). */
    public static void deleteImageIfExists(String relativePath) {
        if (relativePath == null || relativePath.isBlank()) {
            return;
        }
        try {
            Path path = Path.of(relativePath).normalize();
            Path imagesRoot = Path.of(AppConfig.IMAGES_DIR).toAbsolutePath().normalize();
            if (path.toAbsolutePath().normalize().startsWith(imagesRoot)) {
                Files.deleteIfExists(path);
            }
        } catch (IOException ignored) {
            // Non-fatal cleanup failure
        }
    }

    /** Loads and smoothly scales a product image, or returns a clean placeholder icon if missing. */
    public static ImageIcon loadScaledIcon(String relativePath, int width, int height) {
        if (relativePath != null && !relativePath.isBlank()) {
            Path path = Path.of(relativePath);
            if (Files.isRegularFile(path)) {
                ImageIcon raw = new ImageIcon(path.toString());
                if (raw.getIconWidth() > 0 && raw.getIconHeight() > 0) {
                    Image img = raw.getImage();
                    return new ImageIcon(new java.awt.image.BaseMultiResolutionImage(
                        fit(img, width, height), fit(img, width * 2, height * 2), fit(img, width * 3, height * 3)));
                }
            }
        }
        return createPlaceholderIcon(width, height);
    }

    /** Fits the whole picture inside a white w x h frame without stretching or cropping. */
    private static BufferedImage fit(Image src, int w, int h) {
        int sw = src.getWidth(null), sh = src.getHeight(null);
        double scale = Math.min((double) w / sw, (double) h / sh);
        int tw = Math.max(1, (int) (sw * scale)), th = Math.max(1, (int) (sh * scale));
        Image current = src;
        while (sw / 2 >= tw && sh / 2 >= th) {
            sw /= 2;
            sh /= 2;
            current = draw(current, sw, sh, 0, 0, sw, sh);
        }
        return draw(current, w, h, (w - tw) / 2, (h - th) / 2, tw, th);
    }

    private static BufferedImage draw(Image src, int w, int h, int x, int y, int tw, int th) {
        BufferedImage out = new BufferedImage(w, h, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = out.createGraphics();
        g.setColor(Color.WHITE);
        g.fillRect(0, 0, w, h);
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
        g.drawImage(src, x, y, tw, th, null);
        g.dispose();
        return out;
    }

    public static ImageIcon createPlaceholderIcon(int width, int height) {
        BufferedImage img = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = img.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setColor(new Color(235, 238, 243));
        g.fillRect(0, 0, width, height);
        g.setColor(new Color(180, 188, 200));
        g.drawRect(0, 0, width - 1, height - 1);
        g.setColor(new Color(120, 130, 145));
        int fontSize = Math.max(10, Math.min(14, width / 9));
        g.setFont(new Font("SansSerif", Font.PLAIN, fontSize));
        String label = "No Image";
        int textWidth = g.getFontMetrics().stringWidth(label);
        g.drawString(label, Math.max(4, (width - textWidth) / 2), height / 2 + fontSize / 3);
        g.dispose();
        return new ImageIcon(img);
    }
}

package pdl.backend;

import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import javax.imageio.ImageIO;

public class ImageCalc {
    public static String calculateHueSaturationHistogram(byte[] imageData) throws IOException {
        BufferedImage image = ImageIO.read(new ByteArrayInputStream(imageData));
        int width = image.getWidth();
        int height = image.getHeight();
        int[] histogram = new int[360]; // 360 bins for the hue values
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                int rgb = image.getRGB(x, y);
                float[] hsb = new float[3];
                java.awt.Color.RGBtoHSB((rgb >> 16) & 0xFF, (rgb >> 8) & 0xFF, rgb & 0xFF, hsb);
                int hue = Math.round(hsb[0] * 360);
                hue = Math.min(359, Math.max(0, hue)); // Clamp hue to [0, 359]
                histogram[hue]++;
            }
        }
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < histogram.length; i++) {
            sb.append(histogram[i]);
            if (i < histogram.length - 1) {
                sb.append(",");
            }
        }
        return sb.toString();
    }

    public static String calculateRgbHistogram(byte[] imageData) throws IOException {
        BufferedImage image = ImageIO.read(new ByteArrayInputStream(imageData));
        int width = image.getWidth();
        int height = image.getHeight();
        int[] histogram = new int[256 * 3]; // 256 bins for each RGB channel
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                int rgb = image.getRGB(x, y);
                histogram[(rgb >> 16) & 0xFF]++;
                histogram[((rgb >> 8) & 0xFF) + 256]++;
                histogram[(rgb & 0xFF) + 512]++;
            }
        }
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < histogram.length; i++) {
            sb.append(histogram[i]);
            if (i < histogram.length - 1) {
                sb.append(",");
            }
        }
        return sb.toString();
    }
}
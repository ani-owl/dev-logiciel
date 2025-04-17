package pdl.backend.util;

import java.awt.Color;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import javax.imageio.ImageIO;


public class ImageCalc {
    private static final int HUE_BINS = 30;
    private static final int SAT_BINS = 32;
    private static final int RGB_BINS = 16;

    public static String calculateHueSaturationHistogram(byte[] imageData) throws IOException {
        BufferedImage image = ImageIO.read(new ByteArrayInputStream(imageData));
        if (image == null) {
            throw new IOException("Invalid image format or corrupted image data.");
        }

        int width = image.getWidth();
        int height = image.getHeight();
        double[][] histogram = new double[HUE_BINS][SAT_BINS];

        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                int rgb = image.getRGB(x, y);
                Color color = new Color(rgb);
                float[] hsb = Color.RGBtoHSB(color.getRed(), color.getGreen(), color.getBlue(), null);

                int hueIndex = (int) Math.floor(hsb[0] * HUE_BINS);
                int satIndex = (int) Math.floor(hsb[1] * SAT_BINS);

                if (hueIndex >= HUE_BINS) hueIndex = HUE_BINS - 1;
                if (satIndex >= SAT_BINS) satIndex = SAT_BINS - 1;

                histogram[hueIndex][satIndex] += 1;
            }
        }

        // Normalize (L2)
        double norm = 0;
        for (int i = 0; i < HUE_BINS; i++) {
            for (int j = 0; j < SAT_BINS; j++) {
                norm += histogram[i][j] * histogram[i][j];
            }
        }
        norm = Math.sqrt(norm);
        if (norm > 0) {
            for (int i = 0; i < HUE_BINS; i++) {
                for (int j = 0; j < SAT_BINS; j++) {
                    histogram[i][j] /= norm;
                }
            }
        }

        // Convert to CSV string
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < HUE_BINS; i++) {
            for (int j = 0; j < SAT_BINS; j++) {
                sb.append(histogram[i][j]);
                if (!(i == HUE_BINS - 1 && j == SAT_BINS - 1)) {
                    sb.append(",");
                }
            }
        }
        return sb.toString();
    }

    public static String calculateRgbHistogram(byte[] imageData) throws IOException {
        BufferedImage image = ImageIO.read(new ByteArrayInputStream(imageData));
        if (image == null) {
            throw new IOException("Invalid image format or corrupted image data.");
        }

        int width = image.getWidth();
        int height = image.getHeight();
        double[][][] histogram = new double[RGB_BINS][RGB_BINS][RGB_BINS];

        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                int rgb = image.getRGB(x, y);
                Color color = new Color(rgb);

                int r = color.getRed();
                int g = color.getGreen();
                int b = color.getBlue();

                int rIndex = (r * RGB_BINS) / 256;
                int gIndex = (g * RGB_BINS) / 256;
                int bIndex = (b * RGB_BINS) / 256;

                if (rIndex >= RGB_BINS) rIndex = RGB_BINS - 1;
                if (gIndex >= RGB_BINS) gIndex = RGB_BINS - 1;
                if (bIndex >= RGB_BINS) bIndex = RGB_BINS - 1;

                histogram[rIndex][gIndex][bIndex] += 1;
            }
        }

        // Normalize (L2)
        double norm = 0;
        for (int i = 0; i < RGB_BINS; i++) {
            for (int j = 0; j < RGB_BINS; j++) {
                for (int k = 0; k < RGB_BINS; k++) {
                    norm += histogram[i][j][k] * histogram[i][j][k];
                }
            }
        }
        norm = Math.sqrt(norm);
        if (norm > 0) {
            for (int i = 0; i < RGB_BINS; i++) {
                for (int j = 0; j < RGB_BINS; j++) {
                    for (int k = 0; k < RGB_BINS; k++) {
                        histogram[i][j][k] /= norm;
                    }
                }
            }
        }

        // Convert to CSV string
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < RGB_BINS; i++) {
            for (int j = 0; j < RGB_BINS; j++) {
                for (int k = 0; k < RGB_BINS; k++) {
                    sb.append(histogram[i][j][k]);
                    if (!(i == RGB_BINS - 1 && j == RGB_BINS - 1 && k == RGB_BINS - 1)) {
                        sb.append(",");
                    }
                }
            }
        }
        return sb.toString();
    }

    public static double calculateEuclideanDistance(String hist1, String hist2) {
        String[] parts1 = hist1.split(",");
        String[] parts2 = hist2.split(",");
        if (parts1.length != parts2.length) {
            throw new IllegalArgumentException("Histograms must be of same length.");
        }

        double sum = 0;
        for (int i = 0; i < parts1.length; i++) {
            double v1 = Double.parseDouble(parts1[i]);
            double v2 = Double.parseDouble(parts2[i]);
            double diff = v1 - v2;
            sum += diff * diff;
        }
        return Math.sqrt(sum);
    }
}
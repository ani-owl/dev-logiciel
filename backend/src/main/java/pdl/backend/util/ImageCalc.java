package pdl.backend.util;

import java.awt.Color;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import javax.imageio.ImageIO;

public class ImageCalc {
    public static String calculateHueSaturationHistogram(byte[] imageData) throws IOException {
        BufferedImage image = ImageIO.read(new ByteArrayInputStream(imageData));

        if (image == null) {  
            throw new IOException("Invalid image format or corrupted image data.");
        }
    
        int width = image.getWidth();
        int height = image.getHeight();
        int[] histogram = new int[360]; // 360 bins for the hue values
        
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                int rgb = image.getRGB(x, y);
                Color color = new Color(rgb);
                float[] hsb = Color.RGBtoHSB(color.getRed(), color.getGreen(), color.getBlue(), null);
                int hue = Math.round(hsb[0] * 360);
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
        
        if (image == null) {  
            throw new IOException("Invalid image format or corrupted image data.");
        }
        
        int width = image.getWidth();
        int height = image.getHeight();
        int[] histogram = new int[256 * 3]; // 256 bins for each RGB channel
        
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                int rgb = image.getRGB(x, y);
                Color color = new Color(rgb);
                histogram[color.getRed()]++;        
                histogram[color.getGreen() + 256]++; 
                histogram[color.getBlue() + 512]++; 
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

    public static double calculateEuclideanDistance(String descriptor1, String descriptor2) {
        // Convertir les descripteurs (chaînes de caractères) en tableaux d'entiers
        String[] parts1 = descriptor1.split(",");
        String[] parts2 = descriptor2.split(",");
    
        // Si les descripteurs n'ont pas la même longueur, la comparaison ne peut pas être faite
        if (parts1.length != parts2.length) {
            throw new IllegalArgumentException("Descripteurs de tailles différentes");
        }
    
        double sum = 0;
        for (int i = 0; i < parts1.length; i++) {
            int value1 = Integer.parseInt(parts1[i]);
            int value2 = Integer.parseInt(parts2[i]);
            sum += Math.pow(value1 - value2, 2); // Calcul de la différence au carré
        }
    
        return Math.sqrt(sum); // Retourner la racine carrée de la somme des différences carrées
    }
}
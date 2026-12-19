package ec.edu.espe.systemliquorstore.ui;

import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.RenderingHints;
import java.awt.Window;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import javax.imageio.ImageIO;
import javax.swing.ImageIcon;
import javax.swing.JLabel;

public final class CompanyIcon {
    private static final List<Image> ICONS = loadIcons();

    private CompanyIcon() {
    }

    public static void apply(Window window) {
        window.setIconImages(ICONS);
    }

    private static List<Image> loadIcons() {
        var resource = CompanyIcon.class.getResource("/images/logo.jpg");
        if (resource == null) return List.of();
        try {
            BufferedImage logo = ImageIO.read(resource);
            if (logo == null) return List.of();
            List<Image> icons = new ArrayList<>();
            for (int size : new int[]{16, 24, 32, 48, 64, 128, 256}) {
                BufferedImage icon = new BufferedImage(size, size, BufferedImage.TYPE_INT_ARGB);
                Graphics2D graphics = icon.createGraphics();
                try {
                    graphics.setRenderingHint(RenderingHints.KEY_INTERPOLATION,
                            RenderingHints.VALUE_INTERPOLATION_BICUBIC);
                    graphics.drawImage(logo, 0, 0, size, size, null);
                } finally {
                    graphics.dispose();
                }
                icons.add(icon);
            }
            return List.copyOf(icons);
        } catch (IOException exception) {
            return List.of();
        }
    }

    public static void showLogo(JLabel label) {
        var resource = CompanyIcon.class.getResource("/images/logo.jpg");
        if (resource == null) {
            label.setText("[Licorería El Gato logo]");
            return;
        }
        Image logo = new ImageIcon(resource).getImage();
        label.setText("");
        label.setIcon(new ImageIcon(logo.getScaledInstance(220, 220, Image.SCALE_SMOOTH)));
    }
}

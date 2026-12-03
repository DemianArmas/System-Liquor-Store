package ec.edu.espe.systemliquorstore.view;

import ec.edu.espe.systemliquorstore.service.ApplicationServices;
import java.awt.Image;
import java.net.URL;
import javax.swing.ImageIcon;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import javax.swing.UnsupportedLookAndFeelException;

public class WelcomeFrame extends javax.swing.JFrame {

    private static final String LOGO_RESOURCE_PATH = "/images/logo.jpg";
    private static final int LOGO_WIDTH = 220;
    private static final int LOGO_HEIGHT = 220;
    private final ApplicationServices services;

    public WelcomeFrame() {
        this(ApplicationServices.inMemory());
    }

    public WelcomeFrame(ApplicationServices services) {
        this.services = services;
        initComponents();
        configureWindow();
        loadCompanyLogo();
    }

    private void configureWindow() {
        setLocationRelativeTo(null);
        getRootPane().setDefaultButton(continueButton);
    }

    private void loadCompanyLogo() {
        URL logoUrl = getClass().getResource(LOGO_RESOURCE_PATH);
        if (logoUrl == null) {
            logoLabel.setText("[Logo Licorería El Gato]");
            return;
        }
        ImageIcon originalIcon = new ImageIcon(logoUrl);
        Image scaledImage = originalIcon.getImage()
                .getScaledInstance(LOGO_WIDTH, LOGO_HEIGHT, Image.SCALE_SMOOTH);
        logoLabel.setText("");
        logoLabel.setIcon(new ImageIcon(scaledImage));
    }

    private void navigateToLogin() {
        LoginFrame loginFrame = new LoginFrame(services);
        loginFrame.setVisible(true);
        dispose();
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        mainPanel = new javax.swing.JPanel();
        welcomeLabel = new javax.swing.JLabel();
        logoLabel = new javax.swing.JLabel();
        continueButton = new javax.swing.JButton();
        copyrightLabel = new javax.swing.JLabel();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setTitle("Licorería El Gato - Bienvenida");
        setResizable(false);

        mainPanel.setBackground(new java.awt.Color(255, 255, 255));

        welcomeLabel.setFont(new java.awt.Font("Segoe UI", 1, 22)); // NOI18N
        welcomeLabel.setForeground(new java.awt.Color(33, 37, 41));
        welcomeLabel.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        welcomeLabel.setText("Bienvenido a la Licorería El Gato");

        logoLabel.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        logoLabel.setText("Cargando logotipo...");

        continueButton.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        continueButton.setText("Continuar al Inicio de Sesión");
        continueButton.setFocusPainted(false);
        continueButton.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                continueButtonActionPerformed(evt);
            }
        });

        copyrightLabel.setFont(new java.awt.Font("Segoe UI", 0, 11)); // NOI18N
        copyrightLabel.setForeground(new java.awt.Color(108, 117, 125));
        copyrightLabel.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        copyrightLabel.setText("© 2026 Licorería El Gato. Todos los derechos reservados.");

        javax.swing.GroupLayout mainPanelLayout = new javax.swing.GroupLayout(mainPanel);
        mainPanel.setLayout(mainPanelLayout);
        mainPanelLayout.setHorizontalGroup(
            mainPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(mainPanelLayout.createSequentialGroup()
                .addGap(24, 24, 24)
                .addGroup(mainPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.CENTER)
                    .addComponent(welcomeLabel, javax.swing.GroupLayout.DEFAULT_SIZE, 452, Short.MAX_VALUE)
                    .addComponent(logoLabel, javax.swing.GroupLayout.PREFERRED_SIZE, 220, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(continueButton, javax.swing.GroupLayout.PREFERRED_SIZE, 260, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(copyrightLabel, javax.swing.GroupLayout.DEFAULT_SIZE, 452, Short.MAX_VALUE))
                .addGap(24, 24, 24))
        );
        mainPanelLayout.setVerticalGroup(
            mainPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(mainPanelLayout.createSequentialGroup()
                .addGap(28, 28, 28)
                .addComponent(welcomeLabel)
                .addGap(20, 20, 20)
                .addComponent(logoLabel, javax.swing.GroupLayout.PREFERRED_SIZE, 220, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(24, 24, 24)
                .addComponent(continueButton, javax.swing.GroupLayout.PREFERRED_SIZE, 38, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 26, Short.MAX_VALUE)
                .addComponent(copyrightLabel)
                .addGap(16, 16, 16))
        );

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(mainPanel, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(mainPanel, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );

        pack();
        setLocationRelativeTo(null);
    }// </editor-fold>//GEN-END:initComponents

    private void continueButtonActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_continueButtonActionPerformed
        navigateToLogin();
    }//GEN-LAST:event_continueButtonActionPerformed

    public static void main(String[] args) {
        applySystemLookAndFeel();
        SwingUtilities.invokeLater(() -> {
            try {
                String mongoUri = System.getenv("MONGODB_URI");
                ApplicationServices services = ApplicationServices.mongoBacked(mongoUri);
                new WelcomeFrame(services).setVisible(true);
            } catch (RuntimeException exception) {
                javax.swing.JOptionPane.showMessageDialog(null,
                        "No se pudo conectar con MongoDB Atlas.\n" + exception.getMessage()
                        + "\n\nConfigure MONGODB_URI y verifique el acceso de red en Atlas.",
                        "Error de conexión", javax.swing.JOptionPane.ERROR_MESSAGE);
            }
        });
    }

    private static void applySystemLookAndFeel() {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (ReflectiveOperationException | UnsupportedLookAndFeelException ignored) {
            // Keeps default Swing Look and Feel if system theme cannot be loaded.
        }
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton continueButton;
    private javax.swing.JLabel copyrightLabel;
    private javax.swing.JLabel logoLabel;
    private javax.swing.JPanel mainPanel;
    private javax.swing.JLabel welcomeLabel;
    // End of variables declaration//GEN-END:variables
}

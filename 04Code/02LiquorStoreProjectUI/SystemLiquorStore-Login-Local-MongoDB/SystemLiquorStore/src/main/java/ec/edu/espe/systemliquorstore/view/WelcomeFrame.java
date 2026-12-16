package ec.edu.espe.systemliquorstore.view;

import ec.edu.espe.systemliquorstore.controller.WelcomeFrameController;
import ec.edu.espe.systemliquorstore.ui.CompanyIcon;
import ec.edu.espe.systemliquorstore.ui.InputHints;
import java.awt.Image;
import java.net.URL;
import javax.swing.ImageIcon;

public class WelcomeFrame extends javax.swing.JFrame {

    private final WelcomeFrameController controller;

    public WelcomeFrame() {
        this(new WelcomeFrameController());
    }

    public WelcomeFrame(WelcomeFrameController controller) {
        this.controller = controller;
        initComponents();
        CompanyIcon.apply(this);
        configureWindow();
        loadCompanyLogo();
        controller.startCountdown(this);
    }

    private void loadCompanyLogo() {
        URL url = getClass().getResource("/images/logo.jpg");
        if (url == null) {
            lblLogo.setText("[Logo Licorería El Gato]");
            return;
        }
        lblLogo.setText("");
        lblLogo.setIcon(new ImageIcon(new ImageIcon(url).getImage().getScaledInstance(220, 220, Image.SCALE_SMOOTH)));
    }

    public void showCountdown(int elapsed, int remaining) {
        prgLoading.setMinimum(0);
        prgLoading.setMaximum(elapsed + remaining);
        prgLoading.setValue(elapsed);
        lblCountdown.setText("El inicio de sesión se abrirá automáticamente en " + remaining
                + (remaining == 1 ? " segundo." : " segundos."));
    }

    private void configureWindow() {
        InputHints.describe(btnContinueButton, "Abre el inicio de sesión.");
        setLocationRelativeTo(null);
        getRootPane().setDefaultButton(btnContinueButton);
    }

    @SuppressWarnings("unchecked")
    //GEN-BEGIN:initComponents
    private void initComponents() {

        pnlMainPanel = new javax.swing.JPanel();
        lblWelcome = new javax.swing.JLabel();
        lblLogo = new javax.swing.JLabel();
        btnContinueButton = new javax.swing.JButton();
        prgLoading = new javax.swing.JProgressBar();
        lblCountdown = new javax.swing.JLabel();
        lblCopyright = new javax.swing.JLabel();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setTitle("Licorería El Gato - Bienvenida");
        setResizable(false);

        pnlMainPanel.setBackground(new java.awt.Color(255, 255, 255));

        lblWelcome.setFont(new java.awt.Font("Segoe UI", 1, 22));
        lblWelcome.setForeground(new java.awt.Color(33, 37, 41));
        lblWelcome.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lblWelcome.setText("Bienvenido a la Licorería El Gato");

        lblLogo.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lblLogo.setText("Cargando logotipo...");

        btnContinueButton.setFont(new java.awt.Font("Segoe UI", 1, 14));
        btnContinueButton.setText("Continuar al Inicio de Sesión");
        btnContinueButton.setFocusPainted(false);
        btnContinueButton.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                continueButtonActionPerformed(evt);
            }
        });

        lblCopyright.setFont(new java.awt.Font("Segoe UI", 0, 11));
        lblCopyright.setForeground(new java.awt.Color(108, 117, 125));
        lblCopyright.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lblCopyright.setText("© 2026 Licorería El Gato. Todos los derechos reservados.");

        javax.swing.GroupLayout mainPanelLayout = new javax.swing.GroupLayout(pnlMainPanel);
        pnlMainPanel.setLayout(mainPanelLayout);
        mainPanelLayout.setHorizontalGroup(
            mainPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(mainPanelLayout.createSequentialGroup()
                .addGap(24, 24, 24)
                .addGroup(mainPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.CENTER)
                    .addComponent(lblWelcome, javax.swing.GroupLayout.DEFAULT_SIZE, 452, Short.MAX_VALUE)
                    .addComponent(lblLogo, javax.swing.GroupLayout.PREFERRED_SIZE, 220, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnContinueButton, javax.swing.GroupLayout.PREFERRED_SIZE, 260, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(prgLoading, javax.swing.GroupLayout.DEFAULT_SIZE, 452, Short.MAX_VALUE)
                    .addComponent(lblCountdown, javax.swing.GroupLayout.DEFAULT_SIZE, 452, Short.MAX_VALUE)
                    .addComponent(lblCopyright, javax.swing.GroupLayout.DEFAULT_SIZE, 452, Short.MAX_VALUE))
                .addGap(24, 24, 24))
        );
        mainPanelLayout.setVerticalGroup(
            mainPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(mainPanelLayout.createSequentialGroup()
                .addGap(28, 28, 28)
                .addComponent(lblWelcome)
                .addGap(20, 20, 20)
                .addComponent(lblLogo, javax.swing.GroupLayout.PREFERRED_SIZE, 220, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(24, 24, 24)
                .addComponent(btnContinueButton, javax.swing.GroupLayout.PREFERRED_SIZE, 38, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(12, 12, 12)
                .addComponent(prgLoading, javax.swing.GroupLayout.PREFERRED_SIZE, 8, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(6, 6, 6)
                .addComponent(lblCountdown)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 12, Short.MAX_VALUE)
                .addComponent(lblCopyright)
                .addGap(16, 16, 16))
        );

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(pnlMainPanel, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(pnlMainPanel, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );

        pack();
        setLocationRelativeTo(null);
    }//GEN-END:initComponents

    private void continueButtonActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_continueButtonActionPerformed
        controller.navigateToLogin(this);
    }//GEN-LAST:event_continueButtonActionPerformed

    //GEN-BEGIN:variables
    private javax.swing.JButton btnContinueButton;
    private javax.swing.JLabel lblCountdown;
    private javax.swing.JLabel lblCopyright;
    private javax.swing.JLabel lblLogo;
    private javax.swing.JPanel pnlMainPanel;
    private javax.swing.JProgressBar prgLoading;
    private javax.swing.JLabel lblWelcome;
    //GEN-END:variables
}

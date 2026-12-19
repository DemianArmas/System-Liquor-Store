package ec.edu.espe.systemliquorstore.view;

import ec.edu.espe.systemliquorstore.controller.LoginController;
import ec.edu.espe.systemliquorstore.port.LoginView;
import ec.edu.espe.systemliquorstore.ui.CompanyIcon;
import ec.edu.espe.systemliquorstore.ui.InputHints;

public class LoginFrame extends javax.swing.JFrame implements LoginView {

    private final LoginController controller;

    public LoginFrame() {
        this(new LoginController());
    }

    public LoginFrame(LoginController controller) {
        this.controller = controller;
        initComponents();
        CompanyIcon.apply(this);
        configureWindow();
    }

    public String username() {
        return txtUsername.getText();
    }

    public char[] password() {
        return pwdPassword.getPassword();
    }

    public void clearPassword() {
        pwdPassword.setText("");
    }

    public void focusUsername() {
        txtUsername.requestFocusInWindow();
    }

    private void configureWindow() {
        InputHints.describe(btnLoginButton, "Sign in with your username and password.");
        InputHints.describe(btnBackButton, "Return to the welcome screen.");
        InputHints.install(txtUsername, "Username", "Enter your username.");
        InputHints.install(pwdPassword, "Password", "Enter your password.");
        setLocationRelativeTo(null);
        getRootPane().setDefaultButton(btnLoginButton);
    }

    @SuppressWarnings("unchecked")
    //GEN-BEGIN:initComponents
    private void initComponents() {

        pnlMainPanel = new javax.swing.JPanel();
        lblCompany = new javax.swing.JLabel();
        lblSubtitle = new javax.swing.JLabel();
        lblUsername = new javax.swing.JLabel();
        txtUsername = new javax.swing.JTextField();
        lblPasswordLabel = new javax.swing.JLabel();
        pwdPassword = new javax.swing.JPasswordField();
        btnBackButton = new javax.swing.JButton();
        btnLoginButton = new javax.swing.JButton();
        lblStatus = new javax.swing.JLabel();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setTitle("Licorería El Gato - Sign in");
        setResizable(false);

        pnlMainPanel.setBackground(new java.awt.Color(255, 255, 255));

        lblCompany.setFont(new java.awt.Font("Segoe UI", 1, 20));
        lblCompany.setForeground(new java.awt.Color(33, 37, 41));
        lblCompany.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lblCompany.setText("Licorería El Gato");

        lblSubtitle.setFont(new java.awt.Font("Segoe UI", 0, 14));
        lblSubtitle.setForeground(new java.awt.Color(73, 80, 87));
        lblSubtitle.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lblSubtitle.setText("Sign in");

        lblUsername.setFont(new java.awt.Font("Segoe UI", 0, 13));
        lblUsername.setText("Username:");

        txtUsername.setFont(new java.awt.Font("Segoe UI", 0, 13));

        lblPasswordLabel.setFont(new java.awt.Font("Segoe UI", 0, 13));
        lblPasswordLabel.setText("Password:");

        pwdPassword.setFont(new java.awt.Font("Segoe UI", 0, 13));

        btnBackButton.setFont(new java.awt.Font("Segoe UI", 0, 13));
        btnBackButton.setText("Back");
        btnBackButton.setFocusPainted(false);
        btnBackButton.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                backButtonActionPerformed(evt);
            }
        });

        btnLoginButton.setFont(new java.awt.Font("Segoe UI", 1, 13));
        btnLoginButton.setText("Sign in");
        btnLoginButton.setFocusPainted(false);
        btnLoginButton.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                loginButtonActionPerformed(evt);
            }
        });

        lblStatus.setFont(new java.awt.Font("Segoe UI", 2, 11));
        lblStatus.setForeground(new java.awt.Color(108, 117, 125));
        lblStatus.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lblStatus.setText("Use your store account.");

        javax.swing.GroupLayout mainPanelLayout = new javax.swing.GroupLayout(pnlMainPanel);
        pnlMainPanel.setLayout(mainPanelLayout);
        mainPanelLayout.setHorizontalGroup(
            mainPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(mainPanelLayout.createSequentialGroup()
                .addGap(32, 32, 32)
                .addGroup(mainPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lblCompany, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(lblSubtitle, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addGroup(mainPanelLayout.createSequentialGroup()
                        .addGroup(mainPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(lblUsername, javax.swing.GroupLayout.PREFERRED_SIZE, 90, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(lblPasswordLabel, javax.swing.GroupLayout.PREFERRED_SIZE, 90, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addGroup(mainPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(txtUsername)
                            .addComponent(pwdPassword)))
                    .addGroup(javax.swing.GroupLayout.Alignment.CENTER, mainPanelLayout.createSequentialGroup()
                        .addComponent(btnBackButton, javax.swing.GroupLayout.PREFERRED_SIZE, 115, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(18, 18, 18)
                        .addComponent(btnLoginButton, javax.swing.GroupLayout.PREFERRED_SIZE, 125, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addComponent(lblStatus, javax.swing.GroupLayout.DEFAULT_SIZE, 356, Short.MAX_VALUE))
                .addGap(32, 32, 32))
        );
        mainPanelLayout.setVerticalGroup(
            mainPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(mainPanelLayout.createSequentialGroup()
                .addGap(24, 24, 24)
                .addComponent(lblCompany)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(lblSubtitle)
                .addGap(24, 24, 24)
                .addGroup(mainPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblUsername)
                    .addComponent(txtUsername, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(14, 14, 14)
                .addGroup(mainPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblPasswordLabel)
                    .addComponent(pwdPassword, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(24, 24, 24)
                .addGroup(mainPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnBackButton, javax.swing.GroupLayout.PREFERRED_SIZE, 34, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnLoginButton, javax.swing.GroupLayout.PREFERRED_SIZE, 34, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 20, Short.MAX_VALUE)
                .addComponent(lblStatus)
                .addGap(14, 14, 14))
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

    private void loginButtonActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_loginButtonActionPerformed
        controller.attemptLogin(this);
    }//GEN-LAST:event_loginButtonActionPerformed

    private void backButtonActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_backButtonActionPerformed
        controller.returnToWelcome(this);
    }//GEN-LAST:event_backButtonActionPerformed

    //GEN-BEGIN:variables
    private javax.swing.JButton btnBackButton;
    private javax.swing.JLabel lblCompany;
    private javax.swing.JButton btnLoginButton;
    private javax.swing.JPanel pnlMainPanel;
    private javax.swing.JPasswordField pwdPassword;
    private javax.swing.JLabel lblPasswordLabel;
    private javax.swing.JLabel lblStatus;
    private javax.swing.JLabel lblSubtitle;
    private javax.swing.JTextField txtUsername;
    private javax.swing.JLabel lblUsername;
    //GEN-END:variables
}

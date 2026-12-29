package com.shopping.ui.auth;

import com.shopping.config.AppConfig;
import com.shopping.config.DatabaseConfig;
import com.shopping.model.User;
import com.shopping.service.ServiceRegistry;
import com.shopping.ui.admin.AdminFrame;
import com.shopping.ui.components.AsyncTask;
import com.shopping.ui.components.UiTheme;
import com.shopping.ui.components.VectorIcons;
import com.shopping.ui.customer.CustomerFrame;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.RenderingHints;

/**
 * Modern split-panel Sign-In screen with branded hero side and clean credential form.
 * Demo credentials are intentionally NOT displayed on the UI for presentation polish.
 */
public class LoginFrame extends JFrame {

    private final JTextField emailField = new JTextField(22);
    private final JPasswordField passwordField = new JPasswordField(22);
    private final JButton loginBtn = UiTheme.primaryButton("Sign In");
    private final JLabel dbDotLabel = new JLabel("Connecting...");

    public LoginFrame() {
        super(AppConfig.APP_NAME + " - Sign In");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(860, 520);
        setMinimumSize(new Dimension(780, 480));
        setLocationRelativeTo(null);

        JPanel root = new JPanel(new GridLayout(1, 2));
        root.add(buildHeroPanel());
        root.add(buildFormPanel());

        setContentPane(root);
        checkDbAsync();
    }

    private JPanel buildHeroPanel() {
        JPanel hero = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
                GradientPaint gp = new GradientPaint(
                    0, 0, new Color(20, 42, 74),
                    getWidth(), getHeight(), new Color(30, 64, 118)
                );
                g2.setPaint(gp);
                g2.fillRect(0, 0, getWidth(), getHeight());
                // Subtle decorative translucent circles
                g2.setColor(new Color(255, 255, 255, 14));
                g2.fillOval(-60, getHeight() - 180, 260, 260);
                g2.fillOval(getWidth() - 130, -70, 220, 220);
                g2.dispose();
            }
        };
        hero.setLayout(new BoxLayout(hero, BoxLayout.Y_AXIS));
        hero.setBorder(BorderFactory.createEmptyBorder(44, 38, 32, 34));

        JLabel iconLbl = new JLabel(VectorIcons.of(VectorIcons.Type.BAG, 54, new Color(191, 219, 254)));
        iconLbl.setAlignmentX(LEFT_ALIGNMENT);

        JLabel brand = new JLabel("Online Shopping");
        brand.setFont(new Font("SansSerif", Font.BOLD, 30));
        brand.setForeground(Color.WHITE);
        brand.setAlignmentX(LEFT_ALIGNMENT);

        JLabel brandSub = new JLabel("System");
        brandSub.setFont(new Font("SansSerif", Font.BOLD, 30));
        brandSub.setForeground(new Color(147, 197, 253));
        brandSub.setAlignmentX(LEFT_ALIGNMENT);

        JLabel tagline = new JLabel("<html><div style='width:230px;line-height:1.45;'>"
            + "Discover curated products, manage your cart seamlessly, and track orders &amp; "
            + "verified payments in one desktop experience.</div></html>");
        tagline.setFont(new Font("SansSerif", Font.PLAIN, 13));
        tagline.setForeground(new Color(219, 234, 254));
        tagline.setAlignmentX(LEFT_ALIGNMENT);

        hero.add(Box.createVerticalStrut(12));
        hero.add(iconLbl);
        hero.add(Box.createVerticalStrut(18));
        hero.add(brand);
        hero.add(brandSub);
        hero.add(Box.createVerticalStrut(14));
        hero.add(tagline);
        hero.add(Box.createVerticalStrut(28));

        hero.add(featureRow(VectorIcons.Type.SHIELD, "Role-Based Security & Encrypted Passwords"));
        hero.add(Box.createVerticalStrut(12));
        hero.add(featureRow(VectorIcons.Type.TRUCK, "Automatic VAT, Discounts & Free Delivery"));
        hero.add(Box.createVerticalStrut(12));
        hero.add(featureRow(VectorIcons.Type.RECEIPT, "Instant Printable & Exportable Receipts"));

        hero.add(Box.createVerticalGlue());
        JLabel credit = new JLabel("Haramaya University  •  Group 8 Project");
        credit.setFont(new Font("SansSerif", Font.PLAIN, 11));
        credit.setForeground(new Color(148, 163, 184));
        credit.setAlignmentX(LEFT_ALIGNMENT);
        hero.add(credit);
        return hero;
    }

    private JPanel featureRow(VectorIcons.Type type, String text) {
        JPanel row = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        row.setOpaque(false);
        row.setAlignmentX(LEFT_ALIGNMENT);
        row.setMaximumSize(new Dimension(360, 26));
        row.add(new JLabel(VectorIcons.of(type, 17, new Color(147, 197, 253))));
        JLabel lbl = new JLabel(text);
        lbl.setFont(new Font("SansSerif", Font.PLAIN, 12));
        lbl.setForeground(new Color(241, 245, 249));
        row.add(lbl);
        return row;
    }

    private JPanel buildFormPanel() {
        JPanel outer = new JPanel(new BorderLayout());
        outer.setBackground(Color.WHITE);

        JPanel centerWrap = new JPanel(new GridBagLayout());
        centerWrap.setBackground(Color.WHITE);

        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBackground(Color.WHITE);
        card.setPreferredSize(new Dimension(330, 360));

        JLabel welcome = new JLabel("Welcome back");
        welcome.setFont(new Font("SansSerif", Font.BOLD, 25));
        welcome.setForeground(UiTheme.TEXT_PRIMARY);
        welcome.setAlignmentX(LEFT_ALIGNMENT);

        JLabel hint = new JLabel("Sign in to your account to continue");
        hint.setFont(UiTheme.FONT_BODY);
        hint.setForeground(UiTheme.TEXT_MUTED);
        hint.setAlignmentX(LEFT_ALIGNMENT);

        JLabel emailLbl = new JLabel("Email Address");
        emailLbl.setFont(UiTheme.FONT_SUBHEADER);
        emailLbl.setForeground(UiTheme.TEXT_PRIMARY);
        emailLbl.setAlignmentX(LEFT_ALIGNMENT);

        emailField.setFont(UiTheme.FONT_BODY);
        emailField.setMaximumSize(new Dimension(330, 38));
        emailField.setPreferredSize(new Dimension(330, 38));
        emailField.setAlignmentX(LEFT_ALIGNMENT);
        UiTheme.setPlaceholder(emailField, "you@example.com");

        JLabel passLbl = new JLabel("Password");
        passLbl.setFont(UiTheme.FONT_SUBHEADER);
        passLbl.setForeground(UiTheme.TEXT_PRIMARY);
        passLbl.setAlignmentX(LEFT_ALIGNMENT);

        passwordField.setFont(UiTheme.FONT_BODY);
        passwordField.setMaximumSize(new Dimension(330, 38));
        passwordField.setPreferredSize(new Dimension(330, 38));
        passwordField.setAlignmentX(LEFT_ALIGNMENT);
        UiTheme.setPlaceholder(passwordField, "Enter your password");
        char defaultEcho = passwordField.getEchoChar();

        JCheckBox showPw = new JCheckBox("Show password");
        showPw.setBackground(Color.WHITE);
        showPw.setFont(new Font("SansSerif", Font.PLAIN, 12));
        showPw.setForeground(UiTheme.TEXT_MUTED);
        showPw.setAlignmentX(LEFT_ALIGNMENT);
        showPw.addActionListener(e -> passwordField.setEchoChar(showPw.isSelected() ? (char) 0 : defaultEcho));

        loginBtn.setAlignmentX(LEFT_ALIGNMENT);
        loginBtn.setMaximumSize(new Dimension(330, 42));
        loginBtn.setPreferredSize(new Dimension(330, 42));
        loginBtn.addActionListener(e -> handleLogin());
        getRootPane().setDefaultButton(loginBtn);

        JPanel links = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 0));
        links.setBackground(Color.WHITE);
        links.setAlignmentX(LEFT_ALIGNMENT);
        links.setMaximumSize(new Dimension(330, 38));

        JButton signUpBtn = UiTheme.secondaryButton("Create Account");
        signUpBtn.addActionListener(e -> new SignUpDialog(this).setVisible(true));
        JButton forgotBtn = UiTheme.secondaryButton("Forgot Password?");
        forgotBtn.addActionListener(e -> new ForgotPasswordDialog(this).setVisible(true));
        links.add(signUpBtn);
        links.add(forgotBtn);

        card.add(welcome);
        card.add(Box.createVerticalStrut(4));
        card.add(hint);
        card.add(Box.createVerticalStrut(26));
        card.add(emailLbl);
        card.add(Box.createVerticalStrut(5));
        card.add(emailField);
        card.add(Box.createVerticalStrut(14));
        card.add(passLbl);
        card.add(Box.createVerticalStrut(5));
        card.add(passwordField);
        card.add(Box.createVerticalStrut(8));
        card.add(showPw);
        card.add(Box.createVerticalStrut(18));
        card.add(loginBtn);
        card.add(Box.createVerticalStrut(14));
        card.add(links);

        centerWrap.add(card);
        outer.add(centerWrap, BorderLayout.CENTER);

        // Minimal unobtrusive DB status bar
        JPanel statusBar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 8));
        statusBar.setBackground(Color.WHITE);
        dbDotLabel.setFont(new Font("SansSerif", Font.PLAIN, 11));
        dbDotLabel.setForeground(UiTheme.TEXT_MUTED);
        JButton retryBtn = new JButton("Retry");
        retryBtn.setFont(new Font("SansSerif", Font.PLAIN, 11));
        retryBtn.setBorderPainted(false);
        retryBtn.setContentAreaFilled(false);
        retryBtn.setForeground(UiTheme.PRIMARY_LIGHT);
        retryBtn.setVisible(false);
        retryBtn.addActionListener(e -> checkDbAsync());
        statusBar.add(dbDotLabel);
        statusBar.add(retryBtn);
        outer.add(statusBar, BorderLayout.SOUTH);

        return outer;
    }

    private void checkDbAsync() {
        dbDotLabel.setForeground(UiTheme.TEXT_MUTED);
        dbDotLabel.setText("● Checking database...");
        AsyncTask.run(null, DatabaseConfig::testConnection, status -> {
            if (status.ok()) {
                dbDotLabel.setForeground(UiTheme.SUCCESS);
                dbDotLabel.setText("● System Online");
            } else {
                dbDotLabel.setForeground(UiTheme.DANGER);
                dbDotLabel.setText("● Database Offline (start WampServer)");
            }
        });
    }

    private void handleLogin() {
        String email = emailField.getText();
        String password = new String(passwordField.getPassword());
        loginBtn.setEnabled(false);

        AsyncTask.run(
            this,
            () -> ServiceRegistry.get().auth().login(email, password),
            user -> {
                loginBtn.setEnabled(true);
                openDashboard(user);
            },
            err -> {
                loginBtn.setEnabled(true);
                UiTheme.showError(this, AsyncTask.extractMessage(err));
            }
        );
    }

    private void openDashboard(User user) {
        dispose();
        if (user.canManageAllOrders()) {
            new AdminFrame(user).setVisible(true);
        } else {
            new CustomerFrame(user).setVisible(true);
        }
    }
}

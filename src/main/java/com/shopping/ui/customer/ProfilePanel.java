package com.shopping.ui.customer;

import com.shopping.config.AppConfig;
import com.shopping.model.User;
import com.shopping.service.ServiceRegistry;
import com.shopping.ui.components.AsyncTask;
import com.shopping.ui.components.UiTheme;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.ImageIcon;
import javax.swing.JFileChooser;
import javax.swing.JOptionPane;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.awt.RenderingHints;

/**
 * Balanced, top-aligned Profile Management panel with user initials avatar badge.
 */
public class ProfilePanel extends JPanel {

    private final User currentUser;
    private final Runnable onProfileUpdated;

    private final JLabel headerName = new JLabel();
    private final JLabel initialsLabel = new JLabel("", SwingConstants.CENTER);
    private final JTextField nameField;
    private final JTextField emailField;
    private final JTextField phoneField;
    private final JTextField addressField;
    private final JComboBox<String> questionBox = new JComboBox<>(AppConfig.SECURITY_QUESTIONS);
    private final JTextField answerField = new JTextField(20);

    private final JPasswordField currentPwField = new JPasswordField(20);
    private final JPasswordField newPwField = new JPasswordField(20);
    private final JPasswordField confirmPwField = new JPasswordField(20);

    public ProfilePanel(User currentUser, Runnable onProfileUpdated) {
        this.currentUser = currentUser;
        this.onProfileUpdated = onProfileUpdated;

        setLayout(new BorderLayout(0, 14));
        setBackground(UiTheme.BG_CANVAS);
        UiTheme.setPadding(this, 16, 20, 16, 20);

        // Top account summary strip with avatar initials circle
        JPanel banner = new JPanel(new FlowLayout(FlowLayout.LEFT, 16, 12));
        banner.setBackground(Color.WHITE);
        banner.setBorder(UiTheme.cardBorder(8));

        initialsLabel.setPreferredSize(new Dimension(84, 84));
        initialsLabel.setFont(new Font("SansSerif", Font.BOLD, 20));
        initialsLabel.setForeground(Color.WHITE);
        JPanel avatar = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(UiTheme.PRIMARY);
                g2.fillOval(0, 0, getWidth(), getHeight());
                java.io.File photo = photoFile();
                initialsLabel.setVisible(!photo.exists());
                if (photo.exists()) {
                    g2.setClip(new java.awt.geom.Ellipse2D.Float(0, 0, getWidth(), getHeight()));
                    g2.drawImage(new ImageIcon(photo.getPath()).getImage(), 0, 0, getWidth(), getHeight(), null);
                }
                g2.dispose();
            }
        };
        avatar.setOpaque(false);
        avatar.setPreferredSize(new Dimension(84, 84));
        avatar.add(initialsLabel, BorderLayout.CENTER);

        JPanel meta = new JPanel();
        meta.setLayout(new BoxLayout(meta, BoxLayout.Y_AXIS));
        meta.setBackground(Color.WHITE);
        headerName.setFont(new Font("SansSerif", Font.BOLD, 18));
        headerName.setForeground(UiTheme.TEXT_PRIMARY);
        JLabel roleSub = new JLabel(currentUser.getRole().getDisplayName().toUpperCase()
            + "  •  Member ID: " + currentUser.getCode());
        roleSub.setFont(new Font("SansSerif", Font.BOLD, 11));
        roleSub.setForeground(UiTheme.PRIMARY_LIGHT);
        meta.add(headerName);
        meta.add(Box.createVerticalStrut(3));
        meta.add(roleSub);

        banner.add(avatar);
        JButton photoBtn = UiTheme.secondaryButton("Change Photo");
        photoBtn.addActionListener(e -> choosePhoto());
        banner.add(photoBtn);
        banner.add(meta);
        add(banner, BorderLayout.NORTH);

        nameField = new JTextField(currentUser.getFullName(), 22);
        emailField = new JTextField(currentUser.getEmail(), 22);
        phoneField = new JTextField(currentUser.getPhone(), 22);
        addressField = new JTextField(currentUser.getAddress(), 22);
        questionBox.setSelectedItem(currentUser.getSecurityQuestion());
        UiTheme.setPlaceholder(answerField, "Leave blank to keep current answer");
        UiTheme.setPlaceholder(currentPwField, "Enter current password");
        UiTheme.setPlaceholder(newPwField, "Min 6 chars with letter & number");
        UiTheme.setPlaceholder(confirmPwField, "Re-enter new password");

        JPanel cardsRow = new JPanel(new GridLayout(1, 2, 16, 0));
        cardsRow.setBackground(UiTheme.BG_CANVAS);
        cardsRow.add(buildProfileCard());
        cardsRow.add(buildPasswordCard());

        // Wrap in BorderLayout.NORTH so cards sit snugly at the top instead of stretching awkwardly
        JPanel topAnchored = new JPanel(new BorderLayout());
        topAnchored.setBackground(UiTheme.BG_CANVAS);
        topAnchored.add(cardsRow, BorderLayout.NORTH);
        add(topAnchored, BorderLayout.CENTER);

        updateHeaderAvatar();
        colorCards(this, new int[1]);
    }

    private void updateHeaderAvatar() {
        String name = currentUser.getFullName().trim();
        headerName.setText(name);
        String[] parts = name.split("\\s+");
        String initials = parts.length >= 2
            ? ("" + parts[0].charAt(0) + parts[parts.length - 1].charAt(0)).toUpperCase()
            : name.substring(0, Math.min(2, name.length())).toUpperCase();
        initialsLabel.setText(initials);
    }

    private JPanel buildProfileCard() {
        JPanel card = new JPanel(new BorderLayout(0, 12));
        card.setBackground(Color.WHITE);
        card.setBorder(UiTheme.cardBorder(20));

        JLabel title = new JLabel("Personal Information");
        title.setFont(UiTheme.FONT_HEADER);
        title.setForeground(UiTheme.PRIMARY);
        card.add(title, BorderLayout.NORTH);

        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(Color.WHITE);
        GridBagConstraints gc = new GridBagConstraints();
        gc.insets = new Insets(6, 0, 6, 8);
        gc.fill = GridBagConstraints.HORIZONTAL;
        gc.anchor = GridBagConstraints.WEST;

        addRow(form, gc, 0, "Full Name:", nameField);
        addRow(form, gc, 1, "Email:", emailField);
        addRow(form, gc, 2, "Phone:", phoneField);
        addRow(form, gc, 3, "Address:", addressField);
        addRow(form, gc, 4, "Security Question:", questionBox);
        addRow(form, gc, 5, "New Answer:", answerField);

        JButton saveBtn = UiTheme.primaryButton("Save Profile Changes");
        saveBtn.addActionListener(e -> handleSaveProfile());
        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 4));
        footer.setBackground(Color.WHITE);
        footer.add(saveBtn);

        card.add(form, BorderLayout.CENTER);
        card.add(footer, BorderLayout.SOUTH);
        return card;
    }

    private JPanel buildPasswordCard() {
        JPanel card = new JPanel(new BorderLayout(0, 12));
        card.setBackground(Color.WHITE);
        card.setBorder(UiTheme.cardBorder(20));

        JLabel title = new JLabel("Security & Password");
        title.setFont(UiTheme.FONT_HEADER);
        title.setForeground(UiTheme.PRIMARY);
        card.add(title, BorderLayout.NORTH);

        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(Color.WHITE);
        GridBagConstraints gc = new GridBagConstraints();
        gc.insets = new Insets(8, 0, 8, 8);
        gc.fill = GridBagConstraints.HORIZONTAL;
        gc.anchor = GridBagConstraints.NORTHWEST;

        addRow(form, gc, 0, "Current Password:", currentPwField);
        addRow(form, gc, 1, "New Password:", newPwField);
        addRow(form, gc, 2, "Confirm Password:", confirmPwField);

        gc.gridx = 0; gc.gridy = 3; gc.gridwidth = 2;
        JLabel tip = new JLabel("<html><div style='color:#64748b;font-size:11px;padding-top:6px;'>"
            + "Tip: Passwords are encrypted using salted PBKDF2-HMAC-SHA256 before saving to MySQL."
            + "</div></html>");
        form.add(tip, gc);

        JButton pwBtn = UiTheme.successButton("Update Password");
        pwBtn.addActionListener(e -> handleChangePassword());
        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 4));
        footer.setBackground(Color.WHITE);
        footer.add(pwBtn);

        card.add(form, BorderLayout.CENTER);
        card.add(footer, BorderLayout.SOUTH);
        return card;
    }

    private void addRow(JPanel p, GridBagConstraints gc, int row, String label, java.awt.Component comp) {
        gc.gridx = 0; gc.gridy = row; gc.weightx = 0.34; gc.gridwidth = 1;
        JLabel l = new JLabel(label);
        l.setFont(UiTheme.FONT_SUBHEADER);
        l.setForeground(UiTheme.TEXT_PRIMARY);
        p.add(l, gc);
        gc.gridx = 1; gc.weightx = 0.66;
        p.add(comp, gc);
    }

    private void handleSaveProfile() {
        AsyncTask.run(
            this,
            () -> ServiceRegistry.get().auth().updateProfile(
                currentUser.getId(),
                nameField.getText(),
                emailField.getText(),
                phoneField.getText(),
                addressField.getText(),
                (String) questionBox.getSelectedItem(),
                answerField.getText()
            ),
            updated -> {
                currentUser.setFullName(updated.getFullName());
                currentUser.setEmail(updated.getEmail());
                currentUser.setPhone(updated.getPhone());
                currentUser.setAddress(updated.getAddress());
                currentUser.setSecurityQuestion(updated.getSecurityQuestion());
                answerField.setText("");
                updateHeaderAvatar();
                UiTheme.showInfo(this, "Profile updated successfully!");
                if (onProfileUpdated != null) onProfileUpdated.run();
            }
        );
    }

    private void handleChangePassword() {
        String curr = new String(currentPwField.getPassword());
        String next = new String(newPwField.getPassword());
        String confirm = new String(confirmPwField.getPassword());
        AsyncTask.run(
            this,
            () -> {
                ServiceRegistry.get().auth().changePassword(currentUser.getId(), curr, next, confirm);
                return Boolean.TRUE;
            },
            ok -> {
                currentPwField.setText("");
                newPwField.setText("");
                confirmPwField.setText("");
                UiTheme.showInfo(this, "Password changed successfully!");
            }
        );
    }

    private java.io.File photoFile() {
        return new java.io.File("images/avatars/" + currentUser.getCode() + ".png");
    }

    private void choosePhoto() {
        JFileChooser chooser = new JFileChooser();
        chooser.setFileFilter(new javax.swing.filechooser.FileNameExtensionFilter("Images", "png", "jpg", "jpeg"));
        if (chooser.showOpenDialog(this) != JFileChooser.APPROVE_OPTION) return;
        try {
            java.awt.image.BufferedImage src = javax.imageio.ImageIO.read(chooser.getSelectedFile());
            if (src == null) throw new java.io.IOException("Not a readable image.");
            int side = Math.min(src.getWidth(), src.getHeight());
            java.awt.image.BufferedImage out = new java.awt.image.BufferedImage(256, 256,
                java.awt.image.BufferedImage.TYPE_INT_RGB);
            java.awt.Graphics2D g = out.createGraphics();
            g.drawImage(src.getSubimage((src.getWidth() - side) / 2, (src.getHeight() - side) / 2, side, side)
                .getScaledInstance(256, 256, java.awt.Image.SCALE_SMOOTH), 0, 0, null);
            g.dispose();
            photoFile().getParentFile().mkdirs();
            javax.imageio.ImageIO.write(out, "png", photoFile());
            new ImageIcon(photoFile().getPath()).getImage().flush();
            repaint();
        } catch (java.io.IOException ex) {
            JOptionPane.showMessageDialog(this, "Could not use that picture: " + ex.getMessage());
        }
    }

    private static void colorCards(java.awt.Container parent, int[] next) {
        for (java.awt.Component child : parent.getComponents()) {
            if (child instanceof JPanel p && p.getBorder() != null && p.isOpaque()) {
                int[] tints = {0xEDE9FE, 0xE0F2FE, 0xFCE7F3};
                p.setBackground(new java.awt.Color(tints[next[0]++ % 3]));
                for (java.awt.Component inner : p.getComponents()) {
                    if (inner instanceof JPanel q) q.setOpaque(false);
                }
            } else if (child instanceof java.awt.Container c) {
                colorCards(c, next);
            }
        }
    }
}

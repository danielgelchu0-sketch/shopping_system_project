package com.shopping.ui.auth;

import com.shopping.config.AppConfig;
import com.shopping.service.ServiceRegistry;
import com.shopping.ui.components.AsyncTask;
import com.shopping.ui.components.UiTheme;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.Window;

/**
 * Customer self-registration modal with clean header banner and security question setup.
 */
public class SignUpDialog extends JDialog {

    private final JTextField nameField = new JTextField(22);
    private final JTextField emailField = new JTextField(22);
    private final JTextField phoneField = new JTextField(22);
    private final JTextField addressField = new JTextField(22);
    private final JPasswordField passField = new JPasswordField(22);
    private final JPasswordField confirmField = new JPasswordField(22);
    private final JComboBox<String> questionBox = new JComboBox<>(AppConfig.SECURITY_QUESTIONS);
    private final JTextField answerField = new JTextField(22);
    private final JButton submitBtn = UiTheme.successButton("Create Account");

    public SignUpDialog(Window owner) {
        super(owner, "Create Customer Account", ModalityType.APPLICATION_MODAL);
        setSize(500, 520);
        setResizable(false);
        setLocationRelativeTo(owner);
        setLayout(new BorderLayout());

        // Header banner
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(UiTheme.PRIMARY);
        header.setBorder(BorderFactory.createEmptyBorder(14, 22, 14, 22));
        JLabel title = new JLabel("Create Your Account");
        title.setFont(UiTheme.FONT_HEADER);
        title.setForeground(Color.WHITE);
        JLabel sub = new JLabel("Join to browse products, build your cart, and track orders.");
        sub.setForeground(new Color(203, 213, 225));
        header.add(title, BorderLayout.NORTH);
        header.add(sub, BorderLayout.SOUTH);
        add(header, BorderLayout.NORTH);

        UiTheme.setPlaceholder(nameField, "e.g. Abebe Kebede");
        UiTheme.setPlaceholder(emailField, "you@example.com");
        UiTheme.setPlaceholder(phoneField, "0912345678");
        UiTheme.setPlaceholder(addressField, "City, Sub-city / Kebele");
        UiTheme.setPlaceholder(passField, "Min 6 chars with letter & number");
        UiTheme.setPlaceholder(confirmField, "Re-enter password");
        UiTheme.setPlaceholder(answerField, "Used for password recovery");

        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(Color.WHITE);
        UiTheme.setPadding(form, 18, 22, 10, 22);

        GridBagConstraints gc = new GridBagConstraints();
        gc.insets = new Insets(6, 6, 6, 6);
        gc.anchor = GridBagConstraints.WEST;
        gc.fill = GridBagConstraints.HORIZONTAL;

        addRow(form, gc, 0, "Full Name:", nameField);
        addRow(form, gc, 1, "Email Address:", emailField);
        addRow(form, gc, 2, "Phone Number:", phoneField);
        addRow(form, gc, 3, "Delivery Address:", addressField);
        addRow(form, gc, 4, "Password:", passField);
        addRow(form, gc, 5, "Confirm Password:", confirmField);
        addRow(form, gc, 6, "Security Question:", questionBox);
        addRow(form, gc, 7, "Security Answer:", answerField);
        add(form, BorderLayout.CENTER);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 12));
        buttons.setBackground(UiTheme.BG_CANVAS);
        buttons.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, UiTheme.BORDER_LIGHT));
        JButton cancelBtn = UiTheme.secondaryButton("Cancel");
        cancelBtn.addActionListener(e -> dispose());
        submitBtn.addActionListener(e -> handleRegister());
        buttons.add(cancelBtn);
        buttons.add(submitBtn);
        add(buttons, BorderLayout.SOUTH);

        getRootPane().setDefaultButton(submitBtn);
    }

    private void addRow(JPanel panel, GridBagConstraints gc, int row, String label, java.awt.Component field) {
        gc.gridx = 0; gc.gridy = row; gc.weightx = 0.34;
        JLabel lbl = new JLabel(label);
        lbl.setFont(UiTheme.FONT_SUBHEADER);
        panel.add(lbl, gc);
        gc.gridx = 1; gc.weightx = 0.66;
        panel.add(field, gc);
    }

    private void handleRegister() {
        submitBtn.setEnabled(false);
        AsyncTask.run(
            this,
            () -> ServiceRegistry.get().auth().registerCustomer(
                nameField.getText(), emailField.getText(), phoneField.getText(),
                addressField.getText(), new String(passField.getPassword()),
                new String(confirmField.getPassword()),
                (String) questionBox.getSelectedItem(), answerField.getText()),
            created -> {
                submitBtn.setEnabled(true);
                UiTheme.showInfo(this, "Account created successfully!\nYour Customer ID: " + created.getCode()
                    + "\nYou can now sign in.");
                dispose();
            },
            err -> {
                submitBtn.setEnabled(true);
                UiTheme.showError(this, AsyncTask.extractMessage(err));
            }
        );
    }
}

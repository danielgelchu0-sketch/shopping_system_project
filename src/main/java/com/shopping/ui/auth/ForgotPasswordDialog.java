package com.shopping.ui.auth;

import com.shopping.service.ServiceRegistry;
import com.shopping.ui.components.AsyncTask;
import com.shopping.ui.components.UiTheme;

import javax.swing.BorderFactory;
import javax.swing.JButton;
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
 * Polished two-step offline password recovery dialog using security question verification.
 */
public class ForgotPasswordDialog extends JDialog {

    private final JTextField emailField = new JTextField(20);
    private final JButton findBtn = UiTheme.primaryButton("Find Account");
    private final JLabel questionLabel = new JLabel("Enter your registered email to retrieve your security question.");
    private final JTextField answerField = new JTextField(20);
    private final JPasswordField newPassField = new JPasswordField(20);
    private final JPasswordField confirmPassField = new JPasswordField(20);
    private final JButton resetBtn = UiTheme.successButton("Reset Password");

    private String verifiedEmail;

    public ForgotPasswordDialog(Window owner) {
        super(owner, "Forgot Password - Account Recovery", ModalityType.APPLICATION_MODAL);
        setSize(520, 390);
        setResizable(false);
        setLocationRelativeTo(owner);
        setLayout(new BorderLayout());

        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(UiTheme.PRIMARY);
        header.setBorder(BorderFactory.createEmptyBorder(14, 22, 14, 22));
        JLabel title = new JLabel("Account Recovery");
        title.setFont(UiTheme.FONT_HEADER);
        title.setForeground(Color.WHITE);
        JLabel sub = new JLabel("Verify your security question to set a new password.");
        sub.setForeground(new Color(203, 213, 225));
        header.add(title, BorderLayout.NORTH);
        header.add(sub, BorderLayout.SOUTH);
        add(header, BorderLayout.NORTH);

        UiTheme.setPlaceholder(emailField, "you@example.com");
        UiTheme.setPlaceholder(answerField, "Your answer");
        UiTheme.setPlaceholder(newPassField, "Min 6 chars with letter & number");
        UiTheme.setPlaceholder(confirmPassField, "Re-enter new password");

        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(Color.WHITE);
        UiTheme.setPadding(form, 18, 22, 12, 22);

        GridBagConstraints gc = new GridBagConstraints();
        gc.insets = new Insets(7, 6, 7, 6);
        gc.anchor = GridBagConstraints.WEST;
        gc.fill = GridBagConstraints.HORIZONTAL;

        gc.gridx = 0; gc.gridy = 0; gc.weightx = 0.25;
        JLabel el = new JLabel("Email:");
        el.setFont(UiTheme.FONT_SUBHEADER);
        form.add(el, gc);
        gc.gridx = 1; gc.weightx = 0.52;
        form.add(emailField, gc);
        gc.gridx = 2; gc.weightx = 0.23;
        form.add(findBtn, gc);

        gc.gridx = 0; gc.gridy = 1; gc.gridwidth = 3; gc.weightx = 1.0;
        questionLabel.setFont(UiTheme.FONT_SUBHEADER);
        questionLabel.setForeground(UiTheme.PRIMARY);
        questionLabel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(UiTheme.BORDER_LIGHT, 1, true),
            BorderFactory.createEmptyBorder(8, 10, 8, 10)
        ));
        questionLabel.setOpaque(true);
        questionLabel.setBackground(UiTheme.ZEBRA_ROW);
        form.add(questionLabel, gc);

        gc.gridwidth = 1;
        addWideRow(form, gc, 2, "Answer:", answerField);
        addWideRow(form, gc, 3, "New Password:", newPassField);
        addWideRow(form, gc, 4, "Confirm:", confirmPassField);

        setStepTwoEnabled(false);
        add(form, BorderLayout.CENTER);

        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 12));
        footer.setBackground(UiTheme.BG_CANVAS);
        footer.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, UiTheme.BORDER_LIGHT));
        JButton closeBtn = UiTheme.secondaryButton("Cancel");
        closeBtn.addActionListener(e -> dispose());
        footer.add(closeBtn);
        footer.add(resetBtn);
        add(footer, BorderLayout.SOUTH);

        findBtn.addActionListener(e -> handleFindAccount());
        resetBtn.addActionListener(e -> handleResetPassword());
    }

    private void addWideRow(JPanel form, GridBagConstraints gc, int row, String label, java.awt.Component field) {
        gc.gridx = 0; gc.gridy = row; gc.weightx = 0.25; gc.gridwidth = 1;
        JLabel l = new JLabel(label);
        l.setFont(UiTheme.FONT_SUBHEADER);
        form.add(l, gc);
        gc.gridx = 1; gc.gridwidth = 2; gc.weightx = 0.75;
        form.add(field, gc);
    }

    private void setStepTwoEnabled(boolean enabled) {
        answerField.setEnabled(enabled);
        newPassField.setEnabled(enabled);
        confirmPassField.setEnabled(enabled);
        resetBtn.setEnabled(enabled);
    }

    private void handleFindAccount() {
        String email = emailField.getText().trim();
        findBtn.setEnabled(false);
        AsyncTask.run(
            this,
            () -> ServiceRegistry.get().auth().getSecurityQuestionByEmail(email),
            question -> {
                findBtn.setEnabled(true);
                verifiedEmail = email;
                questionLabel.setText("Security Question: " + question);
                setStepTwoEnabled(true);
                answerField.requestFocusInWindow();
            },
            err -> {
                findBtn.setEnabled(true);
                setStepTwoEnabled(false);
                UiTheme.showError(this, AsyncTask.extractMessage(err));
            }
        );
    }

    private void handleResetPassword() {
        resetBtn.setEnabled(false);
        AsyncTask.run(
            this,
            () -> {
                ServiceRegistry.get().auth().resetPassword(
                    verifiedEmail, answerField.getText(),
                    new String(newPassField.getPassword()),
                    new String(confirmPassField.getPassword()));
                return Boolean.TRUE;
            },
            ok -> {
                resetBtn.setEnabled(true);
                UiTheme.showInfo(this, "Password reset successfully!\nYou can now sign in with your new password.");
                dispose();
            },
            err -> {
                resetBtn.setEnabled(true);
                UiTheme.showError(this, AsyncTask.extractMessage(err));
            }
        );
    }
}

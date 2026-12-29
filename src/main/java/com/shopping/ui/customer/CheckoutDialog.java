package com.shopping.ui.customer;

import com.shopping.model.Order;
import com.shopping.model.PaymentMethod;
import com.shopping.model.User;
import com.shopping.service.ServiceRegistry;
import com.shopping.ui.components.AsyncTask;
import com.shopping.ui.components.UiTheme;
import com.shopping.util.PricingUtil;

import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.Window;
import java.util.function.Consumer;

/**
 * Checkout & Payment modal executing the atomic JDBC order transaction.
 */
public class CheckoutDialog extends JDialog {

    private final User currentUser;
    private final Consumer<Order> onSuccess;

    private final JTextField addressField;
    private final JComboBox<PaymentMethod> methodBox = new JComboBox<>(PaymentMethod.values());
    private final JTextField refField = new JTextField(22);
    private final JLabel refHint = new JLabel("Not required for Cash on Delivery.");
    private final JButton placeBtn = UiTheme.successButton("Confirm & Place Order");

    java.util.Set<Integer> onlyProductIds;

    public CheckoutDialog(Window owner, User currentUser, PricingUtil.OrderTotals totals,
                          Consumer<Order> onSuccess) {
        super(owner, "Checkout & Payment", ModalityType.APPLICATION_MODAL);
        this.currentUser = currentUser;
        this.onSuccess = onSuccess;

        setSize(490, 390);
        setLocationRelativeTo(owner);
        setLayout(new BorderLayout(10, 10));

        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(UiTheme.CARD_BG);
        UiTheme.setPadding(form, 18, 22, 10, 22);

        GridBagConstraints gc = new GridBagConstraints();
        gc.insets = new Insets(6, 6, 6, 6);
        gc.fill = GridBagConstraints.HORIZONTAL;
        gc.anchor = GridBagConstraints.WEST;

        addressField = new JTextField(currentUser.getAddress(), 22);

        addRow(form, gc, 0, "Shipping Address:", addressField);
        addRow(form, gc, 1, "Payment Method:", methodBox);
        addRow(form, gc, 2, "Reference Code:", refField);

        gc.gridx = 1; gc.gridy = 3;
        refHint.setForeground(UiTheme.TEXT_MUTED);
        form.add(refHint, gc);

        // Totals box
        JPanel totalsBox = new JPanel(new GridBagLayout());
        totalsBox.setBackground(UiTheme.BG_CANVAS);
        totalsBox.setBorder(UiTheme.cardBorder(10));
        GridBagConstraints tc = new GridBagConstraints();
        tc.insets = new Insets(2, 6, 2, 6);
        tc.fill = GridBagConstraints.HORIZONTAL;
        addTotalRow(totalsBox, tc, 0, "Subtotal:", PricingUtil.formatCurrency(totals.subtotal()));
        addTotalRow(totalsBox, tc, 1, "Discounts:", "-" + PricingUtil.formatCurrency(totals.discountTotal()));
        addTotalRow(totalsBox, tc, 2, "VAT (15%):", PricingUtil.formatCurrency(totals.taxAmount()));
        addTotalRow(totalsBox, tc, 3, "Delivery Fee:", PricingUtil.formatCurrency(totals.deliveryFee()));
        addTotalRow(totalsBox, tc, 4, "Total Payable:", PricingUtil.formatCurrency(totals.totalCost()));

        gc.gridx = 0; gc.gridy = 4; gc.gridwidth = 2;
        form.add(totalsBox, gc);

        add(form, BorderLayout.CENTER);

        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 10));
        JButton cancelBtn = UiTheme.secondaryButton("Cancel");
        cancelBtn.addActionListener(e -> dispose());
        footer.add(cancelBtn);
        footer.add(placeBtn);
        add(footer, BorderLayout.SOUTH);

        methodBox.addActionListener(e -> updateReferenceRequirement());
        updateReferenceRequirement();
        placeBtn.addActionListener(e -> handlePlaceOrder());
    }

    private void addRow(JPanel p, GridBagConstraints gc, int row, String label, java.awt.Component comp) {
        gc.gridx = 0; gc.gridy = row; gc.weightx = 0.35;
        JLabel l = new JLabel(label);
        l.setFont(UiTheme.FONT_SUBHEADER);
        p.add(l, gc);
        gc.gridx = 1; gc.weightx = 0.65;
        p.add(comp, gc);
    }

    private void addTotalRow(JPanel p, GridBagConstraints tc, int row, String label, String value) {
        tc.gridx = 0; tc.gridy = row; tc.weightx = 0.5;
        JLabel l = new JLabel(label);
        if (row == 4) l.setFont(UiTheme.FONT_SUBHEADER);
        p.add(l, tc);
        tc.gridx = 1; tc.weightx = 0.5;
        JLabel v = new JLabel(value, JLabel.RIGHT);
        if (row == 4) {
            v.setFont(UiTheme.FONT_HEADER);
            v.setForeground(UiTheme.PRIMARY);
        }
        p.add(v, tc);
    }

    private void updateReferenceRequirement() {
        PaymentMethod method = (PaymentMethod) methodBox.getSelectedItem();
        boolean cod = method == PaymentMethod.CASH_ON_DELIVERY;
        refField.setEnabled(!cod);
        if (cod) {
            refField.setText("");
            refHint.setText("Optional for Cash on Delivery (auto-assigned).");
        } else {
            refHint.setText("Required (e.g. Telebirr/Bank transaction ID).");
        }
    }

    private void handlePlaceOrder() {
        placeBtn.setEnabled(false);
        String address = addressField.getText();
        PaymentMethod method = (PaymentMethod) methodBox.getSelectedItem();
        String ref = refField.getText();

        AsyncTask.run(
            this,
            () -> ServiceRegistry.get().orders().placeOrder(currentUser.getId(), address, method, ref, onlyProductIds),
            order -> {
                placeBtn.setEnabled(true);
                dispose();
                UiTheme.showInfo(getOwner(), "Order " + order.getCode() + " placed successfully!");
                if (onSuccess != null) onSuccess.accept(order);
            },
            err -> {
                placeBtn.setEnabled(true);
                UiTheme.showError(this, AsyncTask.extractMessage(err));
            }
        );
    }
}

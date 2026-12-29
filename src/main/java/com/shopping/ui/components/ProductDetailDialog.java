package com.shopping.ui.components;

import com.shopping.model.Product;
import com.shopping.util.ImageUtil;
import com.shopping.util.PricingUtil;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JSpinner;
import javax.swing.JTextArea;
import javax.swing.SpinnerNumberModel;
import javax.swing.SwingConstants;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Window;
import java.math.BigDecimal;
import java.util.function.BiConsumer;

/**
 * Rich product detail modal opened when clicking any product card or table row.
 */
public class ProductDetailDialog extends JDialog {

    public ProductDetailDialog(Window owner, Product product, BiConsumer<Product, Integer> onAddToCart) {
        super(owner, product.getName(), ModalityType.APPLICATION_MODAL);
        setSize(680, 410);
        setResizable(false);
        setLocationRelativeTo(owner);

        JPanel root = new JPanel(new BorderLayout(20, 0));
        root.setBackground(Color.WHITE);
        UiTheme.setPadding(root, 20, 22, 20, 22);

        // Left: Large studio image
        JLabel imageLbl = new JLabel(ImageUtil.loadScaledIcon(product.getImagePath(), 290, 220));
        imageLbl.setHorizontalAlignment(SwingConstants.CENTER);
        imageLbl.setBorder(BorderFactory.createLineBorder(UiTheme.BORDER_LIGHT));
        imageLbl.setPreferredSize(new Dimension(296, 226));
        JPanel imgWrap = new JPanel(new BorderLayout());
        imgWrap.setBackground(new Color(244, 246, 249));
        imgWrap.add(imageLbl, BorderLayout.CENTER);
        root.add(imgWrap, BorderLayout.WEST);

        // Right: Details + qty + Add to Cart
        JPanel details = new JPanel();
        details.setLayout(new BoxLayout(details, BoxLayout.Y_AXIS));
        details.setBackground(Color.WHITE);

        JLabel catLbl = new JLabel(product.getCategoryName().toUpperCase() + "  •  " + product.getCode());
        catLbl.setFont(new Font("SansSerif", Font.BOLD, 11));
        catLbl.setForeground(UiTheme.TEXT_MUTED);
        catLbl.setAlignmentX(LEFT_ALIGNMENT);

        JLabel titleLbl = new JLabel(product.getName());
        titleLbl.setFont(new Font("SansSerif", Font.BOLD, 21));
        titleLbl.setForeground(UiTheme.PRIMARY);
        titleLbl.setAlignmentX(LEFT_ALIGNMENT);

        String priceHtml;
        if (product.getDiscountPercent().compareTo(BigDecimal.ZERO) > 0) {
            String pct = product.getDiscountPercent().stripTrailingZeros().toPlainString();
            priceHtml = "<html><span style='font-size:20px;font-weight:bold;color:#1e3a5f;'>"
                + PricingUtil.formatCurrency(product.getDiscountedPrice()) + "</span><br>"
                + "<span style='font-size:13px;color:#94a3b8;text-decoration:line-through;'>"
                + PricingUtil.formatCurrency(product.getPrice()) + "</span>&nbsp;&nbsp;"
                + "<span style='font-size:12px;font-weight:bold;color:#dc2626;'>Save " + pct + "%</span></html>";
        } else {
            priceHtml = "<html><span style='font-size:20px;font-weight:bold;color:#1e3a5f;'>"
                + PricingUtil.formatCurrency(product.getPrice()) + "</span></html>";
        }
        JLabel priceLbl = new JLabel(priceHtml);
        priceLbl.setAlignmentX(LEFT_ALIGNMENT);

        JLabel stockLbl = new JLabel(product.getAvailabilityLabel());
        stockLbl.setFont(UiTheme.FONT_SUBHEADER);
        stockLbl.setForeground(product.isInStock()
            ? (product.isLowStock() ? UiTheme.WARNING : UiTheme.SUCCESS)
            : UiTheme.DANGER);
        stockLbl.setAlignmentX(LEFT_ALIGNMENT);

        JTextArea desc = new JTextArea(product.getDescription() != null && !product.getDescription().isBlank()
            ? product.getDescription() : "No description available.");
        desc.setEditable(false);
        desc.setLineWrap(true);
        desc.setWrapStyleWord(true);
        desc.setFont(UiTheme.FONT_BODY);
        desc.setForeground(UiTheme.TEXT_PRIMARY);
        desc.setBackground(new Color(248, 250, 252));
        desc.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(UiTheme.BORDER_LIGHT),
            BorderFactory.createEmptyBorder(10, 10, 10, 10)
        ));
        desc.setMaximumSize(new Dimension(340, 110));
        desc.setAlignmentX(LEFT_ALIGNMENT);

        JPanel actionRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        actionRow.setBackground(Color.WHITE);
        actionRow.setAlignmentX(LEFT_ALIGNMENT);
        JSpinner qtySpinner = new JSpinner(new SpinnerNumberModel(1, 1, Math.max(1, product.getStock()), 1));
        qtySpinner.setPreferredSize(new Dimension(68, 34));
        qtySpinner.setEnabled(product.isInStock());

        JButton addBtn = product.isInStock() ? UiTheme.successButton("Add to Cart") : UiTheme.secondaryButton("Out of Stock");
        addBtn.setEnabled(product.isInStock());
        addBtn.setPreferredSize(new Dimension(145, 36));
        addBtn.addActionListener(e -> {
            int qty = (int) qtySpinner.getValue();
            dispose();
            onAddToCart.accept(product, qty);
        });

        JButton closeBtn = UiTheme.secondaryButton("Close");
        closeBtn.setPreferredSize(new Dimension(80, 36));
        closeBtn.addActionListener(e -> dispose());

        actionRow.add(new JLabel("Qty:"));
        actionRow.add(qtySpinner);
        actionRow.add(addBtn);
        actionRow.add(closeBtn);

        details.add(catLbl);
        details.add(Box.createVerticalStrut(4));
        details.add(titleLbl);
        details.add(Box.createVerticalStrut(10));
        details.add(priceLbl);
        details.add(Box.createVerticalStrut(6));
        details.add(stockLbl);
        details.add(Box.createVerticalStrut(12));
        details.add(desc);
        details.add(Box.createVerticalGlue());
        details.add(actionRow);

        root.add(details, BorderLayout.CENTER);
        setContentPane(root);
    }
}

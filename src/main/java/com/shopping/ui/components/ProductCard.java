package com.shopping.ui.components;

import com.shopping.model.Product;
import com.shopping.util.ImageUtil;
import com.shopping.util.PricingUtil;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JLayeredPane;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.border.Border;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.math.BigDecimal;
import java.util.function.Consumer;

/**
 * Modern e-commerce product card for the Customer Catalog grid.
 * Displays studio product photo, discount badge, stock status pill, category tag,
 * wrapped title, strikethrough original price + bold discounted ETB price, and quick Add-to-Cart.
 */
public class ProductCard extends JPanel {

    private static final int CARD_W = 232;
    private static final int CARD_H = 318;
    private static final int IMG_W = 212;
    private static final int IMG_H = 152;

    private static final Border NORMAL_BORDER = BorderFactory.createEmptyBorder(12, 14, 18, 16);
    private static final Border HOVER_BORDER = BorderFactory.createEmptyBorder(12, 14, 18, 16);

    public ProductCard(Product product, Consumer<Product> onViewDetails, Consumer<Product> onQuickAdd) {
        this.category = String.valueOf(product.getCategoryName());
        setLayout(new BorderLayout(0, 6));
        setBackground(Color.WHITE);
        setBorder(NORMAL_BORDER);
        setPreferredSize(new Dimension(CARD_W, CARD_H));
        setMaximumSize(new Dimension(CARD_W, CARD_H));
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        // Layered image area with corner discount & stock badges
        JLayeredPane imgLayer = new JLayeredPane();
        imgLayer.setPreferredSize(new Dimension(IMG_W, IMG_H));
        imgLayer.setOpaque(true);
        imgLayer.setBackground(new Color(244, 246, 249));

        JLabel imgLabel = new JLabel(ImageUtil.createPlaceholderIcon(IMG_W, IMG_H));
        imgLabel.setBounds(0, 0, IMG_W, IMG_H);
        imgLabel.setHorizontalAlignment(SwingConstants.CENTER);
        imgLayer.add(imgLabel, Integer.valueOf(0));

        // Load actual image asynchronously off EDT so scrolling/rendering stays instant
        if (product.getImagePath() != null && !product.getImagePath().isBlank()) {
            String path = product.getImagePath();
            AsyncTask.run(null,
                () -> ImageUtil.loadScaledIcon(path, IMG_W, IMG_H),
                (ImageIcon icon) -> imgLabel.setIcon(icon),
                err -> { /* keep placeholder */ });
        }

        // Discount badge (top-left)
        if (product.getDiscountPercent().compareTo(BigDecimal.ZERO) > 0) {
            String pct = product.getDiscountPercent().stripTrailingZeros().toPlainString();
            JLabel discBadge = createOverlayPill("-" + pct + "%",
                new Color(220, 38, 38), Color.WHITE);
            discBadge.setBounds(8, 8, 52, 22);
            imgLayer.add(discBadge, Integer.valueOf(1));
        }

        // Stock badge (top-right)
        if (!product.isInStock()) {
            JLabel outBadge = createOverlayPill("OUT OF STOCK",
                new Color(153, 27, 27), Color.WHITE);
            outBadge.setBounds(IMG_W - 96, 8, 88, 22);
            imgLayer.add(outBadge, Integer.valueOf(1));
        } else if (product.isLowStock()) {
            JLabel lowBadge = createOverlayPill("ONLY " + product.getStock() + " LEFT",
                new Color(180, 83, 9), Color.WHITE);
            lowBadge.setBounds(IMG_W - 90, 8, 82, 22);
            imgLayer.add(lowBadge, Integer.valueOf(1));
        }

        add(imgLayer, BorderLayout.NORTH);

        // Info section
        JPanel info = new JPanel();
        info.setLayout(new BoxLayout(info, BoxLayout.Y_AXIS));
        info.setBackground(Color.WHITE);

        JLabel catLbl = new JLabel(product.getCategoryName().toUpperCase());
        catLbl.setFont(new Font("SansSerif", Font.BOLD, 10));
        catLbl.setForeground(UiTheme.TEXT_MUTED);
        catLbl.setAlignmentX(LEFT_ALIGNMENT);

        JLabel nameLbl = new JLabel("<html><div style='width:190px;'>"
            + escapeHtml(product.getName()) + "</div></html>");
        nameLbl.setFont(new Font("SansSerif", Font.BOLD, 13));
        nameLbl.setForeground(UiTheme.TEXT_PRIMARY);
        nameLbl.setAlignmentX(LEFT_ALIGNMENT);

        String priceHtml;
        if (product.getDiscountPercent().compareTo(BigDecimal.ZERO) > 0) {
            priceHtml = "<html><span style='font-size:13px;font-weight:bold;color:#1e3a5f;'>"
                + PricingUtil.formatCurrency(product.getDiscountedPrice()) + "</span><br>"
                + "<span style='font-size:10px;color:#94a3b8;text-decoration:line-through;'>"
                + PricingUtil.formatCurrency(product.getPrice()) + "</span></html>";
        } else {
            priceHtml = "<html><span style='font-size:13px;font-weight:bold;color:#1e3a5f;'>"
                + PricingUtil.formatCurrency(product.getPrice()) + "</span><br>"
                + "<span style='font-size:10px;color:#16a34a;'>"
                + (product.isInStock() ? "In Stock (" + product.getStock() + ")" : " ") + "</span></html>";
        }
        JLabel priceLbl = new JLabel(priceHtml);
        priceLbl.setAlignmentX(LEFT_ALIGNMENT);

        info.add(catLbl);
        info.add(Box.createVerticalStrut(3));
        info.add(nameLbl);
        info.add(Box.createVerticalGlue());
        info.add(priceLbl);
        add(info, BorderLayout.CENTER);

        // Action button
        JButton addBtn;
        if (product.isInStock()) {
            addBtn = UiTheme.primaryButton("Add to Cart");
            addBtn.setIcon(VectorIcons.of(VectorIcons.Type.CART, 14, Color.WHITE));
            addBtn.addActionListener(e -> onQuickAdd.accept(product));
        } else {
            addBtn = new JButton("Out of Stock");
            addBtn.setEnabled(false);
            addBtn.setFont(UiTheme.FONT_SUBHEADER);
        }
        addBtn.setPreferredSize(new Dimension(IMG_W, 34));
        addBtn.setMaximumSize(new Dimension(IMG_W, 34));
        add(addBtn, BorderLayout.SOUTH);

        // Click card/image to view full details + hover highlight
        MouseAdapter cardMouse = new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                onViewDetails.accept(product);
            }

            @Override
            public void mouseEntered(MouseEvent e) {
                setBorder(HOVER_BORDER);
            }

            @Override
            public void mouseExited(MouseEvent e) {
                if (!contains(e.getPoint())) {
                    setBorder(NORMAL_BORDER);
                }
            }
        };
        addMouseListener(cardMouse);
        imgLayer.addMouseListener(cardMouse);
        imgLabel.addMouseListener(cardMouse);
        info.addMouseListener(cardMouse);
        setOpaque(false);
        clear(this);
    }

    private JLabel createOverlayPill(String text, Color bg, Color fg) {
        JLabel pill = new JLabel(text, SwingConstants.CENTER) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(bg);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        pill.setFont(new Font("SansSerif", Font.BOLD, 10));
        pill.setForeground(fg);
        pill.setOpaque(false);
        return pill;
    }

    private String escapeHtml(String s) {
        return s == null ? "" : s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }

    private final String category;

    private static void clear(java.awt.Container parent) {
        for (java.awt.Component child : parent.getComponents()) {
            if (child instanceof javax.swing.JPanel panel) {
                panel.setOpaque(false);
                clear(panel);
            }
        }
    }

    @Override
    protected void paintComponent(java.awt.Graphics g) {
        Cards.Tile tile = new Cards.Tile(Cards.colorFor(category),
            false, getBorder() == HOVER_BORDER);
        tile.setSize(getSize());
        tile.paintComponent(g);
    }
}

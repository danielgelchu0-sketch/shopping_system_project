package com.shopping.ui.customer;

import com.shopping.config.AppConfig;
import com.shopping.model.User;
import com.shopping.service.ServiceRegistry;
import com.shopping.ui.auth.LoginFrame;
import com.shopping.ui.components.AsyncTask;
import com.shopping.ui.components.UiTheme;
import com.shopping.ui.components.VectorIcons;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTabbedPane;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;

/**
 * Main Customer desktop storefront with branded header, icon tabs, and live cart badge.
 */
public class CustomerFrame extends JFrame {

    private final User currentUser;
    private final JLabel userBadge = new JLabel();
    private final JTabbedPane tabs = new JTabbedPane();

    private final CatalogPanel catalogPanel;
    private final CartPanel cartPanel;
    private final CustomerOrdersPanel ordersPanel;
    private final ProfilePanel profilePanel;

    public CustomerFrame(User currentUser) {
        super(AppConfig.APP_NAME + " - Customer Storefront");
        this.currentUser = currentUser;

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1240, 770);
        setMinimumSize(new Dimension(980, 640));
        setLocationRelativeTo(null);

        // Top navigation bar
        JPanel topBar = new JPanel(new BorderLayout());
        topBar.setBackground(UiTheme.PRIMARY);
        topBar.setBorder(BorderFactory.createEmptyBorder(11, 20, 11, 20));

        JPanel brandBox = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        brandBox.setOpaque(false);
        brandBox.add(new JLabel(VectorIcons.of(VectorIcons.Type.BAG, 26, new Color(147, 197, 253))));
        JLabel brand = new JLabel(AppConfig.APP_NAME);
        brand.setFont(UiTheme.FONT_TITLE);
        brand.setForeground(Color.WHITE);
        brandBox.add(brand);
        topBar.add(brandBox, BorderLayout.WEST);

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 14, 0));
        right.setOpaque(false);

        userBadge.setFont(UiTheme.FONT_BODY);
        userBadge.setForeground(new Color(226, 232, 240));
        updateUserBadge();

        JButton logoutBtn = UiTheme.topBarButton("Logout");
        logoutBtn.setIcon(VectorIcons.of(VectorIcons.Type.LOGOUT, 14, Color.WHITE));
        logoutBtn.addActionListener(e -> logout());

        right.add(userBadge);
        right.add(logoutBtn);
        topBar.add(right, BorderLayout.EAST);

        // Tabs with crisp vector icons
        catalogPanel = new CatalogPanel(currentUser, this::refreshCartState);
        cartPanel = new CartPanel(currentUser, this::handleOrderPlaced,
            this::refreshCartCountOnly, () -> tabs.setSelectedIndex(0));
        ordersPanel = new CustomerOrdersPanel(currentUser, this::refreshAfterCancel);
        profilePanel = new ProfilePanel(currentUser, this::updateUserBadge);

        tabs.setFont(UiTheme.FONT_SUBHEADER);
        tabs.setBackground(Color.WHITE);
        tabs.addTab("Browse Products", VectorIcons.of(VectorIcons.Type.STORE, 16, UiTheme.PRIMARY), catalogPanel);
        tabs.addTab("Shopping Cart (0)", VectorIcons.of(VectorIcons.Type.CART, 16, UiTheme.PRIMARY), cartPanel);
        tabs.addTab("My Orders & Payments", VectorIcons.of(VectorIcons.Type.ORDERS, 16, UiTheme.PRIMARY), ordersPanel);
        tabs.addTab("My Profile", VectorIcons.of(VectorIcons.Type.PROFILE, 16, UiTheme.PRIMARY), profilePanel);

        tabs.addChangeListener(e -> {
            int idx = tabs.getSelectedIndex();
            if (idx == 0) catalogPanel.refresh();
            else if (idx == 1) cartPanel.refresh();
            else if (idx == 2) ordersPanel.refresh();
        });

        setLayout(new BorderLayout());
        add(topBar, BorderLayout.NORTH);
        add(tabs, BorderLayout.CENTER);

        catalogPanel.loadCategoriesAndProducts();
        refreshCartCountOnly();
    }

    private void updateUserBadge() {
        userBadge.setText("Welcome, " + currentUser.getFullName() + " (" + currentUser.getCode() + ")");
    }

    private void refreshCartCountOnly() {
        AsyncTask.run(null,
            () -> ServiceRegistry.get().cart().getCartItemCount(currentUser.getId()),
            count -> tabs.setTitleAt(1, "Shopping Cart (" + count + ")"));
    }

    private void refreshCartState() {
        refreshCartCountOnly();
    }

    private void handleOrderPlaced() {
        refreshCartCountOnly();
        catalogPanel.refresh();
        ordersPanel.refresh();
        tabs.setSelectedIndex(2);
    }

    private void refreshAfterCancel() {
        catalogPanel.refresh();
    }

    private void logout() {
        if (!UiTheme.confirmAction(this, "Logout", "Are you sure you want to sign out?")) {
            return;
        }
        ServiceRegistry.get().auth().logout();
        dispose();
        new LoginFrame().setVisible(true);
    }
}

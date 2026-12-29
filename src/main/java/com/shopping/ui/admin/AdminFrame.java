package com.shopping.ui.admin;

import com.shopping.config.AppConfig;
import com.shopping.model.User;
import com.shopping.service.ServiceRegistry;
import com.shopping.ui.auth.LoginFrame;
import com.shopping.ui.components.UiTheme;
import com.shopping.ui.components.VectorIcons;
import com.shopping.util.BackgroundMonitor;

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
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;

/**
 * Main Administrator workspace with Dashboard KPIs, Catalog/Image management,
 * User management, Order & Payment management, Reports, and a background low-stock monitor thread.
 */
public class AdminFrame extends JFrame {

    private final User currentAdmin;
    private final JLabel alertBadge = new JLabel("Low Stock: -");
    private final BackgroundMonitor lowStockMonitor;

    private final DashboardPanel dashboardPanel;
    private final ProductMgmtPanel productPanel;
    private final CustomerMgmtPanel customerPanel;
    private final OrderMgmtPanel orderPanel;
    private final ReportsPanel reportsPanel;

    public AdminFrame(User currentAdmin) {
        super(AppConfig.APP_NAME + " - Admin Console");
        this.currentAdmin = currentAdmin;

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1260, 780);
        setMinimumSize(new Dimension(1020, 640));
        setLocationRelativeTo(null);

        // Top navigation bar
        JPanel topBar = new JPanel(new BorderLayout());
        topBar.setBackground(UiTheme.PRIMARY);
        topBar.setBorder(BorderFactory.createEmptyBorder(11, 20, 11, 20));

        JPanel brandBox = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        brandBox.setOpaque(false);
        brandBox.add(new JLabel(VectorIcons.of(VectorIcons.Type.BAG, 26, new Color(147, 197, 253))));
        JLabel brand = new JLabel(AppConfig.APP_NAME + "  |  Admin");
        brand.setFont(UiTheme.FONT_TITLE);
        brand.setForeground(Color.WHITE);
        brandBox.add(brand);
        topBar.add(brandBox, BorderLayout.WEST);

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 14, 0));
        right.setOpaque(false);

        alertBadge.setFont(UiTheme.FONT_SUBHEADER);
        alertBadge.setForeground(new Color(254, 243, 199));

        JLabel userLbl = new JLabel(currentAdmin.getFullName() + " (" + currentAdmin.getCode() + ")");
        userLbl.setFont(UiTheme.FONT_BODY);
        userLbl.setForeground(new Color(226, 232, 240));

        JButton logoutBtn = UiTheme.topBarButton("Logout");
        logoutBtn.setIcon(VectorIcons.of(VectorIcons.Type.LOGOUT, 14, Color.WHITE));
        logoutBtn.addActionListener(e -> logout());

        right.add(alertBadge);
        right.add(userLbl);
        right.add(logoutBtn);
        topBar.add(right, BorderLayout.EAST);

        // Tabs with crisp vector icons
        dashboardPanel = new DashboardPanel();
        productPanel = new ProductMgmtPanel(dashboardPanel::refresh);
        customerPanel = new CustomerMgmtPanel();
        orderPanel = new OrderMgmtPanel(dashboardPanel::refresh);
        reportsPanel = new ReportsPanel();

        JTabbedPane tabs = new JTabbedPane();
        tabs.setFont(UiTheme.FONT_SUBHEADER);
        tabs.setBackground(Color.WHITE);
        tabs.addTab("Dashboard", VectorIcons.of(VectorIcons.Type.DASHBOARD, 16, UiTheme.PRIMARY), dashboardPanel);
        tabs.addTab("Products & Images", VectorIcons.of(VectorIcons.Type.BOX, 16, UiTheme.PRIMARY), productPanel);
        tabs.addTab("Customers & Users", VectorIcons.of(VectorIcons.Type.USERS, 16, UiTheme.PRIMARY), customerPanel);
        tabs.addTab("Orders & Payments", VectorIcons.of(VectorIcons.Type.ORDERS, 16, UiTheme.PRIMARY), orderPanel);
        tabs.addTab("Reports & Export", VectorIcons.of(VectorIcons.Type.CHART, 16, UiTheme.PRIMARY), reportsPanel);

        tabs.addChangeListener(e -> {
            switch (tabs.getSelectedIndex()) {
                case 0 -> dashboardPanel.refresh();
                case 1 -> productPanel.loadCategoriesAndProducts();
                case 2 -> customerPanel.refresh();
                case 3 -> orderPanel.refresh();
                case 4 -> reportsPanel.refresh();
                default -> { }
            }
        });

        setLayout(new BorderLayout());
        add(topBar, BorderLayout.NORTH);
        add(tabs, BorderLayout.CENTER);

        // Background multithreaded low-stock monitor (daemon thread polling every 30s)
        lowStockMonitor = new BackgroundMonitor(ServiceRegistry.get().products(), lowStockList -> {
            int count = lowStockList.size();
            alertBadge.setText(count == 0 ? "Stock OK" : "Low/Out of Stock: " + count);
            alertBadge.setForeground(count == 0 ? new Color(187, 247, 208) : new Color(254, 215, 170));
        });
        lowStockMonitor.start(30);

        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                lowStockMonitor.stop();
            }
        });

        dashboardPanel.refresh();
    }

    private void logout() {
        if (!UiTheme.confirmAction(this, "Logout", "Sign out of the Admin Console?")) {
            return;
        }
        lowStockMonitor.stop();
        ServiceRegistry.get().auth().logout();
        dispose();
        new LoginFrame().setVisible(true);
    }
}

package com.shopping.ui.customer;

import com.shopping.model.Category;
import com.shopping.model.Product;
import com.shopping.model.ProductSort;
import com.shopping.model.User;
import com.shopping.service.ServiceRegistry;
import com.shopping.ui.components.AsyncTask;
import com.shopping.ui.components.ProductCard;
import com.shopping.ui.components.ProductDetailDialog;
import com.shopping.ui.components.UiTheme;
import com.shopping.ui.components.VectorIcons;
import com.shopping.ui.components.WrapLayout;
import com.shopping.util.PricingUtil;

import javax.swing.BorderFactory;
import javax.swing.ButtonGroup;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.JToggleButton;
import javax.swing.ListSelectionModel;
import javax.swing.SwingUtilities;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/**
 * Modern e-commerce storefront catalog featuring a responsive Product Card Grid (default)
 * plus an optional Table/List toggle, and a non-clipping WrapLayout filter bar.
 */
public class CatalogPanel extends JPanel {

    private static final String VIEW_GRID = "GRID";
    private static final String VIEW_LIST = "LIST";

    private final User currentUser;
    private final Runnable onCartUpdated;

    private final JTextField searchField = new JTextField(16);
    private final JComboBox<Category> categoryBox = new JComboBox<>();
    private final JTextField minPriceField = new JTextField(5);
    private final JTextField maxPriceField = new JTextField(5);
    private final JCheckBox inStockCheck = new JCheckBox("In Stock Only");
    private final JComboBox<ProductSort> sortBox = new JComboBox<>(ProductSort.values());
    private final JLabel countLabel = new JLabel(" ");

    private final JToggleButton gridToggle = new JToggleButton("Grid");
    private final JToggleButton listToggle = new JToggleButton("List");

    private final CardLayout viewCards = new CardLayout();
    private final JPanel viewContainer = new JPanel(viewCards);
    private final JPanel cardsGridPanel = new JPanel(new WrapLayout(FlowLayout.LEFT, 14, 14));

    private final DefaultTableModel tableModel;
    private final JTable table;
    private List<Product> loadedProducts = new ArrayList<>();

    public CatalogPanel(User currentUser, Runnable onCartUpdated) {
        this.currentUser = currentUser;
        this.onCartUpdated = onCartUpdated;

        setLayout(new BorderLayout(0, 10));
        setBackground(UiTheme.BG_CANVAS);
        UiTheme.setPadding(this, 12, 14, 12, 14);

        // Non-clipping responsive WrapLayout filter toolbar
        JPanel topWrap = new JPanel(new BorderLayout(0, 6));
        topWrap.setBackground(UiTheme.BG_CANVAS);

        JPanel filterBar = new JPanel(new WrapLayout(FlowLayout.LEFT, 8, 6));
        filterBar.setBackground(UiTheme.CARD_BG);
        filterBar.setBorder(UiTheme.cardBorder(4));

        UiTheme.setPlaceholder(searchField, "Search name, code, category...");
        UiTheme.setPlaceholder(minPriceField, "Min");
        UiTheme.setPlaceholder(maxPriceField, "Max");

        filterBar.add(new JLabel(VectorIcons.of(VectorIcons.Type.SEARCH, 15, UiTheme.TEXT_MUTED)));
        filterBar.add(searchField);
        filterBar.add(new JLabel("Category:"));
        categoryBox.setPreferredSize(new Dimension(138, 30));
        filterBar.add(categoryBox);
        filterBar.add(new JLabel("Price:"));
        filterBar.add(minPriceField);
        filterBar.add(new JLabel("-"));
        filterBar.add(maxPriceField);
        inStockCheck.setBackground(UiTheme.CARD_BG);
        filterBar.add(inStockCheck);
        filterBar.add(new JLabel("Sort:"));
        filterBar.add(sortBox);

        JButton filterBtn = UiTheme.primaryButton("Filter");
        filterBtn.addActionListener(e -> refresh());
        JButton resetBtn = UiTheme.secondaryButton("Reset");
        resetBtn.addActionListener(e -> resetFilters());
        filterBar.add(filterBtn);
        filterBar.add(resetBtn);

        // Sub-header bar: result count + Grid/List switch
        JPanel metaBar = new JPanel(new BorderLayout());
        metaBar.setBackground(UiTheme.BG_CANVAS);
        countLabel.setFont(new Font("SansSerif", Font.BOLD, 12));
        countLabel.setForeground(UiTheme.TEXT_MUTED);
        metaBar.add(countLabel, BorderLayout.WEST);

        JPanel toggleBox = new JPanel(new FlowLayout(FlowLayout.RIGHT, 4, 0));
        toggleBox.setBackground(UiTheme.BG_CANVAS);
        gridToggle.setIcon(VectorIcons.of(VectorIcons.Type.GRID, 14, UiTheme.PRIMARY));
        listToggle.setIcon(VectorIcons.of(VectorIcons.Type.LIST, 14, UiTheme.PRIMARY));
        gridToggle.setFocusPainted(false);
        listToggle.setFocusPainted(false);
        ButtonGroup bg = new ButtonGroup();
        bg.add(gridToggle);
        bg.add(listToggle);
        gridToggle.setSelected(true);
        gridToggle.addActionListener(e -> viewCards.show(viewContainer, VIEW_GRID));
        listToggle.addActionListener(e -> viewCards.show(viewContainer, VIEW_LIST));
        toggleBox.add(gridToggle);
        toggleBox.add(listToggle);
        metaBar.add(toggleBox, BorderLayout.EAST);

        topWrap.add(filterBar, BorderLayout.CENTER);
        topWrap.add(metaBar, BorderLayout.SOUTH);
        add(topWrap, BorderLayout.NORTH);

        // Card Grid View (default)
        cardsGridPanel.setBackground(UiTheme.BG_CANVAS);
        JScrollPane gridScroll = new JScrollPane(cardsGridPanel);
        gridScroll.setBorder(null);
        gridScroll.getViewport().setBackground(UiTheme.BG_CANVAS);
        gridScroll.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        gridScroll.getVerticalScrollBar().setUnitIncrement(18);
        viewContainer.add(gridScroll, VIEW_GRID);

        // Optional Table/List View (wide columns, right-aligned prices, status pills)
        String[] cols = {"Code", "Product Name", "Category", "Price", "Discount", "Final Price", "Availability"};
        tableModel = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int row, int col) {
                return false;
            }
        };
        table = new JTable(tableModel);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        UiTheme.styleTable(table);
        UiTheme.alignCenter(table, 0);
        UiTheme.alignRight(table, 3);
        UiTheme.alignCenter(table, 4);
        UiTheme.alignRight(table, 5);
        UiTheme.applyBadgeRenderer(table, 6);
        UiTheme.setPreferredColumnWidths(table, 70, 260, 140, 120, 85, 130, 135);
        table.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) {
                    int row = table.getSelectedRow();
                    if (row >= 0 && row < loadedProducts.size()) {
                        openDetailDialog(loadedProducts.get(row));
                    }
                }
            }
        });

        JScrollPane listScroll = new JScrollPane(table);
        listScroll.setBorder(UiTheme.cardBorder(2));
        viewContainer.add(listScroll, VIEW_LIST);

        add(viewContainer, BorderLayout.CENTER);
        viewCards.show(viewContainer, VIEW_GRID);

        // Recompute WrapLayout heights smoothly on window resize
        addComponentListener(new java.awt.event.ComponentAdapter() {
            @Override
            public void componentResized(java.awt.event.ComponentEvent e) {
                filterBar.revalidate();
                cardsGridPanel.revalidate();
            }
        });

        searchField.addActionListener(e -> refresh());
        categoryBox.addActionListener(e -> refresh());
        sortBox.addActionListener(e -> refresh());
        inStockCheck.addActionListener(e -> refresh());
        com.shopping.ui.components.Thumbnails.apply(table, 1, row -> {
            String code = String.valueOf(table.getValueAt(row, 0));
            return com.shopping.service.ServiceRegistry.get().products()
                .searchProducts(code, null, null, null, false, com.shopping.model.ProductSort.values()[0], false)
                .stream().filter(p -> p.getCode().equals(code))
                .map(p -> p.getImagePath()).findFirst().orElse("");
        });
        table.putClientProperty("rows", true);
        table.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {
                int row = table.getSelectedRow();
                if (e.getClickCount() != 1 || row < 0) return;
                String code = String.valueOf(table.getValueAt(row, 0));
                com.shopping.service.ServiceRegistry.get().products()
                    .searchProducts(code, null, null, null, false, com.shopping.model.ProductSort.values()[0], false)
                    .stream().filter(p -> p.getCode().equals(code)).findFirst()
                    .ifPresent(p -> openDetailDialog(p));
            }
        });
        com.shopping.ui.components.Cards.apply(table, 1, 5);
    }

    public void loadCategoriesAndProducts() {
        AsyncTask.run(this, () -> ServiceRegistry.get().products().listCategories(), categories -> {
            categoryBox.removeAllItems();
            categoryBox.addItem(new Category(0, "All Categories", ""));
            for (Category c : categories) {
                categoryBox.addItem(c);
            }
            refresh();
        });
    }

    public void refresh() {
        String keyword = searchField.getText().trim();
        Category selectedCat = (Category) categoryBox.getSelectedItem();
        Integer catId = (selectedCat != null && selectedCat.getId() > 0) ? selectedCat.getId() : null;
        BigDecimal minPrice;
        BigDecimal maxPrice;
        try {
            minPrice = parseOptionalDecimal(minPriceField.getText());
            maxPrice = parseOptionalDecimal(maxPriceField.getText());
        } catch (NumberFormatException ex) {
            UiTheme.showWarning(this, "Please enter valid numeric values for Min/Max price.");
            return;
        }
        boolean inStockOnly = inStockCheck.isSelected();
        ProductSort sort = (ProductSort) sortBox.getSelectedItem();

        AsyncTask.run(
            this,
            () -> ServiceRegistry.get().products().searchProducts(
                keyword, catId, minPrice, maxPrice, inStockOnly, sort, false),
            products -> {
                loadedProducts = products;
                countLabel.setText(products.size() == 1
                    ? "Showing 1 product  •  Click any card for details"
                    : "Showing " + products.size() + " products  •  Click any card for details");
                populateGrid(products);
                populateTable(products);
            }
        );
    }

    private void populateGrid(List<Product> products) {
        cardsGridPanel.removeAll();
        if (products.isEmpty()) {
            JPanel empty = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 60));
            empty.setBackground(UiTheme.BG_CANVAS);
            JLabel lbl = new JLabel("No products match your filters. Try clicking Reset.");
            lbl.setFont(UiTheme.FONT_HEADER);
            lbl.setForeground(UiTheme.TEXT_MUTED);
            empty.add(lbl);
            cardsGridPanel.add(empty);
        } else {
            for (Product p : products) {
                cardsGridPanel.add(new ProductCard(
                    p,
                    this::openDetailDialog,
                    prod -> addToCart(prod, 1)
                ));
            }
        }
        cardsGridPanel.revalidate();
        cardsGridPanel.repaint();
    }

    private void populateTable(List<Product> products) {
        tableModel.setRowCount(0);
        for (Product p : products) {
            tableModel.addRow(new Object[]{
                p.getCode(),
                p.getName(),
                p.getCategoryName(),
                PricingUtil.formatCurrency(p.getPrice()),
                p.getDiscountPercent().compareTo(BigDecimal.ZERO) > 0
                    ? "-" + p.getDiscountPercent().stripTrailingZeros().toPlainString() + "%" : "-",
                PricingUtil.formatCurrency(p.getDiscountedPrice()),
                p.getAvailabilityLabel()
            });
        }
    }

    private void openDetailDialog(Product product) {
        new ProductDetailDialog(
            SwingUtilities.getWindowAncestor(this),
            product,
            this::addToCart
        ).setVisible(true);
    }

    private void addToCart(Product product, int qty) {
        AsyncTask.run(
            this,
            () -> {
                ServiceRegistry.get().cart().addToCart(currentUser.getId(), product.getId(), qty);
                return Boolean.TRUE;
            },
            ok -> {
                UiTheme.showInfo(this, "Added " + qty + " x " + product.getName() + " to your shopping cart.");
                if (onCartUpdated != null) onCartUpdated.run();
            }
        );
    }

    private BigDecimal parseOptionalDecimal(String raw) {
        if (raw == null || raw.isBlank()) return null;
        return new BigDecimal(raw.trim());
    }

    private void resetFilters() {
        searchField.setText("");
        if (categoryBox.getItemCount() > 0) categoryBox.setSelectedIndex(0);
        minPriceField.setText("");
        maxPriceField.setText("");
        inStockCheck.setSelected(false);
        sortBox.setSelectedItem(ProductSort.NAME_ASC);
        refresh();
    }
}

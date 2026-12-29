package com.shopping.ui.admin;

import com.shopping.model.Category;
import com.shopping.model.Product;
import com.shopping.model.ProductSort;
import com.shopping.service.ServiceRegistry;
import com.shopping.ui.components.AsyncTask;
import com.shopping.ui.components.UiTheme;
import com.shopping.ui.components.WrapLayout;
import com.shopping.util.ImageUtil;
import com.shopping.util.PricingUtil;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JFileChooser;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SwingUtilities;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.io.File;
import java.math.BigDecimal;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/**
 * Admin Product & Image Management panel supporting CRUD, search, filter, sort,
 * category creation, local image upload/preview, and delete confirmations.
 */
public class ProductMgmtPanel extends JPanel {

    private final Runnable onDataChanged;

    private final JTextField searchField = new JTextField(16);
    private final JComboBox<Category> categoryFilter = new JComboBox<>();
    private final JComboBox<ProductSort> sortBox = new JComboBox<>(ProductSort.values());
    private final DefaultTableModel tableModel;
    private final JTable table;
    private final JLabel previewImage = new JLabel();

    private List<Category> categories = new ArrayList<>();
    private List<Product> products = new ArrayList<>();

    public ProductMgmtPanel(Runnable onDataChanged) {
        this.onDataChanged = onDataChanged;

        setLayout(new BorderLayout(10, 10));
        setBackground(UiTheme.BG_CANVAS);
        UiTheme.setPadding(this, 12, 12, 12, 12);

        JPanel toolbar = new JPanel(new WrapLayout(FlowLayout.LEFT, 8, 6));
        toolbar.setBackground(UiTheme.CARD_BG);
        toolbar.setBorder(UiTheme.cardBorder(4));

        UiTheme.setPlaceholder(searchField, "Search product...");
        toolbar.add(new JLabel("Search:"));
        toolbar.add(searchField);
        toolbar.add(new JLabel("Category:"));
        categoryFilter.setPreferredSize(new Dimension(140, 28));
        toolbar.add(categoryFilter);
        toolbar.add(new JLabel("Sort:"));
        toolbar.add(sortBox);

        JButton filterBtn = UiTheme.primaryButton("Filter");
        filterBtn.addActionListener(e -> refreshProducts());
        JButton addBtn = UiTheme.successButton("+ Add Product");
        addBtn.addActionListener(e -> openProductDialog(null));
        JButton editBtn = UiTheme.secondaryButton("Edit");
        editBtn.addActionListener(e -> editSelected());
        JButton delBtn = UiTheme.dangerButton("Delete");
        delBtn.addActionListener(e -> deleteSelected());
        JButton catBtn = UiTheme.secondaryButton("+ Category");
        catBtn.addActionListener(e -> addCategory());

        toolbar.add(filterBtn);
        toolbar.add(addBtn);
        toolbar.add(editBtn);
        toolbar.add(delBtn);
        toolbar.add(catBtn);
        add(toolbar, BorderLayout.NORTH);

        String[] cols = {"Code", "Product Name", "Category", "Price", "Disc %", "Final Price", "Stock", "Active", "Image"};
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
        UiTheme.alignCenter(table, 6);
        UiTheme.applyBadgeRenderer(table, 7);
        UiTheme.applyBadgeRenderer(table, 8);
        UiTheme.setPreferredColumnWidths(table, 60, 240, 120, 120, 85, 125, 60, 75, 95);
        com.shopping.ui.components.Thumbnails.apply(table, 1, row -> {
            Object code = table.getValueAt(row, 0);
            return com.shopping.service.ServiceRegistry.get().products()
                .searchProducts(String.valueOf(code), null, null, null, false,
                    com.shopping.model.ProductSort.values()[0], true)
                .stream().filter(p -> p.getCode().equals(code))
                .map(p -> p.getImagePath()).findFirst().orElse("");
        });
        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) updatePreview();
        });

        addComponentListener(new java.awt.event.ComponentAdapter() {
            @Override
            public void componentResized(java.awt.event.ComponentEvent e) {
                toolbar.revalidate();
            }
        });

        add(new JScrollPane(table), BorderLayout.CENTER);

        // Right thumbnail preview
        JPanel previewPane = new JPanel(new BorderLayout(6, 6));
        previewPane.setBackground(UiTheme.CARD_BG);
        previewPane.setBorder(UiTheme.cardBorder(12));
        previewPane.setPreferredSize(new Dimension(230, 240));
        JLabel pLbl = new JLabel("Selected Product Image", JLabel.CENTER);
        pLbl.setFont(UiTheme.FONT_SUBHEADER);
        previewImage.setIcon(ImageUtil.createPlaceholderIcon(195, 165));
        previewImage.setHorizontalAlignment(JLabel.CENTER);
        previewImage.setBorder(BorderFactory.createLineBorder(UiTheme.BORDER_LIGHT));
        previewPane.add(pLbl, BorderLayout.NORTH);
        previewPane.add(previewImage, BorderLayout.CENTER);
        add(previewPane, BorderLayout.EAST);

        searchField.addActionListener(e -> refreshProducts());
        categoryFilter.addActionListener(e -> refreshProducts());
        sortBox.addActionListener(e -> refreshProducts());
        com.shopping.ui.components.Cards.apply(table, 1, 5);
    }

    public void loadCategoriesAndProducts() {
        AsyncTask.run(this, () -> ServiceRegistry.get().products().listCategories(), cats -> {
            categories = cats;
            categoryFilter.removeAllItems();
            categoryFilter.addItem(new Category(0, "All Categories", ""));
            for (Category c : cats) {
                categoryFilter.addItem(c);
            }
            refreshProducts();
        });
    }

    public void refreshProducts() {
        String kw = searchField.getText().trim();
        Category cat = (Category) categoryFilter.getSelectedItem();
        Integer catId = (cat != null && cat.getId() > 0) ? cat.getId() : null;
        ProductSort sort = (ProductSort) sortBox.getSelectedItem();

        AsyncTask.run(this,
            () -> ServiceRegistry.get().products().searchProducts(kw, catId, null, null, false, sort, true),
            list -> {
                products = list;
                tableModel.setRowCount(0);
                for (Product p : list) {
                    tableModel.addRow(new Object[]{
                        p.getCode(),
                        p.getName(),
                        p.getCategoryName(),
                        PricingUtil.formatCurrency(p.getPrice()),
                        p.getDiscountPercent() + "%",
                        PricingUtil.formatCurrency(p.getDiscountedPrice()),
                        p.getStock(),
                        p.isActive() ? "Yes" : "No",
                        p.getImagePath() != null && !p.getImagePath().isBlank() ? "Uploaded" : "None"
                    });
                }
                updatePreview();
            });
    }

    private void updatePreview() {
        int row = table.getSelectedRow();
        if (row < 0 || row >= products.size()) {
            previewImage.setIcon(ImageUtil.createPlaceholderIcon(195, 165));
            return;
        }
        String path = products.get(row).getImagePath();
        AsyncTask.run(null, () -> ImageUtil.loadScaledIcon(path, 195, 165), previewImage::setIcon);
    }

    private Product getSelected() {
        int row = table.getSelectedRow();
        if (row < 0 || row >= products.size()) {
            UiTheme.showWarning(this, "Please select a product first.");
            return null;
        }
        return products.get(row);
    }

    private void editSelected() {
        Product p = getSelected();
        if (p != null) openProductDialog(p);
    }

    private void deleteSelected() {
        Product p = getSelected();
        if (p == null) return;
        if (!UiTheme.confirmDelete(this, p.getDisplayTitle())) return;
        AsyncTask.run(this, () -> {
            ServiceRegistry.get().products().deleteProduct(p.getId());
            return Boolean.TRUE;
        }, ok -> {
            UiTheme.showInfo(this, "Product deleted.");
            refreshProducts();
            if (onDataChanged != null) onDataChanged.run();
        });
    }

    private void addCategory() {
        String name = JOptionPane.showInputDialog(this, "Enter new category name:", "Add Category", JOptionPane.PLAIN_MESSAGE);
        if (name == null || name.isBlank()) return;
        String desc = JOptionPane.showInputDialog(this, "Enter description (optional):", "Add Category", JOptionPane.PLAIN_MESSAGE);
        AsyncTask.run(this, () -> ServiceRegistry.get().products().addCategory(name, desc), created -> {
            UiTheme.showInfo(this, "Category '" + created.getName() + "' added.");
            loadCategoriesAndProducts();
        });
    }

    private void openProductDialog(Product existing) {
        boolean isEdit = existing != null;
        JDialog dialog = new JDialog(
            SwingUtilities.getWindowAncestor(this),
            isEdit ? "Edit Product - " + existing.getCode() : "Add New Product",
            JDialog.ModalityType.APPLICATION_MODAL
        );
        dialog.setSize(560, 520);
        dialog.setLocationRelativeTo(this);
        dialog.setLayout(new BorderLayout(10, 10));

        JTextField nameField = new JTextField(isEdit ? existing.getName() : "", 22);
        JComboBox<Category> catBox = new JComboBox<>(categories.toArray(new Category[0]));
        if (isEdit) {
            for (Category c : categories) {
                if (c.getId() == existing.getCategoryId()) {
                    catBox.setSelectedItem(c);
                    break;
                }
            }
        }
        JTextField priceField = new JTextField(isEdit ? existing.getPrice().toPlainString() : "", 12);
        JTextField discountField = new JTextField(isEdit ? existing.getDiscountPercent().toPlainString() : "0", 12);
        JTextField stockField = new JTextField(isEdit ? String.valueOf(existing.getStock()) : "0", 12);
        JTextArea descArea = new JTextArea(isEdit ? existing.getDescription() : "", 3, 22);
        descArea.setLineWrap(true);
        descArea.setWrapStyleWord(true);
        JCheckBox activeCheck = new JCheckBox("Active (visible to customers)", !isEdit || existing.isActive());

        final Path[] chosenImage = {null};
        final boolean[] removeImage = {false};
        JLabel imgPreview = new JLabel(ImageUtil.loadScaledIcon(isEdit ? existing.getImagePath() : null, 130, 110));
        imgPreview.setBorder(BorderFactory.createLineBorder(UiTheme.BORDER_LIGHT));

        JButton chooseImgBtn = UiTheme.secondaryButton("Upload Image...");
        chooseImgBtn.addActionListener(e -> {
            JFileChooser chooser = new JFileChooser();
            chooser.setFileFilter(new FileNameExtensionFilter("Images (PNG, JPG, GIF)", "png", "jpg", "jpeg", "gif"));
            if (chooser.showOpenDialog(dialog) == JFileChooser.APPROVE_OPTION) {
                File f = chooser.getSelectedFile();
                chosenImage[0] = f.toPath();
                removeImage[0] = false;
                imgPreview.setIcon(ImageUtil.loadScaledIcon(f.getAbsolutePath(), 130, 110));
            }
        });

        JButton clearImgBtn = UiTheme.secondaryButton("Remove Image");
        clearImgBtn.addActionListener(e -> {
            chosenImage[0] = null;
            removeImage[0] = true;
            imgPreview.setIcon(ImageUtil.createPlaceholderIcon(130, 110));
        });

        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(UiTheme.CARD_BG);
        UiTheme.setPadding(form, 14, 18, 10, 18);
        GridBagConstraints gc = new GridBagConstraints();
        gc.insets = new Insets(5, 6, 5, 6);
        gc.fill = GridBagConstraints.HORIZONTAL;
        gc.anchor = GridBagConstraints.WEST;

        addRow(form, gc, 0, "Name:", nameField);
        addRow(form, gc, 1, "Category:", catBox);
        addRow(form, gc, 2, "Price (ETB):", priceField);
        addRow(form, gc, 3, "Discount (%):", discountField);
        addRow(form, gc, 4, "Stock Qty:", stockField);
        addRow(form, gc, 5, "Description:", new JScrollPane(descArea));
        addRow(form, gc, 6, "Status:", activeCheck);

        JPanel imgRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        imgRow.setBackground(UiTheme.CARD_BG);
        imgRow.add(imgPreview);
        JPanel imgBtns = new JPanel(new BorderLayout(0, 6));
        imgBtns.setBackground(UiTheme.CARD_BG);
        imgBtns.add(chooseImgBtn, BorderLayout.NORTH);
        imgBtns.add(clearImgBtn, BorderLayout.SOUTH);
        imgRow.add(imgBtns);
        addRow(form, gc, 7, "Product Image:", imgRow);

        dialog.add(form, BorderLayout.CENTER);

        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 8));
        JButton cancelBtn = UiTheme.secondaryButton("Cancel");
        cancelBtn.addActionListener(e -> dialog.dispose());
        JButton saveBtn = UiTheme.successButton(isEdit ? "Save Changes" : "Create Product");
        saveBtn.addActionListener(e -> {
            try {
                Category selCat = (Category) catBox.getSelectedItem();
                if (selCat == null) {
                    UiTheme.showWarning(dialog, "Please add/select a category first.");
                    return;
                }
                BigDecimal price = new BigDecimal(priceField.getText().trim());
                BigDecimal discount = discountField.getText().isBlank()
                    ? BigDecimal.ZERO : new BigDecimal(discountField.getText().trim());
                int stock = Integer.parseInt(stockField.getText().trim());

                saveBtn.setEnabled(false);
                AsyncTask.run(dialog, () -> {
                    if (isEdit) {
                        return ServiceRegistry.get().products().updateProduct(
                            existing.getId(), selCat.getId(), nameField.getText(), descArea.getText(),
                            price, discount, stock, chosenImage[0], removeImage[0], activeCheck.isSelected());
                    } else {
                        return ServiceRegistry.get().products().addProduct(
                            selCat.getId(), nameField.getText(), descArea.getText(),
                            price, discount, stock, chosenImage[0], activeCheck.isSelected());
                    }
                }, saved -> {
                    saveBtn.setEnabled(true);
                    dialog.dispose();
                    UiTheme.showInfo(this, "Product " + saved.getCode() + " saved successfully!");
                    refreshProducts();
                    if (onDataChanged != null) onDataChanged.run();
                }, err -> {
                    saveBtn.setEnabled(true);
                    UiTheme.showError(dialog, AsyncTask.extractMessage(err));
                });
            } catch (NumberFormatException ex) {
                UiTheme.showWarning(dialog, "Please enter valid numbers for price, discount, and stock.");
            }
        });
        footer.add(cancelBtn);
        footer.add(saveBtn);
        dialog.add(footer, BorderLayout.SOUTH);

        dialog.setVisible(true);
    }

    private void addRow(JPanel p, GridBagConstraints gc, int row, String label, java.awt.Component comp) {
        gc.gridx = 0; gc.gridy = row; gc.weightx = 0.28;
        JLabel l = new JLabel(label);
        l.setFont(UiTheme.FONT_SUBHEADER);
        p.add(l, gc);
        gc.gridx = 1; gc.weightx = 0.72;
        p.add(comp, gc);
    }
}

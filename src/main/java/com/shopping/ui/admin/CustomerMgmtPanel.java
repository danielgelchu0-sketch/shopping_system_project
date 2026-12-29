package com.shopping.ui.admin;

import com.shopping.model.Role;
import com.shopping.model.User;
import com.shopping.service.ServiceRegistry;
import com.shopping.ui.components.AsyncTask;
import com.shopping.ui.components.UiTheme;
import com.shopping.ui.components.WrapLayout;

import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.util.ArrayList;
import java.util.List;

/**
 * Admin user management panel for searching, activating/deactivating, and deleting accounts.
 */
public class CustomerMgmtPanel extends JPanel {

    private final JTextField searchField = new JTextField(18);
    private final JComboBox<String> roleFilter = new JComboBox<>(new String[]{"All Roles", "CUSTOMER", "ADMIN"});
    private final DefaultTableModel tableModel;
    private final JTable table;
    private List<User> users = new ArrayList<>();

    public CustomerMgmtPanel() {
        setLayout(new BorderLayout(10, 10));
        setBackground(UiTheme.BG_CANVAS);
        UiTheme.setPadding(this, 12, 12, 12, 12);

        JPanel toolbar = new JPanel(new WrapLayout(FlowLayout.LEFT, 8, 6));
        toolbar.setBackground(UiTheme.CARD_BG);
        toolbar.setBorder(UiTheme.cardBorder(4));

        UiTheme.setPlaceholder(searchField, "Search name, email, phone...");
        toolbar.add(new JLabel("Search:"));
        toolbar.add(searchField);
        toolbar.add(new JLabel("Role:"));
        toolbar.add(roleFilter);

        JButton searchBtn = UiTheme.primaryButton("Filter");
        searchBtn.addActionListener(e -> refresh());
        JButton toggleBtn = UiTheme.secondaryButton("Activate / Deactivate");
        toggleBtn.addActionListener(e -> toggleActive());
        JButton deleteBtn = UiTheme.dangerButton("Delete User");
        deleteBtn.addActionListener(e -> deleteSelected());

        javax.swing.JComboBox<String> sortBox = new javax.swing.JComboBox<>(new String[]{"Name", "Code", "Email"});
        sortBox.addActionListener(e -> {
            sortBy = (String) sortBox.getSelectedItem();
            refresh();
        });
        JButton editBtn = UiTheme.successButton("Edit User");
        editBtn.addActionListener(e -> editSelected());
        toolbar.add(new JLabel("Sort by:"));
        toolbar.add(sortBox);
        toolbar.add(searchBtn);
        toolbar.add(editBtn);
        toolbar.add(toggleBtn);
        toolbar.add(deleteBtn);
        add(toolbar, BorderLayout.NORTH);

        String[] cols = {"Code", "Role", "Full Name", "Email", "Phone", "Address", "Status"};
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
        UiTheme.applyBadgeRenderer(table, 1);
        UiTheme.applyBadgeRenderer(table, 6);
        UiTheme.setPreferredColumnWidths(table, 70, 95, 175, 200, 120, 210, 95);
        add(new JScrollPane(table), BorderLayout.CENTER);

        addComponentListener(new java.awt.event.ComponentAdapter() {
            @Override
            public void componentResized(java.awt.event.ComponentEvent e) {
                toolbar.revalidate();
            }
        });

        searchField.addActionListener(e -> refresh());
        roleFilter.addActionListener(e -> refresh());
        com.shopping.ui.components.Cards.apply(table, 2, -1);
    }

    public void refresh() {
        String kw = searchField.getText().trim();
        String roleStr = (String) roleFilter.getSelectedItem();
        Role role = "All Roles".equals(roleStr) ? null : Role.fromDb(roleStr);

        AsyncTask.run(this, () -> ServiceRegistry.get().auth().searchUsers(kw, role), list -> {
            java.util.function.Function<User, String> key = u -> switch (sortBy) {
                case "Code" -> u.getCode();
                case "Email" -> u.getEmail();
                default -> u.getFullName();
            };
            users = list.stream()
                .sorted(java.util.Comparator.comparing(key, String.CASE_INSENSITIVE_ORDER)).toList();
            tableModel.setRowCount(0);
            for (User u : users) {
                tableModel.addRow(new Object[]{
                    u.getCode(),
                    u.getRole().getDisplayName(),
                    u.getFullName(),
                    u.getEmail(),
                    u.getPhone(),
                    u.getAddress(),
                    u.isActive() ? "Active" : "Inactive"
                });
            }
        });
    }

    private User getSelected() {
        int row = table.getSelectedRow();
        if (row < 0 || row >= users.size()) {
            UiTheme.showWarning(this, "Please select a user first.");
            return null;
        }
        return users.get(row);
    }

    private String sortBy = "Name";

    private void editSelected() {
        User u = getSelected();
        if (u == null) return;
        javax.swing.JTextField name = new javax.swing.JTextField(u.getFullName(), 24);
        javax.swing.JTextField email = new javax.swing.JTextField(u.getEmail());
        javax.swing.JTextField phone = new javax.swing.JTextField(u.getPhone());
        javax.swing.JTextField address = new javax.swing.JTextField(u.getAddress());
        Object[] form = {"Full name", name, "Email", email, "Phone", phone, "Address", address};
        if (javax.swing.JOptionPane.showConfirmDialog(this, form, "Edit " + u.getDisplayTitle(),
                javax.swing.JOptionPane.OK_CANCEL_OPTION) != javax.swing.JOptionPane.OK_OPTION) {
            return;
        }
        String n = name.getText().trim(), m = email.getText().trim();
        String p = phone.getText().trim(), a = address.getText().trim();
        AsyncTask.run(this, () -> ServiceRegistry.get().auth()
            .updateProfile(u.getId(), n, m, p, a, u.getSecurityQuestion(), ""), ok -> {
            UiTheme.showInfo(this, "User details updated.");
            refresh();
        });
    }

    private void toggleActive() {
        User u = getSelected();
        if (u == null) return;
        boolean next = !u.isActive();
        String action = next ? "activate" : "deactivate";
        if (!UiTheme.confirmAction(this, "Confirm Status Change",
            "Are you sure you want to " + action + " " + u.getDisplayTitle() + "?")) {
            return;
        }
        AsyncTask.run(this, () -> {
            ServiceRegistry.get().auth().setUserActiveStatus(u.getId(), next);
            return Boolean.TRUE;
        }, ok -> {
            UiTheme.showInfo(this, "Account status updated.");
            refresh();
        });
    }

    private void deleteSelected() {
        User u = getSelected();
        if (u == null) return;
        if (!UiTheme.confirmDelete(this, u.getDisplayTitle())) return;
        AsyncTask.run(this, () -> {
            ServiceRegistry.get().auth().deleteUser(u.getId());
            return Boolean.TRUE;
        }, ok -> {
            UiTheme.showInfo(this, "User deleted.");
            refresh();
        });
    }
}

package com.shopping.ui.components;

import com.shopping.config.AppConfig;
import com.shopping.model.Order;
import com.shopping.service.ReceiptService;

import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JEditorPane;
import javax.swing.JFileChooser;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Window;
import java.awt.print.PrinterException;
import java.io.File;
import java.nio.file.Path;

/**
 * Modal dialog displaying a formatted HTML order receipt with Print and Export options.
 */
public class ReceiptDialog extends JDialog {

    private final Order order;
    private final ReceiptService receiptService;
    private final JEditorPane previewPane;

    public ReceiptDialog(Window owner, Order order, ReceiptService receiptService) {
        super(owner, "Order Receipt - " + order.getCode(), ModalityType.APPLICATION_MODAL);
        this.order = order;
        this.receiptService = receiptService;

        setSize(640, 560);
        setLocationRelativeTo(owner);
        setLayout(new BorderLayout(8, 8));

        previewPane = new JEditorPane("text/html", receiptService.generateHtmlReceipt(order));
        previewPane.setEditable(false);
        previewPane.setCaretPosition(0);

        JScrollPane scroll = new JScrollPane(previewPane);
        scroll.setBorder(UiTheme.cardBorder(4));
        add(scroll, BorderLayout.CENTER);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 8));
        JButton exportBtn = UiTheme.primaryButton("Export Receipt");
        exportBtn.addActionListener(e -> exportReceipt());

        JButton printBtn = UiTheme.secondaryButton("Print");
        printBtn.addActionListener(e -> printReceipt());

        JButton closeBtn = UiTheme.secondaryButton("Close");
        closeBtn.addActionListener(e -> dispose());

        actions.add(exportBtn);
        actions.add(printBtn);
        actions.add(closeBtn);
        add(actions, BorderLayout.SOUTH);
    }

    private void printReceipt() {
        try {
            previewPane.print();
        } catch (PrinterException ex) {
            UiTheme.showError(this, "Could not print receipt: " + ex.getMessage());
        }
    }

    private void exportReceipt() {
        JFileChooser chooser = new JFileChooser(new File(AppConfig.EXPORTS_DIR));
        chooser.setDialogTitle("Save Order Receipt");
        chooser.setSelectedFile(new File("receipt_" + order.getCode() + ".html"));
        chooser.setFileFilter(new FileNameExtensionFilter("HTML Receipt (*.html)", "html"));
        chooser.addChoosableFileFilter(new FileNameExtensionFilter("Text Receipt (*.txt)", "txt"));

        if (chooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
            Path target = chooser.getSelectedFile().toPath();
            AsyncTask.run(this, () -> receiptService.exportReceipt(order, target),
                saved -> UiTheme.showInfo(this, "Receipt saved to:\n" + saved.toAbsolutePath()));
        }
    }
}

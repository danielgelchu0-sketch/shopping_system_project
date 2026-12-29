package com.shopping.util;

import com.shopping.model.Product;
import com.shopping.service.ProductService;

import javax.swing.SwingUtilities;
import java.util.List;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.function.Consumer;

/**
 * Multithreaded background low-stock monitor using a daemon ScheduledExecutorService.
 * Runs JDBC checks off the Swing Event Dispatch Thread and pushes updates safely back via invokeLater.
 */
public class BackgroundMonitor {

    private final ProductService productService;
    private final Consumer<List<Product>> onLowStockUpdate;
    private ScheduledExecutorService executor;

    public BackgroundMonitor(ProductService productService, Consumer<List<Product>> onLowStockUpdate) {
        this.productService = productService;
        this.onLowStockUpdate = onLowStockUpdate;
    }

    public void start(long intervalSeconds) {
        stop();
        executor = Executors.newSingleThreadScheduledExecutor(runnable -> {
            Thread t = new Thread(runnable, "low-stock-monitor");
            t.setDaemon(true);
            return t;
        });
        executor.scheduleAtFixedRate(() -> {
            try {
                List<Product> lowStock = productService.getLowStockProducts();
                SwingUtilities.invokeLater(() -> onLowStockUpdate.accept(lowStock));
            } catch (Exception ignored) {
                // Transient DB issues shouldn't kill the monitor thread
            }
        }, 0, Math.max(5, intervalSeconds), TimeUnit.SECONDS);
    }

    public void stop() {
        if (executor != null && !executor.isShutdown()) {
            executor.shutdownNow();
            executor = null;
        }
    }
}

package com.shopping.service;

import com.shopping.config.AppConfig;
import com.shopping.dao.CategoryDao;
import com.shopping.dao.ProductDao;
import com.shopping.model.Category;
import com.shopping.model.Product;
import com.shopping.model.ProductSort;
import com.shopping.util.ImageUtil;
import com.shopping.util.PricingUtil;
import com.shopping.util.SessionContext;
import com.shopping.util.ValidationUtil;

import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Path;
import java.util.List;

/**
 * Manages product categories, catalog browsing/filtering, CRUD, and local image handling.
 */
public class ProductService {

    private final ProductDao productDao;
    private final CategoryDao categoryDao;

    public ProductService(ProductDao productDao, CategoryDao categoryDao) {
        this.productDao = productDao;
        this.categoryDao = categoryDao;
    }

    // ---- Categories ----
    public List<Category> listCategories() {
        return categoryDao.findAll();
    }

    public Category addCategory(String name, String description) {
        SessionContext.requireAdmin();
        if (!ValidationUtil.isNotBlank(name)) {
            throw new ServiceException("Category name is required.");
        }
        if (categoryDao.findByName(name.trim()).isPresent()) {
            throw new ServiceException("A category with this name already exists.");
        }
        return categoryDao.insert(new Category(0, name.trim(), description != null ? description.trim() : ""));
    }

    public void updateCategory(Category category) {
        SessionContext.requireAdmin();
        if (category == null || !ValidationUtil.isNotBlank(category.getName())) {
            throw new ServiceException("Category name is required.");
        }
        var existing = categoryDao.findByName(category.getName().trim());
        if (existing.isPresent() && existing.get().getId() != category.getId()) {
            throw new ServiceException("Another category already uses this name.");
        }
        category.setName(category.getName().trim());
        categoryDao.update(category);
    }

    public void deleteCategory(int categoryId) {
        SessionContext.requireAdmin();
        if (categoryDao.countProductsInCategory(categoryId) > 0) {
            throw new ServiceException("Cannot delete category while products belong to it.");
        }
        categoryDao.deleteById(categoryId);
    }

    // ---- Products ----
    public List<Product> searchProducts(String keyword, Integer categoryId, BigDecimal minPrice,
                                        BigDecimal maxPrice, boolean inStockOnly,
                                        ProductSort sortBy, boolean includeInactive) {
        if (minPrice != null && minPrice.compareTo(BigDecimal.ZERO) < 0) {
            throw new ServiceException("Minimum price cannot be negative.");
        }
        if (maxPrice != null && maxPrice.compareTo(BigDecimal.ZERO) < 0) {
            throw new ServiceException("Maximum price cannot be negative.");
        }
        if (minPrice != null && maxPrice != null && minPrice.compareTo(maxPrice) > 0) {
            throw new ServiceException("Minimum price cannot exceed maximum price.");
        }
        return productDao.search(keyword, categoryId, minPrice, maxPrice, inStockOnly, sortBy, includeInactive);
    }

    public Product getProductById(int productId) {
        return productDao.findById(productId)
            .orElseThrow(() -> new ServiceException("Product not found."));
    }

    public List<Product> getLowStockProducts() {
        return productDao.findLowStock(AppConfig.LOW_STOCK_THRESHOLD);
    }

    public Product addProduct(int categoryId, String name, String description,
                              BigDecimal price, BigDecimal discountPercent, int stock,
                              Path imageSourceFile, boolean active) {
        SessionContext.requireAdmin();
        validateProductInput(name, categoryId, price, discountPercent, stock);
        if (productDao.existsByName(name.trim())) {
            throw new ServiceException("A product with this name already exists.");
        }

        String savedImagePath = null;
        if (imageSourceFile != null) {
            try {
                savedImagePath = ImageUtil.saveProductImage(imageSourceFile);
            } catch (IOException e) {
                throw new ServiceException("Failed to save product image: " + e.getMessage(), e);
            }
        }

        Product product = new Product(
            0,
            productDao.nextProductCode(),
            categoryId,
            null,
            name.trim(),
            description != null ? description.trim() : "",
            PricingUtil.money(price),
            PricingUtil.money(discountPercent != null ? discountPercent : BigDecimal.ZERO),
            stock,
            savedImagePath,
            active
        );
        return productDao.insert(product);
    }

    public Product updateProduct(int productId, int categoryId, String name, String description,
                                 BigDecimal price, BigDecimal discountPercent, int stock,
                                 Path newImageSourceFile, boolean removeExistingImage, boolean active) {
        SessionContext.requireAdmin();
        validateProductInput(name, categoryId, price, discountPercent, stock);
        if (productDao.existsByNameExcludingId(name.trim(), productId)) {
            throw new ServiceException("Another product already uses this name.");
        }

        Product existing = getProductById(productId);
        String oldImagePath = existing.getImagePath();
        String finalImagePath = oldImagePath;

        if (newImageSourceFile != null) {
            try {
                finalImagePath = ImageUtil.saveProductImage(newImageSourceFile);
            } catch (IOException e) {
                throw new ServiceException("Failed to save product image: " + e.getMessage(), e);
            }
        } else if (removeExistingImage) {
            finalImagePath = null;
        }

        existing.setCategoryId(categoryId);
        existing.setName(name.trim());
        existing.setDescription(description != null ? description.trim() : "");
        existing.setPrice(PricingUtil.money(price));
        existing.setDiscountPercent(PricingUtil.money(discountPercent != null ? discountPercent : BigDecimal.ZERO));
        existing.setStock(stock);
        existing.setImagePath(finalImagePath);
        existing.setActive(active);

        productDao.update(existing);

        if ((newImageSourceFile != null || removeExistingImage) && oldImagePath != null) {
            ImageUtil.deleteImageIfExists(oldImagePath);
        }
        return existing;
    }

    public void deleteProduct(int productId) {
        SessionContext.requireAdmin();
        Product existing = getProductById(productId);
        productDao.deleteById(productId);
        ImageUtil.deleteImageIfExists(existing.getImagePath());
    }

    private void validateProductInput(String name, int categoryId, BigDecimal price,
                                      BigDecimal discountPercent, int stock) {
        if (!ValidationUtil.isNotBlank(name)) {
            throw new ServiceException("Product name is required.");
        }
        if (categoryId <= 0) {
            throw new ServiceException("Please select a product category.");
        }
        if (!ValidationUtil.isValidPrice(price)) {
            throw new ServiceException("Price must be greater than 0.");
        }
        if (discountPercent != null && !ValidationUtil.isValidDiscount(discountPercent)) {
            throw new ServiceException("Discount must be between 0 and 100.");
        }
        if (!ValidationUtil.isValidStock(stock)) {
            throw new ServiceException("Stock quantity cannot be negative.");
        }
    }
}

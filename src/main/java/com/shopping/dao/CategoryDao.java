package com.shopping.dao;

import com.shopping.model.Category;

import java.util.List;
import java.util.Optional;

public interface CategoryDao {

    Optional<Category> findById(int id);

    Optional<Category> findByName(String name);

    List<Category> findAll();

    Category insert(Category category);

    void update(Category category);

    void deleteById(int id);

    int countProductsInCategory(int categoryId);
}

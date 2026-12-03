package com.financemanager.service;

import com.financemanager.dao.CategoryDao;
import com.financemanager.model.Category;
import com.financemanager.model.CategoryType;
import java.util.List;

public class CategoryService {

    private final CategoryDao categoryDao;

    public CategoryService(CategoryDao categoryDao) {
        this.categoryDao = categoryDao;
    }

    public List<Category> findAll() {
        return categoryDao.findAll();
    }

    public Category create(String name, CategoryType type) {
        String validName = Validator.name(name);
        Validator.required(type, "Please choose income or expense.");
        Category category = new Category(0, validName, type);
        checkUnique(category);
        return categoryDao.insert(category);
    }

    public void rename(Category category, String newName) {
        String validName = Validator.name(newName);
        checkUnique(new Category(category.id(), validName, category.type()));
        categoryDao.rename(category.id(), validName);
    }

    /** Also deletes the category's budgets (ON DELETE CASCADE). */
    public void delete(Category category) {
        if (categoryDao.hasTransactions(category.id())) {
            throw new ValidationException("\"" + category.name()
                    + "\" has transactions. Delete them or change their category first.");
        }
        categoryDao.delete(category.id());
    }

    private void checkUnique(Category category) {
        boolean duplicate = categoryDao.findAll().stream()
                .anyMatch(other -> other.id() != category.id()
                        && other.type() == category.type()
                        && other.name().equalsIgnoreCase(category.name()));
        if (duplicate) {
            throw new ValidationException("A category named \"" + category.name() + "\" already exists.");
        }
    }
}

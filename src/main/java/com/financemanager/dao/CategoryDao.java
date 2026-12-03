package com.financemanager.dao;

import com.financemanager.model.Category;
import java.util.List;

public interface CategoryDao {

    List<Category> findAll();

    /** Returns a copy with the generated id. */
    Category insert(Category category);

    /** Only the name can change: changing the type would flip the sign of past transactions. */
    void rename(long id, String name);

    void delete(long id);

    boolean hasTransactions(long id);
}

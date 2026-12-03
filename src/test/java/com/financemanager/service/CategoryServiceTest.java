package com.financemanager.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.financemanager.model.Category;
import com.financemanager.model.CategoryType;
import org.junit.jupiter.api.Test;

class CategoryServiceTest extends ServiceTestBase {

    @Test
    void createsAndRenames() {
        Category gifts = categories.create("Gifts", CategoryType.EXPENSE);
        categories.rename(gifts, "Presents");
        assertEquals(gifts.id(), category("Presents", CategoryType.EXPENSE).id());
    }

    @Test
    void namesAreUniquePerType() {
        assertThrows(ValidationException.class, () -> categories.create("food", CategoryType.EXPENSE));
        assertThrows(ValidationException.class, () -> categories.rename(food(), "Bills"));
        categories.create("Food", CategoryType.INCOME); // same name, other type
    }

    @Test
    void rejectsMissingInput() {
        assertThrows(ValidationException.class, () -> categories.create("", CategoryType.EXPENSE));
        assertThrows(ValidationException.class, () -> categories.create("Gifts", null));
    }

    @Test
    void deletesOnlyUnusedCategories() {
        Category food = food();
        add(account("Cash", "0"), food, "1", "2026-01-01");
        assertThrows(ValidationException.class, () -> categories.delete(food));
        assertTrue(categories.findAll().contains(food));

        Category salary = salary();
        categories.delete(salary);
        assertFalse(categories.findAll().contains(salary));
    }
}

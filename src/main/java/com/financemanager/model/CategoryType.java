package com.financemanager.model;

/** Constant names are stored in the database, so renaming one needs a data migration. */
public enum CategoryType {
    INCOME("Income"), EXPENSE("Expense");

    private final String label;

    CategoryType(String label) {
        this.label = label;
    }

    /** Shown in the UI. The database uses name() instead. */
    @Override
    public String toString() {
        return label;
    }
}

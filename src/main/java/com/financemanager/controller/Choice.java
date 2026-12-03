package com.financemanager.controller;

/** A combo box entry: text to show plus the value behind it. A null value can stand for "All". */
record Choice<T>(String label, T value) {

    @Override
    public String toString() {
        return label; // ComboBox displays toString()
    }
}

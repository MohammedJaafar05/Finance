package com.financemanager.controller;

import com.financemanager.service.Services;
import javafx.fxml.FXML;
import javafx.scene.control.ToggleButton;
import javafx.scene.layout.BorderPane;

/** The window frame: a sidebar that switches the screen in the centre. */
public class MainController {

    private final Services services;

    @FXML private BorderPane root;
    @FXML private ToggleButton dashboardButton;
    @FXML private ToggleButton transactionsButton;
    @FXML private ToggleButton accountsButton;
    @FXML private ToggleButton categoriesButton;
    @FXML private ToggleButton budgetsButton;

    public MainController(Services services) {
        this.services = services;
    }

    @FXML
    private void initialize() {
        showDashboard();
    }

    @FXML
    private void showDashboard() {
        show("dashboard-view", dashboardButton);
    }

    @FXML
    private void showTransactions() {
        show("transactions-view", transactionsButton);
    }

    @FXML
    private void showAccounts() {
        show("accounts-view", accountsButton);
    }

    @FXML
    private void showCategories() {
        show("categories-view", categoriesButton);
    }

    @FXML
    private void showBudgets() {
        show("budgets-view", budgetsButton);
    }

    // Screens are reloaded on every visit, so they always show current data
    private void show(String view, ToggleButton button) {
        root.setCenter(Views.load(view, services).getRoot());
        button.setSelected(true); // clicking the active button would otherwise deselect it
    }
}

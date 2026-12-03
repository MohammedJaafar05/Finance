package com.financemanager.controller;

import com.financemanager.model.Category;
import com.financemanager.model.Money;
import com.financemanager.model.MonthlyTotal;
import com.financemanager.service.Services;
import java.math.BigDecimal;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.function.Function;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.chart.BarChart;
import javafx.scene.chart.PieChart;
import javafx.scene.chart.XYChart;
import javafx.scene.control.Label;
import javafx.scene.control.Tooltip;
import javafx.util.Duration;

/** Read-only overview. Reloaded on every visit, so it never needs to refresh itself. */
public class DashboardController {

    private static final int MONTHS = 6;
    private static final int MAX_SLICES = 6; // more colours than this are hard to tell apart
    private static final DateTimeFormatter MONTH_FORMAT = DateTimeFormatter.ofPattern("MMM yyyy", Locale.ENGLISH);

    private final Services services;

    @FXML private Label balanceLabel;
    @FXML private Label incomeLabel;
    @FXML private Label expenseLabel;
    @FXML private PieChart spendingChart;
    @FXML private Label noSpendingLabel;
    @FXML private BarChart<String, Number> monthsChart;

    public DashboardController(Services services) {
        this.services = services;
    }

    @FXML
    private void initialize() {
        Dialogs.run(() -> {
            YearMonth month = YearMonth.now();
            List<MonthlyTotal> totals = services.reports().monthlyTotals(month, MONTHS);
            MonthlyTotal current = totals.get(totals.size() - 1);
            balanceLabel.setText(Money.format(services.reports().totalBalance()));
            incomeLabel.setText(Money.format(current.income()));
            expenseLabel.setText(Money.format(current.expense()));
            showSpending(services.reports().spendingByCategory(month));
            showMonths(totals);
        });
    }

    private void showSpending(Map<Category, BigDecimal> spending) {
        noSpendingLabel.setVisible(spending.isEmpty());
        spendingChart.setVisible(!spending.isEmpty());
        BigDecimal total = spending.values().stream().reduce(BigDecimal.ZERO, BigDecimal::add);

        // The map is sorted largest first; when there are too many, the small ones become one slice
        int separate = spending.size() > MAX_SLICES ? MAX_SLICES - 1 : spending.size();
        spending.entrySet().stream().limit(separate)
                .forEach(entry -> addSlice(entry.getKey().name(), entry.getValue(), total));
        BigDecimal rest = spending.values().stream().skip(separate).reduce(BigDecimal.ZERO, BigDecimal::add);
        if (rest.signum() > 0) {
            addSlice("All other categories", rest, total);
        }
    }

    // Charts only accept double. That is safe here: it sizes the shapes, the text uses BigDecimal.
    private void addSlice(String name, BigDecimal amount, BigDecimal total) {
        double value = amount.doubleValue();
        long percent = Math.round(100 * value / total.doubleValue());
        String text = name + ": " + Money.format(amount) + " (" + percent + "%)";
        PieChart.Data slice = new PieChart.Data(text, value);
        spendingChart.getData().add(slice);
        installTooltip(slice.getNode(), text);
    }

    private void showMonths(List<MonthlyTotal> totals) {
        addSeries("Income", totals, MonthlyTotal::income);
        addSeries("Expenses", totals, MonthlyTotal::expense);
    }

    private void addSeries(String name, List<MonthlyTotal> totals, Function<MonthlyTotal, BigDecimal> amountOf) {
        XYChart.Series<String, Number> series = new XYChart.Series<>();
        series.setName(name);
        monthsChart.getData().add(series);
        for (MonthlyTotal total : totals) {
            BigDecimal amount = amountOf.apply(total);
            String label = total.month().format(MONTH_FORMAT);
            var bar = new XYChart.Data<String, Number>(label, amount);
            series.getData().add(bar);
            installTooltip(bar.getNode(), name + ", " + label + ": " + Money.format(amount));
        }
    }

    private static void installTooltip(Node node, String text) {
        Tooltip tooltip = new Tooltip(text);
        tooltip.setShowDelay(Duration.millis(100));
        Tooltip.install(node, tooltip);
    }
}

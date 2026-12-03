package com.financemanager.controller;

import com.financemanager.model.BudgetStatus;
import javafx.css.PseudoClass;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressBar;
import javafx.scene.control.TableCell;
import javafx.scene.layout.HBox;

/** Progress bar with a percentage, marked as over budget through a CSS pseudo-class. */
class BudgetProgressCell extends TableCell<BudgetStatus, BudgetStatus> {

    private static final PseudoClass OVER_BUDGET = PseudoClass.getPseudoClass("over-budget");

    private final ProgressBar bar = new ProgressBar();
    private final Label label = new Label();
    private final HBox box = new HBox(8, bar, label);

    BudgetProgressCell() {
        box.setAlignment(Pos.CENTER_LEFT);
        bar.setPrefWidth(100);
        bar.setMinWidth(100);
    }

    @Override
    protected void updateItem(BudgetStatus status, boolean empty) {
        super.updateItem(status, empty);
        if (empty) {
            setGraphic(null);
            return;
        }
        bar.setProgress(Math.min(status.progress(), 1));
        // Rounded down, so 99.9% is never shown as 100%
        String percent = (long) (status.progress() * 100) + "%";
        // Text as well as colour, for colour-blind users
        label.setText(status.isOverBudget() ? percent + " Over budget" : percent);
        bar.pseudoClassStateChanged(OVER_BUDGET, status.isOverBudget());
        label.pseudoClassStateChanged(OVER_BUDGET, status.isOverBudget());
        setGraphic(box);
    }
}

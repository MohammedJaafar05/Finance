package com.financemanager.controller;

import com.financemanager.model.Money;
import java.math.BigDecimal;
import javafx.css.PseudoClass;
import javafx.scene.control.TableCell;

/** Right-aligned amount, coloured through CSS: negative always, positive only if a plus sign is shown. */
class MoneyCell<S> extends TableCell<S, BigDecimal> {

    private static final PseudoClass POSITIVE = PseudoClass.getPseudoClass("positive");
    private static final PseudoClass NEGATIVE = PseudoClass.getPseudoClass("negative");

    private final boolean showPlus;

    MoneyCell(boolean showPlus) {
        this.showPlus = showPlus;
        getStyleClass().add("money-cell");
    }

    @Override
    protected void updateItem(BigDecimal amount, boolean empty) {
        super.updateItem(amount, empty);
        // The table reuses cells, so every state must be reset, also for empty ones
        boolean positive = !empty && showPlus && amount.signum() > 0;
        pseudoClassStateChanged(POSITIVE, positive);
        pseudoClassStateChanged(NEGATIVE, !empty && amount.signum() < 0);
        setText(empty ? null : (positive ? "+" : "") + Money.format(amount));
    }
}

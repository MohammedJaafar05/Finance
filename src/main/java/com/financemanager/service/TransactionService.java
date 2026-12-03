package com.financemanager.service;

import com.financemanager.dao.TransactionDao;
import com.financemanager.model.Transaction;
import com.financemanager.model.TransactionFilter;
import java.util.List;

public class TransactionService {

    private static final int MAX_NOTE_LENGTH = 255;

    private final TransactionDao transactionDao;

    public TransactionService(TransactionDao transactionDao) {
        this.transactionDao = transactionDao;
    }

    public List<Transaction> find(TransactionFilter filter) {
        if (filter.from() != null && filter.to() != null && filter.from().isAfter(filter.to())) {
            throw new ValidationException("The start date must not be after the end date.");
        }
        return transactionDao.find(filter);
    }

    /** Inserts the transaction if its id is 0, otherwise updates it. */
    public Transaction save(Transaction t) {
        Validator.required(t.account(), "Please choose an account.");
        Validator.required(t.category(), "Please choose a category.");
        Validator.positiveAmount(t.amount());
        Validator.required(t.date(), "Please choose a date.");
        // Dates are compared as text in SQL, which only works for four-digit years
        if (t.date().getYear() < 1900 || t.date().getYear() > 9999) {
            throw new ValidationException("Please enter a valid year.");
        }
        String note = t.note() == null ? "" : t.note().strip();
        if (note.length() > MAX_NOTE_LENGTH) {
            throw new ValidationException("The note can be at most " + MAX_NOTE_LENGTH + " characters.");
        }
        Transaction valid = new Transaction(t.id(), t.account(), t.category(), t.amount(), t.date(), note);
        if (valid.id() == 0) {
            return transactionDao.insert(valid);
        }
        transactionDao.update(valid);
        return valid;
    }

    public void delete(Transaction transaction) {
        transactionDao.delete(transaction.id());
    }
}

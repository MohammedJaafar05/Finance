package com.financemanager.controller;

import com.financemanager.service.Services;
import java.io.IOException;
import java.io.UncheckedIOException;
import javafx.fxml.FXMLLoader;

public final class Views {

    private Views() {
    }

    /** Loads an FXML file. Its controller receives the services through its constructor. */
    public static FXMLLoader load(String name, Services services) {
        FXMLLoader loader = new FXMLLoader(Views.class.getResource("/com/financemanager/view/" + name + ".fxml"));
        loader.setControllerFactory(type -> {
            try {
                return type.getConstructor(Services.class).newInstance(services);
            } catch (ReflectiveOperationException e) {
                throw new IllegalStateException("Cannot create " + type, e);
            }
        });
        try {
            loader.load();
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
        return loader;
    }
}

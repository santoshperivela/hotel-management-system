package com.hotel.app.utils;

import javafx.scene.control.TextField;

public class ValidationUtils {

    public static void makeNumericOnly(TextField field) {
        field.textProperty().addListener((observable, oldValue, newValue) -> {
            if (!newValue.matches("\\d*")) {
                field.setText(newValue.replaceAll("[^\\d]", ""));
            }
        });
    }

    public static void makeAlphabeticOnly(TextField field) {
        field.textProperty().addListener((observable, oldValue, newValue) -> {
            if (!newValue.matches("[a-zA-Z\\s]*")) {
                field.setText(newValue.replaceAll("[^a-zA-Z\\s]", ""));
            }
        });
    }
}

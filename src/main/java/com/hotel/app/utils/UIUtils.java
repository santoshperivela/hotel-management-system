package com.hotel.app.utils;

import javafx.geometry.Pos;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.effect.DropShadow;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.geometry.Insets;

public class UIUtils {

    public static VBox createCardContainer(String titleText) {
        VBox card = new VBox(15);
        card.setStyle("-fx-background-color: white; -fx-padding: 20; -fx-background-radius: 10;");
        DropShadow shadow = new DropShadow(10, Color.rgb(0,0,0,0.05));
        card.setEffect(shadow);
        
        Label title = new Label(titleText);
        title.setFont(Font.font("Segoe UI", FontWeight.BOLD, 16));
        title.setTextFill(Color.web("#333333"));
        card.getChildren().add(title);
        
        return card;
    }

    public static void styleButton(Button btn, String baseColor, String hoverColor) {
        String baseStyle = "-fx-background-color: " + baseColor + "; -fx-text-fill: white; -fx-font-weight: bold; -fx-background-radius: 5; -fx-padding: 8 15; -fx-cursor: hand;";
        String hoverStyle = "-fx-background-color: " + hoverColor + "; -fx-text-fill: white; -fx-font-weight: bold; -fx-background-radius: 5; -fx-padding: 8 15; -fx-cursor: hand;";
        btn.setStyle(baseStyle);
        btn.setOnMouseEntered(e -> btn.setStyle(hoverStyle));
        btn.setOnMouseExited(e -> btn.setStyle(baseStyle));
    }

    public static VBox createSummaryCard(String title, Label valueLabel, String color) {
        VBox card = new VBox(8); card.setAlignment(Pos.CENTER);
        card.setPrefSize(180, 90);
        card.setStyle("-fx-background-color: white; -fx-background-radius: 10; -fx-border-color: " + color + "; -fx-border-width: 0 0 0 6; -fx-border-radius: 10;");
        
        DropShadow shadow = new DropShadow(8, Color.rgb(0,0,0,0.08)); card.setEffect(shadow);
        
        Label t = new Label(title); t.setFont(Font.font("Segoe UI", FontWeight.BOLD, 14)); t.setTextFill(Color.web("#6c757d"));
        valueLabel.setFont(Font.font("Segoe UI", FontWeight.BOLD, 28)); valueLabel.setTextFill(Color.web(color));
        card.getChildren().addAll(t, valueLabel);
        return card;
    }

    public static void showAlert(Alert.AlertType type, String title, String msg) {
        Alert a = new Alert(type); 
        a.setTitle(title); 
        a.setHeaderText(null); 
        a.setContentText(msg); 
        a.showAndWait();
    }
    
    public static Button createSidebarButton(String text) {
        Button btn = new Button(text);
        btn.setPrefWidth(Double.MAX_VALUE);
        btn.setAlignment(Pos.CENTER_LEFT);
        btn.setPadding(new Insets(15, 20, 15, 20));
        btn.setFont(Font.font("Segoe UI", FontWeight.BOLD, 14));
        
        String defaultStyle = "-fx-background-color: transparent; -fx-text-fill: #d1d5db; -fx-cursor: hand; -fx-border-width: 0 0 1 0; -fx-border-color: #3a5b80;";
        String hoverStyle = "-fx-background-color: #3a5b80; -fx-text-fill: white; -fx-cursor: hand; -fx-border-width: 0 0 1 0; -fx-border-color: #3a5b80;";

        btn.setStyle(defaultStyle);
        btn.setOnMouseEntered(e -> btn.setStyle(hoverStyle));
        btn.setOnMouseExited(e -> btn.setStyle(defaultStyle));
        return btn;
    }
}

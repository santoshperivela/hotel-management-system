package com.hotel.app.ui;

import com.hotel.app.controllers.LoginController;
import com.hotel.app.models.SystemUser;
import com.hotel.app.utils.UIUtils;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.effect.DropShadow;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Stage;

public class LoginUI {

    private LoginController controller;

    public LoginUI(LoginController controller) {
        this.controller = controller;
    }

    public void show(Stage primaryStage) {
        StackPane root = new StackPane();
        root.setStyle("-fx-background-color: linear-gradient(to bottom right, #141E30, #243B55);");

        VBox card = new VBox(20);
        card.setAlignment(Pos.CENTER);
        card.setMaxSize(400, 350);
        card.setStyle("-fx-background-color: white; -fx-background-radius: 15; -fx-padding: 40;");
        
        DropShadow dropShadow = new DropShadow();
        dropShadow.setRadius(20); 
        dropShadow.setColor(Color.rgb(0, 0, 0, 0.4));
        card.setEffect(dropShadow);

        Label title = new Label("Grand Meridian Hotel");
        title.setFont(Font.font("Segoe UI", FontWeight.BOLD, 26));
        title.setTextFill(Color.web("#243B55"));

        Label subtitle = new Label("★ Management System — Please login to continue");
        subtitle.setFont(Font.font("Segoe UI", 13));
        subtitle.setTextFill(Color.GRAY);

        TextField userField = new TextField(); 
        userField.setPromptText("Username");
        userField.setStyle("-fx-pref-height: 40; -fx-background-radius: 5; -fx-border-radius: 5; -fx-border-color: #ccc; -fx-background-color: #f9f9f9; -fx-padding: 0 10;");

        PasswordField passField = new PasswordField(); 
        passField.setPromptText("Password");
        passField.setStyle("-fx-pref-height: 40; -fx-background-radius: 5; -fx-border-radius: 5; -fx-border-color: #ccc; -fx-background-color: #f9f9f9; -fx-padding: 0 10;");
        
        Button loginBtn = new Button("LOGIN");
        loginBtn.setPrefWidth(Double.MAX_VALUE);
        UIUtils.styleButton(loginBtn, "#243B55", "#3a5b80");
        
        Label errorLabel = new Label(); 
        errorLabel.setStyle("-fx-text-fill: #dc3545; -fx-font-weight: bold;");

        card.getChildren().addAll(title, subtitle, userField, passField, loginBtn, errorLabel);
        root.getChildren().add(card);

        loginBtn.setOnAction(e -> {
            String u = userField.getText().trim();
            String p = passField.getText().trim();
            
            SystemUser user = controller.authenticate(u, p);
            if (user != null) {
                controller.onLoginSuccess(primaryStage, user);
            } else {
                errorLabel.setText("Invalid username or password!");
            }
        });

        primaryStage.setScene(new Scene(root, 800, 600));
        primaryStage.show();
    }
}

package com.hotel.app.ui;

import com.hotel.app.controllers.OwnerDashboardController;
import com.hotel.app.fx.RoomFX;
import com.hotel.app.fx.UserFX;
import com.hotel.app.models.AbstractRoom;
import com.hotel.app.models.BookingPair;
import com.hotel.app.models.Customer;
import com.hotel.app.models.RoomType;
import com.hotel.app.models.SystemLog;
import com.hotel.app.models.SystemUser;
import com.hotel.app.services.LogService;
import com.hotel.app.utils.UIUtils;
import com.hotel.app.utils.ValidationUtils;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.chart.PieChart;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.effect.DropShadow;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.FileChooser;
import javafx.stage.Stage;

import java.io.File;
import java.io.FileWriter;
import java.io.PrintWriter;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;

public class OwnerDashboardUI {

    private OwnerDashboardController controller;

    // Summary card labels (existing)
    private Label totalRoomsLbl, availRoomsLbl, occRoomsLbl, maintRoomsLbl;
    // Revenue labels
    private Label todayRevLbl, totalRevLbl;
    // New analytics labels
    private Label occupancyLbl, topRoomLbl;

    // Analytics nodes that need refreshing
    private PieChart roomPieChart;
    private VBox recentActivityFeed;
    private VBox todayBookingsBox;

    // Room directory filtered list (for card filtering)
    private FilteredList<RoomFX> filteredRooms;

    // Active sidebar button tracking
    private Button activeSidebarBtn = null;
    private static final String SIDEBAR_ACTIVE =
            "-fx-background-color: #3a5b80; -fx-text-fill: white; -fx-font-weight: bold; " +
            "-fx-cursor: hand; -fx-border-width: 0 0 1 0; -fx-border-color: #3a5b80; " +
            "-fx-border-left-width: 4; -fx-border-color: #17a2b8 transparent #3a5b80 transparent;";

    public OwnerDashboardUI(OwnerDashboardController controller) {
        this.controller = controller;
    }

    public void show(Stage primaryStage) {
        BorderPane layout = new BorderPane();
        layout.setStyle("-fx-background-color: #f4f7f6;");

        // ── SIDEBAR ────────────────────────────────────────────────────────
        VBox sidebar = new VBox(0);
        sidebar.setPrefWidth(250);
        sidebar.setStyle("-fx-background-color: #243B55;");

        Label menuLabel = new Label("NAVIGATION");
        menuLabel.setTextFill(Color.web("#8da1b9"));
        menuLabel.setFont(Font.font("Segoe UI", FontWeight.BOLD, 12));
        menuLabel.setPadding(new Insets(20, 20, 10, 20));
        sidebar.getChildren().add(menuLabel);

        Button btnOverview    = UIUtils.createSidebarButton("🏠  Dashboard Overview");
        Button btnAddRoom     = UIUtils.createSidebarButton("➕  Add New Room");
        Button btnMaintenance = UIUtils.createSidebarButton("🔧  Room Maintenance");
        Button btnStaff       = UIUtils.createSidebarButton("👥  Staff Management");
        Button btnLogs        = UIUtils.createSidebarButton("📋  System Logs");

        sidebar.getChildren().addAll(btnOverview, btnAddRoom, btnMaintenance, btnStaff, btnLogs);
        layout.setLeft(sidebar);

        sidebar.setVisible(false);
        sidebar.setManaged(false);

        // ── TOP BAR ────────────────────────────────────────────────────────
        HBox topBar = new HBox(20);
        topBar.setAlignment(Pos.CENTER_LEFT);
        topBar.setStyle("-fx-background-color: #1a252c; -fx-padding: 15 30;");

        Button menuBtn = new Button("\u2630");
        menuBtn.setStyle("-fx-background-color: transparent; -fx-text-fill: white; -fx-font-size: 24px; -fx-cursor: hand; -fx-padding: 0 10 0 0;");
        menuBtn.setOnAction(e -> {
            boolean vis = sidebar.isVisible();
            sidebar.setVisible(!vis);
            sidebar.setManaged(!vis);
        });

        Label status = new Label("Grand Meridian Hotel  —  Owner Dashboard");
        status.setFont(Font.font("Segoe UI", FontWeight.BOLD, 20));
        status.setTextFill(Color.WHITE);

        Label user = new Label("👤 " + controller.getCurrentlyLoggedInUser());
        user.setFont(Font.font("Segoe UI", 14));
        user.setTextFill(Color.web("#aed6f1"));

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Button logoutBtn = new Button("Logout");
        UIUtils.styleButton(logoutBtn, "#dc3545", "#c82333");
        logoutBtn.setOnAction(e -> controller.logout(primaryStage));

        topBar.getChildren().addAll(menuBtn, status, spacer, user, logoutBtn);
        layout.setTop(topBar);

        // ── CONTENT AREA ───────────────────────────────────────────────────
        StackPane contentArea = new StackPane();
        contentArea.setPadding(new Insets(20, 30, 20, 30));

        ScrollPane scrollPane = new ScrollPane(contentArea);
        scrollPane.setFitToWidth(true);
        scrollPane.setStyle("-fx-background-color: transparent; -fx-background: #f4f7f6;");
        layout.setCenter(scrollPane);

        // ══════════════════════════════════════════════════════════════════
        // PAGE: DASHBOARD OVERVIEW
        // ══════════════════════════════════════════════════════════════════

        // ── 1. Summary cards row (existing + occupancy + top room) ────────
        totalRoomsLbl = new Label("0"); availRoomsLbl = new Label("0");
        occRoomsLbl   = new Label("0"); maintRoomsLbl = new Label("0");
        todayRevLbl   = new Label("\u20B90"); totalRevLbl = new Label("\u20B90");
        occupancyLbl  = new Label("0%");
        topRoomLbl    = new Label("N/A");

        // Build the filtered room list for the directory
        ObservableList<RoomFX> baseRoomList = controller.getRoomService().getRoomObservableList();
        filteredRooms = new FilteredList<>(baseRoomList, p -> true);

        // --- Clickable summary cards ---
        VBox cardTotal = makeClickableCard("Total Rooms",       totalRoomsLbl, "#007bff", () -> filteredRooms.setPredicate(r -> true));
        VBox cardAvail = makeClickableCard("Available",         availRoomsLbl, "#28a745", () -> filteredRooms.setPredicate(r -> r.getStatus().equals("Available")));
        VBox cardOcc   = makeClickableCard("Occupied",          occRoomsLbl,   "#ffc107", () -> filteredRooms.setPredicate(r -> r.getStatus().equals("Occupied")));
        VBox cardMaint = makeClickableCard("Maintenance",       maintRoomsLbl, "#dc3545", () -> filteredRooms.setPredicate(r -> r.getStatus().equals("Under Service")));
        VBox cardRev   = UIUtils.createSummaryCard("Today's Rev.",   todayRevLbl,  "#17a2b8");
        VBox cardTRev  = UIUtils.createSummaryCard("Total Revenue",  totalRevLbl,  "#6f42c1");
        VBox cardOcc2  = UIUtils.createSummaryCard("Occupancy Rate", occupancyLbl, "#20c997");
        VBox cardTop   = makeWideCard("Top Revenue Room",       topRoomLbl,    "#e83e8c");

        HBox summaryBox = new HBox(12);
        summaryBox.setAlignment(Pos.CENTER_LEFT);
        summaryBox.getChildren().addAll(cardTotal, cardAvail, cardOcc, cardMaint,
                                        cardRev, cardTRev, cardOcc2, cardTop);

        // ── 2. Analytics row ──────────────────────────────────────────────
        HBox analyticsRow = buildAnalyticsRow();

        // ── 3. Room Directory (enhanced) ──────────────────────────────────
        VBox tableContainer = buildRoomDirectoryCard(primaryStage);

        VBox pageOverview = new VBox(20, summaryBox, analyticsRow, tableContainer);
        updateDashboardStats();

        // ══════════════════════════════════════════════════════════════════
        // PAGE: ADD ROOM (enhanced with duplicate check + preview)
        // ══════════════════════════════════════════════════════════════════
        VBox formContainer = UIUtils.createCardContainer("Add New Room");
        GridPane formGrid = new GridPane(); formGrid.setVgap(15); formGrid.setHgap(20);

        TextField roomNoInput  = new TextField(); roomNoInput.setPromptText("Room No");
        ComboBox<RoomType> typeBox = new ComboBox<>(); typeBox.getItems().addAll(RoomType.values()); typeBox.setPromptText("Select Type");
        TextField priceInput   = new TextField(); priceInput.setPromptText("Price/Day"); ValidationUtils.makeNumericOnly(priceInput);
        CheckBox wifiCheck     = new CheckBox("Free WiFi"); CheckBox breakfastCheck = new CheckBox("Comp. Breakfast");
        Button addRoomBtn      = new Button("Add Room"); UIUtils.styleButton(addRoomBtn, "#007bff", "#0056b3");

        // Preview label
        Label previewLbl = new Label();
        previewLbl.setStyle("-fx-text-fill: #1a5276; -fx-font-size: 12px; -fx-padding: 4 8; " +
                "-fx-background-color: #eaf4fb; -fx-background-radius: 6;");
        previewLbl.setVisible(false); previewLbl.setManaged(false);

        Runnable updatePreview = () -> {
            String rNo = roomNoInput.getText().trim();
            String price = priceInput.getText().trim();
            RoomType type = typeBox.getValue();
            if (!rNo.isEmpty() && !price.isEmpty() && type != null) {
                String dup = controller.getRoomService().getRoomMap().containsKey(rNo)
                        ? " ⚠ DUPLICATE!" : " ✔";
                String amen = (wifiCheck.isSelected() ? "WiFi" : "") +
                              (breakfastCheck.isSelected() ? (wifiCheck.isSelected() ? ", Breakfast" : "Breakfast") : "");
                previewLbl.setText("Preview: Room " + rNo + " | " + type + " | \u20B9" + price + "/night"
                        + (amen.isEmpty() ? "" : " | " + amen) + dup);
                previewLbl.setVisible(true); previewLbl.setManaged(true);
            } else {
                previewLbl.setVisible(false); previewLbl.setManaged(false);
            }
        };
        roomNoInput.textProperty().addListener((o, v, n) -> updatePreview.run());
        priceInput.textProperty().addListener((o, v, n)  -> updatePreview.run());
        typeBox.valueProperty().addListener((o, v, n)    -> updatePreview.run());
        wifiCheck.selectedProperty().addListener((o, v, n)      -> updatePreview.run());
        breakfastCheck.selectedProperty().addListener((o, v, n) -> updatePreview.run());

        formGrid.addRow(0, new Label("Room No:"), roomNoInput, new Label("Type:"), typeBox, new Label("Price:"), priceInput);
        formGrid.addRow(1, wifiCheck, breakfastCheck, addRoomBtn);
        formContainer.getChildren().addAll(formGrid, previewLbl);

        addRoomBtn.setOnAction(e -> {
            String result = controller.addRoom(roomNoInput.getText().trim(), priceInput.getText().trim(),
                    typeBox.getValue(), wifiCheck.isSelected(), breakfastCheck.isSelected());
            if (result != null) { UIUtils.showAlert(Alert.AlertType.ERROR, "Error", result); return; }
            updateDashboardStats();
            roomNoInput.clear(); typeBox.getSelectionModel().clearSelection(); priceInput.clear();
            wifiCheck.setSelected(false); breakfastCheck.setSelected(false);
            previewLbl.setVisible(false); previewLbl.setManaged(false);
            UIUtils.showAlert(Alert.AlertType.INFORMATION, "Room Added", "Room added to the directory.");
        });

        VBox pageAddRoom = new VBox(20, formContainer, buildRoomDirectoryCard(primaryStage));

        // ══════════════════════════════════════════════════════════════════
        // PAGE: ROOM MAINTENANCE (existing)
        // ══════════════════════════════════════════════════════════════════
        VBox maintContainer = UIUtils.createCardContainer("Room Maintenance");
        HBox maintBoxHBox = new HBox(15); maintBoxHBox.setAlignment(Pos.CENTER_LEFT);
        ComboBox<String> maintRoomBox = new ComboBox<>(); maintRoomBox.setPromptText("Select a Room"); maintRoomBox.setPrefWidth(150);
        maintRoomBox.setOnShowing(e -> {
            maintRoomBox.getItems().clear();
            controller.getRoomService().getRoomMap().keySet().stream().sorted().forEach(maintRoomBox.getItems()::add);
        });
        Button toggleMaintBtn = new Button("Toggle Service Status"); UIUtils.styleButton(toggleMaintBtn, "#fd7e14", "#e86e04");
        toggleMaintBtn.setOnAction(e -> {
            String err = controller.toggleMaintenance(maintRoomBox.getValue());
            if (err != null) { UIUtils.showAlert(Alert.AlertType.ERROR, "Error", err); return; }
            AbstractRoom room = controller.getRoom(maintRoomBox.getValue());
            UIUtils.showAlert(Alert.AlertType.INFORMATION, "Status Updated",
                    "Room " + maintRoomBox.getValue() + " is now " + (room.isUnderService() ? "UNDER SERVICE." : "AVAILABLE."));
            maintRoomBox.getSelectionModel().clearSelection();
            updateDashboardStats();
        });
        maintBoxHBox.getChildren().addAll(new Label("Target Room:"), maintRoomBox, toggleMaintBtn);
        maintContainer.getChildren().add(maintBoxHBox);
        VBox pageMaintenance = new VBox(20, maintContainer, buildRoomDirectoryCard(primaryStage));

        // ══════════════════════════════════════════════════════════════════
        // PAGE: STAFF MANAGEMENT (enhanced with validation + edit)
        // ══════════════════════════════════════════════════════════════════
        VBox staffManagerContainer = UIUtils.createCardContainer("Staff Account Management");
        GridPane staffForm = new GridPane(); staffForm.setVgap(15); staffForm.setHgap(20);
        TextField usernameInput  = new TextField(); usernameInput.setPromptText("New Username");
        PasswordField passwordInput = new PasswordField(); passwordInput.setPromptText("Temporary Password");
        TextField fullNameInput  = new TextField(); fullNameInput.setPromptText("Full Name"); ValidationUtils.makeAlphabeticOnly(fullNameInput);
        TextField contactInput   = new TextField(); contactInput.setPromptText("Contact (10 digits)"); ValidationUtils.makeNumericOnly(contactInput);
        TextField emailInput     = new TextField(); emailInput.setPromptText("Email Address");
        ComboBox<SystemUser.Role> roleBox = new ComboBox<>(); roleBox.getItems().addAll(SystemUser.Role.values()); roleBox.setPromptText("Assign Role");
        Button addStaffBtn       = new Button("Create Account"); UIUtils.styleButton(addStaffBtn, "#28a745", "#218838");

        // Inline error labels
        Label staffErrLbl = new Label();
        staffErrLbl.setStyle("-fx-text-fill: #c0392b; -fx-font-size: 12px;");
        staffErrLbl.setWrapText(true);
        staffErrLbl.setVisible(false); staffErrLbl.setManaged(false);

        // Real-time contact length hint
        contactInput.textProperty().addListener((o, v, n) -> {
            if (n.length() > 10) contactInput.setText(n.substring(0, 10));
        });

        staffForm.add(new Label("Username:"), 0, 0); staffForm.add(usernameInput, 1, 0);
        staffForm.add(new Label("Password:"), 2, 0); staffForm.add(passwordInput, 3, 0);
        staffForm.add(new Label("Full Name:"), 0, 1); staffForm.add(fullNameInput, 1, 1);
        staffForm.add(new Label("Contact:"), 2, 1); staffForm.add(contactInput, 3, 1);
        staffForm.add(new Label("Email:"), 0, 2); staffForm.add(emailInput, 1, 2);
        staffForm.add(new Label("Role:"), 2, 2); staffForm.add(roleBox, 3, 2);
        HBox addBtnBox = new HBox(addStaffBtn); addBtnBox.setAlignment(Pos.CENTER_RIGHT); staffForm.add(addBtnBox, 3, 3);

        TableView<UserFX> staffTable = new TableView<>(controller.getUserService().getUserObservableList());
        TableColumn<UserFX, String> uCol = new TableColumn<>("Username"); uCol.setCellValueFactory(new PropertyValueFactory<>("username"));
        TableColumn<UserFX, String> nCol = new TableColumn<>("Name");     nCol.setCellValueFactory(new PropertyValueFactory<>("fullName"));
        TableColumn<UserFX, String> cCol = new TableColumn<>("Contact");  cCol.setCellValueFactory(new PropertyValueFactory<>("contact"));
        TableColumn<UserFX, String> eCol = new TableColumn<>("Email");    eCol.setCellValueFactory(new PropertyValueFactory<>("email"));
        TableColumn<UserFX, String> rCol = new TableColumn<>("Role");     rCol.setCellValueFactory(new PropertyValueFactory<>("role"));
        staffTable.getColumns().addAll(uCol, nCol, cCol, eCol, rCol);
        staffTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY); staffTable.setPrefHeight(200);

        Button deleteStaffBtn = new Button("Revoke Selected Access"); UIUtils.styleButton(deleteStaffBtn, "#dc3545", "#c82333");

        addStaffBtn.setOnAction(e -> {
            staffErrLbl.setVisible(false); staffErrLbl.setManaged(false);
            String valErr = controller.validateStaffInput(
                    usernameInput.getText().trim(), passwordInput.getText().trim(),
                    fullNameInput.getText().trim(), contactInput.getText().trim(),
                    emailInput.getText().trim(), roleBox.getValue());
            if (valErr != null) {
                staffErrLbl.setText("\u26A0 " + valErr);
                staffErrLbl.setVisible(true); staffErrLbl.setManaged(true);
                return;
            }
            String err = controller.addStaff(usernameInput.getText().trim(), passwordInput.getText().trim(),
                    fullNameInput.getText().trim(), contactInput.getText().trim(), emailInput.getText().trim(), roleBox.getValue());
            if (err != null) { UIUtils.showAlert(Alert.AlertType.ERROR, "Error", err); return; }
            usernameInput.clear(); passwordInput.clear(); fullNameInput.clear(); contactInput.clear(); emailInput.clear();
            roleBox.getSelectionModel().clearSelection();
            UIUtils.showAlert(Alert.AlertType.INFORMATION, "Success", "Account created successfully.");
        });
        deleteStaffBtn.setOnAction(e -> {
            UserFX selected = staffTable.getSelectionModel().getSelectedItem();
            String err = controller.revokeStaff(selected);
            if (err != null) { UIUtils.showAlert(Alert.AlertType.WARNING, "Warning", err); return; }
            UIUtils.showAlert(Alert.AlertType.INFORMATION, "Success", "User access revoked.");
        });

        staffManagerContainer.getChildren().addAll(staffForm, staffErrLbl, staffTable, deleteStaffBtn);
        VBox pageStaff = new VBox(20, staffManagerContainer);

        // ══════════════════════════════════════════════════════════════════
        // PAGE: SYSTEM LOGS (enhanced)
        // ══════════════════════════════════════════════════════════════════

        // ── BUTTON ACTIONS with active-sidebar highlight ───────────────────
        Button[] allSidebarBtns = {btnOverview, btnAddRoom, btnMaintenance, btnStaff, btnLogs};

        btnOverview.setOnAction(e -> {
            contentArea.getChildren().setAll(pageOverview);
            updateDashboardStats();
            setActiveSidebar(btnOverview, allSidebarBtns);
        });
        btnAddRoom.setOnAction(e -> {
            contentArea.getChildren().setAll(pageAddRoom);
            setActiveSidebar(btnAddRoom, allSidebarBtns);
        });
        btnMaintenance.setOnAction(e -> {
            contentArea.getChildren().setAll(pageMaintenance);
            setActiveSidebar(btnMaintenance, allSidebarBtns);
        });
        btnStaff.setOnAction(e -> {
            contentArea.getChildren().setAll(pageStaff);
            setActiveSidebar(btnStaff, allSidebarBtns);
        });
        btnLogs.setOnAction(e -> {
            contentArea.getChildren().setAll(buildSystemLogsPage(primaryStage));
            setActiveSidebar(btnLogs, allSidebarBtns);
        });

        // Default view
        contentArea.getChildren().setAll(pageOverview);
        setActiveSidebar(btnOverview, allSidebarBtns);

        primaryStage.setScene(new Scene(layout, 1400, 840));
    }

    // ════════════════════════════════════════════════════════════════════
    // SIDEBAR ACTIVE STATE
    // ════════════════════════════════════════════════════════════════════
    private void setActiveSidebar(Button active, Button[] all) {
        for (Button b : all) {
            String defaultS = "-fx-background-color: transparent; -fx-text-fill: #d1d5db; " +
                    "-fx-cursor: hand; -fx-border-width: 0 0 1 0; -fx-border-color: #3a5b80;";
            String hoverS  = "-fx-background-color: #3a5b80; -fx-text-fill: white; " +
                    "-fx-cursor: hand; -fx-border-width: 0 0 1 0; -fx-border-color: #3a5b80;";
            b.setStyle(defaultS);
            b.setOnMouseEntered(ev -> b.setStyle(b == active ? SIDEBAR_ACTIVE : hoverS));
            b.setOnMouseExited(ev  -> b.setStyle(b == active ? SIDEBAR_ACTIVE : defaultS));
        }
        active.setStyle(SIDEBAR_ACTIVE);
        active.setOnMouseEntered(ev -> active.setStyle(SIDEBAR_ACTIVE));
        active.setOnMouseExited(ev  -> active.setStyle(SIDEBAR_ACTIVE));
    }

    // ════════════════════════════════════════════════════════════════════
    // CLICKABLE SUMMARY CARDS
    // ════════════════════════════════════════════════════════════════════
    private VBox makeClickableCard(String title, Label valueLabel, String color, Runnable onClick) {
        VBox card = UIUtils.createSummaryCard(title, valueLabel, color);
        card.setStyle(card.getStyle() + " -fx-cursor: hand;");
        card.setOnMouseClicked(e -> onClick.run());
        card.setOnMouseEntered(e -> {
            DropShadow ds = new DropShadow(18, Color.rgb(0,0,0,0.18));
            card.setEffect(ds);
        });
        card.setOnMouseExited(e -> {
            DropShadow ds = new DropShadow(8, Color.rgb(0,0,0,0.08));
            card.setEffect(ds);
        });
        Tooltip.install(card, new Tooltip("Click to filter Room Directory by: " + title));
        return card;
    }

    private VBox makeWideCard(String title, Label valueLabel, String color) {
        VBox card = new VBox(8); card.setAlignment(Pos.CENTER);
        card.setPrefSize(230, 90);
        card.setStyle("-fx-background-color: white; -fx-background-radius: 10; -fx-border-color: " + color +
                "; -fx-border-width: 0 0 0 6; -fx-border-radius: 10;");
        DropShadow shadow = new DropShadow(8, Color.rgb(0,0,0,0.08)); card.setEffect(shadow);
        Label t = new Label(title); t.setFont(Font.font("Segoe UI", FontWeight.BOLD, 13)); t.setTextFill(Color.web("#6c757d"));
        valueLabel.setFont(Font.font("Segoe UI", FontWeight.BOLD, 14)); valueLabel.setTextFill(Color.web(color));
        valueLabel.setWrapText(true); valueLabel.setMaxWidth(210);
        card.getChildren().addAll(t, valueLabel);
        return card;
    }

    // ════════════════════════════════════════════════════════════════════
    // ANALYTICS ROW  (Pie Chart + Today's Bookings + Recent Activity)
    // ════════════════════════════════════════════════════════════════════
    private HBox buildAnalyticsRow() {
        HBox row = new HBox(20);
        row.setAlignment(Pos.TOP_LEFT);

        // ── A. PIE CHART ──────────────────────────────────────────────
        VBox chartCard = UIUtils.createCardContainer("Room Distribution");
        chartCard.setPrefWidth(370);

        roomPieChart = new PieChart();
        roomPieChart.setAnimated(true);
        roomPieChart.setLabelsVisible(true);
        roomPieChart.setPrefHeight(240);
        roomPieChart.setLegendVisible(true);
        refreshPieChart();
        chartCard.getChildren().add(roomPieChart);

        // ── B. TODAY'S BOOKINGS ───────────────────────────────────────
        VBox todayCard = UIUtils.createCardContainer("Today's Bookings");
        todayCard.setPrefWidth(360);

        todayBookingsBox = new VBox(6);
        todayBookingsBox.setPadding(new Insets(4, 0, 4, 0));
        refreshTodayBookings();
        ScrollPane todayScroll = new ScrollPane(todayBookingsBox);
        todayScroll.setFitToWidth(true); todayScroll.setPrefHeight(230);
        todayScroll.setStyle("-fx-background: white; -fx-background-color: white; -fx-border-color: transparent;");
        todayCard.getChildren().add(todayScroll);

        // ── C. RECENT ACTIVITY FEED ───────────────────────────────────
        VBox activityCard = UIUtils.createCardContainer("Recent Activity");
        HBox.setHgrow(activityCard, Priority.ALWAYS);

        recentActivityFeed = new VBox(6);
        recentActivityFeed.setPadding(new Insets(4, 0, 4, 0));
        refreshActivityFeed();
        ScrollPane actScroll = new ScrollPane(recentActivityFeed);
        actScroll.setFitToWidth(true); actScroll.setPrefHeight(230);
        actScroll.setStyle("-fx-background: white; -fx-background-color: white; -fx-border-color: transparent;");
        activityCard.getChildren().add(actScroll);

        row.getChildren().addAll(chartCard, todayCard, activityCard);
        return row;
    }

    // ── Pie chart data refresh with % tooltips ────────────────────────
    private void refreshPieChart() {
        if (roomPieChart == null) return;
        long total = controller.getRoomService().getRoomMap().size();
        long maint = controller.getRoomService().getRoomMap().values().stream()
                .filter(AbstractRoom::isUnderService).count();
        long occ   = controller.getRoomService().getRoomMap().values().stream()
                .filter(r -> !r.isAvailable() && !r.isUnderService()).count();
        long avail = total - occ - maint;

        String fmt = total == 0 ? "0%" : "%.0f%%";
        String pAvail = total == 0 ? "0%" : String.format(fmt, avail * 100.0 / total);
        String pOcc   = total == 0 ? "0%" : String.format(fmt, occ   * 100.0 / total);
        String pMaint = total == 0 ? "0%" : String.format(fmt, maint * 100.0 / total);

        ObservableList<PieChart.Data> data = FXCollections.observableArrayList(
            new PieChart.Data("Available " + pAvail + " (" + avail + ")", Math.max(avail, 0)),
            new PieChart.Data("Occupied "  + pOcc   + " (" + occ   + ")", Math.max(occ,   0)),
            new PieChart.Data("Maint. "    + pMaint + " (" + maint + ")", Math.max(maint, 0))
        );
        roomPieChart.setData(data);

        String[] colors = {"#28a745", "#ffc107", "#dc3545"};
        for (int i = 0; i < roomPieChart.getData().size(); i++) {
            PieChart.Data slice = roomPieChart.getData().get(i);
            slice.getNode().setStyle("-fx-pie-color: " + colors[i] + ";");
            // Hover tooltip
            final String tipText = slice.getName();
            Tooltip tip = new Tooltip(tipText);
            tip.setFont(Font.font("Segoe UI", 12));
            slice.getNode().setOnMouseEntered(e -> {
                Tooltip.install(slice.getNode(), tip);
                slice.getNode().setStyle("-fx-pie-color: " + colors[roomPieChart.getData().indexOf(slice)] + "; -fx-scale-x: 1.06; -fx-scale-y: 1.06;");
            });
            slice.getNode().setOnMouseExited(e ->
                slice.getNode().setStyle("-fx-pie-color: " + colors[roomPieChart.getData().indexOf(slice)] + ";"));
        }
    }

    // ── Today's bookings list refresh with duration + status badge ────
    private void refreshTodayBookings() {
        if (todayBookingsBox == null) return;
        todayBookingsBox.getChildren().clear();
        LocalDate today = LocalDate.now();

        // Today check-in + upcoming (within 7 days)
        List<BookingPair<Customer, AbstractRoom>> list = controller.getAllBookings().stream()
                .filter(p -> !p.getCustomer().getCheckIn().isAfter(today.plusDays(7))
                          && !p.getCustomer().getCheckIn().isBefore(today))
                .sorted((a, b) -> a.getCustomer().getCheckIn().compareTo(b.getCustomer().getCheckIn()))
                .toList();

        if (list.isEmpty()) {
            Label empty = new Label("No bookings today or in the next 7 days.");
            empty.setStyle("-fx-text-fill: #6c757d; -fx-font-size: 13px; -fx-padding: 8 4 4 4;");
            todayBookingsBox.getChildren().add(empty);
            return;
        }
        for (BookingPair<Customer, AbstractRoom> pair : list) {
            HBox row = new HBox(10);
            row.setPadding(new Insets(7, 12, 7, 12));
            row.setAlignment(Pos.CENTER_LEFT);
            row.setStyle("-fx-background-color: #e8f4fd; -fx-background-radius: 8; " +
                    "-fx-border-color: #b8d9f5; -fx-border-radius: 8; -fx-border-width: 1;");

            Label roomLbl = new Label("Room " + pair.getRoom().getRoomNumber());
            roomLbl.setStyle("-fx-font-family: 'Segoe UI'; -fx-font-weight: bold; -fx-font-size: 13px; -fx-text-fill: #0056b3;");

            Label guestLbl = new Label(pair.getCustomer().getName());
            guestLbl.setStyle("-fx-font-family: 'Segoe UI'; -fx-font-size: 12px; -fx-text-fill: #333333;");

            long duration = ChronoUnit.DAYS.between(pair.getCustomer().getCheckIn(), pair.getCustomer().getCheckOut());
            Label durLbl = new Label(duration + "N");
            durLbl.setStyle("-fx-font-size: 11px; -fx-text-fill: #6c757d;");

            Region sp = new Region(); HBox.setHgrow(sp, Priority.ALWAYS);

            // Status badge
            boolean isToday = pair.getCustomer().getCheckIn().equals(today);
            Label statusBadge = new Label(isToday ? "Today" : "In " + ChronoUnit.DAYS.between(today, pair.getCustomer().getCheckIn()) + "d");
            statusBadge.setStyle("-fx-font-size: 11px; -fx-font-weight: bold; -fx-text-fill: white; " +
                    "-fx-background-color: " + (isToday ? "#28a745" : "#17a2b8") + "; " +
                    "-fx-background-radius: 4; -fx-padding: 2 6;");

            Label billLbl = new Label("\u20B9" + String.format("%.0f", pair.getCustomer().getTotalBill()));
            billLbl.setStyle("-fx-font-family: 'Segoe UI'; -fx-font-weight: bold; -fx-font-size: 12px; " +
                    "-fx-text-fill: #1a7a3c; -fx-background-color: #d4edda; -fx-background-radius: 4; -fx-padding: 2 6;");

            row.getChildren().addAll(roomLbl, guestLbl, durLbl, sp, statusBadge, billLbl);
            todayBookingsBox.getChildren().add(row);
        }
    }

    // ── Recent activity feed refresh with colored rows ────────────────
    private void refreshActivityFeed() {
        if (recentActivityFeed == null) return;
        recentActivityFeed.getChildren().clear();
        List<SystemLog> logs = controller.getRecentLogs(10);
        if (logs.isEmpty()) {
            Label empty = new Label("No activity yet.");
            empty.setTextFill(Color.web("#6c757d")); empty.setFont(Font.font("Segoe UI", 13));
            recentActivityFeed.getChildren().add(empty);
            return;
        }
        for (SystemLog log : logs) {
            HBox row = new HBox(10);
            row.setPadding(new Insets(6, 10, 6, 10));
            row.setAlignment(Pos.CENTER_LEFT);
            row.setStyle(logRowStyle(log.getAction()) + " -fx-background-radius: 5;");

            // Colored category tag
            String tag = logTag(log.getAction());
            String tagColor = logTagColor(log.getAction());
            Label tagLbl = new Label(tag);
            tagLbl.setStyle("-fx-font-size: 10px; -fx-font-weight: bold; -fx-text-fill: white; " +
                    "-fx-background-color: " + tagColor + "; -fx-background-radius: 4; -fx-padding: 1 5;");

            Label text = new Label(log.getUsername() + " \u2014 " + log.getAction());
            text.setFont(Font.font("Segoe UI", 12)); text.setTextFill(Color.web("#333333"));
            text.setWrapText(true); HBox.setHgrow(text, Priority.ALWAYS);

            Label time = new Label(log.getFormattedTime().substring(9)); // HH:mm:ss
            time.setFont(Font.font("Segoe UI", 11)); time.setTextFill(Color.web("#6c757d"));

            row.getChildren().addAll(tagLbl, text, time);
            recentActivityFeed.getChildren().add(row);
        }
    }

    private String logRowStyle(String action) {
        String a = action.toLowerCase();
        if (a.contains("logged"))        return "-fx-background-color: #e8f8fd;";
        if (a.contains("booked"))        return "-fx-background-color: #eafaf1;";
        if (a.contains("checked out"))   return "-fx-background-color: #fef9e7;";
        if (a.contains("maintenance") || a.contains("service")) return "-fx-background-color: #fce4e4;";
        if (a.contains("created") || a.contains("revoked"))     return "-fx-background-color: #f3e8ff;";
        return "-fx-background-color: #f8f9fa;";
    }

    private String logTag(String action) {
        String a = action.toLowerCase();
        if (a.contains("logged"))      return "LOGIN";
        if (a.contains("booked"))      return "BOOKING";
        if (a.contains("checked out")) return "CHECKOUT";
        if (a.contains("maintenance") || a.contains("service")) return "MAINT";
        if (a.contains("created"))     return "STAFF+";
        if (a.contains("revoked"))     return "STAFF-";
        return "INFO";
    }

    private String logTagColor(String action) {
        String a = action.toLowerCase();
        if (a.contains("logged"))      return "#17a2b8";
        if (a.contains("booked"))      return "#28a745";
        if (a.contains("checked out")) return "#fd7e14";
        if (a.contains("maintenance") || a.contains("service")) return "#dc3545";
        if (a.contains("created") || a.contains("revoked"))     return "#6f42c1";
        return "#6c757d";
    }

    // ════════════════════════════════════════════════════════════════════
    // ROOM DIRECTORY CARD (enhanced with search + filter + inline actions)
    // ════════════════════════════════════════════════════════════════════
    private VBox buildRoomDirectoryCard(Stage primaryStage) {
        VBox tableContainer = UIUtils.createCardContainer("Room Directory");

        // ── Controls row ───────────────────────────────────────────────
        HBox controls = new HBox(12);
        controls.setAlignment(Pos.CENTER_LEFT);

        TextField searchField = new TextField(); searchField.setPromptText("Search room number or type…"); searchField.setPrefWidth(200);
        ComboBox<String> statusFilter = new ComboBox<>();
        statusFilter.getItems().addAll("All", "Available", "Occupied", "Under Service");
        statusFilter.setValue("All"); statusFilter.setPrefWidth(150);

        Button sortBtn = new Button("Sort by Price"); UIUtils.styleButton(sortBtn, "#6c757d", "#5a6268");
        sortBtn.setOnAction(e -> controller.sortRoomsByPrice());

        Button saveBtn = new Button("Save State"); UIUtils.styleButton(saveBtn, "#17a2b8", "#138496");
        saveBtn.setOnAction(e -> {
            controller.saveState();
            UIUtils.showAlert(Alert.AlertType.INFORMATION, "Save Successful", "All data has been saved.");
        });
        controls.getChildren().addAll(searchField, statusFilter, sortBtn, saveBtn);

        // ── Room table ─────────────────────────────────────────────────
        ObservableList<RoomFX> baseList = controller.getRoomService().getRoomObservableList();
        FilteredList<RoomFX> localFiltered = new FilteredList<>(baseList, r -> true);

        Runnable applyFilter = () -> {
            String kw     = searchField.getText().trim().toLowerCase();
            String status = statusFilter.getValue();
            localFiltered.setPredicate(r -> {
                boolean matchKw = kw.isEmpty()
                        || r.getRoomNumber().toLowerCase().contains(kw)
                        || r.getType().toLowerCase().contains(kw);
                boolean matchStatus = "All".equals(status) || r.getStatus().equals(status);
                return matchKw && matchStatus;
            });
        };
        searchField.textProperty().addListener((o, v, n) -> applyFilter.run());
        statusFilter.valueProperty().addListener((o, v, n) -> applyFilter.run());

        TableView<RoomFX> roomTable = new TableView<>(localFiltered);
        roomTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        roomTable.setPrefHeight(300);

        TableColumn<RoomFX, String> colNo    = new TableColumn<>("Room No");  colNo.setCellValueFactory(new PropertyValueFactory<>("roomNumber"));
        TableColumn<RoomFX, String> colType  = new TableColumn<>("Type");     colType.setCellValueFactory(new PropertyValueFactory<>("type"));
        TableColumn<RoomFX, Double> colPrice = new TableColumn<>("Price/Night"); colPrice.setCellValueFactory(new PropertyValueFactory<>("price"));
        TableColumn<RoomFX, String> colAmen  = new TableColumn<>("Amenities"); colAmen.setCellValueFactory(new PropertyValueFactory<>("amenities"));
        TableColumn<RoomFX, String> colStat  = new TableColumn<>("Status");   colStat.setCellValueFactory(new PropertyValueFactory<>("status"));

        // Status color cell
        colStat.setCellFactory(col -> new TableCell<>() {
            @Override protected void updateItem(String s, boolean empty) {
                super.updateItem(s, empty);
                if (empty || s == null) { setText(null); setStyle(""); return; }
                setText(s);
                switch (s) {
                    case "Available"    -> setStyle("-fx-text-fill: #28a745; -fx-font-weight: bold;");
                    case "Occupied"     -> setStyle("-fx-text-fill: #c0392b; -fx-font-weight: bold;");
                    case "Under Service"-> setStyle("-fx-text-fill: #fd7e14; -fx-font-weight: bold;");
                    default             -> setStyle("");
                }
            }
        });

        // Inline action column
        TableColumn<RoomFX, Void> colAction = new TableColumn<>("Actions");
        colAction.setPrefWidth(180);
        colAction.setCellFactory(col -> new TableCell<>() {
            private final Button editBtn   = new Button("Edit");
            private final Button maintBtn  = new Button("Toggle Maint.");
            private final HBox box = new HBox(6, editBtn, maintBtn);
            {
                box.setAlignment(Pos.CENTER_LEFT);
                editBtn.setStyle("-fx-background-color: #007bff; -fx-text-fill: white; -fx-font-size: 10px; -fx-padding: 3 7; -fx-background-radius: 4; -fx-cursor: hand;");
                maintBtn.setStyle("-fx-background-color: #fd7e14; -fx-text-fill: white; -fx-font-size: 10px; -fx-padding: 3 7; -fx-background-radius: 4; -fx-cursor: hand;");
                editBtn.setOnAction(e -> {
                    RoomFX r = getTableView().getItems().get(getIndex());
                    openEditRoomDialog(r, primaryStage);
                });
                maintBtn.setOnAction(e -> {
                    RoomFX r = getTableView().getItems().get(getIndex());
                    String err = controller.toggleMaintenance(r.getRoomNumber());
                    if (err != null) UIUtils.showAlert(Alert.AlertType.ERROR, "Error", err);
                    else updateDashboardStats();
                });
            }
            @Override protected void updateItem(Void v, boolean empty) {
                super.updateItem(v, empty);
                setGraphic(empty ? null : box);
            }
        });

        roomTable.getColumns().addAll(colNo, colType, colPrice, colAmen, colStat, colAction);

        // Result count label
        Label countLbl = new Label();
        countLbl.setStyle("-fx-text-fill: #6c757d; -fx-font-size: 11px;");
        localFiltered.addListener((javafx.collections.ListChangeListener<RoomFX>) c ->
                countLbl.setText("Showing " + localFiltered.size() + " room(s)"));
        countLbl.setText("Showing " + localFiltered.size() + " room(s)");

        tableContainer.getChildren().addAll(controls, roomTable, countLbl);
        return tableContainer;
    }

    // ── Edit Room / Amenities dialog ──────────────────────────────────
    private void openEditRoomDialog(RoomFX roomFX, Stage owner) {
        AbstractRoom room = controller.getRoom(roomFX.getRoomNumber());
        if (room == null) return;

        javafx.stage.Stage dlg = new javafx.stage.Stage();
        dlg.initOwner(owner);
        dlg.initModality(javafx.stage.Modality.APPLICATION_MODAL);
        dlg.setTitle("Edit Room " + room.getRoomNumber() + " — Grand Meridian Hotel");

        VBox root = new VBox(16);
        root.setPadding(new Insets(24));
        root.setStyle("-fx-background-color: #f8f9fa;");

        // Header
        Label dlgHeader = new Label("Edit Room " + room.getRoomNumber());
        dlgHeader.setFont(Font.font("Segoe UI", FontWeight.BOLD, 18));
        dlgHeader.setTextFill(Color.web("#243B55"));

        Label dlgSub = new Label("Type: " + room.getType().name());
        dlgSub.setFont(Font.font("Segoe UI", 13));
        dlgSub.setTextFill(Color.web("#6c757d"));

        Separator sep1 = new Separator();

        // Price
        GridPane grid = new GridPane(); grid.setVgap(12); grid.setHgap(18);
        TextField priceField = new TextField(String.valueOf((int) room.getPrice()));
        ValidationUtils.makeNumericOnly(priceField);
        priceField.setPrefWidth(140);
        grid.addRow(0, new Label("Price / Night (₹):"), priceField);

        // Standard amenities
        Label amenHdr = new Label("Standard Amenities");
        amenHdr.setFont(Font.font("Segoe UI", FontWeight.BOLD, 13));
        amenHdr.setTextFill(Color.web("#333333"));

        CheckBox wifiCb = new CheckBox("Free WiFi");          wifiCb.setSelected(room.hasWiFi());
        CheckBox bfCb   = new CheckBox("Complimentary Breakfast"); bfCb.setSelected(room.hasBreakfast());
        HBox standardChecks = new HBox(20, wifiCb, bfCb);

        // Custom / extra amenities
        Label customHdr = new Label("Additional Amenities  (comma-separated, e.g. AC, Mini Bar, Jacuzzi)");
        customHdr.setFont(Font.font("Segoe UI", 12));
        customHdr.setTextFill(Color.web("#555555"));
        TextField customField = new TextField(room.getCustomAmenities());
        customField.setPromptText("e.g. AC, Mini Bar, Sea View");
        customField.setPrefWidth(400);

        // Live preview
        Label previewHdr = new Label("Preview:");
        previewHdr.setFont(Font.font("Segoe UI", FontWeight.BOLD, 12));
        Label previewLbl = new Label();
        previewLbl.setStyle("-fx-text-fill: #1a5276; -fx-font-size: 12px; " +
                "-fx-background-color: #eaf4fb; -fx-background-radius: 5; -fx-padding: 5 8;");
        previewLbl.setWrapText(true);

        Runnable updatePreview = () -> {
            StringBuilder sb = new StringBuilder("TV");
            if (wifiCb.isSelected())     sb.append(", Free WiFi");
            if (bfCb.isSelected())       sb.append(", Comp. Breakfast");
            String custom = customField.getText().trim();
            if (!custom.isEmpty())       sb.append(", ").append(custom);
            previewLbl.setText(sb.toString());
        };
        wifiCb.selectedProperty().addListener((o, v, n)    -> updatePreview.run());
        bfCb.selectedProperty().addListener((o, v, n)      -> updatePreview.run());
        customField.textProperty().addListener((o, v, n)   -> updatePreview.run());
        updatePreview.run();

        // Error label
        Label errLbl = new Label();
        errLbl.setStyle("-fx-text-fill: #c0392b; -fx-font-size: 12px;");
        errLbl.setVisible(false); errLbl.setManaged(false);

        // Buttons
        Button saveBtn   = new Button("✔  Save Changes"); UIUtils.styleButton(saveBtn,   "#007bff", "#0056b3");
        Button cancelBtn = new Button("Cancel");           UIUtils.styleButton(cancelBtn, "#6c757d", "#5a6268");
        HBox btnRow = new HBox(10, saveBtn, cancelBtn); btnRow.setAlignment(Pos.CENTER_RIGHT);

        saveBtn.setOnAction(e -> {
            try {
                double newPrice = Double.parseDouble(priceField.getText().trim());
                if (newPrice <= 0) throw new NumberFormatException();
                room.setPrice(newPrice);
                room.setWifi(wifiCb.isSelected());
                room.setBreakfast(bfCb.isSelected());
                room.setCustomAmenities(customField.getText().trim());
                controller.getRoomService().refreshRoomList();
                updateDashboardStats();
                LogService.getInstance().log(controller.getCurrentlyLoggedInUser(),
                        "Edited Room " + room.getRoomNumber()
                        + " — Price: \u20B9" + (int) newPrice
                        + " | Amenities: " + room.getProvidedAmenities());
                dlg.close();
                UIUtils.showAlert(Alert.AlertType.INFORMATION, "Saved",
                        "Room " + room.getRoomNumber() + " updated successfully.");
            } catch (NumberFormatException ex) {
                errLbl.setText("\u26A0 Enter a valid price greater than 0.");
                errLbl.setVisible(true); errLbl.setManaged(true);
            }
        });
        cancelBtn.setOnAction(e -> dlg.close());

        root.getChildren().addAll(
            dlgHeader, dlgSub, sep1,
            grid,
            amenHdr, standardChecks,
            customHdr, customField,
            previewHdr, previewLbl,
            errLbl, btnRow
        );

        dlg.setScene(new Scene(root, 520, 430));
        dlg.showAndWait();
    }

    // ════════════════════════════════════════════════════════════════════
    // SYSTEM LOGS PAGE  (enhanced: search + filter + export)
    // ════════════════════════════════════════════════════════════════════
    private VBox buildSystemLogsPage(Stage primaryStage) {
        VBox page = new VBox(20);
        VBox logsCard = UIUtils.createCardContainer("System Activity Logs");

        // ── Controls row ───────────────────────────────────────────────
        HBox filterRow = new HBox(12);
        filterRow.setAlignment(Pos.CENTER_LEFT);

        TextField searchField = new TextField(); searchField.setPromptText("Search username or action…"); searchField.setPrefWidth(220);
        ComboBox<String> filterBox = new ComboBox<>();
        filterBox.getItems().addAll("All", "Logged In", "Booked", "Checked Out", "Maintenance", "Staff");
        filterBox.setValue("All"); filterBox.setPrefWidth(160);

        Button refreshBtn = new Button("\u27F3 Refresh"); UIUtils.styleButton(refreshBtn, "#17a2b8", "#138496");
        Button exportBtn  = new Button("\u2193 Export Logs"); UIUtils.styleButton(exportBtn,  "#6f42c1", "#5a32a3");

        filterRow.getChildren().addAll(new Label("Search:"), searchField,
                new Label("Filter:"), filterBox, refreshBtn, exportBtn);

        // ── Logs table ─────────────────────────────────────────────────
        ObservableList<SystemLog> logsObs = FXCollections.observableArrayList(LogService.getInstance().getAllLogs());
        FilteredList<SystemLog> filteredLogs = new FilteredList<>(logsObs, l -> true);

        TableView<SystemLog> logsTable = new TableView<>(filteredLogs);
        logsTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        logsTable.setPrefHeight(480);

        // Action type color column
        TableColumn<SystemLog, String> colTag = new TableColumn<>("Type");
        colTag.setPrefWidth(90);
        colTag.setCellValueFactory(d -> new javafx.beans.property.SimpleStringProperty(logTag(d.getValue().getAction())));
        colTag.setCellFactory(col -> new TableCell<>() {
            @Override protected void updateItem(String s, boolean empty) {
                super.updateItem(s, empty);
                if (empty || s == null) { setText(null); setStyle(""); return; }
                setText(s);
                setStyle("-fx-text-fill: white; -fx-background-color: " + logTagColor(getTableView().getItems().get(getIndex()).getAction()) +
                        "; -fx-font-weight: bold; -fx-font-size: 11px; -fx-alignment: center;");
            }
        });

        TableColumn<SystemLog, String> colUser = new TableColumn<>("Username");
        colUser.setCellValueFactory(new PropertyValueFactory<>("username")); colUser.setPrefWidth(140);
        TableColumn<SystemLog, String> colAction = new TableColumn<>("Action");
        colAction.setCellValueFactory(new PropertyValueFactory<>("action"));
        TableColumn<SystemLog, String> colTime = new TableColumn<>("Timestamp");
        colTime.setCellValueFactory(new PropertyValueFactory<>("formattedTime")); colTime.setPrefWidth(170);

        logsTable.getColumns().addAll(colTag, colUser, colAction, colTime);

        // Row highlighting
        logsTable.setRowFactory(tv -> new TableRow<>() {
            @Override protected void updateItem(SystemLog log, boolean empty) {
                super.updateItem(log, empty);
                if (log == null || empty) { setStyle(""); return; }
                setStyle(logRowStyle(log.getAction()));
            }
        });

        // ── Filter logic ───────────────────────────────────────────────
        Runnable applyFilter = () -> {
            String kw     = searchField.getText().trim().toLowerCase();
            String cat    = filterBox.getValue();
            filteredLogs.setPredicate(log -> {
                boolean matchKw = kw.isEmpty()
                        || log.getUsername().toLowerCase().contains(kw)
                        || log.getAction().toLowerCase().contains(kw);
                boolean matchCat;
                switch (cat) {
                    case "Logged In"   -> matchCat = log.getAction().toLowerCase().contains("logged");
                    case "Booked"      -> matchCat = log.getAction().toLowerCase().contains("booked");
                    case "Checked Out" -> matchCat = log.getAction().toLowerCase().contains("checked out");
                    case "Maintenance" -> matchCat = log.getAction().toLowerCase().contains("maintenance")
                                                  || log.getAction().toLowerCase().contains("service");
                    case "Staff"       -> matchCat = log.getAction().toLowerCase().contains("created")
                                                  || log.getAction().toLowerCase().contains("revoked");
                    default            -> matchCat = true;
                }
                return matchKw && matchCat;
            });
        };
        searchField.textProperty().addListener((o, v, n) -> applyFilter.run());
        filterBox.setOnAction(e -> applyFilter.run());
        refreshBtn.setOnAction(e -> {
            logsObs.setAll(LogService.getInstance().getAllLogs());
            searchField.clear(); filterBox.setValue("All");
        });

        // ── Export action ──────────────────────────────────────────────
        exportBtn.setOnAction(e -> {
            FileChooser fc = new FileChooser();
            fc.setTitle("Export Activity Logs");
            fc.getExtensionFilters().addAll(
                    new FileChooser.ExtensionFilter("Text Files", "*.txt"),
                    new FileChooser.ExtensionFilter("CSV Files", "*.csv"));
            fc.setInitialFileName("hotel_logs.txt");
            File file = fc.showSaveDialog(primaryStage);
            if (file != null) {
                try (PrintWriter pw = new PrintWriter(new FileWriter(file))) {
                    pw.print(controller.exportLogsAsText());
                    UIUtils.showAlert(Alert.AlertType.INFORMATION, "Export Successful",
                            "Logs saved to:\n" + file.getAbsolutePath());
                } catch (Exception ex) {
                    UIUtils.showAlert(Alert.AlertType.ERROR, "Export Failed", ex.getMessage());
                }
            }
        });

        // Stats row below table
        Label countLabel = new Label();
        countLabel.setFont(Font.font("Segoe UI", 12)); countLabel.setTextFill(Color.web("#6c757d"));
        filteredLogs.addListener((javafx.collections.ListChangeListener<SystemLog>) c ->
                countLabel.setText("Showing " + filteredLogs.size() + " of " + logsObs.size() + " entries"));
        countLabel.setText("Showing " + filteredLogs.size() + " of " + logsObs.size() + " entries");

        logsCard.getChildren().addAll(filterRow, logsTable, countLabel);
        page.getChildren().add(logsCard);
        return page;
    }

    // ════════════════════════════════════════════════════════════════════
    // DASHBOARD STATS UPDATE
    // ════════════════════════════════════════════════════════════════════
    private void updateDashboardStats() {
        if (totalRoomsLbl == null) return;

        long total = controller.getRoomService().getRoomMap().size();
        long maint = controller.getRoomService().getRoomMap().values().stream()
                .filter(AbstractRoom::isUnderService).count();
        long occ   = controller.getRoomService().getRoomMap().values().stream()
                .filter(r -> !r.isAvailable() && !r.isUnderService()).count();
        long avail = total - occ - maint;

        totalRoomsLbl.setText(String.valueOf(total));
        maintRoomsLbl.setText(String.valueOf(maint));
        occRoomsLbl.setText(String.valueOf(occ));
        availRoomsLbl.setText(String.valueOf(avail));

        // Revenue + new analytics
        double todayRev = controller.calculateTodayRevenue();
        double totalRev = controller.calculateTotalRevenue();
        todayRevLbl.setText("\u20B9" + String.format("%.0f", todayRev));
        totalRevLbl.setText("\u20B9" + String.format("%.0f", totalRev));
        double occRate = controller.getOccupancyRate();
        occupancyLbl.setText(String.format("%.0f%%", occRate));
        topRoomLbl.setText(controller.getHighestRevenueRoom());

        // Analytics widgets
        refreshPieChart();
        refreshTodayBookings();
        refreshActivityFeed();
    }
}

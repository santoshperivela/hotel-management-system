package com.hotel.app.ui;

import com.hotel.app.controllers.StaffDashboardController;
import com.hotel.app.fx.CustomerFX;
import com.hotel.app.models.AbstractRoom;
import com.hotel.app.models.BookingPair;
import com.hotel.app.models.Customer;
import com.hotel.app.models.RoomActivity;
import com.hotel.app.models.RoomActivity.ActivityType;
import com.hotel.app.models.RoomActivity.Status;
import com.hotel.app.services.ActivityService;
import com.hotel.app.services.LogService;
import com.hotel.app.utils.UIUtils;
import com.hotel.app.utils.ValidationUtils;
import javafx.application.Platform;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.print.PrinterJob;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.effect.DropShadow;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

public class StaffDashboardUI {

    private static final DateTimeFormatter DISP_FMT = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private StaffDashboardController controller;

    // Keep track of the active sidebar button for highlight
    private Button activeSidebarBtn = null;

    public StaffDashboardUI(StaffDashboardController controller) {
        this.controller = controller;
    }

    public void show(Stage primaryStage) {
        BorderPane layout = new BorderPane();
        layout.setStyle("-fx-background-color: #f4f7f6;");

        // ── SIDEBAR ────────────────────────────────────────────────────────
        VBox sidebar = new VBox(0);
        sidebar.setPrefWidth(250);
        sidebar.setStyle("-fx-background-color: #243B55;");

        Label menuLabel = new Label("FRONT DESK MENU");
        menuLabel.setTextFill(Color.web("#8da1b9"));
        menuLabel.setFont(Font.font("Segoe UI", FontWeight.BOLD, 12));
        menuLabel.setPadding(new Insets(20, 20, 10, 20));
        sidebar.getChildren().add(menuLabel);

        Button btnOverview    = UIUtils.createSidebarButton("👥  Active Guests");
        Button btnBooking     = UIUtils.createSidebarButton("📋  New Reservation");
        Button btnCheckout    = UIUtils.createSidebarButton("🏁  Process Checkout");
        Button btnActivities  = UIUtils.createSidebarButton("📋  Room Activities");
        sidebar.getChildren().addAll(btnOverview, btnBooking, btnCheckout, btnActivities);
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

        Label statusLbl = new Label("Grand Meridian Hotel  —  Front Desk");
        statusLbl.setFont(Font.font("Segoe UI", FontWeight.BOLD, 20));
        statusLbl.setTextFill(Color.WHITE);

        Label agentLbl = new Label("👤 " + controller.getCurrentlyLoggedInUser());
        agentLbl.setFont(Font.font("Segoe UI", 14));
        agentLbl.setTextFill(Color.web("#aed6f1"));

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Button logoutBtn = new Button("Logout");
        UIUtils.styleButton(logoutBtn, "#dc3545", "#c82333");
        logoutBtn.setOnAction(e -> controller.logout(primaryStage));

        topBar.getChildren().addAll(menuBtn, statusLbl, spacer, agentLbl, logoutBtn);
        layout.setTop(topBar);

        // ── CONTENT AREA ───────────────────────────────────────────────────
        StackPane contentArea = new StackPane();
        contentArea.setPadding(new Insets(20, 30, 20, 30));

        ScrollPane scrollPane = new ScrollPane(contentArea);
        scrollPane.setFitToWidth(true);
        scrollPane.setStyle("-fx-background-color: transparent; -fx-background: #f4f7f6;");
        layout.setCenter(scrollPane);

        // ══════════════════════════════════════════════════════════════════
        // PAGE 1: ACTIVE GUESTS (enhanced)
        // ══════════════════════════════════════════════════════════════════
        VBox pageOverview = buildGuestsPage(primaryStage);

        // ══════════════════════════════════════════════════════════════════
        // PAGE 2: NEW RESERVATION (enhanced)
        // ══════════════════════════════════════════════════════════════════
        VBox pageBooking = buildBookingPage();

        // ══════════════════════════════════════════════════════════════════
        // PAGE 3: CHECKOUT (enhanced)
        // ══════════════════════════════════════════════════════════════════
        VBox pageCheckout = buildCheckoutPage(primaryStage);

        btnOverview.setOnAction(e -> {
            contentArea.getChildren().setAll(buildGuestsPage(primaryStage));
            setActiveButton(btnOverview);
        });
        btnBooking.setOnAction(e -> {
            contentArea.getChildren().setAll(buildBookingPage());
            setActiveButton(btnBooking);
        });
        btnCheckout.setOnAction(e -> {
            contentArea.getChildren().setAll(buildCheckoutPage(primaryStage));
            setActiveButton(btnCheckout);
        });
        btnActivities.setOnAction(e -> {
            contentArea.getChildren().setAll(buildActivitiesPage(primaryStage));
            setActiveButton(btnActivities);
        });

        // Default view
        contentArea.getChildren().setAll(pageOverview);
        setActiveButton(btnOverview);

        primaryStage.setScene(new Scene(layout, 1280, 820));
    }

    // ════════════════════════════════════════════════════════════════════
    // SIDEBAR ACTIVE HIGHLIGHT
    // ════════════════════════════════════════════════════════════════════
    private void setActiveButton(Button btn) {
        final String active = "-fx-background-color: #3a5b80; -fx-text-fill: white; -fx-cursor: hand; "
                + "-fx-border-width: 0 0 1 0; -fx-border-color: #3a5b80; "
                + "-fx-border-left-width: 4; -fx-border-left-color: #17a2b8;";
        if (activeSidebarBtn != null) {
            // restore default style via UIUtils — just re-trigger mouse-exited style
            String def = "-fx-background-color: transparent; -fx-text-fill: #d1d5db; -fx-cursor: hand; "
                    + "-fx-border-width: 0 0 1 0; -fx-border-color: #3a5b80;";
            activeSidebarBtn.setStyle(def);
        }
        btn.setStyle(active);
        activeSidebarBtn = btn;
    }

    // ════════════════════════════════════════════════════════════════════
    // PAGE 1 — ACTIVE GUESTS (search, status col, quick-checkout, context menu)
    // ════════════════════════════════════════════════════════════════════
    private VBox buildGuestsPage(Stage primaryStage) {
        VBox card = UIUtils.createCardContainer("Active Guests Overview");

        // ── Search bar ────────────────────────────────────────────────
        HBox searchRow = new HBox(12);
        searchRow.setAlignment(Pos.CENTER_LEFT);
        Label searchLbl = new Label("Search:");
        searchLbl.setFont(Font.font("Segoe UI", FontWeight.BOLD, 13));
        TextField searchField = new TextField();
        searchField.setPromptText("Filter by guest name or room number...");
        searchField.setPrefWidth(300);
        searchField.setStyle("-fx-background-radius: 5; -fx-border-radius: 5; -fx-padding: 6 10;");
        Button clearBtn = new Button("✕ Clear");
        UIUtils.styleButton(clearBtn, "#6c757d", "#5a6268");
        searchRow.getChildren().addAll(searchLbl, searchField, clearBtn);

        // ── Build the table ───────────────────────────────────────────
        ObservableList<CustomerFX> source = controller.getBookingService().getCustomerObservableList();
        FilteredList<CustomerFX> filtered = new FilteredList<>(source, p -> true);

        TableView<CustomerFX> custTable = buildEnhancedGuestTable(filtered, primaryStage);

        // Wire search
        searchField.textProperty().addListener((obs, oldV, newV) -> {
            String kw = newV == null ? "" : newV.trim().toLowerCase();
            filtered.setPredicate(c -> kw.isEmpty()
                    || c.getName().toLowerCase().contains(kw)
                    || c.getRoomNumber().toLowerCase().contains(kw));
        });
        clearBtn.setOnAction(e -> searchField.clear());

        // ── Empty state placeholder ───────────────────────────────────
        Label emptyLbl = new Label("No Active Guests — all rooms are free!");
        emptyLbl.setStyle("-fx-text-fill: #6c757d; -fx-font-size: 14px;");
        emptyLbl.setFont(Font.font("Segoe UI", 14));
        custTable.setPlaceholder(emptyLbl);

        // ── Edit button (existing) ────────────────────────────────────
        Button editGuestBtn = new Button("✏  Edit Selected Guest");
        UIUtils.styleButton(editGuestBtn, "#ffc107", "#e0a800");
        editGuestBtn.setStyle(editGuestBtn.getStyle() + "-fx-text-fill: black;");
        editGuestBtn.setOnAction(e -> {
            int idx = custTable.getSelectionModel().getSelectedIndex();
            if (idx >= 0) {
                openEditGuestDialog(custTable.getItems().get(idx), source.indexOf(custTable.getItems().get(idx)), custTable);
            } else {
                UIUtils.showAlert(Alert.AlertType.WARNING, "No Selection", "Please select a guest first.");
            }
        });

        // ── Stats row ─────────────────────────────────────────────────
        long overdueCount = source.stream()
                .filter(c -> LocalDate.parse(c.getCheckOut()).isBefore(LocalDate.now())).count();
        Label statsLbl = new Label("Total Guests: " + source.size()
                + "   |   Overdue: " + overdueCount);
        statsLbl.setStyle("-fx-text-fill: " + (overdueCount > 0 ? "#c0392b" : "#6c757d") + "; -fx-font-size: 12px;");
        source.addListener((javafx.collections.ListChangeListener<CustomerFX>) c -> {
            long od = source.stream()
                    .filter(cx -> LocalDate.parse(cx.getCheckOut()).isBefore(LocalDate.now())).count();
            statsLbl.setText("Total Guests: " + source.size() + "   |   Overdue: " + od);
            statsLbl.setStyle("-fx-text-fill: " + (od > 0 ? "#c0392b" : "#6c757d") + "; -fx-font-size: 12px;");
        });

        card.getChildren().addAll(searchRow, custTable, editGuestBtn, statsLbl);
        return new VBox(20, card);
    }

    /** Builds the enhanced guest table with Status + Quick-Checkout columns. */
    private TableView<CustomerFX> buildEnhancedGuestTable(FilteredList<CustomerFX> list, Stage primaryStage) {
        TableView<CustomerFX> t = new TableView<>(list);
        t.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        t.setPrefHeight(420);

        TableColumn<CustomerFX, String> colName    = col("Guest Name",   "name");
        TableColumn<CustomerFX, String> colContact = col("Contact",      "contact");
        TableColumn<CustomerFX, String> colEmail   = col("Email",        "email");
        TableColumn<CustomerFX, String> colRoom    = col("Room",         "roomNumber");
        TableColumn<CustomerFX, String> colIn      = col("Check-In",     "checkIn");
        TableColumn<CustomerFX, String> colOut     = col("Check-Out",    "checkOut");
        TableColumn<CustomerFX, Double> colBill    = new TableColumn<>("Est. Bill");
        colBill.setCellValueFactory(new PropertyValueFactory<>("totalBill"));

        // ── Status column ─────────────────────────────────────────────
        TableColumn<CustomerFX, String> colStatus = new TableColumn<>("Status");
        colStatus.setCellValueFactory(cell -> {
            String outStr = cell.getValue().getCheckOut();
            LocalDate out = LocalDate.parse(outStr);
            LocalDate today = LocalDate.now();
            String status;
            if (out.isBefore(today))       status = "Overdue";
            else if (out.equals(today))    status = "Checkout Today";
            else                           status = "Staying";
            return new javafx.beans.property.SimpleStringProperty(status);
        });
        colStatus.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(String s, boolean empty) {
                super.updateItem(s, empty);
                if (empty || s == null) { setText(null); setStyle(""); return; }
                setText(s);
                switch (s) {
                    case "Overdue"        -> setStyle("-fx-text-fill: #c0392b; -fx-font-weight: bold;");
                    case "Checkout Today" -> setStyle("-fx-text-fill: #d68910; -fx-font-weight: bold;");
                    default               -> setStyle("-fx-text-fill: #1e8449;");
                }
            }
        });

        // ── Quick Checkout button column ─────────────────────────────
        TableColumn<CustomerFX, Void> colAction = new TableColumn<>("Action");
        colAction.setCellFactory(col -> new TableCell<>() {
            private final Button btn = new Button("⏏ Checkout");
            {
                btn.setStyle("-fx-background-color: #17a2b8; -fx-text-fill: white; "
                        + "-fx-font-size: 11px; -fx-padding: 4 8; -fx-cursor: hand; -fx-background-radius: 4;");
                btn.setOnMouseEntered(e -> btn.setStyle("-fx-background-color: #138496; -fx-text-fill: white; "
                        + "-fx-font-size: 11px; -fx-padding: 4 8; -fx-cursor: hand; -fx-background-radius: 4;"));
                btn.setOnMouseExited(e -> btn.setStyle("-fx-background-color: #17a2b8; -fx-text-fill: white; "
                        + "-fx-font-size: 11px; -fx-padding: 4 8; -fx-cursor: hand; -fx-background-radius: 4;"));
                btn.setOnAction(e -> {
                    CustomerFX cFX = getTableView().getItems().get(getIndex());
                    performQuickCheckout(cFX.getRoomNumber(), primaryStage);
                });
            }
            @Override protected void updateItem(Void v, boolean empty) {
                super.updateItem(v, empty);
                setGraphic(empty ? null : btn);
            }
        });

        // ── ID Proof column ───────────────────────────────────────────
        TableColumn<CustomerFX, Void> colIdProof = new TableColumn<>("ID Proof");
        colIdProof.setPrefWidth(130);
        colIdProof.setStyle("-fx-alignment: CENTER;");
        colIdProof.setCellFactory(col -> new TableCell<>() {

            private final Button eyeBtn = new Button("👁  View ID");

            {
                eyeBtn.setStyle("-fx-background-color: #6f42c1; -fx-text-fill: white; "
                        + "-fx-font-size: 11px; -fx-padding: 4 8; -fx-cursor: hand; "
                        + "-fx-background-radius: 4;");
                eyeBtn.setOnMouseEntered(e -> eyeBtn.setStyle(
                        "-fx-background-color: #5a32a3; -fx-text-fill: white; "
                        + "-fx-font-size: 11px; -fx-padding: 4 8; -fx-cursor: hand; "
                        + "-fx-background-radius: 4;"));
                eyeBtn.setOnMouseExited(e -> eyeBtn.setStyle(
                        "-fx-background-color: #6f42c1; -fx-text-fill: white; "
                        + "-fx-font-size: 11px; -fx-padding: 4 8; -fx-cursor: hand; "
                        + "-fx-background-radius: 4;"));

                eyeBtn.setOnAction(e -> {
                    CustomerFX cFX = getTableView().getItems().get(getIndex());
                    openIdProofViewer(cFX, primaryStage);
                });
            }

            @Override protected void updateItem(Void v, boolean empty) {
                super.updateItem(v, empty);
                if (empty) { setGraphic(null); return; }
                CustomerFX cFX = getTableView().getItems().get(getIndex());
                String path = cFX.getIdProofPath();
                if (path == null || path.isBlank()) {
                    // No file uploaded — show a muted dash
                    Label noId = new Label("—");
                    noId.setStyle("-fx-text-fill: #aaaaaa; -fx-font-size: 12px;");
                    setGraphic(noId);
                } else {
                    setGraphic(eyeBtn);
                }
            }
        });

        t.getColumns().addAll(colName, colContact, colEmail, colRoom,
                colIn, colOut, colBill, colStatus, colAction, colIdProof);

        // ── Double-click to edit ──────────────────────────────────────
        t.setRowFactory(tv -> {
            TableRow<CustomerFX> row = new TableRow<>();
            row.setOnMouseClicked(e -> {
                if (e.getClickCount() == 2 && !row.isEmpty()) {
                    CustomerFX cFX = row.getItem();
                    ObservableList<CustomerFX> src = controller.getBookingService().getCustomerObservableList();
                    int srcIdx = src.indexOf(cFX);
                    openEditGuestDialog(cFX, srcIdx, t);
                }
            });

            // ── Right-click context menu ──────────────────────────────
            ContextMenu ctx = new ContextMenu();
            MenuItem editItem     = new MenuItem("✏  Edit Guest");
            MenuItem checkoutItem = new MenuItem("⏏  Checkout");
            ctx.getItems().addAll(editItem, checkoutItem);
            editItem.setOnAction(ev -> {
                CustomerFX cFX = row.getItem();
                if (cFX == null) return;
                ObservableList<CustomerFX> src = controller.getBookingService().getCustomerObservableList();
                int srcIdx = src.indexOf(cFX);
                openEditGuestDialog(cFX, srcIdx, t);
            });
            checkoutItem.setOnAction(ev -> {
                CustomerFX cFX = row.getItem();
                if (cFX != null) performQuickCheckout(cFX.getRoomNumber(), primaryStage);
            });
            row.setOnContextMenuRequested(ev -> {
                if (!row.isEmpty()) ctx.show(row, ev.getScreenX(), ev.getScreenY());
            });
            return row;
        });

        return t;
    }

    /** Quick checkout shortcut used by table button and context menu. */
    private void performQuickCheckout(String roomNo, Stage primaryStage) {
        BookingPair<Customer, AbstractRoom> pair = controller.getBookingByRoom(roomNo);
        if (pair == null) {
            UIUtils.showAlert(Alert.AlertType.ERROR, "Error", "Booking not found for room " + roomNo);
            return;
        }
        Customer c = pair.getCustomer();
        long days = Math.max(ChronoUnit.DAYS.between(c.getCheckIn(), LocalDate.now()), 1);
        boolean autoOverdue = LocalDate.now().isAfter(c.getCheckOut());
        double halfDay = pair.getRoom().calculateFinalPrice() / 2.0;

        // ── 3-option overstay dialog ──────────────────────────────────
        Alert dlg = new Alert(Alert.AlertType.CONFIRMATION);
        dlg.setTitle("Checkout — Room " + roomNo);
        dlg.setHeaderText("Checkout: " + c.getName() + "  |  Room " + roomNo);

        String autoNote = autoOverdue
                ? "\n\n⚠  Room is OVERDUE (planned out: " + c.getCheckOut().format(DISP_FMT) + ")."
                  + "\n    A half-day charge of ₹" + String.format("%.2f", halfDay) + " is recommended."
                : "";
        dlg.setContentText(String.format(
                "Guest : %s\nCheck-In: %s\nDays Stayed: %d\nBase Bill: ₹%.2f%s\n\n"
                + "Did the guest stay beyond the checkout time?",
                c.getName(), c.getCheckIn().format(DISP_FMT), days, c.getTotalBill(), autoNote));

        ButtonType stdBtn      = new ButtonType("✔  Standard Checkout",          ButtonBar.ButtonData.LEFT);
        ButtonType overstayBtn = new ButtonType("⏰  Yes, Overstayed (+₹" + String.format("%.0f", halfDay) + ")",
                                                ButtonBar.ButtonData.OTHER);
        ButtonType cancelBtn   = new ButtonType("Cancel",                         ButtonBar.ButtonData.CANCEL_CLOSE);
        dlg.getButtonTypes().setAll(stdBtn, overstayBtn, cancelBtn);

        // Pre-select overstay if auto-detected
        if (autoOverdue) {
            dlg.getDialogPane().lookupButton(overstayBtn)
               .setStyle("-fx-base: #e74c3c; -fx-text-fill: white; -fx-font-weight: bold;");
        }

        Optional<ButtonType> res = dlg.showAndWait();
        if (res.isEmpty() || res.get() == cancelBtn) return;

        boolean overstayed = (res.get() == overstayBtn);
        double extra       = overstayed ? halfDay : 0;
        double finalBill   = c.getTotalBill() + extra;

        controller.processCheckout(pair, overstayed, extra);

        // ── Invoice summary ───────────────────────────────────────────
        String invoiceTxt = String.format(
                "Room:           %s\nGuest:          %s\n\n"
                + "Base Bill:      ₹%.2f\n"
                + "Overstay Charge: ₹%.2f\n"
                + "─────────────────────────\n"
                + "TOTAL PAID:     ₹%.2f\n\n"
                + "Agent: %s",
                roomNo, c.getName(),
                c.getTotalBill(), extra, finalBill,
                controller.getCurrentlyLoggedInUser());
        UIUtils.showAlert(Alert.AlertType.INFORMATION, "Checked Out — Final Invoice", invoiceTxt);
    }

    // ── ID Proof viewer ────────────────────────────────────────────────
    /** Opens the uploaded ID proof.
     *  – JPG / PNG  → shown inline in a JavaFX Image dialog.
     *  – PDF / other → opened with the OS default application via Desktop.open().
     */
    private void openIdProofViewer(CustomerFX cFX, Stage owner) {
        String path  = cFX.getIdProofPath();
        String idNum = cFX.getIdNumber();

        if (path == null || path.isBlank()) {
            UIUtils.showAlert(Alert.AlertType.WARNING, "No ID Proof",
                    "No ID proof was uploaded for " + cFX.getName() + ".");
            return;
        }

        java.io.File file = new java.io.File(path);
        if (!file.exists()) {
            UIUtils.showAlert(Alert.AlertType.ERROR, "File Not Found",
                    "The ID proof file could not be located:\n" + path
                    + "\n\nThe file may have been moved or deleted.");
            return;
        }

        String lower = path.toLowerCase();
        boolean isImage = lower.endsWith(".jpg") || lower.endsWith(".jpeg")
                       || lower.endsWith(".png");

        if (isImage) {
            // ── Inline image viewer dialog ─────────────────────────────
            Stage viewer = new Stage();
            viewer.initOwner(owner);
            viewer.initModality(Modality.APPLICATION_MODAL);
            viewer.setTitle("ID Proof — " + cFX.getName()
                    + (idNum.isBlank() ? "" : "  |  ID: " + idNum));

            VBox root = new VBox(14);
            root.setPadding(new Insets(20));
            root.setStyle("-fx-background-color: #1a1a2e;");
            root.setAlignment(Pos.CENTER);

            // Guest info strip
            Label guestLbl = new Label("👤 " + cFX.getName()
                    + "   |   Room: " + cFX.getRoomNumber()
                    + "   |   ID No: " + (idNum.isBlank() ? "N/A" : idNum));
            guestLbl.setFont(Font.font("Segoe UI", FontWeight.BOLD, 13));
            guestLbl.setTextFill(Color.web("#aed6f1"));

            // Image
            javafx.scene.image.Image img =
                    new javafx.scene.image.Image(file.toURI().toString(), true);
            javafx.scene.image.ImageView iv = new javafx.scene.image.ImageView(img);
            iv.setPreserveRatio(true);
            iv.setFitWidth(600);
            iv.setFitHeight(500);

            Label fileLbl = new Label("📁 " + file.getName());
            fileLbl.setFont(Font.font("Segoe UI", 11));
            fileLbl.setTextFill(Color.web("#8da1b9"));

            Button closeBtn = new Button("✕  Close");
            UIUtils.styleButton(closeBtn, "#6c757d", "#5a6268");
            closeBtn.setOnAction(e -> viewer.close());

            root.getChildren().addAll(guestLbl, iv, fileLbl, closeBtn);

            ScrollPane sp = new ScrollPane(root);
            sp.setFitToWidth(true);
            sp.setStyle("-fx-background-color: #1a1a2e;");

            viewer.setScene(new Scene(sp, 660, 600));
            viewer.show();

        } else {
            // ── Open with OS default app (PDF, etc.) ──────────────────
            try {
                if (java.awt.Desktop.isDesktopSupported()) {
                    java.awt.Desktop.getDesktop().open(file);
                } else {
                    UIUtils.showAlert(Alert.AlertType.INFORMATION, "Open File",
                            "Please open the file manually:\n" + path);
                }
            } catch (java.io.IOException ex) {
                UIUtils.showAlert(Alert.AlertType.ERROR, "Cannot Open File",
                        "Failed to open the file:\n" + ex.getMessage()
                        + "\n\nPath: " + path);
            }
        }
    }

    // ════════════════════════════════════════════════════════════════════
    // PAGE 2 — NEW RESERVATION (room details preview, live billing)
    // ════════════════════════════════════════════════════════════════════
    private VBox buildBookingPage() {
        VBox card = UIUtils.createCardContainer("New Reservation");

        // ── Guest info fields ──────────────────────────────────────────
        GridPane grid = new GridPane();
        grid.setVgap(14); grid.setHgap(18);

        TextField nameIn       = new TextField(); nameIn.setPromptText("Guest Name *");      ValidationUtils.makeAlphabeticOnly(nameIn);
        TextField contactIn    = new TextField(); contactIn.setPromptText("Phone (10 digits) *"); ValidationUtils.makeNumericOnly(contactIn);
        TextField altContactIn = new TextField(); altContactIn.setPromptText("Alt Contact");  ValidationUtils.makeNumericOnly(altContactIn);
        TextField emailIn      = new TextField(); emailIn.setPromptText("Email Address *");
        TextField cityIn       = new TextField(); cityIn.setPromptText("City");               ValidationUtils.makeAlphabeticOnly(cityIn);

        DatePicker checkInPicker  = new DatePicker(LocalDate.now());  checkInPicker.setEditable(false);
        DatePicker checkOutPicker = new DatePicker(LocalDate.now().plusDays(1)); checkOutPicker.setEditable(false);

        checkInPicker.setDayCellFactory(picker -> new DateCell() {
            @Override public void updateItem(LocalDate date, boolean empty) {
                super.updateItem(date, empty);
                if (empty || date.isBefore(LocalDate.now())) {
                    setDisable(true); setStyle("-fx-background-color: #ffdddd; -fx-text-fill: #aaaaaa;");
                }
            }
        });
        checkOutPicker.setDayCellFactory(picker -> new DateCell() {
            @Override public void updateItem(LocalDate date, boolean empty) {
                super.updateItem(date, empty);
                LocalDate inD = checkInPicker.getValue();
                if (empty || inD == null || !date.isAfter(inD)) {
                    setDisable(true); setStyle("-fx-background-color: #ffdddd; -fx-text-fill: #aaaaaa;");
                }
            }
        });
        checkInPicker.valueProperty().addListener((obs, o, n) -> {
            if (n != null && checkOutPicker.getValue() != null && !checkOutPicker.getValue().isAfter(n)) {
                checkOutPicker.setValue(n.plusDays(1));
            }
        });

        // ── Room combo (date-aware) ────────────────────────────────────
        ComboBox<String> roomBox = new ComboBox<>();
        roomBox.setPromptText("Select an Available Room...");
        roomBox.setPrefWidth(340);

        // Hint label: "5 rooms available for selected dates"
        Label availHint = new Label();
        availHint.setStyle("-fx-text-fill: #1a7a3c; -fx-font-size: 11px;");

        // Refreshes the room dropdown based on currently selected dates
        Runnable refreshRooms = () -> {
            LocalDate inD  = checkInPicker.getValue();
            LocalDate outD = checkOutPicker.getValue();
            if (inD == null || outD == null || !outD.isAfter(inD)) return;

            String currentSel = roomBox.getValue();
            List<String> rooms = controller.getAvailableRoomsForDates(inD, outD);
            roomBox.getItems().setAll(rooms);

            // Keep selection if it's still valid; otherwise clear
            if (currentSel != null && rooms.contains(currentSel)) {
                roomBox.setValue(currentSel);
            } else {
                roomBox.getSelectionModel().clearSelection();
            }
            int count = rooms.size();
            availHint.setText(count == 0
                    ? "\u26A0 No rooms available for these dates"
                    : count + " room" + (count == 1 ? "" : "s") + " available for selected dates");
            availHint.setStyle("-fx-text-fill: " + (count == 0 ? "#c0392b" : "#1a7a3c") + "; -fx-font-size: 11px;");
        };

        // Refresh on open (existing behaviour)
        roomBox.setOnShowing(e -> refreshRooms.run());

        // ── Room detail preview card ───────────────────────────────────
        VBox roomPreview = new VBox(6);
        roomPreview.setPadding(new Insets(12, 16, 12, 16));
        roomPreview.setStyle("-fx-background-color: #eaf4fb; -fx-background-radius: 8; "
                + "-fx-border-color: #aed6f1; -fx-border-radius: 8; -fx-border-width: 1;");
        roomPreview.setVisible(false); roomPreview.setManaged(false);
        Label previewTitle   = styledLabel("Room Details", "#1a5276", 13, true);
        Label previewType    = styledLabel("", "#34495e", 12, false);
        Label previewPrice   = styledLabel("", "#1a7a3c", 13, true);
        Label previewAmen    = styledLabel("", "#555555", 12, false);
        roomPreview.getChildren().addAll(previewTitle, previewType, previewPrice, previewAmen);

        // ── Live bill preview ──────────────────────────────────────────
        HBox billBox = new HBox(12);
        billBox.setAlignment(Pos.CENTER_LEFT);
        billBox.setPadding(new Insets(10, 16, 10, 16));
        billBox.setStyle("-fx-background-color: #eafaf1; -fx-background-radius: 8; "
                + "-fx-border-color: #a9dfbf; -fx-border-radius: 8; -fx-border-width: 1;");
        billBox.setVisible(false); billBox.setManaged(false);
        Label billIcon  = new Label("💰");
        Label billLabel = styledLabel("Estimated Bill: ₹0", "#1a5276", 14, true);
        Label daysLabel = styledLabel("", "#6c757d", 12, false);
        billBox.getChildren().addAll(billIcon, billLabel, daysLabel);

        // ── Validation errors label ────────────────────────────────────
        Label errLabel = new Label();
        errLabel.setStyle("-fx-text-fill: #c0392b; -fx-font-size: 12px;");
        errLabel.setWrapText(true);
        errLabel.setVisible(false); errLabel.setManaged(false);

        // Wire room selection → preview + bill; also wire dates → refresh rooms
        Runnable updateBillAndPreview = () -> {
            String sel = roomBox.getValue();
            LocalDate in = checkInPicker.getValue();
            LocalDate out = checkOutPicker.getValue();
            if (sel != null && in != null && out != null && out.isAfter(in)) {
                String rNo = sel.split(" ")[1]; // "Room 101 | ..."
                AbstractRoom room = controller.getRoomService().getRoomMap().get(rNo);
                if (room != null) {
                    long days = ChronoUnit.DAYS.between(in, out);
                    double bill = calculateBill(days, room);
                    previewType.setText("Type: " + room.getType() + "   |   Room " + room.getRoomNumber());
                    previewPrice.setText("Price: \u20B9" + String.format("%.0f", room.calculateFinalPrice()) + " / night");
                    previewAmen.setText("Amenities: " + room.getProvidedAmenities());
                    roomPreview.setVisible(true); roomPreview.setManaged(true);
                    billLabel.setText("Estimated Bill: \u20B9" + String.format("%.2f", bill));
                    daysLabel.setText("(" + days + " night" + (days == 1 ? "" : "s") + " \u00D7 \u20B9" + String.format("%.0f", room.calculateFinalPrice()) + ")");
                    billBox.setVisible(true); billBox.setManaged(true);
                }
            } else {
                roomPreview.setVisible(false); roomPreview.setManaged(false);
                billBox.setVisible(false);    billBox.setManaged(false);
            }
        };
        roomBox.valueProperty().addListener((obs, o, n) -> updateBillAndPreview.run());
        // Date changes → refresh available rooms list + bill preview
        checkInPicker.valueProperty().addListener((obs, o, n) -> { refreshRooms.run(); updateBillAndPreview.run(); });
        checkOutPicker.valueProperty().addListener((obs, o, n) -> { refreshRooms.run(); updateBillAndPreview.run(); });
        // Initial populate
        refreshRooms.run();

        // ── Validation labels under fields ─────────────────────────────
        Label nameErr    = inlineErr(); Label contactErr = inlineErr();
        Label emailErr   = inlineErr(); Label roomErr    = inlineErr();
        nameIn.focusedProperty().addListener((obs, o, n) -> { if (!n) validateName(nameIn.getText(), nameErr); });
        contactIn.focusedProperty().addListener((obs, o, n) -> { if (!n) validatePhone(contactIn.getText(), contactErr); });
        emailIn.focusedProperty().addListener((obs, o, n) -> { if (!n) validateEmail(emailIn.getText(), emailErr); });

        // ── Government ID fields ───────────────────────────────────────
        TextField idNumIn = new TextField();
        idNumIn.setPromptText("Enter ID Number");

        // File path state
        final String[] idProofPath = {""};  // mutable holder

        Button uploadBtn = new Button("📂  Choose File");
        uploadBtn.setStyle("-fx-background-color: #17a2b8; -fx-text-fill: white; -fx-font-weight: bold; "
                + "-fx-background-radius: 5; -fx-padding: 7 14; -fx-cursor: hand;");
        uploadBtn.setOnMouseEntered(e -> uploadBtn.setStyle("-fx-background-color: #138496; -fx-text-fill: white; "
                + "-fx-font-weight: bold; -fx-background-radius: 5; -fx-padding: 7 14; -fx-cursor: hand;"));
        uploadBtn.setOnMouseExited(e  -> uploadBtn.setStyle("-fx-background-color: #17a2b8; -fx-text-fill: white; "
                + "-fx-font-weight: bold; -fx-background-radius: 5; -fx-padding: 7 14; -fx-cursor: hand;"));

        Label fileNameLbl = new Label("No file selected");
        fileNameLbl.setStyle("-fx-text-fill: #6c757d; -fx-font-size: 11px;");
        fileNameLbl.setMaxWidth(180);
        fileNameLbl.setWrapText(false);
        fileNameLbl.setEllipsisString("…");

        uploadBtn.setOnAction(ev -> {
            javafx.stage.FileChooser fc = new javafx.stage.FileChooser();
            fc.setTitle("Select Government ID Proof");
            fc.getExtensionFilters().addAll(
                    new javafx.stage.FileChooser.ExtensionFilter("ID Proof (JPG / PNG / PDF)",
                            "*.jpg", "*.jpeg", "*.png", "*.pdf"));
            java.io.File chosen = fc.showOpenDialog(null);
            if (chosen != null) {
                idProofPath[0] = chosen.getAbsolutePath();
                // Show only the file name, not the full path
                fileNameLbl.setText("✔ " + chosen.getName());
                fileNameLbl.setStyle("-fx-text-fill: #28a745; -fx-font-size: 11px;");
            }
        });

        HBox uploadBox = new HBox(10, uploadBtn, fileNameLbl);
        uploadBox.setAlignment(javafx.geometry.Pos.CENTER_LEFT);

        Label idErr = inlineErr();

        // ── Layout grid ───────────────────────────────────────────
        grid.addRow(0, fieldCol("Name *", nameIn, nameErr),      fieldCol("Phone *", contactIn, contactErr), fieldCol("Alt Contact", altContactIn, null));
        grid.addRow(1, fieldCol("Email *", emailIn, emailErr),   fieldCol("City", cityIn, null),             fieldCol("Room", roomBox, roomErr));
        // ─ NEW ROW: ID verification ─────────────────────────────────
        // fieldCol() only accepts Control; uploadBox is an HBox, so build the column manually
        Label uploadLbl = new Label("Upload ID Proof *");
        uploadLbl.setStyle("-fx-font-family: 'Segoe UI'; -fx-font-size: 12px; -fx-text-fill: #555555;");
        VBox uploadCol = new VBox(3, uploadLbl, uploadBox);
        HBox.setHgrow(uploadCol, Priority.ALWAYS);

        grid.addRow(2, fieldCol("Govt ID Number *", idNumIn, idErr), uploadCol, new VBox());
        // ─ Date pickers (now row 3) ──────────────────────────────────
        grid.addRow(3, fieldCol("Check-In", checkInPicker, null), fieldCol("Check-Out", checkOutPicker, null),
                fieldCol("", availHint, null));

        // ── Book button ───────────────────────────────────────────
        Button bookBtn = new Button("\u2714  Confirm Booking");
        UIUtils.styleButton(bookBtn, "#28a745", "#218838");

        bookBtn.setOnAction(e -> {
            errLabel.setVisible(false); errLabel.setManaged(false);
            boolean ok = true;
            ok &= validateName(nameIn.getText(), nameErr);
            ok &= validatePhone(contactIn.getText(), contactErr);
            ok &= validateEmail(emailIn.getText(), emailErr);
            if (roomBox.getValue() == null) { roomErr.setText("Please select a room."); roomErr.setVisible(true); ok = false; }
            else { roomErr.setVisible(false); }

            // ── ID validation ──────────────────────────────────────
            boolean idOk = true;
            if (idNumIn.getText().trim().isEmpty()) {
                idErr.setText("ID number is required.");
                idErr.setVisible(true); idErr.setManaged(true);
                idOk = false;
            } else { idErr.setVisible(false); idErr.setManaged(false); }

            if (idProofPath[0].isEmpty()) {
                // Highlight the upload button
                uploadBtn.setStyle("-fx-background-color: #c0392b; -fx-text-fill: white; "
                        + "-fx-font-weight: bold; -fx-background-radius: 5; -fx-padding: 7 14; -fx-cursor: hand;");
                idOk = false;
            }

            if (!idOk) {
                errLabel.setText("⚠ Please provide valid ID details.");
                errLabel.setVisible(true); errLabel.setManaged(true);
                return;
            }
            if (!ok) {
                errLabel.setText("⚠ Please fix the highlighted fields before submitting.");
                errLabel.setVisible(true); errLabel.setManaged(true);
                return;
            }

            bookBtn.setDisable(true);
            String err = controller.bookRoom(
                    nameIn.getText().trim(), contactIn.getText().trim(),
                    altContactIn.getText().trim(), emailIn.getText().trim(), cityIn.getText().trim(),
                    checkInPicker.getValue(), checkOutPicker.getValue(), roomBox.getValue(),
                    idNumIn.getText().trim(), idProofPath[0]);
            bookBtn.setDisable(false);
            if (err != null) { UIUtils.showAlert(Alert.AlertType.ERROR, "Booking Error", err); return; }
            double bill = controller.calculateInitialBill(checkInPicker.getValue(), checkOutPicker.getValue(), roomBox.getValue());
            UIUtils.showAlert(Alert.AlertType.INFORMATION, "Booking Confirmed",
                    String.format("Room booked successfully!\nEstimated Bill: ₹%.2f", bill));
            nameIn.clear(); contactIn.clear(); altContactIn.clear(); emailIn.clear(); cityIn.clear();
            idNumIn.clear(); idProofPath[0] = ""; fileNameLbl.setText("No file selected");
            fileNameLbl.setStyle("-fx-text-fill: #6c757d; -fx-font-size: 11px;");
            uploadBtn.setStyle("-fx-background-color: #17a2b8; -fx-text-fill: white; -fx-font-weight: bold; "
                    + "-fx-background-radius: 5; -fx-padding: 7 14; -fx-cursor: hand;");
            roomBox.getSelectionModel().clearSelection();
            checkInPicker.setValue(LocalDate.now()); checkOutPicker.setValue(LocalDate.now().plusDays(1));
            roomPreview.setVisible(false); roomPreview.setManaged(false);
            billBox.setVisible(false);    billBox.setManaged(false);
        });

        HBox btnRow = new HBox(bookBtn); btnRow.setAlignment(Pos.CENTER_RIGHT);
        card.getChildren().addAll(grid, roomPreview, billBox, errLabel, btnRow);
        return new VBox(20, card);
    }

    // ═══════════════════════════════════════════════════════════════════
    // PAGE 3 — CHECKOUT (dropdown, details panel, payment, overstay dialog)
    // ═══════════════════════════════════════════════════════════════════
    private VBox buildCheckoutPage(Stage primaryStage) {
        VBox card = UIUtils.createCardContainer("Process Checkout");

        // ── Room selection dropdown (only occupied rooms) ─────────────
        HBox topRow = new HBox(20);
        topRow.setAlignment(Pos.CENTER_LEFT);
        ComboBox<String> roomSel = new ComboBox<>();
        roomSel.setPromptText("Select Occupied Room...");
        roomSel.setPrefWidth(280);
        roomSel.setOnShowing(e -> roomSel.getItems().setAll(getOccupiedRooms()));

        Label selLabel = new Label("Room:");
        selLabel.setFont(Font.font("Segoe UI", FontWeight.BOLD, 13));
        topRow.getChildren().addAll(selLabel, roomSel);

        // ── Customer details preview ────────────────────────────────
        VBox detailsBox = new VBox(10);
        detailsBox.setPadding(new Insets(14, 18, 14, 18));
        detailsBox.setStyle("-fx-background-color: #eaf4fb; -fx-background-radius: 8; "
                + "-fx-border-color: #aed6f1; -fx-border-radius: 8; -fx-border-width: 1;");
        detailsBox.setVisible(false); detailsBox.setManaged(false);

        Label detGuest    = styledLabel("", "#1a1a2e", 14, true);
        Label detCheckin  = styledLabel("", "#34495e", 13, false);
        Label detDays     = styledLabel("", "#34495e", 13, false);
        Label detBaseBill = styledLabel("", "#1a7a3c", 13, false);
        Label detExtra    = styledLabel("", "#c0392b", 13, false);  // overstay charge row
        Label detTotal    = styledLabel("", "#1a5276", 15, true);    // total row
        Label detOverdue  = styledLabel("", "#c0392b", 13, true);    // warning banner
        detailsBox.getChildren().addAll(
                styledLabel("Guest Information", "#1a5276", 13, true),
                new Separator(), detGuest, detCheckin, detDays,
                new Separator(),
                detBaseBill, detExtra, detTotal, detOverdue);

        // ── Payment method ────────────────────────────────────────────
        HBox payRow = new HBox(15);
        payRow.setAlignment(Pos.CENTER_LEFT);
        payRow.setVisible(false); payRow.setManaged(false);
        Label payLabel = new Label("Payment Method:");
        payLabel.setFont(Font.font("Segoe UI", FontWeight.BOLD, 13));
        ComboBox<String> payBox = new ComboBox<>(
                FXCollections.observableArrayList("\uD83D\uDCB5  Cash", "\uD83D\uDCF1  UPI", "\uD83D\uDCB3  Card"));
        payBox.setPromptText("Select Method...");
        payBox.setValue("\uD83D\uDCB5  Cash");
        payRow.getChildren().addAll(payLabel, payBox);

        // ── Checkout button ───────────────────────────────────────────
        Button checkoutBtn = new Button("Process Checkout & Generate Invoice");
        UIUtils.styleButton(checkoutBtn, "#17a2b8", "#138496");
        checkoutBtn.setDisable(true);

        // Wire room selection → preview panel
        roomSel.valueProperty().addListener((obs, o, sel) -> {
            if (sel == null) {
                detailsBox.setVisible(false); detailsBox.setManaged(false);
                payRow.setVisible(false);     payRow.setManaged(false);
                checkoutBtn.setDisable(true);
                return;
            }
            String rNo = sel.split(" ")[1];
            BookingPair<Customer, AbstractRoom> pair = controller.getBookingByRoom(rNo);
            if (pair == null) return;
            Customer c = pair.getCustomer();
            long days = Math.max(ChronoUnit.DAYS.between(c.getCheckIn(), LocalDate.now()), 1);
            boolean autoOverdue = LocalDate.now().isAfter(c.getCheckOut());
            double halfDay = pair.getRoom().calculateFinalPrice() / 2.0;

            detGuest.setText("Guest: " + c.getName() + "   |   Contact: " + c.getContact());
            detCheckin.setText("Check-In: " + c.getCheckIn().format(DISP_FMT)
                    + "   \u2192   Planned Out: " + c.getCheckOut().format(DISP_FMT));
            detDays.setText("Days Stayed: " + days);
            detBaseBill.setText("Base Bill:          \u20B9" + String.format("%.2f", c.getTotalBill()));
            detExtra.setText(autoOverdue
                    ? "Suggested Overstay Charge: \u20B9" + String.format("%.2f", halfDay) + "  (half-day rate)"
                    : "Overstay Charge:    \u20B90.00");
            detExtra.setStyle("-fx-text-fill: " + (autoOverdue ? "#c0392b" : "#6c757d") + "; -fx-font-size: 13px;");
            detTotal.setText("Estimated Total:    \u20B9" + String.format("%.2f",
                    c.getTotalBill() + (autoOverdue ? halfDay : 0)));
            detOverdue.setText(autoOverdue
                    ? "\u26A0  Room is OVERDUE \u2014 overstay dialog will appear at checkout."
                    : "");
            detOverdue.setVisible(autoOverdue); detOverdue.setManaged(autoOverdue);

            detailsBox.setVisible(true); detailsBox.setManaged(true);
            payRow.setVisible(true);     payRow.setManaged(true);
            checkoutBtn.setDisable(false);
        });

        // ── Checkout button action (3-option overstay dialog) ───────────
        checkoutBtn.setOnAction(e -> {
            String sel = roomSel.getValue();
            if (sel == null) return;
            String rNo = sel.split(" ")[1];
            BookingPair<Customer, AbstractRoom> pair = controller.getBookingByRoom(rNo);
            if (pair == null) {
                UIUtils.showAlert(Alert.AlertType.ERROR, "Error", "Booking not found.");
                return;
            }

            Customer c = pair.getCustomer();
            String payMethod = payBox.getValue() == null ? "Cash" : payBox.getValue().replaceAll(".*  ", "");
            boolean autoOverdue = LocalDate.now().isAfter(c.getCheckOut());
            double halfDay = pair.getRoom().calculateFinalPrice() / 2.0;

            // ─── 3-OPTION OVERSTAY DIALOG ─────────────────────────────
            Alert overstayDlg = new Alert(Alert.AlertType.CONFIRMATION);
            overstayDlg.setTitle("Checkout — Room " + rNo);
            overstayDlg.setHeaderText("Checkout: " + c.getName() + "  |  Room " + rNo + "  |  Payment: " + payMethod);

            String note = autoOverdue
                    ? "\n\n\u26A0  OVERDUE detected (planned: " + c.getCheckOut().format(DISP_FMT) + ")."
                      + "\n    An overstay charge of \u20B9" + String.format("%.2f", halfDay) + " is recommended."
                    : "";
            overstayDlg.setContentText(String.format(
                    "Guest:       %s\nCheck-In:    %s\nBase Bill:   \u20B9%.2f%s\n\n"
                    + "Did the guest stay beyond the checkout time?",
                    c.getName(), c.getCheckIn().format(DISP_FMT), c.getTotalBill(), note));

            ButtonType stdBtn      = new ButtonType("\u2714  Standard Checkout",
                                                    ButtonBar.ButtonData.LEFT);
            ButtonType overstayBtn = new ButtonType(
                    "\u23F0  Yes, Overstayed  (+\u20B9" + String.format("%.0f", halfDay) + " half-day charge)",
                    ButtonBar.ButtonData.OTHER);
            ButtonType cancelBtn   = new ButtonType("Cancel",
                                                    ButtonBar.ButtonData.CANCEL_CLOSE);
            overstayDlg.getButtonTypes().setAll(stdBtn, overstayBtn, cancelBtn);

            // Highlight the overstay button red if auto-overdue
            if (autoOverdue) {
                overstayDlg.getDialogPane().lookupButton(overstayBtn)
                           .setStyle("-fx-base: #e74c3c; -fx-text-fill: white; -fx-font-weight: bold;");
            }

            Optional<ButtonType> choice = overstayDlg.showAndWait();
            if (choice.isEmpty() || choice.get() == cancelBtn) return;

            boolean overstayed = (choice.get() == overstayBtn);
            double extra       = overstayed ? halfDay : 0;
            double finalBill   = c.getTotalBill() + extra;

            // Commit
            Customer saved = pair.getCustomer();
            checkoutBtn.setDisable(true);
            controller.processCheckout(pair, overstayed, extra);

            // ─── INVOICE ALERT (with full breakdown) ───────────────────
            Alert invoice = new Alert(Alert.AlertType.INFORMATION);
            invoice.setTitle("Final Invoice");
            invoice.setHeaderText("Invoice \u2014 " + saved.getName());
            invoice.setContentText(String.format(
                    "Room:              %s\n"
                    + "Guest:             %s\n"
                    + "Contact:           %s\n"
                    + "Email:             %s\n"
                    + "Check-In:          %s\n"
                    + "Check-Out:         %s\n"
                    + "Payment:           %s\n\n"
                    + "Base Bill:         \u20B9%.2f\n"
                    + "Overstay Charge:   \u20B9%.2f\n"
                    + "\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\n"
                    + "TOTAL PAID:        \u20B9%.2f\n\n"
                    + "Agent: %s\nThank you for your stay!",
                    rNo, saved.getName(), saved.getContact(), saved.getEmail(),
                    saved.getCheckIn().format(DISP_FMT), LocalDate.now().format(DISP_FMT),
                    payMethod,
                    saved.getTotalBill(), extra, finalBill,
                    controller.getCurrentlyLoggedInUser()));

            ButtonType okBtn  = new ButtonType("OK",              ButtonBar.ButtonData.OK_DONE);
            ButtonType pdfBtn = new ButtonType("Save / Print PDF", ButtonBar.ButtonData.APPLY);
            invoice.getButtonTypes().setAll(pdfBtn, okBtn);
            Optional<ButtonType> invRes = invoice.showAndWait();

            if (invRes.isPresent() && invRes.get() == pdfBtn) {
                printInvoice(primaryStage, saved, rNo, extra, finalBill, payMethod);
            }

            // Reset UI
            roomSel.getItems().clear();
            roomSel.getSelectionModel().clearSelection();
            detailsBox.setVisible(false);  detailsBox.setManaged(false);
            payRow.setVisible(false);      payRow.setManaged(false);
            checkoutBtn.setDisable(true);
        });

        HBox btnRow = new HBox(checkoutBtn); btnRow.setAlignment(Pos.CENTER_RIGHT);
        card.getChildren().addAll(topRow, detailsBox, payRow, btnRow);
        return new VBox(20, card);
    }

    // ════════════════════════════════════════════════════════════════════
    // EDIT GUEST DIALOG (existing, slightly enhanced)
    // ════════════════════════════════════════════════════════════════════
    private void openEditGuestDialog(CustomerFX guestFX, int listIndex, TableView<CustomerFX> table) {
        BookingPair<Customer, AbstractRoom> pair = controller.getBookingByRoom(guestFX.getRoomNumber());
        if (pair == null) return;
        Customer cust = pair.getCustomer();

        Stage dialog = new Stage();
        dialog.initModality(Modality.APPLICATION_MODAL);
        dialog.setTitle("Edit Guest — Room " + cust.getRoomNumber());

        VBox layout = new VBox(15);
        layout.setPadding(new Insets(24));
        layout.setStyle("-fx-background-color: white;");

        Label header = new Label("Update details for " + cust.getName());
        header.setFont(Font.font("Segoe UI", FontWeight.BOLD, 15));
        header.setTextFill(Color.web("#1a252c"));

        GridPane grid = new GridPane();
        grid.setHgap(12); grid.setVgap(14);

        TextField nameIn       = new TextField(cust.getName());
        TextField contactIn    = new TextField(cust.getContact());
        TextField altContactIn = new TextField(cust.getAltContact());
        TextField emailIn      = new TextField(cust.getEmail());
        TextField cityIn       = new TextField(cust.getCity());

        ValidationUtils.makeAlphabeticOnly(nameIn);
        ValidationUtils.makeAlphabeticOnly(cityIn);
        ValidationUtils.makeNumericOnly(contactIn);
        ValidationUtils.makeNumericOnly(altContactIn);

        grid.addRow(0, new Label("Name:"),        nameIn);
        grid.addRow(1, new Label("Contact:"),     contactIn);
        grid.addRow(2, new Label("Alt Contact:"), altContactIn);
        grid.addRow(3, new Label("Email:"),       emailIn);
        grid.addRow(4, new Label("City:"),        cityIn);

        Label errLbl = new Label();
        errLbl.setStyle("-fx-text-fill: #c0392b; -fx-font-size: 12px;");

        Button saveBtn = new Button("Save Changes");
        UIUtils.styleButton(saveBtn, "#28a745", "#218838");
        saveBtn.setOnAction(e -> {
            if (nameIn.getText().isBlank() || emailIn.getText().isBlank()) {
                errLbl.setText("Name and Email are required."); return;
            }
            if (!emailIn.getText().contains("@")) {
                errLbl.setText("Enter a valid email address."); return;
            }
            // Use source list index for update
            ObservableList<CustomerFX> src = controller.getBookingService().getCustomerObservableList();
            int srcIdx = src.indexOf(guestFX);
            if (srcIdx < 0) srcIdx = listIndex;
            controller.updateCustomerDetails(cust, nameIn.getText(), contactIn.getText(),
                    altContactIn.getText(), emailIn.getText(), cityIn.getText(), srcIdx);
            if (table != null) table.refresh();
            dialog.close();
            UIUtils.showAlert(Alert.AlertType.INFORMATION, "Success", "Guest details updated.");
        });

        Button cancelBtn = new Button("Cancel");
        UIUtils.styleButton(cancelBtn, "#6c757d", "#5a6268");
        cancelBtn.setOnAction(e -> dialog.close());

        HBox btns = new HBox(10, saveBtn, cancelBtn);
        btns.setAlignment(Pos.CENTER_RIGHT);

        layout.getChildren().addAll(header, grid, errLbl, btns);
        dialog.setScene(new Scene(layout, 380, 400));
        dialog.showAndWait();
    }

    // ════════════════════════════════════════════════════════════════════
    // HELPER METHODS
    // ════════════════════════════════════════════════════════════════════

    /** Returns rich-format strings for available rooms. */
    private List<String> getAvailableRooms() {
        return controller.getRoomService().getRoomMap().values().stream()
                .filter(r -> r.isAvailable() && !r.isUnderService())
                .sorted(Comparator.comparing(AbstractRoom::getRoomNumber))
                .map(r -> "Room " + r.getRoomNumber() + " | " + r.getType()
                        + " | ₹" + String.format("%.0f", r.calculateFinalPrice())
                        + " | " + r.getProvidedAmenities())
                .toList();
    }

    /** Returns room strings for occupied rooms only. */
    private List<String> getOccupiedRooms() {
        return controller.getBookingService().getActiveBookings().stream()
                .map(p -> "Room " + p.getRoom().getRoomNumber() + " — " + p.getCustomer().getName())
                .sorted()
                .toList();
    }

    /** Bill = days × room final price. */
    private double calculateBill(long days, AbstractRoom room) {
        return days * room.calculateFinalPrice();
    }

    /** Name must not be blank. */
    private boolean validateName(String val, Label errLbl) {
        if (val == null || val.isBlank()) {
            errLbl.setText("Name is required."); errLbl.setVisible(true); return false;
        }
        errLbl.setVisible(false); return true;
    }

    /** Phone must be exactly 10 digits. */
    private boolean validatePhone(String val, Label errLbl) {
        if (val == null || !val.matches("\\d{10}")) {
            errLbl.setText("Must be 10 digits."); errLbl.setVisible(true); return false;
        }
        errLbl.setVisible(false); return true;
    }

    /** Basic email format check. */
    private boolean validateEmail(String val, Label errLbl) {
        if (val == null || !val.matches("^[\\w.%+\\-]+@[\\w.\\-]+\\.[a-zA-Z]{2,}$")) {
            errLbl.setText("Enter a valid email."); errLbl.setVisible(true); return false;
        }
        errLbl.setVisible(false); return true;
    }

    // ════════════════════════════════════════════════════════════════════
    // PRINT INVOICE (existing feature, refactored to own method)
    // ════════════════════════════════════════════════════════════════════
    private void printInvoice(Stage stage, Customer c, String rNo, double extra, double finalBill, String payMethod) {
        VBox printNode = new VBox(15);
        printNode.setPadding(new Insets(40));
        printNode.setStyle("-fx-background-color: white;");
        Label header = new Label("GRAND MERIDIAN HOTEL");
        header.setFont(Font.font("Segoe UI", FontWeight.BOLD, 28));
        header.setTextFill(Color.DARKBLUE);
        Label subHdr = new Label("Official Invoice / Receipt");
        subHdr.setFont(Font.font("Segoe UI", 14));
        subHdr.setTextFill(Color.web("#555555"));
        String details = String.format(
                "Guest:    %s\nContact:  %s\nEmail:    %s\n\nRoom:     %s\nCheck-In: %s\nCheck-Out:%s\n"
                + "Payment:  %s\n\nBase Bill:  \u20B9%.2f\nLate Fee:   \u20B9%.2f\n\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\nTOTAL:      \u20B9%.2f\n\n"
                + "Agent: %s\nThank you for staying at Grand Meridian Hotel!",
                c.getName(), c.getContact(), c.getEmail(), rNo,
                c.getCheckIn().format(DISP_FMT), LocalDate.now().format(DISP_FMT),
                payMethod, c.getTotalBill(), extra, finalBill,
                controller.getCurrentlyLoggedInUser());
        Label detLbl = new Label(details);
        detLbl.setFont(Font.font("Monospaced", 15));
        printNode.getChildren().addAll(header, subHdr, new javafx.scene.control.Separator(), detLbl);
        PrinterJob job = PrinterJob.createPrinterJob();
        if (job != null) {
            if (job.showPrintDialog(stage)) {
                if (job.printPage(printNode)) { job.endJob(); UIUtils.showAlert(Alert.AlertType.INFORMATION, "Printed", "Invoice sent to printer."); }
                else { UIUtils.showAlert(Alert.AlertType.ERROR, "Error", "Failed to print."); }
            }
        } else { UIUtils.showAlert(Alert.AlertType.ERROR, "Error", "No printer detected."); }
    }

    // ════════════════════════════════════════════════════════════════════
    // UI UTILITIES
    // ════════════════════════════════════════════════════════════════════

    /** Creates a simple TableColumn bound by PropertyValueFactory. */
    private <T> TableColumn<CustomerFX, T> col(String title, String prop) {
        TableColumn<CustomerFX, T> c = new TableColumn<>(title);
        c.setCellValueFactory(new PropertyValueFactory<>(prop));
        return c;
    }

    /** Label with configurable style via CSS string. */
    private Label styledLabel(String text, String hexColor, int size, boolean bold) {
        Label l = new Label(text);
        l.setStyle("-fx-text-fill: " + hexColor + "; -fx-font-size: " + size + "px;"
                + (bold ? " -fx-font-weight: bold;" : ""));
        return l;
    }

    /** Small red validation error label placed below a field. */
    private Label inlineErr() {
        Label l = new Label();
        l.setStyle("-fx-text-fill: #e74c3c; -fx-font-size: 11px;");
        l.setVisible(false);
        return l;
    }

    /**
     * Wraps a field + optional error label in a VBox column
     * so the grid naturally stacks the label + error under each input.
     */
    private VBox fieldCol(String labelText, Control field, Label errLbl) {
        Label lbl = new Label(labelText);
        lbl.setStyle("-fx-font-family: 'Segoe UI'; -fx-font-size: 12px; -fx-text-fill: #555555;");
        field.setMaxWidth(Double.MAX_VALUE);
        VBox col = new VBox(3, lbl, field);
        if (errLbl != null) col.getChildren().add(errLbl);
        HBox.setHgrow(col, Priority.ALWAYS);
        return col;
    }

    // ════════════════════════════════════════════════════════════════════
    // PAGE 4 — ROOM ACTIVITIES  (OOP + Multithreading)
    // ════════════════════════════════════════════════════════════════════
    private VBox buildActivitiesPage(Stage primaryStage) {
        ActivityService svc = ActivityService.getInstance();

        VBox page = new VBox(20);

        // ── Header card ───────────────────────────────────────────────
        VBox headerCard = UIUtils.createCardContainer("Room Activities");

        Label subLbl = new Label(
                "Tasks run on background threads using ReentrantLock for safe concurrent access. " +
                "Cleaning is auto-scheduled on every new booking.");
        subLbl.setFont(Font.font("Segoe UI", 12));
        subLbl.setTextFill(Color.web("#6c757d"));
        subLbl.setWrapText(true);
        headerCard.getChildren().add(subLbl);

        // ── Stats row ─────────────────────────────────────────────────
        Label statPending    = new Label("Pending: 0");
        Label statInProgress = new Label("In Progress: 0");
        Label statDone       = new Label("Completed: 0");
        for (Label s : new Label[]{statPending, statInProgress, statDone}) {
            s.setFont(Font.font("Segoe UI", FontWeight.BOLD, 13));
        }
        statPending.setTextFill(Color.web("#fd7e14"));
        statInProgress.setTextFill(Color.web("#007bff"));
        statDone.setTextFill(Color.web("#28a745"));
        HBox statsRow = new HBox(24, statPending, statInProgress, statDone);
        statsRow.setAlignment(Pos.CENTER_LEFT);
        statsRow.setPadding(new Insets(0, 0, 4, 0));
        headerCard.getChildren().add(statsRow);

        // Helper to refresh the stats labels
        Runnable refreshStats = () -> {
            ObservableList<RoomActivity> all = svc.getActivities();
            long p  = all.stream().filter(a -> a.getStatus() == Status.PENDING).count();
            long ip = all.stream().filter(a -> a.getStatus() == Status.IN_PROGRESS).count();
            long d  = all.stream().filter(a -> a.getStatus() == Status.COMPLETED).count();
            statPending.setText("Pending: " + p);
            statInProgress.setText("In Progress: " + ip);
            statDone.setText("Completed: " + d);
        };

        // ── Controls row ──────────────────────────────────────────────
        HBox controls = new HBox(12);
        controls.setAlignment(Pos.CENTER_LEFT);

        TextField searchField = new TextField();
        searchField.setPromptText("Search room number…");
        searchField.setPrefWidth(200);

        ComboBox<String> typeFilter = new ComboBox<>();
        typeFilter.getItems().addAll("All Types", "Cleaning", "Preparation", "Maintenance", "Inspection");
        typeFilter.setValue("All Types");
        typeFilter.setPrefWidth(160);

        ComboBox<String> statusFilter = new ComboBox<>();
        statusFilter.getItems().addAll("All Statuses", "Pending", "In Progress", "Completed", "Cancelled");
        statusFilter.setValue("All Statuses");
        statusFilter.setPrefWidth(160);

        Button addBtn = new Button("➕  Add Activity");
        UIUtils.styleButton(addBtn, "#007bff", "#0056b3");

        Button clearDoneBtn = new Button("🗑  Clear Completed");
        UIUtils.styleButton(clearDoneBtn, "#6c757d", "#5a6268");

        controls.getChildren().addAll(searchField, typeFilter, statusFilter, addBtn, clearDoneBtn);

        // ── Activity table ────────────────────────────────────────────
        FilteredList<RoomActivity> filtered = new FilteredList<>(svc.getActivities(), a -> true);

        Runnable applyFilter = () -> {
            String kw     = searchField.getText().trim().toLowerCase();
            String type   = typeFilter.getValue();
            String status = statusFilter.getValue();
            filtered.setPredicate(a -> {
                boolean mKw   = kw.isEmpty() || a.getRoomNumber().toLowerCase().contains(kw);
                boolean mType = "All Types".equals(type)
                        || a.getActivityType().toString().contains(type);
                boolean mStat = "All Statuses".equals(status)
                        || a.getStatusLabel().contains(status);
                return mKw && mType && mStat;
            });
            refreshStats.run();
        };
        searchField.textProperty().addListener((o, v, n) -> applyFilter.run());
        typeFilter.setOnAction(e  -> applyFilter.run());
        statusFilter.setOnAction(e -> applyFilter.run());

        // Refresh stats whenever the activity list changes
        svc.getActivities().addListener(
                (javafx.collections.ListChangeListener<RoomActivity>) c -> {
                    applyFilter.run();
                });

        TableView<RoomActivity> table = new TableView<>(filtered);
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        table.setPrefHeight(380);
        table.setPlaceholder(new Label("No activities yet. Activities are auto-created on booking."));

        // Columns
        TableColumn<RoomActivity, String> colRoom = new TableColumn<>("Room");
        colRoom.setCellValueFactory(d ->
                new SimpleStringProperty(d.getValue().getRoomNumber()));
        colRoom.setPrefWidth(90);

        TableColumn<RoomActivity, String> colType = new TableColumn<>("Activity Type");
        colType.setCellValueFactory(d ->
                new SimpleStringProperty(d.getValue().getActivityType().toString()));

        TableColumn<RoomActivity, String> colStatus = new TableColumn<>("Status");
        colStatus.setCellValueFactory(d ->
                new SimpleStringProperty(d.getValue().getStatusLabel()));
        colStatus.setPrefWidth(140);
        colStatus.setCellFactory(col -> new TableCell<>() {
            @Override protected void updateItem(String s, boolean empty) {
                super.updateItem(s, empty);
                if (empty || s == null) { setText(null); setStyle(""); return; }
                setText(s);
                RoomActivity a = getTableView().getItems().get(getIndex());
                setStyle("-fx-font-weight: bold; -fx-text-fill: " + a.getStatusColor() + ";");
            }
        });

        TableColumn<RoomActivity, String> colAgent = new TableColumn<>("Agent");
        colAgent.setCellValueFactory(d ->
                new SimpleStringProperty(d.getValue().getAssignedAgent()));
        colAgent.setPrefWidth(120);

        TableColumn<RoomActivity, String> colTime = new TableColumn<>("Scheduled At");
        colTime.setCellValueFactory(d ->
                new SimpleStringProperty(d.getValue().getFormattedTime()));
        colTime.setPrefWidth(160);

        // Action column with Start + Cancel buttons
        TableColumn<RoomActivity, Void> colAction = new TableColumn<>("Actions");
        colAction.setPrefWidth(200);
        colAction.setCellFactory(col -> new TableCell<>() {

            private final Button startBtn  = new Button("▶ Start");
            private final Button cancelBtn = new Button("✖ Cancel");
            private final ProgressIndicator spinner = new ProgressIndicator();
            private final HBox box;

            {
                spinner.setPrefSize(20, 20);
                spinner.setVisible(false);

                startBtn.setStyle("-fx-background-color: #28a745; -fx-text-fill: white; " +
                        "-fx-font-size: 11px; -fx-padding: 4 8; -fx-background-radius: 4; -fx-cursor: hand;");
                cancelBtn.setStyle("-fx-background-color: #dc3545; -fx-text-fill: white; " +
                        "-fx-font-size: 11px; -fx-padding: 4 8; -fx-background-radius: 4; -fx-cursor: hand;");

                box = new HBox(6, startBtn, cancelBtn, spinner);
                box.setAlignment(Pos.CENTER_LEFT);

                startBtn.setOnAction(e -> {
                    RoomActivity a = getTableView().getItems().get(getIndex());
                    if (a.getStatus() != Status.PENDING) return;

                    // Show spinner while running
                    startBtn.setDisable(true);
                    spinner.setVisible(true);

                    svc.startActivity(a,
                            controller.getCurrentlyLoggedInUser(),
                            () -> {
                                // Called on FX thread after completion
                                spinner.setVisible(false);
                                startBtn.setDisable(false);
                                refreshStats.run();
                                UIUtils.showAlert(Alert.AlertType.INFORMATION,
                                        "Activity Complete",
                                        a.getActivityType() + " for Room "
                                        + a.getRoomNumber() + " is done!");
                            });
                });

                cancelBtn.setOnAction(e -> {
                    RoomActivity a = getTableView().getItems().get(getIndex());
                    if (a.getStatus() == Status.PENDING) {
                        ActivityService.getInstance().cancelActivity(
                                a, controller.getCurrentlyLoggedInUser());
                        refreshStats.run();
                    }
                });
            }

            @Override protected void updateItem(Void v, boolean empty) {
                super.updateItem(v, empty);
                if (empty) { setGraphic(null); return; }
                RoomActivity a = getTableView().getItems().get(getIndex());
                startBtn.setDisable(a.getStatus() != Status.PENDING);
                cancelBtn.setDisable(a.getStatus() != Status.PENDING);
                setGraphic(box);
            }
        });

        table.getColumns().addAll(colRoom, colType, colStatus, colAgent, colTime, colAction);

        // Row color bands by status
        table.setRowFactory(tv -> new TableRow<>() {
            @Override protected void updateItem(RoomActivity a, boolean empty) {
                super.updateItem(a, empty);
                if (a == null || empty) { setStyle(""); return; }
                setStyle(switch (a.getStatus()) {
                    case IN_PROGRESS -> "-fx-background-color: #e8f4fd;";
                    case COMPLETED   -> "-fx-background-color: #eafaf1;";
                    case CANCELLED   -> "-fx-background-color: #f8f9fa;";
                    default          -> "-fx-background-color: #fff8e7;";
                });
            }
        });

        // ── Result count ──────────────────────────────────────────────
        Label countLbl = new Label();
        countLbl.setStyle("-fx-text-fill: #6c757d; -fx-font-size: 11px;");
        filtered.addListener((javafx.collections.ListChangeListener<RoomActivity>) c ->
                countLbl.setText("Showing " + filtered.size() + " of "
                        + svc.getActivities().size() + " activities"));
        countLbl.setText("Showing " + filtered.size() + " of "
                + svc.getActivities().size() + " activities");

        // ── Clear completed ───────────────────────────────────────────
        clearDoneBtn.setOnAction(e -> {
            svc.getActivities().removeIf(
                    a -> a.getStatus() == Status.COMPLETED || a.getStatus() == Status.CANCELLED);
            refreshStats.run();
        });

        // ── Add Activity dialog ───────────────────────────────────────
        addBtn.setOnAction(e -> openAddActivityDialog(primaryStage, svc, refreshStats));

        headerCard.getChildren().addAll(controls, table, countLbl);
        page.getChildren().add(headerCard);
        refreshStats.run();
        return page;
    }

    // ── Add Activity dialog ────────────────────────────────────────────
    private void openAddActivityDialog(Stage owner, ActivityService svc, Runnable refreshStats) {
        Stage dlg = new Stage();
        dlg.initOwner(owner);
        dlg.initModality(Modality.APPLICATION_MODAL);
        dlg.setTitle("Schedule Room Activity");

        VBox root = new VBox(16);
        root.setPadding(new Insets(24));
        root.setStyle("-fx-background-color: #f8f9fa;");

        Label hdr = new Label("Schedule a Room Activity");
        hdr.setFont(Font.font("Segoe UI", FontWeight.BOLD, 17));
        hdr.setTextFill(Color.web("#243B55"));

        // Room selector
        ComboBox<String> roomBox = new ComboBox<>();
        controller.getRoomService().getRoomMap().keySet()
                .stream().sorted().forEach(roomBox.getItems()::add);
        roomBox.setPromptText("Select Room");
        roomBox.setPrefWidth(260);

        // Activity type selector
        ComboBox<ActivityType> typeBox = new ComboBox<>();
        typeBox.getItems().addAll(ActivityType.values());
        typeBox.setPromptText("Select Activity Type");
        typeBox.setPrefWidth(260);

        // Duration hint
        Label durationHint = new Label();
        durationHint.setStyle("-fx-text-fill: #6c757d; -fx-font-size: 11px;");
        typeBox.setOnAction(ev -> {
            if (typeBox.getValue() != null) {
                int secs = switch (typeBox.getValue()) {
                    case CLEANING    -> 4;
                    case PREPARATION -> 3;
                    case MAINTENANCE -> 5;
                    case INSPECTION  -> 2;
                };
                durationHint.setText("Estimated duration: ~" + secs + " seconds");
            }
        });

        Label errLbl = new Label();
        errLbl.setStyle("-fx-text-fill: #c0392b; -fx-font-size: 12px;");
        errLbl.setVisible(false); errLbl.setManaged(false);

        Button schedBtn   = new Button("✔ Schedule");  UIUtils.styleButton(schedBtn,   "#28a745", "#218838");
        Button cancelBtn2 = new Button("Cancel");       UIUtils.styleButton(cancelBtn2, "#6c757d", "#5a6268");
        HBox btnRow = new HBox(10, schedBtn, cancelBtn2); btnRow.setAlignment(Pos.CENTER_RIGHT);

        schedBtn.setOnAction(ev -> {
            if (roomBox.getValue() == null || typeBox.getValue() == null) {
                errLbl.setText("⚠ Please select a room and activity type.");
                errLbl.setVisible(true); errLbl.setManaged(true);
                return;
            }
            svc.scheduleActivity(roomBox.getValue(), typeBox.getValue(),
                    controller.getCurrentlyLoggedInUser());
            refreshStats.run();
            dlg.close();
            UIUtils.showAlert(Alert.AlertType.INFORMATION, "Activity Scheduled",
                    typeBox.getValue() + " scheduled for Room " + roomBox.getValue() + ".");
        });
        cancelBtn2.setOnAction(ev -> dlg.close());

        GridPane form = new GridPane(); form.setVgap(12); form.setHgap(15);
        form.addRow(0, new Label("Room:"),          roomBox);
        form.addRow(1, new Label("Activity Type:"), typeBox);
        form.addRow(2, new Label(""),               durationHint);

        root.getChildren().addAll(hdr, new Separator(), form, errLbl, btnRow);
        dlg.setScene(new Scene(root, 420, 320));
        dlg.showAndWait();
    }
}

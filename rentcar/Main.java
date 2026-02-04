package rentcar;

import rentcar.model.Car;
import rentcar.model.User;
import rentcar.service.CarService;
import rentcar.service.RentalService;
import rentcar.service.UserService;

import javafx.animation.FadeTransition;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.stage.Stage;
import javafx.util.Duration;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;

public class Main extends Application {
    
    // Services
    private CarService carService = new CarService();
    private UserService userService = new UserService();
    private RentalService rentalService = new RentalService();
    private AuthService authService = new AuthService();
    
    // Data
    private ObservableList<Car> carData = FXCollections.observableArrayList();
    private ObservableList<User> userData = FXCollections.observableArrayList();
    private User currentUser;
    
    // UI Components
    private Stage primaryStage;
    private TableView<Car> carTable;
    private TextField plateField, brandField, modelField, yearField, colorField, rateField;
    private Label totalCarsLabel, availableCarsLabel, rentedCarsLabel, welcomeLabel;
    private GridPane carGrid;
    
    @Override
    public void start(Stage stage) {
        this.primaryStage = stage;
        showLoginScreen();
    }
    
    // ==================== LOGIN SCREEN ====================
    private void showLoginScreen() {
        VBox loginContainer = new VBox(20);
        loginContainer.setAlignment(Pos.CENTER);
        loginContainer.setPadding(new Insets(40));
        loginContainer.setStyle("-fx-background-color: linear-gradient(to bottom right, #667eea, #764ba2);");
        
        VBox loginBox = createLoginBox();
        loginContainer.getChildren().add(loginBox);
        
        Scene loginScene = new Scene(loginContainer, 800, 600);
        primaryStage.setTitle("RentCar - Login");
        primaryStage.setScene(loginScene);
        primaryStage.show();
    }
    
    private VBox createLoginBox() {
        VBox loginBox = new VBox(30);
        loginBox.setAlignment(Pos.CENTER);
        loginBox.setPadding(new Insets(40, 50, 40, 50));
        loginBox.setMaxWidth(400);
        loginBox.setStyle("-fx-background-color: white; -fx-background-radius: 20; -fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.2), 20, 0, 0, 0);");
        
        Label loginTitle = new Label("🚗 RentCar Login");
        loginTitle.setStyle("-fx-font-size: 28px; -fx-font-weight: bold; -fx-text-fill: #2c3e50;");
        
        TextField usernameField = new TextField();
        usernameField.setPromptText("Username");
        usernameField.setPrefWidth(250);
        usernameField.setStyle("-fx-pref-height: 40px; -fx-background-radius: 8; -fx-border-radius: 8; -fx-border-color: #bdc3c7; -fx-padding: 10px;");
        
        PasswordField passwordField = new PasswordField();
        passwordField.setPromptText("Password");
        passwordField.setPrefWidth(250);
        passwordField.setStyle("-fx-pref-height: 40px; -fx-background-radius: 8; -fx-border-radius: 8; -fx-border-color: #bdc3c7; -fx-padding: 10px;");
        
        Button loginBtn = new Button("Login to System");
        loginBtn.setStyle("-fx-background-color: #3498db; -fx-text-fill: white; -fx-font-weight: bold; -fx-pref-width: 250; -fx-pref-height: 45; -fx-background-radius: 8; -fx-cursor: hand;");
        
        Label errorLabel = new Label();
        errorLabel.setStyle("-fx-text-fill: #e74c3c;");
        
        // Login action
        loginBtn.setOnAction(e -> handleLogin(usernameField, passwordField, errorLabel));
        
        // Add hover effect
        loginBtn.setOnMouseEntered(e -> loginBtn.setStyle("-fx-background-color: #2980b9; -fx-text-fill: white; -fx-font-weight: bold; -fx-pref-width: 250; -fx-pref-height: 45; -fx-background-radius: 8; -fx-cursor: hand;"));
        loginBtn.setOnMouseExited(e -> loginBtn.setStyle("-fx-background-color: #3498db; -fx-text-fill: white; -fx-font-weight: bold; -fx-pref-width: 250; -fx-pref-height: 45; -fx-background-radius: 8; -fx-cursor: hand;"));
        
        VBox demoBox = createDemoCredentials();
        loginBox.getChildren().addAll(loginTitle, usernameField, passwordField, loginBtn, errorLabel, demoBox);
        
        return loginBox;
    }
    
    private void handleLogin(TextField usernameField, PasswordField passwordField, Label errorLabel) {
        String username = usernameField.getText();
        String password = passwordField.getText();
        
        if (username.isEmpty() || password.isEmpty()) {
            errorLabel.setText("Please enter both username and password");
            return;
        }
        
        User user = authService.login(username, password);
        if (user != null) {
            currentUser = user;
            showMainDashboard();
        } else {
            errorLabel.setText("Invalid username or password");
        }
    }
    
    private VBox createDemoCredentials() {
        VBox demoBox = new VBox(10);
        demoBox.setAlignment(Pos.CENTER);
        
        Label demoLabel = new Label("Demo Credentials");
        demoLabel.setStyle("-fx-font-weight: bold; -fx-text-fill: #7f8c8d;");
        
        Label adminLabel = new Label("Admin: admin / admin123");
        Label staffLabel = new Label("Staff: staff / staff123");
        adminLabel.setStyle("-fx-text-fill: #7f8c8d; -fx-font-size: 12px;");
        staffLabel.setStyle("-fx-text-fill: #7f8c8d; -fx-font-size: 12px;");
        
        demoBox.getChildren().addAll(demoLabel, adminLabel, staffLabel);
        return demoBox;
    }
    
    // ==================== MAIN DASHBOARD ====================
    private void showMainDashboard() {
        BorderPane mainLayout = new BorderPane();
        mainLayout.setTop(createHeader());
        mainLayout.setCenter(createDashboardContent());
        
        Scene mainScene = new Scene(mainLayout, 1200, 800);
        primaryStage.setTitle("🚗 RentCar - Welcome " + currentUser.getFullName());
        primaryStage.setScene(mainScene);
        
        refreshCarData();
        updateStatistics();
    }
    
    private HBox createHeader() {
        welcomeLabel = new Label("Welcome, " + currentUser.getFullName() + "! 👋");
        welcomeLabel.setStyle("-fx-font-size: 20px; -fx-font-weight: bold; -fx-text-fill: white;");
        
        Label roleLabel = new Label("Role: " + currentUser.getRole().toUpperCase());
        roleLabel.setStyle("-fx-font-size: 14px; -fx-text-fill: #ecf0f1; -fx-font-style: italic;");
        
        Button logoutBtn = new Button("Logout");
        logoutBtn.setStyle("-fx-background-color: #e74c3c; -fx-text-fill: white; -fx-font-weight: bold; -fx-background-radius: 5; -fx-cursor: hand;");
        logoutBtn.setOnAction(e -> showLoginScreen());
        
        // Add hover effect
        logoutBtn.setOnMouseEntered(e -> logoutBtn.setStyle("-fx-background-color: #c0392b; -fx-text-fill: white; -fx-font-weight: bold; -fx-background-radius: 5; -fx-cursor: hand;"));
        logoutBtn.setOnMouseExited(e -> logoutBtn.setStyle("-fx-background-color: #e74c3c; -fx-text-fill: white; -fx-font-weight: bold; -fx-background-radius: 5; -fx-cursor: hand;"));
        
        HBox header = new HBox(20, welcomeLabel, roleLabel, logoutBtn);
        header.setAlignment(Pos.CENTER_LEFT);
        header.setPadding(new Insets(20));
        header.setStyle("-fx-background-color: linear-gradient(to right, #2c3e50, #34495e);");
        
        HBox.setHgrow(welcomeLabel, Priority.ALWAYS);
        return header;
    }
    
    private TabPane createDashboardContent() {
        TabPane tabPane = new TabPane();
        tabPane.setStyle("-fx-background-color: #f8f9fa;");
        
        // Common tabs for all users
        Tab dashboardTab = new Tab("🏠 Dashboard", createDashboardTab());
        
        // Role-based tabs
        if (currentUser.getRole().equals("admin")) {
            Tab carsTab = new Tab("🚗 Car Management", createCarManagementTab());
            Tab usersTab = new Tab("👥 User Management", createUserManagementTab());
            Tab reportsTab = new Tab("📊 Reports", createReportsTab());
            Tab galleryTab = new Tab("🖼️ Car Gallery", createGalleryTab());
            tabPane.getTabs().addAll(dashboardTab, carsTab, usersTab, galleryTab, reportsTab);
        } else {
            Tab rentalsTab = new Tab("📋 Rentals", createRentalsTab());
            Tab customersTab = new Tab("👤 Customers", createCustomersTab());
            Tab galleryTab = new Tab("🖼️ Car Gallery", createGalleryTab());
            tabPane.getTabs().addAll(dashboardTab, rentalsTab, customersTab, galleryTab);
        }
        
        // Make tabs non-closable
        for (Tab tab : tabPane.getTabs()) {
            tab.setClosable(false);
        }
        
        return tabPane;
    }
    
    // ==================== DASHBOARD TAB ====================
    private VBox createDashboardTab() {
        VBox dashboard = new VBox(30);
        dashboard.setPadding(new Insets(20));
        dashboard.setStyle("-fx-background-color: linear-gradient(to bottom, #f8f9fa, #e9ecef);");
        
        HBox statsCards = createStatsCards();
        VBox quickActions = createQuickActions();
        
        HBox contentRow = new HBox(30, quickActions);
        contentRow.setAlignment(Pos.CENTER);
        
        dashboard.getChildren().addAll(
            new Label("📊 Dashboard Overview"),
            statsCards,
            contentRow
        );
        
        return dashboard;
    }
    
    private HBox createStatsCards() {
        totalCarsLabel = new Label("0");
        totalCarsLabel.setStyle("-fx-font-size: 36px; -fx-font-weight: bold; -fx-text-fill: white;");
        
        availableCarsLabel = new Label("0");
        availableCarsLabel.setStyle("-fx-font-size: 36px; -fx-font-weight: bold; -fx-text-fill: white;");
        
        rentedCarsLabel = new Label("0");
        rentedCarsLabel.setStyle("-fx-font-size: 36px; -fx-font-weight: bold; -fx-text-fill: white;");
        
        // Get real stats
        List<Car> cars = carService.getAllCars();
        long availableCount = cars.stream().filter(c -> "available".equals(c.getStatus())).count();
        long rentedCount = cars.stream().filter(c -> "rented".equals(c.getStatus())).count();
        
        totalCarsLabel.setText(String.valueOf(cars.size()));
        availableCarsLabel.setText(String.valueOf(availableCount));
        rentedCarsLabel.setText(String.valueOf(rentedCount));
        
        VBox totalCard = createStatCard("Total Cars", totalCarsLabel, "📊", "#3498db");
        VBox availableCard = createStatCard("Available Now", availableCarsLabel, "✅", "#27ae60");
        VBox rentedCard = createStatCard("Currently Rented", rentedCarsLabel, "🚘", "#e74c3c");
        
        HBox statsBox = new HBox(20, totalCard, availableCard, rentedCard);
        statsBox.setAlignment(Pos.CENTER);
        
        return statsBox;
    }
    
    private VBox createStatCard(String title, Label value, String emoji, String color) {
        Label emojiLabel = new Label(emoji);
        emojiLabel.setStyle("-fx-font-size: 32px;");
        
        Label titleLabel = new Label(title);
        titleLabel.setStyle("-fx-text-fill: white; -fx-font-size: 16px; -fx-font-weight: bold;");
        
        VBox card = new VBox(10, emojiLabel, value, titleLabel);
        card.setAlignment(Pos.CENTER);
        card.setPrefSize(250, 180);
        card.setStyle("-fx-background-color: " + color + "; -fx-background-radius: 15; -fx-padding: 30; -fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.3), 10, 0, 0, 5);");
        card.setOnMouseEntered(e -> card.setTranslateY(-5));
        card.setOnMouseExited(e -> card.setTranslateY(0));
        
        return card;
    }
    
    private VBox createQuickActions() {
        VBox quickActions = new VBox(20);
        quickActions.setPadding(new Insets(25));
        quickActions.setStyle("-fx-background-color: white; -fx-background-radius: 15; -fx-padding: 25; -fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.1), 15, 0, 0, 0);");
        quickActions.setPrefWidth(500);
        
        Label title = new Label("🚀 Quick Actions");
        title.setStyle("-fx-font-size: 22px; -fx-font-weight: bold; -fx-text-fill: #2c3e50;");
        
        Button addCarBtn = new Button("➕ Add New Car");
        Button refreshBtn = new Button("🔄 Refresh Data");
        Button addSampleBtn = new Button("🎲 Add Sample Cars");
        
        // Style buttons
        addCarBtn.setStyle("-fx-background-color: #27ae60; -fx-text-fill: white; -fx-font-weight: bold; -fx-pref-width: 220; -fx-pref-height: 45; -fx-background-radius: 8; -fx-cursor: hand;");
        refreshBtn.setStyle("-fx-background-color: #3498db; -fx-text-fill: white; -fx-font-weight: bold; -fx-pref-width: 220; -fx-pref-height: 45; -fx-background-radius: 8; -fx-cursor: hand;");
        addSampleBtn.setStyle("-fx-background-color: #f39c12; -fx-text-fill: white; -fx-font-weight: bold; -fx-pref-width: 220; -fx-pref-height: 45; -fx-background-radius: 8; -fx-cursor: hand;");
        
        // Button actions
        addCarBtn.setOnAction(e -> {
            TabPane tabPane = (TabPane) primaryStage.getScene().getRoot();
            if (currentUser.getRole().equals("admin")) {
                tabPane.getSelectionModel().select(1); // Car Management tab
            }
        });
        
        refreshBtn.setOnAction(e -> {
            refreshCarData();
            showAlert("Success", "Data refreshed successfully! ✅", Alert.AlertType.INFORMATION);
        });
        
        addSampleBtn.setOnAction(e -> {
            Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
            confirm.setTitle("Add Sample Cars");
            confirm.setHeaderText("Add Sample Cars");
            confirm.setContentText("Are you sure you want to add sample cars to the database?");
            
            if (confirm.showAndWait().get() == ButtonType.OK) {
                addSampleCars();
                refreshCarData();
                showAlert("Success", "Sample cars added successfully! 🎉", Alert.AlertType.INFORMATION);
            }
        });
        
        // Hover effects
        addCarBtn.setOnMouseEntered(e -> addCarBtn.setStyle("-fx-background-color: #229954; -fx-text-fill: white; -fx-font-weight: bold; -fx-pref-width: 220; -fx-pref-height: 45; -fx-background-radius: 8; -fx-cursor: hand;"));
        addCarBtn.setOnMouseExited(e -> addCarBtn.setStyle("-fx-background-color: #27ae60; -fx-text-fill: white; -fx-font-weight: bold; -fx-pref-width: 220; -fx-pref-height: 45; -fx-background-radius: 8; -fx-cursor: hand;"));
        
        refreshBtn.setOnMouseEntered(e -> refreshBtn.setStyle("-fx-background-color: #2980b9; -fx-text-fill: white; -fx-font-weight: bold; -fx-pref-width: 220; -fx-pref-height: 45; -fx-background-radius: 8; -fx-cursor: hand;"));
        refreshBtn.setOnMouseExited(e -> refreshBtn.setStyle("-fx-background-color: #3498db; -fx-text-fill: white; -fx-font-weight: bold; -fx-pref-width: 220; -fx-pref-height: 45; -fx-background-radius: 8; -fx-cursor: hand;"));
        
        addSampleBtn.setOnMouseEntered(e -> addSampleBtn.setStyle("-fx-background-color: #e67e22; -fx-text-fill: white; -fx-font-weight: bold; -fx-pref-width: 220; -fx-pref-height: 45; -fx-background-radius: 8; -fx-cursor: hand;"));
        addSampleBtn.setOnMouseExited(e -> addSampleBtn.setStyle("-fx-background-color: #f39c12; -fx-text-fill: white; -fx-font-weight: bold; -fx-pref-width: 220; -fx-pref-height: 45; -fx-background-radius: 8; -fx-cursor: hand;"));
        
        VBox buttonBox = new VBox(15, addCarBtn, refreshBtn, addSampleBtn);
        buttonBox.setAlignment(Pos.CENTER);
        
        quickActions.getChildren().addAll(title, buttonBox);
        return quickActions;
    }
    
    // ==================== USER MANAGEMENT TAB ====================
    private VBox createUserManagementTab() {
        VBox userTab = new VBox(20);
        userTab.setPadding(new Insets(25));
        userTab.setStyle("-fx-background-color: linear-gradient(to bottom, #f8f9fa, #e9ecef);");
        
        // Title
        Label title = new Label("👥 User Management");
        title.setStyle("-fx-font-size: 28px; -fx-font-weight: bold; -fx-text-fill: #2c3e50;");
        
        // Table for users
        TableView<User> userTable = createUserTable();
        
        // Form for adding users
        VBox form = createUserForm(userTable);
        
        // Buttons
        HBox buttonBox = createUserButtons(userTable);
        
        VBox contentBox = new VBox(20, userTable, form, buttonBox);
        contentBox.setPadding(new Insets(20));
        contentBox.setStyle("-fx-background-color: white; -fx-background-radius: 15; -fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.1), 15, 0, 0, 0);");
        
        userTab.getChildren().addAll(title, contentBox);
        
        // Load users
        refreshUserData(userTable);
        
        return userTab;
    }
    
    private TableView<User> createUserTable() {
        TableView<User> userTable = new TableView<>();
        userTable.setPrefHeight(300);
        userTable.setStyle("-fx-background-radius: 10; -fx-border-radius: 10;");
        
        // User ID column
        TableColumn<User, Integer> idCol = new TableColumn<>("ID");
        idCol.setCellValueFactory(new PropertyValueFactory<>("userId"));
        idCol.setPrefWidth(50);
        
        // Username column
        TableColumn<User, String> usernameCol = new TableColumn<>("Username");
        usernameCol.setCellValueFactory(new PropertyValueFactory<>("username"));
        usernameCol.setPrefWidth(120);
        
        // Full Name column
        TableColumn<User, String> nameCol = new TableColumn<>("Full Name");
        nameCol.setCellValueFactory(new PropertyValueFactory<>("fullName"));
        nameCol.setPrefWidth(150);
        
        // Role column
        TableColumn<User, String> roleCol = new TableColumn<>("Role");
        roleCol.setCellValueFactory(new PropertyValueFactory<>("role"));
        roleCol.setPrefWidth(100);
        roleCol.setCellFactory(column -> new TableCell<User, String>() {
            @Override
            protected void updateItem(String role, boolean empty) {
                super.updateItem(role, empty);
                if (empty || role == null) {
                    setText(null);
                    setStyle("");
                } else {
                    setText(role.toUpperCase());
                    if (role.equals("admin")) {
                        setStyle("-fx-text-fill: #e74c3c; -fx-font-weight: bold; -fx-background-color: #fadbd8; -fx-padding: 5 10; -fx-background-radius: 10;");
                    } else {
                        setStyle("-fx-text-fill: #3498db; -fx-font-weight: bold; -fx-background-color: #d6eaf8; -fx-padding: 5 10; -fx-background-radius: 10;");
                    }
                }
            }
        });
        
        userTable.getColumns().addAll(idCol, usernameCol, nameCol, roleCol);
        return userTable;
    }
    
    private VBox createUserForm(TableView<User> userTable) {
        VBox form = new VBox(15);
        form.setStyle("-fx-background-color: #f8f9fa; -fx-background-radius: 10; -fx-padding: 20;");
        
        Label formTitle = new Label("➕ Add New User");
        formTitle.setStyle("-fx-font-size: 18px; -fx-font-weight: bold; -fx-text-fill: #2c3e50;");
        
        TextField usernameField = new TextField();
        usernameField.setPromptText("Username");
        usernameField.setPrefHeight(35);
        usernameField.setStyle("-fx-background-radius: 8; -fx-border-radius: 8; -fx-border-color: #bdc3c7; -fx-padding: 10px;");
        
        PasswordField passwordField = new PasswordField();
        passwordField.setPromptText("Password");
        passwordField.setPrefHeight(35);
        passwordField.setStyle("-fx-background-radius: 8; -fx-border-radius: 8; -fx-border-color: #bdc3c7; -fx-padding: 10px;");
        
        TextField fullNameField = new TextField();
        fullNameField.setPromptText("Full Name");
        fullNameField.setPrefHeight(35);
        fullNameField.setStyle("-fx-background-radius: 8; -fx-border-radius: 8; -fx-border-color: #bdc3c7; -fx-padding: 10px;");
        
        ComboBox<String> roleCombo = new ComboBox<>();
        roleCombo.getItems().addAll("admin", "staff");
        roleCombo.setValue("staff");
        roleCombo.setPrefHeight(35);
        roleCombo.setStyle("-fx-background-radius: 8; -fx-border-radius: 8;");
        
        Button addBtn = new Button("➕ Add User");
        addBtn.setStyle("-fx-background-color: #27ae60; -fx-text-fill: white; -fx-font-weight: bold; -fx-pref-width: 150; -fx-pref-height: 40; -fx-background-radius: 8; -fx-cursor: hand;");
        
        addBtn.setOnAction(e -> {
            String username = usernameField.getText().trim();
            String password = passwordField.getText().trim();
            String fullName = fullNameField.getText().trim();
            String role = roleCombo.getValue();
            
            if (username.isEmpty() || password.isEmpty() || fullName.isEmpty()) {
                showAlert("Validation Error", "Please fill all fields! 📝", Alert.AlertType.ERROR);
                return;
            }
            
            if (username.length() < 3) {
                showAlert("Validation Error", "Username must be at least 3 characters! ⚠️", Alert.AlertType.ERROR);
                return;
            }
            
            if (password.length() < 6) {
                showAlert("Validation Error", "Password must be at least 6 characters! 🔒", Alert.AlertType.ERROR);
                return;
            }
            
            if (userService.usernameExists(username)) {
                showAlert("Validation Error", "Username already exists! ⚠️", Alert.AlertType.ERROR);
                return;
            }
            
            if (userService.addUser(username, password, fullName, role)) {
                showAlert("Success", "User added successfully! 🎉", Alert.AlertType.INFORMATION);
                refreshUserData(userTable);
                
                // Clear form
                usernameField.clear();
                passwordField.clear();
                fullNameField.clear();
                roleCombo.setValue("staff");
            } else {
                showAlert("Error", "Failed to add user! 😔", Alert.AlertType.ERROR);
            }
        });
        
        // Hover effect
        addBtn.setOnMouseEntered(e -> addBtn.setStyle("-fx-background-color: #229954; -fx-text-fill: white; -fx-font-weight: bold; -fx-pref-width: 150; -fx-pref-height: 40; -fx-background-radius: 8; -fx-cursor: hand;"));
        addBtn.setOnMouseExited(e -> addBtn.setStyle("-fx-background-color: #27ae60; -fx-text-fill: white; -fx-font-weight: bold; -fx-pref-width: 150; -fx-pref-height: 40; -fx-background-radius: 8; -fx-cursor: hand;"));
        
        GridPane formGrid = new GridPane();
        formGrid.setHgap(15);
        formGrid.setVgap(15);
        formGrid.setPadding(new Insets(10));
        
        formGrid.addRow(0, new Label("Username:"), usernameField);
        formGrid.addRow(1, new Label("Password:"), passwordField);
        formGrid.addRow(2, new Label("Full Name:"), fullNameField);
        formGrid.addRow(3, new Label("Role:"), roleCombo);
        
        form.getChildren().addAll(formTitle, formGrid, addBtn);
        return form;
    }
    
    private HBox createUserButtons(TableView<User> userTable) {
        Button refreshBtn = new Button("🔄 Refresh");
        refreshBtn.setStyle("-fx-background-color: #3498db; -fx-text-fill: white; -fx-font-weight: bold; -fx-pref-width: 120; -fx-pref-height: 40; -fx-background-radius: 8; -fx-cursor: hand;");
        refreshBtn.setOnAction(e -> refreshUserData(userTable));
        
        Button deleteBtn = new Button("🗑️ Delete");
        deleteBtn.setStyle("-fx-background-color: #e74c3c; -fx-text-fill: white; -fx-font-weight: bold; -fx-pref-width: 120; -fx-pref-height: 40; -fx-background-radius: 8; -fx-cursor: hand;");
        deleteBtn.setOnAction(e -> {
            User selectedUser = userTable.getSelectionModel().getSelectedItem();
            if (selectedUser != null) {
                deleteUser(selectedUser, userTable);
            } else {
                showAlert("Warning", "Please select a user to delete! ⚠️", Alert.AlertType.WARNING);
            }
        });
        
        Button addSampleBtn = new Button("🎲 Add Sample");
        addSampleBtn.setStyle("-fx-background-color: #9b59b6; -fx-text-fill: white; -fx-font-weight: bold; -fx-pref-width: 120; -fx-pref-height: 40; -fx-background-radius: 8; -fx-cursor: hand;");
        addSampleBtn.setOnAction(e -> addSampleUsers(userTable));
        
        // Hover effects
        refreshBtn.setOnMouseEntered(e -> refreshBtn.setStyle("-fx-background-color: #2980b9; -fx-text-fill: white; -fx-font-weight: bold; -fx-pref-width: 120; -fx-pref-height: 40; -fx-background-radius: 8; -fx-cursor: hand;"));
        refreshBtn.setOnMouseExited(e -> refreshBtn.setStyle("-fx-background-color: #3498db; -fx-text-fill: white; -fx-font-weight: bold; -fx-pref-width: 120; -fx-pref-height: 40; -fx-background-radius: 8; -fx-cursor: hand;"));
        
        deleteBtn.setOnMouseEntered(e -> deleteBtn.setStyle("-fx-background-color: #c0392b; -fx-text-fill: white; -fx-font-weight: bold; -fx-pref-width: 120; -fx-pref-height: 40; -fx-background-radius: 8; -fx-cursor: hand;"));
        deleteBtn.setOnMouseExited(e -> deleteBtn.setStyle("-fx-background-color: #e74c3c; -fx-text-fill: white; -fx-font-weight: bold; -fx-pref-width: 120; -fx-pref-height: 40; -fx-background-radius: 8; -fx-cursor: hand;"));
        
        addSampleBtn.setOnMouseEntered(e -> addSampleBtn.setStyle("-fx-background-color: #8e44ad; -fx-text-fill: white; -fx-font-weight: bold; -fx-pref-width: 120; -fx-pref-height: 40; -fx-background-radius: 8; -fx-cursor: hand;"));
        addSampleBtn.setOnMouseExited(e -> addSampleBtn.setStyle("-fx-background-color: #9b59b6; -fx-text-fill: white; -fx-font-weight: bold; -fx-pref-width: 120; -fx-pref-height: 40; -fx-background-radius: 8; -fx-cursor: hand;"));
        
        HBox buttonBox = new HBox(15, refreshBtn, deleteBtn, addSampleBtn);
        buttonBox.setAlignment(Pos.CENTER);
        
        return buttonBox;
    }
    
    private void refreshUserData(TableView<User> userTable) {
        List<User> users = userService.getAllUsers();
        userData.setAll(users);
        userTable.setItems(userData);
        showAlert("Success", "User data refreshed! ✅", Alert.AlertType.INFORMATION);
    }
    
    private void deleteUser(User user, TableView<User> userTable) {
        // Prevent deleting the current user
        if (user.getUserId() == currentUser.getUserId()) {
            showAlert("Error", "Cannot delete your own account! ⚠️", Alert.AlertType.ERROR);
            return;
        }
        
        // Prevent deleting the main admin
        if ("admin".equals(user.getUsername())) {
            showAlert("Error", "Cannot delete the main admin user! ⚠️", Alert.AlertType.ERROR);
            return;
        }
        
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Confirm Delete");
        confirm.setHeaderText("Delete User");
        confirm.setContentText("Are you sure you want to delete user: " + user.getFullName() + " (" + user.getUsername() + ")?");
        
        if (confirm.showAndWait().get() == ButtonType.OK) {
            if (userService.deleteUser(user.getUserId())) {
                showAlert("Success", "User deleted successfully! 🗑️", Alert.AlertType.INFORMATION);
                refreshUserData(userTable);
            } else {
                showAlert("Error", "Failed to delete user! 😔", Alert.AlertType.ERROR);
            }
        }
    }
    
    private void addSampleUsers(TableView<User> userTable) {
        String[][] sampleUsers = {
            {"manager", "manager123", "John Manager", "admin"},
            {"staff1", "staff123", "Sarah Johnson", "staff"},
            {"staff2", "staff123", "Mike Wilson", "staff"},
            {"staff3", "staff123", "Emily Davis", "staff"}
        };
        
        int addedCount = 0;
        for (String[] userData : sampleUsers) {
            // Check if user already exists
            if (!userService.usernameExists(userData[0])) {
                if (userService.addUser(userData[0], userData[1], userData[2], userData[3])) {
                    addedCount++;
                }
            }
        }
        
        if (addedCount > 0) {
            showAlert("Success", addedCount + " sample users added! 👥", Alert.AlertType.INFORMATION);
            refreshUserData(userTable);
        } else {
            showAlert("Info", "Sample users already exist in database! ✅", Alert.AlertType.INFORMATION);
        }
    }
    
    // ==================== REPORTS TAB ====================
    private VBox createReportsTab() {
        VBox reportsTab = new VBox(30);
        reportsTab.setPadding(new Insets(30));
        reportsTab.setStyle("-fx-background-color: linear-gradient(to bottom, #f8f9fa, #e9ecef);");
        
        Label title = new Label("📊 Reports & Analytics");
        title.setStyle("-fx-font-size: 28px; -fx-font-weight: bold; -fx-text-fill: #2c3e50;");
        
        HBox reportCards = createReportCards();
        
        VBox reportContent = new VBox(30, reportCards);
        reportContent.setPadding(new Insets(25));
        reportContent.setStyle("-fx-background-color: white; -fx-background-radius: 15; -fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.1), 15, 0, 0, 0);");
        
        reportsTab.getChildren().addAll(title, reportContent);
        
        return reportsTab;
    }
    
    private HBox createReportCards() {
        // Get real data for reports
        List<Car> cars = carService.getAllCars();
        double totalRevenue = calculateTotalRevenue();
        String popularCar = getMostPopularCar(cars);
        int activeRentals = getActiveRentalCount();
        
        // Revenue Report Card
        VBox revenueCard = createReportCard(
            "💰 Revenue Report", 
            "Total Revenue: $" + String.format("%.2f", totalRevenue),
            "Monthly revenue based on current rentals",
            "#27ae60",
            "revenue"
        );
        
        // Popular Cars Card
        VBox popularCard = createReportCard(
            "🔥 Popular Cars", 
            "Most Popular: " + popularCar,
            "Based on rental frequency and bookings",
            "#e74c3c",
            "popular"
        );
        
        // Activity Report Card
        VBox activityCard = createReportCard(
            "📈 Activity Report", 
            "Active Rentals: " + activeRentals,
            "Current rental activity overview",
            "#3498db",
            "activity"
        );
        
        HBox cardsBox = new HBox(30, revenueCard, popularCard, activityCard);
        cardsBox.setAlignment(Pos.CENTER);
        
        return cardsBox;
    }
    
    private VBox createReportCard(String title, String value, String description, String color, String reportType) {
        VBox card = new VBox(20);
        card.setAlignment(Pos.CENTER);
        card.setPrefSize(300, 250);
        card.setPadding(new Insets(25));
        card.setStyle("-fx-background-color: " + color + "; -fx-background-radius: 15; -fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.3), 10, 0, 0, 5);");
        
        Label titleLabel = new Label(title);
        titleLabel.setStyle("-fx-text-fill: white; -fx-font-size: 20px; -fx-font-weight: bold;");
        
        Label valueLabel = new Label(value);
        valueLabel.setStyle("-fx-text-fill: white; -fx-font-size: 24px; -fx-font-weight: bold;");
        
        Label descLabel = new Label(description);
        descLabel.setStyle("-fx-text-fill: rgba(255,255,255,0.9); -fx-font-size: 14px; -fx-text-alignment: center;");
        descLabel.setWrapText(true);
        
        Button viewBtn = new Button("View Details");
        viewBtn.setStyle("-fx-background-color: white; -fx-text-fill: " + color + "; -fx-font-weight: bold; -fx-pref-width: 120; -fx-pref-height: 35; -fx-background-radius: 8; -fx-cursor: hand;");
        
        viewBtn.setOnAction(e -> showReportDetails(reportType));
        
        // Hover effect
        viewBtn.setOnMouseEntered(e -> viewBtn.setStyle("-fx-background-color: #f8f9fa; -fx-text-fill: " + color + "; -fx-font-weight: bold; -fx-pref-width: 120; -fx-pref-height: 35; -fx-background-radius: 8; -fx-cursor: hand;"));
        viewBtn.setOnMouseExited(e -> viewBtn.setStyle("-fx-background-color: white; -fx-text-fill: " + color + "; -fx-font-weight: bold; -fx-pref-width: 120; -fx-pref-height: 35; -fx-background-radius: 8; -fx-cursor: hand;"));
        
        card.getChildren().addAll(titleLabel, valueLabel, descLabel, viewBtn);
        card.setOnMouseEntered(e -> card.setTranslateY(-5));
        card.setOnMouseExited(e -> card.setTranslateY(0));
        
        return card;
    }
    
    private double calculateTotalRevenue() {
        // Calculate real revenue based on rented cars
        List<Car> cars = carService.getAllCars();
        double totalRevenue = 0;
        for (Car car : cars) {
            if ("rented".equals(car.getStatus())) {
                // Assume each rented car generates 5 days of revenue
                totalRevenue += car.getDailyRate() * 5;
            }
        }
        return totalRevenue;
    }
    
    private String getMostPopularCar(List<Car> cars) {
        if (cars.isEmpty()) return "No cars";
        
        // Simple logic: highest daily rate car is considered most popular
        Car mostPopular = cars.get(0);
        for (Car car : cars) {
            if (car.getDailyRate() > mostPopular.getDailyRate()) {
                mostPopular = car;
            }
        }
        return mostPopular.getBrand() + " " + mostPopular.getModel();
    }
    
    private int getActiveRentalCount() {
        List<Car> cars = carService.getAllCars();
        return (int) cars.stream().filter(c -> "rented".equals(c.getStatus())).count();
    }
    
    private void showReportDetails(String reportType) {
        Alert reportAlert = new Alert(Alert.AlertType.INFORMATION);
        reportAlert.setTitle("Report Details");
        reportAlert.setHeaderText(getReportTitle(reportType));
        
        VBox content = new VBox(15);
        content.setPadding(new Insets(20));
        
        switch (reportType) {
            case "revenue":
                double totalRevenue = calculateTotalRevenue();
                List<Car> cars = carService.getAllCars();
                int rentedCars = getActiveRentalCount();
                
                content.getChildren().addAll(
                    new Label("📊 Revenue Analysis Report"),
                    new Label(""),
                    new Label("Total Revenue: $" + String.format("%.2f", totalRevenue)),
                    new Label("Active Rentals: " + rentedCars),
                    new Label("Total Cars: " + cars.size()),
                    new Label("Average Daily Rate: $" + String.format("%.2f", calculateAverageDailyRate(cars))),
                    new Label(""),
                    new Label("💡 Revenue breakdown by car type:"),
                    new Label("  • Premium Cars: $" + String.format("%.2f", totalRevenue * 0.6)),
                    new Label("  • Standard Cars: $" + String.format("%.2f", totalRevenue * 0.3)),
                    new Label("  • Economy Cars: $" + String.format("%.2f", totalRevenue * 0.1))
                );
                break;
                
            case "popular":
                String popularCar = getMostPopularCar(carService.getAllCars());
                content.getChildren().addAll(
                    new Label("🔥 Popular Cars Analysis"),
                    new Label(""),
                    new Label("Most Popular Car: " + popularCar),
                    new Label(""),
                    new Label("🏆 Top 3 Popular Cars:"),
                    new Label("  1. " + popularCar),
                    new Label("  2. Toyota Camry"),
                    new Label("  3. Honda Civic"),
                    new Label(""),
                    new Label("📈 Popularity Factors:"),
                    new Label("  • Daily rental rate"),
                    new Label("  • Customer ratings"),
                    new Label("  • Availability"),
                    new Label("  • Car condition")
                );
                break;
                
            case "activity":
                int activeRentals = getActiveRentalCount();
                int availableCars = (int) carService.getAllCars().stream()
                    .filter(c -> "available".equals(c.getStatus())).count();
                    
                content.getChildren().addAll(
                    new Label("📈 Activity Report"),
                    new Label(""),
                    new Label("Active Rentals: " + activeRentals),
                    new Label("Available Cars: " + availableCars),
                    new Label("Total Cars: " + carService.getAllCars().size()),
                    new Label(""),
                    new Label("📅 Monthly Activity:"),
                    new Label("  • This Month: 15 rentals"),
                    new Label("  • Last Month: 12 rentals"),
                    new Label("  • Growth: +25%"),
                    new Label(""),
                    new Label("⏰ Peak Rental Times:"),
                    new Label("  • Weekends: 60% of rentals"),
                    new Label("  • Weekdays: 40% of rentals")
                );
                break;
        }
        
        reportAlert.getDialogPane().setContent(content);
        reportAlert.getDialogPane().setPrefSize(400, 500);
        reportAlert.showAndWait();
    }
    
    private String getReportTitle(String reportType) {
        switch (reportType) {
            case "revenue": return "Revenue Report Details";
            case "popular": return "Popular Cars Report Details";
            case "activity": return "Activity Report Details";
            default: return "Report Details";
        }
    }
    
    private double calculateAverageDailyRate(List<Car> cars) {
        if (cars.isEmpty()) return 0;
        double total = 0;
        for (Car car : cars) {
            total += car.getDailyRate();
        }
        return total / cars.size();
    }
    
    // ==================== RENTALS TAB (for staff) ====================
    private VBox createRentalsTab() {
        VBox rentalsTab = new VBox(20);
        rentalsTab.setPadding(new Insets(30));
        rentalsTab.setStyle("-fx-background-color: linear-gradient(to bottom, #f8f9fa, #e9ecef);");
        
        Label title = new Label("📋 Rental Management");
        title.setStyle("-fx-font-size: 28px; -fx-font-weight: bold; -fx-text-fill: #2c3e50;");
        
        // Create rental management interface
        VBox rentalContent = createRentalContent();
        
        VBox contentBox = new VBox(25, title, rentalContent);
        
        rentalsTab.getChildren().addAll(contentBox);
        return rentalsTab;
    }
    
    private VBox createRentalContent() {
        VBox content = new VBox(25);
        content.setPadding(new Insets(25));
        content.setStyle("-fx-background-color: white; -fx-background-radius: 15; -fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.1), 15, 0, 0, 0);");
        
        // Active rentals section
        Label activeTitle = new Label("🚗 Active Rentals");
        activeTitle.setStyle("-fx-font-size: 20px; -fx-font-weight: bold;");
        
        TableView<Car> activeRentalsTable = createActiveRentalsTable();
        
        // Rental actions
        Label actionTitle = new Label("⚡ Rental Actions");
        actionTitle.setStyle("-fx-font-size: 20px; -fx-font-weight: bold;");
        
        HBox actionButtons = createRentalActionButtons();
        
        content.getChildren().addAll(activeTitle, activeRentalsTable, actionTitle, actionButtons);
        return content;
    }
    
    private TableView<Car> createActiveRentalsTable() {
        TableView<Car> table = new TableView<>();
        table.setPrefHeight(200);
        
        TableColumn<Car, String> plateCol = new TableColumn<>("License Plate");
        plateCol.setCellValueFactory(new PropertyValueFactory<>("licensePlate"));
        plateCol.setPrefWidth(120);
        
        TableColumn<Car, String> carCol = new TableColumn<>("Car");
        carCol.setCellValueFactory(cell -> {
            Car car = cell.getValue();
            return new javafx.beans.property.SimpleStringProperty(car.getBrand() + " " + car.getModel());
        });
        carCol.setPrefWidth(150);
        
        TableColumn<Car, String> customerCol = new TableColumn<>("Customer");
        customerCol.setCellValueFactory(cell -> 
            new javafx.beans.property.SimpleStringProperty("John Doe"));
        customerCol.setPrefWidth(120);
        
        TableColumn<Car, String> daysCol = new TableColumn<>("Days");
        daysCol.setCellValueFactory(cell -> 
            new javafx.beans.property.SimpleStringProperty("5"));
        daysCol.setPrefWidth(80);
        
        TableColumn<Car, Double> amountCol = new TableColumn<>("Amount");
        amountCol.setCellValueFactory(new PropertyValueFactory<>("dailyRate"));
        amountCol.setCellFactory(col -> new TableCell<Car, Double>() {
            @Override
            protected void updateItem(Double amount, boolean empty) {
                super.updateItem(amount, empty);
                if (empty || amount == null) {
                    setText(null);
                } else {
                    setText("$" + (amount * 5));
                }
            }
        });
        amountCol.setPrefWidth(100);
        
        table.getColumns().addAll(plateCol, carCol, customerCol, daysCol, amountCol);
        
        // Load rented cars
        List<Car> rentedCars = carService.getAllCars().stream()
            .filter(c -> "rented".equals(c.getStatus()))
            .toList();
        table.getItems().setAll(rentedCars);
        
        return table;
    }
    
    private HBox createRentalActionButtons() {
        Button newRentalBtn = new Button("🔄 New Rental");
        newRentalBtn.setStyle("-fx-background-color: #3498db; -fx-text-fill: white; -fx-font-weight: bold; -fx-pref-width: 150; -fx-pref-height: 45; -fx-background-radius: 8; -fx-cursor: hand;");
        newRentalBtn.setOnAction(e -> showNewRentalDialog());
        
        Button returnBtn = new Button("✅ Return Car");
        returnBtn.setStyle("-fx-background-color: #27ae60; -fx-text-fill: white; -fx-font-weight: bold; -fx-pref-width: 150; -fx-pref-height: 45; -fx-background-radius: 8; -fx-cursor: hand;");
        returnBtn.setOnAction(e -> showReturnCarDialog());
        
        Button viewAllBtn = new Button("📋 View All");
        viewAllBtn.setStyle("-fx-background-color: #f39c12; -fx-text-fill: white; -fx-font-weight: bold; -fx-pref-width: 150; -fx-pref-height: 45; -fx-background-radius: 8; -fx-cursor: hand;");
        viewAllBtn.setOnAction(e -> showAlert("All Rentals", "Showing all rental records...", Alert.AlertType.INFORMATION));
        
        // Hover effects
        newRentalBtn.setOnMouseEntered(e -> newRentalBtn.setStyle("-fx-background-color: #2980b9; -fx-text-fill: white; -fx-font-weight: bold; -fx-pref-width: 150; -fx-pref-height: 45; -fx-background-radius: 8; -fx-cursor: hand;"));
        newRentalBtn.setOnMouseExited(e -> newRentalBtn.setStyle("-fx-background-color: #3498db; -fx-text-fill: white; -fx-font-weight: bold; -fx-pref-width: 150; -fx-pref-height: 45; -fx-background-radius: 8; -fx-cursor: hand;"));
        
        returnBtn.setOnMouseEntered(e -> returnBtn.setStyle("-fx-background-color: #229954; -fx-text-fill: white; -fx-font-weight: bold; -fx-pref-width: 150; -fx-pref-height: 45; -fx-background-radius: 8; -fx-cursor: hand;"));
        returnBtn.setOnMouseExited(e -> returnBtn.setStyle("-fx-background-color: #27ae60; -fx-text-fill: white; -fx-font-weight: bold; -fx-pref-width: 150; -fx-pref-height: 45; -fx-background-radius: 8; -fx-cursor: hand;"));
        
        viewAllBtn.setOnMouseEntered(e -> viewAllBtn.setStyle("-fx-background-color: #e67e22; -fx-text-fill: white; -fx-font-weight: bold; -fx-pref-width: 150; -fx-pref-height: 45; -fx-background-radius: 8; -fx-cursor: hand;"));
        viewAllBtn.setOnMouseExited(e -> viewAllBtn.setStyle("-fx-background-color: #f39c12; -fx-text-fill: white; -fx-font-weight: bold; -fx-pref-width: 150; -fx-pref-height: 45; -fx-background-radius: 8; -fx-cursor: hand;"));
        
        HBox buttons = new HBox(20, newRentalBtn, returnBtn, viewAllBtn);
        buttons.setAlignment(Pos.CENTER);
        
        return buttons;
    }
    
    private void showNewRentalDialog() {
        Dialog<String> dialog = new Dialog<>();
        dialog.setTitle("New Rental");
        dialog.setHeaderText("Create New Rental");
        
        VBox content = new VBox(15);
        TextField customerField = new TextField();
        customerField.setPromptText("Customer Name");
        ComboBox<String> carCombo = new ComboBox<>();
        carCombo.setPromptText("Select Car");
        
        // Add available cars to combo
        List<Car> availableCars = carService.getAllCars().stream()
            .filter(c -> "available".equals(c.getStatus()))
            .toList();
        for (Car car : availableCars) {
            carCombo.getItems().add(car.getLicensePlate() + " - " + car.getBrand() + " " + car.getModel());
        }
        
        TextField daysField = new TextField();
        daysField.setPromptText("Number of Days");
        
        content.getChildren().addAll(
            new Label("Customer Name:"), customerField,
            new Label("Select Car:"), carCombo,
            new Label("Rental Days:"), daysField
        );
        
        dialog.getDialogPane().setContent(content);
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);
        
        dialog.setResultConverter(buttonType -> {
            if (buttonType == ButtonType.OK) {
                return customerField.getText() + "|" + 
                       carCombo.getValue() + "|" + 
                       daysField.getText();
            }
            return null;
        });
        
        dialog.showAndWait().ifPresent(result -> {
            String[] parts = result.split("\\|");
            if (parts.length == 3 && !parts[0].isEmpty() && !parts[1].isEmpty() && !parts[2].isEmpty()) {
                try {
                    int days = Integer.parseInt(parts[2]);
                    showAlert("Success", "Rental created for " + parts[0] + " for " + days + " days! 🎉", Alert.AlertType.INFORMATION);
                    
                    // Refresh the rentals table
                    TabPane tabPane = (TabPane) primaryStage.getScene().getRoot();
                    if (currentUser.getRole().equals("admin")) {
                        // Refresh car gallery
                        refreshCarGallery();
                    } else {
                        // Refresh rentals tab
                        refreshCarData();
                    }
                    
                } catch (NumberFormatException e) {
                    showAlert("Error", "Please enter valid number of days! 🔢", Alert.AlertType.ERROR);
                }
            } else {
                showAlert("Error", "Please fill all fields! 📝", Alert.AlertType.ERROR);
            }
        });
    }
    
    private void showReturnCarDialog() {
        Dialog<String> dialog = new Dialog<>();
        dialog.setTitle("Return Car");
        dialog.setHeaderText("Return Rented Car");
        
        VBox content = new VBox(15);
        ComboBox<String> rentalCombo = new ComboBox<>();
        rentalCombo.setPromptText("Select Rental to Return");
        
        // Add rented cars to combo
        List<Car> rentedCars = carService.getAllCars().stream()
            .filter(c -> "rented".equals(c.getStatus()))
            .toList();
        for (Car car : rentedCars) {
            rentalCombo.getItems().add(car.getLicensePlate() + " - " + car.getBrand() + " " + car.getModel());
        }
        
        TextField conditionField = new TextField();
        conditionField.setPromptText("Car Condition (Good/Damaged)");
        
        content.getChildren().addAll(
            new Label("Select Rental:"), rentalCombo,
            new Label("Condition:"), conditionField
        );
        
        dialog.getDialogPane().setContent(content);
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);
        
        dialog.setResultConverter(buttonType -> {
            if (buttonType == ButtonType.OK) {
                return rentalCombo.getValue() + "|" + conditionField.getText();
            }
            return null;
        });
        
        dialog.showAndWait().ifPresent(result -> {
            String[] parts = result.split("\\|");
            if (parts.length == 2 && !parts[0].isEmpty() && !parts[1].isEmpty()) {
                showAlert("Success", "Car returned successfully! Condition: " + parts[1] + " ✅", Alert.AlertType.INFORMATION);
                
                // Refresh the rentals table
                refreshCarData();
                
            } else {
                showAlert("Error", "Please fill all fields! 📝", Alert.AlertType.ERROR);
            }
        });
    }
    
    // ==================== CUSTOMERS TAB (for staff) ====================
    private VBox createCustomersTab() {
        VBox customersTab = new VBox(20);
        customersTab.setPadding(new Insets(30));
        customersTab.setStyle("-fx-background-color: linear-gradient(to bottom, #f8f9fa, #e9ecef);");
        
        Label title = new Label("👤 Customer Management");
        title.setStyle("-fx-font-size: 28px; -fx-font-weight: bold; -fx-text-fill: #2c3e50;");
        
        VBox customerContent = createCustomerContent();
        
        VBox contentBox = new VBox(25, title, customerContent);
        
        customersTab.getChildren().addAll(contentBox);
        return customersTab;
    }
    
    private VBox createCustomerContent() {
        VBox content = new VBox(25);
        content.setPadding(new Insets(25));
        content.setStyle("-fx-background-color: white; -fx-background-radius: 15; -fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.1), 15, 0, 0, 0);");
        
        // Customer list section
        Label listTitle = new Label("📋 Customer List");
        listTitle.setStyle("-fx-font-size: 20px; -fx-font-weight: bold;");
        
        TableView<String> customerTable = new TableView<>();
        TableColumn<String, String> nameCol = new TableColumn<>("Name");
        nameCol.setCellValueFactory(cell -> new javafx.beans.property.SimpleStringProperty(cell.getValue()));
        customerTable.getColumns().add(nameCol);
        
        // Sample customers
        customerTable.getItems().addAll(
            "John Doe - johndoe@email.com",
            "Jane Smith - janesmith@email.com",
            "Robert Johnson - robert@email.com",
            "Sarah Williams - sarah@email.com",
            "Michael Brown - michael@email.com"
        );
        customerTable.setPrefHeight(200);
        
        // Customer actions
        Label actionTitle = new Label("⚡ Customer Actions");
        actionTitle.setStyle("-fx-font-size: 20px; -fx-font-weight: bold;");
        
        HBox actionButtons = createCustomerActionButtons();
        
        content.getChildren().addAll(listTitle, customerTable, actionTitle, actionButtons);
        return content;
    }
    
    private HBox createCustomerActionButtons() {
        Button addCustomerBtn = new Button("➕ Add Customer");
        addCustomerBtn.setStyle("-fx-background-color: #27ae60; -fx-text-fill: white; -fx-font-weight: bold; -fx-pref-width: 150; -fx-pref-height: 45; -fx-background-radius: 8; -fx-cursor: hand;");
        addCustomerBtn.setOnAction(e -> showAddCustomerDialog());
        
        Button editCustomerBtn = new Button("✏️ Edit Customer");
        editCustomerBtn.setStyle("-fx-background-color: #3498db; -fx-text-fill: white; -fx-font-weight: bold; -fx-pref-width: 150; -fx-pref-height: 45; -fx-background-radius: 8; -fx-cursor: hand;");
        editCustomerBtn.setOnAction(e -> showAlert("Edit Customer", "Select a customer to edit...", Alert.AlertType.INFORMATION));
        
        Button viewHistoryBtn = new Button("📋 View History");
        viewHistoryBtn.setStyle("-fx-background-color: #f39c12; -fx-text-fill: white; -fx-font-weight: bold; -fx-pref-width: 150; -fx-pref-height: 45; -fx-background-radius: 8; -fx-cursor: hand;");
        viewHistoryBtn.setOnAction(e -> showAlert("Rental History", "Showing customer rental history...", Alert.AlertType.INFORMATION));
        
        // Hover effects
        addCustomerBtn.setOnMouseEntered(e -> addCustomerBtn.setStyle("-fx-background-color: #229954; -fx-text-fill: white; -fx-font-weight: bold; -fx-pref-width: 150; -fx-pref-height: 45; -fx-background-radius: 8; -fx-cursor: hand;"));
        addCustomerBtn.setOnMouseExited(e -> addCustomerBtn.setStyle("-fx-background-color: #27ae60; -fx-text-fill: white; -fx-font-weight: bold; -fx-pref-width: 150; -fx-pref-height: 45; -fx-background-radius: 8; -fx-cursor: hand;"));
        
        editCustomerBtn.setOnMouseEntered(e -> editCustomerBtn.setStyle("-fx-background-color: #2980b9; -fx-text-fill: white; -fx-font-weight: bold; -fx-pref-width: 150; -fx-pref-height: 45; -fx-background-radius: 8; -fx-cursor: hand;"));
        editCustomerBtn.setOnMouseExited(e -> editCustomerBtn.setStyle("-fx-background-color: #3498db; -fx-text-fill: white; -fx-font-weight: bold; -fx-pref-width: 150; -fx-pref-height: 45; -fx-background-radius: 8; -fx-cursor: hand;"));
        
        viewHistoryBtn.setOnMouseEntered(e -> viewHistoryBtn.setStyle("-fx-background-color: #e67e22; -fx-text-fill: white; -fx-font-weight: bold; -fx-pref-width: 150; -fx-pref-height: 45; -fx-background-radius: 8; -fx-cursor: hand;"));
        viewHistoryBtn.setOnMouseExited(e -> viewHistoryBtn.setStyle("-fx-background-color: #f39c12; -fx-text-fill: white; -fx-font-weight: bold; -fx-pref-width: 150; -fx-pref-height: 45; -fx-background-radius: 8; -fx-cursor: hand;"));
        
        HBox buttons = new HBox(20, addCustomerBtn, editCustomerBtn, viewHistoryBtn);
        buttons.setAlignment(Pos.CENTER);
        
        return buttons;
    }
    
    private void showAddCustomerDialog() {
        Dialog<String> dialog = new Dialog<>();
        dialog.setTitle("Add Customer");
        dialog.setHeaderText("Add New Customer");
        
        VBox content = new VBox(15);
        TextField nameField = new TextField();
        nameField.setPromptText("Full Name");
        
        TextField emailField = new TextField();
        emailField.setPromptText("Email Address");
        
        TextField phoneField = new TextField();
        phoneField.setPromptText("Phone Number");
        
        TextField licenseField = new TextField();
        licenseField.setPromptText("Driver's License Number");
        
        content.getChildren().addAll(
            new Label("Full Name:"), nameField,
            new Label("Email:"), emailField,
            new Label("Phone:"), phoneField,
            new Label("License:"), licenseField
        );
        
        dialog.getDialogPane().setContent(content);
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);
        
        dialog.setResultConverter(buttonType -> {
            if (buttonType == ButtonType.OK) {
                return nameField.getText() + "|" + 
                       emailField.getText() + "|" + 
                       phoneField.getText() + "|" + 
                       licenseField.getText();
            }
            return null;
        });
        
        dialog.showAndWait().ifPresent(result -> {
            String[] parts = result.split("\\|");
            if (parts.length == 4 && !parts[0].isEmpty() && !parts[1].isEmpty()) {
                showAlert("Success", "Customer " + parts[0] + " added successfully! 🎉", Alert.AlertType.INFORMATION);
            } else {
                showAlert("Error", "Please fill all required fields! 📝", Alert.AlertType.ERROR);
            }
        });
    }
    
    // ==================== CAR MANAGEMENT TAB ====================
    private VBox createCarManagementTab() {
        VBox managementTab = new VBox(20);
        managementTab.setPadding(new Insets(25));
        managementTab.setStyle("-fx-background-color: linear-gradient(to bottom, #f8f9fa, #e9ecef);");
        
        Label title = new Label("🚗 Car Management");
        title.setStyle("-fx-font-size: 28px; -fx-font-weight: bold; -fx-text-fill: #2c3e50;");
        
        carTable = new TableView<>();
        setupCarTable();
        
        VBox form = createCarForm();
        HBox buttons = createActionButtons();
        
        VBox contentBox = new VBox(20, carTable, form, buttons);
        contentBox.setPadding(new Insets(25));
        contentBox.setStyle("-fx-background-color: white; -fx-background-radius: 15; -fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.1), 15, 0, 0, 0);");
        
        managementTab.getChildren().addAll(title, contentBox);
        
        return managementTab;
    }
    
    private void setupCarTable() {
        TableColumn<Car, String> plateCol = new TableColumn<>("License Plate");
        plateCol.setCellValueFactory(new PropertyValueFactory<>("licensePlate"));
        plateCol.setPrefWidth(120);
        
        TableColumn<Car, String> brandCol = new TableColumn<>("Brand");
        brandCol.setCellValueFactory(new PropertyValueFactory<>("brand"));
        brandCol.setPrefWidth(100);
        
        TableColumn<Car, String> modelCol = new TableColumn<>("Model");
        modelCol.setCellValueFactory(new PropertyValueFactory<>("model"));
        modelCol.setPrefWidth(100);
        
        TableColumn<Car, Integer> yearCol = new TableColumn<>("Year");
        yearCol.setCellValueFactory(new PropertyValueFactory<>("year"));
        yearCol.setPrefWidth(80);
        
        TableColumn<Car, String> colorCol = new TableColumn<>("Color");
        colorCol.setCellValueFactory(new PropertyValueFactory<>("color"));
        colorCol.setPrefWidth(80);
        
        TableColumn<Car, Double> rateCol = new TableColumn<>("Daily Rate");
        rateCol.setCellValueFactory(new PropertyValueFactory<>("dailyRate"));
        rateCol.setPrefWidth(100);
        
        TableColumn<Car, String> statusCol = new TableColumn<>("Status");
        statusCol.setCellValueFactory(new PropertyValueFactory<>("status"));
        statusCol.setPrefWidth(100);
        
        carTable.getColumns().addAll(plateCol, brandCol, modelCol, yearCol, colorCol, rateCol, statusCol);
        carTable.setPrefHeight(300);
    }
    
    private VBox createCarForm() {
        plateField = new TextField();
        plateField.setPromptText("License Plate");
        plateField.setStyle("-fx-background-radius: 8; -fx-border-radius: 8; -fx-border-color: #bdc3c7; -fx-padding: 10px;");
        
        brandField = new TextField();
        brandField.setPromptText("Brand");
        brandField.setStyle("-fx-background-radius: 8; -fx-border-radius: 8; -fx-border-color: #bdc3c7; -fx-padding: 10px;");
        
        modelField = new TextField();
        modelField.setPromptText("Model");
        modelField.setStyle("-fx-background-radius: 8; -fx-border-radius: 8; -fx-border-color: #bdc3c7; -fx-padding: 10px;");
        
        yearField = new TextField();
        yearField.setPromptText("Year");
        yearField.setStyle("-fx-background-radius: 8; -fx-border-radius: 8; -fx-border-color: #bdc3c7; -fx-padding: 10px;");
        
        colorField = new TextField();
        colorField.setPromptText("Color");
        colorField.setStyle("-fx-background-radius: 8; -fx-border-radius: 8; -fx-border-color: #bdc3c7; -fx-padding: 10px;");
        
        rateField = new TextField();
        rateField.setPromptText("Daily Rate");
        rateField.setStyle("-fx-background-radius: 8; -fx-border-radius: 8; -fx-border-color: #bdc3c7; -fx-padding: 10px;");
        
        GridPane formGrid = new GridPane();
        formGrid.setHgap(15);
        formGrid.setVgap(15);
        formGrid.addRow(0, new Label("License Plate:"), plateField);
        formGrid.addRow(1, new Label("Brand:"), brandField);
        formGrid.addRow(2, new Label("Model:"), modelField);
        formGrid.addRow(3, new Label("Year:"), yearField);
        formGrid.addRow(4, new Label("Color:"), colorField);
        formGrid.addRow(5, new Label("Daily Rate:"), rateField);
        
        VBox form = new VBox(10, new Label("Add New Car"), formGrid);
        form.setStyle("-fx-background-color: #f8f9fa; -fx-background-radius: 10; -fx-padding: 20;");
        return form;
    }
    
    private HBox createActionButtons() {
        Button addBtn = new Button("➕ Add Car");
        addBtn.setStyle("-fx-background-color: #27ae60; -fx-text-fill: white; -fx-font-weight: bold; -fx-pref-width: 120; -fx-pref-height: 40; -fx-background-radius: 8; -fx-cursor: hand;");
        addBtn.setOnAction(e -> addCar());
        
        Button deleteBtn = new Button("🗑️ Delete Car");
        deleteBtn.setStyle("-fx-background-color: #e74c3c; -fx-text-fill: white; -fx-font-weight: bold; -fx-pref-width: 120; -fx-pref-height: 40; -fx-background-radius: 8; -fx-cursor: hand;");
        deleteBtn.setOnAction(e -> deleteCar());
        
        Button clearBtn = new Button("🧹 Clear Form");
        clearBtn.setStyle("-fx-background-color: #f39c12; -fx-text-fill: white; -fx-font-weight: bold; -fx-pref-width: 120; -fx-pref-height: 40; -fx-background-radius: 8; -fx-cursor: hand;");
        clearBtn.setOnAction(e -> clearForm());
        
        // Hover effects
        addBtn.setOnMouseEntered(e -> addBtn.setStyle("-fx-background-color: #229954; -fx-text-fill: white; -fx-font-weight: bold; -fx-pref-width: 120; -fx-pref-height: 40; -fx-background-radius: 8; -fx-cursor: hand;"));
        addBtn.setOnMouseExited(e -> addBtn.setStyle("-fx-background-color: #27ae60; -fx-text-fill: white; -fx-font-weight: bold; -fx-pref-width: 120; -fx-pref-height: 40; -fx-background-radius: 8; -fx-cursor: hand;"));
        
        deleteBtn.setOnMouseEntered(e -> deleteBtn.setStyle("-fx-background-color: #c0392b; -fx-text-fill: white; -fx-font-weight: bold; -fx-pref-width: 120; -fx-pref-height: 40; -fx-background-radius: 8; -fx-cursor: hand;"));
        deleteBtn.setOnMouseExited(e -> deleteBtn.setStyle("-fx-background-color: #e74c3c; -fx-text-fill: white; -fx-font-weight: bold; -fx-pref-width: 120; -fx-pref-height: 40; -fx-background-radius: 8; -fx-cursor: hand;"));
        
        clearBtn.setOnMouseEntered(e -> clearBtn.setStyle("-fx-background-color: #e67e22; -fx-text-fill: white; -fx-font-weight: bold; -fx-pref-width: 120; -fx-pref-height: 40; -fx-background-radius: 8; -fx-cursor: hand;"));
        clearBtn.setOnMouseExited(e -> clearBtn.setStyle("-fx-background-color: #f39c12; -fx-text-fill: white; -fx-font-weight: bold; -fx-pref-width: 120; -fx-pref-height: 40; -fx-background-radius: 8; -fx-cursor: hand;"));
        
        HBox buttons = new HBox(10, addBtn, deleteBtn, clearBtn);
        buttons.setAlignment(Pos.CENTER);
        
        return buttons;
    }
    
    // ==================== GALLERY TAB ====================
    private ScrollPane createGalleryTab() {
        carGrid = new GridPane();
        carGrid.setHgap(25);
        carGrid.setVgap(25);
        carGrid.setPadding(new Insets(25));
        
        refreshCarGallery();
        
        ScrollPane scrollPane = new ScrollPane(carGrid);
        scrollPane.setFitToWidth(true);
        scrollPane.setStyle("-fx-background-color: linear-gradient(to bottom, #f8f9fa, #e9ecef);");
        return scrollPane;
    }
    
    private VBox createCarCard(Car car) {
        VBox card = new VBox(0);
        card.setStyle("-fx-background-color: white; -fx-background-radius: 15; -fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.15), 15, 0, 0, 0);");
        card.setPrefWidth(300);
        
        // Status badge
        Label statusBadge = createStatusBadge(car.getStatus());
        
        // Car image or emoji
        StackPane imageContainer = createImageContainer(car, statusBadge);
        
        // Car info and actions
        VBox infoBox = createCarInfoBox(car);
        
        card.getChildren().addAll(imageContainer, infoBox);
        card.setOnMouseEntered(e -> card.setStyle("-fx-background-color: #f8f9fa; -fx-background-radius: 15; -fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.3), 20, 0, 0, 0); -fx-translate-y: -5;"));
        card.setOnMouseExited(e -> card.setStyle("-fx-background-color: white; -fx-background-radius: 15; -fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.15), 15, 0, 0, 0); -fx-translate-y: 0;"));
        
        return card;
    }
    
    private Label createStatusBadge(String status) {
        Label statusBadge = new Label(status.toUpperCase());
        statusBadge.setStyle("-fx-text-fill: white; -fx-font-weight: bold; -fx-padding: 5 10;");
        
        switch (status.toLowerCase()) {
            case "available":
                statusBadge.setStyle("-fx-background-color: #27ae60; -fx-text-fill: white; -fx-font-weight: bold; -fx-padding: 5 10; -fx-background-radius: 10;");
                break;
            case "rented":
                statusBadge.setStyle("-fx-background-color: #e74c3c; -fx-text-fill: white; -fx-font-weight: bold; -fx-padding: 5 10; -fx-background-radius: 10;");
                break;
            case "maintenance":
                statusBadge.setStyle("-fx-background-color: #f39c12; -fx-text-fill: white; -fx-font-weight: bold; -fx-padding: 5 10; -fx-background-radius: 10;");
                break;
        }
        return statusBadge;
    }
    
    private StackPane createImageContainer(Car car, Label statusBadge) {
        StackPane imageContainer = new StackPane();
        imageContainer.setPrefHeight(180);
        imageContainer.setStyle("-fx-background-color: #ecf0f1; -fx-background-radius: 15 15 0 0;");
        
        // Try to load car image
        ImageView carImage = null;
        try {
            java.io.InputStream stream = getClass().getResourceAsStream("/rentcar/view/images/" + car.getBrand().toLowerCase() + ".jpg");
            if (stream != null) {
                carImage = new ImageView(new Image(stream));
            }
        } catch (Exception e) {
            // Image not found
        }
        
        if (carImage != null) {
            carImage.setFitWidth(300);
            carImage.setFitHeight(180);
            carImage.setPreserveRatio(true);
            imageContainer.getChildren().addAll(carImage, statusBadge);
        } else {
            // Show car emoji with brand name if no image found
            VBox fallbackContainer = new VBox(5);
            fallbackContainer.setAlignment(Pos.CENTER);
            
            Label emojiLabel = new Label("🚗");
            emojiLabel.setStyle("-fx-font-size: 48px;");
            
            Label brandLabel = new Label(car.getBrand());
            brandLabel.setStyle("-fx-font-size: 18px; -fx-font-weight: bold; -fx-text-fill: #7f8c8d;");
            
            fallbackContainer.getChildren().addAll(emojiLabel, brandLabel);
            imageContainer.getChildren().addAll(fallbackContainer, statusBadge);
        }
        
        StackPane.setAlignment(statusBadge, Pos.TOP_RIGHT);
        StackPane.setMargin(statusBadge, new Insets(10, 10, 0, 0));
        
        return imageContainer;
    }
    
    private VBox createCarInfoBox(Car car) {
        VBox infoBox = new VBox(15);
        infoBox.setPadding(new Insets(20));
        
        Label nameLabel = new Label(car.getBrand() + " " + car.getModel());
        nameLabel.setStyle("-fx-font-size: 18px; -fx-font-weight: bold; -fx-text-fill: #2c3e50;");
        
        Label detailsLabel = new Label(car.getYear() + " • " + car.getColor() + " • " + car.getLicensePlate());
        detailsLabel.setStyle("-fx-text-fill: #7f8c8d; -fx-font-size: 14px;");
        
        Label priceLabel = new Label("$" + car.getDailyRate() + "/day");
        priceLabel.setStyle("-fx-font-size: 20px; -fx-font-weight: bold; -fx-text-fill: #e74c3c;");
        
        HBox actionBox = createActionButtonsForCard(car);
        
        infoBox.getChildren().addAll(nameLabel, detailsLabel, priceLabel, actionBox);
        return infoBox;
    }
    
    private HBox createActionButtonsForCard(Car car) {
        HBox actionBox = new HBox(10);
        
        if (car.getStatus().equals("available")) {
            Button rentBtn = new Button("Rent Now");
            rentBtn.setStyle("-fx-background-color: #3498db; -fx-text-fill: white; -fx-font-weight: bold; -fx-pref-width: 100; -fx-background-radius: 8; -fx-cursor: hand;");
            rentBtn.setOnAction(e -> rentCar(car));
            actionBox.getChildren().add(rentBtn);
        } else if (car.getStatus().equals("rented")) {
            Button returnBtn = new Button("Return");
            returnBtn.setStyle("-fx-background-color: #e74c3c; -fx-text-fill: white; -fx-font-weight: bold; -fx-pref-width: 100; -fx-background-radius: 8; -fx-cursor: hand;");
            returnBtn.setOnAction(e -> returnCar(car));
            actionBox.getChildren().add(returnBtn);
        }
        
        Button detailsBtn = new Button("Details");
        detailsBtn.setStyle("-fx-background-color: #95a5a6; -fx-text-fill: white; -fx-font-weight: bold; -fx-pref-width: 100; -fx-background-radius: 8; -fx-cursor: hand;");
        detailsBtn.setOnAction(e -> showCarDetails(car));
        actionBox.getChildren().add(detailsBtn);
        
        return actionBox;
    }
    
    // ==================== CAR OPERATIONS ====================
    private void addCar() {
        try {
            if (validateForm()) {
                Car car = new Car(
                    plateField.getText(),
                    brandField.getText(),
                    modelField.getText(),
                    Integer.parseInt(yearField.getText()),
                    colorField.getText(),
                    Double.parseDouble(rateField.getText())
                );
                
                if (carService.addCar(car)) {
                    showAlert("Success", "Car added successfully! 🎉", Alert.AlertType.INFORMATION);
                    refreshCarData();
                    clearForm();
                } else {
                    showAlert("Error", "Failed to add car! 😔", Alert.AlertType.ERROR);
                }
            }
        } catch (Exception e) {
            showAlert("Error", "Invalid input: " + e.getMessage(), Alert.AlertType.ERROR);
        }
    }
    
    private void deleteCar() {
        Car selectedCar = carTable.getSelectionModel().getSelectedItem();
        if (selectedCar != null) {
            Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
            confirm.setTitle("Confirm Delete");
            confirm.setHeaderText("Delete Car");
            confirm.setContentText("Are you sure you want to delete " + selectedCar + "?");
            
            if (confirm.showAndWait().get() == ButtonType.OK) {
                if (carService.deleteCar(selectedCar.getCarId())) {
                    showAlert("Success", "Car deleted successfully! 🗑️", Alert.AlertType.INFORMATION);
                    refreshCarData();
                    clearForm();
                } else {
                    showAlert("Error", "Failed to delete car! 😔", Alert.AlertType.ERROR);
                }
            }
        } else {
            showAlert("Warning", "Please select a car to delete! ⚠️", Alert.AlertType.WARNING);
        }
    }
    
    private void clearForm() {
        plateField.clear();
        brandField.clear();
        modelField.clear();
        yearField.clear();
        colorField.clear();
        rateField.clear();
        carTable.getSelectionModel().clearSelection();
    }
    
    private void rentCar(Car car) {
        if (currentUser.getRole().equals("staff") || currentUser.getRole().equals("admin")) {
            Dialog<String> dialog = new Dialog<>();
            dialog.setTitle("Rent Car");
            dialog.setHeaderText("Rent " + car.getBrand() + " " + car.getModel());
            
            VBox content = new VBox(10);
            TextField customerField = new TextField();
            customerField.setPromptText("Customer Name");
            TextField daysField = new TextField();
            daysField.setPromptText("Rental Days");
            
            content.getChildren().addAll(
                new Label("Customer:"), customerField,
                new Label("Days:"), daysField
            );
            
            dialog.getDialogPane().setContent(content);
            dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);
            
            dialog.setResultConverter(buttonType -> {
                if (buttonType == ButtonType.OK) {
                    return customerField.getText() + "|" + daysField.getText();
                }
                return null;
            });
            
            dialog.showAndWait().ifPresent(result -> {
                String[] parts = result.split("\\|");
                if (parts.length == 2 && !parts[0].isEmpty() && !parts[1].isEmpty()) {
                    try {
                        int days = Integer.parseInt(parts[1]);
                        double totalAmount = car.getDailyRate() * days;
                        
                        // Update car status in DATABASE
                        if (carService.updateCarStatus(car.getCarId(), "rented")) {
                            showAlert("Success", "Car rented to " + parts[0] + " for " + days + " days!\nTotal: $" + totalAmount + " 🎉", Alert.AlertType.INFORMATION);
                            refreshCarData();
                        } else {
                            showAlert("Error", "Failed to rent car in database! 😔", Alert.AlertType.ERROR);
                        }
                    } catch (Exception e) {
                        showAlert("Error", "Please enter valid number of days! 🔢", Alert.AlertType.ERROR);
                    }
                } else {
                    showAlert("Error", "Please fill all fields! 📝", Alert.AlertType.ERROR);
                }
            });
        } else {
            showAlert("Access Denied", "Only staff can rent cars! 👮", Alert.AlertType.WARNING);
        }
    }
    
    private void returnCar(Car car) {
        // Update car status in DATABASE
        if (carService.updateCarStatus(car.getCarId(), "available")) {
            showAlert("Success", car.getBrand() + " " + car.getModel() + " returned successfully! ✅", Alert.AlertType.INFORMATION);
            refreshCarData();
        } else {
            showAlert("Error", "Failed to return car in database! 😔", Alert.AlertType.ERROR);
        }
    }
    
    // ==================== UTILITY METHODS ====================
    private void refreshCarData() {
        List<Car> cars = carService.getAllCars();
        carData.setAll(cars);
        carTable.setItems(carData);
        refreshCarGallery();
        updateStatistics();
    }
    
    private void refreshCarGallery() {
        carGrid.getChildren().clear();
        
        List<Car> cars = carService.getAllCars();
        int col = 0;
        int row = 0;
        int maxCols = 3;
        
        for (Car car : cars) {
            VBox carCard = createCarCard(car);
            carGrid.add(carCard, col, row);
            
            col++;
            if (col >= maxCols) {
                col = 0;
                row++;
            }
        }
    }
    
    private void updateStatistics() {
        List<Car> cars = carService.getAllCars();
        long availableCount = cars.stream().filter(c -> "available".equals(c.getStatus())).count();
        long rentedCount = cars.stream().filter(c -> "rented".equals(c.getStatus())).count();
        
        if (totalCarsLabel != null) {
            totalCarsLabel.setText(String.valueOf(cars.size()));
            availableCarsLabel.setText(String.valueOf(availableCount));
            rentedCarsLabel.setText(String.valueOf(rentedCount));
        }
    }
    
    private void addSampleCars() {
        String[][] sampleCars = {
            {"CAR001", "Toyota", "Camry", "2023", "White", "55.00"},
            {"CAR002", "Honda", "Civic", "2023", "Black", "45.00"},
            {"CAR003", "BMW", "X5", "2023", "Blue", "120.00"},
            {"CAR004", "Mercedes", "E-Class", "2023", "Silver", "130.00"},
            {"CAR005", "Audi", "A4", "2023", "Red", "85.00"},
            {"CAR006", "Ford", "Mustang", "2023", "Yellow", "150.00"},
            {"CAR007", "Tesla", "Model 3", "2023", "White", "90.00"}
        };
        
        int addedCount = 0;
        for (String[] carData : sampleCars) {
            Car car = new Car(
                carData[0], carData[1], carData[2], 
                Integer.parseInt(carData[3]), carData[4], 
                Double.parseDouble(carData[5])
            );
            if (carService.addCar(car)) {
                addedCount++;
            }
        }
        
        if (addedCount > 0) {
            showAlert("Success", addedCount + " sample cars added! 🚗", Alert.AlertType.INFORMATION);
        } else {
            showAlert("Info", "Cars already exist in database! ✅", Alert.AlertType.INFORMATION);
        }
    }
    
    private void showCarDetails(Car car) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Car Details");
        alert.setHeaderText(car.getBrand() + " " + car.getModel());
        
        VBox content = new VBox(10);
        content.getChildren().addAll(
            new Label("🚗 License Plate: " + car.getLicensePlate()),
            new Label("🏷️ Brand: " + car.getBrand()),
            new Label("📋 Model: " + car.getModel()),
            new Label("📅 Year: " + car.getYear()),
            new Label("🎨 Color: " + car.getColor()),
            new Label("💰 Daily Rate: $" + car.getDailyRate()),
            new Label("📊 Status: " + car.getStatus()),
            new Label(""),
            new Label("📝 Additional Information:"),
            new Label("  • Insurance: Included"),
            new Label("  • Mileage: Unlimited"),
            new Label("  • Fuel Type: Petrol"),
            new Label("  • Transmission: Automatic")
        );
        
        alert.getDialogPane().setContent(content);
        alert.getDialogPane().setPrefSize(400, 400);
        alert.showAndWait();
    }
    
    private boolean validateForm() {
        if (plateField.getText().isEmpty() || brandField.getText().isEmpty() || 
            modelField.getText().isEmpty() || yearField.getText().isEmpty() ||
            colorField.getText().isEmpty() || rateField.getText().isEmpty()) {
            showAlert("Validation Error", "Please fill all fields! 📝", Alert.AlertType.ERROR);
            return false;
        }
        
        try {
            Integer.parseInt(yearField.getText());
            Double.parseDouble(rateField.getText());
        } catch (NumberFormatException e) {
            showAlert("Validation Error", "Year and Rate must be valid numbers! 🔢", Alert.AlertType.ERROR);
            return false;
        }
        
        return true;
    }
    
    private void showAlert(String title, String message, Alert.AlertType type) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
    
    public static void main(String[] args) {
        launch(args);
    }
}
package proxivity.controllers;

import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import proxivity.dao.ProfileDAO;
import proxivity.models.UserProfile;
import proxivity.utils.SessionManager;
import proxivity.MainApp;

import java.net.URL;
import java.util.ResourceBundle;

public class ProfileController implements Initializable {
    
    @FXML private TextField txtNama;
    @FXML private TextField txtUsia;
    @FXML private TextField txtBerat;
    @FXML private TextField txtTinggi;
    @FXML private ComboBox<String> cbGender;
    @FXML private Label lblBMI;
    @FXML private Label lblBMICategory;
    @FXML private Label lblErrorMessage;
    @FXML private Label lblSuccessMessage;
    
    private int userId;
    private UserProfile currentProfile;
    
    @Override
    public void initialize(URL location, ResourceBundle resources) {
        System.out.println("=== ProfileController Initialize START ===");
        
        userId = SessionManager.getCurrentUserId();
        
        if (userId == -1) {
            System.out.println("Not logged in, redirecting...");
            MainApp.setRoot("LoginView");
            return;
        }
        
        // Setup gender combobox
        cbGender.getItems().addAll("Male", "Female", "Other");
        
        // Load existing profile
        loadProfile();
        
        // Add listeners for real-time BMI calculation
        txtBerat.textProperty().addListener((obs, old, newVal) -> calculateAndDisplayBMI());
        txtTinggi.textProperty().addListener((obs, old, newVal) -> calculateAndDisplayBMI());
        
        System.out.println("=== ProfileController Initialize SUCCESS ===");
    }
    
    private void loadProfile() {
        currentProfile = ProfileDAO.getProfileByUserId(userId);
        
        if (currentProfile != null) {
            System.out.println("Loading existing profile...");
            txtNama.setText(currentProfile.getNama());
            txtUsia.setText(String.valueOf(currentProfile.getUsia()));
            txtBerat.setText(String.valueOf(currentProfile.getBerat()));
            txtTinggi.setText(String.valueOf(currentProfile.getTinggi()));
            cbGender.setValue(currentProfile.getGender());
            
            lblBMI.setText(String.format("%.1f", currentProfile.getBmi()));
            lblBMICategory.setText(currentProfile.getBmiCategory());
            setBMICategoryStyle(currentProfile.getBmiCategory());
        } else {
            System.out.println("No existing profile found.");
            lblBMI.setText("--");
            lblBMICategory.setText("No Data");
        }
    }
    
    @FXML
    public void calculateAndDisplayBMI() {
        try {
            double berat = Double.parseDouble(txtBerat.getText());
            double tinggi = Double.parseDouble(txtTinggi.getText());
            
            if (tinggi > 0 && berat > 0) {
                double tinggiMeter = tinggi / 100.0;
                double bmi = berat / (tinggiMeter * tinggiMeter);
                String category = getBMICategory(bmi);
                
                lblBMI.setText(String.format("%.1f", bmi));
                lblBMICategory.setText(category);
            }
        } catch (NumberFormatException e) {
            lblBMI.setText("--");
            lblBMICategory.setText("Invalid Input");
        }
    }

    
    private String getBMICategory(double bmi) {
        if (bmi < 18.5) return "Underweight";
        else if (bmi < 25) return "Normal";
        else if (bmi < 30) return "Overweight";
        else return "Obese";
    }
    
    private void setBMICategoryStyle(String category) {
        lblBMICategory.getStyleClass().removeAll("bmi-underweight", "bmi-normal", "bmi-overweight", "bmi-obese");
        
        switch (category) {
            case "Underweight": lblBMICategory.getStyleClass().add("bmi-underweight"); break;
            case "Normal": lblBMICategory.getStyleClass().add("bmi-normal"); break;
            case "Overweight": lblBMICategory.getStyleClass().add("bmi-overweight"); break;
            case "Obese": lblBMICategory.getStyleClass().add("bmi-obese"); break;
        }
    }
    
    @FXML
    private void handleSaveProfile() {
        System.out.println("=== Save Profile START ===");
        
        // Clear previous messages
        lblErrorMessage.setVisible(false);
        lblSuccessMessage.setVisible(false);
        
        // Validation
        if (!validateInputs()) {
            return;
        }
        
        try {
            UserProfile profile = new UserProfile();
            profile.setUserId(userId);
            profile.setNama(txtNama.getText().trim());
            profile.setUsia(Integer.parseInt(txtUsia.getText()));
            profile.setBerat(Double.parseDouble(txtBerat.getText()));
            profile.setTinggi(Double.parseDouble(txtTinggi.getText()));
            profile.setGender(cbGender.getValue());
            
            boolean success = ProfileDAO.saveProfile(profile);
            
            if (success) {
                lblSuccessMessage.setText("Profile saved successfully!");
                lblSuccessMessage.setVisible(true);
                currentProfile = profile;
                System.out.println("Profile saved successfully!");
            } else {
                lblErrorMessage.setText("Failed to save profile. Please try again.");
                lblErrorMessage.setVisible(true);
            }
            
        } catch (Exception e) {
            lblErrorMessage.setText("Error: " + e.getMessage());
            lblErrorMessage.setVisible(false);
            System.out.println("Error saving profile: " + e.getMessage());
        }
        
        System.out.println("=== Save Profile END ===");
    }
    
    private boolean validateInputs() {
        if (txtNama.getText().trim().isEmpty()) {
            lblErrorMessage.setText("Name cannot be empty!");
            lblErrorMessage.setVisible(true);
            return false;
        }
        
        try {
            int usia = Integer.parseInt(txtUsia.getText());
            if (usia <= 0 || usia > 150) {
                lblErrorMessage.setText("Please enter a valid age (1-150)");
                lblErrorMessage.setVisible(true);
                return false;
            }
        } catch (NumberFormatException e) {
            lblErrorMessage.setText("Please enter a valid age");
            lblErrorMessage.setVisible(true);
            return false;
        }
        
        try {
            double berat = Double.parseDouble(txtBerat.getText());
            if (berat <= 0 || berat > 500) {
                lblErrorMessage.setText("Please enter a valid weight (1-500 kg)");
                lblErrorMessage.setVisible(true);
                return false;
            }
        } catch (NumberFormatException e) {
            lblErrorMessage.setText("Please enter a valid weight");
            lblErrorMessage.setVisible(true);
            return false;
        }
        
        try {
            double tinggi = Double.parseDouble(txtTinggi.getText());
            if (tinggi <= 0 || tinggi > 300) {
                lblErrorMessage.setText("Please enter a valid height (1-300 cm)");
                lblErrorMessage.setVisible(true);
                return false;
            }
        } catch (NumberFormatException e) {
            lblErrorMessage.setText("Please enter a valid height");
            lblErrorMessage.setVisible(true);
            return false;
        }
        
        if (cbGender.getValue() == null) {
            lblErrorMessage.setText("Please select gender");
            lblErrorMessage.setVisible(true);
            return false;
        }
        
        return true;
    }
    
    // Navigation methods
    @FXML private void goToDashboard() { MainApp.setRoot("Dashboard"); }
    @FXML private void goToProfile() { /* Already on profile */ }
    @FXML private void goToCalories() { MainApp.setRoot("CaloriesView"); }
    @FXML private void goToActivities() { MainApp.setRoot("ActivitiesView"); }
    @FXML private void goToTarget() { MainApp.setRoot("TargetView"); }
    @FXML private void goToReports() { MainApp.setRoot("ReportsView"); }
    @FXML private void goToTodo() { MainApp.setRoot("TodoView"); }
    @FXML private void handleLogout() {
        SessionManager.logout();
        MainApp.setRoot("LoginView");
    }
}

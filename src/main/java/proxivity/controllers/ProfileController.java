package proxivity.controllers;

import java.net.URL;
import java.util.ResourceBundle;

import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;
import proxivity.MainApp;
import proxivity.dao.ProfileDAO;
import proxivity.models.UserProfile;
import proxivity.utils.SessionManager;
import proxivity.utils.SidebarHelper;
import proxivity.utils.SidebarHelper.SidebarItem;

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
    @FXML private VBox bmiCard;
    @FXML private VBox sidebar;
    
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
        SidebarHelper.highlightActive(sidebar, SidebarItem.PROFILE);
        SidebarHelper.bindNavigation(
            sidebar,
            this::goToDashboard,
            this::goToProfile,
            this::goToCalories,
            this::goToActivities,
            this::goToTarget,
            this::goToReports,
            this::goToTodo,
            this::handleLogout,
            this::goToChatbot);
        
        cbGender.getItems().addAll("Male", "Female", "Other");
        
        // Load existing profile
        loadProfile();
        
        // REMOVED: Auto-calculation listeners
        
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
            
            // Display BMI
            lblBMI.setText(String.format("%.1f", currentProfile.getBmi()));
            lblBMICategory.setText(currentProfile.getBmiCategory());
            updateBMICardColor(currentProfile.getBmiCategory());
        } else {
            System.out.println("No existing profile found.");
            lblBMI.setText("--");
            lblBMICategory.setText("No Data");
            updateBMICardColor("No Data");
        }
    }
    
    @FXML
    private void handleCalculateBMI() {
        System.out.println("=== Calculate BMI START ===");
        
        lblErrorMessage.setVisible(false);
        
        try {
            double berat = Double.parseDouble(txtBerat.getText());
            double tinggi = Double.parseDouble(txtTinggi.getText());
            
            if (tinggi <= 0 || berat <= 0) {
                lblErrorMessage.setText("Please enter valid height and weight values!");
                lblErrorMessage.setVisible(true);
                return;
            }
            
            double tinggiMeter = tinggi / 100.0;
            double bmi = berat / (tinggiMeter * tinggiMeter);
            String category = getBMICategory(bmi);
            
            lblBMI.setText(String.format("%.1f", bmi));
            lblBMICategory.setText(category);
            updateBMICardColor(category);
            
            System.out.println("BMI calculated: " + bmi + " - " + category);
            
        } catch (NumberFormatException e) {
            lblErrorMessage.setText("Please enter valid numbers for height and weight!");
            lblErrorMessage.setVisible(true);
            lblBMI.setText("--");
            lblBMICategory.setText("Invalid Input");
            updateBMICardColor("No Data");
        }
        
        System.out.println("=== Calculate BMI END ===");
    }
    
    private void updateBMICardColor(String category) {
        // Remove all color classes
        bmiCard.getStyleClass().removeAll(
            "bmi-card-green", 
            "bmi-card-orange", 
            "bmi-card-yellow", 
            "bmi-card-red",
            "bmi-card-gray"
        );
        
        // Add appropriate color based on category
        switch (category) {
            case "Normal":
                bmiCard.getStyleClass().add("bmi-card-green");
                break;
            case "Overweight":
                bmiCard.getStyleClass().add("bmi-card-orange");
                break;
            case "Underweight":
                bmiCard.getStyleClass().add("bmi-card-yellow");
                break;
            case "Obese":
                bmiCard.getStyleClass().add("bmi-card-red");
                break;
            default:
                bmiCard.getStyleClass().add("bmi-card-gray");
                break;
        }
    }
    
    private String getBMICategory(double bmi) {
        if (bmi < 18.5) return "Underweight";
        else if (bmi < 25) return "Normal";
        else if (bmi < 30) return "Overweight";
        else return "Obese";
    }
    
    @FXML
    private void handleSaveProfile() {
        System.out.println("=== Save Profile START ===");
        
        lblErrorMessage.setVisible(false);
        lblSuccessMessage.setVisible(false);
        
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
                
                // Update BMI display after saving
                lblBMI.setText(String.format("%.1f", profile.getBmi()));
                lblBMICategory.setText(profile.getBmiCategory());
                updateBMICardColor(profile.getBmiCategory());
                
                System.out.println("Profile saved successfully!");
            } else {
                lblErrorMessage.setText("Failed to save profile. Please try again.");
                lblErrorMessage.setVisible(true);
            }
            
        } catch (Exception e) {
            lblErrorMessage.setText("Error: " + e.getMessage());
            lblErrorMessage.setVisible(true);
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
    
    @FXML private void goToDashboard() { MainApp.setRoot("Dashboard"); }
    @FXML private void goToProfile() { /* Already on profile */ }
    @FXML private void goToCalories() { MainApp.setRoot("CaloriesView"); }
    @FXML private void goToActivities() { MainApp.setRoot("ActivitiesView"); }
    @FXML private void goToTarget() { MainApp.setRoot("TargetView"); }
    @FXML private void goToReports() { MainApp.setRoot("ReportsView"); }
    @FXML private void goToTodo() { MainApp.setRoot("TodoView"); }
    @FXML private void goToChatbot() {
        try {
            MainApp.setRoot("ChatbotView");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    @FXML private void handleLogout() {
        SessionManager.logout();
        MainApp.setRoot("LoginView");
    }
}

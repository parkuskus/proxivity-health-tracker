package proxivity.models;

public class UserProfile {
    private int idProfil;
    private int userId;
    private String nama;
    private int usia;
    private double berat;  // kg
    private double tinggi; // cm
    private String gender;
    private double bmi;
    private String bmiCategory;
    
    public UserProfile() {}
    
    public UserProfile(int idProfil, int userId, String nama, int usia, 
                      double berat, double tinggi, String gender) {
        this.idProfil = idProfil;
        this.userId = userId;
        this.nama = nama;
        this.usia = usia;
        this.berat = berat;
        this.tinggi = tinggi;
        this.gender = gender;
        calculateBMI();
    }
    
    public void calculateBMI() {
        if (tinggi > 0 && berat > 0) {
            double tinggiMeter = tinggi / 100.0;
            this.bmi = berat / (tinggiMeter * tinggiMeter);
            this.bmiCategory = getBMICategory(this.bmi);
        } else {
            this.bmi = 0;
            this.bmiCategory = "N/A";
        }
    }
    
    private String getBMICategory(double bmi) {
        if (bmi < 18.5) return "Underweight";
        else if (bmi < 25) return "Normal";
        else if (bmi < 30) return "Overweight";
        else return "Obese";
    }
    
    // Getters and Setters
    public int getIdProfil() { return idProfil; }
    public void setIdProfil(int idProfil) { this.idProfil = idProfil; }
    
    public int getUserId() { return userId; }
    public void setUserId(int userId) { this.userId = userId; }
    
    public String getNama() { return nama; }
    public void setNama(String nama) { this.nama = nama; }
    
    public int getUsia() { return usia; }
    public void setUsia(int usia) { this.usia = usia; }
    
    public double getBerat() { return berat; }
    public void setBerat(double berat) { 
        this.berat = berat;
        calculateBMI();
    }
    
    public double getTinggi() { return tinggi; }
    public void setTinggi(double tinggi) { 
        this.tinggi = tinggi;
        calculateBMI();
    }
    
    public String getGender() { return gender; }
    public void setGender(String gender) { this.gender = gender; }
    
    public double getBmi() { return bmi; }
    public String getBmiCategory() { return bmiCategory; }
}

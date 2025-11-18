package proxivity.models;

public class UserProfile {
    private int id;
    private int userId;
    private String nama;
    private int usia;
    private double berat;
    private double tinggi;
    private String gender;
    private double bmi;
    private String bmiCategory;

    // Constructor
    public UserProfile(int id, int userId, String nama, int usia, double berat, 
                       double tinggi, String gender) {
        this.id = id;
        this.userId = userId;
        this.nama = nama;
        this.usia = usia;
        this.berat = berat;
        this.tinggi = tinggi;
        this.gender = gender;
        calculateBMI();
    }

    // Calculate BMI
    private void calculateBMI() {
        if (tinggi > 0 && berat > 0) {
            double tinggiM = tinggi / 100.0;
            this.bmi = berat / (tinggiM * tinggiM);
            this.bmiCategory = classifyBMI(this.bmi);
        }
    }
    
    private String classifyBMI(double bmi) {
        if (bmi < 18.5) return "Underweight";
        else if (bmi < 25.0) return "Normal";
        else if (bmi < 30.0) return "Overweight";
        else return "Obese";
    }

    // Getters
    public int getId() { return id; }
    public int getUserId() { return userId; }
    public String getNama() { return nama; }
    public int getUsia() { return usia; }
    public double getBerat() { return berat; }
    public double getTinggi() { return tinggi; }
    public String getGender() { return gender; }
    public double getBmi() { return bmi; }
    public String getBmiCategory() { return bmiCategory; }

    // Setters
    public void setNama(String nama) { this.nama = nama; }
    public void setUsia(int usia) { this.usia = usia; }
    public void setBerat(double berat) { 
        this.berat = berat;
        calculateBMI();
    }
    public void setTinggi(double tinggi) { 
        this.tinggi = tinggi;
        calculateBMI();
    }
    public void setGender(String gender) { this.gender = gender; }
}

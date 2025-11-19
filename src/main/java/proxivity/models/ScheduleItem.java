package proxivity.models;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;

public class ScheduleItem {
    private int id;
    private int userId;
    private String judul;
    private String deskripsi;
    private LocalDateTime waktuMulai;
    private LocalDateTime waktuSelesai;
    private int prioritas; // 1=low, 2=medium, 3=high
    private int status; // 0=pending, 1=completed
    
    public ScheduleItem(int id, int userId, String judul, String deskripsi,
                       LocalDateTime waktuMulai, LocalDateTime waktuSelesai,
                       int prioritas, int status) {
        this.id = id;
        this.userId = userId;
        this.judul = judul;
        this.deskripsi = deskripsi;
        this.waktuMulai = waktuMulai;
        this.waktuSelesai = waktuSelesai;
        this.prioritas = prioritas;
        this.status = status;
    }
    
    // Calculate duration in minutes
    public long getDurationMinutes() {
        if (waktuMulai != null && waktuSelesai != null) {
            return ChronoUnit.MINUTES.between(waktuMulai, waktuSelesai);
        }
        return 0;
    }
    
    // Check if this item overlaps with another
    public boolean overlapsWith(ScheduleItem other) {
        if (this.waktuSelesai == null || other.waktuSelesai == null) {
            return false;
        }
        return !this.waktuMulai.isAfter(other.waktuSelesai) && 
               !other.waktuMulai.isAfter(this.waktuSelesai);
    }
    
    // Getters and Setters
    public int getId() { return id; }
    public int getUserId() { return userId; }
    public String getJudul() { return judul; }
    public void setJudul(String judul) { this.judul = judul; }
    public String getDeskripsi() { return deskripsi; }
    public void setDeskripsi(String deskripsi) { this.deskripsi = deskripsi; }
    public LocalDateTime getWaktuMulai() { return waktuMulai; }
    public void setWaktuMulai(LocalDateTime waktuMulai) { this.waktuMulai = waktuMulai; }
    public LocalDateTime getWaktuSelesai() { return waktuSelesai; }
    public void setWaktuSelesai(LocalDateTime waktuSelesai) { this.waktuSelesai = waktuSelesai; }
    public int getPrioritas() { return prioritas; }
    public void setPrioritas(int prioritas) { this.prioritas = prioritas; }
    public int getStatus() { return status; }
    public void setStatus(int status) { this.status = status; }
}

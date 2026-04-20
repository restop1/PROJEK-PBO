package perpustakaanpro;

import java.sql.Date;

public class Reservasi {
    private int id;
    private int anggotaId;
    private int bukuId;
    private Date tanggalReservasi;
    private String status;
    
    // Additional fields for display
    private String anggotaNama;
    private String bukuJudul;
    
    // Getters and Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    
    public int getAnggotaId() { return anggotaId; }
    public void setAnggotaId(int anggotaId) { this.anggotaId = anggotaId; }
    
    public int getBukuId() { return bukuId; }
    public void setBukuId(int bukuId) { this.bukuId = bukuId; }
    
    public Date getTanggalReservasi() { return tanggalReservasi; }
    public void setTanggalReservasi(Date tanggalReservasi) { this.tanggalReservasi = tanggalReservasi; }
    
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    
    public String getAnggotaNama() { return anggotaNama; }
    public void setAnggotaNama(String anggotaNama) { this.anggotaNama = anggotaNama; }
    
    public String getBukuJudul() { return bukuJudul; }
    public void setBukuJudul(String bukuJudul) { this.bukuJudul = bukuJudul; }
}
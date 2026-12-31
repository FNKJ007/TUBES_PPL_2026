package model;

import java.sql.Timestamp;
import java.sql.Date;

import util.DendaCalculator;

public class Order {
    private int id;
    private int userId;
    private Timestamp tanggalPinjam;
    private Date tanggalKembali;
    private Date tanggalDikembalikan;
    private String status;
    private double denda;

    // For display purposes
    private String userName;

    public Order() {
    }

    public Order(int userId, Date tanggalKembali) {
        this.userId = userId;
        this.tanggalKembali = tanggalKembali;
        this.status = "dipinjam";
        this.denda = 0;
    }

    // Calculate late fee
    public double hitungDenda() {
        return DendaCalculator.hitungDenda(getHariTerlambat());
    }

    // Check if late
    public boolean isTerlambat() {
        return DendaCalculator.isTerlambat(tanggalKembali, getTanggalCek());
    }

    // Get days late
    public long getHariTerlambat() {
        return DendaCalculator.hitungHariTerlambat(tanggalKembali, getTanggalCek());
    }

    // Actual return date, or today while the book is still borrowed
    private Date getTanggalCek() {
        return tanggalDikembalikan != null ? tanggalDikembalikan : new Date(System.currentTimeMillis());
    }

    // Getters and Setters
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getUserId() {
        return userId;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }

    public Timestamp getTanggalPinjam() {
        return tanggalPinjam;
    }

    public void setTanggalPinjam(Timestamp tanggalPinjam) {
        this.tanggalPinjam = tanggalPinjam;
    }

    public Date getTanggalKembali() {
        return tanggalKembali;
    }

    public void setTanggalKembali(Date tanggalKembali) {
        this.tanggalKembali = tanggalKembali;
    }

    public Date getTanggalDikembalikan() {
        return tanggalDikembalikan;
    }

    public void setTanggalDikembalikan(Date tanggalDikembalikan) {
        this.tanggalDikembalikan = tanggalDikembalikan;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public double getDenda() {
        return denda;
    }

    public void setDenda(double denda) {
        this.denda = denda;
    }

    public String getUserName() {
        return userName;
    }

    public void setUserName(String userName) {
        this.userName = userName;
    }
}

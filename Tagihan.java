package main.java.model;

import javafx.beans.property.DoubleProperty;
import javafx.beans.property.SimpleDoubleProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;
import main.java.controller.CetakTagihan;

public abstract class Tagihan implements CetakTagihan {

    private int id;
    private final StringProperty jenis = new SimpleStringProperty();
    private final StringProperty periode = new SimpleStringProperty();
    private final DoubleProperty jumlah = new SimpleDoubleProperty();
    private final DoubleProperty meterAwal = new SimpleDoubleProperty();
    private final DoubleProperty meterAkhir = new SimpleDoubleProperty();
    private final DoubleProperty harga = new SimpleDoubleProperty();
    private final DoubleProperty pemakaian = new SimpleDoubleProperty();

    private Unit unit;
    private InvoicePembayaran invoicePembayaran;

    public Tagihan(int id, String jenis, String periode, double jumlah) {
        setId(id);
        setJenis(jenis);
        setPeriode(periode);
        setJumlah(jumlah);
    }

    public Tagihan(String jenis, String periode, double jumlah) {
        this(0, jenis, periode, jumlah);
    }

    public Tagihan() {
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public StringProperty jenisProperty() {
        return jenis;
    }

    public String getJenis() {
        return jenis.get();
    }

    public void setJenis(String jenis) {
        this.jenis.set(jenis);
    }

    public StringProperty periodeProperty() {
        return periode;
    }

    @Override
    public String getPeriode() {
        return periode.get();
    }

    public void setPeriode(String periode) {
        this.periode.set(periode);
    }

    public DoubleProperty jumlahProperty() {
        return jumlah;
    }

    public double getJumlah() {
        return jumlah.get();
    }

    public void setJumlah(double jumlah) {
        this.jumlah.set(jumlah);
    }

    public DoubleProperty meterAwalProperty() {
        return meterAwal;
    }

    public double getMeterAwal() {
        return meterAwal.get();
    }

    public void setMeterAwal(double meterAwal) {
        this.meterAwal.set(meterAwal);
    }

    public DoubleProperty meterAkhirProperty() {
        return meterAkhir;
    }

    public double getMeterAkhir() {
        return meterAkhir.get();
    }

    public void setMeterAkhir(double meterAkhir) {
        this.meterAkhir.set(meterAkhir);
    }

    public DoubleProperty hargaProperty() {
        return harga;
    }

    public double getHarga() {
        return harga.get();
    }

    public void setHarga(double harga) {
        this.harga.set(harga);
    }

    public DoubleProperty pemakaianProperty() {
        return pemakaian;
    }

    public double getPemakaian() {
        return pemakaian.get();
    }

    public void setPemakaian(double pemakaian) {
        this.pemakaian.set(pemakaian);
    }

    public Unit getUnit() {
        return unit;
    }

    public void setUnit(Unit unit) {
        this.unit = unit;
    }

    public InvoicePembayaran getInvoicePembayaran() {
        return invoicePembayaran;
    }

    public void setInvoicePembayaran(InvoicePembayaran invoicePembayaran) {
        this.invoicePembayaran = invoicePembayaran;
    }

    public String getInfoUnit() {
        return (unit != null) ? unit.getNoUnit() + " - " + unit.getNama() : "-";
    }

    public double hitungPemakaian() {
        double hasil = getMeterAkhir() - getMeterAwal();
        setPemakaian(hasil);
        return hasil;
    }

    public abstract double hitungTagihan();

    @Override
    public String getNama() {
        return (unit != null) ? unit.getNama() : "-";
    }

    @Override
    public String getNoUnit() {
        return (unit != null) ? unit.getNoUnit() : "-";
    }

    @Override
    public double getTotalTagihan() {
        return hitungTagihan();
    }

    @Override
    public void cetakTagihan() {
        double total = hitungTagihan();
        System.out.println("===== TAGIHAN =====");
        System.out.println("Nama      : " + getNama());
        System.out.println("No Unit   : " + getNoUnit());
        System.out.println("Jenis     : " + getJenis());
        System.out.println("Periode   : " + getPeriode());
        System.out.println("Pemakaian : " + getPemakaian());
        System.out.println("Harga     : Rp " + getHarga());
        System.out.println("Total     : Rp " + total);
    }

    @Override
    public String toString() {
        return "[" + getJenis() + "] " + getNoUnit() + " (" + getPeriode() + ") - Rp " + String.format("%,.0f", hitungTagihan());
    }
}
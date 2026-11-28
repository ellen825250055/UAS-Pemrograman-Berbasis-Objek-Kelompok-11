package main.java.model;

import java.util.ArrayList;
import java.util.List;
import javafx.beans.property.DoubleProperty;
import javafx.beans.property.SimpleDoubleProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;

public class InvoicePembayaran {

    private int id;
    private final StringProperty noInvoice = new SimpleStringProperty();
    private final StringProperty tanggalTerbit = new SimpleStringProperty();
    private final StringProperty tanggalJatuhTempo = new SimpleStringProperty();
    private final StringProperty periode = new SimpleStringProperty();
    private final DoubleProperty totalTagihan = new SimpleDoubleProperty();
    private final DoubleProperty totalTunggakan = new SimpleDoubleProperty();
    private final DoubleProperty totalKeseluruhan = new SimpleDoubleProperty();
    private final StringProperty tanggalPembayaran = new SimpleStringProperty();
    private final DoubleProperty jumlahPembayaran = new SimpleDoubleProperty();
    private final StringProperty metodePembayaran = new SimpleStringProperty();
    private final StringProperty statusPembayaran = new SimpleStringProperty();

    private Unit unit;
    private final List<Tagihan> daftarTagihan = new ArrayList<>();

    public InvoicePembayaran(String noInvoice, String tanggalTerbit, String tanggalJatuhTempo, String periode) {
        setNoInvoice(noInvoice);
        setTanggalTerbit(tanggalTerbit);
        setTanggalJatuhTempo(tanggalJatuhTempo);
        setPeriode(periode);
    }

    public InvoicePembayaran() {
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public StringProperty noInvoiceProperty() {
        return noInvoice;
    }

    public String getNoInvoice() {
        return noInvoice.get();
    }

    public void setNoInvoice(String noInvoice) {
        this.noInvoice.set(noInvoice);
    }

    public StringProperty tanggalTerbitProperty() {
        return tanggalTerbit;
    }

    public String getTanggalTerbit() {
        return tanggalTerbit.get();
    }

    public void setTanggalTerbit(String tanggalTerbit) {
        this.tanggalTerbit.set(tanggalTerbit);
    }

    public StringProperty tanggalJatuhTempoProperty() {
        return tanggalJatuhTempo;
    }

    public String getTanggalJatuhTempo() {
        return tanggalJatuhTempo.get();
    }

    public void setTanggalJatuhTempo(String tanggalJatuhTempo) {
        this.tanggalJatuhTempo.set(tanggalJatuhTempo);
    }

    public StringProperty periodeProperty() {
        return periode;
    }

    public String getPeriode() {
        return periode.get();
    }

    public void setPeriode(String periode) {
        this.periode.set(periode);
    }

    public DoubleProperty totalTagihanProperty() {
        return totalTagihan;
    }

    public double getTotalTagihan() {
        return totalTagihan.get();
    }

    public void setTotalTagihan(double totalTagihan) {
        this.totalTagihan.set(totalTagihan);
    }

    public DoubleProperty totalTunggakanProperty() {
        return totalTunggakan;
    }

    public double getTotalTunggakan() {
        return totalTunggakan.get();
    }

    public void setTotalTunggakan(double totalTunggakan) {
        this.totalTunggakan.set(totalTunggakan);
    }

    public DoubleProperty totalKeseluruhanProperty() {
        return totalKeseluruhan;
    }

    public double getTotalKeseluruhan() {
        return totalKeseluruhan.get();
    }

    public void setTotalKeseluruhan(double totalKeseluruhan) {
        this.totalKeseluruhan.set(totalKeseluruhan);
    }

    public StringProperty tanggalPembayaranProperty() {
        return tanggalPembayaran;
    }

    public String getTanggalPembayaran() {
        return tanggalPembayaran.get();
    }

    public void setTanggalPembayaran(String tanggalPembayaran) {
        this.tanggalPembayaran.set(tanggalPembayaran);
    }

    public DoubleProperty jumlahPembayaranProperty() {
        return jumlahPembayaran;
    }

    public double getJumlahPembayaran() {
        return jumlahPembayaran.get();
    }

    public void setJumlahPembayaran(double jumlahPembayaran) {
        this.jumlahPembayaran.set(jumlahPembayaran);
    }

    public StringProperty metodePembayaranProperty() {
        return metodePembayaran;
    }

    public String getMetodePembayaran() {
        return metodePembayaran.get();
    }

    public void setMetodePembayaran(String metodePembayaran) {
        this.metodePembayaran.set(metodePembayaran);
    }

    public StringProperty statusPembayaranProperty() {
        return statusPembayaran;
    }

    public String getStatusPembayaran() {
        return statusPembayaran.get();
    }

    public void setStatusPembayaran(String statusPembayaran) {
        this.statusPembayaran.set(statusPembayaran);
    }

    public Unit getUnit() {
        return unit;
    }

    public void setUnit(Unit unit) {
        this.unit = unit;
    }

    public String getInfoUnit() {
        return (unit != null) ? unit.getNoUnit() + " - " + unit.getNama() : "-";
    }

    public List<Tagihan> getDaftarTagihan() {
        return daftarTagihan;
    }

    public void addTagihan(Tagihan tagihan) {
        if (tagihan != null && !daftarTagihan.contains(tagihan)) {
            daftarTagihan.add(tagihan);
            tagihan.setInvoicePembayaran(this);
            hitungTotalKeseluruhan();
        }
    }

    public double hitungTotalTagihan() {
        double sum = 0;
        for (Tagihan t : daftarTagihan) {
            if (t != null) {
                sum += t.hitungTagihan();
            }
        }
        setTotalTagihan(sum);
        return sum;
    }

    public double hitungTotalKeseluruhan() {
        double tagihan = hitungTotalTagihan();
        double keseluruhan = tagihan + getTotalTunggakan();
        setTotalKeseluruhan(keseluruhan);
        return keseluruhan;
    }

    public void invoice() {
        hitungTotalKeseluruhan();
        System.out.println("===== INVOICE PEMBAYARAN =====");
        System.out.println("No Invoice       : " + getNoInvoice());
        System.out.println("Unit             : " + getInfoUnit());
        System.out.println("Periode          : " + getPeriode());
        System.out.println("Total Tagihan    : Rp " + getTotalTagihan());
        System.out.println("Total Tunggakan  : Rp " + getTotalTunggakan());
        System.out.println("Total Keseluruhan: Rp " + getTotalKeseluruhan());
        System.out.println("Status           : " + getStatusPembayaran());
    }

    @Override
    public String toString() {
        return getNoInvoice() + " - " + getInfoUnit() + " (" + getStatusPembayaran() + ")";
    }
}
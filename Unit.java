package main.java.model;

import java.util.ArrayList;
import java.util.List;
import javafx.beans.property.IntegerProperty;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;

public class Unit {

    private int id;
    private final StringProperty nama = new SimpleStringProperty();
    private final StringProperty noHP = new SimpleStringProperty();
    private final StringProperty menara = new SimpleStringProperty();
    private final IntegerProperty lantai = new SimpleIntegerProperty();
    private final StringProperty noUnit = new SimpleStringProperty();
    private Admin admin;

    private final List<Tagihan> daftarTagihan = new ArrayList<>();
    private final List<InvoicePembayaran> daftarInvoice = new ArrayList<>();

    public Unit(int id, String nama, String noHP, String menara, int lantai, String noUnit) {
        setId(id);
        setNama(nama);
        setNoHP(noHP);
        setMenara(menara);
        setLantai(lantai);
        setNoUnit(noUnit);
    }

    public Unit(String nama, String noHP, String menara, int lantai, String noUnit) {
        this(0, nama, noHP, menara, lantai, noUnit);
    }

    public Unit() {
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public StringProperty namaProperty() {
        return nama;
    }

    public String getNama() {
        return nama.get();
    }

    public void setNama(String nama) {
        this.nama.set(nama);
    }

    public StringProperty noHPProperty() {
        return noHP;
    }

    public String getNoHP() {
        return noHP.get();
    }

    public void setNoHP(String noHP) {
        this.noHP.set(noHP);
    }

    public StringProperty menaraProperty() {
        return menara;
    }

    public String getMenara() {
        return menara.get();
    }

    public void setMenara(String menara) {
        this.menara.set(menara);
    }

    public IntegerProperty lantaiProperty() {
        return lantai;
    }

    public int getLantai() {
        return lantai.get();
    }

    public void setLantai(int lantai) {
        this.lantai.set(lantai);
    }

    public StringProperty noUnitProperty() {
        return noUnit;
    }

    public String getNoUnit() {
        return noUnit.get();
    }

    public void setNoUnit(String noUnit) {
        this.noUnit.set(noUnit);
    }

    public Admin getAdmin() {
        return admin;
    }

    public void setAdmin(Admin admin) {
        this.admin = admin;
    }

    public void tambahTagihan(Tagihan tagihan) {
        if (tagihan != null && !daftarTagihan.contains(tagihan)) {
            daftarTagihan.add(tagihan);
            tagihan.setUnit(this);
        }
    }

    public List<Tagihan> getDaftarTagihan() {
        return daftarTagihan;
    }

    public void tambahInvoice(InvoicePembayaran invoice) {
        if (invoice != null && !daftarInvoice.contains(invoice)) {
            daftarInvoice.add(invoice);
            invoice.setUnit(this);
        }
    }

    public List<InvoicePembayaran> getDaftarInvoice() {
        return daftarInvoice;
    }

    @Override
    public String toString() {
        return getNoUnit() + " - " + getNama() + " (" + getMenara() + ")";
    }
}
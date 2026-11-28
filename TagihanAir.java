package main.java.model;

import javafx.beans.property.DoubleProperty;
import javafx.beans.property.SimpleDoubleProperty;

public class TagihanAir extends Tagihan {

    private final DoubleProperty hargaPerM3 = new SimpleDoubleProperty();

    public TagihanAir(int id, String periode, double meterAwal, double meterAkhir, double hargaPerM3, Unit unit) {
        super(id, "Air", periode, 0);
        setMeterAwal(meterAwal);
        setMeterAkhir(meterAkhir);
        setHargaPerM3(hargaPerM3);
        setUnit(unit);
        hitungTagihan();
    }

    public TagihanAir(double hargaPerM3) {
        super("Air", "", 0);
        setHargaPerM3(hargaPerM3);
    }

    public TagihanAir() {
        super();
        setJenis("Air");
    }

    public DoubleProperty hargaPerM3Property() {
        return hargaPerM3;
    }

    public double getHargaPerM3() {
        return hargaPerM3.get();
    }

    public void setHargaPerM3(double hargaPerM3) {
        this.hargaPerM3.set(hargaPerM3);
        setHarga(hargaPerM3);
    }

    @Override
    public double hitungTagihan() {
        double pakai = hitungPemakaian();
        setHarga(getHargaPerM3());
        double total = pakai * getHargaPerM3();
        setJumlah(total);
        return total;
    }
}
package main.java.model;

import javafx.beans.property.DoubleProperty;
import javafx.beans.property.SimpleDoubleProperty;

public class TagihanListrik extends Tagihan {

    private final DoubleProperty kva = new SimpleDoubleProperty();

    public TagihanListrik(int id, String periode, double meterAwal, double meterAkhir, double kva, Unit unit) {
        super(id, "Listrik", periode, 0);
        setMeterAwal(meterAwal);
        setMeterAkhir(meterAkhir);
        setKVA(kva);
        setUnit(unit);
        hitungTagihan();
    }

    public TagihanListrik(double kva) {
        super("Listrik", "", 0);
        setKVA(kva);
    }

    public TagihanListrik() {
        super();
        setJenis("Listrik");
    }

    public DoubleProperty kvaProperty() {
        return kva;
    }

    public double getKVA() {
        return kva.get();
    }

    public void setKVA(double kva) {
        this.kva.set(kva);
        setHarga(kva);
    }

    @Override
    public double hitungTagihan() {
        double pakai = hitungPemakaian();
        setHarga(getKVA());
        double total = pakai * getKVA();
        setJumlah(total);
        return total;
    }
}
package main.java.controller;

import java.sql.SQLException;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import main.java.database.TagihanDAO;
import main.java.database.UnitDAO;
import main.java.model.Tagihan;
import main.java.model.TagihanAir;
import main.java.model.TagihanListrik;
import main.java.model.Unit;

public class TagihanTableController {

    @FXML private ComboBox<Unit> unitComboBox;
    @FXML private ComboBox<String> jenisComboBox;
    @FXML private TextField periodeField;
    @FXML private TextField meterAwalField;
    @FXML private TextField meterAkhirField;
    @FXML private Label tarifLabel;
    @FXML private TextField tarifField;
    @FXML private TableView<Tagihan> tagihanTable;
    @FXML private TableColumn<Tagihan, String> unitColumn;
    @FXML private TableColumn<Tagihan, String> lainnyaColumn;

    private final ObservableList<Tagihan> data = FXCollections.observableArrayList();
    private final TagihanDAO tagihanDAO = new TagihanDAO();
    private final UnitDAO unitDAO = new UnitDAO();
    private Tagihan selectedTagihan;

    @FXML
    public void initialize() {
        jenisComboBox.setItems(FXCollections.observableArrayList("Air", "Listrik"));
        jenisComboBox.setValue("Air");

        jenisComboBox.valueProperty().addListener((obs, oldVal, newVal) -> {
            if ("Air".equals(newVal)) {
                tarifLabel.setText("Harga per m³ (Rp):");
                tarifField.setPromptText("Contoh: 5000");
            } else {
                tarifLabel.setText("Tarif / kVA (Rp):");
                tarifField.setPromptText("Contoh: 1500");
            }
        });

        unitColumn.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getInfoUnit()));
        lainnyaColumn.setCellValueFactory(cell -> {
            Tagihan t = cell.getValue();
            if (t instanceof TagihanAir) {
                TagihanAir air = (TagihanAir) t;
                return new SimpleStringProperty("Harga/m³: Rp " + String.format("%,.0f", air.getHargaPerM3()));
            } else if (t instanceof TagihanListrik) {
                TagihanListrik listrik = (TagihanListrik) t;
                return new SimpleStringProperty("kVA: Rp " + String.format("%,.0f", listrik.getKVA()));
            }
            return new SimpleStringProperty("-");
        });

        tagihanTable.setItems(data);
        refreshUnitList();
        loadData();

        tagihanTable.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal != null) {
                selectedTagihan = newVal;
                jenisComboBox.setValue(newVal.getJenis());
                periodeField.setText(newVal.getPeriode());
                meterAwalField.setText(String.valueOf(newVal.getMeterAwal()));
                meterAkhirField.setText(String.valueOf(newVal.getMeterAkhir()));

                if (newVal.getUnit() != null) {
                    for (Unit u : unitComboBox.getItems()) {
                        if (u.getId() == newVal.getUnit().getId()) {
                            unitComboBox.setValue(u);
                            break;
                        }
                    }
                }

                if (newVal instanceof TagihanAir) {
                    TagihanAir air = (TagihanAir) newVal;
                    tarifField.setText(String.valueOf(air.getHargaPerM3()));
                } else if (newVal instanceof TagihanListrik) {
                    TagihanListrik listrik = (TagihanListrik) newVal;
                    tarifField.setText(String.valueOf(listrik.getKVA()));
                }
            }
        });
    }

    @FXML
    public void refreshUnitList() {
        try {
            unitComboBox.setItems(FXCollections.observableArrayList(unitDAO.getAllUnit()));
        } catch (SQLException e) {
            showAlert(Alert.AlertType.ERROR, "Error Load Unit", e.getMessage());
        }
    }

    private void loadData() {
        try {
            data.setAll(tagihanDAO.getAllTagihan());
        } catch (SQLException e) {
            showAlert(Alert.AlertType.ERROR, "Database Error", e.getMessage());
        }
    }

    @FXML
    private void handleSubmit() {
        if (!validateInput()) {
            return;
        }
        try {
            Unit unit = unitComboBox.getValue();
            String jenis = jenisComboBox.getValue();
            String periode = periodeField.getText().trim();
            double awal = Double.parseDouble(meterAwalField.getText().trim());
            double akhir = Double.parseDouble(meterAkhirField.getText().trim());
            double tarif = Double.parseDouble(tarifField.getText().trim());

            Tagihan tagihan;
            if ("Air".equalsIgnoreCase(jenis)) {
                tagihan = new TagihanAir(0, periode, awal, akhir, tarif, unit);
            } else {
                tagihan = new TagihanListrik(0, periode, awal, akhir, tarif, unit);
            }

            tagihanDAO.saveTagihan(tagihan);
            loadData();
            clearForm();
        } catch (SQLException e) {
            showAlert(Alert.AlertType.ERROR, "Gagal Simpan", e.getMessage());
        }
    }

    @FXML
    private void handleUpdate() {
        if (selectedTagihan == null) {
            showAlert(Alert.AlertType.WARNING, "Peringatan", "Pilih data Tagihan di tabel terlebih dahulu!");
            return;
        }
        if (!validateInput()) {
            return;
        }
        try {
            Unit unit = unitComboBox.getValue();
            String jenis = jenisComboBox.getValue();
            String periode = periodeField.getText().trim();
            double awal = Double.parseDouble(meterAwalField.getText().trim());
            double akhir = Double.parseDouble(meterAkhirField.getText().trim());
            double tarif = Double.parseDouble(tarifField.getText().trim());

            Tagihan updated;
            if ("Air".equalsIgnoreCase(jenis)) {
                TagihanAir air = (selectedTagihan instanceof TagihanAir)
                        ? (TagihanAir) selectedTagihan
                        : new TagihanAir();
                air.setId(selectedTagihan.getId());
                air.setJenis("Air");
                air.setPeriode(periode);
                air.setMeterAwal(awal);
                air.setMeterAkhir(akhir);
                air.setHargaPerM3(tarif);
                air.setUnit(unit);
                air.setInvoicePembayaran(selectedTagihan.getInvoicePembayaran());
                air.hitungTagihan();
                updated = air;
            } else {
                TagihanListrik listrik = (selectedTagihan instanceof TagihanListrik)
                        ? (TagihanListrik) selectedTagihan
                        : new TagihanListrik();
                listrik.setId(selectedTagihan.getId());
                listrik.setJenis("Listrik");
                listrik.setPeriode(periode);
                listrik.setMeterAwal(awal);
                listrik.setMeterAkhir(akhir);
                listrik.setKVA(tarif);
                listrik.setUnit(unit);
                listrik.setInvoicePembayaran(selectedTagihan.getInvoicePembayaran());
                listrik.hitungTagihan();
                updated = listrik;
            }

            tagihanDAO.updateTagihan(updated, updated.getId());
            loadData();
            clearForm();
        } catch (SQLException e) {
            showAlert(Alert.AlertType.ERROR, "Gagal Update", e.getMessage());
        }
    }

    @FXML
    private void handleDelete() {
        if (selectedTagihan == null) {
            showAlert(Alert.AlertType.WARNING, "Peringatan", "Pilih data Tagihan yang akan dihapus!");
            return;
        }
        try {
            tagihanDAO.deleteTagihan(selectedTagihan.getId());
            loadData();
            clearForm();
        } catch (SQLException e) {
            showAlert(Alert.AlertType.ERROR, "Gagal Hapus", e.getMessage());
        }
    }

    @FXML
    private void handleClear() {
        clearForm();
    }

    private boolean validateInput() {
        if (unitComboBox.getValue() == null || periodeField.getText().isBlank()
                || meterAwalField.getText().isBlank() || meterAkhirField.getText().isBlank()
                || tarifField.getText().isBlank()) {
            showAlert(Alert.AlertType.WARNING, "Validasi", "Semua field Tagihan wajib diisi!");
            return false;
        }
        try {
            double awal = Double.parseDouble(meterAwalField.getText().trim());
            double akhir = Double.parseDouble(meterAkhirField.getText().trim());
            Double.parseDouble(tarifField.getText().trim());
            if (akhir < awal) {
                showAlert(Alert.AlertType.WARNING, "Validasi", "Meter Akhir tidak boleh lebih kecil dari Meter Awal!");
                return false;
            }
        } catch (NumberFormatException e) {
            showAlert(Alert.AlertType.WARNING, "Validasi", "Meter Awal, Meter Akhir, dan Tarif harus berupa angka!");
            return false;
        }
        return true;
    }

    private void clearForm() {
        selectedTagihan = null;
        periodeField.clear();
        meterAwalField.clear();
        meterAkhirField.clear();
        tarifField.clear();
        tagihanTable.getSelectionModel().clearSelection();
    }

    private void showAlert(Alert.AlertType type, String title, String msg) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(msg);
        alert.showAndWait();
    }
}
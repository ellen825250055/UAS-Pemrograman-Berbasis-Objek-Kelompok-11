package main.java.controller;

import java.sql.SQLException;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import main.java.database.UnitDAO;
import main.java.model.Unit;

public class UnitTableController {
    @FXML private TextField namaField;
    @FXML private TextField noHPField;
    @FXML private ComboBox<String> menaraComboBox;
    @FXML private TextField lantaiField;
    @FXML private TextField noUnitField;
    @FXML private TableView<Unit> unitTable;

    private final ObservableList<Unit> data = FXCollections.observableArrayList();
    private final UnitDAO unitDAO = new UnitDAO();
    private Unit selectedUnit;

    @FXML
    public void initialize() {
        menaraComboBox.setItems(FXCollections.observableArrayList("Tower A", "Tower B", "Tower C", "Tower D"));
        menaraComboBox.setValue("Tower A");

        unitTable.setItems(data);
        loadData();

        unitTable.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal != null) {
                selectedUnit = newVal;
                namaField.setText(newVal.getNama());
                noHPField.setText(newVal.getNoHP());
                menaraComboBox.setValue(newVal.getMenara());
                lantaiField.setText(String.valueOf(newVal.getLantai()));
                noUnitField.setText(newVal.getNoUnit());
            }
        });
    }

    private void loadData() {
        try {
            data.setAll(unitDAO.getAll());
        } catch (SQLException e) {
            showAlert(Alert.AlertType.ERROR, "Database Error", e.getMessage());
        }
    }

    @FXML
    private void handleSubmit() {
        if (!validateInput()) return;
        try {
            Unit unit = new Unit(
                namaField.getText().trim(),
                noHPField.getText().trim(),
                menaraComboBox.getValue(),
                Integer.parseInt(lantaiField.getText().trim()),
                noUnitField.getText().trim()
            );
            unitDAO.insert(unit);
            loadData();
            clearForm();
        } catch (SQLException e) {
            showAlert(Alert.AlertType.ERROR, "Gagal Simpan", e.getMessage());
        }
    }

    @FXML
    private void handleUpdate() {
        if (selectedUnit == null) {
            showAlert(Alert.AlertType.WARNING, "Peringatan", "Pilih baris Unit di tabel terlebih dahulu!");
            return;
        }
        if (!validateInput()) return;
        try {
            selectedUnit.setNama(namaField.getText().trim());
            selectedUnit.setNoHP(noHPField.getText().trim());
            selectedUnit.setMenara(menaraComboBox.getValue());
            selectedUnit.setLantai(Integer.parseInt(lantaiField.getText().trim()));
            selectedUnit.setNoUnit(noUnitField.getText().trim());

            unitDAO.update(selectedUnit);
            loadData();
            clearForm();
        } catch (SQLException e) {
            showAlert(Alert.AlertType.ERROR, "Gagal Update", e.getMessage());
        }
    }

    @FXML
    private void handleDelete() {
        if (selectedUnit == null) {
            showAlert(Alert.AlertType.WARNING, "Peringatan", "Pilih baris Unit yang akan dihapus!");
            return;
        }
        try {
            unitDAO.delete(selectedUnit.getId());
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
        if (namaField.getText().isBlank() || noHPField.getText().isBlank()
                || lantaiField.getText().isBlank() || noUnitField.getText().isBlank()) {
            showAlert(Alert.AlertType.WARNING, "Validasi", "Semua field Unit wajib diisi!");
            return false;
        }
        if (!noHPField.getText().trim().matches("\\d+")) {
            showAlert(Alert.AlertType.WARNING, "Validasi", "No HP harus berupa angka!");
            return false;
        }
        try {
            Integer.parseInt(lantaiField.getText().trim());
        } catch (NumberFormatException e) {
            showAlert(Alert.AlertType.WARNING, "Validasi", "Lantai harus berupa bilangan bulat!");
            return false;
        }
        return true;
    }

    private void clearForm() {
        selectedUnit = null;
        namaField.clear();
        noHPField.clear();
        menaraComboBox.setValue("Tower A");
        lantaiField.clear();
        noUnitField.clear();
        unitTable.getSelectionModel().clearSelection();
    }

    private void showAlert(Alert.AlertType type, String title, String msg) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(msg);
        alert.showAndWait();
    }
}
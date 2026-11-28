package main.java.controller;

import java.awt.Desktop;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.HashSet;
import java.util.Set;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ListChangeListener;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.SelectionMode;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import main.java.database.InvoicePembayaranDAO;
import main.java.database.TagihanDAO;
import main.java.database.UnitDAO;
import main.java.model.InvoicePembayaran;
import main.java.model.Tagihan;
import main.java.model.Unit;

public class InvoicePembayaranTableController {

    @FXML private TextField noInvoiceField;
    @FXML private ComboBox<Unit> unitComboBox;
    @FXML private DatePicker tanggalTerbitPicker;
    @FXML private DatePicker tanggalJatuhTempoPicker;
    @FXML private TextField periodeField;
    @FXML private TextField totalTunggakanField;
    @FXML private DatePicker tanggalPembayaranPicker;
    @FXML private TextField jumlahPembayaranField;
    @FXML private ComboBox<String> metodePembayaranComboBox;
    @FXML private ComboBox<String> statusPembayaranComboBox;

    @FXML private ListView<Tagihan> tagihanListView;
    @FXML private Label totalTagihanLabel;
    @FXML private Label totalKeseluruhanLabel;

    @FXML private TableView<InvoicePembayaran> invoiceTable;
    @FXML private TableColumn<InvoicePembayaran, String> unitColumn;
    @FXML private TableColumn<InvoicePembayaran, String> daftarTagihanColumn;

    private final ObservableList<InvoicePembayaran> data = FXCollections.observableArrayList();
    private final InvoicePembayaranDAO invoiceDAO = new InvoicePembayaranDAO();
    private final UnitDAO unitDAO = new UnitDAO();
    private final TagihanDAO tagihanDAO = new TagihanDAO();
    private InvoicePembayaran selectedInvoice;
    private Set<Integer> pendingTagihanIds = new HashSet<>();

    @FXML
    public void initialize() {
        metodePembayaranComboBox.setItems(FXCollections.observableArrayList(
                "Transfer Bank", "Virtual Account", "QRIS", "Tunai", "-"
        ));
        metodePembayaranComboBox.setValue("Transfer Bank");

        statusPembayaranComboBox.setItems(FXCollections.observableArrayList(
                "Lunas", "Belum Lunas", "Sebagian"
        ));
        statusPembayaranComboBox.setValue("Lunas");

        tanggalTerbitPicker.setValue(LocalDate.now());
        tanggalJatuhTempoPicker.setValue(LocalDate.now().plusDays(14));
        tanggalPembayaranPicker.setValue(LocalDate.now());
        totalTunggakanField.setText("0");
        totalTagihanLabel.setText("Rp 0");
        totalKeseluruhanLabel.setText("Rp 0");

        tagihanListView.getSelectionModel().setSelectionMode(SelectionMode.MULTIPLE);

        unitComboBox.valueProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal != null && newVal.getId() > 0) {
                loadTagihanByUnit(newVal.getId());
            } else {
                tagihanListView.getItems().clear();
            }
            updateTotalPreview();
        });

        tagihanListView.getSelectionModel().getSelectedItems().addListener(
                (ListChangeListener<Tagihan>) c -> updateTotalPreview()
        );
        totalTunggakanField.textProperty().addListener((obs, oldVal, newVal) -> updateTotalPreview());

        unitColumn.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getInfoUnit()));
        daftarTagihanColumn.setCellValueFactory(cell -> {
            StringBuilder sb = new StringBuilder();
            for (Tagihan t : cell.getValue().getDaftarTagihan()) {
                if (t == null) {
                    continue;
                }
                if (!sb.isEmpty()) {
                    sb.append(", ");
                }
                double nominal = getNilaiTagihan(t);
                sb.append(t.getJenis()).append(" (Rp ").append(String.format("%,.0f", nominal)).append(")");
            }
            return new SimpleStringProperty(sb.isEmpty() ? "-" : sb.toString());
        });

        invoiceTable.setItems(data);
        refreshUnitList();
        loadData();

        invoiceTable.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal != null) {
                selectedInvoice = newVal;
                noInvoiceField.setText(newVal.getNoInvoice());
                periodeField.setText(newVal.getPeriode());
                totalTunggakanField.setText(String.valueOf(newVal.getTotalTunggakan()));
                jumlahPembayaranField.setText(String.valueOf(newVal.getJumlahPembayaran()));
                metodePembayaranComboBox.setValue(newVal.getMetodePembayaran());
                statusPembayaranComboBox.setValue(newVal.getStatusPembayaran());

                pendingTagihanIds = new HashSet<>();
                for (Tagihan t : newVal.getDaftarTagihan()) {
                    if (t != null && t.getId() > 0) {
                        pendingTagihanIds.add(t.getId());
                    }
                }

                if (newVal.getUnit() != null) {
                    for (Unit u : unitComboBox.getItems()) {
                        if (u.getId() == newVal.getUnit().getId()) {
                            if (u.equals(unitComboBox.getValue())) {
                                loadTagihanByUnit(u.getId());
                            } else {
                                unitComboBox.setValue(u);
                            }
                            break;
                        }
                    }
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

    private void loadTagihanByUnit(int unitId) {
        try {
            ObservableList<Tagihan> list = FXCollections.observableArrayList(tagihanDAO.getByUnitId(unitId));
            tagihanListView.setItems(list);
            tagihanListView.getSelectionModel().clearSelection();

            if (pendingTagihanIds != null && !pendingTagihanIds.isEmpty()) {
                for (int i = 0; i < list.size(); i++) {
                    Tagihan item = list.get(i);
                    if (item != null && pendingTagihanIds.contains(item.getId())) {
                        tagihanListView.getSelectionModel().select(i);
                    }
                }
                pendingTagihanIds.clear();
            }
        } catch (SQLException e) {
            showAlert(Alert.AlertType.ERROR, "Error Load Tagihan", e.getMessage());
        }
    }

    private double getNilaiTagihan(Tagihan t) {
        if (t == null) {
            return 0;
        }
        double dihitung = t.hitungTagihan();
        if (dihitung > 0) {
            return dihitung;
        }
        return Math.max(0, t.getJumlah());
    }

    private void updateTotalPreview() {
        double sumTagihan = 0;
        for (Tagihan t : tagihanListView.getSelectionModel().getSelectedItems()) {
            sumTagihan += getNilaiTagihan(t);
        }

        double tunggakan = 0;
        try {
            if (totalTunggakanField != null && !totalTunggakanField.getText().isBlank()) {
                tunggakan = Double.parseDouble(totalTunggakanField.getText().trim());
            }
        } catch (NumberFormatException e) {
            tunggakan = 0;
        }

        double keseluruhan = sumTagihan + tunggakan;
        if (totalTagihanLabel != null) {
            totalTagihanLabel.setText("Rp " + String.format("%,.0f", sumTagihan));
        }
        if (totalKeseluruhanLabel != null) {
            totalKeseluruhanLabel.setText("Rp " + String.format("%,.0f", keseluruhan));
        }
        if (jumlahPembayaranField != null) {
            jumlahPembayaranField.setText(String.valueOf((long) keseluruhan));
        }
    }

    private void loadData() {
        try {
            data.setAll(invoiceDAO.getAllInvoice());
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
            InvoicePembayaran inv = buildInvoiceFromForm(new InvoicePembayaran());
            invoiceDAO.saveInvoice(inv);
            loadData();
            clearForm();
        } catch (SQLException e) {
            showAlert(Alert.AlertType.ERROR, "Gagal Simpan Invoice", e.getMessage());
        }
    }

    @FXML
    private void handleUpdate() {
        if (selectedInvoice == null) {
            showAlert(Alert.AlertType.WARNING, "Peringatan", "Pilih baris Invoice di tabel terlebih dahulu!");
            return;
        }
        if (!validateInput()) {
            return;
        }
        try {
            selectedInvoice.getDaftarTagihan().clear();
            buildInvoiceFromForm(selectedInvoice);
            invoiceDAO.updateInvoice(selectedInvoice, selectedInvoice.getId());
            loadData();
            clearForm();
        } catch (SQLException e) {
            showAlert(Alert.AlertType.ERROR, "Gagal Update Invoice", e.getMessage());
        }
    }

    @FXML
    private void handleDelete() {
        if (selectedInvoice == null) {
            showAlert(Alert.AlertType.WARNING, "Peringatan", "Pilih baris Invoice yang akan dihapus!");
            return;
        }
        try {
            invoiceDAO.deleteInvoice(selectedInvoice.getId());
            loadData();
            clearForm();
        } catch (SQLException e) {
            showAlert(Alert.AlertType.ERROR, "Gagal Hapus Invoice", e.getMessage());
        }
    }

    @FXML
    private void handleCetakInvoice() {
        InvoicePembayaran target = selectedInvoice;
        if (target == null) {
            showAlert(Alert.AlertType.WARNING, "Pilih Invoice", "Pilih salah satu baris Invoice di tabel untuk dicetak!");
            return;
        }
        try (InputStream is = getClass().getResourceAsStream("/main/resources/Invoice.html")) {
            if (is == null) {
                showAlert(Alert.AlertType.ERROR, "File Tidak Ditemukan", "Template Invoice.html tidak ditemukan!");
                return;
            }
            String html = new String(is.readAllBytes(), StandardCharsets.UTF_8);

            StringBuilder rowsHtml = new StringBuilder();
            for (Tagihan t : target.getDaftarTagihan()) {
                rowsHtml.append("<tr>")
                        .append("<td>").append(t.getJenis()).append("</td>")
                        .append("<td>").append(t.getPeriode()).append("</td>")
                        .append("<td>").append(t.getMeterAwal()).append(" - ").append(t.getMeterAkhir()).append("</td>")
                        .append("<td>").append(t.getPemakaian()).append("</td>")
                        .append("<td style='text-align:right'>Rp ").append(String.format("%,.0f", t.getHarga())).append("</td>")
                        .append("<td style='text-align:right'>Rp ").append(String.format("%,.0f", getNilaiTagihan(t))).append("</td>")
                        .append("</tr>");
            }

            Unit u = target.getUnit();
            html = html
                    .replace("{{NO_INVOICE}}", safe(target.getNoInvoice()))
                    .replace("{{TGL_TERBIT}}", safe(target.getTanggalTerbit()))
                    .replace("{{TGL_JATUH_TEMPO}}", safe(target.getTanggalJatuhTempo()))
                    .replace("{{PERIODE}}", safe(target.getPeriode()))
                    .replace("{{NAMA_PENGHUNI}}", u != null ? safe(u.getNama()) : "-")
                    .replace("{{NO_UNIT}}", u != null ? safe(u.getNoUnit()) : "-")
                    .replace("{{MENARA_LANTAI}}", u != null ? safe(u.getMenara()) + " / Lt. " + u.getLantai() : "-")
                    .replace("{{NO_HP}}", u != null ? safe(u.getNoHP()) : "-")
                    .replace("{{ITEM_ROWS}}", rowsHtml.toString())
                    .replace("{{TOTAL_TAGIHAN}}", String.format("%,.0f", target.getTotalTagihan()))
                    .replace("{{TOTAL_TUNGGAKAN}}", String.format("%,.0f", target.getTotalTunggakan()))
                    .replace("{{TOTAL_KESELURUHAN}}", String.format("%,.0f", target.getTotalKeseluruhan()))
                    .replace("{{TGL_BAYAR}}", safe(target.getTanggalPembayaran()))
                    .replace("{{JUMLAH_BAYAR}}", String.format("%,.0f", target.getJumlahPembayaran()))
                    .replace("{{METODE_BAYAR}}", safe(target.getMetodePembayaran()))
                    .replace("{{STATUS_BAYAR}}", safe(target.getStatusPembayaran()));

            String safeNoInv = safe(target.getNoInvoice()).replaceAll("[^a-zA-Z0-9_-]", "_");
            Path outputPath = Files.createTempFile("Invoice_" + safeNoInv + "_", ".html");
            Files.writeString(outputPath, html, StandardCharsets.UTF_8);

            if (Desktop.isDesktopSupported() && Desktop.getDesktop().isSupported(Desktop.Action.BROWSE)) {
                Desktop.getDesktop().browse(outputPath.toUri());
            } else {
                showAlert(Alert.AlertType.INFORMATION, "Invoice Tersimpan", "File HTML dibuat di: " + outputPath.toAbsolutePath());
            }
        } catch (IOException e) {
            e.printStackTrace();
            showAlert(Alert.AlertType.ERROR, "Gagal Cetak Invoice", e.getMessage());
        }
    }

    @FXML
    private void handleClear() {
        clearForm();
    }

    private InvoicePembayaran buildInvoiceFromForm(InvoicePembayaran inv) {
        Unit chosenUnit = unitComboBox.getValue();
        if ((chosenUnit == null || chosenUnit.getId() <= 0) && selectedInvoice != null) {
            chosenUnit = selectedInvoice.getUnit();
        }

        inv.setNoInvoice(noInvoiceField.getText().trim());
        inv.setUnit(chosenUnit);
        inv.setTanggalTerbit(tanggalTerbitPicker.getValue() != null ? tanggalTerbitPicker.getValue().toString() : "");
        inv.setTanggalJatuhTempo(tanggalJatuhTempoPicker.getValue() != null ? tanggalJatuhTempoPicker.getValue().toString() : "");
        inv.setPeriode(periodeField.getText().trim());
        inv.setTotalTunggakan(Double.parseDouble(totalTunggakanField.getText().trim()));
        inv.setTanggalPembayaran(tanggalPembayaranPicker.getValue() != null ? tanggalPembayaranPicker.getValue().toString() : "-");
        inv.setJumlahPembayaran(Double.parseDouble(jumlahPembayaranField.getText().trim()));
        inv.setMetodePembayaran(metodePembayaranComboBox.getValue());
        inv.setStatusPembayaran(statusPembayaranComboBox.getValue());

        double sum = 0;
        for (Tagihan t : tagihanListView.getSelectionModel().getSelectedItems()) {
            if (t != null) {
                inv.addTagihan(t);
                sum += getNilaiTagihan(t);
            }
        }
        inv.setTotalTagihan(sum);
        inv.setTotalKeseluruhan(sum + inv.getTotalTunggakan());
        return inv;
    }

    private boolean validateInput() {
        Unit chosenUnit = unitComboBox.getValue();
        if ((chosenUnit == null || chosenUnit.getId() <= 0) && selectedInvoice != null) {
            chosenUnit = selectedInvoice.getUnit();
        }

        if (noInvoiceField.getText().isBlank() || chosenUnit == null || chosenUnit.getId() <= 0
                || periodeField.getText().isBlank() || tagihanListView.getSelectionModel().getSelectedItems().isEmpty()) {
            showAlert(Alert.AlertType.WARNING, "Validasi", "No Invoice, Unit valid, Periode, dan minimal 1 Tagihan wajib dipilih!");
            return false;
        }
        try {
            Double.parseDouble(totalTunggakanField.getText().trim());
            Double.parseDouble(jumlahPembayaranField.getText().trim());
        } catch (NumberFormatException e) {
            showAlert(Alert.AlertType.WARNING, "Validasi", "Tunggakan dan Jumlah Pembayaran harus berupa angka!");
            return false;
        }
        return true;
    }

    private void clearForm() {
        selectedInvoice = null;
        pendingTagihanIds.clear();
        noInvoiceField.clear();
        periodeField.clear();
        totalTunggakanField.setText("0");
        jumlahPembayaranField.clear();
        tagihanListView.getSelectionModel().clearSelection();
        invoiceTable.getSelectionModel().clearSelection();
        totalTagihanLabel.setText("Rp 0");
        totalKeseluruhanLabel.setText("Rp 0");
    }

    private String safe(String val) {
        return (val == null || val.isBlank()) ? "-" : val;
    }

    private void showAlert(Alert.AlertType type, String title, String msg) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(msg);
        alert.showAndWait();
    }
}
package main.java.controller;

import java.sql.SQLException;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import main.java.database.InvoicePembayaranDAO;
import main.java.database.TagihanDAO;
import main.java.database.UnitDAO;

public class DashboardController {

    @FXML private Label totalUnitLabel;
    @FXML private Label totalTagihanLabel;
    @FXML private Label totalInvoiceLabel;

    private final UnitDAO unitDAO = new UnitDAO();
    private final TagihanDAO tagihanDAO = new TagihanDAO();
    private final InvoicePembayaranDAO invoiceDAO = new InvoicePembayaranDAO();

    @FXML
    public void initialize() {
        refreshStats();
    }

    public void refreshStats() {
        try {
            if (totalUnitLabel != null) {
                totalUnitLabel.setText(String.valueOf(unitDAO.getAllUnit().size()));
            }
            if (totalTagihanLabel != null) {
                totalTagihanLabel.setText(String.valueOf(tagihanDAO.getAllTagihan().size()));
            }
            if (totalInvoiceLabel != null) {
                totalInvoiceLabel.setText(String.valueOf(invoiceDAO.getAllInvoice().size()));
            }
        } catch (SQLException e) {
            System.out.println("Gagal memuat statistik dashboard: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
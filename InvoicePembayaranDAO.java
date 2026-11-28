package main.java.database;

import java.sql.Array;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;
import main.java.model.InvoicePembayaran;
import main.java.model.Tagihan;
import main.java.model.TagihanAir;
import main.java.model.Unit;

public class InvoicePembayaranDAO {

    // RETRIEVE Operation
    public List<InvoicePembayaran> getAllInvoice() throws SQLException {
        List<InvoicePembayaran> invoiceList = new ArrayList<>();
        String sql = "SELECT i.\"InvoicePembayaran_id\", i.\"noInvoice\", i.\"tanggalTerbit\", i.\"tanggalJatuhTempo\", "
                   + "i.periode, i.\"totalTagihan\", i.\"totalTunggakan\", i.\"totalKeseluruhan\", "
                   + "i.\"tanggalPembayaran\", i.\"jumlahPembayaran\", i.\"metodePembayaran\", i.\"statusPembayaran\", "
                   + "i.unit_id, i.\"daftarTagihan\", "
                   + "u.nama, u.\"noHP\", u.menara, u.lantai, u.\"noUnit\" "
                   + "FROM public.\"InvoicePembayaran\" i "
                   + "LEFT JOIN public.\"Unit\" u ON i.unit_id = u.unit_id "
                   + "ORDER BY i.\"InvoicePembayaran_id\" ASC";

        try (Connection conn = PostgreSQLConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                invoiceList.add(mapRow(rs));
            }
        }
        return invoiceList;
    }

    public List<InvoicePembayaran> getAll() throws SQLException {
        return getAllInvoice();
    }

    public InvoicePembayaran getInvoiceById(int id) throws SQLException {
        String sql = "SELECT i.\"InvoicePembayaran_id\", i.\"noInvoice\", i.\"tanggalTerbit\", i.\"tanggalJatuhTempo\", "
                   + "i.periode, i.\"totalTagihan\", i.\"totalTunggakan\", i.\"totalKeseluruhan\", "
                   + "i.\"tanggalPembayaran\", i.\"jumlahPembayaran\", i.\"metodePembayaran\", i.\"statusPembayaran\", "
                   + "i.unit_id, i.\"daftarTagihan\", "
                   + "u.nama, u.\"noHP\", u.menara, u.lantai, u.\"noUnit\" "
                   + "FROM public.\"InvoicePembayaran\" i "
                   + "LEFT JOIN public.\"Unit\" u ON i.unit_id = u.unit_id "
                   + "WHERE i.\"InvoicePembayaran_id\" = ?";

        try (Connection conn = PostgreSQLConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, id);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        }
        return null;
    }

    public InvoicePembayaran getById(int id) throws SQLException {
        return getInvoiceById(id);
    }

    // CREATE Operation
    public void saveInvoice(InvoicePembayaran invoice) throws SQLException {
        String query = "INSERT INTO public.\"InvoicePembayaran\" "
                     + "(\"noInvoice\", \"tanggalTerbit\", \"tanggalJatuhTempo\", periode, "
                     + "\"totalTagihan\", \"totalTunggakan\", \"totalKeseluruhan\", "
                     + "\"tanggalPembayaran\", \"jumlahPembayaran\", \"metodePembayaran\", \"statusPembayaran\", "
                     + "unit_id, \"daftarTagihan\") "
                     + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = PostgreSQLConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query, Statement.RETURN_GENERATED_KEYS)) {
            bindInvoiceParameters(conn, pstmt, invoice);
            pstmt.executeUpdate();

            try (ResultSet rs = pstmt.getGeneratedKeys()) {
                if (rs.next()) {
                    invoice.setId(rs.getInt(1));
                }
            }
        }
    }

    public void insert(InvoicePembayaran invoice) throws SQLException {
        saveInvoice(invoice);
    }

    // UPDATE Operation
    public void updateInvoice(InvoicePembayaran invoice, int id) throws SQLException {
        String query = "UPDATE public.\"InvoicePembayaran\" SET "
                     + "\"noInvoice\" = ?, \"tanggalTerbit\" = ?, \"tanggalJatuhTempo\" = ?, periode = ?, "
                     + "\"totalTagihan\" = ?, \"totalTunggakan\" = ?, \"totalKeseluruhan\" = ?, "
                     + "\"tanggalPembayaran\" = ?, \"jumlahPembayaran\" = ?, \"metodePembayaran\" = ?, \"statusPembayaran\" = ?, "
                     + "unit_id = ?, \"daftarTagihan\" = ? "
                     + "WHERE \"InvoicePembayaran_id\" = ?";

        try (Connection conn = PostgreSQLConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {
            bindInvoiceParameters(conn, pstmt, invoice);
            pstmt.setInt(14, id);
            pstmt.executeUpdate();
        }
    }

    public void update(InvoicePembayaran invoice) throws SQLException {
        updateInvoice(invoice, invoice.getId());
    }

    // DELETE Operation
    public void deleteInvoice(int id) throws SQLException {
        String sql = "DELETE FROM public.\"InvoicePembayaran\" WHERE \"InvoicePembayaran_id\" = ?";
        try (Connection conn = PostgreSQLConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, id);
            pstmt.executeUpdate();
        }
    }

    public void delete(int id) throws SQLException {
        deleteInvoice(id);
    }

    private void bindInvoiceParameters(Connection conn, PreparedStatement pstmt, InvoicePembayaran invoice)
            throws SQLException {
        Array sqlArray = buildTagihanArray(conn, invoice);

        pstmt.setString(1, invoice.getNoInvoice());
        pstmt.setString(2, invoice.getTanggalTerbit());
        pstmt.setString(3, invoice.getTanggalJatuhTempo());
        pstmt.setString(4, invoice.getPeriode());
        pstmt.setDouble(5, invoice.getTotalTagihan());
        pstmt.setDouble(6, invoice.getTotalTunggakan());
        pstmt.setDouble(7, invoice.getTotalKeseluruhan());

        if (invoice.getTanggalPembayaran() != null) {
            pstmt.setString(8, invoice.getTanggalPembayaran());
        } else {
            pstmt.setNull(8, Types.VARCHAR);
        }

        pstmt.setDouble(9, invoice.getJumlahPembayaran());
        pstmt.setString(10, invoice.getMetodePembayaran() != null ? invoice.getMetodePembayaran() : "");
        pstmt.setString(11, invoice.getStatusPembayaran() != null ? invoice.getStatusPembayaran() : "Belum Lunas");

        if (invoice.getUnit() != null && invoice.getUnit().getId() > 0) {
            pstmt.setInt(12, invoice.getUnit().getId());
        } else {
            pstmt.setNull(12, Types.INTEGER);
        }

        pstmt.setArray(13, sqlArray);
    }

    private Array buildTagihanArray(Connection conn, InvoicePembayaran invoice) throws SQLException {
        ArrayList<Integer> tagihanIds = new ArrayList<>();
        if (invoice.getDaftarTagihan() != null) {
            for (Tagihan t : invoice.getDaftarTagihan()) {
                if (t != null && t.getId() > 0) {
                    tagihanIds.add(t.getId());
                }
            }
        }
        return conn.createArrayOf("integer", tagihanIds.toArray(new Integer[0]));
    }

    private InvoicePembayaran mapRow(ResultSet rs) throws SQLException {
        InvoicePembayaran inv = new InvoicePembayaran();
        inv.setId(rs.getInt("InvoicePembayaran_id"));
        inv.setNoInvoice(rs.getString("noInvoice"));
        inv.setTanggalTerbit(rs.getString("tanggalTerbit"));
        inv.setTanggalJatuhTempo(rs.getString("tanggalJatuhTempo"));
        inv.setPeriode(rs.getString("periode"));
        inv.setTotalTagihan(rs.getDouble("totalTagihan"));
        inv.setTotalTunggakan(rs.getDouble("totalTunggakan"));
        inv.setTotalKeseluruhan(rs.getDouble("totalKeseluruhan"));
        inv.setTanggalPembayaran(rs.getString("tanggalPembayaran"));
        inv.setJumlahPembayaran(rs.getDouble("jumlahPembayaran"));
        inv.setMetodePembayaran(rs.getString("metodePembayaran"));
        inv.setStatusPembayaran(rs.getString("statusPembayaran"));

        int unitId = rs.getInt("unit_id");
        if (!rs.wasNull() && unitId > 0) {
            Unit u = new Unit();
            u.setId(unitId);
            u.setNama(rs.getString("nama"));
            u.setNoHP(rs.getString("noHP"));
            u.setMenara(rs.getString("menara"));
            u.setLantai(rs.getInt("lantai"));
            u.setNoUnit(rs.getString("noUnit"));
            inv.setUnit(u);
        }

        Array sqlArray = rs.getArray("daftarTagihan");
        if (sqlArray != null) {
            Object rawArray = sqlArray.getArray();
            if (rawArray instanceof Object[]) {
                TagihanDAO tagihanDAO = new TagihanDAO();
                for (Object item : (Object[]) rawArray) {
                    if (item instanceof Integer && (Integer) item > 0) {
                        int tagihanId = (Integer) item;
                        Tagihan detail = tagihanDAO.getById(tagihanId);
                        if (detail != null) {
                            inv.getDaftarTagihan().add(detail);
                        } else {
                            TagihanAir fallback = new TagihanAir();
                            fallback.setId(tagihanId);
                            inv.getDaftarTagihan().add(fallback);
                        }
                    }
                }
            }
        }

        return inv;
    }
}
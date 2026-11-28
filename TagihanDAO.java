package main.java.database;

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
import main.java.model.TagihanListrik;
import main.java.model.Unit;

public class TagihanDAO {

    private static final String SELECT_BASE_SQL =
            "SELECT t.tagihan_id, t.jenis, t.periode, t.jumlah, t.\"meterAwal\", t.\"meterAkhir\", "
            + "t.harga, t.pemakaian, t.unit_id, t.invoice_id, "
            + "ta.\"hargaperM3\", tl.kva, "
            + "u.nama, u.\"noHP\", u.menara, u.lantai, u.\"noUnit\" "
            + "FROM public.\"Tagihan\" t "
            + "LEFT JOIN public.\"TagihanAir\" ta ON t.tagihan_id = ta.\"tagihanAir_id\" "
            + "LEFT JOIN public.\"TagihanListrik\" tl ON t.tagihan_id = tl.\"tagihanListrik_id\" "
            + "LEFT JOIN public.\"Unit\" u ON t.unit_id = u.unit_id ";

    // RETRIEVE Operation
    public List<Tagihan> getAllTagihan() throws SQLException {
        List<Tagihan> tagihanList = new ArrayList<>();
        String sql = SELECT_BASE_SQL + "ORDER BY t.tagihan_id ASC";

        try (Connection conn = PostgreSQLConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                tagihanList.add(mapRow(rs));
            }
        }
        return tagihanList;
    }

    public List<Tagihan> getAll() throws SQLException {
        return getAllTagihan();
    }

    public List<Tagihan> getByUnitId(int unitId) throws SQLException {
        List<Tagihan> tagihanList = new ArrayList<>();
        String sql = SELECT_BASE_SQL + "WHERE t.unit_id = ? ORDER BY t.tagihan_id ASC";

        try (Connection conn = PostgreSQLConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, unitId);
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    tagihanList.add(mapRow(rs));
                }
            }
        }
        return tagihanList;
    }

    public Tagihan getTagihanById(int id) throws SQLException {
        String sql = SELECT_BASE_SQL + "WHERE t.tagihan_id = ?";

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

    public Tagihan getById(int id) throws SQLException {
        return getTagihanById(id);
    }

    // CREATE Operation
    public void saveTagihan(Tagihan tagihan) throws SQLException {
        String query = "INSERT INTO public.\"Tagihan\" (jenis, periode, jumlah, \"meterAwal\", \"meterAkhir\", harga, pemakaian, unit_id, invoice_id) "
                     + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?) RETURNING tagihan_id";

        try (Connection conn = PostgreSQLConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {
            bindTagihanParameters(pstmt, tagihan);

            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    int generatedId = rs.getInt(1);
                    tagihan.setId(generatedId);
                    if (generatedId > 0) {
                        saveDetailJenis(conn, tagihan, generatedId);
                    }
                }
            }
        }
    }

    public void insert(Tagihan tagihan) throws SQLException {
        saveTagihan(tagihan);
    }

    // UPDATE Operation
    public void updateTagihan(Tagihan tagihan, int id) throws SQLException {
        String query = "UPDATE public.\"Tagihan\" SET jenis = ?, periode = ?, jumlah = ?, \"meterAwal\" = ?, \"meterAkhir\" = ?, "
                     + "harga = ?, pemakaian = ?, unit_id = ?, invoice_id = ? WHERE tagihan_id = ?";

        try (Connection conn = PostgreSQLConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {
            bindTagihanParameters(pstmt, tagihan);
            pstmt.setInt(10, id);
            pstmt.executeUpdate();

            deleteDetailJenis(conn, id);
            saveDetailJenis(conn, tagihan, id);
        }
    }

    public void update(Tagihan tagihan) throws SQLException {
        updateTagihan(tagihan, tagihan.getId());
    }

    // DELETE Operation
    public void deleteTagihan(int id) throws SQLException {
        String sqlTagihan = "DELETE FROM public.\"Tagihan\" WHERE tagihan_id = ?";

        try (Connection conn = PostgreSQLConnection.getConnection()) {
            deleteDetailJenis(conn, id);
            try (PreparedStatement stmt = conn.prepareStatement(sqlTagihan)) {
                stmt.setInt(1, id);
                stmt.executeUpdate();
            }
        }
    }

    public void delete(int id) throws SQLException {
        deleteTagihan(id);
    }

    private void bindTagihanParameters(PreparedStatement pstmt, Tagihan tagihan) throws SQLException {
        pstmt.setString(1, tagihan.getJenis());
        pstmt.setString(2, tagihan.getPeriode());
        pstmt.setDouble(3, tagihan.getJumlah());
        pstmt.setDouble(4, tagihan.getMeterAwal());
        pstmt.setDouble(5, tagihan.getMeterAkhir());
        pstmt.setDouble(6, tagihan.getHarga());
        pstmt.setDouble(7, tagihan.getPemakaian());

        if (tagihan.getUnit() != null && tagihan.getUnit().getId() > 0) {
            pstmt.setInt(8, tagihan.getUnit().getId());
        } else {
            pstmt.setNull(8, Types.INTEGER);
        }

        if (tagihan.getInvoicePembayaran() != null && tagihan.getInvoicePembayaran().getId() > 0) {
            pstmt.setInt(9, tagihan.getInvoicePembayaran().getId());
        } else {
            pstmt.setNull(9, Types.INTEGER);
        }
    }

    private void saveDetailJenis(Connection conn, Tagihan tagihan, int tagihanId) throws SQLException {
        if (tagihan instanceof TagihanAir || "Air".equalsIgnoreCase(tagihan.getJenis())) {
            double hargaPerM3 = (tagihan instanceof TagihanAir)
                    ? ((TagihanAir) tagihan).getHargaPerM3()
                    : tagihan.getHarga();
            String sqlAir = "INSERT INTO public.\"TagihanAir\" (\"tagihanAir_id\", \"hargaperM3\") "
                          + "OVERRIDING SYSTEM VALUE VALUES (?, ?)";
            try (PreparedStatement pstmt = conn.prepareStatement(sqlAir)) {
                pstmt.setInt(1, tagihanId);
                pstmt.setDouble(2, hargaPerM3);
                pstmt.executeUpdate();
            }
        } else if (tagihan instanceof TagihanListrik || "Listrik".equalsIgnoreCase(tagihan.getJenis())) {
            double kva = (tagihan instanceof TagihanListrik)
                    ? ((TagihanListrik) tagihan).getKVA()
                    : tagihan.getHarga();
            String sqlListrik = "INSERT INTO public.\"TagihanListrik\" (\"tagihanListrik_id\", kva) "
                              + "OVERRIDING SYSTEM VALUE VALUES (?, ?)";
            try (PreparedStatement pstmt = conn.prepareStatement(sqlListrik)) {
                pstmt.setInt(1, tagihanId);
                pstmt.setDouble(2, kva);
                pstmt.executeUpdate();
            }
        }
    }

    private void deleteDetailJenis(Connection conn, int tagihanId) throws SQLException {
        String sqlAir = "DELETE FROM public.\"TagihanAir\" WHERE \"tagihanAir_id\" = ?";
        String sqlListrik = "DELETE FROM public.\"TagihanListrik\" WHERE \"tagihanListrik_id\" = ?";

        try (PreparedStatement stmt1 = conn.prepareStatement(sqlAir)) {
            stmt1.setInt(1, tagihanId);
            stmt1.executeUpdate();
        }
        try (PreparedStatement stmt2 = conn.prepareStatement(sqlListrik)) {
            stmt2.setInt(1, tagihanId);
            stmt2.executeUpdate();
        }
    }

    private Tagihan mapRow(ResultSet rs) throws SQLException {
        String jenis = rs.getString("jenis");
        Tagihan t;

        if ("Listrik".equalsIgnoreCase(jenis)) {
            TagihanListrik tl = new TagihanListrik();
            double kva = rs.getDouble("kva");
            if (!rs.wasNull()) {
                tl.setKVA(kva);
            }
            t = tl;
        } else {
            TagihanAir ta = new TagihanAir();
            double hargaPerM3 = rs.getDouble("hargaperM3");
            if (!rs.wasNull()) {
                ta.setHargaPerM3(hargaPerM3);
            }
            t = ta;
        }

        t.setId(rs.getInt("tagihan_id"));
        t.setJenis(jenis);
        t.setPeriode(rs.getString("periode"));
        t.setJumlah(rs.getDouble("jumlah"));
        t.setMeterAwal(rs.getDouble("meterAwal"));
        t.setMeterAkhir(rs.getDouble("meterAkhir"));
        t.setHarga(rs.getDouble("harga"));
        t.setPemakaian(rs.getDouble("pemakaian"));

        int unitId = rs.getInt("unit_id");
        if (!rs.wasNull() && unitId > 0) {
            Unit u = new Unit();
            u.setId(unitId);
            u.setNama(rs.getString("nama"));
            u.setNoHP(rs.getString("noHP"));
            u.setMenara(rs.getString("menara"));
            u.setLantai(rs.getInt("lantai"));
            u.setNoUnit(rs.getString("noUnit"));
            t.setUnit(u);
        }

        int invId = rs.getInt("invoice_id");
        if (!rs.wasNull() && invId > 0) {
            InvoicePembayaran inv = new InvoicePembayaran();
            inv.setId(invId);
            t.setInvoicePembayaran(inv);
        }

        return t;
    }
}
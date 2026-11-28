package main.java.database;

import java.sql.Array;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import main.java.model.Unit;

public class UnitDAO {

    private static final String SELECT_BASE_SQL =
            "SELECT unit_id, nama, \"noHP\", menara, lantai, \"noUnit\", \"daftarTagihan\", \"daftarInvoice\" "
            + "FROM public.\"Unit\" ";

    // RETRIEVE Operation
    public List<Unit> getAllUnit() throws SQLException {
        List<Unit> unitList = new ArrayList<>();
        String sql = SELECT_BASE_SQL + "ORDER BY unit_id ASC";

        try (Connection conn = PostgreSQLConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                unitList.add(mapRow(rs));
            }
        }
        return unitList;
    }

    public List<Unit> getAll() throws SQLException {
        return getAllUnit();
    }

    public Unit getUnitById(int id) throws SQLException {
        String sql = SELECT_BASE_SQL + "WHERE unit_id = ?";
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

    public Unit getById(int id) throws SQLException {
        return getUnitById(id);
    }

    // CREATE Operation
    public void saveUnit(Unit unit) throws SQLException {
        String query = "INSERT INTO public.\"Unit\" (nama, \"noHP\", menara, lantai, \"noUnit\", \"daftarTagihan\", \"daftarInvoice\") "
                     + "VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = PostgreSQLConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query, Statement.RETURN_GENERATED_KEYS)) {
            Array emptyTagihan = conn.createArrayOf("integer", new Integer[0]);
            Array emptyInvoice = conn.createArrayOf("integer", new Integer[0]);

            bindUnitFields(pstmt, unit);
            pstmt.setArray(6, emptyTagihan);
            pstmt.setArray(7, emptyInvoice);
            pstmt.executeUpdate();

            try (ResultSet rs = pstmt.getGeneratedKeys()) {
                if (rs.next()) {
                    unit.setId(rs.getInt(1));
                }
            }
        }
    }

    public void insert(Unit unit) throws SQLException {
        saveUnit(unit);
    }

    // UPDATE Operation
    public void updateUnit(Unit unit) throws SQLException {
        String query = "UPDATE public.\"Unit\" SET nama = ?, \"noHP\" = ?, menara = ?, lantai = ?, \"noUnit\" = ? "
                     + "WHERE unit_id = ?";
        try (Connection conn = PostgreSQLConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {
            bindUnitFields(pstmt, unit);
            pstmt.setInt(6, unit.getId());
            pstmt.executeUpdate();
        }
    }

    public void update(Unit unit) throws SQLException {
        updateUnit(unit);
    }

    // DELETE Operation
    public void deleteUnit(int id) throws SQLException {
        String sql = "DELETE FROM public.\"Unit\" WHERE unit_id = ?";
        try (Connection conn = PostgreSQLConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, id);
            pstmt.executeUpdate();
        }
    }

    public void delete(int id) throws SQLException {
        deleteUnit(id);
    }

    private void bindUnitFields(PreparedStatement pstmt, Unit unit) throws SQLException {
        pstmt.setString(1, unit.getNama());
        pstmt.setString(2, unit.getNoHP());
        pstmt.setString(3, unit.getMenara());
        pstmt.setInt(4, unit.getLantai());
        pstmt.setString(5, unit.getNoUnit());
    }

    private Unit mapRow(ResultSet rs) throws SQLException {
        Unit unit = new Unit();
        unit.setId(rs.getInt("unit_id"));
        unit.setNama(rs.getString("nama"));
        unit.setNoHP(rs.getString("noHP"));
        unit.setMenara(rs.getString("menara"));
        unit.setLantai(rs.getInt("lantai"));
        unit.setNoUnit(rs.getString("noUnit"));
        return unit;
    }
}
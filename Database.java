package helpdesk.data;

import helpdesk.model.*;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/** SQLite storage for technicians and tickets (INSERT, SELECT, UPDATE, DELETE). Records persist between runs. */
public class Database {
    private final String url;
    private Connection conn;

    public Database(String fileName) { this.url = "jdbc:sqlite:" + fileName; }

    public void connect() throws SQLException, ClassNotFoundException {
        Class.forName("org.sqlite.JDBC");
        conn = DriverManager.getConnection(url);
        try (Statement st = conn.createStatement()) {
            st.execute("CREATE TABLE IF NOT EXISTS technicians (id TEXT PRIMARY KEY, name TEXT NOT NULL, "
                    + "specialty TEXT NOT NULL, active INTEGER NOT NULL)");
            st.execute("CREATE TABLE IF NOT EXISTS tickets (id TEXT PRIMARY KEY, requester TEXT NOT NULL, "
                    + "department TEXT NOT NULL, contact TEXT NOT NULL, title TEXT NOT NULL, description TEXT NOT NULL, "
                    + "category TEXT NOT NULL, priority TEXT NOT NULL, status TEXT NOT NULL, technician_id TEXT, "
                    + "on_site INTEGER NOT NULL, created_at TEXT NOT NULL, updated_at TEXT NOT NULL, "
                    + "resolved_at TEXT, notes TEXT)");
        }
    }

    public void close() {
        try { if (conn != null) conn.close(); } catch (SQLException ignored) { }
    }

    // ---------- technicians ----------
    public List<Technician> loadTechnicians() throws SQLException {
        List<Technician> list = new ArrayList<>();
        try (Statement st = conn.createStatement(); ResultSet rs = st.executeQuery("SELECT * FROM technicians ORDER BY id")) {
            while (rs.next()) {
                list.add(new Technician(rs.getString("id"), rs.getString("name"),
                        Category.valueOf(rs.getString("specialty")), rs.getInt("active") == 1));
            }
        }
        return list;
    }

    public void insertTechnician(Technician t) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement("INSERT INTO technicians VALUES (?,?,?,?)")) {
            ps.setString(1, t.getId());
            ps.setString(2, t.getName());
            ps.setString(3, t.getSpecialty().name());
            ps.setInt(4, t.isActive() ? 1 : 0);
            ps.executeUpdate();
        }
    }

    public void updateTechnician(Technician t) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement("UPDATE technicians SET name=?, specialty=?, active=? WHERE id=?")) {
            ps.setString(1, t.getName());
            ps.setString(2, t.getSpecialty().name());
            ps.setInt(3, t.isActive() ? 1 : 0);
            ps.setString(4, t.getId());
            ps.executeUpdate();
        }
    }

    public void deleteTechnician(String id) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement("DELETE FROM technicians WHERE id=?")) {
            ps.setString(1, id);
            ps.executeUpdate();
        }
    }

    // ---------- tickets ----------
    public List<Ticket> loadTickets() throws SQLException {
        List<Ticket> list = new ArrayList<>();
        try (Statement st = conn.createStatement(); ResultSet rs = st.executeQuery("SELECT * FROM tickets ORDER BY id")) {
            while (rs.next()) {
                String resolved = rs.getString("resolved_at");
                list.add(new Ticket(rs.getString("id"), rs.getString("requester"), rs.getString("department"),
                        rs.getString("contact"), rs.getString("title"), rs.getString("description"),
                        Category.valueOf(rs.getString("category")), Priority.valueOf(rs.getString("priority")),
                        Status.valueOf(rs.getString("status")), rs.getString("technician_id"),
                        rs.getInt("on_site") == 1, LocalDateTime.parse(rs.getString("created_at")),
                        LocalDateTime.parse(rs.getString("updated_at")),
                        resolved == null ? null : LocalDateTime.parse(resolved), rs.getString("notes")));
            }
        }
        return list;
    }

    public void insertTicket(Ticket t) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement("INSERT INTO tickets VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?,?)")) {
            ps.setString(1, t.getId());
            ps.setString(2, t.getRequesterName());
            ps.setString(3, t.getDepartment());
            ps.setString(4, t.getContact());
            ps.setString(5, t.getTitle());
            ps.setString(6, t.getDescription());
            ps.setString(7, t.getCategory().name());
            ps.setString(8, t.getPriority().name());
            ps.setString(9, t.getStatus().name());
            ps.setString(10, t.getTechnicianId());
            ps.setInt(11, t.isOnSite() ? 1 : 0);
            ps.setString(12, t.getCreatedAt().toString());
            ps.setString(13, t.getUpdatedAt().toString());
            ps.setString(14, t.getResolvedAt() == null ? null : t.getResolvedAt().toString());
            ps.setString(15, t.getNotes());
            ps.executeUpdate();
        }
    }

    public void updateTicket(Ticket t) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement("UPDATE tickets SET requester=?, department=?, contact=?, "
                + "title=?, description=?, category=?, priority=?, status=?, technician_id=?, on_site=?, "
                + "updated_at=?, resolved_at=?, notes=? WHERE id=?")) {
            ps.setString(1, t.getRequesterName());
            ps.setString(2, t.getDepartment());
            ps.setString(3, t.getContact());
            ps.setString(4, t.getTitle());
            ps.setString(5, t.getDescription());
            ps.setString(6, t.getCategory().name());
            ps.setString(7, t.getPriority().name());
            ps.setString(8, t.getStatus().name());
            ps.setString(9, t.getTechnicianId());
            ps.setInt(10, t.isOnSite() ? 1 : 0);
            ps.setString(11, t.getUpdatedAt().toString());
            ps.setString(12, t.getResolvedAt() == null ? null : t.getResolvedAt().toString());
            ps.setString(13, t.getNotes());
            ps.setString(14, t.getId());
            ps.executeUpdate();
        }
    }

    public void deleteTicket(String id) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement("DELETE FROM tickets WHERE id=?")) {
            ps.setString(1, id);
            ps.executeUpdate();
        }
    }
}

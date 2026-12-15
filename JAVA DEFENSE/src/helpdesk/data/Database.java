
package helpdesk.data;

import helpdesk.model.*;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;


public class Database {

    private final String url;
    private Connection conn;

    // CHANGE THESE TO YOUR MYSQL LOGIN DETAILS
    private final String username = "root";
    private final String password = "123456";

    public Database(String databaseName) {
        this.url = "jdbc:mysql://localhost:3306/" + databaseName
                + "?useSSL=false&serverTimezone=Asia/Manila";
    }

    public void connect() throws SQLException, ClassNotFoundException {

        Class.forName("com.mysql.cj.jdbc.Driver");

        conn = DriverManager.getConnection(url, username, password);

        try (Statement st = conn.createStatement()) {

            st.execute("CREATE TABLE IF NOT EXISTS technicians ("
                    + "id VARCHAR(20) PRIMARY KEY, "
                    + "name VARCHAR(100) NOT NULL, "
                    + "specialty VARCHAR(50) NOT NULL, "
                    + "active TINYINT NOT NULL)");

            st.execute("CREATE TABLE IF NOT EXISTS tickets ("
                    + "id VARCHAR(20) PRIMARY KEY, "
                    + "requester VARCHAR(100) NOT NULL, "
                    + "department VARCHAR(100) NOT NULL, "
                    + "contact VARCHAR(100) NOT NULL, "
                    + "title VARCHAR(150) NOT NULL, "
                    + "description TEXT NOT NULL, "
                    + "category VARCHAR(50) NOT NULL, "
                    + "priority VARCHAR(30) NOT NULL, "
                    + "status VARCHAR(30) NOT NULL, "
                    + "technician_id VARCHAR(20), "
                    + "on_site TINYINT NOT NULL, "
                    + "created_at VARCHAR(30) NOT NULL, "
                    + "updated_at VARCHAR(30) NOT NULL, "
                    + "resolved_at VARCHAR(30), "
                    + "notes TEXT)");

        }
    }

    public void close() {
        try {
            if (conn != null) conn.close();
        } catch (SQLException ignored) {
        }
    }

    

    public List<Technician> loadTechnicians() throws SQLException {

        List<Technician> list = new ArrayList<>();

        try (Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(
                     "SELECT * FROM technicians ORDER BY id")) {

            while (rs.next()) {
                list.add(new Technician(
                        rs.getString("id"),
                        rs.getString("name"),
                        Category.valueOf(rs.getString("specialty")),
                        rs.getInt("active") == 1
                ));
            }
        }

        return list;
    }

    public void insertTechnician(Technician t) throws SQLException {

        try (PreparedStatement ps = conn.prepareStatement(
                "INSERT INTO technicians VALUES (?,?,?,?)")) {

            ps.setString(1, t.getId());
            ps.setString(2, t.getName());
            ps.setString(3, t.getSpecialty().name());
            ps.setInt(4, t.isActive() ? 1 : 0);

            ps.executeUpdate();
        }
    }

    public void updateTechnician(Technician t) throws SQLException {

        try (PreparedStatement ps = conn.prepareStatement(
                "UPDATE technicians SET name=?, specialty=?, active=? WHERE id=?")) {

            ps.setString(1, t.getName());
            ps.setString(2, t.getSpecialty().name());
            ps.setInt(3, t.isActive() ? 1 : 0);
            ps.setString(4, t.getId());

            ps.executeUpdate();
        }
    }

    public void deleteTechnician(String id) throws SQLException {

        try (PreparedStatement ps = conn.prepareStatement(
                "DELETE FROM technicians WHERE id=?")) {

            ps.setString(1, id);
            ps.executeUpdate();
        }
    }

    

    public List<Ticket> loadTickets() throws SQLException {

        List<Ticket> list = new ArrayList<>();

        try (Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(
                     "SELECT * FROM tickets ORDER BY id")) {

            while (rs.next()) {

                String resolved = rs.getString("resolved_at");

                list.add(new Ticket(
                        rs.getString("id"),
                        rs.getString("requester"),
                        rs.getString("department"),
                        rs.getString("contact"),
                        rs.getString("title"),
                        rs.getString("description"),
                        Category.valueOf(rs.getString("category")),
                        Priority.valueOf(rs.getString("priority")),
                        Status.valueOf(rs.getString("status")),
                        rs.getString("technician_id"),
                        rs.getInt("on_site") == 1,
                        LocalDateTime.parse(rs.getString("created_at")),
                        LocalDateTime.parse(rs.getString("updated_at")),
                        resolved == null ? null : LocalDateTime.parse(resolved),
                        rs.getString("notes")
                ));
            }
        }

        return list;
    }

   public void insertTicket(Ticket t) throws SQLException {

    String sql = "INSERT INTO tickets ("
            + "id, requester, department, contact, title, description, "
            + "category, priority, status, technician_id, on_site, "
            + "created_at, updated_at, resolved_at, notes, is_deleted"
            + ") VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?)";

    try (PreparedStatement ps = conn.prepareStatement(sql)) {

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
        ps.setString(14, t.getResolvedAt() == null
                ? null : t.getResolvedAt().toString());
        ps.setString(15, t.getNotes());
        ps.setInt(16, 0);

        ps.executeUpdate();
    }
}

    public void updateTicket(Ticket t) throws SQLException {

        try (PreparedStatement ps = conn.prepareStatement(
                "UPDATE tickets SET requester=?, department=?, contact=?, "
                + "title=?, description=?, category=?, priority=?, status=?, "
                + "technician_id=?, on_site=?, updated_at=?, resolved_at=?, "
                + "notes=? WHERE id=?")) {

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
            ps.setString(12, t.getResolvedAt() == null
                    ? null : t.getResolvedAt().toString());
            ps.setString(13, t.getNotes());
            ps.setString(14, t.getId());

            ps.executeUpdate();
        }
    }

    public void deleteTicket(String id) throws SQLException {

        try (PreparedStatement ps = conn.prepareStatement(
                "DELETE FROM tickets WHERE id=?")) {

            ps.setString(1, id);
            ps.executeUpdate();
        }
    }
}

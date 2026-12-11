package com.helpdesk.dao;

import com.helpdesk.database.DatabaseConnection;
import com.helpdesk.model.Ticket;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class TicketDAO {
    public void createTableIfNeeded() throws SQLException {
        String sql = "CREATE TABLE IF NOT EXISTS tickets (ticket_id INT AUTO_INCREMENT PRIMARY KEY, requester_name VARCHAR(100) NOT NULL, issue_description TEXT NOT NULL, category VARCHAR(50) NOT NULL, priority VARCHAR(20) NOT NULL, technician VARCHAR(100), status VARCHAR(30) NOT NULL DEFAULT 'Open', resolution_notes TEXT, created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP)";
        try (Connection c = DatabaseConnection.getConnection(); Statement s = c.createStatement()) { s.execute(sql); }
    }

    public List<Ticket> findAll(String search, String status) throws SQLException {
        List<Ticket> tickets = new ArrayList<>();
        String sql = "SELECT * FROM tickets WHERE (? = '' OR CAST(ticket_id AS CHAR) LIKE ? OR requester_name LIKE ? OR issue_description LIKE ? OR category LIKE ? OR technician LIKE ?) AND (? = 'All' OR status = ?) ORDER BY ticket_id DESC";
        try (Connection c = DatabaseConnection.getConnection(); PreparedStatement p = c.prepareStatement(sql)) {
            String term = "%" + search + "%";
            p.setString(1, search); p.setString(2, term); p.setString(3, term); p.setString(4, term);
            p.setString(5, term); p.setString(6, term); p.setString(7, status); p.setString(8, status);
            try (ResultSet r = p.executeQuery()) { while (r.next()) tickets.add(map(r)); }
        }
        return tickets;
    }

    public void insert(Ticket t) throws SQLException {
        String sql = "INSERT INTO tickets (requester_name, issue_description, category, priority, technician, status, resolution_notes) VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (Connection c = DatabaseConnection.getConnection(); PreparedStatement p = c.prepareStatement(sql)) {
            bind(p, t); p.executeUpdate();
        }
    }

    public void update(Ticket t) throws SQLException {
        String sql = "UPDATE tickets SET requester_name=?, issue_description=?, category=?, priority=?, technician=?, status=?, resolution_notes=? WHERE ticket_id=?";
        try (Connection c = DatabaseConnection.getConnection(); PreparedStatement p = c.prepareStatement(sql)) {
            bind(p, t); p.setInt(8, t.getTicketId());
            if (p.executeUpdate() == 0) throw new SQLException("Ticket was not found.");
        }
    }

    public void delete(int id) throws SQLException {
        try (Connection c = DatabaseConnection.getConnection(); PreparedStatement p = c.prepareStatement("DELETE FROM tickets WHERE ticket_id=?")) {
            p.setInt(1, id); if (p.executeUpdate() == 0) throw new SQLException("Ticket was not found.");
        }
    }

    public int countByStatus(String status) throws SQLException {
        String sql = status.equals("All") ? "SELECT COUNT(*) FROM tickets" : "SELECT COUNT(*) FROM tickets WHERE status=?";
        try (Connection c = DatabaseConnection.getConnection(); PreparedStatement p = c.prepareStatement(sql)) {
            if (!status.equals("All")) p.setString(1, status);
            try (ResultSet r = p.executeQuery()) { r.next(); return r.getInt(1); }
        }
    }

    private void bind(PreparedStatement p, Ticket t) throws SQLException {
        p.setString(1, t.getRequesterName()); p.setString(2, t.getIssueDescription()); p.setString(3, t.getCategory());
        p.setString(4, t.getPriority()); p.setString(5, t.getTechnician()); p.setString(6, t.getStatus()); p.setString(7, t.getResolutionNotes());
    }

    private Ticket map(ResultSet r) throws SQLException {
        return new Ticket(r.getInt("ticket_id"), r.getString("requester_name"), r.getString("issue_description"),
                r.getString("category"), r.getString("priority"), r.getString("technician"), r.getString("status"),
                r.getString("resolution_notes"), r.getTimestamp("created_at"));
    }
}

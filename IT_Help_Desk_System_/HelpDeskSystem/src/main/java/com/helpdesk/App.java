package com.helpdesk;

import com.helpdesk.dao.TicketDAO;
import com.helpdesk.database.DatabaseConnection;
import com.helpdesk.gui.DashboardFrame;
import javax.swing.*;
import java.sql.Connection;

public class App {
    public static void main(String[] args) {
        try (Connection connection = DatabaseConnection.getConnection()) {
            new TicketDAO().createTableIfNeeded();
            System.out.println("Connected to database: " + connection.getCatalog());
        } catch (Exception e) {
            JOptionPane.showMessageDialog(null,
                    "Cannot connect to MySQL.\n\n" + e.getMessage() + "\n\nCheck database.properties and make sure MySQL service is running.",
                    "Database Connection Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        SwingUtilities.invokeLater(() -> new DashboardFrame().setVisible(true));
    }
}

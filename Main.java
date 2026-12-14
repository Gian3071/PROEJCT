package helpdesk;

import helpdesk.data.Database;
import helpdesk.data.SampleData;
import helpdesk.service.TicketManager;
import helpdesk.service.ValidationException;
import helpdesk.ui.MainFrame;
import helpdesk.ui.Ui;
import java.sql.SQLException;
import javax.swing.*;

/** Program entry point. Connects to SQLite (falls back to memory-only if the driver is missing). */
public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            Ui.setupLookAndFeel();

            Database db = new Database("helpdesk.db");
            String note;
            try {
                db.connect();
                note = "Storage: SQLite database (helpdesk.db) - records are saved automatically.";
            } catch (ClassNotFoundException | SQLException e) {
                db = null;
                note = "Storage: MEMORY ONLY (SQLite driver not found) - records are lost when the app closes.";
                Ui.warn(null, "Could not open the SQLite database:\n" + e.getMessage()
                        + "\n\nAdd lib/sqlite-jdbc.jar to the classpath to enable saving.\nThe app will run in memory-only mode.");
            }
            TicketManager mgr = new TicketManager(db);
            try {
                mgr.loadFromDatabase();
                if (mgr.getTickets().isEmpty() && mgr.getTechnicians().isEmpty()) SampleData.load(mgr);
            } catch (ValidationException e) {
                Ui.error(null, "Startup problem: " + e.getMessage());
            }
            new MainFrame(mgr, note).setVisible(true);
        });
    }
}

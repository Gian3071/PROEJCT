package com.helpdesk.service;

import com.helpdesk.dao.TicketDAO;
import com.helpdesk.model.Ticket;
import java.sql.SQLException;
import java.util.List;

public class TicketService {
    private final TicketDAO dao;
    public TicketService(TicketDAO dao) { this.dao = dao; }
    public List<Ticket> getTickets(String search, String status) throws SQLException { return dao.findAll(search.trim(), status); }
    public void addTicket(Ticket ticket) throws SQLException { validate(ticket); dao.insert(ticket); }
    public void updateTicket(Ticket ticket) throws SQLException { validate(ticket); dao.update(ticket); }
    public void deleteTicket(int id) throws SQLException { if (id <= 0) throw new IllegalArgumentException("Select a valid ticket."); dao.delete(id); }
    public int count(String status) throws SQLException { return dao.countByStatus(status); }
    private void validate(Ticket t) {
        if (t.getRequesterName().isBlank() || t.getIssueDescription().isBlank()) throw new IllegalArgumentException("Requester name and issue description are required.");
        if (t.getCategory().isBlank() || t.getPriority().isBlank() || t.getStatus().isBlank()) throw new IllegalArgumentException("Select a category, priority, and status.");
        if (t.getStatus().equals("Resolved") && t.getResolutionNotes().isBlank()) throw new IllegalArgumentException("Please enter resolution notes for a resolved ticket.");
    }
}

package helpdesk.model;

/** Kinds of IT issues a ticket can be filed under. */
public enum Category {
    HARDWARE("Hardware"), SOFTWARE("Software"), NETWORK("Network"),
    ACCOUNT_ACCESS("Account / Access"), EMAIL("Email"), PRINTER("Printer"), OTHER("Other");

    private final String label;

    Category(String label) { this.label = label; }

    @Override
    public String toString() { return label; }
}

package helpdesk.model;

/** A support technician who can be assigned to tickets. */
public class Technician {
    private final String id;
    private String name;
    private Category specialty;
    private boolean active;

    public Technician(String id, String name, Category specialty, boolean active) {
        this.id = id;
        this.name = name;
        this.specialty = specialty;
        this.active = active;
    }

    public String getId() { return id; }
    public String getName() { return name; }
    public Category getSpecialty() { return specialty; }
    public boolean isActive() { return active; }

    public void setName(String name) { this.name = name; }
    public void setSpecialty(Category specialty) { this.specialty = specialty; }
    public void setActive(boolean active) { this.active = active; }

    @Override
    public String toString() { return id + " - " + name + " (" + specialty + ")"; }
}

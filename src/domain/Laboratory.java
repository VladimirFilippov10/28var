package domain;



public class Laboratory {
    private String laboratoryId;
    private String name;
    private String location;
    private String manager;
    private String contactEmail;

    public Laboratory(String laboratoryId, String name, String location, String manager, String contactEmail) {
        this.laboratoryId = laboratoryId;
        this.name = name;
        this.location = location;
        this.manager = manager;
        this.contactEmail = contactEmail;
    }

    public String getLaboratoryId() { return laboratoryId; }
    public String getName() { return name; }
    public String getLocation() { return location; }
    public String getManager() { return manager; }
    public String getContactEmail() { return contactEmail; }

    @Override
    public String toString() {
        return String.format("Лаб. [%s] '%s' (%s), рук.: %s, email: %s",
                laboratoryId, name, location, manager, contactEmail);
    }
}
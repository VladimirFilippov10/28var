package domain;



public class Supplier {
    private String supplierId;
    private String name;
    private String contactPerson;
    private String phone;
    private String email;

    public Supplier(String supplierId, String name, String contactPerson, String phone, String email) {
        this.supplierId = supplierId;
        this.name = name;
        this.contactPerson = contactPerson;
        this.phone = phone;
        this.email = email;
    }

    public String getSupplierId() { return supplierId; }
    public String getName() { return name; }
    public String getContactPerson() { return contactPerson; }
    public String getPhone() { return phone; }
    public String getEmail() { return email; }

    @Override
    public String toString() {
        return String.format("Поставщик [%s] '%s' (%s, %s)", supplierId, name, contactPerson, email);
    }
}
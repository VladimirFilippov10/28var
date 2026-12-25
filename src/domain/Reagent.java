package domain;



public abstract class Reagent implements Searchable, Reportable, Cloneable {
    private String reagentId;
    private String name;
    private double quantity;
    private String unit;
    private String expirationDate;
    private String storageLocation;
    public Reagent(String reagentId, String name, double quantity, String unit, String expirationDate, String storageLocation) {
        this.reagentId = reagentId;
        this.name = name;
        this.quantity = quantity;
        this.unit = unit;
        this.expirationDate = expirationDate;
        this.storageLocation = storageLocation;
    }
    public abstract String getStorageRequirements();
    public abstract String getKind();
    public String getInfo() {
        return String.format("ID: %s; Название: %s; Кол-во: %.2f %s; Срок: %s; Хранение: %s",
                reagentId, name, quantity, unit, expirationDate, storageLocation);
    }
    public void println() {
        System.out.println("Inf Class: " + getInfo());
    }
    @Override
    protected Object clone() throws CloneNotSupportedException {
        return super.clone();
    }
    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        Reagent other = (Reagent) obj;
        return Double.compare(other.quantity, quantity) == 0
                && java.util.Objects.equals(reagentId, other.reagentId)
                && java.util.Objects.equals(name, other.name)
                && java.util.Objects.equals(unit, other.unit)
                && java.util.Objects.equals(expirationDate, other.expirationDate)
                && java.util.Objects.equals(storageLocation, other.storageLocation);
    }
    @Override
    public int hashCode() {
        return java.util.Objects.hash(reagentId, name, quantity, unit, expirationDate, storageLocation);
    }
    @Override
    public String toString() {
        return getInfo();
    }
    @Override
    public boolean matches(String keyword) {
        if (keyword == null) return false;
        String k = keyword.toLowerCase();
        return (reagentId != null && reagentId.toLowerCase().contains(k))
                || (name != null && name.toLowerCase().contains(k))
                || (storageLocation != null && storageLocation.toLowerCase().contains(k));
    }
    @Override
    public String generateReport() {
        return "Отчёт по реактиву\n" + getInfo() + "\n" + "Требования к хранению: " + getStorageRequirements() + "\n";
    }
    public String getReagentId() { return reagentId; }
    public String getName() { return name; }
    public double getQuantity() { return quantity; }
    public String getUnit() { return unit; }
    public String getExpirationDate() { return expirationDate; }
    public String getStorageLocation() { return storageLocation; }
    public void setReagentId(String reagentId) { this.reagentId = reagentId; }
    public void setName(String name) { this.name = name; }
    public void setQuantity(double quantity) { this.quantity = quantity; }
    public void setUnit(String unit) { this.unit = unit; }
    public void setExpirationDate(String expirationDate) { this.expirationDate = expirationDate; }
    public void setStorageLocation(String storageLocation) { this.storageLocation = storageLocation; }
}

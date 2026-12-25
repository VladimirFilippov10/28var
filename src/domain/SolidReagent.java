package domain;



public class SolidReagent extends Reagent {
    private String granularity;
    private String hazardClass;
    public SolidReagent(String reagentId, String name, double quantity, String unit, String expirationDate, String storageLocation, String granularity, String hazardClass) {
        super(reagentId, name, quantity, unit, expirationDate, storageLocation);
        this.granularity = granularity;
        this.hazardClass = hazardClass;
    }
    @Override
    public String getKind() { return "Твёрдое"; }
    @Override
    public String getStorageRequirements() {
        return "Сухое место, класс опасности: " + hazardClass;
    }
    @Override
    public String getInfo() {
        return super.getInfo() + "; Измельчение: " + granularity + "; Класс: " + hazardClass;
    }
    @Override
    public boolean equals(Object obj) {
        if (!super.equals(obj)) return false;
        SolidReagent other = (SolidReagent) obj;
        return java.util.Objects.equals(granularity, other.granularity)
                && java.util.Objects.equals(hazardClass, other.hazardClass);
    }
    @Override
    public int hashCode() {
        return java.util.Objects.hash(super.hashCode(), granularity, hazardClass);
    }
    public String getGranularity() { return granularity; }
    public String getHazardClass() { return hazardClass; }
    public void setGranularity(String granularity) { this.granularity = granularity; }
    public void setHazardClass(String hazardClass) { this.hazardClass = hazardClass; }
}

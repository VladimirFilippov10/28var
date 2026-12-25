package domain;



public class GasReagent extends Reagent {
    private double pressure;
    private String containerType;
    public GasReagent(String reagentId, String name, double quantity, String unit, String expirationDate, String storageLocation, double pressure, String containerType) {
        super(reagentId, name, quantity, unit, expirationDate, storageLocation);
        this.pressure = pressure;
        this.containerType = containerType;
    }
    @Override
    public String getKind() { return "Газ"; }
    @Override
    public String getStorageRequirements() {
        return "Вентилируемое помещение, давление: " + pressure + " атм, " + containerType;
    }
    @Override
    public String getInfo() {
        return super.getInfo() + String.format("; Давление: %.2f атм; Контейнер: %s", pressure, containerType);
    }
    @Override
    public boolean equals(Object obj) {
        if (!super.equals(obj)) return false;
        GasReagent other = (GasReagent) obj;
        return Double.compare(other.pressure, pressure) == 0
                && java.util.Objects.equals(containerType, other.containerType);
    }
    @Override
    public int hashCode() {
        return java.util.Objects.hash(super.hashCode(), pressure, containerType);
    }
    public double getPressure() { return pressure; }
    public String getContainerType() { return containerType; }
    public void setPressure(double pressure) { this.pressure = pressure; }
    public void setContainerType(String containerType) { this.containerType = containerType; }
}

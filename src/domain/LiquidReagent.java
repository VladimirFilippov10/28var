package domain;



public class LiquidReagent extends Reagent {
    private double viscosity;
    private boolean flammable;
    public LiquidReagent(String reagentId, String name, double quantity, String unit, String expirationDate, String storageLocation, double viscosity, boolean flammable) {
        super(reagentId, name, quantity, unit, expirationDate, storageLocation);
        this.viscosity = viscosity;
        this.flammable = flammable;
    }
    @Override
    public String getKind() { return "Жидкость"; }
    @Override
    public String getStorageRequirements() {
        return "Герметичная тара, избегать нагрева" + (flammable ? " (ОГНЕОПАСНО!)" : "");
    }
    @Override
    public String getInfo() {
        return super.getInfo() + String.format("; Вязкость: %.2f; Воспламеняемый: %b", viscosity, flammable);
    }
    @Override
    public boolean equals(Object obj) {
        if (!super.equals(obj)) return false;
        LiquidReagent other = (LiquidReagent) obj;
        return Double.compare(other.viscosity, viscosity) == 0 && other.flammable == flammable;
    }
    @Override
    public int hashCode() {
        return java.util.Objects.hash(super.hashCode(), viscosity, flammable);
    }
    public double getViscosity() { return viscosity; }
    public boolean isFlammable() { return flammable; }
    public void setViscosity(double viscosity) { this.viscosity = viscosity; }
    public void setFlammable(boolean flammable) { this.flammable = flammable; }
}

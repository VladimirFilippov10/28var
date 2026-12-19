package infrastructure;
import domain.*;
import domain.port.LabDataStore;
import java.util.List;
public class InMemoryDataStore implements LabDataStore {
    private final List<Reagent> reagents;
    private final List<Experiment> experiments;
    private final List<Test> tests;
    private final List<Laboratory> laboratories;
    private final List<Supplier> suppliers;
    private final List<Inventory> inventories;
    public InMemoryDataStore(List<Reagent> reagents, List<Experiment> experiments, List<Test> tests,
                             List<Laboratory> laboratories, List<Supplier> suppliers, List<Inventory> inventories) {
        this.reagents = reagents;
        this.experiments = experiments;
        this.tests = tests;
        this.laboratories = laboratories;
        this.suppliers = suppliers;
        this.inventories = inventories;
    }
    public List<Reagent> reagents() { return reagents; }
    public List<Experiment> experiments() { return experiments; }
    public List<Test> tests() { return tests; }
    public List<Laboratory> laboratories() { return laboratories; }
    public List<Supplier> suppliers() { return suppliers; }
    public List<Inventory> inventories() { return inventories; }
}

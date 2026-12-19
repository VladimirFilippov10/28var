package domain.port;
import domain.*;
import java.util.List;
import java.util.Optional;
public interface LabDataStore {
    List<Reagent> reagents();
    List<Experiment> experiments();
    List<Test> tests();
    List<Laboratory> laboratories();
    List<Supplier> suppliers();
    List<Inventory> inventories();
    default Optional<Laboratory> labById(String id) {
        return laboratories().stream().filter(l -> l.getLaboratoryId().equals(id)).findFirst();
    }
    default Optional<Experiment> experimentById(String id) {
        return experiments().stream().filter(e -> e.getExperimentId().equals(id)).findFirst();
    }
}

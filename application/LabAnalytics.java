package application;
import domain.*;
import domain.port.LabDataStore;
import java.time.*;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.stream.Collectors;
public class LabAnalytics {
    private final LabDataStore store;
    public LabAnalytics(LabDataStore store) { this.store = store; }

    public static class TestDetail {
        public final String testId;
        public final String reagentId;
        public final double quantityUsed;
        public final List<String> experimentNames;
        public TestDetail(String testId, String reagentId, double quantityUsed, List<String> experimentNames) {
            this.testId = testId; this.reagentId = reagentId;
            this.quantityUsed = quantityUsed; this.experimentNames = experimentNames;
        }
    }

    public Map<String,Integer> reagentCountPerExperiment() {
        return store.experiments().stream().collect(Collectors.toMap(Experiment::getExperimentId, e -> e.getUsedReagentIds().size()));
    }
    public long totalReagentsUsed() {
        return store.experiments().stream().mapToLong(e -> e.getUsedReagentIds().size()).sum();
    }
    public List<Reagent> expiringWithin(int days) {
        LocalDate today = LocalDate.now();
        return store.reagents().stream().filter(r -> {
            try {
                long d = ChronoUnit.DAYS.between(today, LocalDate.parse(r.getExpirationDate()));
                return d >= 0 && d <= days;
            } catch (Exception e) { return false; }
        }).collect(Collectors.toList());
    }
    public Set<String> labIdsUsing(List<String> reagentIds) {
        return store.experiments().stream()
            .filter(e -> e.getUsedReagentIds().stream().anyMatch(reagentIds::contains))
            .map(Experiment::getLaboratoryId).collect(Collectors.toSet());
    }
    public Map<String,Double> avgUsedPerReagentLastYear() {
        LocalDateTime yearAgo = LocalDateTime.now().minusYears(1);
        Set<String> recent = store.experiments().stream()
            .filter(e -> e.getStartDate() != null && e.getStartDate().isAfter(yearAgo))
            .map(Experiment::getExperimentId).collect(Collectors.toSet());
        return store.tests().stream().filter(t -> recent.contains(t.getExperimentId()))
            .collect(Collectors.groupingBy(Test::getReagentId, Collectors.averagingDouble(Test::getQuantityUsed)));
    }
    public Map<String,Long> experimentsByStatus() {
        return store.experiments().stream().collect(Collectors.groupingBy(Experiment::getStatus, Collectors.counting()));
    }
    public Map<String,LongSummaryStatistics> labUsageStats() {
        return store.experiments().stream().collect(Collectors.groupingBy(
            Experiment::getLaboratoryId, Collectors.summarizingLong(e -> e.getUsedReagentIds().size())));
    }
    public List<Laboratory> labsAffectedByLowStock(double threshold) {
        Set<String> low = store.reagents().stream().filter(r -> r.getQuantity() < threshold)
            .map(Reagent::getReagentId).collect(Collectors.toSet());
        Set<String> labIds = store.experiments().stream()
            .filter(e -> e.getUsedReagentIds().stream().anyMatch(low::contains))
            .map(Experiment::getLaboratoryId).collect(Collectors.toSet());
        return store.laboratories().stream().filter(l -> labIds.contains(l.getLaboratoryId())).collect(Collectors.toList());
    }
    public Map<String,Map<String,Long>> supplyCountBySupplierAndReagent() {
        return store.inventories().stream().collect(Collectors.groupingBy(
            Inventory::getSupplierId, Collectors.groupingBy(Inventory::getReagentId, Collectors.counting())));
    }
    public Map<String,Double> totalSupplyBySupplier() {
        return store.inventories().stream().collect(Collectors.groupingBy(
            Inventory::getSupplierId, Collectors.summingDouble(Inventory::getTotalSum)));
    }
    public List<TestDetail> testDetails() {
        return store.tests().stream().map(t -> new TestDetail(t.getTestId(), t.getReagentId(), t.getQuantityUsed(),
            store.experiments().stream().filter(e -> e.getExperimentId().equals(t.getExperimentId()))
                .map(Experiment::getName).collect(Collectors.toList()))).collect(Collectors.toList());
    }
    public Map<String,Long> countByKind() {
        return store.reagents().stream().collect(Collectors.groupingBy(Reagent::getKind, Collectors.counting()));
    }
    public Map<String,Double> quantityByKind() {
        return store.reagents().stream().collect(Collectors.groupingBy(Reagent::getKind, Collectors.summingDouble(Reagent::getQuantity)));
    }
    public List<Experiment> topExperiments(int n) {
        return store.experiments().stream()
            .sorted(Comparator.comparingInt((Experiment e) -> e.getUsedReagentIds().size()).reversed())
            .limit(n).collect(Collectors.toList());
    }
}

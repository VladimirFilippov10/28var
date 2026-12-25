package application;

import domain.*;
import infrastructure.DataManager;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.stream.Collectors;

public class LabService {
    private List<Reagent> reagents = new ArrayList<>();
    private List<Experiment> experiments = new ArrayList<>();
    private List<Laboratory> laboratories = new ArrayList<>();
    private List<Test> tests = new ArrayList<>();
    private List<Supplier> suppliers = new ArrayList<>();
    private List<Inventory> inventories = new ArrayList<>();

    public LabService() { loadData(); }

    public void loadData() {
        reagents = DataManager.loadReagents();
        experiments = DataManager.loadExperiments();
        laboratories = DataManager.loadLaboratories();
        tests = DataManager.loadTests();
        suppliers = DataManager.loadSuppliers();
        inventories = DataManager.loadInventories();
        if (reagents.isEmpty()) initSampleData();
    }

    public void saveAll() {
        DataManager.saveReagents(reagents);
        DataManager.saveExperiments(experiments);
        DataManager.saveLaboratories(laboratories);
        DataManager.saveTests(tests);
        DataManager.saveSuppliers(suppliers);
        DataManager.saveInventories(inventories);
    }

    public List<Reagent> getReagents() { return reagents; }
    public List<Experiment> getExperiments() { return experiments; }
    public List<Laboratory> getLaboratories() { return laboratories; }
    public List<Test> getTests() { return tests; }
    public List<Supplier> getSuppliers() { return suppliers; }
    public List<Inventory> getInventories() { return inventories; }

    public String task1() {
        StringBuilder sb = new StringBuilder();
        sb.append("Задание 1\n");
        experiments.forEach(e -> sb.append(String.format("Эксп. %s: реактивов использовано = %d%n", e.getExperimentId(), e.getUsedReagentIds().size())));
        long total = experiments.stream().mapToLong(e -> e.getUsedReagentIds().size()).sum();
        sb.append("Общее количество: ").append(total).append("\n");
        return sb.toString();
    }

    public String task2() {
        StringBuilder sb = new StringBuilder();
        sb.append("\nЗадание 2\n");
        LocalDate today = LocalDate.now();
        List<Reagent> expiring = reagents.stream().filter(r -> {
            try {
                long days = ChronoUnit.DAYS.between(today, LocalDate.parse(r.getExpirationDate()));
                return days >= 0 && days <= 30;
            } catch (Exception e) { return false; }
        }).collect(Collectors.toList());
        expiring.forEach(r -> sb.append("  ").append(r.getName()).append(" (до ").append(r.getExpirationDate()).append(")\n"));
        Set<String> labIds = experiments.stream()
            .filter(e -> e.getUsedReagentIds().stream().anyMatch(id -> expiring.stream().anyMatch(r -> r.getReagentId().equals(id))))
            .map(Experiment::getLaboratoryId).collect(Collectors.toSet());
        laboratories.stream().filter(l -> labIds.contains(l.getLaboratoryId())).forEach(l -> sb.append("  ").append(l).append("\n"));
        return sb.toString();
    }

    public String task3() {
        StringBuilder sb = new StringBuilder();
        sb.append("\nЗадание 3\n");
        LocalDateTime yearAgo = LocalDateTime.now().minusYears(1);
        tests.stream()
            .filter(t -> experiments.stream().anyMatch(e -> e.getExperimentId().equals(t.getExperimentId()) && e.getStartDate() != null && e.getStartDate().isAfter(yearAgo)))
            .collect(Collectors.groupingBy(Test::getReagentId, Collectors.averagingDouble(Test::getQuantityUsed)))
            .forEach((id, v) -> sb.append(String.format("Реактив %s: среднее = %.2f%n", id, v)));
        return sb.toString();
    }

    public String task4() {
        StringBuilder sb = new StringBuilder();
        sb.append("\nЗадание 4\n");
        experiments.stream().collect(Collectors.groupingBy(Experiment::getStatus, Collectors.counting()))
            .forEach((s, c) -> sb.append(String.format("Статус %-12s: %d%n", s, c)));
        return sb.toString();
    }

    public String task5() {
        StringBuilder sb = new StringBuilder();
        sb.append("\nЗадание 5\n");
        experiments.stream().collect(Collectors.groupingBy(Experiment::getLaboratoryId, Collectors.summarizingLong(e -> e.getUsedReagentIds().size())))
            .forEach((labId, st) -> {
                Laboratory lab = laboratories.stream().filter(l -> l.getLaboratoryId().equals(labId)).findFirst().orElse(null);
                sb.append(String.format("Лаб. %-35s | всего: %d | среднее: %.2f%n", lab != null ? lab.getName() : labId, st.getSum(), st.getAverage()));
            });
        return sb.toString();
    }

    public String task6() {
        StringBuilder sb = new StringBuilder();
        sb.append("\nЗадание 6\n");
        Set<String> low = reagents.stream().filter(r -> r.getQuantity() < 10).map(Reagent::getReagentId).collect(Collectors.toSet());
        sb.append("Реактивы с остатком < 10: ").append(low).append("\n");
        Set<String> labIds = experiments.stream().filter(e -> e.getUsedReagentIds().stream().anyMatch(low::contains)).map(Experiment::getLaboratoryId).collect(Collectors.toSet());
        laboratories.stream().filter(l -> labIds.contains(l.getLaboratoryId())).forEach(l -> sb.append("  ").append(l).append("\n"));
        return sb.toString();
    }

    public String task7() {
        StringBuilder sb = new StringBuilder();
        sb.append("\nЗадание 7\n");
        Map<String, Map<String, Long>> perSup = inventories.stream().collect(Collectors.groupingBy(Inventory::getSupplierId, Collectors.groupingBy(Inventory::getReagentId, Collectors.counting())));
        Map<String, Double> sums = inventories.stream().collect(Collectors.groupingBy(Inventory::getSupplierId, Collectors.summingDouble(Inventory::getTotalSum)));
        suppliers.forEach(s -> {
            sb.append(s.getName()).append(":\n");
            perSup.getOrDefault(s.getSupplierId(), Collections.emptyMap()).forEach((r, c) -> sb.append(String.format("   реактив %s — поставок: %d%n", r, c)));
            sb.append(String.format("   Общая сумма: %.2f%n", sums.getOrDefault(s.getSupplierId(), 0.0)));
        });
        return sb.toString();
    }

    public String task8() {
        StringBuilder sb = new StringBuilder();
        sb.append("\nЗадание 8\n");
        tests.forEach(t -> {
            List<String> names = experiments.stream().filter(e -> e.getExperimentId().equals(t.getExperimentId())).map(Experiment::getName).collect(Collectors.toList());
            sb.append(String.format("Тест %s: реактив %s — исп. %.2f, эксперименты: %s%n", t.getTestId(), t.getReagentId(), t.getQuantityUsed(), names));
        });
        return sb.toString();
    }

    public String task9() {
        StringBuilder sb = new StringBuilder();
        sb.append("\nЗадание 9\n");
        reagents.stream().collect(Collectors.groupingBy(r -> r.getClass().getSimpleName(), Collectors.counting()))
            .forEach((t, c) -> sb.append(String.format("Тип %-15s: %d реактивов%n", t, c)));
        reagents.stream().collect(Collectors.groupingBy(r -> r.getClass().getSimpleName(), Collectors.summingDouble(Reagent::getQuantity)))
            .forEach((t, q) -> sb.append(String.format("  %s: %.2f%n", t, q)));
        return sb.toString();
    }

    public String task10() {
        StringBuilder sb = new StringBuilder();
        sb.append("\nЗадание 10\n");
        experiments.stream().sorted(Comparator.comparingInt((Experiment e) -> e.getUsedReagentIds().size()).reversed()).limit(3).forEach(e -> {
            Laboratory lab = laboratories.stream().filter(l -> l.getLaboratoryId().equals(e.getLaboratoryId())).findFirst().orElse(null);
            sb.append(String.format("Топ: %s (%s) | Лаб: %s | Статус: %s | Реагентов: %d%n", e.getExperimentId(), e.getName(), lab != null ? lab.getName() : "—", e.getStatus(), e.getUsedReagentIds().size()));
        });
        return sb.toString();
    }

    public String allTasks() {
        return task1() + task2() + task3() + task4() + task5() + task6() + task7() + task8() + task9() + task10();
    }

    public void addReagent(Reagent r) { reagents.add(r); saveAll(); }
    public void addExperiment(Experiment e) { experiments.add(e); saveAll(); }
    public void addLaboratory(Laboratory l) { laboratories.add(l); saveAll(); }
    public void addTest(Test t) { tests.add(t); saveAll(); }
    public void addSupplier(Supplier s) { suppliers.add(s); saveAll(); }
    public void addInventory(Inventory i) { inventories.add(i); saveAll(); }

    public void deleteReagent(String id) { reagents.removeIf(r -> r.getReagentId().equals(id)); saveAll(); }
    public void deleteExperiment(String id) { experiments.removeIf(e -> e.getExperimentId().equals(id)); saveAll(); }
    public void deleteLaboratory(String id) { laboratories.removeIf(l -> l.getLaboratoryId().equals(id)); saveAll(); }
    public void deleteTest(String id) { tests.removeIf(t -> t.getTestId().equals(id)); saveAll(); }
    public void deleteSupplier(String id) { suppliers.removeIf(s -> s.getSupplierId().equals(id)); saveAll(); }
    public void deleteInventory(String id) { inventories.removeIf(i -> i.getInventoryId().equals(id)); saveAll(); }

    private void initSampleData() {
        reagents = new ArrayList<>(Arrays.asList(
            new LiquidReagent("L001", "Этанол", 500, "мл", "2026-12-01", "Шкаф №1", 1.2, true),
            new LiquidReagent("L002", "Ацетон", 8, "мл", "2026-12-10", "Шкаф №1", 0.3, true),
            new SolidReagent("S001", "Хлорид натрия", 1000, "г", "2028-06-15", "Шкаф №2", "порошок", "3"),
            new SolidReagent("S002", "Сульфат меди", 5, "г", "2027-01-20", "Шкаф №3", "кристалл", "4"),
            new GasReagent("G001", "Кислород", 10, "л", "2027-03-20", "Газовая", 150, "баллон")
        ));
        laboratories = new ArrayList<>(Arrays.asList(
            new Laboratory("LAB1", "Лаборатория органической химии", "Москва", "Иванов И.И.", "org@lab.ru"),
            new Laboratory("LAB2", "Лаборатория неорганики", "Питер", "Петров П.П.", "inorg@lab.ru"),
            new Laboratory("LAB3", "Лаборатория газов", "Казань", "Сидоров С.С.", "gas@lab.ru")
        ));
        experiments = new ArrayList<>(Arrays.asList(
            new Experiment("E1", "Синтез этанола", "LAB1", LocalDateTime.now().minusMonths(2), LocalDateTime.now().minusMonths(1), "COMPLETED", Arrays.asList("L001","S001")),
            new Experiment("E2", "Окисление ацетона", "LAB1", LocalDateTime.now().minusMonths(1), LocalDateTime.now().minusDays(5), "COMPLETED", Arrays.asList("L002","G001")),
            new Experiment("E3", "Получение медного купороса", "LAB2", LocalDateTime.now().minusDays(10), null, "IN_PROGRESS", Arrays.asList("S002","L001")),
            new Experiment("E4", "Отменённый тест", "LAB2", LocalDateTime.now().minusDays(3), null, "CANCELLED", Arrays.asList("G001"))
        ));
        tests = new ArrayList<>(Arrays.asList(
            new Test("T1", "E1", "L001", 120.5, "positive"),
            new Test("T2", "E1", "S001", 50.0, "positive"),
            new Test("T3", "E2", "L002", 30.0, "negative"),
            new Test("T4", "E2", "G001", 5.0, "positive"),
            new Test("T5", "E3", "S002", 2.5, "in_progress")
        ));
        suppliers = new ArrayList<>(Arrays.asList(
            new Supplier("SUP1", "ХимСнаб", "Алексеев А.", "+7111", "a@ximsnab.ru"),
            new Supplier("SUP2", "РеактивТорг", "Борисов Б.", "+7222", "b@reaktiv.ru")
        ));
        inventories = new ArrayList<>(Arrays.asList(
            new Inventory("I1", "SUP1", "L001", 1000, 15.0, LocalDateTime.now().minusDays(40)),
            new Inventory("I2", "SUP1", "L001", 500, 15.5, LocalDateTime.now().minusDays(20)),
            new Inventory("I3", "SUP2", "S001", 2000, 5.0, LocalDateTime.now().minusDays(30)),
            new Inventory("I4", "SUP2", "S002", 50, 80.0, LocalDateTime.now().minusDays(10)),
            new Inventory("I5", "SUP1", "G001", 20, 200.0, LocalDateTime.now().minusDays(5))
        ));
    }
}

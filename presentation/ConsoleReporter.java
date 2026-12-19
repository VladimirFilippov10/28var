package presentation;

import application.LabAnalytics;
import application.LabAnalytics.TestDetail;
import domain.*;
import domain.port.LabDataStore;
import java.util.*;
import java.util.stream.Collectors;

public class ConsoleReporter {
    private final LabAnalytics a;
    private final LabDataStore store;
    public ConsoleReporter(LabAnalytics a, LabDataStore store) { this.a = a; this.store = store; }
    public void printAll() {
        System.out.println("Задание 1");
        a.reagentCountPerExperiment().forEach((id,c) -> System.out.printf("Эксп. %s: реактивов = %d%n", id, c));
        System.out.println("Всего: " + a.totalReagentsUsed());
        System.out.println("\nЗадание 2");
        List<Reagent> exp = a.expiringWithin(30);
        exp.forEach(r -> System.out.println("  " + r.getName() + " (до " + r.getExpirationDate() + ")"));
        Set<String> labIds = a.labIdsUsing(exp.stream().map(Reagent::getReagentId).collect(Collectors.toList()));
        store.laboratories().stream().filter(l -> labIds.contains(l.getLaboratoryId())).forEach(l -> System.out.println("  " + l));
        System.out.println("\nЗадание 3");
        a.avgUsedPerReagentLastYear().forEach((id,avg) -> System.out.printf("Реактив %s: среднее = %.2f%n", id, avg));
        System.out.println("\nЗадание 4");
        a.experimentsByStatus().forEach((s,c) -> System.out.printf("Статус %-12s: %d%n", s, c));
        System.out.println("\nЗадание 5");
        a.labUsageStats().forEach((id,st) -> System.out.printf("Лаб. %-35s | всего: %d | среднее: %.2f%n",
            store.labById(id).map(Laboratory::getName).orElse(id), st.getSum(), st.getAverage()));
        System.out.println("\nЗадание 6");
        a.labsAffectedByLowStock(10).forEach(l -> System.out.println("  " + l));
        System.out.println("\nЗадание 7");
        Map<String,Map<String,Long>> perSup = a.supplyCountBySupplierAndReagent();
        Map<String,Double> sums = a.totalSupplyBySupplier();
        store.suppliers().forEach(s -> {
            System.out.println(s.getName() + ":");
            perSup.getOrDefault(s.getSupplierId(), Collections.emptyMap())
                .forEach((rid,c) -> System.out.printf("   реактив %s — поставок: %d%n", rid, c));
            System.out.printf("   Общая сумма: %.2f%n", sums.getOrDefault(s.getSupplierId(), 0.0));
        });
        System.out.println("\nЗадание 8");
        for (TestDetail d : a.testDetails())
            System.out.printf("Тест %s: реактив %s — исп. %.2f, эксперименты: %s%n", d.testId, d.reagentId, d.quantityUsed, d.experimentNames);
        System.out.println("\nЗадание 9");
        a.countByKind().forEach((k,c) -> System.out.printf("Тип %-12s: %d реактивов%n", k, c));
        a.quantityByKind().forEach((k,q) -> System.out.printf("  %s: %.2f%n", k, q));
        System.out.println("\nЗадание 10");
        a.topExperiments(3).forEach(e -> System.out.printf("Топ: %s (%s) | Лаб: %s | Статус: %s | Реагентов: %d%n",
            e.getExperimentId(), e.getName(),
            store.labById(e.getLaboratoryId()).map(Laboratory::getName).orElse("—"),
            e.getStatus(), e.getUsedReagentIds().size()));
    }
}

package presentation;

import domain.*;
import java.util.*;

public class Main {
    public static void main(String[] args) throws CloneNotSupportedException {
        Reagent[] reagents = {
            new LiquidReagent("L001", "Этанол", 500, "мл", "2027-12-01", "Шкаф №1", 1.2, true),
            new SolidReagent("S001", "Хлорид натрия", 1000, "г", "2028-06-15", "Шкаф №2", "порошок", "3"),
            new GasReagent("G001", "Кислород", 10, "л", "2027-03-20", "Газовая комната", 150, "баллон")
        };
        System.out.println("1. List: добавление элементов");
        List<Reagent> list = new ArrayList<>();
        for (Reagent r : reagents) list.add(r);
        list.add(new LiquidReagent("L001", "Этанол", 500, "мл", "2027-12-01", "Шкаф №1", 1.2, true));
        System.out.println("Размер List: " + list.size());
        System.out.println("\n2. List: вывод всех объектов");
        for (Reagent r : list) r.println();
        System.out.println("\n3. List: поиск по критерию \"шкаф\"");
        for (Reagent r : list)
            if (r.matches("шкаф"))
                System.out.println("Найден: " + r.getName() + " -> " + r.getStorageLocation());
        System.out.println("\n4. List: сортировка по полю name");
        list.sort(new Comparator<Reagent>() {
            @Override
            public int compare(Reagent a, Reagent b) {
                return a.getName().compareToIgnoreCase(b.getName());
            }
        });
        for (Reagent r : list)
            System.out.println(r.getName() + " — " + r.getQuantity() + " " + r.getUnit());
        System.out.println("\n5. List: статистика — среднее quantity");
        double sumList = 0;
        for (Reagent r : list) sumList += r.getQuantity();
        System.out.printf("Среднее количество: %.2f%n", list.isEmpty() ? 0 : sumList / list.size());
        System.out.println("\n6. List: удаление по условию (getKind() == Газ)");
        Iterator<Reagent> itList = list.iterator();
        while (itList.hasNext()) {
            if ("Газ".equals(itList.next().getKind())) itList.remove();
        }
        System.out.println("Осталось в List: " + list.size());
        System.out.println("\n7. Set: добавление элементов (HashSet)");
        Set<Reagent> set = new HashSet<>();
        for (Reagent r : reagents) set.add(r);
        boolean dup = set.add(new LiquidReagent("L001", "Этанол", 500, "мл", "2027-12-01", "Шкаф №1", 1.2, true));
        System.out.println("Дубликат добавлен: " + dup);
        System.out.println("Размер Set: " + set.size());
        System.out.println("\n8. Set: вывод всех объектов");
        for (Reagent r : set) r.println();
        System.out.println("\n9. Set: поиск по критерию \"газовая\"");
        for (Reagent r : set)
            if (r.matches("газовая"))
                System.out.println("Найден: " + r.getName());
        System.out.println("\n10. Set: сортировка по полю expirationDate (TreeSet)");
        TreeSet<Reagent> treeSet = new TreeSet<>(new Comparator<Reagent>() {
            @Override
            public int compare(Reagent a, Reagent b) {
                int c = a.getExpirationDate().compareTo(b.getExpirationDate());
                return c != 0 ? c : a.getReagentId().compareTo(b.getReagentId());
            }
        });
        treeSet.addAll(set);
        for (Reagent r : treeSet)
            System.out.println(r.getExpirationDate() + " : " + r.getName());
        System.out.println("\n11. Set: статистика — сумма quantity");
        double sumSet = 0;
        for (Reagent r : treeSet) sumSet += r.getQuantity();
        System.out.printf("Суммарное количество: %.2f%n", sumSet);
        System.out.println("\n12. Set: удаление по условию (expirationDate < 2027-06-01)");
        Iterator<Reagent> itSet = treeSet.iterator();
        String threshold = "2027-06-01";
        while (itSet.hasNext()) {
            if (itSet.next().getExpirationDate().compareTo(threshold) < 0) itSet.remove();
        }
        System.out.println("Осталось в Set: " + treeSet.size());
        System.out.println("\n13. Map: добавление элементов (HashMap по reagentId)");
        Map<String, Reagent> map = new HashMap<>();
        for (Reagent r : reagents) map.put(r.getReagentId(), r);
        System.out.println("Размер Map: " + map.size());
        System.out.println("\n14. Map: вывод всех объектов");
        for (Map.Entry<String, Reagent> e : map.entrySet()) {
            System.out.print("[" + e.getKey() + "] ");
            e.getValue().println();
        }
        System.out.println("\n15. Map: поиск по ключу \"G001\"");
        Reagent byKey = map.get("G001");
        System.out.println(byKey != null ? "Найден: " + byKey.getName() : "Не найден");
        System.out.println("\n16. Map: поиск по ключевому слову \"шкаф\"");
        for (Reagent r : map.values())
            if (r.matches("шкаф"))
                System.out.println("Найден: " + r.getName());
        System.out.println("\n17. Map: сортировка по полю quantity");
        List<Map.Entry<String, Reagent>> entries = new ArrayList<>(map.entrySet());
        entries.sort(new Comparator<Map.Entry<String, Reagent>>() {
            @Override
            public int compare(Map.Entry<String, Reagent> a, Map.Entry<String, Reagent> b) {
                return Double.compare(a.getValue().getQuantity(), b.getValue().getQuantity());
            }
        });
        for (Map.Entry<String, Reagent> e : entries)
            System.out.println(e.getKey() + " : " + e.getValue().getQuantity() + " " + e.getValue().getUnit());
        System.out.println("\n18. Map: статистика — среднее quantity");
        double sumMap = 0;
        for (Reagent r : map.values()) sumMap += r.getQuantity();
        System.out.printf("Среднее количество: %.2f%n", map.isEmpty() ? 0 : sumMap / map.size());
        System.out.println("\n19. Map: удаление по условию (name содержит \"этанол\")");
        Iterator<Map.Entry<String, Reagent>> itMap = map.entrySet().iterator();
        while (itMap.hasNext()) {
            if (itMap.next().getValue().getName().toLowerCase().contains("этанол")) itMap.remove();
        }
        System.out.println("Осталось в Map: " + map.size());
    }
}

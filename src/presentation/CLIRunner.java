package presentation;

import application.LabService;
import domain.*;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.time.LocalDateTime;
import java.util.*;

public class CLIRunner {
    private static LabService service;
    private static BufferedReader reader = new BufferedReader(new InputStreamReader(System.in));

    public static void run() {
        service = new LabService();
        printHelp();
        String command;
        while (true) {
            System.out.print("\n> ");
            try {
                command = reader.readLine().trim().toLowerCase();
            } catch (Exception e) { break; }
            if (command.isEmpty()) continue;
            String[] parts = command.split(" ", 2);
            String cmd = parts[0];
            String args = parts.length > 1 ? parts[1] : "";
            switch (cmd) {
                case "help": case "h": printHelp(); break;
                case "list": case "ls": handleList(args); break;
                case "add": handleAdd(args); break;
                case "edit": handleEdit(args); break;
                case "delete": case "del": case "rm": handleDelete(args); break;
                case "save": service.saveAll(); System.out.println("Данные сохранены."); break;
                case "load": service.loadData(); System.out.println("Данные загружены."); break;
                case "exit": case "quit": case "q": System.out.println("Выход..."); return;
                default: System.out.println("Неизвестная команда. Введите help.");
            }
        }
    }

    private static void printHelp() {
        System.out.println("\nДоступные команды:");
        System.out.println("  help (h)              - показать справку");
        System.out.println("  list <entity> (ls)    - вывести записи");
        System.out.println("  add <entity>          - добавить запись");
        System.out.println("  edit <entity> <id>    - редактировать запись по ID");
        System.out.println("  delete <entity> <id>  - удалить запись по ID (del, rm)");
        System.out.println("  save                  - сохранить данные");
        System.out.println("  load                  - загрузить данные");
        System.out.println("  exit (q)              - выход");
        System.out.println("\nСущности: reagent(r), experiment(e), lab(l), test(t), supplier(s), inventory(i)");
    }

    private static void handleList(String entity) {
        switch (entity) {
            case "reagent": case "reagents": case "r":
                service.getReagents().forEach(r -> System.out.printf("  [%s] %s (%s) - %.2f %s, срок: %s%n",
                    r.getReagentId(), r.getName(), r.getClass().getSimpleName(),
                    r.getQuantity(), r.getUnit(), r.getExpirationDate()));
                break;
            case "experiment": case "experiments": case "e":
                service.getExperiments().forEach(e -> System.out.printf("  [%s] %s | Лаб: %s | Статус: %s | Реагентов: %d%n",
                    e.getExperimentId(), e.getName(), e.getLaboratoryId(),
                    e.getStatus(), e.getUsedReagentIds().size()));
                break;
            case "lab": case "laboratory": case "laboratories": case "l":
                service.getLaboratories().forEach(l -> System.out.printf("  [%s] %s (%s), рук.: %s, email: %s%n",
                    l.getLaboratoryId(), l.getName(), l.getLocation(),
                    l.getManager(), l.getContactEmail()));
                break;
            case "test": case "tests": case "t":
                service.getTests().forEach(t -> System.out.printf("  [%s] Эксп: %s, Реактив: %s, исп. %.2f, результат: %s%n",
                    t.getTestId(), t.getExperimentId(), t.getReagentId(),
                    t.getQuantityUsed(), t.getResult()));
                break;
            case "supplier": case "suppliers": case "s":
                service.getSuppliers().forEach(s -> System.out.printf("  [%s] %s (%s, %s, %s)%n",
                    s.getSupplierId(), s.getName(), s.getContactPerson(),
                    s.getPhone(), s.getEmail()));
                break;
            case "inventory": case "inventories": case "i":
                service.getInventories().forEach(inv -> System.out.printf("  [%s] Поставщик: %s, Реактив: %s, кол-во: %.2f, цена: %.2f%n",
                    inv.getInventoryId(), inv.getSupplierId(), inv.getReagentId(),
                    inv.getQuantity(), inv.getUnitPrice()));
                break;
            default: System.out.println("Неизвестная сущность: " + entity);
        }
    }

    private static void handleAdd(String entity) {
        try {
            switch (entity) {
                case "reagent": case "r": addReagent(); break;
                case "experiment": case "e": addExperiment(); break;
                case "lab": case "l": addLaboratory(); break;
                case "test": case "t": addTest(); break;
                case "supplier": case "s": addSupplier(); break;
                case "inventory": case "i": addInventory(); break;
                default: System.out.println("Неизвестная сущность: " + entity);
            }
        } catch (Exception e) { System.out.println("Ошибка: " + e.getMessage()); }
    }

    private static void handleEdit(String args) {
        String[] parts = args.split(" ", 2);
        if (parts.length < 2) { System.out.println("Использование: edit <entity> <id>"); return; }
        String entity = parts[0];
        String id = parts[1];
        try {
            switch (entity) {
                case "reagent": case "r": editReagent(id); break;
                case "experiment": case "e": editExperiment(id); break;
                case "lab": case "l": editLaboratory(id); break;
                case "test": case "t": editTest(id); break;
                case "supplier": case "s": editSupplier(id); break;
                case "inventory": case "i": editInventory(id); break;
                default: System.out.println("Неизвестная сущность: " + entity);
            }
        } catch (Exception e) { System.out.println("Ошибка: " + e.getMessage()); }
    }

    private static void handleDelete(String args) {
        String[] parts = args.split(" ", 2);
        if (parts.length < 2) { System.out.println("Использование: delete <entity> <id>"); return; }
        String entity = parts[0];
        String id = parts[1];
        switch (entity) {
            case "reagent": case "r": service.deleteReagent(id); System.out.println("Реактив удалён."); break;
            case "experiment": case "e": service.deleteExperiment(id); System.out.println("Эксперимент удалён."); break;
            case "lab": case "l": service.deleteLaboratory(id); System.out.println("Лаборатория удалена."); break;
            case "test": case "t": service.deleteTest(id); System.out.println("Тест удалён."); break;
            case "supplier": case "s": service.deleteSupplier(id); System.out.println("Поставщик удалён."); break;
            case "inventory": case "i": service.deleteInventory(id); System.out.println("Запись инвентаря удалена."); break;
            default: System.out.println("Неизвестная сущность: " + entity);
        }
    }

    private static void addReagent() throws Exception {
        System.out.print("ID: "); String id = reader.readLine().trim();
        System.out.print("Название: "); String name = reader.readLine().trim();
        System.out.print("Тип (Liquid/Solid/Gas): "); String type = reader.readLine().trim();
        System.out.print("Количество: "); double qty = Double.parseDouble(reader.readLine().trim());
        System.out.print("Единица: "); String unit = reader.readLine().trim();
        System.out.print("Срок годности: "); String exp = reader.readLine().trim();
        System.out.print("Хранение: "); String loc = reader.readLine().trim();
        if (type.equalsIgnoreCase("Liquid")) {
            System.out.print("Вязкость: "); double visc = Double.parseDouble(reader.readLine().trim());
            System.out.print("Воспламеняемый (true/false): "); boolean flam = Boolean.parseBoolean(reader.readLine().trim());
            service.addReagent(new LiquidReagent(id, name, qty, unit, exp, loc, visc, flam));
        } else if (type.equalsIgnoreCase("Solid")) {
            System.out.print("Измельчение: "); String gran = reader.readLine().trim();
            System.out.print("Класс опасности: "); String hazard = reader.readLine().trim();
            service.addReagent(new SolidReagent(id, name, qty, unit, exp, loc, gran, hazard));
        } else if (type.equalsIgnoreCase("Gas")) {
            System.out.print("Давление: "); double press = Double.parseDouble(reader.readLine().trim());
            System.out.print("Контейнер: "); String cont = reader.readLine().trim();
            service.addReagent(new GasReagent(id, name, qty, unit, exp, loc, press, cont));
        } else { System.out.println("Неизвестный тип."); return; }
        System.out.println("Реактив добавлен.");
    }

    private static void addExperiment() throws Exception {
        System.out.print("ID: "); String id = reader.readLine().trim();
        System.out.print("Название: "); String name = reader.readLine().trim();
        System.out.print("Лаборатория ID: "); String lab = reader.readLine().trim();
        System.out.print("Статус (IN_PROGRESS/COMPLETED/CANCELLED): "); String status = reader.readLine().trim();
        service.addExperiment(new Experiment(id, name, lab, LocalDateTime.now(), null, status, new ArrayList<>()));
        System.out.println("Эксперимент добавлен.");
    }

    private static void addLaboratory() throws Exception {
        System.out.print("ID: "); String id = reader.readLine().trim();
        System.out.print("Название: "); String name = reader.readLine().trim();
        System.out.print("Локация: "); String loc = reader.readLine().trim();
        System.out.print("Руководитель: "); String mgr = reader.readLine().trim();
        System.out.print("Email: "); String email = reader.readLine().trim();
        service.addLaboratory(new Laboratory(id, name, loc, mgr, email));
        System.out.println("Лаборатория добавлена.");
    }

    private static void addTest() throws Exception {
        System.out.print("ID: "); String id = reader.readLine().trim();
        System.out.print("Эксперимент ID: "); String exp = reader.readLine().trim();
        System.out.print("Реактив ID: "); String reag = reader.readLine().trim();
        System.out.print("Количество: "); double qty = Double.parseDouble(reader.readLine().trim());
        System.out.print("Результат: "); String res = reader.readLine().trim();
        service.addTest(new Test(id, exp, reag, qty, res));
        System.out.println("Тест добавлен.");
    }

    private static void addSupplier() throws Exception {
        System.out.print("ID: "); String id = reader.readLine().trim();
        System.out.print("Название: "); String name = reader.readLine().trim();
        System.out.print("Контакт: "); String contact = reader.readLine().trim();
        System.out.print("Телефон: "); String phone = reader.readLine().trim();
        System.out.print("Email: "); String email = reader.readLine().trim();
        service.addSupplier(new Supplier(id, name, contact, phone, email));
        System.out.println("Поставщик добавлен.");
    }

    private static void addInventory() throws Exception {
        System.out.print("ID: "); String id = reader.readLine().trim();
        System.out.print("Поставщик ID: "); String sup = reader.readLine().trim();
        System.out.print("Реактив ID: "); String reag = reader.readLine().trim();
        System.out.print("Количество: "); double qty = Double.parseDouble(reader.readLine().trim());
        System.out.print("Цена за единицу: "); double price = Double.parseDouble(reader.readLine().trim());
        service.addInventory(new Inventory(id, sup, reag, qty, price, LocalDateTime.now()));
        System.out.println("Запись инвентаря добавлена.");
    }

    private static void editReagent(String id) throws Exception {
        Reagent r = service.getReagents().stream().filter(x -> x.getReagentId().equals(id)).findFirst().orElse(null);
        if (r == null) { System.out.println("Не найдено."); return; }
        System.out.println("Текущее: " + r.getName());
        System.out.print("Новое название (Enter - оставить): "); String name = reader.readLine().trim();
        if (!name.isEmpty()) r.setName(name);
        System.out.print("Новое количество (Enter - оставить): "); String qty = reader.readLine().trim();
        if (!qty.isEmpty()) r.setQuantity(Double.parseDouble(qty));
        service.saveAll();
        System.out.println("Реактив обновлён.");
    }

    private static void editExperiment(String id) throws Exception {
        Experiment e = service.getExperiments().stream().filter(x -> x.getExperimentId().equals(id)).findFirst().orElse(null);
        if (e == null) { System.out.println("Не найдено."); return; }
        System.out.println("Текущее: " + e.getName() + " | Статус: " + e.getStatus());
        System.out.print("Новое название (Enter - оставить): "); String name = reader.readLine().trim();
        if (!name.isEmpty()) {
            service.getExperiments().set(service.getExperiments().indexOf(e), new Experiment(id, name, e.getLaboratoryId(), e.getStartDate(), e.getEndDate(), e.getStatus(), e.getUsedReagentIds()));
        }
        System.out.print("Новый статус (Enter - оставить): "); String status = reader.readLine().trim();
        if (!status.isEmpty()) {
            service.getExperiments().set(service.getExperiments().indexOf(e), new Experiment(id, e.getName(), e.getLaboratoryId(), e.getStartDate(), e.getEndDate(), status, e.getUsedReagentIds()));
        }
        service.saveAll();
        System.out.println("Эксперимент обновлён.");
    }

    private static void editLaboratory(String id) throws Exception {
        Laboratory l = service.getLaboratories().stream().filter(x -> x.getLaboratoryId().equals(id)).findFirst().orElse(null);
        if (l == null) { System.out.println("Не найдено."); return; }
        System.out.println("Текущее: " + l.getName());
        System.out.print("Новое название (Enter - оставить): "); String name = reader.readLine().trim();
        if (!name.isEmpty()) l = new Laboratory(id, name, l.getLocation(), l.getManager(), l.getContactEmail());
        System.out.print("Новая локация (Enter - оставить): "); String loc = reader.readLine().trim();
        if (!loc.isEmpty()) l = new Laboratory(id, l.getName(), loc, l.getManager(), l.getContactEmail());
        service.getLaboratories().set(service.getLaboratories().indexOf(service.getLaboratories().stream().filter(x -> x.getLaboratoryId().equals(id)).findFirst().orElse(null)), l);
        service.saveAll();
        System.out.println("Лаборатория обновлена.");
    }

    private static void editTest(String id) throws Exception {
        Test t = service.getTests().stream().filter(x -> x.getTestId().equals(id)).findFirst().orElse(null);
        if (t == null) { System.out.println("Не найдено."); return; }
        System.out.print("Новый результат (Enter - оставить): "); String res = reader.readLine().trim();
        if (!res.isEmpty()) {
            service.getTests().set(service.getTests().indexOf(t), new Test(id, t.getExperimentId(), t.getReagentId(), t.getQuantityUsed(), res));
        }
        service.saveAll();
        System.out.println("Тест обновлён.");
    }

    private static void editSupplier(String id) throws Exception {
        Supplier s = service.getSuppliers().stream().filter(x -> x.getSupplierId().equals(id)).findFirst().orElse(null);
        if (s == null) { System.out.println("Не найдено."); return; }
        System.out.print("Новое название (Enter - оставить): "); String name = reader.readLine().trim();
        if (!name.isEmpty()) s = new Supplier(id, name, s.getContactPerson(), s.getPhone(), s.getEmail());
        System.out.print("Новый email (Enter - оставить): "); String email = reader.readLine().trim();
        if (!email.isEmpty()) s = new Supplier(id, s.getName(), s.getContactPerson(), s.getPhone(), email);
        service.getSuppliers().set(service.getSuppliers().indexOf(service.getSuppliers().stream().filter(x -> x.getSupplierId().equals(id)).findFirst().orElse(null)), s);
        service.saveAll();
        System.out.println("Поставщик обновлён.");
    }

    private static void editInventory(String id) throws Exception {
        Inventory inv = service.getInventories().stream().filter(x -> x.getInventoryId().equals(id)).findFirst().orElse(null);
        if (inv == null) { System.out.println("Не найдено."); return; }
        System.out.print("Новое количество (Enter - оставить): "); String qty = reader.readLine().trim();
        double newQty = qty.isEmpty() ? inv.getQuantity() : Double.parseDouble(qty);
        System.out.print("Новая цена (Enter - оставить): "); String price = reader.readLine().trim();
        double newPrice = price.isEmpty() ? inv.getUnitPrice() : Double.parseDouble(price);
        service.getInventories().set(service.getInventories().indexOf(inv), new Inventory(id, inv.getSupplierId(), inv.getReagentId(), newQty, newPrice, inv.getRestockDate()));
        service.saveAll();
        System.out.println("Запись инвентаря обновлена.");
    }
}

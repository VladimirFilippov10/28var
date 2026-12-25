package presentation;

import application.LabService;
import domain.*;
import java.awt.BorderLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

public class GUIRunner {
    private static LabService service;

    public static void run() {
        service = new LabService();
        SwingUtilities.invokeLater(() -> {
            try { UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName()); } catch (Exception ignored) {}
            new MainFrame().setVisible(true);
        });
    }

    static class MainFrame extends JFrame {
        private JTabbedPane tabs;
        private DefaultTableModel reagentModel, experimentModel, labModel, testModel, supplierModel, inventoryModel;

        public MainFrame() {
            super("Система учёта реактивов");
            setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            setSize(1200, 800);
            setLocationRelativeTo(null);

            tabs = new JTabbedPane();
            tabs.addTab("Реактивы", createReagentTab());
            tabs.addTab("Эксперименты", createExperimentTab());
            tabs.addTab("Лаборатории", createLaboratoryTab());
            tabs.addTab("Тесты", createTestTab());
            tabs.addTab("Поставщики", createSupplierTab());
            tabs.addTab("Инвентарь", createInventoryTab());

            setLayout(new BorderLayout());
            add(tabs, BorderLayout.CENTER);

            addWindowListener(new java.awt.event.WindowAdapter() {
                @Override
                public void windowClosing(java.awt.event.WindowEvent e) {
                    service.saveAll();
                }
            });
        }

        private JPanel createReagentTab() {
            String[] cols = {"ID", "Название", "Кол-во", "Ед.", "Срок", "Хранение", "Тип"};
            reagentModel = new DefaultTableModel(cols, 0) { public boolean isCellEditable(int r, int c) { return false; } };
            JTable table = new JTable(reagentModel);
            JPanel panel = new JPanel(new BorderLayout());
            panel.add(new JScrollPane(table), BorderLayout.CENTER);
            JPanel btns = new JPanel();
            JButton add = new JButton("Добавить"), edit = new JButton("Редактировать"), del = new JButton("Удалить");
            btns.add(add); btns.add(edit); btns.add(del);
            panel.add(btns, BorderLayout.SOUTH);
            add.addActionListener(e -> editReagent(-1));
            edit.addActionListener(e -> { int r = table.getSelectedRow(); if (r >= 0) editReagent(r); else JOptionPane.showMessageDialog(this, "Выберите строку"); });
            del.addActionListener(e -> { int r = table.getSelectedRow(); if (r >= 0) { service.deleteReagent(service.getReagents().get(r).getReagentId()); refreshReagent(); } else JOptionPane.showMessageDialog(this, "Выберите строку"); });
            refreshReagent();
            return panel;
        }

        private void refreshReagent() {
            reagentModel.setRowCount(0);
            for (Reagent r : service.getReagents()) reagentModel.addRow(new Object[]{r.getReagentId(), r.getName(), r.getQuantity(), r.getUnit(), r.getExpirationDate(), r.getStorageLocation(), r.getClass().getSimpleName()});
        }

        private void editReagent(int idx) {
            boolean isNew = idx < 0;
            Reagent ex = isNew ? null : service.getReagents().get(idx);
            String type = ex != null ? ex.getClass().getSimpleName().replace("Reagent", "") : "Liquid";
            JTextField idF = new JTextField(isNew ? "" : ex.getReagentId(), 15);
            JTextField nameF = new JTextField(isNew ? "" : ex.getName(), 15);
            JTextField qtyF = new JTextField(isNew ? "0" : String.valueOf(ex.getQuantity()), 15);
            JTextField unitF = new JTextField(isNew ? "мл" : ex.getUnit(), 15);
            JTextField expF = new JTextField(isNew ? "2027-01-01" : ex.getExpirationDate(), 15);
            JTextField locF = new JTextField(isNew ? "Шкаф" : ex.getStorageLocation(), 15);
            JComboBox<String> typeC = new JComboBox<>(new String[]{"Liquid", "Solid", "Gas"});
            typeC.setSelectedItem(type);
            JPanel form = new JPanel(new GridLayout(0, 2, 5, 5));
            form.add(new JLabel("ID:")); form.add(idF);
            form.add(new JLabel("Название:")); form.add(nameF);
            form.add(new JLabel("Количество:")); form.add(qtyF);
            form.add(new JLabel("Единица:")); form.add(unitF);
            form.add(new JLabel("Срок годности:")); form.add(expF);
            form.add(new JLabel("Хранение:")); form.add(locF);
            form.add(new JLabel("Тип:")); form.add(typeC);
            if (JOptionPane.showConfirmDialog(this, form, isNew ? "Добавить реактив" : "Редактировать", JOptionPane.OK_CANCEL_OPTION) == JOptionPane.OK_OPTION) {
                try {
                    String id = idF.getText().trim();
                    String name = nameF.getText().trim();
                    String unit = unitF.getText().trim();
                    String exp = expF.getText().trim();
                    String loc = locF.getText().trim();
                    if (id.isEmpty() || name.isEmpty()) { JOptionPane.showMessageDialog(this, "ID и Название обязательны"); return; }
                    double qty = Double.parseDouble(qtyF.getText().trim());
                    String t = (String) typeC.getSelectedItem();
                    Reagent nr;
                    if (t.equals("Liquid")) nr = new LiquidReagent(id, name, qty, unit, exp, loc, 0, false);
                    else if (t.equals("Solid")) nr = new SolidReagent(id, name, qty, unit, exp, loc, "порошок", "3");
                    else nr = new GasReagent(id, name, qty, unit, exp, loc, 1, "баллон");
                    if (isNew) service.addReagent(nr); else { service.getReagents().set(idx, nr); service.saveAll(); }
                    refreshReagent();
                } catch (NumberFormatException e) { JOptionPane.showMessageDialog(this, "Количество должно быть числом"); }
            }
        }

        private JPanel createExperimentTab() {
            String[] cols = {"ID", "Название", "Лаборатория", "Статус", "Реагентов"};
            experimentModel = new DefaultTableModel(cols, 0) { public boolean isCellEditable(int r, int c) { return false; } };
            JTable table = new JTable(experimentModel);
            JPanel panel = new JPanel(new BorderLayout());
            panel.add(new JScrollPane(table), BorderLayout.CENTER);
            JPanel btns = new JPanel();
            JButton add = new JButton("Добавить"), edit = new JButton("Редактировать"), del = new JButton("Удалить");
            btns.add(add); btns.add(edit); btns.add(del);
            panel.add(btns, BorderLayout.SOUTH);
            add.addActionListener(e -> editExperiment(-1));
            edit.addActionListener(e -> { int r = table.getSelectedRow(); if (r >= 0) editExperiment(r); else JOptionPane.showMessageDialog(this, "Выберите строку"); });
            del.addActionListener(e -> { int r = table.getSelectedRow(); if (r >= 0) { service.deleteExperiment(service.getExperiments().get(r).getExperimentId()); refreshExperiment(); } else JOptionPane.showMessageDialog(this, "Выберите строку"); });
            refreshExperiment();
            return panel;
        }

        private void refreshExperiment() {
            experimentModel.setRowCount(0);
            for (Experiment e : service.getExperiments()) experimentModel.addRow(new Object[]{e.getExperimentId(), e.getName(), e.getLaboratoryId(), e.getStatus(), e.getUsedReagentIds().size()});
        }

        private void editExperiment(int idx) {
            boolean isNew = idx < 0;
            Experiment ex = isNew ? null : service.getExperiments().get(idx);
            JTextField idF = new JTextField(isNew ? "" : ex.getExperimentId(), 15);
            JTextField nameF = new JTextField(isNew ? "" : ex.getName(), 15);
            JComboBox<String> labC = new JComboBox<>();
            labC.addItem("-- выберите --");
            for (Laboratory l : service.getLaboratories()) labC.addItem(l.getLaboratoryId() + " - " + l.getName());
            if (ex != null) for (int i = 1; i < labC.getItemCount(); i++) if (labC.getItemAt(i).startsWith(ex.getLaboratoryId())) { labC.setSelectedIndex(i); break; }
            JComboBox<String> statusC = new JComboBox<>(new String[]{"IN_PROGRESS", "COMPLETED", "CANCELLED"});
            statusC.setSelectedItem(isNew ? "IN_PROGRESS" : ex.getStatus());
            JPanel form = new JPanel(new GridLayout(0, 2, 5, 5));
            form.add(new JLabel("ID:")); form.add(idF);
            form.add(new JLabel("Название:")); form.add(nameF);
            form.add(new JLabel("Лаборатория:")); form.add(labC);
            form.add(new JLabel("Статус:")); form.add(statusC);
            if (JOptionPane.showConfirmDialog(this, form, isNew ? "Добавить" : "Редактировать", JOptionPane.OK_CANCEL_OPTION) == JOptionPane.OK_OPTION) {
                try {
                    String id = idF.getText().trim();
                    String name = nameF.getText().trim();
                    if (id.isEmpty() || name.isEmpty()) { JOptionPane.showMessageDialog(this, "ID и Название обязательны"); return; }
                    String sel = (String) labC.getSelectedItem();
                    if (sel == null || sel.startsWith("--")) { JOptionPane.showMessageDialog(this, "Выберите лабораторию"); return; }
                    String labId = sel.split(" - ")[0];
                    String status = (String) statusC.getSelectedItem();
                    Experiment ne;
                    if (isNew) ne = new Experiment(id, name, labId, LocalDateTime.now(), null, status, new ArrayList<>());
                    else ne = new Experiment(id, name, labId, ex.getStartDate(), ex.getEndDate(), status, ex.getUsedReagentIds());
                    if (isNew) service.addExperiment(ne); else { service.getExperiments().set(idx, ne); service.saveAll(); }
                    refreshExperiment();
                } catch (Exception e) { JOptionPane.showMessageDialog(this, "Ошибка: " + e.getMessage()); }
            }
        }

        private JPanel createLaboratoryTab() {
            String[] cols = {"ID", "Название", "Локация", "Руководитель", "Email"};
            labModel = new DefaultTableModel(cols, 0) { public boolean isCellEditable(int r, int c) { return false; } };
            JTable table = new JTable(labModel);
            JPanel panel = new JPanel(new BorderLayout());
            panel.add(new JScrollPane(table), BorderLayout.CENTER);
            JPanel btns = new JPanel();
            JButton add = new JButton("Добавить"), edit = new JButton("Редактировать"), del = new JButton("Удалить");
            btns.add(add); btns.add(edit); btns.add(del);
            panel.add(btns, BorderLayout.SOUTH);
            add.addActionListener(e -> editLaboratory(-1));
            edit.addActionListener(e -> { int r = table.getSelectedRow(); if (r >= 0) editLaboratory(r); else JOptionPane.showMessageDialog(this, "Выберите строку"); });
            del.addActionListener(e -> { int r = table.getSelectedRow(); if (r >= 0) { service.deleteLaboratory(service.getLaboratories().get(r).getLaboratoryId()); refreshLaboratory(); } else JOptionPane.showMessageDialog(this, "Выберите строку"); });
            refreshLaboratory();
            return panel;
        }

        private void refreshLaboratory() {
            labModel.setRowCount(0);
            for (Laboratory l : service.getLaboratories()) labModel.addRow(new Object[]{l.getLaboratoryId(), l.getName(), l.getLocation(), l.getManager(), l.getContactEmail()});
        }

        private void editLaboratory(int idx) {
            boolean isNew = idx < 0;
            Laboratory ex = isNew ? null : service.getLaboratories().get(idx);
            JTextField idF = new JTextField(isNew ? "" : ex.getLaboratoryId(), 15);
            JTextField nameF = new JTextField(isNew ? "" : ex.getName(), 15);
            JTextField locF = new JTextField(isNew ? "" : ex.getLocation(), 15);
            JTextField mgrF = new JTextField(isNew ? "" : ex.getManager(), 15);
            JTextField emailF = new JTextField(isNew ? "" : ex.getContactEmail(), 15);
            JPanel form = new JPanel(new GridLayout(0, 2, 5, 5));
            form.add(new JLabel("ID:")); form.add(idF);
            form.add(new JLabel("Название:")); form.add(nameF);
            form.add(new JLabel("Локация:")); form.add(locF);
            form.add(new JLabel("Руководитель:")); form.add(mgrF);
            form.add(new JLabel("Email:")); form.add(emailF);
            if (JOptionPane.showConfirmDialog(this, form, isNew ? "Добавить" : "Редактировать", JOptionPane.OK_CANCEL_OPTION) == JOptionPane.OK_OPTION) {
                try {
                    String id = idF.getText().trim();
                    String name = nameF.getText().trim();
                    if (id.isEmpty() || name.isEmpty()) { JOptionPane.showMessageDialog(this, "ID и Название обязательны"); return; }
                    Laboratory nl = new Laboratory(id, name, locF.getText().trim(), mgrF.getText().trim(), emailF.getText().trim());
                    if (isNew) service.addLaboratory(nl); else { service.getLaboratories().set(idx, nl); service.saveAll(); }
                    refreshLaboratory();
                } catch (Exception e) { JOptionPane.showMessageDialog(this, "Ошибка: " + e.getMessage()); }
            }
        }

        private JPanel createTestTab() {
            String[] cols = {"ID", "Эксперимент", "Реактив", "Кол-во", "Результат"};
            testModel = new DefaultTableModel(cols, 0) { public boolean isCellEditable(int r, int c) { return false; } };
            JTable table = new JTable(testModel);
            JPanel panel = new JPanel(new BorderLayout());
            panel.add(new JScrollPane(table), BorderLayout.CENTER);
            JPanel btns = new JPanel();
            JButton add = new JButton("Добавить"), edit = new JButton("Редактировать"), del = new JButton("Удалить");
            btns.add(add); btns.add(edit); btns.add(del);
            panel.add(btns, BorderLayout.SOUTH);
            add.addActionListener(e -> editTest(-1));
            edit.addActionListener(e -> { int r = table.getSelectedRow(); if (r >= 0) editTest(r); else JOptionPane.showMessageDialog(this, "Выберите строку"); });
            del.addActionListener(e -> { int r = table.getSelectedRow(); if (r >= 0) { service.deleteTest(service.getTests().get(r).getTestId()); refreshTest(); } else JOptionPane.showMessageDialog(this, "Выберите строку"); });
            refreshTest();
            return panel;
        }

        private void refreshTest() {
            testModel.setRowCount(0);
            for (Test t : service.getTests()) testModel.addRow(new Object[]{t.getTestId(), t.getExperimentId(), t.getReagentId(), t.getQuantityUsed(), t.getResult()});
        }

        private void editTest(int idx) {
            boolean isNew = idx < 0;
            Test ex = isNew ? null : service.getTests().get(idx);
            JTextField idF = new JTextField(isNew ? "" : ex.getTestId(), 15);
            JComboBox<String> expC = new JComboBox<>();
            expC.addItem("-- выберите --");
            for (Experiment e : service.getExperiments()) expC.addItem(e.getExperimentId() + " - " + e.getName());
            if (ex != null) for (int i = 1; i < expC.getItemCount(); i++) if (expC.getItemAt(i).startsWith(ex.getExperimentId())) { expC.setSelectedIndex(i); break; }
            JComboBox<String> reagC = new JComboBox<>();
            reagC.addItem("-- выберите --");
            for (Reagent r : service.getReagents()) reagC.addItem(r.getReagentId() + " - " + r.getName());
            if (ex != null) for (int i = 1; i < reagC.getItemCount(); i++) if (reagC.getItemAt(i).startsWith(ex.getReagentId())) { reagC.setSelectedIndex(i); break; }
            JTextField qtyF = new JTextField(isNew ? "0" : String.valueOf(ex.getQuantityUsed()), 15);
            JTextField resF = new JTextField(isNew ? "pending" : ex.getResult(), 15);
            JPanel form = new JPanel(new GridLayout(0, 2, 5, 5));
            form.add(new JLabel("ID:")); form.add(idF);
            form.add(new JLabel("Эксперимент:")); form.add(expC);
            form.add(new JLabel("Реактив:")); form.add(reagC);
            form.add(new JLabel("Количество:")); form.add(qtyF);
            form.add(new JLabel("Результат:")); form.add(resF);
            if (JOptionPane.showConfirmDialog(this, form, isNew ? "Добавить" : "Редактировать", JOptionPane.OK_CANCEL_OPTION) == JOptionPane.OK_OPTION) {
                try {
                    String id = idF.getText().trim();
                    if (id.isEmpty()) { JOptionPane.showMessageDialog(this, "ID обязателен"); return; }
                    String sel1 = (String) expC.getSelectedItem();
                    String sel2 = (String) reagC.getSelectedItem();
                    if (sel1 == null || sel1.startsWith("--")) { JOptionPane.showMessageDialog(this, "Выберите эксперимент"); return; }
                    if (sel2 == null || sel2.startsWith("--")) { JOptionPane.showMessageDialog(this, "Выберите реактив"); return; }
                    String expId = sel1.split(" - ")[0];
                    String reagId = sel2.split(" - ")[0];
                    double qty = Double.parseDouble(qtyF.getText().trim());
                    String res = resF.getText().trim();
                    Test nt = new Test(id, expId, reagId, qty, res);
                    if (isNew) service.addTest(nt); else { service.getTests().set(idx, nt); service.saveAll(); }
                    refreshTest();
                } catch (NumberFormatException e) { JOptionPane.showMessageDialog(this, "Количество должно быть числом"); }
            }
        }

        private JPanel createSupplierTab() {
            String[] cols = {"ID", "Название", "Контакт", "Телефон", "Email"};
            supplierModel = new DefaultTableModel(cols, 0) { public boolean isCellEditable(int r, int c) { return false; } };
            JTable table = new JTable(supplierModel);
            JPanel panel = new JPanel(new BorderLayout());
            panel.add(new JScrollPane(table), BorderLayout.CENTER);
            JPanel btns = new JPanel();
            JButton add = new JButton("Добавить"), edit = new JButton("Редактировать"), del = new JButton("Удалить");
            btns.add(add); btns.add(edit); btns.add(del);
            panel.add(btns, BorderLayout.SOUTH);
            add.addActionListener(e -> editSupplier(-1));
            edit.addActionListener(e -> { int r = table.getSelectedRow(); if (r >= 0) editSupplier(r); else JOptionPane.showMessageDialog(this, "Выберите строку"); });
            del.addActionListener(e -> { int r = table.getSelectedRow(); if (r >= 0) { service.deleteSupplier(service.getSuppliers().get(r).getSupplierId()); refreshSupplier(); } else JOptionPane.showMessageDialog(this, "Выберите строку"); });
            refreshSupplier();
            return panel;
        }

        private void refreshSupplier() {
            supplierModel.setRowCount(0);
            for (Supplier s : service.getSuppliers()) supplierModel.addRow(new Object[]{s.getSupplierId(), s.getName(), s.getContactPerson(), s.getPhone(), s.getEmail()});
        }

        private void editSupplier(int idx) {
            boolean isNew = idx < 0;
            Supplier ex = isNew ? null : service.getSuppliers().get(idx);
            JTextField idF = new JTextField(isNew ? "" : ex.getSupplierId(), 15);
            JTextField nameF = new JTextField(isNew ? "" : ex.getName(), 15);
            JTextField contactF = new JTextField(isNew ? "" : ex.getContactPerson(), 15);
            JTextField phoneF = new JTextField(isNew ? "" : ex.getPhone(), 15);
            JTextField emailF = new JTextField(isNew ? "" : ex.getEmail(), 15);
            JPanel form = new JPanel(new GridLayout(0, 2, 5, 5));
            form.add(new JLabel("ID:")); form.add(idF);
            form.add(new JLabel("Название:")); form.add(nameF);
            form.add(new JLabel("Контакт:")); form.add(contactF);
            form.add(new JLabel("Телефон:")); form.add(phoneF);
            form.add(new JLabel("Email:")); form.add(emailF);
            if (JOptionPane.showConfirmDialog(this, form, isNew ? "Добавить" : "Редактировать", JOptionPane.OK_CANCEL_OPTION) == JOptionPane.OK_OPTION) {
                try {
                    String id = idF.getText().trim();
                    String name = nameF.getText().trim();
                    if (id.isEmpty() || name.isEmpty()) { JOptionPane.showMessageDialog(this, "ID и Название обязательны"); return; }
                    Supplier ns = new Supplier(id, name, contactF.getText().trim(), phoneF.getText().trim(), emailF.getText().trim());
                    if (isNew) service.addSupplier(ns); else { service.getSuppliers().set(idx, ns); service.saveAll(); }
                    refreshSupplier();
                } catch (Exception e) { JOptionPane.showMessageDialog(this, "Ошибка: " + e.getMessage()); }
            }
        }

        private JPanel createInventoryTab() {
            String[] cols = {"ID", "Поставщик", "Реактив", "Кол-во", "Цена", "Дата"};
            inventoryModel = new DefaultTableModel(cols, 0) { public boolean isCellEditable(int r, int c) { return false; } };
            JTable table = new JTable(inventoryModel);
            JPanel panel = new JPanel(new BorderLayout());
            panel.add(new JScrollPane(table), BorderLayout.CENTER);
            JPanel btns = new JPanel();
            JButton add = new JButton("Добавить"), edit = new JButton("Редактировать"), del = new JButton("Удалить");
            btns.add(add); btns.add(edit); btns.add(del);
            panel.add(btns, BorderLayout.SOUTH);
            add.addActionListener(e -> editInventory(-1));
            edit.addActionListener(e -> { int r = table.getSelectedRow(); if (r >= 0) editInventory(r); else JOptionPane.showMessageDialog(this, "Выберите строку"); });
            del.addActionListener(e -> { int r = table.getSelectedRow(); if (r >= 0) { service.deleteInventory(service.getInventories().get(r).getInventoryId()); refreshInventory(); } else JOptionPane.showMessageDialog(this, "Выберите строку"); });
            refreshInventory();
            return panel;
        }

        private void refreshInventory() {
            inventoryModel.setRowCount(0);
            for (Inventory i : service.getInventories()) inventoryModel.addRow(new Object[]{i.getInventoryId(), i.getSupplierId(), i.getReagentId(), i.getQuantity(), i.getUnitPrice(), i.getRestockDate()});
        }

        private void editInventory(int idx) {
            boolean isNew = idx < 0;
            Inventory ex = isNew ? null : service.getInventories().get(idx);
            JTextField idF = new JTextField(isNew ? "" : ex.getInventoryId(), 15);
            JComboBox<String> supC = new JComboBox<>();
            supC.addItem("-- выберите --");
            for (Supplier s : service.getSuppliers()) supC.addItem(s.getSupplierId() + " - " + s.getName());
            if (ex != null) for (int i = 1; i < supC.getItemCount(); i++) if (supC.getItemAt(i).startsWith(ex.getSupplierId())) { supC.setSelectedIndex(i); break; }
            JComboBox<String> reagC = new JComboBox<>();
            reagC.addItem("-- выберите --");
            for (Reagent r : service.getReagents()) reagC.addItem(r.getReagentId() + " - " + r.getName());
            if (ex != null) for (int i = 1; i < reagC.getItemCount(); i++) if (reagC.getItemAt(i).startsWith(ex.getReagentId())) { reagC.setSelectedIndex(i); break; }
            JTextField qtyF = new JTextField(isNew ? "0" : String.valueOf(ex.getQuantity()), 15);
            JTextField priceF = new JTextField(isNew ? "0" : String.valueOf(ex.getUnitPrice()), 15);
            JPanel form = new JPanel(new GridLayout(0, 2, 5, 5));
            form.add(new JLabel("ID:")); form.add(idF);
            form.add(new JLabel("Поставщик:")); form.add(supC);
            form.add(new JLabel("Реактив:")); form.add(reagC);
            form.add(new JLabel("Количество:")); form.add(qtyF);
            form.add(new JLabel("Цена:")); form.add(priceF);
            if (JOptionPane.showConfirmDialog(this, form, isNew ? "Добавить" : "Редактировать", JOptionPane.OK_CANCEL_OPTION) == JOptionPane.OK_OPTION) {
                try {
                    String id = idF.getText().trim();
                    if (id.isEmpty()) { JOptionPane.showMessageDialog(this, "ID обязателен"); return; }
                    String sel1 = (String) supC.getSelectedItem();
                    String sel2 = (String) reagC.getSelectedItem();
                    if (sel1 == null || sel1.startsWith("--")) { JOptionPane.showMessageDialog(this, "Выберите поставщика"); return; }
                    if (sel2 == null || sel2.startsWith("--")) { JOptionPane.showMessageDialog(this, "Выберите реактив"); return; }
                    String supId = sel1.split(" - ")[0];
                    String reagId = sel2.split(" - ")[0];
                    double qty = Double.parseDouble(qtyF.getText().trim());
                    double price = Double.parseDouble(priceF.getText().trim());
                    Inventory ni = new Inventory(id, supId, reagId, qty, price, LocalDateTime.now());
                    if (isNew) service.addInventory(ni); else { service.getInventories().set(idx, ni); service.saveAll(); }
                    refreshInventory();
                } catch (NumberFormatException e) { JOptionPane.showMessageDialog(this, "Количество и цена должны быть числами"); }
            }
        }
    }
}

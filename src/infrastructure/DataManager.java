package infrastructure;

import java.io.*;
import java.nio.file.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

import domain.*;




public class DataManager {
    private static final String FILE = "data/lab.json";
    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    public static List<Reagent> loadReagents() {
        return loadList("reagents", Reagent.class);
    }
    public static List<Experiment> loadExperiments() {
        return loadList("experiments", Experiment.class);
    }
    public static List<Laboratory> loadLaboratories() {
        return loadList("laboratories", Laboratory.class);
    }
    public static List<Test> loadTests() {
        return loadList("tests", Test.class);
    }
    public static List<Supplier> loadSuppliers() {
        return loadList("suppliers", Supplier.class);
    }
    public static List<Inventory> loadInventories() {
        return loadList("inventories", Inventory.class);
    }

    public static void saveReagents(List<Reagent> list) { saveSection("reagents", list); }
    public static void saveExperiments(List<Experiment> list) { saveSection("experiments", list); }
    public static void saveLaboratories(List<Laboratory> list) { saveSection("laboratories", list); }
    public static void saveTests(List<Test> list) { saveSection("tests", list); }
    public static void saveSuppliers(List<Supplier> list) { saveSection("suppliers", list); }
    public static void saveInventories(List<Inventory> list) { saveSection("inventories", list); }

    private static String loadFile() {
        try { return new String(Files.readAllBytes(Paths.get(FILE)), "UTF-8"); }
        catch (IOException e) { return null; }
    }

    private static void saveFile(String content) {
        try {
            new File(FILE).getParentFile().mkdirs();
            Files.write(Paths.get(FILE), content.getBytes("UTF-8"));
        } catch (IOException e) { e.printStackTrace(); }
    }

    private static <T> List<T> loadList(String key, Class<T> cls) {
        String json = loadFile();
        if (json == null) return new ArrayList<>();
        List<T> list = new ArrayList<>();
        String section = extractSection(json, key);
        if (section == null) return list;
        List<Map<String, String>> objects = parseJsonArray(section);
        for (Map<String, String> m : objects) {
            Object obj = createObject(cls, m);
            if (obj != null) list.add(cls.cast(obj));
        }
        return list;
    }

    private static Object createObject(Class<?> cls, Map<String, String> m) {
        try {
            if (cls == Reagent.class) {
                String type = m.getOrDefault("type", "LiquidReagent");
                String id = m.get("id"), name = m.get("name"), unit = m.get("unit");
                String exp = m.get("expirationDate"), loc = m.get("storageLocation");
                double qty = Double.parseDouble(m.getOrDefault("quantity", "0"));
                if (type.equals("LiquidReagent")) {
                    return new LiquidReagent(id, name, qty, unit, exp, loc,
                        Double.parseDouble(m.getOrDefault("viscosity", "0")),
                        Boolean.parseBoolean(m.getOrDefault("flammable", "false")));
                } else if (type.equals("SolidReagent")) {
                    return new SolidReagent(id, name, qty, unit, exp, loc,
                        m.getOrDefault("granularity", ""), m.getOrDefault("hazardClass", ""));
                } else if (type.equals("GasReagent")) {
                    return new GasReagent(id, name, qty, unit, exp, loc,
                        Double.parseDouble(m.getOrDefault("pressure", "0")),
                        m.getOrDefault("containerType", ""));
                }
            } else if (cls == Experiment.class) {
                LocalDateTime start = parseDate(m.get("startDate"));
                LocalDateTime end = parseDate(m.get("endDate"));
                String idsStr = m.getOrDefault("usedReagentIds", "");
                List<String> ids = new ArrayList<>();
                if (!idsStr.isEmpty()) {
                    for (String part : idsStr.split(",")) {
                        String clean = part.trim().replace("\"", "");
                        if (!clean.isEmpty()) ids.add(clean);
                    }
                }
                return new Experiment(m.get("id"), m.get("name"), m.get("laboratoryId"),
                    start, end, m.get("status"), ids);
            } else if (cls == Laboratory.class) {
                return new Laboratory(m.get("id"), m.get("name"), m.get("location"),
                    m.get("manager"), m.get("email"));
            } else if (cls == Test.class) {
                return new Test(m.get("id"), m.get("experimentId"), m.get("reagentId"),
                    Double.parseDouble(m.getOrDefault("quantityUsed", "0")), m.get("result"));
            } else if (cls == Supplier.class) {
                return new Supplier(m.get("id"), m.get("name"), m.get("contactPerson"),
                    m.get("phone"), m.get("email"));
            } else if (cls == Inventory.class) {
                return new Inventory(m.get("id"), m.get("supplierId"), m.get("reagentId"),
                    Double.parseDouble(m.getOrDefault("quantity", "0")),
                    Double.parseDouble(m.getOrDefault("unitPrice", "0")),
                    LocalDateTime.parse(m.get("restockDate"), FMT));
            }
        } catch (Exception e) { e.printStackTrace(); }
        return null;
    }

    private static void saveSection(String key, List<?> list) {
        String json = loadFile();
        if (json == null) json = "{\n}\n";
        String newSection = toJson(list);
        String pattern = "\"" + key + "\": [";
        int idx = json.indexOf(pattern);
        if (idx >= 0) {
            int start = idx + pattern.length() - 1;
            int end = findClosingBracket(json, start);
            json = json.substring(0, start) + newSection + json.substring(end + 1);
        } else {
            json = json.replace("}", "  \"" + key + "\": " + newSection + "\n}");
        }
        saveFile(json);
    }

    private static String toJson(List<?> list) {
        if (list == null) return "[]";
        StringBuilder sb = new StringBuilder();
        sb.append("[\n");
        for (int i = 0; i < list.size(); i++) {
            Object o = list.get(i);
            sb.append("  {");
            if (o instanceof Reagent) {
                Reagent r = (Reagent) o;
                sb.append("\"id\":\"").append(esc(r.getReagentId())).append("\",");
                sb.append("\"name\":\"").append(esc(r.getName())).append("\",");
                sb.append("\"quantity\":").append(r.getQuantity()).append(",");
                sb.append("\"unit\":\"").append(esc(r.getUnit())).append("\",");
                sb.append("\"expirationDate\":\"").append(esc(r.getExpirationDate())).append("\",");
                sb.append("\"storageLocation\":\"").append(esc(r.getStorageLocation())).append("\",");
                sb.append("\"type\":\"").append(r.getClass().getSimpleName()).append("\"");
                if (r instanceof LiquidReagent) {
                    LiquidReagent lr = (LiquidReagent) r;
                    sb.append(",\"viscosity\":").append(lr.getViscosity());
                    sb.append(",\"flammable\":").append(lr.isFlammable());
                } else if (r instanceof SolidReagent) {
                    SolidReagent sr = (SolidReagent) r;
                    sb.append(",\"granularity\":\"").append(esc(sr.getGranularity())).append("\"");
                    sb.append(",\"hazardClass\":\"").append(esc(sr.getHazardClass())).append("\"");
                } else if (r instanceof GasReagent) {
                    GasReagent gr = (GasReagent) r;
                    sb.append(",\"pressure\":").append(gr.getPressure());
                    sb.append(",\"containerType\":\"").append(esc(gr.getContainerType())).append("\"");
                }
            } else if (o instanceof Laboratory) {
                Laboratory l = (Laboratory) o;
                sb.append("\"id\":\"").append(esc(l.getLaboratoryId())).append("\",");
                sb.append("\"name\":\"").append(esc(l.getName())).append("\",");
                sb.append("\"location\":\"").append(esc(l.getLocation())).append("\",");
                sb.append("\"manager\":\"").append(esc(l.getManager())).append("\",");
                sb.append("\"email\":\"").append(esc(l.getContactEmail())).append("\"");
            } else if (o instanceof Experiment) {
                Experiment e = (Experiment) o;
                sb.append("\"id\":\"").append(esc(e.getExperimentId())).append("\",");
                sb.append("\"name\":\"").append(esc(e.getName())).append("\",");
                sb.append("\"laboratoryId\":\"").append(esc(e.getLaboratoryId())).append("\",");
                sb.append("\"startDate\":").append(e.getStartDate() == null ? "null" : "\"" + e.getStartDate().format(FMT) + "\"").append(",");
                sb.append("\"endDate\":").append(e.getEndDate() == null ? "null" : "\"" + e.getEndDate().format(FMT) + "\"").append(",");
                sb.append("\"status\":\"").append(esc(e.getStatus())).append("\",");
                sb.append("\"usedReagentIds\":[");
                List<String> ids = e.getUsedReagentIds();
                if (ids != null) for (int j = 0; j < ids.size(); j++) { sb.append("\"").append(esc(ids.get(j))).append("\""); if (j < ids.size()-1) sb.append(","); }
                sb.append("]");
            } else if (o instanceof Test) {
                Test t = (Test) o;
                sb.append("\"id\":\"").append(esc(t.getTestId())).append("\",");
                sb.append("\"experimentId\":\"").append(esc(t.getExperimentId())).append("\",");
                sb.append("\"reagentId\":\"").append(esc(t.getReagentId())).append("\",");
                sb.append("\"quantityUsed\":").append(t.getQuantityUsed()).append(",");
                sb.append("\"result\":\"").append(esc(t.getResult())).append("\"");
            } else if (o instanceof Supplier) {
                Supplier s = (Supplier) o;
                sb.append("\"id\":\"").append(esc(s.getSupplierId())).append("\",");
                sb.append("\"name\":\"").append(esc(s.getName())).append("\",");
                sb.append("\"contactPerson\":\"").append(esc(s.getContactPerson())).append("\",");
                sb.append("\"phone\":\"").append(esc(s.getPhone())).append("\",");
                sb.append("\"email\":\"").append(esc(s.getEmail())).append("\"");
            } else if (o instanceof Inventory) {
                Inventory inv = (Inventory) o;
                sb.append("\"id\":\"").append(esc(inv.getInventoryId())).append("\",");
                sb.append("\"supplierId\":\"").append(esc(inv.getSupplierId())).append("\",");
                sb.append("\"reagentId\":\"").append(esc(inv.getReagentId())).append("\",");
                sb.append("\"quantity\":").append(inv.getQuantity()).append(",");
                sb.append("\"unitPrice\":").append(inv.getUnitPrice()).append(",");
                sb.append("\"restockDate\":\"").append(inv.getRestockDate().format(FMT)).append("\"");
            }
            sb.append("}");
            if (i < list.size() - 1) sb.append(",");
            sb.append("\n");
        }
        sb.append("]");
        return sb.toString();
    }

    private static String esc(String s) {
        if (s == null) return "";
        return s.replace("\\", "\\\\").replace("\"", "\\\"").replace("\n", "\\n").replace("\r", "\\r");
    }

    private static List<Map<String, String>> parseJsonArray(String json) {
        List<Map<String, String>> result = new ArrayList<>();
        if (json == null || json.trim().isEmpty()) return result;
        json = json.trim();
        if (json.charAt(0) != '[') return result;
        json = json.substring(1, json.length() - 1).trim();
        if (json.isEmpty()) return result;
        int i = 0;
        while (i < json.length()) {
            if (json.charAt(i) == '{') {
                int end = findMatchingBrace(json, i);
                String obj = json.substring(i + 1, end);
                result.add(parseObject(obj));
                i = end + 1;
            } else { i++; }
        }
        return result;
    }

    private static int findMatchingBrace(String s, int start) {
        int depth = 0;
        boolean inStr = false;
        for (int i = start; i < s.length(); i++) {
            char c = s.charAt(i);
            if (c == '"' && (i == 0 || s.charAt(i-1) != '\\')) inStr = !inStr;
            if (!inStr) {
                if (c == '{') depth++;
                else if (c == '}') { depth--; if (depth == 0) return i; }
            }
        }
        return s.length() - 1;
    }

    private static int findClosingBracket(String s, int start) {
        int depth = 0;
        boolean inStr = false;
        for (int i = start; i < s.length(); i++) {
            char c = s.charAt(i);
            if (c == '"' && (i == 0 || s.charAt(i-1) != '\\')) inStr = !inStr;
            if (!inStr) {
                if (c == '[') depth++;
                else if (c == ']') { depth--; if (depth == 0) return i; }
            }
        }
        return s.length() - 1;
    }

    private static Map<String, String> parseObject(String obj) {
        Map<String, String> map = new LinkedHashMap<>();
        int i = 0;
        while (i < obj.length()) {
            while (i < obj.length() && (obj.charAt(i) == ',' || obj.charAt(i) == ' ' || obj.charAt(i) == '\n' || obj.charAt(i) == '\r')) i++;
            if (i >= obj.length()) break;
            if (obj.charAt(i) != '"') { i++; continue; }
            int keyEnd = obj.indexOf('"', i + 1);
            String key = obj.substring(i + 1, keyEnd);
            i = keyEnd + 1;
            while (i < obj.length() && obj.charAt(i) != ':') i++;
            i++;
            while (i < obj.length() && (obj.charAt(i) == ' ' || obj.charAt(i) == '\n')) i++;
            String value;
            if (i < obj.length() && obj.charAt(i) == '"') {
                int valEnd = findClosingQuote(obj, i + 1);
                value = obj.substring(i + 1, valEnd).replace("\\\"", "\"").replace("\\n", "\n");
                i = valEnd + 1;
            } else if (i < obj.length() && obj.substring(i).startsWith("null")) {
                value = "null";
                i += 4;
            } else if (i < obj.length() && obj.charAt(i) == '[') {
                int arrEnd = findClosingBracket(obj, i);
                value = obj.substring(i + 1, arrEnd);
                i = arrEnd + 1;
            } else {
                int valEnd = i;
                while (valEnd < obj.length() && obj.charAt(valEnd) != ',' && obj.charAt(valEnd) != '}' && obj.charAt(valEnd) != '\n') valEnd++;
                value = obj.substring(i, valEnd).trim();
                i = valEnd;
            }
            map.put(key, value);
        }
        return map;
    }

    private static int findClosingQuote(String s, int start) {
        for (int i = start; i < s.length(); i++) {
            if (s.charAt(i) == '"' && s.charAt(i-1) != '\\') return i;
        }
        return s.length();
    }

    private static String extractSection(String json, String key) {
        if (json == null) return null;
        String pattern = "\"" + key + "\"";
        int idx = json.indexOf(pattern);
        if (idx < 0) return null;
        int start = json.indexOf('[', idx);
        if (start < 0) return null;
        int end = findClosingBracket(json, start);
        return json.substring(start, end + 1);
    }

    private static LocalDateTime parseDate(String s) {
        if (s == null || s.equals("null")) return null;
        try { return LocalDateTime.parse(s, FMT); } catch (Exception e) { return null; }
    }
}

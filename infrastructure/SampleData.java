package infrastructure;
import domain.*;
import java.time.LocalDateTime;
import java.util.*;
public final class SampleData {
    public static List<Reagent> reagents() {
        return Arrays.asList(
            new LiquidReagent("L001","Этанол",500,"мл","2026-12-01","Шкаф №1",1.2,true),
            new LiquidReagent("L002","Ацетон",8,"мл","2026-12-10","Шкаф №1",0.3,true),
            new SolidReagent("S001","Хлорид натрия",1000,"г","2028-06-15","Шкаф №2","порошок","3"),
            new SolidReagent("S002","Сульфат меди",5,"г","2027-01-20","Шкаф №3","кристалл","4"),
            new GasReagent("G001","Кислород",10,"л","2027-03-20","Газовая",150,"баллон"));
    }
    public static List<Laboratory> laboratories() {
        return Arrays.asList(
            new Laboratory("LAB1","Лаборатория органической химии","Москва","Иванов И.И.","org@lab.ru"),
            new Laboratory("LAB2","Лаборатория неорганики","Питер","Петров П.П.","inorg@lab.ru"),
            new Laboratory("LAB3","Лаборатория газов","Казань","Сидоров С.С.","gas@lab.ru"));
    }
    public static List<Experiment> experiments() {
        return Arrays.asList(
            new Experiment("E1","Синтез этанола","LAB1",LocalDateTime.now().minusMonths(2),LocalDateTime.now().minusMonths(1),"COMPLETED",Arrays.asList("L001","S001")),
            new Experiment("E2","Окисление ацетона","LAB1",LocalDateTime.now().minusMonths(1),LocalDateTime.now().minusDays(5),"COMPLETED",Arrays.asList("L002","G001")),
            new Experiment("E3","Получение медного купороса","LAB2",LocalDateTime.now().minusDays(10),null,"IN_PROGRESS",Arrays.asList("S002","L001")),
            new Experiment("E4","Отменённый тест","LAB2",LocalDateTime.now().minusDays(3),null,"CANCELLED",Arrays.asList("G001")));
    }
    public static List<Test> tests() {
        return Arrays.asList(
            new Test("T1","E1","L001",120.5,"positive"),
            new Test("T2","E1","S001",50.0,"positive"),
            new Test("T3","E2","L002",30.0,"negative"),
            new Test("T4","E2","G001",5.0,"positive"),
            new Test("T5","E3","S002",2.5,"in_progress"));
    }
    public static List<Supplier> suppliers() {
        return Arrays.asList(
            new Supplier("SUP1","ХимСнаб","Алексеев А.","+7111","a@ximsnab.ru"),
            new Supplier("SUP2","РеактивТорг","Борисов Б.","+7222","b@reaktiv.ru"));
    }
    public static List<Inventory> inventories() {
        return Arrays.asList(
            new Inventory("I1","SUP1","L001",1000,15.0,LocalDateTime.now().minusDays(40)),
            new Inventory("I2","SUP1","L001",500,15.5,LocalDateTime.now().minusDays(20)),
            new Inventory("I3","SUP2","S001",2000,5.0,LocalDateTime.now().minusDays(30)),
            new Inventory("I4","SUP2","S002",50,80.0,LocalDateTime.now().minusDays(10)),
            new Inventory("I5","SUP1","G001",20,200.0,LocalDateTime.now().minusDays(5)));
    }
}

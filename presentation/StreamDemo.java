package presentation;

import application.LabAnalytics;
import domain.port.LabDataStore;
import infrastructure.InMemoryDataStore;
import infrastructure.SampleData;

public class StreamDemo {
    public static void main(String[] args) {
        LabDataStore store = new InMemoryDataStore(
            SampleData.reagents(), SampleData.experiments(), SampleData.tests(),
            SampleData.laboratories(), SampleData.suppliers(), SampleData.inventories());
        LabAnalytics analytics = new LabAnalytics(store);
        new ConsoleReporter(analytics, store).printAll();
    }
}

package domain;

import java.time.LocalDateTime;
import java.util.List;




public class Inventory {
    private String inventoryId;
    private String supplierId;
    private String reagentId;
    private double quantity;
    private double unitPrice;
    private LocalDateTime restockDate;

    public Inventory(String inventoryId, String supplierId, String reagentId,
                     double quantity, double unitPrice, LocalDateTime restockDate) {
        this.inventoryId = inventoryId;
        this.supplierId = supplierId;
        this.reagentId = reagentId;
        this.quantity = quantity;
        this.unitPrice = unitPrice;
        this.restockDate = restockDate;
    }

    public String getInventoryId() { return inventoryId; }
    public String getSupplierId() { return supplierId; }
    public String getReagentId() { return reagentId; }
    public double getQuantity() { return quantity; }
    public double getUnitPrice() { return unitPrice; }
    public LocalDateTime getRestockDate() { return restockDate; }
    public double getTotalSum() { return quantity * unitPrice; }
}
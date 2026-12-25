package domain;



public class Test {
    private String testId;
    private String experimentId;
    private String reagentId;
    private double quantityUsed;
    private String result;

    public Test(String testId, String experimentId, String reagentId, double quantityUsed, String result) {
        this.testId = testId;
        this.experimentId = experimentId;
        this.reagentId = reagentId;
        this.quantityUsed = quantityUsed;
        this.result = result;
    }

    public String getTestId() { return testId; }
    public String getExperimentId() { return experimentId; }
    public String getReagentId() { return reagentId; }
    public double getQuantityUsed() { return quantityUsed; }
    public String getResult() { return result; }

    @Override
    public String toString() {
        return String.format("Тест [%s]: реактив %s, исп. %.2f, результат: %s",
                testId, reagentId, quantityUsed, result);
    }
}
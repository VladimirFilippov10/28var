package domain;

import java.time.LocalDateTime;
import java.util.List;




public class Experiment {
    private String experimentId;
    private String name;
    private String laboratoryId;
    private LocalDateTime startDate;
    private LocalDateTime endDate;
    private String status; // IN_PROGRESS, COMPLETED, CANCELLED
    private List<String> usedReagentIds; // ID реактивов, использованных в эксперименте

    public Experiment(String experimentId, String name, String laboratoryId,
                      LocalDateTime startDate, LocalDateTime endDate,
                      String status, List<String> usedReagentIds) {
        this.experimentId = experimentId;
        this.name = name;
        this.laboratoryId = laboratoryId;
        this.startDate = startDate;
        this.endDate = endDate;
        this.status = status;
        this.usedReagentIds = usedReagentIds;
    }

    public String getExperimentId() { return experimentId; }
    public String getName() { return name; }
    public String getLaboratoryId() { return laboratoryId; }
    public LocalDateTime getStartDate() { return startDate; }
    public LocalDateTime getEndDate() { return endDate; }
    public String getStatus() { return status; }
    public List<String> getUsedReagentIds() { return usedReagentIds; }

    @Override
    public String toString() {
        return String.format("Эксп. [%s] '%s' | Лаб: %s | Статус: %s | Реагентов: %d",
                experimentId, name, laboratoryId, status,
                usedReagentIds == null ? 0 : usedReagentIds.size());
    }
}
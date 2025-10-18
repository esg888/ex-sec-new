package example.ex_sec.Statistics;

import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Data
@Document(collection = "statistics_events")
public class StatisticsEventDocument {
    @Id
    private String id;
    private String eventType; // "REGISTRATION" or "BOOKING"
    private String payloadJson; // JSON строка с данными события
    private Long userId;
    private String createdAt; // ISO-строка времени
    public StatisticsEventDocument() {}
}
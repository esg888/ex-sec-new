package example.ex_sec.Statistics;


import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.io.PrintWriter;
import java.util.List;

@Service
@RequiredArgsConstructor
public class StatisticsExportService {

    private final StatisticsEventRepository statisticsEventRepository;

    public void exportAllStatisticsToCsv(PrintWriter writer) {
        List<StatisticsEventDocument> events = statisticsEventRepository.findAll();

        writer.println("eventType,userId,createdAt,payloadJson");

        for (StatisticsEventDocument event : events) {
            writer.printf("%s,%d,%s,\"%s\"\n",
                    event.getEventType(),
                    event.getUserId(),
                    event.getCreatedAt(),
                    event.getPayloadJson().replace("\"", "\"\"")); // экранирование
        }
        writer.flush();
    }
}

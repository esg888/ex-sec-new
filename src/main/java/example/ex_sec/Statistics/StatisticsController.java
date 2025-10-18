package example.ex_sec.Statistics;


import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.io.IOException;
import java.time.Instant;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/statistics")
@RequiredArgsConstructor
public class StatisticsController {

    private final StatisticsExportService exportService;
    private final StatisticsEventRepository statisticsEventRepository;

    @GetMapping("/export/csv")
    @PreAuthorize("hasRole('ADMIN')")
    public void exportStatisticsToCsv(HttpServletResponse response) throws IOException {
        response.setContentType("text/csv");
        response.setHeader(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"statistics.csv\"");
        exportService.exportAllStatisticsToCsv(response.getWriter());
    }

    // Endpoint для проверки количества записей
    @GetMapping("/count")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Map<String, Object>> getStatisticsCount() {
        long count = statisticsEventRepository.count();
        Map<String, Object> response = new HashMap<>();
        response.put("count", count);
        response.put("timestamp", Instant.now());
        return ResponseEntity.ok(response);
    }
}
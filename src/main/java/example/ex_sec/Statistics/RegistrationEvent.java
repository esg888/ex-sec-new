package example.ex_sec.Statistics;
import lombok.Data;
import java.time.Instant;

@Data
public class RegistrationEvent {
    private Long userId;
    private Instant registeredAt;
}
package example.ex_sec.Filter;
import example.ex_sec.Entity.Room;
import example.ex_sec.Entity.RoomFilter;
import example.ex_sec.Utils.DateUtils;
import jakarta.persistence.criteria.*;
import org.springframework.data.jpa.domain.Specification;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class RoomSpecification {

    public static Specification<Room> byFilter(RoomFilter filter) {
        return (root, query, criteriaBuilder) -> {
            List<Predicate> predicates = new ArrayList<>();

            // ... (существующие условия фильтрации по другим полям) ...

            // Условие для проверки дат, если указаны checkIn и checkOut
            if (filter.getCheckIn() != null && filter.getCheckOut() != null) {
                // Генерируем список всех дат между checkIn и checkOut
                List<LocalDate> requiredDates = DateUtils.getDatesBetween(filter.getCheckIn(), filter.getCheckOut());

                // Создаем условие: комната не должна иметь ни одной unavailableDate из списка requiredDates
                for (LocalDate date : requiredDates) {
                    // Для каждой даты проверяем, что она НЕ содержится в unavailableDates комнаты
                    Predicate dateNotUnavailable = criteriaBuilder.isNotMember(date, root.get("unavailableDates"));
                    predicates.add(dateNotUnavailable);
                }
            }

            return criteriaBuilder.and(predicates.toArray(new Predicate[0]));
        };
    }
}
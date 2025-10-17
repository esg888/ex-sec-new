package example.ex_sec.Filter;

import example.ex_sec.Entity.Hotel;
import example.ex_sec.Entity.HotelFilter;
import org.springframework.data.jpa.domain.Specification;
import jakarta.persistence.criteria.Predicate;
import java.util.ArrayList;
import java.util.List;

public class HotelSpecification {

    public static Specification<Hotel> byFilter(HotelFilter filter) {
        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();

            if (filter.getIdHotel() != null) {
                predicates.add(cb.equal(root.get("idHotel"), filter.getIdHotel()));
            }
            if (filter.getNameHotel() != null && !filter.getNameHotel().isBlank()) {
                predicates.add(cb.like(cb.lower(root.get("nameHotel")),
                        "%" + filter.getNameHotel().toLowerCase() + "%"));
            }
            if (filter.getTitle() != null && !filter.getTitle().isBlank()) {
                predicates.add(cb.like(cb.lower(root.get("title")),
                        "%" + filter.getTitle().toLowerCase() + "%"));
            }
            if (filter.getCity() != null && !filter.getCity().isBlank()) {
                predicates.add(cb.like(cb.lower(root.get("city")),
                        "%" + filter.getCity().toLowerCase() + "%"));
            }
            if (filter.getAddress() != null && !filter.getAddress().isBlank()) {
                predicates.add(cb.like(cb.lower(root.get("address")),
                        "%" + filter.getAddress().toLowerCase() + "%"));
            }
            if (filter.getDistanceFromCenter() != null) {
                predicates.add(cb.equal(root.get("distanceFromCenter"), filter.getDistanceFromCenter()));
            }
            if (filter.getRating() != null) {
                predicates.add(cb.equal(root.get("rating"), filter.getRating()));
            }
            if (filter.getNumberOfRatings() != null) {
                predicates.add(cb.equal(root.get("numberOfRatings"), filter.getNumberOfRatings()));
            }

            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }
}
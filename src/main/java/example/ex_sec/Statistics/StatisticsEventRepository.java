package example.ex_sec.Statistics;
import org.springframework.data.mongodb.repository.MongoRepository;


public interface StatisticsEventRepository extends MongoRepository<StatisticsEventDocument, String> {
}
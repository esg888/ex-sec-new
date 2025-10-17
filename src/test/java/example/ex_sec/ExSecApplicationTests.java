package example.ex_sec;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

@SpringBootTest
@ActiveProfiles("test") // Убедитесь, что эта аннотация присутствует
class ExSecApplicationTests {

	@Test
	void contextLoads() {
		// Тест проверяет, что контекст Spring загружается без ошибок
	}
}
package example.ex_sec.Config;

import example.ex_sec.Statistics.BookingEvent;
import example.ex_sec.Statistics.RegistrationEvent;
import lombok.RequiredArgsConstructor;
import org.apache.kafka.clients.producer.ProducerConfig;
import org.apache.kafka.common.serialization.StringSerializer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.kafka.core.DefaultKafkaProducerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.core.ProducerFactory;
import org.springframework.kafka.support.serializer.JsonSerializer;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

import java.util.HashMap;
import java.util.Map;


@Configuration
@EnableWebSecurity
@EnableMethodSecurity
@RequiredArgsConstructor
public class Config {
    private final UserDetailsService userDetailsService;

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/api/reg/**").permitAll()
                        .requestMatchers(HttpMethod.GET, "/api/hotels").hasAnyRole("USER", "ADMIN")
                        .requestMatchers(HttpMethod.GET, "/api/hotels/*").hasAnyRole("USER", "ADMIN") // Например, /api/hotels/1
                        .requestMatchers(HttpMethod.PATCH, "/api/hotels/*/rating").hasAnyRole("USER", "ADMIN")
                        .requestMatchers(HttpMethod.POST, "/api/hotels", "/api/hotels/*").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.PUT, "/api/hotels", "/api/hotels/*").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.DELETE, "/api/hotels", "/api/hotels/*").hasRole("ADMIN")

                        .requestMatchers(HttpMethod.GET, "/api/rooms").hasAnyRole("USER", "ADMIN")
                        .requestMatchers(HttpMethod.GET, "/api/rooms/*").hasAnyRole("USER", "ADMIN")
                        .requestMatchers(HttpMethod.POST, "/api/rooms", "/api/rooms/*").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.PUT, "/api/rooms", "/api/rooms/*").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.DELETE, "/api/rooms", "/api/rooms/*").hasRole("ADMIN")

                        .requestMatchers(HttpMethod.GET, "/api/users", "/api/users/*").hasAnyRole("USER", "ADMIN")

                        // Booking endpoints:
                        .requestMatchers(HttpMethod.GET, "/api/bookings").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.POST, "/api/bookings").hasAnyRole("USER", "ADMIN")
                        .requestMatchers(HttpMethod.PUT, "/api/bookings/**").hasAnyRole("USER", "ADMIN")
                        .requestMatchers(HttpMethod.GET, "/api/bookings/**").hasAnyRole("USER", "ADMIN")
                        .requestMatchers(HttpMethod.DELETE, "/api/bookings/**").hasAnyRole("USER", "ADMIN")
                        .requestMatchers(HttpMethod.GET, "/api/statistics/**").hasRole("ADMIN")

                        .anyRequest().authenticated()
                )
                .userDetailsService(userDetailsService)
                .httpBasic(Customizer.withDefaults())
                .csrf(csrf -> csrf.disable());
        return http.build();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    //kafka
    @Bean
    public ProducerFactory<String, RegistrationEvent> registrationEventProducerFactory() {
        Map<String, Object> configs = new HashMap<>();
        configs.put(ProducerConfig.BOOTSTRAP_SERVERS_CONFIG, "kafka:9092");
        configs.put(ProducerConfig.KEY_SERIALIZER_CLASS_CONFIG, StringSerializer.class);
        configs.put(ProducerConfig.VALUE_SERIALIZER_CLASS_CONFIG, JsonSerializer.class);
        return new DefaultKafkaProducerFactory<>(configs);
    }

    @Bean
    public KafkaTemplate<String, RegistrationEvent> registrationEventKafkaTemplate() {
        return new KafkaTemplate<>(registrationEventProducerFactory());
    }

    @Bean
    public ProducerFactory<String, BookingEvent> bookingEventProducerFactory() {
        Map<String, Object> configs = new HashMap<>();
        configs.put(ProducerConfig.BOOTSTRAP_SERVERS_CONFIG, "kafka:9092");
        configs.put(ProducerConfig.KEY_SERIALIZER_CLASS_CONFIG, StringSerializer.class);
        configs.put(ProducerConfig.VALUE_SERIALIZER_CLASS_CONFIG, JsonSerializer.class);
        return new DefaultKafkaProducerFactory<>(configs);
    }

    @Bean
    public KafkaTemplate<String, BookingEvent> bookingEventKafkaTemplate() {
        return new KafkaTemplate<>(bookingEventProducerFactory());
    }
}
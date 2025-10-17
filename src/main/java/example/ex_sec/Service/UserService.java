package example.ex_sec.Service;

import example.ex_sec.Entity.UserEntity;
import example.ex_sec.Entity.UserRoleEntity;
import example.ex_sec.Mapper.UserMapper;
import example.ex_sec.Repo.UserRepository;
import example.ex_sec.DTO.UserRequest;
import example.ex_sec.Statistics.RegistrationEvent;
import example.ex_sec.Statistics.StatisticsKafkaProducer;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import java.time.Instant;
import java.util.List;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final StatisticsKafkaProducer statisticsKafkaProducer;

    public UserEntity save(UserEntity userEntity) {
        if (userEntity.getPassword() == null) {
            throw new IllegalArgumentException("Password cannot be null");
        }
        userEntity.setPassword(passwordEncoder.encode(userEntity.getPassword()));
        userEntity.setRoles(userEntity.getRoles());
        UserEntity saved = userRepository.save(userEntity);

        // Отправка события регистрации пользователя
        RegistrationEvent event = new RegistrationEvent();
        event.setUserId(saved.getId());
        event.setRegisteredAt(Instant.now());
        statisticsKafkaProducer.sendRegistrationEvent(event);

        return saved;
    }

    public List<UserEntity> getAllUsers() {
        return userRepository.findAll();
    }

    public UserEntity findById(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("User not found with idBookingResponse: " + id));
    }

    public UserEntity updateUser(Long id, UserRequest userRequest, UserMapper userMapper) {
        UserEntity existingUser = findById(id);

        existingUser.setName(userRequest.getName());
        existingUser.setEmail(userRequest.getEmail());
        if (userRequest.getPassword() != null && !userRequest.getPassword().isEmpty()) {
            existingUser.setPassword(passwordEncoder.encode(userRequest.getPassword()));
        }

        List<UserRoleEntity> newRoles = userMapper.mapRoles(userRequest.getRoles());

        existingUser.getRoles().removeIf(role ->
                newRoles.stream().noneMatch(r -> r.getRole().equals(role.getRole()))
        );

        for (UserRoleEntity newRole : newRoles) {
            boolean exists = existingUser.getRoles().stream()
                    .anyMatch(role -> role.getRole().equals(newRole.getRole()));
            if (!exists) {
                newRole.setUser(existingUser);
                existingUser.getRoles().add(newRole);
            }
        }

        return userRepository.save(existingUser);
    }

    public void deleteUser(Long id) {
        userRepository.deleteById(id);
    }
}
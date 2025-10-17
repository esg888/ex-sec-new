package example.ex_sec.Controller;

import example.ex_sec.DTO.UserRequest;
import example.ex_sec.DTO.UserResponse;
import example.ex_sec.Entity.UserEntity;
import example.ex_sec.Mapper.UserMapper;
import example.ex_sec.Service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/reg")
public class AuthController {

    private final UserService userService;
    private final UserMapper userMapper;

    @PostMapping
    public ResponseEntity<?> registerUser(@Valid @RequestBody UserRequest userRequest) {
        try {
            System.out.println("Request password: " + userRequest.getPassword()); // Debug
            UserEntity userEntity = userMapper.toEntity(userRequest);
            System.out.println("Entity password: " + userEntity.getPassword()); // Debug

            userService.save(userEntity);
            UserResponse response = userMapper.toResponse(userEntity);
            return ResponseEntity.ok().body(response);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }


}
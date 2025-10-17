package example.ex_sec.Mapper;
import example.ex_sec.DTO.UserRequest;
import example.ex_sec.DTO.UserResponse;
import example.ex_sec.Entity.RoleType;
import example.ex_sec.Entity.UserEntity;
import example.ex_sec.Entity.UserRoleEntity;
import org.mapstruct.AfterMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import java.util.List;
import java.util.stream.Collectors;


@Mapper(componentModel = "spring")
public interface UserMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "password", source = "password")
    @Mapping(target = "roles", expression = "java(mapRoles(userRequest.getRoles()))")
    UserEntity toEntity(UserRequest userRequest);

    @Mapping(target = "roles", expression = "java(mapRolesToSimpleNames(userEntity.getRoles()))")
    UserResponse toResponse(UserEntity userEntity);

    default List<UserRoleEntity> mapRoles(List<String> roles) {
        if (roles == null) {
            return null;
        }

        return roles.stream()
                .map(role -> {
                    UserRoleEntity roleEntity = new UserRoleEntity();
                    roleEntity.setRole(RoleType.valueOf("ROLE_" + role.toUpperCase()));
                    return roleEntity;
                })
                .collect(Collectors.toList());
    }

    default List<String> mapRolesToSimpleNames(List<UserRoleEntity> roles) {
        if (roles == null) {
            return null;
        }

        return roles.stream()
                .map(roleEntity -> roleEntity.getRole().getSimpleName())
                .collect(Collectors.toList());
    }

    @AfterMapping
    default void afterMapping(UserRequest userRequest, @MappingTarget UserEntity userEntity) {
        // Устанавливаем связь пользователя с ролями
        if (userEntity.getRoles() != null) {
            userEntity.getRoles().forEach(role -> {
                if (role != null) {  // Добавленная проверка
                    role.setUser(userEntity);
                }
            });
        }
    }
}
package example.ex_sec.Repo;

import example.ex_sec.Entity.UserRoleEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface UserRolesJPA extends JpaRepository<UserRoleEntity, Long> {
}
package example.ex_sec.Entity;
import jakarta.persistence.*;
import lombok.*;
import java.util.ArrayList;
import java.util.List;
@Entity
@Table(name = "users")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false)
    private String name;

    @Column(nullable = false)
    private String password;

    @Column(unique = true, nullable = false)
    private String email;

    @OneToMany(mappedBy = "user", cascade = CascadeType.ALL, fetch = FetchType.EAGER, orphanRemoval = true)
    @Builder.Default
    private List<UserRoleEntity> roles = new ArrayList<>();

    public void setRoles(List<UserRoleEntity> roles) {
        this.roles = roles;
        if (roles != null) {
            for (UserRoleEntity role : roles) {
                if (role != null) {
                    role.setUser(this);
                }
            }
        }
    }
}
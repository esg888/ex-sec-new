package example.ex_sec.Entity;
public enum RoleType {
    ROLE_USER,
    ROLE_ADMIN;

    public String getSimpleName() {
        return this.name().replace("ROLE_", "");
    }

}
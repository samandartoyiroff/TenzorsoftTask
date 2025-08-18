package uz.tuit.tenzorsoft.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import uz.tuit.tenzorsoft.domain.Role;

public interface RoleRepository extends JpaRepository<Role, Long> {
}

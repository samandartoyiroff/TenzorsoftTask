package uz.tuit.tenzorsoft.component;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import uz.tuit.tenzorsoft.domain.Role;
import uz.tuit.tenzorsoft.domain.User;
import uz.tuit.tenzorsoft.model.RoleName;
import uz.tuit.tenzorsoft.repository.RoleRepository;
import uz.tuit.tenzorsoft.repository.UserRepository;

import java.util.Set;

@Component
@RequiredArgsConstructor
public class GenerateData implements CommandLineRunner {

    //private final PasswordEncoder passwordEncoder;

    private final UserRepository userRepository;

    private final RoleRepository roleRepository;

    @Value("${spring.jpa.hibernate.ddl-auto}")
    private String ddl;


    @Override
    public void run(String... args) {

        if (ddl.equals("create")) {

          /*  Role userRole = new Role(RoleName.ROLE_USER, "User");
            Role adminRole = new Role(RoleName.ROLE_ADMIN, "Admin");
            Role superAdminRole = new Role(RoleName.ROLE_SUPERADMIN, "SuperAdmin");
            roleRepository.save(userRole);
            roleRepository.save(adminRole);
            roleRepository.save(superAdminRole);

            User user = new User();
            user.setPassword(passwordEncoder.encode("123456"));
            user.setUsername("user01");
            user.setFullName("Java User Developer");
            user.setRoles(
                    Set.of(userRole)
            );
            userRepository.save(user);

            User admin = new User();
            admin.setPassword(passwordEncoder.encode("123456"));
            admin.setUsername("admin01");
            admin.setFullName("Java Admin Developer");
            admin.setRoles(
                    Set.of(adminRole, userRole)
            );
            userRepository.save(admin);

            User superAdmin = new User();
            superAdmin.setPassword(passwordEncoder.encode("123456"));
            superAdmin.setUsername("superadmin01");
            superAdmin.setFullName("Java SuperAdmin Developer");
            superAdmin.setRoles(
                    Set.of(superAdminRole, adminRole, userRole)
            );
            userRepository.save(superAdmin);*/

        }
    }

}

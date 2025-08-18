package uz.tuit.tenzorsoft.repository;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import uz.tuit.tenzorsoft.domain.Role;
import uz.tuit.tenzorsoft.model.RoleName;

import java.util.Optional;


@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class RoleRepositoryTest {

    @Autowired
    private RoleRepository roleRepository;

    @Test
    void saveTest(){

        Role userRole = new Role(RoleName.ROLE_USER, "User");
        Role save = roleRepository.save(userRole);
        Optional<Role> optionalRole = roleRepository.findById(save.getId());

        Assertions.assertTrue(optionalRole.isPresent());
        Assertions.assertEquals(userRole.getId(), optionalRole.get().getId());

    }


}
package uz.tuit.tenzorsoft.repository;

import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import uz.tuit.tenzorsoft.domain.User;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class UserRepositoryTest {

    @Autowired
    private UserRepository userRepository;

    private PasswordEncoder passwordEncoder;

    @BeforeEach
    void setUp() {
        passwordEncoder = new BCryptPasswordEncoder();
    }


    @Test
    @Order(1)
    void saveUserTest() {
        User user = new User();
        user.setUsername("samandar");
        user.setEmail("sam@mail.com");
        user.setPassword(passwordEncoder.encode("password"));
        User savedUser = userRepository.save(user);

        assertNotNull(savedUser.getId());
        assertEquals("samandar", savedUser.getUsername());

    }

    @Test
    @Order(2)
    void findByUsernameTest() {
        User user = new User();
        user.setUsername("ali");
        user.setEmail("ali@mail.com");
        user.setPassword(passwordEncoder.encode("password"));
        userRepository.save(user);

        Optional<User> found = userRepository.findByUsername("ali");

        assertTrue(found.isPresent());
        assertEquals("ali@mail.com", found.get().getEmail());
    }
}

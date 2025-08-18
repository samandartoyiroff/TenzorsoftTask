package uz.tuit.tenzorsoft;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cache.annotation.EnableCaching;

@SpringBootApplication
@EnableCaching
public class TenzorSoftApplication {

    public static void main(String[] args) {
        SpringApplication.run(TenzorSoftApplication.class, args);
    }

}

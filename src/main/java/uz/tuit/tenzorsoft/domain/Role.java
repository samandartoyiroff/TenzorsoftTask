package uz.tuit.tenzorsoft.domain;


import jakarta.persistence.*;
import lombok.*;
import org.springframework.security.core.GrantedAuthority;
import uz.tuit.tenzorsoft.model.RoleName;

import java.io.Serializable;

@Entity
@AllArgsConstructor
@NoArgsConstructor
@Setter
@Getter
@ToString
@Table(name = "roles")
public class Role implements GrantedAuthority {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    private RoleName name;

    private String description;

    @Override
    public String getAuthority() {
        return name.toString();
    }

    public Role(RoleName name, String description) {
        this.name = name;
        this.description = description;
    }
}

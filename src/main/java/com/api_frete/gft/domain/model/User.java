package com.api_frete.gft.domain.model;

import jakarta.persistence.*;
import lombok.*;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.List;

@Entity
@Table(name ="users")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(of = "id")
public class User implements UserDetails {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;

    private String login;

    private String password;

    @ElementCollection(fetch= FetchType.EAGER)
    @Enumerated(EnumType.STRING)
    private List<Roles> role;


    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return role.stream().map(role ->new SimpleGrantedAuthority("ROLE_"+role.name()))
                .toList();
    }
    @Override
    public String getPassword() {
        return password;
    }

    @Override
    public String getUsername() {
        return login;
    }


}

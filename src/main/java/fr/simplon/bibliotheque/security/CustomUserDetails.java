package fr.simplon.bibliotheque.security;

import lombok.AllArgsConstructor;
import lombok.NonNull;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import fr.simplon.bibliotheque.entity.User;

import java.util.Collection;
import java.util.List;

/**
 * Classe qui sert d'adapteur à mon entité métier User
 */
@AllArgsConstructor
public class CustomUserDetails implements UserDetails {

    private transient User user;

    @Override
    @NonNull
    public Collection<? extends GrantedAuthority> getAuthorities() {
        String role = user.getRole();
        String prefixedRole =
                role.startsWith("ROLE_")
                        ? role : "ROLE_" + role;
        return List.of(new SimpleGrantedAuthority(prefixedRole));
    }

    @Override
    public String getPassword() {
        return user.getPassword();
    }

    @Override
    @NonNull
    public String getUsername() {
        return user.getUsername();
    }
}

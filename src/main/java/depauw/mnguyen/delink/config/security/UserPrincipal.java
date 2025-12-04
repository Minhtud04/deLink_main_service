package depauw.mnguyen.delink.config.security;

import org.jspecify.annotations.Nullable;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.io.Serial;
import java.io.Serializable;
import java.util.Collection;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

public class UserPrincipal implements UserDetails, Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private final UUID id;
    private final String email;
    private final String passwordHash;
    private final String role; // e.g., "STUDENT" | "ALUMNI" | "ADMIN"

    public UserPrincipal(UUID id, String email, String password, String role) { // <-- ADD PASSWORD TO CONSTRUCTOR
        this.id = Objects.requireNonNull(id, "id");
        this.email = Objects.requireNonNull(email, "email");
        this.passwordHash = Objects.requireNonNull(password, "passwordHash"); // <-- INITIALIZE IT
        this.role = Objects.requireNonNull(role, "role");
    }

    public UUID getId() {return id;}
    public String getRole() {return role;}
    @Override public String getUsername() {return email;}
    @Override public String getPassword() {return this.passwordHash;}
    @Override public Collection<? extends GrantedAuthority> getAuthorities() {return List.of(new SimpleGrantedAuthority("ROLE_" + role));}
    @Override public boolean isAccountNonExpired() { return true; }
    @Override public boolean isAccountNonLocked() { return true; }
    @Override public boolean isCredentialsNonExpired() { return true; }
    @Override public boolean isEnabled() { return true; }
    @Override public int hashCode() {return id.hashCode();}


    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof UserPrincipal that)) return false;
        return id.equals(that.id); // identity by UUID
    }

    @Override
    public String toString() {
        // Avoid printing anything sensitive; id/email/role are fine.
        return "UserPrincipal{id=%s, email=%s, role=%s}".formatted(id, email, role);
    }
}
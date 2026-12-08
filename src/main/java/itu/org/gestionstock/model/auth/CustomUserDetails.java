package itu.org.gestionstock.model.auth;

import lombok.Getter;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.List;
import java.util.stream.Collectors;

@Getter
public class CustomUserDetails implements UserDetails {

    private final Utilisateur utilisateur;
    private final List<String> roleCodes;

    public CustomUserDetails(Utilisateur utilisateur, List<UtilisateurRole> utilisateurRoles) {
        this.utilisateur = utilisateur;
        // Extraire les codes de rôle immédiatement pour éviter
        // LazyInitializationException
        this.roleCodes = utilisateurRoles.stream()
                .map(ur -> ur.getRole().getCodeRole())
                .collect(Collectors.toList());
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return roleCodes.stream()
                .map(code -> new SimpleGrantedAuthority("ROLE_" + code))
                .collect(Collectors.toList());
    }

    @Override
    public String getPassword() {
        return utilisateur.getPassword();
    }

    @Override
    public String getUsername() {
        return utilisateur.getUsername();
    }

    @Override
    public boolean isAccountNonExpired() {
        return true;
    }

    @Override
    public boolean isAccountNonLocked() {
        return utilisateur.getActif();
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return true;
    }

    @Override
    public boolean isEnabled() {
        return utilisateur.getActif();
    }

    public Long getUserId() {
        return utilisateur.getIdUtilisateur();
    }

    public String getEmail() {
        return utilisateur.getEmail();
    }

    public List<String> getRoleCodes() {
        return roleCodes;
    }

    public boolean hasRole(String roleCode) {
        return roleCodes.contains(roleCode);
    }
}

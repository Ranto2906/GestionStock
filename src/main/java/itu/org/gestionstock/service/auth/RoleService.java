package itu.org.gestionstock.service.auth;

import itu.org.gestionstock.model.auth.Role;
import itu.org.gestionstock.repository.auth.RoleRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Transactional
public class RoleService {

    private final RoleRepository roleRepository;

    public List<Role> findAll() {
        return roleRepository.findAll();
    }

    public Optional<Role> findById(Long id) {
        return roleRepository.findById(id);
    }

    public Optional<Role> findByCodeRole(String codeRole) {
        return roleRepository.findByCodeRole(codeRole);
    }

    public List<Role> findByNiveauHierarchique(Integer niveau) {
        return roleRepository.findByNiveauHierarchiqueLessThanEqual(niveau);
    }

    public Role save(Role role) {
        return roleRepository.save(role);
    }

    public void deleteById(Long id) {
        roleRepository.deleteById(id);
    }

    public boolean existsByCodeRole(String codeRole) {
        return roleRepository.existsByCodeRole(codeRole);
    }
}

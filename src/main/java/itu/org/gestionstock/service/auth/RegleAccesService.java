package itu.org.gestionstock.service.auth;

import itu.org.gestionstock.model.auth.RegleAcces;
import itu.org.gestionstock.model.auth.Role;
import itu.org.gestionstock.repository.auth.RegleAccesRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Transactional
public class RegleAccesService {

    private final RegleAccesRepository regleAccesRepository;

    public List<RegleAcces> findAll() {
        return regleAccesRepository.findAll();
    }

    public Optional<RegleAcces> findById(Long id) {
        return regleAccesRepository.findById(id);
    }

    public List<RegleAcces> findByRole(Role role) {
        return regleAccesRepository.findByRole(role);
    }

    public List<RegleAcces> findByRoleId(Long roleId) {
        return regleAccesRepository.findByRoleIdRole(roleId);
    }

    public List<RegleAcces> findByModule(String module) {
        return regleAccesRepository.findByModuleAndActifTrue(module);
    }

    public List<RegleAcces> findAllActives() {
        return regleAccesRepository.findByActifTrue();
    }

    public RegleAcces save(RegleAcces regleAcces) {
        return regleAccesRepository.save(regleAcces);
    }

    public void deleteById(Long id) {
        regleAccesRepository.deleteById(id);
    }
}

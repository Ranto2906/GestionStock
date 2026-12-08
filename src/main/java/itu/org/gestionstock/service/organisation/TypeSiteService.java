package itu.org.gestionstock.service.organisation;

import itu.org.gestionstock.model.organisation.TypeSite;
import itu.org.gestionstock.repository.organisation.TypeSiteRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Transactional
public class TypeSiteService {

    private final TypeSiteRepository typeSiteRepository;

    public List<TypeSite> findAll() {
        return typeSiteRepository.findAll();
    }

    public Optional<TypeSite> findById(Long id) {
        return typeSiteRepository.findById(id);
    }

    public Optional<TypeSite> findByCode(String code) {
        return typeSiteRepository.findByCode(code);
    }

    public Optional<TypeSite> findByNomTypeSite(String nomTypeSite) {
        return typeSiteRepository.findByNomTypeSite(nomTypeSite);
    }

    public TypeSite save(TypeSite typeSite) {
        return typeSiteRepository.save(typeSite);
    }

    public void deleteById(Long id) {
        typeSiteRepository.deleteById(id);
    }
}

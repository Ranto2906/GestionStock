package itu.org.gestionstock.service.client;

import itu.org.gestionstock.model.client.TypeClient;
import itu.org.gestionstock.repository.client.TypeClientRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Transactional
public class TypeClientService {

    private final TypeClientRepository typeClientRepository;

    public List<TypeClient> findAll() {
        return typeClientRepository.findAll();
    }

    public Optional<TypeClient> findById(Long id) {
        return typeClientRepository.findById(id);
    }

    public Optional<TypeClient> findByCode(String code) {
        return typeClientRepository.findByCode(code);
    }

    public Optional<TypeClient> findByLibelle(String libelle) {
        return typeClientRepository.findByLibelle(libelle);
    }

    public TypeClient save(TypeClient typeClient) {
        return typeClientRepository.save(typeClient);
    }

    public void deleteById(Long id) {
        typeClientRepository.deleteById(id);
    }
}

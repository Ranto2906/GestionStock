package itu.org.gestionstock.repository.achat;

import itu.org.gestionstock.model.achat.LigneProforma;
import itu.org.gestionstock.model.achat.ProformaFournisseur;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface LigneProformaRepository extends JpaRepository<LigneProforma, Long> {
    List<LigneProforma> findByProforma(ProformaFournisseur proforma);

    List<LigneProforma> findByProformaIdProforma(Long proformaId);
}

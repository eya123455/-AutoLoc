package tn.esprit.autoloc.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import tn.esprit.autoloc.domain.Agence;

import java.math.BigDecimal;
import java.util.List;

public interface AgenceRepository extends JpaRepository<Agence, Long> {
    List<Agence> findDistinctByVehicules_Reservations_Contrat_MontantTotalGreaterThan(
            BigDecimal montantTotal);
}

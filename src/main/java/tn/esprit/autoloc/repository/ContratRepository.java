package tn.esprit.autoloc.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import tn.esprit.autoloc.domain.Contrat;

import java.time.LocalDate;
import java.util.List;

public interface ContratRepository extends JpaRepository<Contrat, Long> {
    List<Contrat> findAllByDateSignature(LocalDate dateSignature);
    List<Contrat> findAllByValideTrueAndReservation_DateFinBetween(LocalDate dateDebut, LocalDate dateFin);
    List<Contrat> findAllByReservation_Client_NomIgnoreCaseAndReservation_Client_PrenomIgnoreCase(
            String nom,
            String prenom);
}

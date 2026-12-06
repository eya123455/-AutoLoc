package tn.esprit.autoloc.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import tn.esprit.autoloc.domain.Contrat;

import java.time.LocalDate;
import java.util.List;

public interface ContratRepository extends JpaRepository<Contrat, Long> {
    List<Contrat> findAllByDateSignature(LocalDate dateSignature);
    List<Contrat> findAllByValideTrueAndReservation_DateFinBetween(LocalDate dateDebut, LocalDate dateFin);
    List<Contrat> findAllByReservation_Client_NomIgnoreCaseAndReservation_Client_PrenomIgnoreCase(
            String nom,
            String prenom);

    @Query("""
            select c
            from Contrat c
            join c.reservation r
            where c.valide = true
              and r.dateFin between :dateDebut and :dateFin
            order by r.dateFin asc
            """)
    List<Contrat> findValidContractsExpiringBetween(
            @Param("dateDebut") LocalDate dateDebut,
            @Param("dateFin") LocalDate dateFin);
}

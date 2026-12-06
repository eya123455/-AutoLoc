package tn.esprit.autoloc.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import tn.esprit.autoloc.domain.CategorieVehicule;
import tn.esprit.autoloc.domain.StatutReservation;
import tn.esprit.autoloc.domain.Vehicule;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface VehiculeRepository extends JpaRepository<Vehicule, Long> {
    Optional<Vehicule> findByImmatriculationIgnoreCase(String immatriculation);

    @Query("""
            select v
            from Vehicule v
            join v.agence a
            where lower(a.ville) = lower(:ville)
              and v.categorie = :categorie
              and v.statut = tn.esprit.autoloc.domain.StatutVehicule.DISPONIBLE
              and not exists (
                  select r.idReservation
                  from Reservation r
                  where r.vehicule = v
                    and r.statut = :statutBloquant
                    and r.dateDebut <= :dateFin
                    and r.dateFin >= :dateDebut
              )
            """)
    List<Vehicule> findAvailableInCityAndCategoryForPeriod(
            @Param("ville") String ville,
            @Param("categorie") CategorieVehicule categorie,
            @Param("dateDebut") LocalDate dateDebut,
            @Param("dateFin") LocalDate dateFin,
            @Param("statutBloquant") StatutReservation statutBloquant);
}

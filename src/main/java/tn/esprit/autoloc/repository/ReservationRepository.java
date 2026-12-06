package tn.esprit.autoloc.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import tn.esprit.autoloc.domain.Reservation;
import tn.esprit.autoloc.domain.StatutReservation;

import java.time.LocalDate;
import java.util.List;

public interface ReservationRepository extends JpaRepository<Reservation, Long> {
    List<Reservation> findAllByDateDebutAndDateFin(LocalDate dateDebut, LocalDate dateFin);
    List<Reservation> findAllByStatutAndDateFinLessThanEqual(StatutReservation statut, LocalDate dateFin);
    List<Reservation> findAllByClient_IdClientAndVehicule_IdVehiculeAndDateFinBetweenOrderByDateFinDesc(
            Long idClient,
            Long idVehicule,
            LocalDate dateDebut,
            LocalDate dateFin);
    boolean existsByVehicule_IdVehiculeAndStatutAndDateDebutLessThanEqualAndDateFinGreaterThanEqual(
            Long idVehicule,
            StatutReservation statut,
            LocalDate dateDebut,
            LocalDate dateFin);
}

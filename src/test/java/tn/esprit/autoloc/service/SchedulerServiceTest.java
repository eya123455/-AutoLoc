package tn.esprit.autoloc.service;

import org.junit.jupiter.api.Test;
import tn.esprit.autoloc.domain.CategorieVehicule;
import tn.esprit.autoloc.domain.Contrat;
import tn.esprit.autoloc.domain.Reservation;
import tn.esprit.autoloc.domain.StatutReservation;
import tn.esprit.autoloc.domain.StatutVehicule;
import tn.esprit.autoloc.domain.Vehicule;
import tn.esprit.autoloc.repository.ContratRepository;
import tn.esprit.autoloc.repository.ReservationRepository;
import tn.esprit.autoloc.repository.VehiculeRepository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.LinkedHashSet;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class SchedulerServiceTest {

    private static final ZoneId SCHEDULER_ZONE = ZoneId.of("Europe/Paris");

    @Test
    void contractSchedulerQueriesValidContractsExpiringWithinNextTwoDays() {
        ContratRepository contrats = mock(ContratRepository.class);
        LocalDate today = LocalDate.now(SCHEDULER_ZONE);
        when(contrats.findAllByValideTrueAndReservation_DateFinBetween(
                today.plusDays(1), today.plusDays(2))).thenReturn(List.of());

        new ContratSchedulerService(contrats).identifierContratsArrivantAEcheance();

        verify(contrats).findAllByValideTrueAndReservation_DateFinBetween(
                today.plusDays(1), today.plusDays(2));
    }

    @Test
    void vehicleSchedulerCompletesEndedReservationAndMakesVehicleAvailable() {
        LocalDate today = LocalDate.now(SCHEDULER_ZONE);
        Vehicule vehicule = vehicule(5L, StatutVehicule.LOUE);
        Reservation reservation = reservation(9L, today, vehicule);
        ReservationRepository reservations = mock(ReservationRepository.class);
        VehiculeRepository vehicules = mock(VehiculeRepository.class);
        when(reservations.findAllByStatutAndDateFinLessThanEqual(StatutReservation.CONFIRMEE, today))
                .thenReturn(List.of(reservation));
        when(reservations.existsByVehicule_IdVehiculeAndStatutAndDateDebutLessThanEqualAndDateFinGreaterThanEqual(
                5L, StatutReservation.CONFIRMEE, today, today)).thenReturn(false);
        when(reservations.saveAll(anyList())).thenReturn(List.of(reservation));
        when(vehicules.save(vehicule)).thenReturn(vehicule);

        new VehiculeSchedulerService(reservations, vehicules).terminerLocationsEtLibererVehicules();

        assertEquals(StatutReservation.TERMINEE, reservation.getStatut());
        assertEquals(StatutVehicule.DISPONIBLE, vehicule.getStatut());
        verify(vehicules).save(vehicule);
    }

    @Test
    void vehicleSchedulerKeepsVehicleUnavailableWhenAnotherReservationIsActive() {
        LocalDate today = LocalDate.now(SCHEDULER_ZONE);
        Vehicule vehicule = vehicule(5L, StatutVehicule.LOUE);
        Reservation reservation = reservation(9L, today, vehicule);
        ReservationRepository reservations = mock(ReservationRepository.class);
        VehiculeRepository vehicules = mock(VehiculeRepository.class);
        when(reservations.findAllByStatutAndDateFinLessThanEqual(StatutReservation.CONFIRMEE, today))
                .thenReturn(List.of(reservation));
        when(reservations.existsByVehicule_IdVehiculeAndStatutAndDateDebutLessThanEqualAndDateFinGreaterThanEqual(
                5L, StatutReservation.CONFIRMEE, today, today)).thenReturn(true);
        when(reservations.saveAll(anyList())).thenReturn(List.of(reservation));

        new VehiculeSchedulerService(reservations, vehicules).terminerLocationsEtLibererVehicules();

        assertEquals(StatutReservation.TERMINEE, reservation.getStatut());
        assertEquals(StatutVehicule.LOUE, vehicule.getStatut());
    }

    private Reservation reservation(Long id, LocalDate dateFin, Vehicule vehicule) {
        return new Reservation(id, dateFin.minusDays(2), dateFin, StatutReservation.CONFIRMEE,
                null, null, vehicule);
    }

    private Vehicule vehicule(Long id, StatutVehicule statut) {
        return new Vehicule(id, "AA-123-BB", "Renault", "Clio", CategorieVehicule.CITADINE,
                BigDecimal.valueOf(50), statut, new LinkedHashSet<>(), new LinkedHashSet<>(),
                null, new LinkedHashSet<>());
    }
}

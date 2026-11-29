package tn.esprit.autoloc.service;

import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.esprit.autoloc.domain.Reservation;
import tn.esprit.autoloc.domain.StatutReservation;
import tn.esprit.autoloc.domain.StatutVehicule;
import tn.esprit.autoloc.domain.Vehicule;
import tn.esprit.autoloc.repository.ReservationRepository;
import tn.esprit.autoloc.repository.VehiculeRepository;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class VehiculeSchedulerService {

    private static final Logger logger = LoggerFactory.getLogger(VehiculeSchedulerService.class);
    private static final ZoneId SCHEDULER_ZONE = ZoneId.of("Europe/Paris");

    private final ReservationRepository reservationRepository;
    private final VehiculeRepository vehiculeRepository;

    @Scheduled(cron = "0 0 1 * * *", zone = "Europe/Paris")
    @Transactional
    public void terminerLocationsEtLibererVehicules() {
        LocalDate today = LocalDate.now(SCHEDULER_ZONE);
        List<Reservation> endedReservations = reservationRepository.findAllByStatutAndDateFinLessThanEqual(
                StatutReservation.CONFIRMEE, today);
        Map<Long, Vehicule> affectedVehicles = new LinkedHashMap<>();

        for (Reservation reservation : endedReservations) {
            reservation.setStatut(StatutReservation.TERMINEE);
            Vehicule vehicule = reservation.getVehicule();
            if (vehicule == null) {
                logger.warn("La réservation {} terminée n'a pas de véhicule associé.",
                        reservation.getIdReservation());
            } else {
                affectedVehicles.put(vehicule.getIdVehicule(), vehicule);
            }
        }
        reservationRepository.saveAll(endedReservations);

        for (Map.Entry<Long, Vehicule> entry : affectedVehicles.entrySet()) {
            boolean stillReserved = reservationRepository
                    .existsByVehicule_IdVehiculeAndStatutAndDateDebutLessThanEqualAndDateFinGreaterThanEqual(
                            entry.getKey(),
                            StatutReservation.CONFIRMEE,
                            today,
                            today);
            entry.getValue().setStatut(
                    stillReserved ? StatutVehicule.LOUE : StatutVehicule.DISPONIBLE);
            vehiculeRepository.save(entry.getValue());
        }

        if (!endedReservations.isEmpty()) {
            logger.info("Clôture de {} réservation(s) arrivée(s) à échéance.", endedReservations.size());
        }
    }
}

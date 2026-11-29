package tn.esprit.autoloc.service;

import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.esprit.autoloc.domain.Contrat;
import tn.esprit.autoloc.repository.ContratRepository;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ContratSchedulerService {

    private static final Logger logger = LoggerFactory.getLogger(ContratSchedulerService.class);
    private static final ZoneId SCHEDULER_ZONE = ZoneId.of("Europe/Paris");

    private final ContratRepository contratRepository;

    @Scheduled(cron = "0 0 7 * * *", zone = "Europe/Paris")
    @Transactional(readOnly = true)
    public void identifierContratsArrivantAEcheance() {
        LocalDate today = LocalDate.now(SCHEDULER_ZONE);
        List<Contrat> contracts = contratRepository.findAllByValideTrueAndReservation_DateFinBetween(
                today.plusDays(1), today.plusDays(2));

        contracts.forEach(contrat -> logger.warn(
                "Le contrat {} arrive à échéance le {}.",
                contrat.getIdContrat(),
                contrat.getReservation().getDateFin()));
    }
}

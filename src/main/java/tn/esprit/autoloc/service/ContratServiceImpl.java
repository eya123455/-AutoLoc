package tn.esprit.autoloc.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.esprit.autoloc.domain.Contrat;
import tn.esprit.autoloc.domain.Reservation;
import tn.esprit.autoloc.dto.ContratDTO;
import tn.esprit.autoloc.repository.ContratRepository;
import tn.esprit.autoloc.repository.ReservationRepository;
import tn.esprit.autoloc.web.EntityConflictException;
import tn.esprit.autoloc.web.EntityNotFoundException;
import tn.esprit.autoloc.web.InvalidRequestException;
import tn.esprit.autoloc.web.dto.ContratDto;
import tn.esprit.autoloc.web.mapper.ContratMapper;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ContratServiceImpl implements IContratService {

    private final ContratRepository contratRepository;
    private final ReservationRepository reservationRepository;

    @Override
    public List<ContratDto.Response> retrieveAllContrats() {
        return contratRepository.findAll().stream().map(ContratMapper::toResponse).toList();
    }

    @Override
    public ContratDto.Response addContrat(ContratDto.Request contrat) {
        return ContratMapper.toResponse(contratRepository.save(ContratMapper.toNewEntity(contrat)));
    }

    @Override
    public ContratDto.Response updateContrat(ContratDto.Request contrat) {
        if (contrat.idContrat() == null) {
            throw new InvalidRequestException("L'identifiant du contrat est obligatoire pour la mise à jour.");
        }
        Contrat existingContrat = retrieveContratEntity(contrat.idContrat());
        return ContratMapper.toResponse(
                contratRepository.save(ContratMapper.updateEntity(contrat, existingContrat)));
    }

    @Override
    public ContratDto.Response retrieveContrat(Long idContrat) {
        return ContratMapper.toResponse(retrieveContratEntity(idContrat));
    }

    @Override
    public void removeContrat(Long idContrat) {
        retrieveContratEntity(idContrat);
        contratRepository.deleteById(idContrat);
    }

    @Override
    public List<ContratDto.Response> retrieveContratsByClientName(String nom, String prenom) {
        return contratRepository
                .findAllByReservation_Client_NomIgnoreCaseAndReservation_Client_PrenomIgnoreCase(
                        nom.trim(), prenom.trim())
                .stream()
                .map(ContratMapper::toResponse)
                .toList();
    }

    @Override
    public List<ContratDto.Response> retrieveValidContractsExpiringWithinHours(int heures) {
        if (heures <= 0) {
            throw new InvalidRequestException("Le nombre d'heures doit être strictement positif.");
        }

        LocalDateTime now = LocalDateTime.now();
        LocalDate nowDate = now.toLocalDate();
        LocalDate latestExpiryDate = latestEndOfDayWithinHours(now, heures);
        if (latestExpiryDate.isBefore(nowDate)) {
            return List.of();
        }
        return contratRepository.findValidContractsExpiringBetween(nowDate, latestExpiryDate)
                .stream()
                .map(ContratMapper::toResponse)
                .toList();
    }

    static LocalDate latestEndOfDayWithinHours(LocalDateTime now, int heures) {
        LocalDateTime cutoff = now.plusHours(heures);
        LocalDate latestExpiryDate = cutoff.toLocalDate();
        if (cutoff.toLocalTime().isBefore(LocalTime.MAX)) {
            latestExpiryDate = latestExpiryDate.minusDays(1);
        }
        return latestExpiryDate;
    }

    private Contrat retrieveContratEntity(Long idContrat) {
        return contratRepository.findById(idContrat)
                .orElseThrow(() -> new EntityNotFoundException("Contrat " + idContrat + " introuvable."));
    }

    @Override
    public List<Contrat> addContrats(List<Contrat> contrats) {
        return contratRepository.saveAll(contrats);
    }

    @Override
    @Transactional
    public ContratDTO affecterContratAReservation(
            LocalDate dateSignature,
            LocalDate dateDebut,
            LocalDate dateFin) {
        if (dateSignature == null || dateDebut == null || dateFin == null) {
            throw new InvalidRequestException("Les dates du contrat et de la réservation sont obligatoires.");
        }

        Contrat contrat = uniqueContrat(
                contratRepository.findAllByDateSignature(dateSignature), dateSignature);
        Reservation reservation = uniqueReservation(
                reservationRepository.findAllByDateDebutAndDateFin(dateDebut, dateFin), dateDebut, dateFin);

        if (contrat.getReservation() != null
                && !contrat.getReservation().getIdReservation().equals(reservation.getIdReservation())) {
            throw new EntityConflictException("Ce contrat est déjà associé à une autre réservation.");
        }
        if (reservation.getContrat() != null
                && !reservation.getContrat().getIdContrat().equals(contrat.getIdContrat())) {
            throw new EntityConflictException("Cette réservation possède déjà un autre contrat.");
        }

        contrat.setReservation(reservation);
        reservation.setContrat(contrat);
        Contrat savedContrat = contratRepository.save(contrat);
        return ContratMapper.toAssignmentDto(savedContrat);
    }

    private Contrat uniqueContrat(List<Contrat> contrats, LocalDate dateSignature) {
        if (contrats.isEmpty()) {
            throw new EntityNotFoundException("Aucun contrat trouvé pour la date de signature " + dateSignature + ".");
        }
        if (contrats.size() > 1) {
            throw new EntityConflictException(
                    "Plusieurs contrats ont cette date de signature; l'affectation est ambiguë.");
        }
        return contrats.get(0);
    }

    private Reservation uniqueReservation(
            List<Reservation> reservations,
            LocalDate dateDebut,
            LocalDate dateFin) {
        if (reservations.isEmpty()) {
            throw new EntityNotFoundException(
                    "Aucune réservation trouvée pour la période " + dateDebut + " - " + dateFin + ".");
        }
        if (reservations.size() > 1) {
            throw new EntityConflictException(
                    "Plusieurs réservations correspondent à cette période; l'affectation est ambiguë.");
        }
        return reservations.get(0);
    }
}

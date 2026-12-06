package tn.esprit.autoloc.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.esprit.autoloc.domain.Client;
import tn.esprit.autoloc.domain.Contrat;
import tn.esprit.autoloc.domain.Reservation;
import tn.esprit.autoloc.domain.Vehicule;
import tn.esprit.autoloc.dto.ReservationResponseDTO;
import tn.esprit.autoloc.dto.ReservationWithContratRequestDTO;
import tn.esprit.autoloc.repository.ClientRepository;
import tn.esprit.autoloc.repository.ContratRepository;
import tn.esprit.autoloc.repository.ReservationRepository;
import tn.esprit.autoloc.repository.VehiculeRepository;
import tn.esprit.autoloc.web.EntityConflictException;
import tn.esprit.autoloc.web.EntityNotFoundException;
import tn.esprit.autoloc.web.InvalidRequestException;
import tn.esprit.autoloc.web.dto.ReservationDto;
import tn.esprit.autoloc.web.mapper.ReservationMapper;
import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ReservationServiceImpl implements IReservationService {

    private final ReservationRepository reservationRepository;
    private final ClientRepository clientRepository;
    private final ContratRepository contratRepository;
    private final VehiculeRepository vehiculeRepository;

    @Override
    public List<ReservationDto.Response> retrieveAllReservations() {
        return reservationRepository.findAll().stream().map(ReservationMapper::toResponse).toList();
    }

    @Override
    @Transactional
    public ReservationDto.Response addReservation(ReservationDto.Request reservation) {
        Reservation entity = ReservationMapper.toNewEntity(reservation);
        if (reservation.idVehicule() != null) {
            entity.setVehicule(retrieveVehiculeEntity(reservation.idVehicule()));
        }
        return ReservationMapper.toResponse(reservationRepository.save(entity));
    }

    @Override
    @Transactional
    public ReservationDto.Response updateReservation(ReservationDto.Request reservation) {
        if (reservation.idReservation() == null) {
            throw new InvalidRequestException("L'identifiant de la réservation est obligatoire pour la mise à jour.");
        }
        Reservation existingReservation = retrieveReservationEntity(reservation.idReservation());
        if (reservation.idVehicule() != null) {
            existingReservation.setVehicule(retrieveVehiculeEntity(reservation.idVehicule()));
        }
        return ReservationMapper.toResponse(
                reservationRepository.save(ReservationMapper.updateEntity(reservation, existingReservation)));
    }

    @Override
    public ReservationDto.Response retrieveReservation(Long idReservation) {
        return ReservationMapper.toResponse(retrieveReservationEntity(idReservation));
    }

    @Override
    public void removeReservation(Long idReservation) {
        retrieveReservationEntity(idReservation);
        reservationRepository.deleteById(idReservation);
    }

    @Override
    public List<ReservationDto.Response> retrieveReservationsByClientAndVehiculeBetweenDates(
            Long idClient,
            Long idVehicule,
            LocalDate dateDebut,
            LocalDate dateFin) {
        return reservationRepository
                .findAllByClient_IdClientAndVehicule_IdVehiculeAndDateFinBetweenOrderByDateFinDesc(
                        idClient, idVehicule, dateDebut, dateFin)
                .stream()
                .map(ReservationMapper::toResponse)
                .toList();
    }

    private Reservation retrieveReservationEntity(Long idReservation) {
        return reservationRepository.findById(idReservation)
                .orElseThrow(() -> new EntityNotFoundException("Réservation " + idReservation + " introuvable."));
    }

    private Vehicule retrieveVehiculeEntity(Long idVehicule) {
        return vehiculeRepository.findById(idVehicule)
                .orElseThrow(() -> new EntityNotFoundException("Véhicule " + idVehicule + " introuvable."));
    }

    @Override
    public List<Reservation> addReservations(List<Reservation> reservations) {
        return reservationRepository.saveAll(reservations);
    }

    @Override
    @Transactional
    public ReservationResponseDTO affecterReservationAClient(Long idReservation, String nom, String prenom) {
        if (nom == null || nom.isBlank() || prenom == null || prenom.isBlank()) {
            throw new InvalidRequestException("Le nom et le prénom du client sont obligatoires.");
        }

        Reservation reservation = retrieveReservationEntity(idReservation);
        List<Client> clients = clientRepository.findAllByNomIgnoreCaseAndPrenomIgnoreCase(
                nom.trim(), prenom.trim());
        if (clients.isEmpty()) {
            throw new EntityNotFoundException("Aucun client trouvé pour " + nom + " " + prenom + ".");
        }
        if (clients.size() > 1) {
            throw new EntityConflictException(
                    "Plusieurs clients portent ce nom et ce prénom; l'affectation est ambiguë.");
        }

        reservation.setClient(clients.get(0));
        Reservation savedReservation = reservationRepository.save(reservation);
        Long contratId = savedReservation.getContrat() == null
                ? null
                : savedReservation.getContrat().getIdContrat();
        return ReservationMapper.toAssignmentResponse(savedReservation, contratId);
    }

    @Override
    @Transactional
    public ReservationResponseDTO creerReservationEtContratAssocie(
            ReservationWithContratRequestDTO requestDTO) {
        if (requestDTO == null) {
            throw new InvalidRequestException("Les données de la réservation et du contrat sont obligatoires.");
        }
        Reservation reservation = new Reservation(
                null,
                requestDTO.dateDebut(),
                requestDTO.dateFin(),
                requestDTO.statut(),
                null,
                null,
                requestDTO.idVehicule() == null ? null : retrieveVehiculeEntity(requestDTO.idVehicule()));
        Reservation savedReservation = reservationRepository.save(reservation);

        Contrat contrat = new Contrat(
                null,
                requestDTO.dateSignature(),
                requestDTO.montantTotal(),
                requestDTO.valide(),
                savedReservation);
        Contrat savedContrat = contratRepository.save(contrat);
        savedReservation.setContrat(savedContrat);

        return ReservationMapper.toAssignmentResponse(savedReservation, savedContrat.getIdContrat());
    }
}

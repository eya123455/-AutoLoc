package tn.esprit.autoloc.service;

import tn.esprit.autoloc.domain.Reservation;
import tn.esprit.autoloc.dto.ReservationResponseDTO;
import tn.esprit.autoloc.dto.ReservationWithContratRequestDTO;
import tn.esprit.autoloc.web.dto.ReservationDto;
import java.util.List;

public interface IReservationService {
    List<ReservationDto.Response> retrieveAllReservations();
    ReservationDto.Response addReservation(ReservationDto.Request reservation);
    ReservationDto.Response updateReservation(ReservationDto.Request reservation);
    ReservationDto.Response retrieveReservation(Long idReservation);
    void removeReservation(Long idReservation);
    List<Reservation> addReservations(List<Reservation> reservations);
    ReservationResponseDTO affecterReservationAClient(Long idReservation, String nom, String prenom);
    ReservationResponseDTO creerReservationEtContratAssocie(ReservationWithContratRequestDTO requestDTO);
}

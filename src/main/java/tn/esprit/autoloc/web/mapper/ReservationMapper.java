package tn.esprit.autoloc.web.mapper;

import tn.esprit.autoloc.domain.Reservation;
import tn.esprit.autoloc.dto.ReservationResponseDTO;
import tn.esprit.autoloc.web.dto.ReservationDto;

public final class ReservationMapper {

    private ReservationMapper() {
    }

    public static Reservation toEntity(ReservationDto.Request dto) {
        return new Reservation(dto.idReservation(), dto.dateDebut(), dto.dateFin(), dto.statut(),
                null, null, null);
    }

    public static Reservation toNewEntity(ReservationDto.Request dto) {
        return new Reservation(null, dto.dateDebut(), dto.dateFin(), dto.statut(),
                null, null, null);
    }

    public static Reservation updateEntity(ReservationDto.Request dto, Reservation reservation) {
        reservation.setDateDebut(dto.dateDebut());
        reservation.setDateFin(dto.dateFin());
        reservation.setStatut(dto.statut());
        return reservation;
    }

    public static ReservationDto.Response toResponse(Reservation reservation) {
        return new ReservationDto.Response(reservation.getIdReservation(), reservation.getDateDebut(),
                reservation.getDateFin(), reservation.getStatut(),
                reservation.getVehicule() == null ? null : reservation.getVehicule().getIdVehicule());
    }

    public static ReservationResponseDTO toAssignmentResponse(Reservation reservation, Long contratId) {
        return new ReservationResponseDTO(
                reservation.getIdReservation(),
                reservation.getDateDebut(),
                reservation.getDateFin(),
                reservation.getStatut(),
                reservation.getClient() == null ? null : reservation.getClient().getIdClient(),
                contratId,
                reservation.getVehicule() == null ? null : reservation.getVehicule().getIdVehicule());
    }
}

package tn.esprit.autoloc.web.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import tn.esprit.autoloc.domain.StatutReservation;

import java.time.LocalDate;

public final class ReservationDto {

    private ReservationDto() {
    }

    public record Request(
            Long idReservation,
            @NotNull LocalDate dateDebut,
            @NotNull LocalDate dateFin,
            @NotNull StatutReservation statut,
            @Positive Long idVehicule) {
    }

    public record Response(
            Long idReservation,
            LocalDate dateDebut,
            LocalDate dateFin,
            StatutReservation statut,
            Long idVehicule) {
    }
}

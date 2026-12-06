package tn.esprit.autoloc.web.dto;

public record ClientReservationCountDto(
        Long idClient,
        String nom,
        String prenom,
        Long nombreReservations) {
}

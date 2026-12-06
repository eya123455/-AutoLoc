package tn.esprit.autoloc.web.controller;

import lombok.RequiredArgsConstructor;
import jakarta.validation.Valid;
import io.swagger.v3.oas.annotations.Operation;
import org.springframework.web.bind.annotation.*;
import tn.esprit.autoloc.dto.ReservationResponseDTO;
import tn.esprit.autoloc.dto.ReservationWithContratRequestDTO;
import tn.esprit.autoloc.service.IReservationService;
import tn.esprit.autoloc.web.dto.ReservationDto;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/reservations")
@RequiredArgsConstructor
public class ReservationController {

    private final IReservationService reservationService;

    @GetMapping
    public List<ReservationDto.Response> retrieveAllReservations() {
        return reservationService.retrieveAllReservations();
    }

    @PostMapping
    public ReservationDto.Response addReservation(@Valid @RequestBody ReservationDto.Request reservation) {
        return reservationService.addReservation(reservation);
    }

    @PutMapping
    public ReservationDto.Response updateReservation(@Valid @RequestBody ReservationDto.Request reservation) {
        return reservationService.updateReservation(reservation);
    }

    @GetMapping("/{id}")
    public ReservationDto.Response retrieveReservation(@PathVariable Long id) {
        return reservationService.retrieveReservation(id);
    }

    @DeleteMapping("/{id}")
    public void removeReservation(@PathVariable Long id) {
        reservationService.removeReservation(id);
    }

    @Operation(summary = "Rechercher les réservations d'un client pour un véhicule",
            description = "Les bornes dateDebut et dateFin sont inclusives; les résultats sont triés par date de fin décroissante.")
    @GetMapping("/recherche")
    public List<ReservationDto.Response> retrieveReservationsByClientAndVehiculeBetweenDates(
            @RequestParam Long idClient,
            @RequestParam Long idVehicule,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateDebut,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateFin) {
        return reservationService.retrieveReservationsByClientAndVehiculeBetweenDates(
                idClient, idVehicule, dateDebut, dateFin);
    }

    @PostMapping("/{idReservation}/client")
    public ReservationResponseDTO affecterReservationAClient(
            @PathVariable Long idReservation,
            @RequestParam String nom,
            @RequestParam String prenom) {
        return reservationService.affecterReservationAClient(idReservation, nom, prenom);
    }

    @PostMapping("/avec-contrat")
    public ReservationResponseDTO creerReservationEtContratAssocie(
            @Valid @RequestBody ReservationWithContratRequestDTO requestDTO) {
        return reservationService.creerReservationEtContratAssocie(requestDTO);
    }
}

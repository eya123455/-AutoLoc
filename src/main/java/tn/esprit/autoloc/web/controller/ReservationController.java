package tn.esprit.autoloc.web.controller;

import lombok.RequiredArgsConstructor;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;
import tn.esprit.autoloc.dto.ReservationResponseDTO;
import tn.esprit.autoloc.dto.ReservationWithContratRequestDTO;
import tn.esprit.autoloc.service.IReservationService;
import tn.esprit.autoloc.web.dto.ReservationDto;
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

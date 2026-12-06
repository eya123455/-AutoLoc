package tn.esprit.autoloc.web.controller;

import lombok.RequiredArgsConstructor;
import jakarta.validation.Valid;
import io.swagger.v3.oas.annotations.Operation;
import org.springframework.web.bind.annotation.*;
import tn.esprit.autoloc.dto.ContratDTO;
import tn.esprit.autoloc.service.IContratService;
import tn.esprit.autoloc.web.dto.ContratDto;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/contrats")
@RequiredArgsConstructor
public class ContratController {

    private final IContratService contratService;

    @GetMapping
    public List<ContratDto.Response> retrieveAllContrats() {
        return contratService.retrieveAllContrats();
    }

    @PostMapping
    public ContratDto.Response addContrat(@Valid @RequestBody ContratDto.Request contrat) {
        return contratService.addContrat(contrat);
    }

    @PutMapping
    public ContratDto.Response updateContrat(@Valid @RequestBody ContratDto.Request contrat) {
        return contratService.updateContrat(contrat);
    }

    @GetMapping("/{id}")
    public ContratDto.Response retrieveContrat(@PathVariable Long id) {
        return contratService.retrieveContrat(id);
    }

    @DeleteMapping("/{id}")
    public void removeContrat(@PathVariable Long id) {
        contratService.removeContrat(id);
    }

    @Operation(summary = "Rechercher les contrats d'un client",
            description = "Filtre les contrats par nom et prénom du client (sans distinction de casse).")
    @GetMapping("/client")
    public List<ContratDto.Response> retrieveContratsByClientName(
            @RequestParam String nom,
            @RequestParam String prenom) {
        return contratService.retrieveContratsByClientName(nom, prenom);
    }

    @Operation(summary = "Rechercher les contrats arrivant à échéance",
            description = "Retourne les contrats valides dont la réservation se termine dans la fenêtre demandée. Comme dateFin est une date sans heure, l'échéance est interprétée à la fin de cette journée.")
    @GetMapping("/echeance")
    public List<ContratDto.Response> retrieveValidContractsExpiringWithinHours(
            @RequestParam int heures) {
        return contratService.retrieveValidContractsExpiringWithinHours(heures);
    }

    @PostMapping("/affecter-a-reservation")
    public ContratDTO affecterContratAReservation(
            @RequestParam LocalDate dateSignature,
            @RequestParam LocalDate dateDebut,
            @RequestParam LocalDate dateFin) {
        return contratService.affecterContratAReservation(dateSignature, dateDebut, dateFin);
    }
}

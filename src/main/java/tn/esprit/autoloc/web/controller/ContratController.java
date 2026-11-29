package tn.esprit.autoloc.web.controller;

import lombok.RequiredArgsConstructor;
import jakarta.validation.Valid;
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

    @PostMapping("/affecter-a-reservation")
    public ContratDTO affecterContratAReservation(
            @RequestParam LocalDate dateSignature,
            @RequestParam LocalDate dateDebut,
            @RequestParam LocalDate dateFin) {
        return contratService.affecterContratAReservation(dateSignature, dateDebut, dateFin);
    }
}

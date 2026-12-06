package tn.esprit.autoloc.web.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import tn.esprit.autoloc.service.IAgenceService;
import tn.esprit.autoloc.web.dto.AgenceDto;
import tn.esprit.autoloc.web.dto.AgenceRevenueDto;
import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/agences")
@RequiredArgsConstructor
@Tag(name = "Agence", description = "CRUD des agences AutoLoc")
public class AgenceController {

    private final IAgenceService agenceService;

    @Operation(summary = "Lister toutes les agences", description = "Retourne la liste complète des agences")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Liste récupérée avec succès")
    })
    @GetMapping
    public List<AgenceDto.Response> retrieveAllAgences() {
        return agenceService.retrieveAllAgences();
    }

    @Operation(summary = "Ajouter une agence", description = "Crée une nouvelle agence à partir du JSON envoyé")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Agence créée"),
            @ApiResponse(responseCode = "400", description = "Corps de requête invalide")
    })
    @PostMapping
    public AgenceDto.Response addAgence(@Valid @RequestBody AgenceDto.Request agence) {
        return agenceService.addAgence(agence);
    }

    @Operation(summary = "Mettre à jour une agence", description = "Met à jour une agence existante à partir du JSON envoyé")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Agence mise à jour"),
            @ApiResponse(responseCode = "400", description = "Corps de requête invalide")
    })
    @PutMapping
    public AgenceDto.Response updateAgence(@Valid @RequestBody AgenceDto.Request agence) {
        return agenceService.updateAgence(agence);
    }

    @Operation(summary = "Consulter une agence", description = "Retourne l'agence correspondant à l'id envoyé")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Agence trouvée"),
            @ApiResponse(responseCode = "404", description = "Agence non trouvée")
    })
    @GetMapping("/{id}")
    public AgenceDto.Response retrieveAgence(@PathVariable Long id) {
        return agenceService.retrieveAgence(id);
    }

    @Operation(summary = "Supprimer une agence", description = "Supprime l'agence correspondant à l'id envoyé")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Agence supprimée"),
            @ApiResponse(responseCode = "404", description = "Agence non trouvée")
    })
    @DeleteMapping("/{id}")
    public void removeAgence(@PathVariable Long id) {
        agenceService.removeAgence(id);
    }

    @Operation(summary = "Rechercher les agences par montant de contrat",
            description = "Retourne sans doublons les agences ayant au moins un véhicule associé à une réservation liée à un contrat dont le montant total est strictement supérieur au seuil.")
    @GetMapping("/contrats/montant-superieur")
    public List<AgenceDto.Response> retrieveAgencesWithContractsAbove(@RequestParam BigDecimal montant) {
        return agenceService.retrieveAgencesWithContractsAbove(montant);
    }

    @Operation(summary = "Consulter le chiffre d'affaires par agence",
            description = "Retourne la somme des montants des contrats associés aux réservations des véhicules de chaque agence; les agences sans contrat ont un chiffre d'affaires nul.")
    @GetMapping("/chiffre-affaires")
    public List<AgenceRevenueDto> retrieveRevenueByAgency() {
        return agenceService.retrieveRevenueByAgency();
    }
}

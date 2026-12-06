package tn.esprit.autoloc.web.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import org.springframework.format.annotation.DateTimeFormat;
import tn.esprit.autoloc.domain.CategorieVehicule;
import tn.esprit.autoloc.dto.VehiculeDTO;
import tn.esprit.autoloc.service.IVehiculeService;
import tn.esprit.autoloc.web.dto.VehiculeDto;
import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/vehicules")
@RequiredArgsConstructor
@Tag(name = "Vehicule", description = "CRUD des véhicules de la flotte")
public class VehiculeController {

    private final IVehiculeService vehiculeService;

    @Operation(summary = "Lister tous les véhicules", description = "Retourne la liste complète des véhicules de la flotte")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Liste récupérée avec succès")
    })
    @GetMapping
    public List<VehiculeDto.Response> retrieveAllVehicules() {
        return vehiculeService.retrieveAllVehicules();
    }

    @Operation(summary = "Ajouter un véhicule", description = "Crée un nouveau véhicule à partir du JSON envoyé")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Véhicule créé"),
            @ApiResponse(responseCode = "400", description = "Corps de requête invalide")
    })
    @PostMapping
    public VehiculeDto.Response addVehicule(@Valid @RequestBody VehiculeDto.Request vehicule) {
        return vehiculeService.addVehicule(vehicule);
    }

    @Operation(summary = "Mettre à jour un véhicule", description = "Met à jour un véhicule existant à partir du JSON envoyé")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Véhicule mis à jour"),
            @ApiResponse(responseCode = "400", description = "Corps de requête invalide")
    })
    @PutMapping
    public VehiculeDto.Response updateVehicule(@Valid @RequestBody VehiculeDto.Request vehicule) {
        return vehiculeService.updateVehicule(vehicule);
    }

    @Operation(summary = "Consulter un véhicule", description = "Retourne le véhicule correspondant à l'id envoyé")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Véhicule trouvé"),
            @ApiResponse(responseCode = "404", description = "Véhicule non trouvé")
    })
    @GetMapping("/{id}")
    public VehiculeDto.Response retrieveVehicule(@PathVariable Long id) {
        return vehiculeService.retrieveVehicule(id);
    }

    @Operation(summary = "Supprimer un véhicule", description = "Supprime le véhicule correspondant à l'id envoyé")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Véhicule supprimé"),
            @ApiResponse(responseCode = "404", description = "Véhicule non trouvé")
    })
    @DeleteMapping("/{id}")
    public void removeVehicule(@PathVariable Long id) {
        vehiculeService.removeVehicule(id);
    }

    @Operation(summary = "Rechercher les véhicules disponibles",
            description = "Filtre par ville et catégorie et exclut les véhicules ayant une réservation confirmée qui chevauche la période demandée.")
    @GetMapping("/disponibles")
    public List<VehiculeDto.Response> retrieveAvailableVehicules(
            @RequestParam String ville,
            @RequestParam CategorieVehicule categorie,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateDebut,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateFin) {
        return vehiculeService.retrieveAvailableVehicules(ville, categorie, dateDebut, dateFin);
    }

    @Operation(summary = "Affecter un véhicule à une agence",
            description = "Rattache le véhicule à l'agence indiquée, utilisée dans la recherche des agences par montant de contrat.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Véhicule affecté à l'agence"),
            @ApiResponse(responseCode = "404", description = "Véhicule ou agence non trouvé")
    })
    @PostMapping("/{idVehicule}/agences/{idAgence}")
    public VehiculeDto.Response affecterVehiculeAAgence(
            @PathVariable Long idVehicule,
            @PathVariable Long idAgence) {
        return vehiculeService.affecterVehiculeAAgence(idVehicule, idAgence);
    }

    @PostMapping("/{idVehicule}/equipements/{idEquipement}")
    public VehiculeDTO affecterVehiculeAEquipement(
            @PathVariable Long idVehicule,
            @PathVariable Long idEquipement) {
        return vehiculeService.affecterVehiculeAEquipement(idVehicule, idEquipement);
    }

    @PostMapping("/affecter-maintenance")
    public VehiculeDTO affecterMaintenanceAvehicule(
            @RequestParam String description,
            @RequestParam String immatriculation) {
        return vehiculeService.affecterMaintenanceAvehicule(description, immatriculation);
    }
}

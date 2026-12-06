package tn.esprit.autoloc.web.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import tn.esprit.autoloc.service.IClientService;
import tn.esprit.autoloc.web.dto.ClientReservationCountDto;
import tn.esprit.autoloc.web.dto.ClientDto;
import java.util.List;

@RestController
@RequestMapping("/clients")
@RequiredArgsConstructor
@Tag(name = "Client", description = "CRUD des clients de l'agence")
public class ClientController {

    private final IClientService clientService;

    @Operation(summary = "Lister tous les clients", description = "Retourne la liste complète des clients enregistrés")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Liste récupérée avec succès")
    })
    @GetMapping
    public List<ClientDto.Response> retrieveAllClients() {
        return clientService.retrieveAllClients();
    }

    @Operation(summary = "Ajouter un client", description = "Crée un nouveau client à partir du JSON envoyé")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Client créé"),
            @ApiResponse(responseCode = "400", description = "Corps de requête invalide")
    })
    @PostMapping
    public ClientDto.Response addClient(@Valid @RequestBody ClientDto.Request client) {
        return clientService.addClient(client);
    }

    @Operation(summary = "Mettre à jour un client", description = "Met à jour un client existant à partir du JSON envoyé")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Client mis à jour"),
            @ApiResponse(responseCode = "400", description = "Corps de requête invalide")
    })
    @PutMapping
    public ClientDto.Response updateClient(@Valid @RequestBody ClientDto.Request client) {
        return clientService.updateClient(client);
    }

    @Operation(summary = "Consulter un client", description = "Retourne le client correspondant à l'id envoyé")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Client trouvé"),
            @ApiResponse(responseCode = "404", description = "Client non trouvé")
    })
    @GetMapping("/{id}")
    public ClientDto.Response retrieveClient(@PathVariable Long id) {
        return clientService.retrieveClient(id);
    }

    @Operation(summary = "Supprimer un client", description = "Supprime le client correspondant à l'id envoyé")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Client supprimé"),
            @ApiResponse(responseCode = "404", description = "Client non trouvé")
    })
    @DeleteMapping("/{id}")
    public void removeClient(@PathVariable Long id) {
        clientService.removeClient(id);
    }

    @Operation(summary = "Afficher le top 5 des clients par réservations",
            description = "Classe les clients ayant au moins une réservation par nombre décroissant, puis par identifiant croissant en cas d'égalité.")
    @GetMapping("/top-reservations")
    public List<ClientReservationCountDto> retrieveTopClientsByReservationCount() {
        return clientService.retrieveTopClientsByReservationCount();
    }
}

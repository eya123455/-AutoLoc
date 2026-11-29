package tn.esprit.autoloc.web.mapper;

import tn.esprit.autoloc.domain.Client;
import tn.esprit.autoloc.web.dto.ClientDto;

public final class ClientMapper {

    private ClientMapper() {
    }

    public static Client toEntity(ClientDto.Request dto) {
        return new Client(dto.idClient(), dto.nom(), dto.prenom(), dto.email(), dto.telephone(),
                dto.numPermis(), dto.dateInscription());
    }

    public static Client toNewEntity(ClientDto.Request dto) {
        return new Client(null, dto.nom(), dto.prenom(), dto.email(), dto.telephone(),
                dto.numPermis(), dto.dateInscription());
    }

    public static ClientDto.Response toResponse(Client client) {
        return new ClientDto.Response(client.getIdClient(), client.getNom(), client.getPrenom(),
                client.getEmail(), client.getTelephone(), client.getNumPermis(), client.getDateInscription());
    }
}

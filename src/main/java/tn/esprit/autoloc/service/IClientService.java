package tn.esprit.autoloc.service;

import tn.esprit.autoloc.domain.Client;
import tn.esprit.autoloc.web.dto.ClientReservationCountDto;
import tn.esprit.autoloc.web.dto.ClientDto;
import java.util.List;

public interface IClientService {
    List<ClientDto.Response> retrieveAllClients();
    ClientDto.Response addClient(ClientDto.Request client);
    ClientDto.Response updateClient(ClientDto.Request client);
    ClientDto.Response retrieveClient(Long idClient);
    void removeClient(Long idClient);
    List<ClientReservationCountDto> retrieveTopClientsByReservationCount();
    List<Client> addClients(List<Client> clients);
}

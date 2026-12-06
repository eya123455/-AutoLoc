package tn.esprit.autoloc.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.data.domain.PageRequest;
import tn.esprit.autoloc.domain.Client;
import tn.esprit.autoloc.repository.ClientRepository;
import tn.esprit.autoloc.web.EntityNotFoundException;
import tn.esprit.autoloc.web.InvalidRequestException;
import tn.esprit.autoloc.web.dto.ClientReservationCountDto;
import tn.esprit.autoloc.web.dto.ClientDto;
import tn.esprit.autoloc.web.mapper.ClientMapper;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ClientServiceImpl implements IClientService {

    private final ClientRepository clientRepository;

    @Override
    public List<ClientDto.Response> retrieveAllClients() {
        return clientRepository.findAll().stream().map(ClientMapper::toResponse).toList();
    }

    @Override
    public ClientDto.Response addClient(ClientDto.Request client) {
        return ClientMapper.toResponse(clientRepository.save(ClientMapper.toNewEntity(client)));
    }

    @Override
    public ClientDto.Response updateClient(ClientDto.Request client) {
        if (client.idClient() == null) {
            throw new InvalidRequestException("L'identifiant du client est obligatoire pour la mise à jour.");
        }
        retrieveClientEntity(client.idClient());
        return ClientMapper.toResponse(clientRepository.save(ClientMapper.toEntity(client)));
    }

    @Override
    public ClientDto.Response retrieveClient(Long idClient) {
        return ClientMapper.toResponse(retrieveClientEntity(idClient));
    }

    @Override
    public void removeClient(Long idClient) {
        retrieveClientEntity(idClient);
        clientRepository.deleteById(idClient);
    }

    @Override
    public List<ClientReservationCountDto> retrieveTopClientsByReservationCount() {
        return clientRepository.findTopClientsByReservationCount(PageRequest.of(0, 5));
    }

    private Client retrieveClientEntity(Long idClient) {
        return clientRepository.findById(idClient)
                .orElseThrow(() -> new EntityNotFoundException("Client " + idClient + " introuvable."));
    }

    @Override
    public List<Client> addClients(List<Client> clients) {
        return clientRepository.saveAll(clients);
    }
}

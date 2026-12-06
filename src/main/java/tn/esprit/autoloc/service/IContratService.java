package tn.esprit.autoloc.service;

import tn.esprit.autoloc.domain.Contrat;
import tn.esprit.autoloc.dto.ContratDTO;
import tn.esprit.autoloc.web.dto.ContratDto;
import java.util.List;
import java.time.LocalDate;

public interface IContratService {
    List<ContratDto.Response> retrieveAllContrats();
    ContratDto.Response addContrat(ContratDto.Request contrat);
    ContratDto.Response updateContrat(ContratDto.Request contrat);
    ContratDto.Response retrieveContrat(Long idContrat);
    void removeContrat(Long idContrat);
    List<ContratDto.Response> retrieveContratsByClientName(String nom, String prenom);
    List<ContratDto.Response> retrieveValidContractsExpiringWithinHours(int heures);
    List<Contrat> addContrats(List<Contrat> contrats);
    ContratDTO affecterContratAReservation(LocalDate dateSignature, LocalDate dateDebut, LocalDate dateFin);
}

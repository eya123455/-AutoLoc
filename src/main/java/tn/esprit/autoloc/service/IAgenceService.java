package tn.esprit.autoloc.service;

import tn.esprit.autoloc.domain.Agence;
import tn.esprit.autoloc.web.dto.AgenceDto;
import tn.esprit.autoloc.web.dto.AgenceRevenueDto;
import java.math.BigDecimal;
import java.util.List;

public interface IAgenceService {
    List<AgenceDto.Response> retrieveAllAgences();
    AgenceDto.Response addAgence(AgenceDto.Request agence);
    AgenceDto.Response updateAgence(AgenceDto.Request agence);
    AgenceDto.Response retrieveAgence(Long idAgence);
    void removeAgence(Long idAgence);
    List<AgenceDto.Response> retrieveAgencesWithContractsAbove(BigDecimal montant);
    List<AgenceRevenueDto> retrieveRevenueByAgency();
    List<Agence> addAgences(List<Agence> agences);
}

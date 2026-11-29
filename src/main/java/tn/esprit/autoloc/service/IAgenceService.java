package tn.esprit.autoloc.service;

import tn.esprit.autoloc.domain.Agence;
import tn.esprit.autoloc.web.dto.AgenceDto;
import java.util.List;

public interface IAgenceService {
    List<AgenceDto.Response> retrieveAllAgences();
    AgenceDto.Response addAgence(AgenceDto.Request agence);
    AgenceDto.Response updateAgence(AgenceDto.Request agence);
    AgenceDto.Response retrieveAgence(Long idAgence);
    void removeAgence(Long idAgence);
    List<Agence> addAgences(List<Agence> agences);
}

package tn.esprit.autoloc.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import tn.esprit.autoloc.domain.Agence;
import tn.esprit.autoloc.repository.AgenceRepository;
import tn.esprit.autoloc.web.EntityNotFoundException;
import tn.esprit.autoloc.web.InvalidRequestException;
import tn.esprit.autoloc.web.dto.AgenceDto;
import tn.esprit.autoloc.web.dto.AgenceRevenueDto;
import tn.esprit.autoloc.web.mapper.AgenceMapper;
import java.math.BigDecimal;
import java.util.List;

@Service
@RequiredArgsConstructor
public class AgenceServiceImpl implements IAgenceService {

    private final AgenceRepository agenceRepository;

    @Override
    public List<AgenceDto.Response> retrieveAllAgences() {
        return agenceRepository.findAll().stream().map(AgenceMapper::toResponse).toList();
    }

    @Override
    public AgenceDto.Response addAgence(AgenceDto.Request agence) {
        return AgenceMapper.toResponse(agenceRepository.save(AgenceMapper.toNewEntity(agence)));
    }

    @Override
    public AgenceDto.Response updateAgence(AgenceDto.Request agence) {
        if (agence.idAgence() == null) {
            throw new InvalidRequestException("L'identifiant de l'agence est obligatoire pour la mise à jour.");
        }
        Agence existingAgence = retrieveAgenceEntity(agence.idAgence());
        return AgenceMapper.toResponse(
                agenceRepository.save(AgenceMapper.updateEntity(agence, existingAgence)));
    }

    @Override
    public AgenceDto.Response retrieveAgence(Long idAgence) {
        return AgenceMapper.toResponse(retrieveAgenceEntity(idAgence));
    }

    @Override
    public void removeAgence(Long idAgence) {
        retrieveAgenceEntity(idAgence);
        agenceRepository.deleteById(idAgence);
    }

    @Override
    public List<AgenceDto.Response> retrieveAgencesWithContractsAbove(BigDecimal montant) {
        return agenceRepository.findDistinctByVehicules_Reservations_Contrat_MontantTotalGreaterThan(montant)
                .stream()
                .map(AgenceMapper::toResponse)
                .toList();
    }

    @Override
    public List<AgenceRevenueDto> retrieveRevenueByAgency() {
        return agenceRepository.findRevenueByAgency();
    }

    private Agence retrieveAgenceEntity(Long idAgence) {
        return agenceRepository.findById(idAgence)
                .orElseThrow(() -> new EntityNotFoundException("Agence " + idAgence + " introuvable."));
    }

    @Override
    public List<Agence> addAgences(List<Agence> agences) {
        return agenceRepository.saveAll(agences);
    }
}

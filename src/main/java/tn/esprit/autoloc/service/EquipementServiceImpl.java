package tn.esprit.autoloc.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import tn.esprit.autoloc.domain.Equipement;
import tn.esprit.autoloc.repository.EquipementRepository;
import tn.esprit.autoloc.web.EntityNotFoundException;
import tn.esprit.autoloc.web.InvalidRequestException;
import tn.esprit.autoloc.web.dto.EquipementDto;
import tn.esprit.autoloc.web.mapper.EquipementMapper;
import java.util.List;

@Service
@RequiredArgsConstructor
public class EquipementServiceImpl implements IEquipementService {

    private final EquipementRepository equipementRepository;

    @Override
    public List<EquipementDto.Response> retrieveAllEquipements() {
        return equipementRepository.findAll().stream().map(EquipementMapper::toResponse).toList();
    }

    @Override
    public EquipementDto.Response addEquipement(EquipementDto.Request equipement) {
        return EquipementMapper.toResponse(equipementRepository.save(EquipementMapper.toNewEntity(equipement)));
    }

    @Override
    public EquipementDto.Response updateEquipement(EquipementDto.Request equipement) {
        if (equipement.idEquipement() == null) {
            throw new InvalidRequestException("L'identifiant de l'équipement est obligatoire pour la mise à jour.");
        }
        retrieveEquipementEntity(equipement.idEquipement());
        return EquipementMapper.toResponse(equipementRepository.save(EquipementMapper.toEntity(equipement)));
    }

    @Override
    public EquipementDto.Response retrieveEquipement(Long idEquipement) {
        return EquipementMapper.toResponse(retrieveEquipementEntity(idEquipement));
    }

    @Override
    public void removeEquipement(Long idEquipement) {
        retrieveEquipementEntity(idEquipement);
        equipementRepository.deleteById(idEquipement);
    }

    private Equipement retrieveEquipementEntity(Long idEquipement) {
        return equipementRepository.findById(idEquipement)
                .orElseThrow(() -> new EntityNotFoundException("Équipement " + idEquipement + " introuvable."));
    }

    @Override
    public List<Equipement> addEquipements(List<Equipement> equipements) {
        return equipementRepository.saveAll(equipements);
    }
}

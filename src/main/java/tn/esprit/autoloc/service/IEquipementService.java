package tn.esprit.autoloc.service;

import tn.esprit.autoloc.domain.Equipement;
import tn.esprit.autoloc.web.dto.EquipementDto;
import java.util.List;

public interface IEquipementService {
    List<EquipementDto.Response> retrieveAllEquipements();
    EquipementDto.Response addEquipement(EquipementDto.Request equipement);
    EquipementDto.Response updateEquipement(EquipementDto.Request equipement);
    EquipementDto.Response retrieveEquipement(Long idEquipement);
    void removeEquipement(Long idEquipement);
    List<Equipement> addEquipements(List<Equipement> equipements);
}

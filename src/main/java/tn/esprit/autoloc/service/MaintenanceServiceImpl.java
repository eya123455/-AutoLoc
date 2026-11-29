package tn.esprit.autoloc.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import tn.esprit.autoloc.domain.Maintenance;
import tn.esprit.autoloc.repository.MaintenanceRepository;
import tn.esprit.autoloc.web.EntityNotFoundException;
import tn.esprit.autoloc.web.InvalidRequestException;
import tn.esprit.autoloc.web.dto.MaintenanceDto;
import tn.esprit.autoloc.web.mapper.MaintenanceMapper;
import java.util.List;

@Service
@RequiredArgsConstructor
public class MaintenanceServiceImpl implements IMaintenanceService {

    private final MaintenanceRepository maintenanceRepository;

    @Override
    public List<MaintenanceDto.Response> retrieveAllMaintenances() {
        return maintenanceRepository.findAll().stream().map(MaintenanceMapper::toResponse).toList();
    }

    @Override
    public MaintenanceDto.Response addMaintenance(MaintenanceDto.Request maintenance) {
        return MaintenanceMapper.toResponse(
                maintenanceRepository.save(MaintenanceMapper.toNewEntity(maintenance)));
    }

    @Override
    public MaintenanceDto.Response updateMaintenance(MaintenanceDto.Request maintenance) {
        if (maintenance.idMaintenance() == null) {
            throw new InvalidRequestException("L'identifiant de la maintenance est obligatoire pour la mise à jour.");
        }
        Maintenance existingMaintenance = retrieveMaintenanceEntity(maintenance.idMaintenance());
        return MaintenanceMapper.toResponse(
                maintenanceRepository.save(MaintenanceMapper.updateEntity(maintenance, existingMaintenance)));
    }

    @Override
    public MaintenanceDto.Response retrieveMaintenance(Long idMaintenance) {
        return MaintenanceMapper.toResponse(retrieveMaintenanceEntity(idMaintenance));
    }

    @Override
    public void removeMaintenance(Long idMaintenance) {
        retrieveMaintenanceEntity(idMaintenance);
        maintenanceRepository.deleteById(idMaintenance);
    }

    private Maintenance retrieveMaintenanceEntity(Long idMaintenance) {
        return maintenanceRepository.findById(idMaintenance)
                .orElseThrow(() -> new EntityNotFoundException("Maintenance " + idMaintenance + " introuvable."));
    }

    @Override
    public List<Maintenance> addMaintenances(List<Maintenance> maintenances) {
        return maintenanceRepository.saveAll(maintenances);
    }
}

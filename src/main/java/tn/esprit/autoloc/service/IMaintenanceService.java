package tn.esprit.autoloc.service;

import tn.esprit.autoloc.domain.Maintenance;
import tn.esprit.autoloc.web.dto.MaintenanceDto;
import java.util.List;

public interface IMaintenanceService {
    List<MaintenanceDto.Response> retrieveAllMaintenances();
    MaintenanceDto.Response addMaintenance(MaintenanceDto.Request maintenance);
    MaintenanceDto.Response updateMaintenance(MaintenanceDto.Request maintenance);
    MaintenanceDto.Response retrieveMaintenance(Long idMaintenance);
    void removeMaintenance(Long idMaintenance);
    List<Maintenance> addMaintenances(List<Maintenance> maintenances);
}

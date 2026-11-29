package tn.esprit.autoloc.web.mapper;

import tn.esprit.autoloc.domain.Maintenance;
import tn.esprit.autoloc.web.dto.MaintenanceDto;

public final class MaintenanceMapper {

    private MaintenanceMapper() {
    }

    public static Maintenance toEntity(MaintenanceDto.Request dto) {
        return new Maintenance(dto.idMaintenance(), dto.dateDebut(), dto.dateFin(), dto.description(), null);
    }

    public static Maintenance toNewEntity(MaintenanceDto.Request dto) {
        return new Maintenance(null, dto.dateDebut(), dto.dateFin(), dto.description(), null);
    }

    public static Maintenance updateEntity(MaintenanceDto.Request dto, Maintenance maintenance) {
        maintenance.setDateDebut(dto.dateDebut());
        maintenance.setDateFin(dto.dateFin());
        maintenance.setDescription(dto.description());
        return maintenance;
    }

    public static MaintenanceDto.Response toResponse(Maintenance maintenance) {
        return new MaintenanceDto.Response(maintenance.getIdMaintenance(), maintenance.getDateDebut(),
                maintenance.getDateFin(), maintenance.getDescription());
    }
}

package tn.esprit.autoloc.web.controller;

import lombok.RequiredArgsConstructor;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;
import tn.esprit.autoloc.service.IMaintenanceService;
import tn.esprit.autoloc.web.dto.MaintenanceDto;
import java.util.List;

@RestController
@RequestMapping("/maintenances")
@RequiredArgsConstructor
public class MaintenanceController {

    private final IMaintenanceService maintenanceService;

    @GetMapping
    public List<MaintenanceDto.Response> retrieveAllMaintenances() {
        return maintenanceService.retrieveAllMaintenances();
    }

    @PostMapping
    public MaintenanceDto.Response addMaintenance(@Valid @RequestBody MaintenanceDto.Request maintenance) {
        return maintenanceService.addMaintenance(maintenance);
    }

    @PutMapping
    public MaintenanceDto.Response updateMaintenance(@Valid @RequestBody MaintenanceDto.Request maintenance) {
        return maintenanceService.updateMaintenance(maintenance);
    }

    @GetMapping("/{id}")
    public MaintenanceDto.Response retrieveMaintenance(@PathVariable Long id) {
        return maintenanceService.retrieveMaintenance(id);
    }

    @DeleteMapping("/{id}")
    public void removeMaintenance(@PathVariable Long id) {
        maintenanceService.removeMaintenance(id);
    }
}

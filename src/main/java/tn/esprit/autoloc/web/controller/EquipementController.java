package tn.esprit.autoloc.web.controller;

import lombok.RequiredArgsConstructor;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;
import tn.esprit.autoloc.service.IEquipementService;
import tn.esprit.autoloc.web.dto.EquipementDto;
import java.util.List;

@RestController
@RequestMapping("/equipements")
@RequiredArgsConstructor
public class EquipementController {

    private final IEquipementService equipementService;

    @GetMapping
    public List<EquipementDto.Response> retrieveAllEquipements() {
        return equipementService.retrieveAllEquipements();
    }

    @PostMapping
    public EquipementDto.Response addEquipement(@Valid @RequestBody EquipementDto.Request equipement) {
        return equipementService.addEquipement(equipement);
    }

    @PutMapping
    public EquipementDto.Response updateEquipement(@Valid @RequestBody EquipementDto.Request equipement) {
        return equipementService.updateEquipement(equipement);
    }

    @GetMapping("/{id}")
    public EquipementDto.Response retrieveEquipement(@PathVariable Long id) {
        return equipementService.retrieveEquipement(id);
    }

    @DeleteMapping("/{id}")
    public void removeEquipement(@PathVariable Long id) {
        equipementService.removeEquipement(id);
    }
}

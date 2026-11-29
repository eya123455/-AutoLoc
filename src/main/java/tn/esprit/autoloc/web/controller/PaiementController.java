package tn.esprit.autoloc.web.controller;

import lombok.RequiredArgsConstructor;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;
import tn.esprit.autoloc.service.IPaiementService;
import tn.esprit.autoloc.web.dto.PaiementDto;
import java.util.List;

@RestController
@RequestMapping("/paiements")
@RequiredArgsConstructor
public class PaiementController {

    private final IPaiementService paiementService;

    @GetMapping
    public List<PaiementDto.Response> retrieveAllPaiements() {
        return paiementService.retrieveAllPaiements();
    }

    @PostMapping
    public PaiementDto.Response addPaiement(@Valid @RequestBody PaiementDto.Request paiement) {
        return paiementService.addPaiement(paiement);
    }

    @PutMapping
    public PaiementDto.Response updatePaiement(@Valid @RequestBody PaiementDto.Request paiement) {
        return paiementService.updatePaiement(paiement);
    }

    @GetMapping("/{id}")
    public PaiementDto.Response retrievePaiement(@PathVariable Long id) {
        return paiementService.retrievePaiement(id);
    }

    @DeleteMapping("/{id}")
    public void removePaiement(@PathVariable Long id) {
        paiementService.removePaiement(id);
    }
}

package tn.esprit.autoloc.service;

import tn.esprit.autoloc.domain.Paiement;
import tn.esprit.autoloc.web.dto.PaiementDto;
import java.util.List;

public interface IPaiementService {
    List<PaiementDto.Response> retrieveAllPaiements();
    PaiementDto.Response addPaiement(PaiementDto.Request paiement);
    PaiementDto.Response updatePaiement(PaiementDto.Request paiement);
    PaiementDto.Response retrievePaiement(Long idPaiement);
    void removePaiement(Long idPaiement);
    List<Paiement> addPaiements(List<Paiement> paiements);
}

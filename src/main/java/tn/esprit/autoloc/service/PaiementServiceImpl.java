package tn.esprit.autoloc.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import tn.esprit.autoloc.domain.Paiement;
import tn.esprit.autoloc.repository.PaiementRepository;
import tn.esprit.autoloc.web.EntityNotFoundException;
import tn.esprit.autoloc.web.InvalidRequestException;
import tn.esprit.autoloc.web.dto.PaiementDto;
import tn.esprit.autoloc.web.mapper.PaiementMapper;
import java.util.List;

@Service
@RequiredArgsConstructor
public class PaiementServiceImpl implements IPaiementService {

    private final PaiementRepository paiementRepository;

    @Override
    public List<PaiementDto.Response> retrieveAllPaiements() {
        return paiementRepository.findAll().stream().map(PaiementMapper::toResponse).toList();
    }

    @Override
    public PaiementDto.Response addPaiement(PaiementDto.Request paiement) {
        return PaiementMapper.toResponse(paiementRepository.save(PaiementMapper.toNewEntity(paiement)));
    }

    @Override
    public PaiementDto.Response updatePaiement(PaiementDto.Request paiement) {
        if (paiement.idPaiement() == null) {
            throw new InvalidRequestException("L'identifiant du paiement est obligatoire pour la mise à jour.");
        }
        retrievePaiementEntity(paiement.idPaiement());
        return PaiementMapper.toResponse(paiementRepository.save(PaiementMapper.toEntity(paiement)));
    }

    @Override
    public PaiementDto.Response retrievePaiement(Long idPaiement) {
        return PaiementMapper.toResponse(retrievePaiementEntity(idPaiement));
    }

    @Override
    public void removePaiement(Long idPaiement) {
        retrievePaiementEntity(idPaiement);
        paiementRepository.deleteById(idPaiement);
    }

    private Paiement retrievePaiementEntity(Long idPaiement) {
        return paiementRepository.findById(idPaiement)
                .orElseThrow(() -> new EntityNotFoundException("Paiement " + idPaiement + " introuvable."));
    }

    @Override
    public List<Paiement> addPaiements(List<Paiement> paiements) {
        return paiementRepository.saveAll(paiements);
    }
}

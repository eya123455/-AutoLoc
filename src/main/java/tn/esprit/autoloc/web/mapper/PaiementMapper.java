package tn.esprit.autoloc.web.mapper;

import tn.esprit.autoloc.domain.Paiement;
import tn.esprit.autoloc.web.dto.PaiementDto;

public final class PaiementMapper {

    private PaiementMapper() {
    }

    public static Paiement toEntity(PaiementDto.Request dto) {
        return new Paiement(dto.idPaiement(), dto.montant(), dto.datePaiement(), dto.modePaiement());
    }

    public static Paiement toNewEntity(PaiementDto.Request dto) {
        return new Paiement(null, dto.montant(), dto.datePaiement(), dto.modePaiement());
    }

    public static PaiementDto.Response toResponse(Paiement paiement) {
        return new PaiementDto.Response(paiement.getIdPaiement(), paiement.getMontant(),
                paiement.getDatePaiement(), paiement.getModePaiement());
    }
}

package tn.esprit.autoloc.web.mapper;

import tn.esprit.autoloc.domain.Contrat;
import tn.esprit.autoloc.dto.ContratDTO;
import tn.esprit.autoloc.web.dto.ContratDto;

public final class ContratMapper {

    private ContratMapper() {
    }

    public static Contrat toEntity(ContratDto.Request dto) {
        return new Contrat(dto.idContrat(), dto.dateSignature(), dto.montantTotal(), dto.valide(), null);
    }

    public static Contrat toNewEntity(ContratDto.Request dto) {
        return new Contrat(null, dto.dateSignature(), dto.montantTotal(), dto.valide(), null);
    }

    public static Contrat updateEntity(ContratDto.Request dto, Contrat contrat) {
        contrat.setDateSignature(dto.dateSignature());
        contrat.setMontantTotal(dto.montantTotal());
        contrat.setValide(dto.valide());
        return contrat;
    }

    public static ContratDto.Response toResponse(Contrat contrat) {
        return new ContratDto.Response(contrat.getIdContrat(), contrat.getDateSignature(),
                contrat.getMontantTotal(), contrat.getValide());
    }

    public static ContratDTO toAssignmentDto(Contrat contrat) {
        return new ContratDTO(
                contrat.getIdContrat(),
                contrat.getDateSignature(),
                contrat.getMontantTotal(),
                contrat.getValide(),
                contrat.getReservation() == null ? null : contrat.getReservation().getIdReservation());
    }
}

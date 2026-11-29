package tn.esprit.autoloc.web.mapper;

import tn.esprit.autoloc.domain.Agence;
import tn.esprit.autoloc.web.dto.AgenceDto;

public final class AgenceMapper {

    private AgenceMapper() {
    }

    public static Agence toEntity(AgenceDto.Request dto) {
        return new Agence(dto.idAgence(), dto.nom(), dto.ville(), dto.adresse(), dto.telephone());
    }

    public static Agence toNewEntity(AgenceDto.Request dto) {
        return new Agence(null, dto.nom(), dto.ville(), dto.adresse(), dto.telephone());
    }

    public static AgenceDto.Response toResponse(Agence agence) {
        return new AgenceDto.Response(agence.getIdAgence(), agence.getNom(), agence.getVille(),
                agence.getAdresse(), agence.getTelephone());
    }
}

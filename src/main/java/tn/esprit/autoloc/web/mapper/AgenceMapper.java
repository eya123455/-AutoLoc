package tn.esprit.autoloc.web.mapper;

import tn.esprit.autoloc.domain.Agence;
import tn.esprit.autoloc.web.dto.AgenceDto;

import java.util.LinkedHashSet;

public final class AgenceMapper {

    private AgenceMapper() {
    }

    public static Agence toNewEntity(AgenceDto.Request dto) {
        return new Agence(null, dto.nom(), dto.ville(), dto.adresse(), dto.telephone(),
                new LinkedHashSet<>());
    }

    public static Agence updateEntity(AgenceDto.Request dto, Agence agence) {
        agence.setNom(dto.nom());
        agence.setVille(dto.ville());
        agence.setAdresse(dto.adresse());
        agence.setTelephone(dto.telephone());
        return agence;
    }

    public static AgenceDto.Response toResponse(Agence agence) {
        return new AgenceDto.Response(agence.getIdAgence(), agence.getNom(), agence.getVille(),
                agence.getAdresse(), agence.getTelephone());
    }
}

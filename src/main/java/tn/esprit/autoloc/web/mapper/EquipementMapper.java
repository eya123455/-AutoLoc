package tn.esprit.autoloc.web.mapper;

import tn.esprit.autoloc.domain.Equipement;
import tn.esprit.autoloc.web.dto.EquipementDto;

public final class EquipementMapper {

    private EquipementMapper() {
    }

    public static Equipement toEntity(EquipementDto.Request dto) {
        return new Equipement(dto.idEquipement(), dto.libelle());
    }

    public static Equipement toNewEntity(EquipementDto.Request dto) {
        return new Equipement(null, dto.libelle());
    }

    public static EquipementDto.Response toResponse(Equipement equipement) {
        return new EquipementDto.Response(equipement.getIdEquipement(), equipement.getLibelle());
    }
}

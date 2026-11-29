package tn.esprit.autoloc.web.mapper;

import tn.esprit.autoloc.domain.Employe;
import tn.esprit.autoloc.web.dto.EmployeDto;

public final class EmployeMapper {

    private EmployeMapper() {
    }

    public static Employe toEntity(EmployeDto.Request dto) {
        return new Employe(dto.idEmploye(), dto.nom(), dto.prenom(), dto.role());
    }

    public static Employe toNewEntity(EmployeDto.Request dto) {
        return new Employe(null, dto.nom(), dto.prenom(), dto.role());
    }

    public static EmployeDto.Response toResponse(Employe employe) {
        return new EmployeDto.Response(employe.getIdEmploye(), employe.getNom(),
                employe.getPrenom(), employe.getRole());
    }
}

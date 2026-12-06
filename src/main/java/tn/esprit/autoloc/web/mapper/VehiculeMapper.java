package tn.esprit.autoloc.web.mapper;

import tn.esprit.autoloc.domain.Vehicule;
import tn.esprit.autoloc.dto.VehiculeDTO;
import tn.esprit.autoloc.web.dto.VehiculeDto;

import java.util.LinkedHashSet;

public final class VehiculeMapper {

    private VehiculeMapper() {
    }

    public static Vehicule toEntity(VehiculeDto.Request dto) {
        return new Vehicule(dto.idVehicule(), dto.immatriculation(), dto.marque(), dto.modele(),
                dto.categorie(), dto.tarifJournalier(), dto.statut(),
                new LinkedHashSet<>(), new LinkedHashSet<>(), null, new LinkedHashSet<>());
    }

    public static Vehicule toNewEntity(VehiculeDto.Request dto) {
        return new Vehicule(null, dto.immatriculation(), dto.marque(), dto.modele(),
                dto.categorie(), dto.tarifJournalier(), dto.statut(),
                new LinkedHashSet<>(), new LinkedHashSet<>(), null, new LinkedHashSet<>());
    }

    public static Vehicule updateEntity(VehiculeDto.Request dto, Vehicule vehicule) {
        vehicule.setImmatriculation(dto.immatriculation());
        vehicule.setMarque(dto.marque());
        vehicule.setModele(dto.modele());
        vehicule.setCategorie(dto.categorie());
        vehicule.setTarifJournalier(dto.tarifJournalier());
        vehicule.setStatut(dto.statut());
        return vehicule;
    }

    public static VehiculeDto.Response toResponse(Vehicule vehicule) {
        return new VehiculeDto.Response(vehicule.getIdVehicule(), vehicule.getImmatriculation(),
                vehicule.getMarque(), vehicule.getModele(), vehicule.getCategorie(),
                vehicule.getTarifJournalier(), vehicule.getStatut(),
                vehicule.getAgence() == null ? null : vehicule.getAgence().getIdAgence());
    }

    public static VehiculeDTO toAssignmentDto(Vehicule vehicule) {
        return new VehiculeDTO(
                vehicule.getIdVehicule(),
                vehicule.getImmatriculation(),
                vehicule.getMarque(),
                vehicule.getModele(),
                vehicule.getCategorie(),
                vehicule.getTarifJournalier(),
                vehicule.getStatut(),
                vehicule.getEquipements().stream().map(equipement -> equipement.getIdEquipement()).sorted().toList(),
                vehicule.getMaintenances().stream().map(maintenance -> maintenance.getIdMaintenance()).sorted().toList());
    }
}

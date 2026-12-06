package tn.esprit.autoloc.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.esprit.autoloc.domain.Agence;
import tn.esprit.autoloc.domain.CategorieVehicule;
import tn.esprit.autoloc.domain.Equipement;
import tn.esprit.autoloc.domain.Maintenance;
import tn.esprit.autoloc.domain.StatutReservation;
import tn.esprit.autoloc.domain.Vehicule;
import tn.esprit.autoloc.dto.VehiculeDTO;
import tn.esprit.autoloc.repository.AgenceRepository;
import tn.esprit.autoloc.repository.EquipementRepository;
import tn.esprit.autoloc.repository.MaintenanceRepository;
import tn.esprit.autoloc.repository.VehiculeRepository;
import tn.esprit.autoloc.web.EntityConflictException;
import tn.esprit.autoloc.web.EntityNotFoundException;
import tn.esprit.autoloc.web.InvalidRequestException;
import tn.esprit.autoloc.web.dto.VehiculeDto;
import tn.esprit.autoloc.web.mapper.VehiculeMapper;

import java.util.List;
import java.time.LocalDate;

@Service
@RequiredArgsConstructor
public class VehiculeServiceImpl implements IVehiculeService {

    private final VehiculeRepository vehiculeRepository;
    private final EquipementRepository equipementRepository;
    private final MaintenanceRepository maintenanceRepository;
    private final AgenceRepository agenceRepository;

    @Override
    public List<VehiculeDto.Response> retrieveAllVehicules() {
        return vehiculeRepository.findAll().stream().map(VehiculeMapper::toResponse).toList();
    }

    @Override
    public VehiculeDto.Response addVehicule(VehiculeDto.Request vehicule) {
        Vehicule entity = VehiculeMapper.toNewEntity(vehicule);
        if (vehicule.idAgence() != null) {
            entity.setAgence(retrieveAgenceEntity(vehicule.idAgence()));
        }
        return VehiculeMapper.toResponse(vehiculeRepository.save(entity));
    }

    @Override
    public VehiculeDto.Response updateVehicule(VehiculeDto.Request vehicule) {
        if (vehicule.idVehicule() == null) {
            throw new InvalidRequestException("L'identifiant du véhicule est obligatoire pour la mise à jour.");
        }
        Vehicule existingVehicule = retrieveVehiculeEntity(vehicule.idVehicule());
        if (vehicule.idAgence() != null) {
            existingVehicule.setAgence(retrieveAgenceEntity(vehicule.idAgence()));
        }
        return VehiculeMapper.toResponse(
                vehiculeRepository.save(VehiculeMapper.updateEntity(vehicule, existingVehicule)));
    }

    @Override
    public VehiculeDto.Response retrieveVehicule(Long idVehicule) {
        return VehiculeMapper.toResponse(retrieveVehiculeEntity(idVehicule));
    }

    @Override
    public void removeVehicule(Long idVehicule) {
        retrieveVehiculeEntity(idVehicule);
        vehiculeRepository.deleteById(idVehicule);
    }

    private Vehicule retrieveVehiculeEntity(Long idVehicule) {
        return vehiculeRepository.findById(idVehicule)
                .orElseThrow(() -> new EntityNotFoundException("Véhicule " + idVehicule + " introuvable."));
    }

    @Override
    public List<Vehicule> addVehicules(List<Vehicule> vehicules) {
        return vehiculeRepository.saveAll(vehicules);
    }

    @Override
    public List<VehiculeDto.Response> retrieveAvailableVehicules(
            String ville,
            CategorieVehicule categorie,
            LocalDate dateDebut,
            LocalDate dateFin) {
        if (ville == null || ville.isBlank() || categorie == null
                || dateDebut == null || dateFin == null || dateDebut.isAfter(dateFin)) {
            throw new InvalidRequestException("La ville, la catégorie et une période valide sont obligatoires.");
        }
        return vehiculeRepository.findAvailableInCityAndCategoryForPeriod(
                        ville.trim(),
                        categorie,
                        dateDebut,
                        dateFin,
                        StatutReservation.CONFIRMEE)
                .stream()
                .map(VehiculeMapper::toResponse)
                .toList();
    }

    @Override
    @Transactional
    public VehiculeDto.Response affecterVehiculeAAgence(Long idVehicule, Long idAgence) {
        Vehicule vehicule = retrieveVehiculeEntity(idVehicule);
        vehicule.setAgence(retrieveAgenceEntity(idAgence));
        return VehiculeMapper.toResponse(vehiculeRepository.save(vehicule));
    }

    private Agence retrieveAgenceEntity(Long idAgence) {
        return agenceRepository.findById(idAgence)
                .orElseThrow(() -> new EntityNotFoundException("Agence " + idAgence + " introuvable."));
    }

    @Override
    @Transactional
    public VehiculeDTO affecterVehiculeAEquipement(Long idVehicule, Long idEquipement) {
        Vehicule vehicule = retrieveVehiculeEntity(idVehicule);
        Equipement equipement = equipementRepository.findById(idEquipement)
                .orElseThrow(() -> new EntityNotFoundException("Équipement " + idEquipement + " introuvable."));

        vehicule.getEquipements().add(equipement);
        return VehiculeMapper.toAssignmentDto(vehiculeRepository.save(vehicule));
    }

    @Override
    @Transactional
    public VehiculeDTO affecterMaintenanceAvehicule(String description, String immatriculation) {
        if (description == null || description.isBlank()) {
            throw new InvalidRequestException("La description de la maintenance est obligatoire.");
        }
        if (immatriculation == null || immatriculation.isBlank()) {
            throw new InvalidRequestException("L'immatriculation du véhicule est obligatoire.");
        }

        List<Maintenance> maintenances = maintenanceRepository.findAllByDescriptionIgnoreCase(description.trim());
        if (maintenances.isEmpty()) {
            throw new EntityNotFoundException("Aucune maintenance trouvée pour cette description.");
        }
        if (maintenances.size() > 1) {
            throw new EntityConflictException(
                    "Plusieurs maintenances correspondent à cette description; l'affectation est ambiguë.");
        }

        Maintenance maintenance = maintenances.get(0);
        Vehicule vehicule = vehiculeRepository.findByImmatriculationIgnoreCase(immatriculation.trim())
                .orElseThrow(() -> new EntityNotFoundException(
                        "Aucun véhicule trouvé pour l'immatriculation " + immatriculation + "."));

        if (maintenance.getVehicule() != null
                && !maintenance.getVehicule().getIdVehicule().equals(vehicule.getIdVehicule())) {
            throw new EntityConflictException("Cette maintenance est déjà affectée à un autre véhicule.");
        }

        maintenance.setVehicule(vehicule);
        vehicule.getMaintenances().add(maintenance);
        maintenanceRepository.save(maintenance);
        return VehiculeMapper.toAssignmentDto(vehicule);
    }
}

package tn.esprit.autoloc.service;

import tn.esprit.autoloc.domain.Vehicule;
import tn.esprit.autoloc.dto.VehiculeDTO;
import tn.esprit.autoloc.web.dto.VehiculeDto;
import java.util.List;

public interface IVehiculeService {
    List<VehiculeDto.Response> retrieveAllVehicules();
    VehiculeDto.Response addVehicule(VehiculeDto.Request vehicule);
    VehiculeDto.Response updateVehicule(VehiculeDto.Request vehicule);
    VehiculeDto.Response retrieveVehicule(Long idVehicule);
    void removeVehicule(Long idVehicule);
    List<Vehicule> addVehicules(List<Vehicule> vehicules);
    VehiculeDto.Response affecterVehiculeAAgence(Long idVehicule, Long idAgence);
    VehiculeDTO affecterVehiculeAEquipement(Long idVehicule, Long idEquipement);
    VehiculeDTO affecterMaintenanceAvehicule(String description, String immatriculation);
}

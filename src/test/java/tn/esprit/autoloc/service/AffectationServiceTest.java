package tn.esprit.autoloc.service;

import org.junit.jupiter.api.Test;
import tn.esprit.autoloc.domain.CategorieVehicule;
import tn.esprit.autoloc.domain.Client;
import tn.esprit.autoloc.domain.Contrat;
import tn.esprit.autoloc.domain.Equipement;
import tn.esprit.autoloc.domain.Maintenance;
import tn.esprit.autoloc.domain.Reservation;
import tn.esprit.autoloc.domain.StatutReservation;
import tn.esprit.autoloc.domain.StatutVehicule;
import tn.esprit.autoloc.domain.Vehicule;
import tn.esprit.autoloc.dto.ContratDTO;
import tn.esprit.autoloc.dto.ReservationResponseDTO;
import tn.esprit.autoloc.dto.ReservationWithContratRequestDTO;
import tn.esprit.autoloc.dto.VehiculeDTO;
import tn.esprit.autoloc.repository.ClientRepository;
import tn.esprit.autoloc.repository.AgenceRepository;
import tn.esprit.autoloc.repository.ContratRepository;
import tn.esprit.autoloc.repository.EquipementRepository;
import tn.esprit.autoloc.repository.MaintenanceRepository;
import tn.esprit.autoloc.repository.ReservationRepository;
import tn.esprit.autoloc.repository.VehiculeRepository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class AffectationServiceTest {

    @Test
    void affecterReservationAClientLinksClientAndReturnsDto() {
        Reservation reservation = reservation(1L);
        Client client = client(2L);
        ReservationRepository reservations = mock(ReservationRepository.class);
        ClientRepository clients = mock(ClientRepository.class);
        when(reservations.findById(1L)).thenReturn(Optional.of(reservation));
        when(clients.findAllByNomIgnoreCaseAndPrenomIgnoreCase("Martin", "Ada")).thenReturn(List.of(client));
        when(reservations.save(reservation)).thenReturn(reservation);

        ReservationResponseDTO response = new ReservationServiceImpl(
                reservations, clients, mock(ContratRepository.class), mock(VehiculeRepository.class))
                .affecterReservationAClient(1L, "Martin", "Ada");

        assertEquals(2L, reservation.getClient().getIdClient());
        assertEquals(2L, response.idClient());
    }

    @Test
    void affecterVehiculeAEquipementLinksEquipmentAndReturnsDto() {
        Vehicule vehicule = vehicule(1L);
        Equipement equipement = new Equipement(2L, "GPS");
        VehiculeRepository vehicules = mock(VehiculeRepository.class);
        EquipementRepository equipements = mock(EquipementRepository.class);
        when(vehicules.findById(1L)).thenReturn(Optional.of(vehicule));
        when(equipements.findById(2L)).thenReturn(Optional.of(equipement));
        when(vehicules.save(vehicule)).thenReturn(vehicule);

        VehiculeDTO response = new VehiculeServiceImpl(
                vehicules, equipements, mock(MaintenanceRepository.class), mock(AgenceRepository.class))
                .affecterVehiculeAEquipement(1L, 2L);

        assertEquals(List.of(2L), response.idEquipements());
    }

    @Test
    void affecterMaintenanceAvehiculeLinksMaintenanceAndReturnsDto() {
        Vehicule vehicule = vehicule(1L);
        Maintenance maintenance = new Maintenance(2L, LocalDate.now(), null, "Vidange", null);
        VehiculeRepository vehicules = mock(VehiculeRepository.class);
        MaintenanceRepository maintenances = mock(MaintenanceRepository.class);
        when(maintenances.findAllByDescriptionIgnoreCase("Vidange")).thenReturn(List.of(maintenance));
        when(vehicules.findByImmatriculationIgnoreCase("AA-123-BB")).thenReturn(Optional.of(vehicule));
        when(maintenances.save(maintenance)).thenReturn(maintenance);

        VehiculeDTO response = new VehiculeServiceImpl(
                vehicules, mock(EquipementRepository.class), maintenances, mock(AgenceRepository.class))
                .affecterMaintenanceAvehicule("Vidange", "AA-123-BB");

        assertEquals(1L, maintenance.getVehicule().getIdVehicule());
        assertEquals(List.of(2L), response.idMaintenances());
    }

    @Test
    void affecterContratAReservationLinksExistingRecordsAndReturnsDto() {
        LocalDate dateDebut = LocalDate.of(2026, 12, 1);
        LocalDate dateFin = LocalDate.of(2026, 12, 3);
        Contrat contrat = new Contrat(3L, LocalDate.of(2026, 11, 30),
                BigDecimal.valueOf(250), true, null);
        Reservation reservation = new Reservation(1L, dateDebut, dateFin,
                StatutReservation.EN_ATTENTE, null, null, null);
        ContratRepository contrats = mock(ContratRepository.class);
        ReservationRepository reservations = mock(ReservationRepository.class);
        when(contrats.findAllByDateSignature(contrat.getDateSignature())).thenReturn(List.of(contrat));
        when(reservations.findAllByDateDebutAndDateFin(dateDebut, dateFin)).thenReturn(List.of(reservation));
        when(contrats.save(contrat)).thenReturn(contrat);

        ContratDTO response = new ContratServiceImpl(contrats, reservations)
                .affecterContratAReservation(contrat.getDateSignature(), dateDebut, dateFin);

        assertEquals(1L, contrat.getReservation().getIdReservation());
        assertEquals(1L, response.idReservation());
    }

    @Test
    void creerReservationEtContratAssociePersistsBothWithRelationship() {
        ReservationRepository reservations = mock(ReservationRepository.class);
        ContratRepository contrats = mock(ContratRepository.class);
        when(reservations.save(any(Reservation.class))).thenAnswer(invocation -> {
            Reservation reservation = invocation.getArgument(0);
            reservation.setIdReservation(10L);
            return reservation;
        });
        when(contrats.save(any(Contrat.class))).thenAnswer(invocation -> {
            Contrat contrat = invocation.getArgument(0);
            contrat.setIdContrat(20L);
            return contrat;
        });
        ReservationWithContratRequestDTO request = new ReservationWithContratRequestDTO(
                LocalDate.of(2026, 12, 1),
                LocalDate.of(2026, 12, 3),
                StatutReservation.EN_ATTENTE,
                LocalDate.of(2026, 11, 30),
                BigDecimal.valueOf(250),
                true,
                null);

        ReservationResponseDTO response = new ReservationServiceImpl(
                reservations, mock(ClientRepository.class), contrats, mock(VehiculeRepository.class))
                .creerReservationEtContratAssocie(request);

        assertEquals(10L, response.idReservation());
        assertEquals(20L, response.idContrat());
    }

    private Reservation reservation(Long id) {
        return new Reservation(id, LocalDate.of(2026, 12, 1), LocalDate.of(2026, 12, 3),
                StatutReservation.EN_ATTENTE, null, null, null);
    }

    private Client client(Long id) {
        return new Client(id, "Martin", "Ada", "ada@example.com", null,
                "PERMIS-1", LocalDate.of(2026, 1, 1));
    }

    private Vehicule vehicule(Long id) {
        return new Vehicule(id, "AA-123-BB", "Renault", "Clio", CategorieVehicule.CITADINE,
                BigDecimal.valueOf(50), StatutVehicule.DISPONIBLE,
                new LinkedHashSet<>(), new LinkedHashSet<>(), null, new LinkedHashSet<>());
    }
}

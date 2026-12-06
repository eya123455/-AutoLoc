package tn.esprit.autoloc.web;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.MockMvc;
import tn.esprit.autoloc.service.IAgenceService;
import tn.esprit.autoloc.service.IClientService;
import tn.esprit.autoloc.service.IContratService;
import tn.esprit.autoloc.service.IReservationService;
import tn.esprit.autoloc.service.IVehiculeService;
import tn.esprit.autoloc.domain.CategorieVehicule;
import tn.esprit.autoloc.web.controller.ClientController;
import tn.esprit.autoloc.web.controller.AgenceController;
import tn.esprit.autoloc.web.controller.ContratController;
import tn.esprit.autoloc.web.controller.ReservationController;
import tn.esprit.autoloc.web.controller.VehiculeController;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.setup.MockMvcBuilders.standaloneSetup;

class KeywordQueryControllerTest {

    private IContratService contratService;
    private IReservationService reservationService;
    private IAgenceService agenceService;
    private IClientService clientService;
    private IVehiculeService vehiculeService;
    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        contratService = mock(IContratService.class);
        reservationService = mock(IReservationService.class);
        agenceService = mock(IAgenceService.class);
        clientService = mock(IClientService.class);
        vehiculeService = mock(IVehiculeService.class);
        mockMvc = standaloneSetup(
                new ContratController(contratService),
                new ReservationController(reservationService),
                new AgenceController(agenceService),
                new ClientController(clientService),
                new VehiculeController(vehiculeService))
                .build();
    }

    @Test
    void exposesContractSearchByClientNameAndFirstname() throws Exception {
        when(contratService.retrieveContratsByClientName("Martin", "Ada")).thenReturn(List.of());

        mockMvc.perform(get("/contrats/client")
                        .param("nom", "Martin")
                        .param("prenom", "Ada"))
                .andExpect(status().isOk())
                .andExpect(content().json("[]"));

        verify(contratService).retrieveContratsByClientName("Martin", "Ada");
    }

    @Test
    void exposesReservationSearchWithIsoDates() throws Exception {
        LocalDate dateDebut = LocalDate.of(2026, 1, 1);
        LocalDate dateFin = LocalDate.of(2026, 12, 31);
        when(reservationService.retrieveReservationsByClientAndVehiculeBetweenDates(
                7L, 4L, dateDebut, dateFin)).thenReturn(List.of());

        mockMvc.perform(get("/reservations/recherche")
                        .param("idClient", "7")
                        .param("idVehicule", "4")
                        .param("dateDebut", "2026-01-01")
                        .param("dateFin", "2026-12-31"))
                .andExpect(status().isOk())
                .andExpect(content().json("[]"));

        verify(reservationService).retrieveReservationsByClientAndVehiculeBetweenDates(
                7L, 4L, dateDebut, dateFin);
    }

    @Test
    void exposesAgencySearchByStrictlyGreaterContractAmount() throws Exception {
        BigDecimal montant = new BigDecimal("500.00");
        when(agenceService.retrieveAgencesWithContractsAbove(montant)).thenReturn(List.of());

        mockMvc.perform(get("/agences/contrats/montant-superieur")
                        .param("montant", "500.00"))
                .andExpect(status().isOk())
                .andExpect(content().json("[]"));

        verify(agenceService).retrieveAgencesWithContractsAbove(montant);
    }

    @Test
    void exposesAvailableVehicleSearch() throws Exception {
        LocalDate dateDebut = LocalDate.of(2026, 8, 1);
        LocalDate dateFin = LocalDate.of(2026, 8, 10);
        when(vehiculeService.retrieveAvailableVehicules(
                "Tunis", CategorieVehicule.CITADINE, dateDebut, dateFin)).thenReturn(List.of());

        mockMvc.perform(get("/vehicules/disponibles")
                        .param("ville", "Tunis")
                        .param("categorie", "CITADINE")
                        .param("dateDebut", "2026-08-01")
                        .param("dateFin", "2026-08-10"))
                .andExpect(status().isOk())
                .andExpect(content().json("[]"));

        verify(vehiculeService).retrieveAvailableVehicules(
                "Tunis", CategorieVehicule.CITADINE, dateDebut, dateFin);
    }

    @Test
    void exposesAgencyRevenueQuery() throws Exception {
        when(agenceService.retrieveRevenueByAgency()).thenReturn(List.of());

        mockMvc.perform(get("/agences/chiffre-affaires"))
                .andExpect(status().isOk())
                .andExpect(content().json("[]"));

        verify(agenceService).retrieveRevenueByAgency();
    }

    @Test
    void exposesContractsExpiringWithinHours() throws Exception {
        when(contratService.retrieveValidContractsExpiringWithinHours(24)).thenReturn(List.of());

        mockMvc.perform(get("/contrats/echeance").param("heures", "24"))
                .andExpect(status().isOk())
                .andExpect(content().json("[]"));

        verify(contratService).retrieveValidContractsExpiringWithinHours(24);
    }

    @Test
    void exposesTopFiveClientsQuery() throws Exception {
        when(clientService.retrieveTopClientsByReservationCount()).thenReturn(List.of());

        mockMvc.perform(get("/clients/top-reservations"))
                .andExpect(status().isOk())
                .andExpect(content().json("[]"));

        verify(clientService).retrieveTopClientsByReservationCount();
    }
}

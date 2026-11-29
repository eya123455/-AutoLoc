package tn.esprit.autoloc.web.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

public final class MaintenanceDto {

    private MaintenanceDto() {
    }

    public record Request(
            Long idMaintenance,
            @NotNull LocalDate dateDebut,
            LocalDate dateFin,
            @Size(max = 500) String description) {
    }

    public record Response(
            Long idMaintenance,
            LocalDate dateDebut,
            LocalDate dateFin,
            String description) {
    }
}

package tn.esprit.autoloc.web.dto;

import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;
import java.time.LocalDate;

public final class ContratDto {

    private ContratDto() {
    }

    public record Request(
            Long idContrat,
            @NotNull LocalDate dateSignature,
            @NotNull @Positive @Digits(integer = 8, fraction = 2) BigDecimal montantTotal,
            @NotNull Boolean valide) {
    }

    public record Response(
            Long idContrat,
            LocalDate dateSignature,
            BigDecimal montantTotal,
            Boolean valide) {
    }
}

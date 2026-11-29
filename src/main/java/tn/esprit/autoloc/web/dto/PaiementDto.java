package tn.esprit.autoloc.web.dto;

import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import tn.esprit.autoloc.domain.ModePaiement;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public final class PaiementDto {

    private PaiementDto() {
    }

    public record Request(
            Long idPaiement,
            @NotNull @Positive @Digits(integer = 8, fraction = 2) BigDecimal montant,
            @NotNull LocalDateTime datePaiement,
            @NotNull ModePaiement modePaiement) {
    }

    public record Response(
            Long idPaiement,
            BigDecimal montant,
            LocalDateTime datePaiement,
            ModePaiement modePaiement) {
    }
}

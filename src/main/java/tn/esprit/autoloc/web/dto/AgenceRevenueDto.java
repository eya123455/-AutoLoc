package tn.esprit.autoloc.web.dto;

import java.math.BigDecimal;

public record AgenceRevenueDto(Long idAgence, String nom, BigDecimal chiffreAffaires) {

    public AgenceRevenueDto {
        if (chiffreAffaires == null) {
            chiffreAffaires = BigDecimal.ZERO;
        }
    }
}

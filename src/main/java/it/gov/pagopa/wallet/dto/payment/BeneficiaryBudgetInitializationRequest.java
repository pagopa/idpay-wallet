package it.gov.pagopa.wallet.dto.payment;

import com.fasterxml.jackson.annotation.JsonInclude;

public record BeneficiaryBudgetInitializationRequest(
    String initiativeId,
    String userId,
    @JsonInclude(JsonInclude.Include.NON_NULL) String familyId,
    Long beneficiaryBudgetCents) {}

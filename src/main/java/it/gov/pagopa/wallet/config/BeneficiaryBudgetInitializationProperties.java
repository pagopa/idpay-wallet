package it.gov.pagopa.wallet.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(
    prefix = "app.beneficiary-budget.initialization", ignoreUnknownFields = false)
public record BeneficiaryBudgetInitializationProperties(boolean enabled) {}

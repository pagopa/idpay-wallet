package it.gov.pagopa.wallet.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "app.bar-code.budget-ownership", ignoreUnknownFields = false)
public record BarcodeBudgetOwnershipProperties(boolean enabled) {}

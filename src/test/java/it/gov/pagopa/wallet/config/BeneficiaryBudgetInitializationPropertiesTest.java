package it.gov.pagopa.wallet.config;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;

class BeneficiaryBudgetInitializationPropertiesTest {

  private static final String PREFIX = "app.beneficiary-budget.initialization.";
  private static final String ENABLED = PREFIX + "enabled=true";
  private final ApplicationContextRunner context =
      new ApplicationContextRunner().withUserConfiguration(WalletConfig.class);

  @Test
  void defaultsToDisabled() {
    context.run(result ->
        assertThat(result.getBean(BeneficiaryBudgetInitializationProperties.class).enabled())
            .isFalse());
  }

  @Test
  void enablesGlobalInitializationWithoutAdditionalConfiguration() {
    context.withPropertyValues(ENABLED).run(result ->
        assertThat(result.getBean(BeneficiaryBudgetInitializationProperties.class).enabled())
            .isTrue());
  }

  @Test
  void rejectsTheRemovedInitiativeManifest() {
    String oldProperty = PREFIX + "initiatives.example.owner";
    context.withPropertyValues(ENABLED, oldProperty + "=PAYMENT").run(result ->
        assertThat(result.getStartupFailure()).hasStackTraceContaining(oldProperty));
  }

  @EnableConfigurationProperties(BeneficiaryBudgetInitializationProperties.class)
  static class WalletConfig {}
}

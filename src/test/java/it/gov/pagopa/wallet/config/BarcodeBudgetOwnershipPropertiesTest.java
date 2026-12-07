package it.gov.pagopa.wallet.config;

import static org.assertj.core.api.Assertions.assertThat;

import it.gov.pagopa.wallet.config.BarcodeBudgetOwnershipProperties.Initiative;
import it.gov.pagopa.wallet.config.BarcodeBudgetOwnershipProperties.Owner;
import it.gov.pagopa.wallet.config.BarcodeBudgetOwnershipProperties.VoucherMode;
import java.time.Instant;
import org.junit.jupiter.api.Test;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;

class BarcodeBudgetOwnershipPropertiesTest {

  private static final String PREFIX = "app.bar-code.budget-ownership.";
  private static final String ENABLED = PREFIX + "enabled=true";
  private static final String ENTRY = PREFIX + "initiatives.[exact.ID].";
  private final ApplicationContextRunner context =
      new ApplicationContextRunner().withUserConfiguration(WalletConfig.class);

  @Test
  void defaultsToDisabledWithEmptyManifest() {
    context.run(result -> {
      var ownership = result.getBean(BarcodeBudgetOwnershipProperties.class);
      assertThat(ownership.enabled()).isFalse();
      assertThat(ownership.initiatives()).isEmpty();
    });
  }

  @Test
  void bindsTheSharedManifestWithExactInitiativeIds() {
    context.withPropertyValues(ENABLED, ENTRY + "owner=PAYMENT",
            ENTRY + "policy-update-date=2026-11-30T09:00:00Z", ENTRY + "voucher-mode=PER_BARCODE",
            PREFIX + "initiatives.[legacy-example].owner=CALCULATOR")
        .run(result -> {
          var ownership = result.getBean(BarcodeBudgetOwnershipProperties.class);
          assertThat(ownership.enabled()).isTrue();
          assertThat(ownership.initiatives())
              .containsEntry("exact.ID", new Initiative(
                  Owner.PAYMENT, Instant.parse("2026-11-30T09:00:00Z"), VoucherMode.PER_BARCODE))
              .containsEntry("legacy-example", new Initiative(Owner.CALCULATOR, null, null));
        });
  }

  @Test
  void rejectsAnEnabledManifestWithoutClassifications() {
    context.withPropertyValues(ENABLED).run(result ->
        assertThat(result).getFailure().hasRootCauseMessage(
            "Enabled barcode budget ownership requires initiative classifications"));
  }

  @Test
  void rejectsPaymentWithoutRequiredPolicySettings() {
    context.withPropertyValues(ENABLED, ENTRY + "owner=PAYMENT").run(result ->
        assertThat(result).getFailure().hasRootCauseMessage(
            "Payment ownership requires a published policy update date and voucher mode"));
  }

  @Test
  void rejectsCalculatorWithPaymentPolicySettings() {
    context.withPropertyValues(ENABLED, ENTRY + "owner=CALCULATOR", ENTRY + "voucher-mode=LEGACY")
        .run(result -> assertThat(result).getFailure().hasRootCauseMessage(
            "Calculator ownership must not specify Payment policy settings"));
  }

  @Test
  void rejectsUnknownOwner() {
    context.withPropertyValues(ENABLED, ENTRY + "owner=UNKNOWN")
        .run(result -> assertThat(result).hasFailed());
  }

  @EnableConfigurationProperties(BarcodeBudgetOwnershipProperties.class)
  static class WalletConfig {}
}

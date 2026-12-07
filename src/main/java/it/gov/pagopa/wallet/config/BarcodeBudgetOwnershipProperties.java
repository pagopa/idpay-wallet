package it.gov.pagopa.wallet.config;

import java.time.Instant;
import java.util.Map;
import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "app.bar-code.budget-ownership", ignoreUnknownFields = false)
public record BarcodeBudgetOwnershipProperties(boolean enabled, Map<String, Initiative> initiatives) {

  public BarcodeBudgetOwnershipProperties {
    initiatives = initiatives == null ? Map.of() : Map.copyOf(initiatives);
    if (enabled && initiatives.isEmpty()) {
      throw new IllegalArgumentException(
          "Enabled barcode budget ownership requires initiative classifications");
    }
    if (initiatives.keySet().stream().anyMatch(String::isBlank)) {
      throw new IllegalArgumentException("Barcode budget ownership requires nonblank initiative IDs");
    }
  }

  public record Initiative(Owner owner, Instant policyUpdateDate, VoucherMode voucherMode) {

    public Initiative {
      if (owner == null) {
        throw new IllegalArgumentException("Barcode budget ownership requires an explicit owner");
      }
      if (owner == Owner.PAYMENT && (policyUpdateDate == null || voucherMode == null)) {
        throw new IllegalArgumentException(
            "Payment ownership requires a published policy update date and voucher mode");
      }
      if (owner == Owner.CALCULATOR && (policyUpdateDate != null || voucherMode != null)) {
        throw new IllegalArgumentException(
            "Calculator ownership must not specify Payment policy settings");
      }
    }
  }

  public enum Owner { PAYMENT, CALCULATOR }

  public enum VoucherMode { LEGACY, PER_BARCODE }
}

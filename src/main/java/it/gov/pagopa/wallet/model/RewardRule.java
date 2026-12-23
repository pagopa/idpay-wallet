package it.gov.pagopa.wallet.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

/**
 * Read-only view of the initiative rule written by idpay-reward-calculator.
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Document(collection = "reward_rule")
public class RewardRule {

  @Id
  private String id;
  private InitiativeConfig initiativeConfig;

  @Data
  @Builder
  @AllArgsConstructor
  @NoArgsConstructor
  public static class InitiativeConfig {
    private Long maxTrx;
    private TrxRule trxRule;
  }

  @Data
  @Builder
  @AllArgsConstructor
  @NoArgsConstructor
  public static class TrxRule {
    private TrxCount trxCount;
  }

  @Data
  @Builder
  @AllArgsConstructor
  @NoArgsConstructor
  public static class TrxCount {
    private Long to;
    private boolean toIncluded;
  }
}

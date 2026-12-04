package it.gov.pagopa.wallet.dto.reward;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class BeneficiaryCounterRequestDTO {

  private Long beneficiaryBudgetCents;
  private String familyId;
}

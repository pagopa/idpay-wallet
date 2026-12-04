package it.gov.pagopa.wallet.connector;

import it.gov.pagopa.wallet.dto.reward.BeneficiaryCounterRequestDTO;

public interface RewardCalculatorRestConnector {

  void createOnboardingCounters(String initiativeId, String userId, BeneficiaryCounterRequestDTO countersRequest);
}

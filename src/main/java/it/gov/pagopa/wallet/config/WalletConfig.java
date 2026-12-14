package it.gov.pagopa.wallet.config;

import it.gov.pagopa.wallet.connector.InitiativeRestClient;
import it.gov.pagopa.wallet.connector.OnboardingRestClient;
import it.gov.pagopa.wallet.connector.PaymentInstrumentRestClient;
import it.gov.pagopa.wallet.connector.PaymentRestClient;
import it.gov.pagopa.wallet.connector.RewardCalculatorRestClient;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.context.annotation.Configuration;

@Configuration
@EnableConfigurationProperties(BeneficiaryBudgetInitializationProperties.class)
@EnableFeignClients(
    clients = {
      PaymentInstrumentRestClient.class,
      PaymentRestClient.class,
      OnboardingRestClient.class,
      InitiativeRestClient.class,
      RewardCalculatorRestClient.class
    })
public class WalletConfig {}

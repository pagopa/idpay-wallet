package it.gov.pagopa.wallet.connector;

import static com.github.tomakehurst.wiremock.client.WireMock.aResponse;
import static com.github.tomakehurst.wiremock.client.WireMock.containing;
import static com.github.tomakehurst.wiremock.client.WireMock.equalTo;
import static com.github.tomakehurst.wiremock.client.WireMock.equalToJson;
import static com.github.tomakehurst.wiremock.client.WireMock.post;
import static com.github.tomakehurst.wiremock.client.WireMock.postRequestedFor;
import static com.github.tomakehurst.wiremock.client.WireMock.urlEqualTo;
import static com.github.tomakehurst.wiremock.core.WireMockConfiguration.options;

import com.github.tomakehurst.wiremock.WireMockServer;
import it.gov.pagopa.wallet.dto.payment.BarcodeBudgetInitializationRequest;
import java.security.SecureRandom;
import java.util.Base64;
import org.junit.jupiter.api.Test;
import org.springframework.boot.autoconfigure.AutoConfigurations;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.cloud.openfeign.FeignAutoConfiguration;

class PaymentRestClientTest {

  private static final String URL = "/idpay/internal/payment/bar-code/budgets/initialize";

  @Test
  void initializesFamilyAndIndividualBudgetsThroughTheInternalPaymentEndpoint() {
    byte[] tokenBytes = new byte[32];
    new SecureRandom().nextBytes(tokenBytes);
    String token = Base64.getUrlEncoder().withoutPadding().encodeToString(tokenBytes);
    var wireMock = new WireMockServer(options().bindAddress("127.0.0.1").dynamicPort());
    wireMock.start();
    try {
      wireMock.stubFor(post(urlEqualTo(URL)).willReturn(aResponse().withStatus(204)));
      new ApplicationContextRunner()
          .withConfiguration(AutoConfigurations.of(FeignAutoConfiguration.class))
          .withUserConfiguration(ClientConfig.class, PaymentRestConnectorImpl.class)
          .withPropertyValues("rest-client.payment.serviceCode=payment",
              "rest-client.payment.baseUrl=" + wireMock.baseUrl(),
              "app.bar-code.budget-initialization.wallet-token=" + token)
          .run(context -> {
            var connector = context.getBean(PaymentRestConnector.class);
            connector.initializeBarcodeBudget(new BarcodeBudgetInitializationRequest(
                "Initiative.payment", "user:Payment", "family/payment", Long.MAX_VALUE));
            connector.initializeBarcodeBudget(new BarcodeBudgetInitializationRequest(
                "Initiative.payment", "user:Payment", null, 0L));
          });

      wireMock.verify(1, postRequestedFor(urlEqualTo(URL))
          .withHeader("Content-Type", containing("application/json"))
          .withHeader("X-Wallet-Budget-Token", equalTo(token))
          .withRequestBody(equalToJson("""
              {"initiativeId":"Initiative.payment","userId":"user:Payment",
              "familyId":"family/payment","beneficiaryBudgetCents":9223372036854775807}
              """)));
      wireMock.verify(1, postRequestedFor(urlEqualTo(URL))
          .withHeader("X-Wallet-Budget-Token", equalTo(token))
          .withRequestBody(equalToJson("""
              {"initiativeId":"Initiative.payment","userId":"user:Payment","beneficiaryBudgetCents":0}
              """)));
    } finally {
      wireMock.stop();
    }
  }

  @EnableFeignClients(clients = PaymentRestClient.class)
  static class ClientConfig {}
}

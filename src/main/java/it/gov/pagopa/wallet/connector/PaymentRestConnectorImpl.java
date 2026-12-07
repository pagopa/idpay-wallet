package it.gov.pagopa.wallet.connector;

import java.util.Base64;

import feign.FeignException;
import it.gov.pagopa.wallet.dto.payment.BarcodeBudgetInitializationRequest;
import it.gov.pagopa.wallet.dto.payment.TransactionBarCodeCreationRequest;
import it.gov.pagopa.wallet.dto.payment.TransactionBarCodeEnrichedResponse;
import it.gov.pagopa.wallet.exception.custom.InitiativeInvalidException;
import it.gov.pagopa.wallet.exception.custom.PaymentInvocationException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import static it.gov.pagopa.wallet.constants.WalletConstants.ExceptionCode.INITIATIVE_ENDED;
import static it.gov.pagopa.wallet.constants.WalletConstants.ExceptionMessage.*;

@Service
@Slf4j
public class PaymentRestConnectorImpl implements PaymentRestConnector {

  private final PaymentRestClient paymentRestClient;
  private final String walletBudgetToken;

  public PaymentRestConnectorImpl(
      PaymentRestClient paymentRestClient,
      @Value("${app.bar-code.budget-initialization.wallet-token:}") String walletBudgetToken) {
    this.paymentRestClient = paymentRestClient;
    this.walletBudgetToken = walletBudgetToken;
  }

  @Override
  public void initializeBarcodeBudget(BarcodeBudgetInitializationRequest request) {
    if (!isValidBudgetToken(walletBudgetToken)) {
      throw new PaymentInvocationException(ERROR_PAYMENT_BUDGET_TOKEN_MSG);
    }
    try {
      paymentRestClient.initializeBarcodeBudget(walletBudgetToken, request);
    } catch (FeignException e) {
      log.error("[INITIALIZE_BARCODE_BUDGET] Payment invocation failed (status {})", e.status());
      // Feign exceptions can retain the request and credential.
      throw new PaymentInvocationException(ERROR_PAYMENT_INVOCATION_MSG);
    }
  }

  private static boolean isValidBudgetToken(String token) {
    if (token.contains("=")) {
      return false;
    }
    try {
      return Base64.getUrlDecoder().decode(token).length >= 32;
    } catch (IllegalArgumentException e) {
      return false;
    }
  }

    @Override
    public TransactionBarCodeEnrichedResponse createExtendedTransaction(TransactionBarCodeCreationRequest trxBarCodeCreationRequest, String userId) {
        String sanitizedInitiativeId = sanitizeString(trxBarCodeCreationRequest.getInitiativeId());
        String sanitizedUserId = sanitizeString(userId);
      try{
          return paymentRestClient.createExtendedTransaction(trxBarCodeCreationRequest, userId);
      } catch (FeignException e){
          if (e.status() == 403){
              log.error("[CREATE_EXTENDED_TRANSACTION] Voucher generation for the user {} received an error as the initiative {} has ended", sanitizedUserId, sanitizedInitiativeId);
              throw new InitiativeInvalidException(INITIATIVE_ENDED, String.format(INITIATIVE_ENDED_MSG, trxBarCodeCreationRequest.getInitiativeId()), null, true, e);
          }

          log.error("[CREATE_EXTENDED_TRANSACTION] An error occurred while invoking the payment microservice");
          throw new PaymentInvocationException(ERROR_PAYMENT_INVOCATION_MSG, true, e);
      }
    }

    public static String sanitizeString(String str) {
        return str == null ? null : str.replaceAll("[\\r\\n]", "").replaceAll("[^\\w\\s-]", "");
    }
}

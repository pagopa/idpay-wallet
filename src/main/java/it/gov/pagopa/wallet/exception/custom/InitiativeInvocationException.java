package it.gov.pagopa.wallet.exception.custom;

import it.gov.pagopa.common.web.exception.ServiceException;

import static it.gov.pagopa.wallet.constants.WalletConstants.ExceptionCode.GENERIC_ERROR;

public class InitiativeInvocationException extends ServiceException {

  public InitiativeInvocationException(String message) {
    super(GENERIC_ERROR, message, null, false, null);
  }
}

# Barcode onboarding budget initialization

Wallet and Payment share the global switch `app.bar-code.budget-ownership.enabled`,
which defaults to `false`. With the switch off, Wallet still initializes onboarding
counters in Calculator. With the switch on, Payment is the only initializer of the
barcode budget used for both standard and extended barcodes. There is no per-initiative
manifest, policy pin, or Calculator fallback.

When enabled, Wallet posts the original initiative ID, user ID, optional family ID and
initial budget amount in cents (`beneficiaryBudgetCents`, unchanged on the wire) to
`/idpay/internal/payment/bar-code/budgets/initialize`. Payment returns `204` for a new
initialization or an identical replay. An error stops onboarding before issuance or
persistence. Successful initialization in either service is followed by the existing
automatic extended barcode issuance, Wallet persistence, Timeline and audit. `JOINED`
does not initialize a budget or issue a barcode.

**Release blocker: keep the switch off in both services.** Wallet initializes one
Calculator counter per `ONBOARDING_OK` outcome today, with no payment-channel field, and
automatically requests an extended barcode for each such outcome. The outcome channel
is `IO` or `WEB`; it cannot distinguish QR, IDPay Code and barcode budgets. Repeating
the Calculator call alongside Payment could initialize the same migrated budget twice.
Before activation, verify end to end that QR and IDPay Code retain any required Calculator
initialization without a second writer for barcode budgets, and confirm exclusive Payment
ownership for both barcode modes, including existing budgets and in-flight events.

Before any activation, configure the same dedicated
`app.bar-code.budget-initialization.wallet-token` secret in both services, generated
from at least 32 random bytes and encoded as unpadded base64url. Keep the endpoint
private to authenticated Wallet traffic over TLS; do not log the token or request body.

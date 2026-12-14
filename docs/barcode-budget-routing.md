# Barcode onboarding budget initialization

Wallet and Payment share the global switch `app.beneficiary-budget.initialization.enabled`,
which defaults to `false`. With the switch off, Wallet still initializes onboarding
counters in Calculator. With the switch on, Payment is the only initializer of the
barcode budget used for both standard and extended barcodes. There is no per-initiative
manifest, policy pin, or Calculator fallback.

When enabled, Wallet posts the original initiative ID, user ID, optional family ID and
initial budget amount in cents (`beneficiaryBudgetCents`, unchanged on the wire) to
`POST /idpay/internal/payment/beneficiary-budgets`. Payment returns `204` for a new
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

The call uses the existing internal VPN/private endpoint convention, with no
per-caller token. Before activation, verify in the target environment that the route
is private, reachability is restricted to intended callers, and Wallet can reach
the endpoint over TLS. Do not log request bodies.

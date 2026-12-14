# Beneficiary budget initialization

Wallet and Payment share the global switch `app.beneficiary-budget.initialization.enabled`,
which defaults to `false`. Each `ONBOARDING_OK` outcome initializes one beneficiary
budget, independently of the user's payment instrument or channel. With the switch
off, Wallet initializes the onboarding counters in Calculator, preserving the existing
behavior. With it on, Wallet initializes the budget in Payment instead. A Payment error
stops onboarding; Wallet does not fall back to Calculator. There is no per-initiative
manifest or policy pin.

When enabled, Wallet posts the original initiative ID, user ID, optional family ID and
initial budget amount in cents (`beneficiaryBudgetCents`, unchanged on the wire) to
`POST /idpay/internal/payment/beneficiary-budgets`. Payment returns `204` for a new
initialization or an identical replay. An error stops onboarding before issuance or
persistence. Successful initialization in either service is followed by the existing
automatic extended barcode issuance, Wallet persistence, Timeline and audit.
`JOINED` does not initialize a budget or issue a barcode. Extended barcode issuance is
unchanged and is separate from the initial budget owner selection.

**Keep the switch off until cutover gates are met.** Coordinate compatible Payment and
Wallet releases so both services support the same endpoint, setting, and request
contract before enabling it. Reconcile existing beneficiary balances and pending or
in-flight operations, and verify that no other active writer initializes or changes the
same budget. Confirm Payment is the exclusive owner for the budgets being migrated.
Wallet does not classify payment instruments or channels to route onboarding.

The endpoint is a private in-cluster route accessible only via VPN. Wallet sends no
per-caller token. Confirm the target deployment's Wallet-to-Payment routing and access
restrictions before enabling the switch. Do not log request bodies.

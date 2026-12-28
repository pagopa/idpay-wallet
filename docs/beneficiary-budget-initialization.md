# Beneficiary budget initialization

Each `ONBOARDING_OK` outcome initializes one beneficiary budget in Payment,
independently of the user's payment instrument or channel. Wallet has no runtime owner
switch or Calculator fallback. A Payment error stops onboarding before issuance or
persistence.

Wallet posts the original initiative ID, user ID, optional family ID and initial budget
amount in cents (`beneficiaryBudgetCents`) to
`POST /idpay/internal/payment/beneficiary-budgets`. Payment returns `204` for a new
initialization or an identical replay. Successful initialization is followed by the
existing automatic extended barcode issuance, Wallet persistence, Timeline and audit.
`JOINED` does not initialize a budget or issue a barcode. Extended barcode issuance is
unchanged and remains independent of payment instrument/channel routing.

Coordinate compatible Payment and Wallet releases so both services support the same
endpoint and request contract. No existing beneficiary-budget state needs to be carried
over, and a downtime cutover is acceptable. Confirm Payment is the sole writer for the
new beneficiary budgets and that no other active writer initializes or changes them.

The endpoint is a private in-cluster route accessible only via VPN. Wallet sends no
per-caller token. Confirm the target deployment's Wallet-to-Payment routing and access
restrictions before rollout. Do not log request bodies.

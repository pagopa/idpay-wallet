# Barcode onboarding grants

Wallet and Payment use the same release manifest under `app.bar-code.budget-ownership`.
The default is disabled with an empty manifest: Wallet keeps initializing grants in Calculator.
Once enabled, every `ONBOARDING_OK` initiative needs an exact, case-sensitive ID entry in
`initiatives`. Use bracketed map keys to preserve IDs containing special characters. Each entry
specifies `owner: CALCULATOR` with no policy settings, or `owner: PAYMENT` with the published
`policy-update-date` (UTC ISO-8601) and `voucher-mode: LEGACY` or `PER_BARCODE`.
Invalid configuration fails binding; an unclassified initiative fails onboarding.

For `PAYMENT`, Wallet posts the original initiative ID, user ID, optional family ID and
beneficiary grant in cents to `/idpay/internal/payment/bar-code/budgets/initialize`. Payment
returns `204` for a new grant or an identical replay. A failed grant stops onboarding without
fallback or subsequent side effects. A successful grant for either owner is followed by existing
extended barcode issuance, Wallet persistence, Timeline and audit. `JOINED` does not initialize
a grant or issue a barcode.

Before enabling, configure the same dedicated `app.bar-code.budget-initialization.wallet-token`
secret in both services, generated from at least 32 random bytes and encoded as unpadded base64url.
Keep the endpoint private to authenticated Wallet traffic over TLS. Do not log the credential or
request body in HTTP client logs, tracing or ingress. Verify manifest completeness, published
snapshots and exclusive budget writers, including reachable extended issuance and events already
in flight. This change does not isolate extended barcode or other spend paths and does not activate
the cutover.

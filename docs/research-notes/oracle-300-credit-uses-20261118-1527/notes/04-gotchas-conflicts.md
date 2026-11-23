# Note 4 — Trial-end traps, gotchas, secondary-source conflicts

Read 2026-11-18.

## Object Storage >20 GB deletion (secondary sources agree; attributed to Oracle Always Free docs)
- If Object Storage holds more than 20 GB across all tiers when the trial ends without upgrade, ALL objects are deleted — not just the excess. Sources: rythium.com/oracle-cloud-free-tier/ (checked 1 Nov 2026); klymentiev.com/blog/oracle-cloud-free-tier; reconscribe.com/free-credits/cloud/ (checked 20 Oct 2026); redtechexperts.com (quotes Oracle Always Free docs: "all of your objects will be deleted"); free-tier.eplus.dev. I could not load the Object Storage section of Oracle's Always Free Resources doc directly (the fetched page rendered only the Compute section), so this is secondary-sourced but multiply corroborated and consistent with Oracle's A1 rule.
- During trial/paid: Always Free object allowance is 10 GB per tier (Standard + IA + Archive); Always Free-only accounts: 20 GB combined. 50,000 requests/mo.

## Data retrieval window
- Oracle Cloud Hosting and Delivery Policies v3.13 (Sept 2026) §6.1: content available for retrieval 30 days for free trials/pilots after Services Period ends, then deleted. (redtechexperts.com summary, 17 Oct 2026.)

## Always Free A1 halving (June 2026) — doc conflicts
- Oracle Always Free Resources doc now: 1,500 OCPU-hrs + 9,000 GB-hrs/mo = 2 OCPUs/12 GB. Was 3,000/18,000 = 4/24. Change appeared in docs ~12–15 June 2026, announced 21 July 2026 (agentdeals.dev; InfoQ via datastorage.com).
- Still-wrong sources: aicreditshub.com (4 OCPU/24 GB), github tomz/agent-skills oci-costs (4/24), learn-skills.dev compute-management (4/24), open-exam-prep.com (4/24), movetocloud.io (4/24). Oracle's own Arm pricing page reportedly still says paid tenancies get 3,000/18,000 free (space-node.net, 31 Oct 2026) — console is the authority; paid-tenancy treatment unconfirmed by Oracle.
- Oracle's cost estimator price feed still showed the old 3,000 OCPU-hour band in Oct 2026 (theproofdesk.com).

## Budgets / no hard cap
- OCI Budgets are alert-only; there is no hard spending cap that auto-stops charges (kevinmcmahon/dotfiles guide; consistent with Oracle docs). Set a $1–$10 budget with alerts at signup. Cost Analysis data lags 24–48h (tomz/agent-skills).
- Trial accounts cannot be charged at all (Oracle docs/FAQ), so the cap issue only matters if he upgrades.

## Upgrade hold
- theproofdesk.com: "Oracle places a $100 authorization hold on your card at the moment of upgrade." Secondary only — not verified against Oracle docs in this session. Oracle FAQ confirms only that periodic validity checks cause temporary holds removed in 3–5 days.

## Other gotchas (from Oracle docs/FAQ + corroborated guides)
- Stopped standard VMs: compute billing pauses, but boot/block volumes keep billing; unattached volumes keep billing; stopped ADB storage keeps billing.
- Marketplace/paid OS images (e.g., Windows Server) add per-OCPU-hour license fees on top of compute.
- Extra load balancers, NAT gateway (hourly), reserved IPs beyond free allotment, block storage beyond 200 GB all bill against credits (techcommune.org; theproofdesk).
- Archive 90-day / IA 31-day minimum retention with early-deletion penalties.
- Dedicated Exadata infra: 48-hour minimum term (Oracle price list / Lakehouse pricing page).
- "Out of host capacity" errors for Always Free shapes are common in popular regions (us-ashburn-1 etc.); home region cannot be changed.
- One free account per person; multi-account creation prohibited; idle 30+ days → abandonment suspension.
- No SLA and no Oracle Support for Always Free-only accounts.

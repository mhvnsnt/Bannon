# Note 2 — OCI pricing (Oracle price list, Sept 23 / Sept 1 / July 1 2026 editions)

Read 2026-11-18 via index search snippets of Oracle's PaaS and IaaS Global Price List PDF
(https://www.oracle.com/a/ocom/docs/corporate/pricing/oracle-paas-and-iaas-global-price-list.pdf)
and Oracle's Cloud Price List pages. All USD list prices, same in all commercial regions.

## Compute (per hour)
- E5 Flex: OCPU $0.0300/hr, memory $0.0020/GB/hr
- E4 Flex: OCPU $0.0250/hr, memory $0.0015/GB/hr
- E6 Flex: OCPU $0.0300/hr; E6 Ax: $0.0138/OCPU/hr
- Ampere A1 Flex: $0.01/OCPU/hr, $0.0015/GB/hr (secondary sources agree; UK price list £0.007987)
- 1 x86 OCPU = 2 vCPUs; 1 A1 OCPU = 1 vCPU/core.
- Billing: per second with 1-minute minimum (price list notes for ADB ECPU; ocispecialists + Oracle Compute FAQ corroborate per-second/1-min for compute; bare metal 1-hour minimum).
- Stopped instances: standard shapes — billing pauses on stop; Dense I/O, GPU, HPC — billing continues when stopped (must terminate), EXCEPT VM.GPU.A10 series where billing pauses on stop. Source: Oracle Compute FAQ, https://www.oracle.com/europe/cloud/compute/faq/ (index, crawled 1 day ago). Boot/block volumes keep billing while stopped ($0.0255/GB-mo).

## 30-day (720 hr) cost math at list
- E5 Flex 2 OCPU/16 GB: $0.092/hr → $66.24/mo
- E5 Flex 4 OCPU/32 GB: $0.184/hr → $132.48/mo
- E5 Flex 8 OCPU/64 GB: $0.368/hr → $264.96/mo
- E4 Flex 2 OCPU/16 GB: $0.074/hr → $53.28/mo
- A1 Flex paid 4 OCPU/24 GB: $0.076/hr → $54.72/mo (but A1 over-provision trap at trial end)

## Autonomous Database (serverless, ECPU meter)
- ADB Serverless ECPU (Lakehouse + Transaction Processing): $0.3360/ECPU/hr; BYOL $0.0807. Storage $0.0299/GB/mo; backup storage $0.0299/GB/mo. Developer instance $0.0391/instance/hr (up to 4 ECPUs, 20 GB per DB).
- 1 ECPU 24/7 for 30 days = $241.92 + storage. Developer instance 24/7 = $28.15/mo.
- Always Free ADB: 2 DBs, 1 OCPU + 20 GB each.
- Partial ECPU hours billed per second, 1-minute minimum. Stopping an ADB stops ECPU billing (storage continues).
- Note: older sources quote $4.0288/OCPU/hr (old OCPU meter). Current serverless pricing is ECPU-based. Do not mix meters.
- Trial discount: FAQ says PaaS billed at IaaS rates during trial; Oracle's own trial capacity estimate (3,338 ADB hours for $300) implies an effective trial rate near $0.09/hr vs $0.336 list. Inference only — Oracle publishes no trial rate card. Budget at list.

## MySQL HeatWave
- MySQL Database ECPU $0.0366/hr; storage $0.04/GB/mo; backup $0.04/GB/mo. HeatWave Standard node $0.3536/node/hr; HeatWave capacity $0.011/hr; HeatWave storage $0.02/GB/mo.
- Always Free: 1 MySQL HeatWave instance with 1 ECPU, up to 50 GB storage, up to 16 GB HeatWave memory.
- 2-ECPU MySQL 24/7 for 30 days ≈ $52.70 + storage.

## Object / block storage, network
- Object Storage Standard $0.0255/GB/mo; Infrequent Access $0.01/GB/mo (+$0.01/GB retrieval, 31-day min retention); Archive $0.0026/GB/mo (90-day min retention, early-deletion penalty = prorated 90 days); requests $0.0034/10,000. Source: Oracle Archive Storage FAQ https://www.oracle.com/middleeast/cloud/storage/archive-storage/faq/ (crawled 6 hrs ago) + theproofdesk/obsideo.
- Block Volume $0.0255/GB/mo + performance units extra (balanced uses 10 VPUs).
- Outbound data: first 10 TB/mo free, then $0.0085/GB (NA/EU/UK), $0.025 (APAC/JP/SA), $0.05 (MEA). Inbound free. (Oracle pricing page + Archive FAQ; live free-tier page confirms 10 TB Always Free.)
- CONFLICT: revealcompliance.com (June 2026) claims Oracle eliminated all egress charges in Feb 2026. Oracle's own pages as of Nov 2026 still show 10 TB free then $0.0085/GB. Trust Oracle; treat revealcompliance as wrong.
- Load Balancer: $0.0113/hr base + $0.0001/Mbps/hr after free amounts (theproofdesk/cloudzero).
- No OCI CDN found: no CDN product in Oracle's trial/Always Free lists or price-list search; only a partner "Global CDN Connect" program. Game assets: serve from Object Storage + 10 TB free egress, or use a third-party CDN.

## Trial capacity estimates (Oracle free-tier page, live)
- Compute 4,500 hrs; ADB 3,338 hrs + 2 TB; HeatWave 5,000 hrs + 550 GB; Storage 7 TB block + 11 TB object; Functions 112M invocations; Data Science 4,700 hrs.

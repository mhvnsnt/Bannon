# Note 1 — Oracle Free Tier: docs, FAQ, free-tier page

Read 2026-11-18. Sources: Oracle docs (index fetch, crawled <1 min before read) + oracle.com/cloud/free (verified live in research browser, 2026-11-18).

## Oracle docs — "Oracle Cloud Infrastructure Free Tier"
URL: https://docs.oracle.com/en-us/iaas/Content/FreeTier/freetier.htm
- "$300 of cloud credits that are valid for up to 30 days. You can spend these credits on any eligible Oracle Cloud Infrastructure service."
- "Your credit card will not be charged unless you upgrade your account."
- Trial end: "After your trial ends, your account remains active. There is no interruption to the availability of the Always Free Resources you have provisioned."
- A1 trap: "If you have more OCI Ampere A1 Compute instances provisioned than are available for an Always Free tenancy, all existing OCI Ampere A1 Compute instances are disabled and then deleted after 30 days, unless you upgrade to a paid account. To continue using your existing Arm-based instances as an Always Free user, before your trial ends, ensure that you have no more than 2 OCPUs and 12 GB of memory in total across all the OCI Ampere A1 Compute instances in your tenancy."
- "Paid resources that were provisioned with your credits during your free trial are reclaimed by Oracle unless you upgrade your account."
- Always Free compute/ADB only in home region; home region chosen at signup.

## Oracle docs — "Always Free Resources"
URL: https://docs.oracle.com/iaas/Content/FreeTier/resourceref.htm (also freetier_topic-Always_Free_Resources.htm — same content)
- AMD micro: up to 2× VM.Standard.E2.1.Micro.
- Ampere A1: "first 1,500 OCPU hours and 9,000 GB hours per month for free... For Always Free tenancies, this is equivalent to 2 OCPUs and 12 GB of memory." (Halved from 4/24 in June 2026.)
- 200 GB Always Free block volume storage total; min boot volume 47 GB.
- Idle reclamation: Always Free compute may be reclaimed if over a 7-day period CPU p95 <20% AND network <20% AND memory <20% (A1 only).
- "Out of host capacity" = temporary lack of Always Free shapes in home region; try another AD or wait.

## Oracle FAQ — "FAQ on Oracle's Cloud Free Tier"
URL: https://www.oracle.com/cloud/free/faq.html (index fetch; page crawled 2026-08-03; startupperks re-verified key lines 2026-11-17)
- Trial ends at whichever comes first: credits consumed or 30 days.
- "Any credits that are unused at the end of the 30-day period will automatically expire."
- Trial end: "you'll be notified and have a grace period of 30 days, starting from the expiration date, to upgrade to a paid account. You'll no longer be able to create new paid resources, but your account will remain active. Your resources will continue to exist for a few days, allowing you to upgrade your account and keep your resources before they're reclaimed by Oracle. If you don't upgrade to a paid account by the end of the grace period, your Free Trial service instances and data will be deleted. (Note that reclaimed resources can't be recovered—they are permanently deleted.)"
- "Resources identified as Always Free will not be reclaimed."
- Special trial offers variant: account suspended immediately at expiry, 30 days to retrieve data/upgrade, then fully deleted.
- "Is my credit usage rate discounted during Free Trial? Yes, during the Free Trial period of 30 days, your usage rates are discounted... you will just pay the Oracle IaaS rates for all platform services including Oracle Database Cloud, Java Cloud Service (WebLogic), and other services which are normally billed at higher rates."
- Upgrade during trial: not billed until end of 30 days or credits used up. "There is no option to downgrade your account."
- "You are responsible for exporting and importing all of your data manually or using tools supported by the object storage."
- One account per person; accounts idle 30+ days may be deemed abandoned → suspension/termination.
- Card: temp authorization holds, removed by bank typically in 3–5 days, "do not result in actual charges". No PIN debit, virtual, single-use, or prepaid cards.
- No SLAs; Always Free-only customers not eligible for Oracle Support; limited support while trial credits remain.
- Always Free resource status not transferable; must delete + recreate.
- PAYG advantage answer: "You will have access to the latest portfolio of OCI services, such as artificial intelligence" (implies some AI services are effectively paywalled on trial — see Note 3).

## Oracle free-tier page — live read 2026-11-18
URL: https://www.oracle.com/cloud/free/ (verified live)
- "Start with a US$300 cloud credit. You'll have 30 days to use it to test your applications on all OCI services, in addition to Always Free Services."
- Trial services listed (capacity = max if entire $300 spent on that one service): Data Science up to 4,700 hrs; Digital Assistant up to 51 hrs; Language/Speech/Vision/Document Understanding (tiered pricing); Analytics Cloud up to 4,700 hrs; Compute up to 4,500 hrs, 500 GB storage; Secure Desktops; Functions up to 112M invocations + 20M GB-seconds; Kubernetes up to 4,500 hrs; Java up to 1,700 hrs; Visual Builder 4,700 hrs; WebLogic 1,000 hrs; Visual Builder Studio 4,700 hrs; Blockchain 1,400 OCPU hrs; Integration 465 hrs; SOA 1,700 hrs; Load Balancer up to 30 days of 4 Gbps; FastConnect up to 1,400 hrs; APM, Logging (6 TB), Logging Analytics 600 hrs; Database with PostgreSQL (tiered); Search with OpenSearch (tiered); Cache with Redis (tiered); Autonomous TP up to 3,338 hrs + 2 TB Exadata storage; NoSQL up to 5.3B reads/writes; Database Backup up to 5 TB; Autonomous JSON DB; HeatWave up to 5,000 hrs + 550 GB; Data Safe; Autonomous Data Warehouse up to 3,338 hrs; Base Database up to 1,372 OCPU hrs; Identity up to 18,750 consumer users; Certificates; Storage up to 7 TB block + 11 TB object.
- NOT seen in the trial list: OCI Generative AI, GPU shapes (Compute card says only "High-performance VMs and bare metal servers"), OCI CDN.
- Always Free list confirmed live: AMD 2 micro VMs; Arm 1,500 OCPU hrs + 9,000 GB hrs/mo; Block 200 GB + 5 backups; Object 20 GB total across tiers + 50,000 requests/mo; Outbound 10 TB/mo; Flexible LB 1 instance 10 Mbps; Network LB 1 instance; 2 VCNs; VPN 50 connections; Autonomous DB up to 2 total; NoSQL (133M reads/writes/mo, 25 GB/table, 3 tables); HeatWave one standalone instance + 50 GB storage; APEX 744 hrs/instance; Monitoring; Logging 10 GB/mo; Notifications; Email Delivery 100/day; Bastions 5; Vault; Certificates; Service Connector Hub 2; APM 1,000 tracing events + 10 synthetic runs/hr.

## Oracle docs — "Monitor the Credit Balance for Your Free Oracle Cloud Promotion"
URL: https://docs.oracle.com/en-us/iaas/Content/GSG/Tasks/signingup_topic-Monitor_Credit_Balance.htm (index, crawled 3 days ago)
- "You can monitor billing and usage and check your balance directly in the Cost analysis widget on the Console home page."
- Also Billing & Cost Management pages. "Oracle sends you a notice when you get close to your credit limit."

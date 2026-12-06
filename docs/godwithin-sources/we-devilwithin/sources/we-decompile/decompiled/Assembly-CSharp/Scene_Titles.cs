using UnityEngine;

public class Scene_Titles : MonoBehaviour
{
	public GameObject gLicense;

	public GameObject gMDickie;

	private void Start()
	{
		LIPNHOMGGHF.NMGIGLPKPCM(1);
		LIPNHOMGGHF.MOKABGFFGLC();
		LIPNHOMGGHF.LODNAHGPBED();
		if (NAEEIFNFBBO.KOJHOLFFKFG <= 0 && NAEEIFNFBBO.EIFNPFNJOON > 0 && NAEEIFNFBBO.ONJGKKGIFDK == 0)
		{
			HKJOAJOKOIJ.PGMGEJDBDMM();
		}
		LIPNHOMGGHF.ICGNAJFLAHL();
		if ((LIPNHOMGGHF.ONPMBOMLHJM == 11 || LIPNHOMGGHF.ONPMBOMLHJM == 15) && LIPNHOMGGHF.BCKLOCJPIMD != 3)
		{
			LIPNHOMGGHF.NNMDEFLLNBF = 2;
		}
		if (LIPNHOMGGHF.ONPMBOMLHJM == 2)
		{
			LIPNHOMGGHF.NNMDEFLLNBF = 3;
		}
		if (LIPNHOMGGHF.ONPMBOMLHJM == 6 && LIPNHOMGGHF.HOAOLPGEBKJ >= 4)
		{
			LIPNHOMGGHF.NNMDEFLLNBF = 4;
		}
		if (LIPNHOMGGHF.ONPMBOMLHJM == 7 && LIPNHOMGGHF.HOAOLPGEBKJ >= 5)
		{
			LIPNHOMGGHF.NNMDEFLLNBF = 5;
		}
		gMDickie.SetActive(false);
		if (NAEEIFNFBBO.KOJHOLFFKFG > 0)
		{
			NAEEIFNFBBO.GGKDOJFJLDA = 1;
		}
		else
		{
			NAEEIFNFBBO.GGKDOJFJLDA = 0;
		}
		HKJOAJOKOIJ.LKOMBCDKEHF();
	}

	private void Update()
	{
		//IL_021e: Unknown result type (might be due to invalid IL or missing references)
		//IL_024b: Unknown result type (might be due to invalid IL or missing references)
		//IL_07d8: Unknown result type (might be due to invalid IL or missing references)
		//IL_0804: Unknown result type (might be due to invalid IL or missing references)
		BJMGCKGNCHO bJMGCKGNCHO = HKJOAJOKOIJ.NAADDLFFIHG[HKJOAJOKOIJ.EMLDNFEIKCK];
		HKJOAJOKOIJ.NCOEPCFFBJA();
		LIPNHOMGGHF.PIELJFKJFKF();
		int num = 0;
		for (num = 1; num <= LIPNHOMGGHF.HOAOLPGEBKJ; num++)
		{
			if (LIPNHOMGGHF.ODOAPLMOJPD == 0 && num == 2)
			{
				if (NAEEIFNFBBO.KOJHOLFFKFG <= 0 && NAEEIFNFBBO.GNPGIBKGJOP <= 0 && NAEEIFNFBBO.EKFJCKLKELN != 1)
				{
					LIPNHOMGGHF.FKANHDIMMBJ[num].AHBNKMMMGFI = 0;
				}
				else
				{
					LIPNHOMGGHF.FKANHDIMMBJ[num].AHBNKMMMGFI = 1;
				}
				if (NAEEIFNFBBO.KOJHOLFFKFG > 0)
				{
					LIPNHOMGGHF.FKANHDIMMBJ[num].NKEDCLBOOMJ = "Editor";
				}
			}
			if (LIPNHOMGGHF.ODOAPLMOJPD == 1 && num == 4)
			{
				if (NAEEIFNFBBO.KOJHOLFFKFG <= 0 && NAEEIFNFBBO.EKFJCKLKELN != 1)
				{
					LIPNHOMGGHF.FKANHDIMMBJ[num].AHBNKMMMGFI = 0;
				}
				else
				{
					LIPNHOMGGHF.FKANHDIMMBJ[num].AHBNKMMMGFI = 1;
				}
			}
			if (LIPNHOMGGHF.FKANHDIMMBJ[num].CLMDCNDEBGD != 0f && LIPNHOMGGHF.PIEMLEPEDFN == 0 && LIPNHOMGGHF.CMOMBJMMOBK > 10f && HKJOAJOKOIJ.LMADDGDMBGB == 0f && LIPNHOMGGHF.FKANHDIMMBJ[num].LJJINGNDEJN() == 0)
			{
				CHLPMKEGJBJ.DNNPEAOCDOG(CHLPMKEGJBJ.PAJJMPLBDPL);
				LIPNHOMGGHF.PIEMLEPEDFN = 1;
			}
		}
		LIPNHOMGGHF.BBICLKGGIGB();
		gLicense.SetActive(false);
		if (NAEEIFNFBBO.GAABAPFHBPM >= 2 && NAEEIFNFBBO.GAABAPFHBPM <= 3)
		{
			if (NAEEIFNFBBO.KOJHOLFFKFG > 0)
			{
				gLicense.SetActive(true);
				MCDCDEBALPI.BBLJCJMDDLO(gLicense, 1f, 1f, 1f);
				MCDCDEBALPI.MJIGCIEMLHK(gLicense, 1f);
			}
			if (NAEEIFNFBBO.KOJHOLFFKFG < 0)
			{
				gLicense.SetActive(true);
				MCDCDEBALPI.BBLJCJMDDLO(gLicense, 0.6f, 0.2f, 0.2f);
				MCDCDEBALPI.MJIGCIEMLHK(gLicense, 0.5f);
			}
			MCDCDEBALPI.DLIDABDNHDN(gLicense, 0.65f, 0.65f, 0.25f, 0.01f);
			if (gLicense.activeSelf && NAEEIFNFBBO.GNPGIBKGJOP > 0 && HKJOAJOKOIJ.EOOBMIDCKIF == 1f && LIPNHOMGGHF.PIEMLEPEDFN == 0 && Mathf.Abs(HKJOAJOKOIJ.GMCCPOAIBHC - gLicense.transform.position.x) < 100f * NAEEIFNFBBO.IADPBBEPJKF && Mathf.Abs(HKJOAJOKOIJ.MINFPCEENFN - gLicense.transform.position.y) < 100f * NAEEIFNFBBO.PNHIGOBEEBB)
			{
				CHLPMKEGJBJ.DNNPEAOCDOG(CHLPMKEGJBJ.PAJJMPLBDPL);
				LIPNHOMGGHF.PIEMLEPEDFN = 1;
				LIPNHOMGGHF.NNMDEFLLNBF = -1;
				MCDCDEBALPI.DLIDABDNHDN(gLicense, 0.6f, 0.6f, 1f, 1f);
			}
			if (LIPNHOMGGHF.PIEMLEPEDFN >= 5 && LIPNHOMGGHF.NNMDEFLLNBF == -1)
			{
				LIPNHOMGGHF.PMIIOCMHEAE(5);
			}
		}
		if (LIPNHOMGGHF.PIEMLEPEDFN >= 5 && LIPNHOMGGHF.ODOAPLMOJPD == 1 && NAEEIFNFBBO.EKFJCKLKELN == 1)
		{
			if (LIPNHOMGGHF.NNMDEFLLNBF == 1)
			{
				NAEEIFNFBBO.CBMHGKFFHJE = 0;
				LIPNHOMGGHF.PMIIOCMHEAE(12);
				FFCEGMEAIBP.CPAEBBDOGNN = 2;
			}
			if (LIPNHOMGGHF.NNMDEFLLNBF == 2 || LIPNHOMGGHF.NNMDEFLLNBF == 3)
			{
				NAEEIFNFBBO.CBMHGKFFHJE = 0;
				do
				{
					Characters.foc = NAEEIFNFBBO.PMEEFNOLAGF(1, Characters.no_chars);
				}
				while (Progress.charUnlock[Characters.foc] == 0);
				Characters.fed = Characters.c[Characters.foc].fed;
				World.NIKGKKEJCFL(Characters.fed, 0);
				World.crowdSize = Random.Range(0.25f, 1f);
				if (LIPNHOMGGHF.NNMDEFLLNBF == 3)
				{
					FFCEGMEAIBP.JELMGJMKKEK(14);
				}
				else
				{
					FFCEGMEAIBP.JELMGJMKKEK(2);
				}
				FFCEGMEAIBP.NLPNEAAANMO(0);
				FFCEGMEAIBP.JHADAFNNIPC(Characters.foc);
				LIPNHOMGGHF.PMIIOCMHEAE(14);
			}
		}
		if (LIPNHOMGGHF.PIEMLEPEDFN >= 5 && LIPNHOMGGHF.ODOAPLMOJPD == 1 && NAEEIFNFBBO.EKFJCKLKELN != 1)
		{
			if (LIPNHOMGGHF.NNMDEFLLNBF == 1)
			{
				NAEEIFNFBBO.CBMHGKFFHJE = 1;
				if (Characters.wrestler == 0 || bJMGCKGNCHO.FHBEOIPFFDA + bJMGCKGNCHO.OHEIJEDGKLJ >= 2)
				{
					Characters.fed = Characters.school;
					Characters.foc = Characters.fedData[Characters.fed].LNODBEMGJCD();
					LIPNHOMGGHF.BCKLOCJPIMD = 3;
					LIPNHOMGGHF.PMIIOCMHEAE(11);
				}
				else
				{
					if (GLPGLJAJJOP.APPDIBENDAH != null && GLPGLJAJJOP.CCCPBPCNCDE != NAEEIFNFBBO.CBMHGKFFHJE)
					{
						GLPGLJAJJOP.APPDIBENDAH.PEDMCEBEOCE(NAEEIFNFBBO.CBMHGKFFHJE);
					}
					Characters.star = Characters.wrestler;
					if (Characters.c[Characters.star].fed == 0)
					{
						Characters.c[Characters.star].HOIEFGAPONH(Characters.school);
					}
					LIPNHOMGGHF.PMIIOCMHEAE(20);
				}
				GLPGLJAJJOP.CCCPBPCNCDE = NAEEIFNFBBO.CBMHGKFFHJE;
			}
			if (LIPNHOMGGHF.NNMDEFLLNBF == 2)
			{
				NAEEIFNFBBO.CBMHGKFFHJE = 2;
				if (Characters.booker == 0 || bJMGCKGNCHO.FHBEOIPFFDA + bJMGCKGNCHO.OHEIJEDGKLJ >= 2)
				{
					Characters.fed = 1;
					Characters.foc = Characters.fedData[Characters.fed].LNODBEMGJCD();
					LIPNHOMGGHF.BCKLOCJPIMD = 3;
					LIPNHOMGGHF.PMIIOCMHEAE(11);
				}
				else
				{
					if (GLPGLJAJJOP.APPDIBENDAH != null && GLPGLJAJJOP.CCCPBPCNCDE != NAEEIFNFBBO.CBMHGKFFHJE)
					{
						GLPGLJAJJOP.APPDIBENDAH.PEDMCEBEOCE(NAEEIFNFBBO.CBMHGKFFHJE);
					}
					Characters.star = Characters.booker;
					if (Characters.c[Characters.star].fed == 0 || Characters.c[Characters.star].fed >= Characters.school)
					{
						Characters.c[Characters.star].HOIEFGAPONH(1);
					}
					Progress.fed = Characters.c[Characters.star].fed;
					if (Characters.fedData[Progress.fed].booker != Characters.booker)
					{
						Characters.fedData[Progress.fed].EGIGCIPNDCJ(0, Characters.booker);
					}
					if (Characters.fedData[Progress.fed].owner == Characters.booker)
					{
						Characters.fedData[Progress.fed].owner = Characters.fedData[10].booker;
					}
					LIPNHOMGGHF.PMIIOCMHEAE(20);
				}
				GLPGLJAJJOP.CCCPBPCNCDE = NAEEIFNFBBO.CBMHGKFFHJE;
			}
			if (LIPNHOMGGHF.NNMDEFLLNBF == 3)
			{
				NAEEIFNFBBO.CBMHGKFFHJE = 0;
				LIPNHOMGGHF.PMIIOCMHEAE(12);
				FFCEGMEAIBP.CPAEBBDOGNN = 2;
			}
			if (LIPNHOMGGHF.NNMDEFLLNBF == 4)
			{
				NAEEIFNFBBO.CBMHGKFFHJE = 0;
				LIPNHOMGGHF.PMIIOCMHEAE(14);
			}
		}
		if (LIPNHOMGGHF.PIEMLEPEDFN >= 5 && LIPNHOMGGHF.ODOAPLMOJPD == 0)
		{
			if (LIPNHOMGGHF.NNMDEFLLNBF == 1)
			{
				LIPNHOMGGHF.ODOAPLMOJPD = 1;
				LIPNHOMGGHF.ICGNAJFLAHL();
			}
			if (LIPNHOMGGHF.NNMDEFLLNBF == 2)
			{
				if (NAEEIFNFBBO.KOJHOLFFKFG > 0)
				{
					Characters.fed = Characters.c[Characters.foc].fed;
					NAEEIFNFBBO.CBMHGKFFHJE = 0;
					LIPNHOMGGHF.BCKLOCJPIMD = 1;
					if (Progress.FEEFCAJHAII() > 0)
					{
						LIPNHOMGGHF.PMIIOCMHEAE(15);
					}
					else
					{
						LIPNHOMGGHF.PMIIOCMHEAE(11);
					}
				}
				else
				{
					if (HKJOAJOKOIJ.LMADDGDMBGB == 0f)
					{
						if (NAEEIFNFBBO.GAABAPFHBPM <= 1 || NAEEIFNFBBO.GAABAPFHBPM == 10)
						{
							NAEEIFNFBBO.OBMFJNJHMJA();
						}
						else
						{
							LIPNHOMGGHF.PMIIOCMHEAE(5);
						}
						HKJOAJOKOIJ.LMADDGDMBGB = 10f;
					}
					LIPNHOMGGHF.PIEMLEPEDFN = 0;
				}
			}
			if (LIPNHOMGGHF.NNMDEFLLNBF == 3)
			{
				NAEEIFNFBBO.CBMHGKFFHJE = 0;
				LIPNHOMGGHF.PMIIOCMHEAE(2);
			}
			if (LIPNHOMGGHF.NNMDEFLLNBF == 4)
			{
				NAEEIFNFBBO.CBMHGKFFHJE = 0;
				LIPNHOMGGHF.PMIIOCMHEAE(6);
			}
		}
		if (NAEEIFNFBBO.GAABAPFHBPM == 0)
		{
			if (Input.GetKeyDown((KeyCode)102))
			{
				CHLPMKEGJBJ.DNNPEAOCDOG(CHLPMKEGJBJ.PAJJMPLBDPL);
				LIPNHOMGGHF.PMIIOCMHEAE(-1);
			}
			if (Input.GetKeyDown((KeyCode)103))
			{
				CHLPMKEGJBJ.DNNPEAOCDOG(CHLPMKEGJBJ.PAJJMPLBDPL);
				LIPNHOMGGHF.PMIIOCMHEAE(-2);
			}
		}
		if (NAEEIFNFBBO.GAABAPFHBPM <= 1 && Input.GetKeyDown((KeyCode)99))
		{
			CHLPMKEGJBJ.DNNPEAOCDOG(CHLPMKEGJBJ.PAJJMPLBDPL);
			LIPNHOMGGHF.PMIIOCMHEAE(7);
		}
		if (LIPNHOMGGHF.ODOAPLMOJPD > 0 || NAEEIFNFBBO.GAABAPFHBPM == 1 || NAEEIFNFBBO.GAABAPFHBPM == 2)
		{
			LIPNHOMGGHF.GIBJMFJBELJ.SetActive(true);
		}
		else
		{
			LIPNHOMGGHF.GIBJMFJBELJ.SetActive(false);
		}
		if (LIPNHOMGGHF.CMOMBJMMOBK > 10f && LIPNHOMGGHF.PIEMLEPEDFN == 0)
		{
			if ((LIPNHOMGGHF.GIBJMFJBELJ.activeSelf && bJMGCKGNCHO.PBCGIACDENG() != 0) || Input.GetKeyDown((KeyCode)27))
			{
				CHLPMKEGJBJ.DNNPEAOCDOG(CHLPMKEGJBJ.AKLKPBJBEBK);
				LIPNHOMGGHF.PIEMLEPEDFN = -1;
			}
			if (LIPNHOMGGHF.GIBJMFJBELJ.activeSelf && HKJOAJOKOIJ.EOOBMIDCKIF == 1f && Mathf.Abs(HKJOAJOKOIJ.MINFPCEENFN - LIPNHOMGGHF.GIBJMFJBELJ.transform.position.y) < 35f * NAEEIFNFBBO.PNHIGOBEEBB && Mathf.Abs(HKJOAJOKOIJ.GMCCPOAIBHC - LIPNHOMGGHF.GIBJMFJBELJ.transform.position.x) < 70f * NAEEIFNFBBO.IADPBBEPJKF)
			{
				CHLPMKEGJBJ.DNNPEAOCDOG(CHLPMKEGJBJ.AKLKPBJBEBK);
				LIPNHOMGGHF.PIEMLEPEDFN = -1;
			}
		}
		if (LIPNHOMGGHF.GIBJMFJBELJ.activeSelf)
		{
			if (LIPNHOMGGHF.PIEMLEPEDFN < 0)
			{
				MCDCDEBALPI.MJIGCIEMLHK(LIPNHOMGGHF.GIBJMFJBELJ, 1f);
			}
			else
			{
				MCDCDEBALPI.MJIGCIEMLHK(LIPNHOMGGHF.GIBJMFJBELJ, 0.5f);
			}
		}
		if (LIPNHOMGGHF.PIEMLEPEDFN <= -5)
		{
			if (LIPNHOMGGHF.ODOAPLMOJPD == 0)
			{
				LIPNHOMGGHF.EHLDKHKMHNG();
				LIPNHOMGGHF.GIBJMFJBELJ.SetActive(false);
				gMDickie.SetActive(true);
				Application.Quit();
			}
			if (LIPNHOMGGHF.ODOAPLMOJPD == 1)
			{
				LIPNHOMGGHF.ODOAPLMOJPD = 0;
				LIPNHOMGGHF.ICGNAJFLAHL();
			}
		}
	}
}

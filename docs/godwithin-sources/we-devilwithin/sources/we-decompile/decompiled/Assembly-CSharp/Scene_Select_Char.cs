using UnityEngine;
using UnityEngine.UI;

public class Scene_Select_Char : MonoBehaviour
{
	public GameObject gFed;

	public GameObject gFedPrompts;

	public Image gBG;

	public float logoChange;

	private void LateUpdate()
	{
		NJBJIIIACEP.MKFMMIPFKKC();
	}

	private void Update()
	{
		//IL_0253: Unknown result type (might be due to invalid IL or missing references)
		//IL_027b: Unknown result type (might be due to invalid IL or missing references)
		//IL_0280: Unknown result type (might be due to invalid IL or missing references)
		//IL_028a: Unknown result type (might be due to invalid IL or missing references)
		//IL_028f: Unknown result type (might be due to invalid IL or missing references)
		//IL_0296: Unknown result type (might be due to invalid IL or missing references)
		//IL_029b: Unknown result type (might be due to invalid IL or missing references)
		//IL_02a1: Unknown result type (might be due to invalid IL or missing references)
		//IL_02a6: Unknown result type (might be due to invalid IL or missing references)
		//IL_02b3: Unknown result type (might be due to invalid IL or missing references)
		//IL_02ba: Unknown result type (might be due to invalid IL or missing references)
		//IL_02c1: Unknown result type (might be due to invalid IL or missing references)
		//IL_009e: Unknown result type (might be due to invalid IL or missing references)
		//IL_00b5: Unknown result type (might be due to invalid IL or missing references)
		//IL_0321: Unknown result type (might be due to invalid IL or missing references)
		//IL_037e: Unknown result type (might be due to invalid IL or missing references)
		//IL_034d: Unknown result type (might be due to invalid IL or missing references)
		//IL_03a7: Unknown result type (might be due to invalid IL or missing references)
		//IL_03d0: Unknown result type (might be due to invalid IL or missing references)
		//IL_040a: Unknown result type (might be due to invalid IL or missing references)
		//IL_049e: Unknown result type (might be due to invalid IL or missing references)
		//IL_0434: Unknown result type (might be due to invalid IL or missing references)
		//IL_04ca: Unknown result type (might be due to invalid IL or missing references)
		//IL_045e: Unknown result type (might be due to invalid IL or missing references)
		//IL_0d52: Unknown result type (might be due to invalid IL or missing references)
		//IL_0dd7: Unknown result type (might be due to invalid IL or missing references)
		//IL_0e03: Unknown result type (might be due to invalid IL or missing references)
		HKJOAJOKOIJ.NCOEPCFFBJA();
		BJMGCKGNCHO bJMGCKGNCHO = HKJOAJOKOIJ.NAADDLFFIHG[HKJOAJOKOIJ.EMLDNFEIKCK];
		int fed = Characters.fed;
		if (BrowseFeds() > 0 && HKJOAJOKOIJ.LMADDGDMBGB == 0f)
		{
			if (bJMGCKGNCHO.FHBEOIPFFDA != 0)
			{
				Characters.fed--;
				logoChange = -1f;
				HKJOAJOKOIJ.LMADDGDMBGB = 5f;
			}
			if (bJMGCKGNCHO.OHEIJEDGKLJ != 0)
			{
				Characters.fed++;
				logoChange = 1f;
				HKJOAJOKOIJ.LMADDGDMBGB = 5f;
			}
			if (HKJOAJOKOIJ.EOOBMIDCKIF == 1f)
			{
				float x = gFed.transform.position.x;
				float y = gFed.transform.position.y;
				if (Mathf.Abs(HKJOAJOKOIJ.GMCCPOAIBHC - x) < 160f * NAEEIFNFBBO.IADPBBEPJKF && Mathf.Abs(HKJOAJOKOIJ.MINFPCEENFN - y) < 85f * NAEEIFNFBBO.PNHIGOBEEBB)
				{
					if (HKJOAJOKOIJ.GMCCPOAIBHC < x)
					{
						Characters.fed--;
						logoChange = -1f;
					}
					else
					{
						Characters.fed++;
						logoChange = 1f;
					}
					HKJOAJOKOIJ.LMADDGDMBGB = 5f;
				}
			}
		}
		if (Characters.fed < 0)
		{
			Characters.fed = Characters.no_feds;
		}
		if (Characters.fed > Characters.no_feds)
		{
			Characters.fed = 0;
		}
		if (Characters.fed != fed && LIPNHOMGGHF.OMNBAENKANN == 0)
		{
			CHLPMKEGJBJ.DNNPEAOCDOG(CHLPMKEGJBJ.CPJAPKAKGEE[1]);
			gFed.GetComponent<Image>().sprite = MCDCDEBALPI.HJMMBCFGCKA[Characters.fed];
			int nNMDEFLLNBF = LIPNHOMGGHF.NNMDEFLLNBF;
			LIPNHOMGGHF.ICGNAJFLAHL();
			LIPNHOMGGHF.CMOMBJMMOBK = 5f;
			HKJOAJOKOIJ.LMADDGDMBGB = 5f;
			if (LIPNHOMGGHF.HOAOLPGEBKJ > 0)
			{
				if (nNMDEFLLNBF > 0 && nNMDEFLLNBF <= LIPNHOMGGHF.HOAOLPGEBKJ)
				{
					LIPNHOMGGHF.NNMDEFLLNBF = nNMDEFLLNBF;
				}
				else
				{
					LIPNHOMGGHF.NNMDEFLLNBF = 1;
				}
			}
			else
			{
				LIPNHOMGGHF.NNMDEFLLNBF = 0;
			}
			LIPNHOMGGHF.PGKOMOIMNJN = LIPNHOMGGHF.NNMDEFLLNBF;
		}
		logoChange = Mathf.MoveTowards(logoChange, 0f, 0.05f);
		gFed.transform.localScale = new Vector3(1f - Mathf.Abs(logoChange / 10f), 1f - Mathf.Abs(logoChange / 10f), 1f);
		Roster roster = Characters.fedData[Characters.fed];
		Color val = Color.Lerp(new Color(roster.colourR, roster.colourG, roster.colourB), Color.white, 0.75f);
		Color val2 = Color.Lerp(((Graphic)gBG).color, val, 0.05f);
		MCDCDEBALPI.BBLJCJMDDLO(((Component)gBG).gameObject, val2.r, val2.g, val2.b);
		int iOMOGCLAPFD = LIPNHOMGGHF.IOMOGCLAPFD;
		if (LIPNHOMGGHF.OMNBAENKANN == 0)
		{
			if (bJMGCKGNCHO.IOIJFFLMBCH[1] != 0 && HKJOAJOKOIJ.LMADDGDMBGB == 0f)
			{
				LIPNHOMGGHF.IOMOGCLAPFD++;
			}
			if (HKJOAJOKOIJ.EOOBMIDCKIF == 1f)
			{
				int num = 0;
				if (Mathf.Abs(HKJOAJOKOIJ.GMCCPOAIBHC - Characters.gName.transform.position.x) < 75f * NAEEIFNFBBO.IADPBBEPJKF && Mathf.Abs(HKJOAJOKOIJ.MINFPCEENFN - Characters.gName.transform.position.y) <= 25f * NAEEIFNFBBO.PNHIGOBEEBB)
				{
					num = 1;
				}
				if (HKJOAJOKOIJ.GMCCPOAIBHC > Characters.gMeter[0].transform.position.x - 15f * NAEEIFNFBBO.IADPBBEPJKF && HKJOAJOKOIJ.GMCCPOAIBHC < Characters.gMeter[0].transform.position.x + 165f * NAEEIFNFBBO.IADPBBEPJKF && Mathf.Abs(HKJOAJOKOIJ.MINFPCEENFN - Characters.gMeter[0].transform.position.y) <= 12f * NAEEIFNFBBO.PNHIGOBEEBB)
				{
					num = 2;
				}
				for (int i = 1; i <= 6; i++)
				{
					if (HKJOAJOKOIJ.GMCCPOAIBHC > Characters.gMeter[i].transform.position.x - 90f * NAEEIFNFBBO.IADPBBEPJKF && HKJOAJOKOIJ.GMCCPOAIBHC < Characters.gMeter[i].transform.position.x + 200f * NAEEIFNFBBO.IADPBBEPJKF && Mathf.Abs(HKJOAJOKOIJ.MINFPCEENFN - Characters.gMeter[i].transform.position.y) <= 12f * NAEEIFNFBBO.PNHIGOBEEBB)
					{
						num = 2 + i;
					}
				}
				if (Mathf.Abs(HKJOAJOKOIJ.GMCCPOAIBHC - Characters.gContract.transform.position.x) < 55f * NAEEIFNFBBO.IADPBBEPJKF && Mathf.Abs(HKJOAJOKOIJ.MINFPCEENFN - Characters.gContract.transform.position.y) < 75f * NAEEIFNFBBO.PNHIGOBEEBB)
				{
					num = 9;
				}
				if (num > 0)
				{
					if (LIPNHOMGGHF.IOMOGCLAPFD == num)
					{
						LIPNHOMGGHF.IOMOGCLAPFD = 0;
					}
					else
					{
						LIPNHOMGGHF.IOMOGCLAPFD = num;
					}
				}
			}
		}
		if (LIPNHOMGGHF.IOMOGCLAPFD > 9)
		{
			LIPNHOMGGHF.IOMOGCLAPFD = 0;
		}
		if (LIPNHOMGGHF.IOMOGCLAPFD != iOMOGCLAPFD)
		{
			CHLPMKEGJBJ.DNNPEAOCDOG(CHLPMKEGJBJ.CPJAPKAKGEE[1]);
			LIPNHOMGGHF.ICGNAJFLAHL();
			LIPNHOMGGHF.CMOMBJMMOBK = 5f;
			HKJOAJOKOIJ.LMADDGDMBGB = 5f;
			Characters.ACAEDFNBMEP(Characters.foc, 0);
		}
		LIPNHOMGGHF.DHPBOGEBFKG();
		if (LIPNHOMGGHF.CMOMBJMMOBK > 10f && HKJOAJOKOIJ.EOOBMIDCKIF > 0f && LIPNHOMGGHF.OMNBAENKANN == 0)
		{
			LIPNHOMGGHF.NNMDEFLLNBF = 0;
		}
		LIPNHOMGGHF.PIELJFKJFKF();
		if (LIPNHOMGGHF.OMNBAENKANN == 0 && LIPNHOMGGHF.NNMDEFLLNBF != LIPNHOMGGHF.PGKOMOIMNJN)
		{
			LIPNHOMGGHF.MGBOJAGOCFE = 0;
		}
		HKJOAJOKOIJ.LCLCEGBHGAL += 1f;
		if (LIPNHOMGGHF.NNMDEFLLNBF > 0 && LIPNHOMGGHF.PIEMLEPEDFN == 0 && LIPNHOMGGHF.OMNBAENKANN == 0 && HKJOAJOKOIJ.EOOBMIDCKIF < 0f && (HKJOAJOKOIJ.LCLCEGBHGAL > 10f || LIPNHOMGGHF.BCKLOCJPIMD == 12) && LIPNHOMGGHF.FKANHDIMMBJ[LIPNHOMGGHF.NNMDEFLLNBF].GBLDMIAPNEP(HKJOAJOKOIJ.OLGCBGHOKDA, HKJOAJOKOIJ.NAHLPJKCPAO, 10f) > 0)
		{
			LIPNHOMGGHF.PIEMLEPEDFN = 1;
		}
		LIPNHOMGGHF.BBICLKGGIGB();
		if (LIPNHOMGGHF.NNMDEFLLNBF > 0)
		{
			if (Input.GetKey((KeyCode)304))
			{
				if (Input.GetKey((KeyCode)99) && HKJOAJOKOIJ.LMADDGDMBGB == 0f)
				{
					Characters.clone = Characters.foc;
					CHLPMKEGJBJ.DNNPEAOCDOG(CHLPMKEGJBJ.IKONDJPBOGP[1], -0.1f);
					HKJOAJOKOIJ.LMADDGDMBGB = 10f;
				}
				if (Characters.clone > 0)
				{
					if (Input.GetKey((KeyCode)112) && HKJOAJOKOIJ.LMADDGDMBGB == 0f)
					{
						CHLPMKEGJBJ.DNNPEAOCDOG(CHLPMKEGJBJ.IKONDJPBOGP[1], -0.1f);
						HKJOAJOKOIJ.LMADDGDMBGB = 10f;
						for (int j = 1; j <= 3; j++)
						{
							Characters.c[Characters.foc].costume[j].GOJJIPDDJPI(Characters.c[Characters.clone].costume[j]);
						}
						Characters.foc = 0;
					}
					if (Input.GetKey((KeyCode)98) && HKJOAJOKOIJ.LMADDGDMBGB == 0f)
					{
						CHLPMKEGJBJ.DNNPEAOCDOG(CHLPMKEGJBJ.IKONDJPBOGP[1], -0.1f);
						HKJOAJOKOIJ.LMADDGDMBGB = 10f;
						for (int k = 2; k <= 3; k++)
						{
							Characters.c[Characters.foc].costume[k].GOJJIPDDJPI(Characters.c[Characters.clone].costume[k]);
						}
						Characters.foc = 0;
					}
					if (Input.GetKey((KeyCode)114) && HKJOAJOKOIJ.LMADDGDMBGB == 0f)
					{
						CHLPMKEGJBJ.DNNPEAOCDOG(CHLPMKEGJBJ.IKONDJPBOGP[1], -0.1f);
						HKJOAJOKOIJ.LMADDGDMBGB = 10f;
						Characters.c[Characters.foc].costume[3].GOJJIPDDJPI(Characters.c[Characters.clone].costume[3]);
						Characters.foc = 0;
					}
					if (Input.GetKey((KeyCode)109) && HKJOAJOKOIJ.LMADDGDMBGB == 0f)
					{
						CHLPMKEGJBJ.DNNPEAOCDOG(CHLPMKEGJBJ.IKONDJPBOGP[1], -0.1f);
						HKJOAJOKOIJ.LMADDGDMBGB = 10f;
						Characters.c[Characters.foc].OPGJPHFIOEN(Characters.c[Characters.clone]);
					}
					if (Input.GetKey((KeyCode)97) && HKJOAJOKOIJ.LMADDGDMBGB == 0f)
					{
						CHLPMKEGJBJ.DNNPEAOCDOG(CHLPMKEGJBJ.IKONDJPBOGP[1], -0.1f);
						HKJOAJOKOIJ.LMADDGDMBGB = 10f;
						Characters.c[Characters.foc].KCFGMALGOJI(Characters.c[Characters.clone]);
					}
				}
				if (Input.GetKey((KeyCode)103) && HKJOAJOKOIJ.LMADDGDMBGB == 0f)
				{
					CHLPMKEGJBJ.DNNPEAOCDOG(CHLPMKEGJBJ.IKONDJPBOGP[1], -0.1f);
					HKJOAJOKOIJ.LMADDGDMBGB = 10f;
					Characters.c[Characters.foc].PNNCNPKGGGD(Characters.foc);
					Characters.foc = 0;
				}
			}
			else if (Input.GetKey((KeyCode)98) && HKJOAJOKOIJ.LMADDGDMBGB == 0f)
			{
				CHLPMKEGJBJ.DNNPEAOCDOG(CHLPMKEGJBJ.AOBGGJFFPIC, -0.1f);
				HKJOAJOKOIJ.LMADDGDMBGB = 10f;
				Characters.fedData[Characters.fed].booker = Characters.foc;
				LIPNHOMGGHF.FKANHDIMMBJ[LIPNHOMGGHF.NNMDEFLLNBF].INCMCAGJLPE(Characters.foc);
			}
		}
		DFOGOCNBECG dFOGOCNBECG = NJBJIIIACEP.OAAMGFLINOB[1];
		if (LIPNHOMGGHF.NNMDEFLLNBF > 0 && LIPNHOMGGHF.HOAOLPGEBKJ > 0 && Characters.foc != LIPNHOMGGHF.JJKLBHGFJNF[LIPNHOMGGHF.NNMDEFLLNBF])
		{
			Characters.foc = LIPNHOMGGHF.JJKLBHGFJNF[LIPNHOMGGHF.NNMDEFLLNBF];
			Characters.BHJOGCIDMII(Characters.foc);
			for (int l = 1; l <= NJBJIIIACEP.NBBBLJDBLNM; l++)
			{
				dFOGOCNBECG = NJBJIIIACEP.OAAMGFLINOB[l];
				if (Characters.profileChar[l] > 0)
				{
					dFOGOCNBECG.PCNHIIPBNEK[0].SetActive(true);
					dFOGOCNBECG.FIEMGOLBHIO = Characters.profileRole[l];
					dFOGOCNBECG.IIAHHOIOBMF(Characters.profileChar[l]);
					dFOGOCNBECG.EILHAANBNDF = dFOGOCNBECG.EMDMDLNJFKP.stance;
				}
				else
				{
					dFOGOCNBECG.PCNHIIPBNEK[0].SetActive(false);
				}
			}
			JFLEBEBCGFA.GBENKOEOEGF();
			Characters.ACAEDFNBMEP(Characters.foc);
			HKJOAJOKOIJ.LCLCEGBHGAL = 0f;
		}
		if (LIPNHOMGGHF.NNMDEFLLNBF > 0 && Characters.foc > 0 && HKJOAJOKOIJ.LMADDGDMBGB == 0f)
		{
			if (Input.GetKey((KeyCode)45))
			{
				CHLPMKEGJBJ.DNNPEAOCDOG(CHLPMKEGJBJ.IKONDJPBOGP[1], 1f);
				Characters.c[Characters.foc].HOIEFGAPONH(0);
				LIPNHOMGGHF.ICGNAJFLAHL();
			}
			if (Input.GetKey((KeyCode)49))
			{
				CHLPMKEGJBJ.DNNPEAOCDOG(CHLPMKEGJBJ.IKONDJPBOGP[1], 1f);
				Characters.c[Characters.foc].HOIEFGAPONH(1);
				LIPNHOMGGHF.ICGNAJFLAHL();
			}
			if (Input.GetKey((KeyCode)50))
			{
				CHLPMKEGJBJ.DNNPEAOCDOG(CHLPMKEGJBJ.IKONDJPBOGP[1], 1f);
				Characters.c[Characters.foc].HOIEFGAPONH(2);
				LIPNHOMGGHF.ICGNAJFLAHL();
			}
			if (Input.GetKey((KeyCode)51))
			{
				CHLPMKEGJBJ.DNNPEAOCDOG(CHLPMKEGJBJ.IKONDJPBOGP[1], 1f);
				Characters.c[Characters.foc].HOIEFGAPONH(3);
				LIPNHOMGGHF.ICGNAJFLAHL();
			}
			if (Input.GetKey((KeyCode)52))
			{
				CHLPMKEGJBJ.DNNPEAOCDOG(CHLPMKEGJBJ.IKONDJPBOGP[1], 1f);
				Characters.c[Characters.foc].HOIEFGAPONH(4);
				LIPNHOMGGHF.ICGNAJFLAHL();
			}
			if (Input.GetKey((KeyCode)53))
			{
				CHLPMKEGJBJ.DNNPEAOCDOG(CHLPMKEGJBJ.IKONDJPBOGP[1], 1f);
				Characters.c[Characters.foc].HOIEFGAPONH(5);
				LIPNHOMGGHF.ICGNAJFLAHL();
			}
			if (Input.GetKey((KeyCode)54))
			{
				CHLPMKEGJBJ.DNNPEAOCDOG(CHLPMKEGJBJ.IKONDJPBOGP[1], 1f);
				Characters.c[Characters.foc].HOIEFGAPONH(6);
				LIPNHOMGGHF.ICGNAJFLAHL();
			}
			if (Input.GetKey((KeyCode)55))
			{
				CHLPMKEGJBJ.DNNPEAOCDOG(CHLPMKEGJBJ.IKONDJPBOGP[1], 1f);
				Characters.c[Characters.foc].HOIEFGAPONH(7);
				LIPNHOMGGHF.ICGNAJFLAHL();
			}
			if (Input.GetKey((KeyCode)56))
			{
				CHLPMKEGJBJ.DNNPEAOCDOG(CHLPMKEGJBJ.IKONDJPBOGP[1], 1f);
				Characters.c[Characters.foc].HOIEFGAPONH(8);
				LIPNHOMGGHF.ICGNAJFLAHL();
			}
			if (Input.GetKey((KeyCode)57))
			{
				CHLPMKEGJBJ.DNNPEAOCDOG(CHLPMKEGJBJ.IKONDJPBOGP[1], 1f);
				Characters.c[Characters.foc].HOIEFGAPONH(9);
				LIPNHOMGGHF.ICGNAJFLAHL();
			}
			if (Input.GetKey((KeyCode)48))
			{
				CHLPMKEGJBJ.DNNPEAOCDOG(CHLPMKEGJBJ.IKONDJPBOGP[1], 1f);
				Characters.c[Characters.foc].HOIEFGAPONH(10);
				LIPNHOMGGHF.ICGNAJFLAHL();
			}
		}
		for (int m = 1; m <= NJBJIIIACEP.NBBBLJDBLNM; m++)
		{
			if (Characters.profileChar[m] > 0)
			{
				dFOGOCNBECG = NJBJIIIACEP.OAAMGFLINOB[m];
				if (NAEEIFNFBBO.CBMHGKFFHJE > 0)
				{
					dFOGOCNBECG.DDGDGJAKPIA = dFOGOCNBECG.EMDMDLNJFKP.health;
					dFOGOCNBECG.PGJEOKAEPCL = dFOGOCNBECG.EMDMDLNJFKP.injury;
				}
				else
				{
					dFOGOCNBECG.DDGDGJAKPIA = 100f;
					dFOGOCNBECG.PGJEOKAEPCL = 0;
				}
				int num2 = 0;
				if (LIPNHOMGGHF.HOAOLPGEBKJ > 0 && LIPNHOMGGHF.OMNBAENKANN > 0 && Characters.foc == LIPNHOMGGHF.JJKLBHGFJNF[LIPNHOMGGHF.OMNBAENKANN])
				{
					num2 = 2;
				}
				if (dFOGOCNBECG.NLDPMDNKGIC != num2)
				{
					dFOGOCNBECG.PDECNBJMEIL(num2);
				}
				dFOGOCNBECG.NNNNEHCGICG();
				dFOGOCNBECG.BBICLKGGIGB();
				dFOGOCNBECG.PCNHIIPBNEK[0].transform.eulerAngles = new Vector3(8f, 345f, -2f);
			}
		}
		if (LIPNHOMGGHF.CMOMBJMMOBK > 10f && LIPNHOMGGHF.PIEMLEPEDFN == 0)
		{
			if (HKJOAJOKOIJ.NAADDLFFIHG[HKJOAJOKOIJ.EMLDNFEIKCK].PBCGIACDENG() != 0 || Input.GetKeyDown((KeyCode)27))
			{
				CHLPMKEGJBJ.DNNPEAOCDOG(CHLPMKEGJBJ.AKLKPBJBEBK);
				LIPNHOMGGHF.PIEMLEPEDFN = -1;
			}
			if (HKJOAJOKOIJ.EOOBMIDCKIF == 1f && Mathf.Abs(HKJOAJOKOIJ.MINFPCEENFN - LIPNHOMGGHF.GIBJMFJBELJ.transform.position.y) < 35f * NAEEIFNFBBO.PNHIGOBEEBB && Mathf.Abs(HKJOAJOKOIJ.GMCCPOAIBHC - LIPNHOMGGHF.GIBJMFJBELJ.transform.position.x) < 70f * NAEEIFNFBBO.IADPBBEPJKF)
			{
				CHLPMKEGJBJ.DNNPEAOCDOG(CHLPMKEGJBJ.AKLKPBJBEBK);
				LIPNHOMGGHF.PIEMLEPEDFN = -1;
			}
		}
		if (LIPNHOMGGHF.PIEMLEPEDFN < 0)
		{
			MCDCDEBALPI.MJIGCIEMLHK(LIPNHOMGGHF.GIBJMFJBELJ, 1f);
		}
		if (LIPNHOMGGHF.PIEMLEPEDFN <= -5)
		{
			if (LIPNHOMGGHF.BCKLOCJPIMD == 1)
			{
				if (Progress.FEEFCAJHAII() > 0)
				{
					LIPNHOMGGHF.PMIIOCMHEAE(15);
				}
				else
				{
					LIPNHOMGGHF.PMIIOCMHEAE(1);
				}
			}
			if (LIPNHOMGGHF.BCKLOCJPIMD == 3)
			{
				LIPNHOMGGHF.PMIIOCMHEAE(1);
			}
			if (LIPNHOMGGHF.BCKLOCJPIMD == 2)
			{
				LIPNHOMGGHF.PMIIOCMHEAE(14);
			}
			if (LIPNHOMGGHF.BCKLOCJPIMD == 4)
			{
				Character character = Characters.c[Characters.edit];
				if (FFCEGMEAIBP.JAJNDBDHNGH > 0)
				{
					if (character.relationship[FFCEGMEAIBP.JAJNDBDHNGH] > 0 && Characters.c[character.relationship[FFCEGMEAIBP.JAJNDBDHNGH]].relationship[FFCEGMEAIBP.JAJNDBDHNGH] == Characters.edit)
					{
						Characters.c[character.relationship[FFCEGMEAIBP.JAJNDBDHNGH]].relationship[FFCEGMEAIBP.JAJNDBDHNGH] = 0;
					}
					character.relationship[FFCEGMEAIBP.JAJNDBDHNGH] = 0;
				}
				else
				{
					character.team = 0;
				}
				LIPNHOMGGHF.PMIIOCMHEAE(60);
			}
			if (LIPNHOMGGHF.BCKLOCJPIMD == 5 || LIPNHOMGGHF.BCKLOCJPIMD == 6)
			{
				LIPNHOMGGHF.PMIIOCMHEAE(20);
			}
			if (LIPNHOMGGHF.BCKLOCJPIMD == 7)
			{
				Characters.cloneAgenda = 0;
				LIPNHOMGGHF.PMIIOCMHEAE(60);
			}
			if (LIPNHOMGGHF.BCKLOCJPIMD == 12)
			{
				FFCEGMEAIBP.FJMGBEJIAPC();
				LIPNHOMGGHF.BCKLOCJPIMD = 2;
				LIPNHOMGGHF.PMIIOCMHEAE(14);
			}
		}
		if (LIPNHOMGGHF.PIEMLEPEDFN >= 1)
		{
			LIPNHOMGGHF.PIEMLEPEDFN = 0;
			if (Characters.c[Characters.foc].HGBGOLKDAHD() == 0)
			{
				EGPFEGLDMJM(Characters.foc);
			}
			else if (HKJOAJOKOIJ.LMADDGDMBGB == 0f)
			{
				CHLPMKEGJBJ.DNNPEAOCDOG(CHLPMKEGJBJ.LCJFMEAFLBH, 1f);
				HKJOAJOKOIJ.LMADDGDMBGB = 10f;
			}
		}
	}

	private void Start()
	{
		LIPNHOMGGHF.NMGIGLPKPCM(11);
		LIPNHOMGGHF.LODNAHGPBED();
		LIPNHOMGGHF.ICGNAJFLAHL();
		HKJOAJOKOIJ.LCLCEGBHGAL = 0f;
		LIPNHOMGGHF.OMNBAENKANN = 0;
		LIPNHOMGGHF.FOGJEBMFLDD = 0;
		if (LIPNHOMGGHF.HOAOLPGEBKJ > 0)
		{
			if (LIPNHOMGGHF.NNMDEFLLNBF > 0)
			{
				Characters.foc = LIPNHOMGGHF.JJKLBHGFJNF[LIPNHOMGGHF.NNMDEFLLNBF];
			}
			else
			{
				Characters.foc = LIPNHOMGGHF.JJKLBHGFJNF[1];
			}
		}
		NJBJIIIACEP.PIMGMPBCODM(Characters.no_costumes);
		Characters.BHJOGCIDMII(Characters.foc);
		for (int i = 1; i <= NJBJIIIACEP.NBBBLJDBLNM; i++)
		{
			NJBJIIIACEP.OAAMGFLINOB[i].ICGNAJFLAHL(i, Characters.profileChar[i], Characters.profileRole[i]);
			DFOGOCNBECG dFOGOCNBECG = NJBJIIIACEP.OAAMGFLINOB[i];
			dFOGOCNBECG.NLDPMDNKGIC = 0;
			dFOGOCNBECG.NJDGEELLAKG = -(6 - 2 * i);
			dFOGOCNBECG.FNNBCDPJBIO = 16.9f + 0.1f * (float)i;
			dFOGOCNBECG.BMFDFFLPBOJ = 1 - i;
			dFOGOCNBECG.NJDGEELLAKG *= NAEEIFNFBBO.JHECHHGBFEK;
			if (Characters.profileChar[i] == 0)
			{
				dFOGOCNBECG.PCNHIIPBNEK[0].SetActive(false);
			}
		}
		JFLEBEBCGFA.GBENKOEOEGF();
		Characters.IDGMJPFGHPA();
		Characters.ACAEDFNBMEP(Characters.foc);
		gFed.GetComponent<Image>().sprite = MCDCDEBALPI.HJMMBCFGCKA[Characters.fed];
		if (NAEEIFNFBBO.DOFPCPKMACA < 1f)
		{
			MCDCDEBALPI.AOBLBLNCFMM(gFed, 1f, (NAEEIFNFBBO.DOFPCPKMACA + 1f) / 2f);
			MCDCDEBALPI.AOBLBLNCFMM(Characters.gProfile, 1f, (NAEEIFNFBBO.DOFPCPKMACA + 1f) / 2f);
		}
		if (NAEEIFNFBBO.DOFPCPKMACA > 1f)
		{
			MCDCDEBALPI.AOBLBLNCFMM(gFed, 1f, NAEEIFNFBBO.DOFPCPKMACA);
			MCDCDEBALPI.AOBLBLNCFMM(Characters.gProfile, 1f, NAEEIFNFBBO.DOFPCPKMACA);
		}
		gFedPrompts = ((Component)gFed.transform.Find("Prompts")).gameObject;
		if (LIPNHOMGGHF.JAKMHECDDBI() == 0 || NAEEIFNFBBO.JAGLANAHLMB == 0 || BrowseFeds() == 0)
		{
			gFedPrompts.SetActive(false);
		}
	}

	public int BrowseFeds()
	{
		int result = 1;
		if (LIPNHOMGGHF.BCKLOCJPIMD == 3 && NAEEIFNFBBO.GGKDOJFJLDA == 0)
		{
			result = 0;
		}
		if (NAEEIFNFBBO.CBMHGKFFHJE == 2 && (LIPNHOMGGHF.BCKLOCJPIMD == 2 || LIPNHOMGGHF.BCKLOCJPIMD == 4 || LIPNHOMGGHF.BCKLOCJPIMD == 12))
		{
			result = 0;
		}
		return result;
	}

	private void EGPFEGLDMJM(int GOOKPABIPBC)
	{
		if (LIPNHOMGGHF.BCKLOCJPIMD <= 1)
		{
			if (LIPNHOMGGHF.FKANHDIMMBJ[LIPNHOMGGHF.NNMDEFLLNBF].AHBNKMMMGFI > 0)
			{
				CHLPMKEGJBJ.DNNPEAOCDOG(CHLPMKEGJBJ.PAJJMPLBDPL, 1f);
				Characters.edit = GOOKPABIPBC;
				LIPNHOMGGHF.PMIIOCMHEAE(60);
			}
			else if (HKJOAJOKOIJ.LMADDGDMBGB == 0f)
			{
				CHLPMKEGJBJ.DNNPEAOCDOG(CHLPMKEGJBJ.LCJFMEAFLBH, 1f);
				HKJOAJOKOIJ.LMADDGDMBGB = 10f;
			}
		}
		if (LIPNHOMGGHF.BCKLOCJPIMD == 2)
		{
			if (FFCEGMEAIBP.CADGOLBBAEC(GOOKPABIPBC) > 0 && FFCEGMEAIBP.NMMABDGIJNC[FFCEGMEAIBP.JAJNDBDHNGH] != GOOKPABIPBC)
			{
				if (HKJOAJOKOIJ.LMADDGDMBGB == 0f)
				{
					CHLPMKEGJBJ.DNNPEAOCDOG(CHLPMKEGJBJ.LCJFMEAFLBH, 1f);
					HKJOAJOKOIJ.LMADDGDMBGB = 10f;
					LIPNHOMGGHF.PIEMLEPEDFN = 0;
				}
			}
			else
			{
				CHLPMKEGJBJ.DNNPEAOCDOG(CHLPMKEGJBJ.PAJJMPLBDPL, 1f);
				FFCEGMEAIBP.NMMABDGIJNC[FFCEGMEAIBP.JAJNDBDHNGH] = GOOKPABIPBC;
				LIPNHOMGGHF.PMIIOCMHEAE(14);
			}
		}
		if (LIPNHOMGGHF.BCKLOCJPIMD == 3)
		{
			if (LIPNHOMGGHF.FKANHDIMMBJ[LIPNHOMGGHF.NNMDEFLLNBF].AHBNKMMMGFI > 0)
			{
				CHLPMKEGJBJ.DNNPEAOCDOG(CHLPMKEGJBJ.PAJJMPLBDPL, 1f);
				if (NAEEIFNFBBO.CBMHGKFFHJE == 1)
				{
					Characters.wrestler = GOOKPABIPBC;
					Characters.star = Characters.wrestler;
				}
				if (NAEEIFNFBBO.CBMHGKFFHJE == 2)
				{
					Characters.booker = GOOKPABIPBC;
					Characters.star = Characters.booker;
				}
				Progress.IPOKBJBFJAG();
				if (NAEEIFNFBBO.KOJHOLFFKFG > 0)
				{
					Characters.edit = Characters.star;
					LIPNHOMGGHF.PMIIOCMHEAE(60);
				}
				else if (NAEEIFNFBBO.CBMHGKFFHJE == 2)
				{
					NEGAFEHECNL.FEAIGHFCIBK = Characters.fedData[Progress.fed].owner;
					NEGAFEHECNL.DHAKKDKJGCE = 3;
					NEGAFEHECNL.GOEACIHJCCJ = 1401;
					LIPNHOMGGHF.PMIIOCMHEAE(70);
				}
				else
				{
					LIPNHOMGGHF.PMIIOCMHEAE(20);
				}
			}
			else if (HKJOAJOKOIJ.LMADDGDMBGB == 0f)
			{
				CHLPMKEGJBJ.DNNPEAOCDOG(CHLPMKEGJBJ.LCJFMEAFLBH, 1f);
				HKJOAJOKOIJ.LMADDGDMBGB = 10f;
			}
		}
		if (LIPNHOMGGHF.BCKLOCJPIMD == 4 && NAEEIFNFBBO.CBMHGKFFHJE != 1)
		{
			Character character = Characters.c[Characters.edit];
			if (GOOKPABIPBC == Characters.edit && FFCEGMEAIBP.JAJNDBDHNGH > 0)
			{
				CHLPMKEGJBJ.DNNPEAOCDOG(CHLPMKEGJBJ.AKLKPBJBEBK, 1f);
				if (character.relationship[FFCEGMEAIBP.JAJNDBDHNGH] > 0 && Characters.c[character.relationship[FFCEGMEAIBP.JAJNDBDHNGH]].relationship[FFCEGMEAIBP.JAJNDBDHNGH] == Characters.edit)
				{
					Characters.c[character.relationship[FFCEGMEAIBP.JAJNDBDHNGH]].relationship[FFCEGMEAIBP.JAJNDBDHNGH] = 0;
				}
				character.relationship[FFCEGMEAIBP.JAJNDBDHNGH] = 0;
				LIPNHOMGGHF.PMIIOCMHEAE(60);
			}
			if (GOOKPABIPBC == character.relationship[FFCEGMEAIBP.JAJNDBDHNGH])
			{
				CHLPMKEGJBJ.DNNPEAOCDOG(CHLPMKEGJBJ.AKLKPBJBEBK, 1f);
				LIPNHOMGGHF.PMIIOCMHEAE(60);
			}
			if (LIPNHOMGGHF.FAKHAFKOBPB != 60)
			{
				if (LIPNHOMGGHF.FKANHDIMMBJ[LIPNHOMGGHF.NNMDEFLLNBF].AHBNKMMMGFI > 0)
				{
					CHLPMKEGJBJ.DNNPEAOCDOG(CHLPMKEGJBJ.PAJJMPLBDPL, 1f);
					LIPNHOMGGHF.PMIIOCMHEAE(60);
					if (FFCEGMEAIBP.JAJNDBDHNGH > 0)
					{
						character.relationship[FFCEGMEAIBP.JAJNDBDHNGH] = GOOKPABIPBC;
						if (FFCEGMEAIBP.JAJNDBDHNGH <= 3)
						{
							if (character.relationship[4] == GOOKPABIPBC)
							{
								character.relationship[4] = 0;
							}
							if (Characters.c[GOOKPABIPBC].relationship[4] == Characters.edit)
							{
								Characters.c[GOOKPABIPBC].relationship[4] = 0;
							}
						}
						if (FFCEGMEAIBP.JAJNDBDHNGH == 4)
						{
							if (character.relationship[1] == GOOKPABIPBC)
							{
								character.relationship[1] = 0;
							}
							if (character.relationship[2] == GOOKPABIPBC)
							{
								character.relationship[2] = 0;
							}
							if (character.relationship[3] == GOOKPABIPBC)
							{
								character.relationship[3] = 0;
							}
							if (Characters.c[GOOKPABIPBC].relationship[1] == Characters.edit)
							{
								Characters.c[GOOKPABIPBC].relationship[1] = 0;
							}
							if (Characters.c[GOOKPABIPBC].relationship[2] == Characters.edit)
							{
								Characters.c[GOOKPABIPBC].relationship[2] = 0;
							}
							if (Characters.c[GOOKPABIPBC].relationship[3] == Characters.edit)
							{
								Characters.c[GOOKPABIPBC].relationship[3] = 0;
							}
						}
						if (FFCEGMEAIBP.JAJNDBDHNGH == 2)
						{
							Characters.c[GOOKPABIPBC].relationship[FFCEGMEAIBP.JAJNDBDHNGH] = Characters.edit;
						}
						if (FFCEGMEAIBP.JAJNDBDHNGH >= 3 && FFCEGMEAIBP.JAJNDBDHNGH <= 6 && Characters.c[GOOKPABIPBC].relationship[FFCEGMEAIBP.JAJNDBDHNGH] == 0)
						{
							Characters.c[GOOKPABIPBC].relationship[FFCEGMEAIBP.JAJNDBDHNGH] = Characters.edit;
						}
					}
					else
					{
						character.team = GOOKPABIPBC;
					}
				}
				else if (HKJOAJOKOIJ.LMADDGDMBGB == 0f)
				{
					CHLPMKEGJBJ.DNNPEAOCDOG(CHLPMKEGJBJ.LCJFMEAFLBH, 1f);
					HKJOAJOKOIJ.LMADDGDMBGB = 10f;
				}
			}
			GLPGLJAJJOP.CIANHEGIANJ = 1;
		}
		if (LIPNHOMGGHF.BCKLOCJPIMD == 4 && NAEEIFNFBBO.CBMHGKFFHJE == 1)
		{
			if (LIPNHOMGGHF.FKANHDIMMBJ[LIPNHOMGGHF.NNMDEFLLNBF].AHBNKMMMGFI > 0)
			{
				CHLPMKEGJBJ.DNNPEAOCDOG(CHLPMKEGJBJ.PAJJMPLBDPL, 1f);
				NEGAFEHECNL.FEAIGHFCIBK = GOOKPABIPBC;
				if (FFCEGMEAIBP.JAJNDBDHNGH == 1)
				{
					NEGAFEHECNL.GOEACIHJCCJ = 1601;
				}
				else
				{
					NEGAFEHECNL.GOEACIHJCCJ = 1611;
				}
				NEGAFEHECNL.PGGOGEFHKML();
				LIPNHOMGGHF.PMIIOCMHEAE(70);
			}
			else if (HKJOAJOKOIJ.LMADDGDMBGB == 0f)
			{
				CHLPMKEGJBJ.DNNPEAOCDOG(CHLPMKEGJBJ.LCJFMEAFLBH, 1f);
				HKJOAJOKOIJ.LMADDGDMBGB = 10f;
			}
		}
		if (LIPNHOMGGHF.BCKLOCJPIMD == 5)
		{
			_ = Characters.c[GOOKPABIPBC];
			if (GOOKPABIPBC == Characters.star)
			{
				CHLPMKEGJBJ.DNNPEAOCDOG(CHLPMKEGJBJ.PAJJMPLBDPL, 1f);
				Characters.edit = GOOKPABIPBC;
				if (NAEEIFNFBBO.EPNLHPHFEOB > 0)
				{
					NAEEIFNFBBO.EPNLHPHFEOB = 0;
				}
				LIPNHOMGGHF.PMIIOCMHEAE(60);
			}
			else if (LIPNHOMGGHF.FKANHDIMMBJ[LIPNHOMGGHF.NNMDEFLLNBF].AHBNKMMMGFI > 0)
			{
				CHLPMKEGJBJ.DNNPEAOCDOG(CHLPMKEGJBJ.PAJJMPLBDPL, 1f);
				NEGAFEHECNL.FEAIGHFCIBK = GOOKPABIPBC;
				NEGAFEHECNL.GOEACIHJCCJ = 1660;
				NEGAFEHECNL.PGGOGEFHKML();
				LIPNHOMGGHF.PMIIOCMHEAE(70);
			}
			else if (HKJOAJOKOIJ.LMADDGDMBGB == 0f)
			{
				CHLPMKEGJBJ.DNNPEAOCDOG(CHLPMKEGJBJ.LCJFMEAFLBH, 1f);
				HKJOAJOKOIJ.LMADDGDMBGB = 10f;
			}
		}
		if (LIPNHOMGGHF.BCKLOCJPIMD == 6)
		{
			_ = Characters.c[GOOKPABIPBC];
			if (LIPNHOMGGHF.FKANHDIMMBJ[LIPNHOMGGHF.NNMDEFLLNBF].AHBNKMMMGFI > 0)
			{
				if (GOOKPABIPBC == Characters.star || Characters.fed == Progress.fed)
				{
					CHLPMKEGJBJ.DNNPEAOCDOG(CHLPMKEGJBJ.PAJJMPLBDPL, 1f);
					Characters.edit = GOOKPABIPBC;
					LIPNHOMGGHF.PMIIOCMHEAE(60);
				}
				else
				{
					CHLPMKEGJBJ.DNNPEAOCDOG(CHLPMKEGJBJ.PAJJMPLBDPL, 1f);
					LIPNHOMGGHF.PMIIOCMHEAE(70);
					NEGAFEHECNL.FEAIGHFCIBK = GOOKPABIPBC;
					NEGAFEHECNL.DHAKKDKJGCE = 3;
					NEGAFEHECNL.GOEACIHJCCJ = 1520;
				}
			}
			else if (HKJOAJOKOIJ.LMADDGDMBGB == 0f)
			{
				CHLPMKEGJBJ.DNNPEAOCDOG(CHLPMKEGJBJ.LCJFMEAFLBH, 1f);
				HKJOAJOKOIJ.LMADDGDMBGB = 10f;
			}
		}
		if (LIPNHOMGGHF.BCKLOCJPIMD == 7)
		{
			if (GOOKPABIPBC == Characters.edit)
			{
				CHLPMKEGJBJ.DNNPEAOCDOG(CHLPMKEGJBJ.AKLKPBJBEBK, 1f);
				Characters.cloneAgenda = 0;
				LIPNHOMGGHF.PMIIOCMHEAE(60);
			}
			else
			{
				CHLPMKEGJBJ.DNNPEAOCDOG(CHLPMKEGJBJ.IKONDJPBOGP[5], 1f);
				Character character2 = Characters.c[Characters.edit];
				Character character3 = Characters.c[GOOKPABIPBC];
				if (Characters.cloneAgenda == 1)
				{
					character2.GNKFAMLICHJ(character3);
				}
				if (Characters.cloneAgenda == 2)
				{
					character2.costume[1].GOJJIPDDJPI(character3.costume[1]);
				}
				if (Characters.cloneAgenda == 3)
				{
					character2.costume[2].GOJJIPDDJPI(character3.costume[2]);
				}
				if (Characters.cloneAgenda == 4)
				{
					character2.costume[3].GOJJIPDDJPI(character3.costume[3]);
				}
				if (Characters.cloneAgenda == 5)
				{
					character2.OPGJPHFIOEN(character3);
					character2.KCFGMALGOJI(character3);
					character2.DOIDHMGAHBL(character3);
				}
				if (NAEEIFNFBBO.CBMHGKFFHJE == 1 && Characters.cloneAgenda != 4)
				{
					character3.GMAJBAENBCP(203, Characters.cloneAgenda, 3);
					NEGAFEHECNL.ICKAKILAKBB(Progress.date + 1, -812, character3.id, Characters.cloneAgenda, 10);
				}
				LIPNHOMGGHF.PMIIOCMHEAE(60);
				GLPGLJAJJOP.CIANHEGIANJ = 1;
			}
		}
		if (LIPNHOMGGHF.BCKLOCJPIMD == 12)
		{
			CHLPMKEGJBJ.DNNPEAOCDOG(CHLPMKEGJBJ.DOIEFBGOCPA, 1f);
			if (FFCEGMEAIBP.DCFJDGFOKAO[GOOKPABIPBC] == 0)
			{
				FFCEGMEAIBP.DCFJDGFOKAO[GOOKPABIPBC] = 1;
			}
			else
			{
				FFCEGMEAIBP.DCFJDGFOKAO[GOOKPABIPBC] = 0;
			}
		}
	}
}

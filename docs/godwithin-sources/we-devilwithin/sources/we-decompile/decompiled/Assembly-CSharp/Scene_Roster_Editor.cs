using UnityEngine;
using UnityEngine.UI;

public class Scene_Roster_Editor : MonoBehaviour
{
	public GameObject gFed;

	public GameObject gFedPrompts;

	public Image gBG;

	public float logoChange;

	public int n;

	private void Start()
	{
		LIPNHOMGGHF.NMGIGLPKPCM(15);
		LIPNHOMGGHF.LODNAHGPBED();
		NJBJIIIACEP.PIMGMPBCODM(3);
		Characters.BHJOGCIDMII(Characters.fedData[Characters.fed].booker);
		for (int i = 1; i <= NJBJIIIACEP.NBBBLJDBLNM; i++)
		{
			NJBJIIIACEP.OAAMGFLINOB[i].ICGNAJFLAHL(i, Characters.profileChar[i], Characters.profileRole[i]);
			DFOGOCNBECG dFOGOCNBECG = NJBJIIIACEP.OAAMGFLINOB[i];
			dFOGOCNBECG.NLDPMDNKGIC = 0;
			dFOGOCNBECG.NJDGEELLAKG = -(6 - 2 * i);
			dFOGOCNBECG.FNNBCDPJBIO = 16.9f + 0.1f * (float)i;
			dFOGOCNBECG.BMFDFFLPBOJ = 1 - i;
			dFOGOCNBECG.NJDGEELLAKG *= NAEEIFNFBBO.JHECHHGBFEK;
			if (Characters.profileChar[i] == 0 || Characters.c[Characters.profileChar[i]].fed != Characters.fed)
			{
				dFOGOCNBECG.PCNHIIPBNEK[0].SetActive(false);
			}
		}
		JFLEBEBCGFA.GBENKOEOEGF();
		gFed.GetComponent<Image>().sprite = MCDCDEBALPI.HJMMBCFGCKA[Characters.fed];
		Characters.BGGLAOEGEAH(Characters.fed);
		Characters.gFedProfile.transform.SetAsLastSibling();
		if (NAEEIFNFBBO.DOFPCPKMACA < 1f)
		{
			MCDCDEBALPI.AOBLBLNCFMM(gFed, 1f, (NAEEIFNFBBO.DOFPCPKMACA + 1f) / 2f);
			MCDCDEBALPI.AOBLBLNCFMM(Characters.gFedProfile, 1f, (NAEEIFNFBBO.DOFPCPKMACA + 1f) / 2f);
		}
		if (NAEEIFNFBBO.DOFPCPKMACA > 1f)
		{
			MCDCDEBALPI.AOBLBLNCFMM(gFed, 1f, NAEEIFNFBBO.DOFPCPKMACA);
			MCDCDEBALPI.AOBLBLNCFMM(Characters.gFedProfile, 1f, NAEEIFNFBBO.DOFPCPKMACA);
		}
		gFedPrompts = ((Component)gFed.transform.Find("Prompts")).gameObject;
		if (LIPNHOMGGHF.JAKMHECDDBI() == 0 || NAEEIFNFBBO.JAGLANAHLMB == 0)
		{
			gFedPrompts.SetActive(false);
		}
		PFKAPGFJKHH.NPNMPPCACLE();
		LIPNHOMGGHF.ICGNAJFLAHL();
		LIPNHOMGGHF.ODNKDLGIBCI = 0;
		MOIHOCAMOOE.OKDLEIMDMFO();
	}

	private void Update()
	{
		//IL_0249: Unknown result type (might be due to invalid IL or missing references)
		//IL_009c: Unknown result type (might be due to invalid IL or missing references)
		//IL_00b3: Unknown result type (might be due to invalid IL or missing references)
		//IL_071d: Unknown result type (might be due to invalid IL or missing references)
		//IL_0722: Unknown result type (might be due to invalid IL or missing references)
		//IL_072c: Unknown result type (might be due to invalid IL or missing references)
		//IL_0731: Unknown result type (might be due to invalid IL or missing references)
		//IL_0739: Unknown result type (might be due to invalid IL or missing references)
		//IL_073e: Unknown result type (might be due to invalid IL or missing references)
		//IL_0745: Unknown result type (might be due to invalid IL or missing references)
		//IL_074a: Unknown result type (might be due to invalid IL or missing references)
		//IL_0757: Unknown result type (might be due to invalid IL or missing references)
		//IL_075e: Unknown result type (might be due to invalid IL or missing references)
		//IL_0765: Unknown result type (might be due to invalid IL or missing references)
		//IL_08a1: Unknown result type (might be due to invalid IL or missing references)
		//IL_092d: Unknown result type (might be due to invalid IL or missing references)
		//IL_0959: Unknown result type (might be due to invalid IL or missing references)
		HKJOAJOKOIJ.NCOEPCFFBJA();
		BJMGCKGNCHO bJMGCKGNCHO = HKJOAJOKOIJ.NAADDLFFIHG[HKJOAJOKOIJ.EMLDNFEIKCK];
		int fed = Characters.fed;
		if (HKJOAJOKOIJ.LMADDGDMBGB == 0f && MOIHOCAMOOE.DJGFBFPPGBC == 0)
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
		LIPNHOMGGHF.PIELJFKJFKF();
		n = 1;
		if (LIPNHOMGGHF.FKANHDIMMBJ[n].CLMDCNDEBGD != 0f && LIPNHOMGGHF.PIEMLEPEDFN == 0)
		{
			CHLPMKEGJBJ.DNNPEAOCDOG(CHLPMKEGJBJ.PAJJMPLBDPL, 1f);
			LIPNHOMGGHF.PIEMLEPEDFN = 1;
		}
		n = 2;
		if (LIPNHOMGGHF.FKANHDIMMBJ[n].CLMDCNDEBGD != 0f && LIPNHOMGGHF.FKANHDIMMBJ[n].AHBNKMMMGFI > 0 && HKJOAJOKOIJ.LMADDGDMBGB == 0f)
		{
			CHLPMKEGJBJ.DNNPEAOCDOG(CHLPMKEGJBJ.ONLPNAANOAH, 0f, 0.5f);
			HKJOAJOKOIJ.LMADDGDMBGB = 5f;
			MOIHOCAMOOE.NICJHOIIPBK(n);
			GLPGLJAJJOP.CIANHEGIANJ = 1;
		}
		roster.name = MOIHOCAMOOE.MLHCMOGEHDG(n, roster.name);
		((Component)Characters.gFedProfile.transform.Find("Header/Name")).GetComponent<Text>().text = roster.name;
		if (MOIHOCAMOOE.GAHGPNAADHF == n)
		{
			LIPNHOMGGHF.FKANHDIMMBJ[n].FFCNPGPALPD = "> " + roster.name + " <";
		}
		else
		{
			LIPNHOMGGHF.FKANHDIMMBJ[n].FFCNPGPALPD = roster.name;
		}
		n = 3;
		roster.home = Mathf.RoundToInt(LIPNHOMGGHF.FKANHDIMMBJ[n].ODONMLDCHHF(roster.home, 1f, 10f, 0f, Atlas.no_territories, 1));
		LIPNHOMGGHF.FKANHDIMMBJ[n].FFCNPGPALPD = Atlas.name[roster.home];
		if (LIPNHOMGGHF.FKANHDIMMBJ[n].HPHPNJIGCDC != 0)
		{
			Characters.BGGLAOEGEAH(Characters.fed, 0);
		}
		n = 4;
		roster.rating = LIPNHOMGGHF.FKANHDIMMBJ[n].ODONMLDCHHF(roster.rating, 1f, 5f, 60f, 99f, 0);
		LIPNHOMGGHF.FKANHDIMMBJ[n].FFCNPGPALPD = Mathf.RoundToInt(roster.rating).ToString("0") + "%";
		if (LIPNHOMGGHF.FKANHDIMMBJ[n].HPHPNJIGCDC != 0)
		{
			Characters.BGGLAOEGEAH(Characters.fed, 0);
		}
		float num = 0f;
		float num2 = 1000000f;
		if (num > (float)roster.bank)
		{
			num = roster.bank;
		}
		if (num2 < (float)roster.bank)
		{
			num2 = roster.bank;
		}
		n = 5;
		roster.bank = Mathf.RoundToInt(LIPNHOMGGHF.FKANHDIMMBJ[n].ODONMLDCHHF(roster.bank, 10000f, 5f, num, num2, 0));
		LIPNHOMGGHF.FKANHDIMMBJ[n].FFCNPGPALPD = NAEEIFNFBBO.OHLEIAPHGOH("$", roster.bank);
		if (LIPNHOMGGHF.FKANHDIMMBJ[n].HPHPNJIGCDC != 0)
		{
			Characters.BGGLAOEGEAH(Characters.fed, 0);
		}
		for (n = 6; n <= 9; n++)
		{
			if (n <= LIPNHOMGGHF.HOAOLPGEBKJ)
			{
				if (LIPNHOMGGHF.FKANHDIMMBJ[n].CLMDCNDEBGD != 0f && LIPNHOMGGHF.FKANHDIMMBJ[n].AHBNKMMMGFI > 0 && HKJOAJOKOIJ.LMADDGDMBGB == 0f)
				{
					CHLPMKEGJBJ.DNNPEAOCDOG(CHLPMKEGJBJ.ONLPNAANOAH, 0f, 0.5f);
					HKJOAJOKOIJ.LMADDGDMBGB = 5f;
					MOIHOCAMOOE.NICJHOIIPBK(n);
					GLPGLJAJJOP.CIANHEGIANJ = 1;
				}
				roster.beltName[n - 5] = MOIHOCAMOOE.MLHCMOGEHDG(n, roster.beltName[n - 5]);
				if (MOIHOCAMOOE.GAHGPNAADHF == n)
				{
					LIPNHOMGGHF.FKANHDIMMBJ[n].NKEDCLBOOMJ = "> " + roster.beltName[n - 5] + " <";
				}
				else
				{
					LIPNHOMGGHF.FKANHDIMMBJ[n].NKEDCLBOOMJ = roster.beltName[n - 5];
				}
			}
		}
		LIPNHOMGGHF.BBICLKGGIGB();
		if (LIPNHOMGGHF.NNMDEFLLNBF <= LIPNHOMGGHF.HOAOLPGEBKJ)
		{
			if (LIPNHOMGGHF.NNMDEFLLNBF >= 6)
			{
				LIPNHOMGGHF.ODNKDLGIBCI = LIPNHOMGGHF.NNMDEFLLNBF - 5;
			}
			else
			{
				LIPNHOMGGHF.ODNKDLGIBCI = 0;
			}
		}
		if (LIPNHOMGGHF.ODNKDLGIBCI > 0)
		{
			PFKAPGFJKHH.ANBOFIFKLFC[1] = roster.beltR[LIPNHOMGGHF.ODNKDLGIBCI];
			PFKAPGFJKHH.ANBOFIFKLFC[2] = roster.beltG[LIPNHOMGGHF.ODNKDLGIBCI];
			PFKAPGFJKHH.ANBOFIFKLFC[3] = roster.beltB[LIPNHOMGGHF.ODNKDLGIBCI];
		}
		else
		{
			PFKAPGFJKHH.ANBOFIFKLFC[1] = roster.colourR;
			PFKAPGFJKHH.ANBOFIFKLFC[2] = roster.colourG;
			PFKAPGFJKHH.ANBOFIFKLFC[3] = roster.colourB;
		}
		PFKAPGFJKHH.DLJJHDHDKGC(0);
		Color val = Color.Lerp(new Color(roster.colourR, roster.colourG, roster.colourB), Color.white, 0.75f);
		Color val2 = Color.Lerp(((Graphic)gBG).color, val, 0.05f);
		MCDCDEBALPI.BBLJCJMDDLO(((Component)gBG).gameObject, val2.r, val2.g, val2.b);
		DFOGOCNBECG dFOGOCNBECG = NJBJIIIACEP.OAAMGFLINOB[1];
		if (roster.booker > 0 && Characters.profileChar[1] != roster.booker)
		{
			Characters.BHJOGCIDMII(roster.booker);
			for (int i = 1; i <= NJBJIIIACEP.NBBBLJDBLNM; i++)
			{
				dFOGOCNBECG = NJBJIIIACEP.OAAMGFLINOB[i];
				if (Characters.profileChar[i] > 0 && Characters.c[Characters.profileChar[i]].fed == Characters.fed)
				{
					dFOGOCNBECG.PCNHIIPBNEK[0].SetActive(true);
					dFOGOCNBECG.FIEMGOLBHIO = 2;
					dFOGOCNBECG.IIAHHOIOBMF(Characters.profileChar[i]);
					dFOGOCNBECG.EILHAANBNDF = dFOGOCNBECG.EMDMDLNJFKP.stance;
				}
				else
				{
					dFOGOCNBECG.PCNHIIPBNEK[0].SetActive(false);
				}
			}
			JFLEBEBCGFA.GBENKOEOEGF();
			Characters.BGGLAOEGEAH(Characters.fed, 0);
		}
		for (int j = 1; j <= NJBJIIIACEP.NBBBLJDBLNM; j++)
		{
			if (Characters.profileChar[j] > 0)
			{
				dFOGOCNBECG = NJBJIIIACEP.OAAMGFLINOB[j];
				dFOGOCNBECG.DDGDGJAKPIA = 100f;
				dFOGOCNBECG.PGJEOKAEPCL = 0;
				dFOGOCNBECG.NNNNEHCGICG();
				dFOGOCNBECG.BBICLKGGIGB();
				dFOGOCNBECG.PCNHIIPBNEK[0].transform.eulerAngles = new Vector3(8f, 345f, -2f);
			}
		}
		if (LIPNHOMGGHF.CMOMBJMMOBK > 10f && LIPNHOMGGHF.PIEMLEPEDFN == 0 && MOIHOCAMOOE.DJGFBFPPGBC == 0)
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
			LIPNHOMGGHF.PMIIOCMHEAE(1);
		}
		if (LIPNHOMGGHF.PIEMLEPEDFN >= 5)
		{
			LIPNHOMGGHF.PMIIOCMHEAE(11);
		}
	}

	private void LateUpdate()
	{
		NJBJIIIACEP.MKFMMIPFKKC();
	}
}

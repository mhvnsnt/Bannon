using UnityEngine;
using UnityEngine.UI;

public class DLNHHGFNIIG
{
	public int PLFGKLGCOMD;

	public int NNMDEFLLNBF;

	public int PGKOMOIMNJN;

	public GameObject JBCKJGIJFGK;

	public GameObject ABKOIEKKGIA;

	public GameObject NFNFIFMJMDI;

	public GameObject OHDFGLPACHP;

	public GameObject DPIEHJIEEMM;

	public Text KMCJNPILHFA;

	public Text DPMNJALKGFF;

	public float GELIHCOJHBC = 1f;

	public float MLCFBMFALNE = 1f;

	public int IFFGOGKJALJ = -1;

	public Color CDOLMHPAAHI;

	public Color PCCPBHHHAKA;

	public Color FCFHNBBJMLE;

	public Color KCMHOBNCECA;

	public float JNLAJNFCDHA;

	public float ANPLKDECJKG;

	public float DHHBOAEBAMI;

	public GameObject HAPBBGHBBJN;

	public GameObject LAMCNLNGFNC;

	public Text EJBIOAFFHJO;

	public Text JOLIHMHKPLG;

	public int AEFONPPHJGM;

	public GameObject NILJPDKKJAO;

	public Text GFIBGJJEMBJ;

	public float ELEBIHLGEEG;

	public float GHGLMKCECOI;

	public void EFJMHPGALPE(int AOBGGJFFPIC)
	{
		if (LAMCNLNGFNC != null)
		{
			LAMCNLNGFNC.SetActive(value: true);
			JOLIHMHKPLG.text = NAEEIFNFBBO.OHLEIAPHGOH("$", AOBGGJFFPIC);
			if (AOBGGJFFPIC > 0)
			{
				JOLIHMHKPLG.text = "+ " + JOLIHMHKPLG.text;
			}
			if (AOBGGJFFPIC < 0)
			{
				JOLIHMHKPLG.color = new Color(0.9f, 0.1f, 0.1f, 1f);
			}
			if (AOBGGJFFPIC > 0)
			{
				JOLIHMHKPLG.color = new Color(0.1f, 0.9f, 0.1f, 1f);
			}
		}
	}

	public void DIJBHIAAIOF(int IDHFOGNOIFC = 0)
	{
		float t = 0.1f * MBLIOKEDHHB.MCJHGEHEPMD;
		if (NNMDEFLLNBF != PGKOMOIMNJN)
		{
			t = 1f;
			Debug.Log("Changing meter" + PLFGKLGCOMD + " foc from P" + PGKOMOIMNJN + " to P" + NNMDEFLLNBF + " / " + NJBJIIIACEP.NBBBLJDBLNM);
		}
		DFOGOCNBECG dFOGOCNBECG = NJBJIIIACEP.OAAMGFLINOB[NNMDEFLLNBF];
		if (NNMDEFLLNBF > 0 && NNMDEFLLNBF <= NJBJIIIACEP.NBBBLJDBLNM)
		{
			if (NNMDEFLLNBF != PGKOMOIMNJN || IDHFOGNOIFC > 0)
			{
				JBCKJGIJFGK.SetActive(value: true);
			}
			if (LIPNHOMGGHF.CMOMBJMMOBK > 0f && NNMDEFLLNBF != PGKOMOIMNJN)
			{
				JNLAJNFCDHA = 1.1f;
			}
			if (LIPNHOMGGHF.ANFMAHGLGJN > 15 && HKJOAJOKOIJ.EOOBMIDCKIF == 1f && dFOGOCNBECG.NLOOBNDGIKO.LMADDGDMBGB == 0f && NEGAFEHECNL.LODPJDDLEKI == 0)
			{
				float num = 158f * ANPLKDECJKG * NAEEIFNFBBO.IADPBBEPJKF;
				float num2 = 30f * ANPLKDECJKG * NAEEIFNFBBO.PNHIGOBEEBB;
				if (Mathf.Abs(HKJOAJOKOIJ.GMCCPOAIBHC - JBCKJGIJFGK.transform.position.x) < num && Mathf.Abs(HKJOAJOKOIJ.MINFPCEENFN - JBCKJGIJFGK.transform.position.y) < num2)
				{
					if (FFCEGMEAIBP.LOBDMDPMFLK == 0 && PLFGKLGCOMD == 1 && NNMDEFLLNBF == NJBJIIIACEP.MLLALIOOPEP && dFOGOCNBECG.OJAJENJLBMF >= 0 && dFOGOCNBECG.LLGHFGNMCGF == 0f)
					{
						dFOGOCNBECG.LKFFMDEKFCM();
					}
					else if (FFCEGMEAIBP.LOBDMDPMFLK != 0)
					{
						if (dFOGOCNBECG.OJAJENJLBMF >= 0)
						{
							if (HKJOAJOKOIJ.GMCCPOAIBHC < JBCKJGIJFGK.transform.position.x)
							{
								dFOGOCNBECG.NLOOBNDGIKO.NPPIDJLDFEA(-1);
							}
							else
							{
								dFOGOCNBECG.NLOOBNDGIKO.NPPIDJLDFEA(0);
							}
						}
						else if (PLFGKLGCOMD > 1 && NJBJIIIACEP.DCAFAIGGFCC[1].NNMDEFLLNBF > 0)
						{
							DFOGOCNBECG dFOGOCNBECG2 = NJBJIIIACEP.OAAMGFLINOB[NJBJIIIACEP.DCAFAIGGFCC[1].NNMDEFLLNBF];
							if (dFOGOCNBECG2.OJAJENJLBMF >= 0 && dFOGOCNBECG2.NLOOBNDGIKO.FEEFDEKKMBM(NNMDEFLLNBF) > 0)
							{
								dFOGOCNBECG2.NLOOBNDGIKO.NPPIDJLDFEA(NNMDEFLLNBF);
							}
						}
					}
					JNLAJNFCDHA = 1.1f;
				}
			}
			if (JNLAJNFCDHA != ANPLKDECJKG)
			{
				JNLAJNFCDHA = NAEEIFNFBBO.IFDOICDHAFC(JNLAJNFCDHA, ANPLKDECJKG, 0.1f, 0.0025f);
			}
			if (DHHBOAEBAMI != JNLAJNFCDHA)
			{
				JBCKJGIJFGK.transform.localScale = new Vector3(JNLAJNFCDHA, JNLAJNFCDHA, JNLAJNFCDHA);
			}
			DHHBOAEBAMI = JNLAJNFCDHA;
			if (dFOGOCNBECG.OJAJENJLBMF != IFFGOGKJALJ)
			{
				MCDCDEBALPI.BKFIPJBAMEF(OHDFGLPACHP, dFOGOCNBECG.NLOOBNDGIKO);
			}
			IFFGOGKJALJ = dFOGOCNBECG.OJAJENJLBMF;
			if (NNMDEFLLNBF != PGKOMOIMNJN || IDHFOGNOIFC > 0)
			{
				KMCJNPILHFA.text = dFOGOCNBECG.EMDMDLNJFKP.name;
				float num3 = 1f;
				if (KMCJNPILHFA.text.Length > 10)
				{
					num3 = 10f / (float)KMCJNPILHFA.text.Length;
				}
				KMCJNPILHFA.fontSize = Mathf.RoundToInt(32f * num3);
			}
			float num4 = dFOGOCNBECG.HLGALFAGDGC / (float)(NAEEIFNFBBO.LPNCPCPAIAF * 5000);
			GELIHCOJHBC = NAEEIFNFBBO.IFDOICDHAFC(GELIHCOJHBC, num4, 0.1f, 0.001f);
			if (NNMDEFLLNBF != PGKOMOIMNJN || IDHFOGNOIFC > 0)
			{
				GELIHCOJHBC = num4;
			}
			ABKOIEKKGIA.transform.localScale = new Vector3(GELIHCOJHBC, 1f, 1f);
			ABKOIEKKGIA.GetComponent<RectTransform>().anchoredPosition = new Vector2(2f - GELIHCOJHBC * 2f, 0f);
			if (dFOGOCNBECG.PGJEOKAEPCL != 0)
			{
				CDOLMHPAAHI = new Color(Random.Range(0.3f, 0.6f), 0f, 0f);
			}
			else
			{
				Color color = new Color(0f, 1f, 0f);
				if (FFCEGMEAIBP.LOBDMDPMFLK == 0)
				{
					float num5 = dFOGOCNBECG.EKDEIKGDGLK();
					if (num5 < 1f)
					{
						color = Color.Lerp(color, new Color(0.8f, 0.9f, 1f), 1f - num5);
					}
					if (num5 > 1f)
					{
						color = new Color((num5 - 1f) * 3f, 2f - num5, 0f);
					}
					CDOLMHPAAHI = Color.Lerp(CDOLMHPAAHI, color, t);
				}
				else
				{
					CDOLMHPAAHI = color;
				}
			}
			if (PCCPBHHHAKA != CDOLMHPAAHI)
			{
				MCDCDEBALPI.BBLJCJMDDLO(ABKOIEKKGIA, CDOLMHPAAHI.r, CDOLMHPAAHI.g, CDOLMHPAAHI.b);
				PCCPBHHHAKA = CDOLMHPAAHI;
			}
			float num6 = dFOGOCNBECG.BBBGPIILOBB / 1000f;
			MLCFBMFALNE = NAEEIFNFBBO.IFDOICDHAFC(MLCFBMFALNE, num6, 0.1f, 0.001f);
			if (NNMDEFLLNBF != PGKOMOIMNJN || IDHFOGNOIFC > 0)
			{
				MLCFBMFALNE = num6;
			}
			NFNFIFMJMDI.transform.localScale = new Vector3(MLCFBMFALNE, 1f, 1f);
			NFNFIFMJMDI.GetComponent<RectTransform>().anchoredPosition = new Vector2(2f - MLCFBMFALNE * 2f, 0f);
			if (dFOGOCNBECG.LLGHFGNMCGF == 0f)
			{
				FCFHNBBJMLE = new Color(1f, 0.8f, 0f);
			}
			if (dFOGOCNBECG.LLGHFGNMCGF > 0f)
			{
				float num7 = Random.Range(0.6f, 1f);
				FCFHNBBJMLE = new Color(1f, num7, Random.Range(0.1f, num7));
			}
			if (dFOGOCNBECG.LLGHFGNMCGF < 0f)
			{
				FCFHNBBJMLE = new Color(Random.Range(0.6f, 1f), 0.1f, 0.1f);
			}
			if (KCMHOBNCECA != FCFHNBBJMLE)
			{
				MCDCDEBALPI.BBLJCJMDDLO(NFNFIFMJMDI, FCFHNBBJMLE.r, FCFHNBBJMLE.g, FCFHNBBJMLE.b);
				KCMHOBNCECA = FCFHNBBJMLE;
			}
			if (DPIEHJIEEMM != null)
			{
				string text = DPMNJALKGFF.text;
				if (text != "")
				{
					MCDCDEBALPI.DLIDABDNHDN(DPIEHJIEEMM, 1f, 1f, 0.1f, 0.01f);
				}
				DPMNJALKGFF.text = "";
				if (FFCEGMEAIBP.LOBDMDPMFLK != 0 && FFCEGMEAIBP.BPJFLJPKKJK >= 2 && FFCEGMEAIBP.BPJFLJPKKJK <= 3 && dFOGOCNBECG.FIEMGOLBHIO == 1)
				{
					DPMNJALKGFF.text = dFOGOCNBECG.MBJFIEPNHPP.ToString("0");
					if (FFCEGMEAIBP.OLJFOJOLLOM > 0 && dFOGOCNBECG.LBCFAJGDKJP >= 1 && dFOGOCNBECG.LBCFAJGDKJP <= 2)
					{
						DPMNJALKGFF.text = FFCEGMEAIBP.HILIBGEOOGK[dFOGOCNBECG.LBCFAJGDKJP].ToString("0");
					}
				}
				if (DPMNJALKGFF.text != text)
				{
					DPIEHJIEEMM.transform.localScale = new Vector3(0.9f, 0.9f, 0.9f);
				}
			}
			if (NILJPDKKJAO != null)
			{
				if (ELEBIHLGEEG < GHGLMKCECOI)
				{
					ELEBIHLGEEG += 0.025f * MBLIOKEDHHB.MCJHGEHEPMD;
					if (ELEBIHLGEEG >= GHGLMKCECOI)
					{
						ELEBIHLGEEG = GHGLMKCECOI;
						GHGLMKCECOI = 0f;
					}
				}
				if (ELEBIHLGEEG > GHGLMKCECOI)
				{
					ELEBIHLGEEG -= 0.025f * MBLIOKEDHHB.MCJHGEHEPMD;
					if (ELEBIHLGEEG <= 0f)
					{
						ELEBIHLGEEG = 0f;
					}
				}
				if (ELEBIHLGEEG > 0f)
				{
					NILJPDKKJAO.SetActive(value: true);
					GFIBGJJEMBJ.color = new Color(GFIBGJJEMBJ.color.r, GFIBGJJEMBJ.color.g, GFIBGJJEMBJ.color.b, ELEBIHLGEEG);
				}
				else
				{
					NILJPDKKJAO.SetActive(value: false);
				}
			}
			if (HAPBBGHBBJN != null && HAPBBGHBBJN.activeSelf)
			{
				AEFONPPHJGM = NAEEIFNFBBO.JBPKPPIDCAB(AEFONPPHJGM, Progress.bank, 0.05f, 1);
				Progress.showBank = AEFONPPHJGM;
				EJBIOAFFHJO.text = NAEEIFNFBBO.OHLEIAPHGOH("$", AEFONPPHJGM);
				if (AEFONPPHJGM < 0)
				{
					EJBIOAFFHJO.color = new Color(0.9f, 0.1f, 0.1f);
				}
				else
				{
					EJBIOAFFHJO.color = new Color(1f, 0.95f, 0.45f);
				}
				if (Progress.bankChange != 0)
				{
					JOLIHMHKPLG.color = new Color(JOLIHMHKPLG.color.r, JOLIHMHKPLG.color.g, JOLIHMHKPLG.color.b, JOLIHMHKPLG.color.a - 0.015f * MBLIOKEDHHB.MCJHGEHEPMD);
					if (JOLIHMHKPLG.color.a <= 0f)
					{
						LAMCNLNGFNC.SetActive(value: false);
						Progress.bankChange = 0;
					}
				}
			}
		}
		else if (NNMDEFLLNBF != PGKOMOIMNJN || IDHFOGNOIFC > 0)
		{
			JBCKJGIJFGK.SetActive(value: false);
		}
		PGKOMOIMNJN = NNMDEFLLNBF;
	}

	public void BFBKLJHKKGE(string GBMMFBKPPGO, Color OBFDKFIDMIL)
	{
		if (NILJPDKKJAO != null && GHGLMKCECOI == 0f)
		{
			GFIBGJJEMBJ.color = OBFDKFIDMIL;
			GFIBGJJEMBJ.text = GBMMFBKPPGO;
			ELEBIHLGEEG = 0f;
			GHGLMKCECOI = 1.2f;
		}
	}

	public void ICGNAJFLAHL(int APCLJHNGGFM, float DPBNKMPJJOJ, float NKEMECHAEEJ, float JCPCBMOMLBD)
	{
		PLFGKLGCOMD = APCLJHNGGFM;
		NNMDEFLLNBF = 0;
		PGKOMOIMNJN = NNMDEFLLNBF;
		IFFGOGKJALJ = -1;
		if (DPBNKMPJJOJ > 640f)
		{
			JBCKJGIJFGK = Object.Instantiate(MCDCDEBALPI.OIMBLKLIEIJ);
		}
		else
		{
			JBCKJGIJFGK = Object.Instantiate(MCDCDEBALPI.MHGMOCOIDDB);
		}
		JBCKJGIJFGK.name = "Meter" + PLFGKLGCOMD.ToString("00");
		NKEMECHAEEJ *= NAEEIFNFBBO.PNHIGOBEEBB / NAEEIFNFBBO.IADPBBEPJKF;
		JBCKJGIJFGK.transform.position = new Vector3(DPBNKMPJJOJ, NKEMECHAEEJ, 0f);
		ANPLKDECJKG = JCPCBMOMLBD;
		JNLAJNFCDHA = ANPLKDECJKG;
		DHHBOAEBAMI = JNLAJNFCDHA;
		JBCKJGIJFGK.transform.localScale = new Vector3(JNLAJNFCDHA, JNLAJNFCDHA, JNLAJNFCDHA);
		JBCKJGIJFGK.transform.SetParent(GameObject.Find("Display").transform, worldPositionStays: false);
		KMCJNPILHFA = JBCKJGIJFGK.transform.Find("Name").gameObject.GetComponent<Text>();
		ABKOIEKKGIA = JBCKJGIJFGK.transform.Find("Health Base/Health Meter").gameObject;
		CDOLMHPAAHI = new Color(0f, 1f, 0f);
		PCCPBHHHAKA = CDOLMHPAAHI;
		NFNFIFMJMDI = JBCKJGIJFGK.transform.Find("Spirit Base/Spirit Meter").gameObject;
		FCFHNBBJMLE = new Color(1f, 0.8f, 0f);
		KCMHOBNCECA = FCFHNBBJMLE;
		if (APCLJHNGGFM == 1 || APCLJHNGGFM == 3)
		{
			NILJPDKKJAO = JBCKJGIJFGK.transform.Find("Report").gameObject;
			GFIBGJJEMBJ = NILJPDKKJAO.GetComponent<Text>();
			NILJPDKKJAO.SetActive(value: false);
			HAPBBGHBBJN = JBCKJGIJFGK.transform.Find("Cash").gameObject;
			EJBIOAFFHJO = HAPBBGHBBJN.transform.Find("Sum").GetComponent<Text>();
			AEFONPPHJGM = Progress.showBank;
			LAMCNLNGFNC = HAPBBGHBBJN.transform.Find("Change").gameObject;
			JOLIHMHKPLG = LAMCNLNGFNC.GetComponent<Text>();
			LAMCNLNGFNC.SetActive(value: false);
			if (NAEEIFNFBBO.CBMHGKFFHJE == 1 && FFCEGMEAIBP.LOBDMDPMFLK == 0 && PLFGKLGCOMD == 1 && Progress.bankChange != 0)
			{
				EFJMHPGALPE(Progress.bankChange);
			}
			if (FFCEGMEAIBP.LOBDMDPMFLK != 0 || NAEEIFNFBBO.CBMHGKFFHJE != 1 || PLFGKLGCOMD != 1)
			{
				HAPBBGHBBJN.SetActive(value: false);
			}
		}
		DPIEHJIEEMM = JBCKJGIJFGK.transform.Find("Score").gameObject;
		DPMNJALKGFF = DPIEHJIEEMM.GetComponent<Text>();
		OHDFGLPACHP = JBCKJGIJFGK.transform.Find("Controller").gameObject;
		OHDFGLPACHP.SetActive(value: false);
		JBCKJGIJFGK.SetActive(value: false);
	}
}

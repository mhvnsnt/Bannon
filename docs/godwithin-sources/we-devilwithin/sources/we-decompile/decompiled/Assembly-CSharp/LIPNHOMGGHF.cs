using System;
using UnityEngine;
using UnityEngine.SceneManagement;
using UnityEngine.UI;

public static class LIPNHOMGGHF
{
	public static GameObject JPABICKOAEO;

	public static GameObject EBLNPCLEMLC;

	public static GameObject GIBJMFJBELJ;

	public static GameObject LLOKIKPOBON;

	public static int FAKHAFKOBPB;

	public static int ONPMBOMLHJM;

	public static int MJJOLLNDEEH;

	public static int BCKLOCJPIMD;

	public static int ANFMAHGLGJN;

	public static int ODOAPLMOJPD;

	public static int FCOBPNCBOLP;

	public static int KPGECHOBMDG;

	public static int GCJKOBOBIGA;

	public static float CMOMBJMMOBK;

	public static int HOAOLPGEBKJ;

	public static int GFCNPDNGECD;

	public static AKFIIKOMPLL[] FKANHDIMMBJ;

	public static int KJELLNJFNGO;

	public static int NNMDEFLLNBF;

	public static int PGKOMOIMNJN;

	public static int ODNKDLGIBCI = 3;

	public static int PIEMLEPEDFN;

	public static float HPHPNJIGCDC;

	public static float EODCNMAEOGE = 1f;

	public static float[] HLPGOIMPJLP;

	public static float[] MCMAABEIEOL;

	public static int OMNBAENKANN;

	public static int HBDFGHMOMKD;

	public static int FOGJEBMFLDD;

	public static int MGBOJAGOCFE;

	public static float IMBKMMOCBBF;

	public static float PNLIFOBMMGG;

	public static float JGPLEOJECIN;

	public static float NJMCKLKCCAG;

	public static int JGNMFJLONMA;

	public static int IOMOGCLAPFD;

	public static int HLFANNHGCHC;

	public static int NEKKEGMMBFB;

	public static int[] JJKLBHGFJNF;

	public static int[] ILEGPMAAJAJ;

	public static Color IMJCNOLNLPO = new Color(0.8f, 0.85f, 0.9f);

	public static Color NGEPFINNMDE = new Color(1f, 0.5f, 0.25f);

	public static Color JKBDMEOPNGL = new Color(1f, 0.3f, 0.3f);

	public static Color IBDNJCBEDMF = new Color(1f, 1f, 1f);

	public static Color DEGLGENADOK = new Color(0.8f, 0.85f, 0.9f);

	public static Color PLIABNOBFDO = new Color(1f, 0.9f, 0.1f);

	public static Color DKNOFHAFPHJ = new Color(1f, 0.9f, 0.1f);

	public static Color DDPBNKAHLFI = new Color(1f, 1f, 1f);

	public static int BLOECJMNBFB = 1;

	public static string[] PPBCJKNFNAH;

	public static int[] KOPIMDCOBOC;

	public static int[] MHKJNDKIIFB;

	public static int OIJPJHEHLCK;

	public static int HLAIPJMLBPF;

	public static int AFPFGNKKIIG;

	public static int EEIOBJNCHGN;

	public static int FDAEAPDDEHA;

	public static int ANCKPGPLICF;

	public static int GPGJCPOJCEP;

	public static float BDCAECFNCFK;

	public static float BHNAPHLDMMI;

	public static float MEIGJEIKBBN;

	public static float BNMINLJJJKE;

	public static float PAJNDLPADKA;

	public static int CHLJMEPFJOK;

	public static int OOALKMBMEJK;

	public static GLFLKKANOBF[] OJCFNIBGICE;

	public static int[] HCGENLMDGDH;

	public static int[] MGMFGCBPODA;

	public static void PCAIBGPDOFI(float CDNNGHGFALM = 1f)
	{
		if (HKJOAJOKOIJ.LMADDGDMBGB == 0f)
		{
			CHLPMKEGJBJ.DNNPEAOCDOG(CHLPMKEGJBJ.LCJFMEAFLBH, 1f, CDNNGHGFALM);
			HKJOAJOKOIJ.LMADDGDMBGB = 10f;
		}
	}

	public static int CFOIMDIGPDC(int GOOKPABIPBC)
	{
		int result = 0;
		for (int i = 0; i <= AFPFGNKKIIG; i++)
		{
			if (GOOKPABIPBC <= 0)
			{
				continue;
			}
			Character character = Characters.c[GOOKPABIPBC];
			if (FAKHAFKOBPB == 60 && CHLJMEPFJOK == 3 && OIJPJHEHLCK == 1 && character.moveAttack[HLAIPJMLBPF] == KOPIMDCOBOC[i])
			{
				result = i;
			}
			if (FAKHAFKOBPB == 60 && CHLJMEPFJOK == 3 && OIJPJHEHLCK == 2 && character.moveCrush[HLAIPJMLBPF + 1] == KOPIMDCOBOC[i])
			{
				result = i;
			}
			if (FAKHAFKOBPB == 60 && CHLJMEPFJOK == 3 && OIJPJHEHLCK == 3)
			{
				if (HLAIPJMLBPF >= 1 && HLAIPJMLBPF <= 15 && character.moveFront[HLAIPJMLBPF] == KOPIMDCOBOC[i])
				{
					result = i;
				}
				if (HLAIPJMLBPF == 16 && character.moveFront[0] == KOPIMDCOBOC[i])
				{
					result = i;
				}
			}
			if (FAKHAFKOBPB == 60 && CHLJMEPFJOK == 3 && OIJPJHEHLCK == 4)
			{
				if (HLAIPJMLBPF >= 1 && HLAIPJMLBPF <= 8 && character.moveBack[HLAIPJMLBPF] == KOPIMDCOBOC[i])
				{
					result = i;
				}
				if (HLAIPJMLBPF == 9 && character.moveBack[0] == KOPIMDCOBOC[i])
				{
					result = i;
				}
				if (HLAIPJMLBPF == 10 && character.moveFront[16] == KOPIMDCOBOC[i])
				{
					result = i;
				}
			}
			if (FAKHAFKOBPB == 60 && CHLJMEPFJOK == 3 && OIJPJHEHLCK == 5 && character.moveGround[HLAIPJMLBPF] == KOPIMDCOBOC[i])
			{
				result = i;
			}
			if (FAKHAFKOBPB == 60 && CHLJMEPFJOK == 3 && OIJPJHEHLCK == 6)
			{
				if (HLAIPJMLBPF >= 1 && HLAIPJMLBPF <= 4 && character.taunt[HLAIPJMLBPF - 1] == KOPIMDCOBOC[i])
				{
					result = i;
				}
				if (HLAIPJMLBPF == 6 && character.tauntWave == KOPIMDCOBOC[i])
				{
					result = i;
				}
			}
		}
		return result;
	}

	public static void DADOHOENFJJ()
	{
		GFCNPDNGECD = HOAOLPGEBKJ;
		if (FAKHAFKOBPB == 12)
		{
			GFCNPDNGECD += FFCEGMEAIBP.IOBFNECDOIH.size;
			if (FFCEGMEAIBP.EJBBMLKPNFK[FFCEGMEAIBP.IOBFNECDOIH.size + 1].activeSelf)
			{
				GFCNPDNGECD++;
			}
			HLPGOIMPJLP = new float[GFCNPDNGECD + 1];
			MCMAABEIEOL = new float[GFCNPDNGECD + 1];
			for (int i = 1; i <= GFCNPDNGECD; i++)
			{
				HLPGOIMPJLP[i] = FFCEGMEAIBP.EJBBMLKPNFK[i].transform.position.x;
				MCMAABEIEOL[i] = FFCEGMEAIBP.EJBBMLKPNFK[i].transform.position.y;
				if (i > FFCEGMEAIBP.IOBFNECDOIH.size)
				{
					HLPGOIMPJLP[i] = (float)Screen.width * 0.6f;
				}
			}
		}
		int num = 0;
		if (FAKHAFKOBPB == 14 && CHLJMEPFJOK == 1 && ODOAPLMOJPD == 1)
		{
			num = 1;
		}
		if (FAKHAFKOBPB == 15)
		{
			num = 1;
		}
		if (FAKHAFKOBPB == 60 && CHLJMEPFJOK == 2 && ODOAPLMOJPD >= 1 && ODOAPLMOJPD < 50)
		{
			num = 1;
		}
		if (num > 0)
		{
			GFCNPDNGECD += 3;
			HLPGOIMPJLP = new float[GFCNPDNGECD + 1];
			MCMAABEIEOL = new float[GFCNPDNGECD + 1];
			HLPGOIMPJLP[HOAOLPGEBKJ + 1] = PFKAPGFJKHH.MMONDGGIMFP[1].transform.position.x;
			MCMAABEIEOL[HOAOLPGEBKJ + 1] = PFKAPGFJKHH.MMONDGGIMFP[1].transform.position.y;
			HLPGOIMPJLP[HOAOLPGEBKJ + 2] = PFKAPGFJKHH.MMONDGGIMFP[2].transform.position.x;
			MCMAABEIEOL[HOAOLPGEBKJ + 2] = PFKAPGFJKHH.MMONDGGIMFP[2].transform.position.y;
			HLPGOIMPJLP[HOAOLPGEBKJ + 3] = PFKAPGFJKHH.MMONDGGIMFP[3].transform.position.x;
			MCMAABEIEOL[HOAOLPGEBKJ + 3] = PFKAPGFJKHH.MMONDGGIMFP[3].transform.position.y;
		}
		if (GFCNPDNGECD == HOAOLPGEBKJ)
		{
			HLPGOIMPJLP = new float[GFCNPDNGECD + 1];
			MCMAABEIEOL = new float[GFCNPDNGECD + 1];
		}
		HLPGOIMPJLP[0] = 0f;
		MCMAABEIEOL[0] = 0f;
		for (int j = 1; j <= HOAOLPGEBKJ; j++)
		{
			HLPGOIMPJLP[j] = FKANHDIMMBJ[j].NJDGEELLAKG;
			MCMAABEIEOL[j] = FKANHDIMMBJ[j].FNNBCDPJBIO;
		}
	}

	public static float KCKMGDEGENG()
	{
		float result = 1f;
		if (FAKHAFKOBPB == 50 && GCJKOBOBIGA > 0 && 1f / Time.unscaledDeltaTime > 30f)
		{
			result = 1f / Time.unscaledDeltaTime / 30f;
		}
		return result;
	}

	public static void NMGIGLPKPCM(int HOCMBPFNDGN)
	{
		Debug.Log("Entering screen " + HOCMBPFNDGN + " initiated=" + NAEEIFNFBBO.GLOMEBMODKM);
		FAKHAFKOBPB = HOCMBPFNDGN;
		ODOAPLMOJPD = 0;
		Time.timeScale = 1f;
		Application.targetFrameRate = Mathf.RoundToInt(30f * Time.timeScale);
		if (QualitySettings.vSyncCount == 1)
		{
			QualitySettings.vSyncCount = 2;
		}
		if (NAEEIFNFBBO.KOJHOLFFKFG <= 0)
		{
			NAEEIFNFBBO.NAIJHIHKJOP = 1f;
		}
		if (FAKHAFKOBPB == 50 && NAEEIFNFBBO.NAIJHIHKJOP > 2f)
		{
			MBLIOKEDHHB.MCJHGEHEPMD = 0.5f;
		}
		else
		{
			MBLIOKEDHHB.MCJHGEHEPMD = 1f;
		}
		MBLIOKEDHHB.GJGFOKOEANG = 1f / MBLIOKEDHHB.MCJHGEHEPMD;
		if (NAEEIFNFBBO.GLOMEBMODKM > 0)
		{
			NAEEIFNFBBO.LKLGAIACOLB();
		}
		KPGECHOBMDG = 0;
		CMOMBJMMOBK = 0f;
		ANFMAHGLGJN = 0;
		GCJKOBOBIGA = 0;
		HOAOLPGEBKJ = 0;
		NNMDEFLLNBF = 0;
		PIEMLEPEDFN = 0;
		MOIHOCAMOOE.DJGFBFPPGBC = 0;
		if (FAKHAFKOBPB != 11)
		{
			IOMOGCLAPFD = 0;
		}
		if (NAEEIFNFBBO.GLOMEBMODKM == 0)
		{
			NAEEIFNFBBO.HPBKLENFKBN();
		}
		JPABICKOAEO = GameObject.Find("Display");
	}

	public static void BCGNJIGEDBM()
	{
		OIJPJHEHLCK = ODOAPLMOJPD;
		HLAIPJMLBPF = NNMDEFLLNBF;
		if (FAKHAFKOBPB == 60 && CHLJMEPFJOK == 3 && OIJPJHEHLCK == 1)
		{
			if (HLAIPJMLBPF == 1)
			{
				MHKJNDKIIFB = MBLIOKEDHHB.GCPBJEDIBNK;
			}
			if (HLAIPJMLBPF == 2)
			{
				MHKJNDKIIFB = MBLIOKEDHHB.HAIJCAKKCHC;
			}
			if (HLAIPJMLBPF == 3 || HLAIPJMLBPF == 4)
			{
				MHKJNDKIIFB = MBLIOKEDHHB.OGAKLDJHEPC;
			}
			if (HLAIPJMLBPF >= 5 && HLAIPJMLBPF <= 8)
			{
				MHKJNDKIIFB = MBLIOKEDHHB.MHJOHFDJPOB;
			}
		}
		if (FAKHAFKOBPB == 60 && CHLJMEPFJOK == 3 && OIJPJHEHLCK == 2)
		{
			if (HLAIPJMLBPF == 1)
			{
				MHKJNDKIIFB = MBLIOKEDHHB.JEIGFKMCGAE;
			}
			if (HLAIPJMLBPF == 2 || HLAIPJMLBPF == 3)
			{
				MHKJNDKIIFB = MBLIOKEDHHB.EGHDPHFBFEM;
			}
			if (HLAIPJMLBPF >= 4 && HLAIPJMLBPF <= 7)
			{
				MHKJNDKIIFB = MBLIOKEDHHB.GLLHLJIPEKJ;
			}
		}
		if (FAKHAFKOBPB == 60 && CHLJMEPFJOK == 3 && OIJPJHEHLCK == 3)
		{
			if (HLAIPJMLBPF <= 13 || HLAIPJMLBPF == 16)
			{
				MHKJNDKIIFB = MBLIOKEDHHB.APGCICKNCFO;
			}
			if (HLAIPJMLBPF == 14)
			{
				MHKJNDKIIFB = MBLIOKEDHHB.HIDLIIDAPCA;
			}
			if (HLAIPJMLBPF == 15)
			{
				MHKJNDKIIFB = MBLIOKEDHHB.MJCDOBILDMI;
			}
		}
		if (FAKHAFKOBPB == 60 && CHLJMEPFJOK == 3 && OIJPJHEHLCK == 4)
		{
			if (HLAIPJMLBPF <= 6 || HLAIPJMLBPF == 9)
			{
				MHKJNDKIIFB = MBLIOKEDHHB.FJMDHGDJGMJ;
			}
			if (HLAIPJMLBPF == 7)
			{
				MHKJNDKIIFB = MBLIOKEDHHB.FDJIIEPEPNJ;
			}
			if (HLAIPJMLBPF == 8)
			{
				MHKJNDKIIFB = MBLIOKEDHHB.EJMHNJPDPDA;
			}
			if (HLAIPJMLBPF == 10)
			{
				MHKJNDKIIFB = MBLIOKEDHHB.KFKOAIOJKFH;
			}
		}
		if (FAKHAFKOBPB == 60 && CHLJMEPFJOK == 3 && OIJPJHEHLCK == 5)
		{
			if (HLAIPJMLBPF <= 3)
			{
				MHKJNDKIIFB = MBLIOKEDHHB.PLJFOJLMFNL;
			}
			else
			{
				MHKJNDKIIFB = MBLIOKEDHHB.GNKONKHDGFD;
			}
		}
		if (FAKHAFKOBPB == 60 && CHLJMEPFJOK == 3 && OIJPJHEHLCK == 6)
		{
			MHKJNDKIIFB = MBLIOKEDHHB.ABJFEMNCIMI;
		}
		PPBCJKNFNAH = new string[MHKJNDKIIFB.Length];
		AFPFGNKKIIG = PPBCJKNFNAH.Length - 1;
		for (int i = 0; i <= AFPFGNKKIIG; i++)
		{
			PPBCJKNFNAH[i] = LFEHAGOEBNK(i);
		}
		Array.Sort(PPBCJKNFNAH);
		KOPIMDCOBOC = new int[PPBCJKNFNAH.Length];
		for (int i = 0; i <= AFPFGNKKIIG; i++)
		{
			for (int j = 0; j <= AFPFGNKKIIG; j++)
			{
				if (LFEHAGOEBNK(j) == PPBCJKNFNAH[i])
				{
					KOPIMDCOBOC[i] = MHKJNDKIIFB[j];
					break;
				}
			}
		}
		EEIOBJNCHGN = CFOIMDIGPDC(Characters.edit);
		FDAEAPDDEHA = EEIOBJNCHGN;
		ODOAPLMOJPD = -1;
		ICGNAJFLAHL(AFPFGNKKIIG + 1);
		BHNAPHLDMMI = 0f;
		BNMINLJJJKE = 0f;
		if (AFPFGNKKIIG > 10 && EEIOBJNCHGN > 12)
		{
			BHNAPHLDMMI = MKLKADPALBK(EEIOBJNCHGN);
			Debug.Log("Starting list scroll at " + BHNAPHLDMMI + " from listFoc=" + EEIOBJNCHGN + " / " + AFPFGNKKIIG);
		}
		CHLPMKEGJBJ.DNNPEAOCDOG(CHLPMKEGJBJ.AOBGGJFFPIC);
	}

	public static void FIIAPDCOMBN(int EAGLGMBLBPO)
	{
		if (EAGLGMBLBPO > 0)
		{
			EBLNPCLEMLC.SetActive(value: true);
			GCJKOBOBIGA = 1;
			ODOAPLMOJPD = 0;
			ICGNAJFLAHL();
			if (FFCEGMEAIBP.LOBDMDPMFLK < 0 && NNMDEFLLNBF > 0)
			{
				NNMDEFLLNBF = HOAOLPGEBKJ;
			}
			return;
		}
		BJMGCKGNCHO bJMGCKGNCHO = HKJOAJOKOIJ.NAADDLFFIHG[HKJOAJOKOIJ.EMLDNFEIKCK];
		bJMGCKGNCHO.OHNMGDDLPIC = (int)bJMGCKGNCHO.HPOKFBBGEBG();
		if (bJMGCKGNCHO.OHNMGDDLPIC >= 1 && bJMGCKGNCHO.OHNMGDDLPIC <= 4)
		{
			bJMGCKGNCHO.IOIJFFLMBCH[bJMGCKGNCHO.OHNMGDDLPIC] = 0;
		}
		Debug.Log("Unpausing with command=" + bJMGCKGNCHO.OHNMGDDLPIC);
		GCJKOBOBIGA = 0;
		EHLDKHKMHNG();
		if (EBLNPCLEMLC != null)
		{
			EBLNPCLEMLC.SetActive(value: false);
		}
		if (HKJOAJOKOIJ.NDNHBEDJFIJ != null)
		{
			UnityEngine.Object.Destroy(HKJOAJOKOIJ.NDNHBEDJFIJ);
		}
		if (World.gMap != null && World.gMap[0] != null)
		{
			UnityEngine.Object.Destroy(World.gMap[0]);
		}
		ANFMAHGLGJN = 2;
	}

	public static void LODNAHGPBED(int EEMBLBBIOJE = 1)
	{
		GIBJMFJBELJ = GameObject.Find("Back Arrow");
		if (!(GIBJMFJBELJ != null))
		{
			return;
		}
		if (EEMBLBBIOJE != 0)
		{
			if (NAEEIFNFBBO.DOFPCPKMACA < 1f)
			{
				MCDCDEBALPI.AOBLBLNCFMM(GIBJMFJBELJ, 1f, (NAEEIFNFBBO.DOFPCPKMACA + 1f) / 2f);
			}
			if (NAEEIFNFBBO.DOFPCPKMACA > 1f)
			{
				MCDCDEBALPI.AOBLBLNCFMM(GIBJMFJBELJ, 1f, NAEEIFNFBBO.DOFPCPKMACA);
			}
		}
		LLOKIKPOBON = GIBJMFJBELJ.transform.Find("Prompt").gameObject;
		if (LLOKIKPOBON != null)
		{
			if (HKJOAJOKOIJ.OKJGPLCBHEO == 2)
			{
				LLOKIKPOBON.transform.eulerAngles = new Vector3(0f, 0f, 270f);
			}
			if (JAKMHECDDBI() == 0 || NAEEIFNFBBO.JAGLANAHLMB == 0)
			{
				LLOKIKPOBON.SetActive(value: false);
			}
		}
	}

	public static void BBICLKGGIGB()
	{
		for (KJELLNJFNGO = 1; KJELLNJFNGO <= HOAOLPGEBKJ; KJELLNJFNGO++)
		{
			FKANHDIMMBJ[KJELLNJFNGO].DIJBHIAAIOF();
		}
		if (HPHPNJIGCDC == 0f)
		{
			EODCNMAEOGE = Mathf.MoveTowards(EODCNMAEOGE, 0.25f, 0.05f * (1f / KCKMGDEGENG()));
		}
		else
		{
			EODCNMAEOGE = Mathf.MoveTowards(EODCNMAEOGE, 1f, 0.025f * (1f / KCKMGDEGENG()));
		}
		PGKOMOIMNJN = NNMDEFLLNBF;
		HPHPNJIGCDC = 0f;
	}

	public static string LFEHAGOEBNK(int KJELLNJFNGO)
	{
		string result = "Option " + KJELLNJFNGO;
		if (FAKHAFKOBPB == 60)
		{
			result = ((CHLJMEPFJOK != 3 || OIJPJHEHLCK != 6) ? MBLIOKEDHHB.DDIJBPJLEBF(MHKJNDKIIFB[KJELLNJFNGO]) : MBLIOKEDHHB.LHFJJPOPIAA[MHKJNDKIIFB[KJELLNJFNGO]].CMECDGMCMLC);
		}
		return result;
	}

	public static void AHPLGEEOJEF()
	{
		GameObject.Find("Tabs").transform.SetAsLastSibling();
		for (int i = 0; i <= OOALKMBMEJK; i++)
		{
			if (i == CHLJMEPFJOK)
			{
				OJCFNIBGICE[i].GGMBIAAEMKO.transform.SetAsLastSibling();
			}
			else
			{
				OJCFNIBGICE[i].GGMBIAAEMKO.transform.SetAsFirstSibling();
			}
		}
	}

	public static void DHPBOGEBFKG()
	{
		BJMGCKGNCHO bJMGCKGNCHO = HKJOAJOKOIJ.NAADDLFFIHG[HKJOAJOKOIJ.EMLDNFEIKCK];
		Roster roster = Characters.fedData[Characters.fed];
		if (NNMDEFLLNBF > 0 && bJMGCKGNCHO.IOIJFFLMBCH[2] + bJMGCKGNCHO.IOIJFFLMBCH[3] + bJMGCKGNCHO.IOIJFFLMBCH[4] > 0 && bJMGCKGNCHO.PBCGIACDENG() == 0)
		{
			MGBOJAGOCFE++;
		}
		else
		{
			if (NNMDEFLLNBF > 0 && MGBOJAGOCFE > 0 && MGBOJAGOCFE <= 15)
			{
				PIEMLEPEDFN = 1;
			}
			MGBOJAGOCFE = 0;
		}
		if (HKJOAJOKOIJ.EOOBMIDCKIF <= 0f && bJMGCKGNCHO.IOIJFFLMBCH[2] + bJMGCKGNCHO.IOIJFFLMBCH[3] + bJMGCKGNCHO.IOIJFFLMBCH[4] == 0)
		{
			if (HOAOLPGEBKJ > 0 && OMNBAENKANN > 0)
			{
				if (NNMDEFLLNBF > 0 && NNMDEFLLNBF != OMNBAENKANN)
				{
					CHLPMKEGJBJ.DNNPEAOCDOG(CHLPMKEGJBJ.IKONDJPBOGP[NAEEIFNFBBO.PMEEFNOLAGF(1, 4)], 1f, 0.5f);
					int num = roster.DGFCCGOPALO(JJKLBHGFJNF[NNMDEFLLNBF]);
					int num2 = roster.DGFCCGOPALO(JJKLBHGFJNF[OMNBAENKANN]);
					JJKLBHGFJNF[0] = JJKLBHGFJNF[NNMDEFLLNBF];
					JJKLBHGFJNF[NNMDEFLLNBF] = JJKLBHGFJNF[OMNBAENKANN];
					JJKLBHGFJNF[OMNBAENKANN] = JJKLBHGFJNF[0];
					roster.roster[0] = roster.roster[num];
					roster.roster[num] = roster.roster[num2];
					roster.roster[num2] = roster.roster[0];
					FKANHDIMMBJ[NNMDEFLLNBF].INCMCAGJLPE(JJKLBHGFJNF[NNMDEFLLNBF]);
					FKANHDIMMBJ[OMNBAENKANN].INCMCAGJLPE(JJKLBHGFJNF[OMNBAENKANN]);
					int aHBNKMMMGFI = FKANHDIMMBJ[NNMDEFLLNBF].AHBNKMMMGFI;
					FKANHDIMMBJ[NNMDEFLLNBF].AHBNKMMMGFI = FKANHDIMMBJ[OMNBAENKANN].AHBNKMMMGFI;
					FKANHDIMMBJ[OMNBAENKANN].AHBNKMMMGFI = aHBNKMMMGFI;
					if (NAEEIFNFBBO.CBMHGKFFHJE == 0)
					{
						GLPGLJAJJOP.CIANHEGIANJ = 1;
					}
				}
				else
				{
					int num3 = 0;
					if (IMBKMMOCBBF < (float)Screen.width * 0.5f && PNLIFOBMMGG > (float)Screen.height * 0.7f)
					{
						num3 = 1;
					}
					if (IMBKMMOCBBF < 0f || IMBKMMOCBBF > (float)Screen.width || PNLIFOBMMGG < 0f)
					{
						num3 = 1;
					}
					if (NAEEIFNFBBO.CBMHGKFFHJE == 0 && BCKLOCJPIMD == 1 && num3 > 0 && Progress.charUnlock[JJKLBHGFJNF[OMNBAENKANN]] > 0)
					{
						CHLPMKEGJBJ.DNNPEAOCDOG(CHLPMKEGJBJ.IKONDJPBOGP[1], 1f);
						Characters.c[JJKLBHGFJNF[OMNBAENKANN]].AAEMIGJFEAI();
						OMNBAENKANN = 0;
						ICGNAJFLAHL();
					}
					if (NAEEIFNFBBO.CBMHGKFFHJE == 2 && BCKLOCJPIMD == 6 && Characters.fed == Progress.fed && JJKLBHGFJNF[OMNBAENKANN] != Characters.star && num3 > 0)
					{
						CHLPMKEGJBJ.DNNPEAOCDOG(CHLPMKEGJBJ.IKONDJPBOGP[5]);
						NEGAFEHECNL.FEAIGHFCIBK = JJKLBHGFJNF[OMNBAENKANN];
						NEGAFEHECNL.DHAKKDKJGCE = 3;
						if (Characters.c[NEGAFEHECNL.FEAIGHFCIBK].clause == 2)
						{
							NEGAFEHECNL.GOEACIHJCCJ = 1591;
						}
						else
						{
							NEGAFEHECNL.GOEACIHJCCJ = 1591;
						}
						PMIIOCMHEAE(70);
					}
					CHLPMKEGJBJ.DNNPEAOCDOG(CHLPMKEGJBJ.ONLPNAANOAH, 1f);
				}
				if (FAKHAFKOBPB == 11 && OMNBAENKANN > 0 && OMNBAENKANN <= HOAOLPGEBKJ)
				{
					FKANHDIMMBJ[OMNBAENKANN].JGHBIPNIHBK.transform.position = new Vector3(FKANHDIMMBJ[OMNBAENKANN].NJDGEELLAKG, FKANHDIMMBJ[OMNBAENKANN].FNNBCDPJBIO, 0f);
				}
				HKJOAJOKOIJ.LCLCEGBHGAL = 0f;
			}
			OMNBAENKANN = 0;
			FOGJEBMFLDD = 0;
		}
		else if (OMNBAENKANN > 0)
		{
			FOGJEBMFLDD++;
		}
		if (HOAOLPGEBKJ > 0 && NNMDEFLLNBF > 0 && OMNBAENKANN == 0 && PIEMLEPEDFN == 0)
		{
			if (HKJOAJOKOIJ.EOOBMIDCKIF > 1f && FKANHDIMMBJ[NNMDEFLLNBF].GBLDMIAPNEP(HKJOAJOKOIJ.OLGCBGHOKDA, HKJOAJOKOIJ.NAHLPJKCPAO, 10f) == 0)
			{
				HKJOAJOKOIJ.EOOBMIDCKIF = 1f;
			}
			if (HKJOAJOKOIJ.EOOBMIDCKIF > 15f || MGBOJAGOCFE > 15)
			{
				CHLPMKEGJBJ.DNNPEAOCDOG(CHLPMKEGJBJ.DOIEFBGOCPA);
				OMNBAENKANN = NNMDEFLLNBF;
				FOGJEBMFLDD = 0;
				IMBKMMOCBBF = FKANHDIMMBJ[NNMDEFLLNBF].NJDGEELLAKG + 10f;
				PNLIFOBMMGG = FKANHDIMMBJ[NNMDEFLLNBF].FNNBCDPJBIO + 5f;
			}
		}
		if (OMNBAENKANN <= 0)
		{
			return;
		}
		if (HKJOAJOKOIJ.EOOBMIDCKIF > 0f)
		{
			IMBKMMOCBBF = HKJOAJOKOIJ.GMCCPOAIBHC;
			PNLIFOBMMGG = HKJOAJOKOIJ.MINFPCEENFN;
		}
		else
		{
			IMBKMMOCBBF += bJMGCKGNCHO.IMBKMMOCBBF * (NAEEIFNFBBO.IADPBBEPJKF * 25f);
			PNLIFOBMMGG += bJMGCKGNCHO.PNLIFOBMMGG * (NAEEIFNFBBO.PNHIGOBEEBB * 25f);
		}
		NNMDEFLLNBF = OMNBAENKANN;
		for (int i = 1; i <= HOAOLPGEBKJ; i++)
		{
			float num4 = 110f * FKANHDIMMBJ[i].DDLDBDJEPJA * NAEEIFNFBBO.IADPBBEPJKF;
			float num5 = 25f * FKANHDIMMBJ[i].CAILAODIPDO * NAEEIFNFBBO.PNHIGOBEEBB;
			if (Mathf.Abs(IMBKMMOCBBF - FKANHDIMMBJ[i].NJDGEELLAKG) <= num4 * 1.5f && Mathf.Abs(PNLIFOBMMGG - FKANHDIMMBJ[i].FNNBCDPJBIO) <= num5 * 1.5f && i != OMNBAENKANN)
			{
				NNMDEFLLNBF = i;
			}
		}
	}

	public static void OPPFJDEMLAP(int PHJAJCHPFIM)
	{
		while (PHJAJCHPFIM > 0 && OJCFNIBGICE[PHJAJCHPFIM].AHBNKMMMGFI == 0)
		{
			PHJAJCHPFIM--;
		}
		if (FAKHAFKOBPB == 14 && CHLJMEPFJOK == 5 && PHJAJCHPFIM == 5 && HKJOAJOKOIJ.EOOBMIDCKIF == 1f && PIEMLEPEDFN == 0 && NJBJIIIACEP.GJAANEOHMHG() > 0)
		{
			OJCFNIBGICE[CHLJMEPFJOK].FHOEKMHCCEM.text = "Watch";
			CHLPMKEGJBJ.DNNPEAOCDOG(CHLPMKEGJBJ.IKONDJPBOGP[5], 1f);
			PIEMLEPEDFN = 1;
			Debug.Log("Watching match with " + NJBJIIIACEP.GJAANEOHMHG() + " active");
		}
		if (PIEMLEPEDFN != 0)
		{
			return;
		}
		if (FAKHAFKOBPB == 60 && BCKLOCJPIMD == 3 && PHJAJCHPFIM == 0)
		{
			CHLPMKEGJBJ.DNNPEAOCDOG(CHLPMKEGJBJ.PAJJMPLBDPL, 1f);
		}
		else if (PHJAJCHPFIM == 0 || (CHLJMEPFJOK == PHJAJCHPFIM && ODOAPLMOJPD != HCGENLMDGDH[CHLJMEPFJOK]))
		{
			CHLPMKEGJBJ.DNNPEAOCDOG(CHLPMKEGJBJ.AKLKPBJBEBK);
		}
		else
		{
			CHLPMKEGJBJ.DNNPEAOCDOG(CHLPMKEGJBJ.AOBGGJFFPIC);
		}
		HKJOAJOKOIJ.LMADDGDMBGB = 8f;
		if (CHLJMEPFJOK != PHJAJCHPFIM)
		{
			if (ODOAPLMOJPD == HCGENLMDGDH[CHLJMEPFJOK])
			{
				MGMFGCBPODA[CHLJMEPFJOK] = NNMDEFLLNBF;
			}
			if (FAKHAFKOBPB == 60)
			{
				MGMFGCBPODA[2] = 6 + NJBJIIIACEP.OAAMGFLINOB[1].OEGJEBDBGJA.id;
			}
		}
		CHLJMEPFJOK = PHJAJCHPFIM;
		if (CHLJMEPFJOK < 0)
		{
			CHLJMEPFJOK = 0;
		}
		if (CHLJMEPFJOK > OOALKMBMEJK)
		{
			CHLJMEPFJOK = OOALKMBMEJK;
		}
		KPLDCACEOPI();
		if (CHLJMEPFJOK == 0)
		{
			PIEMLEPEDFN = -1;
		}
		if (CHLJMEPFJOK > 0 && PIEMLEPEDFN == 0)
		{
			ODOAPLMOJPD = HCGENLMDGDH[CHLJMEPFJOK];
			ICGNAJFLAHL();
			if (MGMFGCBPODA[CHLJMEPFJOK] > 0 && MGMFGCBPODA[CHLJMEPFJOK] <= HOAOLPGEBKJ)
			{
				NNMDEFLLNBF = MGMFGCBPODA[CHLJMEPFJOK];
			}
		}
		PGKOMOIMNJN = NNMDEFLLNBF;
		MOIHOCAMOOE.GAHGPNAADHF = 0;
	}

	public static void JCHEJAJJCMJ(float JADDGDGNJEE, float MHEBLIIFIFH)
	{
		if (GFCNPDNGECD > 0 && (Mathf.Abs(JADDGDGNJEE) > 0.25f || Mathf.Abs(MHEBLIIFIFH) > 0.25f) && HKJOAJOKOIJ.LMADDGDMBGB == 0f && MOIHOCAMOOE.DJGFBFPPGBC == 0)
		{
			int num = 0;
			if (ODOAPLMOJPD == -1)
			{
				num = 1;
			}
			if (num > 0)
			{
				if (MHEBLIIFIFH > 0f)
				{
					NNMDEFLLNBF--;
				}
				if (MHEBLIIFIFH < 0f)
				{
					NNMDEFLLNBF++;
				}
				if (NNMDEFLLNBF < 1)
				{
					NNMDEFLLNBF = 1;
				}
				if (NNMDEFLLNBF > GFCNPDNGECD)
				{
					NNMDEFLLNBF = GFCNPDNGECD;
				}
			}
			else
			{
				int num2 = 0;
				float num3 = 0f;
				float num4 = 9999f;
				float num5 = HLPGOIMPJLP[NNMDEFLLNBF];
				float num6 = MCMAABEIEOL[NNMDEFLLNBF];
				float current = Mathf.Atan2(JADDGDGNJEE, MHEBLIIFIFH) * 57.29578f;
				Debug.Log("searchAngle=" + current + " from stick = " + JADDGDGNJEE + " x " + MHEBLIIFIFH);
				for (int i = 1; i <= GFCNPDNGECD; i++)
				{
					int num7 = 1;
					if (i >= 1 && i <= HOAOLPGEBKJ && FKANHDIMMBJ[i].AHBNKMMMGFI < 0)
					{
						num7 = 0;
					}
					if (num7 <= 0 || i == NNMDEFLLNBF)
					{
						continue;
					}
					float target = NAEEIFNFBBO.IBHAGKMAKLE(num5, num6, HLPGOIMPJLP[i], MCMAABEIEOL[i]);
					float num8 = Mathf.Abs(Mathf.DeltaAngle(current, target));
					Debug.Log("Angle from option" + NNMDEFLLNBF + " to option" + i + " = " + target + " delta=" + num8);
					if (num8 < 80f)
					{
						float num9 = Mathf.Abs(num5 + JADDGDGNJEE * 100f - HLPGOIMPJLP[i]) * ((1.2f - Mathf.Abs(JADDGDGNJEE)) / 2f);
						float num10 = Mathf.Abs(num6 + MHEBLIIFIFH * 50f - MCMAABEIEOL[i]) * ((1.5f - Mathf.Abs(MHEBLIIFIFH)) * 2f);
						num3 = Mathf.Max(num9, num10);
						num3 += (num9 + num10) / 2f;
						num3 += num8;
						Debug.Log("Distance from option" + NNMDEFLLNBF + " to option" + i + " = " + num9 + " x " + num10 + " = " + num3);
						if (num3 < num4)
						{
							num2 = i;
							num4 = num3;
						}
					}
				}
				if (FAKHAFKOBPB == 12)
				{
					if ((NNMDEFLLNBF == 1 && num2 >= 4 && num2 <= 6) || (NNMDEFLLNBF >= 4 && NNMDEFLLNBF <= 6 && num2 == 1))
					{
						num2 = ((!(JADDGDGNJEE < 0f)) ? 3 : 2);
					}
					if (NNMDEFLLNBF > FFCEGMEAIBP.IOBFNECDOIH.size)
					{
						num2 = ((MHEBLIIFIFH <= 0f) ? 1 : 0);
					}
				}
				if (FAKHAFKOBPB == 15)
				{
					if ((NNMDEFLLNBF == 6 && JADDGDGNJEE > 0f) || (NNMDEFLLNBF == 2 && JADDGDGNJEE < 0f))
					{
						num2 = HOAOLPGEBKJ + 1;
					}
					if ((NNMDEFLLNBF >= 8 && NNMDEFLLNBF <= 9 && JADDGDGNJEE > 0f && MHEBLIIFIFH >= 0f) || (NNMDEFLLNBF == 4 && JADDGDGNJEE < 0f && MHEBLIIFIFH >= 0f))
					{
						num2 = HOAOLPGEBKJ + 3;
					}
					if (NNMDEFLLNBF == 5 && JADDGDGNJEE < 0f && MHEBLIIFIFH <= 0f)
					{
						num2 = 1;
					}
					if (NNMDEFLLNBF == HOAOLPGEBKJ + 1 && JADDGDGNJEE > 0f && MHEBLIIFIFH >= 0f)
					{
						num2 = 2;
					}
				}
				if (FAKHAFKOBPB == 50 && ODOAPLMOJPD == 1)
				{
					if ((NNMDEFLLNBF == 1 || NNMDEFLLNBF == 7) && MHEBLIIFIFH < 0f)
					{
						num2 = 2;
					}
					if (NNMDEFLLNBF >= 3 && NNMDEFLLNBF <= 4 && MHEBLIIFIFH > 0f)
					{
						num2 = 2;
					}
				}
				if (num2 > 0)
				{
					NNMDEFLLNBF = num2;
				}
			}
		}
		if (NNMDEFLLNBF != PGKOMOIMNJN)
		{
			HKJOAJOKOIJ.LMADDGDMBGB = 6f;
			if (Mathf.Abs(JADDGDGNJEE) + Mathf.Abs(MHEBLIIFIFH) == 1f || Mathf.Abs(JADDGDGNJEE) + Mathf.Abs(MHEBLIIFIFH) == 2f)
			{
				HKJOAJOKOIJ.LMADDGDMBGB = 6f;
			}
			if (ODOAPLMOJPD < 0)
			{
				HKJOAJOKOIJ.LMADDGDMBGB = 4f;
				HKJOAJOKOIJ.LMADDGDMBGB *= 1f - HKJOAJOKOIJ.EODCNMAEOGE;
			}
			if (ODOAPLMOJPD < 0)
			{
				EEIOBJNCHGN = NNMDEFLLNBF - 1;
			}
		}
		if (Mathf.Abs(MHEBLIIFIFH) >= 0.5f)
		{
			if (HKJOAJOKOIJ.EODCNMAEOGE < 0.75f)
			{
				HKJOAJOKOIJ.EODCNMAEOGE += 0.025f;
			}
		}
		else
		{
			HKJOAJOKOIJ.EODCNMAEOGE = 0f;
		}
	}

	public static void MOKABGFFGLC()
	{
		if (NAEEIFNFBBO.DOFPCPKMACA < 1f)
		{
			GameObject gameObject = GameObject.Find("Logo");
			gameObject.transform.localScale *= NAEEIFNFBBO.DOFPCPKMACA;
			gameObject.transform.localPosition = new Vector3(gameObject.transform.localPosition.x, gameObject.transform.localPosition.y * NAEEIFNFBBO.DOFPCPKMACA, 1f);
		}
		string text = "v" + NAEEIFNFBBO.KJBJNGEKOGB;
		if (NAEEIFNFBBO.KOJHOLFFKFG <= 0 && NAEEIFNFBBO.EKFJCKLKELN == 1)
		{
			text = "DEMO";
		}
		GameObject.Find("Version").GetComponent<Text>().text = text;
		if (LPCGIBCKCLO.NOGFHHECJBM <= 0f)
		{
			GameObject.Find("Version").GetComponent<Text>().text = LPCGIBCKCLO.GLOMEBMODKM.ToString();
		}
	}

	public static float MKLKADPALBK(int NDKFBMPJOFL)
	{
		return (float)(NDKFBMPJOFL * 50 - 300) * NAEEIFNFBBO.PNHIGOBEEBB;
	}

	public static void GPBLLAFNAFC(GameObject APKBPDHAJDL)
	{
		if (NAEEIFNFBBO.JAGLANAHLMB > 0 && HKJOAJOKOIJ.NAADDLFFIHG[HKJOAJOKOIJ.EMLDNFEIKCK].BPJFLJPKKJK >= 11 && HKJOAJOKOIJ.NAADDLFFIHG[HKJOAJOKOIJ.EMLDNFEIKCK].BPJFLJPKKJK <= 12)
		{
			APKBPDHAJDL.transform.Find("Left").gameObject.GetComponent<Image>().sprite = MCDCDEBALPI.CLNPBCHLEDE;
			APKBPDHAJDL.transform.Find("Right").gameObject.GetComponent<Image>().sprite = MCDCDEBALPI.EBAIPFKGNAH;
		}
	}

	public static void KCDNPKLAIEC()
	{
		if (!(CMOMBJMMOBK > 10f) || PIEMLEPEDFN != 0 || MOIHOCAMOOE.DJGFBFPPGBC != 0)
		{
			return;
		}
		if (HKJOAJOKOIJ.EOOBMIDCKIF == 1f)
		{
			float num = 126f;
			if (OOALKMBMEJK == 5)
			{
				num = 105f;
			}
			for (int i = 0; i <= OOALKMBMEJK; i++)
			{
				if (Mathf.Abs(OJCFNIBGICE[i].GGMBIAAEMKO.transform.position.x - HKJOAJOKOIJ.GMCCPOAIBHC) < num * NAEEIFNFBBO.IADPBBEPJKF && PIEMLEPEDFN == 0 && Mathf.Abs(OJCFNIBGICE[i].GGMBIAAEMKO.transform.position.y - HKJOAJOKOIJ.MINFPCEENFN) < 45f * NAEEIFNFBBO.PNHIGOBEEBB && (CHLJMEPFJOK != i || HKJOAJOKOIJ.LMADDGDMBGB == 0f))
				{
					if (OJCFNIBGICE[i].AHBNKMMMGFI > 0)
					{
						OPPFJDEMLAP(i);
					}
					else if (HKJOAJOKOIJ.LMADDGDMBGB == 0f)
					{
						CHLPMKEGJBJ.DNNPEAOCDOG(CHLPMKEGJBJ.LCJFMEAFLBH, 1f);
						HKJOAJOKOIJ.LMADDGDMBGB = 10f;
					}
				}
			}
		}
		BJMGCKGNCHO bJMGCKGNCHO = HKJOAJOKOIJ.NAADDLFFIHG[HKJOAJOKOIJ.EMLDNFEIKCK];
		if (bJMGCKGNCHO.BPJFLJPKKJK >= 2 && HKJOAJOKOIJ.LMADDGDMBGB == 0f)
		{
			if (CHLJMEPFJOK > 0 && ODOAPLMOJPD == HCGENLMDGDH[CHLJMEPFJOK] && (FAKHAFKOBPB != 14 || CHLJMEPFJOK <= 2) && bJMGCKGNCHO.PBCGIACDENG() > 0 && PIEMLEPEDFN == 0)
			{
				OPPFJDEMLAP(0);
			}
			if (CHLJMEPFJOK > 0 && ODOAPLMOJPD != HCGENLMDGDH[CHLJMEPFJOK] && bJMGCKGNCHO.PBCGIACDENG() > 0)
			{
				if (ODOAPLMOJPD == -1)
				{
					CHLPMKEGJBJ.DNNPEAOCDOG(CHLPMKEGJBJ.AKLKPBJBEBK);
					HKJOAJOKOIJ.LMADDGDMBGB = 10f;
					ODOAPLMOJPD = OIJPJHEHLCK;
					ICGNAJFLAHL();
					NNMDEFLLNBF = HLAIPJMLBPF;
					PGKOMOIMNJN = NNMDEFLLNBF;
				}
				else if (FAKHAFKOBPB == 60 && CHLJMEPFJOK == 2 && ODOAPLMOJPD >= 1 && ODOAPLMOJPD < 50)
				{
					CHLPMKEGJBJ.DNNPEAOCDOG(CHLPMKEGJBJ.AKLKPBJBEBK);
					HKJOAJOKOIJ.LMADDGDMBGB = 10f;
					ODOAPLMOJPD = 50;
					ICGNAJFLAHL();
					if (MGMFGCBPODA[CHLJMEPFJOK] > 0)
					{
						NNMDEFLLNBF = MGMFGCBPODA[CHLJMEPFJOK];
					}
					MGMFGCBPODA[CHLJMEPFJOK] = 6 + NJBJIIIACEP.OAAMGFLINOB[1].OEGJEBDBGJA.id;
				}
				else
				{
					OPPFJDEMLAP(CHLJMEPFJOK);
				}
			}
			else
			{
				if (bJMGCKGNCHO.FHBEOIPFFDA > 0 && CHLJMEPFJOK > 0)
				{
					OPPFJDEMLAP(CHLJMEPFJOK - 1);
				}
				if (bJMGCKGNCHO.OHEIJEDGKLJ > 0 && CHLJMEPFJOK < OOALKMBMEJK)
				{
					OPPFJDEMLAP(CHLJMEPFJOK + 1);
				}
			}
		}
		if (Input.GetKeyDown(KeyCode.Escape))
		{
			OPPFJDEMLAP(0);
		}
	}

	public static void OGOMMBJBBDB()
	{
		GPGJCPOJCEP = 0;
		for (int i = 1; i <= HOAOLPGEBKJ; i++)
		{
			if (FKANHDIMMBJ[i].CLMDCNDEBGD != 0f)
			{
				if (HKJOAJOKOIJ.EOOBMIDCKIF == 0f)
				{
					GPGJCPOJCEP = i;
				}
				if (HKJOAJOKOIJ.EOOBMIDCKIF == 1f && EEIOBJNCHGN == NNMDEFLLNBF - 1)
				{
					ANCKPGPLICF = i;
				}
				EEIOBJNCHGN = NNMDEFLLNBF - 1;
			}
		}
		if (HKJOAJOKOIJ.EOOBMIDCKIF < 0f)
		{
			Debug.Log("Mouse released at click=" + HKJOAJOKOIJ.EOOBMIDCKIF + " tapStart=" + ANCKPGPLICF + " tapEnd=" + GPGJCPOJCEP + " foc=" + NNMDEFLLNBF);
		}
		if (HKJOAJOKOIJ.EOOBMIDCKIF < 0f && HKJOAJOKOIJ.EOOBMIDCKIF >= -15f && ANCKPGPLICF > 0 && NNMDEFLLNBF == ANCKPGPLICF)
		{
			GPGJCPOJCEP = NNMDEFLLNBF;
		}
		if (GPGJCPOJCEP == NNMDEFLLNBF)
		{
			CHLPMKEGJBJ.DNNPEAOCDOG(CHLPMKEGJBJ.AOBGGJFFPIC);
			EEIPIFGEDNP(Characters.edit);
			ODOAPLMOJPD = OIJPJHEHLCK;
			ICGNAJFLAHL();
			NNMDEFLLNBF = HLAIPJMLBPF;
			PGKOMOIMNJN = NNMDEFLLNBF;
		}
		if (HKJOAJOKOIJ.EOOBMIDCKIF > 1f && HKJOAJOKOIJ.OLGCBGHOKDA > (float)Screen.width * 0.6f && HKJOAJOKOIJ.NAHLPJKCPAO < (float)Screen.height * 0.9f)
		{
			BNMINLJJJKE = (HKJOAJOKOIJ.MINFPCEENFN - HKJOAJOKOIJ.HCGLOIAMCKL) / NAEEIFNFBBO.PNHIGOBEEBB;
			PAJNDLPADKA = 100f;
		}
		else
		{
			if (PAJNDLPADKA > 0f)
			{
				PAJNDLPADKA -= 1f;
			}
			if (NNMDEFLLNBF > 0 && AFPFGNKKIIG > 12 && HKJOAJOKOIJ.EOOBMIDCKIF == 0f && PAJNDLPADKA < 20f)
			{
				if (FKANHDIMMBJ[NNMDEFLLNBF].FNNBCDPJBIO + BHNAPHLDMMI > 530f * NAEEIFNFBBO.PNHIGOBEEBB)
				{
					BNMINLJJJKE = 0f - (10f - PAJNDLPADKA / 2f);
					BNMINLJJJKE *= NAEEIFNFBBO.PNHIGOBEEBB;
					if (PAJNDLPADKA == 0f && FKANHDIMMBJ[NNMDEFLLNBF].FNNBCDPJBIO + BHNAPHLDMMI > 620f * NAEEIFNFBBO.PNHIGOBEEBB)
					{
						BNMINLJJJKE = (MKLKADPALBK(NNMDEFLLNBF) - BHNAPHLDMMI) / 10f;
					}
				}
				if (FKANHDIMMBJ[NNMDEFLLNBF].FNNBCDPJBIO + BHNAPHLDMMI < 140f * NAEEIFNFBBO.PNHIGOBEEBB)
				{
					BNMINLJJJKE = 10f - PAJNDLPADKA / 2f;
					BNMINLJJJKE *= NAEEIFNFBBO.PNHIGOBEEBB;
					if (PAJNDLPADKA == 0f && FKANHDIMMBJ[NNMDEFLLNBF].FNNBCDPJBIO + BHNAPHLDMMI < 50f * NAEEIFNFBBO.PNHIGOBEEBB)
					{
						BNMINLJJJKE = (MKLKADPALBK(NNMDEFLLNBF) - BHNAPHLDMMI) / 10f;
					}
				}
			}
		}
		BHNAPHLDMMI += BNMINLJJJKE;
		float num = 0f;
		if (AFPFGNKKIIG > 10)
		{
			num = (float)(AFPFGNKKIIG - 10) * (50f * NAEEIFNFBBO.PNHIGOBEEBB);
		}
		if (BHNAPHLDMMI > num)
		{
			BHNAPHLDMMI = num;
		}
		if (BHNAPHLDMMI < 0f)
		{
			BHNAPHLDMMI = 0f;
		}
		BNMINLJJJKE = NAEEIFNFBBO.IFDOICDHAFC(BNMINLJJJKE, 0f, 0.05f, 0.001f);
	}

	public static void PMIIOCMHEAE(int KBEAJEIMNMI)
	{
		Debug.Log("Changing to screen " + KBEAJEIMNMI + " with saveRequest=" + GLPGLJAJJOP.CIANHEGIANJ + " news=" + IMNHOCBFGHJ.FCOBPNCBOLP);
		Debug.Log("Music vol = " + CHLPMKEGJBJ.OGCBMJIIKPP.volume + " at start");
		if (FAKHAFKOBPB != 90)
		{
			ONPMBOMLHJM = FAKHAFKOBPB;
		}
		FAKHAFKOBPB = KBEAJEIMNMI;
		if (NAEEIFNFBBO.CBMHGKFFHJE == 1 && FAKHAFKOBPB == 25 && (Progress.fed >= Characters.school || Progress.show[Progress.date] <= 0))
		{
			Characters.CPKGFHMGIKA();
			FAKHAFKOBPB = 22;
		}
		if (NAEEIFNFBBO.CBMHGKFFHJE == 1 && NAEEIFNFBBO.EPNLHPHFEOB > 0 && Progress.progress > 10 && Progress.progress < 13 && FAKHAFKOBPB == 23)
		{
			GLPGLJAJJOP.CIANHEGIANJ = -1;
			FFCEGMEAIBP.LOBDMDPMFLK = 0;
			FAKHAFKOBPB = 50;
		}
		if (NAEEIFNFBBO.NFDLLJCEGMO > 0 && GLPGLJAJJOP.CIANHEGIANJ > 0 && (FAKHAFKOBPB == 1 || FAKHAFKOBPB == 12 || FAKHAFKOBPB == 20 || (FAKHAFKOBPB == 11 && GLPGLJAJJOP.MECAGJICPKN > 18000)))
		{
			MJJOLLNDEEH = FAKHAFKOBPB;
			FAKHAFKOBPB = 90;
		}
		if (NAEEIFNFBBO.CBMHGKFFHJE == 1 && NAEEIFNFBBO.EPNLHPHFEOB > 0 && FAKHAFKOBPB == 50 && ONPMBOMLHJM != 30 && ONPMBOMLHJM != 60 && (NAEEIFNFBBO.CNHOLDDBMLG > 0 || GLPGLJAJJOP.CIANHEGIANJ < 0 || ONPMBOMLHJM != 50))
		{
			MJJOLLNDEEH = FAKHAFKOBPB;
			FAKHAFKOBPB = 30;
		}
		if (MOIHOCAMOOE.BDEJGJADKBI != null)
		{
			Debug.Log("Manually destroying input field");
			UnityEngine.Object.Destroy(MOIHOCAMOOE.BDEJGJADKBI);
		}
		if (FAKHAFKOBPB == 70 && NEGAFEHECNL.GOEACIHJCCJ == 989)
		{
			World.location = NEGAFEHECNL.DHAKKDKJGCE;
			NEGAFEHECNL.AMGJAKLHMFN(NEGAFEHECNL.FEAIGHFCIBK, Characters.star);
			NEGAFEHECNL.MLLALIOOPEP = NEGAFEHECNL.FEAIGHFCIBK;
			NEGAFEHECNL.HJDMCALMAOC = Characters.star;
			FFCEGMEAIBP.NJPKCMBLMLG = NEGAFEHECNL.GOEACIHJCCJ;
			NEGAFEHECNL.GOEACIHJCCJ = 0;
			FFCEGMEAIBP.EBMPAEBEMNE = -3;
			FAKHAFKOBPB = 50;
		}
		if (FAKHAFKOBPB == -2)
		{
			SceneManager.LoadScene("Gripper");
		}
		if (FAKHAFKOBPB == -1)
		{
			SceneManager.LoadScene("Framer");
		}
		if (FAKHAFKOBPB == 0)
		{
			SceneManager.LoadScene("Loading");
		}
		if (FAKHAFKOBPB == 1)
		{
			SceneManager.LoadScene("Titles");
		}
		if (FAKHAFKOBPB == 2)
		{
			SceneManager.LoadScene("Options");
		}
		if (FAKHAFKOBPB == 5)
		{
			SceneManager.LoadScene("Upgrade");
		}
		if (FAKHAFKOBPB == 6)
		{
			SceneManager.LoadScene("Trophies");
		}
		if (FAKHAFKOBPB == 7)
		{
			SceneManager.LoadScene("Controllers");
		}
		if (FAKHAFKOBPB == 9)
		{
			SceneManager.LoadScene("Calibration");
		}
		if (FAKHAFKOBPB == 11)
		{
			SceneManager.LoadScene("Select_Char");
		}
		if (FAKHAFKOBPB == 12)
		{
			SceneManager.LoadScene("Card");
		}
		if (FAKHAFKOBPB == 14)
		{
			SceneManager.LoadScene("Match_Setup");
		}
		if (FAKHAFKOBPB == 15)
		{
			SceneManager.LoadScene("Roster_Editor");
		}
		if (FAKHAFKOBPB == 20)
		{
			SceneManager.LoadScene("Calendar");
		}
		if (FAKHAFKOBPB == 21 || FAKHAFKOBPB == 26 || FAKHAFKOBPB == 28)
		{
			SceneManager.LoadScene("News");
		}
		if (FAKHAFKOBPB == 22)
		{
			SceneManager.LoadScene("Finances");
		}
		if (FAKHAFKOBPB == 23)
		{
			SceneManager.LoadScene("Next Week");
		}
		if (FAKHAFKOBPB == 25)
		{
			SceneManager.LoadScene("Charts");
		}
		if (FAKHAFKOBPB == 27)
		{
			SceneManager.LoadScene("Database");
		}
		if (FAKHAFKOBPB == 29)
		{
			SceneManager.LoadScene("Atlas");
		}
		if (FAKHAFKOBPB == 30)
		{
			SceneManager.LoadScene("Map");
		}
		if (FAKHAFKOBPB == 50)
		{
			SceneManager.LoadScene("Game");
		}
		if (FAKHAFKOBPB == 60)
		{
			SceneManager.LoadScene("Editor");
		}
		if (FAKHAFKOBPB == 70)
		{
			SceneManager.LoadScene("Meeting");
		}
		if (FAKHAFKOBPB == 90)
		{
			SceneManager.LoadScene("Save");
		}
		PIEMLEPEDFN = 0;
		HKJOAJOKOIJ.AKMHFIHHHIN();
		if (FAKHAFKOBPB == 50)
		{
			for (int i = 0; i <= HKJOAJOKOIJ.NGCNKGDDKGF; i++)
			{
				HKJOAJOKOIJ.NAADDLFFIHG[i].LEGJHJCBJAF = HKJOAJOKOIJ.NAADDLFFIHG[i].BPJFLJPKKJK;
				if (FFCEGMEAIBP.LOBDMDPMFLK == 0)
				{
					HKJOAJOKOIJ.NAADDLFFIHG[i].FOAPDJMIFGP = 0;
				}
				HKJOAJOKOIJ.NAADDLFFIHG[i].OHNMGDDLPIC = 0;
			}
		}
		if (NAEEIFNFBBO.KOJHOLFFKFG <= 0 && LPCGIBCKCLO.GLOMEBMODKM > 0 && !LPCGIBCKCLO.JENKPJKGNHE())
		{
			LPCGIBCKCLO.MIDEKLBJPJN();
		}
		Debug.Log("musicPlaying=" + CHLPMKEGJBJ.CNNKEACKKCD + " musicMain=" + CHLPMKEGJBJ.GEDDILDLILI + " screen=" + FAKHAFKOBPB + " oldScreen=" + ONPMBOMLHJM);
		if (FAKHAFKOBPB == 50 || FAKHAFKOBPB == 30 || (FAKHAFKOBPB == 70 && ONPMBOMLHJM == 30))
		{
			if (CHLPMKEGJBJ.CNNKEACKKCD == CHLPMKEGJBJ.GEDDILDLILI)
			{
				Debug.Log("Stopping main theme at " + CHLPMKEGJBJ.OGCBMJIIKPP.time);
				CHLPMKEGJBJ.GFJDCNMOMKD = CHLPMKEGJBJ.OGCBMJIIKPP.time;
				CHLPMKEGJBJ.DGAGLLKPNJB(0, 0f, 0f);
			}
		}
		else
		{
			if (CHLPMKEGJBJ.CNNKEACKKCD != CHLPMKEGJBJ.GEDDILDLILI)
			{
				CHLPMKEGJBJ.DGAGLLKPNJB(CHLPMKEGJBJ.GEDDILDLILI, 1f, CHLPMKEGJBJ.FGFOLDGNLND);
				CHLPMKEGJBJ.OGCBMJIIKPP.time = CHLPMKEGJBJ.GFJDCNMOMKD;
				Debug.Log("Restoring main theme at " + CHLPMKEGJBJ.GFJDCNMOMKD);
			}
			CHLPMKEGJBJ.OGCBMJIIKPP.volume = CHLPMKEGJBJ.FGFOLDGNLND * CHLPMKEGJBJ.FGFOLDGNLND * (CHLPMKEGJBJ.LPEEMOBBPDE * CHLPMKEGJBJ.LPEEMOBBPDE);
			if (NAEEIFNFBBO.CBMHGKFFHJE == 0 || FAKHAFKOBPB == 1 || ONPMBOMLHJM == 50)
			{
				CHLPMKEGJBJ.OGCBMJIIKPP.pitch = 1f;
			}
			if (NAEEIFNFBBO.CBMHGKFFHJE > 0 && FAKHAFKOBPB == 28 && Characters.c[Characters.star].fed == 0)
			{
				CHLPMKEGJBJ.OGCBMJIIKPP.pitch = 0.5f;
			}
		}
		Debug.Log("Music vol = " + CHLPMKEGJBJ.OGCBMJIIKPP.volume + " at end");
	}

	public static void ALEIJFDLIHO()
	{
		if (!(EBLNPCLEMLC != null))
		{
			return;
		}
		NJMCKLKCCAG = 0f;
		float aPGBHKEPNMJ = 0.02f;
		if (FAKHAFKOBPB == 50 && FFCEGMEAIBP.LOBDMDPMFLK == 0)
		{
			DFOGOCNBECG dFOGOCNBECG = NJBJIIIACEP.OAAMGFLINOB[NJBJIIIACEP.MLLALIOOPEP];
			if (dFOGOCNBECG.LLGHFGNMCGF < 0f)
			{
				MCDCDEBALPI.BBLJCJMDDLO(EBLNPCLEMLC, 0.5f, 0f, 0f);
				NJMCKLKCCAG = 0.25f;
				aPGBHKEPNMJ = 0.01f;
			}
			if (dFOGOCNBECG.EHGMMDFHFPH != 0 && CMOMBJMMOBK > 100f && (Progress.hours <= 5 || Progress.hours > Progress.callTime))
			{
				MCDCDEBALPI.BBLJCJMDDLO(EBLNPCLEMLC, 0f, 0f, 0f);
				NJMCKLKCCAG = 1f;
				aPGBHKEPNMJ = 0.02f;
				if (JGPLEOJECIN >= NJMCKLKCCAG)
				{
					World.GEGCMDLMJAJ();
				}
			}
			if (dFOGOCNBECG.DMEDPMIPBAO > 0)
			{
				MCDCDEBALPI.BBLJCJMDDLO(EBLNPCLEMLC, 0f, 0f, 0f);
				NJMCKLKCCAG = 1f;
				aPGBHKEPNMJ = 0.02f;
				if (JGPLEOJECIN >= NJMCKLKCCAG)
				{
					if ((NAEEIFNFBBO.PMEEFNOLAGF(-100, dFOGOCNBECG.EMDMDLNJFKP.KKONGLJPBAG()) > 0 || dFOGOCNBECG.GEPLNBJEDLH[3] < 0) && Characters.fedData[0].size < Characters.fedLimit)
					{
						dFOGOCNBECG.EMDMDLNJFKP.HOIEFGAPONH(0);
						KPGECHOBMDG = 28;
					}
					else
					{
						if (Progress.progress < 11)
						{
							Progress.show[Progress.date] = 0;
							Progress.progress = 11;
						}
						if (dFOGOCNBECG.GEPLNBJEDLH[3] < 0)
						{
							dFOGOCNBECG.GEPLNBJEDLH[3] = 3;
						}
						dFOGOCNBECG.EMDMDLNJFKP.IBPHHBIPICL(12);
						World.GEGCMDLMJAJ(1);
					}
				}
			}
		}
		if (JGPLEOJECIN != NJMCKLKCCAG)
		{
			JGPLEOJECIN = NAEEIFNFBBO.IFDOICDHAFC(JGPLEOJECIN, NJMCKLKCCAG, aPGBHKEPNMJ, 0.0025f);
		}
		if (JGPLEOJECIN != 0f)
		{
			EBLNPCLEMLC.SetActive(value: true);
			EBLNPCLEMLC.transform.SetAsLastSibling();
			MCDCDEBALPI.MJIGCIEMLHK(EBLNPCLEMLC, JGPLEOJECIN);
		}
		else
		{
			EBLNPCLEMLC.SetActive(value: false);
		}
	}

	public static void DFLLBNMHHIH()
	{
		AKFIIKOMPLL[] array = new AKFIIKOMPLL[FKANHDIMMBJ.Length + 1];
		FKANHDIMMBJ.CopyTo(array, 0);
		FKANHDIMMBJ = array;
		HOAOLPGEBKJ++;
		FKANHDIMMBJ[HOAOLPGEBKJ] = new AKFIIKOMPLL();
		FKANHDIMMBJ[HOAOLPGEBKJ].PLFGKLGCOMD = HOAOLPGEBKJ;
		DADOHOENFJJ();
	}

	public static void ICGNAJFLAHL(int IPCCBDAFNMC = 0)
	{
		Debug.Log("Loading menu boxes for screen=" + FAKHAFKOBPB + " tab=" + CHLJMEPFJOK + " page=" + ODOAPLMOJPD);
		EHLDKHKMHNG();
		NNMDEFLLNBF = 0;
		HOAOLPGEBKJ = IPCCBDAFNMC;
		FKANHDIMMBJ = new AKFIIKOMPLL[HOAOLPGEBKJ + 1];
		for (KJELLNJFNGO = 1; KJELLNJFNGO <= HOAOLPGEBKJ; KJELLNJFNGO++)
		{
			FKANHDIMMBJ[KJELLNJFNGO] = new AKFIIKOMPLL();
			FKANHDIMMBJ[KJELLNJFNGO].PLFGKLGCOMD = KJELLNJFNGO;
		}
		BDCAECFNCFK = 0f;
		MEIGJEIKBBN = 0f;
		BHNAPHLDMMI = 0f;
		BNMINLJJJKE = 0f;
		float num = 0f;
		float num2 = 0f;
		float num3 = 80f;
		float num4 = 1.6f;
		if (FAKHAFKOBPB == -2)
		{
			num = -440f;
			num2 = 300f;
			num3 = 80f;
			num4 = 1.5f;
			DFLLBNMHHIH();
			FKANHDIMMBJ[HOAOLPGEBKJ].ICGNAJFLAHL(2, "Limb", num, num2, num4, num4);
			num2 -= num3;
			num2 -= 20f;
			DFLLBNMHHIH();
			FKANHDIMMBJ[HOAOLPGEBKJ].ICGNAJFLAHL(2, "Angle X", num, num2, num4, num4);
			num2 -= num3;
			DFLLBNMHHIH();
			FKANHDIMMBJ[HOAOLPGEBKJ].ICGNAJFLAHL(2, "Angle Y", num, num2, num4, num4);
			num2 -= num3;
			DFLLBNMHHIH();
			FKANHDIMMBJ[HOAOLPGEBKJ].ICGNAJFLAHL(2, "Angle Z", num, num2, num4, num4);
			num2 -= num3;
			num2 -= 20f;
			DFLLBNMHHIH();
			FKANHDIMMBJ[HOAOLPGEBKJ].ICGNAJFLAHL(2, "Position X", num, num2, num4, num4);
			num2 -= num3;
			DFLLBNMHHIH();
			FKANHDIMMBJ[HOAOLPGEBKJ].ICGNAJFLAHL(2, "Position Y", num, num2, num4, num4);
			num2 -= num3;
			DFLLBNMHHIH();
			FKANHDIMMBJ[HOAOLPGEBKJ].ICGNAJFLAHL(2, "Position Z", num, num2, num4, num4);
			num2 -= num3;
			num2 -= 20f;
		}
		if (FAKHAFKOBPB == -1)
		{
			num4 = 1.5f;
			DFLLBNMHHIH();
			FKANHDIMMBJ[HOAOLPGEBKJ].ICGNAJFLAHL(2, "File A", -440f, 300f, num4, num4);
			DFLLBNMHHIH();
			FKANHDIMMBJ[HOAOLPGEBKJ].ICGNAJFLAHL(2, "Frame A", -440f, 220f, num4, num4);
			DFLLBNMHHIH();
			FKANHDIMMBJ[HOAOLPGEBKJ].ICGNAJFLAHL(2, "Angle A", -440f, 140f, num4, num4);
			DFLLBNMHHIH();
			FKANHDIMMBJ[HOAOLPGEBKJ].ICGNAJFLAHL(2, "Height A", -440f, 60f, num4, num4);
			DFLLBNMHHIH();
			FKANHDIMMBJ[HOAOLPGEBKJ].ICGNAJFLAHL(2, "File B", 440f, 300f, num4, num4);
			DFLLBNMHHIH();
			FKANHDIMMBJ[HOAOLPGEBKJ].ICGNAJFLAHL(2, "Frame B", 440f, 220f, num4, num4);
			DFLLBNMHHIH();
			FKANHDIMMBJ[HOAOLPGEBKJ].ICGNAJFLAHL(2, "Angle B", 440f, 140f, num4, num4);
			DFLLBNMHHIH();
			FKANHDIMMBJ[HOAOLPGEBKJ].ICGNAJFLAHL(2, "Height B", 440f, 60f, num4, num4);
			if (NAEEIFNFBBO.MLLCIPJNLGL == 1)
			{
				DFLLBNMHHIH();
				FKANHDIMMBJ[HOAOLPGEBKJ].ICGNAJFLAHL(2, "Project Angle", -440f, -80f, num4, num4);
				DFLLBNMHHIH();
				FKANHDIMMBJ[HOAOLPGEBKJ].ICGNAJFLAHL(2, "Project Distance", -440f, -160f, num4, num4);
				DFLLBNMHHIH();
				FKANHDIMMBJ[HOAOLPGEBKJ].ICGNAJFLAHL(2, "Project Angle", 440f, -80f, num4, num4);
				DFLLBNMHHIH();
				FKANHDIMMBJ[HOAOLPGEBKJ].ICGNAJFLAHL(2, "Project Distance", 440f, -160f, num4, num4);
			}
			else
			{
				DFLLBNMHHIH();
				FKANHDIMMBJ[HOAOLPGEBKJ].ICGNAJFLAHL(2, "Project Angle", -220f, -300f, num4, num4);
				DFLLBNMHHIH();
				FKANHDIMMBJ[HOAOLPGEBKJ].ICGNAJFLAHL(2, "Project Distance", 220f, -300f, num4, num4);
			}
			DFLLBNMHHIH();
			FKANHDIMMBJ[HOAOLPGEBKJ].ICGNAJFLAHL(2, "Test Counters", 0f, 300f, 1f, 1f);
		}
		if (FAKHAFKOBPB == 1)
		{
			if (ODOAPLMOJPD == 0)
			{
				if (NAEEIFNFBBO.EKFJCKLKELN == 1)
				{
					num = 0f;
					num2 = -80f;
					num3 = 100f;
					num4 = 1.5f;
					DFLLBNMHHIH();
					FKANHDIMMBJ[HOAOLPGEBKJ].ICGNAJFLAHL(1, "Play", num, num2, num4, num4);
					num2 -= num3;
					string nMKKHDOGOGA = "Upgrade";
					if (NAEEIFNFBBO.GAABAPFHBPM == 10)
					{
						nMKKHDOGOGA = "Nintendo eShop";
					}
					DFLLBNMHHIH();
					FKANHDIMMBJ[HOAOLPGEBKJ].ICGNAJFLAHL(1, nMKKHDOGOGA, num, num2, num4, num4);
					num2 -= num3;
					DFLLBNMHHIH();
					FKANHDIMMBJ[HOAOLPGEBKJ].ICGNAJFLAHL(1, "Options", num, num2, num4, num4);
					num2 -= num3;
				}
				else
				{
					num2 = -120f;
					num3 = 110f;
					num4 = 1.5f;
					DFLLBNMHHIH();
					FKANHDIMMBJ[HOAOLPGEBKJ].ICGNAJFLAHL(1, "Play", -200f, num2, num4, num4);
					string nMKKHDOGOGA2 = "Editor";
					if (NAEEIFNFBBO.KOJHOLFFKFG <= 0)
					{
						nMKKHDOGOGA2 = "Upgrade";
					}
					DFLLBNMHHIH();
					FKANHDIMMBJ[HOAOLPGEBKJ].ICGNAJFLAHL(1, nMKKHDOGOGA2, 200f, num2, num4, num4);
					num2 -= num3;
					DFLLBNMHHIH();
					FKANHDIMMBJ[HOAOLPGEBKJ].ICGNAJFLAHL(1, "Options", -200f, num2, num4, num4);
					DFLLBNMHHIH();
					FKANHDIMMBJ[HOAOLPGEBKJ].ICGNAJFLAHL(1, "Achievements", 200f, num2, num4, num4);
					num2 -= num3;
				}
			}
			if (ODOAPLMOJPD == 1)
			{
				if (NAEEIFNFBBO.EKFJCKLKELN == 1)
				{
					num = 0f;
					num2 = -80f;
					num3 = 100f;
					num4 = 1.5f;
					DFLLBNMHHIH();
					FKANHDIMMBJ[HOAOLPGEBKJ].ICGNAJFLAHL(1, "Training", num, num2, num4, num4);
					num2 -= num3;
					DFLLBNMHHIH();
					FKANHDIMMBJ[HOAOLPGEBKJ].ICGNAJFLAHL(1, "Exhibition Demo", num, num2, num4, num4);
					num2 -= num3;
					DFLLBNMHHIH();
					FKANHDIMMBJ[HOAOLPGEBKJ].ICGNAJFLAHL(1, "Tag Team Demo", num, num2, num4, num4);
					num2 -= num3;
				}
				else
				{
					num4 = 1.5f;
					DFLLBNMHHIH();
					FKANHDIMMBJ[HOAOLPGEBKJ].ICGNAJFLAHL(1, "Wrestling Career", -200f, -120f, num4, num4);
					DFLLBNMHHIH();
					FKANHDIMMBJ[HOAOLPGEBKJ].ICGNAJFLAHL(1, "Booking Career", 200f, -120f, num4, num4);
					DFLLBNMHHIH();
					FKANHDIMMBJ[HOAOLPGEBKJ].ICGNAJFLAHL(1, "Training", -200f, -230f, num4, num4);
					DFLLBNMHHIH();
					FKANHDIMMBJ[HOAOLPGEBKJ].ICGNAJFLAHL(1, "Exhibition", 200f, -230f, num4, num4);
				}
			}
		}
		if (FAKHAFKOBPB == 2)
		{
			if (CHLJMEPFJOK == 1)
			{
				num = 200f;
				num2 = 200f;
				num3 = 130f;
				DFLLBNMHHIH();
				FKANHDIMMBJ[HOAOLPGEBKJ].ICGNAJFLAHL(2, "Difficulty", 0f - num, num2, num4, num4);
				DFLLBNMHHIH();
				FKANHDIMMBJ[HOAOLPGEBKJ].ICGNAJFLAHL(2, "Match Length", num, num2, num4, num4);
				num2 -= num3;
				DFLLBNMHHIH();
				FKANHDIMMBJ[HOAOLPGEBKJ].ICGNAJFLAHL(2, "Size Differences", 0f - num, num2, num4, num4);
				DFLLBNMHHIH();
				FKANHDIMMBJ[HOAOLPGEBKJ].ICGNAJFLAHL(2, "Tag Control", num, num2, num4, num4);
				num2 -= num3;
				DFLLBNMHHIH();
				FKANHDIMMBJ[HOAOLPGEBKJ].ICGNAJFLAHL(2, "Match Exit", 0f - num, num2, num4, num4);
				DFLLBNMHHIH();
				FKANHDIMMBJ[HOAOLPGEBKJ].ICGNAJFLAHL(2, "Scene Transitions", num, num2, num4, num4);
				num2 -= num3;
				DFLLBNMHHIH();
				FKANHDIMMBJ[HOAOLPGEBKJ].ICGNAJFLAHL(3, "Sound", 0f - num, num2, num4, num4);
				DFLLBNMHHIH();
				FKANHDIMMBJ[HOAOLPGEBKJ].ICGNAJFLAHL(3, "Music", num, num2, num4, num4);
			}
			if (CHLJMEPFJOK == 2)
			{
				num = 200f;
				num2 = 200f;
				num3 = 130f;
				if (JAKMHECDDBI() > 0 || (NAEEIFNFBBO.GAABAPFHBPM >= 2 && NAEEIFNFBBO.GAABAPFHBPM <= 3))
				{
					num3 = 115f;
				}
				DFLLBNMHHIH();
				FKANHDIMMBJ[HOAOLPGEBKJ].ICGNAJFLAHL(2, "Displays", 0f - num, num2, num4, num4);
				DFLLBNMHHIH();
				FKANHDIMMBJ[HOAOLPGEBKJ].ICGNAJFLAHL(2, "Ratings", num, num2, num4, num4);
				num2 -= num3;
				DFLLBNMHHIH();
				FKANHDIMMBJ[HOAOLPGEBKJ].ICGNAJFLAHL(2, "Labels", 0f - num, num2, num4, num4);
				DFLLBNMHHIH();
				FKANHDIMMBJ[HOAOLPGEBKJ].ICGNAJFLAHL(3, "Outlines", num, num2, num4, num4);
				num2 -= num3;
				DFLLBNMHHIH();
				FKANHDIMMBJ[HOAOLPGEBKJ].ICGNAJFLAHL(2, "Special FX", 0f - num, num2, num4, num4);
				DFLLBNMHHIH();
				FKANHDIMMBJ[HOAOLPGEBKJ].ICGNAJFLAHL(2, "Gore", num, num2, num4, num4);
				num2 -= num3;
				DFLLBNMHHIH();
				FKANHDIMMBJ[HOAOLPGEBKJ].ICGNAJFLAHL(2, "Photography", 0f - num, num2, num4, num4);
				DFLLBNMHHIH();
				FKANHDIMMBJ[HOAOLPGEBKJ].ICGNAJFLAHL(2, "Shadows", num, num2, num4, num4);
				num2 -= num3;
				if (JAKMHECDDBI() > 0)
				{
					if (NAEEIFNFBBO.GAABAPFHBPM == 10 && HKJOAJOKOIJ.NAADDLFFIHG[0].BPJFLJPKKJK == 10)
					{
						DFLLBNMHHIH();
						FKANHDIMMBJ[HOAOLPGEBKJ].ICGNAJFLAHL(2, "Button Prompts", 0f - num, num2, num4, num4);
						DFLLBNMHHIH();
						FKANHDIMMBJ[HOAOLPGEBKJ].ICGNAJFLAHL(2, "Resolution", num, num2, num4, num4);
					}
					else
					{
						num2 -= 5f;
						DFLLBNMHHIH();
						FKANHDIMMBJ[HOAOLPGEBKJ].ICGNAJFLAHL(2, "Button Prompts", 0f, num2, num4, num4);
					}
				}
				else if (NAEEIFNFBBO.GAABAPFHBPM >= 2 && NAEEIFNFBBO.GAABAPFHBPM <= 3)
				{
					DFLLBNMHHIH();
					FKANHDIMMBJ[HOAOLPGEBKJ].ICGNAJFLAHL(3, "Button Size", 0f - num, num2, num4, num4);
					DFLLBNMHHIH();
					FKANHDIMMBJ[HOAOLPGEBKJ].ICGNAJFLAHL(3, "Button Opacity", num, num2, num4, num4);
				}
			}
			if (CHLJMEPFJOK == 3)
			{
				num = 200f;
				num2 = 200f;
				num3 = 105f;
				DFLLBNMHHIH();
				FKANHDIMMBJ[HOAOLPGEBKJ].ICGNAJFLAHL(3, "Character Limit", 0f, num2, num4, num4);
				num2 -= num3;
				DFLLBNMHHIH();
				FKANHDIMMBJ[HOAOLPGEBKJ].ICGNAJFLAHL(2, "Entrances", 0f, num2, num4, num4);
				num2 -= num3 + 15f;
				DFLLBNMHHIH();
				FKANHDIMMBJ[HOAOLPGEBKJ].ICGNAJFLAHL(2, "Referees", 0f - num, num2, num4, num4);
				DFLLBNMHHIH();
				FKANHDIMMBJ[HOAOLPGEBKJ].ICGNAJFLAHL(2, "Managers", num, num2, num4, num4);
				num2 -= num3 + 15f;
				DFLLBNMHHIH();
				FKANHDIMMBJ[HOAOLPGEBKJ].ICGNAJFLAHL(2, "Announcers", 0f - num, num2, num4, num4);
				DFLLBNMHHIH();
				FKANHDIMMBJ[HOAOLPGEBKJ].ICGNAJFLAHL(2, "Interferences", num, num2, num4, num4);
				num2 -= num3 + 15f;
				if (NAEEIFNFBBO.GAABAPFHBPM < 10 && HKJOAJOKOIJ.NJANKAIAGEI(1) > 0)
				{
					DFLLBNMHHIH();
					FKANHDIMMBJ[HOAOLPGEBKJ].ICGNAJFLAHL(1, "Controllers", 0f, num2, num4, num4);
				}
			}
			if (CHLJMEPFJOK == 4)
			{
				num = 200f;
				num2 = 200f;
				num3 = 110f;
				DFLLBNMHHIH();
				FKANHDIMMBJ[HOAOLPGEBKJ].ICGNAJFLAHL(3, "Era", 0f - num, num2, num4, num4);
				DFLLBNMHHIH();
				FKANHDIMMBJ[HOAOLPGEBKJ].ICGNAJFLAHL(2, "Aging", num, num2, num4, num4);
				num2 -= num3;
				DFLLBNMHHIH();
				FKANHDIMMBJ[HOAOLPGEBKJ].ICGNAJFLAHL(1, "Backup Rosters", 0f - num, num2, num4, num4);
				DFLLBNMHHIH();
				FKANHDIMMBJ[HOAOLPGEBKJ].ICGNAJFLAHL(1, "Restore Backup", num, num2, num4, num4);
				num2 -= num3;
				DFLLBNMHHIH();
				FKANHDIMMBJ[HOAOLPGEBKJ].ICGNAJFLAHL(1, "Draft Rosters", 0f - num, num2, num4, num4);
				DFLLBNMHHIH();
				FKANHDIMMBJ[HOAOLPGEBKJ].ICGNAJFLAHL(1, "Restore Default", num, num2, num4, num4);
				num2 -= num3 + 10f;
				string nMKKHDOGOGA3 = "Update Movesets";
				if (Characters.currentVersion >= Characters.latestVersion)
				{
					nMKKHDOGOGA3 = "Updated Movesets";
				}
				DFLLBNMHHIH();
				FKANHDIMMBJ[HOAOLPGEBKJ].ICGNAJFLAHL(1, nMKKHDOGOGA3, 0f, num2, num4, num4);
				num2 -= num3 + 10f;
				int num5 = Progress.ONJFIGLNJJF();
				Debug.Log("Locked chars remaining = " + num5);
				if (num5 > 0)
				{
					DFLLBNMHHIH();
					FKANHDIMMBJ[HOAOLPGEBKJ].ICGNAJFLAHL(1, "Unlock Characters (" + num5 + ")", 0f, num2, num4, num4);
					num2 -= num3;
				}
			}
		}
		if (FAKHAFKOBPB == 5)
		{
			num2 = -125f;
			if (NAEEIFNFBBO.GAABAPFHBPM == 3)
			{
				num2 = -100f;
			}
			DFLLBNMHHIH();
			FKANHDIMMBJ[HOAOLPGEBKJ].ICGNAJFLAHL(1, "Subscribe", 0f, num2, num4, num4);
			if (NAEEIFNFBBO.KOJHOLFFKFG > 0 && NAEEIFNFBBO.GAABAPFHBPM == 2)
			{
				FKANHDIMMBJ[HOAOLPGEBKJ].NKEDCLBOOMJ = "Cancel";
			}
			if (NAEEIFNFBBO.KOJHOLFFKFG < 0)
			{
				FKANHDIMMBJ[HOAOLPGEBKJ].NKEDCLBOOMJ = "Resubscribe";
			}
			if (NAEEIFNFBBO.GAABAPFHBPM == 3)
			{
				DFLLBNMHHIH();
				FKANHDIMMBJ[HOAOLPGEBKJ].ICGNAJFLAHL(1, "Restore", 0f, num2 - 100f, 1.4f, 1.4f);
				DFLLBNMHHIH();
				FKANHDIMMBJ[HOAOLPGEBKJ].ICGNAJFLAHL(1, "Privacy Policy", -120f, num2 - 190f, 1f, 1f);
				DFLLBNMHHIH();
				FKANHDIMMBJ[HOAOLPGEBKJ].ICGNAJFLAHL(1, "Terms Of Use", 120f, num2 - 190f, 1f, 1f);
			}
		}
		if (FAKHAFKOBPB == 7)
		{
			num4 = 1.3f;
			num2 = 250f;
			if (NAEEIFNFBBO.ONJGKKGIFDK == 0 && NAEEIFNFBBO.KOJHOLFFKFG <= 0)
			{
				DFLLBNMHHIH();
				FKANHDIMMBJ[HOAOLPGEBKJ].ICGNAJFLAHL(1, "> Upgrade >", 0f, num2, num4, num4);
				NNMDEFLLNBF = 1;
			}
			else if (NAEEIFNFBBO.GAABAPFHBPM >= 2 && NAEEIFNFBBO.GAABAPFHBPM <= 3)
			{
				DFLLBNMHHIH();
				FKANHDIMMBJ[HOAOLPGEBKJ].ICGNAJFLAHL(1, "Disconnect", 0f, num2, num4, num4);
			}
			else
			{
				DFLLBNMHHIH();
				FKANHDIMMBJ[HOAOLPGEBKJ].ICGNAJFLAHL(1, "Refresh", 0f, num2, num4, num4);
			}
			num2 = -120f;
			DFLLBNMHHIH();
			FKANHDIMMBJ[HOAOLPGEBKJ].ICGNAJFLAHL(2, "Back Button", -375f, num2, num4, num4);
			DFLLBNMHHIH();
			FKANHDIMMBJ[HOAOLPGEBKJ].ICGNAJFLAHL(2, "D-Pad", 0f, num2, num4, num4);
			DFLLBNMHHIH();
			FKANHDIMMBJ[HOAOLPGEBKJ].ICGNAJFLAHL(2, "Keyboard", 375f, num2, num4, num4);
			num2 = -205f;
			DFLLBNMHHIH();
			FKANHDIMMBJ[HOAOLPGEBKJ].ICGNAJFLAHL(1, "Calibration", 0f, num2, num4, num4);
			num2 = -290f;
			if (NAEEIFNFBBO.ONJGKKGIFDK == 0 && NAEEIFNFBBO.KOJHOLFFKFG <= 0)
			{
				DFLLBNMHHIH();
				FKANHDIMMBJ[HOAOLPGEBKJ].ICGNAJFLAHL(1, "< Disconnect <", 0f, num2, num4, num4);
			}
			else
			{
				DFLLBNMHHIH();
				FKANHDIMMBJ[HOAOLPGEBKJ].ICGNAJFLAHL(1, "> Done >", 0f, num2, num4, num4);
				NNMDEFLLNBF = HOAOLPGEBKJ;
			}
			int nGCNKGDDKGF = HKJOAJOKOIJ.NGCNKGDDKGF;
			num4 = 1.5f;
			num3 = 200f;
			num = 0f;
			num2 = -10f;
			if (nGCNKGDDKGF == 2)
			{
				num3 = 450f;
				num = 0f - num3 / 2f;
			}
			if (nGCNKGDDKGF == 3)
			{
				num4 = 1.25f;
				num3 = 340f;
				num = 0f - num3;
			}
			if (nGCNKGDDKGF == 4)
			{
				num4 = 1f;
				num3 = 270f;
				num = 0f - num3 * 1.5f;
			}
			for (int i = 1; i <= nGCNKGDDKGF; i++)
			{
				DFLLBNMHHIH();
				if (HKJOAJOKOIJ.NAADDLFFIHG[i] != null)
				{
					if (HKJOAJOKOIJ.NAADDLFFIHG[i].AHBNKMMMGFI > 0)
					{
						FKANHDIMMBJ[HOAOLPGEBKJ].ICGNAJFLAHL(2, i + ". " + HKJOAJOKOIJ.NAADDLFFIHG[i].CMECDGMCMLC, num, num2, num4, num4);
						float num6 = 360f * NAEEIFNFBBO.DOFPCPKMACA;
						num6 += 125f * NAEEIFNFBBO.DOFPCPKMACA;
						HKJOAJOKOIJ.NAADDLFFIHG[i].KHPMNKFNJHJ(640f + num, num6 + num2);
						HKJOAJOKOIJ.NAADDLFFIHG[i].AGEGHJOCFHG.transform.SetAsLastSibling();
					}
					else
					{
						FKANHDIMMBJ[HOAOLPGEBKJ].ICGNAJFLAHL(2, "Port " + i, num, num2, num4, num4);
						if (HKJOAJOKOIJ.NAADDLFFIHG[i].AGEGHJOCFHG != null)
						{
							UnityEngine.Object.Destroy(HKJOAJOKOIJ.NAADDLFFIHG[i].AGEGHJOCFHG);
						}
					}
				}
				else
				{
					FKANHDIMMBJ[HOAOLPGEBKJ].ICGNAJFLAHL(2, "Port " + i, num, num2, num4, num4);
				}
				num += num3;
			}
		}
		if (FAKHAFKOBPB == 11)
		{
			num = -490f;
			num2 = 110f;
			num4 = 1.1f;
			num3 = 70f;
			Characters.MKFNIFJNLEK(IOMOGCLAPFD, Characters.fed, Characters.fedData[Characters.fed].size);
			if (JGNMFJLONMA > 35)
			{
				num = -525f;
				num4 = 1f;
				num3 = 60f;
			}
			for (KJELLNJFNGO = 1; KJELLNJFNGO <= JGNMFJLONMA; KJELLNJFNGO++)
			{
				Character character = Characters.c[JJKLBHGFJNF[KJELLNJFNGO]];
				DFLLBNMHHIH();
				FKANHDIMMBJ[HOAOLPGEBKJ].ICGNAJFLAHL(5, character.name, num, num2, num4, num4);
				if (NAEEIFNFBBO.GAABAPFHBPM == 0)
				{
					FKANHDIMMBJ[HOAOLPGEBKJ].NKEDCLBOOMJ = character.id + ". " + character.name;
				}
				if (Characters.foc == JJKLBHGFJNF[KJELLNJFNGO])
				{
					NNMDEFLLNBF = KJELLNJFNGO;
					Debug.Log("Starting with Menus.foc=" + NNMDEFLLNBF);
				}
				if ((BCKLOCJPIMD == 1 || BCKLOCJPIMD == 4) && NAEEIFNFBBO.GGKDOJFJLDA == 0 && (Characters.wrestler == JJKLBHGFJNF[KJELLNJFNGO] || Characters.booker == JJKLBHGFJNF[KJELLNJFNGO]))
				{
					FKANHDIMMBJ[KJELLNJFNGO].AHBNKMMMGFI = 0;
				}
				if (BCKLOCJPIMD == 2 && FFCEGMEAIBP.CADGOLBBAEC(JJKLBHGFJNF[KJELLNJFNGO]) > 0)
				{
					FKANHDIMMBJ[KJELLNJFNGO].AHBNKMMMGFI = 0;
				}
				if (BCKLOCJPIMD == 4 && FFCEGMEAIBP.JAJNDBDHNGH > 0 && (character.id == Characters.edit || character.id == Characters.c[Characters.edit].relationship[FFCEGMEAIBP.JAJNDBDHNGH]))
				{
					FKANHDIMMBJ[KJELLNJFNGO].AHBNKMMMGFI = 0;
				}
				if (BCKLOCJPIMD == 5 && NAEEIFNFBBO.CBMHGKFFHJE == 2 && character.fed == Progress.fed && character.contract > 0 && character.clause == 1)
				{
					FKANHDIMMBJ[KJELLNJFNGO].AHBNKMMMGFI = 0;
				}
				if (BCKLOCJPIMD == 7 && character.id == Characters.edit)
				{
					FKANHDIMMBJ[KJELLNJFNGO].AHBNKMMMGFI = 0;
				}
				if (BCKLOCJPIMD == 12 && FFCEGMEAIBP.FHPBMMAAKAO(character.id) > 0)
				{
					FKANHDIMMBJ[KJELLNJFNGO].AHBNKMMMGFI = 0;
				}
				if (NAEEIFNFBBO.CBMHGKFFHJE > 0 && BCKLOCJPIMD != 3 && character.absent != 0)
				{
					FKANHDIMMBJ[KJELLNJFNGO].AHBNKMMMGFI = 0;
				}
				if (character.HGBGOLKDAHD() > 0)
				{
					FKANHDIMMBJ[HOAOLPGEBKJ].NKEDCLBOOMJ = "???";
					FKANHDIMMBJ[KJELLNJFNGO].AHBNKMMMGFI = 0;
				}
				num = ((!(num4 < 1.1f)) ? (num + 245f) : (num + 210f));
				if (num > 600f)
				{
					num2 -= num3;
					num = ((!(num4 < 1.1f)) ? (-490f) : (-525f));
				}
			}
			if (HOAOLPGEBKJ > 0 && NNMDEFLLNBF == 0)
			{
				NNMDEFLLNBF = 1;
				Debug.Log("Resorting to Menus.foc=" + NNMDEFLLNBF);
			}
		}
		if (FAKHAFKOBPB == 14)
		{
			if (CHLJMEPFJOK == 1 && ODOAPLMOJPD == 0)
			{
				DFLLBNMHHIH();
				FKANHDIMMBJ[HOAOLPGEBKJ].ICGNAJFLAHL(2, "Venue", 0f, 220f, num4, num4);
				DFLLBNMHHIH();
				FKANHDIMMBJ[HOAOLPGEBKJ].ICGNAJFLAHL(3, "Crowd", -200f, 120f, num4, num4);
				DFLLBNMHHIH();
				FKANHDIMMBJ[HOAOLPGEBKJ].ICGNAJFLAHL(2, "Barriers", 200f, 120f, num4, num4);
				DFLLBNMHHIH();
				FKANHDIMMBJ[HOAOLPGEBKJ].ICGNAJFLAHL(2, "Lighting", -200f, 10f, num4, num4);
				DFLLBNMHHIH();
				FKANHDIMMBJ[HOAOLPGEBKJ].ICGNAJFLAHL(2, "Fog", 200f, 10f, num4, num4);
				DFLLBNMHHIH();
				FKANHDIMMBJ[HOAOLPGEBKJ].ICGNAJFLAHL(1, "Ring", 0f, -200f, num4, num4);
				DFLLBNMHHIH();
				FKANHDIMMBJ[HOAOLPGEBKJ].ICGNAJFLAHL(1, "Props", 0f, -300f, num4, num4);
				DFLLBNMHHIH();
				FKANHDIMMBJ[HOAOLPGEBKJ].ICGNAJFLAHL(3, "Water Level", 0f, -100f, num4, num4);
			}
			if (CHLJMEPFJOK == 1 && ODOAPLMOJPD == 1)
			{
				num = 400f;
				num2 = 220f;
				num3 = 100f;
				DFLLBNMHHIH();
				FKANHDIMMBJ[HOAOLPGEBKJ].ICGNAJFLAHL(2, "Canvas", num, num2, num4, num4);
				num2 -= num3;
				DFLLBNMHHIH();
				FKANHDIMMBJ[HOAOLPGEBKJ].ICGNAJFLAHL(2, "Apron", num, num2, num4, num4);
				num2 -= num3;
				DFLLBNMHHIH();
				FKANHDIMMBJ[HOAOLPGEBKJ].ICGNAJFLAHL(2, "Posts", num, num2, num4, num4);
				num2 -= num3;
				DFLLBNMHHIH();
				FKANHDIMMBJ[HOAOLPGEBKJ].ICGNAJFLAHL(2, "Pads", num, num2, num4, num4);
				num2 -= num3;
				DFLLBNMHHIH();
				FKANHDIMMBJ[HOAOLPGEBKJ].ICGNAJFLAHL(2, "Ropes", num, num2, num4, num4);
				num2 -= num3;
				DFLLBNMHHIH();
				FKANHDIMMBJ[HOAOLPGEBKJ].ICGNAJFLAHL(2, "Matting", num, num2, num4, num4);
				num2 -= num3;
				num = -400f;
				num2 = -80f;
				DFLLBNMHHIH();
				FKANHDIMMBJ[HOAOLPGEBKJ].ICGNAJFLAHL(2, "Ring Shape", num, num2, num4, num4);
				num2 -= num3;
				DFLLBNMHHIH();
				FKANHDIMMBJ[HOAOLPGEBKJ].ICGNAJFLAHL(3, "Ring Size", num, num2, num4, num4);
				num2 -= num3;
				DFLLBNMHHIH();
				FKANHDIMMBJ[HOAOLPGEBKJ].ICGNAJFLAHL(2, "Cage", num, num2, num4, num4);
				num2 -= num3;
				DFLLBNMHHIH();
				FKANHDIMMBJ[HOAOLPGEBKJ].ICGNAJFLAHL(2, "Preset", 0f, 220f, num4, num4);
				NNMDEFLLNBF = HOAOLPGEBKJ;
			}
			if (CHLJMEPFJOK == 1 && ODOAPLMOJPD == 2)
			{
				num = -400f;
				num2 = 125f;
				num3 = 125f;
				DFLLBNMHHIH();
				FKANHDIMMBJ[HOAOLPGEBKJ].ICGNAJFLAHL(3, "Furniture", num, num2, num4, num4);
				num2 -= num3;
				DFLLBNMHHIH();
				FKANHDIMMBJ[HOAOLPGEBKJ].ICGNAJFLAHL(2, "Selection", num, num2, num4, num4);
				FKANHDIMMBJ[HOAOLPGEBKJ].NIPPKFCACOL();
				num2 -= num3;
				DFLLBNMHHIH();
				FKANHDIMMBJ[HOAOLPGEBKJ].ICGNAJFLAHL(2, "Layout", num, num2, num4, num4);
				num2 -= num3;
				num = 400f;
				num2 = 150f;
				DFLLBNMHHIH();
				FKANHDIMMBJ[HOAOLPGEBKJ].ICGNAJFLAHL(3, "Weapons", num, num2, num4, num4);
				num2 -= num3;
				DFLLBNMHHIH();
				FKANHDIMMBJ[HOAOLPGEBKJ].ICGNAJFLAHL(2, "Selection", num, num2, num4, num4);
				FKANHDIMMBJ[HOAOLPGEBKJ].NIPPKFCACOL();
				num2 -= num3;
				DFLLBNMHHIH();
				FKANHDIMMBJ[HOAOLPGEBKJ].ICGNAJFLAHL(2, "Layout", num, num2, num4, num4);
				num2 -= num3;
				DFLLBNMHHIH();
				FKANHDIMMBJ[HOAOLPGEBKJ].ICGNAJFLAHL(2, "Combat Style", 0f, 225f, num4, num4);
				DFLLBNMHHIH();
				FKANHDIMMBJ[HOAOLPGEBKJ].ICGNAJFLAHL(2, "Tether", 0f, -225f, num4, num4);
			}
			if (CHLJMEPFJOK == 2)
			{
				DFLLBNMHHIH();
				FKANHDIMMBJ[HOAOLPGEBKJ].ICGNAJFLAHL(2, "Preset", 0f, 230f, num4, num4);
				DFLLBNMHHIH();
				FKANHDIMMBJ[HOAOLPGEBKJ].ICGNAJFLAHL(2, "Format", -260f, 130f, num4, num4);
				DFLLBNMHHIH();
				FKANHDIMMBJ[HOAOLPGEBKJ].ICGNAJFLAHL(2, "Aim", -260f, 30f, num4, num4);
				DFLLBNMHHIH();
				FKANHDIMMBJ[HOAOLPGEBKJ].ICGNAJFLAHL(3, "Time Limit", -260f, -70f, num4, num4);
				DFLLBNMHHIH();
				FKANHDIMMBJ[HOAOLPGEBKJ].ICGNAJFLAHL(2, "Reward", -260f, -170f, num4, num4);
				DFLLBNMHHIH();
				FKANHDIMMBJ[HOAOLPGEBKJ].ICGNAJFLAHL(2, "Rules", 260f, 130f, num4, num4);
				DFLLBNMHHIH();
				FKANHDIMMBJ[HOAOLPGEBKJ].ICGNAJFLAHL(2, "Falls", 260f, 30f, num4, num4);
				DFLLBNMHHIH();
				FKANHDIMMBJ[HOAOLPGEBKJ].ICGNAJFLAHL(2, "Stoppage", 260f, -70f, num4, num4);
				DFLLBNMHHIH();
				FKANHDIMMBJ[HOAOLPGEBKJ].ICGNAJFLAHL(2, "Count Outs", 260f, -170f, num4, num4);
			}
			_ = CHLJMEPFJOK;
			_ = 3;
			if (CHLJMEPFJOK == 4)
			{
				DFLLBNMHHIH();
				FKANHDIMMBJ[HOAOLPGEBKJ].ICGNAJFLAHL(2, "Category", -220f, -130f * NAEEIFNFBBO.DOFPCPKMACA, num4, num4);
				DFLLBNMHHIH();
				FKANHDIMMBJ[HOAOLPGEBKJ].ICGNAJFLAHL(2, "Script", 220f, -130f * NAEEIFNFBBO.DOFPCPKMACA, num4, num4);
			}
			if (NAEEIFNFBBO.CBMHGKFFHJE > 0 && Progress.show[Progress.date] == 4)
			{
				for (int j = 1; j <= HOAOLPGEBKJ; j++)
				{
					FKANHDIMMBJ[j].AHBNKMMMGFI = 0;
				}
			}
		}
		if (FAKHAFKOBPB == 15)
		{
			DFLLBNMHHIH();
			FKANHDIMMBJ[HOAOLPGEBKJ].ICGNAJFLAHL(1, "Roster", 0f, -275f, num4, num4);
			num = 400f;
			num2 = 100f;
			num4 = 1.4f;
			DFLLBNMHHIH();
			FKANHDIMMBJ[HOAOLPGEBKJ].ICGNAJFLAHL(2, "Name", num, num2, num4, num4);
			num2 -= 100f;
			DFLLBNMHHIH();
			FKANHDIMMBJ[HOAOLPGEBKJ].ICGNAJFLAHL(2, "Home Territory", num, num2, num4, num4);
			num2 -= 100f;
			DFLLBNMHHIH();
			FKANHDIMMBJ[HOAOLPGEBKJ].ICGNAJFLAHL(3, "Ratings", num, num2, num4, num4);
			num2 -= 100f;
			DFLLBNMHHIH();
			FKANHDIMMBJ[HOAOLPGEBKJ].ICGNAJFLAHL(2, "Bank", num, num2, num4, num4);
			num2 -= 100f;
			num = -400f;
			num2 = 100f;
			num4 = 1.4f;
			if (Characters.fed >= 1 && Characters.fed <= Characters.school)
			{
				DFLLBNMHHIH();
				FKANHDIMMBJ[HOAOLPGEBKJ].ICGNAJFLAHL(5, Characters.fedData[Characters.fed].beltName[1], num, num2, num4, num4);
				num2 -= 100f;
				DFLLBNMHHIH();
				FKANHDIMMBJ[HOAOLPGEBKJ].ICGNAJFLAHL(5, Characters.fedData[Characters.fed].beltName[2], num, num2, num4, num4);
				num2 -= 100f;
				DFLLBNMHHIH();
				FKANHDIMMBJ[HOAOLPGEBKJ].ICGNAJFLAHL(5, Characters.fedData[Characters.fed].beltName[3], num, num2, num4, num4);
				num2 -= 100f;
				if (Characters.fed != 8)
				{
					DFLLBNMHHIH();
					FKANHDIMMBJ[HOAOLPGEBKJ].ICGNAJFLAHL(5, Characters.fedData[Characters.fed].beltName[4], num, num2, num4, num4);
				}
			}
		}
		if (FAKHAFKOBPB == 20)
		{
			if (NAEEIFNFBBO.CBMHGKFFHJE == 2)
			{
				DFLLBNMHHIH();
				FKANHDIMMBJ[HOAOLPGEBKJ].ICGNAJFLAHL(1, "Roster", -350f, -180f, 1.4f, 1.4f);
				DFLLBNMHHIH();
				FKANHDIMMBJ[HOAOLPGEBKJ].ICGNAJFLAHL(1, "Map", 0f, -180f, 1.4f, 1.4f);
				DFLLBNMHHIH();
				FKANHDIMMBJ[HOAOLPGEBKJ].ICGNAJFLAHL(1, "Database", 350f, -180f, 1.4f, 1.4f);
			}
			else
			{
				DFLLBNMHHIH();
				FKANHDIMMBJ[HOAOLPGEBKJ].ICGNAJFLAHL(1, "Roster", -350f, -180f, 1.4f, 1.4f);
				DFLLBNMHHIH();
				FKANHDIMMBJ[HOAOLPGEBKJ].ICGNAJFLAHL(1, "Gimmick", 0f, -180f, 1.4f, 1.4f);
				DFLLBNMHHIH();
				FKANHDIMMBJ[HOAOLPGEBKJ].ICGNAJFLAHL(1, "Database", 350f, -180f, 1.4f, 1.4f);
			}
			if (NAEEIFNFBBO.CBMHGKFFHJE == 1 && NAEEIFNFBBO.EPNLHPHFEOB >= 0 && Progress.hours >= 6)
			{
				DFLLBNMHHIH();
				FKANHDIMMBJ[HOAOLPGEBKJ].ICGNAJFLAHL(1, "> Proceed >", 175f, -280f, 1.4f, 1.4f);
				if (JAKMHECDDBI() > 0)
				{
					NNMDEFLLNBF = HOAOLPGEBKJ;
				}
				DFLLBNMHHIH();
				FKANHDIMMBJ[HOAOLPGEBKJ].ICGNAJFLAHL(1, "> Roam >", -175f, -280f, 1.4f, 1.4f);
				if (JAKMHECDDBI() > 0 && NAEEIFNFBBO.EPNLHPHFEOB > 0)
				{
					NNMDEFLLNBF = HOAOLPGEBKJ;
				}
			}
			else
			{
				string nMKKHDOGOGA4 = "> Proceed >";
				if (NAEEIFNFBBO.CBMHGKFFHJE == 2 && Progress.show[Progress.date] > 0)
				{
					nMKKHDOGOGA4 = "> Card >";
				}
				DFLLBNMHHIH();
				FKANHDIMMBJ[HOAOLPGEBKJ].ICGNAJFLAHL(1, nMKKHDOGOGA4, 0f, -280f, 1.6f, 1.6f);
				if (JAKMHECDDBI() > 0)
				{
					NNMDEFLLNBF = HOAOLPGEBKJ;
				}
			}
		}
		if (FAKHAFKOBPB == 50)
		{
			if (ODOAPLMOJPD == 0 && FFCEGMEAIBP.LOBDMDPMFLK != 0)
			{
				num2 = 120f;
				num3 = 100f;
				num2 = ((FFCEGMEAIBP.OHBEGHIIHJB > 0 || FFCEGMEAIBP.NJPKCMBLMLG == -26) ? ((HKJOAJOKOIJ.NAADDLFFIHG[HKJOAJOKOIJ.EMLDNFEIKCK].BPJFLJPKKJK <= 0) ? 170f : 220f) : ((NAEEIFNFBBO.CBMHGKFFHJE != 1) ? 220f : 170f));
				DFLLBNMHHIH();
				FKANHDIMMBJ[HOAOLPGEBKJ].ICGNAJFLAHL(1, "> Resume >", 0f, num2, num4, num4);
				num2 -= num3 + 20f;
				DFLLBNMHHIH();
				FKANHDIMMBJ[HOAOLPGEBKJ].ICGNAJFLAHL(1, "Camera", 0f, num2, num4, num4);
				num2 -= num3;
				if (FFCEGMEAIBP.OHBEGHIIHJB > 0 || FFCEGMEAIBP.NJPKCMBLMLG == -26)
				{
					if (HKJOAJOKOIJ.NAADDLFFIHG[HKJOAJOKOIJ.EMLDNFEIKCK].BPJFLJPKKJK > 0)
					{
						DFLLBNMHHIH();
						FKANHDIMMBJ[HOAOLPGEBKJ].ICGNAJFLAHL(1, "Controls", 0f, num2, num4, num4);
						num2 -= num3;
					}
					DFLLBNMHHIH();
					FKANHDIMMBJ[HOAOLPGEBKJ].ICGNAJFLAHL(1, "Repeat Instruction", 0f, num2, num4, num4);
					num2 -= num3;
					if (FFCEGMEAIBP.OHBEGHIIHJB <= 1 || FFCEGMEAIBP.LOBDMDPMFLK <= 1)
					{
						FKANHDIMMBJ[HOAOLPGEBKJ].AHBNKMMMGFI = 0;
					}
				}
				else
				{
					if (NAEEIFNFBBO.CBMHGKFFHJE == 0 || NAEEIFNFBBO.CBMHGKFFHJE == 2)
					{
						DFLLBNMHHIH();
						FKANHDIMMBJ[HOAOLPGEBKJ].ICGNAJFLAHL(1, "Interference", 0f, num2, num4, num4);
						num2 -= num3;
						if (NAEEIFNFBBO.CBMHGKFFHJE == 1 || NAEEIFNFBBO.EKFJCKLKELN == 1 || FFCEGMEAIBP.LOBDMDPMFLK == 1 || FFCEGMEAIBP.OHBEGHIIHJB > 0 || (NAEEIFNFBBO.CBMHGKFFHJE == 2 && Characters.fed != Progress.fed) || NJBJIIIACEP.NBBBLJDBLNM >= NAEEIFNFBBO.ILLMCDIFFON)
						{
							FKANHDIMMBJ[HOAOLPGEBKJ].AHBNKMMMGFI = 0;
						}
					}
					if (FFCEGMEAIBP.LOBDMDPMFLK < 0)
					{
						DFLLBNMHHIH();
						FKANHDIMMBJ[HOAOLPGEBKJ].ICGNAJFLAHL(1, "Restart", 0f, num2, num4, num4);
						num2 -= num3;
						if (NAEEIFNFBBO.CBMHGKFFHJE == 1)
						{
							FKANHDIMMBJ[HOAOLPGEBKJ].AHBNKMMMGFI = 0;
						}
						if (FFCEGMEAIBP.JMBGHDFADHN >= 5 && FFCEGMEAIBP.JMBGHDFADHN <= 7)
						{
							FKANHDIMMBJ[HOAOLPGEBKJ].AHBNKMMMGFI = 0;
						}
						if (NAEEIFNFBBO.CBMHGKFFHJE > 0 && Progress.show[Progress.date] == 4)
						{
							FKANHDIMMBJ[HOAOLPGEBKJ].AHBNKMMMGFI = 0;
						}
						if (FFCEGMEAIBP.EBMPAEBEMNE == -2)
						{
							FKANHDIMMBJ[HOAOLPGEBKJ].AHBNKMMMGFI = 0;
						}
						if (NAEEIFNFBBO.CBMHGKFFHJE > 0 && FFCEGMEAIBP.NLJFOIHFDCN > 0)
						{
							FKANHDIMMBJ[HOAOLPGEBKJ].AHBNKMMMGFI = 0;
						}
					}
					else
					{
						DFLLBNMHHIH();
						FKANHDIMMBJ[HOAOLPGEBKJ].ICGNAJFLAHL(1, "Simulate Result", 0f, num2, num4, num4);
						num2 -= num3;
						if (FFCEGMEAIBP.LOBDMDPMFLK == 1)
						{
							FKANHDIMMBJ[HOAOLPGEBKJ].AHBNKMMMGFI = 0;
						}
					}
				}
				num2 -= 20f;
				DFLLBNMHHIH();
				FKANHDIMMBJ[HOAOLPGEBKJ].ICGNAJFLAHL(1, "< Quit <", 0f, num2, num4, num4);
			}
			if (ODOAPLMOJPD == 0 && FFCEGMEAIBP.LOBDMDPMFLK == 0)
			{
				num2 = 170f;
				num3 = 100f;
				DFLLBNMHHIH();
				FKANHDIMMBJ[HOAOLPGEBKJ].ICGNAJFLAHL(1, "> Resume >", 0f, num2, num4, num4);
				num2 -= num3 + 20f;
				DFLLBNMHHIH();
				FKANHDIMMBJ[HOAOLPGEBKJ].ICGNAJFLAHL(1, "Camera", 0f, num2, num4, num4);
				num2 -= num3;
				DFLLBNMHHIH();
				FKANHDIMMBJ[HOAOLPGEBKJ].ICGNAJFLAHL(1, "Map", 0f, num2, num4, num4);
				num2 -= num3 + 20f;
				DFLLBNMHHIH();
				FKANHDIMMBJ[HOAOLPGEBKJ].ICGNAJFLAHL(1, "< Exit <", 0f, num2, num4, num4);
			}
			if (ODOAPLMOJPD == 1)
			{
				if (NAEEIFNFBBO.KOJHOLFFKFG > 0)
				{
					num = 200f;
					num2 = 220f;
					num3 = 115f;
					num4 = 1.5f;
					DFLLBNMHHIH();
					FKANHDIMMBJ[HOAOLPGEBKJ].ICGNAJFLAHL(2, "Scope", 0f - num, num2, num4, num4);
					num2 -= num3;
					DFLLBNMHHIH();
					FKANHDIMMBJ[HOAOLPGEBKJ].ICGNAJFLAHL(2, "Angle", 0f, num2, num4, num4);
					num2 -= num3;
					DFLLBNMHHIH();
					FKANHDIMMBJ[HOAOLPGEBKJ].ICGNAJFLAHL(3, "Zoom", 0f - num, num2, num4, num4);
					DFLLBNMHHIH();
					FKANHDIMMBJ[HOAOLPGEBKJ].ICGNAJFLAHL(3, "Height", num, num2, num4, num4);
					num2 -= num3;
					if (NAEEIFNFBBO.GAABAPFHBPM > 1)
					{
						DFLLBNMHHIH();
						FKANHDIMMBJ[HOAOLPGEBKJ].ICGNAJFLAHL(2, "Speed", 0f - num, num2, num4, num4);
					}
					else
					{
						DFLLBNMHHIH();
						FKANHDIMMBJ[HOAOLPGEBKJ].ICGNAJFLAHL(3, "Speed", 0f - num, num2, num4, num4);
					}
					DFLLBNMHHIH();
					FKANHDIMMBJ[HOAOLPGEBKJ].ICGNAJFLAHL(3, "Colour", num, num2, num4, num4);
					num2 -= num3;
					if (NAEEIFNFBBO.GAABAPFHBPM == 2)
					{
						FKANHDIMMBJ[HOAOLPGEBKJ].AHBNKMMMGFI = 0;
					}
					DFLLBNMHHIH();
					FKANHDIMMBJ[HOAOLPGEBKJ].ICGNAJFLAHL(2, "Distractions", num, 220f, num4, num4);
					DFLLBNMHHIH();
					FKANHDIMMBJ[HOAOLPGEBKJ].ICGNAJFLAHL(1, "> Resume >", 0f, num2, num4, num4);
				}
				else
				{
					num2 = 200f;
					num3 = 100f;
					num4 = 1.6f;
					DFLLBNMHHIH();
					FKANHDIMMBJ[HOAOLPGEBKJ].ICGNAJFLAHL(2, "Scope", 0f, num2, num4, num4);
					num2 -= num3;
					DFLLBNMHHIH();
					FKANHDIMMBJ[HOAOLPGEBKJ].ICGNAJFLAHL(2, "Angle", 0f, num2, num4, num4);
					num2 -= num3;
					DFLLBNMHHIH();
					FKANHDIMMBJ[HOAOLPGEBKJ].ICGNAJFLAHL(3, "Zoom", 0f, num2, num4, num4);
					num2 -= num3;
					DFLLBNMHHIH();
					FKANHDIMMBJ[HOAOLPGEBKJ].ICGNAJFLAHL(3, "Height", 0f, num2, num4, num4);
					num2 -= num3 + 15f;
					DFLLBNMHHIH();
					FKANHDIMMBJ[HOAOLPGEBKJ].ICGNAJFLAHL(1, "> Resume >", 0f, num2, num4, num4);
				}
			}
			if (ODOAPLMOJPD == 3)
			{
				num2 = 150f;
				num3 = 150f;
				num4 = 1.6f;
				DFLLBNMHHIH();
				FKANHDIMMBJ[HOAOLPGEBKJ].ICGNAJFLAHL(1, "< Cancel <", 0f, num2, num4, num4);
				num2 -= num3;
				DFLLBNMHHIH();
				FKANHDIMMBJ[HOAOLPGEBKJ].ICGNAJFLAHL(3, "Intruder", 0f, num2, num4, num4);
				FKANHDIMMBJ[HOAOLPGEBKJ].NIPPKFCACOL();
				num2 -= num3;
				DFLLBNMHHIH();
				FKANHDIMMBJ[HOAOLPGEBKJ].ICGNAJFLAHL(1, "> Request >", 0f, num2, num4, num4);
				num2 -= num3;
			}
		}
		if (FAKHAFKOBPB == 60)
		{
			Character character2 = Characters.c[Characters.edit];
			num = 400f;
			num2 = 220f;
			num3 = 100f;
			if (CHLJMEPFJOK == 1)
			{
				int num7 = 3;
				if (NAEEIFNFBBO.CBMHGKFFHJE > 0 && BCKLOCJPIMD != 3)
				{
					num7 = 6;
				}
				if (num7 == 6)
				{
					DFLLBNMHHIH();
					FKANHDIMMBJ[HOAOLPGEBKJ].ICGNAJFLAHL(2, "Popularity", num, num2, num4, num4);
					num2 -= num3;
				}
				else
				{
					DFLLBNMHHIH();
					FKANHDIMMBJ[HOAOLPGEBKJ].ICGNAJFLAHL(3, "Popularity", num, num2, num4, num4);
					num2 -= num3;
				}
				DFLLBNMHHIH();
				FKANHDIMMBJ[HOAOLPGEBKJ].ICGNAJFLAHL(num7, "Strength", num, num2, num4, num4);
				num2 -= num3;
				DFLLBNMHHIH();
				FKANHDIMMBJ[HOAOLPGEBKJ].ICGNAJFLAHL(num7, "Skill", num, num2, num4, num4);
				num2 -= num3;
				DFLLBNMHHIH();
				FKANHDIMMBJ[HOAOLPGEBKJ].ICGNAJFLAHL(num7, "Agility", num, num2, num4, num4);
				num2 -= num3;
				DFLLBNMHHIH();
				FKANHDIMMBJ[HOAOLPGEBKJ].ICGNAJFLAHL(num7, "Stamina", num, num2, num4, num4);
				num2 -= num3;
				if (num7 == 6)
				{
					DFLLBNMHHIH();
					FKANHDIMMBJ[HOAOLPGEBKJ].ICGNAJFLAHL(2, "Attitude", num, num2, num4, num4);
					num2 -= num3;
				}
				else
				{
					DFLLBNMHHIH();
					FKANHDIMMBJ[HOAOLPGEBKJ].ICGNAJFLAHL(3, "Attitude", num, num2, num4, num4);
					num2 -= num3;
				}
				num = -400f;
				num2 = 220f;
				DFLLBNMHHIH();
				FKANHDIMMBJ[HOAOLPGEBKJ].ICGNAJFLAHL(2, "Name", num, num2, num4, num4);
				num2 -= num3;
				DFLLBNMHHIH();
				FKANHDIMMBJ[HOAOLPGEBKJ].ICGNAJFLAHL(2, "Theme", num, num2, num4, num4);
				num2 -= num3;
				DFLLBNMHHIH();
				FKANHDIMMBJ[HOAOLPGEBKJ].ICGNAJFLAHL(3, "Theme Speed", num, num2, num4, num4);
				num2 -= num3;
				DFLLBNMHHIH();
				FKANHDIMMBJ[HOAOLPGEBKJ].ICGNAJFLAHL(2, "Lighting", num, num2, num4, num4);
				num2 -= num3;
				DFLLBNMHHIH();
				FKANHDIMMBJ[HOAOLPGEBKJ].ICGNAJFLAHL(2, "Pyro", num, num2, num4, num4);
				num2 -= num3;
				DFLLBNMHHIH();
				FKANHDIMMBJ[HOAOLPGEBKJ].ICGNAJFLAHL(2, "Prop", num, num2, num4, num4);
				FKANHDIMMBJ[HOAOLPGEBKJ].NIPPKFCACOL();
				num2 -= num3;
			}
			if (CHLJMEPFJOK == 2)
			{
				if (ODOAPLMOJPD == 0 || ODOAPLMOJPD == 50)
				{
					num = -400f;
					num2 = 220f;
					num3 = 100f;
					DFLLBNMHHIH();
					FKANHDIMMBJ[HOAOLPGEBKJ].ICGNAJFLAHL(2, "Gender", num, num2, num4, num4);
					num2 -= num3;
					DFLLBNMHHIH();
					FKANHDIMMBJ[HOAOLPGEBKJ].ICGNAJFLAHL(3, "Age", num, num2, num4, num4);
					num2 -= num3;
					DFLLBNMHHIH();
					FKANHDIMMBJ[HOAOLPGEBKJ].ICGNAJFLAHL(3, "Height", num, num2, num4, num4);
					num2 -= num3;
					DFLLBNMHHIH();
					FKANHDIMMBJ[HOAOLPGEBKJ].ICGNAJFLAHL(3, "Body Mass", num, num2, num4, num4);
					num2 -= num3;
					DFLLBNMHHIH();
					FKANHDIMMBJ[HOAOLPGEBKJ].ICGNAJFLAHL(3, "Muscle Mass", num, num2, num4, num4);
					num2 -= num3;
					DFLLBNMHHIH();
					FKANHDIMMBJ[HOAOLPGEBKJ].ICGNAJFLAHL(3, "Arm Mass", num, num2, num4, num4);
					num2 -= num3;
				}
				if (ODOAPLMOJPD == 0)
				{
					num = 375f;
					num2 = 175f;
					num3 = 150f;
					DFLLBNMHHIH();
					FKANHDIMMBJ[HOAOLPGEBKJ].ICGNAJFLAHL(1, "Wrestling", num, num2, num4, num4);
					num2 -= num3;
					DFLLBNMHHIH();
					FKANHDIMMBJ[HOAOLPGEBKJ].ICGNAJFLAHL(1, "Casual", num, num2, num4, num4);
					num2 -= num3;
					DFLLBNMHHIH();
					FKANHDIMMBJ[HOAOLPGEBKJ].ICGNAJFLAHL(1, "Referee", num, num2, num4, num4);
					num2 -= num3;
					DFLLBNMHHIH();
					FKANHDIMMBJ[HOAOLPGEBKJ].ICGNAJFLAHL(2, "Changing", num, -280f, num4, num4);
				}
				if (ODOAPLMOJPD == 50)
				{
					num = 400f;
					num2 = 220f;
					num3 = 100f;
					DFLLBNMHHIH();
					FKANHDIMMBJ[HOAOLPGEBKJ].ICGNAJFLAHL(1, "Hair", num, num2, num4, num4);
					num2 -= num3;
					DFLLBNMHHIH();
					FKANHDIMMBJ[HOAOLPGEBKJ].ICGNAJFLAHL(1, "Face", num, num2, num4, num4);
					num2 -= num3;
					DFLLBNMHHIH();
					FKANHDIMMBJ[HOAOLPGEBKJ].ICGNAJFLAHL(1, "Body", num, num2, num4, num4);
					num2 -= num3;
					DFLLBNMHHIH();
					FKANHDIMMBJ[HOAOLPGEBKJ].ICGNAJFLAHL(1, "Right Arm", num, num2, num4, num4);
					num2 -= num3;
					DFLLBNMHHIH();
					FKANHDIMMBJ[HOAOLPGEBKJ].ICGNAJFLAHL(1, "Left Arm", num, num2, num4, num4);
					num2 -= num3;
					DFLLBNMHHIH();
					FKANHDIMMBJ[HOAOLPGEBKJ].ICGNAJFLAHL(1, "Legs", num, num2, num4, num4);
					num2 -= num3;
				}
				if (ODOAPLMOJPD == 1)
				{
					DFLLBNMHHIH();
					FKANHDIMMBJ[HOAOLPGEBKJ].ICGNAJFLAHL(2, "Flesh", num, num2, num4, num4);
					num2 -= num3;
					DFLLBNMHHIH();
					FKANHDIMMBJ[HOAOLPGEBKJ].ICGNAJFLAHL(2, "Material", num, num2, num4, num4);
					num2 -= num3;
					DFLLBNMHHIH();
					FKANHDIMMBJ[HOAOLPGEBKJ].ICGNAJFLAHL(2, "Pattern", num, num2, num4, num4);
					num2 -= num3;
					DFLLBNMHHIH();
					FKANHDIMMBJ[HOAOLPGEBKJ].ICGNAJFLAHL(2, "Kneepads", num, num2, num4, num4);
					num2 -= num3;
					DFLLBNMHHIH();
					FKANHDIMMBJ[HOAOLPGEBKJ].ICGNAJFLAHL(2, "Footwear", num, num2, num4, num4);
					num2 -= num3;
					DFLLBNMHHIH();
					FKANHDIMMBJ[HOAOLPGEBKJ].ICGNAJFLAHL(2, "Laces", num, num2, num4, num4);
					num2 -= num3;
					num = -400f;
					num2 = -120f;
					DFLLBNMHHIH();
					FKANHDIMMBJ[HOAOLPGEBKJ].ICGNAJFLAHL(2, "Shape", num, num2, num4, num4);
					num2 -= num3;
					DFLLBNMHHIH();
					FKANHDIMMBJ[HOAOLPGEBKJ].ICGNAJFLAHL(3, "Length", num, num2, num4, num4);
					num2 -= num3;
				}
				if (ODOAPLMOJPD == 2)
				{
					DFLLBNMHHIH();
					FKANHDIMMBJ[HOAOLPGEBKJ].ICGNAJFLAHL(2, "Flesh", num, num2, num4, num4);
					num2 -= num3;
					DFLLBNMHHIH();
					FKANHDIMMBJ[HOAOLPGEBKJ].ICGNAJFLAHL(2, "Material", num, num2, num4, num4);
					num2 -= num3;
					DFLLBNMHHIH();
					FKANHDIMMBJ[HOAOLPGEBKJ].ICGNAJFLAHL(2, "Under Pattern", num, num2, num4, num4);
					num2 -= num3;
					DFLLBNMHHIH();
					FKANHDIMMBJ[HOAOLPGEBKJ].ICGNAJFLAHL(2, "Over Pattern", num, num2, num4, num4);
					num2 -= num3;
					DFLLBNMHHIH();
					FKANHDIMMBJ[HOAOLPGEBKJ].ICGNAJFLAHL(2, "Collar", num, num2, num4, num4);
					num2 -= num3;
					num = -400f;
					num2 = -120f;
					DFLLBNMHHIH();
					FKANHDIMMBJ[HOAOLPGEBKJ].ICGNAJFLAHL(2, "Shape", num, num2, num4, num4);
					num2 -= num3;
				}
				if (ODOAPLMOJPD == 3)
				{
					DFLLBNMHHIH();
					FKANHDIMMBJ[HOAOLPGEBKJ].ICGNAJFLAHL(2, "Face", num, num2, num4, num4);
					num2 -= num3;
					DFLLBNMHHIH();
					FKANHDIMMBJ[HOAOLPGEBKJ].ICGNAJFLAHL(2, "Beard", num, num2, num4, num4);
					num2 -= num3;
					DFLLBNMHHIH();
					FKANHDIMMBJ[HOAOLPGEBKJ].ICGNAJFLAHL(2, "Mask Base", num, num2, num4, num4);
					num2 -= num3;
					DFLLBNMHHIH();
					FKANHDIMMBJ[HOAOLPGEBKJ].ICGNAJFLAHL(2, "Mask Detail", num, num2, num4, num4);
					num2 -= num3;
					DFLLBNMHHIH();
					FKANHDIMMBJ[HOAOLPGEBKJ].ICGNAJFLAHL(2, "Accessory A", num, num2, num4, num4);
					num2 -= num3;
					DFLLBNMHHIH();
					FKANHDIMMBJ[HOAOLPGEBKJ].ICGNAJFLAHL(2, "Accessory B", num, num2, num4, num4);
					num2 -= num3;
					num = -400f;
					num2 = -120f;
					DFLLBNMHHIH();
					FKANHDIMMBJ[HOAOLPGEBKJ].ICGNAJFLAHL(2, "Head Shape", num, num2, num4, num4);
					num2 -= num3;
				}
				if (ODOAPLMOJPD == 8 || ODOAPLMOJPD == 11)
				{
					DFLLBNMHHIH();
					FKANHDIMMBJ[HOAOLPGEBKJ].ICGNAJFLAHL(2, "Flesh", num, num2, num4, num4);
					num2 -= num3;
					DFLLBNMHHIH();
					FKANHDIMMBJ[HOAOLPGEBKJ].ICGNAJFLAHL(2, "Material", num, num2, num4, num4);
					num2 -= num3;
					DFLLBNMHHIH();
					FKANHDIMMBJ[HOAOLPGEBKJ].ICGNAJFLAHL(2, "Elbow Pad", num, num2, num4, num4);
					num2 -= num3;
					DFLLBNMHHIH();
					FKANHDIMMBJ[HOAOLPGEBKJ].ICGNAJFLAHL(2, "Wristband", num, num2, num4, num4);
					num2 -= num3;
					DFLLBNMHHIH();
					FKANHDIMMBJ[HOAOLPGEBKJ].ICGNAJFLAHL(2, "Gloves", num, num2, num4, num4);
					num2 -= num3;
					num = -400f;
					num2 = -120f;
					DFLLBNMHHIH();
					FKANHDIMMBJ[HOAOLPGEBKJ].ICGNAJFLAHL(2, "Shape", num, num2, num4, num4);
					num2 -= num3;
				}
				if (ODOAPLMOJPD == 17)
				{
					DFLLBNMHHIH();
					FKANHDIMMBJ[HOAOLPGEBKJ].ICGNAJFLAHL(2, "Hairstyle", num, num2, num4, num4);
					num2 -= num3;
					DFLLBNMHHIH();
					FKANHDIMMBJ[HOAOLPGEBKJ].ICGNAJFLAHL(3, "Variation", num, num2, num4, num4);
					num2 -= num3;
					DFLLBNMHHIH();
					FKANHDIMMBJ[HOAOLPGEBKJ].ICGNAJFLAHL(2, "Extension", num, num2, num4, num4);
					num2 -= num3;
					DFLLBNMHHIH();
					FKANHDIMMBJ[HOAOLPGEBKJ].ICGNAJFLAHL(2, "Texture", num, num2, num4, num4);
					num2 -= num3;
					DFLLBNMHHIH();
					FKANHDIMMBJ[HOAOLPGEBKJ].ICGNAJFLAHL(2, "Shave", num, num2, num4, num4);
					num2 -= num3;
					num = -400f;
					num2 = -120f;
					DFLLBNMHHIH();
					FKANHDIMMBJ[HOAOLPGEBKJ].ICGNAJFLAHL(2, "Consistency", num, num2, num4, num4);
					num2 -= num3;
				}
			}
			if (CHLJMEPFJOK == 3)
			{
				if (ODOAPLMOJPD == 0)
				{
					DFLLBNMHHIH();
					FKANHDIMMBJ[HOAOLPGEBKJ].ICGNAJFLAHL(1, "Attacks", -400f, 0f, num4, num4);
					DFLLBNMHHIH();
					FKANHDIMMBJ[HOAOLPGEBKJ].ICGNAJFLAHL(1, "Crushes", -400f, -150f, num4, num4);
					DFLLBNMHHIH();
					FKANHDIMMBJ[HOAOLPGEBKJ].ICGNAJFLAHL(1, "Front Moves", 400f, 150f, num4, num4);
					DFLLBNMHHIH();
					FKANHDIMMBJ[HOAOLPGEBKJ].ICGNAJFLAHL(1, "Rear Moves", 400f, 0f, num4, num4);
					DFLLBNMHHIH();
					FKANHDIMMBJ[HOAOLPGEBKJ].ICGNAJFLAHL(1, "Ground Moves", 400f, -150f, num4, num4);
					DFLLBNMHHIH();
					FKANHDIMMBJ[HOAOLPGEBKJ].ICGNAJFLAHL(1, "Gestures", -400f, 150f, num4, num4);
				}
				if (ODOAPLMOJPD == 1)
				{
					num = -400f;
					num2 = 180f;
					num3 = 120f;
					DFLLBNMHHIH();
					FKANHDIMMBJ[HOAOLPGEBKJ].ICGNAJFLAHL(2, "Upper Attack", num, num2, num4, num4);
					FKANHDIMMBJ[HOAOLPGEBKJ].FFCNPGPALPD = MBLIOKEDHHB.DDIJBPJLEBF(character2.moveAttack[1]);
					num2 -= num3;
					DFLLBNMHHIH();
					FKANHDIMMBJ[HOAOLPGEBKJ].ICGNAJFLAHL(2, "Lower Attack", num, num2, num4, num4);
					FKANHDIMMBJ[HOAOLPGEBKJ].FFCNPGPALPD = MBLIOKEDHHB.DDIJBPJLEBF(character2.moveAttack[2]);
					num2 -= num3;
					DFLLBNMHHIH();
					FKANHDIMMBJ[HOAOLPGEBKJ].ICGNAJFLAHL(2, "Big Attack", num, num2, num4, num4);
					FKANHDIMMBJ[HOAOLPGEBKJ].FFCNPGPALPD = MBLIOKEDHHB.DDIJBPJLEBF(character2.moveAttack[3]);
					num2 -= num3;
					DFLLBNMHHIH();
					FKANHDIMMBJ[HOAOLPGEBKJ].ICGNAJFLAHL(2, "Running Attack", num, num2, num4, num4);
					FKANHDIMMBJ[HOAOLPGEBKJ].FFCNPGPALPD = MBLIOKEDHHB.DDIJBPJLEBF(character2.moveAttack[4]);
					num2 -= num3;
					num = 400f;
					num2 = 180f;
					num3 = 120f;
					DFLLBNMHHIH();
					FKANHDIMMBJ[HOAOLPGEBKJ].ICGNAJFLAHL(2, "Flying Attack", num, num2, num4, num4);
					FKANHDIMMBJ[HOAOLPGEBKJ].FFCNPGPALPD = MBLIOKEDHHB.DDIJBPJLEBF(character2.moveAttack[5]);
					num2 -= num3;
					DFLLBNMHHIH();
					FKANHDIMMBJ[HOAOLPGEBKJ].ICGNAJFLAHL(2, "Middle Rope Attack", num, num2, num4, num4);
					FKANHDIMMBJ[HOAOLPGEBKJ].FFCNPGPALPD = MBLIOKEDHHB.DDIJBPJLEBF(character2.moveAttack[6]);
					num2 -= num3;
					DFLLBNMHHIH();
					FKANHDIMMBJ[HOAOLPGEBKJ].ICGNAJFLAHL(2, "Springboard Attack", num, num2, num4, num4);
					FKANHDIMMBJ[HOAOLPGEBKJ].FFCNPGPALPD = MBLIOKEDHHB.DDIJBPJLEBF(character2.moveAttack[7]);
					num2 -= num3;
					DFLLBNMHHIH();
					FKANHDIMMBJ[HOAOLPGEBKJ].ICGNAJFLAHL(2, "Tope Attack", num, num2, num4, num4);
					FKANHDIMMBJ[HOAOLPGEBKJ].FFCNPGPALPD = MBLIOKEDHHB.DDIJBPJLEBF(character2.moveAttack[8]);
					num2 -= num3;
				}
				if (ODOAPLMOJPD == 2)
				{
					num = -400f;
					num2 = 120f;
					num3 = 120f;
					DFLLBNMHHIH();
					FKANHDIMMBJ[HOAOLPGEBKJ].ICGNAJFLAHL(2, "Stomp", num, num2, num4, num4);
					FKANHDIMMBJ[HOAOLPGEBKJ].FFCNPGPALPD = MBLIOKEDHHB.DDIJBPJLEBF(character2.moveCrush[2]);
					num2 -= num3;
					DFLLBNMHHIH();
					FKANHDIMMBJ[HOAOLPGEBKJ].ICGNAJFLAHL(2, "Big Crush", num, num2, num4, num4);
					FKANHDIMMBJ[HOAOLPGEBKJ].FFCNPGPALPD = MBLIOKEDHHB.DDIJBPJLEBF(character2.moveCrush[3]);
					num2 -= num3;
					DFLLBNMHHIH();
					FKANHDIMMBJ[HOAOLPGEBKJ].ICGNAJFLAHL(2, "Running Crush", num, num2, num4, num4);
					FKANHDIMMBJ[HOAOLPGEBKJ].FFCNPGPALPD = MBLIOKEDHHB.DDIJBPJLEBF(character2.moveCrush[4]);
					num2 -= num3;
					num = 400f;
					num2 = 180f;
					num3 = 120f;
					DFLLBNMHHIH();
					FKANHDIMMBJ[HOAOLPGEBKJ].ICGNAJFLAHL(2, "Flying Crush", num, num2, num4, num4);
					FKANHDIMMBJ[HOAOLPGEBKJ].FFCNPGPALPD = MBLIOKEDHHB.DDIJBPJLEBF(character2.moveCrush[5]);
					num2 -= num3;
					DFLLBNMHHIH();
					FKANHDIMMBJ[HOAOLPGEBKJ].ICGNAJFLAHL(2, "Middle Rope Crush", num, num2, num4, num4);
					FKANHDIMMBJ[HOAOLPGEBKJ].FFCNPGPALPD = MBLIOKEDHHB.DDIJBPJLEBF(character2.moveCrush[6]);
					num2 -= num3;
					DFLLBNMHHIH();
					FKANHDIMMBJ[HOAOLPGEBKJ].ICGNAJFLAHL(2, "Springboard Crush", num, num2, num4, num4);
					FKANHDIMMBJ[HOAOLPGEBKJ].FFCNPGPALPD = MBLIOKEDHHB.DDIJBPJLEBF(character2.moveCrush[7]);
					num2 -= num3;
					DFLLBNMHHIH();
					FKANHDIMMBJ[HOAOLPGEBKJ].ICGNAJFLAHL(2, "Tope Crush", num, num2, num4, num4);
					FKANHDIMMBJ[HOAOLPGEBKJ].FFCNPGPALPD = MBLIOKEDHHB.DDIJBPJLEBF(character2.moveCrush[8]);
					num2 -= num3;
				}
				if (ODOAPLMOJPD == 3)
				{
					num = -400f;
					num2 = 240f;
					num3 = 75f;
					num4 = 1.4f;
					DFLLBNMHHIH();
					FKANHDIMMBJ[HOAOLPGEBKJ].ICGNAJFLAHL(2, "Attack + Up", num, num2, num4, num4);
					FKANHDIMMBJ[HOAOLPGEBKJ].FFCNPGPALPD = MBLIOKEDHHB.DDIJBPJLEBF(character2.moveFront[1]);
					num2 -= num3;
					DFLLBNMHHIH();
					FKANHDIMMBJ[HOAOLPGEBKJ].ICGNAJFLAHL(2, "Attack + Centre", num, num2, num4, num4);
					FKANHDIMMBJ[HOAOLPGEBKJ].FFCNPGPALPD = MBLIOKEDHHB.DDIJBPJLEBF(character2.moveFront[2]);
					num2 -= num3;
					DFLLBNMHHIH();
					FKANHDIMMBJ[HOAOLPGEBKJ].ICGNAJFLAHL(2, "Attack + Side", num, num2, num4, num4);
					FKANHDIMMBJ[HOAOLPGEBKJ].FFCNPGPALPD = MBLIOKEDHHB.DDIJBPJLEBF(character2.moveFront[3]);
					num2 -= num3;
					DFLLBNMHHIH();
					FKANHDIMMBJ[HOAOLPGEBKJ].ICGNAJFLAHL(2, "Attack + Down", num, num2, num4, num4);
					FKANHDIMMBJ[HOAOLPGEBKJ].FFCNPGPALPD = MBLIOKEDHHB.DDIJBPJLEBF(character2.moveFront[4]);
					num2 -= num3;
					num2 -= 20f;
					DFLLBNMHHIH();
					FKANHDIMMBJ[HOAOLPGEBKJ].ICGNAJFLAHL(2, "Run + Up", num, num2, num4, num4);
					FKANHDIMMBJ[HOAOLPGEBKJ].FFCNPGPALPD = MBLIOKEDHHB.DDIJBPJLEBF(character2.moveFront[5]);
					num2 -= num3;
					DFLLBNMHHIH();
					FKANHDIMMBJ[HOAOLPGEBKJ].ICGNAJFLAHL(2, "Run + Centre", num, num2, num4, num4);
					FKANHDIMMBJ[HOAOLPGEBKJ].FFCNPGPALPD = MBLIOKEDHHB.DDIJBPJLEBF(character2.moveFront[6]);
					num2 -= num3;
					DFLLBNMHHIH();
					FKANHDIMMBJ[HOAOLPGEBKJ].ICGNAJFLAHL(2, "Run + Side", num, num2, num4, num4);
					FKANHDIMMBJ[HOAOLPGEBKJ].FFCNPGPALPD = MBLIOKEDHHB.DDIJBPJLEBF(character2.moveFront[7]);
					num2 -= num3;
					DFLLBNMHHIH();
					FKANHDIMMBJ[HOAOLPGEBKJ].ICGNAJFLAHL(2, "Run + Down", num, num2, num4, num4);
					FKANHDIMMBJ[HOAOLPGEBKJ].FFCNPGPALPD = MBLIOKEDHHB.DDIJBPJLEBF(character2.moveFront[8]);
					num2 -= num3;
					num = 400f;
					num2 = 240f;
					DFLLBNMHHIH();
					FKANHDIMMBJ[HOAOLPGEBKJ].ICGNAJFLAHL(2, "Pick + Up", num, num2, num4, num4);
					FKANHDIMMBJ[HOAOLPGEBKJ].FFCNPGPALPD = MBLIOKEDHHB.DDIJBPJLEBF(character2.moveFront[9]);
					num2 -= num3;
					DFLLBNMHHIH();
					FKANHDIMMBJ[HOAOLPGEBKJ].ICGNAJFLAHL(2, "Pick + Centre", num, num2, num4, num4);
					FKANHDIMMBJ[HOAOLPGEBKJ].FFCNPGPALPD = MBLIOKEDHHB.DDIJBPJLEBF(character2.moveFront[10]);
					num2 -= num3;
					DFLLBNMHHIH();
					FKANHDIMMBJ[HOAOLPGEBKJ].ICGNAJFLAHL(2, "Pick + Side", num, num2, num4, num4);
					FKANHDIMMBJ[HOAOLPGEBKJ].FFCNPGPALPD = MBLIOKEDHHB.DDIJBPJLEBF(character2.moveFront[11]);
					num2 -= num3;
					DFLLBNMHHIH();
					FKANHDIMMBJ[HOAOLPGEBKJ].ICGNAJFLAHL(2, "Pick + Down", num, num2, num4, num4);
					FKANHDIMMBJ[HOAOLPGEBKJ].FFCNPGPALPD = MBLIOKEDHHB.DDIJBPJLEBF(character2.moveFront[12]);
					num2 -= num3;
					num2 -= 20f;
					DFLLBNMHHIH();
					FKANHDIMMBJ[HOAOLPGEBKJ].ICGNAJFLAHL(2, "Momentum", num, num2, num4, num4);
					FKANHDIMMBJ[HOAOLPGEBKJ].FFCNPGPALPD = MBLIOKEDHHB.DDIJBPJLEBF(character2.moveFront[13]);
					num2 -= num3;
					DFLLBNMHHIH();
					FKANHDIMMBJ[HOAOLPGEBKJ].ICGNAJFLAHL(2, "Running", num, num2, num4, num4);
					FKANHDIMMBJ[HOAOLPGEBKJ].FFCNPGPALPD = MBLIOKEDHHB.DDIJBPJLEBF(character2.moveFront[14]);
					num2 -= num3;
					DFLLBNMHHIH();
					FKANHDIMMBJ[HOAOLPGEBKJ].ICGNAJFLAHL(2, "Flying", num, num2, num4, num4);
					FKANHDIMMBJ[HOAOLPGEBKJ].FFCNPGPALPD = MBLIOKEDHHB.DDIJBPJLEBF(character2.moveFront[15]);
					num2 -= num3;
					DFLLBNMHHIH();
					FKANHDIMMBJ[HOAOLPGEBKJ].ICGNAJFLAHL(2, "Special", num, num2, num4, num4);
					FKANHDIMMBJ[HOAOLPGEBKJ].FFCNPGPALPD = MBLIOKEDHHB.DDIJBPJLEBF(character2.moveFront[0]);
					num2 -= num3;
				}
				if (ODOAPLMOJPD == 4)
				{
					num = -400f;
					num2 = 220f;
					num3 = 90f;
					DFLLBNMHHIH();
					FKANHDIMMBJ[HOAOLPGEBKJ].ICGNAJFLAHL(2, "Attack + Centre", num, num2, num4, num4);
					FKANHDIMMBJ[HOAOLPGEBKJ].FFCNPGPALPD = MBLIOKEDHHB.DDIJBPJLEBF(character2.moveBack[1]);
					num2 -= num3;
					DFLLBNMHHIH();
					FKANHDIMMBJ[HOAOLPGEBKJ].ICGNAJFLAHL(2, "Attack + Direction", num, num2, num4, num4);
					FKANHDIMMBJ[HOAOLPGEBKJ].FFCNPGPALPD = MBLIOKEDHHB.DDIJBPJLEBF(character2.moveBack[2]);
					num2 -= num3;
					num2 -= 20f;
					DFLLBNMHHIH();
					FKANHDIMMBJ[HOAOLPGEBKJ].ICGNAJFLAHL(2, "Run + Centre", num, num2, num4, num4);
					FKANHDIMMBJ[HOAOLPGEBKJ].FFCNPGPALPD = MBLIOKEDHHB.DDIJBPJLEBF(character2.moveBack[3]);
					num2 -= num3;
					DFLLBNMHHIH();
					FKANHDIMMBJ[HOAOLPGEBKJ].ICGNAJFLAHL(2, "Run + Direction", num, num2, num4, num4);
					FKANHDIMMBJ[HOAOLPGEBKJ].FFCNPGPALPD = MBLIOKEDHHB.DDIJBPJLEBF(character2.moveBack[4]);
					num2 -= num3;
					num2 -= 20f;
					DFLLBNMHHIH();
					FKANHDIMMBJ[HOAOLPGEBKJ].ICGNAJFLAHL(2, "Pick + Centre", num, num2, num4, num4);
					FKANHDIMMBJ[HOAOLPGEBKJ].FFCNPGPALPD = MBLIOKEDHHB.DDIJBPJLEBF(character2.moveBack[5]);
					num2 -= num3;
					DFLLBNMHHIH();
					FKANHDIMMBJ[HOAOLPGEBKJ].ICGNAJFLAHL(2, "Pick + Direction", num, num2, num4, num4);
					FKANHDIMMBJ[HOAOLPGEBKJ].FFCNPGPALPD = MBLIOKEDHHB.DDIJBPJLEBF(character2.moveBack[6]);
					num2 -= num3;
					num = 400f;
					num2 = 220f;
					num3 = 100f;
					DFLLBNMHHIH();
					FKANHDIMMBJ[HOAOLPGEBKJ].ICGNAJFLAHL(2, "Rear Running", num, num2, num4, num4);
					FKANHDIMMBJ[HOAOLPGEBKJ].FFCNPGPALPD = MBLIOKEDHHB.DDIJBPJLEBF(character2.moveBack[7]);
					num2 -= num3;
					DFLLBNMHHIH();
					FKANHDIMMBJ[HOAOLPGEBKJ].ICGNAJFLAHL(2, "Rear Flying", num, num2, num4, num4);
					FKANHDIMMBJ[HOAOLPGEBKJ].FFCNPGPALPD = MBLIOKEDHHB.DDIJBPJLEBF(character2.moveBack[8]);
					num2 -= num3;
					DFLLBNMHHIH();
					FKANHDIMMBJ[HOAOLPGEBKJ].ICGNAJFLAHL(2, "Rear Special", num, num2, num4, num4);
					FKANHDIMMBJ[HOAOLPGEBKJ].FFCNPGPALPD = MBLIOKEDHHB.DDIJBPJLEBF(character2.moveBack[0]);
					num2 -= num3;
					num2 -= 30f;
					DFLLBNMHHIH();
					FKANHDIMMBJ[HOAOLPGEBKJ].ICGNAJFLAHL(2, "Corner", num, num2, num4, num4);
					FKANHDIMMBJ[HOAOLPGEBKJ].FFCNPGPALPD = MBLIOKEDHHB.DDIJBPJLEBF(character2.moveFront[16]);
					num2 -= num3;
				}
				if (ODOAPLMOJPD == 5)
				{
					num = -400f;
					num2 = 150f;
					num3 = 150f;
					DFLLBNMHHIH();
					FKANHDIMMBJ[HOAOLPGEBKJ].ICGNAJFLAHL(2, "Head x Attack", num, num2, num4, num4);
					FKANHDIMMBJ[HOAOLPGEBKJ].FFCNPGPALPD = MBLIOKEDHHB.DDIJBPJLEBF(character2.moveGround[1]);
					num2 -= num3;
					DFLLBNMHHIH();
					FKANHDIMMBJ[HOAOLPGEBKJ].ICGNAJFLAHL(2, "Head x Run", num, num2, num4, num4);
					FKANHDIMMBJ[HOAOLPGEBKJ].FFCNPGPALPD = MBLIOKEDHHB.DDIJBPJLEBF(character2.moveGround[2]);
					num2 -= num3;
					DFLLBNMHHIH();
					FKANHDIMMBJ[HOAOLPGEBKJ].ICGNAJFLAHL(2, "Head x Pick", num, num2, num4, num4);
					FKANHDIMMBJ[HOAOLPGEBKJ].FFCNPGPALPD = MBLIOKEDHHB.DDIJBPJLEBF(character2.moveGround[3]);
					num2 -= num3;
					num = 400f;
					num2 = 150f;
					DFLLBNMHHIH();
					FKANHDIMMBJ[HOAOLPGEBKJ].ICGNAJFLAHL(2, "Legs x Attack", num, num2, num4, num4);
					FKANHDIMMBJ[HOAOLPGEBKJ].FFCNPGPALPD = MBLIOKEDHHB.DDIJBPJLEBF(character2.moveGround[4]);
					num2 -= num3;
					DFLLBNMHHIH();
					FKANHDIMMBJ[HOAOLPGEBKJ].ICGNAJFLAHL(2, "Legs x Run", num, num2, num4, num4);
					FKANHDIMMBJ[HOAOLPGEBKJ].FFCNPGPALPD = MBLIOKEDHHB.DDIJBPJLEBF(character2.moveGround[5]);
					num2 -= num3;
					DFLLBNMHHIH();
					FKANHDIMMBJ[HOAOLPGEBKJ].ICGNAJFLAHL(2, "Legs x Pick", num, num2, num4, num4);
					FKANHDIMMBJ[HOAOLPGEBKJ].FFCNPGPALPD = MBLIOKEDHHB.DDIJBPJLEBF(character2.moveGround[6]);
					num2 -= num3;
				}
				if (ODOAPLMOJPD == 6)
				{
					num = 400f;
					num2 = 180f;
					num3 = 120f;
					DFLLBNMHHIH();
					FKANHDIMMBJ[HOAOLPGEBKJ].ICGNAJFLAHL(2, "Entrance", num, num2, num4, num4);
					FKANHDIMMBJ[HOAOLPGEBKJ].FFCNPGPALPD = MBLIOKEDHHB.LHFJJPOPIAA[character2.taunt[0]].CMECDGMCMLC;
					num2 -= num3;
					DFLLBNMHHIH();
					FKANHDIMMBJ[HOAOLPGEBKJ].ICGNAJFLAHL(2, "Taunt", num, num2, num4, num4);
					FKANHDIMMBJ[HOAOLPGEBKJ].FFCNPGPALPD = MBLIOKEDHHB.LHFJJPOPIAA[character2.taunt[1]].CMECDGMCMLC;
					num2 -= num3;
					DFLLBNMHHIH();
					FKANHDIMMBJ[HOAOLPGEBKJ].ICGNAJFLAHL(2, "Special", num, num2, num4, num4);
					FKANHDIMMBJ[HOAOLPGEBKJ].FFCNPGPALPD = MBLIOKEDHHB.LHFJJPOPIAA[character2.taunt[2]].CMECDGMCMLC;
					num2 -= num3;
					DFLLBNMHHIH();
					FKANHDIMMBJ[HOAOLPGEBKJ].ICGNAJFLAHL(2, "Celebration", num, num2, num4, num4);
					FKANHDIMMBJ[HOAOLPGEBKJ].FFCNPGPALPD = MBLIOKEDHHB.LHFJJPOPIAA[character2.taunt[3]].CMECDGMCMLC;
					num2 -= num3;
					num = -400f;
					num2 = 150f;
					num3 = 150f;
					DFLLBNMHHIH();
					FKANHDIMMBJ[HOAOLPGEBKJ].ICGNAJFLAHL(2, "Stance", num, num2, num4, num4);
					FKANHDIMMBJ[HOAOLPGEBKJ].FFCNPGPALPD = MBLIOKEDHHB.NBOFFKEAILK(character2.stance);
					num2 -= num3;
					DFLLBNMHHIH();
					FKANHDIMMBJ[HOAOLPGEBKJ].ICGNAJFLAHL(2, "Greeting", num, num2, num4, num4);
					FKANHDIMMBJ[HOAOLPGEBKJ].FFCNPGPALPD = MBLIOKEDHHB.LHFJJPOPIAA[character2.tauntWave].CMECDGMCMLC;
					num2 -= num3;
					DFLLBNMHHIH();
					FKANHDIMMBJ[HOAOLPGEBKJ].ICGNAJFLAHL(2, "Handshake", num, num2, num4, num4);
					FKANHDIMMBJ[HOAOLPGEBKJ].FFCNPGPALPD = MBLIOKEDHHB.EHHEOICHNME(character2.tauntHandshake);
				}
			}
			if (CHLJMEPFJOK == 4)
			{
				DFLLBNMHHIH();
				FKANHDIMMBJ[HOAOLPGEBKJ].ICGNAJFLAHL(2, "Manager", num, num2, num4, num4);
				num2 -= num3;
				DFLLBNMHHIH();
				FKANHDIMMBJ[HOAOLPGEBKJ].ICGNAJFLAHL(2, "Partner", num, num2, num4, num4);
				num2 -= num3;
				DFLLBNMHHIH();
				FKANHDIMMBJ[HOAOLPGEBKJ].ICGNAJFLAHL(2, "Story Friend", num, num2, num4, num4);
				num2 -= num3;
				DFLLBNMHHIH();
				FKANHDIMMBJ[HOAOLPGEBKJ].ICGNAJFLAHL(2, "Story Enemy", num, num2, num4, num4);
				num2 -= num3;
				DFLLBNMHHIH();
				FKANHDIMMBJ[HOAOLPGEBKJ].ICGNAJFLAHL(2, "Real Friend", num, num2, num4, num4);
				num2 -= num3;
				DFLLBNMHHIH();
				FKANHDIMMBJ[HOAOLPGEBKJ].ICGNAJFLAHL(2, "Real Enemy", num, num2, num4, num4);
				num2 -= num3;
				if (BCKLOCJPIMD == 4)
				{
					NNMDEFLLNBF = FFCEGMEAIBP.JAJNDBDHNGH;
				}
				num = -400f;
				num2 = 220f;
				DFLLBNMHHIH();
				FKANHDIMMBJ[HOAOLPGEBKJ].ICGNAJFLAHL(2, "Promotion", num, num2, num4, num4);
				num2 -= num3 + 5f;
				DFLLBNMHHIH();
				FKANHDIMMBJ[HOAOLPGEBKJ].ICGNAJFLAHL(2, "Role", num, num2, num4, num4);
				num2 -= num3 + 5f;
				DFLLBNMHHIH();
				FKANHDIMMBJ[HOAOLPGEBKJ].ICGNAJFLAHL(2, "Allegiance", num, num2, num4, num4);
				num2 -= num3 + 5f;
				DFLLBNMHHIH();
				FKANHDIMMBJ[HOAOLPGEBKJ].ICGNAJFLAHL(2, "Territory", num, num2, num4, num4);
				num2 -= num3 + 5f;
				DFLLBNMHHIH();
				FKANHDIMMBJ[HOAOLPGEBKJ].ICGNAJFLAHL(2, "Team Name", num, num2, num4, num4);
				num2 -= num3 + 5f;
			}
			if (CHLJMEPFJOK == 5)
			{
				num = 400f;
				num2 = 220f;
				num3 = 100f;
				DFLLBNMHHIH();
				FKANHDIMMBJ[HOAOLPGEBKJ].ICGNAJFLAHL(1, "Copy Build", num, num2, num4, num4);
				num2 -= num3 + 20f;
				DFLLBNMHHIH();
				FKANHDIMMBJ[HOAOLPGEBKJ].ICGNAJFLAHL(1, "Copy Wrestling", num, num2, num4, num4);
				num2 -= num3;
				DFLLBNMHHIH();
				FKANHDIMMBJ[HOAOLPGEBKJ].ICGNAJFLAHL(1, "Copy Casual", num, num2, num4, num4);
				num2 -= num3;
				DFLLBNMHHIH();
				FKANHDIMMBJ[HOAOLPGEBKJ].ICGNAJFLAHL(1, "Copy Referee", num, num2, num4, num4);
				num2 -= num3 + 20f;
				DFLLBNMHHIH();
				FKANHDIMMBJ[HOAOLPGEBKJ].ICGNAJFLAHL(1, "Copy Moves", num, num2, num4, num4);
				num2 -= num3;
				num = -400f;
				num2 = 100f;
				num3 = 200f;
				DFLLBNMHHIH();
				FKANHDIMMBJ[HOAOLPGEBKJ].ICGNAJFLAHL(1, "Revert Changes", num, num2, num4, num4);
				num2 -= num3;
				DFLLBNMHHIH();
				FKANHDIMMBJ[HOAOLPGEBKJ].ICGNAJFLAHL(1, "Restore Default", num, num2, num4, num4);
			}
			if (ODOAPLMOJPD == -1)
			{
				num = 400f;
				num2 = 250f;
				num3 = 50f;
				num4 = 1f;
				if (AFPFGNKKIIG < 10)
				{
					num2 = AFPFGNKKIIG * 25;
				}
				for (int k = 0; k <= AFPFGNKKIIG; k++)
				{
					FKANHDIMMBJ[k + 1].ICGNAJFLAHL(0, PPBCJKNFNAH[k], num, num2, num4, num4);
					num2 -= num3;
				}
				NNMDEFLLNBF = EEIOBJNCHGN + 1;
				AHPLGEEOJEF();
			}
			if (ODOAPLMOJPD >= 0 && NAEEIFNFBBO.CBMHGKFFHJE > 0 && BCKLOCJPIMD != 3 && ((character2.agreement == 1 && CHLJMEPFJOK == 2) || (character2.agreement == 99 && CHLJMEPFJOK >= 2 && CHLJMEPFJOK <= 3)))
			{
				for (int l = 1; l <= HOAOLPGEBKJ; l++)
				{
					FKANHDIMMBJ[l].AHBNKMMMGFI = 0;
				}
			}
			if (ODOAPLMOJPD >= 0 && NAEEIFNFBBO.CBMHGKFFHJE == 1 && character2.clause == -1 && BCKLOCJPIMD != 3)
			{
				for (int m = 1; m <= HOAOLPGEBKJ; m++)
				{
					FKANHDIMMBJ[m].AHBNKMMMGFI = 0;
				}
			}
			if (ODOAPLMOJPD >= 0 && NAEEIFNFBBO.CBMHGKFFHJE == 2 && character2.clause == 1 && Characters.edit != Characters.star)
			{
				for (int n = 1; n <= HOAOLPGEBKJ; n++)
				{
					FKANHDIMMBJ[n].AHBNKMMMGFI = 0;
				}
			}
			if (CHLJMEPFJOK == 1)
			{
				for (int num8 = 2; num8 <= 5; num8++)
				{
					FKANHDIMMBJ[num8].AHBNKMMMGFI = 1;
				}
			}
		}
		DADOHOENFJJ();
		if (JAKMHECDDBI() > 0 && HOAOLPGEBKJ > 0 && NNMDEFLLNBF == 0)
		{
			NNMDEFLLNBF = 1;
		}
		PGKOMOIMNJN = NNMDEFLLNBF;
		PIEMLEPEDFN = 0;
		MOIHOCAMOOE.GAHGPNAADHF = 0;
		OMNBAENKANN = 0;
		ANCKPGPLICF = 0;
		GPGJCPOJCEP = 0;
		CMOMBJMMOBK = 0f;
		HKJOAJOKOIJ.LMADDGDMBGB = 10f;
		Debug.Log("Loaded " + HOAOLPGEBKJ + " options for screen=" + FAKHAFKOBPB + " tab=" + CHLJMEPFJOK + " page=" + ODOAPLMOJPD);
	}

	public static void LKCDENJNCHL(int CDKDONNAINA)
	{
		OOALKMBMEJK = CDKDONNAINA;
		OJCFNIBGICE = new GLFLKKANOBF[OOALKMBMEJK + 1];
		for (KJELLNJFNGO = 0; KJELLNJFNGO <= OOALKMBMEJK; KJELLNJFNGO++)
		{
			OJCFNIBGICE[KJELLNJFNGO] = new GLFLKKANOBF();
			OJCFNIBGICE[KJELLNJFNGO].OBNCGADJCOK(KJELLNJFNGO);
		}
		KPLDCACEOPI();
		HCGENLMDGDH = new int[OOALKMBMEJK + 1];
		MGMFGCBPODA = new int[OOALKMBMEJK + 1];
	}

	public static void EHLDKHKMHNG()
	{
		for (KJELLNJFNGO = 1; KJELLNJFNGO <= HOAOLPGEBKJ; KJELLNJFNGO++)
		{
			if (FKANHDIMMBJ[KJELLNJFNGO].JGHBIPNIHBK != null)
			{
				UnityEngine.Object.Destroy(FKANHDIMMBJ[KJELLNJFNGO].JGHBIPNIHBK);
			}
		}
		HOAOLPGEBKJ = 0;
	}

	public static void JPFJOHGHHDL(Text JEIKHJMPJHC, int GHIAKNIHJBB, int JPAFEMPPADF)
	{
		float num = 1f;
		if (JEIKHJMPJHC.text.Length > JPAFEMPPADF)
		{
			num = (float)JPAFEMPPADF / (float)JEIKHJMPJHC.text.Length;
		}
		JEIKHJMPJHC.fontSize = Mathf.RoundToInt((float)GHIAKNIHJBB * num);
	}

	public static void KPLDCACEOPI()
	{
		for (int i = 0; i <= OOALKMBMEJK; i++)
		{
			OJCFNIBGICE[i].BBICLKGGIGB();
		}
	}

	public static void PIELJFKJFKF()
	{
		if (!(CMOMBJMMOBK > 10f) || PIEMLEPEDFN != 0 || OMNBAENKANN != 0 || MOIHOCAMOOE.DJGFBFPPGBC != 0)
		{
			return;
		}
		BJMGCKGNCHO bJMGCKGNCHO = HKJOAJOKOIJ.NAADDLFFIHG[HKJOAJOKOIJ.EMLDNFEIKCK];
		if (JAKMHECDDBI() > 0 && bJMGCKGNCHO.BPJFLJPKKJK > 1)
		{
			JCHEJAJJCMJ(bJMGCKGNCHO.IMBKMMOCBBF, bJMGCKGNCHO.PNLIFOBMMGG);
		}
		for (KJELLNJFNGO = 1; KJELLNJFNGO <= HOAOLPGEBKJ; KJELLNJFNGO++)
		{
			FKANHDIMMBJ[KJELLNJFNGO].CLMDCNDEBGD = 0f;
			if (FAKHAFKOBPB > 0 && Input.GetMouseButton(2))
			{
				FKANHDIMMBJ[KJELLNJFNGO].PIELJFKJFKF(Input.mousePosition.x, Input.mousePosition.y);
				FKANHDIMMBJ[KJELLNJFNGO].CLMDCNDEBGD = 0f;
			}
			if (HKJOAJOKOIJ.FOLLJNEILME > 0f)
			{
				FKANHDIMMBJ[KJELLNJFNGO].PIELJFKJFKF(HKJOAJOKOIJ.IIBEHPPGPBA, HKJOAJOKOIJ.DNIILDMMLPC);
			}
			if (HKJOAJOKOIJ.EOOBMIDCKIF > 0f)
			{
				FKANHDIMMBJ[KJELLNJFNGO].PIELJFKJFKF(HKJOAJOKOIJ.GMCCPOAIBHC, HKJOAJOKOIJ.MINFPCEENFN);
			}
			if (JAKMHECDDBI() > 0 && bJMGCKGNCHO.BPJFLJPKKJK > 1 && KJELLNJFNGO == NNMDEFLLNBF && FKANHDIMMBJ[KJELLNJFNGO].CLMDCNDEBGD == 0f)
			{
				FKANHDIMMBJ[KJELLNJFNGO].CLMDCNDEBGD = HKJOAJOKOIJ.OKONCBHAPBF(bJMGCKGNCHO);
				if (FKANHDIMMBJ[KJELLNJFNGO].CLMDCNDEBGD != 0f)
				{
					FKANHDIMMBJ[KJELLNJFNGO].AAPMLHAGBGF = (0f - FKANHDIMMBJ[KJELLNJFNGO].CLMDCNDEBGD) * 2f;
				}
			}
			if (FKANHDIMMBJ[KJELLNJFNGO].CLMDCNDEBGD != 0f)
			{
				HPHPNJIGCDC = 1f;
				if (FKANHDIMMBJ[KJELLNJFNGO].BPJFLJPKKJK == 1 || FKANHDIMMBJ[KJELLNJFNGO].BPJFLJPKKJK == 5)
				{
					if (FKANHDIMMBJ[KJELLNJFNGO].CLMDCNDEBGD < 0f)
					{
						FKANHDIMMBJ[KJELLNJFNGO].CLMDCNDEBGD = -0.5f;
						FKANHDIMMBJ[KJELLNJFNGO].AAPMLHAGBGF = (0f - FKANHDIMMBJ[KJELLNJFNGO].CLMDCNDEBGD) * 2f;
					}
					if (FKANHDIMMBJ[KJELLNJFNGO].CLMDCNDEBGD > 0f)
					{
						FKANHDIMMBJ[KJELLNJFNGO].CLMDCNDEBGD = 0.5f;
						FKANHDIMMBJ[KJELLNJFNGO].AAPMLHAGBGF = (0f - FKANHDIMMBJ[KJELLNJFNGO].CLMDCNDEBGD) * 2f;
					}
				}
			}
		}
		if (NNMDEFLLNBF != PGKOMOIMNJN && FAKHAFKOBPB != -1 && FAKHAFKOBPB != 12)
		{
			CHLPMKEGJBJ.DNNPEAOCDOG(CHLPMKEGJBJ.ONLPNAANOAH, 0f, 0.5f);
		}
	}

	public static void OPBBKBAJJHA()
	{
		PIELJFKJFKF();
		BJMGCKGNCHO bJMGCKGNCHO = HKJOAJOKOIJ.NAADDLFFIHG[HKJOAJOKOIJ.EMLDNFEIKCK];
		if (ODOAPLMOJPD == 0)
		{
			if (NEGAFEHECNL.AMCLNFMODCL() > 0)
			{
				FKANHDIMMBJ[HOAOLPGEBKJ].AHBNKMMMGFI = 0;
			}
			for (int i = 1; i <= HOAOLPGEBKJ; i++)
			{
				if (FKANHDIMMBJ[i].CLMDCNDEBGD == 0f || PIEMLEPEDFN != 0)
				{
					continue;
				}
				if (FKANHDIMMBJ[i].AHBNKMMMGFI > 0)
				{
					PIEMLEPEDFN = 1;
					if (i == HOAOLPGEBKJ)
					{
						CHLPMKEGJBJ.DNNPEAOCDOG(CHLPMKEGJBJ.AKLKPBJBEBK, 1f);
					}
					else if (FKANHDIMMBJ[i].NKEDCLBOOMJ == "Map")
					{
						CHLPMKEGJBJ.DNNPEAOCDOG(CHLPMKEGJBJ.CPJAPKAKGEE[1], -0.1f);
					}
					else
					{
						CHLPMKEGJBJ.DNNPEAOCDOG(CHLPMKEGJBJ.PAJJMPLBDPL, 1f);
					}
					if (i == HOAOLPGEBKJ && NAEEIFNFBBO.GAABAPFHBPM == 10)
					{
						PIEMLEPEDFN = 5;
					}
				}
				else if (HKJOAJOKOIJ.LMADDGDMBGB == 0f)
				{
					CHLPMKEGJBJ.DNNPEAOCDOG(CHLPMKEGJBJ.LCJFMEAFLBH, 1f);
					HKJOAJOKOIJ.LMADDGDMBGB = 10f;
				}
			}
			if ((bJMGCKGNCHO.PBCGIACDENG() > 0 || Input.GetKeyDown(KeyCode.Escape)) && HKJOAJOKOIJ.LMADDGDMBGB == 0f && PIEMLEPEDFN == 0)
			{
				CHLPMKEGJBJ.DNNPEAOCDOG(CHLPMKEGJBJ.AKLKPBJBEBK);
				HKJOAJOKOIJ.LMADDGDMBGB = 10f;
				FIIAPDCOMBN(0);
			}
			if (PIEMLEPEDFN >= 5)
			{
				int nNMDEFLLNBF = NNMDEFLLNBF;
				int hOAOLPGEBKJ = HOAOLPGEBKJ;
				string nKEDCLBOOMJ = FKANHDIMMBJ[nNMDEFLLNBF].NKEDCLBOOMJ;
				if (nNMDEFLLNBF == 1)
				{
					FIIAPDCOMBN(0);
				}
				if (nNMDEFLLNBF > 1 && nNMDEFLLNBF < hOAOLPGEBKJ)
				{
					if (nKEDCLBOOMJ == "Camera")
					{
						ODOAPLMOJPD = 1;
						ICGNAJFLAHL();
					}
					if (nKEDCLBOOMJ == "Controls")
					{
						ODOAPLMOJPD = 2;
						ICGNAJFLAHL();
					}
					if (nKEDCLBOOMJ == "Interference")
					{
						ODOAPLMOJPD = 3;
						ICGNAJFLAHL();
					}
					if (nKEDCLBOOMJ == "Map")
					{
						ODOAPLMOJPD = 4;
						ICGNAJFLAHL();
					}
					if (nKEDCLBOOMJ == "Repeat Instruction")
					{
						if (NEGAFEHECNL.LODPJDDLEKI >= 1 && NEGAFEHECNL.LODPJDDLEKI <= 30)
						{
							NEGAFEHECNL.BLJNNEDCMEI(NEGAFEHECNL.LODPJDDLEKI);
						}
						else
						{
							NEGAFEHECNL.BLJNNEDCMEI(FFCEGMEAIBP.OHBEGHIIHJB - 1);
						}
						FIIAPDCOMBN(0);
					}
					if (nKEDCLBOOMJ == "Simulate Result")
					{
						FFCEGMEAIBP.OLHNDCHLPMH();
						FIIAPDCOMBN(0);
					}
					if (nKEDCLBOOMJ == "Restart")
					{
						FFCEGMEAIBP.EAAIHKLJFCM();
						FIIAPDCOMBN(0);
					}
				}
				if (nNMDEFLLNBF == hOAOLPGEBKJ)
				{
					if (FFCEGMEAIBP.LOBDMDPMFLK != 0)
					{
						FFCEGMEAIBP.GEGCMDLMJAJ();
					}
					else
					{
						World.GEGCMDLMJAJ();
					}
				}
			}
		}
		if (ODOAPLMOJPD == 1)
		{
			int num = 1;
			BLNKDHIGFAN.GMJKGKDFHOH = Mathf.RoundToInt(FKANHDIMMBJ[num].ODONMLDCHHF(BLNKDHIGFAN.GMJKGKDFHOH, 1f, 60f, 0f, 2f, 1));
			if (BLNKDHIGFAN.GMJKGKDFHOH == 0)
			{
				FKANHDIMMBJ[num].FFCNPGPALPD = "Player(s) Only";
			}
			if (BLNKDHIGFAN.GMJKGKDFHOH == 1)
			{
				FKANHDIMMBJ[num].FFCNPGPALPD = "Relevant To Player(s)";
			}
			if (BLNKDHIGFAN.GMJKGKDFHOH == 2)
			{
				FKANHDIMMBJ[num].FFCNPGPALPD = "Contain All";
			}
			num = 2;
			BLNKDHIGFAN.ONOKPJKPEFL = Mathf.RoundToInt(FKANHDIMMBJ[num].ODONMLDCHHF(BLNKDHIGFAN.ONOKPJKPEFL, 1f, 60f, 0f, BLNKDHIGFAN.JECOJHEMKFP, 1));
			if (BLNKDHIGFAN.ONOKPJKPEFL == 0)
			{
				FKANHDIMMBJ[num].FFCNPGPALPD = "Manual";
			}
			if (BLNKDHIGFAN.ONOKPJKPEFL == 1)
			{
				FKANHDIMMBJ[num].FFCNPGPALPD = "Third Person";
			}
			if (BLNKDHIGFAN.ONOKPJKPEFL == 2)
			{
				FKANHDIMMBJ[num].FFCNPGPALPD = "Side Tracking";
			}
			if (BLNKDHIGFAN.ONOKPJKPEFL == 3)
			{
				FKANHDIMMBJ[num].FFCNPGPALPD = "Square";
			}
			if (BLNKDHIGFAN.ONOKPJKPEFL == 4)
			{
				FKANHDIMMBJ[num].FFCNPGPALPD = "Isometric";
			}
			if (BLNKDHIGFAN.ONOKPJKPEFL == 5)
			{
				FKANHDIMMBJ[num].FFCNPGPALPD = "Bird's Eye";
			}
			if (BLNKDHIGFAN.ONOKPJKPEFL == 6)
			{
				FKANHDIMMBJ[num].FFCNPGPALPD = "First Person";
			}
			if (BLNKDHIGFAN.ONOKPJKPEFL == 7)
			{
				if (World.arenaShape > 0)
				{
					FKANHDIMMBJ[num].FFCNPGPALPD = "Spectator";
				}
				else
				{
					FKANHDIMMBJ[num].FFCNPGPALPD = "CCTV";
				}
			}
			if (BLNKDHIGFAN.ONOKPJKPEFL == 8)
			{
				FKANHDIMMBJ[num].FFCNPGPALPD = "Random";
			}
			num = 3;
			BLNKDHIGFAN.JHGPIHNAADD = FKANHDIMMBJ[num].ODONMLDCHHF(BLNKDHIGFAN.JHGPIHNAADD, 0.05f, 10f, 1f, 3f, 0);
			FKANHDIMMBJ[num].FFCNPGPALPD = (FKANHDIMMBJ[num].DMDILKEPLDP * 100f).ToString("0") + "%";
			num = 4;
			BLNKDHIGFAN.AMMOCBAOABP = FKANHDIMMBJ[num].ODONMLDCHHF(BLNKDHIGFAN.AMMOCBAOABP, 0.05f, 10f, 0f, 1f, 0);
			FKANHDIMMBJ[num].FFCNPGPALPD = (FKANHDIMMBJ[num].DMDILKEPLDP * 100f).ToString("0") + "%";
			if (FKANHDIMMBJ[1].CLMDCNDEBGD != 0f || FKANHDIMMBJ[2].CLMDCNDEBGD != 0f || FKANHDIMMBJ[3].CLMDCNDEBGD != 0f || FKANHDIMMBJ[4].CLMDCNDEBGD != 0f)
			{
				BLNKDHIGFAN.GIBHLNFEPKE = 0f;
				BLNKDHIGFAN.DIJBHIAAIOF(1);
			}
			if (HOAOLPGEBKJ > 5)
			{
				if (NAEEIFNFBBO.GAABAPFHBPM > 1)
				{
					num = 5;
					NAEEIFNFBBO.NAIJHIHKJOP = FKANHDIMMBJ[num].ODONMLDCHHF(NAEEIFNFBBO.NAIJHIHKJOP, 1f, 60f, 1f, 3f, 1);
					if (NAEEIFNFBBO.NAIJHIHKJOP > 1f)
					{
						FKANHDIMMBJ[num].FFCNPGPALPD = "Fast Forward";
					}
					else
					{
						FKANHDIMMBJ[num].FFCNPGPALPD = "Normal";
					}
				}
				else
				{
					num = 5;
					NAEEIFNFBBO.NAIJHIHKJOP = FKANHDIMMBJ[num].ODONMLDCHHF(NAEEIFNFBBO.NAIJHIHKJOP, 0.1f, 10f, 1f, 2.1f, 0);
					FKANHDIMMBJ[num].FFCNPGPALPD = Mathf.RoundToInt(NAEEIFNFBBO.NAIJHIHKJOP * 100f) + "%";
				}
				if (NAEEIFNFBBO.NAIJHIHKJOP > 2f)
				{
					FKANHDIMMBJ[num].FFCNPGPALPD = "Smooth";
				}
				if (FAKHAFKOBPB == 50 && NAEEIFNFBBO.NAIJHIHKJOP > 2f)
				{
					MBLIOKEDHHB.MCJHGEHEPMD = 0.5f;
				}
				else
				{
					MBLIOKEDHHB.MCJHGEHEPMD = 1f;
				}
				MBLIOKEDHHB.GJGFOKOEANG = 1f / MBLIOKEDHHB.MCJHGEHEPMD;
				num = 6;
				BLNKDHIGFAN.HJOKIDPBKJL = FKANHDIMMBJ[num].ODONMLDCHHF(BLNKDHIGFAN.HJOKIDPBKJL, 5f, 10f, -100f, 25f, 0);
				BLNKDHIGFAN.HJOKIDPBKJL = Mathf.RoundToInt(BLNKDHIGFAN.HJOKIDPBKJL);
				FKANHDIMMBJ[num].FFCNPGPALPD = (BLNKDHIGFAN.HJOKIDPBKJL + 100f).ToString("0") + "%";
				if (FKANHDIMMBJ[num].HPHPNJIGCDC != 0)
				{
					BLNKDHIGFAN.OPLJCOFMGNO(BLNKDHIGFAN.HJOKIDPBKJL);
				}
				num = 7;
				BLNKDHIGFAN.FNMBKNJGKFD = Mathf.RoundToInt(FKANHDIMMBJ[num].ODONMLDCHHF(BLNKDHIGFAN.FNMBKNJGKFD, 1f, 60f, 0f, 1f, 1));
				if (BLNKDHIGFAN.FNMBKNJGKFD > 0)
				{
					FKANHDIMMBJ[num].FFCNPGPALPD = "On";
				}
				else
				{
					FKANHDIMMBJ[num].FFCNPGPALPD = "Off";
				}
			}
			if (FKANHDIMMBJ[HOAOLPGEBKJ].CLMDCNDEBGD != 0f && PIEMLEPEDFN == 0)
			{
				CHLPMKEGJBJ.DNNPEAOCDOG(CHLPMKEGJBJ.PAJJMPLBDPL, 1f);
				PIEMLEPEDFN = 1;
			}
			if ((bJMGCKGNCHO.PBCGIACDENG() > 0 || Input.GetKeyDown(KeyCode.Escape)) && HKJOAJOKOIJ.LMADDGDMBGB == 0f && PIEMLEPEDFN == 0)
			{
				CHLPMKEGJBJ.DNNPEAOCDOG(CHLPMKEGJBJ.AKLKPBJBEBK);
				HKJOAJOKOIJ.LMADDGDMBGB = 10f;
				ODOAPLMOJPD = 0;
				ICGNAJFLAHL();
				NNMDEFLLNBF = 2;
			}
			if (PIEMLEPEDFN >= 5)
			{
				FIIAPDCOMBN(0);
			}
			if (FFCEGMEAIBP.LOBDMDPMFLK == 0)
			{
				BLNKDHIGFAN.BEMIDHDBAPB = BLNKDHIGFAN.ONOKPJKPEFL;
				BLNKDHIGFAN.MLEFLJDMHJL = BLNKDHIGFAN.GMJKGKDFHOH;
			}
			else if (FFCEGMEAIBP.MINKNAEGMIH != 75 || NAEEIFNFBBO.CBMHGKFFHJE != 1)
			{
				BLNKDHIGFAN.BKMPKCDDMLF = BLNKDHIGFAN.ONOKPJKPEFL;
				BLNKDHIGFAN.CJJEGOLMCMF = BLNKDHIGFAN.GMJKGKDFHOH;
			}
		}
		if (ODOAPLMOJPD == 2)
		{
			if (HKJOAJOKOIJ.NDNHBEDJFIJ == null)
			{
				int num2 = 5;
				if (bJMGCKGNCHO.BPJFLJPKKJK == 1 || bJMGCKGNCHO.BPJFLJPKKJK == 2 || bJMGCKGNCHO.BPJFLJPKKJK == 5 || bJMGCKGNCHO.BPJFLJPKKJK == 6 || bJMGCKGNCHO.BPJFLJPKKJK == 10)
				{
					num2 = bJMGCKGNCHO.BPJFLJPKKJK;
				}
				if (bJMGCKGNCHO.MPFPLFMALFG() == 5)
				{
					num2 = 5;
				}
				if (bJMGCKGNCHO.MPFPLFMALFG() == 6)
				{
					num2 = 6;
				}
				if (bJMGCKGNCHO.BPJFLJPKKJK == 10 || bJMGCKGNCHO.BPJFLJPKKJK == 13 || bJMGCKGNCHO.BPJFLJPKKJK == 14)
				{
					num2 = 10;
				}
				if (bJMGCKGNCHO.BPJFLJPKKJK == 11 || bJMGCKGNCHO.BPJFLJPKKJK == 12)
				{
					num2 = 12;
				}
				HKJOAJOKOIJ.NDNHBEDJFIJ = UnityEngine.Object.Instantiate(MCDCDEBALPI.NDNHBEDJFIJ[num2]);
				HKJOAJOKOIJ.NDNHBEDJFIJ.transform.SetParent(JPABICKOAEO.transform, worldPositionStays: false);
			}
			if (HKJOAJOKOIJ.LMADDGDMBGB == 0f && (bJMGCKGNCHO.HPOKFBBGEBG() != 0f || HKJOAJOKOIJ.EOOBMIDCKIF == 1f || Input.GetKeyDown(KeyCode.Escape)))
			{
				CHLPMKEGJBJ.DNNPEAOCDOG(CHLPMKEGJBJ.AKLKPBJBEBK);
				HKJOAJOKOIJ.LMADDGDMBGB = 10f;
				FIIAPDCOMBN(0);
			}
		}
		if (ODOAPLMOJPD == 3)
		{
			FKANHDIMMBJ[HOAOLPGEBKJ].AHBNKMMMGFI = 1;
			if (NAEEIFNFBBO.CBMHGKFFHJE == 1 || NAEEIFNFBBO.EKFJCKLKELN > 0 || FFCEGMEAIBP.LOBDMDPMFLK == 1 || FFCEGMEAIBP.OHBEGHIIHJB > 0 || (NAEEIFNFBBO.CBMHGKFFHJE == 2 && Characters.fed != Progress.fed) || NJBJIIIACEP.NBBBLJDBLNM >= NAEEIFNFBBO.ILLMCDIFFON)
			{
				FKANHDIMMBJ[2].AHBNKMMMGFI = 0;
				FKANHDIMMBJ[3].AHBNKMMMGFI = 0;
			}
			int num = 2;
			FKANHDIMMBJ[num].NNMDEFLLNBF = Mathf.RoundToInt(FKANHDIMMBJ[num].ODONMLDCHHF(FKANHDIMMBJ[num].NNMDEFLLNBF, 1f, 10f, 0f, FKANHDIMMBJ[num].BLCPKGPIJAI.Length - 1, 1));
			FKANHDIMMBJ[num].FFCNPGPALPD = FKANHDIMMBJ[num].LAHOEGFGONO[FKANHDIMMBJ[num].NNMDEFLLNBF];
			FKANHDIMMBJ[num].NKEDCLBOOMJ = "Intruder";
			int num3 = FKANHDIMMBJ[num].BLCPKGPIJAI[FKANHDIMMBJ[num].NNMDEFLLNBF];
			if (num3 > 0)
			{
				if (NAEEIFNFBBO.CBMHGKFFHJE > 0 && (Characters.c[num3].fed == 0 || Characters.c[num3].absent != 0))
				{
					FKANHDIMMBJ[HOAOLPGEBKJ].AHBNKMMMGFI = 0;
				}
				if (Progress.charUnlock[num3] == 0)
				{
					FKANHDIMMBJ[HOAOLPGEBKJ].AHBNKMMMGFI = 0;
					FKANHDIMMBJ[num].FFCNPGPALPD = "???";
				}
				if (NJBJIIIACEP.OCHONNCHPEK(num3) > 0)
				{
					FKANHDIMMBJ[HOAOLPGEBKJ].AHBNKMMMGFI = 0;
				}
				if (Characters.fed == 0)
				{
					FKANHDIMMBJ[num].NKEDCLBOOMJ = Characters.fedData[Characters.c[num3].fed].name;
				}
			}
			if (FKANHDIMMBJ[HOAOLPGEBKJ].CLMDCNDEBGD != 0f && HKJOAJOKOIJ.LMADDGDMBGB == 0f && PIEMLEPEDFN == 0 && FKANHDIMMBJ[HOAOLPGEBKJ].LJJINGNDEJN() == 0)
			{
				int num4 = NJBJIIIACEP.OMBCCDEAEKP(num3);
				if (num4 > 0)
				{
					CHLPMKEGJBJ.DNNPEAOCDOG(CHLPMKEGJBJ.OAJCAFNBHCP, 1f);
				}
				else
				{
					CHLPMKEGJBJ.DNNPEAOCDOG(CHLPMKEGJBJ.LCJFMEAFLBH, 1f);
				}
				if (num4 > 0 && NAEEIFNFBBO.CBMHGKFFHJE == 2)
				{
					if (NJBJIIIACEP.OAAMGFLINOB[num4].EMDMDLNJFKP.worked == 0)
					{
						NJBJIIIACEP.OAAMGFLINOB[num4].EMDMDLNJFKP.worked = -1;
					}
					else
					{
						if (NJBJIIIACEP.OAAMGFLINOB[num4].EMDMDLNJFKP.worked < 0)
						{
							NJBJIIIACEP.OAAMGFLINOB[num4].EMDMDLNJFKP.worked = 0;
						}
						NJBJIIIACEP.OAAMGFLINOB[num4].EMDMDLNJFKP.worked++;
					}
				}
				PIEMLEPEDFN = 1;
			}
			if ((FKANHDIMMBJ[1].CLMDCNDEBGD != 0f || bJMGCKGNCHO.PBCGIACDENG() > 0 || Input.GetKeyDown(KeyCode.Escape)) && PIEMLEPEDFN == 0 && HKJOAJOKOIJ.LMADDGDMBGB == 0f)
			{
				CHLPMKEGJBJ.DNNPEAOCDOG(CHLPMKEGJBJ.AKLKPBJBEBK, 1f);
				PIEMLEPEDFN = -1;
			}
			if (PIEMLEPEDFN >= 5)
			{
				FIIAPDCOMBN(0);
			}
			if (PIEMLEPEDFN <= -5)
			{
				FIIAPDCOMBN(0);
			}
		}
		if (ODOAPLMOJPD == 4)
		{
			if (World.gMap[0] == null)
			{
				World.KDNODNADFFD();
				World.HMGDGHKDGFJ();
			}
			if (HKJOAJOKOIJ.LMADDGDMBGB == 0f && (bJMGCKGNCHO.HPOKFBBGEBG() != 0f || HKJOAJOKOIJ.EOOBMIDCKIF == 1f || Input.GetKeyDown(KeyCode.Escape)))
			{
				CHLPMKEGJBJ.DNNPEAOCDOG(CHLPMKEGJBJ.AKLKPBJBEBK);
				HKJOAJOKOIJ.LMADDGDMBGB = 10f;
				FIIAPDCOMBN(0);
			}
		}
		BBICLKGGIGB();
	}

	public static void EEIPIFGEDNP(int GOOKPABIPBC)
	{
		if (GOOKPABIPBC <= 0)
		{
			return;
		}
		Character character = Characters.c[GOOKPABIPBC];
		if (CHLJMEPFJOK == 3 && OIJPJHEHLCK == 1)
		{
			character.moveAttack[HLAIPJMLBPF] = KOPIMDCOBOC[EEIOBJNCHGN];
		}
		if (CHLJMEPFJOK == 3 && OIJPJHEHLCK == 2)
		{
			character.moveCrush[HLAIPJMLBPF + 1] = KOPIMDCOBOC[EEIOBJNCHGN];
		}
		if (CHLJMEPFJOK == 3 && OIJPJHEHLCK == 3)
		{
			if (HLAIPJMLBPF >= 1 && HLAIPJMLBPF <= 15)
			{
				character.moveFront[HLAIPJMLBPF] = KOPIMDCOBOC[EEIOBJNCHGN];
			}
			if (HLAIPJMLBPF == 16)
			{
				character.moveFront[0] = KOPIMDCOBOC[EEIOBJNCHGN];
			}
		}
		if (CHLJMEPFJOK == 3 && OIJPJHEHLCK == 4)
		{
			if (HLAIPJMLBPF >= 1 && HLAIPJMLBPF <= 8)
			{
				character.moveBack[HLAIPJMLBPF] = KOPIMDCOBOC[EEIOBJNCHGN];
			}
			if (HLAIPJMLBPF == 9)
			{
				character.moveBack[0] = KOPIMDCOBOC[EEIOBJNCHGN];
			}
			if (HLAIPJMLBPF == 10)
			{
				character.moveFront[16] = KOPIMDCOBOC[EEIOBJNCHGN];
			}
		}
		if (CHLJMEPFJOK == 3 && OIJPJHEHLCK == 5)
		{
			character.moveGround[HLAIPJMLBPF] = KOPIMDCOBOC[EEIOBJNCHGN];
		}
		if (CHLJMEPFJOK == 3 && OIJPJHEHLCK == 6)
		{
			if (HLAIPJMLBPF >= 1 && HLAIPJMLBPF <= 4)
			{
				character.taunt[HLAIPJMLBPF - 1] = KOPIMDCOBOC[EEIOBJNCHGN];
			}
			if (HLAIPJMLBPF == 6)
			{
				character.tauntWave = KOPIMDCOBOC[EEIOBJNCHGN];
			}
		}
		GLPGLJAJJOP.CIANHEGIANJ = 1;
	}

	public static int JAKMHECDDBI()
	{
		int result = 0;
		int num = 0;
		for (int i = 1; i <= HKJOAJOKOIJ.NGCNKGDDKGF; i++)
		{
			if (HKJOAJOKOIJ.NAADDLFFIHG[i].BPJFLJPKKJK >= 2 && HKJOAJOKOIJ.NAADDLFFIHG[i].AHBNKMMMGFI > 0)
			{
				num++;
			}
		}
		if (HKJOAJOKOIJ.NAADDLFFIHG[HKJOAJOKOIJ.EMLDNFEIKCK].BPJFLJPKKJK >= 2 || num > 0)
		{
			result = 2;
			if (NAEEIFNFBBO.BDLIKACHFDK > 0)
			{
				result = 1;
			}
			if (HKJOAJOKOIJ.NAADDLFFIHG[HKJOAJOKOIJ.EMLDNFEIKCK].BPJFLJPKKJK == 10)
			{
				result = 1;
			}
		}
		return result;
	}
}

using System;
using UnityEngine;

public static class HKJOAJOKOIJ
{
	public static float EOOBMIDCKIF;

	public static float GMCCPOAIBHC;

	public static float MINFPCEENFN;

	public static float OLGCBGHOKDA;

	public static float NAHLPJKCPAO;

	public static float AOLDBFNCPBD;

	public static float HCGLOIAMCKL;

	public static float FOLLJNEILME;

	public static float IIBEHPPGPBA;

	public static float DNIILDMMLPC;

	public static float MJGKDAKHBIK;

	public static float OCCMDDBCGGH;

	public static float PELACMCMNAD;

	public static float FCLHKJMALFP;

	public static float FNPEAOOMDFN;

	public static float ACONAIKJHKH;

	public static float MDJNMIJLGFF;

	public static float ICBHMPFMKEJ;

	public static float HBAJMBGLBJB;

	public static float LCLCEGBHGAL;

	public static int LKCNKOJGIPD;

	public static int KHFANIEOHBD;

	public static Touch[] PHGKJHKKMDB = new Touch[3];

	public static int[] NGEFCKFEHBD = new int[3];

	public static int[] NFKAKIHHEKD = new int[3];

	public static float[] CLMFLPKAJKD = new float[3];

	public static float[] LNPJEAJOJDE = new float[3];

	public static float[] GMFBPIPOCEH = new float[3];

	public static float[] KIELPDJDKAO = new float[3];

	public static float IHEDIODNPFI;

	public static float HALIOKJGKDO;

	public static float KPOFOJOJGDF;

	public static float AIEOAPKICPM;

	public static int MMNNBOJMEJF;

	public static int DFAPDPEHOOE;

	public static int FPHPNEPBKPL;

	public static float ECIDKLIFCNF = 0f;

	public static float PLMKHGNLHCP = 0f;

	public static float NFHOMHPHMBP = 1f;

	public static float DMJOPKOIJHL = 0.5f;

	public static int BOGAAEGJGCK = 1;

	public static GameObject[] BAOIFCAIKGP = new GameObject[6];

	public static GameObject[] MLGNDKBMHHP = new GameObject[7];

	public static string DPKHALKIBFK = "";

	public static int NGCNKGDDKGF;

	public static int EMLDNFEIKCK = 0;

	public static int HPEHGBOMLOA;

	public static BJMGCKGNCHO[] NAADDLFFIHG = new BJMGCKGNCHO[10];

	public static BJMGCKGNCHO IPDFOJEMPMM;

	public static int PCJCPHOHINC;

	public static GameObject NDNHBEDJFIJ;

	public static int OKJGPLCBHEO = 2;

	public static int MIGGHFEEBMO = 1;

	public static int OLJFIDHJALH = 0;

	public static string GADIFHCKGON;

	public static int APPLGAOCIOP = 7;

	public static string[] CCJEBOOICOE = new string[15]
	{
		"Button_South", "Button_East", "Button_West", "Button_North", "L_Shoulder", "R_Shoulder", "Back", "Start", "LS", "RS",
		"Button10", "Button11", "Button12", "Button13", "Button14"
	};

	public static string[] MDMEMGKAOOF = new string[16]
	{
		"L_XAxis", "L_XAxis", "L_YAxis", "PS_R_XAxis", "R_XAxis", "R_YAxis", "DPad_XAxis", "DPad_YAxis", "PS_DPad_YAxis", "Axis09",
		"Axis10", "Axis11", "Axis12", "Axis13", "Axis14", "Axis15"
	};

	public static int[] KFKGIODFHPF = new int[MDMEMGKAOOF.Length];

	public static float LMADDGDMBGB;

	public static float AGACOGNALGM;

	public static float EODCNMAEOGE;

	public static float OKONCBHAPBF(BJMGCKGNCHO NAADDLFFIHG)
	{
		float result = 0f;
		if (NAADDLFFIHG.IOIJFFLMBCH[4] > 0 || (LIPNHOMGGHF.FAKHAFKOBPB == 7 && NAADDLFFIHG.IOIJFFLMBCH[1] != 0))
		{
			result = -1f * LIPNHOMGGHF.EODCNMAEOGE;
		}
		if ((OKJGPLCBHEO == 3 && NAADDLFFIHG.IOIJFFLMBCH[2] > 0) || (OKJGPLCBHEO == 2 && NAADDLFFIHG.IOIJFFLMBCH[3] > 0) || (LIPNHOMGGHF.FAKHAFKOBPB == 7 && NAADDLFFIHG.IOIJFFLMBCH[2] + NAADDLFFIHG.IOIJFFLMBCH[3] != 0))
		{
			result = 1f * LIPNHOMGGHF.EODCNMAEOGE;
		}
		return result;
	}

	public static void LKOMBCDKEHF()
	{
		for (int i = 0; i <= NGCNKGDDKGF; i++)
		{
			if (NAADDLFFIHG[i].GOOKPABIPBC > 0)
			{
				NAADDLFFIHG[i].BGHGBEAMOME = NAADDLFFIHG[i].GOOKPABIPBC;
			}
			NAADDLFFIHG[i].GOOKPABIPBC = 0;
		}
		NAADDLFFIHG[EMLDNFEIKCK].GOOKPABIPBC = Characters.star;
	}

	public static void EEJMAFKHDIC(int KHFANIEOHBD)
	{
		float x = BAOIFCAIKGP[0].transform.position.x;
		float y = BAOIFCAIKGP[0].transform.position.y;
		float num = CLMFLPKAJKD[KHFANIEOHBD] - x;
		float num2 = LNPJEAJOJDE[KHFANIEOHBD] - y;
		float num3 = 120f * NFHOMHPHMBP * ((NAEEIFNFBBO.IADPBBEPJKF + NAEEIFNFBBO.PNHIGOBEEBB) / 2f);
		if (BOGAAEGJGCK == 0 && Mathf.Abs(num) <= num3 && Mathf.Abs(num2) <= num3)
		{
			if (Mathf.Abs(num) < num3 / 2f)
			{
				if (num2 > num3 / 10f)
				{
					NAADDLFFIHG[0].PNLIFOBMMGG = 1f;
				}
				if (num2 < (0f - num3) / 10f)
				{
					NAADDLFFIHG[0].PNLIFOBMMGG = -1f;
				}
			}
			if (Mathf.Abs(num2) < num3 / 2f)
			{
				if (num > num3 / 10f)
				{
					NAADDLFFIHG[0].IMBKMMOCBBF = 1f;
				}
				if (num < (0f - num3) / 10f)
				{
					NAADDLFFIHG[0].IMBKMMOCBBF = -1f;
				}
			}
			if (num2 >= num3 / 2f && num >= num3 / 2f)
			{
				NAADDLFFIHG[0].PNLIFOBMMGG = 1f;
				NAADDLFFIHG[0].IMBKMMOCBBF = 1f;
			}
			if (num2 >= num3 / 2f && num <= (0f - num3) / 2f)
			{
				NAADDLFFIHG[0].PNLIFOBMMGG = 1f;
				NAADDLFFIHG[0].IMBKMMOCBBF = -1f;
			}
			if (num2 <= (0f - num3) / 2f && num >= num3 / 2f)
			{
				NAADDLFFIHG[0].PNLIFOBMMGG = -1f;
				NAADDLFFIHG[0].IMBKMMOCBBF = 1f;
			}
			if (num2 <= (0f - num3) / 2f && num <= (0f - num3) / 2f)
			{
				NAADDLFFIHG[0].PNLIFOBMMGG = -1f;
				NAADDLFFIHG[0].IMBKMMOCBBF = -1f;
			}
		}
		num3 = 60f * NFHOMHPHMBP * ((NAEEIFNFBBO.IADPBBEPJKF + NAEEIFNFBBO.PNHIGOBEEBB) / 2f);
		num3 = ((!(NAEEIFNFBBO.IADPBBEPJKF < NAEEIFNFBBO.PNHIGOBEEBB)) ? (num3 * (NAEEIFNFBBO.PNHIGOBEEBB / NAEEIFNFBBO.IADPBBEPJKF)) : (num3 * (NAEEIFNFBBO.IADPBBEPJKF / NAEEIFNFBBO.PNHIGOBEEBB)));
		if (BOGAAEGJGCK > 0 && Mathf.Abs(num) <= num3 * 4f && Mathf.Abs(num2) <= num3 * 4f && (NAEEIFNFBBO.FHPCDHIGILG(GMFBPIPOCEH[KHFANIEOHBD], KIELPDJDKAO[KHFANIEOHBD], x, y) <= num3 * 3f || NAEEIFNFBBO.FHPCDHIGILG(CLMFLPKAJKD[KHFANIEOHBD], LNPJEAJOJDE[KHFANIEOHBD], x, y) <= num3 * 3f))
		{
			ECIDKLIFCNF = NAEEIFNFBBO.IBHAGKMAKLE(x, y, CLMFLPKAJKD[KHFANIEOHBD], LNPJEAJOJDE[KHFANIEOHBD]);
			PLMKHGNLHCP = NAEEIFNFBBO.FHPCDHIGILG(CLMFLPKAJKD[KHFANIEOHBD], LNPJEAJOJDE[KHFANIEOHBD], x, y);
			if (PLMKHGNLHCP > num3)
			{
				PLMKHGNLHCP = num3;
			}
			PLMKHGNLHCP /= num3;
			NAADDLFFIHG[0].IMBKMMOCBBF = Mathf.Cos((ECIDKLIFCNF - 90f) * (MathF.PI / 180f)) * PLMKHGNLHCP;
			if (NAADDLFFIHG[0].IMBKMMOCBBF > 1f)
			{
				NAADDLFFIHG[0].IMBKMMOCBBF = 1f;
			}
			if (NAADDLFFIHG[0].IMBKMMOCBBF < -1f)
			{
				NAADDLFFIHG[0].IMBKMMOCBBF = -1f;
			}
			NAADDLFFIHG[0].PNLIFOBMMGG = Mathf.Sin((ECIDKLIFCNF + 90f) * (MathF.PI / 180f)) * PLMKHGNLHCP;
			if (NAADDLFFIHG[0].PNLIFOBMMGG > 1f)
			{
				NAADDLFFIHG[0].PNLIFOBMMGG = 1f;
			}
			if (NAADDLFFIHG[0].PNLIFOBMMGG < -1f)
			{
				NAADDLFFIHG[0].PNLIFOBMMGG = -1f;
			}
		}
		num3 = 75f * NFHOMHPHMBP * ((NAEEIFNFBBO.IADPBBEPJKF + NAEEIFNFBBO.PNHIGOBEEBB) / 2f);
		x = (MLGNDKBMHHP[4].transform.position.x + MLGNDKBMHHP[3].transform.position.x) / 2f;
		y = (MLGNDKBMHHP[4].transform.position.y + MLGNDKBMHHP[3].transform.position.y) / 2f;
		if (NAEEIFNFBBO.FHPCDHIGILG(CLMFLPKAJKD[KHFANIEOHBD], LNPJEAJOJDE[KHFANIEOHBD], x, y) <= num3 / 3f)
		{
			NAADDLFFIHG[0].IOIJFFLMBCH[4] = 1;
			NAADDLFFIHG[0].IOIJFFLMBCH[3] = 1;
		}
		for (int i = 1; i <= 6; i++)
		{
			if (i == 6)
			{
				num3 *= 0.65f;
			}
			if (Mathf.Abs(CLMFLPKAJKD[KHFANIEOHBD] - MLGNDKBMHHP[i].transform.position.x) <= num3 && Mathf.Abs(LNPJEAJOJDE[KHFANIEOHBD] - MLGNDKBMHHP[i].transform.position.y) <= num3)
			{
				NAADDLFFIHG[0].IOIJFFLMBCH[i] = 1;
			}
		}
	}

	public static void DFDAFMPLDOP(int BOBBJDLCCPG = 0)
	{
		NGCNKGDDKGF = 0;
		EMLDNFEIKCK = 0;
		if (NAADDLFFIHG[0] == null)
		{
			NAADDLFFIHG[0] = new BJMGCKGNCHO();
			NAADDLFFIHG[0].PLFGKLGCOMD = 0;
			NAADDLFFIHG[0].AHBNKMMMGFI = 1;
			NAADDLFFIHG[0].BPJFLJPKKJK = 0;
			NAADDLFFIHG[0].CMECDGMCMLC = "Virtual";
			if (NAEEIFNFBBO.GAABAPFHBPM <= 1)
			{
				NAADDLFFIHG[0].BPJFLJPKKJK = 1;
				NAADDLFFIHG[0].CMECDGMCMLC = "Keyboard";
				NAADDLFFIHG[0].IFOCGIBKGJC = 0.8f;
				NAADDLFFIHG[0].FDBJENDELHF = 0.8f;
				NAADDLFFIHG[0].JIPGPNEFOEI = 0.8f;
			}
		}
		if (IPDFOJEMPMM == null)
		{
			IPDFOJEMPMM = new BJMGCKGNCHO();
			IPDFOJEMPMM.PLFGKLGCOMD = -1;
			IPDFOJEMPMM.BPJFLJPKKJK = -1;
			IPDFOJEMPMM.CMECDGMCMLC = "CPU";
		}
		string[] joystickNames = Input.GetJoystickNames();
		if (joystickNames != null)
		{
			NGCNKGDDKGF = joystickNames.Length;
		}
		if (NGCNKGDDKGF > NAEEIFNFBBO.EIFNPFNJOON)
		{
			NGCNKGDDKGF = NAEEIFNFBBO.EIFNPFNJOON;
		}
		for (int i = 1; i <= NGCNKGDDKGF; i++)
		{
			if (NAADDLFFIHG[i] == null)
			{
				NAADDLFFIHG[i] = new BJMGCKGNCHO();
				NAADDLFFIHG[i].PLFGKLGCOMD = i;
				NAADDLFFIHG[i].AHBNKMMMGFI = 0;
				NAADDLFFIHG[i].CMECDGMCMLC = "Controller " + i;
			}
			if (NAEEIFNFBBO.GAABAPFHBPM < 10 && joystickNames != null && joystickNames[i - 1] != null)
			{
				NAADDLFFIHG[i].AHBNKMMMGFI = 1;
				NAADDLFFIHG[i].CMECDGMCMLC = joystickNames[i - 1];
				NAADDLFFIHG[i].BPJFLJPKKJK = 5;
				if (NAADDLFFIHG[i].CMECDGMCMLC.Contains("Xbox"))
				{
					NAADDLFFIHG[i].BPJFLJPKKJK = 5;
				}
				if (NAADDLFFIHG[i].CMECDGMCMLC.Contains("Playstation") || NAADDLFFIHG[i].CMECDGMCMLC.Contains("DualSense") || NAADDLFFIHG[i].CMECDGMCMLC == "Wireless Controller")
				{
					NAADDLFFIHG[i].BPJFLJPKKJK = 6;
				}
				if (NAEEIFNFBBO.GAABAPFHBPM == 2)
				{
					if (NAADDLFFIHG[i].BPJFLJPKKJK == 5)
					{
						NAADDLFFIHG[i].BPJFLJPKKJK = 3;
					}
					if (NAADDLFFIHG[i].BPJFLJPKKJK == 6)
					{
						NAADDLFFIHG[i].BPJFLJPKKJK = 4;
					}
				}
				if (NAADDLFFIHG[i].CMECDGMCMLC == "uinput-fpc")
				{
					NAADDLFFIHG[i].AHBNKMMMGFI = 0;
				}
				NAADDLFFIHG[i].IFOCGIBKGJC = 0f;
				NAADDLFFIHG[i].FDBJENDELHF = 0f;
				NAADDLFFIHG[i].JIPGPNEFOEI = 0f;
			}
			Debug.Log("Controller instance at port " + i + ": " + NAADDLFFIHG[i].CMECDGMCMLC + " active=" + NAADDLFFIHG[i].AHBNKMMMGFI);
			if (NAADDLFFIHG[i].AHBNKMMMGFI > 0 && EMLDNFEIKCK == 0 && NAEEIFNFBBO.GAABAPFHBPM != 10)
			{
				EMLDNFEIKCK = i;
			}
		}
		if (NAEEIFNFBBO.GAABAPFHBPM == 10)
		{
			OKJGPLCBHEO = 3;
		}
		Debug.Log("no_controls=" + NGCNKGDDKGF);
		if (NAEEIFNFBBO.GAABAPFHBPM >= 2)
		{
			MOIHOCAMOOE.BPJFLJPKKJK = 2;
		}
		else
		{
			MOIHOCAMOOE.BPJFLJPKKJK = 1;
		}
		if (NAEEIFNFBBO.GAABAPFHBPM >= 2 && NAEEIFNFBBO.GAABAPFHBPM <= 3 && NJANKAIAGEI(1) > 0)
		{
			MOIHOCAMOOE.BPJFLJPKKJK = 0;
		}
		if (NAEEIFNFBBO.GAABAPFHBPM <= 1 && NJANKAIAGEI(1) > 0 && NAEEIFNFBBO.GLPIKFJPFEJ == 800f)
		{
			MOIHOCAMOOE.BPJFLJPKKJK = 0;
			NAADDLFFIHG[0].BPJFLJPKKJK = 0;
			NAADDLFFIHG[0].CMECDGMCMLC = "Virtual";
			NAADDLFFIHG[0].AHBNKMMMGFI = 0;
			NAADDLFFIHG[1].BPJFLJPKKJK = 2;
			NAADDLFFIHG[1].CMECDGMCMLC = "Steam Deck";
			OKJGPLCBHEO = 2;
			NAADDLFFIHG[1].IFOCGIBKGJC = 0f;
			NAADDLFFIHG[1].FDBJENDELHF = 0f;
			NAADDLFFIHG[1].JIPGPNEFOEI = 0f;
			Debug.Log("Treating as Steam Deck because PC screen height=" + NAEEIFNFBBO.GLPIKFJPFEJ);
		}
	}

	public static int NJANKAIAGEI(int LDAJJNPNIIP = 0)
	{
		int num = 0;
		for (int i = LDAJJNPNIIP; i <= NGCNKGDDKGF; i++)
		{
			if (NAADDLFFIHG[i].AHBNKMMMGFI > 0)
			{
				num++;
			}
		}
		return num;
	}

	public static void AKMHFIHHHIN()
	{
		if (EMLDNFEIKCK != 0 || NAADDLFFIHG[0].AHBNKMMMGFI != 0)
		{
			return;
		}
		for (int i = 1; i <= NGCNKGDDKGF; i++)
		{
			if (NAADDLFFIHG[i].AHBNKMMMGFI > 0)
			{
				EMLDNFEIKCK = i;
				break;
			}
		}
	}

	public static void CHCPOJNMDPO()
	{
		if (NAADDLFFIHG[0].BPJFLJPKKJK == 0 && NAADDLFFIHG[0].AHBNKMMMGFI > 0 && NAADDLFFIHG[0].FOAPDJMIFGP > 0 && NJBJIIIACEP.OAAMGFLINOB[NAADDLFFIHG[0].FOAPDJMIFGP].AHBNKMMMGFI > 0f)
		{
			BAOIFCAIKGP[0].SetActive(value: true);
			MLGNDKBMHHP[0].SetActive(value: true);
			if (BOGAAEGJGCK > 0)
			{
				float x = NAEEIFNFBBO.PDOBPEFCMCK(ECIDKLIFCNF, 60f * PLMKHGNLHCP);
				float y = NAEEIFNFBBO.GCIEENDINIA(ECIDKLIFCNF, 60f * PLMKHGNLHCP);
				BAOIFCAIKGP[5].transform.localPosition = new Vector3(x, y, 0f);
				if (NAADDLFFIHG[0].IMBKMMOCBBF != 0f || NAADDLFFIHG[0].PNLIFOBMMGG != 0f)
				{
					MCDCDEBALPI.MJIGCIEMLHK(BAOIFCAIKGP[5], DMJOPKOIJHL + 0.5f);
				}
				else
				{
					MCDCDEBALPI.MJIGCIEMLHK(BAOIFCAIKGP[5], DMJOPKOIJHL);
				}
				if (DMJOPKOIJHL < 0.5f)
				{
					for (int i = 1; i <= 4; i++)
					{
						MCDCDEBALPI.MJIGCIEMLHK(BAOIFCAIKGP[i], DMJOPKOIJHL);
					}
				}
			}
			else
			{
				if (NAADDLFFIHG[0].PNLIFOBMMGG > 0f)
				{
					MCDCDEBALPI.MJIGCIEMLHK(BAOIFCAIKGP[1], DMJOPKOIJHL + 0.5f);
				}
				else
				{
					MCDCDEBALPI.MJIGCIEMLHK(BAOIFCAIKGP[1], DMJOPKOIJHL);
				}
				if (NAADDLFFIHG[0].PNLIFOBMMGG < 0f)
				{
					MCDCDEBALPI.MJIGCIEMLHK(BAOIFCAIKGP[3], DMJOPKOIJHL + 0.5f);
				}
				else
				{
					MCDCDEBALPI.MJIGCIEMLHK(BAOIFCAIKGP[3], DMJOPKOIJHL);
				}
				if (NAADDLFFIHG[0].IMBKMMOCBBF > 0f)
				{
					MCDCDEBALPI.MJIGCIEMLHK(BAOIFCAIKGP[2], DMJOPKOIJHL + 0.5f);
				}
				else
				{
					MCDCDEBALPI.MJIGCIEMLHK(BAOIFCAIKGP[2], DMJOPKOIJHL);
				}
				if (NAADDLFFIHG[0].IMBKMMOCBBF < 0f)
				{
					MCDCDEBALPI.MJIGCIEMLHK(BAOIFCAIKGP[4], DMJOPKOIJHL + 0.5f);
				}
				else
				{
					MCDCDEBALPI.MJIGCIEMLHK(BAOIFCAIKGP[4], DMJOPKOIJHL);
				}
			}
			for (int j = 1; j <= 6; j++)
			{
				if (NAADDLFFIHG[0].IOIJFFLMBCH[j] != 0)
				{
					MCDCDEBALPI.MJIGCIEMLHK(MLGNDKBMHHP[j], DMJOPKOIJHL + 0.5f);
				}
				else
				{
					MCDCDEBALPI.MJIGCIEMLHK(MLGNDKBMHHP[j], DMJOPKOIJHL);
				}
			}
		}
		else
		{
			BAOIFCAIKGP[0].SetActive(value: false);
			MLGNDKBMHHP[0].SetActive(value: false);
		}
	}

	public static int MLCHKIAAIFF()
	{
		int result = 0;
		if (LIPNHOMGGHF.FAKHAFKOBPB == 50 && NAEEIFNFBBO.BDLIKACHFDK >= 2 && BAOIFCAIKGP[0] != null && BAOIFCAIKGP[0].activeSelf)
		{
			result = 1;
		}
		return result;
	}

	public static void NCOEPCFFBJA()
	{
		LIPNHOMGGHF.ANFMAHGLGJN++;
		if (LIPNHOMGGHF.CMOMBJMMOBK < 0f)
		{
			LIPNHOMGGHF.CMOMBJMMOBK -= 1f * MBLIOKEDHHB.MCJHGEHEPMD;
		}
		else
		{
			LIPNHOMGGHF.CMOMBJMMOBK += 1f * MBLIOKEDHHB.MCJHGEHEPMD;
		}
		if (LIPNHOMGGHF.PIEMLEPEDFN < 0)
		{
			LIPNHOMGGHF.PIEMLEPEDFN--;
		}
		if (LIPNHOMGGHF.PIEMLEPEDFN > 0)
		{
			LIPNHOMGGHF.PIEMLEPEDFN++;
		}
		AGACOGNALGM = LMADDGDMBGB;
		if (LIPNHOMGGHF.FAKHAFKOBPB == 50 && LIPNHOMGGHF.GCJKOBOBIGA > 0 && NAEEIFNFBBO.GAABAPFHBPM != 2 && NAEEIFNFBBO.GAABAPFHBPM != 3)
		{
			LMADDGDMBGB = Mathf.MoveTowards(LMADDGDMBGB, 0f, 1f / LIPNHOMGGHF.KCKMGDEGENG());
		}
		else
		{
			LMADDGDMBGB = Mathf.MoveTowards(LMADDGDMBGB, 0f, 1f);
		}
		if (NAEEIFNFBBO.GAABAPFHBPM == 1 && Input.GetKey(KeyCode.LeftControl) && Input.GetKey(KeyCode.W) && LMADDGDMBGB == 0f)
		{
			CHLPMKEGJBJ.DNNPEAOCDOG(CHLPMKEGJBJ.PEDIGPEHLOE, 1f);
			LMADDGDMBGB = 15f;
			Screen.fullScreen = !Screen.fullScreen;
			NAEEIFNFBBO.LKLGAIACOLB();
		}
		HPEHGBOMLOA = EMLDNFEIKCK;
		if (PCJCPHOHINC > 0)
		{
			PCJCPHOHINC--;
		}
		if (PCJCPHOHINC < 0)
		{
			PCJCPHOHINC++;
		}
		for (int i = 0; i <= NGCNKGDDKGF; i++)
		{
			if (NAADDLFFIHG[i] != null)
			{
				NAADDLFFIHG[i].NHFPIIKCNFO();
				NAADDLFFIHG[i].NCOEPCFFBJA();
			}
		}
		AOLDBFNCPBD = GMCCPOAIBHC;
		HCGLOIAMCKL = MINFPCEENFN;
		GMCCPOAIBHC = -1f;
		MINFPCEENFN = -1f;
		PELACMCMNAD = IIBEHPPGPBA;
		FCLHKJMALFP = DNIILDMMLPC;
		IIBEHPPGPBA = -1f;
		DNIILDMMLPC = -1f;
		if (NAEEIFNFBBO.GAABAPFHBPM == 1)
		{
			if (Mathf.Abs(FNPEAOOMDFN - Input.mousePosition.x) > 1f || Mathf.Abs(ACONAIKJHKH - Input.mousePosition.y) > 1f)
			{
				Cursor.visible = true;
			}
			FNPEAOOMDFN = Input.mousePosition.x;
			ACONAIKJHKH = Input.mousePosition.y;
		}
		if (NAEEIFNFBBO.GAABAPFHBPM <= 1)
		{
			ICBHMPFMKEJ = Input.GetAxis("Mouse X");
			HBAJMBGLBJB = Input.GetAxis("Mouse Y");
			MDJNMIJLGFF = Input.GetAxis("Mouse Wheel");
		}
		if (NAEEIFNFBBO.GAABAPFHBPM <= 1 && Input.touchCount == 0)
		{
			for (int j = 0; j <= 1; j++)
			{
				if (Input.GetMouseButton(j))
				{
					if (j == 0)
					{
						GMCCPOAIBHC = Input.mousePosition.x;
						MINFPCEENFN = Input.mousePosition.y;
					}
					if (j == 1)
					{
						IIBEHPPGPBA = Input.mousePosition.x;
						DNIILDMMLPC = Input.mousePosition.y;
					}
					if (NAEEIFNFBBO.GAABAPFHBPM <= 1 && LIPNHOMGGHF.FAKHAFKOBPB != 50)
					{
						EMLDNFEIKCK = 0;
					}
					if (NAEEIFNFBBO.GAABAPFHBPM == 1 && NAADDLFFIHG[0].AHBNKMMMGFI > 0)
					{
						Cursor.visible = true;
					}
				}
			}
		}
		if (NAEEIFNFBBO.GAABAPFHBPM == 1 && NGCNKGDDKGF > 0 && NAEEIFNFBBO.GLPIKFJPFEJ == 800f)
		{
			Cursor.visible = false;
		}
		if (NAEEIFNFBBO.BDLIKACHFDK > 0)
		{
			KLEFGHCGPDM();
		}
		if (GMCCPOAIBHC + MINFPCEENFN >= 0f)
		{
			if (EOOBMIDCKIF <= 0f)
			{
				OLGCBGHOKDA = GMCCPOAIBHC;
				NAHLPJKCPAO = MINFPCEENFN;
				DFAPDPEHOOE = FPHPNEPBKPL;
			}
			EOOBMIDCKIF += 1f;
		}
		else if (EOOBMIDCKIF > 0f)
		{
			GMCCPOAIBHC = AOLDBFNCPBD;
			MINFPCEENFN = HCGLOIAMCKL;
			EOOBMIDCKIF = 0f - EOOBMIDCKIF;
		}
		else
		{
			EOOBMIDCKIF = 0f;
		}
		if (IIBEHPPGPBA + DNIILDMMLPC >= 0f)
		{
			if (FOLLJNEILME <= 0f)
			{
				MJGKDAKHBIK = IIBEHPPGPBA;
				OCCMDDBCGGH = DNIILDMMLPC;
			}
			FOLLJNEILME += 1f;
		}
		else if (FOLLJNEILME > 0f)
		{
			IIBEHPPGPBA = PELACMCMNAD;
			DNIILDMMLPC = FCLHKJMALFP;
			FOLLJNEILME = 0f - FOLLJNEILME;
		}
		else
		{
			FOLLJNEILME = 0f;
		}
		if (MOIHOCAMOOE.BPJFLJPKKJK == 0 && MOIHOCAMOOE.DJGFBFPPGBC > 0)
		{
			MOIHOCAMOOE.DIJBHIAAIOF();
		}
	}

	public static void PNOKPKFDMAJ()
	{
		BAOIFCAIKGP[0] = UnityEngine.Object.Instantiate(MCDCDEBALPI.ACGEMEPLODA);
		BAOIFCAIKGP[0].transform.localScale = new Vector3(1.25f * NFHOMHPHMBP, 1.25f * NFHOMHPHMBP, 1f);
		MCDCDEBALPI.AOBLBLNCFMM(BAOIFCAIKGP[0], NFHOMHPHMBP, NFHOMHPHMBP);
		BAOIFCAIKGP[0].transform.SetParent(LIPNHOMGGHF.JPABICKOAEO.transform, worldPositionStays: false);
		BAOIFCAIKGP[0].transform.SetAsFirstSibling();
		BAOIFCAIKGP[1] = BAOIFCAIKGP[0].transform.Find("DPad_Up").gameObject;
		BAOIFCAIKGP[2] = BAOIFCAIKGP[0].transform.Find("DPad_Right").gameObject;
		BAOIFCAIKGP[3] = BAOIFCAIKGP[0].transform.Find("DPad_Down").gameObject;
		BAOIFCAIKGP[4] = BAOIFCAIKGP[0].transform.Find("DPad_Left").gameObject;
		BAOIFCAIKGP[5] = BAOIFCAIKGP[0].transform.Find("Joystick").gameObject;
		MLGNDKBMHHP[0] = UnityEngine.Object.Instantiate(MCDCDEBALPI.HHPGLEBLGED);
		MLGNDKBMHHP[0].transform.localScale = new Vector3(1.25f * NFHOMHPHMBP, 1.25f * NFHOMHPHMBP, 1f);
		MCDCDEBALPI.AOBLBLNCFMM(MLGNDKBMHHP[0], NFHOMHPHMBP, NFHOMHPHMBP);
		MLGNDKBMHHP[0].transform.SetParent(LIPNHOMGGHF.JPABICKOAEO.transform, worldPositionStays: false);
		MLGNDKBMHHP[0].transform.SetAsFirstSibling();
		for (int i = 1; i <= 6; i++)
		{
			MLGNDKBMHHP[i] = MLGNDKBMHHP[0].transform.Find("Button" + i.ToString("00")).gameObject;
		}
	}

	public static void ALEEOBNKDIH(int KJELLNJFNGO, int GKNIAFAOLJK)
	{
		if (KJELLNJFNGO <= 0 || GKNIAFAOLJK <= 0)
		{
			return;
		}
		DFOGOCNBECG dFOGOCNBECG = NJBJIIIACEP.OAAMGFLINOB[KJELLNJFNGO];
		DFOGOCNBECG dFOGOCNBECG2 = NJBJIIIACEP.OAAMGFLINOB[GKNIAFAOLJK];
		if (dFOGOCNBECG.OJAJENJLBMF >= 0 && dFOGOCNBECG2.OJAJENJLBMF < 0)
		{
			Debug.Log("Swapping P" + KJELLNJFNGO + "'s controls (" + dFOGOCNBECG.OJAJENJLBMF + ") with P" + GKNIAFAOLJK + " (" + dFOGOCNBECG2.OJAJENJLBMF + ")");
			dFOGOCNBECG2.OJAJENJLBMF = dFOGOCNBECG.OJAJENJLBMF;
			dFOGOCNBECG2.NLOOBNDGIKO = dFOGOCNBECG.NLOOBNDGIKO;
			dFOGOCNBECG2.NLOOBNDGIKO.ALPPFEDGGKA = KJELLNJFNGO;
			dFOGOCNBECG2.NLOOBNDGIKO.BGHGBEAMOME = dFOGOCNBECG.GOOKPABIPBC;
			dFOGOCNBECG2.NLOOBNDGIKO.FOAPDJMIFGP = GKNIAFAOLJK;
			dFOGOCNBECG2.NLOOBNDGIKO.GOOKPABIPBC = dFOGOCNBECG2.GOOKPABIPBC;
			if (BLNKDHIGFAN.JCKCCDKDEKP == KJELLNJFNGO)
			{
				BLNKDHIGFAN.JCKCCDKDEKP = GKNIAFAOLJK;
			}
			if (NJBJIIIACEP.MLLALIOOPEP == KJELLNJFNGO)
			{
				NJBJIIIACEP.MLLALIOOPEP = GKNIAFAOLJK;
			}
			dFOGOCNBECG2.NLOOBNDGIKO.LMADDGDMBGB = 15f;
			dFOGOCNBECG.OJAJENJLBMF = -1;
			dFOGOCNBECG.NLOOBNDGIKO = IPDFOJEMPMM;
		}
	}

	public static void PGMGEJDBDMM()
	{
		for (int i = 1; i <= NGCNKGDDKGF; i++)
		{
			NAADDLFFIHG[i].AHBNKMMMGFI = 0;
		}
		NGCNKGDDKGF = 0;
		EMLDNFEIKCK = 0;
		if (NAEEIFNFBBO.GAABAPFHBPM >= 2 && NAEEIFNFBBO.GAABAPFHBPM <= 3)
		{
			MOIHOCAMOOE.BPJFLJPKKJK = 2;
		}
	}

	public static void KLEFGHCGPDM()
	{
		ECIDKLIFCNF = 0f;
		PLMKHGNLHCP = 0f;
		for (KHFANIEOHBD = 0; KHFANIEOHBD <= 2; KHFANIEOHBD++)
		{
			if (NGEFCKFEHBD[KHFANIEOHBD] > 0)
			{
				NGEFCKFEHBD[KHFANIEOHBD] = -1;
			}
			else
			{
				NGEFCKFEHBD[KHFANIEOHBD] = 0;
			}
		}
		FPHPNEPBKPL = -1;
		LKCNKOJGIPD = Input.touchCount;
		if (LIPNHOMGGHF.FAKHAFKOBPB == 29 || LIPNHOMGGHF.FAKHAFKOBPB == 50 || LIPNHOMGGHF.FAKHAFKOBPB == 70)
		{
			if (LKCNKOJGIPD > 3)
			{
				LKCNKOJGIPD = 3;
			}
		}
		else if (LKCNKOJGIPD > 1)
		{
			LKCNKOJGIPD = 1;
		}
		for (KHFANIEOHBD = 0; KHFANIEOHBD < LKCNKOJGIPD; KHFANIEOHBD++)
		{
			PHGKJHKKMDB[KHFANIEOHBD] = Input.GetTouch(KHFANIEOHBD);
			NGEFCKFEHBD[KHFANIEOHBD] = 1;
			if (PHGKJHKKMDB[KHFANIEOHBD].phase == TouchPhase.Began || NFKAKIHHEKD[KHFANIEOHBD] != PHGKJHKKMDB[KHFANIEOHBD].fingerId)
			{
				GMFBPIPOCEH[KHFANIEOHBD] = PHGKJHKKMDB[KHFANIEOHBD].position.x;
				KIELPDJDKAO[KHFANIEOHBD] = PHGKJHKKMDB[KHFANIEOHBD].position.y;
				if (NAEEIFNFBBO.GAABAPFHBPM == 10 && Screen.height >= 1080)
				{
					GMFBPIPOCEH[KHFANIEOHBD] *= 1.5f;
					KIELPDJDKAO[KHFANIEOHBD] -= 360f;
					KIELPDJDKAO[KHFANIEOHBD] *= 1.5f;
				}
			}
			CLMFLPKAJKD[KHFANIEOHBD] = PHGKJHKKMDB[KHFANIEOHBD].position.x;
			LNPJEAJOJDE[KHFANIEOHBD] = PHGKJHKKMDB[KHFANIEOHBD].position.y;
			if (NAEEIFNFBBO.GAABAPFHBPM == 10 && Screen.height >= 1080)
			{
				CLMFLPKAJKD[KHFANIEOHBD] *= 1.5f;
				LNPJEAJOJDE[KHFANIEOHBD] -= 360f;
				LNPJEAJOJDE[KHFANIEOHBD] *= 1.5f;
			}
			NFKAKIHHEKD[KHFANIEOHBD] = PHGKJHKKMDB[KHFANIEOHBD].fingerId;
			FPHPNEPBKPL = PHGKJHKKMDB[KHFANIEOHBD].fingerId;
		}
		for (KHFANIEOHBD = 0; KHFANIEOHBD < LKCNKOJGIPD; KHFANIEOHBD++)
		{
			GMCCPOAIBHC = CLMFLPKAJKD[KHFANIEOHBD];
			MINFPCEENFN = LNPJEAJOJDE[KHFANIEOHBD];
			if (LIPNHOMGGHF.FAKHAFKOBPB == 50 && NAEEIFNFBBO.BDLIKACHFDK >= 2 && NAADDLFFIHG[0].BPJFLJPKKJK == 0 && NAADDLFFIHG[0].AHBNKMMMGFI > 0 && BLNKDHIGFAN.GIBHLNFEPKE != 1f && (NEGAFEHECNL.LODPJDDLEKI <= 0 || (NEGAFEHECNL.BOICBPIFBLJ != 1 && NEGAFEHECNL.BOICBPIFBLJ != 3)))
			{
				EEJMAFKHDIC(KHFANIEOHBD);
			}
			if (BLNKDHIGFAN.FIJILHEFHIK(GMFBPIPOCEH[KHFANIEOHBD], KIELPDJDKAO[KHFANIEOHBD]) && MMNNBOJMEJF < KHFANIEOHBD + 1)
			{
				MMNNBOJMEJF = KHFANIEOHBD + 1;
			}
		}
		if (LKCNKOJGIPD == 0)
		{
			MMNNBOJMEJF = 0;
		}
		if (LKCNKOJGIPD >= 2)
		{
			if (!BLNKDHIGFAN.FIJILHEFHIK(GMFBPIPOCEH[0], KIELPDJDKAO[0]) || !BLNKDHIGFAN.FIJILHEFHIK(GMFBPIPOCEH[1], KIELPDJDKAO[1]))
			{
				return;
			}
			if (KPOFOJOJGDF == 0f || AIEOAPKICPM == 0f)
			{
				if (LIPNHOMGGHF.FAKHAFKOBPB == 29)
				{
					Atlas.oldScale = Atlas.scale;
				}
				else
				{
					BLNKDHIGFAN.DCLAJILMLMK = BLNKDHIGFAN.JHGPIHNAADD;
					BLNKDHIGFAN.NLBDCNFGBDL = BLNKDHIGFAN.AMMOCBAOABP;
				}
			}
			if (KPOFOJOJGDF == 0f)
			{
				KPOFOJOJGDF = Mathf.Abs(GMFBPIPOCEH[0] - GMFBPIPOCEH[1]);
			}
			if (AIEOAPKICPM == 0f)
			{
				AIEOAPKICPM = Mathf.Abs(KIELPDJDKAO[0] - KIELPDJDKAO[1]);
			}
			IHEDIODNPFI = Mathf.Abs(CLMFLPKAJKD[0] - CLMFLPKAJKD[1]);
			HALIOKJGKDO = Mathf.Abs(LNPJEAJOJDE[0] - LNPJEAJOJDE[1]);
			if (LIPNHOMGGHF.FAKHAFKOBPB == 29)
			{
				Atlas.KHGDEBJPJON(KPOFOJOJGDF, AIEOAPKICPM, IHEDIODNPFI, HALIOKJGKDO);
			}
			else
			{
				BLNKDHIGFAN.KHGDEBJPJON(KPOFOJOJGDF, AIEOAPKICPM, IHEDIODNPFI, HALIOKJGKDO);
			}
		}
		else
		{
			if (IHEDIODNPFI > 0f)
			{
				IHEDIODNPFI = 0f - IHEDIODNPFI;
			}
			if (HALIOKJGKDO > 0f)
			{
				HALIOKJGKDO = 0f - HALIOKJGKDO;
			}
			KPOFOJOJGDF = 0f;
			AIEOAPKICPM = 0f;
		}
	}

	public static void GLLPCHHBEJH(int NEACJOFCKBJ)
	{
		for (int i = 1; i <= NGCNKGDDKGF; i++)
		{
			if ((NAADDLFFIHG[i].BPJFLJPKKJK == NAADDLFFIHG[NEACJOFCKBJ].BPJFLJPKKJK || NAADDLFFIHG[i].BPJFLJPKKJK == APPLGAOCIOP) && i != NEACJOFCKBJ)
			{
				Debug.Log("Sharing calibration with port " + i + " (" + NAADDLFFIHG[i].BPJFLJPKKJK + ")");
				NAADDLFFIHG[i].GLNKHGMAAJJ = NAADDLFFIHG[NEACJOFCKBJ].GLNKHGMAAJJ;
				NAADDLFFIHG[i].AONLBFHIEEI = NAADDLFFIHG[NEACJOFCKBJ].AONLBFHIEEI;
				NAADDLFFIHG[i].BPJFLJPKKJK = APPLGAOCIOP;
			}
		}
		NAADDLFFIHG[NEACJOFCKBJ].BPJFLJPKKJK = APPLGAOCIOP;
	}
}

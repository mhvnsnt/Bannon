using UnityEngine;
using UnityEngine.UI;

public static class HJMNFNHBABO
{
	public static GameObject DECKHNGKJNJ;

	public static GameObject[] CEFPEHMHOKC = new GameObject[6];

	public static GameObject[] GMHKLJJELBO = new GameObject[6];

	public static Text[] FHOEKMHCCEM = new Text[6];

	public static Text[] JAFNFBLIALC = new Text[6];

	public static GameObject MJEDHOPEKBP;

	public static GameObject EKAAJFOGLBL;

	public static GameObject IJLALJBICKF;

	public static Text AACIJDIDHFD;

	public static Text BGJFOLCBIMD;

	public static GameObject APKBPDHAJDL;

	public static float ENHEGKHJLPB;

	public static int GKKIGEHOBDM;

	public static int LBKOPBCOLCL;

	public static float HOJEEANCDJB;

	public static int MOCKGJCFIDJ;

	public static int NNIPJABHKBM;

	public static int HEKDDODOBCL;

	public static int IFJJAMMFEJN;

	public static int GMJAJEGMOON;

	public static int BJCCGIBJPHE;

	public static int LHOKKLCBPJO;

	public static int KHIPDAODEEJ;

	public static int AIIBFMPGJGM;

	public static int LKJAHIGCCIF = -6;

	public static int FKKCKHCBABH = 9;

	public static int FACCLLDILBH;

	public static int NNMDEFLLNBF;

	public static int GFCNPDNGECD;

	public static int PIEMLEPEDFN;

	public static int HPHPNJIGCDC;

	public static int CNCIKGDJIJM;

	public static int OEGLNPMNEOE;

	public static int HFLIMHPAAMB;

	public static float LMADDGDMBGB;

	public static float EODCNMAEOGE;

	public static float MIOFLDELKJB;

	public static int BJGLJJJELFI(int NEJAGOANPLP, int AMNCPPLOKLJ, int PGANHLDMKKE = 0)
	{
		float num = 1f;
		if (AMNCPPLOKLJ < 0)
		{
			num = ((PGANHLDMKKE <= 0) ? (num + 0.1f) : (num + 0.2f));
		}
		if (AMNCPPLOKLJ > 0)
		{
			num = ((PGANHLDMKKE <= 0) ? (num - 0.2f) : (num - 0.1f));
		}
		if (NAEEIFNFBBO.CBMHGKFFHJE == 2 && (AMNCPPLOKLJ == 3 || AMNCPPLOKLJ == -4))
		{
			num = 1f;
		}
		Debug.Log("Filtering contract through " + num + " because of clause " + AMNCPPLOKLJ + " entitled=" + PGANHLDMKKE);
		return Mathf.RoundToInt((float)NEJAGOANPLP * num);
	}

	public static void PMLFLNDIEFE(Character BBPPMGDKCBJ, int CHGGBAODFLD, int LJPINEGLLLF = 0)
	{
		NNMDEFLLNBF = GFCNPDNGECD;
		PIEMLEPEDFN = 0;
		Roster roster = Characters.fedData[CHGGBAODFLD];
		if (NAEEIFNFBBO.CBMHGKFFHJE == 2)
		{
			LKJAHIGCCIF = -6;
		}
		else
		{
			LKJAHIGCCIF = -5;
		}
		GKKIGEHOBDM = BBPPMGDKCBJ.BKKEKEGBAGJ();
		GKKIGEHOBDM = Mathf.RoundToInt((float)GKKIGEHOBDM * Random.Range(0.9f, 1.1f));
		if (CHGGBAODFLD == Characters.no_feds)
		{
			GKKIGEHOBDM = Mathf.RoundToInt((float)GKKIGEHOBDM * 1.5f);
		}
		if (LJPINEGLLLF >= 0 && BBPPMGDKCBJ.contract > 0 && GKKIGEHOBDM < BBPPMGDKCBJ.salary)
		{
			GKKIGEHOBDM = BBPPMGDKCBJ.salary;
		}
		LBKOPBCOLCL = 0;
		if (NAEEIFNFBBO.CBMHGKFFHJE == 2 && BBPPMGDKCBJ.fed != CHGGBAODFLD && LJPINEGLLLF <= 0)
		{
			LBKOPBCOLCL = BBPPMGDKCBJ.salary * BBPPMGDKCBJ.contract;
			if (BBPPMGDKCBJ.salary < BBPPMGDKCBJ.worth / 2)
			{
				LBKOPBCOLCL = BBPPMGDKCBJ.worth * BBPPMGDKCBJ.contract;
			}
		}
		MOCKGJCFIDJ = LBKOPBCOLCL;
		NNIPJABHKBM = BBPPMGDKCBJ.salary;
		HEKDDODOBCL = BBPPMGDKCBJ.contract;
		if (HEKDDODOBCL < 4)
		{
			HEKDDODOBCL = NAEEIFNFBBO.PMEEFNOLAGF(4, 48);
			if (NAEEIFNFBBO.KOJHOLFFKFG <= 0 && NAEEIFNFBBO.EKFJCKLKELN > 0 && HEKDDODOBCL >= 8)
			{
				HEKDDODOBCL /= 2;
			}
			if (CHGGBAODFLD == Characters.no_feds)
			{
				HEKDDODOBCL = NAEEIFNFBBO.PMEEFNOLAGF(2, 12);
			}
		}
		IFJJAMMFEJN = BBPPMGDKCBJ.clause;
		if (LJPINEGLLLF < 0)
		{
			HEKDDODOBCL = NAEEIFNFBBO.PMEEFNOLAGF(4, 48);
			if (NAEEIFNFBBO.KOJHOLFFKFG <= 0 && NAEEIFNFBBO.EKFJCKLKELN > 0 && HEKDDODOBCL >= 8)
			{
				HEKDDODOBCL /= 2;
			}
			if (CHGGBAODFLD == Characters.no_feds)
			{
				HEKDDODOBCL = NAEEIFNFBBO.PMEEFNOLAGF(2, 12);
			}
			NNIPJABHKBM = Mathf.RoundToInt((float)GKKIGEHOBDM * Random.Range(0.8f, 1.1f));
			NNIPJABHKBM = BJHLEBDJAGG(NNIPJABHKBM, HEKDDODOBCL);
			AIIBFMPGJGM = NAEEIFNFBBO.PMEEFNOLAGF(LKJAHIGCCIF, FKKCKHCBABH);
			if ((CHGGBAODFLD == 2 || CHGGBAODFLD == 7) && Random.Range(50f, roster.rating) > BBPPMGDKCBJ.stat[1])
			{
				AIIBFMPGJGM = -1;
			}
			if (BBPPMGDKCBJ.fed == Characters.school && Random.Range(50f, roster.rating) > BBPPMGDKCBJ.stat[1])
			{
				AIIBFMPGJGM = NAEEIFNFBBO.PMEEFNOLAGF(LKJAHIGCCIF, -1);
			}
			if ((BBPPMGDKCBJ.relationship[1] > 0 || BBPPMGDKCBJ.relationship[2] > 0) && Random.Range(50f, BBPPMGDKCBJ.stat[1]) > Random.Range(50f, roster.rating))
			{
				AIIBFMPGJGM = 7;
			}
			if (AIIBFMPGJGM > 0 && AIIBFMPGJGM != 2 && AIIBFMPGJGM != 3)
			{
				if (Random.Range(50f, roster.rating) > BBPPMGDKCBJ.stat[1])
				{
					AIIBFMPGJGM = 0;
				}
				if (NAEEIFNFBBO.KOJHOLFFKFG <= 0 && NAEEIFNFBBO.EKFJCKLKELN > 0)
				{
					AIIBFMPGJGM = 0;
				}
			}
			if (AIIBFMPGJGM == 6 && ABOFMHEDFLI(BBPPMGDKCBJ, CHGGBAODFLD, AIIBFMPGJGM) == 0)
			{
				AIIBFMPGJGM = 0;
			}
			if (AIIBFMPGJGM == 7 && BBPPMGDKCBJ.relationship[1] + BBPPMGDKCBJ.relationship[2] + BBPPMGDKCBJ.relationship[5] == 0)
			{
				AIIBFMPGJGM = 0;
			}
			if (AIIBFMPGJGM == 8 && CHGGBAODFLD == Characters.no_feds)
			{
				AIIBFMPGJGM = 0;
			}
			if (AIIBFMPGJGM == 8 && ABOFMHEDFLI(BBPPMGDKCBJ, CHGGBAODFLD, AIIBFMPGJGM) == 0 && BBPPMGDKCBJ.FBIIPBMKAGK() == 0)
			{
				AIIBFMPGJGM = 0;
			}
			IFJJAMMFEJN = AIIBFMPGJGM;
			NNIPJABHKBM = BJGLJJJELFI(NNIPJABHKBM, IFJJAMMFEJN, ABOFMHEDFLI(BBPPMGDKCBJ, CHGGBAODFLD, IFJJAMMFEJN));
			HOJEEANCDJB = NAEEIFNFBBO.PMEEFNOLAGF(-1, 0);
			if (NAEEIFNFBBO.PMEEFNOLAGF(0, 4) == 0)
			{
				HOJEEANCDJB = 0.25f * (float)NAEEIFNFBBO.PMEEFNOLAGF(1, 4);
			}
			if (HOJEEANCDJB > 0f)
			{
				MOCKGJCFIDJ = Mathf.RoundToInt((float)(NNIPJABHKBM * HEKDDODOBCL) * HOJEEANCDJB);
				NNIPJABHKBM = Mathf.RoundToInt((float)NNIPJABHKBM * (1f - HOJEEANCDJB));
			}
		}
		if (LJPINEGLLLF >= 0)
		{
			AIIBFMPGJGM = NAEEIFNFBBO.PMEEFNOLAGF(0, FKKCKHCBABH);
			if (NAEEIFNFBBO.CBMHGKFFHJE == 1 || BBPPMGDKCBJ.fed != CHGGBAODFLD)
			{
				if (BBPPMGDKCBJ.relationship[1] > 0 && Random.Range(0f, BBPPMGDKCBJ.stat[1]) > 50f)
				{
					AIIBFMPGJGM = 7;
				}
				if (BBPPMGDKCBJ.relationship[2] > 0 && Random.Range(0f, BBPPMGDKCBJ.stat[1]) > 50f)
				{
					AIIBFMPGJGM = 7;
				}
			}
			if (AIIBFMPGJGM > 0 && ABOFMHEDFLI(BBPPMGDKCBJ, CHGGBAODFLD, AIIBFMPGJGM) == 0 && Random.Range(25f, BBPPMGDKCBJ.stat[1]) < 50f)
			{
				AIIBFMPGJGM = 0;
			}
			if (AIIBFMPGJGM == 3 && NAEEIFNFBBO.CBMHGKFFHJE == 2)
			{
				AIIBFMPGJGM = 0;
			}
			if (AIIBFMPGJGM == 7 && BBPPMGDKCBJ.relationship[1] + BBPPMGDKCBJ.relationship[2] + BBPPMGDKCBJ.relationship[5] == 0)
			{
				AIIBFMPGJGM = 0;
			}
			if (AIIBFMPGJGM == 7 && BBPPMGDKCBJ.fed == CHGGBAODFLD && NAEEIFNFBBO.CBMHGKFFHJE == 2 && (BBPPMGDKCBJ.relationship[5] == 0 || Random.Range(25f, BBPPMGDKCBJ.stat[1]) < 50f))
			{
				AIIBFMPGJGM = 0;
			}
			if (AIIBFMPGJGM == 8 && CHGGBAODFLD == Characters.no_feds)
			{
				AIIBFMPGJGM = 0;
			}
			HOJEEANCDJB = NAEEIFNFBBO.PMEEFNOLAGF(-1, 0);
			if (NAEEIFNFBBO.PMEEFNOLAGF(0, 4) == 0)
			{
				HOJEEANCDJB = 0.25f * (float)NAEEIFNFBBO.PMEEFNOLAGF(1, 4);
			}
		}
		if (LJPINEGLLLF > 0)
		{
			HEKDDODOBCL = NAEEIFNFBBO.PMEEFNOLAGF(4, 48);
			if (NAEEIFNFBBO.KOJHOLFFKFG <= 0 && NAEEIFNFBBO.EKFJCKLKELN > 0 && HEKDDODOBCL >= 8)
			{
				HEKDDODOBCL /= 2;
			}
			if (CHGGBAODFLD == Characters.no_feds)
			{
				HEKDDODOBCL = NAEEIFNFBBO.PMEEFNOLAGF(2, 12);
			}
			NNIPJABHKBM = Mathf.RoundToInt((float)GKKIGEHOBDM * Random.Range(0.9f, 1.2f));
			NNIPJABHKBM = BJHLEBDJAGG(NNIPJABHKBM, HEKDDODOBCL);
			IFJJAMMFEJN = AIIBFMPGJGM;
			NNIPJABHKBM = BJGLJJJELFI(NNIPJABHKBM, IFJJAMMFEJN, ABOFMHEDFLI(BBPPMGDKCBJ, CHGGBAODFLD, IFJJAMMFEJN));
			if (HOJEEANCDJB > 0f)
			{
				MOCKGJCFIDJ = Mathf.RoundToInt((float)(NNIPJABHKBM * HEKDDODOBCL) * HOJEEANCDJB);
				NNIPJABHKBM = Mathf.RoundToInt((float)NNIPJABHKBM * (1f - HOJEEANCDJB));
			}
		}
		NNIPJABHKBM = NAEEIFNFBBO.HCAHNIBLCMI(NNIPJABHKBM, 100);
		MOCKGJCFIDJ = NAEEIFNFBBO.HCAHNIBLCMI(MOCKGJCFIDJ, 1000);
		if (MOCKGJCFIDJ < LBKOPBCOLCL)
		{
			MOCKGJCFIDJ = LBKOPBCOLCL;
		}
		GMJAJEGMOON = MOCKGJCFIDJ;
		BJCCGIBJPHE = NNIPJABHKBM;
		LHOKKLCBPJO = HEKDDODOBCL;
		KHIPDAODEEJ = IFJJAMMFEJN;
		CNCIKGDJIJM = NAEEIFNFBBO.PMEEFNOLAGF(1, 10);
		ENHEGKHJLPB = -500f;
		LMADDGDMBGB = 0f;
	}

	public static string KDDDGLMLBOJ(int AMNCPPLOKLJ, int JILAMJMJALE = 0)
	{
		string result = "None";
		string result2 = "";
		if (AMNCPPLOKLJ == -6)
		{
			result = "Immediate Start";
			result2 = "(Will be available without delay)";
		}
		if (AMNCPPLOKLJ == -5)
		{
			result = "Overtime";
			result2 = "(Cannot refuse additional responsibilities)";
			if (NAEEIFNFBBO.CBMHGKFFHJE == 2)
			{
				result2 = "(Expected to work several times per show)";
			}
		}
		if (AMNCPPLOKLJ == -4)
		{
			result = "Incentive";
			result2 = "(Only paid for winning matches)";
		}
		if (AMNCPPLOKLJ == -3)
		{
			result = "Enhancement Talent";
			result2 = "(Only paid for losing matches)";
			if (NAEEIFNFBBO.CBMHGKFFHJE == 2)
			{
				result2 = "(Not expected to win matches)";
			}
		}
		if (AMNCPPLOKLJ == -2)
		{
			result = "No Compete";
			result2 = "(May not sign with a rival promotion)";
		}
		if (AMNCPPLOKLJ == -1)
		{
			result = "No Creative Control";
			result2 = "(May not make or refuse any changes)";
		}
		if (AMNCPPLOKLJ == 1)
		{
			result = "Creative Control";
			result2 = "(Right to make or refuse any changes)";
		}
		if (AMNCPPLOKLJ == 2)
		{
			result = "Iron Clad";
			result2 = "(Cannot be terminated prematurely by either party)";
		}
		if (AMNCPPLOKLJ == 3)
		{
			result = "Win Bonus";
			result2 = "(Wins pay more and losses pay less)";
		}
		if (AMNCPPLOKLJ == 4)
		{
			result = "Downside Guarantee";
			result2 = "(Paid each week no matter what)";
		}
		if (AMNCPPLOKLJ == 5)
		{
			result = "Health Insurance";
			result2 = "(Compensated for any health issues)";
		}
		if (AMNCPPLOKLJ == 6)
		{
			result = "Favoured Nations";
			result2 = "(Pay rises to match any other employee)";
		}
		if (AMNCPPLOKLJ == 7)
		{
			result = "Nepotism";
			result2 = "(Existing relationships are signed to the same deal)";
		}
		if (AMNCPPLOKLJ == 8)
		{
			result = "Title Push";
			result2 = "(Promised to be booked as or against a champion)";
		}
		if (AMNCPPLOKLJ == 9)
		{
			result = "Part Time";
			result2 = "(Scheduled to work fewer dates)";
		}
		if (JILAMJMJALE > 0)
		{
			return result2;
		}
		return result;
	}

	public static void KIGJPPDJEGB()
	{
		DECKHNGKJNJ = Object.Instantiate(MCDCDEBALPI.PDLLNOFMACB);
		DECKHNGKJNJ.name = "Contract Page";
		DECKHNGKJNJ.transform.SetParent(GameObject.Find("Display").transform, worldPositionStays: false);
		MJEDHOPEKBP = DECKHNGKJNJ.transform.Find("Cross").gameObject;
		AACIJDIDHFD = MJEDHOPEKBP.GetComponent<Text>();
		GFCNPDNGECD = 5;
		for (FACCLLDILBH = 1; FACCLLDILBH <= GFCNPDNGECD; FACCLLDILBH++)
		{
			CEFPEHMHOKC[FACCLLDILBH] = DECKHNGKJNJ.transform.Find("Title" + FACCLLDILBH.ToString("00")).gameObject;
			FHOEKMHCCEM[FACCLLDILBH] = CEFPEHMHOKC[FACCLLDILBH].GetComponent<Text>();
			GMHKLJJELBO[FACCLLDILBH] = DECKHNGKJNJ.transform.Find("Value" + FACCLLDILBH.ToString("00")).gameObject;
			JAFNFBLIALC[FACCLLDILBH] = GMHKLJJELBO[FACCLLDILBH].GetComponent<Text>();
		}
		EKAAJFOGLBL = DECKHNGKJNJ.transform.Find("ClauseExplain").gameObject;
		BGJFOLCBIMD = EKAAJFOGLBL.GetComponent<Text>();
		IJLALJBICKF = DECKHNGKJNJ.transform.Find("SignatureLine").gameObject;
		APKBPDHAJDL = DECKHNGKJNJ.transform.Find("Prompts").gameObject;
		if (HKJOAJOKOIJ.OKJGPLCBHEO == 2)
		{
			APKBPDHAJDL.transform.Find("Right").eulerAngles = new Vector3(0f, 0f, 180f);
		}
		if (LIPNHOMGGHF.JAKMHECDDBI() == 0 || NAEEIFNFBBO.JAGLANAHLMB == 0)
		{
			APKBPDHAJDL.SetActive(value: false);
		}
	}

	public static int HHHGMABOEGG(Character BBPPMGDKCBJ, int CHGGBAODFLD, int KPHPHMODHPO)
	{
		int num = 0;
		if (BBPPMGDKCBJ.relationship[KPHPHMODHPO] > 0)
		{
			Character character = Characters.c[BBPPMGDKCBJ.relationship[KPHPHMODHPO]];
			if ((KPHPHMODHPO == 1 || KPHPHMODHPO == 2) && (NAEEIFNFBBO.CBMHGKFFHJE == 1 || character.fed != CHGGBAODFLD))
			{
				num = 1;
			}
			if (KPHPHMODHPO == 3 && NAEEIFNFBBO.CBMHGKFFHJE == 1)
			{
				num = 1;
			}
			if (KPHPHMODHPO == 5 && NAEEIFNFBBO.CBMHGKFFHJE == 2)
			{
				num = 1;
			}
			if (character.id == Characters.fedData[character.fed].booker || character.id == Characters.fedData[CHGGBAODFLD].owner)
			{
				num = 0;
			}
			if (character.fed == 0)
			{
				num = 0;
			}
			num = character.id * num;
			Debug.Log("Nepotism for " + BBPPMGDKCBJ.name + " (" + BBPPMGDKCBJ.fed + ") and " + character.name + " (" + character.fed + ") at slot " + KPHPHMODHPO + " = " + num);
		}
		return num;
	}

	public static void CNKMFENKIPI()
	{
		OEGLNPMNEOE = 0;
		if (EODCNMAEOGE > 8f)
		{
			EODCNMAEOGE = 8f;
		}
		EODCNMAEOGE = Mathf.MoveTowards(EODCNMAEOGE, 0f, 0.2f);
		if (NNMDEFLLNBF <= 3 && LMADDGDMBGB > 8f - EODCNMAEOGE)
		{
			LMADDGDMBGB = 8f - EODCNMAEOGE;
			if (LMADDGDMBGB < 1f)
			{
				LMADDGDMBGB = 1f;
			}
		}
		LMADDGDMBGB = Mathf.MoveTowards(LMADDGDMBGB, 0f, 1f);
		if (MIOFLDELKJB > 0f)
		{
			MIOFLDELKJB -= 1f;
		}
		if (ENHEGKHJLPB > 200f && PIEMLEPEDFN == 0 && HKJOAJOKOIJ.EOOBMIDCKIF > 0f)
		{
			EODCNMAEOGE += 0.4f;
			if (NAEEIFNFBBO.FHPCDHIGILG(HKJOAJOKOIJ.GMCCPOAIBHC, HKJOAJOKOIJ.MINFPCEENFN, MJEDHOPEKBP.transform.position.x, MJEDHOPEKBP.transform.position.y) < 50f * NAEEIFNFBBO.IADPBBEPJKF)
			{
				NNMDEFLLNBF = 0;
				PIEMLEPEDFN = -1;
				CHLPMKEGJBJ.DNNPEAOCDOG(CHLPMKEGJBJ.CPJAPKAKGEE[2], -0.1f);
			}
			for (FACCLLDILBH = 1; FACCLLDILBH < GFCNPDNGECD; FACCLLDILBH++)
			{
				if ((LMADDGDMBGB == 0f || NNMDEFLLNBF != FACCLLDILBH || HKJOAJOKOIJ.EOOBMIDCKIF == 1f) && Mathf.Abs(HKJOAJOKOIJ.MINFPCEENFN - GMHKLJJELBO[FACCLLDILBH].transform.position.y) < 30f * NAEEIFNFBBO.PNHIGOBEEBB && Mathf.Abs(HKJOAJOKOIJ.GMCCPOAIBHC - GMHKLJJELBO[FACCLLDILBH].transform.position.x) < 300f * NAEEIFNFBBO.IADPBBEPJKF)
				{
					NNMDEFLLNBF = FACCLLDILBH;
					if (HKJOAJOKOIJ.GMCCPOAIBHC > GMHKLJJELBO[FACCLLDILBH].transform.position.x)
					{
						OEGLNPMNEOE = 1;
					}
					else
					{
						OEGLNPMNEOE = -1;
					}
					LMADDGDMBGB = 8f;
				}
			}
			if (Mathf.Abs(HKJOAJOKOIJ.MINFPCEENFN - GMHKLJJELBO[GFCNPDNGECD].transform.position.y) < 50f * NAEEIFNFBBO.PNHIGOBEEBB && Mathf.Abs(HKJOAJOKOIJ.GMCCPOAIBHC - GMHKLJJELBO[GFCNPDNGECD].transform.position.x) < 200f * NAEEIFNFBBO.IADPBBEPJKF)
			{
				NNMDEFLLNBF = GFCNPDNGECD;
				PIEMLEPEDFN = 1;
				CHLPMKEGJBJ.DNNPEAOCDOG(CHLPMKEGJBJ.OPFEBOFFGAF[3], -0.1f);
			}
		}
		BJMGCKGNCHO bJMGCKGNCHO = HKJOAJOKOIJ.NAADDLFFIHG[HKJOAJOKOIJ.EMLDNFEIKCK];
		if (NEGAFEHECNL.NNMDEFLLNBF > 0 && LIPNHOMGGHF.FAKHAFKOBPB == 50 && NJBJIIIACEP.OAAMGFLINOB[NEGAFEHECNL.NNMDEFLLNBF].NLOOBNDGIKO.BPJFLJPKKJK >= 5)
		{
			bJMGCKGNCHO = NJBJIIIACEP.OAAMGFLINOB[NEGAFEHECNL.NNMDEFLLNBF].NLOOBNDGIKO;
		}
		if (ENHEGKHJLPB > 200f && PIEMLEPEDFN == 0)
		{
			if (bJMGCKGNCHO.PBCGIACDENG() != 0 || bJMGCKGNCHO.DHBFOHLEFOD[1] != 0 || Input.GetKeyDown(KeyCode.Escape))
			{
				NNMDEFLLNBF = 0;
				PIEMLEPEDFN = -1;
				CHLPMKEGJBJ.DNNPEAOCDOG(CHLPMKEGJBJ.CPJAPKAKGEE[2], -0.1f);
			}
			if (LIPNHOMGGHF.JAKMHECDDBI() > 0 && NNMDEFLLNBF == 0)
			{
				NNMDEFLLNBF = GFCNPDNGECD;
			}
			if (LMADDGDMBGB == 0f)
			{
				if (bJMGCKGNCHO.PNLIFOBMMGG > 0f && NNMDEFLLNBF > 1)
				{
					NNMDEFLLNBF--;
					CHLPMKEGJBJ.DNNPEAOCDOG(CHLPMKEGJBJ.OPFEBOFFGAF[1], -0.1f, 0.5f);
					LMADDGDMBGB = 8f;
				}
				if (bJMGCKGNCHO.PNLIFOBMMGG < 0f && NNMDEFLLNBF < GFCNPDNGECD)
				{
					NNMDEFLLNBF++;
					CHLPMKEGJBJ.DNNPEAOCDOG(CHLPMKEGJBJ.OPFEBOFFGAF[1], -0.1f, 0.5f);
					LMADDGDMBGB = 8f;
				}
			}
			if (bJMGCKGNCHO.PBCGIACDENG() == 0)
			{
				if (bJMGCKGNCHO.IOIJFFLMBCH[2] != 0 || bJMGCKGNCHO.IOIJFFLMBCH[3] != 0 || bJMGCKGNCHO.IMBKMMOCBBF > 0.5f)
				{
					EODCNMAEOGE += 0.4f;
					if (LMADDGDMBGB == 0f)
					{
						OEGLNPMNEOE = 1;
						LMADDGDMBGB = 8f;
					}
				}
				if (bJMGCKGNCHO.IOIJFFLMBCH[4] != 0 || bJMGCKGNCHO.IMBKMMOCBBF < -0.5f)
				{
					EODCNMAEOGE += 0.4f;
					if (LMADDGDMBGB == 0f)
					{
						OEGLNPMNEOE = -1;
						LMADDGDMBGB = 8f;
					}
				}
				if (NNMDEFLLNBF == GFCNPDNGECD && (bJMGCKGNCHO.IOIJFFLMBCH[4] != 0 || bJMGCKGNCHO.IOIJFFLMBCH[3] != 0 || bJMGCKGNCHO.IOIJFFLMBCH[2] != 0))
				{
					PIEMLEPEDFN = 1;
					CHLPMKEGJBJ.DNNPEAOCDOG(CHLPMKEGJBJ.OPFEBOFFGAF[3], -0.12f);
				}
				if (bJMGCKGNCHO.DHBFOHLEFOD[2] != 0)
				{
					NNMDEFLLNBF = GFCNPDNGECD;
					PIEMLEPEDFN = 1;
					CHLPMKEGJBJ.DNNPEAOCDOG(CHLPMKEGJBJ.OPFEBOFFGAF[3], -0.1f);
				}
			}
		}
		if (LIPNHOMGGHF.JAKMHECDDBI() > 0 && NAEEIFNFBBO.JAGLANAHLMB > 0)
		{
			if (ENHEGKHJLPB > 200f && PIEMLEPEDFN == 0 && NNMDEFLLNBF > 0)
			{
				APKBPDHAJDL.SetActive(value: true);
			}
			else
			{
				APKBPDHAJDL.SetActive(value: false);
			}
			for (FACCLLDILBH = 1; FACCLLDILBH <= GFCNPDNGECD; FACCLLDILBH++)
			{
				if (NNMDEFLLNBF == FACCLLDILBH)
				{
					APKBPDHAJDL.transform.localPosition = new Vector3(0f, GMHKLJJELBO[FACCLLDILBH].transform.localPosition.y, 0f);
				}
			}
		}
		if (OEGLNPMNEOE != 0)
		{
			if (MIOFLDELKJB == 0f)
			{
				CHLPMKEGJBJ.DNNPEAOCDOG(CHLPMKEGJBJ.OPFEBOFFGAF[2], 1f + (float)OEGLNPMNEOE / 10f, 1f - EODCNMAEOGE / 8f);
				MIOFLDELKJB = 5f;
			}
			if (NNMDEFLLNBF >= 1 && NNMDEFLLNBF <= 4)
			{
				HPHPNJIGCDC = 1;
			}
			if (NNMDEFLLNBF == 1)
			{
				if (MOCKGJCFIDJ >= 100000)
				{
					MOCKGJCFIDJ += 10000 * OEGLNPMNEOE;
				}
				else
				{
					MOCKGJCFIDJ += 1000 * OEGLNPMNEOE;
				}
				MOCKGJCFIDJ = NAEEIFNFBBO.HCAHNIBLCMI(MOCKGJCFIDJ, 1000);
			}
			if (NNMDEFLLNBF == 2)
			{
				if (NNIPJABHKBM >= 10000)
				{
					NNIPJABHKBM += 1000 * OEGLNPMNEOE;
				}
				else
				{
					NNIPJABHKBM += 100 * OEGLNPMNEOE;
				}
				NNIPJABHKBM = NAEEIFNFBBO.HCAHNIBLCMI(NNIPJABHKBM, 100);
			}
			if (NNMDEFLLNBF == 3)
			{
				HEKDDODOBCL += OEGLNPMNEOE;
			}
			if (NNMDEFLLNBF == 4)
			{
				IFJJAMMFEJN += OEGLNPMNEOE;
			}
			GMHKLJJELBO[NNMDEFLLNBF].transform.localScale = new Vector3(1f + (float)OEGLNPMNEOE / 10f, 1f + (float)OEGLNPMNEOE / 10f, 1f);
			if (OEGLNPMNEOE != HFLIMHPAAMB)
			{
				EODCNMAEOGE = 0f;
			}
			HFLIMHPAAMB = OEGLNPMNEOE;
		}
		if (NAEEIFNFBBO.CBMHGKFFHJE == 2 && MOCKGJCFIDJ > Characters.fedData[Progress.fed].bank)
		{
			MOCKGJCFIDJ = Characters.fedData[Progress.fed].bank;
		}
		if (MOCKGJCFIDJ > 1000000)
		{
			MOCKGJCFIDJ = 1000000;
		}
		if (MOCKGJCFIDJ < 0)
		{
			MOCKGJCFIDJ = 0;
		}
		if (NNIPJABHKBM > 100000)
		{
			NNIPJABHKBM = 100000;
		}
		if (NNIPJABHKBM < 0)
		{
			NNIPJABHKBM = 0;
		}
		if (HEKDDODOBCL < 2)
		{
			HEKDDODOBCL = 2;
		}
		if (HEKDDODOBCL > 48)
		{
			HEKDDODOBCL = 48;
		}
		if (IFJJAMMFEJN < LKJAHIGCCIF)
		{
			IFJJAMMFEJN = FKKCKHCBABH;
		}
		if (IFJJAMMFEJN > FKKCKHCBABH)
		{
			IFJJAMMFEJN = LKJAHIGCCIF;
		}
		if (PIEMLEPEDFN < 0)
		{
			AACIJDIDHFD.color = new Color(1f, 0f, 0f);
			PIEMLEPEDFN--;
		}
		else
		{
			AACIJDIDHFD.color = new Color(0.5f, 0.1f, 0.1f);
		}
		for (FACCLLDILBH = 1; FACCLLDILBH <= GFCNPDNGECD; FACCLLDILBH++)
		{
			if (NNMDEFLLNBF == FACCLLDILBH)
			{
				FHOEKMHCCEM[FACCLLDILBH].color = new Color(0f, 0f, 0f);
				JAFNFBLIALC[FACCLLDILBH].color = new Color(0f, 0f, 0f);
				if (FACCLLDILBH == 4 && IFJJAMMFEJN < 0)
				{
					JAFNFBLIALC[FACCLLDILBH].color = new Color(0.5f, 0f, 0f);
				}
				if (FACCLLDILBH == 4 && IFJJAMMFEJN > 0)
				{
					JAFNFBLIALC[FACCLLDILBH].color = new Color(0f, 0.5f, 0f);
				}
			}
			else
			{
				FHOEKMHCCEM[FACCLLDILBH].color = new Color(0.5f, 0.5f, 0.5f);
				JAFNFBLIALC[FACCLLDILBH].color = new Color(0.5f, 0.5f, 0.5f);
				if (FACCLLDILBH == 4 && IFJJAMMFEJN < 0)
				{
					JAFNFBLIALC[FACCLLDILBH].color = new Color(0.6f, 0.5f, 0.5f);
				}
				if (FACCLLDILBH == 4 && IFJJAMMFEJN > 0)
				{
					JAFNFBLIALC[FACCLLDILBH].color = new Color(0.5f, 0.6f, 0.5f);
				}
			}
			if (FACCLLDILBH == GFCNPDNGECD && PIEMLEPEDFN == 1)
			{
				GMHKLJJELBO[FACCLLDILBH].transform.localScale = new Vector3(1.1f, 1.1f, 1f);
			}
			GMHKLJJELBO[FACCLLDILBH].transform.localScale = new Vector3(NAEEIFNFBBO.IFDOICDHAFC(GMHKLJJELBO[FACCLLDILBH].transform.localScale.x, 1f, 0.1f, 0.01f), NAEEIFNFBBO.IFDOICDHAFC(GMHKLJJELBO[FACCLLDILBH].transform.localScale.y, 1f, 0.1f, 0.01f), 1f);
		}
		JAFNFBLIALC[1].text = NAEEIFNFBBO.OHLEIAPHGOH("$", MOCKGJCFIDJ);
		JAFNFBLIALC[2].text = NAEEIFNFBBO.OHLEIAPHGOH("$", NNIPJABHKBM) + " per week";
		JAFNFBLIALC[3].text = HEKDDODOBCL + " weeks";
		JAFNFBLIALC[4].text = KDDDGLMLBOJ(IFJJAMMFEJN);
		BGJFOLCBIMD.text = KDDDGLMLBOJ(IFJJAMMFEJN, 1);
		if (NNMDEFLLNBF == 4)
		{
			BGJFOLCBIMD.color = new Color(0f, 0f, 0f);
		}
		else
		{
			BGJFOLCBIMD.color = new Color(0.5f, 0.5f, 0.5f);
		}
		if (NNMDEFLLNBF == GFCNPDNGECD)
		{
			MCDCDEBALPI.BBLJCJMDDLO(IJLALJBICKF, 0f, 0f, 0f);
		}
		else
		{
			MCDCDEBALPI.BBLJCJMDDLO(IJLALJBICKF, 0.5f, 0.5f, 0.5f);
		}
		if (PIEMLEPEDFN > 0)
		{
			JAFNFBLIALC[GFCNPDNGECD].text = NJBJIIIACEP.OAAMGFLINOB[NEGAFEHECNL.NNMDEFLLNBF].EMDMDLNJFKP.name;
			PIEMLEPEDFN++;
		}
		else
		{
			JAFNFBLIALC[GFCNPDNGECD].text = "";
		}
		float mICOEJFLCEC = -500f;
		if (NEGAFEHECNL.BOICBPIFBLJ == 3 && NEGAFEHECNL.IMJHCHECCED > 0f && PIEMLEPEDFN >= -5 && PIEMLEPEDFN <= 15)
		{
			mICOEJFLCEC = 250f;
		}
		ENHEGKHJLPB = NAEEIFNFBBO.IFDOICDHAFC(ENHEGKHJLPB, mICOEJFLCEC, 0.1f, 1f);
		DECKHNGKJNJ.transform.position = new Vector3(DECKHNGKJNJ.transform.position.x, ENHEGKHJLPB * NAEEIFNFBBO.PNHIGOBEEBB, 0f);
		if (ENHEGKHJLPB <= -500f)
		{
			DECKHNGKJNJ.SetActive(value: false);
		}
		else
		{
			DECKHNGKJNJ.SetActive(value: true);
		}
	}

	public static int FAHFIJABANL(Character BBPPMGDKCBJ, int CHGGBAODFLD)
	{
		int num = 2;
		if (GMJAJEGMOON == MOCKGJCFIDJ && BJCCGIBJPHE == NNIPJABHKBM && LHOKKLCBPJO == HEKDDODOBCL && KHIPDAODEEJ == IFJJAMMFEJN)
		{
			num = 1;
		}
		else
		{
			int num2 = BJHLEBDJAGG(GKKIGEHOBDM, HEKDDODOBCL);
			int num3 = BJGLJJJELFI(num2, IFJJAMMFEJN, ABOFMHEDFLI(BBPPMGDKCBJ, CHGGBAODFLD, IFJJAMMFEJN));
			int num4 = NNIPJABHKBM * HEKDDODOBCL + MOCKGJCFIDJ;
			if (IFJJAMMFEJN == 6)
			{
				int num5 = BBPPMGDKCBJ.ICICHIAODHL();
				if (num5 > 0)
				{
					num4 = Characters.c[num5].salary * HEKDDODOBCL + MOCKGJCFIDJ;
				}
			}
			_ = BJCCGIBJPHE;
			_ = LHOKKLCBPJO;
			_ = GMJAJEGMOON;
			int num6 = num3 * HEKDDODOBCL;
			int num7 = 0;
			int num8 = 0;
			if (num4 > num6)
			{
				num7 = 0;
				do
				{
					num8 = NAEEIFNFBBO.PMEEFNOLAGF(1, 3);
					num7++;
					if (((IFJJAMMFEJN <= 0 && KHIPDAODEEJ > 0) || (IFJJAMMFEJN < 0 && KHIPDAODEEJ >= 0)) && num8 == 1)
					{
						num = -19;
					}
					if (KHIPDAODEEJ > 0 && IFJJAMMFEJN > 0 && num8 == 2 && NNIPJABHKBM + MOCKGJCFIDJ > BJCCGIBJPHE + GMJAJEGMOON)
					{
						num = -17;
					}
					if (num8 == 3 && IFJJAMMFEJN > 0 && IFJJAMMFEJN != KHIPDAODEEJ)
					{
						num = -12;
						if (IFJJAMMFEJN == 1)
						{
							num = -11;
						}
						if (IFJJAMMFEJN == 4)
						{
							num = -13;
						}
						if (IFJJAMMFEJN == 5)
						{
							num = -15;
						}
					}
				}
				while (num >= 0 && num7 < 100);
			}
			int num9 = 0;
			if ((GMJAJEGMOON != MOCKGJCFIDJ || BJCCGIBJPHE != NNIPJABHKBM || LHOKKLCBPJO != HEKDDODOBCL) && (num >= 0 || (num < 0 && NAEEIFNFBBO.PMEEFNOLAGF(0, 1) == 0)))
			{
				num9 = 1;
			}
			if ((num9 > 0 && num4 > num6) || num4 > num2 * HEKDDODOBCL)
			{
				num7 = 0;
				do
				{
					num8 = NAEEIFNFBBO.PMEEFNOLAGF(1, 5);
					num7++;
					if (num8 == 1 && NNIPJABHKBM > BJCCGIBJPHE && MOCKGJCFIDJ <= GMJAJEGMOON)
					{
						num = -5;
					}
					if (num8 == 2 && MOCKGJCFIDJ > GMJAJEGMOON && NNIPJABHKBM <= BJCCGIBJPHE)
					{
						num = -4;
					}
					if (num8 == 3 && MOCKGJCFIDJ > GMJAJEGMOON && NNIPJABHKBM > BJCCGIBJPHE)
					{
						num = -3;
					}
					if (num8 >= 4 && HEKDDODOBCL < LHOKKLCBPJO)
					{
						num = -7;
					}
					if (num8 >= 4 && HEKDDODOBCL > LHOKKLCBPJO)
					{
						num = -6;
					}
					if (num8 == 5 && BBPPMGDKCBJ.worth * HEKDDODOBCL > num4)
					{
						num = -20;
					}
					if (num7 >= 100)
					{
						num = -1;
					}
				}
				while (num7 < 100 && num > 0);
				if (num >= 0)
				{
					num = -1;
				}
			}
			if (MOCKGJCFIDJ > num6 / 2 && MOCKGJCFIDJ > GMJAJEGMOON)
			{
				num = -9;
			}
			if (num4 > num6 * 2 && NAEEIFNFBBO.PMEEFNOLAGF(0, 1) == 0)
			{
				num = -8;
			}
			if (HEKDDODOBCL != LHOKKLCBPJO)
			{
				if ((HEKDDODOBCL <= 4 && num4 > num6 / 2) || HEKDDODOBCL <= 1)
				{
					num = -2;
				}
				if (HEKDDODOBCL > LHOKKLCBPJO && CHGGBAODFLD == Characters.no_feds && num >= 0)
				{
					num = -27;
				}
			}
			if (IFJJAMMFEJN > 0 && IFJJAMMFEJN != KHIPDAODEEJ && ABOFMHEDFLI(BBPPMGDKCBJ, CHGGBAODFLD, IFJJAMMFEJN) == 0)
			{
				if (IFJJAMMFEJN == 3 && num4 > num6 / 2)
				{
					num = -21;
				}
				if (IFJJAMMFEJN == 6)
				{
					num = -12;
				}
				if (IFJJAMMFEJN == 7 && num4 > num6 / 2)
				{
					num = -22;
				}
				if (IFJJAMMFEJN == 8)
				{
					num = -16;
				}
			}
			if (IFJJAMMFEJN == 7 && BBPPMGDKCBJ.relationship[1] + BBPPMGDKCBJ.relationship[2] + BBPPMGDKCBJ.relationship[3] + BBPPMGDKCBJ.relationship[5] == 0 && (num >= 0 || num == -22 || NAEEIFNFBBO.PMEEFNOLAGF(0, 1) == 0))
			{
				num = -14;
			}
			if (IFJJAMMFEJN == 8 && CHGGBAODFLD == Characters.no_feds)
			{
				num = -23;
			}
			if (NAEEIFNFBBO.KOJHOLFFKFG <= 0 && NAEEIFNFBBO.EKFJCKLKELN > 0 && num >= 0)
			{
				if (HEKDDODOBCL > LHOKKLCBPJO && NAEEIFNFBBO.PMEEFNOLAGF(0, 1) > 0)
				{
					num = -24;
				}
				if (IFJJAMMFEJN > 0 && IFJJAMMFEJN != KHIPDAODEEJ && NAEEIFNFBBO.PMEEFNOLAGF(0, 1) > 0)
				{
					num = -25;
				}
			}
			if (HPHPNJIGCDC == 0)
			{
				num = -26;
				CNCIKGDJIJM = 0;
			}
			if (num4 < num6 * 2 && num < 0 && CNCIKGDJIJM <= 1 && IFJJAMMFEJN != 6 && Random.Range(0f, BBPPMGDKCBJ.stat[1]) > Random.Range(50f, Characters.fedData[CHGGBAODFLD].rating))
			{
				num = 3;
			}
		}
		return num;
	}

	public static void MPBFKCENEDG(Character BBPPMGDKCBJ, int CHGGBAODFLD)
	{
		Debug.Log("Applying new contract to " + BBPPMGDKCBJ.name + " newFed=" + CHGGBAODFLD + " with clause=" + IFJJAMMFEJN);
		if (CHGGBAODFLD != BBPPMGDKCBJ.fed)
		{
			if (NAEEIFNFBBO.CBMHGKFFHJE == 1 && BBPPMGDKCBJ.id == Characters.star && NAEEIFNFBBO.PMEEFNOLAGF(-48, BBPPMGDKCBJ.contract) > 1)
			{
				NEGAFEHECNL.ICKAKILAKBB(Progress.date + 1, -804, Characters.fedData[BBPPMGDKCBJ.fed].booker, 0, 0);
			}
			if (NAEEIFNFBBO.CBMHGKFFHJE == 2 && NAEEIFNFBBO.PMEEFNOLAGF(-100, BBPPMGDKCBJ.contract) > 1)
			{
				NEGAFEHECNL.ICKAKILAKBB(Progress.date + 1, -805, Characters.fedData[BBPPMGDKCBJ.fed].booker, BBPPMGDKCBJ.id, 0);
			}
		}
		if (NAEEIFNFBBO.CBMHGKFFHJE == 1)
		{
			Progress.bank += MOCKGJCFIDJ;
		}
		if (NAEEIFNFBBO.CBMHGKFFHJE == 2)
		{
			Characters.fedData[CHGGBAODFLD].bank -= MOCKGJCFIDJ;
		}
		if (CHGGBAODFLD != BBPPMGDKCBJ.fed && IFJJAMMFEJN != 7)
		{
			BBPPMGDKCBJ.relationship[1] = 0;
			BBPPMGDKCBJ.relationship[2] = 0;
		}
		if (IFJJAMMFEJN == 1 && BBPPMGDKCBJ.clause != 1)
		{
			BBPPMGDKCBJ.agreement = 0;
		}
		if (NAEEIFNFBBO.CBMHGKFFHJE == 1)
		{
			NEGAFEHECNL.PCMJIACMFFN(1731, NNIPJABHKBM + MOCKGJCFIDJ / HEKDDODOBCL, CHGGBAODFLD);
			if (IFJJAMMFEJN != 0)
			{
				NEGAFEHECNL.PCMJIACMFFN(1732, IFJJAMMFEJN, CHGGBAODFLD);
			}
		}
		BBPPMGDKCBJ.HOIEFGAPONH(CHGGBAODFLD);
		BBPPMGDKCBJ.worth = GKKIGEHOBDM;
		BBPPMGDKCBJ.contract = HEKDDODOBCL;
		BBPPMGDKCBJ.salary = NNIPJABHKBM;
		BBPPMGDKCBJ.clause = IFJJAMMFEJN;
		if (IFJJAMMFEJN == 7)
		{
			int num = 0;
			for (int i = 1; i <= 6; i++)
			{
				if (HHHGMABOEGG(BBPPMGDKCBJ, CHGGBAODFLD, i) > 0 && (num == 0 || i <= 2))
				{
					Character character = Characters.c[BBPPMGDKCBJ.relationship[i]];
					Debug.Log("Nepotism signing relationship " + i + " (" + character.name + ") to same contract");
					character.HOIEFGAPONH(CHGGBAODFLD);
					character.contract = HEKDDODOBCL;
					character.salary = NNIPJABHKBM;
					if (character.salary < character.worth / 2)
					{
						character.salary = character.worth / 2;
					}
					character.clause = IFJJAMMFEJN;
					character.absent = BBPPMGDKCBJ.absent;
					num++;
				}
			}
		}
		if (IFJJAMMFEJN == 8 && NAEEIFNFBBO.CBMHGKFFHJE == 2 && Progress.date < 48 && BBPPMGDKCBJ.absent >= -1 && BBPPMGDKCBJ.absent <= 1)
		{
			if (BBPPMGDKCBJ.FBIIPBMKAGK() > 0)
			{
				Progress.JCIMNMHADEE(BBPPMGDKCBJ.id, 0);
			}
			else if (BBPPMGDKCBJ.gender == 1)
			{
				Progress.JCIMNMHADEE(BBPPMGDKCBJ.id, Characters.fedData[CHGGBAODFLD].champ[3, 1]);
			}
			else
			{
				Progress.JCIMNMHADEE(BBPPMGDKCBJ.id, Characters.fedData[CHGGBAODFLD].champ[1, 1]);
			}
		}
		if (IFJJAMMFEJN == 9 && NAEEIFNFBBO.CBMHGKFFHJE == 1)
		{
			Progress.IKEBBMJNFCD(Progress.date, Progress.date + HEKDDODOBCL);
		}
	}

	public static int ABOFMHEDFLI(Character BBPPMGDKCBJ, int CHGGBAODFLD, int AMNCPPLOKLJ)
	{
		int result = 0;
		if (AMNCPPLOKLJ > 0 && BBPPMGDKCBJ.stat[1] >= Characters.fedData[CHGGBAODFLD].rating)
		{
			result = 1;
		}
		if (AMNCPPLOKLJ == 3)
		{
			result = ((BBPPMGDKCBJ.stat[1] < Characters.fedData[CHGGBAODFLD].rating && BBPPMGDKCBJ.FBIIPBMKAGK() == 0) ? 1 : 0);
		}
		if (AMNCPPLOKLJ == 5 && BBPPMGDKCBJ.stat[5] >= Characters.fedData[CHGGBAODFLD].rating)
		{
			result = 1;
		}
		if (AMNCPPLOKLJ == 8 && BBPPMGDKCBJ.FBIIPBMKAGK() > 0)
		{
			result = 1;
		}
		return result;
	}

	public static int BJHLEBDJAGG(int NEJAGOANPLP, int NIMHPNKOPAE)
	{
		float num = 1f;
		if (NIMHPNKOPAE < 24)
		{
			num = (24f - (24f - (float)NIMHPNKOPAE) / 3f) / 24f;
		}
		if (NIMHPNKOPAE > 24)
		{
			num = (24f + ((float)NIMHPNKOPAE - 24f) / 4f) / 24f;
		}
		Debug.Log("Filtering contract through " + num + " from length=" + NIMHPNKOPAE);
		return Mathf.RoundToInt((float)NEJAGOANPLP * num);
	}

	public static int CBMFPPKBNHH(Character BBPPMGDKCBJ, int CHGGBAODFLD)
	{
		int num = 2;
		int num2 = BJHLEBDJAGG(GKKIGEHOBDM, HEKDDODOBCL);
		int num3 = BJGLJJJELFI(num2, IFJJAMMFEJN, ABOFMHEDFLI(BBPPMGDKCBJ, CHGGBAODFLD, IFJJAMMFEJN));
		if (IFJJAMMFEJN == 5 && BBPPMGDKCBJ.injury != 0)
		{
			num3 = Mathf.RoundToInt((float)num3 * 1.25f);
		}
		if (IFJJAMMFEJN == 7 && HHHGMABOEGG(BBPPMGDKCBJ, CHGGBAODFLD, 1) + HHHGMABOEGG(BBPPMGDKCBJ, CHGGBAODFLD, 2) + HHHGMABOEGG(BBPPMGDKCBJ, CHGGBAODFLD, 5) == 0)
		{
			num3 = num2;
		}
		if (IFJJAMMFEJN == 8 && BBPPMGDKCBJ.fed == CHGGBAODFLD && BBPPMGDKCBJ.FBIIPBMKAGK() > 0)
		{
			num3 = num2;
		}
		int num4 = NNIPJABHKBM * HEKDDODOBCL;
		if (IFJJAMMFEJN == 6)
		{
			int num5 = BBPPMGDKCBJ.ICICHIAODHL();
			if (num5 > 0)
			{
				num4 = Characters.c[num5].salary * HEKDDODOBCL;
			}
		}
		num4 += MOCKGJCFIDJ - LBKOPBCOLCL;
		if (BBPPMGDKCBJ.fed != CHGGBAODFLD && BBPPMGDKCBJ.relationship[5] > 0 && Characters.c[BBPPMGDKCBJ.relationship[5]].fed == CHGGBAODFLD)
		{
			num4 = Mathf.RoundToInt((float)num4 * 1.1f);
		}
		_ = BJCCGIBJPHE;
		_ = LHOKKLCBPJO;
		_ = GMJAJEGMOON;
		_ = LBKOPBCOLCL;
		int num6 = num3 * HEKDDODOBCL;
		int num7 = 0;
		int num8 = 0;
		float num9 = 1f;
		if ((float)(num4 / HEKDDODOBCL) < (float)(Characters.fedData[CHGGBAODFLD].bank / Characters.fedData[CHGGBAODFLD].size) * (BBPPMGDKCBJ.stat[1] / 200f))
		{
			num = -54;
			num9 += 0.1f;
		}
		if (BBPPMGDKCBJ.fed != CHGGBAODFLD && BBPPMGDKCBJ.oldFed == CHGGBAODFLD)
		{
			num = -47;
			num9 += 0.25f;
		}
		if (BBPPMGDKCBJ.fed == CHGGBAODFLD && BBPPMGDKCBJ.oldFed == Characters.no_feds)
		{
			num = -48;
			num9 += 0.25f;
		}
		if (BBPPMGDKCBJ.stat[1] > Characters.fedData[CHGGBAODFLD].rating && BBPPMGDKCBJ.fed != Characters.school)
		{
			num = -46;
			num9 += 0.25f;
		}
		if (BBPPMGDKCBJ.relationship[6] > 0 && BBPPMGDKCBJ.relationship[6] != BBPPMGDKCBJ.relationship[4] && Characters.c[BBPPMGDKCBJ.relationship[6]].fed == CHGGBAODFLD && Random.Range(0f, BBPPMGDKCBJ.stat[6]) < 25f)
		{
			num = -43;
			num9 += 0.1f;
		}
		if (BBPPMGDKCBJ.fed == CHGGBAODFLD && (float)NAEEIFNFBBO.PMEEFNOLAGF(50, 75) > BBPPMGDKCBJ.stat[6])
		{
			num = -44;
			num9 += 0.1f;
		}
		if (BBPPMGDKCBJ.fed != CHGGBAODFLD && BBPPMGDKCBJ.fed != Characters.school)
		{
			if (Characters.fedData[BBPPMGDKCBJ.fed].rating > Characters.fedData[CHGGBAODFLD].rating)
			{
				num = -45;
				num9 += 0.25f;
			}
			if (BBPPMGDKCBJ.relationship[5] > 0 && Characters.c[BBPPMGDKCBJ.relationship[5]].fed == BBPPMGDKCBJ.fed && Random.Range(0f, BBPPMGDKCBJ.stat[6]) > 50f)
			{
				num = -42;
				num9 += 0.1f;
			}
			if (BBPPMGDKCBJ.FBIIPBMKAGK() > 0)
			{
				num = -41;
				num9 += 0.25f;
			}
		}
		if (BBPPMGDKCBJ.relationship[5] > 0 && Characters.c[BBPPMGDKCBJ.relationship[5]].fed != CHGGBAODFLD && Characters.c[BBPPMGDKCBJ.relationship[5]].fed != BBPPMGDKCBJ.fed && Characters.c[BBPPMGDKCBJ.relationship[5]].fed > 0 && Random.Range(0f, BBPPMGDKCBJ.stat[6]) > 50f)
		{
			num = -50;
			num9 += 0.1f;
		}
		if (AIIBFMPGJGM > 0 && IFJJAMMFEJN != AIIBFMPGJGM)
		{
			num = -(100 + AIIBFMPGJGM);
			num9 += 0.25f;
		}
		if (IFJJAMMFEJN < 0)
		{
			num = -(90 + Mathf.Abs(IFJJAMMFEJN));
			num9 += 0.25f;
		}
		if (IFJJAMMFEJN == 2 && AIIBFMPGJGM != 2 && NAEEIFNFBBO.PMEEFNOLAGF(0, 1) == 0)
		{
			num = -55;
			num9 += 0.2f;
		}
		if (IFJJAMMFEJN == 5 && AIIBFMPGJGM != 5 && BBPPMGDKCBJ.injury == 0 && Random.Range(25f, BBPPMGDKCBJ.stat[5]) > 50f)
		{
			num = -56;
			num9 += 0.2f;
		}
		if (BBPPMGDKCBJ.fed != CHGGBAODFLD && Characters.fedData[CHGGBAODFLD].size >= 35 && IFJJAMMFEJN != 4 && Random.Range(0f, BBPPMGDKCBJ.stat[1]) > 50f)
		{
			num = -51;
			num9 += 0.1f;
		}
		if (BBPPMGDKCBJ.home > 0 && (BBPPMGDKCBJ.home < 7 || BBPPMGDKCBJ.home > 10) && Atlas.owner[BBPPMGDKCBJ.home] != CHGGBAODFLD && Random.Range(0f, BBPPMGDKCBJ.stat[6]) > 35f)
		{
			num = -59;
			NEGAFEHECNL.MKEBAFANECN = BBPPMGDKCBJ.home;
			num9 += 0.1f;
		}
		if (BBPPMGDKCBJ.fed != CHGGBAODFLD)
		{
			for (int i = 1; i <= Atlas.no_territories; i++)
			{
				if (Atlas.owner[i] == CHGGBAODFLD && Atlas.oldOwner[i] == BBPPMGDKCBJ.fed && Random.Range(-100f, BBPPMGDKCBJ.stat[6]) > 50f)
				{
					if (num != -60)
					{
						num9 += 0.2f;
					}
					num = -60;
					NEGAFEHECNL.MKEBAFANECN = i;
				}
			}
			if (Progress.show[Progress.date] > 0 && Atlas.owner[Progress.territory[Progress.date]] == BBPPMGDKCBJ.fed && Random.Range(0f, BBPPMGDKCBJ.stat[6]) > 35f)
			{
				num = -61;
				NEGAFEHECNL.MKEBAFANECN = Progress.territory[Progress.date];
				num9 += 0.25f;
			}
		}
		if (BBPPMGDKCBJ.FCLMBNCBFLE(Characters.booker, 0) < 0)
		{
			num = -49;
			num9 += 0.5f;
		}
		if (num < 0 && (float)num4 > (float)num6 * num9)
		{
			num = 2;
		}
		if (num4 < num6)
		{
			num8 = NAEEIFNFBBO.PMEEFNOLAGF(0, FKKCKHCBABH);
			if (IFJJAMMFEJN <= 0 && num8 > 0 && ABOFMHEDFLI(BBPPMGDKCBJ, CHGGBAODFLD, num8) > 0)
			{
				num = -100;
			}
			if (IFJJAMMFEJN == 3 || IFJJAMMFEJN == -4)
			{
				num = -103;
			}
			if (IFJJAMMFEJN == 7 && AIIBFMPGJGM != 7 && HHHGMABOEGG(BBPPMGDKCBJ, CHGGBAODFLD, 1) + HHHGMABOEGG(BBPPMGDKCBJ, CHGGBAODFLD, 2) + HHHGMABOEGG(BBPPMGDKCBJ, CHGGBAODFLD, 5) == 0)
			{
				num = -52;
			}
			if (IFJJAMMFEJN == 8 && AIIBFMPGJGM != 8 && BBPPMGDKCBJ.fed == CHGGBAODFLD && BBPPMGDKCBJ.FBIIPBMKAGK() > 0)
			{
				num = -53;
			}
		}
		if (BBPPMGDKCBJ.contract > 0 && num4 < BBPPMGDKCBJ.salary * HEKDDODOBCL)
		{
			num = -31;
		}
		int num10 = 1;
		int num11 = 0;
		if (num < 0 && NAEEIFNFBBO.PMEEFNOLAGF(0, 1) == 0)
		{
			num10 = 0;
		}
		if (num10 == 1 && num4 < num6)
		{
			num7 = 0;
			do
			{
				num8 = NAEEIFNFBBO.PMEEFNOLAGF(0, 9);
				num7++;
				if (num8 == 0 && HEKDDODOBCL < 20)
				{
					num = -11;
					num11 = num;
				}
				if (num8 == 1 && HEKDDODOBCL > 24)
				{
					num = -NAEEIFNFBBO.CFPJBJFFJFH(12, 29);
					num11 = num;
				}
				if (num8 == 2 && NNIPJABHKBM > 0 && HOJEEANCDJB <= 0f)
				{
					num = ((NNIPJABHKBM >= GKKIGEHOBDM / 2) ? (-15) : (-21));
					num11 = num;
				}
				if (num8 == 3 && MOCKGJCFIDJ - LBKOPBCOLCL > 0)
				{
					num = -28;
					num11 = num;
				}
				if (num8 == 4 && num7 > 5)
				{
					num = -16;
					num11 = num;
				}
				if (num8 == 5 && num7 > 5)
				{
					num = -14;
					num11 = num;
				}
				if (num8 >= 4 && num8 <= 6 && MOCKGJCFIDJ - LBKOPBCOLCL > num6 / 4 && HOJEEANCDJB <= 0f)
				{
					num = -13;
					num11 = num;
				}
				if (num8 == 7 && LBKOPBCOLCL > 0 && MOCKGJCFIDJ >= LBKOPBCOLCL)
				{
					num = -17;
					num11 = num;
				}
				if (num8 == 8 && (float)(num4 / HEKDDODOBCL) < (float)(Characters.fedData[CHGGBAODFLD].bank / Characters.fedData[CHGGBAODFLD].size) * (BBPPMGDKCBJ.stat[1] / 200f))
				{
					num = -54;
				}
				if (num8 == 9 && BBPPMGDKCBJ.contract > 0 && num4 < BBPPMGDKCBJ.salary * HEKDDODOBCL)
				{
					num = -31;
				}
			}
			while (num11 == 0 && num7 < 100);
			if ((num4 >= BBPPMGDKCBJ.worth * HEKDDODOBCL || NNIPJABHKBM > BBPPMGDKCBJ.worth) && NNIPJABHKBM < GKKIGEHOBDM)
			{
				num = -26;
			}
			if (BBPPMGDKCBJ.fed == CHGGBAODFLD && BBPPMGDKCBJ.FBIIPBMKAGK() > 0 && NAEEIFNFBBO.PMEEFNOLAGF(0, 1) == 0)
			{
				num = -27;
			}
		}
		if (num10 == 1 && num4 < num6 * 2 && (NAEEIFNFBBO.PMEEFNOLAGF(0, 1) == 0 || num >= 0))
		{
			if (HOJEEANCDJB > 0f && NNIPJABHKBM > 0 && MOCKGJCFIDJ - LBKOPBCOLCL < Mathf.RoundToInt((float)num6 * HOJEEANCDJB))
			{
				num = -19;
			}
			if (HOJEEANCDJB < 0f && MOCKGJCFIDJ - LBKOPBCOLCL > 0)
			{
				num = -18;
			}
		}
		if (BBPPMGDKCBJ.contract > 0 && BBPPMGDKCBJ.fed != CHGGBAODFLD && num4 < BBPPMGDKCBJ.salary * HEKDDODOBCL && (num >= 0 || NAEEIFNFBBO.PMEEFNOLAGF(0, 1) == 0))
		{
			num = -24;
		}
		if (num4 < num6 * 2)
		{
			if (BBPPMGDKCBJ.fed == Characters.no_feds)
			{
				if (HEKDDODOBCL > 12)
				{
					num = -25;
				}
			}
			else if (HEKDDODOBCL <= 4)
			{
				num = -20;
			}
		}
		if (HEKDDODOBCL <= 1)
		{
			num = -20;
		}
		if (num4 < num6 / 2)
		{
			num = -22;
		}
		if (num4 <= 0)
		{
			num = -23;
		}
		if (num > 0 || NAEEIFNFBBO.PMEEFNOLAGF(0, 2) == 0)
		{
			for (int j = 1; j <= Characters.fedData[CHGGBAODFLD].size; j++)
			{
				Character character = Characters.c[Characters.fedData[CHGGBAODFLD].roster[j]];
				if (character.id == BBPPMGDKCBJ.id || character.salary <= num4 / HEKDDODOBCL || !(Random.Range(0f, BBPPMGDKCBJ.stat[6]) < 5f))
				{
					continue;
				}
				if (BBPPMGDKCBJ.fed == Characters.school)
				{
					if (character.BKKEKEGBAGJ() < GKKIGEHOBDM)
					{
						num = -62;
						NEGAFEHECNL.MKEBAFANECN = character.id;
					}
					continue;
				}
				num8 = NAEEIFNFBBO.PMEEFNOLAGF(0, 1);
				if (character.FOOLOEEKEAJ(num8) < BBPPMGDKCBJ.FOOLOEEKEAJ(num8))
				{
					num = -62;
					NEGAFEHECNL.MKEBAFANECN = character.id;
				}
			}
		}
		if (BBPPMGDKCBJ.fed != CHGGBAODFLD && BBPPMGDKCBJ.relationship[5] > 0 && Characters.c[BBPPMGDKCBJ.relationship[5]].fed == CHGGBAODFLD && num > 0)
		{
			num = 4;
		}
		if (HPHPNJIGCDC == 0)
		{
			num = -30;
			CNCIKGDJIJM = 0;
		}
		if (CNCIKGDJIJM <= 1 && num < 0 && num4 > num6 / 2 && (BBPPMGDKCBJ.fed == CHGGBAODFLD || BBPPMGDKCBJ.fed == Characters.school || BBPPMGDKCBJ.contract == 0) && NAEEIFNFBBO.PMEEFNOLAGF(0, 2) == 0)
		{
			num = 3;
		}
		if (IFJJAMMFEJN == 7 && num >= 0)
		{
			for (int num12 = 5; num12 >= 1; num12--)
			{
				int num13 = HHHGMABOEGG(BBPPMGDKCBJ, CHGGBAODFLD, num12);
				if (num13 > 0 && num4 < Characters.c[num13].worth * HEKDDODOBCL)
				{
					num = -57;
					NEGAFEHECNL.MKEBAFANECN = num13;
				}
			}
		}
		if (NAEEIFNFBBO.KOJHOLFFKFG <= 0 && num >= 0 && (BBPPMGDKCBJ.fed != CHGGBAODFLD || BBPPMGDKCBJ.oldFed != CHGGBAODFLD) && Random.Range(0f, BBPPMGDKCBJ.stat[1]) > 50f)
		{
			num = -9;
		}
		if (BBPPMGDKCBJ.id == Characters.wrestler && NAEEIFNFBBO.PMEEFNOLAGF(0, 1) == 0)
		{
			num = -58;
		}
		if (BBPPMGDKCBJ.fed != CHGGBAODFLD && Characters.fedData[CHGGBAODFLD].size >= Characters.fedLimit)
		{
			num = -8;
		}
		if (NNIPJABHKBM > 0 && NNIPJABHKBM > Characters.fedData[CHGGBAODFLD].bank)
		{
			num = -7;
		}
		if (MOCKGJCFIDJ > 0 && MOCKGJCFIDJ > Characters.fedData[CHGGBAODFLD].bank)
		{
			num = -5;
		}
		if (MOCKGJCFIDJ < LBKOPBCOLCL)
		{
			num = -10;
		}
		if (BBPPMGDKCBJ.id == Characters.fedData[BBPPMGDKCBJ.fed].booker && num4 < num6 * 10)
		{
			num = -2;
		}
		if (BBPPMGDKCBJ.id == Characters.fedData[CHGGBAODFLD].owner)
		{
			num = -6;
		}
		if (BBPPMGDKCBJ.negotiated > 0)
		{
			num = -1;
		}
		if (BBPPMGDKCBJ.fed == 0)
		{
			num = -3;
		}
		return num;
	}
}

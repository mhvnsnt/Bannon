using System;
using System.IO;
using UnityEngine;

public static class NAEEIFNFBBO
{
	public static float KJBJNGEKOGB = 1.8f;

	public static float EBAOEELKOPG;

	public static int GAABAPFHBPM = 1;

	public static int ALGNLFLPMHI = 1;

	public static int NFDLLJCEGMO = 1;

	public static int BDLIKACHFDK = 2;

	public static int EIFNPFNJOON = 4;

	public static int NBLHBLJBEKM = 0;

	public static int OBKACMCHKFE = 0;

	public static int CBMHGKFFHJE;

	public static int EPNLHPHFEOB = 0;

	public static int GNPGIBKGJOP = 0;

	public static int KOJHOLFFKFG = 1;

	public static int EKFJCKLKELN = 0;

	public static int ONJGKKGIFDK = 1;

	public static string BMLKLOEHHDG = "";

	public static int MLLCIPJNLGL = 0;

	public static int KBMAFHDOBIN = 0;

	public static int JCFOBODNPMO = 2;

	public static int AOANDECDAMC = 2;

	public static int EALPMJIAPLA = 2;

	public static int LPNCPCPAIAF = 2;

	public static int CIKPIBMAKLE = 0;

	public static int IBKBAHJCIBB = 0;

	public static int PPOOFMKBBEB = 1;

	public static int CEABDLGGFHP = 2;

	public static int JPNIIADMEIE = 0;

	public static int CNHOLDDBMLG = 1;

	public static int ILLMCDIFFON = 20;

	public static int BNCCMMLOIML = 1;

	public static int CCHJELGOHLG = 1;

	public static int EHHNKPOAAFP = 2;

	public static int AGEJNDBOGKF = 2;

	public static int GGKDOJFJLDA = 0;

	public static int FOJJELIEGBM = 0;

	public static int LABMINFKHJG;

	public static int PLCMIONCNKP = 1;

	public static int LFIGGMFBHFB = 1;

	public static int FOMDEHCHDEA = 0;

	public static int HJDAFAKMJAP = 2;

	public static int CGOHLKMAFOB = 2;

	public static int EHCHMPAKDLD = 3;

	public static int GJPKGEMOMFB = 1;

	public static int LHHDNDLPIKH = 1;

	public static float NPMAKKNEPAJ = 1f;

	public static int ECGKBJEKPPJ = 3;

	public static int AMAMBNMABPE = 4;

	public static int JMIEFJJPFPE = 3;

	public static int JAGLANAHLMB = 1;

	public static int FBIOCJBMOPD = 1;

	public static int GNCLMNEDIPL = 2;

	public static int FMAFNEMAJDO = 1;

	public static float NAIJHIHKJOP = 1f;

	public static int GLOMEBMODKM = 0;

	public static float CKBHMDAHLAK = 1280f;

	public static float PPGPPOJOBOP = 720f;

	public static float NLOEGFPCGJG;

	public static float GLPIKFJPFEJ;

	public static float IADPBBEPJKF;

	public static float PNHIGOBEEBB;

	public static float LAMEPOFPIJE;

	public static float JHECHHGBFEK;

	public static float DOFPCPKMACA;

	public static int MKLILLDBEDA = 60;

	public static int MCJNONPFBPK = 4;

	public static AssetBundle[] NDKBLPJBFAO = new AssetBundle[MCJNONPFBPK + 1];

	public static AssetBundleCreateRequest[] FGCELHNNLBM = new AssetBundleCreateRequest[MCJNONPFBPK + 1];

	public static float[] OBFIKKAHNMO = new float[MCJNONPFBPK + 1];

	public static bool FEHNHIJNPHK(Vector2 KLGKLPFLJDJ, Vector2 JDDNCAIMJMM, Vector2 EPBGGOKFIHO, Vector2 OAAMGFLINOB)
	{
		float num = 0.5f * ((0f - JDDNCAIMJMM.y) * EPBGGOKFIHO.x + KLGKLPFLJDJ.y * (0f - JDDNCAIMJMM.x + EPBGGOKFIHO.x) + KLGKLPFLJDJ.x * (JDDNCAIMJMM.y - EPBGGOKFIHO.y) + JDDNCAIMJMM.x * EPBGGOKFIHO.y);
		int num2 = ((!(num < 0f)) ? 1 : (-1));
		float num3 = (KLGKLPFLJDJ.y * EPBGGOKFIHO.x - KLGKLPFLJDJ.x * EPBGGOKFIHO.y + (EPBGGOKFIHO.y - KLGKLPFLJDJ.y) * OAAMGFLINOB.x + (KLGKLPFLJDJ.x - EPBGGOKFIHO.x) * OAAMGFLINOB.y) * (float)num2;
		float num4 = (KLGKLPFLJDJ.x * JDDNCAIMJMM.y - KLGKLPFLJDJ.y * JDDNCAIMJMM.x + (KLGKLPFLJDJ.y - JDDNCAIMJMM.y) * OAAMGFLINOB.x + (JDDNCAIMJMM.x - KLGKLPFLJDJ.x) * OAAMGFLINOB.y) * (float)num2;
		if (num3 > 0f && num4 > 0f)
		{
			return num3 + num4 < 2f * num * (float)num2;
		}
		return false;
	}

	public static string OHLEIAPHGOH(string BPDEIOAEOPP, int NEJAGOANPLP)
	{
		int num = 0;
		if (NEJAGOANPLP < 0)
		{
			num = 1;
			NEJAGOANPLP = -NEJAGOANPLP;
		}
		int num2 = 0;
		int num3 = 0;
		int num4 = 0;
		int num5 = 0;
		num5 = Mathf.RoundToInt(NEJAGOANPLP / 1000000000);
		if (num5 < 0)
		{
			num5 = 0;
		}
		num4 = Mathf.RoundToInt(NEJAGOANPLP / 1000000);
		if (num4 < 0)
		{
			num4 = 0;
		}
		num3 = Mathf.RoundToInt((NEJAGOANPLP - num4 * 1000000) / 1000);
		if (num3 < 0)
		{
			num3 = 0;
		}
		num2 = Mathf.RoundToInt(NEJAGOANPLP - (num4 * 1000000 + num3 * 1000));
		if (num2 < 0)
		{
			num2 = 0;
		}
		string text = num2.ToString();
		string text2 = ((num3 <= 0) ? "" : num3.ToString());
		string text3 = ((num4 <= 0) ? "" : num4.ToString());
		string text4 = ((num5 <= 0) ? "" : num5.ToString());
		if (num3 > 0 || num4 > 0 || num5 > 0)
		{
			text = "," + num2.ToString("000");
		}
		if (num4 > 0 || num5 > 0)
		{
			text2 = "," + num3.ToString("000");
		}
		if (num5 > 0)
		{
			text3 = "," + num4.ToString("000");
		}
		if (num == 0)
		{
			return BPDEIOAEOPP + text4 + text3 + text2 + text;
		}
		return "-" + BPDEIOAEOPP + text4 + text3 + text2 + text;
	}

	public static float GAFFPPCJMKN(float JOBPIDPLMCE, float PABAFMJBHCP = 0f, float HAFBGEAMBMI = 90f)
	{
		float result = JOBPIDPLMCE;
		if (Mathf.Abs(Mathf.DeltaAngle(JOBPIDPLMCE, PABAFMJBHCP)) <= HAFBGEAMBMI / 2f)
		{
			result = PABAFMJBHCP;
		}
		if (Mathf.Abs(Mathf.DeltaAngle(JOBPIDPLMCE, PABAFMJBHCP + HAFBGEAMBMI)) <= HAFBGEAMBMI / 2f)
		{
			result = PABAFMJBHCP + HAFBGEAMBMI;
		}
		if (Mathf.Abs(Mathf.DeltaAngle(JOBPIDPLMCE, PABAFMJBHCP + HAFBGEAMBMI * 2f)) <= HAFBGEAMBMI / 2f)
		{
			result = PABAFMJBHCP + HAFBGEAMBMI * 2f;
		}
		if (Mathf.Abs(Mathf.DeltaAngle(JOBPIDPLMCE, PABAFMJBHCP + HAFBGEAMBMI * 3f)) <= HAFBGEAMBMI / 2f)
		{
			result = PABAFMJBHCP + HAFBGEAMBMI * 3f;
		}
		Debug.Log("Snapping angle " + JOBPIDPLMCE + " to " + result);
		return result;
	}

	public static void HPBKLENFKBN()
	{
		if (GAABAPFHBPM > 0)
		{
			Debug.unityLogger.logEnabled = false;
		}
		else
		{
			Debug.unityLogger.logEnabled = true;
		}
		if (LPCGIBCKCLO.NOGFHHECJBM <= 0f)
		{
			Debug.unityLogger.logEnabled = true;
		}
		QualitySettings.vSyncCount = 2 * FMAFNEMAJDO;
		Time.timeScale = 1f;
		Application.targetFrameRate = Mathf.RoundToInt(30f * Time.timeScale);
		LKLGAIACOLB();
		if (PNHIGOBEEBB > IADPBBEPJKF)
		{
			BLNKDHIGFAN.JHGPIHNAADD *= DOFPCPKMACA;
		}
		EBIFMMHNGKL();
		HKJOAJOKOIJ.DFDAFMPLDOP();
		PFKAPGFJKHH.PNKNBNBFCFC();
		MBLIOKEDHHB.EAPGGFCLELG();
		MBLIOKEDHHB.OILCFGFLKIE();
		NEGAFEHECNL.BMBDPMNIPGN();
		JFLEBEBCGFA.HLLBCKILNNG[0] = new GDFKEAMIOAG();
		if (LIPNHOMGGHF.FAKHAFKOBPB != 0)
		{
			CHLPMKEGJBJ.ICGNAJFLAHL();
			CHLPMKEGJBJ.GOLIDGCCCPC();
			PFKAPGFJKHH.LHCPFLNOCNC();
			PFKAPGFJKHH.OGKINFCMNKM();
			MCDCDEBALPI.ICGNAJFLAHL();
			GLPGLJAJJOP.NBKINICNEMG();
		}
		GLOMEBMODKM = 1;
	}

	public static int JBPKPPIDCAB(int BOGPMDHNBEG, int MICOEJFLCEC, float APGBHKEPNMJ, int HAFBGEAMBMI)
	{
		if (MBLIOKEDHHB.MCJHGEHEPMD != 1f && APGBHKEPNMJ != 1f)
		{
			APGBHKEPNMJ *= MBLIOKEDHHB.MCJHGEHEPMD;
		}
		int num = Mathf.RoundToInt(Mathf.Lerp(BOGPMDHNBEG, MICOEJFLCEC, APGBHKEPNMJ));
		if (MICOEJFLCEC > BOGPMDHNBEG && num < BOGPMDHNBEG + HAFBGEAMBMI)
		{
			num = BOGPMDHNBEG + HAFBGEAMBMI;
		}
		if (MICOEJFLCEC < BOGPMDHNBEG && num > BOGPMDHNBEG - HAFBGEAMBMI)
		{
			num = BOGPMDHNBEG - HAFBGEAMBMI;
		}
		if (Mathf.Abs(num - MICOEJFLCEC) <= HAFBGEAMBMI)
		{
			num = MICOEJFLCEC;
		}
		return num;
	}

	public static string GGEAMHLEAHN(string DGJABJBGAIL)
	{
		return DGJABJBGAIL.Split(' ')[^1];
	}

	public static UnityEngine.Object JFHPHDKKECG(string PMNNPFOOCOH, string NONJIHAJAKC)
	{
		if (ALGNLFLPMHI < 0)
		{
			return Resources.Load("Bundles/" + PMNNPFOOCOH + "/" + NONJIHAJAKC);
		}
		AssetBundle assetBundle = PFKAPGFJKHH.HGKFCNAJFAK;
		if (PMNNPFOOCOH.Substring(0, 5) == "Sound")
		{
			assetBundle = CHLPMKEGJBJ.HNMGDHBNPMH;
		}
		if (PMNNPFOOCOH.Substring(0, 5) == "Music")
		{
			assetBundle = CHLPMKEGJBJ.INOBGCHNAAL;
		}
		if (PMNNPFOOCOH.Substring(0, 5) == "World")
		{
			assetBundle = PFKAPGFJKHH.MHONLAPDCBI;
		}
		if (PMNNPFOOCOH.Length >= 7 && PMNNPFOOCOH.Substring(0, 7) == "Sprites")
		{
			assetBundle = MCDCDEBALPI.JPJABHCDPNA;
		}
		if (PMNNPFOOCOH.Length >= 8 && PMNNPFOOCOH.Substring(0, 8) == "Costumes")
		{
			assetBundle = PFKAPGFJKHH.HGKFCNAJFAK;
		}
		return assetBundle.LoadAsset(NONJIHAJAKC);
	}

	public static float JNFNACPNNKL(Vector3 PBGJAJFDKJK, Vector3 NAAICCBEJMF, float FNFJENPGCHM)
	{
		if (NAAICCBEJMF.x == PBGJAJFDKJK.x)
		{
			return PBGJAJFDKJK.x;
		}
		float num = Mathf.Min(PBGJAJFDKJK.z, NAAICCBEJMF.z);
		float num2 = Mathf.Max(PBGJAJFDKJK.z, NAAICCBEJMF.z);
		float num3 = num2 - num;
		float num4 = Mathf.Min(PBGJAJFDKJK.x, NAAICCBEJMF.x);
		float num5 = Mathf.Max(PBGJAJFDKJK.x, NAAICCBEJMF.x);
		float num6 = num5 - num4;
		float num7 = (num2 - FNFJENPGCHM) / num3;
		if ((num4 == NAAICCBEJMF.x && PBGJAJFDKJK.z > NAAICCBEJMF.z) || (num4 == PBGJAJFDKJK.x && PBGJAJFDKJK.z < NAAICCBEJMF.z))
		{
			return num5 - num6 * num7;
		}
		return num4 + num6 * num7;
	}

	public static AssetBundleCreateRequest KIIIGAMJGCG(string PMNNPFOOCOH)
	{
		Debug.Log("Requesting " + PMNNPFOOCOH + " bundle");
		if (GAABAPFHBPM == 299)
		{
			TextAsset obj = Resources.Load("Bundles/" + PMNNPFOOCOH) as TextAsset;
			AssetBundleCreateRequest result = AssetBundle.LoadFromMemoryAsync(obj.bytes);
			Resources.UnloadAsset(obj);
			return result;
		}
		return AssetBundle.LoadFromMemoryAsync(File.ReadAllBytes(Application.streamingAssetsPath + "/" + PMNNPFOOCOH));
	}

	public static string FLBPMILCAAL(string DGJABJBGAIL)
	{
		return DGJABJBGAIL.Split(' ')[0];
	}

	public static Vector3 PPDFDPKGINL(Vector3 JAOIEJMBHAG, Vector3 DNCNGOGGMLH)
	{
		Quaternion quaternion = Quaternion.LookRotation(DNCNGOGGMLH - JAOIEJMBHAG);
		return new Vector3(quaternion.eulerAngles.x, quaternion.eulerAngles.z, quaternion.eulerAngles.y);
	}

	public static int AOCKLDOMEKJ(int AIJIMAIDONI, int FJLMOHOAFLE, int CGKFPOHIKAE)
	{
		int result = AIJIMAIDONI;
		int num = PMEEFNOLAGF(1, 3);
		if (num == 1)
		{
			result = AIJIMAIDONI;
		}
		if (num == 2)
		{
			result = FJLMOHOAFLE;
		}
		if (num == 3)
		{
			result = CGKFPOHIKAE;
		}
		return result;
	}

	public static float HJBECLJAAHM(float ECAOIBCLNLK, float MEMPLDDNINF, float MMBJPONJJGM, float FNFJENPGCHM)
	{
		float nFMCPEMDANC = FHPCDHIGILG(0f, 0f, MMBJPONJJGM, FNFJENPGCHM);
		float num = IBHAGKMAKLE(0f, 0f, MMBJPONJJGM, FNFJENPGCHM);
		float num2 = Mathf.DeltaAngle(ECAOIBCLNLK, MEMPLDDNINF);
		Debug.Log("Adjusting angle " + ECAOIBCLNLK + " by " + num2 + " to square up");
		num += num2;
		nFMCPEMDANC = PDOBPEFCMCK(num, nFMCPEMDANC);
		Debug.Log("Projecting from new angle " + num + " by " + nFMCPEMDANC);
		return nFMCPEMDANC;
	}

	public static float BMOLNOFMJFN(float MAOEKHDIINB, float GIDBLELPIGK, float BOLAPIANILH, float KINILIJJCLP, float LCPNMINFDCP)
	{
		float num = Mathf.Atan2(KINILIJJCLP - GIDBLELPIGK, BOLAPIANILH - MAOEKHDIINB) * (180f / MathF.PI);
		if (Mathf.DeltaAngle(num, LCPNMINFDCP) >= 0f)
		{
			if (num <= 0f)
			{
				return num + 90f;
			}
			return num - 90f;
		}
		if (num >= 0f)
		{
			return num + 90f;
		}
		return num - 90f;
	}

	public static float GPMMBFPCFFL(float AAPMLHAGBGF, float NFMCPEMDANC)
	{
		return Mathf.Sin((AAPMLHAGBGF + 90f) * (MathF.PI / 180f)) * NFMCPEMDANC;
	}

	public static int AIFALPIAGOA(int[] OJGDOAODJBO, int KAEGKHHGIFK)
	{
		int result = -1;
		for (int i = 0; i < OJGDOAODJBO.Length; i++)
		{
			if (KAEGKHHGIFK == OJGDOAODJBO[i])
			{
				result = i;
			}
		}
		return result;
	}

	public static int PMEEFNOLAGF(int MDHCPDEDMNG, int KLDJKHPCDHM, int NJILKAMEFCG = 0)
	{
		if (NJILKAMEFCG > 0 && MBLIOKEDHHB.GJGFOKOEANG != 1f)
		{
			KLDJKHPCDHM = Mathf.RoundToInt((float)KLDJKHPCDHM * MBLIOKEDHHB.GJGFOKOEANG);
		}
		return UnityEngine.Random.Range(MDHCPDEDMNG, KLDJKHPCDHM + 1);
	}

	public static string AHHAICPLIIL(string NMOBKBLHDFK, int OMCOBBHEDIK = 1)
	{
		string text = EHBPJLLJOED(NMOBKBLHDFK).ToLower();
		string text2 = "a";
		switch (text)
		{
		default:
			if (!(NMOBKBLHDFK == "F"))
			{
				break;
			}
			goto case "a";
		case "a":
		case "e":
		case "i":
		case "o":
		case "u":
			text2 = "an";
			break;
		}
		if (NMOBKBLHDFK.Contains("Round"))
		{
			text2 = "the";
		}
		if (GLIHJCLCJNL(NMOBKBLHDFK) == NMOBKBLHDFK)
		{
			text2 = "some";
		}
		if (OMCOBBHEDIK > 0)
		{
			return text2 + " " + NMOBKBLHDFK;
		}
		return text2;
	}

	public static void EBIFMMHNGKL()
	{
		if (GAABAPFHBPM == 1)
		{
			QualitySettings.vSyncCount = 2 * FMAFNEMAJDO;
			BDLIKACHFDK = 1;
			ONJGKKGIFDK = 1;
			if (KOJHOLFFKFG > 0)
			{
				EKFJCKLKELN = 0;
			}
			else
			{
				EKFJCKLKELN = 1;
			}
			if (EKFJCKLKELN == 1)
			{
				NFDLLJCEGMO = 0;
			}
			ILLMCDIFFON = 20;
			NJBJIIIACEP.BOLKAGBPGAG = NJBJIIIACEP.KLDJKHPCDHM;
		}
		if (GAABAPFHBPM == 2)
		{
			FMAFNEMAJDO = 0;
			QualitySettings.vSyncCount = 2 * FMAFNEMAJDO;
			BDLIKACHFDK = 2;
			ONJGKKGIFDK = 0;
			if (ALGNLFLPMHI > 0)
			{
				ALGNLFLPMHI = 0;
			}
			EHHNKPOAAFP = 0;
			ILLMCDIFFON = 10;
			NJBJIIIACEP.BOLKAGBPGAG = 30;
			if (AMAMBNMABPE > 4)
			{
				AMAMBNMABPE = 4;
			}
			KOJHOLFFKFG = 0;
		}
		if (GAABAPFHBPM == 3)
		{
			FMAFNEMAJDO = 0;
			QualitySettings.vSyncCount = 2 * FMAFNEMAJDO;
			BDLIKACHFDK = 2;
			ONJGKKGIFDK = 0;
			EIFNPFNJOON = 0;
			EHHNKPOAAFP = 0;
			ILLMCDIFFON = 10;
			NJBJIIIACEP.BOLKAGBPGAG = 30;
			if (AMAMBNMABPE > 4)
			{
				AMAMBNMABPE = 4;
			}
			KOJHOLFFKFG = 0;
		}
		if (GAABAPFHBPM == 10)
		{
			FMAFNEMAJDO = 1;
			QualitySettings.vSyncCount = 2 * FMAFNEMAJDO;
			ALGNLFLPMHI = 1;
			if (NFDLLJCEGMO > 1)
			{
				NFDLLJCEGMO = 1;
			}
			if (KOJHOLFFKFG > 0)
			{
				EKFJCKLKELN = 0;
			}
			else
			{
				EKFJCKLKELN = 1;
			}
			BDLIKACHFDK = 1;
			ONJGKKGIFDK = 1;
			ILLMCDIFFON = 20;
			NJBJIIIACEP.BOLKAGBPGAG = 30;
			FBIOCJBMOPD = 0;
		}
	}

	public static float FHPCDHIGILG(float APCCBODOLKO, float EGJDMPGABIE, float FNKNEDNPJPL, float GGBEKALFKIP)
	{
		return Mathf.Max(Mathf.Abs(APCCBODOLKO - FNKNEDNPJPL), Mathf.Abs(EGJDMPGABIE - GGBEKALFKIP));
	}

	public static string HLHJFIPNOAH(int OFLPBKGDKAP)
	{
		string result = "Normal";
		if (OFLPBKGDKAP == 0)
		{
			result = "Game Journalist";
		}
		if (OFLPBKGDKAP == 1)
		{
			result = "Easy";
		}
		if (OFLPBKGDKAP == 2)
		{
			result = "Moderate";
		}
		if (OFLPBKGDKAP == 3)
		{
			result = "Hard";
		}
		if (OFLPBKGDKAP == 4)
		{
			result = "Very Hard";
		}
		if (OFLPBKGDKAP == 5)
		{
			result = "Extremely Hard";
		}
		return result;
	}

	public static float PDOBPEFCMCK(float AAPMLHAGBGF, float NFMCPEMDANC)
	{
		return Mathf.Cos((AAPMLHAGBGF - 90f) * (MathF.PI / 180f)) * NFMCPEMDANC;
	}

	public static int HCAHNIBLCMI(int NEJAGOANPLP, int JGNMPKNEAOG = 0)
	{
		int result = Mathf.RoundToInt(NEJAGOANPLP);
		if (JGNMPKNEAOG > 0)
		{
			result = Mathf.RoundToInt(NEJAGOANPLP / JGNMPKNEAOG) * JGNMPKNEAOG;
		}
		return result;
	}

	public static string DMAPPBHPHKD(int MEPIFNLMGMO)
	{
		string result = MEPIFNLMGMO + "th";
		if (MGAAPNFELGP(MEPIFNLMGMO.ToString()) == "1" && MEPIFNLMGMO != 11)
		{
			result = MEPIFNLMGMO + "st";
		}
		if (MGAAPNFELGP(MEPIFNLMGMO.ToString()) == "2" && MEPIFNLMGMO != 12)
		{
			result = MEPIFNLMGMO + "nd";
		}
		if (MGAAPNFELGP(MEPIFNLMGMO.ToString()) == "3" && MEPIFNLMGMO != 13)
		{
			result = MEPIFNLMGMO + "rd";
		}
		return result;
	}

	public static float OOALBELFICL(float COBPODAOBFG, float JKKHKFIELBP)
	{
		return Mathf.Abs(Mathf.DeltaAngle(COBPODAOBFG, JKKHKFIELBP));
	}

	public static string GLIHJCLCJNL(string NMOBKBLHDFK, int CKKFNJGLBOM = 2)
	{
		string text = NMOBKBLHDFK;
		string text2 = NMOBKBLHDFK.ToLower();
		if (CKKFNJGLBOM != 1)
		{
			text += "s";
			string text3 = MGAAPNFELGP(NMOBKBLHDFK).ToLower();
			switch (text3)
			{
			case "h":
			case "s":
			case "x":
				text = NMOBKBLHDFK + "es";
				break;
			}
			if (text3 == "y" && NMOBKBLHDFK.Length > 1 && text2 != "key")
			{
				text = NMOBKBLHDFK.Substring(0, NMOBKBLHDFK.Length - 1) + "ies";
			}
			if (NMOBKBLHDFK.ToLower().Contains("ife"))
			{
				text = NMOBKBLHDFK.Replace("ife", "ives");
			}
			switch (text2)
			{
			case "steps":
			case "cash":
			case "money":
			case "coins":
			case "gold":
			case "cardboard":
			case "ribs":
			case "corn":
			case "fish":
			case "luggage":
				text = NMOBKBLHDFK;
				break;
			}
			if (text2.Contains("knucks") || text2.Contains("tacks") || text2.Contains("cuffs") || text2.Contains("ammo"))
			{
				text = NMOBKBLHDFK;
			}
		}
		return text;
	}

	public static void LKLGAIACOLB()
	{
		NLOEGFPCGJG = Screen.width;
		GLPIKFJPFEJ = Screen.height;
		Debug.Log("Screen size = " + Screen.width + " x " + Screen.height);
		IADPBBEPJKF = NLOEGFPCGJG / CKBHMDAHLAK;
		PNHIGOBEEBB = GLPIKFJPFEJ / PPGPPOJOBOP;
		LAMEPOFPIJE = NLOEGFPCGJG / GLPIKFJPFEJ;
		JHECHHGBFEK = IADPBBEPJKF / PNHIGOBEEBB;
		DOFPCPKMACA = PNHIGOBEEBB / IADPBBEPJKF;
		Debug.Log("resX= " + IADPBBEPJKF + " (" + JHECHHGBFEK + ") resY=" + PNHIGOBEEBB + " (" + DOFPCPKMACA + ") ratio=" + LAMEPOFPIJE);
		if (GAABAPFHBPM > 1 || GLOMEBMODKM != 0)
		{
			return;
		}
		FMAFNEMAJDO = 1;
		Resolution[] resolutions = Screen.resolutions;
		for (int i = 0; i < resolutions.Length; i++)
		{
			Resolution resolution = resolutions[i];
			Debug.Log(resolution.width + "x" + resolution.height + " : " + resolution.refreshRate);
			MKLILLDBEDA = resolution.refreshRate;
			if (MKLILLDBEDA > 60 || GLPIKFJPFEJ == 800f)
			{
				FMAFNEMAJDO = 0;
				QualitySettings.vSyncCount = 0;
			}
		}
	}

	public static int CFPJBJFFJFH(int AIJIMAIDONI, int FJLMOHOAFLE)
	{
		if (UnityEngine.Random.Range(0, 2) == 0)
		{
			return AIJIMAIDONI;
		}
		return FJLMOHOAFLE;
	}

	public static AssetBundle ACINOAKBAPB(string PMNNPFOOCOH)
	{
		Debug.Log("Directly loading " + PMNNPFOOCOH + " bundle");
		if (GAABAPFHBPM == 299)
		{
			TextAsset obj = Resources.Load("Bundles/" + PMNNPFOOCOH) as TextAsset;
			AssetBundle result = AssetBundle.LoadFromMemory(obj.bytes);
			Resources.UnloadAsset(obj);
			return result;
		}
		return AssetBundle.LoadFromFile(Application.streamingAssetsPath + "/" + PMNNPFOOCOH);
	}

	public static float PMBKPBBHNKB(float BOGPMDHNBEG, float MICOEJFLCEC, float APGBHKEPNMJ, float HAFBGEAMBMI)
	{
		if (MBLIOKEDHHB.MCJHGEHEPMD != 1f && APGBHKEPNMJ != 1f)
		{
			APGBHKEPNMJ *= MBLIOKEDHHB.MCJHGEHEPMD;
		}
		float num = Mathf.LerpAngle(BOGPMDHNBEG, MICOEJFLCEC, APGBHKEPNMJ);
		if (Mathf.Abs(Mathf.DeltaAngle(num, MICOEJFLCEC)) <= HAFBGEAMBMI)
		{
			num = MICOEJFLCEC;
		}
		return num;
	}

	public static float KBNMFKGMPMF(float FFCNPGPALPD, float MDHCPDEDMNG, float KLDJKHPCDHM)
	{
		if (FFCNPGPALPD > KLDJKHPCDHM)
		{
			FFCNPGPALPD = KLDJKHPCDHM;
		}
		if (FFCNPGPALPD < MDHCPDEDMNG)
		{
			FFCNPGPALPD = MDHCPDEDMNG;
		}
		return FFCNPGPALPD;
	}

	public static void IJAFCONDNDL(GameObject ANBPBJNLOOH)
	{
		Transform parent = ANBPBJNLOOH.transform.parent;
		if (parent != null)
		{
			ANBPBJNLOOH.transform.parent = null;
		}
		ANBPBJNLOOH.transform.localScale = new Vector3(1f, 1f, 1f);
		if (parent != null)
		{
			ANBPBJNLOOH.transform.parent = parent;
		}
	}

	public static float IBHAGKMAKLE(float APCCBODOLKO, float EGJDMPGABIE, float FNKNEDNPJPL, float GGBEKALFKIP)
	{
		Vector3 vector = new Vector3(APCCBODOLKO, 0f, EGJDMPGABIE);
		return Quaternion.LookRotation(new Vector3(FNKNEDNPJPL, 0f, GGBEKALFKIP) - vector).eulerAngles.y;
	}

	public static float IKBKJOGAMFP(Vector3 PBGJAJFDKJK, Vector3 NAAICCBEJMF, float MMBJPONJJGM)
	{
		if (NAAICCBEJMF.z == PBGJAJFDKJK.z)
		{
			return PBGJAJFDKJK.z;
		}
		float num = Mathf.Min(PBGJAJFDKJK.z, NAAICCBEJMF.z);
		float num2 = Mathf.Max(PBGJAJFDKJK.z, NAAICCBEJMF.z);
		float num3 = num2 - num;
		float num4 = Mathf.Min(PBGJAJFDKJK.x, NAAICCBEJMF.x);
		float num5 = Mathf.Max(PBGJAJFDKJK.x, NAAICCBEJMF.x) - num4;
		float num6 = (MMBJPONJJGM - num4) / num5;
		if ((num == NAAICCBEJMF.z && PBGJAJFDKJK.x < NAAICCBEJMF.x) || (num == PBGJAJFDKJK.z && PBGJAJFDKJK.x > NAAICCBEJMF.x))
		{
			return num2 - num3 * num6;
		}
		return num + num3 * num6;
	}

	public static float GCIEENDINIA(float AAPMLHAGBGF, float NFMCPEMDANC)
	{
		return Mathf.Sin((AAPMLHAGBGF + 90f) * (MathF.PI / 180f)) * NFMCPEMDANC;
	}

	public static int OMOADEKHHHO(int[] OJGDOAODJBO, int MDHCPDEDMNG = 0)
	{
		int num = PMEEFNOLAGF(MDHCPDEDMNG, OJGDOAODJBO.Length - 1);
		return OJGDOAODJBO[num];
	}

	public static float IFDOICDHAFC(float BOGPMDHNBEG, float MICOEJFLCEC, float APGBHKEPNMJ, float HAFBGEAMBMI)
	{
		if (MBLIOKEDHHB.MCJHGEHEPMD != 1f && APGBHKEPNMJ != 1f)
		{
			APGBHKEPNMJ *= MBLIOKEDHHB.MCJHGEHEPMD;
		}
		float num = Mathf.Lerp(BOGPMDHNBEG, MICOEJFLCEC, APGBHKEPNMJ);
		if (MICOEJFLCEC > BOGPMDHNBEG && num < BOGPMDHNBEG + HAFBGEAMBMI)
		{
			num = BOGPMDHNBEG + HAFBGEAMBMI;
		}
		if (MICOEJFLCEC < BOGPMDHNBEG && num > BOGPMDHNBEG - HAFBGEAMBMI)
		{
			num = BOGPMDHNBEG - HAFBGEAMBMI;
		}
		if (Mathf.Abs(num - MICOEJFLCEC) <= HAFBGEAMBMI)
		{
			num = MICOEJFLCEC;
		}
		return num;
	}

	public static string EHBPJLLJOED(string NMOBKBLHDFK)
	{
		if (NMOBKBLHDFK.Length > 0)
		{
			return NMOBKBLHDFK.Substring(0, 1);
		}
		return NMOBKBLHDFK;
	}

	public static float DDPCNEGDHDG(float AAPMLHAGBGF, float MDHCPDEDMNG, float KLDJKHPCDHM)
	{
		Quaternion quaternion = Quaternion.Euler(0f, MDHCPDEDMNG, 0f);
		Quaternion quaternion2 = Quaternion.Euler(0f, KLDJKHPCDHM, 0f);
		Quaternion quaternion3 = Quaternion.Euler(0f, AAPMLHAGBGF, 0f);
		if (quaternion3.y < quaternion.y)
		{
			AAPMLHAGBGF = ((!(Mathf.Abs(Mathf.DeltaAngle(AAPMLHAGBGF, KLDJKHPCDHM)) < Mathf.Abs(Mathf.DeltaAngle(AAPMLHAGBGF, MDHCPDEDMNG)))) ? MDHCPDEDMNG : KLDJKHPCDHM);
		}
		if (quaternion3.y > quaternion2.y)
		{
			AAPMLHAGBGF = ((!(Mathf.Abs(Mathf.DeltaAngle(AAPMLHAGBGF, MDHCPDEDMNG)) < Mathf.Abs(Mathf.DeltaAngle(AAPMLHAGBGF, KLDJKHPCDHM)))) ? KLDJKHPCDHM : MDHCPDEDMNG);
		}
		return AAPMLHAGBGF;
	}

	public static int JOBLMELAKJI(Vector3 KAPDKNMIAAP, float GJGFOKOEANG = 0f)
	{
		int result = 0;
		Vector3 vector = Camera.main.WorldToScreenPoint(KAPDKNMIAAP);
		if (vector.z > 0f && vector.y >= 0f - GJGFOKOEANG && vector.y <= (float)Screen.height + GJGFOKOEANG && vector.x >= 0f - GJGFOKOEANG && vector.x <= (float)Screen.width + GJGFOKOEANG)
		{
			result = 1;
		}
		return result;
	}

	public static float NFKGHIGAMEI(float EMBMNJLBHFM)
	{
		if (MBLIOKEDHHB.GJGFOKOEANG == 1f)
		{
			return EMBMNJLBHFM;
		}
		return (EMBMNJLBHFM + 1f) / 2f;
	}

	public static Vector3 IDINGHDELAP(float NJDGEELLAKG, float FNNBCDPJBIO, float BMFDFFLPBOJ)
	{
		float f = NJDGEELLAKG * (MathF.PI / 180f);
		float f2 = FNNBCDPJBIO * (MathF.PI / 180f);
		return new Vector3(Mathf.Cos(f) * Mathf.Sin(f2), Mathf.Sin(f), Mathf.Cos(f) * Mathf.Cos(f2));
	}

	public static int IDKPGPAHPGJ(int OEGLNPMNEOE = 1)
	{
		if (MBLIOKEDHHB.GJGFOKOEANG == 1f)
		{
			return OEGLNPMNEOE;
		}
		return CFPJBJFFJFH(0, OEGLNPMNEOE);
	}

	public static void OBMFJNJHMJA()
	{
		_ = GAABAPFHBPM;
		_ = 10;
		if (GAABAPFHBPM <= 1)
		{
			Application.OpenURL("https://store.steampowered.com/app/1620340/Wrestling_Empire/");
		}
	}

	public static string MGAAPNFELGP(string NMOBKBLHDFK)
	{
		if (NMOBKBLHDFK.Length > 1)
		{
			return NMOBKBLHDFK.Substring(NMOBKBLHDFK.Length - 1, 1);
		}
		return NMOBKBLHDFK;
	}
}

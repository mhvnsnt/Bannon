using UnityEngine;
using UnityEngine.UI;

public static class MCDCDEBALPI
{
	public static int FACCLLDILBH;

	public static AssetBundle JPJABHCDPNA;

	public static GameObject[] IMPJPDIEKDF = new GameObject[7];

	public static GameObject PDLLNOFMACB;

	public static GameObject MHGMOCOIDDB;

	public static GameObject OIMBLKLIEIJ;

	public static Sprite[] POJJJAEMGBA = new Sprite[5];

	public static GameObject OHDFGLPACHP;

	public static Sprite[] CKDHADGGFBA = new Sprite[15];

	public static Sprite KJBCKEDDHLK;

	public static Sprite ECGKMOKDADE;

	public static Sprite ANCKFKCMDGJ;

	public static Sprite BEADDBKIDCK;

	public static Sprite FIEEDCGHJLL;

	public static Sprite CLNPBCHLEDE;

	public static Sprite EBAIPFKGNAH;

	public static GameObject ACGEMEPLODA;

	public static GameObject HHPGLEBLGED;

	public static GameObject[] NDNHBEDJFIJ = new GameObject[14];

	public static GameObject MONGLFKEDGF;

	public static Sprite[] CFHEIEMFMAM = new Sprite[21];

	public static Sprite[] HJMMBCFGCKA = new Sprite[12];

	public static Sprite[,] FGIOIFDKJNE;

	public static Sprite AILDKPLCGPH;

	public static GameObject CNPMFFKJFBM;

	public static Sprite[] FKMHIJMJGGO = new Sprite[7];

	public static Sprite ONJEOHBIDBD;

	public static Sprite JFOFCHHMJEP;

	public static GameObject MONJNNCCICI;

	public static int HAPKMEAJPIP = -1;

	public static int JIPFBHAKFLJ = 4;

	public static int EGKAHAEMFPH;

	public static Texture2D[] ANGDCJJHGAP;

	public static Texture[] BKMFPMJIEMG;

	public static Sprite[] JIOIOANEFIG;

	public static int[] BDHHJKEIGMH;

	public static int[] APKBBAINFIJ;

	public static void OGJKOICGBGA()
	{
		for (int i = 0; i < ANGDCJJHGAP.Length; i++)
		{
			Object.Destroy(ANGDCJJHGAP[i]);
		}
		for (int j = 0; j < BKMFPMJIEMG.Length; j++)
		{
			Object.Destroy(BKMFPMJIEMG[j]);
		}
		for (int k = 0; k < JIOIOANEFIG.Length; k++)
		{
			Object.Destroy(JIOIOANEFIG[k]);
		}
	}

	public static void BKFIPJBAMEF(GameObject AGEGHJOCFHG, BJMGCKGNCHO NLOOBNDGIKO)
	{
		Debug.Log("Reconstructing controller icon " + NLOOBNDGIKO.PLFGKLGCOMD);
		if (NLOOBNDGIKO != null && NLOOBNDGIKO.BPJFLJPKKJK >= 0)
		{
			AGEGHJOCFHG.SetActive(value: true);
			AGEGHJOCFHG.GetComponent<Image>().sprite = CKDHADGGFBA[NLOOBNDGIKO.BPJFLJPKKJK];
			GameObject gameObject = AGEGHJOCFHG.transform.Find("Overlay").gameObject;
			if (NLOOBNDGIKO.BPJFLJPKKJK == 11 || NLOOBNDGIKO.BPJFLJPKKJK == 12)
			{
				gameObject.SetActive(value: true);
				if (NLOOBNDGIKO.BPJFLJPKKJK == 11)
				{
					gameObject.GetComponent<Image>().sprite = KJBCKEDDHLK;
				}
				if (NLOOBNDGIKO.BPJFLJPKKJK == 12)
				{
					gameObject.GetComponent<Image>().sprite = ECGKMOKDADE;
				}
				BBLJCJMDDLO(AGEGHJOCFHG, NLOOBNDGIKO.IFOCGIBKGJC, NLOOBNDGIKO.FDBJENDELHF, NLOOBNDGIKO.JIPGPNEFOEI);
			}
			else
			{
				gameObject.SetActive(value: false);
				BBLJCJMDDLO(AGEGHJOCFHG, 1f, 1f, 1f);
			}
			GameObject gameObject2 = AGEGHJOCFHG.transform.Find("Port").gameObject;
			if (NLOOBNDGIKO.PLFGKLGCOMD > 0)
			{
				gameObject2.SetActive(value: true);
				gameObject2.GetComponent<Image>().sprite = POJJJAEMGBA[NLOOBNDGIKO.PLFGKLGCOMD];
			}
			else
			{
				gameObject2.SetActive(value: false);
			}
		}
		else
		{
			AGEGHJOCFHG.SetActive(value: false);
		}
		if (LIPNHOMGGHF.FAKHAFKOBPB != 50)
		{
			return;
		}
		if (NLOOBNDGIKO.FOAPDJMIFGP > 0 && NLOOBNDGIKO.FOAPDJMIFGP < NJBJIIIACEP.OAAMGFLINOB.Length)
		{
			if (NJBJIIIACEP.OAAMGFLINOB[NLOOBNDGIKO.FOAPDJMIFGP].AHBNKMMMGFI <= 0f)
			{
				AGEGHJOCFHG.SetActive(value: false);
			}
		}
		else
		{
			AGEGHJOCFHG.SetActive(value: false);
		}
	}

	public static void BBLJCJMDDLO(GameObject GALHACPDCCC, float JBPLOCEGELF, float AIGLNKFAPHK, float GKKNIDCKBFD)
	{
		if (GALHACPDCCC != null)
		{
			if (GALHACPDCCC.GetComponent<Image>() != null)
			{
				Color color = new Color(JBPLOCEGELF, AIGLNKFAPHK, GKKNIDCKBFD, GALHACPDCCC.GetComponent<Image>().color.a);
				GALHACPDCCC.GetComponent<Image>().color = color;
			}
			if (GALHACPDCCC.GetComponent<SpriteRenderer>() != null)
			{
				Color color2 = new Color(JBPLOCEGELF, AIGLNKFAPHK, GKKNIDCKBFD, GALHACPDCCC.GetComponent<SpriteRenderer>().color.a);
				GALHACPDCCC.GetComponent<SpriteRenderer>().color = color2;
			}
		}
	}

	public static void ICGNAJFLAHL()
	{
		Debug.Log("Loading sprites");
		if (NAEEIFNFBBO.ALGNLFLPMHI >= 0 && JPJABHCDPNA == null)
		{
			JPJABHCDPNA = NAEEIFNFBBO.ACINOAKBAPB("sprites");
		}
		IMPJPDIEKDF[0] = NAEEIFNFBBO.JFHPHDKKECG("Sprites/Menus", "List Line") as GameObject;
		IMPJPDIEKDF[1] = NAEEIFNFBBO.JFHPHDKKECG("Sprites/Menus", "Title Box") as GameObject;
		IMPJPDIEKDF[2] = NAEEIFNFBBO.JFHPHDKKECG("Sprites/Menus", "Option Box") as GameObject;
		IMPJPDIEKDF[3] = NAEEIFNFBBO.JFHPHDKKECG("Sprites/Menus", "Slider Box") as GameObject;
		IMPJPDIEKDF[4] = NAEEIFNFBBO.JFHPHDKKECG("Sprites/Menus", "Value Box") as GameObject;
		IMPJPDIEKDF[5] = NAEEIFNFBBO.JFHPHDKKECG("Sprites/Menus", "Name Box") as GameObject;
		IMPJPDIEKDF[6] = NAEEIFNFBBO.JFHPHDKKECG("Sprites/Menus", "Training Box") as GameObject;
		PDLLNOFMACB = NAEEIFNFBBO.JFHPHDKKECG("Sprites/Menus", "ContractPage") as GameObject;
		MHGMOCOIDDB = NAEEIFNFBBO.JFHPHDKKECG("Sprites/Controls", "Player_Meter_Left") as GameObject;
		OIMBLKLIEIJ = NAEEIFNFBBO.JFHPHDKKECG("Sprites/Controls", "Player_Meter_Right") as GameObject;
		ACGEMEPLODA = NAEEIFNFBBO.JFHPHDKKECG("Sprites/Controls", "Virtual Stick") as GameObject;
		HHPGLEBLGED = NAEEIFNFBBO.JFHPHDKKECG("Sprites/Controls", "Virtual Buttons") as GameObject;
		OHDFGLPACHP = NAEEIFNFBBO.JFHPHDKKECG("Sprites/Controls", "Controller_Icon") as GameObject;
		CKDHADGGFBA[0] = BHPMFBAMPHM("Sprites/Controls", "Controller_Icon00");
		CKDHADGGFBA[1] = BHPMFBAMPHM("Sprites/Controls", "Controller_Icon01");
		CKDHADGGFBA[2] = BHPMFBAMPHM("Sprites/Controls", "Controller_Icon02");
		CKDHADGGFBA[5] = BHPMFBAMPHM("Sprites/Controls", "Controller_Icon05");
		CKDHADGGFBA[3] = CKDHADGGFBA[5];
		CKDHADGGFBA[7] = CKDHADGGFBA[5];
		CKDHADGGFBA[6] = BHPMFBAMPHM("Sprites/Controls", "Controller_Icon06");
		CKDHADGGFBA[4] = CKDHADGGFBA[6];
		CKDHADGGFBA[10] = BHPMFBAMPHM("Sprites/Controls", "Controller_Icon10");
		CKDHADGGFBA[11] = BHPMFBAMPHM("Sprites/Controls", "Controller_Icon11");
		CKDHADGGFBA[12] = BHPMFBAMPHM("Sprites/Controls", "Controller_Icon12");
		CKDHADGGFBA[13] = BHPMFBAMPHM("Sprites/Controls", "Controller_Icon13");
		CKDHADGGFBA[14] = BHPMFBAMPHM("Sprites/Controls", "Controller_Icon14");
		KJBCKEDDHLK = BHPMFBAMPHM("Sprites/Controls", "Controller_Overlay11");
		ECGKMOKDADE = BHPMFBAMPHM("Sprites/Controls", "Controller_Overlay12");
		for (FACCLLDILBH = 0; FACCLLDILBH <= 4; FACCLLDILBH++)
		{
			POJJJAEMGBA[FACCLLDILBH] = BHPMFBAMPHM("Sprites/Controls", "Port0" + FACCLLDILBH);
		}
		NDNHBEDJFIJ[1] = NAEEIFNFBBO.JFHPHDKKECG("Sprites/Controls", "Guide01") as GameObject;
		NDNHBEDJFIJ[2] = NAEEIFNFBBO.JFHPHDKKECG("Sprites/Controls", "Guide02") as GameObject;
		NDNHBEDJFIJ[5] = NAEEIFNFBBO.JFHPHDKKECG("Sprites/Controls", "Guide05") as GameObject;
		NDNHBEDJFIJ[6] = NAEEIFNFBBO.JFHPHDKKECG("Sprites/Controls", "Guide06") as GameObject;
		NDNHBEDJFIJ[10] = NAEEIFNFBBO.JFHPHDKKECG("Sprites/Controls", "Guide10") as GameObject;
		NDNHBEDJFIJ[12] = NAEEIFNFBBO.JFHPHDKKECG("Sprites/Controls", "Guide12") as GameObject;
		ANCKFKCMDGJ = BHPMFBAMPHM("Sprites/Controls", "Add_Prompt");
		BEADDBKIDCK = BHPMFBAMPHM("Sprites/Controls", "Remove_Prompt");
		FIEEDCGHJLL = BHPMFBAMPHM("Sprites/Controls", "Remove_Prompt_Xbox");
		CLNPBCHLEDE = BHPMFBAMPHM("Sprites/Controls", "SL_Prompt");
		EBAIPFKGNAH = BHPMFBAMPHM("Sprites/Controls", "SR_Prompt");
		MONGLFKEDGF = NAEEIFNFBBO.JFHPHDKKECG("Sprites/Labels", "Label") as GameObject;
		for (FACCLLDILBH = 1; FACCLLDILBH <= 10; FACCLLDILBH++)
		{
			CFHEIEMFMAM[FACCLLDILBH] = BHPMFBAMPHM("Sprites/Labels", "Label_Count" + FACCLLDILBH.ToString("00"));
		}
		for (FACCLLDILBH = 1; FACCLLDILBH <= 3; FACCLLDILBH++)
		{
			CFHEIEMFMAM[FACCLLDILBH + 10] = BHPMFBAMPHM("Sprites/Labels", "Label_Pin" + FACCLLDILBH.ToString("00"));
		}
		CFHEIEMFMAM[14] = BHPMFBAMPHM("Sprites/Labels", "Label_Adrenaline");
		CFHEIEMFMAM[15] = BHPMFBAMPHM("Sprites/Labels", "Label_Legal");
		CFHEIEMFMAM[16] = BHPMFBAMPHM("Sprites/Labels", "Label_Out_Amber");
		CFHEIEMFMAM[17] = BHPMFBAMPHM("Sprites/Labels", "Label_Out_Red");
		CFHEIEMFMAM[18] = BHPMFBAMPHM("Sprites/Labels", "Label_Warning");
		CFHEIEMFMAM[19] = BHPMFBAMPHM("Sprites/Labels", "Label_Control");
		CFHEIEMFMAM[20] = BHPMFBAMPHM("Sprites/Labels", "Label_Leader");
		for (FACCLLDILBH = 0; FACCLLDILBH <= Characters.no_feds + 1; FACCLLDILBH++)
		{
			HJMMBCFGCKA[FACCLLDILBH] = BHPMFBAMPHM("Sprites/Feds", "Fed" + FACCLLDILBH.ToString("00"));
		}
		FGIOIFDKJNE = new Sprite[Characters.school + 1, 5];
		for (int i = 1; i <= Characters.school; i++)
		{
			for (FACCLLDILBH = 1; FACCLLDILBH <= 4; FACCLLDILBH++)
			{
				FGIOIFDKJNE[i, FACCLLDILBH] = BHPMFBAMPHM("Sprites/Feds/Titles", "Fed" + i.ToString("00") + "_Sprite" + FACCLLDILBH.ToString("00"));
				if (i > 1 && FGIOIFDKJNE[i, FACCLLDILBH] == null)
				{
					FGIOIFDKJNE[i, FACCLLDILBH] = FGIOIFDKJNE[1, FACCLLDILBH];
				}
			}
		}
		AILDKPLCGPH = BHPMFBAMPHM("Sprites/Feds", "Pen_Gold");
		CNPMFFKJFBM = NAEEIFNFBBO.JFHPHDKKECG("Sprites/Calendar", "Month Box") as GameObject;
		for (FACCLLDILBH = 0; FACCLLDILBH <= 6; FACCLLDILBH++)
		{
			FKMHIJMJGGO[FACCLLDILBH] = BHPMFBAMPHM("Sprites/Calendar", "Event" + FACCLLDILBH.ToString("00"));
		}
		ONJEOHBIDBD = BHPMFBAMPHM("Sprites/Calendar", "Event_Injured");
		JFOFCHHMJEP = BHPMFBAMPHM("Sprites/Calendar", "Event_Court");
		MONJNNCCICI = NAEEIFNFBBO.JFHPHDKKECG("Sprites", "Ratings") as GameObject;
	}

	public static void EINOINHHOJL(GameObject FKBENCCJAHI, int ANMBLMKJLFI, int NKEDCLBOOMJ)
	{
		Roster roster = Characters.fedData[ANMBLMKJLFI];
		BBLJCJMDDLO(FKBENCCJAHI, roster.beltR[NKEDCLBOOMJ], roster.beltG[NKEDCLBOOMJ], roster.beltB[NKEDCLBOOMJ]);
		if (FGIOIFDKJNE[ANMBLMKJLFI, NKEDCLBOOMJ] != null)
		{
			FKBENCCJAHI.transform.Find("Design").gameObject.GetComponent<Image>().sprite = FGIOIFDKJNE[ANMBLMKJLFI, NKEDCLBOOMJ];
		}
	}

	public static int ECGJEEMLPHF(GameObject ONDIFGLBIKK, float OLKBMCNPNBD, float PDHNMEPHHFF = 0f)
	{
		if (PDHNMEPHHFF == 0f)
		{
			PDHNMEPHHFF = OLKBMCNPNBD;
		}
		int result = 0;
		if (HKJOAJOKOIJ.EOOBMIDCKIF > 0f && Mathf.Abs(HKJOAJOKOIJ.GMCCPOAIBHC - ONDIFGLBIKK.transform.position.x) < OLKBMCNPNBD && Mathf.Abs(HKJOAJOKOIJ.MINFPCEENFN - ONDIFGLBIKK.transform.position.y) < PDHNMEPHHFF)
		{
			result = 1;
		}
		return result;
	}

	public static void AHENIAIBEJO()
	{
		ANGDCJJHGAP = new Texture2D[JIPFBHAKFLJ + 1];
		BKMFPMJIEMG = new Texture[JIPFBHAKFLJ + 1];
		BDHHJKEIGMH = new int[JIPFBHAKFLJ + 1];
		APKBBAINFIJ = new int[JIPFBHAKFLJ + 1];
		HAPKMEAJPIP = -1;
		EGKAHAEMFPH = 0;
	}

	public static void DLIDABDNHDN(GameObject GALHACPDCCC, float DDLDBDJEPJA, float CAILAODIPDO, float APGBHKEPNMJ, float JDMKCDPLGGE)
	{
		float x = DDLDBDJEPJA;
		float y = CAILAODIPDO;
		if (APGBHKEPNMJ != 1f)
		{
			APGBHKEPNMJ *= MBLIOKEDHHB.MCJHGEHEPMD;
		}
		if (GALHACPDCCC.transform.localScale.x != DDLDBDJEPJA)
		{
			x = NAEEIFNFBBO.IFDOICDHAFC(GALHACPDCCC.transform.localScale.x, DDLDBDJEPJA, APGBHKEPNMJ, JDMKCDPLGGE);
		}
		if (GALHACPDCCC.transform.localScale.y != CAILAODIPDO)
		{
			y = NAEEIFNFBBO.IFDOICDHAFC(GALHACPDCCC.transform.localScale.y, CAILAODIPDO, APGBHKEPNMJ, JDMKCDPLGGE);
		}
		if (GALHACPDCCC.transform.localScale.x != DDLDBDJEPJA || GALHACPDCCC.transform.localScale.y != CAILAODIPDO)
		{
			GALHACPDCCC.transform.localScale = new Vector3(x, y, 1f);
		}
	}

	public static void MJIGCIEMLHK(GameObject GALHACPDCCC, float NEDOPLHMBNC)
	{
		if (GALHACPDCCC != null)
		{
			if (GALHACPDCCC.GetComponent<Image>() != null)
			{
				Color color = GALHACPDCCC.GetComponent<Image>().color;
				color.a = NEDOPLHMBNC;
				GALHACPDCCC.GetComponent<Image>().color = color;
			}
			if (GALHACPDCCC.GetComponent<SpriteRenderer>() != null)
			{
				Color color2 = GALHACPDCCC.GetComponent<SpriteRenderer>().color;
				color2.a = NEDOPLHMBNC;
				GALHACPDCCC.GetComponent<SpriteRenderer>().color = color2;
			}
		}
	}

	public static void PKBDPLIFEIL(GameObject GALHACPDCCC, float DINOIKKMBEN, float AOIOCKHEBPF)
	{
		GALHACPDCCC.transform.localScale = new Vector3(GALHACPDCCC.transform.localScale.x * DINOIKKMBEN, GALHACPDCCC.transform.localScale.y * AOIOCKHEBPF, 1f);
	}

	public static Sprite BHPMFBAMPHM(string PMNNPFOOCOH, string NONJIHAJAKC)
	{
		if (NAEEIFNFBBO.ALGNLFLPMHI < 0)
		{
			return Resources.Load<Sprite>("Bundles/" + PMNNPFOOCOH + "/" + NONJIHAJAKC);
		}
		return JPJABHCDPNA.LoadAsset<Sprite>(NONJIHAJAKC);
	}

	public static void AOBLBLNCFMM(GameObject GALHACPDCCC, float DINOIKKMBEN, float AOIOCKHEBPF)
	{
		GALHACPDCCC.GetComponent<RectTransform>().anchoredPosition = new Vector2(GALHACPDCCC.GetComponent<RectTransform>().anchoredPosition.x * DINOIKKMBEN, GALHACPDCCC.GetComponent<RectTransform>().anchoredPosition.y * AOIOCKHEBPF);
	}

	public static void PAABNEIKBLH()
	{
		if (ANGDCJJHGAP == null)
		{
			return;
		}
		Debug.Log("Taking photo");
		if (NAEEIFNFBBO.FBIOCJBMOPD == 2 && EGKAHAEMFPH > 0)
		{
			CHLPMKEGJBJ.DNNPEAOCDOG(CHLPMKEGJBJ.PEDIGPEHLOE, -0.1f, -1f);
		}
		HAPKMEAJPIP++;
		EGKAHAEMFPH++;
		if (HAPKMEAJPIP > ANGDCJJHGAP.Length - 1)
		{
			HAPKMEAJPIP = 0;
		}
		if (NAEEIFNFBBO.CBMHGKFFHJE > 0)
		{
			if (ANGDCJJHGAP[HAPKMEAJPIP] == null || NAEEIFNFBBO.GAABAPFHBPM == 10)
			{
				BDHHJKEIGMH[HAPKMEAJPIP] = Screen.width / 2;
				APKBBAINFIJ[HAPKMEAJPIP] = Screen.height / 2;
				if (NAEEIFNFBBO.FBIOCJBMOPD == 3)
				{
					BDHHJKEIGMH[HAPKMEAJPIP] /= 2;
					APKBBAINFIJ[HAPKMEAJPIP] /= 2;
				}
				ANGDCJJHGAP[HAPKMEAJPIP] = new Texture2D(BDHHJKEIGMH[HAPKMEAJPIP], APKBBAINFIJ[HAPKMEAJPIP], TextureFormat.RGB24, mipChain: false);
			}
			if (NAEEIFNFBBO.FBIOCJBMOPD < 0)
			{
				ANGDCJJHGAP[HAPKMEAJPIP] = ScreenCapture.CaptureScreenshotAsTexture();
			}
			else
			{
				Rect source = new Rect(Screen.width / 2 - BDHHJKEIGMH[HAPKMEAJPIP] / 2, Screen.height / 2 - APKBBAINFIJ[HAPKMEAJPIP] / 2, BDHHJKEIGMH[HAPKMEAJPIP], APKBBAINFIJ[HAPKMEAJPIP]);
				ANGDCJJHGAP[HAPKMEAJPIP].ReadPixels(source, 0, 0, recalculateMipMaps: false);
			}
		}
		if (World.arenaShape >= 5)
		{
			BKMFPMJIEMG[HAPKMEAJPIP] = ScreenCapture.CaptureScreenshotAsTexture();
		}
	}
}

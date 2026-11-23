using UnityEngine;
using UnityEngine.UI;

public static class MOIHOCAMOOE
{
	public static int BPJFLJPKKJK = 1;

	public static InputField BDEJGJADKBI;

	public static TouchScreenKeyboard IEMPCGNINNE;

	public static int GAHGPNAADHF;

	public static string CENCAKDAGAK;

	public static string EACLKKALJII;

	public static int DJGFBFPPGBC = 0;

	public static GameObject MIADAIECBLK;

	public static int CJCIHJBIEJB = 31;

	public static int KFHEKDIFMDF;

	public static GameObject[] GMIECGHNHBD;

	public static string[] HFBEEHNBOGE = new string[27]
	{
		" ", "Q", "W", "E", "R", "T", "Y", "U", "I", "O",
		"P", "A", "S", "D", "F", "G", "H", "J", "K", "L",
		"Z", "X", "C", "V", "B", "N", "M"
	};

	public static int LOEKCGHDMKN = 1;

	public static Text AHCJPBJDHOH;

	public static int JDACLKBMGJB;

	public static int JKFEFFOLFFH;

	public static int PIEMLEPEDFN;

	public static int PDKFLKJCKCH(int KJELLNJFNGO, float MMBJPONJJGM, float EJOKLBHLEEJ)
	{
		int result = 0;
		float num = Mathf.Abs(MMBJPONJJGM - GMIECGHNHBD[KJELLNJFNGO].transform.position.x);
		float num2 = Mathf.Abs(EJOKLBHLEEJ - GMIECGHNHBD[KJELLNJFNGO].transform.position.y);
		float num3 = 35f;
		float num4 = 35f;
		if (KJELLNJFNGO == 27)
		{
			num3 = 130f;
		}
		if (KJELLNJFNGO >= 28)
		{
			num3 = 70f;
		}
		if (KJELLNJFNGO == 30)
		{
			num3 = 70f;
			num4 = 70f;
		}
		if (num < num3 * NAEEIFNFBBO.IADPBBEPJKF && num2 < num4 * NAEEIFNFBBO.PNHIGOBEEBB)
		{
			result = KJELLNJFNGO;
		}
		return result;
	}

	public static void APBOPEANAOM(int CODNIIBKAKB)
	{
		CHLPMKEGJBJ.DNNPEAOCDOG(CHLPMKEGJBJ.AOBGGJFFPIC, 0f, 0.5f);
		GMIECGHNHBD[CODNIIBKAKB].transform.localScale = new Vector3(0.9f, 0.85f, 0.9f);
		if (CODNIIBKAKB >= 1 && CODNIIBKAKB <= 26)
		{
			if (LOEKCGHDMKN == 0)
			{
				EACLKKALJII += HFBEEHNBOGE[CODNIIBKAKB].ToLower();
			}
			else
			{
				EACLKKALJII += HFBEEHNBOGE[CODNIIBKAKB];
				if (EACLKKALJII.Length == 1 || LOEKCGHDMKN > 0)
				{
					CODNIIBKAKB = 28;
				}
			}
		}
		if (CODNIIBKAKB == 27)
		{
			EACLKKALJII += " ";
		}
		if (CODNIIBKAKB == 29 && EACLKKALJII.Length > 0)
		{
			CHLPMKEGJBJ.DNNPEAOCDOG(CHLPMKEGJBJ.AKLKPBJBEBK, 0f, 0.5f);
			EACLKKALJII = EACLKKALJII.Remove(EACLKKALJII.Length - 1, 1);
			if (EACLKKALJII.Length == 0 && LOEKCGHDMKN == 0)
			{
				CODNIIBKAKB = 28;
			}
		}
		if (CODNIIBKAKB == 28 || (CODNIIBKAKB == 27 && LOEKCGHDMKN == 0))
		{
			if (LOEKCGHDMKN > 0)
			{
				LOEKCGHDMKN = 0;
			}
			else
			{
				LOEKCGHDMKN = 1;
			}
			EOHNIOFIPPC();
		}
		if (CODNIIBKAKB == 30)
		{
			CHLPMKEGJBJ.DNNPEAOCDOG(CHLPMKEGJBJ.PAJJMPLBDPL);
			PIEMLEPEDFN = 1;
		}
		if (CODNIIBKAKB == 31)
		{
			CHLPMKEGJBJ.DNNPEAOCDOG(CHLPMKEGJBJ.AKLKPBJBEBK);
			EACLKKALJII = CENCAKDAGAK;
			PIEMLEPEDFN = -1;
		}
		AHCJPBJDHOH.text = "> " + EACLKKALJII + " <";
		JKFEFFOLFFH = 6;
	}

	public static string MLHCMOGEHDG(int FACCLLDILBH, string JEGDDIHLFIN)
	{
		if (BPJFLJPKKJK == 0 && GAHGPNAADHF == FACCLLDILBH && DJGFBFPPGBC == 1)
		{
			JEGDDIHLFIN = EACLKKALJII;
		}
		if (BPJFLJPKKJK == 1 && BDEJGJADKBI != null)
		{
			if (GAHGPNAADHF == FACCLLDILBH)
			{
				JEGDDIHLFIN = BDEJGJADKBI.text;
			}
			if (Input.GetKey(KeyCode.Return))
			{
				GAHGPNAADHF = 0;
			}
		}
		if (BPJFLJPKKJK >= 2 && IEMPCGNINNE != null && IEMPCGNINNE.text != null)
		{
			if (LIPNHOMGGHF.NNMDEFLLNBF == FACCLLDILBH)
			{
				if (GAHGPNAADHF == FACCLLDILBH)
				{
					JEGDDIHLFIN = IEMPCGNINNE.text;
					Debug.Log("Applying text='" + IEMPCGNINNE.text + "' for entryFoc=" + GAHGPNAADHF);
				}
			}
			else if (GAHGPNAADHF == FACCLLDILBH)
			{
				Debug.Log("Losing entryFoc=" + GAHGPNAADHF + " because foc=" + LIPNHOMGGHF.NNMDEFLLNBF);
				GAHGPNAADHF = 0;
			}
		}
		if (BPJFLJPKKJK > 0 && GAHGPNAADHF > 0 && HKJOAJOKOIJ.EOOBMIDCKIF == 1f && HKJOAJOKOIJ.LMADDGDMBGB == 0f)
		{
			Debug.Log("Losing entryFoc=" + GAHGPNAADHF + " because click=" + HKJOAJOKOIJ.EOOBMIDCKIF);
			GAHGPNAADHF = 0;
			CHLPMKEGJBJ.DNNPEAOCDOG(CHLPMKEGJBJ.ONLPNAANOAH, 0f, 0.5f);
		}
		return JEGDDIHLFIN;
	}

	public static void NICJHOIIPBK(int PIACKLAMABE = 0)
	{
		if (HKJOAJOKOIJ.EOOBMIDCKIF == 0f || Input.touchCount > 0)
		{
			if (BPJFLJPKKJK == 1 && HKJOAJOKOIJ.NJANKAIAGEI(1) > 0)
			{
				BPJFLJPKKJK = 0;
				HKJOAJOKOIJ.NAADDLFFIHG[0].BPJFLJPKKJK = 0;
				HKJOAJOKOIJ.NAADDLFFIHG[0].CMECDGMCMLC = "Virtual";
				HKJOAJOKOIJ.NAADDLFFIHG[0].AHBNKMMMGFI = 0;
			}
		}
		else if (LIPNHOMGGHF.FAKHAFKOBPB != 50 && PIACKLAMABE != 0 && BPJFLJPKKJK == 0 && GAHGPNAADHF == 0)
		{
			BPJFLJPKKJK = 1;
			Debug.Log("Reinstating physical keyboard");
		}
		CENCAKDAGAK = "";
		if (PIACKLAMABE > 0)
		{
			CENCAKDAGAK = LIPNHOMGGHF.FKANHDIMMBJ[PIACKLAMABE].FFCNPGPALPD;
			if (LIPNHOMGGHF.FKANHDIMMBJ[PIACKLAMABE].BPJFLJPKKJK == 5)
			{
				CENCAKDAGAK = LIPNHOMGGHF.FKANHDIMMBJ[PIACKLAMABE].NKEDCLBOOMJ;
			}
			if (NAEEIFNFBBO.EHBPJLLJOED(CENCAKDAGAK) == ">")
			{
				CENCAKDAGAK = CENCAKDAGAK.Remove(0, 2);
				CENCAKDAGAK = CENCAKDAGAK.Remove(CENCAKDAGAK.Length - 2, 2);
			}
			GAHGPNAADHF = PIACKLAMABE;
			Debug.Log("oldText=" + CENCAKDAGAK + " from menu box " + PIACKLAMABE);
		}
		if (BPJFLJPKKJK == 0)
		{
			if (PIACKLAMABE > 0)
			{
				LIPNHOMGGHF.FKANHDIMMBJ[PIACKLAMABE].CLMDCNDEBGD = 0f;
			}
			EACLKKALJII = CENCAKDAGAK;
			LOEKCGHDMKN = 0;
			if (MIADAIECBLK == null)
			{
				MIADAIECBLK = Object.Instantiate(Resources.Load("Virtual Keyboard")) as GameObject;
				MIADAIECBLK.transform.SetParent(LIPNHOMGGHF.JPABICKOAEO.transform, worldPositionStays: false);
			}
			else
			{
				MIADAIECBLK.SetActive(value: true);
			}
			KFHEKDIFMDF = 0;
			EOHNIOFIPPC();
			KFHEKDIFMDF = 30;
			JDACLKBMGJB = 5;
			JKFEFFOLFFH = 5;
			PIEMLEPEDFN = 0;
			DJGFBFPPGBC = 1;
		}
		if (BPJFLJPKKJK == 1 && PIACKLAMABE > 0 && BDEJGJADKBI != null)
		{
			Debug.Log("Accessing input field with entryFoc=" + GAHGPNAADHF + " oldText=" + CENCAKDAGAK);
			BDEJGJADKBI.text = CENCAKDAGAK;
			BDEJGJADKBI.ActivateInputField();
			BDEJGJADKBI.Select();
		}
		if (BPJFLJPKKJK >= 2 && !TouchScreenKeyboard.visible)
		{
			Debug.Log("Showing virtual keyboard");
			IEMPCGNINNE = TouchScreenKeyboard.Open(CENCAKDAGAK, TouchScreenKeyboardType.Default, autocorrection: false, multiline: false, secure: false, alert: false, "", 30);
		}
	}

	public static void DIJBHIAAIOF()
	{
		int kFHEKDIFMDF = KFHEKDIFMDF;
		if (JDACLKBMGJB > 0)
		{
			JDACLKBMGJB--;
		}
		if (JKFEFFOLFFH > 0)
		{
			JKFEFFOLFFH--;
		}
		BJMGCKGNCHO bJMGCKGNCHO = HKJOAJOKOIJ.NAADDLFFIHG[HKJOAJOKOIJ.EMLDNFEIKCK];
		if (LIPNHOMGGHF.JAKMHECDDBI() > 0 && PIEMLEPEDFN == 0)
		{
			if (JDACLKBMGJB == 0)
			{
				KFHEKDIFMDF = EPKIMNPOPNO(bJMGCKGNCHO.IMBKMMOCBBF, bJMGCKGNCHO.PNLIFOBMMGG);
			}
			if (KFHEKDIFMDF > 0 && JKFEFFOLFFH == 0)
			{
				if (bJMGCKGNCHO.PBCGIACDENG() > 0)
				{
					APBOPEANAOM(31);
				}
				else if (bJMGCKGNCHO.IOIJFFLMBCH[2] + bJMGCKGNCHO.IOIJFFLMBCH[3] + bJMGCKGNCHO.IOIJFFLMBCH[4] != 0)
				{
					APBOPEANAOM(KFHEKDIFMDF);
				}
				if (bJMGCKGNCHO.IOIJFFLMBCH[1] != 0 || bJMGCKGNCHO.OHEIJEDGKLJ >= 1 || bJMGCKGNCHO.EMJMDDNMFFA >= 1f)
				{
					APBOPEANAOM(27);
				}
				if (bJMGCKGNCHO.PIKHNPIDIMM != 0 || bJMGCKGNCHO.DMHJOHCAIAD != 0)
				{
					APBOPEANAOM(28);
				}
				if (bJMGCKGNCHO.FHBEOIPFFDA >= 1 || bJMGCKGNCHO.PNGFDALFGLE >= 1f)
				{
					APBOPEANAOM(29);
				}
				if (bJMGCKGNCHO.DHBFOHLEFOD[1] > 0 || bJMGCKGNCHO.DHBFOHLEFOD[2] > 0)
				{
					APBOPEANAOM(30);
				}
			}
		}
		if (HKJOAJOKOIJ.EOOBMIDCKIF == 1f && PIEMLEPEDFN == 0)
		{
			KFHEKDIFMDF = 0;
			for (int i = 1; i <= CJCIHJBIEJB; i++)
			{
				if (PDKFLKJCKCH(i, HKJOAJOKOIJ.GMCCPOAIBHC, HKJOAJOKOIJ.MINFPCEENFN) > 0)
				{
					KFHEKDIFMDF = i;
				}
			}
			if (KFHEKDIFMDF > 0)
			{
				APBOPEANAOM(KFHEKDIFMDF);
			}
		}
		for (int i = 1; i <= CJCIHJBIEJB; i++)
		{
			MCDCDEBALPI.DLIDABDNHDN(GMIECGHNHBD[i], 1.1f, 1f, 0.1f, 0.01f);
			if (KFHEKDIFMDF == i)
			{
				MCDCDEBALPI.BBLJCJMDDLO(GMIECGHNHBD[i], 1f, 0.85f, 0.2f);
			}
			else
			{
				MCDCDEBALPI.BBLJCJMDDLO(GMIECGHNHBD[i], 1f, 1f, 1f);
			}
		}
		if (KFHEKDIFMDF != kFHEKDIFMDF)
		{
			CHLPMKEGJBJ.DNNPEAOCDOG(CHLPMKEGJBJ.ONLPNAANOAH, 0f, 0.5f);
		}
		if (PIEMLEPEDFN < 0)
		{
			PIEMLEPEDFN--;
		}
		if (PIEMLEPEDFN > 0)
		{
			PIEMLEPEDFN++;
		}
		if (Mathf.Abs(PIEMLEPEDFN) >= 10)
		{
			MIADAIECBLK.SetActive(value: false);
			DJGFBFPPGBC = 0;
		}
	}

	public static void EOHNIOFIPPC()
	{
		GMIECGHNHBD = new GameObject[CJCIHJBIEJB + 1];
		for (int i = 1; i <= CJCIHJBIEJB; i++)
		{
			GMIECGHNHBD[i] = MIADAIECBLK.transform.Find("Keys/Key" + i.ToString("00")).gameObject;
			if (i >= 1 && i <= 26)
			{
				if (LOEKCGHDMKN == 0)
				{
					GMIECGHNHBD[i].transform.Find("Text").GetComponent<Text>().text = HFBEEHNBOGE[i].ToLower();
				}
				else
				{
					GMIECGHNHBD[i].transform.Find("Text").GetComponent<Text>().text = HFBEEHNBOGE[i];
				}
			}
			if (i == 28)
			{
				if (LOEKCGHDMKN == 0)
				{
					GMIECGHNHBD[i].transform.Find("Text").GetComponent<Text>().text = "case";
				}
				else
				{
					GMIECGHNHBD[i].transform.Find("Text").GetComponent<Text>().text = "CASE";
				}
			}
			if (i != KFHEKDIFMDF)
			{
				GMIECGHNHBD[i].transform.localScale = new Vector3(1.1f, 1f, 1f);
			}
		}
		AHCJPBJDHOH = MIADAIECBLK.transform.Find("Preview").GetComponent<Text>();
		AHCJPBJDHOH.text = "> " + EACLKKALJII + " <";
	}

	public static int PNKDKBPGOGA(float JADDGDGNJEE, float MHEBLIIFIFH, int ADNPIGMLGEM = 0)
	{
		int result = 0;
		float num = 9999f;
		for (int i = 1; i <= CJCIHJBIEJB; i++)
		{
			float num2 = NAEEIFNFBBO.FHPCDHIGILG(JADDGDGNJEE, MHEBLIIFIFH, GMIECGHNHBD[i].transform.position.x, GMIECGHNHBD[i].transform.position.y);
			if (num2 < num && i != ADNPIGMLGEM)
			{
				result = i;
				num = num2;
			}
		}
		return result;
	}

	public static void OKDLEIMDMFO()
	{
		BDEJGJADKBI = LIPNHOMGGHF.JPABICKOAEO.transform.Find("InputField").GetComponent<InputField>();
		BDEJGJADKBI.DeactivateInputField();
		if (BPJFLJPKKJK != 1)
		{
			LIPNHOMGGHF.JPABICKOAEO.transform.Find("InputField").gameObject.SetActive(value: false);
		}
	}

	public static int EPKIMNPOPNO(float JADDGDGNJEE, float MHEBLIIFIFH)
	{
		int num = KFHEKDIFMDF;
		if (Mathf.Abs(JADDGDGNJEE) > 0.25f || Mathf.Abs(MHEBLIIFIFH) > 0.25f)
		{
			Debug.Log("Browsing with searchX=" + JADDGDGNJEE + " searchY=" + MHEBLIIFIFH);
			if (KFHEKDIFMDF == 0)
			{
				KFHEKDIFMDF = 30;
			}
			float jADDGDGNJEE = GMIECGHNHBD[KFHEKDIFMDF].transform.position.x + 64f * JADDGDGNJEE;
			float mHEBLIIFIFH = GMIECGHNHBD[KFHEKDIFMDF].transform.position.y + 64f * MHEBLIIFIFH;
			num = PNKDKBPGOGA(jADDGDGNJEE, mHEBLIIFIFH, KFHEKDIFMDF);
			if (MHEBLIIFIFH > 0f && Mathf.Abs(MHEBLIIFIFH) > Mathf.Abs(JADDGDGNJEE))
			{
				if ((KFHEKDIFMDF >= 1 && KFHEKDIFMDF <= 10) || KFHEKDIFMDF == 29 || KFHEKDIFMDF == 31)
				{
					num = KFHEKDIFMDF;
				}
				if (KFHEKDIFMDF == 28)
				{
					num = 31;
				}
			}
			if (MHEBLIIFIFH < 0f && Mathf.Abs(MHEBLIIFIFH) > Mathf.Abs(JADDGDGNJEE))
			{
				if (KFHEKDIFMDF >= 20 && KFHEKDIFMDF <= 26)
				{
					num = 27;
				}
				if (KFHEKDIFMDF == 11)
				{
					num = 28;
				}
				if (KFHEKDIFMDF == 31)
				{
					num = 28;
				}
				if (KFHEKDIFMDF == 27 || KFHEKDIFMDF == 28 || KFHEKDIFMDF == 30)
				{
					num = KFHEKDIFMDF;
				}
			}
			if (JADDGDGNJEE > 0f && Mathf.Abs(JADDGDGNJEE) > Mathf.Abs(MHEBLIIFIFH))
			{
				if (KFHEKDIFMDF == 10)
				{
					num = 29;
				}
				if (KFHEKDIFMDF == 19 || KFHEKDIFMDF == 26)
				{
					num = 30;
				}
			}
			if (JADDGDGNJEE < 0f && Mathf.Abs(JADDGDGNJEE) > Mathf.Abs(MHEBLIIFIFH))
			{
				if (KFHEKDIFMDF == 1)
				{
					num = 31;
				}
				if (KFHEKDIFMDF == 11)
				{
					num = 28;
				}
				if (KFHEKDIFMDF == 20)
				{
					num = 28;
				}
				if (KFHEKDIFMDF == 29)
				{
					num = 10;
				}
				if (KFHEKDIFMDF == 30)
				{
					num = 19;
				}
			}
		}
		if (num != KFHEKDIFMDF)
		{
			JDACLKBMGJB = 6;
		}
		return num;
	}
}

using TMPro;
using UnityEngine;
using UnityEngine.UI;

public static class PFKAPGFJKHH
{
	public static AssetBundle HGKFCNAJFAK;

	public static AssetBundle MHONLAPDCBI;

	public static int GCDLIAFEGMD;

	public static Material BEKNPDFCADC;

	public static Material KAENFJPIIEG;

	public static Material BBDEMKANECC;

	public static Material IMEKJMJFCHO;

	public static Material ENDNNJLGKMB;

	public static Color DLPCKNHKNBG = new Color(1f, 0.75f, 0.5f);

	public static Texture LCHCFDDIDJH;

	public static Texture FEILJIPIHIM;

	public static Texture[] PLIJKLLOHMH = new Texture[5];

	public static Texture[] AIBPGKPJMJN = new Texture[2];

	public static Texture[] JFPKAGKEALI = new Texture[2];

	public static Texture[] KIPJJAEHDKP = new Texture[2];

	public static Texture JGJKGEAHJAJ;

	public static Texture[] LPPHPCJDAHA = new Texture[4];

	public static Texture[] CMAFJFNHDEH = new Texture[2];

	public static Texture[] DPOPDNCDEKP = new Texture[4];

	public static Texture[] HKLALNFPCHK = new Texture[5];

	public static Texture[] HECOGFCLLHO = new Texture[7];

	public static Texture[] JJLEHFLPHFP = new Texture[6];

	public static Texture[] OKILOKPEKJC = new Texture[4];

	public static Texture[] FCANEJCJDEO = new Texture[19];

	public static Texture[] JEHFBFBEIJP = new Texture[10];

	public static Texture[] PLBHGOMLDDE = new Texture[12];

	public static Material[] OAAOONFNNBI = new Material[12];

	public static Texture[] BLPBAIJJCAL = new Texture[3];

	public static Texture[] CAGDGBCFMIF = new Texture[3];

	public static Texture[] BECFAPGOMGO = new Texture[7];

	public static Material[] LILJCAEGEIP = new Material[7];

	public static int KCHBKLJOOCH = 9;

	public static Texture[] COOPLGBNCLF = new Texture[KCHBKLJOOCH + 1];

	public static Material GEAANOJNFJD;

	public static Material DPBJPCOKLCC;

	public static int EFEBBMDJMEE = 33;

	public static int IKBHGAKKJMM;

	public static int[] ONGGFJMFJDP = new int[40];

	public static int[] BFEEOEOEFPG = new int[40];

	public static int[] HJHFIPCDPBD = new int[40];

	public static int GFKAKKGLBOI;

	public static int DAKBNPKLNGC;

	public static int MHOGCFLJEFN;

	public static int NLHJDAEKLAB;

	public static int BKMPEAALEEM;

	public static int ABKAOIHDJPA;

	public static int[] FOKAFJLHDOD = new int[40];

	public static GameObject AGLGNEHPEDN;

	public static GameObject JFPBJDOBFAN;

	public static GameObject[] MMONDGGIMFP;

	public static GameObject[] CAIDPPHHHMP;

	public static Text[] HFEPEOJLMCN;

	public static float[] ANBOFIFKLFC = new float[4];

	public static Color IANDKCPBGIF;

	public static GameObject LMJPBJFLHJN;

	public static GameObject CEBADICNPNG;

	public static int JFBMPJEABFE = 1;

	public static void JOCKDEPMAIE(Material AFFJPPCGHLN, Color OBFDKFIDMIL)
	{
		float r = OBFDKFIDMIL.r;
		float g = OBFDKFIDMIL.g;
		float b = OBFDKFIDMIL.b;
		AFFJPPCGHLN.color = new Color(r, g, b);
		BKJOABHPHDM(AFFJPPCGHLN, r, g, b);
	}

	public static void NPNMPPCACLE()
	{
		MMONDGGIMFP = new GameObject[7];
		CAIDPPHHHMP = new GameObject[4];
		HFEPEOJLMCN = new Text[4];
		MMONDGGIMFP[0] = GameObject.Find("Palette");
		if (NAEEIFNFBBO.DOFPCPKMACA < 1f)
		{
			MMONDGGIMFP[0].transform.localScale *= NAEEIFNFBBO.DOFPCPKMACA;
		}
		MMONDGGIMFP[0].transform.localPosition = new Vector3(MMONDGGIMFP[0].transform.localPosition.x, MMONDGGIMFP[0].transform.localPosition.y * NAEEIFNFBBO.DOFPCPKMACA, 1f);
		MMONDGGIMFP[1] = MMONDGGIMFP[0].transform.Find("Red").gameObject;
		MMONDGGIMFP[2] = MMONDGGIMFP[0].transform.Find("Green").gameObject;
		MMONDGGIMFP[3] = MMONDGGIMFP[0].transform.Find("Blue").gameObject;
		for (int i = 1; i <= 3; i++)
		{
			CAIDPPHHHMP[i] = MMONDGGIMFP[i].transform.Find("Prompts").gameObject;
			CAIDPPHHHMP[i].SetActive(value: false);
			MMONDGGIMFP[i + 3] = MMONDGGIMFP[i].transform.Find("Value").gameObject;
			HFEPEOJLMCN[i] = MMONDGGIMFP[i + 3].GetComponent<Text>();
		}
		IANDKCPBGIF = new Color(1f, 1f, 1f);
		LMJPBJFLHJN = MMONDGGIMFP[0].transform.Find("Copy").gameObject;
		CEBADICNPNG = MMONDGGIMFP[0].transform.Find("Paste").gameObject;
		if (LIPNHOMGGHF.JAKMHECDDBI() == 0 || NAEEIFNFBBO.JAGLANAHLMB == 0)
		{
			LMJPBJFLHJN.transform.Find("Prompt").gameObject.SetActive(value: false);
			CEBADICNPNG.transform.Find("Prompt").gameObject.SetActive(value: false);
		}
	}

	public static void BKJOABHPHDM(Material AFFJPPCGHLN, float JBPLOCEGELF, float AIGLNKFAPHK, float GKKNIDCKBFD)
	{
		JBPLOCEGELF -= 1f;
		AIGLNKFAPHK -= 1f;
		GKKNIDCKBFD -= 1f;
		if (JBPLOCEGELF < 0f)
		{
			JBPLOCEGELF = 0f;
		}
		if (AIGLNKFAPHK < 0f)
		{
			AIGLNKFAPHK = 0f;
		}
		if (GKKNIDCKBFD < 0f)
		{
			GKKNIDCKBFD = 0f;
		}
		AFFJPPCGHLN.SetColor("_EmissionColor", new Color(JBPLOCEGELF, AIGLNKFAPHK, GKKNIDCKBFD));
	}

	public static void DLJJHDHDKGC(int GOOKPABIPBC)
	{
		BJMGCKGNCHO bJMGCKGNCHO = HKJOAJOKOIJ.NAADDLFFIHG[HKJOAJOKOIJ.EMLDNFEIKCK];
		float num = MMONDGGIMFP[0].transform.localScale.x * NAEEIFNFBBO.IADPBBEPJKF;
		float num2 = MMONDGGIMFP[0].transform.localScale.y * NAEEIFNFBBO.PNHIGOBEEBB;
		float[] array = new float[4];
		for (int i = 1; i <= 3; i++)
		{
			array[i] = ANBOFIFKLFC[i];
		}
		if (LMJPBJFLHJN.activeSelf && CEBADICNPNG.activeSelf && MOIHOCAMOOE.DJGFBFPPGBC == 0)
		{
			int num3 = 0;
			int num4 = 0;
			LMJPBJFLHJN.transform.localScale = new Vector3(0.4f, 0.4f, 1f);
			CEBADICNPNG.transform.localScale = new Vector3(0.4f, 0.4f, 1f);
			if (LIPNHOMGGHF.JAKMHECDDBI() > 0)
			{
				if ((bJMGCKGNCHO.DHBFOHLEFOD[1] > 0 || bJMGCKGNCHO.PNGFDALFGLE >= 1f) && HKJOAJOKOIJ.LMADDGDMBGB == 0f)
				{
					num3 = 1;
				}
				if ((bJMGCKGNCHO.DHBFOHLEFOD[2] > 0 || bJMGCKGNCHO.EMJMDDNMFFA >= 1f) && HKJOAJOKOIJ.LMADDGDMBGB == 0f)
				{
					num4 = 1;
				}
			}
			if (HKJOAJOKOIJ.EOOBMIDCKIF > 0f && HKJOAJOKOIJ.LMADDGDMBGB == 0f)
			{
				float f = HKJOAJOKOIJ.GMCCPOAIBHC - LMJPBJFLHJN.transform.position.x;
				float f2 = HKJOAJOKOIJ.MINFPCEENFN - LMJPBJFLHJN.transform.position.y;
				if (Mathf.Abs(f) <= 38f * num && Mathf.Abs(f2) <= 24f * num2)
				{
					num3 = 1;
				}
				f = HKJOAJOKOIJ.GMCCPOAIBHC - CEBADICNPNG.transform.position.x;
				f2 = HKJOAJOKOIJ.MINFPCEENFN - CEBADICNPNG.transform.position.y;
				if (Mathf.Abs(f) <= 38f * num && Mathf.Abs(f2) <= 24f * num2)
				{
					num4 = 1;
				}
			}
			if (num3 > 0)
			{
				CHLPMKEGJBJ.DNNPEAOCDOG(CHLPMKEGJBJ.DOIEFBGOCPA);
				HKJOAJOKOIJ.LMADDGDMBGB = 15f;
				IANDKCPBGIF = new Color(ANBOFIFKLFC[1], ANBOFIFKLFC[2], ANBOFIFKLFC[3]);
				MCDCDEBALPI.BBLJCJMDDLO(CEBADICNPNG, IANDKCPBGIF.r, IANDKCPBGIF.g, IANDKCPBGIF.b);
				LMJPBJFLHJN.transform.localScale = new Vector3(0.45f, 0.45f, 1f);
			}
			if (num4 > 0)
			{
				if (HOMMPBNDENO(GOOKPABIPBC, LIPNHOMGGHF.ODNKDLGIBCI) == 0)
				{
					CHLPMKEGJBJ.DNNPEAOCDOG(CHLPMKEGJBJ.DOIEFBGOCPA);
					HKJOAJOKOIJ.LMADDGDMBGB = 15f;
					ANBOFIFKLFC[1] = IANDKCPBGIF.r;
					ANBOFIFKLFC[2] = IANDKCPBGIF.g;
					ANBOFIFKLFC[3] = IANDKCPBGIF.b;
					CEBADICNPNG.transform.localScale = new Vector3(0.45f, 0.45f, 1f);
				}
				else
				{
					LIPNHOMGGHF.PCAIBGPDOFI();
				}
			}
		}
		for (int j = 1; j <= 3; j++)
		{
			MMONDGGIMFP[j].transform.localScale = new Vector3(0.98f, 0.98f, 0.98f);
			CAIDPPHHHMP[j].SetActive(value: false);
			HFEPEOJLMCN[j].color = new Color(1f, 1f, 1f);
			if (HOMMPBNDENO(GOOKPABIPBC, LIPNHOMGGHF.ODNKDLGIBCI) == 0 && MOIHOCAMOOE.DJGFBFPPGBC == 0)
			{
				if (LIPNHOMGGHF.JAKMHECDDBI() > 0 && LIPNHOMGGHF.NNMDEFLLNBF == LIPNHOMGGHF.HOAOLPGEBKJ + j)
				{
					MMONDGGIMFP[j].transform.localScale = new Vector3(1.02f, 1.02f, 1.02f);
					if (NAEEIFNFBBO.JAGLANAHLMB > 0)
					{
						CAIDPPHHHMP[j].SetActive(value: true);
					}
					HFEPEOJLMCN[j].color = new Color(1f, 0.9f, 0.1f);
					float num5 = (LIPNHOMGGHF.HPHPNJIGCDC = HKJOAJOKOIJ.OKONCBHAPBF(HKJOAJOKOIJ.NAADDLFFIHG[HKJOAJOKOIJ.EMLDNFEIKCK]));
					if (num5 != 0f)
					{
						float num6 = 10f * (1f - LIPNHOMGGHF.EODCNMAEOGE);
						if (HKJOAJOKOIJ.LMADDGDMBGB > num6)
						{
							HKJOAJOKOIJ.LMADDGDMBGB = num6;
						}
						if (HKJOAJOKOIJ.LMADDGDMBGB == 0f)
						{
							if (num5 > 0f)
							{
								ANBOFIFKLFC[j] += 0.05f;
							}
							else
							{
								ANBOFIFKLFC[j] -= 0.05f;
							}
							ANBOFIFKLFC[j] = Mathf.Round(ANBOFIFKLFC[j] * 20f);
							ANBOFIFKLFC[j] /= 20f;
							HKJOAJOKOIJ.LMADDGDMBGB = num6;
							Debug.Log("Keytim=" + HKJOAJOKOIJ.LMADDGDMBGB + " from accel=" + LIPNHOMGGHF.EODCNMAEOGE);
						}
					}
				}
				if (HKJOAJOKOIJ.EOOBMIDCKIF > 0f)
				{
					float f = HKJOAJOKOIJ.GMCCPOAIBHC - MMONDGGIMFP[j].transform.position.x;
					float f2 = HKJOAJOKOIJ.MINFPCEENFN - MMONDGGIMFP[j].transform.position.y;
					Debug.Log("Slider distanceY=" + f2 + " at scaleY=" + num2);
					if (Mathf.Abs(f) < 165f * num && Mathf.Abs(f2) <= 26f * num2)
					{
						MMONDGGIMFP[j].transform.localScale = new Vector3(1.02f, 1.02f, 1.02f);
						HFEPEOJLMCN[j].color = new Color(1f, 0.9f, 0.1f);
						ANBOFIFKLFC[j] = (f + 150f * num) / (150f * num);
						ANBOFIFKLFC[j] = Mathf.Round(ANBOFIFKLFC[j] * 20f);
						ANBOFIFKLFC[j] /= 20f;
					}
				}
				if (LIPNHOMGGHF.NNMDEFLLNBF > LIPNHOMGGHF.HOAOLPGEBKJ)
				{
					if (Input.GetKey(KeyCode.Delete) || Input.GetKey(KeyCode.Backspace))
					{
						ANBOFIFKLFC[j] = 1f;
					}
					if (HKJOAJOKOIJ.NAADDLFFIHG[HKJOAJOKOIJ.EMLDNFEIKCK].PIKHNPIDIMM > 0 && HKJOAJOKOIJ.NAADDLFFIHG[HKJOAJOKOIJ.EMLDNFEIKCK].DMHJOHCAIAD > 0)
					{
						ANBOFIFKLFC[j] = 1f;
					}
				}
			}
			if (ANBOFIFKLFC[j] < 0f)
			{
				ANBOFIFKLFC[j] = 0f;
			}
			if (ANBOFIFKLFC[j] > 2f)
			{
				ANBOFIFKLFC[j] = 2f;
			}
			MMONDGGIMFP[3 + j].transform.localPosition = new Vector3((ANBOFIFKLFC[j] - 1f) * 150f, 0f, 0f);
			HFEPEOJLMCN[j].text = Mathf.RoundToInt(ANBOFIFKLFC[j] * 100f) + "%";
		}
		MCDCDEBALPI.BBLJCJMDDLO(LMJPBJFLHJN, ANBOFIFKLFC[1], ANBOFIFKLFC[2], ANBOFIFKLFC[3]);
		if (ANBOFIFKLFC[1] != array[1] || ANBOFIFKLFC[2] != array[2] || ANBOFIFKLFC[3] != array[3])
		{
			if (HKJOAJOKOIJ.EOOBMIDCKIF == 0f)
			{
				CHLPMKEGJBJ.DNNPEAOCDOG(CHLPMKEGJBJ.ONLPNAANOAH, 0f, 0.5f);
			}
			if (HKJOAJOKOIJ.EOOBMIDCKIF > 0f && HKJOAJOKOIJ.LMADDGDMBGB == 0f)
			{
				CHLPMKEGJBJ.DNNPEAOCDOG(CHLPMKEGJBJ.ONLPNAANOAH, 0f, 0.5f);
				HKJOAJOKOIJ.LMADDGDMBGB = 5f;
			}
			if (LIPNHOMGGHF.FAKHAFKOBPB == 14 || LIPNHOMGGHF.FAKHAFKOBPB == 15)
			{
				BKHHLGCEFGF(null, LIPNHOMGGHF.ODNKDLGIBCI);
			}
			else
			{
				BKHHLGCEFGF(NJBJIIIACEP.OAAMGFLINOB[1], LIPNHOMGGHF.ODNKDLGIBCI);
			}
		}
	}

	public static void DCHOONCENIP(Material AFFJPPCGHLN, float JBPLOCEGELF, float AIGLNKFAPHK, float GKKNIDCKBFD)
	{
		AFFJPPCGHLN.color = new Color(JBPLOCEGELF, AIGLNKFAPHK, GKKNIDCKBFD);
		BKJOABHPHDM(AFFJPPCGHLN, JBPLOCEGELF, AIGLNKFAPHK, GKKNIDCKBFD);
	}

	public static void LHCPFLNOCNC()
	{
		Debug.Log("Loading textures");
		if (NAEEIFNFBBO.ALGNLFLPMHI >= 0 && HGKFCNAJFAK == null)
		{
			HGKFCNAJFAK = NAEEIFNFBBO.ACINOAKBAPB("costumes");
		}
		if (BEKNPDFCADC == null)
		{
			AGCFEHIGNIE();
		}
		LCHCFDDIDJH = Resources.Load("Materials/Blank") as Texture;
		FEILJIPIHIM = Resources.Load("Materials/Black") as Texture;
		for (GCDLIAFEGMD = 0; GCDLIAFEGMD <= 4; GCDLIAFEGMD++)
		{
			PLIJKLLOHMH[GCDLIAFEGMD] = NAEEIFNFBBO.JFHPHDKKECG("Costumes/Faces/Expressions", "mouth" + GCDLIAFEGMD.ToString("00")) as Texture;
		}
		AIBPGKPJMJN[0] = NAEEIFNFBBO.JFHPHDKKECG("Costumes/Faces/Expressions", "eyelids") as Texture;
		AIBPGKPJMJN[1] = NAEEIFNFBBO.JFHPHDKKECG("Costumes/Faces/Expressions", "eyelashes") as Texture;
		AGLGNEHPEDN = Resources.Load<GameObject>("Human_Prefab");
		JFPBJDOBFAN = Resources.Load<GameObject>("Particles/Shadow");
		JFPKAGKEALI[0] = NAEEIFNFBBO.JFHPHDKKECG("Costumes/Necks", "neck_male") as Texture;
		JFPKAGKEALI[1] = NAEEIFNFBBO.JFHPHDKKECG("Costumes/Necks", "neck_female") as Texture;
		KIPJJAEHDKP[0] = NAEEIFNFBBO.JFHPHDKKECG("Costumes/Hands", "hand") as Texture;
		KIPJJAEHDKP[1] = NAEEIFNFBBO.JFHPHDKKECG("Costumes/Hands", "hand_female") as Texture;
		JGJKGEAHJAJ = NAEEIFNFBBO.JFHPHDKKECG("Costumes/Legs/Footwear", "foot") as Texture;
		LPPHPCJDAHA[0] = NAEEIFNFBBO.JFHPHDKKECG("Costumes/Hair", "length_dark") as Texture;
		LPPHPCJDAHA[1] = NAEEIFNFBBO.JFHPHDKKECG("Costumes/Hair", "length_light") as Texture;
		LPPHPCJDAHA[2] = NAEEIFNFBBO.JFHPHDKKECG("Costumes/Hair", "hair_alpha04") as Texture;
		LPPHPCJDAHA[3] = NAEEIFNFBBO.JFHPHDKKECG("Costumes/Hair", "hair_alpha03") as Texture;
		CMAFJFNHDEH[0] = NAEEIFNFBBO.JFHPHDKKECG("Costumes/Hair", "ponytail_dark") as Texture;
		CMAFJFNHDEH[1] = NAEEIFNFBBO.JFHPHDKKECG("Costumes/Hair", "ponytail_light") as Texture;
		DPOPDNCDEKP[0] = FEILJIPIHIM;
		for (GCDLIAFEGMD = 1; GCDLIAFEGMD <= 3; GCDLIAFEGMD++)
		{
			DPOPDNCDEKP[GCDLIAFEGMD] = NAEEIFNFBBO.JFHPHDKKECG("Costumes/Scars", "scar_face" + GCDLIAFEGMD.ToString("00")) as Texture;
		}
		HKLALNFPCHK[0] = FEILJIPIHIM;
		for (GCDLIAFEGMD = 1; GCDLIAFEGMD <= 4; GCDLIAFEGMD++)
		{
			HKLALNFPCHK[GCDLIAFEGMD] = NAEEIFNFBBO.JFHPHDKKECG("Costumes/Scars", "scar_neck" + GCDLIAFEGMD.ToString("00")) as Texture;
		}
		HECOGFCLLHO[0] = FEILJIPIHIM;
		for (GCDLIAFEGMD = 1; GCDLIAFEGMD <= 6; GCDLIAFEGMD++)
		{
			HECOGFCLLHO[GCDLIAFEGMD] = NAEEIFNFBBO.JFHPHDKKECG("Costumes/Scars", "scar_body" + GCDLIAFEGMD.ToString("00")) as Texture;
		}
		JJLEHFLPHFP[0] = FEILJIPIHIM;
		for (GCDLIAFEGMD = 1; GCDLIAFEGMD <= 5; GCDLIAFEGMD++)
		{
			JJLEHFLPHFP[GCDLIAFEGMD] = NAEEIFNFBBO.JFHPHDKKECG("Costumes/Scars", "scar_arm" + GCDLIAFEGMD.ToString("00")) as Texture;
		}
		OKILOKPEKJC[0] = FEILJIPIHIM;
		for (GCDLIAFEGMD = 1; GCDLIAFEGMD <= 3; GCDLIAFEGMD++)
		{
			OKILOKPEKJC[GCDLIAFEGMD] = NAEEIFNFBBO.JFHPHDKKECG("Costumes/Scars", "scar_hand" + GCDLIAFEGMD.ToString("00")) as Texture;
		}
		FCANEJCJDEO[0] = FEILJIPIHIM;
		for (GCDLIAFEGMD = 1; GCDLIAFEGMD <= 18; GCDLIAFEGMD++)
		{
			FCANEJCJDEO[GCDLIAFEGMD] = NAEEIFNFBBO.JFHPHDKKECG("Costumes/Scars", "scar_legs" + GCDLIAFEGMD.ToString("00")) as Texture;
		}
	}

	public static void ALICPBNMAPD(GameObject PCNHIIPBNEK)
	{
		Renderer[] componentsInChildren = PCNHIIPBNEK.GetComponentsInChildren<Renderer>();
		for (int i = 0; i < componentsInChildren.Length; i++)
		{
			Material[] sharedMaterials = componentsInChildren[i].sharedMaterials;
			string[] array = new string[sharedMaterials.Length];
			for (int j = 0; j < sharedMaterials.Length; j++)
			{
				array[j] = sharedMaterials[j].shader.name;
				Debug.Log("Shader name = " + array[j]);
			}
			for (int k = 0; k < sharedMaterials.Length; k++)
			{
				sharedMaterials[k].shader = Shader.Find(array[k]);
			}
		}
	}

	public static void DHBKDENEHOD(Material AFFJPPCGHLN, float NEDOPLHMBNC)
	{
		AFFJPPCGHLN.color = new Color(AFFJPPCGHLN.color.r, AFFJPPCGHLN.color.g, AFFJPPCGHLN.color.b, NEDOPLHMBNC);
	}

	public static int HOMMPBNDENO(int GOOKPABIPBC, int IKBHGAKKJMM)
	{
		int result = 0;
		if (GOOKPABIPBC > 0 && IKBHGAKKJMM > 0 && NAEEIFNFBBO.CBMHGKFFHJE > 0 && LIPNHOMGGHF.BCKLOCJPIMD != 3)
		{
			Character character = Characters.c[GOOKPABIPBC];
			if (IKBHGAKKJMM >= 17 && IKBHGAKKJMM <= 20)
			{
				if (character.agreement == 2)
				{
					result = character.agreement;
				}
			}
			else if (character.agreement == 1)
			{
				result = character.agreement;
			}
			if (character.agreement == 99)
			{
				result = character.agreement;
			}
		}
		return result;
	}

	public static void PNKNBNBFCFC()
	{
		BFEEOEOEFPG[1] = 46;
		HJHFIPCDPBD[1] = 17;
		ONGGFJMFJDP[1] = 4;
		BFEEOEOEFPG[2] = 60;
		HJHFIPCDPBD[2] = 25;
		DAKBNPKLNGC = 19;
		ONGGFJMFJDP[2] = 1;
		GFKAKKGLBOI = 35;
		BFEEOEOEFPG[3] = 81;
		HJHFIPCDPBD[3] = 0;
		ONGGFJMFJDP[3] = 14;
		for (IKBHGAKKJMM = 4; IKBHGAKKJMM <= 7; IKBHGAKKJMM++)
		{
			BFEEOEOEFPG[IKBHGAKKJMM] = BFEEOEOEFPG[1];
			HJHFIPCDPBD[IKBHGAKKJMM] = HJHFIPCDPBD[1];
			ONGGFJMFJDP[IKBHGAKKJMM] = 0;
		}
		for (IKBHGAKKJMM = 8; IKBHGAKKJMM <= 12; IKBHGAKKJMM++)
		{
			if (IKBHGAKKJMM != 10)
			{
				BFEEOEOEFPG[IKBHGAKKJMM] = 24;
				HJHFIPCDPBD[IKBHGAKKJMM] = 12;
				ONGGFJMFJDP[IKBHGAKKJMM] = 1;
			}
		}
		BFEEOEOEFPG[10] = 14;
		HJHFIPCDPBD[10] = 1;
		ONGGFJMFJDP[10] = 0;
		BFEEOEOEFPG[13] = BFEEOEOEFPG[10];
		HJHFIPCDPBD[13] = HJHFIPCDPBD[10];
		ONGGFJMFJDP[13] = ONGGFJMFJDP[10];
		ABKAOIHDJPA = 3;
		BFEEOEOEFPG[14] = 29;
		HJHFIPCDPBD[14] = 0;
		ONGGFJMFJDP[14] = 0;
		BFEEOEOEFPG[15] = BFEEOEOEFPG[14];
		HJHFIPCDPBD[15] = HJHFIPCDPBD[14];
		ONGGFJMFJDP[15] = ONGGFJMFJDP[14];
		BFEEOEOEFPG[16] = 9;
		HJHFIPCDPBD[16] = 1;
		ONGGFJMFJDP[16] = 0;
		MHOGCFLJEFN = 5;
		BFEEOEOEFPG[17] = 12;
		HJHFIPCDPBD[17] = 100;
		ONGGFJMFJDP[17] = 20;
		NLHJDAEKLAB = 4;
		BFEEOEOEFPG[18] = 2;
		HJHFIPCDPBD[18] = 0;
		ONGGFJMFJDP[18] = 8;
		BFEEOEOEFPG[19] = 18;
		BFEEOEOEFPG[20] = 21;
		BFEEOEOEFPG[21] = 43;
		BFEEOEOEFPG[22] = BFEEOEOEFPG[21];
		BFEEOEOEFPG[23] = 116;
		BFEEOEOEFPG[24] = BFEEOEOEFPG[23];
		BKMPEAALEEM = 15;
		BFEEOEOEFPG[25] = 57;
		BFEEOEOEFPG[26] = BFEEOEOEFPG[25];
		BFEEOEOEFPG[27] = 17;
		ONGGFJMFJDP[28] = 54;
		BFEEOEOEFPG[29] = 30;
		BFEEOEOEFPG[30] = 22;
		ONGGFJMFJDP[31] = ONGGFJMFJDP[28];
		BFEEOEOEFPG[32] = BFEEOEOEFPG[29];
		BFEEOEOEFPG[33] = BFEEOEOEFPG[30];
	}

	public static void BKHHLGCEFGF(DFOGOCNBECG OAAMGFLINOB, int ODNKDLGIBCI)
	{
		if (OAAMGFLINOB != null)
		{
			OAAMGFLINOB.OEGJEBDBGJA.r[ODNKDLGIBCI] = ANBOFIFKLFC[1];
			OAAMGFLINOB.OEGJEBDBGJA.g[ODNKDLGIBCI] = ANBOFIFKLFC[2];
			OAAMGFLINOB.OEGJEBDBGJA.b[ODNKDLGIBCI] = ANBOFIFKLFC[3];
			FOKAFJLHDOD[ODNKDLGIBCI] = -2;
			switch (ODNKDLGIBCI)
			{
			case 1:
			case 25:
			case 26:
			case 27:
				FOKAFJLHDOD[ODNKDLGIBCI] = -1;
				FOKAFJLHDOD[1] = -3;
				break;
			}
			if (ODNKDLGIBCI == 14 && OAAMGFLINOB.OEGJEBDBGJA.shape[14] == 0)
			{
				FOKAFJLHDOD[ODNKDLGIBCI] = -1;
				FOKAFJLHDOD[1] = -3;
			}
			if (ODNKDLGIBCI == 14 && OAAMGFLINOB.OEGJEBDBGJA.shape[14] > 0)
			{
				FOKAFJLHDOD[ODNKDLGIBCI] = -1;
				FOKAFJLHDOD[14] = -3;
			}
			switch (ODNKDLGIBCI)
			{
			case 8:
			case 29:
			case 30:
				OAAMGFLINOB.OEGJEBDBGJA.IKJJFBMJAFA(OAAMGFLINOB.OEGJEBDBGJA, ODNKDLGIBCI, ODNKDLGIBCI + 3);
				FOKAFJLHDOD[ODNKDLGIBCI] = -1;
				FOKAFJLHDOD[8] = -3;
				OAAMGFLINOB.OEGJEBDBGJA.OMKMGGNDLNO();
				break;
			}
			if (ODNKDLGIBCI == 10)
			{
				FOKAFJLHDOD[10] = -3;
				OAAMGFLINOB.OEGJEBDBGJA.JIIFJIOKOON(OAAMGFLINOB.OEGJEBDBGJA, ODNKDLGIBCI, ODNKDLGIBCI + 3);
			}
			switch (ODNKDLGIBCI)
			{
			case 11:
			case 32:
			case 33:
				FOKAFJLHDOD[ODNKDLGIBCI] = -1;
				FOKAFJLHDOD[11] = -3;
				break;
			}
			if (ODNKDLGIBCI == 13)
			{
				FOKAFJLHDOD[13] = -3;
			}
			if (ODNKDLGIBCI == 17)
			{
				OAAMGFLINOB.OEGJEBDBGJA.IKJJFBMJAFA(OAAMGFLINOB.OEGJEBDBGJA, ODNKDLGIBCI, 18);
				FOKAFJLHDOD[18] = -2;
				OAAMGFLINOB.OEGJEBDBGJA.IKJJFBMJAFA(OAAMGFLINOB.OEGJEBDBGJA, ODNKDLGIBCI, 19);
				FOKAFJLHDOD[19] = -2;
				if (OAAMGFLINOB.OEGJEBDBGJA.CEOMGCPKGHD() == 0)
				{
					OAAMGFLINOB.OEGJEBDBGJA.r[19] *= 0.5f;
					OAAMGFLINOB.OEGJEBDBGJA.g[19] *= 0.5f;
					OAAMGFLINOB.OEGJEBDBGJA.b[19] *= 0.5f;
				}
			}
			if (ODNKDLGIBCI == 3)
			{
				OAAMGFLINOB.KJFPMMCBFPA();
			}
			if (OAAMGFLINOB.OEGJEBDBGJA.IEKNFILBIOD(ODNKDLGIBCI) > 0)
			{
				for (int i = 1; i <= Characters.no_costumes; i++)
				{
					if (i == OAAMGFLINOB.OEGJEBDBGJA.id)
					{
						continue;
					}
					for (IKBHGAKKJMM = 1; IKBHGAKKJMM <= EFEBBMDJMEE; IKBHGAKKJMM++)
					{
						if (OAAMGFLINOB.OEGJEBDBGJA.IEKNFILBIOD(IKBHGAKKJMM) > 0)
						{
							OAAMGFLINOB.EMDMDLNJFKP.costume[i].IKJJFBMJAFA(OAAMGFLINOB.OEGJEBDBGJA, IKBHGAKKJMM, IKBHGAKKJMM);
						}
					}
				}
			}
		}
		if (LIPNHOMGGHF.FAKHAFKOBPB == 14 && OAAMGFLINOB == null && ODNKDLGIBCI >= 1 && ODNKDLGIBCI <= 5)
		{
			World.ringColourR[ODNKDLGIBCI] = ANBOFIFKLFC[1];
			World.ringColourG[ODNKDLGIBCI] = ANBOFIFKLFC[2];
			World.ringColourB[ODNKDLGIBCI] = ANBOFIFKLFC[3];
			World.EJEOJKPCNCJ(-ODNKDLGIBCI);
		}
		if (LIPNHOMGGHF.FAKHAFKOBPB == 15)
		{
			Roster roster = Characters.fedData[Characters.fed];
			if (ODNKDLGIBCI > 0)
			{
				roster.beltR[ODNKDLGIBCI] = ANBOFIFKLFC[1];
				roster.beltG[ODNKDLGIBCI] = ANBOFIFKLFC[2];
				roster.beltB[ODNKDLGIBCI] = ANBOFIFKLFC[3];
				MCDCDEBALPI.BBLJCJMDDLO(LIPNHOMGGHF.FKANHDIMMBJ[5 + ODNKDLGIBCI].JGHBIPNIHBK.transform.Find("Belt").gameObject, roster.beltR[ODNKDLGIBCI], roster.beltG[ODNKDLGIBCI], roster.beltB[ODNKDLGIBCI]);
			}
			else
			{
				roster.colourR = ANBOFIFKLFC[1];
				roster.colourG = ANBOFIFKLFC[2];
				roster.colourB = ANBOFIFKLFC[3];
				Characters.BGGLAOEGEAH(Characters.fed, 0);
			}
		}
	}

	public static void KOEGCIGBHBG(GameObject PCNHIIPBNEK, int BPJFLJPKKJK)
	{
		int num = Mathf.Abs(BPJFLJPKKJK);
		int num2 = 0;
		if (num > 10 && num < 20)
		{
			num2 = 1;
			num -= 10;
		}
		if (num > 20 && num < 30)
		{
			num2 = 2;
			num -= 20;
		}
		if (num > 30 && num < 40)
		{
			num2 = 3;
			num -= 30;
		}
		if (num > 40 && num < 50)
		{
			num2 = 4;
			num -= 40;
		}
		if (num > 50 && num < 60)
		{
			num2 = 5;
			num -= 50;
		}
		if (num > 60 && num < 70)
		{
			num2 = 6;
			num -= 60;
		}
		if (num > 70 && num < 80)
		{
			num2 = 7;
			num -= 70;
		}
		if (num > 80 && num < 90)
		{
			num2 = 8;
			num -= 80;
		}
		if (num > 90 && num < 100)
		{
			num2 = 9;
			num -= 90;
		}
		if (num >= 1 && num <= 4)
		{
			float num3 = 0f;
			float num4 = 0f;
			float num5 = 0f;
			if (num2 >= 0 && num2 <= Characters.no_feds)
			{
				Roster obj = Characters.fedData[num2];
				num3 = obj.beltR[num];
				num4 = obj.beltG[num];
				num5 = obj.beltB[num];
			}
			Texture obj2 = NAEEIFNFBBO.JFHPHDKKECG("World/Belts", "Fed" + num2.ToString("00") + "_Texture" + num.ToString("00")) as Texture;
			Material[] array = new Material[2];
			int num6 = 0;
			array[num6] = new Material(BEKNPDFCADC);
			if (num3 > 0.2f || num4 > 0.2f || num5 > 0.2f)
			{
				array[num6].SetTexture("_MainTex", NAEEIFNFBBO.JFHPHDKKECG("World/Belts", "Belt_Base_Light") as Texture);
				DCHOONCENIP(array[num6], num3, num4, num5);
			}
			else
			{
				array[num6].SetTexture("_MainTex", NAEEIFNFBBO.JFHPHDKKECG("World/Belts", "Belt_Base_Dark") as Texture);
			}
			array[num6].SetFloat("_Glossiness", 0.75f);
			num6 = 1;
			array[num6] = new Material(KAENFJPIIEG);
			Texture texture = obj2;
			if (texture == null)
			{
				texture = NAEEIFNFBBO.JFHPHDKKECG("World/Belts", "Fed01_Texture" + num.ToString("00")) as Texture;
			}
			array[num6].SetTexture("_MainTex", texture);
			array[num6].SetFloat("_Glossiness", 0.75f);
			PCNHIIPBNEK.GetComponent<Renderer>().materials = array;
		}
	}

	public static void BMLILOJOGFO(Transform HFDOJOOGECF, string GBMMFBKPPGO)
	{
		if (HFDOJOOGECF != null)
		{
			HFDOJOOGECF.GetComponent<TextMeshProUGUI>().text = GBMMFBKPPGO;
		}
	}

	public static string EPABADLMFDO(int IBHGLBNHIPH)
	{
		string result = "Head Shape " + IBHGLBNHIPH;
		if (IBHGLBNHIPH == 1)
		{
			result = "Feminine";
		}
		if (IBHGLBNHIPH == 2)
		{
			result = "Slim";
		}
		if (IBHGLBNHIPH == 3)
		{
			result = "Normal";
		}
		if (IBHGLBNHIPH == 4)
		{
			result = "Chubby";
		}
		if (IBHGLBNHIPH == 5)
		{
			result = "Fat";
		}
		if (IBHGLBNHIPH == 6)
		{
			result = "Big Jaw";
		}
		if (IBHGLBNHIPH == 7)
		{
			result = "Giant";
		}
		if (IBHGLBNHIPH == 8)
		{
			result = "Thug";
		}
		if (IBHGLBNHIPH == 9)
		{
			result = "Squashed";
		}
		if (IBHGLBNHIPH == 10)
		{
			result = "Wide";
		}
		if (IBHGLBNHIPH == 11)
		{
			result = "Narrow";
		}
		if (IBHGLBNHIPH == 12)
		{
			result = "Big Nose";
		}
		if (IBHGLBNHIPH == 13)
		{
			result = "Big Nose & Jaw";
		}
		if (IBHGLBNHIPH == 14)
		{
			result = "Hairy";
		}
		return result;
	}

	public static void AGCFEHIGNIE()
	{
		BEKNPDFCADC = Resources.Load("Materials/Solid Template") as Material;
		KAENFJPIIEG = Resources.Load("Materials/Cutout Template") as Material;
		BBDEMKANECC = Resources.Load("Materials/Transparent Template") as Material;
		IMEKJMJFCHO = Resources.Load("Materials/Fade Template") as Material;
		ENDNNJLGKMB = Resources.Load("Materials/Fade Cutout Template") as Material;
		GEAANOJNFJD = Resources.Load("Particles/Smashed Window") as Material;
		DPBJPCOKLCC = Resources.Load("Particles/Smashed Glass") as Material;
	}

	public static void HKJHJGIJPAN(DFOGOCNBECG OAAMGFLINOB)
	{
		for (IKBHGAKKJMM = 1; IKBHGAKKJMM <= EFEBBMDJMEE; IKBHGAKKJMM++)
		{
			if (FOKAFJLHDOD[IKBHGAKKJMM] != -1)
			{
				Debug.Log("Updating limb " + IKBHGAKKJMM + " from request=" + FOKAFJLHDOD[IKBHGAKKJMM]);
			}
			if (FOKAFJLHDOD[IKBHGAKKJMM] == -2 && OAAMGFLINOB.NFNAHDGMCIG[IKBHGAKKJMM] != null)
			{
				OAAMGFLINOB.PBEJOMMNJBB(OAAMGFLINOB.NFNAHDGMCIG[IKBHGAKKJMM], IKBHGAKKJMM);
			}
			if (FOKAFJLHDOD[IKBHGAKKJMM] == -3)
			{
				OAAMGFLINOB.DIBPGIMGMAB(IKBHGAKKJMM, -1);
			}
			if (FOKAFJLHDOD[IKBHGAKKJMM] >= 0 && FOKAFJLHDOD[IKBHGAKKJMM] < 10)
			{
				OAAMGFLINOB.DIBPGIMGMAB(IKBHGAKKJMM, FOKAFJLHDOD[IKBHGAKKJMM]);
			}
			if (FOKAFJLHDOD[IKBHGAKKJMM] == 99)
			{
				OAAMGFLINOB.JMOLAPIFDFE(IKBHGAKKJMM, 1);
				OAAMGFLINOB.DIBPGIMGMAB(IKBHGAKKJMM);
			}
			if (FOKAFJLHDOD[IKBHGAKKJMM] == 100)
			{
				OAAMGFLINOB.JMOLAPIFDFE(IKBHGAKKJMM, 1);
			}
			FOKAFJLHDOD[IKBHGAKKJMM] = -1;
		}
	}

	public static void OGKINFCMNKM()
	{
		if (NAEEIFNFBBO.ALGNLFLPMHI >= 0 && MHONLAPDCBI == null)
		{
			MHONLAPDCBI = NAEEIFNFBBO.ACINOAKBAPB("world");
		}
		if (BEKNPDFCADC == null)
		{
			AGCFEHIGNIE();
		}
		for (GCDLIAFEGMD = 1; GCDLIAFEGMD <= 9; GCDLIAFEGMD++)
		{
			JEHFBFBEIJP[GCDLIAFEGMD] = NAEEIFNFBBO.JFHPHDKKECG("World/Ropes", "rope" + GCDLIAFEGMD.ToString("00")) as Texture;
		}
		for (GCDLIAFEGMD = 1; GCDLIAFEGMD <= 10; GCDLIAFEGMD++)
		{
			PLBHGOMLDDE[GCDLIAFEGMD] = NAEEIFNFBBO.JFHPHDKKECG("World/Crowds", "crowd" + GCDLIAFEGMD.ToString("00")) as Texture;
			OAAOONFNNBI[GCDLIAFEGMD] = new Material(KAENFJPIIEG);
			OAAOONFNNBI[GCDLIAFEGMD].SetTexture("_MainTex", PLBHGOMLDDE[GCDLIAFEGMD]);
		}
		PLBHGOMLDDE[11] = NAEEIFNFBBO.JFHPHDKKECG("World/Crowds", "crowd_virtual") as Texture;
		OAAOONFNNBI[11] = new Material(BEKNPDFCADC);
		OAAOONFNNBI[11].SetTexture("_MainTex", PLBHGOMLDDE[11]);
		for (GCDLIAFEGMD = 0; GCDLIAFEGMD <= 2; GCDLIAFEGMD++)
		{
			BLPBAIJJCAL[GCDLIAFEGMD] = NAEEIFNFBBO.JFHPHDKKECG("World/Crowds", "ExtendedCrowd" + GCDLIAFEGMD.ToString("00")) as Texture;
		}
		for (GCDLIAFEGMD = 2; GCDLIAFEGMD <= 2; GCDLIAFEGMD++)
		{
			CAGDGBCFMIF[GCDLIAFEGMD] = NAEEIFNFBBO.JFHPHDKKECG("World/Crowds", "DistantCrowd" + GCDLIAFEGMD.ToString("00")) as Texture;
		}
		for (GCDLIAFEGMD = 1; GCDLIAFEGMD <= 6; GCDLIAFEGMD++)
		{
			BECFAPGOMGO[GCDLIAFEGMD] = NAEEIFNFBBO.JFHPHDKKECG("World/Crowds", "Signs" + GCDLIAFEGMD.ToString("00")) as Texture;
			LILJCAEGEIP[GCDLIAFEGMD] = new Material(BEKNPDFCADC);
			LILJCAEGEIP[GCDLIAFEGMD].SetTexture("_MainTex", BECFAPGOMGO[GCDLIAFEGMD]);
		}
		for (GCDLIAFEGMD = 0; GCDLIAFEGMD <= KCHBKLJOOCH; GCDLIAFEGMD++)
		{
			COOPLGBNCLF[GCDLIAFEGMD] = NAEEIFNFBBO.JFHPHDKKECG("World/Screens", "Screen" + GCDLIAFEGMD.ToString("00")) as Texture;
		}
	}

	public static int KBJJNCAJHFF()
	{
		int num = 0;
		if ((LIPNHOMGGHF.FAKHAFKOBPB == 50 || LIPNHOMGGHF.FAKHAFKOBPB == 70) && NAEEIFNFBBO.AMAMBNMABPE >= 3)
		{
			num = NAEEIFNFBBO.AMAMBNMABPE - 2;
		}
		if (LIPNHOMGGHF.FAKHAFKOBPB == 50 && FFCEGMEAIBP.LOBDMDPMFLK != 0 && FFCEGMEAIBP.FFABCMJINFF > 10 && FFCEGMEAIBP.CADLONHABMC > 0 && World.ringRopes >= 0 && World.arenaCage == 0 && num > 1)
		{
			num = 1;
		}
		return num;
	}
}

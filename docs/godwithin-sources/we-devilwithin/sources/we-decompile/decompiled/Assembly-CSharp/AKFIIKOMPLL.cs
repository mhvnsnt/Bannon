using System;
using UnityEngine;
using UnityEngine.UI;

public class AKFIIKOMPLL
{
	public int PLFGKLGCOMD;

	public int BPJFLJPKKJK;

	public GameObject JGHBIPNIHBK;

	public GameObject MGHGFEHHEBA;

	public GameObject KELNLAINAFB;

	public GameObject OMIOEHGFBBH;

	public GameObject IBNONKBIGNL;

	public GameObject GPBKAFJHLML;

	public GameObject KGDEHAAONKB;

	public GameObject JBCKJGIJFGK;

	public GameObject APKBPDHAJDL;

	public GameObject CEFPEHMHOKC;

	public GameObject GMHKLJJELBO;

	public Text FHOEKMHCCEM;

	public Text JAFNFBLIALC;

	public string NKEDCLBOOMJ;

	public string FFCNPGPALPD;

	public float NJDGEELLAKG;

	public float FNNBCDPJBIO;

	public float DDLDBDJEPJA = 1f;

	public float CAILAODIPDO = 1f;

	public float EGBPCKEKLBF;

	public float AAPMLHAGBGF;

	public int AHBNKMMMGFI;

	public float JPMOFJPKINC = 1f;

	public float OLKNOJEFIEI = 1f;

	public float GMJGAJKFPPO = 1f;

	public float CLMDCNDEBGD;

	public int HPHPNJIGCDC;

	public float DMDILKEPLDP;

	public int HGKFMBOLIJL;

	public int NNMDEFLLNBF;

	public string[] LAHOEGFGONO;

	public int[] BLCPKGPIJAI;

	public int[] FCADCCEFFKD;

	public string[] BJGKKPBNBHB;

	public void BBICLKGGIGB()
	{
		if ((BPJFLJPKKJK >= 1 && BPJFLJPKKJK <= 4) || (BPJFLJPKKJK == 5 && LIPNHOMGGHF.FAKHAFKOBPB == 15) || BPJFLJPKKJK == 6)
		{
			if (PLFGKLGCOMD == LIPNHOMGGHF.NNMDEFLLNBF)
			{
				MCDCDEBALPI.BBLJCJMDDLO(MGHGFEHHEBA, LIPNHOMGGHF.DEGLGENADOK.r, LIPNHOMGGHF.DEGLGENADOK.g, LIPNHOMGGHF.DEGLGENADOK.b);
				MCDCDEBALPI.BBLJCJMDDLO(KELNLAINAFB, LIPNHOMGGHF.PLIABNOBFDO.r, LIPNHOMGGHF.PLIABNOBFDO.g, LIPNHOMGGHF.PLIABNOBFDO.b);
				if (BPJFLJPKKJK == 3)
				{
					MCDCDEBALPI.BBLJCJMDDLO(GPBKAFJHLML, LIPNHOMGGHF.PLIABNOBFDO.r, LIPNHOMGGHF.PLIABNOBFDO.g, LIPNHOMGGHF.PLIABNOBFDO.b);
				}
				if (FHOEKMHCCEM != null)
				{
					FHOEKMHCCEM.color = new Color(LIPNHOMGGHF.DKNOFHAFPHJ.r, LIPNHOMGGHF.DKNOFHAFPHJ.g, LIPNHOMGGHF.DKNOFHAFPHJ.b, FHOEKMHCCEM.color.a);
				}
				if (JAFNFBLIALC != null)
				{
					JAFNFBLIALC.color = new Color(LIPNHOMGGHF.DDPBNKAHLFI.r, LIPNHOMGGHF.DDPBNKAHLFI.g, LIPNHOMGGHF.DDPBNKAHLFI.b, JAFNFBLIALC.color.a);
				}
			}
			else
			{
				MCDCDEBALPI.BBLJCJMDDLO(MGHGFEHHEBA, LIPNHOMGGHF.IMJCNOLNLPO.r, LIPNHOMGGHF.IMJCNOLNLPO.g, LIPNHOMGGHF.IMJCNOLNLPO.b);
				MCDCDEBALPI.BBLJCJMDDLO(KELNLAINAFB, LIPNHOMGGHF.NGEPFINNMDE.r, LIPNHOMGGHF.NGEPFINNMDE.g, LIPNHOMGGHF.NGEPFINNMDE.b);
				if (BPJFLJPKKJK == 3)
				{
					MCDCDEBALPI.BBLJCJMDDLO(GPBKAFJHLML, LIPNHOMGGHF.NGEPFINNMDE.r, LIPNHOMGGHF.NGEPFINNMDE.g, LIPNHOMGGHF.NGEPFINNMDE.b);
				}
				if (FHOEKMHCCEM != null)
				{
					if ((BPJFLJPKKJK == 1 || BPJFLJPKKJK == 5) && LIPNHOMGGHF.BLOECJMNBFB > 0)
					{
						FHOEKMHCCEM.color = new Color(LIPNHOMGGHF.IBDNJCBEDMF.r, LIPNHOMGGHF.IBDNJCBEDMF.g, LIPNHOMGGHF.IBDNJCBEDMF.b, FHOEKMHCCEM.color.a);
					}
					else
					{
						FHOEKMHCCEM.color = new Color(LIPNHOMGGHF.JKBDMEOPNGL.r, LIPNHOMGGHF.JKBDMEOPNGL.g, LIPNHOMGGHF.JKBDMEOPNGL.b, FHOEKMHCCEM.color.a);
					}
				}
				if (JAFNFBLIALC != null)
				{
					JAFNFBLIALC.color = new Color(LIPNHOMGGHF.IBDNJCBEDMF.r, LIPNHOMGGHF.IBDNJCBEDMF.g, LIPNHOMGGHF.IBDNJCBEDMF.b, JAFNFBLIALC.color.a);
				}
			}
		}
		if (BPJFLJPKKJK == 5 && LIPNHOMGGHF.FAKHAFKOBPB != 15)
		{
			Character character = Characters.c[LIPNHOMGGHF.JJKLBHGFJNF[PLFGKLGCOMD]];
			if (NAEEIFNFBBO.CBMHGKFFHJE > 0 && character.injuryTime != 0)
			{
				MCDCDEBALPI.BBLJCJMDDLO(MGHGFEHHEBA, 0.5f, 0f, 0f);
				MCDCDEBALPI.BBLJCJMDDLO(JBCKJGIJFGK, 1f, 0f, 0f);
			}
			else
			{
				MCDCDEBALPI.BBLJCJMDDLO(MGHGFEHHEBA, 1f, 0f, 0f);
				if (character.heel > 0)
				{
					MCDCDEBALPI.BBLJCJMDDLO(JBCKJGIJFGK, 0.9f, 0.5f, 1f);
				}
				else
				{
					MCDCDEBALPI.BBLJCJMDDLO(JBCKJGIJFGK, 0.1f, 1f, 0.1f);
				}
				if (character.gender > 0)
				{
					MCDCDEBALPI.BBLJCJMDDLO(JBCKJGIJFGK, 1f, 0.6f, 0.6f);
				}
				if (character.role != 1)
				{
					MCDCDEBALPI.BBLJCJMDDLO(JBCKJGIJFGK, 0.5f, 0.5f, 0.5f);
				}
			}
			if (LIPNHOMGGHF.BCKLOCJPIMD == 12 && FFCEGMEAIBP.DCFJDGFOKAO[character.id] > 0)
			{
				MCDCDEBALPI.BBLJCJMDDLO(MGHGFEHHEBA, 0.6f, 0.4f, 0.2f);
				MCDCDEBALPI.BBLJCJMDDLO(JBCKJGIJFGK, 1f, 0.9f, 0.25f);
			}
			if (character.HGBGOLKDAHD() > 0)
			{
				MCDCDEBALPI.BBLJCJMDDLO(MGHGFEHHEBA, 0.5f, 0.5f, 0.5f);
				MCDCDEBALPI.BBLJCJMDDLO(JBCKJGIJFGK, 0.5f, 0.5f, 0.5f);
			}
			if (PLFGKLGCOMD == LIPNHOMGGHF.NNMDEFLLNBF || PLFGKLGCOMD == LIPNHOMGGHF.OMNBAENKANN)
			{
				MCDCDEBALPI.BBLJCJMDDLO(KELNLAINAFB, 1f, 0.9f, 0.1f);
				FHOEKMHCCEM.color = new Color(1f, 0.9f, 0.1f);
			}
			else
			{
				MCDCDEBALPI.BBLJCJMDDLO(KELNLAINAFB, 1f, 1f, 1f);
				FHOEKMHCCEM.color = new Color(1f, 1f, 1f);
				_ = character.heel;
				_ = 0;
			}
		}
		if (BPJFLJPKKJK == 6)
		{
			if (PLFGKLGCOMD == LIPNHOMGGHF.NNMDEFLLNBF)
			{
				JBCKJGIJFGK.SetActive(value: true);
				MCDCDEBALPI.BBLJCJMDDLO(MGHGFEHHEBA, 1f, 0f, 0f);
				MCDCDEBALPI.BBLJCJMDDLO(JBCKJGIJFGK, 0f, 1f, 0f);
				JBCKJGIJFGK.transform.localScale = new Vector3(Characters.c[Characters.edit].health / 100f, 1f, 1f);
			}
			else
			{
				JBCKJGIJFGK.SetActive(value: false);
			}
		}
		if (BPJFLJPKKJK == 0)
		{
			if (PLFGKLGCOMD == LIPNHOMGGHF.NNMDEFLLNBF)
			{
				FHOEKMHCCEM.color = new Color(1f, 0.9f, 0.1f);
			}
			else if (PLFGKLGCOMD == LIPNHOMGGHF.FDAEAPDDEHA + 1)
			{
				FHOEKMHCCEM.color = new Color(0.75f, 0.75f, 0.75f);
			}
			else
			{
				FHOEKMHCCEM.color = new Color(1f, 1f, 1f);
			}
		}
		if (AHBNKMMMGFI > 0)
		{
			GMJGAJKFPPO = 1f;
		}
		else
		{
			GMJGAJKFPPO = 0.5f;
		}
		JPMOFJPKINC = GMJGAJKFPPO;
		if (JPMOFJPKINC != OLKNOJEFIEI)
		{
			MJIGCIEMLHK(JPMOFJPKINC);
		}
		OLKNOJEFIEI = JPMOFJPKINC;
		if (APKBPDHAJDL != null)
		{
			if (LIPNHOMGGHF.NNMDEFLLNBF == PLFGKLGCOMD && AHBNKMMMGFI > 0 && NAEEIFNFBBO.JAGLANAHLMB > 0 && HKJOAJOKOIJ.NAADDLFFIHG[HKJOAJOKOIJ.EMLDNFEIKCK].BPJFLJPKKJK > 1)
			{
				APKBPDHAJDL.SetActive(value: true);
			}
			else
			{
				APKBPDHAJDL.SetActive(value: false);
			}
		}
		if (FHOEKMHCCEM != null)
		{
			FHOEKMHCCEM.text = NKEDCLBOOMJ;
			if (LIPNHOMGGHF.NNMDEFLLNBF == PLFGKLGCOMD && HGKFMBOLIJL > 0)
			{
				FHOEKMHCCEM.text = "Are you sure?";
			}
			else
			{
				HGKFMBOLIJL = 0;
			}
		}
		if (JAFNFBLIALC != null)
		{
			JAFNFBLIALC.text = FFCNPGPALPD;
			if (BPJFLJPKKJK == 3)
			{
				float num = -85f + 170f * DMDILKEPLDP;
				float num2 = 0f;
				if (PLFGKLGCOMD == LIPNHOMGGHF.NNMDEFLLNBF && NAEEIFNFBBO.JAGLANAHLMB > 0)
				{
					num2 *= 1.2f;
				}
				GPBKAFJHLML.transform.localPosition = new Vector3(num, GPBKAFJHLML.transform.localPosition.y, 0f);
				if (num < -85f + num2)
				{
					num = -85f + num2;
				}
				if (num > 85f - num2)
				{
					num = 85f - num2;
				}
				GMHKLJJELBO.transform.localPosition = new Vector3(num, GMHKLJJELBO.transform.localPosition.y, 0f);
			}
		}
		if (LIPNHOMGGHF.ODOAPLMOJPD < 0)
		{
			JGHBIPNIHBK.transform.position = new Vector3(NJDGEELLAKG + LIPNHOMGGHF.BDCAECFNCFK, FNNBCDPJBIO + LIPNHOMGGHF.BHNAPHLDMMI, 0f);
		}
		if (PLFGKLGCOMD == LIPNHOMGGHF.OMNBAENKANN)
		{
			JGHBIPNIHBK.transform.position = new Vector3(LIPNHOMGGHF.IMBKMMOCBBF, LIPNHOMGGHF.PNLIFOBMMGG, 0f);
			JGHBIPNIHBK.transform.SetAsLastSibling();
		}
		float target = 1f;
		if (PLFGKLGCOMD == LIPNHOMGGHF.NNMDEFLLNBF)
		{
			target = 1.05f;
		}
		EGBPCKEKLBF = Mathf.MoveTowards(EGBPCKEKLBF, target, 0.005f);
		JGHBIPNIHBK.transform.localScale = new Vector3(DDLDBDJEPJA * EGBPCKEKLBF, CAILAODIPDO * EGBPCKEKLBF, 1f);
	}

	public void MJIGCIEMLHK(float NEDOPLHMBNC)
	{
		MCDCDEBALPI.MJIGCIEMLHK(MGHGFEHHEBA, NEDOPLHMBNC);
		if (JBCKJGIJFGK != null)
		{
			MCDCDEBALPI.MJIGCIEMLHK(JBCKJGIJFGK, NEDOPLHMBNC);
		}
		MCDCDEBALPI.MJIGCIEMLHK(KELNLAINAFB, NEDOPLHMBNC);
		if (OMIOEHGFBBH != null)
		{
			MCDCDEBALPI.MJIGCIEMLHK(OMIOEHGFBBH, NEDOPLHMBNC);
		}
		MCDCDEBALPI.MJIGCIEMLHK(IBNONKBIGNL, NEDOPLHMBNC);
		if (GPBKAFJHLML != null)
		{
			MCDCDEBALPI.MJIGCIEMLHK(GPBKAFJHLML, NEDOPLHMBNC);
		}
		if (KGDEHAAONKB != null)
		{
			MCDCDEBALPI.MJIGCIEMLHK(KGDEHAAONKB, NEDOPLHMBNC);
		}
		if (FHOEKMHCCEM != null)
		{
			FHOEKMHCCEM.color = new Color(FHOEKMHCCEM.color.r, FHOEKMHCCEM.color.g, FHOEKMHCCEM.color.b, NEDOPLHMBNC);
		}
		if (JAFNFBLIALC != null)
		{
			JAFNFBLIALC.color = new Color(JAFNFBLIALC.color.r, JAFNFBLIALC.color.g, JAFNFBLIALC.color.b, NEDOPLHMBNC);
		}
	}

	public void INCMCAGJLPE(int GOOKPABIPBC)
	{
		Character character = Characters.c[GOOKPABIPBC];
		Roster roster = Characters.fedData[character.fed];
		if (GOOKPABIPBC > 0)
		{
			float x = 1f;
			if (NAEEIFNFBBO.CBMHGKFFHJE > 0 && LIPNHOMGGHF.BCKLOCJPIMD != 3)
			{
				x = character.health / 100f;
			}
			if (LIPNHOMGGHF.IOMOGCLAPFD >= 3 && LIPNHOMGGHF.IOMOGCLAPFD <= 8)
			{
				x = character.stat[LIPNHOMGGHF.IOMOGCLAPFD - 2] / 100f;
			}
			if (LIPNHOMGGHF.IOMOGCLAPFD == 9)
			{
				int num = Characters.c[LIPNHOMGGHF.JJKLBHGFJNF[1]].salary * (Characters.c[LIPNHOMGGHF.JJKLBHGFJNF[1]].contract + 1);
				if (num < 1)
				{
					num = 1;
				}
				x = (float)(character.salary * (character.contract + 1)) / (float)num;
			}
			JBCKJGIJFGK.transform.localScale = new Vector3(x, 1f, 1f);
		}
		else
		{
			JBCKJGIJFGK.SetActive(value: false);
		}
		if (GOOKPABIPBC > 0 && GOOKPABIPBC == roster.booker)
		{
			JGHBIPNIHBK.transform.Find("Crown").gameObject.SetActive(value: true);
		}
		else
		{
			JGHBIPNIHBK.transform.Find("Crown").gameObject.SetActive(value: false);
		}
		int num2 = 0;
		if (LIPNHOMGGHF.FAKHAFKOBPB == 15)
		{
			num2 = PLFGKLGCOMD - 5;
		}
		if (GOOKPABIPBC > 0)
		{
			num2 = character.FBIIPBMKAGK();
		}
		if (num2 > 0)
		{
			JGHBIPNIHBK.transform.Find("Belt").gameObject.SetActive(value: true);
			if (LIPNHOMGGHF.FAKHAFKOBPB == 15)
			{
				MCDCDEBALPI.EINOINHHOJL(JGHBIPNIHBK.transform.Find("Belt").gameObject, Characters.fed, num2);
			}
			else
			{
				MCDCDEBALPI.EINOINHHOJL(JGHBIPNIHBK.transform.Find("Belt").gameObject, character.fed, num2);
			}
		}
		else
		{
			JGHBIPNIHBK.transform.Find("Belt").gameObject.SetActive(value: false);
		}
		if (GOOKPABIPBC > 0)
		{
			NKEDCLBOOMJ = character.name;
			if (NAEEIFNFBBO.GAABAPFHBPM == 0 && Input.GetKey(KeyCode.C))
			{
				NKEDCLBOOMJ = GOOKPABIPBC + ". " + character.name;
			}
			if (character.HGBGOLKDAHD() > 0)
			{
				NKEDCLBOOMJ = "???";
			}
		}
	}

	public int GBLDMIAPNEP(float MMBJPONJJGM, float EJOKLBHLEEJ, float GJGFOKOEANG = 0f)
	{
		int result = 0;
		float num = (100f + GJGFOKOEANG) * (DDLDBDJEPJA * NAEEIFNFBBO.IADPBBEPJKF);
		float num2 = (15f + GJGFOKOEANG) * (CAILAODIPDO * NAEEIFNFBBO.IADPBBEPJKF);
		if (BPJFLJPKKJK == 0)
		{
			num *= 1.5f;
		}
		if (Mathf.Abs(MMBJPONJJGM - (NJDGEELLAKG + LIPNHOMGGHF.BDCAECFNCFK)) <= num && Mathf.Abs(EJOKLBHLEEJ - (FNNBCDPJBIO + LIPNHOMGGHF.BHNAPHLDMMI)) <= num2)
		{
			result = 1;
		}
		return result;
	}

	public void CELJCNDHBMN()
	{
		int[] array = new int[FCADCCEFFKD.Length + 1];
		FCADCCEFFKD.CopyTo(array, 0);
		FCADCCEFFKD = array;
		string[] array2 = new string[BJGKKPBNBHB.Length + 1];
		BJGKKPBNBHB.CopyTo(array2, 0);
		BJGKKPBNBHB = array2;
	}

	public void ICGNAJFLAHL(int CHMHJJNEMKB, string NMKKHDOGOGA, float DPBNKMPJJOJ, float NKEMECHAEEJ, float BGPLCHIKEAK, float JOIPMMGOLFI)
	{
		BPJFLJPKKJK = CHMHJJNEMKB;
		JGHBIPNIHBK = UnityEngine.Object.Instantiate(MCDCDEBALPI.IMPJPDIEKDF[BPJFLJPKKJK]);
		JGHBIPNIHBK.name = "Menu " + PLFGKLGCOMD.ToString("00");
		AHBNKMMMGFI = 1;
		JPMOFJPKINC = 1f;
		OLKNOJEFIEI = 1f;
		GMJGAJKFPPO = 1f;
		NJDGEELLAKG = DPBNKMPJJOJ;
		FNNBCDPJBIO = NKEMECHAEEJ;
		FNNBCDPJBIO *= NAEEIFNFBBO.DOFPCPKMACA;
		JGHBIPNIHBK.transform.position = new Vector3(NJDGEELLAKG, FNNBCDPJBIO, 0f);
		DDLDBDJEPJA = BGPLCHIKEAK;
		CAILAODIPDO = JOIPMMGOLFI;
		EGBPCKEKLBF = 1f;
		JGHBIPNIHBK.transform.localScale = new Vector3(DDLDBDJEPJA, CAILAODIPDO, 1f);
		AAPMLHAGBGF = 0f;
		JGHBIPNIHBK.transform.eulerAngles = new Vector3(0f, 0f, AAPMLHAGBGF);
		JGHBIPNIHBK.transform.SetParent(LIPNHOMGGHF.JPABICKOAEO.transform, worldPositionStays: false);
		NJDGEELLAKG = JGHBIPNIHBK.transform.position.x;
		FNNBCDPJBIO = JGHBIPNIHBK.transform.position.y;
		if (BPJFLJPKKJK > 0)
		{
			MGHGFEHHEBA = JGHBIPNIHBK.transform.Find("Background").gameObject;
			KELNLAINAFB = JGHBIPNIHBK.transform.Find("Border").gameObject;
			OMIOEHGFBBH = JGHBIPNIHBK.transform.Find("Sheen").gameObject;
			IBNONKBIGNL = JGHBIPNIHBK.transform.Find("Corners").gameObject;
		}
		if (BPJFLJPKKJK == 3)
		{
			GPBKAFJHLML = JGHBIPNIHBK.transform.Find("Slider").gameObject;
			KGDEHAAONKB = GPBKAFJHLML.transform.Find("Buckles").gameObject;
		}
		if (BPJFLJPKKJK == 5 || BPJFLJPKKJK == 6)
		{
			JBCKJGIJFGK = JGHBIPNIHBK.transform.Find("Meter").gameObject;
		}
		if (BPJFLJPKKJK == 5)
		{
			if (LIPNHOMGGHF.FAKHAFKOBPB == 15)
			{
				INCMCAGJLPE(0);
			}
			else
			{
				INCMCAGJLPE(LIPNHOMGGHF.JJKLBHGFJNF[PLFGKLGCOMD]);
			}
		}
		Transform transform = JGHBIPNIHBK.transform.Find("Prompts");
		if (transform != null)
		{
			if (HKJOAJOKOIJ.OKJGPLCBHEO == 2)
			{
				transform.Find("Right").eulerAngles = new Vector3(0f, 0f, 180f);
			}
			APKBPDHAJDL = transform.gameObject;
			APKBPDHAJDL.SetActive(value: false);
		}
		if ((BPJFLJPKKJK >= 0 && BPJFLJPKKJK <= 3) || BPJFLJPKKJK == 5 || BPJFLJPKKJK == 6)
		{
			CEFPEHMHOKC = JGHBIPNIHBK.transform.Find("Title").gameObject;
			FHOEKMHCCEM = CEFPEHMHOKC.GetComponent<Text>();
			NKEDCLBOOMJ = NMKKHDOGOGA;
			FHOEKMHCCEM.text = NKEDCLBOOMJ;
		}
		if ((BPJFLJPKKJK >= 2 && BPJFLJPKKJK <= 4) || BPJFLJPKKJK == 6)
		{
			GMHKLJJELBO = JGHBIPNIHBK.transform.Find("Value").gameObject;
			JAFNFBLIALC = GMHKLJJELBO.GetComponent<Text>();
			FFCNPGPALPD = "";
			if (BPJFLJPKKJK == 4)
			{
				FFCNPGPALPD = NMKKHDOGOGA;
			}
			JAFNFBLIALC.text = FFCNPGPALPD;
		}
		DIJBHIAAIOF();
	}

	public int LJJINGNDEJN()
	{
		int result = 0;
		if (AHBNKMMMGFI == 0)
		{
			LIPNHOMGGHF.PCAIBGPDOFI();
			result = 1;
		}
		return result;
	}

	public void NIPPKFCACOL()
	{
		int num = 0;
		FCADCCEFFKD = new int[1];
		BJGKKPBNBHB = new string[1];
		FCADCCEFFKD[0] = 0;
		BJGKKPBNBHB[0] = "[None]";
		if (LIPNHOMGGHF.FAKHAFKOBPB == 50 && LIPNHOMGGHF.ODOAPLMOJPD == 3)
		{
			if (Characters.fed > 0)
			{
				FCADCCEFFKD = new int[Characters.fedData[Characters.fed].size + 1];
				BJGKKPBNBHB = new string[FCADCCEFFKD.Length];
				for (int i = 1; i <= Characters.fedData[Characters.fed].size; i++)
				{
					FCADCCEFFKD[i] = Characters.fedData[Characters.fed].roster[i];
					BJGKKPBNBHB[i] = Characters.c[FCADCCEFFKD[i]].name;
				}
			}
			else
			{
				FCADCCEFFKD = new int[Characters.no_chars + 1];
				BJGKKPBNBHB = new string[FCADCCEFFKD.Length];
				for (int i = 1; i <= Characters.no_chars; i++)
				{
					FCADCCEFFKD[i] = i;
					BJGKKPBNBHB[i] = Characters.c[FCADCCEFFKD[i]].name;
				}
			}
			FCADCCEFFKD[0] = 0;
			BJGKKPBNBHB[0] = "???";
		}
		if (LIPNHOMGGHF.FAKHAFKOBPB == 14 && LIPNHOMGGHF.CHLJMEPFJOK == 1 && LIPNHOMGGHF.ODOAPLMOJPD == 2 && PLFGKLGCOMD == 2)
		{
			num = HAPFAOIMGOL.OOKPLJBLDBG;
			FCADCCEFFKD[0] = 0;
			BJGKKPBNBHB[0] = "[Standard]";
			for (int i = 1; i <= HAPFAOIMGOL.JECOJHEMKFP; i++)
			{
				if (HAPFAOIMGOL.COMEDPJDBKM(i) > 0)
				{
					CELJCNDHBMN();
					FCADCCEFFKD[FCADCCEFFKD.Length - 1] = i;
					BJGKKPBNBHB[BJGKKPBNBHB.Length - 1] = HAPFAOIMGOL.MKMNNLLMLAJ(i, "S");
				}
			}
		}
		if ((LIPNHOMGGHF.FAKHAFKOBPB == 14 && LIPNHOMGGHF.CHLJMEPFJOK == 1 && LIPNHOMGGHF.ODOAPLMOJPD == 2 && PLFGKLGCOMD == 5) || (LIPNHOMGGHF.FAKHAFKOBPB == 60 && LIPNHOMGGHF.CHLJMEPFJOK == 1 && PLFGKLGCOMD == 12))
		{
			num = JFLEBEBCGFA.OOKPLJBLDBG;
			if (LIPNHOMGGHF.FAKHAFKOBPB == 60)
			{
				num = Characters.c[Characters.edit].prop;
			}
			FCADCCEFFKD[0] = 0;
			BJGKKPBNBHB[0] = "[None]";
			if (LIPNHOMGGHF.FAKHAFKOBPB == 14)
			{
				BJGKKPBNBHB[0] = "[Random]";
			}
			for (int i = 1; i <= JFLEBEBCGFA.JECOJHEMKFP; i++)
			{
				if (JFLEBEBCGFA.COMEDPJDBKM(i) > 0)
				{
					CELJCNDHBMN();
					FCADCCEFFKD[FCADCCEFFKD.Length - 1] = i;
					if (LIPNHOMGGHF.FAKHAFKOBPB == 14)
					{
						BJGKKPBNBHB[BJGKKPBNBHB.Length - 1] = JFLEBEBCGFA.MKMNNLLMLAJ(i, "S");
					}
					else
					{
						BJGKKPBNBHB[BJGKKPBNBHB.Length - 1] = JFLEBEBCGFA.MKMNNLLMLAJ(i);
					}
				}
			}
		}
		LAHOEGFGONO = new string[FCADCCEFFKD.Length];
		for (int i = 0; i < FCADCCEFFKD.Length; i++)
		{
			LAHOEGFGONO[i] = BJGKKPBNBHB[i];
		}
		Array.Sort(LAHOEGFGONO);
		NNMDEFLLNBF = 0;
		BLCPKGPIJAI = new int[FCADCCEFFKD.Length];
		for (int i = 0; i < FCADCCEFFKD.Length; i++)
		{
			for (int j = 0; j < FCADCCEFFKD.Length; j++)
			{
				if (BJGKKPBNBHB[j] == LAHOEGFGONO[i])
				{
					if (num == FCADCCEFFKD[j])
					{
						NNMDEFLLNBF = i;
					}
					BLCPKGPIJAI[i] = FCADCCEFFKD[j];
					break;
				}
			}
		}
	}

	public int BNGAPJMGNPA()
	{
		int result = 0;
		if (CLMDCNDEBGD != 0f && HKJOAJOKOIJ.LMADDGDMBGB == 0f && LIPNHOMGGHF.PIEMLEPEDFN == 0)
		{
			if (AHBNKMMMGFI > 0)
			{
				if (HGKFMBOLIJL > 0)
				{
					result = 1;
					HGKFMBOLIJL = 0;
				}
				else
				{
					CHLPMKEGJBJ.DNNPEAOCDOG(CHLPMKEGJBJ.AOBGGJFFPIC);
					HKJOAJOKOIJ.LMADDGDMBGB = 15f;
					HGKFMBOLIJL = 1;
				}
			}
			else
			{
				CHLPMKEGJBJ.DNNPEAOCDOG(CHLPMKEGJBJ.LCJFMEAFLBH, 1f);
				HKJOAJOKOIJ.LMADDGDMBGB = 15f;
			}
		}
		return result;
	}

	public float ODONMLDCHHF(float CAAJBNHEFJJ, float OEGLNPMNEOE, float NOGFHHECJBM, float JBPAELFIDOP, float LKBOHHGFJFO, int LKJHMOHMKCM)
	{
		float num = CAAJBNHEFJJ;
		DMDILKEPLDP = -1f;
		int num2 = 0;
		if (LIPNHOMGGHF.NNMDEFLLNBF == PLFGKLGCOMD && CLMDCNDEBGD == 0f)
		{
			if (Input.GetKey(KeyCode.Delete) || Input.GetKey(KeyCode.Backspace) || (LIPNHOMGGHF.FAKHAFKOBPB > 0 && Input.GetMouseButton(2)))
			{
				num2 = 1;
			}
			if (HKJOAJOKOIJ.NAADDLFFIHG[HKJOAJOKOIJ.EMLDNFEIKCK].PIKHNPIDIMM > 0 || HKJOAJOKOIJ.NAADDLFFIHG[HKJOAJOKOIJ.EMLDNFEIKCK].DMHJOHCAIAD > 0)
			{
				num2 = 2;
			}
		}
		if (CLMDCNDEBGD != 0f || num2 > 0)
		{
			if (AHBNKMMMGFI > 0)
			{
				if (BPJFLJPKKJK == 3 && (HKJOAJOKOIJ.EOOBMIDCKIF > 0f || HKJOAJOKOIJ.FOLLJNEILME > 0f || num2 > 0))
				{
					DMDILKEPLDP = (CLMDCNDEBGD + 1f) / 2f;
				}
				else
				{
					NOGFHHECJBM *= 1f - LIPNHOMGGHF.EODCNMAEOGE;
					if (NOGFHHECJBM > 15f)
					{
						NOGFHHECJBM = 15f;
					}
					if (HKJOAJOKOIJ.LMADDGDMBGB > NOGFHHECJBM)
					{
						HKJOAJOKOIJ.LMADDGDMBGB = NOGFHHECJBM;
					}
				}
				if (DMDILKEPLDP >= 0f)
				{
					num = JBPAELFIDOP + (LKBOHHGFJFO - JBPAELFIDOP) * DMDILKEPLDP;
				}
				else if (HKJOAJOKOIJ.LMADDGDMBGB <= 0f)
				{
					if (CLMDCNDEBGD < 0f)
					{
						num -= OEGLNPMNEOE;
					}
					if (CLMDCNDEBGD > 0f)
					{
						num += OEGLNPMNEOE;
					}
					if (num2 > 0)
					{
						num = ((JBPAELFIDOP != 1f && !(NKEDCLBOOMJ == "Theme Speed")) ? 0f : 1f);
					}
					if (HKJOAJOKOIJ.LMADDGDMBGB == 0f)
					{
						CHLPMKEGJBJ.DNNPEAOCDOG(CHLPMKEGJBJ.AOBGGJFFPIC, 0f, NOGFHHECJBM / 10f);
					}
					HKJOAJOKOIJ.LMADDGDMBGB = NOGFHHECJBM;
				}
			}
			else if (HKJOAJOKOIJ.LMADDGDMBGB == 0f)
			{
				CHLPMKEGJBJ.DNNPEAOCDOG(CHLPMKEGJBJ.LCJFMEAFLBH);
				HKJOAJOKOIJ.LMADDGDMBGB = 15f;
			}
		}
		if (LKJHMOHMKCM > 0 && BPJFLJPKKJK != 3)
		{
			if (num < JBPAELFIDOP)
			{
				num = LKBOHHGFJFO;
			}
			if (num > LKBOHHGFJFO)
			{
				num = JBPAELFIDOP;
			}
		}
		else
		{
			if (num < JBPAELFIDOP)
			{
				num = JBPAELFIDOP;
			}
			if (num > LKBOHHGFJFO)
			{
				num = LKBOHHGFJFO;
			}
		}
		DMDILKEPLDP = (num - JBPAELFIDOP) / (LKBOHHGFJFO - JBPAELFIDOP);
		if (num != CAAJBNHEFJJ)
		{
			HPHPNJIGCDC = 1;
		}
		else
		{
			HPHPNJIGCDC = 0;
		}
		if (HPHPNJIGCDC != 0 && (LIPNHOMGGHF.FAKHAFKOBPB == 60 || LIPNHOMGGHF.FAKHAFKOBPB == 2 || LIPNHOMGGHF.FAKHAFKOBPB == 7 || LIPNHOMGGHF.FAKHAFKOBPB == 15))
		{
			GLPGLJAJJOP.CIANHEGIANJ = 1;
		}
		if (Mathf.Abs(OEGLNPMNEOE) < 1f)
		{
			FFCNPGPALPD = num.ToString("#0.0");
		}
		else
		{
			FFCNPGPALPD = num.ToString("0");
			if (LIPNHOMGGHF.FAKHAFKOBPB != -1 && BPJFLJPKKJK != 3)
			{
				FFCNPGPALPD = FFCNPGPALPD + " / " + LKBOHHGFJFO;
				if (num == 0f)
				{
					FFCNPGPALPD = "None";
				}
			}
		}
		return num;
	}

	public void PIELJFKJFKF(float GMCCPOAIBHC, float MINFPCEENFN)
	{
		if (HKJOAJOKOIJ.EOOBMIDCKIF != 1f && BPJFLJPKKJK <= 0)
		{
			return;
		}
		float num = 110f * (DDLDBDJEPJA * NAEEIFNFBBO.IADPBBEPJKF);
		if (GBLDMIAPNEP(GMCCPOAIBHC, MINFPCEENFN, 10f) <= 0 || MOIHOCAMOOE.DJGFBFPPGBC != 0)
		{
			return;
		}
		LIPNHOMGGHF.NNMDEFLLNBF = PLFGKLGCOMD;
		if (BPJFLJPKKJK == 3)
		{
			CLMDCNDEBGD = (GMCCPOAIBHC - (NJDGEELLAKG + LIPNHOMGGHF.BDCAECFNCFK)) / num;
			CLMDCNDEBGD *= 1.1f;
			if (CLMDCNDEBGD < -1f)
			{
				CLMDCNDEBGD = -1f;
			}
			if (CLMDCNDEBGD > 1f)
			{
				CLMDCNDEBGD = 1f;
			}
		}
		else
		{
			CLMDCNDEBGD = 1f * LIPNHOMGGHF.EODCNMAEOGE;
			if (GMCCPOAIBHC < NJDGEELLAKG + LIPNHOMGGHF.BDCAECFNCFK)
			{
				CLMDCNDEBGD *= -1f;
			}
			if (HKJOAJOKOIJ.FOLLJNEILME > HKJOAJOKOIJ.EOOBMIDCKIF)
			{
				CLMDCNDEBGD *= -1f;
			}
		}
		if (CLMDCNDEBGD == 0f)
		{
			CLMDCNDEBGD = 0.01f;
		}
		AAPMLHAGBGF = (0f - CLMDCNDEBGD) * 2f;
	}

	public void DIJBHIAAIOF()
	{
		JGHBIPNIHBK.transform.eulerAngles = new Vector3(0f, 0f, AAPMLHAGBGF);
		AAPMLHAGBGF = Mathf.MoveTowards(AAPMLHAGBGF, 0f, 0.1f);
		BBICLKGGIGB();
	}
}

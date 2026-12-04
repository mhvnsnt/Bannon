using UnityEngine;

public static class ALIGLHEIAGO
{
	public static int AABNMPIJODF;

	public static int HAJCOEAJGFA;

	public static int PLFGKLGCOMD;

	public static MEHJAJJNHLL[] HGLADILOIJA;

	public static GameObject[] AKALIKCNOHD = new GameObject[4];

	public static GameObject[] HNEFJNNJKDC = new GameObject[2];

	public static GameObject[] OBILFNAJGNG = new GameObject[4];

	public static GameObject[] BBFIIDNBKCO = new GameObject[4];

	public static GameObject BLGEKPMKLHO;

	public static GameObject MCGOHCJLKBP;

	public static GameObject HJOOCDPMOFP;

	public static GameObject DDCHCKFKLKH;

	public static GameObject OEFDABFOCJJ;

	public static int JGICDIHKFFO;

	public static int PCPCOLEILCI;

	public static int CGDEENPEHLK;

	public static int GGEDPKLMLDG = 0;

	public static JMEDFLEMDAD[] FKKJCLGIGIM = new JMEDFLEMDAD[1];

	public static void DIJBHIAAIOF()
	{
		for (int i = 1; i <= AABNMPIJODF; i++)
		{
			HGLADILOIJA[i].DIJBHIAAIOF();
		}
		CGDEENPEHLK = 0;
	}

	public static void LOAEIDIDECL()
	{
		if (LIPNHOMGGHF.FAKHAFKOBPB != 50 || World.ringShape <= 0)
		{
			return;
		}
		BLJNNEDCMEI(11, Color.white, 15f, null, 0f, World.ringGround + 25f, 0f, 0f, 0f, -0.2f);
		if (World.no_ropes > 0)
		{
			for (int i = 1; i <= World.no_sides; i++)
			{
				BLJNNEDCMEI(10, Color.white, 8f, null, World.cornerX[i] * 1.153f, World.ringGround + 11.5f, World.cornerZ[i] * 1.153f);
			}
		}
	}

	public static int DAHKEFPBBEL(float AEIFBFEKDIH, float IMNDCGOPPEM, float NDKKCJBKFGN, float OEGLNPMNEOE = 0.25f)
	{
		int num = LCKFBFKPFOA(AEIFBFEKDIH, IMNDCGOPPEM, NDKKCJBKFGN, -100);
		if (num > 0 && NAEEIFNFBBO.FHPCDHIGILG(AEIFBFEKDIH, NDKKCJBKFGN, HGLADILOIJA[num].NJDGEELLAKG, HGLADILOIJA[num].BMFDFFLPBOJ) > 5f)
		{
			num = 0;
		}
		if (num == 0)
		{
			BLJNNEDCMEI(91, new Color(1f, 0.95f, 0.85f), 2f, null, AEIFBFEKDIH, IMNDCGOPPEM + 1f, NDKKCJBKFGN, 0f, 0f, 0.1f);
			num = BLJNNEDCMEI(-100, Color.white, OEGLNPMNEOE, null, AEIFBFEKDIH, IMNDCGOPPEM, NDKKCJBKFGN);
		}
		if (num > 0 && (HGLADILOIJA[num].NCMIBLJCDAB < 1.75f || HGLADILOIJA[num].ONBNHLAGMFG < 1.75f))
		{
			HGLADILOIJA[num].NCMIBLJCDAB += OEGLNPMNEOE / 2f;
			HGLADILOIJA[num].ONBNHLAGMFG += OEGLNPMNEOE / 2f;
			HGLADILOIJA[num].IMJHCHECCED = 1f;
		}
		return num;
	}

	public static int CCKNHJJHOFJ(int CHMHJJNEMKB = 0)
	{
		int num = 0;
		if (CHMHJJNEMKB != 0)
		{
			for (int i = 1; i <= AABNMPIJODF; i++)
			{
				if (HGLADILOIJA[i].BPJFLJPKKJK == CHMHJJNEMKB && HGLADILOIJA[i].IMJHCHECCED == 0f)
				{
					num = i;
					break;
				}
			}
		}
		if (num == 0)
		{
			for (int j = 1; j <= AABNMPIJODF; j++)
			{
				if (HGLADILOIJA[j].IMJHCHECCED == 0f)
				{
					num = j;
					break;
				}
			}
		}
		if (AABNMPIJODF > 0 && num == 0)
		{
			HAJCOEAJGFA++;
			if (HAJCOEAJGFA > AABNMPIJODF)
			{
				HAJCOEAJGFA = 1;
			}
			num = HAJCOEAJGFA;
			if (HGLADILOIJA[num].BPJFLJPKKJK == -100 && (HGLADILOIJA[num].DDLDBDJEPJA > 1f || HGLADILOIJA[num].NCMIBLJCDAB > 1f))
			{
				num = 0;
			}
			if (HGLADILOIJA[num].BPJFLJPKKJK == -69 && HGLADILOIJA[num].IMJHCHECCED > 0f && HGLADILOIJA[num].JPMOFJPKINC + HGLADILOIJA[num].DDLDBDJEPJA > 1.25f)
			{
				num = 0;
			}
		}
		return num;
	}

	public static int MHAEDBHMHBI(float BCOIECPCPNF, float BELGADABDNI, float GENGELOCMNP)
	{
		int result = 0;
		for (int i = 1; i < AABNMPIJODF; i++)
		{
			if (HGLADILOIJA[i].BPJFLJPKKJK < 0 && HGLADILOIJA[i].IMJHCHECCED > 0f && NAEEIFNFBBO.FHPCDHIGILG(BCOIECPCPNF, GENGELOCMNP, HGLADILOIJA[i].NJDGEELLAKG, HGLADILOIJA[i].BMFDFFLPBOJ) + Mathf.Abs(BELGADABDNI - HGLADILOIJA[i].FNNBCDPJBIO) < 3f + (HGLADILOIJA[i].DDLDBDJEPJA + HGLADILOIJA[i].GKAKINIMLGA) / 2f)
			{
				HGLADILOIJA[i].DDLDBDJEPJA -= 0.1f;
				HGLADILOIJA[i].GKAKINIMLGA -= 0.1f;
				HGLADILOIJA[i].JPMOFJPKINC -= 0.01f;
				HGLADILOIJA[i].NCMIBLJCDAB = HGLADILOIJA[i].DDLDBDJEPJA;
				HGLADILOIJA[i].ONBNHLAGMFG = HGLADILOIJA[i].GKAKINIMLGA;
				if (HGLADILOIJA[i].JPMOFJPKINC <= 0.05f || HGLADILOIJA[i].DDLDBDJEPJA + HGLADILOIJA[i].GKAKINIMLGA < 0.2f)
				{
					result = i;
				}
			}
		}
		return result;
	}

	public static int PCCDMBNJHFA(int CHMHJJNEMKB, DFOGOCNBECG NKPBIOADADD, DFOGOCNBECG DPMMBEHIAPG)
	{
		int num = 0;
		if (NKPBIOADADD != null && NKPBIOADADD.NPBPNPLCAKA == 0)
		{
			if (FKKJCLGIGIM != null)
			{
				for (int i = 1; i <= GGEDPKLMLDG; i++)
				{
					if (FKKJCLGIGIM[i] != null && FKKJCLGIGIM[i].AHBNKMMMGFI <= 0)
					{
						num = i;
						Debug.Log("Replacing existing chain at slot " + num);
						break;
					}
				}
			}
			if (FKKJCLGIGIM == null || num == 0)
			{
				JMEDFLEMDAD[] array = new JMEDFLEMDAD[FKKJCLGIGIM.Length + 1];
				for (int j = 0; j <= GGEDPKLMLDG; j++)
				{
					array[j] = FKKJCLGIGIM[j];
				}
				FKKJCLGIGIM = array;
				GGEDPKLMLDG++;
				num = GGEDPKLMLDG;
				Debug.Log("Expanding array to " + GGEDPKLMLDG + " to create chain");
			}
			FKKJCLGIGIM[num] = new JMEDFLEMDAD();
			FKKJCLGIGIM[num].ICGNAJFLAHL(num, CHMHJJNEMKB);
			if (NKPBIOADADD != null)
			{
				NKPBIOADADD.NPBPNPLCAKA = num;
				NKPBIOADADD.OGLGKOOGIBN = NKPBIOADADD.JHEDAIILBAM();
				NKPBIOADADD.GJNMNNDGLPA();
			}
			if (DPMMBEHIAPG != null)
			{
				DPMMBEHIAPG.NPBPNPLCAKA = -num;
				DPMMBEHIAPG.OGLGKOOGIBN = DPMMBEHIAPG.JHEDAIILBAM();
				DPMMBEHIAPG.GJNMNNDGLPA();
			}
			FKKJCLGIGIM[num].DIJBHIAAIOF();
			if (LIPNHOMGGHF.ANFMAHGLGJN > 0)
			{
				CHLPMKEGJBJ.DNNPEAOCDOG(CHLPMKEGJBJ.LJLOLHAPLBF, -0.2f);
			}
		}
		return num;
	}

	public static int MGBPDGFJLBM(int DCLCPHCJGKH, float JCPCBMOMLBD, float DPBNKMPJJOJ, float NKEMECHAEEJ, float KLNFFHLCNKF)
	{
		int num = DCLCPHCJGKH;
		if (DCLCPHCJGKH >= 1 && DCLCPHCJGKH <= 9)
		{
			num = NAEEIFNFBBO.PMEEFNOLAGF(2, 2);
		}
		float num2 = World.KJOEBADBOME(DPBNKMPJJOJ, NKEMECHAEEJ, KLNFFHLCNKF);
		if (World.ringShape > 0 && GIMNNPMAKNJ.MDLFHNCMFDO(DPBNKMPJJOJ, KLNFFHLCNKF, 0f - JCPCBMOMLBD / 2f) > 0)
		{
			num2 = World.ringGround;
		}
		if (num == 2 && NKEMECHAEEJ < num2 + JCPCBMOMLBD)
		{
			NKEMECHAEEJ = num2;
			num = 1;
		}
		return BLJNNEDCMEI(num, Color.white, JCPCBMOMLBD, null, DPBNKMPJJOJ, NKEMECHAEEJ, KLNFFHLCNKF);
	}

	public static int BLJNNEDCMEI(int CHMHJJNEMKB, Color OLMMBNEKBAJ, float EDCMPAAEHFO, GameObject JKCAPDICGGA, float DPBNKMPJJOJ, float NKEMECHAEEJ, float KLNFFHLCNKF, float EDEIGDNEICF = 0f, float LNJHLMLIHAI = 0f, float CMIKKPKKOBP = 0f, int DNFIGMLCGGE = 1)
	{
		if (LIPNHOMGGHF.FAKHAFKOBPB == 50)
		{
			PLFGKLGCOMD = CCKNHJJHOFJ(CHMHJJNEMKB);
			if (PLFGKLGCOMD > 0)
			{
				HGLADILOIJA[PLFGKLGCOMD].BLJNNEDCMEI(CHMHJJNEMKB, OLMMBNEKBAJ, EDCMPAAEHFO, JKCAPDICGGA, DPBNKMPJJOJ, NKEMECHAEEJ, KLNFFHLCNKF, EDEIGDNEICF, LNJHLMLIHAI, CMIKKPKKOBP, DNFIGMLCGGE);
			}
		}
		return PLFGKLGCOMD;
	}

	public static void ICGNAJFLAHL()
	{
		AABNMPIJODF = 0;
		GGEDPKLMLDG = 0;
		HAJCOEAJGFA = 0;
		PLFGKLGCOMD = 0;
		JGICDIHKFFO = 0;
		if (NAEEIFNFBBO.ECGKBJEKPPJ <= 0)
		{
			return;
		}
		if (OBILFNAJGNG[1] == null)
		{
			for (int i = 1; i <= 2; i++)
			{
				AKALIKCNOHD[i] = Resources.Load("Particles/Explosion0" + i) as GameObject;
			}
			for (int j = 0; j <= 1; j++)
			{
				HNEFJNNJKDC[j] = Resources.Load("Particles/Firework0" + j) as GameObject;
			}
			for (int k = 1; k <= 1; k++)
			{
				OBILFNAJGNG[k] = Resources.Load("Particles/Spurt0" + k) as GameObject;
			}
			for (int l = 1; l <= 3; l++)
			{
				BBFIIDNBKCO[l] = Resources.Load("Particles/Puddle0" + l) as GameObject;
			}
			DDCHCKFKLKH = Resources.Load("Particles/Cloud") as GameObject;
			OEFDABFOCJJ = Resources.Load("Particles/Shards") as GameObject;
			BLGEKPMKLHO = Resources.Load("Particles/Puddle_Shards") as GameObject;
			MCGOHCJLKBP = Resources.Load("Particles/Thumbtacks") as GameObject;
			HJOOCDPMOFP = Resources.Load("Particles/Hole") as GameObject;
		}
		AABNMPIJODF = NJBJIIIACEP.NBBBLJDBLNM * 2;
		if (AABNMPIJODF < 6)
		{
			AABNMPIJODF = 6;
		}
		if (AABNMPIJODF > 30)
		{
			AABNMPIJODF = 30;
		}
		if (NAEEIFNFBBO.ECGKBJEKPPJ >= 2)
		{
			AABNMPIJODF *= NAEEIFNFBBO.ECGKBJEKPPJ;
		}
		HGLADILOIJA = new MEHJAJJNHLL[AABNMPIJODF + 1];
		for (int m = 0; m <= AABNMPIJODF; m++)
		{
			HGLADILOIJA[m] = new MEHJAJJNHLL();
			HGLADILOIJA[m].PLFGKLGCOMD = m;
		}
	}

	public static void MDFJMAEDJMG(int ELJKCOHGBBD, int DCLCPHCJGKH, Color OLMMBNEKBAJ, float JCPCBMOMLBD, GameObject EIDCOOPJIJE, float DPBNKMPJJOJ, float NKEMECHAEEJ, float KLNFFHLCNKF, float EDEIGDNEICF = 0f, float LNJHLMLIHAI = 0f, float CMIKKPKKOBP = 0f, int DNFIGMLCGGE = 1)
	{
		if (OLMMBNEKBAJ == Color.red && NAEEIFNFBBO.AMAMBNMABPE == 0)
		{
			DCLCPHCJGKH = 0;
		}
		if (NAEEIFNFBBO.ECGKBJEKPPJ <= 1 && ELJKCOHGBBD >= 2)
		{
			ELJKCOHGBBD = 1;
		}
		if (NAEEIFNFBBO.ECGKBJEKPPJ == 2 && ELJKCOHGBBD > 2)
		{
			ELJKCOHGBBD = 2;
		}
		if (DCLCPHCJGKH > 0)
		{
			int num = 1;
			if (ELJKCOHGBBD == 1)
			{
				num = NAEEIFNFBBO.PMEEFNOLAGF(0, 3);
			}
			int cHMHJJNEMKB = DCLCPHCJGKH;
			if (num <= 1)
			{
				BLJNNEDCMEI(cHMHJJNEMKB, OLMMBNEKBAJ, JCPCBMOMLBD * Random.Range(0.75f, 1.25f), EIDCOOPJIJE, DPBNKMPJJOJ, NKEMECHAEEJ, KLNFFHLCNKF, EDEIGDNEICF, LNJHLMLIHAI * Random.Range(0.75f, 1.25f), CMIKKPKKOBP * Random.Range(0.75f, 1.25f), DNFIGMLCGGE);
			}
			if (ELJKCOHGBBD == 2)
			{
				num = NAEEIFNFBBO.PMEEFNOLAGF(2, 3);
			}
			if (num == 0 || num == 2 || ELJKCOHGBBD == 3)
			{
				cHMHJJNEMKB = DCLCPHCJGKH;
				float t = Random.Range(0.25f, 0.5f);
				BLJNNEDCMEI(cHMHJJNEMKB, Color.Lerp(OLMMBNEKBAJ, Color.white, t), JCPCBMOMLBD * Random.Range(0.75f, 1.25f), EIDCOOPJIJE, DPBNKMPJJOJ + Random.Range(-0.5f, 0.5f), NKEMECHAEEJ + Random.Range(-0.5f, 0.5f), KLNFFHLCNKF + Random.Range(-0.5f, 0.5f), EDEIGDNEICF, LNJHLMLIHAI * Random.Range(0.75f, 1.25f), CMIKKPKKOBP * Random.Range(0.75f, 1.25f), DNFIGMLCGGE);
			}
			if (ELJKCOHGBBD == 2)
			{
				num = NAEEIFNFBBO.PMEEFNOLAGF(1, 3);
			}
			if (num == 3 || ELJKCOHGBBD == 3)
			{
				cHMHJJNEMKB = DCLCPHCJGKH;
				float t = Random.Range(0.1f, 0.2f);
				BLJNNEDCMEI(cHMHJJNEMKB, Color.Lerp(OLMMBNEKBAJ, Color.black, t), JCPCBMOMLBD * Random.Range(0.75f, 1.25f), EIDCOOPJIJE, DPBNKMPJJOJ + Random.Range(-0.5f, 0.5f), NKEMECHAEEJ + Random.Range(-0.5f, 0.5f), KLNFFHLCNKF + Random.Range(-0.5f, 0.5f), EDEIGDNEICF, LNJHLMLIHAI * Random.Range(0.75f, 1.25f), CMIKKPKKOBP * Random.Range(0.75f, 1.25f), DNFIGMLCGGE);
			}
		}
	}

	public static int LCKFBFKPFOA(float MMBJPONJJGM, float EJOKLBHLEEJ, float FNFJENPGCHM, int GAKMCCCAIGM = 0)
	{
		int result = 0;
		float num = 9999f;
		for (int i = 1; i <= AABNMPIJODF; i++)
		{
			if (HGLADILOIJA[i].IMJHCHECCED > 0f && (HGLADILOIJA[i].BPJFLJPKKJK == GAKMCCCAIGM || GAKMCCCAIGM == 0))
			{
				float num2 = NAEEIFNFBBO.FHPCDHIGILG(MMBJPONJJGM, FNFJENPGCHM, HGLADILOIJA[i].NJDGEELLAKG, HGLADILOIJA[i].BMFDFFLPBOJ);
				num2 += Mathf.Abs(EJOKLBHLEEJ - HGLADILOIJA[i].FNNBCDPJBIO);
				if (num2 < num)
				{
					result = i;
					num = num2;
				}
			}
		}
		return result;
	}

	public static void FBKEKLILGIP(DFOGOCNBECG OAAMGFLINOB, float FPLEMEKHJLD = 1f, int KPJANCMHICM = 1)
	{
		if (AABNMPIJODF > 0)
		{
			for (int i = 1; i <= AABNMPIJODF; i++)
			{
				HGLADILOIJA[i].FBKEKLILGIP(OAAMGFLINOB, FPLEMEKHJLD, KPJANCMHICM);
			}
		}
	}
}

using UnityEngine;

public static class NJBJIIIACEP
{
	public static int NBBBLJDBLNM;

	public static int KLDJKHPCDHM = 100;

	public static int BOLKAGBPGAG = 30;

	public static int KJELLNJFNGO;

	public static int MLLALIOOPEP;

	public static DFOGOCNBECG[] OAAMGFLINOB;

	public static int JNLGHOOJNND = 2;

	public static DLNHHGFNIIG[] DCAFAIGGFCC;

	public static int OCHONNCHPEK(int OOIKJBHDKDK)
	{
		int result = 0;
		for (int i = 1; i <= NBBBLJDBLNM; i++)
		{
			if (OAAMGFLINOB[i].AHBNKMMMGFI >= 0f && OAAMGFLINOB[i].GOOKPABIPBC == OOIKJBHDKDK)
			{
				result = i;
			}
		}
		return result;
	}

	public static int BMGHFENAOIM(int CKGFHIHJJEI = 0)
	{
		int num = 0;
		for (int i = 1; i <= NBBBLJDBLNM; i++)
		{
			if (OAAMGFLINOB[i].AHBNKMMMGFI > 0f && OAAMGFLINOB[i].OJAJENJLBMF >= 0 && ((OAAMGFLINOB[i].FIEMGOLBHIO == CKGFHIHJJEI && OAAMGFLINOB[i].MGPDGDCIBGC == 0f) || CKGFHIHJJEI == 0))
			{
				num++;
			}
		}
		return num;
	}

	public static int GJAANEOHMHG(int CKGFHIHJJEI = 0)
	{
		int num = 0;
		for (int i = 1; i <= NBBBLJDBLNM; i++)
		{
			if (OAAMGFLINOB[i].AHBNKMMMGFI > 0f && ((OAAMGFLINOB[i].FIEMGOLBHIO == CKGFHIHJJEI && OAAMGFLINOB[i].MGPDGDCIBGC == 0f) || CKGFHIHJJEI == 0))
			{
				num++;
			}
		}
		return num;
	}

	public static void PEKFEEFCGKK()
	{
		if (FFCEGMEAIBP.LOBDMDPMFLK != 1 && NAEEIFNFBBO.AGEJNDBOGKF > 0)
		{
			NBLEJALJDLF();
		}
		for (KJELLNJFNGO = 1; KJELLNJFNGO <= NBBBLJDBLNM; KJELLNJFNGO++)
		{
			if (FFCEGMEAIBP.LOBDMDPMFLK != 0)
			{
				OAAMGFLINOB[KJELLNJFNGO].LCAJNIOJAPG();
			}
			if (OAAMGFLINOB[KJELLNJFNGO].AHBNKMMMGFI > 0f)
			{
				OAAMGFLINOB[KJELLNJFNGO].NCOEPCFFBJA();
				OAAMGFLINOB[KJELLNJFNGO].JCAKMBCFLCK();
				OAAMGFLINOB[KJELLNJFNGO].NNNNEHCGICG();
			}
		}
		for (KJELLNJFNGO = 1; KJELLNJFNGO <= NBBBLJDBLNM; KJELLNJFNGO++)
		{
			if (OAAMGFLINOB[KJELLNJFNGO].AHBNKMMMGFI > 0f)
			{
				OAAMGFLINOB[KJELLNJFNGO].DNOMKDPFLGA();
				OAAMGFLINOB[KJELLNJFNGO].JLPLEOBKPCD();
				OAAMGFLINOB[KJELLNJFNGO].BBICLKGGIGB();
			}
			if (OAAMGFLINOB[KJELLNJFNGO].AHBNKMMMGFI > 1f && KJELLNJFNGO != MLLALIOOPEP && NEGAFEHECNL.LODPJDDLEKI == 0 && (OAAMGFLINOB[KJELLNJFNGO].HKOIIFOKMAG() > 0 || FFCEGMEAIBP.LOBDMDPMFLK == 0))
			{
				int num = 0;
				if (OAAMGFLINOB[KJELLNJFNGO].PMENJEBIMMP() != 0)
				{
					num = 1;
				}
				if (OAAMGFLINOB[KJELLNJFNGO].NLDPMDNKGIC == 55 && OAAMGFLINOB[KJELLNJFNGO].FDIDJMFDFBO >= 71f)
				{
					num = 1;
				}
				if (World.arenaShape == 0 && FFCEGMEAIBP.LOBDMDPMFLK == 2 && OAAMGFLINOB[KJELLNJFNGO].OJAJENJLBMF < 0 && OAAMGFLINOB[KJELLNJFNGO].DPHHFKLDOOG == 0 && OAAMGFLINOB[KJELLNJFNGO].MKKDHANKPEN == 0 && OAAMGFLINOB[KJELLNJFNGO].NPBPNPLCAKA == 0)
				{
					float num2 = 2500f;
					if (NAEEIFNFBBO.ECGKBJEKPPJ >= 2)
					{
						num2 *= 2f;
					}
					if (NAEEIFNFBBO.ECGKBJEKPPJ >= 3)
					{
						num2 *= 2f;
					}
					if (NAEEIFNFBBO.ECGKBJEKPPJ >= 4)
					{
						num2 *= 2f;
					}
					if (OAAMGFLINOB[KJELLNJFNGO].MGPDGDCIBGC > num2)
					{
						num = 1;
					}
				}
				if (num > 0)
				{
					OAAMGFLINOB[KJELLNJFNGO].KGDDAIEPJOE();
				}
			}
		}
	}

	public static void NBLEJALJDLF()
	{
		int num = 20000 * NAEEIFNFBBO.LPNCPCPAIAF * NBBBLJDBLNM;
		if (NAEEIFNFBBO.AGEJNDBOGKF > 1)
		{
			num /= NAEEIFNFBBO.AGEJNDBOGKF;
		}
		if (MLLALIOOPEP > 0 && OAAMGFLINOB[MLLALIOOPEP].FIEMGOLBHIO == 1 && OAAMGFLINOB[MLLALIOOPEP].AHBNKMMMGFI > 0f && OAAMGFLINOB[MLLALIOOPEP].MGPDGDCIBGC == 0f && OAAMGFLINOB[MLLALIOOPEP].NNMDEFLLNBF > 0 && OAAMGFLINOB[MLLALIOOPEP].HLGALFAGDGC > OAAMGFLINOB[OAAMGFLINOB[MLLALIOOPEP].NNMDEFLLNBF].HLGALFAGDGC)
		{
			if (NAEEIFNFBBO.EALPMJIAPLA >= 4)
			{
				num /= 2;
			}
			if (NAEEIFNFBBO.EALPMJIAPLA >= 5)
			{
				num /= 2;
			}
		}
		if (FFCEGMEAIBP.NJPKCMBLMLG == -1095)
		{
			num = 100;
		}
		int num2 = NAEEIFNFBBO.PMEEFNOLAGF(0, num, 1);
		if (NAEEIFNFBBO.GAABAPFHBPM == 0 && Input.GetKey(KeyCode.I) && HKJOAJOKOIJ.LMADDGDMBGB == 0f)
		{
			num2 = 0;
			CHLPMKEGJBJ.DNNPEAOCDOG(CHLPMKEGJBJ.IKONDJPBOGP[0], 1f);
			HKJOAJOKOIJ.LMADDGDMBGB = 10f;
		}
		if (num2 == 0 && NAEEIFNFBBO.AGEJNDBOGKF > 0 && NBBBLJDBLNM < NAEEIFNFBBO.ILLMCDIFFON)
		{
			if (FFCEGMEAIBP.LOBDMDPMFLK != 0 && FFCEGMEAIBP.OHBEGHIIHJB == 0)
			{
				OMBCCDEAEKP();
			}
			if (FFCEGMEAIBP.LOBDMDPMFLK == 0)
			{
				EIJLPNPHCNC();
			}
		}
	}

	public static Vector3 MGGKCJIBJLC(int GMJKGKDFHOH, int BKGEIICGDKO = 0)
	{
		float num = 0f;
		float num2 = 0f;
		float num3 = 0f;
		float num4 = 0f;
		for (int i = 1; i <= NBBBLJDBLNM; i++)
		{
			if ((GMJKGKDFHOH == 0 || (GMJKGKDFHOH == 1 && OAAMGFLINOB[i].KGELHDKDHFM() > 0)) && (OAAMGFLINOB[i].AHBNKMMMGFI >= 2f || BKGEIICGDKO > 0))
			{
				num4 += 1f;
				num2 = ((BKGEIICGDKO <= 0) ? (num2 + OAAMGFLINOB[i].FNNBCDPJBIO) : ((BLNKDHIGFAN.BPJFLJPKKJK != -1) ? (num2 + (OAAMGFLINOB[i].FNNBCDPJBIO + 9f * OAAMGFLINOB[i].JNLAJNFCDHA)) : (num2 + (OAAMGFLINOB[i].DFINJNKKMFL(3) - 2f))));
				num += OAAMGFLINOB[i].NJDGEELLAKG;
				num3 += OAAMGFLINOB[i].BMFDFFLPBOJ;
			}
		}
		if (num4 > 0f)
		{
			return new Vector3(num / num4, num2 / num4, num3 / num4);
		}
		return new Vector3(0f, 0f, 0f);
	}

	public static int GFPNAAGLIPK()
	{
		int result = 0;
		for (int i = 1; i <= NBBBLJDBLNM; i++)
		{
			if (OAAMGFLINOB[i].GOOKPABIPBC == Characters.star && OAAMGFLINOB[i].AHBNKMMMGFI > 1f && OAAMGFLINOB[i].MGPDGDCIBGC == 0f)
			{
				result = i;
			}
		}
		return result;
	}

	public static int DFLLBNMHHIH(int IMDNPIKCPMD, int LGKGPDCGGCG = 0)
	{
		int num = IIACAIINEKD(0, IMDNPIKCPMD, LGKGPDCGGCG);
		if (num == 0 && NBBBLJDBLNM < NAEEIFNFBBO.ILLMCDIFFON && NBBBLJDBLNM < KLDJKHPCDHM)
		{
			Debug.Log("Increasing array to " + (OAAMGFLINOB.Length + 1) + " to add new player");
			DFOGOCNBECG[] array = new DFOGOCNBECG[OAAMGFLINOB.Length + 1];
			for (int i = 0; i <= NBBBLJDBLNM; i++)
			{
				array[i] = OAAMGFLINOB[i];
			}
			OAAMGFLINOB = array;
			NBBBLJDBLNM++;
			num = NBBBLJDBLNM;
			OAAMGFLINOB[NBBBLJDBLNM] = new DFOGOCNBECG();
			OAAMGFLINOB[NBBBLJDBLNM].ICGNAJFLAHL(NBBBLJDBLNM, IMDNPIKCPMD, LGKGPDCGGCG);
		}
		else
		{
			Debug.Log("No room to add new player!");
		}
		return num;
	}

	public static int EIJLPNPHCNC(int MCKODPFGAGM = 0, float EIEJIKMJHGG = 0f, float DHPENINMOHP = 0f, float DDBIEEDPMNO = 0f)
	{
		int num = 0;
		int num2 = 0;
		if (MCKODPFGAGM == 0)
		{
			do
			{
				MCKODPFGAGM = NAEEIFNFBBO.PMEEFNOLAGF(1, Characters.no_chars);
				Character character = Characters.c[MCKODPFGAGM];
				num = 1;
				num2++;
				if (NAEEIFNFBBO.CBMHGKFFHJE > 0 && character.fed == 0)
				{
					num = 0;
				}
				if (NAEEIFNFBBO.CBMHGKFFHJE > 0 && MCKODPFGAGM == Characters.star)
				{
					num = 0;
				}
				if (num > 0 && OCHONNCHPEK(MCKODPFGAGM) > 0)
				{
					num = 0;
				}
			}
			while (MCKODPFGAGM > 0 && num2 < 1000 && num == 0);
			if (num2 >= 1000)
			{
				MCKODPFGAGM = 0;
			}
		}
		int num3 = 0;
		if (MCKODPFGAGM > 0 && OCHONNCHPEK(MCKODPFGAGM) == 0)
		{
			num3 = DFLLBNMHHIH(MCKODPFGAGM);
			if (num3 > 0)
			{
				OAAMGFLINOB[num3].GKONFGJJKMO(EIEJIKMJHGG, DHPENINMOHP, DDBIEEDPMNO);
			}
		}
		return num3;
	}

	public static void PKGACKAGENN(int KJELLNJFNGO, int GKNIAFAOLJK = 0, int IOOEGAFELJM = 0)
	{
		for (int i = 1; i <= NBBBLJDBLNM; i++)
		{
			OAAMGFLINOB[i].JBDALHOJNLL(KJELLNJFNGO, GKNIAFAOLJK, IOOEGAFELJM);
		}
	}

	public static void PGOCNBKINLO()
	{
		int[] array = new int[5];
		for (KJELLNJFNGO = 1; KJELLNJFNGO <= JNLGHOOJNND; KJELLNJFNGO++)
		{
			DCAFAIGGFCC[KJELLNJFNGO].NNMDEFLLNBF = 0;
			if (FFCEGMEAIBP.LOBDMDPMFLK >= 2 || FFCEGMEAIBP.LOBDMDPMFLK == 0)
			{
				if (KJELLNJFNGO == 1 && DCAFAIGGFCC[KJELLNJFNGO].NNMDEFLLNBF == 0 && FFCEGMEAIBP.LOBDMDPMFLK != 0)
				{
					for (int i = 1; i <= NBBBLJDBLNM; i++)
					{
						if (OAAMGFLINOB[i].FIEMGOLBHIO == 1 && DCAFAIGGFCC[KJELLNJFNGO].NNMDEFLLNBF == 0)
						{
							DCAFAIGGFCC[KJELLNJFNGO].NNMDEFLLNBF = i;
						}
					}
				}
				if (KJELLNJFNGO == 2 && DCAFAIGGFCC[1].NNMDEFLLNBF > 0 && OAAMGFLINOB[DCAFAIGGFCC[1].NNMDEFLLNBF].NNMDEFLLNBF > 0 && OAAMGFLINOB[OAAMGFLINOB[DCAFAIGGFCC[1].NNMDEFLLNBF].NNMDEFLLNBF].OJAJENJLBMF < 0)
				{
					DCAFAIGGFCC[KJELLNJFNGO].NNMDEFLLNBF = OAAMGFLINOB[DCAFAIGGFCC[1].NNMDEFLLNBF].NNMDEFLLNBF;
				}
				if ((FFCEGMEAIBP.LOBDMDPMFLK == 0 || NAEEIFNFBBO.CBMHGKFFHJE == 1) && MLLALIOOPEP > 0 && OAAMGFLINOB[MLLALIOOPEP].OJAJENJLBMF >= 0 && KJELLNJFNGO == 1)
				{
					DCAFAIGGFCC[KJELLNJFNGO].NNMDEFLLNBF = MLLALIOOPEP;
				}
				if (KJELLNJFNGO == 1 && DCAFAIGGFCC[KJELLNJFNGO].NNMDEFLLNBF > 0 && OAAMGFLINOB[DCAFAIGGFCC[KJELLNJFNGO].NNMDEFLLNBF].OJAJENJLBMF >= 0)
				{
					array[OAAMGFLINOB[DCAFAIGGFCC[KJELLNJFNGO].NNMDEFLLNBF].OJAJENJLBMF] = KJELLNJFNGO;
				}
				if (DCAFAIGGFCC[KJELLNJFNGO].NNMDEFLLNBF == 0 || OAAMGFLINOB[DCAFAIGGFCC[KJELLNJFNGO].NNMDEFLLNBF].OJAJENJLBMF < 0)
				{
					for (int j = 0; j <= HKJOAJOKOIJ.NGCNKGDDKGF; j++)
					{
						if (HKJOAJOKOIJ.NAADDLFFIHG[j].AHBNKMMMGFI > 0 && HKJOAJOKOIJ.NAADDLFFIHG[j].BPJFLJPKKJK >= 0 && HKJOAJOKOIJ.NAADDLFFIHG[j].FOAPDJMIFGP > 0 && HKJOAJOKOIJ.NAADDLFFIHG[j].FOAPDJMIFGP <= NBBBLJDBLNM && array[j] == 0)
						{
							DCAFAIGGFCC[KJELLNJFNGO].NNMDEFLLNBF = HKJOAJOKOIJ.NAADDLFFIHG[j].FOAPDJMIFGP;
							array[j] = KJELLNJFNGO;
							break;
						}
					}
				}
			}
			if (FFCEGMEAIBP.GDBPJFKNEOP > 360f)
			{
				if (KJELLNJFNGO == 1 && FFCEGMEAIBP.AJNEKDKHLMF > 15f && FFCEGMEAIBP.AJNEKDKHLMF < 95f)
				{
					DCAFAIGGFCC[KJELLNJFNGO].NNMDEFLLNBF = 0;
				}
				if (KJELLNJFNGO == 2 && FFCEGMEAIBP.AJNEKDKHLMF >= 20f)
				{
					DCAFAIGGFCC[KJELLNJFNGO].NNMDEFLLNBF = 0;
				}
			}
			else
			{
				if (KJELLNJFNGO == 3 && FFCEGMEAIBP.AJNEKDKHLMF > 15f && FFCEGMEAIBP.AJNEKDKHLMF < 95f)
				{
					DCAFAIGGFCC[KJELLNJFNGO].NNMDEFLLNBF = 0;
				}
				if (KJELLNJFNGO == 4 && FFCEGMEAIBP.AJNEKDKHLMF >= 20f)
				{
					DCAFAIGGFCC[KJELLNJFNGO].NNMDEFLLNBF = 0;
				}
			}
			if (HKJOAJOKOIJ.NAADDLFFIHG[0].AHBNKMMMGFI > 0 && HKJOAJOKOIJ.NAADDLFFIHG[0].BPJFLJPKKJK == 0 && HKJOAJOKOIJ.NAADDLFFIHG[0].FOAPDJMIFGP > 0 && KJELLNJFNGO >= 3 && KJELLNJFNGO <= 4)
			{
				DCAFAIGGFCC[KJELLNJFNGO].NNMDEFLLNBF = 0;
			}
			if (BLNKDHIGFAN.EJAPALGEFCL != null && BLNKDHIGFAN.EJAPALGEFCL.activeSelf && KJELLNJFNGO == 2)
			{
				DCAFAIGGFCC[KJELLNJFNGO].NNMDEFLLNBF = 0;
			}
			DCAFAIGGFCC[KJELLNJFNGO].DIJBHIAAIOF();
		}
	}

	public static void BGIDMGILIEG()
	{
		FFCEGMEAIBP.OOMNLEIFFHM();
		PIMGMPBCODM(FFCEGMEAIBP.EHIDHAPMAKG);
		Characters.fed = -1;
		for (KJELLNJFNGO = 1; KJELLNJFNGO <= NBBBLJDBLNM; KJELLNJFNGO++)
		{
			OAAMGFLINOB[KJELLNJFNGO].ICGNAJFLAHL(KJELLNJFNGO, FFCEGMEAIBP.NMMABDGIJNC[KJELLNJFNGO], FFCEGMEAIBP.DJCDPNPLICD[KJELLNJFNGO]);
			if (OAAMGFLINOB[KJELLNJFNGO].FIEMGOLBHIO == 1 && Characters.fed < 0)
			{
				Characters.fed = OAAMGFLINOB[KJELLNJFNGO].EMDMDLNJFKP.fed;
			}
			if (OAAMGFLINOB[KJELLNJFNGO].FIEMGOLBHIO == 1 && OAAMGFLINOB[KJELLNJFNGO].EMDMDLNJFKP.fed != Characters.fed)
			{
				Characters.fed = 0;
			}
		}
		if (Characters.fed < 0)
		{
			Characters.fed = 0;
		}
		Debug.Log("Hosting fed identified as " + Characters.fed);
		if (LIPNHOMGGHF.FAKHAFKOBPB == 50 && FFCEGMEAIBP.OLJFOJOLLOM >= 0 && NAEEIFNFBBO.CCHJELGOHLG > 0)
		{
			LACGAAEHEOL();
		}
		if (LIPNHOMGGHF.FAKHAFKOBPB == 50 && NAEEIFNFBBO.EHHNKPOAAFP > 0 && HAPFAOIMGOL.CCFGHKNBOEL >= 2 && ((FFCEGMEAIBP.EBMPAEBEMNE >= 0 && World.arenaShape > 0 && World.crowdSize > 0f) || World.location == 2 || World.location == 5 || (FFCEGMEAIBP.NJPKCMBLMLG >= 991 && FFCEGMEAIBP.NJPKCMBLMLG <= 997)))
		{
			MNDONJNAHOC();
		}
		FFCEGMEAIBP.JPBHIEOKODO = FFCEGMEAIBP.BCENJCEONEB();
		FFCEGMEAIBP.LCCCCENGFOK = FFCEGMEAIBP.NBBNHLHOKLM();
		FFCEGMEAIBP.FFABCMJINFF = FFCEGMEAIBP.LCCCCENGFOK;
		FFCEGMEAIBP.ODGCKCPJMJK = BMGHFENAOIM();
		FFCEGMEAIBP.MJNCOHDHJKB = GJAANEOHMHG(1);
		FFCEGMEAIBP.KKBGDHCDGMB = 0;
		if (LIPNHOMGGHF.FAKHAFKOBPB == 50 && FFCEGMEAIBP.OLJFOJOLLOM == -2)
		{
			FFCEGMEAIBP.KKBGDHCDGMB = FFCEGMEAIBP.LCCCCENGFOK;
			int size = Characters.fedData[Characters.fed].size;
			if (Characters.fed > 0 && FFCEGMEAIBP.LCCCCENGFOK + FFCEGMEAIBP.KKBGDHCDGMB > size)
			{
				FFCEGMEAIBP.KKBGDHCDGMB = size - FFCEGMEAIBP.LCCCCENGFOK;
				Debug.Log("Limiting surprises to " + FFCEGMEAIBP.KKBGDHCDGMB + " because sizeLimit=" + size);
			}
			FFCEGMEAIBP.HNJHMLINNFL(FFCEGMEAIBP.KKBGDHCDGMB);
			FFCEGMEAIBP.FFABCMJINFF += FFCEGMEAIBP.KKBGDHCDGMB;
		}
		if (FFCEGMEAIBP.LOBDMDPMFLK != 2)
		{
			return;
		}
		for (int i = 1; i <= NBBBLJDBLNM; i++)
		{
			if (OAAMGFLINOB[i].GOOKPABIPBC != Characters.star)
			{
				OAAMGFLINOB[i].NNMDEFLLNBF = OAAMGFLINOB[i].CJHCBFMPMHI(OAAMGFLINOB[i].NJDGEELLAKG, OAAMGFLINOB[i].BMFDFFLPBOJ, 1);
			}
		}
	}

	public static void PIMGMPBCODM(int KIFCIBLMKIA = 0)
	{
		NBBBLJDBLNM = KIFCIBLMKIA;
		if (NBBBLJDBLNM > NAEEIFNFBBO.ILLMCDIFFON)
		{
			NBBBLJDBLNM = NAEEIFNFBBO.ILLMCDIFFON;
		}
		OAAMGFLINOB = new DFOGOCNBECG[NBBBLJDBLNM + 1];
		MLLALIOOPEP = 0;
		FFCEGMEAIBP.DEEBHEHHPLF = 0;
		for (KJELLNJFNGO = 0; KJELLNJFNGO <= NBBBLJDBLNM; KJELLNJFNGO++)
		{
			OAAMGFLINOB[KJELLNJFNGO] = new DFOGOCNBECG();
		}
		OAAMGFLINOB[0].EMDMDLNJFKP = Characters.c[0];
	}

	public static void OBNLOCICEEO()
	{
		PIMGMPBCODM();
		DFLLBNMHHIH(Characters.star);
		Character character = Characters.c[Characters.star];
		float num = -90f;
		float nFMCPEMDANC = 8f;
		for (int i = 0; i <= HKJOAJOKOIJ.NGCNKGDDKGF; i++)
		{
			if (HKJOAJOKOIJ.NAADDLFFIHG[i].AHBNKMMMGFI <= 0 || HKJOAJOKOIJ.NAADDLFFIHG[i].GOOKPABIPBC <= 0 || HKJOAJOKOIJ.NAADDLFFIHG[i].GOOKPABIPBC == Characters.star)
			{
				continue;
			}
			Character character2 = Characters.c[HKJOAJOKOIJ.NAADDLFFIHG[i].GOOKPABIPBC];
			if (character2.dead > 0)
			{
				continue;
			}
			int num2 = 2;
			if (character2.FCLMBNCBFLE(Characters.star) < 0)
			{
				num2 = 1;
			}
			if (num2 <= 0)
			{
				continue;
			}
			Debug.Log("Adding " + character2.name + " as multiplayer at port" + i);
			if (character2.location != World.location)
			{
				if (num2 == 2)
				{
					num += 45f;
					float eIEJIKMJHGG = character.x + NAEEIFNFBBO.PDOBPEFCMCK(character.angle + num, nFMCPEMDANC);
					float dDBIEEDPMNO = character.z + NAEEIFNFBBO.GPMMBFPCFFL(character.angle + num, nFMCPEMDANC);
					character2.IBPHHBIPICL(World.location, eIEJIKMJHGG, dDBIEEDPMNO, character.angle);
				}
				else
				{
					character2.IBPHHBIPICL(World.location);
				}
				character2.anim = 0;
			}
			if (OCHONNCHPEK(character2.id) == 0)
			{
				DFLLBNMHHIH(character2.id);
			}
		}
		for (KJELLNJFNGO = 1; KJELLNJFNGO <= Characters.no_chars; KJELLNJFNGO++)
		{
			Character character3 = Characters.c[KJELLNJFNGO];
			if (KJELLNJFNGO != Characters.star)
			{
				int num3 = 0;
				if (character3.promo > 0)
				{
					num3 = 1;
				}
				if ((KJELLNJFNGO == character.relationship[1] || KJELLNJFNGO == character.relationship[2]) && character3.location != World.location && character3.dead == 0)
				{
					num = character.angle + (float)NAEEIFNFBBO.CFPJBJFFJFH(-45, 45);
					float eIEJIKMJHGG2 = character.x + NAEEIFNFBBO.PDOBPEFCMCK(num, 8f);
					float dDBIEEDPMNO2 = character.z + NAEEIFNFBBO.GPMMBFPCFFL(num, 8f);
					character3.IBPHHBIPICL(character.location, eIEJIKMJHGG2, dDBIEEDPMNO2, num);
					character3.anim = 0;
					num3 = 1;
				}
				if (character3.location == World.location && ((NBBBLJDBLNM < NAEEIFNFBBO.ILLMCDIFFON && NBBBLJDBLNM < 20) || num3 > 0) && OCHONNCHPEK(KJELLNJFNGO) == 0)
				{
					DFLLBNMHHIH(KJELLNJFNGO);
				}
			}
		}
		for (KJELLNJFNGO = 1; KJELLNJFNGO <= NBBBLJDBLNM; KJELLNJFNGO++)
		{
			if (OAAMGFLINOB[KJELLNJFNGO].NLDPMDNKGIC != 54)
			{
				OAAMGFLINOB[KJELLNJFNGO].BBHALEDLHNB();
			}
		}
	}

	public static void BBICLKGGIGB()
	{
		for (KJELLNJFNGO = 1; KJELLNJFNGO <= NBBBLJDBLNM; KJELLNJFNGO++)
		{
			OAAMGFLINOB[KJELLNJFNGO].BBICLKGGIGB();
		}
	}

	public static int OMBCCDEAEKP(int MCKODPFGAGM = 0, int HEAKPPFOIIM = 0, int GINFFLPGIMF = 0)
	{
		Debug.Log("Adding intruder");
		int num = 0;
		int num2 = 0;
		if (MCKODPFGAGM == 0 && HEAKPPFOIIM == 0 && GINFFLPGIMF == 0 && NAEEIFNFBBO.PMEEFNOLAGF(0, 10) > 0)
		{
			int num3;
			do
			{
				num3 = NAEEIFNFBBO.PMEEFNOLAGF(1, NBBBLJDBLNM);
				num2++;
				num = 1;
				if (OAAMGFLINOB[num3].KGELHDKDHFM() == 0)
				{
					num = 0;
				}
			}
			while (num3 > 0 && num2 < 100 && num == 0);
			if (num2 >= 100)
			{
				num3 = 0;
			}
			if (num3 > 0)
			{
				DFOGOCNBECG dFOGOCNBECG = OAAMGFLINOB[num3];
				Debug.Log("Interfering with interest in " + dFOGOCNBECG.EMDMDLNJFKP.name);
				if (dFOGOCNBECG.AHBNKMMMGFI > 0f && dFOGOCNBECG.KGELHDKDHFM() > 0)
				{
					HEAKPPFOIIM = num3;
					if (dFOGOCNBECG.NNMDEFLLNBF > 0 && dFOGOCNBECG.NEMJMNEGAAH(dFOGOCNBECG.NNMDEFLLNBF) == 0)
					{
						GINFFLPGIMF = dFOGOCNBECG.NNMDEFLLNBF;
						if (OAAMGFLINOB[dFOGOCNBECG.NNMDEFLLNBF].KGELHDKDHFM() > 0 && OAAMGFLINOB[dFOGOCNBECG.NNMDEFLLNBF].HLGALFAGDGC < dFOGOCNBECG.HLGALFAGDGC && NAEEIFNFBBO.PMEEFNOLAGF(0, 3) > 0)
						{
							GINFFLPGIMF = HEAKPPFOIIM;
							HEAKPPFOIIM = dFOGOCNBECG.NNMDEFLLNBF;
							Debug.Log("Switching to help weaker opponent " + OAAMGFLINOB[HEAKPPFOIIM].EMDMDLNJFKP.name);
						}
					}
				}
			}
			else
			{
				Debug.Log("Interfering with no agenda");
			}
			if (NAEEIFNFBBO.EALPMJIAPLA >= 4 && MLLALIOOPEP > 0 && OAAMGFLINOB[MLLALIOOPEP].FIEMGOLBHIO == 1 && OAAMGFLINOB[MLLALIOOPEP].AHBNKMMMGFI > 0f && OAAMGFLINOB[MLLALIOOPEP].MGPDGDCIBGC == 0f && NAEEIFNFBBO.PMEEFNOLAGF(0, 5 - NAEEIFNFBBO.EALPMJIAPLA) == 0)
			{
				GINFFLPGIMF = MLLALIOOPEP;
				if (OAAMGFLINOB[MLLALIOOPEP].NNMDEFLLNBF > 0)
				{
					HEAKPPFOIIM = OAAMGFLINOB[MLLALIOOPEP].NNMDEFLLNBF;
				}
				if (HEAKPPFOIIM == MLLALIOOPEP)
				{
					HEAKPPFOIIM = 0;
				}
			}
		}
		int num4 = 0;
		if (FFCEGMEAIBP.LOBDMDPMFLK != 0)
		{
			num4 = -1;
			if (NAEEIFNFBBO.BNCCMMLOIML > 0 && FFCEGMEAIBP.DEEBHEHHPLF > 0 && NAEEIFNFBBO.PMEEFNOLAGF(0, 10) == 0)
			{
				num4 = 3;
			}
			if (NAEEIFNFBBO.PMEEFNOLAGF(0, 10) == 0)
			{
				num4 = 1;
			}
		}
		if (MCKODPFGAGM == 0)
		{
			do
			{
				MCKODPFGAGM = NAEEIFNFBBO.PMEEFNOLAGF(1, Characters.no_chars);
				if (Characters.fed > 0 && NAEEIFNFBBO.PMEEFNOLAGF(0, 9) > 0)
				{
					MCKODPFGAGM = Characters.fedData[Characters.fed].LNODBEMGJCD();
				}
				Character character = Characters.c[MCKODPFGAGM];
				num = 1;
				num2++;
				if (HEAKPPFOIIM > 0 && (num4 != 1 || FFCEGMEAIBP.OLJFOJOLLOM > 0))
				{
					Character character2 = Characters.c[OAAMGFLINOB[HEAKPPFOIIM].GOOKPABIPBC];
					if (character.FCLMBNCBFLE(character2.id) <= 0 && character.heel != character2.heel && NAEEIFNFBBO.PMEEFNOLAGF(0, 5) > 0)
					{
						num = 0;
					}
					if (character.FCLMBNCBFLE(character2.id) < 0 && NAEEIFNFBBO.PMEEFNOLAGF(0, 9) > 0)
					{
						num = 0;
					}
					if (Characters.fed == 0 && character.fed != character2.fed && NAEEIFNFBBO.PMEEFNOLAGF(0, 4) > 0)
					{
						num = 0;
					}
					if (character.relationship[3] > 0 && character.FCLMBNCBFLE(character2.id) <= 0 && NAEEIFNFBBO.PMEEFNOLAGF(0, 1) == 0)
					{
						MCKODPFGAGM = character.relationship[3];
						character = Characters.c[MCKODPFGAGM];
						num = 1;
					}
					if (NAEEIFNFBBO.CBMHGKFFHJE == 1 && character2.id == Characters.star && MCKODPFGAGM == Progress.CGIPGFFPONG())
					{
						num = 0;
					}
				}
				if (GINFFLPGIMF > 0)
				{
					Character character3 = Characters.c[OAAMGFLINOB[GINFFLPGIMF].GOOKPABIPBC];
					if (character.FCLMBNCBFLE(character3.id) >= 0 && character.heel == character3.heel && NAEEIFNFBBO.PMEEFNOLAGF(0, 5) > 0)
					{
						num = 0;
					}
					if (character.FCLMBNCBFLE(character3.id) > 0 && NAEEIFNFBBO.PMEEFNOLAGF(0, 9) > 0)
					{
						num = 0;
					}
					if (Characters.fed == 0 && character.fed == character3.fed && NAEEIFNFBBO.PMEEFNOLAGF(0, 4) > 0)
					{
						num = 0;
					}
					if (character.relationship[4] > 0 && character.FCLMBNCBFLE(character3.id) >= 0 && NAEEIFNFBBO.PMEEFNOLAGF(0, 1) == 0)
					{
						MCKODPFGAGM = character.relationship[4];
						character = Characters.c[MCKODPFGAGM];
						num = 1;
					}
					if (NAEEIFNFBBO.CBMHGKFFHJE == 1 && character3.id == Characters.star)
					{
						if (NAEEIFNFBBO.PMEEFNOLAGF(0, 3) == 0)
						{
							int num5 = Progress.MIMPJNCDLOG();
							if (num5 > 0)
							{
								MCKODPFGAGM = num5;
								character = Characters.c[MCKODPFGAGM];
								num = 1;
							}
						}
						if (NAEEIFNFBBO.PMEEFNOLAGF(0, 1) == 0)
						{
							int num6 = Progress.CGIPGFFPONG();
							if (num6 > 0)
							{
								MCKODPFGAGM = num6;
								character = Characters.c[MCKODPFGAGM];
								num = 1;
							}
						}
					}
				}
				if (num4 == 3 && character.role == 1 && NAEEIFNFBBO.PMEEFNOLAGF(0, 1) > 0)
				{
					num = 0;
				}
				if (NAEEIFNFBBO.CBMHGKFFHJE > 0 && character.injury != 0 && NAEEIFNFBBO.PMEEFNOLAGF(0, 1) > 0)
				{
					num = 0;
				}
				if (NAEEIFNFBBO.CBMHGKFFHJE > 0 && (character.fed == 0 || character.absent != 0))
				{
					num = 0;
				}
				if (NAEEIFNFBBO.CBMHGKFFHJE > 0 && MCKODPFGAGM == Characters.star)
				{
					num = 0;
				}
				if (num <= 0)
				{
					continue;
				}
				if (OCHONNCHPEK(MCKODPFGAGM) > 0)
				{
					num = 0;
				}
				if (FFCEGMEAIBP.KKBGDHCDGMB <= 0)
				{
					continue;
				}
				for (int i = 1; i <= FFCEGMEAIBP.KKBGDHCDGMB; i++)
				{
					if (FFCEGMEAIBP.INNFIGKGBHB[i] > 0 && MCKODPFGAGM == FFCEGMEAIBP.INNFIGKGBHB[i])
					{
						num = 0;
					}
				}
			}
			while (MCKODPFGAGM > 0 && num2 < 1000 && num == 0);
			if (num2 >= 1000)
			{
				MCKODPFGAGM = 0;
			}
			Debug.Log("its=" + num2 + " to get newChar=" + MCKODPFGAGM);
		}
		int num7 = 0;
		if (NAEEIFNFBBO.CBMHGKFFHJE > 0 && (Characters.c[MCKODPFGAGM].fed == 0 || Characters.c[MCKODPFGAGM].absent != 0))
		{
			MCKODPFGAGM = 0;
		}
		if (MCKODPFGAGM > 0 && OCHONNCHPEK(MCKODPFGAGM) == 0)
		{
			num7 = DFLLBNMHHIH(MCKODPFGAGM, num4);
			if (num7 > 0)
			{
				FFCEGMEAIBP.JPBHIEOKODO = FFCEGMEAIBP.BCENJCEONEB(1);
				FFCEGMEAIBP.LCCCCENGFOK = FFCEGMEAIBP.NBBNHLHOKLM();
				if (World.arenaShape <= 0)
				{
					OAAMGFLINOB[num7].GKONFGJJKMO();
				}
				else if (NAEEIFNFBBO.PMEEFNOLAGF(0, 100) == 0 || (OAAMGFLINOB[num7].EMDMDLNJFKP.light < -1 && NAEEIFNFBBO.PMEEFNOLAGF(0, 10) == 0))
				{
					OAAMGFLINOB[num7].GKONFGJJKMO(0f, -1f);
				}
				OAAMGFLINOB[num7].HHMLPLGOBEK(HEAKPPFOIIM, GINFFLPGIMF);
			}
		}
		return num7;
	}

	public static void MNDONJNAHOC()
	{
		int num = NAEEIFNFBBO.EHHNKPOAAFP;
		if (num > HAPFAOIMGOL.CCFGHKNBOEL - 1)
		{
			num = HAPFAOIMGOL.CCFGHKNBOEL - 1;
		}
		for (KJELLNJFNGO = 1; KJELLNJFNGO <= NBBBLJDBLNM; KJELLNJFNGO++)
		{
			if (OAAMGFLINOB[KJELLNJFNGO].FIEMGOLBHIO == 0)
			{
				num--;
			}
		}
		for (int i = 1; i <= num; i++)
		{
			if (NBBBLJDBLNM >= NAEEIFNFBBO.ILLMCDIFFON)
			{
				continue;
			}
			int num2 = 0;
			int num3 = 0;
			int num4 = 0;
			do
			{
				num3++;
				num4 = 1;
				num2 = NAEEIFNFBBO.PMEEFNOLAGF(1, Characters.no_chars);
				if (Characters.c[num2].fed != Characters.no_feds || NAEEIFNFBBO.PMEEFNOLAGF(0, 10) > 0)
				{
					if (Characters.fed > 0 && NAEEIFNFBBO.PMEEFNOLAGF(0, 50) > 0)
					{
						num2 = Characters.fedData[Characters.fed].LNODBEMGJCD();
					}
					if (Characters.c[num2].role == 1 && NAEEIFNFBBO.PMEEFNOLAGF(0, 20) > 0)
					{
						num4 = 0;
					}
				}
				if (NAEEIFNFBBO.CBMHGKFFHJE > 0 && (Characters.c[num2].fed == 0 || Characters.c[num2].absent != 0 || num2 == Characters.star))
				{
					num4 = 0;
				}
				if (NAEEIFNFBBO.CBMHGKFFHJE == 2 && Characters.fed > 0 && Characters.c[num2].fed != Characters.fed)
				{
					num4 = 0;
				}
				if (OCHONNCHPEK(num2) > 0)
				{
					num4 = 0;
				}
			}
			while (num3 < 100 && num4 == 0);
			if (num3 < 100 && num2 > 0)
			{
				int num5 = DFLLBNMHHIH(num2);
				if (num5 > 0)
				{
					Debug.Log("Added " + OAAMGFLINOB[num5].EMDMDLNJFKP.name + " as P" + num5 + " and announcer " + i);
				}
			}
		}
	}

	public static void LACGAAEHEOL()
	{
		for (int i = 0; i <= 2; i++)
		{
			for (int j = 1; j <= NBBBLJDBLNM; j++)
			{
				Roster roster = Characters.fedData[OAAMGFLINOB[j].EMDMDLNJFKP.fed];
				int num = 0;
				if (i >= 1 && i <= 2)
				{
					num = OAAMGFLINOB[j].EMDMDLNJFKP.relationship[i];
				}
				if (NAEEIFNFBBO.CBMHGKFFHJE > 0 && LIPNHOMGGHF.FAKHAFKOBPB == 50 && i == 2 && Characters.fed == 0 && num == 0 && OAAMGFLINOB[j].DEMGOJPEHLJ == 0)
				{
					num = roster.booker;
				}
				if (Characters.c[num].fed != OAAMGFLINOB[j].EMDMDLNJFKP.fed)
				{
					num = 0;
				}
				if (LIPNHOMGGHF.FAKHAFKOBPB == 70 && j <= 2)
				{
					if (i == 0 && OAAMGFLINOB[j].GOOKPABIPBC == NEGAFEHECNL.FEAIGHFCIBK)
					{
						if (NEGAFEHECNL.GOEACIHJCCJ == 806 || (NEGAFEHECNL.GOEACIHJCCJ >= 1508 && NEGAFEHECNL.GOEACIHJCCJ <= 1510) || NEGAFEHECNL.GOEACIHJCCJ == 1606 || NEGAFEHECNL.GOEACIHJCCJ == 1609 || NEGAFEHECNL.GOEACIHJCCJ == 1616)
						{
							num = NEGAFEHECNL.MKEBAFANECN;
						}
						if (NEGAFEHECNL.GOEACIHJCCJ == 1446 || NEGAFEHECNL.GOEACIHJCCJ == 1447)
						{
							num = roster.champ[1, 1];
						}
					}
					if (i == 0 && OAAMGFLINOB[j].GOOKPABIPBC == Characters.star)
					{
						if (NEGAFEHECNL.GOEACIHJCCJ == 805 || NEGAFEHECNL.GOEACIHJCCJ == 1590)
						{
							num = NEGAFEHECNL.MKEBAFANECN;
						}
						if (NEGAFEHECNL.GOEACIHJCCJ == 1446 || NEGAFEHECNL.GOEACIHJCCJ == 1447)
						{
							num = roster.champ[1, 1];
						}
					}
					if (i == 2 && num == 0 && NEGAFEHECNL.GOEACIHJCCJ >= 1500 && NEGAFEHECNL.GOEACIHJCCJ < 1600 && OAAMGFLINOB[1].EMDMDLNJFKP.fed != OAAMGFLINOB[2].EMDMDLNJFKP.fed && (OAAMGFLINOB[j].EMDMDLNJFKP.contract > 0 || OAAMGFLINOB[j].EMDMDLNJFKP.fed != Characters.school))
					{
						num = roster.booker;
					}
				}
				if (NAEEIFNFBBO.CBMHGKFFHJE > 0 && Characters.c[num].absent != 0)
				{
					num = 0;
				}
				if (NAEEIFNFBBO.CCHJELGOHLG == 0 && (num != Characters.star || NAEEIFNFBBO.CBMHGKFFHJE == 0))
				{
					num = 0;
				}
				if (num <= 0 || num == OAAMGFLINOB[j].GOOKPABIPBC || NBBBLJDBLNM >= NAEEIFNFBBO.ILLMCDIFFON || (OAAMGFLINOB[j].FIEMGOLBHIO != 1 && (LIPNHOMGGHF.FAKHAFKOBPB != 70 || j > 2)) || OCHONNCHPEK(num) != 0)
				{
					continue;
				}
				int num2 = DFLLBNMHHIH(num, 2);
				if (num2 <= 0)
				{
					continue;
				}
				Debug.Log("Added " + OAAMGFLINOB[num2].EMDMDLNJFKP.name + " as manager for " + OAAMGFLINOB[j].EMDMDLNJFKP.name + " active=" + OAAMGFLINOB[num2].AHBNKMMMGFI);
				OAAMGFLINOB[num2].AHBNKMMMGFI = OAAMGFLINOB[j].AHBNKMMMGFI;
				OAAMGFLINOB[num2].NNMDEFLLNBF = OAAMGFLINOB[j].NNMDEFLLNBF;
				OAAMGFLINOB[num2].LBCFAJGDKJP = OAAMGFLINOB[j].LBCFAJGDKJP;
				OAAMGFLINOB[num2].FHMLNCBCALP = j;
				if (OAAMGFLINOB[j].DEMGOJPEHLJ == 0)
				{
					OAAMGFLINOB[j].DEMGOJPEHLJ = num2;
				}
				if (OAAMGFLINOB[num2].AHBNKMMMGFI == 0f)
				{
					OAAMGFLINOB[num2].PCNHIIPBNEK[0].SetActive(value: false);
					OAAMGFLINOB[num2].NLOOBNDGIKO.NNAGIMAACLN = 0f;
					OAAMGFLINOB[num2].NELODEMHJHN = 0;
					OAAMGFLINOB[num2].NLDPMDNKGIC = 0;
				}
				if (LIPNHOMGGHF.FAKHAFKOBPB == 70 && OAAMGFLINOB[num2].AHBNKMMMGFI > 0f)
				{
					int num3 = 0;
					int num4 = 0;
					do
					{
						float aAPMLHAGBGF = OAAMGFLINOB[j].MPFFANIIEDG + (float)NAEEIFNFBBO.PMEEFNOLAGF(115, 245);
						float num5 = Random.Range(5f, 10f);
						if (OAAMGFLINOB[j].OHLENIHCHAP > 0)
						{
							num5 += 3f;
						}
						if (World.location == 20)
						{
							num5 *= 0.75f;
						}
						OAAMGFLINOB[num2].NJDGEELLAKG = OAAMGFLINOB[j].NJDGEELLAKG + NAEEIFNFBBO.PDOBPEFCMCK(aAPMLHAGBGF, num5);
						OAAMGFLINOB[num2].BMFDFFLPBOJ = OAAMGFLINOB[j].BMFDFFLPBOJ + NAEEIFNFBBO.GPMMBFPCFFL(aAPMLHAGBGF, num5);
						OAAMGFLINOB[num2].FNNBCDPJBIO = World.KJOEBADBOME(OAAMGFLINOB[num2].NJDGEELLAKG, OAAMGFLINOB[j].FNNBCDPJBIO, OAAMGFLINOB[num2].BMFDFFLPBOJ);
						OAAMGFLINOB[num2].MPFFANIIEDG = OAAMGFLINOB[j].MPFFANIIEDG;
						num3 = 1;
						num4++;
						for (int k = 1; k <= NBBBLJDBLNM; k++)
						{
							if (k != num2 && NAEEIFNFBBO.FHPCDHIGILG(OAAMGFLINOB[num2].NJDGEELLAKG, OAAMGFLINOB[num2].BMFDFFLPBOJ, OAAMGFLINOB[k].NJDGEELLAKG, OAAMGFLINOB[k].BMFDFFLPBOJ) < 5f)
							{
								num3 = 0;
							}
						}
					}
					while (num4 < 100 && num3 == 0);
				}
				Debug.Log("Active=" + OAAMGFLINOB[num2].AHBNKMMMGFI + " Control=" + OAAMGFLINOB[num2].OJAJENJLBMF);
			}
		}
	}

	public static int IIACAIINEKD(int APCLJHNGGFM, int IMDNPIKCPMD, int LGKGPDCGGCG = 0)
	{
		if (APCLJHNGGFM == 0)
		{
			for (int i = 1; i <= NBBBLJDBLNM; i++)
			{
				if (OAAMGFLINOB[i].AHBNKMMMGFI < 0f)
				{
					Debug.Log("Found inactive slot at P" + i);
					APCLJHNGGFM = i;
					break;
				}
			}
		}
		if (APCLJHNGGFM > 0)
		{
			Debug.Log("Reloading P" + APCLJHNGGFM);
			OAAMGFLINOB[APCLJHNGGFM] = new DFOGOCNBECG();
			OAAMGFLINOB[APCLJHNGGFM].ICGNAJFLAHL(APCLJHNGGFM, IMDNPIKCPMD, LGKGPDCGGCG);
		}
		return APCLJHNGGFM;
	}

	public static void HHLFNLLNKPP()
	{
		JNLGHOOJNND = NBBBLJDBLNM;
		if (JNLGHOOJNND < 2)
		{
			JNLGHOOJNND = 2;
		}
		if (JNLGHOOJNND < HKJOAJOKOIJ.NGCNKGDDKGF)
		{
			JNLGHOOJNND = HKJOAJOKOIJ.NGCNKGDDKGF;
		}
		if (JNLGHOOJNND > 4)
		{
			JNLGHOOJNND = 4;
		}
		if (FFCEGMEAIBP.LOBDMDPMFLK != 0 && FFCEGMEAIBP.OLJFOJOLLOM == 2 && JNLGHOOJNND > 2)
		{
			JNLGHOOJNND = 2;
		}
		DCAFAIGGFCC = new DLNHHGFNIIG[JNLGHOOJNND + 1];
		for (KJELLNJFNGO = 1; KJELLNJFNGO <= JNLGHOOJNND; KJELLNJFNGO++)
		{
			DCAFAIGGFCC[KJELLNJFNGO] = new DLNHHGFNIIG();
			if (KJELLNJFNGO == 1)
			{
				DCAFAIGGFCC[KJELLNJFNGO].ICGNAJFLAHL(KJELLNJFNGO, 200f, 670f, 1f);
			}
			if (KJELLNJFNGO == 2)
			{
				DCAFAIGGFCC[KJELLNJFNGO].ICGNAJFLAHL(KJELLNJFNGO, 1090f, 670f, 1f);
			}
			if (KJELLNJFNGO == 3)
			{
				DCAFAIGGFCC[KJELLNJFNGO].ICGNAJFLAHL(KJELLNJFNGO, 200f, 50f, 1f);
			}
			if (KJELLNJFNGO == 4)
			{
				DCAFAIGGFCC[KJELLNJFNGO].ICGNAJFLAHL(KJELLNJFNGO, 1090f, 50f, 1f);
			}
		}
		PGOCNBKINLO();
	}

	public static void MKFMMIPFKKC()
	{
		for (KJELLNJFNGO = 1; KJELLNJFNGO <= NBBBLJDBLNM; KJELLNJFNGO++)
		{
			if (OAAMGFLINOB[KJELLNJFNGO].AHBNKMMMGFI > 0f)
			{
				OAAMGFLINOB[KJELLNJFNGO].MKFMMIPFKKC();
			}
		}
	}
}

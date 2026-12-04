using UnityEngine;

public class BJMGCKGNCHO
{
	public int PLFGKLGCOMD;

	public int BPJFLJPKKJK;

	public int LEGJHJCBJAF;

	public string CMECDGMCMLC;

	public int AHBNKMMMGFI;

	public int NAIJAHOFCLC;

	public int KNAGBDPGBMB;

	public int FOAPDJMIFGP;

	public int ALPPFEDGGKA;

	public int GOOKPABIPBC;

	public int BGHGBEAMOME;

	public float LMADDGDMBGB;

	public float IMBKMMOCBBF;

	public float PNLIFOBMMGG;

	public float MGJCMCPCPDN;

	public float JLBOEDNDIPI;

	public float LFGHFKBKHOJ;

	public float APEDCJMNPFK;

	public float JFOFJEGBKGM;

	public float NADKBGCANCN;

	public int PIKHNPIDIMM;

	public int DMHJOHCAIAD;

	public int[] IOIJFFLMBCH = new int[7];

	public int[] EKPCHKENLGL = new int[7];

	public int[] HOOAPEPMLKG = new int[7];

	public int[] EFHJOBDKFHP = new int[7];

	public int FHBEOIPFFDA;

	public int OHEIJEDGKLJ;

	public float PNGFDALFGLE;

	public float EMJMDDNMFFA;

	public float FCLGPMFNEPE;

	public int[] DHBFOHLEFOD = new int[3];

	public float IFOCGIBKGJC = 1f;

	public float FDBJENDELHF = 0.9f;

	public float JIPGPNEFOEI = 0.1f;

	public GameObject AGEGHJOCFHG;

	public GameObject HFNMIIBKFOL;

	public GameObject KOJMAIGNEBA;

	public float BPAHGEMEIHF = 1f;

	public float KKDJJEMPLGI = 1f;

	public float CCLLEMMBPNK;

	public float BEGBNLEMOGM;

	public float NNAGIMAACLN;

	public int OHNMGDDLPIC;

	public int[] GLNKHGMAAJJ = new int[21];

	public int[] AONLBFHIEEI = new int[21];

	public float PPNIAGGEEKM;

	public float KJOHLEKJIEO = 1f;

	public float LGBENCJKAIE;

	public float PBIPAKPKJPD;

	public int KILBCDIIMCC;

	public void JIIMLBLGKAL(int GKNIAFAOLJK = 0)
	{
		if (LIPNHOMGGHF.FAKHAFKOBPB != 50 || FOAPDJMIFGP != 0)
		{
			return;
		}
		if (BPJFLJPKKJK == 10 && GKNIAFAOLJK == 0)
		{
			GKNIAFAOLJK = NJBJIIIACEP.MLLALIOOPEP;
		}
		Debug.Log("Controller " + PLFGKLGCOMD + " joining game with preference = P" + GKNIAFAOLJK + " (" + NJBJIIIACEP.OAAMGFLINOB[GKNIAFAOLJK].EMDMDLNJFKP.name + ") star=" + NJBJIIIACEP.MLLALIOOPEP);
		if (GKNIAFAOLJK > 0)
		{
			DFOGOCNBECG dFOGOCNBECG = NJBJIIIACEP.OAAMGFLINOB[GKNIAFAOLJK];
			if ((dFOGOCNBECG.OJAJENJLBMF < 0 || BPJFLJPKKJK == 10) && (dFOGOCNBECG.AHBNKMMMGFI > 0f || (FFCEGMEAIBP.LOBDMDPMFLK == 1 && dFOGOCNBECG.AHBNKMMMGFI == 0f)))
			{
				FOAPDJMIFGP = GKNIAFAOLJK;
				Debug.Log("Honouring request for P" + GKNIAFAOLJK);
			}
		}
		if (FOAPDJMIFGP == 0 && NAEEIFNFBBO.CIKPIBMAKLE > 0 && NJBJIIIACEP.MLLALIOOPEP > 0)
		{
			for (GKNIAFAOLJK = 1; GKNIAFAOLJK <= NJBJIIIACEP.NBBBLJDBLNM; GKNIAFAOLJK++)
			{
				DFOGOCNBECG dFOGOCNBECG = NJBJIIIACEP.OAAMGFLINOB[GKNIAFAOLJK];
				int num = 0;
				if (NAEEIFNFBBO.CIKPIBMAKLE == 1 && dFOGOCNBECG.NEMJMNEGAAH(NJBJIIIACEP.MLLALIOOPEP) == 0)
				{
					num = 1;
				}
				if (NAEEIFNFBBO.CIKPIBMAKLE == 2 && (dFOGOCNBECG.NEMJMNEGAAH(NJBJIIIACEP.MLLALIOOPEP) > 0 || dFOGOCNBECG.FIEMGOLBHIO == 0 || dFOGOCNBECG.FIEMGOLBHIO == 3 || dFOGOCNBECG.LBCFAJGDKJP == 0))
				{
					num = 1;
				}
				if (num > 0 && dFOGOCNBECG.OJAJENJLBMF < 0 && dFOGOCNBECG.AHBNKMMMGFI > 0f && FOAPDJMIFGP == 0)
				{
					FOAPDJMIFGP = GKNIAFAOLJK;
					Debug.Log("Identified P" + GKNIAFAOLJK + " as multiplayer rival");
					break;
				}
			}
		}
		if (FOAPDJMIFGP == 0)
		{
			for (GKNIAFAOLJK = 1; GKNIAFAOLJK <= NJBJIIIACEP.NBBBLJDBLNM; GKNIAFAOLJK++)
			{
				DFOGOCNBECG dFOGOCNBECG = NJBJIIIACEP.OAAMGFLINOB[GKNIAFAOLJK];
				if (dFOGOCNBECG.GOOKPABIPBC == BGHGBEAMOME && (dFOGOCNBECG.OJAJENJLBMF < 0 || BPJFLJPKKJK == 10) && dFOGOCNBECG.AHBNKMMMGFI > 0f && FOAPDJMIFGP == 0)
				{
					FOAPDJMIFGP = GKNIAFAOLJK;
					Debug.Log("Identified P" + GKNIAFAOLJK + " as last character used");
					break;
				}
			}
		}
		if (FOAPDJMIFGP == 0)
		{
			for (GKNIAFAOLJK = 1; GKNIAFAOLJK <= NJBJIIIACEP.NBBBLJDBLNM; GKNIAFAOLJK++)
			{
				DFOGOCNBECG dFOGOCNBECG = NJBJIIIACEP.OAAMGFLINOB[GKNIAFAOLJK];
				if ((dFOGOCNBECG.OJAJENJLBMF < 0 || BPJFLJPKKJK == 10) && dFOGOCNBECG.AHBNKMMMGFI > 0f && FOAPDJMIFGP == 0)
				{
					FOAPDJMIFGP = GKNIAFAOLJK;
					Debug.Log("Resorting to P" + GKNIAFAOLJK);
					break;
				}
			}
		}
		if (FOAPDJMIFGP == 0)
		{
			for (GKNIAFAOLJK = 1; GKNIAFAOLJK <= NJBJIIIACEP.NBBBLJDBLNM; GKNIAFAOLJK++)
			{
				DFOGOCNBECG dFOGOCNBECG = NJBJIIIACEP.OAAMGFLINOB[GKNIAFAOLJK];
				if ((FFCEGMEAIBP.LOBDMDPMFLK == 1 || (FFCEGMEAIBP.LOBDMDPMFLK == 2 && FFCEGMEAIBP.OLJFOJOLLOM < 0)) && (dFOGOCNBECG.OJAJENJLBMF < 0 || BPJFLJPKKJK == 10) && dFOGOCNBECG.AHBNKMMMGFI >= 0f && FOAPDJMIFGP == 0)
				{
					FOAPDJMIFGP = GKNIAFAOLJK;
					Debug.Log("Entering as P" + GKNIAFAOLJK);
					break;
				}
			}
		}
		if (FOAPDJMIFGP > 0)
		{
			Debug.Log("Controller " + PLFGKLGCOMD + " assuming control of P" + FOAPDJMIFGP);
			CHLPMKEGJBJ.DNNPEAOCDOG(CHLPMKEGJBJ.IKONDJPBOGP[5], 1f);
			DFOGOCNBECG dFOGOCNBECG = NJBJIIIACEP.OAAMGFLINOB[FOAPDJMIFGP];
			dFOGOCNBECG.NLOOBNDGIKO.ALPPFEDGGKA = dFOGOCNBECG.NLOOBNDGIKO.FOAPDJMIFGP;
			dFOGOCNBECG.NLOOBNDGIKO.FOAPDJMIFGP = 0;
			dFOGOCNBECG.OJAJENJLBMF = PLFGKLGCOMD;
			dFOGOCNBECG.NLOOBNDGIKO = this;
			GOOKPABIPBC = dFOGOCNBECG.GOOKPABIPBC;
			BGHGBEAMOME = GOOKPABIPBC;
			ALPPFEDGGKA = FOAPDJMIFGP;
			FFCEGMEAIBP.ODGCKCPJMJK = NJBJIIIACEP.BMGHFENAOIM();
			if (AGEGHJOCFHG == null)
			{
				KHPMNKFNJHJ();
			}
			NNAGIMAACLN = 100f;
			Debug.Log("Star=P" + NJBJIIIACEP.MLLALIOOPEP);
		}
	}

	public void NPPIDJLDFEA(int GAKMCCCAIGM, int CCEPCALDCPA = 0)
	{
		int num = 0;
		int num2 = 1;
		DFOGOCNBECG dFOGOCNBECG = NJBJIIIACEP.OAAMGFLINOB[FOAPDJMIFGP];
		if (GAKMCCCAIGM <= 0)
		{
			num = FOAPDJMIFGP;
			do
			{
				num = ((GAKMCCCAIGM >= 0) ? (num + 1) : (num - 1));
				if (num < 1)
				{
					num = NJBJIIIACEP.NBBBLJDBLNM;
				}
				if (num > NJBJIIIACEP.NBBBLJDBLNM)
				{
					num = 1;
				}
			}
			while (FEEFDEKKMBM(num, CCEPCALDCPA) == 0 && num != FOAPDJMIFGP);
		}
		if (GAKMCCCAIGM > 0 && FEEFDEKKMBM(GAKMCCCAIGM, CCEPCALDCPA) > 0)
		{
			num = GAKMCCCAIGM;
		}
		DFOGOCNBECG dFOGOCNBECG2 = NJBJIIIACEP.OAAMGFLINOB[num];
		if (num <= 0 || num == FOAPDJMIFGP || dFOGOCNBECG2.OJAJENJLBMF >= 0 || !(dFOGOCNBECG2.AHBNKMMMGFI > 0f))
		{
			return;
		}
		Debug.Log("Passing controller " + PLFGKLGCOMD + " to P" + num);
		if (FFCEGMEAIBP.CECJPODPHGJ <= 0f)
		{
			CHLPMKEGJBJ.DNNPEAOCDOG(CHLPMKEGJBJ.IKONDJPBOGP[0], 1f, 0.5f);
		}
		if (FOAPDJMIFGP > 0)
		{
			dFOGOCNBECG.OJAJENJLBMF = -1;
			dFOGOCNBECG.NLOOBNDGIKO = HKJOAJOKOIJ.IPDFOJEMPMM;
			if (dFOGOCNBECG.FLOPBFFLLDE == 0f && dFOGOCNBECG.JIFMEHIKLDI[0] == 0 && dFOGOCNBECG.JIFMEHIKLDI[1] == 0)
			{
				dFOGOCNBECG.FLOPBFFLLDE = -15f;
			}
			if (BLNKDHIGFAN.JCKCCDKDEKP == FOAPDJMIFGP)
			{
				BLNKDHIGFAN.JCKCCDKDEKP = num;
			}
			if (NAEEIFNFBBO.CBMHGKFFHJE != 1 && NJBJIIIACEP.MLLALIOOPEP == FOAPDJMIFGP)
			{
				NJBJIIIACEP.MLLALIOOPEP = num;
			}
		}
		dFOGOCNBECG2.OJAJENJLBMF = PLFGKLGCOMD;
		dFOGOCNBECG2.NLOOBNDGIKO = this;
		dFOGOCNBECG2.NLOOBNDGIKO.LMADDGDMBGB = 15f;
		ALPPFEDGGKA = FOAPDJMIFGP;
		FOAPDJMIFGP = num;
		BGHGBEAMOME = GOOKPABIPBC;
		GOOKPABIPBC = dFOGOCNBECG2.GOOKPABIPBC;
		NNAGIMAACLN = 100f;
	}

	public float HPOKFBBGEBG()
	{
		float result = 0f;
		for (int i = 1; i <= 6; i++)
		{
			if (IOIJFFLMBCH[i] != 0)
			{
				result = i;
			}
		}
		return result;
	}

	public string MFEILGPCMBP(int ADIJDFMDGEK)
	{
		string result = "Button " + ADIJDFMDGEK;
		if (ADIJDFMDGEK == 1)
		{
			result = "G button";
			if (BPJFLJPKKJK == 1)
			{
				result = "S key";
			}
			if (BPJFLJPKKJK >= 2)
			{
				result = "Y button";
			}
			if (MPFPLFMALFG() == 6)
			{
				result = "TRIANGLE button";
			}
			if (BPJFLJPKKJK >= 10)
			{
				result = "X button";
			}
			if (BPJFLJPKKJK == 11)
			{
				result = "UP button";
			}
			if (BPJFLJPKKJK == 12)
			{
				result = "Y button";
			}
		}
		if (ADIJDFMDGEK == 2)
		{
			result = "P button";
			if (BPJFLJPKKJK == 1)
			{
				result = "X key";
			}
			if (BPJFLJPKKJK >= 2)
			{
				result = "B button";
			}
			if (MPFPLFMALFG() == 6)
			{
				result = "CIRCLE button";
			}
			if (BPJFLJPKKJK >= 10)
			{
				result = "A button";
			}
			if (BPJFLJPKKJK == 11)
			{
				result = "RIGHT button";
			}
			if (BPJFLJPKKJK == 12)
			{
				result = "X button";
			}
		}
		if (ADIJDFMDGEK == 3)
		{
			result = "R button";
			if (BPJFLJPKKJK == 1)
			{
				result = "Z key";
			}
			if (BPJFLJPKKJK >= 2)
			{
				result = "A button";
			}
			if (MPFPLFMALFG() == 6)
			{
				result = "X button";
			}
			if (BPJFLJPKKJK >= 10)
			{
				result = "B button";
			}
			if (BPJFLJPKKJK == 11)
			{
				result = "DOWN button";
			}
			if (BPJFLJPKKJK == 12)
			{
				result = "A button";
			}
		}
		if (ADIJDFMDGEK == 4)
		{
			result = "A button";
			if (BPJFLJPKKJK == 1)
			{
				result = "A key";
			}
			if (BPJFLJPKKJK >= 2)
			{
				result = "X button";
			}
			if (MPFPLFMALFG() == 6)
			{
				result = "SQUARE button";
			}
			if (BPJFLJPKKJK >= 10)
			{
				result = "Y button";
			}
			if (BPJFLJPKKJK == 11)
			{
				result = "LEFT button";
			}
			if (BPJFLJPKKJK == 12)
			{
				result = "B button";
			}
		}
		if (ADIJDFMDGEK == 5)
		{
			result = "T button";
			if (BPJFLJPKKJK == 1)
			{
				result = "SPACE bar";
			}
			if (BPJFLJPKKJK >= 2)
			{
				result = "RIGHT stick";
			}
			if (BPJFLJPKKJK == 11 || BPJFLJPKKJK == 12)
			{
				result = "SR button";
			}
		}
		if (ADIJDFMDGEK == 6)
		{
			result = "EYE button";
			if (BPJFLJPKKJK == 1)
			{
				result = "CTRL key";
			}
			if (BPJFLJPKKJK >= 2)
			{
				result = "L or R buttons";
			}
			if (BPJFLJPKKJK == 11 || BPJFLJPKKJK == 12)
			{
				result = "SL button";
			}
		}
		return result;
	}

	public void OCKMLNNIJCO(float NEDOPLHMBNC)
	{
		MCDCDEBALPI.MJIGCIEMLHK(AGEGHJOCFHG, NEDOPLHMBNC);
		MCDCDEBALPI.MJIGCIEMLHK(HFNMIIBKFOL, NEDOPLHMBNC);
		if (PLFGKLGCOMD > 0)
		{
			MCDCDEBALPI.MJIGCIEMLHK(KOJMAIGNEBA, NEDOPLHMBNC);
		}
	}

	public int IEADCDIOGCH()
	{
		int result = 5;
		if ((BPJFLJPKKJK >= 0 && BPJFLJPKKJK <= 2) || BPJFLJPKKJK == 5 || BPJFLJPKKJK == 6 || BPJFLJPKKJK == 10)
		{
			result = BPJFLJPKKJK;
		}
		if (MPFPLFMALFG() == 5)
		{
			result = 5;
		}
		if (MPFPLFMALFG() == 6)
		{
			result = 6;
		}
		if (BPJFLJPKKJK == 10 || BPJFLJPKKJK == 13 || BPJFLJPKKJK == 14)
		{
			result = 10;
		}
		if (BPJFLJPKKJK == 11 || BPJFLJPKKJK == 12)
		{
			result = 12;
		}
		return result;
	}

	public int FEEFDEKKMBM(int GKNIAFAOLJK, int CCEPCALDCPA = 0)
	{
		int result = 1;
		DFOGOCNBECG dFOGOCNBECG = NJBJIIIACEP.OAAMGFLINOB[GKNIAFAOLJK];
		DFOGOCNBECG dFOGOCNBECG2 = NJBJIIIACEP.OAAMGFLINOB[FOAPDJMIFGP];
		if (FFCEGMEAIBP.LOBDMDPMFLK != 0)
		{
			if (CCEPCALDCPA > 0 && dFOGOCNBECG.KGELHDKDHFM() == 0)
			{
				result = 0;
			}
			if (NAEEIFNFBBO.CBMHGKFFHJE == 1 && NJBJIIIACEP.MLLALIOOPEP > 0 && PLFGKLGCOMD == HKJOAJOKOIJ.EMLDNFEIKCK && dFOGOCNBECG2.NEMJMNEGAAH(NJBJIIIACEP.MLLALIOOPEP) > 0)
			{
				if (FOAPDJMIFGP > 0 && dFOGOCNBECG.NEMJMNEGAAH(NJBJIIIACEP.MLLALIOOPEP) == 0)
				{
					result = 0;
				}
				if (dFOGOCNBECG.FIEMGOLBHIO == 3)
				{
					result = 0;
				}
			}
			if (NAEEIFNFBBO.CBMHGKFFHJE == 2 && dFOGOCNBECG.EMDMDLNJFKP.fed != Progress.fed)
			{
				result = 0;
			}
			if (NAEEIFNFBBO.EHHNKPOAAFP > 0 && dFOGOCNBECG.FIEMGOLBHIO == 0 && dFOGOCNBECG.NLDPMDNKGIC == 50)
			{
				result = 0;
			}
		}
		if (dFOGOCNBECG.AHBNKMMMGFI <= 0f || dFOGOCNBECG.OJAJENJLBMF >= 0 || dFOGOCNBECG.LLGHFGNMCGF < 0f)
		{
			result = 0;
		}
		return result;
	}

	public void GIDNECLJBFJ(float MDHCPDEDMNG, float KLDJKHPCDHM, float APGBHKEPNMJ, int COBFMGJIDJE = 0)
	{
		PPNIAGGEEKM = MDHCPDEDMNG;
		KJOHLEKJIEO = KLDJKHPCDHM;
		PBIPAKPKJPD = APGBHKEPNMJ;
		if (PBIPAKPKJPD > 0f)
		{
			LGBENCJKAIE = 1f;
		}
		else
		{
			LGBENCJKAIE = 0f;
		}
		KILBCDIIMCC = COBFMGJIDJE;
	}

	public int PBCGIACDENG()
	{
		int result = 0;
		if (IOIJFFLMBCH[HKJOAJOKOIJ.OKJGPLCBHEO] != 0)
		{
			result = 1;
		}
		return result;
	}

	public void KONPEFPIGLM()
	{
		if (LIPNHOMGGHF.FAKHAFKOBPB == 50 && FOAPDJMIFGP > 0)
		{
			Debug.Log("Controller " + PLFGKLGCOMD + " exiting game as P" + FOAPDJMIFGP);
			DFOGOCNBECG dFOGOCNBECG = NJBJIIIACEP.OAAMGFLINOB[FOAPDJMIFGP];
			dFOGOCNBECG.OJAJENJLBMF = -1;
			if (dFOGOCNBECG.FLOPBFFLLDE == 0f)
			{
				dFOGOCNBECG.FLOPBFFLLDE = -15f;
			}
			dFOGOCNBECG.NLOOBNDGIKO = HKJOAJOKOIJ.IPDFOJEMPMM;
			ALPPFEDGGKA = FOAPDJMIFGP;
			FOAPDJMIFGP = 0;
			BGHGBEAMOME = GOOKPABIPBC;
			GOOKPABIPBC = 0;
			FFCEGMEAIBP.ODGCKCPJMJK = NJBJIIIACEP.BMGHFENAOIM();
		}
	}

	public float ALIABLBLMFK()
	{
		float num = 0f;
		float num2 = 0f;
		for (int i = 1; i <= 5; i++)
		{
			if (IOIJFFLMBCH[i] != 0)
			{
				num = i;
			}
		}
		for (int j = 1; j <= 5; j++)
		{
			if (IOIJFFLMBCH[j] != 0 && (float)j != num)
			{
				num2 = j;
			}
		}
		if (num > 0f && num2 > 0f)
		{
			return num + num2;
		}
		return 0f;
	}

	public float IOKJAPIEGLB()
	{
		return BLNKDHIGFAN.AAPMLHAGBGF + Mathf.Atan2(IMBKMMOCBBF, PNLIFOBMMGG) * 57.29578f;
	}

	public int MPFPLFMALFG()
	{
		int result = BPJFLJPKKJK;
		if (BPJFLJPKKJK == 3 || BPJFLJPKKJK == 5 || BPJFLJPKKJK == 8 || BPJFLJPKKJK == HKJOAJOKOIJ.APPLGAOCIOP)
		{
			result = 5;
		}
		if (BPJFLJPKKJK == 4 || BPJFLJPKKJK == 6)
		{
			result = 6;
		}
		if (BPJFLJPKKJK >= 10)
		{
			result = 10;
		}
		return result;
	}

	public int DPGCLLNMAEA(int APCLAHCLMJD)
	{
		int result = -1;
		int num = 2;
		if (APCLAHCLMJD <= 6 || APCLAHCLMJD == 15 || APCLAHCLMJD >= 18)
		{
			num = 0;
		}
		if (APCLAHCLMJD == 13 || APCLAHCLMJD == 14 || APCLAHCLMJD == 16 || APCLAHCLMJD == 17)
		{
			num = 1;
		}
		if (num == 1 || num == 2)
		{
			for (int i = 1; i < HKJOAJOKOIJ.MDMEMGKAOOF.Length; i++)
			{
				if ((double)Input.GetAxis(HKJOAJOKOIJ.MDMEMGKAOOF[i] + "_" + PLFGKLGCOMD) > 0.75)
				{
					Debug.Log("Input identified as axis " + i + " (" + HKJOAJOKOIJ.MDMEMGKAOOF[i] + ")");
					GLNKHGMAAJJ[APCLAHCLMJD] = 1;
					AONLBFHIEEI[APCLAHCLMJD] = i;
					result = i;
					if (HKJOAJOKOIJ.KFKGIODFHPF[i] != 0)
					{
						GLNKHGMAAJJ[APCLAHCLMJD] = 2;
						Debug.Log("Stuck axis!!!");
					}
				}
				if ((double)Input.GetAxis(HKJOAJOKOIJ.MDMEMGKAOOF[i] + "_" + PLFGKLGCOMD) < -0.75 && HKJOAJOKOIJ.KFKGIODFHPF[i] == 0)
				{
					GLNKHGMAAJJ[APCLAHCLMJD] = -1;
					AONLBFHIEEI[APCLAHCLMJD] = i;
					result = i;
					Debug.Log("Input identified as inverted axis " + i + " (" + HKJOAJOKOIJ.MDMEMGKAOOF[i] + ")");
				}
			}
		}
		if (num == 0 || num == 2)
		{
			for (int j = 0; j < HKJOAJOKOIJ.CCJEBOOICOE.Length; j++)
			{
				if (Input.GetButton(HKJOAJOKOIJ.CCJEBOOICOE[j] + "_" + PLFGKLGCOMD))
				{
					GLNKHGMAAJJ[APCLAHCLMJD] = 0;
					AONLBFHIEEI[APCLAHCLMJD] = j;
					result = j;
					Debug.Log("Input identified as button " + j + " (" + HKJOAJOKOIJ.CCJEBOOICOE[j] + ")");
				}
			}
		}
		return result;
	}

	public void KHPMNKFNJHJ(float DPBNKMPJJOJ = 0f, float NKEMECHAEEJ = 0f, float JCPCBMOMLBD = 1f)
	{
		Debug.Log("Loading icon for controller " + PLFGKLGCOMD + " at " + DPBNKMPJJOJ + " x " + NKEMECHAEEJ);
		if (AGEGHJOCFHG != null)
		{
			Object.Destroy(AGEGHJOCFHG);
		}
		AGEGHJOCFHG = Object.Instantiate(MCDCDEBALPI.OHDFGLPACHP);
		AGEGHJOCFHG.name = "Controller" + PLFGKLGCOMD.ToString("00");
		AGEGHJOCFHG.transform.position = new Vector3(DPBNKMPJJOJ, NKEMECHAEEJ, 0f);
		AGEGHJOCFHG.transform.localScale = new Vector3(JCPCBMOMLBD, JCPCBMOMLBD, JCPCBMOMLBD);
		AGEGHJOCFHG.transform.SetParent(GameObject.Find("Display").transform, worldPositionStays: false);
		CCLLEMMBPNK = AGEGHJOCFHG.transform.position.x;
		BEGBNLEMOGM = AGEGHJOCFHG.transform.position.y;
		Debug.Log("After parenting = " + CCLLEMMBPNK + " x " + BEGBNLEMOGM);
		HFNMIIBKFOL = AGEGHJOCFHG.transform.Find("Overlay").gameObject;
		KOJMAIGNEBA = AGEGHJOCFHG.transform.Find("Port").gameObject;
		MCDCDEBALPI.BKFIPJBAMEF(AGEGHJOCFHG, this);
		if (LIPNHOMGGHF.FAKHAFKOBPB == 50)
		{
			AGEGHJOCFHG.SetActive(value: false);
			Debug.Log("Hiding controller icon on match screen");
		}
		if (AHBNKMMMGFI == 0 || BPJFLJPKKJK == 0)
		{
			AGEGHJOCFHG.SetActive(value: false);
		}
	}

	public void BDCKBOLGDNB()
	{
		int num = 3;
		if (LIPNHOMGGHF.FAKHAFKOBPB == 14 && LIPNHOMGGHF.CHLJMEPFJOK == 5)
		{
			num = 2;
		}
		if (LIPNHOMGGHF.FAKHAFKOBPB == 50 && LIPNHOMGGHF.GCJKOBOBIGA == 0)
		{
			num = ((FOAPDJMIFGP > 0 && NAIJAHOFCLC > 30 && FFCEGMEAIBP.LOBDMDPMFLK != 1) ? 1 : 0);
		}
		if (num > 0)
		{
			if (DHBFOHLEFOD[1] > 0 || DHBFOHLEFOD[2] > 0)
			{
				HKJOAJOKOIJ.EMLDNFEIKCK = PLFGKLGCOMD;
				Debug.Log("Changing host to P" + PLFGKLGCOMD + " after start request from viable=" + num);
			}
			if (num >= 2 && ((float)FHBEOIPFFDA + PNGFDALFGLE >= 1f || (float)OHEIJEDGKLJ + EMJMDDNMFFA >= 1f))
			{
				HKJOAJOKOIJ.EMLDNFEIKCK = PLFGKLGCOMD;
				Debug.Log("Changing host to P" + PLFGKLGCOMD + " after shoulder request from viable=" + num);
			}
			if (num == 3 && (HPOKFBBGEBG() != 0f || DPGGMLLEEDP() >= 1f))
			{
				HKJOAJOKOIJ.EMLDNFEIKCK = PLFGKLGCOMD;
				Debug.Log("Changing host to P" + PLFGKLGCOMD + " after button request from viable=" + num);
			}
		}
	}

	public void NHFPIIKCNFO()
	{
		for (int i = 1; i <= 6; i++)
		{
			if (IOIJFFLMBCH[i] != 0)
			{
				EKPCHKENLGL[i]++;
				EFHJOBDKFHP[i] = Mathf.RoundToInt(10f * MBLIOKEDHHB.GJGFOKOEANG);
				if (HOOAPEPMLKG[i] <= 0)
				{
					HOOAPEPMLKG[i] = Mathf.Abs(HOOAPEPMLKG[i]) + 1;
				}
			}
			else
			{
				EKPCHKENLGL[i] = 0;
				if (HOOAPEPMLKG[i] > 0)
				{
					HOOAPEPMLKG[i] = -HOOAPEPMLKG[i];
				}
			}
			if (EFHJOBDKFHP[i] > 0)
			{
				EFHJOBDKFHP[i]--;
			}
			if (EFHJOBDKFHP[i] <= 0)
			{
				HOOAPEPMLKG[i] = 0;
			}
		}
		IMBKMMOCBBF = 0f;
		PNLIFOBMMGG = 0f;
		MGJCMCPCPDN = 0f;
		JLBOEDNDIPI = 0f;
		LFGHFKBKHOJ = 0f;
		APEDCJMNPFK = 0f;
		PIKHNPIDIMM = 0;
		JFOFJEGBKGM = 0f;
		NADKBGCANCN = 0f;
		DMHJOHCAIAD = 0;
		for (int j = 1; j <= 6; j++)
		{
			IOIJFFLMBCH[j] = 0;
		}
		FHBEOIPFFDA = 0;
		OHEIJEDGKLJ = 0;
		PNGFDALFGLE = 0f;
		EMJMDDNMFFA = 0f;
		for (int k = 0; k <= 2; k++)
		{
			DHBFOHLEFOD[k] = 0;
		}
	}

	public float DPGGMLLEEDP()
	{
		float result = 0f;
		if (Mathf.Abs(IMBKMMOCBBF) > 0.1f || Mathf.Abs(PNLIFOBMMGG) > 0.1f)
		{
			result = Mathf.Max(Mathf.Abs(IMBKMMOCBBF), Mathf.Abs(PNLIFOBMMGG));
		}
		return result;
	}

	public void NCOEPCFFBJA()
	{
		LMADDGDMBGB = Mathf.MoveTowards(LMADDGDMBGB, 0f, 1f * MBLIOKEDHHB.MCJHGEHEPMD);
		if (LIPNHOMGGHF.FAKHAFKOBPB == 50 && AHBNKMMMGFI > 0 && FOAPDJMIFGP > 0)
		{
			NAIJAHOFCLC++;
		}
		else
		{
			NAIJAHOFCLC = 0;
		}
		if (PLFGKLGCOMD == 0 && BPJFLJPKKJK == 1 && AHBNKMMMGFI > 0)
		{
			if (Input.GetKey(KeyCode.UpArrow))
			{
				JLBOEDNDIPI = 1f;
			}
			if (Input.GetKey(KeyCode.DownArrow))
			{
				JLBOEDNDIPI = -1f;
			}
			if (Input.GetKey(KeyCode.RightArrow))
			{
				MGJCMCPCPDN = 1f;
			}
			if (Input.GetKey(KeyCode.LeftArrow))
			{
				MGJCMCPCPDN = -1f;
			}
			IMBKMMOCBBF = MGJCMCPCPDN;
			PNLIFOBMMGG = JLBOEDNDIPI;
			if (Input.GetKey(KeyCode.S))
			{
				IOIJFFLMBCH[1] = 1;
			}
			if (Input.GetKey(KeyCode.X))
			{
				IOIJFFLMBCH[2] = 1;
			}
			if (Input.GetKey(KeyCode.Z))
			{
				IOIJFFLMBCH[3] = 1;
			}
			if (Input.GetKey(KeyCode.A))
			{
				IOIJFFLMBCH[4] = 1;
			}
			if (Input.GetKey(KeyCode.Space))
			{
				IOIJFFLMBCH[5] = 1;
			}
			if (Input.GetKey(KeyCode.LeftShift))
			{
				IOIJFFLMBCH[6] = -1;
			}
			if (Input.GetKey(KeyCode.LeftControl))
			{
				IOIJFFLMBCH[6] = 1;
			}
		}
		if (PLFGKLGCOMD > 0 && AHBNKMMMGFI > 0)
		{
			if (BPJFLJPKKJK == 3)
			{
				LFGHFKBKHOJ = Input.GetAxis("L_XAxis_" + PLFGKLGCOMD);
				APEDCJMNPFK = Input.GetAxis("L_YAxis_" + PLFGKLGCOMD);
				IMBKMMOCBBF = LFGHFKBKHOJ;
				PNLIFOBMMGG = APEDCJMNPFK;
				if (Input.GetAxis("R_YAxis_" + PLFGKLGCOMD) > 0f)
				{
					MGJCMCPCPDN = 1f;
					IMBKMMOCBBF = 1f;
				}
				if (Input.GetAxis("R_YAxis_" + PLFGKLGCOMD) < 0f)
				{
					MGJCMCPCPDN = -1f;
					IMBKMMOCBBF = -1f;
				}
				if (Input.GetAxis("DPad_XAxis_" + PLFGKLGCOMD) < 0f)
				{
					JLBOEDNDIPI = 1f;
					PNLIFOBMMGG = 1f;
				}
				if (Input.GetAxis("DPad_XAxis_" + PLFGKLGCOMD) > 0f)
				{
					JLBOEDNDIPI = -1f;
					PNLIFOBMMGG = -1f;
				}
				JFOFJEGBKGM = Input.GetAxis("PS_R_XAxis_" + PLFGKLGCOMD);
				NADKBGCANCN = Input.GetAxis("R_XAxis_" + PLFGKLGCOMD);
				if (Mathf.Abs(JFOFJEGBKGM) > 0.1f || Mathf.Abs(NADKBGCANCN) > 0.1f)
				{
					IOIJFFLMBCH[5] = MBLIOKEDHHB.NMOEOBONLLB(JFOFJEGBKGM, NADKBGCANCN);
				}
				if (Input.GetButton("Button_North_" + PLFGKLGCOMD))
				{
					IOIJFFLMBCH[1] = 1;
				}
				if (Input.GetButton("Button_East_" + PLFGKLGCOMD))
				{
					IOIJFFLMBCH[2] = 1;
				}
				if (Input.GetButton("Button_South_" + PLFGKLGCOMD))
				{
					IOIJFFLMBCH[3] = 1;
				}
				if (Input.GetButton("Button_West_" + PLFGKLGCOMD))
				{
					IOIJFFLMBCH[4] = 1;
				}
				if (Input.GetButton("L_Shoulder_" + PLFGKLGCOMD))
				{
					FHBEOIPFFDA = 1;
					IOIJFFLMBCH[6] = -1;
				}
				if (Input.GetButton("R_Shoulder_" + PLFGKLGCOMD))
				{
					OHEIJEDGKLJ = 1;
					IOIJFFLMBCH[6] = 1;
				}
				PNGFDALFGLE = Input.GetAxis("Axis13_" + PLFGKLGCOMD);
				EMJMDDNMFFA = Input.GetAxis("Axis12_" + PLFGKLGCOMD);
				if (Input.GetButton("LS_" + PLFGKLGCOMD))
				{
					PIKHNPIDIMM = 1;
				}
				if (Input.GetButton("RS_" + PLFGKLGCOMD))
				{
					DMHJOHCAIAD = 1;
				}
				if (Input.GetButton("Start_" + PLFGKLGCOMD))
				{
					DHBFOHLEFOD[1] = 1;
				}
				if (Input.GetButton("Button10_" + PLFGKLGCOMD))
				{
					DHBFOHLEFOD[2] = 1;
				}
				if (Input.GetButton("Button11_" + PLFGKLGCOMD))
				{
					DHBFOHLEFOD[2] = 1;
				}
			}
			if (BPJFLJPKKJK == 4)
			{
				LFGHFKBKHOJ = Input.GetAxis("L_XAxis_" + PLFGKLGCOMD);
				APEDCJMNPFK = Input.GetAxis("L_YAxis_" + PLFGKLGCOMD);
				IMBKMMOCBBF = LFGHFKBKHOJ;
				PNLIFOBMMGG = APEDCJMNPFK;
				if (Input.GetAxis("R_YAxis_" + PLFGKLGCOMD) > 0f)
				{
					MGJCMCPCPDN = 1f;
					IMBKMMOCBBF = 1f;
				}
				if (Input.GetAxis("R_YAxis_" + PLFGKLGCOMD) < 0f)
				{
					MGJCMCPCPDN = -1f;
					IMBKMMOCBBF = -1f;
				}
				if (Input.GetAxis("DPad_XAxis_" + PLFGKLGCOMD) < 0f)
				{
					JLBOEDNDIPI = 1f;
					PNLIFOBMMGG = 1f;
				}
				if (Input.GetAxis("DPad_XAxis_" + PLFGKLGCOMD) > 0f)
				{
					JLBOEDNDIPI = -1f;
					PNLIFOBMMGG = -1f;
				}
				JFOFJEGBKGM = Input.GetAxis("Axis14_" + PLFGKLGCOMD);
				NADKBGCANCN = 0f - Input.GetAxis("Axis15_" + PLFGKLGCOMD);
				if (Mathf.Abs(JFOFJEGBKGM) > 0.1f || Mathf.Abs(NADKBGCANCN) > 0.1f)
				{
					IOIJFFLMBCH[5] = MBLIOKEDHHB.NMOEOBONLLB(JFOFJEGBKGM, NADKBGCANCN);
				}
				if (Input.GetButton("Button_West_" + PLFGKLGCOMD))
				{
					IOIJFFLMBCH[1] = 1;
				}
				if (Input.GetButton("Button13_" + PLFGKLGCOMD))
				{
					IOIJFFLMBCH[2] = 1;
				}
				if (Input.GetButton("Button_East_" + PLFGKLGCOMD))
				{
					IOIJFFLMBCH[3] = 1;
				}
				if (Input.GetButton("Button_South_" + PLFGKLGCOMD))
				{
					IOIJFFLMBCH[4] = 1;
				}
				if (Input.GetButton("Button_North_" + PLFGKLGCOMD))
				{
					FHBEOIPFFDA = 1;
					IOIJFFLMBCH[6] = -1;
				}
				if (Input.GetButton("Button14_" + PLFGKLGCOMD))
				{
					OHEIJEDGKLJ = 1;
					IOIJFFLMBCH[6] = 1;
				}
				if (Input.GetButton("L_Shoulder_" + PLFGKLGCOMD))
				{
					PNGFDALFGLE = 1f;
				}
				EMJMDDNMFFA = (Input.GetAxis("R_XAxis_" + PLFGKLGCOMD) + 1f) / 2f;
				if (Input.GetButton("Button11_" + PLFGKLGCOMD))
				{
					PIKHNPIDIMM = 1;
				}
				if (Input.GetButton("Button10_" + PLFGKLGCOMD))
				{
					DMHJOHCAIAD = 1;
				}
				if (Input.GetButton("Back_" + PLFGKLGCOMD))
				{
					DHBFOHLEFOD[1] = 1;
				}
				if (Input.GetButton("Start_" + PLFGKLGCOMD))
				{
					DHBFOHLEFOD[2] = 1;
				}
				if (Input.GetButton("Button12_" + PLFGKLGCOMD))
				{
					DHBFOHLEFOD[2] = 1;
				}
			}
			if (BPJFLJPKKJK == 2 || BPJFLJPKKJK == 5)
			{
				LFGHFKBKHOJ = Input.GetAxis("L_XAxis_" + PLFGKLGCOMD);
				APEDCJMNPFK = Input.GetAxis("L_YAxis_" + PLFGKLGCOMD);
				IMBKMMOCBBF = LFGHFKBKHOJ;
				PNLIFOBMMGG = APEDCJMNPFK;
				if (Input.GetAxis("DPad_YAxis_" + PLFGKLGCOMD) > 0f)
				{
					JLBOEDNDIPI = 1f;
					PNLIFOBMMGG = 1f;
				}
				if (Input.GetAxis("DPad_YAxis_" + PLFGKLGCOMD) < 0f)
				{
					JLBOEDNDIPI = -1f;
					PNLIFOBMMGG = -1f;
				}
				if (Input.GetAxis("DPad_XAxis_" + PLFGKLGCOMD) > 0f)
				{
					MGJCMCPCPDN = 1f;
					IMBKMMOCBBF = 1f;
				}
				if (Input.GetAxis("DPad_XAxis_" + PLFGKLGCOMD) < 0f)
				{
					MGJCMCPCPDN = -1f;
					IMBKMMOCBBF = -1f;
				}
				JFOFJEGBKGM = Input.GetAxis("R_XAxis_" + PLFGKLGCOMD);
				NADKBGCANCN = 0f - Input.GetAxis("R_YAxis_" + PLFGKLGCOMD);
				if (Mathf.Abs(JFOFJEGBKGM) > 0.1f || Mathf.Abs(NADKBGCANCN) > 0.1f)
				{
					IOIJFFLMBCH[5] = MBLIOKEDHHB.NMOEOBONLLB(JFOFJEGBKGM, NADKBGCANCN);
				}
				if (Input.GetButton("Button_North_" + PLFGKLGCOMD))
				{
					IOIJFFLMBCH[1] = 1;
				}
				if (Input.GetButton("Button_East_" + PLFGKLGCOMD))
				{
					IOIJFFLMBCH[2] = 1;
				}
				if (Input.GetButton("Button_South_" + PLFGKLGCOMD))
				{
					IOIJFFLMBCH[3] = 1;
				}
				if (Input.GetButton("Button_West_" + PLFGKLGCOMD))
				{
					IOIJFFLMBCH[4] = 1;
				}
				if (Input.GetButton("L_Shoulder_" + PLFGKLGCOMD))
				{
					FHBEOIPFFDA = 1;
					IOIJFFLMBCH[6] = -1;
				}
				if (Input.GetButton("R_Shoulder_" + PLFGKLGCOMD))
				{
					OHEIJEDGKLJ = 1;
					IOIJFFLMBCH[6] = 1;
				}
				PNGFDALFGLE = Input.GetAxis("L_Trigger_" + PLFGKLGCOMD);
				EMJMDDNMFFA = Input.GetAxis("R_Trigger_" + PLFGKLGCOMD);
				if (Input.GetButton("LS_" + PLFGKLGCOMD))
				{
					PIKHNPIDIMM = 1;
				}
				if (Input.GetButton("RS_" + PLFGKLGCOMD))
				{
					DMHJOHCAIAD = 1;
				}
				if (Input.GetButton("Back_" + PLFGKLGCOMD))
				{
					DHBFOHLEFOD[1] = 1;
				}
				if (Input.GetButton("Start_" + PLFGKLGCOMD))
				{
					DHBFOHLEFOD[2] = 1;
				}
			}
			if (BPJFLJPKKJK == 6)
			{
				LFGHFKBKHOJ = Input.GetAxis("L_XAxis_" + PLFGKLGCOMD);
				APEDCJMNPFK = Input.GetAxis("L_YAxis_" + PLFGKLGCOMD);
				IMBKMMOCBBF = LFGHFKBKHOJ;
				PNLIFOBMMGG = APEDCJMNPFK;
				if (Input.GetAxis("PS_DPad_YAxis_" + PLFGKLGCOMD) > 0f)
				{
					JLBOEDNDIPI = 1f;
					PNLIFOBMMGG = 1f;
				}
				if (Input.GetAxis("PS_DPad_YAxis_" + PLFGKLGCOMD) < 0f)
				{
					JLBOEDNDIPI = -1f;
					PNLIFOBMMGG = -1f;
				}
				if (Input.GetAxis("DPad_YAxis_" + PLFGKLGCOMD) > 0f)
				{
					MGJCMCPCPDN = 1f;
					IMBKMMOCBBF = 1f;
				}
				if (Input.GetAxis("DPad_YAxis_" + PLFGKLGCOMD) < 0f)
				{
					MGJCMCPCPDN = -1f;
					IMBKMMOCBBF = -1f;
				}
				JFOFJEGBKGM = Input.GetAxis("PS_R_XAxis_" + PLFGKLGCOMD);
				NADKBGCANCN = 0f - Input.GetAxis("DPad_XAxis_" + PLFGKLGCOMD);
				if (Mathf.Abs(JFOFJEGBKGM) > 0.1f || Mathf.Abs(NADKBGCANCN) > 0.1f)
				{
					IOIJFFLMBCH[5] = MBLIOKEDHHB.NMOEOBONLLB(JFOFJEGBKGM, NADKBGCANCN);
				}
				if (Input.GetButton("Button_North_" + PLFGKLGCOMD))
				{
					IOIJFFLMBCH[1] = 1;
				}
				if (Input.GetButton("Button_East_" + PLFGKLGCOMD))
				{
					IOIJFFLMBCH[3] = 1;
				}
				if (Input.GetButton("Button_South_" + PLFGKLGCOMD))
				{
					IOIJFFLMBCH[4] = 1;
				}
				if (Input.GetButton("Button_West_" + PLFGKLGCOMD))
				{
					IOIJFFLMBCH[2] = 1;
				}
				if (Input.GetButton("L_Shoulder_" + PLFGKLGCOMD))
				{
					FHBEOIPFFDA = 1;
					IOIJFFLMBCH[6] = -1;
				}
				if (Input.GetButton("R_Shoulder_" + PLFGKLGCOMD))
				{
					OHEIJEDGKLJ = 1;
					IOIJFFLMBCH[6] = 1;
				}
				PNGFDALFGLE = (Input.GetAxis("R_XAxis_" + PLFGKLGCOMD) + 1f) / 2f;
				EMJMDDNMFFA = (Input.GetAxis("R_YAxis_" + PLFGKLGCOMD) + 1f) / 2f;
				if (Input.GetButton("Button10_" + PLFGKLGCOMD))
				{
					PIKHNPIDIMM = 1;
				}
				if (Input.GetButton("Button11_" + PLFGKLGCOMD))
				{
					DMHJOHCAIAD = 1;
				}
				if (Input.GetButton("LS_" + PLFGKLGCOMD))
				{
					DHBFOHLEFOD[1] = 1;
				}
				if (Input.GetButton("RS_" + PLFGKLGCOMD))
				{
					DHBFOHLEFOD[2] = 1;
				}
			}
			if (BPJFLJPKKJK == 7)
			{
				LFGHFKBKHOJ = Input.GetAxis(HKJOAJOKOIJ.MDMEMGKAOOF[AONLBFHIEEI[14]] + "_" + PLFGKLGCOMD);
				if (GLNKHGMAAJJ[14] < 0)
				{
					LFGHFKBKHOJ = 0f - LFGHFKBKHOJ;
				}
				APEDCJMNPFK = Input.GetAxis(HKJOAJOKOIJ.MDMEMGKAOOF[AONLBFHIEEI[13]] + "_" + PLFGKLGCOMD);
				if (GLNKHGMAAJJ[13] < 0)
				{
					APEDCJMNPFK = 0f - APEDCJMNPFK;
				}
				IMBKMMOCBBF = LFGHFKBKHOJ;
				PNLIFOBMMGG = APEDCJMNPFK;
				if (GLNKHGMAAJJ[9] == 0)
				{
					if (Input.GetButton(HKJOAJOKOIJ.CCJEBOOICOE[AONLBFHIEEI[9]] + "_" + PLFGKLGCOMD))
					{
						JLBOEDNDIPI = 1f;
						PNLIFOBMMGG = 1f;
					}
					if (Input.GetButton(HKJOAJOKOIJ.CCJEBOOICOE[AONLBFHIEEI[11]] + "_" + PLFGKLGCOMD))
					{
						JLBOEDNDIPI = -1f;
						PNLIFOBMMGG = -1f;
					}
					if (Input.GetButton(HKJOAJOKOIJ.CCJEBOOICOE[AONLBFHIEEI[10]] + "_" + PLFGKLGCOMD))
					{
						MGJCMCPCPDN = 1f;
						IMBKMMOCBBF = 1f;
					}
					if (Input.GetButton(HKJOAJOKOIJ.CCJEBOOICOE[AONLBFHIEEI[12]] + "_" + PLFGKLGCOMD))
					{
						MGJCMCPCPDN = -1f;
						IMBKMMOCBBF = -1f;
					}
				}
				else
				{
					if (GLNKHGMAAJJ[9] == 1 && Input.GetAxis(HKJOAJOKOIJ.MDMEMGKAOOF[AONLBFHIEEI[9]] + "_" + PLFGKLGCOMD) > 0f)
					{
						JLBOEDNDIPI = 1f;
						PNLIFOBMMGG = 1f;
					}
					if (GLNKHGMAAJJ[9] == -1 && Input.GetAxis(HKJOAJOKOIJ.MDMEMGKAOOF[AONLBFHIEEI[9]] + "_" + PLFGKLGCOMD) < 0f)
					{
						JLBOEDNDIPI = 1f;
						PNLIFOBMMGG = 1f;
					}
					if (GLNKHGMAAJJ[12] == -1 && Input.GetAxis(HKJOAJOKOIJ.MDMEMGKAOOF[AONLBFHIEEI[11]] + "_" + PLFGKLGCOMD) < 0f)
					{
						JLBOEDNDIPI = -1f;
						PNLIFOBMMGG = -1f;
					}
					if (GLNKHGMAAJJ[12] == 1 && Input.GetAxis(HKJOAJOKOIJ.MDMEMGKAOOF[AONLBFHIEEI[11]] + "_" + PLFGKLGCOMD) > 0f)
					{
						JLBOEDNDIPI = -1f;
						PNLIFOBMMGG = -1f;
					}
					if (GLNKHGMAAJJ[10] == 1 && Input.GetAxis(HKJOAJOKOIJ.MDMEMGKAOOF[AONLBFHIEEI[10]] + "_" + PLFGKLGCOMD) > 0f)
					{
						MGJCMCPCPDN = 1f;
						IMBKMMOCBBF = 1f;
					}
					if (GLNKHGMAAJJ[10] == -1 && Input.GetAxis(HKJOAJOKOIJ.MDMEMGKAOOF[AONLBFHIEEI[10]] + "_" + PLFGKLGCOMD) < 0f)
					{
						MGJCMCPCPDN = 1f;
						IMBKMMOCBBF = 1f;
					}
					if (GLNKHGMAAJJ[12] == -1 && Input.GetAxis(HKJOAJOKOIJ.MDMEMGKAOOF[AONLBFHIEEI[12]] + "_" + PLFGKLGCOMD) < 0f)
					{
						MGJCMCPCPDN = -1f;
						IMBKMMOCBBF = -1f;
					}
					if (GLNKHGMAAJJ[12] == 1 && Input.GetAxis(HKJOAJOKOIJ.MDMEMGKAOOF[AONLBFHIEEI[12]] + "_" + PLFGKLGCOMD) > 0f)
					{
						MGJCMCPCPDN = -1f;
						IMBKMMOCBBF = -1f;
					}
				}
				JFOFJEGBKGM = Input.GetAxis(HKJOAJOKOIJ.MDMEMGKAOOF[AONLBFHIEEI[17]] + "_" + PLFGKLGCOMD);
				if (GLNKHGMAAJJ[17] < 0)
				{
					JFOFJEGBKGM = 0f - JFOFJEGBKGM;
				}
				NADKBGCANCN = Input.GetAxis(HKJOAJOKOIJ.MDMEMGKAOOF[AONLBFHIEEI[16]] + "_" + PLFGKLGCOMD);
				if (GLNKHGMAAJJ[16] < 0)
				{
					NADKBGCANCN = 0f - NADKBGCANCN;
				}
				if (Mathf.Abs(JFOFJEGBKGM) > 0.1f || Mathf.Abs(NADKBGCANCN) > 0.1f)
				{
					IOIJFFLMBCH[5] = MBLIOKEDHHB.NMOEOBONLLB(JFOFJEGBKGM, NADKBGCANCN);
				}
				if (Input.GetButton(HKJOAJOKOIJ.CCJEBOOICOE[AONLBFHIEEI[1]] + "_" + PLFGKLGCOMD))
				{
					IOIJFFLMBCH[1] = 1;
				}
				if (Input.GetButton(HKJOAJOKOIJ.CCJEBOOICOE[AONLBFHIEEI[2]] + "_" + PLFGKLGCOMD))
				{
					IOIJFFLMBCH[2] = 1;
				}
				if (Input.GetButton(HKJOAJOKOIJ.CCJEBOOICOE[AONLBFHIEEI[3]] + "_" + PLFGKLGCOMD))
				{
					IOIJFFLMBCH[3] = 1;
				}
				if (Input.GetButton(HKJOAJOKOIJ.CCJEBOOICOE[AONLBFHIEEI[4]] + "_" + PLFGKLGCOMD))
				{
					IOIJFFLMBCH[4] = 1;
				}
				if (Input.GetButton(HKJOAJOKOIJ.CCJEBOOICOE[AONLBFHIEEI[5]] + "_" + PLFGKLGCOMD))
				{
					FHBEOIPFFDA = 1;
					IOIJFFLMBCH[6] = -1;
				}
				if (Input.GetButton(HKJOAJOKOIJ.CCJEBOOICOE[AONLBFHIEEI[6]] + "_" + PLFGKLGCOMD))
				{
					OHEIJEDGKLJ = 1;
					IOIJFFLMBCH[6] = 1;
				}
				if (GLNKHGMAAJJ[7] == 0 && Input.GetButton(HKJOAJOKOIJ.CCJEBOOICOE[AONLBFHIEEI[7]] + "_" + PLFGKLGCOMD))
				{
					PNGFDALFGLE = 1f;
				}
				if (GLNKHGMAAJJ[7] == 1)
				{
					PNGFDALFGLE = Input.GetAxis(HKJOAJOKOIJ.MDMEMGKAOOF[AONLBFHIEEI[7]] + "_" + PLFGKLGCOMD);
				}
				if (GLNKHGMAAJJ[7] == 2)
				{
					PNGFDALFGLE = (Input.GetAxis(HKJOAJOKOIJ.MDMEMGKAOOF[AONLBFHIEEI[7]] + "_" + PLFGKLGCOMD) + 1f) / 2f;
				}
				if (GLNKHGMAAJJ[8] == 0 && Input.GetButton(HKJOAJOKOIJ.CCJEBOOICOE[AONLBFHIEEI[8]] + "_" + PLFGKLGCOMD))
				{
					EMJMDDNMFFA = 1f;
				}
				if (GLNKHGMAAJJ[8] == 1)
				{
					EMJMDDNMFFA = Input.GetAxis(HKJOAJOKOIJ.MDMEMGKAOOF[AONLBFHIEEI[8]] + "_" + PLFGKLGCOMD);
				}
				if (GLNKHGMAAJJ[8] == 2)
				{
					EMJMDDNMFFA = (Input.GetAxis(HKJOAJOKOIJ.MDMEMGKAOOF[AONLBFHIEEI[8]] + "_" + PLFGKLGCOMD) + 1f) / 2f;
				}
				if (Input.GetButton(HKJOAJOKOIJ.CCJEBOOICOE[AONLBFHIEEI[15]] + "_" + PLFGKLGCOMD))
				{
					PIKHNPIDIMM = 1;
				}
				if (Input.GetButton(HKJOAJOKOIJ.CCJEBOOICOE[AONLBFHIEEI[18]] + "_" + PLFGKLGCOMD))
				{
					DMHJOHCAIAD = 1;
				}
				if (Input.GetButton(HKJOAJOKOIJ.CCJEBOOICOE[AONLBFHIEEI[19]] + "_" + PLFGKLGCOMD))
				{
					DHBFOHLEFOD[1] = 1;
				}
				if (Input.GetButton(HKJOAJOKOIJ.CCJEBOOICOE[AONLBFHIEEI[20]] + "_" + PLFGKLGCOMD))
				{
					DHBFOHLEFOD[2] = 1;
				}
			}
		}
		if (LIPNHOMGGHF.FAKHAFKOBPB == 50 && OHNMGDDLPIC >= 1 && OHNMGDDLPIC <= 4 && LIPNHOMGGHF.ANFMAHGLGJN < 12)
		{
			Debug.Log("Disregarding button" + OHNMGDDLPIC + " at screenTim=" + LIPNHOMGGHF.ANFMAHGLGJN);
			IOIJFFLMBCH[OHNMGDDLPIC] = 0;
		}
		if (BPJFLJPKKJK >= 2 && BPJFLJPKKJK <= 9)
		{
			if (PNGFDALFGLE < 0.5f)
			{
				PNGFDALFGLE = 0f;
			}
			if (EMJMDDNMFFA < 0.5f)
			{
				EMJMDDNMFFA = 0f;
			}
			if (PNGFDALFGLE >= 1f && EMJMDDNMFFA < 1f)
			{
				FCLGPMFNEPE = -1f;
			}
			if (EMJMDDNMFFA >= 1f && PNGFDALFGLE < 1f)
			{
				FCLGPMFNEPE = 1f;
			}
			if (PNGFDALFGLE >= 1f && EMJMDDNMFFA >= 1f)
			{
				if (FCLGPMFNEPE == 1f)
				{
					FCLGPMFNEPE = -2f;
				}
				if (FCLGPMFNEPE == -1f)
				{
					FCLGPMFNEPE = 2f;
				}
			}
			if (PNGFDALFGLE < 1f && EMJMDDNMFFA < 1f)
			{
				FCLGPMFNEPE = 0f;
			}
		}
		if (BPJFLJPKKJK >= 2 && NAEEIFNFBBO.GAABAPFHBPM == 1 && HPOKFBBGEBG() != 0f)
		{
			Cursor.visible = false;
		}
		if (PLFGKLGCOMD > 0 && BPJFLJPKKJK >= 2 && BPJFLJPKKJK <= 9 && AHBNKMMMGFI > 0 && HKJOAJOKOIJ.EMLDNFEIKCK != PLFGKLGCOMD)
		{
			BDCKBOLGDNB();
		}
		if (LIPNHOMGGHF.FAKHAFKOBPB == 50 && BPJFLJPKKJK >= 2 && AHBNKMMMGFI > 0 && FOAPDJMIFGP == 0 && DHBFOHLEFOD[2] > 0)
		{
			JIIMLBLGKAL();
		}
		if (NAEEIFNFBBO.JPNIIADMEIE == 0 && LIPNHOMGGHF.GCJKOBOBIGA == 0 && LIPNHOMGGHF.ANFMAHGLGJN > 15 && BPJFLJPKKJK >= 2 && LIPNHOMGGHF.FAKHAFKOBPB == 50 && (NEGAFEHECNL.LODPJDDLEKI < 1500 || NEGAFEHECNL.LODPJDDLEKI >= 1540) && (MGJCMCPCPDN != 0f || JLBOEDNDIPI != 0f))
		{
			IMBKMMOCBBF = LFGHFKBKHOJ;
			PNLIFOBMMGG = APEDCJMNPFK;
			BLNKDHIGFAN.IFPJBJLEEDB = MGJCMCPCPDN;
			BLNKDHIGFAN.LHBKHGBDPLH = (0f - JLBOEDNDIPI) * 0.2f;
			BLNKDHIGFAN.KHKIEPDJELK = JLBOEDNDIPI * 0.75f;
			BLNKDHIGFAN.GIBHLNFEPKE = 2f;
		}
	}

	public void IKONMOHNADC()
	{
		if (LIPNHOMGGHF.FAKHAFKOBPB == 14 && FOAPDJMIFGP > 0 && KNAGBDPGBMB == 0)
		{
			if (KKDJJEMPLGI >= 1f && BPAHGEMEIHF >= KKDJJEMPLGI)
			{
				KKDJJEMPLGI = 0.95f;
			}
			if (KKDJJEMPLGI <= 1f && BPAHGEMEIHF <= KKDJJEMPLGI)
			{
				KKDJJEMPLGI = 1.05f;
			}
		}
		else
		{
			KKDJJEMPLGI = 1f;
		}
		BPAHGEMEIHF = Mathf.MoveTowards(BPAHGEMEIHF, KKDJJEMPLGI, 0.005f);
		if (LIPNHOMGGHF.FAKHAFKOBPB == 50)
		{
			BPAHGEMEIHF = 0.75f;
		}
		float num = 1f;
		if ((LIPNHOMGGHF.FAKHAFKOBPB == 14 || LIPNHOMGGHF.FAKHAFKOBPB == 50) && FOAPDJMIFGP > 0)
		{
			float num2 = NAEEIFNFBBO.FHPCDHIGILG(Camera.main.transform.position.x, Camera.main.transform.position.z, NJBJIIIACEP.OAAMGFLINOB[FOAPDJMIFGP].NJDGEELLAKG, NJBJIIIACEP.OAAMGFLINOB[FOAPDJMIFGP].BMFDFFLPBOJ);
			num = 2f - num2 / 45f;
			if (num < 0.3f)
			{
				num = 0.3f;
			}
		}
		AGEGHJOCFHG.transform.localScale = new Vector3(BPAHGEMEIHF * num, BPAHGEMEIHF * num, BPAHGEMEIHF * num);
	}
}

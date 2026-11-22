using UnityEngine;

public class GDFKEAMIOAG
{
	public int PLFGKLGCOMD;

	public int LDMGKMEGLIN;

	public int KJELLNJFNGO;

	public int GKNIAFAOLJK;

	public int AHBNKMMMGFI;

	public GameObject BHKGKKLDDBC;

	public GameObject PCNHIIPBNEK;

	public GameObject OCDAGGNJNLJ;

	public AudioSource GPGOFIFBCLP;

	public AudioSource MJKHBFKHJME;

	public float NJDGEELLAKG;

	public float FNNBCDPJBIO;

	public float BMFDFFLPBOJ;

	public float EKOHAKPAOGN;

	public float IGJHLDNPBPL;

	public float DOEBJOGHIFL;

	public float IJPOGOBJCGN;

	public float AAPMLHAGBGF;

	public float BEIBGCMEHCA;

	public float EGLIIACBMNF;

	public float IOMPAPDGKGP;

	public float[] IKMJNDOACJN = new float[4];

	public float[] DGCEFCDCPLD = new float[4];

	public float[] IOJPNOJLHIM = new float[4];

	public float PJJFOALHEPF;

	public float IKJJIDKJOLM;

	public float JCGBPCMJLJD;

	public float EGAGEEIJFOE;

	public float HNNHBIJDBNH = 1f;

	public Transform DOHNEBGLGFN;

	public Transform FMFMLJHOBLE;

	public float PBFPKLBNELN;

	public int PJBDPHENJAD;

	public int FDMEIKOELEO;

	public int[] KPEFINJBJLJ;

	public int NHPBJKEKNGA;

	public int BGPEKDFJGII;

	public int KDFCBHGKOKE;

	public int IAHDAIKICAI;

	public float HEEBOAENLBN = 1f;

	public float KDDMNDNDAPL;

	public Vector3 DAFHMKMKIFF;

	public Vector3 ONNIHNBMCBD;

	public Vector3 IPEFDKPLIAA;

	public Vector3 AGNNECLKOCH;

	public Vector3 JFNOICCHGMO;

	public Vector3 IONAHCBOOIJ;

	public int LPGGDECCCKL;

	public int KCANMKBKDEJ;

	public SkinnedMeshRenderer HKCFBHFJNDM;

	public int INDIFJDPKNP;

	public float JLCCGJEMDGI;

	public float KKKBHNKBGIA;

	public Transform NJNLIAIIBKO;

	public Material KEFCKJAENEG;

	public GameObject OFEFGOADEBM;

	public GameObject EHFEOGGGPLD;

	public AudioSource GCMPJBKKAFE;

	public Material EFEJEFHDNAM;

	public Material JGECPGMJAMH;

	public int HBCKJOKMGFN;

	public float KJNEOFOPBMO;

	public float CJPKAFMEIPM;

	public int BPJFLJPKKJK;

	public int IKONDJPBOGP;

	public string CMECDGMCMLC = "Name";

	public string NONJIHAJAKC = "Filename";

	public AudioClip[] CBBOMMJEMEF;

	public float JNLAJNFCDHA = 1f;

	public float NALEIJHPOHN;

	public float FBAMIOMCLKM;

	public float NIMHPNKOPAE;

	public float EIFCLCNIPKA;

	public float NJKGLFMAKNK;

	public float HNHEMLEAKOM;

	public float BEMKANDCFCP;

	public int GMKNMBGJOHO;

	public int ALHFBJLEELL;

	public int GMNHNDEEIBA;

	public Color OJNPFNEELLF;

	public float JBPLOCEGELF = 1f;

	public float AIGLNKFAPHK = 1f;

	public float GKKNIDCKBFD = 1f;

	public int FJBNEAKPHDH;

	public int FOEHOAJMLFN;

	public int BCBNIBNNDKF;

	public int CHKGDFAGEBI = 100;

	public int LHNPOFPOGDJ;

	public void INFIPEAODMN(float CDNNGHGFALM)
	{
		int num = NAEEIFNFBBO.PMEEFNOLAGF(0, CBBOMMJEMEF.Length - 1);
		Debug.Log("Random weapon sound = " + num + " / " + CBBOMMJEMEF.Length + " at vol=" + CDNNGHGFALM);
		if (num == 0 && CBBOMMJEMEF[0] == null)
		{
			num = 1;
		}
		if (CBBOMMJEMEF[num] == CHLPMKEGJBJ.PKJCEOOHMAI[1] || CBBOMMJEMEF[num] == CHLPMKEGJBJ.PKJCEOOHMAI[2])
		{
			CDNNGHGFALM = (CDNNGHGFALM + 1f) / 2f;
		}
		if (NONJIHAJAKC != "Chainsaw" || BGPEKDFJGII == 0)
		{
			CHLPMKEGJBJ.BPLLANFDDDP(GPGOFIFBCLP, CBBOMMJEMEF[num], -0.2f, CDNNGHGFALM);
		}
		if (NAEEIFNFBBO.FLBPMILCAAL(NONJIHAJAKC) == "Barbed" || NONJIHAJAKC == "Chainsaw")
		{
			CHLPMKEGJBJ.BPLLANFDDDP(GPGOFIFBCLP, CHLPMKEGJBJ.ODHNONGFMBD[NAEEIFNFBBO.PMEEFNOLAGF(1, 2)], -0.2f, Random.Range(CDNNGHGFALM, 1f));
		}
		if (NONJIHAJAKC == "Guitar")
		{
			CHLPMKEGJBJ.BPLLANFDDDP(GPGOFIFBCLP, CHLPMKEGJBJ.BNJAFODPEKH[NAEEIFNFBBO.PMEEFNOLAGF(1, 3)], -0.1f, Random.Range(0.1f, CDNNGHGFALM));
		}
		if (HBCKJOKMGFN > 0 && GCMPJBKKAFE != null)
		{
			CHLPMKEGJBJ.BPLLANFDDDP(GPGOFIFBCLP, CHLPMKEGJBJ.LHHBDNBCCMJ, -0.2f, GCMPJBKKAFE.volume);
		}
		if (HBCKJOKMGFN < 0)
		{
			CHLPMKEGJBJ.BPLLANFDDDP(GPGOFIFBCLP, CHLPMKEGJBJ.LHHBDNBCCMJ, -0.2f, CDNNGHGFALM / 2f);
		}
		if (CDNNGHGFALM > 0.5f && (KCANMKBKDEJ < 0 || NJNLIAIIBKO != null))
		{
			KKKBHNKBGIA += CDNNGHGFALM * 10f * Random.Range(1f, CDNNGHGFALM * 10f);
		}
		if (GMKNMBGJOHO > 0)
		{
			int num2 = Mathf.RoundToInt((float)ALHFBJLEELL * (1f / CDNNGHGFALM));
			if (BGPEKDFJGII > 0)
			{
				DFOGOCNBECG dFOGOCNBECG = NJBJIIIACEP.OAAMGFLINOB[BGPEKDFJGII];
				num2 *= 2;
				if ((dFOGOCNBECG.NLDPMDNKGIC >= 70 && dFOGOCNBECG.NLDPMDNKGIC < 90) || dFOGOCNBECG.NLDPMDNKGIC == 53 || dFOGOCNBECG.LMMJLINJJHA > 0)
				{
					num2 *= 10;
				}
				Debug.Log("Risking impact explosion at chance=" + num2 + " from anim=" + dFOGOCNBECG.NLDPMDNKGIC + " subAnim=" + dFOGOCNBECG.LMMJLINJJHA);
			}
			OFLBLABNPOF(num2);
		}
		if (NONJIHAJAKC == "Skateboard" && PBFPKLBNELN < 10f * CDNNGHGFALM)
		{
			PBFPKLBNELN = (float)NAEEIFNFBBO.PMEEFNOLAGF(10, 90) * CDNNGHGFALM;
		}
		if (NONJIHAJAKC == "Chainsaw" && PBFPKLBNELN < CDNNGHGFALM)
		{
			PBFPKLBNELN = CDNNGHGFALM;
		}
		if (BGPEKDFJGII > 0)
		{
			if (Random.Range(-25f, CDNNGHGFALM) >= 0.5f)
			{
				DBJHHGNGAIO();
			}
		}
		else if (Random.Range(-5f, CDNNGHGFALM) >= 0.5f)
		{
			DBJHHGNGAIO();
		}
	}

	public void ICGNAJFLAHL(int APCLJHNGGFM, int CDBLEDLMLEF, int CHMHJJNEMKB = 0)
	{
		PLFGKLGCOMD = APCLJHNGGFM;
		AHBNKMMMGFI = 1;
		LDMGKMEGLIN = CDBLEDLMLEF;
		if (LDMGKMEGLIN > 0)
		{
			BPJFLJPKKJK = JFLEBEBCGFA.LOHDDEFHOIF[LDMGKMEGLIN].type;
		}
		else
		{
			if (CHMHJJNEMKB >= 64 && CHMHJJNEMKB <= 65)
			{
				CHMHJJNEMKB = NAEEIFNFBBO.PMEEFNOLAGF(64, 65);
			}
			BPJFLJPKKJK = CHMHJJNEMKB;
		}
		if (BPJFLJPKKJK == 0 || BPJFLJPKKJK > JFLEBEBCGFA.JECOJHEMKFP || JFLEBEBCGFA.COMEDPJDBKM(BPJFLJPKKJK) == 0)
		{
			BPJFLJPKKJK = JFLEBEBCGFA.AGPMGEKLILB();
			if (World.arenaShape > 0)
			{
				if ((BPJFLJPKKJK == 10 || BPJFLJPKKJK == 33 || BPJFLJPKKJK == 39 || BPJFLJPKKJK == 40 || BPJFLJPKKJK == 109) && NAEEIFNFBBO.PMEEFNOLAGF(0, 1) > 0)
				{
					BPJFLJPKKJK = JFLEBEBCGFA.AGPMGEKLILB();
				}
				if (((BPJFLJPKKJK >= 44 && BPJFLJPKKJK <= 49) || (BPJFLJPKKJK >= 87 && BPJFLJPKKJK <= 94)) && NAEEIFNFBBO.PMEEFNOLAGF(0, 4) > 0)
				{
					BPJFLJPKKJK = JFLEBEBCGFA.AGPMGEKLILB();
				}
				if ((BPJFLJPKKJK >= 7 && BPJFLJPKKJK <= 9) || BPJFLJPKKJK == 12 || BPJFLJPKKJK == 13 || BPJFLJPKKJK == 18 || BPJFLJPKKJK == 21 || BPJFLJPKKJK == 28 || BPJFLJPKKJK == 36 || BPJFLJPKKJK == 42 || BPJFLJPKKJK == 109)
				{
					if (NAEEIFNFBBO.PMEEFNOLAGF(0, 2) == 0)
					{
						BPJFLJPKKJK = 35;
					}
					if (NAEEIFNFBBO.PMEEFNOLAGF(0, 2) == 0)
					{
						BPJFLJPKKJK = 6;
					}
				}
			}
		}
		Debug.Log("Loading weapon of type=" + BPJFLJPKKJK + " at slot=" + PLFGKLGCOMD + " from stock=" + LDMGKMEGLIN);
		if (LDMGKMEGLIN > 0)
		{
			JNLAJNFCDHA = JFLEBEBCGFA.LOHDDEFHOIF[LDMGKMEGLIN].scale;
		}
		else
		{
			JNLAJNFCDHA = 1f;
			if (BPJFLJPKKJK == 65)
			{
				JNLAJNFCDHA = Random.Range(1f, 1.5f);
			}
		}
		if (LIPNHOMGGHF.FAKHAFKOBPB == 11 || LIPNHOMGGHF.FAKHAFKOBPB == 15 || LIPNHOMGGHF.FAKHAFKOBPB == 20)
		{
			JNLAJNFCDHA *= 0.4f;
		}
		KMOINLEIEFP(BPJFLJPKKJK);
		BHKGKKLDDBC = Object.Instantiate(Resources.Load("Weapons/" + NONJIHAJAKC)) as GameObject;
		BHKGKKLDDBC.name = "Weapon " + PLFGKLGCOMD;
		PCNHIIPBNEK = BHKGKKLDDBC.transform.Find("Model").gameObject;
		if (PCNHIIPBNEK.transform.Find("Tip") != null)
		{
			OCDAGGNJNLJ = PCNHIIPBNEK.transform.Find("Tip").gameObject;
		}
		else
		{
			OCDAGGNJNLJ = PCNHIIPBNEK;
		}
		GPGOFIFBCLP = BHKGKKLDDBC.GetComponent<AudioSource>();
		MJKHBFKHJME = PCNHIIPBNEK.GetComponent<AudioSource>();
		CJPKAFMEIPM = 0f;
		if (KCANMKBKDEJ != 0)
		{
			HKCFBHFJNDM = PCNHIIPBNEK.GetComponent<SkinnedMeshRenderer>();
		}
		BHKGKKLDDBC.transform.localScale = new Vector3(JNLAJNFCDHA, JNLAJNFCDHA, JNLAJNFCDHA);
		if (CMECDGMCMLC == "Skateboard")
		{
			DOHNEBGLGFN = PCNHIIPBNEK.transform.Find("Axels/FrontWheels");
			FMFMLJHOBLE = PCNHIIPBNEK.transform.Find("Axels/RearWheels");
			PBFPKLBNELN = 0f;
		}
		if (NONJIHAJAKC == "Chainsaw")
		{
			KEFCKJAENEG = PCNHIIPBNEK.transform.Find("Chain").GetComponent<Renderer>().material;
		}
		if (GMNHNDEEIBA == 101)
		{
			NJNLIAIIBKO = PCNHIIPBNEK.transform.Find("Liquid");
		}
		Color color = JFLEBEBCGFA.EGJMHPEKPBO(BPJFLJPKKJK);
		if (LDMGKMEGLIN > 0)
		{
			color = new Color(JFLEBEBCGFA.LOHDDEFHOIF[LDMGKMEGLIN].colourR, JFLEBEBCGFA.LOHDDEFHOIF[LDMGKMEGLIN].colourG, JFLEBEBCGFA.LOHDDEFHOIF[LDMGKMEGLIN].colourB);
		}
		if (NAEEIFNFBBO.CBMHGKFFHJE == 1 && FFCEGMEAIBP.LOBDMDPMFLK == 1 && NAEEIFNFBBO.EPNLHPHFEOB > 0 && NONJIHAJAKC == "Backpack")
		{
			for (int i = 0; i <= 2; i++)
			{
				int num = Characters.c[Characters.star].GPFPPJEOJPE(i);
				if (num > 0)
				{
					color = new Color(JFLEBEBCGFA.LOHDDEFHOIF[num].colourR, JFLEBEBCGFA.LOHDDEFHOIF[num].colourG, JFLEBEBCGFA.LOHDDEFHOIF[num].colourB);
				}
			}
		}
		if (color != Color.white)
		{
			if (NONJIHAJAKC == "Backpack")
			{
				PFKAPGFJKHH.DCHOONCENIP(PCNHIIPBNEK.transform.GetComponent<Renderer>().material, color.r, color.g, color.b);
			}
			if (NONJIHAJAKC == "Book")
			{
				PFKAPGFJKHH.DCHOONCENIP(PCNHIIPBNEK.transform.GetComponent<SkinnedMeshRenderer>().materials[0], color.r, color.g, color.b);
			}
		}
		if (BPJFLJPKKJK < 0)
		{
			PFKAPGFJKHH.KOEGCIGBHBG(PCNHIIPBNEK, BPJFLJPKKJK);
		}
		if ((LIPNHOMGGHF.FAKHAFKOBPB == 50 || LIPNHOMGGHF.FAKHAFKOBPB == 70) && CDBLEDLMLEF == 0)
		{
			int num2 = 1;
			int num3 = 0;
			float num4 = (FBAMIOMCLKM + NIMHPNKOPAE) / 2f;
			num4 = 0f - (6f - num4);
			if (num4 > 0f)
			{
				num4 = 0f;
			}
			do
			{
				Vector3 vector = World.DIHKHJLKFNC(World.location, 2);
				NJDGEELLAKG = vector.x;
				BMFDFFLPBOJ = vector.z;
				AAPMLHAGBGF = NAEEIFNFBBO.PMEEFNOLAGF(0, 359);
				num2 = 1;
				num3++;
				if (LIPNHOMGGHF.FAKHAFKOBPB == 50 && World.ringShape > 0)
				{
					if (JFLEBEBCGFA.OOKPLJBLDBG >= 64 && JFLEBEBCGFA.OOKPLJBLDBG <= 65 && BPJFLJPKKJK >= 64 && BPJFLJPKKJK <= 65)
					{
						JFLEBEBCGFA.OOKPLJBLDBG = BPJFLJPKKJK;
					}
					if (GIMNNPMAKNJ.MDLFHNCMFDO(NJDGEELLAKG, BMFDFFLPBOJ, num4) > 0)
					{
						if (JFLEBEBCGFA.LGPEMCGEEPN < 0 || (JFLEBEBCGFA.OOKPLJBLDBG > 0 && BPJFLJPKKJK != JFLEBEBCGFA.OOKPLJBLDBG))
						{
							num2 = 0;
						}
					}
					else if (JFLEBEBCGFA.LGPEMCGEEPN > 0 && ((JFLEBEBCGFA.OOKPLJBLDBG > 0 && BPJFLJPKKJK == JFLEBEBCGFA.OOKPLJBLDBG) || JFLEBEBCGFA.OOKPLJBLDBG <= 0))
					{
						num2 = 0;
					}
				}
				if (LIPNHOMGGHF.FAKHAFKOBPB == 50)
				{
					_ = World.arenaShape * World.arenaBarriers;
				}
			}
			while (num3 < 100 && num2 == 0);
		}
		if (LDMGKMEGLIN > 0)
		{
			NJDGEELLAKG = JFLEBEBCGFA.LOHDDEFHOIF[LDMGKMEGLIN].x;
			FNNBCDPJBIO = JFLEBEBCGFA.LOHDDEFHOIF[LDMGKMEGLIN].y;
			BMFDFFLPBOJ = JFLEBEBCGFA.LOHDDEFHOIF[LDMGKMEGLIN].z;
			AAPMLHAGBGF = JFLEBEBCGFA.LOHDDEFHOIF[LDMGKMEGLIN].angle;
			KKKBHNKBGIA = 100f - JFLEBEBCGFA.LOHDDEFHOIF[LDMGKMEGLIN].health;
		}
		NHKFKPMMKNG(1);
		FNNBCDPJBIO = EKOHAKPAOGN;
		IGJHLDNPBPL = NJDGEELLAKG;
		DOEBJOGHIFL = FNNBCDPJBIO;
		IJPOGOBJCGN = BMFDFFLPBOJ;
		BEIBGCMEHCA = AAPMLHAGBGF;
		BHKGKKLDDBC.transform.position = new Vector3(NJDGEELLAKG, FNNBCDPJBIO, BMFDFFLPBOJ);
		BHKGKKLDDBC.transform.eulerAngles = new Vector3(0f, AAPMLHAGBGF, 0f);
		KPEFINJBJLJ = new int[NJBJIIIACEP.KLDJKHPCDHM + 1];
		HBCKJOKMGFN = 0;
		if (LDMGKMEGLIN > 0)
		{
			HBCKJOKMGFN = JFLEBEBCGFA.LOHDDEFHOIF[LDMGKMEGLIN].fireTim;
		}
		Transform transform = PCNHIIPBNEK.transform.Find("Fire");
		if (transform != null)
		{
			OFEFGOADEBM = transform.gameObject;
			EFEJEFHDNAM = OFEFGOADEBM.GetComponent<Renderer>().material;
			GCMPJBKKAFE = OFEFGOADEBM.GetComponent<AudioSource>();
			GCMPJBKKAFE.volume *= CHLPMKEGJBJ.LPEEMOBBPDE * CHLPMKEGJBJ.LPEEMOBBPDE;
			if (HBCKJOKMGFN <= 0)
			{
				OFEFGOADEBM.SetActive(value: false);
			}
		}
		Transform transform2 = PCNHIIPBNEK.transform.Find("Smoke");
		if (transform2 != null)
		{
			EHFEOGGGPLD = transform2.gameObject;
			JGECPGMJAMH = EHFEOGGGPLD.GetComponent<Renderer>().material;
			if (HBCKJOKMGFN == 0)
			{
				EHFEOGGGPLD.SetActive(value: false);
			}
		}
		LPGGDECCCKL = 0;
		if (LDMGKMEGLIN > 0 && JFLEBEBCGFA.LOHDDEFHOIF[LDMGKMEGLIN].holder > 0)
		{
			for (int j = 1; j <= NJBJIIIACEP.NBBBLJDBLNM; j++)
			{
				DFOGOCNBECG dFOGOCNBECG = NJBJIIIACEP.OAAMGFLINOB[j];
				Stock stock = JFLEBEBCGFA.LOHDDEFHOIF[LDMGKMEGLIN];
				if (dFOGOCNBECG.GOOKPABIPBC != stock.holder)
				{
					continue;
				}
				int num5 = 1;
				if (stock.wear > 0)
				{
					num5 = 2;
				}
				if (stock.wear == 10)
				{
					num5 = 1;
				}
				if (stock.wear == 13)
				{
					num5 = -1;
				}
				dFOGOCNBECG.JGIHKIEMKKG(PLFGKLGCOMD, num5);
				HEEBOAENLBN = 1f;
				if (num5 == 2)
				{
					KDFCBHGKOKE = stock.wear;
					if (NONJIHAJAKC == "Belt")
					{
						INDIFJDPKNP = KDFCBHGKOKE + 2;
					}
				}
				IHPBNCPPKNJ(1f);
				if (dFOGOCNBECG.GOOKPABIPBC == Characters.star && stock.origin > 0 && stock.location != stock.origin && stock.owner != Characters.star && Progress.bank > CHKGDFAGEBI)
				{
					dFOGOCNBECG.PNICILJFMDA(this);
				}
			}
		}
		if (NONJIHAJAKC == "Pay Phone" && LIPNHOMGGHF.FAKHAFKOBPB == 50 && GIMNNPMAKNJ.CEIEEMCIOMD > 0 && GIMNNPMAKNJ.MKAIGHEJEBJ > 0 && PJBDPHENJAD == 0 && BGPEKDFJGII == 0)
		{
			for (int k = 1; k <= GIMNNPMAKNJ.CEIEEMCIOMD; k++)
			{
				if (GIMNNPMAKNJ.CEIEEMCIOMD > 0 && PJBDPHENJAD == 0 && FDMEIKOELEO == 0 && GIMNNPMAKNJ.LCJFMEAFLBH[k].HHFIFJPHINJ == "Phone" && GIMNNPMAKNJ.LCJFMEAFLBH[k].FDMEIKOELEO.Length != 0 && GIMNNPMAKNJ.LCJFMEAFLBH[k].AHBNKMMMGFI > 0 && GIMNNPMAKNJ.LCJFMEAFLBH[k].LCLNGLHIFNA(GIMNNPMAKNJ.LCJFMEAFLBH[k].FDMEIKOELEO[1], 0) == 0)
				{
					PJBDPHENJAD = -k;
					FDMEIKOELEO = 1;
				}
				if (PJBDPHENJAD < 0)
				{
					OILCIILGCBI(GIMNNPMAKNJ.LCJFMEAFLBH[-PJBDPHENJAD], FDMEIKOELEO, 1f);
					break;
				}
			}
		}
		if (LIPNHOMGGHF.FAKHAFKOBPB != 50 || GIMNNPMAKNJ.CEIEEMCIOMD <= 0 || GIMNNPMAKNJ.MKAIGHEJEBJ <= 0 || PJBDPHENJAD != 0 || BGPEKDFJGII != 0)
		{
			return;
		}
		for (int l = 1; l <= GIMNNPMAKNJ.CEIEEMCIOMD; l++)
		{
			int num6 = NAEEIFNFBBO.PMEEFNOLAGF(1, GIMNNPMAKNJ.CEIEEMCIOMD);
			if (GIMNNPMAKNJ.LCJFMEAFLBH[num6].FDMEIKOELEO != null)
			{
				int eJKLACFPCOF = NAEEIFNFBBO.PMEEFNOLAGF(1, GIMNNPMAKNJ.LCJFMEAFLBH[num6].FDMEIKOELEO.Length - 1);
				OILCIILGCBI(GIMNNPMAKNJ.LCJFMEAFLBH[num6], eJKLACFPCOF, 1f);
			}
			if (PJBDPHENJAD != 0)
			{
				break;
			}
		}
	}

	public int CKFEHGDGJIM(int AHHFKJFONJN)
	{
		int result = 0;
		if (PLFGKLGCOMD > 0 && AHHFKJFONJN > 0)
		{
			DFOGOCNBECG dFOGOCNBECG = NJBJIIIACEP.OAAMGFLINOB[AHHFKJFONJN];
			if (PLFGKLGCOMD > 0 && dFOGOCNBECG.GPFAJPNGLLK(PLFGKLGCOMD) == 0 && (dFOGOCNBECG.JIFMEHIKLDI[0] == 0 || dFOGOCNBECG.JIFMEHIKLDI[1] == 0))
			{
				result = 1;
				if (AHBNKMMMGFI <= 0)
				{
					result = 0;
				}
				if (BGPEKDFJGII > 0 && dFOGOCNBECG.POCGHMGBHFD(BGPEKDFJGII) == 0)
				{
					result = 0;
				}
				if (dFOGOCNBECG.LENLLJGGCCF < 0 && PLFGKLGCOMD == Mathf.Abs(dFOGOCNBECG.LENLLJGGCCF))
				{
					result = 0;
				}
				if (FFCEGMEAIBP.LOBDMDPMFLK > 0)
				{
					int num = NAEEIFNFBBO.PMEEFNOLAGF(0, 100);
					if (FFCEGMEAIBP.GDKCEGBINCM == 3)
					{
						num = 0;
					}
					if ((num <= 1 && dFOGOCNBECG.FIEMGOLBHIO == 1) || dFOGOCNBECG.FIEMGOLBHIO == 3)
					{
						if ((FFCEGMEAIBP.CADLONHABMC > 0 || FFCEGMEAIBP.GDKCEGBINCM == 3 || World.arenaCage > 0) && dFOGOCNBECG.EKOHAKPAOGN != EKOHAKPAOGN)
						{
							result = 0;
						}
						if (FFCEGMEAIBP.CADLONHABMC >= 2 && EKOHAKPAOGN == World.ringGround && dFOGOCNBECG.KGELHDKDHFM() > 0)
						{
							result = 0;
						}
					}
					if (dFOGOCNBECG.FIEMGOLBHIO == 3 && FFCEGMEAIBP.CADLONHABMC >= 2 && World.ringShape > 0 && GIMNNPMAKNJ.MDLFHNCMFDO(NJDGEELLAKG, BMFDFFLPBOJ) == 0)
					{
						result = 0;
					}
				}
			}
		}
		return result;
	}

	public void KGDDAIEPJOE(int OJDFLKCOKNM = 1)
	{
		Debug.Log("Deactivating weapon" + PLFGKLGCOMD);
		Object.Destroy(BHKGKKLDDBC);
		for (int i = 1; i <= NJBJIIIACEP.NBBBLJDBLNM; i++)
		{
			DFOGOCNBECG dFOGOCNBECG = NJBJIIIACEP.OAAMGFLINOB[i];
			for (int j = 0; j <= 2; j++)
			{
				if (dFOGOCNBECG.JIFMEHIKLDI[j] == PLFGKLGCOMD)
				{
					dFOGOCNBECG.JIFMEHIKLDI[j] = 0;
					Debug.Log(dFOGOCNBECG.EMDMDLNJFKP.name + " losing " + CMECDGMCMLC + " in hand=" + j);
				}
			}
		}
		if (OJDFLKCOKNM > 0)
		{
			BGPEKDFJGII = 0;
		}
		AHBNKMMMGFI = -1;
		if (FFCEGMEAIBP.LOBDMDPMFLK == 0 && LDMGKMEGLIN > 0)
		{
			JFLEBEBCGFA.LOHDDEFHOIF[LDMGKMEGLIN].EPHLNIOFDNI(this);
		}
	}

	public void CDEOFKOPINC(KBNFBEFCJGO LCJFMEAFLBH, int IDHFOGNOIFC = 0)
	{
		if (LIPNHOMGGHF.FAKHAFKOBPB != 50 || LCJFMEAFLBH == null || LCJFMEAFLBH.FDMEIKOELEO == null || (!(FNNBCDPJBIO > World.ground + 1f) && IDHFOGNOIFC <= 0) || LCJFMEAFLBH.GBLDMIAPNEP(NJDGEELLAKG, FNNBCDPJBIO, BMFDFFLPBOJ) <= 0 || (!(FNNBCDPJBIO < LCJFMEAFLBH.NALEIJHPOHN - EIFCLCNIPKA * 2f) && LCJFMEAFLBH.GMFOALGKLJK != 0))
		{
			return;
		}
		if (FDMEIKOELEO == 0)
		{
			FDMEIKOELEO = LCJFMEAFLBH.MDALDHBOBIE(NJDGEELLAKG, FNNBCDPJBIO, BMFDFFLPBOJ, PLFGKLGCOMD, 3f);
		}
		if (FDMEIKOELEO > 0)
		{
			if (JCGBPCMJLJD >= 0.1f)
			{
				INFIPEAODMN(JCGBPCMJLJD);
				PLCHJJPIAIH(1f);
				LCJFMEAFLBH.PLCHJJPIAIH(0.1f);
			}
			PJBDPHENJAD = -LCJFMEAFLBH.PLFGKLGCOMD;
			if (IDHFOGNOIFC > 0)
			{
				OILCIILGCBI(LCJFMEAFLBH, FDMEIKOELEO, 1f);
			}
		}
	}

	public void IHPBNCPPKNJ(float OPOEFAMEJKM = 0f)
	{
		if (KCANMKBKDEJ > 0 && HKCFBHFJNDM != null)
		{
			JLCCGJEMDGI = 100f;
			KDDMNDNDAPL = 0.1f;
			if (NONJIHAJAKC == "Belt" && BGPEKDFJGII > 0)
			{
				DFOGOCNBECG dFOGOCNBECG = NJBJIIIACEP.OAAMGFLINOB[BGPEKDFJGII];
				if (INDIFJDPKNP >= 1 && INDIFJDPKNP <= 2)
				{
					KDDMNDNDAPL = 0.05f;
					if (NAEEIFNFBBO.PMEEFNOLAGF(0, 20, 1) == 0)
					{
						INDIFJDPKNP = NAEEIFNFBBO.PMEEFNOLAGF(1, 2);
					}
				}
				if (KDFCBHGKOKE == 1 && dFOGOCNBECG.NLDPMDNKGIC != 76 && dFOGOCNBECG.NLDPMDNKGIC != 77)
				{
					INDIFJDPKNP = 3;
				}
				if (KDFCBHGKOKE == 2 && dFOGOCNBECG.NLDPMDNKGIC != 78 && dFOGOCNBECG.NLDPMDNKGIC != 79)
				{
					INDIFJDPKNP = 4;
				}
			}
			if (NONJIHAJAKC == "Backpack")
			{
				if (BGPEKDFJGII > 0 && KDFCBHGKOKE == 2)
				{
					if (LPGGDECCCKL > 0)
					{
						INDIFJDPKNP = 0;
					}
					else
					{
						INDIFJDPKNP = 2;
					}
				}
				else if (LPGGDECCCKL > 0)
				{
					INDIFJDPKNP = 1;
				}
				else
				{
					INDIFJDPKNP = 3;
				}
				if (LPGGDECCCKL > 0)
				{
					GDFKEAMIOAG obj = JFLEBEBCGFA.HLLBCKILNNG[LPGGDECCCKL];
					obj.NJDGEELLAKG = NJDGEELLAKG;
					obj.BMFDFFLPBOJ = BMFDFFLPBOJ;
					obj.FNNBCDPJBIO = FNNBCDPJBIO;
					obj.EKOHAKPAOGN = EKOHAKPAOGN;
					obj.AAPMLHAGBGF = AAPMLHAGBGF;
					if (BGPEKDFJGII > 0)
					{
						if (NJBJIIIACEP.OAAMGFLINOB[BGPEKDFJGII].NLDPMDNKGIC == 10 && NAEEIFNFBBO.PMEEFNOLAGF(0, 10000, 1) == 0)
						{
							DBJHHGNGAIO();
						}
					}
					else if (JCGBPCMJLJD != 0f && Random.Range(0f, 1000f * MBLIOKEDHHB.GJGFOKOEANG) <= JCGBPCMJLJD)
					{
						DBJHHGNGAIO();
					}
				}
			}
			if (NONJIHAJAKC == "Book" || NONJIHAJAKC == "Magazine")
			{
				INDIFJDPKNP = 0;
				if (BGPEKDFJGII > 0)
				{
					DFOGOCNBECG dFOGOCNBECG2 = NJBJIIIACEP.OAAMGFLINOB[BGPEKDFJGII];
					if (dFOGOCNBECG2.LHFJJPOPIAA > 0f && dFOGOCNBECG2.MDFJLOLDJOJ >= 181 && dFOGOCNBECG2.MDFJLOLDJOJ <= 182)
					{
						INDIFJDPKNP = 1;
					}
					if (dFOGOCNBECG2.NLDPMDNKGIC >= 1000 && dFOGOCNBECG2.NLDPMDNKGIC < 1300 && (dFOGOCNBECG2.FDIDJMFDFBO < 5f || (dFOGOCNBECG2.FDIDJMFDFBO > 100f && dFOGOCNBECG2.FDIDJMFDFBO < 110f)))
					{
						INDIFJDPKNP = 1;
					}
				}
				else if (FNNBCDPJBIO > EKOHAKPAOGN + 2f && EGAGEEIJFOE < 0f)
				{
					INDIFJDPKNP = 1;
				}
			}
			if (NONJIHAJAKC == "Bag")
			{
				if (BGPEKDFJGII > 0 || FNNBCDPJBIO > EKOHAKPAOGN + 2f || EGAGEEIJFOE > 0f)
				{
					INDIFJDPKNP = 0;
				}
				else
				{
					INDIFJDPKNP = 1;
				}
			}
			if (OPOEFAMEJKM == 1f || LIPNHOMGGHF.CMOMBJMMOBK == 1f)
			{
				KDDMNDNDAPL = 1f;
			}
			for (int i = 1; i <= KCANMKBKDEJ; i++)
			{
				float blendShapeWeight = HKCFBHFJNDM.GetBlendShapeWeight(i - 1);
				blendShapeWeight = ((INDIFJDPKNP != i) ? NAEEIFNFBBO.IFDOICDHAFC(blendShapeWeight, 0f, KDDMNDNDAPL, 25f * KDDMNDNDAPL) : NAEEIFNFBBO.IFDOICDHAFC(blendShapeWeight, JLCCGJEMDGI, KDDMNDNDAPL, 25f * KDDMNDNDAPL));
				if (HKCFBHFJNDM.sharedMesh.blendShapeCount >= i)
				{
					HKCFBHFJNDM.SetBlendShapeWeight(i - 1, blendShapeWeight);
				}
			}
		}
		if (NJNLIAIIBKO != null)
		{
			if (World.KMDDHMEINIO(NJDGEELLAKG, FNNBCDPJBIO, BMFDFFLPBOJ) > 0)
			{
				int num = 0;
				if (BGPEKDFJGII > 0)
				{
					if (PLFGKLGCOMD == NJBJIIIACEP.OAAMGFLINOB[BGPEKDFJGII].JIFMEHIKLDI[0] && NJBJIIIACEP.OAAMGFLINOB[BGPEKDFJGII].LHFJJPOPIAA > 0f && NJBJIIIACEP.OAAMGFLINOB[BGPEKDFJGII].MDFJLOLDJOJ == 126)
					{
						num = 1;
					}
					if (PLFGKLGCOMD == NJBJIIIACEP.OAAMGFLINOB[BGPEKDFJGII].JIFMEHIKLDI[1] && NJBJIIIACEP.OAAMGFLINOB[BGPEKDFJGII].LHFJJPOPIAA > 0f && NJBJIIIACEP.OAAMGFLINOB[BGPEKDFJGII].MDFJLOLDJOJ == 125)
					{
						num = 1;
					}
				}
				if (KKKBHNKBGIA > 0f && num == 0)
				{
					KKKBHNKBGIA -= 0.25f * MBLIOKEDHHB.MCJHGEHEPMD;
				}
			}
			if (KKKBHNKBGIA > 0f && KKKBHNKBGIA < 100f)
			{
				NJNLIAIIBKO.gameObject.SetActive(value: true);
				if (NONJIHAJAKC == "Syringe")
				{
					NJNLIAIIBKO.localScale = new Vector3(NJNLIAIIBKO.localScale.x, NJNLIAIIBKO.localScale.y, (100f - KKKBHNKBGIA) / 100f * 1.6f);
				}
				else
				{
					NJNLIAIIBKO.localScale = new Vector3(1f, (100f - KKKBHNKBGIA) / 100f, 1f);
				}
			}
			if (KKKBHNKBGIA >= 100f && NJNLIAIIBKO.gameObject.activeSelf)
			{
				NJNLIAIIBKO.gameObject.SetActive(value: false);
			}
		}
		if (CMECDGMCMLC == "Light Tube" && KKKBHNKBGIA > 0f && KKKBHNKBGIA < 100f)
		{
			CHLPMKEGJBJ.BPLLANFDDDP(GPGOFIFBCLP, CHLPMKEGJBJ.ABFKJANFLIP[1], -0.2f, 0.5f);
			ALIGLHEIAGO.BLJNNEDCMEI(GMNHNDEEIBA, OJNPFNEELLF, Random.Range(4f, 8f), null, NJDGEELLAKG, FNNBCDPJBIO, BMFDFFLPBOJ);
			ALIGLHEIAGO.BLJNNEDCMEI(101, OJNPFNEELLF, Random.Range(4f, 8f), null, NJDGEELLAKG, FNNBCDPJBIO, BMFDFFLPBOJ);
			KKKBHNKBGIA = 100f;
		}
		if (CMECDGMCMLC == "Glass Pane" && KKKBHNKBGIA > 0f && KKKBHNKBGIA < 100f)
		{
			CHLPMKEGJBJ.BPLLANFDDDP(GPGOFIFBCLP, CHLPMKEGJBJ.ABFKJANFLIP[1], -0.2f);
			ALIGLHEIAGO.BLJNNEDCMEI(GMNHNDEEIBA, OJNPFNEELLF, Random.Range(5f, 8f), null, NJDGEELLAKG, FNNBCDPJBIO, BMFDFFLPBOJ);
			PCNHIIPBNEK.GetComponent<Renderer>().material = PFKAPGFJKHH.DPBJPCOKLCC;
			KKKBHNKBGIA = 100f;
		}
		if (KKKBHNKBGIA < 0f)
		{
			KKKBHNKBGIA = 0f;
		}
		if (KKKBHNKBGIA > 100f)
		{
			KKKBHNKBGIA = 100f;
		}
		if (KCANMKBKDEJ < 0 && HKCFBHFJNDM != null && HKCFBHFJNDM.sharedMesh.blendShapeCount > 0)
		{
			HKCFBHFJNDM.SetBlendShapeWeight(0, KKKBHNKBGIA);
		}
		if (NONJIHAJAKC == "Belt" || NONJIHAJAKC == "Guitar" || NONJIHAJAKC == "Backpack" || NONJIHAJAKC == "Chainsaw" || IKONDJPBOGP == 2)
		{
			Vector3 vector = new Vector3(1f, 1f, 1f);
			if (BGPEKDFJGII > 0)
			{
				DFOGOCNBECG dFOGOCNBECG3 = NJBJIIIACEP.OAAMGFLINOB[BGPEKDFJGII];
				float num2 = dFOGOCNBECG3.EMDMDLNJFKP.height * dFOGOCNBECG3.EMDMDLNJFKP.BKDJPJKGHMD();
				if (IKONDJPBOGP == 2 && KDFCBHGKOKE == 0)
				{
					vector = new Vector3(num2, num2, num2);
				}
				if (NONJIHAJAKC == "Backpack")
				{
					vector = new Vector3(num2, num2, num2);
				}
				if (NONJIHAJAKC == "Guitar")
				{
					vector = new Vector3(num2, num2, num2);
				}
				if (NONJIHAJAKC == "Belt")
				{
					if (INDIFJDPKNP == 3 || dFOGOCNBECG3.NLDPMDNKGIC == 76 || dFOGOCNBECG3.NLDPMDNKGIC == 77)
					{
						if (dFOGOCNBECG3.EMDMDLNJFKP.bodyMass < 0f)
						{
							vector = new Vector3(num2 + dFOGOCNBECG3.EMDMDLNJFKP.bodyMass / 1000f, num2 + dFOGOCNBECG3.EMDMDLNJFKP.bodyMass / 1000f, num2);
						}
						if (dFOGOCNBECG3.EMDMDLNJFKP.bodyMass > 0f)
						{
							vector = new Vector3(num2 + dFOGOCNBECG3.EMDMDLNJFKP.bodyMass / 500f, num2 + dFOGOCNBECG3.EMDMDLNJFKP.bodyMass / 200f, num2);
						}
					}
					if (INDIFJDPKNP == 4 || dFOGOCNBECG3.NLDPMDNKGIC == 78 || dFOGOCNBECG3.NLDPMDNKGIC == 79)
					{
						vector = new Vector3(num2, num2 + dFOGOCNBECG3.EMDMDLNJFKP.bodyMass / 1000f, num2);
					}
				}
			}
			if (BHKGKKLDDBC != null)
			{
				Vector3 vector2 = new Vector3(JNLAJNFCDHA * vector.x, JNLAJNFCDHA * vector.y, JNLAJNFCDHA * vector.z);
				if (BHKGKKLDDBC.transform.localScale != vector2)
				{
					float aPGBHKEPNMJ = 0.1f;
					if (OPOEFAMEJKM == 1f)
					{
						aPGBHKEPNMJ = 1f;
					}
					BHKGKKLDDBC.transform.localScale = new Vector3(NAEEIFNFBBO.IFDOICDHAFC(BHKGKKLDDBC.transform.localScale.x, vector2.x, aPGBHKEPNMJ, 0.01f), NAEEIFNFBBO.IFDOICDHAFC(BHKGKKLDDBC.transform.localScale.y, vector2.y, aPGBHKEPNMJ, 0.01f), NAEEIFNFBBO.IFDOICDHAFC(BHKGKKLDDBC.transform.localScale.z, vector2.z, aPGBHKEPNMJ, 0.01f));
				}
			}
		}
		if (NONJIHAJAKC == "Skateboard" && PBFPKLBNELN != 0f)
		{
			if (DOHNEBGLGFN != null)
			{
				DOHNEBGLGFN.eulerAngles = new Vector3(DOHNEBGLGFN.eulerAngles.x, DOHNEBGLGFN.eulerAngles.y, DOHNEBGLGFN.eulerAngles.z - PBFPKLBNELN);
			}
			if (FMFMLJHOBLE != null)
			{
				FMFMLJHOBLE.eulerAngles = new Vector3(FMFMLJHOBLE.eulerAngles.x, FMFMLJHOBLE.eulerAngles.y, FMFMLJHOBLE.eulerAngles.z - PBFPKLBNELN);
			}
			PBFPKLBNELN = Mathf.MoveTowards(PBFPKLBNELN, 0f, 1f * MBLIOKEDHHB.MCJHGEHEPMD);
		}
		if (NONJIHAJAKC == "Chainsaw" && KEFCKJAENEG != null && PBFPKLBNELN != 0f)
		{
			KEFCKJAENEG.SetTextureOffset("_MainTex", new Vector2(KEFCKJAENEG.GetTextureOffset("_MainTex").x - PBFPKLBNELN * MBLIOKEDHHB.MCJHGEHEPMD, 0f));
			PBFPKLBNELN = Mathf.MoveTowards(PBFPKLBNELN, 0f, 0.01f);
		}
	}

	public int NDFFDGKNNLG()
	{
		int result = 0;
		if (BPJFLJPKKJK == 24 || (BPJFLJPKKJK >= 44 && BPJFLJPKKJK <= 46) || (BPJFLJPKKJK >= 87 && BPJFLJPKKJK <= 92))
		{
			result = 2;
		}
		if (BPJFLJPKKJK == 23 || (BPJFLJPKKJK >= 47 && BPJFLJPKKJK <= 49) || (BPJFLJPKKJK >= 93 && BPJFLJPKKJK <= 94))
		{
			result = 1;
		}
		if (BPJFLJPKKJK == 25)
		{
			result = -2;
		}
		return result;
	}

	public void NEIJNDLIOKE(GameObject GMBNIJFILBA, Vector3 DNCNGOGGMLH, Vector3 NKBJPGMOMLC)
	{
		if (GMBNIJFILBA != null && AHBNKMMMGFI > 0)
		{
			if (GMBNIJFILBA.transform.position != DNCNGOGGMLH)
			{
				GMBNIJFILBA.transform.position = Vector3.Lerp(PCNHIIPBNEK.transform.position, DNCNGOGGMLH, HEEBOAENLBN);
			}
			if (GMBNIJFILBA.transform.eulerAngles != NKBJPGMOMLC)
			{
				GMBNIJFILBA.transform.eulerAngles = NKBJPGMOMLC;
			}
		}
		else
		{
			Debug.Log(PLFGKLGCOMD + ". " + CMECDGMCMLC + " does not exist to pursue orientation!");
		}
	}

	public void MNFAPKKCBDP()
	{
		float b = 0f;
		if (CMECDGMCMLC.Contains("Phone"))
		{
			if (KJNEOFOPBMO != 0f && NAEEIFNFBBO.PMEEFNOLAGF(0, 600, 1) == 0)
			{
				KJNEOFOPBMO = 0f;
			}
			int num = 10000;
			if (World.ringShape > 0 && FFCEGMEAIBP.LOBDMDPMFLK != 0)
			{
				num *= 10;
			}
			if (KJNEOFOPBMO == 0f && NEGAFEHECNL.LODPJDDLEKI == 0 && NAEEIFNFBBO.PMEEFNOLAGF(0, num, 1) == 0)
			{
				KJNEOFOPBMO = 1f;
			}
			if (KJNEOFOPBMO != 0f)
			{
				KJNEOFOPBMO = Random.Range(0.5f, 1f);
				b = 1f;
			}
		}
		if (CMECDGMCMLC == "Hairdryer" && BGPEKDFJGII > 0 && NJBJIIIACEP.OAAMGFLINOB[BGPEKDFJGII].LHFJJPOPIAA > 0f && NJBJIIIACEP.OAAMGFLINOB[BGPEKDFJGII].MDFJLOLDJOJ >= 190 && NJBJIIIACEP.OAAMGFLINOB[BGPEKDFJGII].LHFJJPOPIAA <= 190f)
		{
			b = 1f;
		}
		if (CMECDGMCMLC == "Chainsaw" && PBFPKLBNELN != 0f)
		{
			b = Mathf.Abs(PBFPKLBNELN);
		}
		if (MJKHBFKHJME != null)
		{
			CJPKAFMEIPM = Mathf.Lerp(CJPKAFMEIPM, b, 0.1f * MBLIOKEDHHB.MCJHGEHEPMD);
			MJKHBFKHJME.volume = CJPKAFMEIPM * (CHLPMKEGJBJ.LPEEMOBBPDE * CHLPMKEGJBJ.LPEEMOBBPDE);
		}
	}

	public void CFFPIMLHAPC(GameObject GMBNIJFILBA, Vector3 DNCNGOGGMLH, Vector3 NKBJPGMOMLC)
	{
		if (GMBNIJFILBA != null && AHBNKMMMGFI > 0)
		{
			if (GMBNIJFILBA.transform.localPosition != DNCNGOGGMLH)
			{
				GMBNIJFILBA.transform.localPosition = Vector3.Lerp(PCNHIIPBNEK.transform.localPosition, DNCNGOGGMLH, HEEBOAENLBN);
			}
			if (GMBNIJFILBA.transform.localEulerAngles != NKBJPGMOMLC)
			{
				GMBNIJFILBA.transform.localEulerAngles = NKBJPGMOMLC;
			}
		}
		else
		{
			Debug.Log(PLFGKLGCOMD + ". " + CMECDGMCMLC + " does not exist to pursue local orientation!");
		}
	}

	public int DBJHHGNGAIO(int NDEALBCGPOO = 0, int PFGAMLGKAOE = 0)
	{
		int result = 0;
		if (LPGGDECCCKL > 0)
		{
			GDFKEAMIOAG gDFKEAMIOAG = JFLEBEBCGFA.HLLBCKILNNG[LPGGDECCCKL];
			gDFKEAMIOAG.BHKGKKLDDBC.SetActive(value: true);
			gDFKEAMIOAG.AHBNKMMMGFI = 1;
			if (HBCKJOKMGFN > 0 && gDFKEAMIOAG.HBCKJOKMGFN < HBCKJOKMGFN)
			{
				gDFKEAMIOAG.JHMBLAJNNHK();
			}
			if (NDEALBCGPOO > 0)
			{
				gDFKEAMIOAG.BGPEKDFJGII = NDEALBCGPOO;
				gDFKEAMIOAG.KDFCBHGKOKE = 0;
				NJBJIIIACEP.OAAMGFLINOB[NDEALBCGPOO].JIFMEHIKLDI[PFGAMLGKAOE] = LPGGDECCCKL;
				gDFKEAMIOAG.INFIPEAODMN(0.25f);
			}
			else
			{
				gDFKEAMIOAG.EGAGEEIJFOE = 1f;
				gDFKEAMIOAG.PJJFOALHEPF = NAEEIFNFBBO.PMEEFNOLAGF(0, 359);
				gDFKEAMIOAG.JCGBPCMJLJD = 0.5f;
				gDFKEAMIOAG.KPEFINJBJLJ = new int[NJBJIIIACEP.KLDJKHPCDHM + 1];
				for (int i = 1; i <= NJBJIIIACEP.NBBBLJDBLNM; i++)
				{
					gDFKEAMIOAG.KPEFINJBJLJ[i] = -1;
				}
			}
			result = LPGGDECCCKL;
			LPGGDECCCKL = 0;
		}
		return result;
	}

	public void IPDDNOLDFLE(float NGLNBGAIMHN, float NFHHMGLAIEK)
	{
		NJDGEELLAKG += NAEEIFNFBBO.PDOBPEFCMCK(NGLNBGAIMHN, NFHHMGLAIEK * MBLIOKEDHHB.MCJHGEHEPMD);
		BMFDFFLPBOJ += NAEEIFNFBBO.GPMMBFPCFFL(NGLNBGAIMHN, NFHHMGLAIEK * MBLIOKEDHHB.MCJHGEHEPMD);
	}

	public void MCFICEGPJPG(int GBPKGHGOLIL = 0)
	{
		Debug.Log("Rebounding at travel=" + JCGBPCMJLJD);
		INFIPEAODMN(JCGBPCMJLJD);
		PLCHJJPIAIH(JCGBPCMJLJD);
		if (GBPKGHGOLIL > 0)
		{
			NJDGEELLAKG = IGJHLDNPBPL;
			BMFDFFLPBOJ = IJPOGOBJCGN;
		}
		if (EGAGEEIJFOE <= 0f)
		{
			EGAGEEIJFOE = EIFCLCNIPKA * 2f;
		}
		PJJFOALHEPF += NAEEIFNFBBO.PMEEFNOLAGF(135, 225);
		JCGBPCMJLJD *= 0.5f;
		if (JCGBPCMJLJD < 0.1f)
		{
			JCGBPCMJLJD = 0.1f;
		}
	}

	public void GOFLFFFLBKN()
	{
		for (int i = 1; i <= NJBJIIIACEP.NBBBLJDBLNM; i++)
		{
			DFOGOCNBECG dFOGOCNBECG = NJBJIIIACEP.OAAMGFLINOB[i];
			if (!(dFOGOCNBECG.AHBNKMMMGFI > 0f) || dFOGOCNBECG.NLDPMDNKGIC == 0 || dFOGOCNBECG.NLDPMDNKGIC == 50)
			{
				continue;
			}
			float num = NAEEIFNFBBO.FHPCDHIGILG(NJDGEELLAKG, BMFDFFLPBOJ, dFOGOCNBECG.NJDGEELLAKG, dFOGOCNBECG.BMFDFFLPBOJ);
			if (!(num < NALEIJHPOHN * 3f * dFOGOCNBECG.JNLAJNFCDHA) || !(FNNBCDPJBIO >= dFOGOCNBECG.FNNBCDPJBIO - 2f) || !(FNNBCDPJBIO < dFOGOCNBECG.DFINJNKKMFL(3) + 2f))
			{
				continue;
			}
			float num2 = (NALEIJHPOHN * 4f * dFOGOCNBECG.JNLAJNFCDHA - num) / 7.5f;
			if (dFOGOCNBECG.PLIFAHLHEJJ > 0f)
			{
				num2 *= 2f;
			}
			if (((dFOGOCNBECG.NLDPMDNKGIC >= 1050 && dFOGOCNBECG.NLDPMDNKGIC <= 1069) || dFOGOCNBECG.NLDPMDNKGIC == 1201 || dFOGOCNBECG.NLDPMDNKGIC == 1202 || dFOGOCNBECG.NLDPMDNKGIC == 1206) && dFOGOCNBECG.FDIDJMFDFBO >= 100f)
			{
				num2 += 1f;
			}
			if (Random.Range(0f, num2) > JCGBPCMJLJD)
			{
				if (Random.Range(0f, num2) > JCGBPCMJLJD)
				{
					INFIPEAODMN(0f - num2);
				}
				JCGBPCMJLJD = num2;
				PJJFOALHEPF = NAEEIFNFBBO.IBHAGKMAKLE(dFOGOCNBECG.NJDGEELLAKG, dFOGOCNBECG.BMFDFFLPBOJ, NJDGEELLAKG, BMFDFFLPBOJ);
				KPEFINJBJLJ[i] = -1;
				if (EGAGEEIJFOE <= 0f)
				{
					EGAGEEIJFOE = Random.Range(0f, num2 * 2f);
					HNNHBIJDBNH = 0.5f;
				}
				if (FFCEGMEAIBP.LOBDMDPMFLK == 0 && NONJIHAJAKC.Contains("Football"))
				{
					dFOGOCNBECG.BBBGPIILOBB += num2 * 5f;
				}
				break;
			}
		}
		for (int j = 1; j <= JFLEBEBCGFA.LLODPDKEEJG; j++)
		{
			GDFKEAMIOAG gDFKEAMIOAG = JFLEBEBCGFA.HLLBCKILNNG[j];
			if (j != PLFGKLGCOMD && gDFKEAMIOAG.LHNPOFPOGDJ != 0 && Random.Range(0f, gDFKEAMIOAG.JCGBPCMJLJD) > JCGBPCMJLJD && NAEEIFNFBBO.FHPCDHIGILG(NJDGEELLAKG, BMFDFFLPBOJ, gDFKEAMIOAG.NJDGEELLAKG, gDFKEAMIOAG.BMFDFFLPBOJ) < NALEIJHPOHN + gDFKEAMIOAG.NALEIJHPOHN && Mathf.Abs(FNNBCDPJBIO - gDFKEAMIOAG.FNNBCDPJBIO) < NALEIJHPOHN + gDFKEAMIOAG.NALEIJHPOHN)
			{
				if (Random.Range(0f, gDFKEAMIOAG.JCGBPCMJLJD) > JCGBPCMJLJD)
				{
					INFIPEAODMN(0f - gDFKEAMIOAG.JCGBPCMJLJD);
				}
				JCGBPCMJLJD = gDFKEAMIOAG.JCGBPCMJLJD / 2f;
				PJJFOALHEPF = NAEEIFNFBBO.IBHAGKMAKLE(gDFKEAMIOAG.NJDGEELLAKG, gDFKEAMIOAG.BMFDFFLPBOJ, NJDGEELLAKG, BMFDFFLPBOJ);
				if (EGAGEEIJFOE <= 0f)
				{
					EGAGEEIJFOE = Random.Range(0f, JCGBPCMJLJD * 2f);
					HNNHBIJDBNH = 0.5f;
				}
				break;
			}
		}
	}

	public void NHKFKPMMKNG(int IDHFOGNOIFC = 0)
	{
		if (World.location == 9)
		{
			EKOHAKPAOGN = World.KJOEBADBOME(NJDGEELLAKG, -9f, BMFDFFLPBOJ);
		}
		else
		{
			EKOHAKPAOGN = World.KJOEBADBOME(NJDGEELLAKG, FNNBCDPJBIO, BMFDFFLPBOJ);
		}
		float gJGFOKOEANG = FEKGEDKHHCH();
		if ((FNNBCDPJBIO >= World.ringGround / 2f || IDHFOGNOIFC > 0) && GIMNNPMAKNJ.MDLFHNCMFDO(NJDGEELLAKG, BMFDFFLPBOJ, gJGFOKOEANG) > 0)
		{
			EKOHAKPAOGN = World.ringGround;
		}
		for (GKNIAFAOLJK = 1; GKNIAFAOLJK <= GIMNNPMAKNJ.CEIEEMCIOMD; GKNIAFAOLJK++)
		{
			KBNFBEFCJGO kBNFBEFCJGO = GIMNNPMAKNJ.LCJFMEAFLBH[GKNIAFAOLJK];
			if (kBNFBEFCJGO.AHBNKMMMGFI > 0)
			{
				if (IDHFOGNOIFC > 0)
				{
					CDEOFKOPINC(kBNFBEFCJGO, IDHFOGNOIFC);
				}
				if (kBNFBEFCJGO.GMFOALGKLJK > 0 && EKOHAKPAOGN < kBNFBEFCJGO.NALEIJHPOHN && PJBDPHENJAD != -GKNIAFAOLJK && (FNNBCDPJBIO >= kBNFBEFCJGO.NALEIJHPOHN - EIFCLCNIPKA * 2f || IDHFOGNOIFC > 0) && kBNFBEFCJGO.GBLDMIAPNEP(NJDGEELLAKG, kBNFBEFCJGO.FNNBCDPJBIO, BMFDFFLPBOJ, -3f) > 0)
				{
					EKOHAKPAOGN = kBNFBEFCJGO.NALEIJHPOHN;
					PJBDPHENJAD = -GKNIAFAOLJK;
				}
			}
		}
		for (GKNIAFAOLJK = 1; GKNIAFAOLJK <= HAPFAOIMGOL.HOEGNFNHMOA; GKNIAFAOLJK++)
		{
			GGKBLABCJFN gGKBLABCJFN = HAPFAOIMGOL.OMOGPIJGMKO[GKNIAFAOLJK];
			float num = gGKBLABCJFN.ECLMADMIKNM(NJDGEELLAKG, BMFDFFLPBOJ);
			if (gGKBLABCJFN.LOBDMDPMFLK > 0 && EKOHAKPAOGN < num)
			{
				if ((FNNBCDPJBIO >= num - EIFCLCNIPKA * 2f || IDHFOGNOIFC != 0) && gGKBLABCJFN.GBLDMIAPNEP(NJDGEELLAKG, gGKBLABCJFN.FNNBCDPJBIO, BMFDFFLPBOJ, -2f) > 0 && gGKBLABCJFN.GMFOALGKLJK > 0)
				{
					EKOHAKPAOGN = num;
					PJBDPHENJAD = GKNIAFAOLJK;
				}
				if (IDHFOGNOIFC == 0 && PJBDPHENJAD != GKNIAFAOLJK && PJJFOALHEPF == IKJJIDKJOLM && JCGBPCMJLJD > 0.1f && FNNBCDPJBIO < num && (gGKBLABCJFN.FFCOGFKLEEC > 0 || FNNBCDPJBIO >= num - (1f + NALEIJHPOHN)) && gGKBLABCJFN.GBLDMIAPNEP(NJDGEELLAKG, FNNBCDPJBIO, BMFDFFLPBOJ) > 0 && gGKBLABCJFN.GBLDMIAPNEP(IGJHLDNPBPL, gGKBLABCJFN.FNNBCDPJBIO, IJPOGOBJCGN) == 0)
				{
					gGKBLABCJFN.INFIPEAODMN(JCGBPCMJLJD);
					gGKBLABCJFN.PLCHJJPIAIH(JCGBPCMJLJD * gGKBLABCJFN.NOLKIINBMHA);
					MCFICEGPJPG(1);
					PJJFOALHEPF = NAEEIFNFBBO.IBHAGKMAKLE(gGKBLABCJFN.NJDGEELLAKG, gGKBLABCJFN.BMFDFFLPBOJ, NJDGEELLAKG, BMFDFFLPBOJ);
				}
			}
		}
	}

	public void OFPBEHEIBBD(int KJELLNJFNGO, int IKBHGAKKJMM)
	{
		DFOGOCNBECG dFOGOCNBECG = NJBJIIIACEP.OAAMGFLINOB[KJELLNJFNGO];
		if (IKBHGAKKJMM == 1 && KDFCBHGKOKE == 1 && NONJIHAJAKC == "Belt")
		{
			IKBHGAKKJMM = 2;
		}
		if (BHKGKKLDDBC != null && PCNHIIPBNEK != null && dFOGOCNBECG.PCNHIIPBNEK[IKBHGAKKJMM] != null)
		{
			NHPBJKEKNGA = KJELLNJFNGO;
			HEEBOAENLBN = Mathf.MoveTowards(HEEBOAENLBN, 1f, 0.1f * MBLIOKEDHHB.MCJHGEHEPMD);
			NEIJNDLIOKE(BHKGKKLDDBC, dFOGOCNBECG.PCNHIIPBNEK[IKBHGAKKJMM].transform.position, dFOGOCNBECG.PCNHIIPBNEK[IKBHGAKKJMM].transform.eulerAngles);
			NJDGEELLAKG = BHKGKKLDDBC.transform.position.x;
			FNNBCDPJBIO = BHKGKKLDDBC.transform.position.y;
			BMFDFFLPBOJ = BHKGKKLDDBC.transform.position.z;
			AAPMLHAGBGF = BHKGKKLDDBC.transform.eulerAngles.y;
			if (KJNEOFOPBMO != 0f)
			{
				BHKGKKLDDBC.transform.eulerAngles += new Vector3(Random.Range(-5f, 5f) * KJNEOFOPBMO, Random.Range(-5f, 5f) * KJNEOFOPBMO, Random.Range(-5f, 5f) * KJNEOFOPBMO);
				BHKGKKLDDBC.transform.position += new Vector3(Random.Range(-0.05f, 0.05f) * KJNEOFOPBMO, Random.Range(-0.05f, 0.05f) * KJNEOFOPBMO, Random.Range(-0.05f, 0.05f) * KJNEOFOPBMO);
			}
			if (NONJIHAJAKC == "Handcuffs" && dFOGOCNBECG.MIJBBKOFMDI != 0f)
			{
				if (IKBHGAKKJMM == 10)
				{
					CFFPIMLHAPC(PCNHIIPBNEK, new Vector3(-0.5f, 0.3f, 0.2f), new Vector3(-300f, -70f, -90f));
				}
				if (IKBHGAKKJMM == 13)
				{
					CFFPIMLHAPC(PCNHIIPBNEK, new Vector3(-0.2f, 0.2f, -0.35f), new Vector3(130f, -5f, -100f));
				}
			}
			else
			{
				if (IKBHGAKKJMM == 10)
				{
					CFFPIMLHAPC(PCNHIIPBNEK, IPEFDKPLIAA, AGNNECLKOCH);
				}
				if (IKBHGAKKJMM == 13)
				{
					CFFPIMLHAPC(PCNHIIPBNEK, JFNOICCHGMO, IONAHCBOOIJ);
				}
			}
			if (IKBHGAKKJMM == 2 && NONJIHAJAKC == "Belt")
			{
				if (KDFCBHGKOKE == 1)
				{
					CFFPIMLHAPC(PCNHIIPBNEK, JFLEBEBCGFA.LKCACMPINEA, JFLEBEBCGFA.ENCEGKDFGJL);
				}
				if (KDFCBHGKOKE == 2)
				{
					CFFPIMLHAPC(DNCNGOGGMLH: new Vector3(JFLEBEBCGFA.LKJLKEABFNK.x, JFLEBEBCGFA.LKJLKEABFNK.y, JFLEBEBCGFA.LKJLKEABFNK.z * dFOGOCNBECG.EMDMDLNJFKP.height), GMBNIJFILBA: PCNHIIPBNEK, NKBJPGMOMLC: JFLEBEBCGFA.DKLAANPLINF);
				}
			}
			if (IKBHGAKKJMM == 2 && NONJIHAJAKC == "Backpack")
			{
				CFFPIMLHAPC(PCNHIIPBNEK, JFLEBEBCGFA.AEBBIOFGMDN, JFLEBEBCGFA.EFENPIEPFHG);
			}
			if (IKBHGAKKJMM == 2 && NONJIHAJAKC == "Guitar")
			{
				CFFPIMLHAPC(PCNHIIPBNEK, JFLEBEBCGFA.FOFLMEFADOG, JFLEBEBCGFA.GCKCBHJEEIL);
			}
			if (IKBHGAKKJMM == 15 && NONJIHAJAKC == "Skateboard")
			{
				CFFPIMLHAPC(PCNHIIPBNEK, JFLEBEBCGFA.OFIMDPHHGBN, JFLEBEBCGFA.NJEKIAJEMED);
			}
		}
		else
		{
			Debug.Log("Model does not exist to bind to P" + KJELLNJFNGO + " limb" + IKBHGAKKJMM);
		}
	}

	public void PLCHJJPIAIH(float FPLEMEKHJLD = 0.5f)
	{
		for (int i = 1; i <= 3; i++)
		{
			DGCEFCDCPLD[i] = Random.Range(-5f, 5f) * FPLEMEKHJLD;
			IOJPNOJLHIM[i] = (DGCEFCDCPLD[i] - IKMJNDOACJN[i]) / (10f * MBLIOKEDHHB.GJGFOKOEANG);
		}
		if (NONJIHAJAKC == "Skateboard" && PBFPKLBNELN < 10f)
		{
			PBFPKLBNELN = NAEEIFNFBBO.PMEEFNOLAGF(10, 90);
		}
		if (NONJIHAJAKC == "Chainsaw" && PBFPKLBNELN < 0.1f)
		{
			PBFPKLBNELN = Random.Range(0.1f, 1f);
		}
	}

	public void NDHLEAEDNAK()
	{
		for (GKNIAFAOLJK = 1; GKNIAFAOLJK <= NJBJIIIACEP.NBBBLJDBLNM; GKNIAFAOLJK++)
		{
			DFOGOCNBECG dFOGOCNBECG = NJBJIIIACEP.OAAMGFLINOB[GKNIAFAOLJK];
			if (KPEFINJBJLJ[0] == 0 && KPEFINJBJLJ[GKNIAFAOLJK] == 0 && FNNBCDPJBIO > dFOGOCNBECG.FNNBCDPJBIO && FNNBCDPJBIO < dFOGOCNBECG.DFINJNKKMFL(3) + FBAMIOMCLKM / 2f && BGPEKDFJGII == 0)
			{
				int num = 0;
				int num2 = dFOGOCNBECG.KFHGMKAKGDC();
				if (num2 >= 3)
				{
					num = dFOGOCNBECG.MDOAGGHHHDC(NJDGEELLAKG, BMFDFFLPBOJ, NIMHPNKOPAE);
				}
				else if (GBLDMIAPNEP(dFOGOCNBECG.NJDGEELLAKG, FNNBCDPJBIO, dFOGOCNBECG.BMFDFFLPBOJ) > 0)
				{
					num = ((num2 != 2) ? 1 : 2);
				}
				if (num2 < 0 && FNNBCDPJBIO < dFOGOCNBECG.DFINJNKKMFL(1) - 5f)
				{
					num = 0;
				}
				if (dFOGOCNBECG.NLDPMDNKGIC == 50 && dFOGOCNBECG.NELODEMHJHN > 0 && (FNNBCDPJBIO < dFOGOCNBECG.DFINJNKKMFL(1) || HAPFAOIMGOL.OMOGPIJGMKO[dFOGOCNBECG.NELODEMHJHN].HOBALCFBGBK() > 0))
				{
					num = 0;
				}
				if (num > 0)
				{
					Debug.Log("P" + GKNIAFAOLJK + " Contact=" + num + " from viable=" + num2 + " travel=" + JCGBPCMJLJD);
					float num3 = (NJDGEELLAKG + dFOGOCNBECG.NJDGEELLAKG) / 2f;
					float num4 = (BMFDFFLPBOJ + dFOGOCNBECG.BMFDFFLPBOJ) / 2f;
					float num5 = HNHEMLEAKOM * JCGBPCMJLJD;
					if (HBCKJOKMGFN > 0)
					{
						num5 *= 1f + GCMPJBKKAFE.volume;
					}
					MCFICEGPJPG();
					PJJFOALHEPF = NAEEIFNFBBO.IBHAGKMAKLE(dFOGOCNBECG.NJDGEELLAKG, dFOGOCNBECG.BMFDFFLPBOJ, NJDGEELLAKG, BMFDFFLPBOJ);
					KPEFINJBJLJ[0] = GKNIAFAOLJK;
					KPEFINJBJLJ[GKNIAFAOLJK] = num;
					int num6 = 0;
					if (num2 >= 1 && num2 <= 2 && FNNBCDPJBIO > dFOGOCNBECG.DFINJNKKMFL(7) && FNNBCDPJBIO < dFOGOCNBECG.DFINJNKKMFL(3) && dFOGOCNBECG.IOIOOCKPDHK(NJDGEELLAKG, BMFDFFLPBOJ) < 90f && dFOGOCNBECG.FLOPBFFLLDE == 0f && dFOGOCNBECG.MIJBBKOFMDI == 0f && dFOGOCNBECG.DEGOPKHEKJO() == 0 && dFOGOCNBECG.OHLENIHCHAP == 0)
					{
						float minInclusive = 0f - 10f * JCGBPCMJLJD;
						float num7 = 1f;
						if (dFOGOCNBECG.GDIEPKEPCAJ() > 0 || (dFOGOCNBECG.NLDPMDNKGIC >= 70 && dFOGOCNBECG.NLDPMDNKGIC <= 75) || dFOGOCNBECG.NEMJMNEGAAH(NHPBJKEKNGA) > 0)
						{
							minInclusive = 0f;
						}
						if (LHNPOFPOGDJ != 0)
						{
							num7 = 2f;
						}
						if (dFOGOCNBECG.JIFMEHIKLDI[0] == 0 && dFOGOCNBECG.HJBHPOBMFJO(13) > 0 && Random.Range(minInclusive, dFOGOCNBECG.HNFHLLJOFKI[3] * num7) > 50f)
						{
							num6 = -1;
						}
						if (dFOGOCNBECG.JIFMEHIKLDI[1] == 0 && dFOGOCNBECG.HJBHPOBMFJO(10) > 0 && Random.Range(minInclusive, dFOGOCNBECG.HNFHLLJOFKI[3] * num7) > 50f)
						{
							num6 = 1;
						}
					}
					if (num6 == 0)
					{
						dFOGOCNBECG.INFIPEAODMN(num, num5);
						dFOGOCNBECG.HLGALFAGDGC -= num5;
						dFOGOCNBECG.OIHGGHEDIFF -= num5;
						dFOGOCNBECG.MBNOBLNNIKC(num3, FNNBCDPJBIO, num4, FBAMIOMCLKM, num5, BEMKANDCFCP);
						if (BEMKANDCFCP > 0f)
						{
							dFOGOCNBECG.MDFJMAEDJMG(1, 101, Color.red, 5f, 0, num3, FNNBCDPJBIO, num4, PJJFOALHEPF, JCGBPCMJLJD);
						}
						if (GMNHNDEEIBA > 0)
						{
							ALIGLHEIAGO.BLJNNEDCMEI(GMNHNDEEIBA, OJNPFNEELLF, FBAMIOMCLKM * Random.Range(1f, 1.5f), null, num3, FNNBCDPJBIO, num4, PJJFOALHEPF, 0.1f, 0.1f);
						}
						CHLPMKEGJBJ.KIKKPCJGDLM(0, -1, 0f);
						FFCEGMEAIBP.IJOIMLGJION += num5 / 2f;
						dFOGOCNBECG.BBBGPIILOBB -= num5 / 4f;
						if (FFCEGMEAIBP.FEAOFHKANPP == 2)
						{
							FFCEGMEAIBP.MBJFIEPNHPP -= num5 / 2f * FFCEGMEAIBP.EIFFHBOJHCJ;
							CHLPMKEGJBJ.KIKKPCJGDLM(0, 3, 0f);
						}
						else
						{
							FFCEGMEAIBP.MBJFIEPNHPP += num5 / 2f * FFCEGMEAIBP.EIFFHBOJHCJ;
						}
						if (FFCEGMEAIBP.NHMKFGOLHJA == 2)
						{
							FFCEGMEAIBP.MBJFIEPNHPP += num5 / 2f * FFCEGMEAIBP.EIFFHBOJHCJ;
							CHLPMKEGJBJ.KIKKPCJGDLM(0, 2, 0f);
						}
					}
					if (num2 != 0)
					{
						dFOGOCNBECG.PJJFOALHEPF = NAEEIFNFBBO.IBHAGKMAKLE(NJDGEELLAKG, BMFDFFLPBOJ, dFOGOCNBECG.NJDGEELLAKG, dFOGOCNBECG.BMFDFFLPBOJ);
						dFOGOCNBECG.JCGBPCMJLJD = JCGBPCMJLJD / 4f;
						if (num6 != 0)
						{
							dFOGOCNBECG.GOCPPGMBEFL();
							dFOGOCNBECG.JGIHKIEMKKG(PLFGKLGCOMD, num6);
							dFOGOCNBECG.PDECNBJMEIL(75);
							dFOGOCNBECG.IPAHPEIKGPE = NAEEIFNFBBO.CFPJBJFFJFH(0, 1);
							CHLPMKEGJBJ.KIKKPCJGDLM(GKNIAFAOLJK, -1, 0f);
							FFCEGMEAIBP.MBJFIEPNHPP += num5;
							dFOGOCNBECG.BBBGPIILOBB += num5 / 4f;
						}
						else
						{
							dFOGOCNBECG.GOCPPGMBEFL(NHPBJKEKNGA);
							dFOGOCNBECG.LKAIIOLHJBM(NJDGEELLAKG, FNNBCDPJBIO, BMFDFFLPBOJ, num);
							Debug.Log("P" + GKNIAFAOLJK + " selling pain with anim=" + dFOGOCNBECG.NLDPMDNKGIC);
						}
					}
				}
			}
		}
	}

	public void BNOJLGECODL()
	{
		if (World.ringShape > 0 && PJBDPHENJAD == 0)
		{
			if (FNNBCDPJBIO < World.ringGround && GIMNNPMAKNJ.MDLFHNCMFDO(NJDGEELLAKG, BMFDFFLPBOJ) > 0 && GIMNNPMAKNJ.MDLFHNCMFDO(IGJHLDNPBPL, IJPOGOBJCGN) == 0)
			{
				MCFICEGPJPG(1);
			}
			if (World.no_ropes > 0 && FNNBCDPJBIO < World.ringTop && PJJFOALHEPF == IKJJIDKJOLM)
			{
				for (GKNIAFAOLJK = 1; GKNIAFAOLJK <= World.no_sides; GKNIAFAOLJK++)
				{
					float fNKNEDNPJPL = World.cornerX[GKNIAFAOLJK] * 1.1f;
					float gGBEKALFKIP = World.cornerZ[GKNIAFAOLJK] * 1.1f;
					if (NAEEIFNFBBO.FHPCDHIGILG(NJDGEELLAKG, BMFDFFLPBOJ, fNKNEDNPJPL, gGBEKALFKIP) < 4f * World.ringSize && NAEEIFNFBBO.FHPCDHIGILG(IGJHLDNPBPL, IJPOGOBJCGN, fNKNEDNPJPL, gGBEKALFKIP) > 4f * World.ringSize)
					{
						MCFICEGPJPG(1);
					}
				}
				if (PJJFOALHEPF == IKJJIDKJOLM && (Mathf.Abs(FNNBCDPJBIO - World.ringTop) < 1f || Mathf.Abs(FNNBCDPJBIO - World.ringMiddle) < 1f || Mathf.Abs(FNNBCDPJBIO - (World.ringMiddle - 4f)) < 1f))
				{
					if (GIMNNPMAKNJ.MDLFHNCMFDO(NJDGEELLAKG, BMFDFFLPBOJ, -5f) > 0 && GIMNNPMAKNJ.MDLFHNCMFDO(IGJHLDNPBPL, IJPOGOBJCGN, -5f) == 0)
					{
						MCFICEGPJPG();
						PJJFOALHEPF = NAEEIFNFBBO.PMEEFNOLAGF(0, 359);
						GKNIAFAOLJK = World.LHHAICFCHKD(NJDGEELLAKG, BMFDFFLPBOJ);
						World.ropeAnim[GKNIAFAOLJK] = 40 + World.OEBKIDNOPOP(GKNIAFAOLJK, NJDGEELLAKG, BMFDFFLPBOJ);
						World.ropeAnimTim[GKNIAFAOLJK] = 24f;
						CHLPMKEGJBJ.BPLLANFDDDP(GPGOFIFBCLP, CHLPMKEGJBJ.MEAEEAOFCBG[NAEEIFNFBBO.PMEEFNOLAGF(1, 2)], -0.2f, -0.2f);
					}
					if (GIMNNPMAKNJ.MDLFHNCMFDO(NJDGEELLAKG, BMFDFFLPBOJ, -10f) == 0 && GIMNNPMAKNJ.MDLFHNCMFDO(IGJHLDNPBPL, IJPOGOBJCGN, -10f) > 0)
					{
						MCFICEGPJPG();
						PJJFOALHEPF = NAEEIFNFBBO.PMEEFNOLAGF(0, 359);
						GKNIAFAOLJK = World.LHHAICFCHKD(NJDGEELLAKG, BMFDFFLPBOJ);
						World.ropeAnim[GKNIAFAOLJK] = 30 + World.OEBKIDNOPOP(GKNIAFAOLJK, NJDGEELLAKG, BMFDFFLPBOJ);
						World.ropeAnimTim[GKNIAFAOLJK] = 24f;
						CHLPMKEGJBJ.BPLLANFDDDP(GPGOFIFBCLP, CHLPMKEGJBJ.MEAEEAOFCBG[NAEEIFNFBBO.PMEEFNOLAGF(1, 2)], -0.2f, -0.2f);
					}
				}
			}
			if (World.arenaCage > 0 && FNNBCDPJBIO < World.cageTop && PJJFOALHEPF == IKJJIDKJOLM)
			{
				if (GIMNNPMAKNJ.MDLFHNCMFDO(NJDGEELLAKG, BMFDFFLPBOJ) > 0 && GIMNNPMAKNJ.MDLFHNCMFDO(IGJHLDNPBPL, IJPOGOBJCGN) == 0)
				{
					MCFICEGPJPG(1);
					CHLPMKEGJBJ.BPLLANFDDDP(GPGOFIFBCLP, CHLPMKEGJBJ.FNANBIEFHNB[NAEEIFNFBBO.PMEEFNOLAGF(1, CHLPMKEGJBJ.FNANBIEFHNB.Length - 1)], 1f, 0f - JCGBPCMJLJD);
					World.PKGNPACOIGI(World.LHHAICFCHKD(NJDGEELLAKG, BMFDFFLPBOJ), 13);
				}
				if (GIMNNPMAKNJ.MDLFHNCMFDO(NJDGEELLAKG, BMFDFFLPBOJ, -5f) == 0 && GIMNNPMAKNJ.MDLFHNCMFDO(IGJHLDNPBPL, IJPOGOBJCGN, -5f) > 0)
				{
					MCFICEGPJPG(1);
					CHLPMKEGJBJ.BPLLANFDDDP(GPGOFIFBCLP, CHLPMKEGJBJ.FNANBIEFHNB[NAEEIFNFBBO.PMEEFNOLAGF(1, CHLPMKEGJBJ.FNANBIEFHNB.Length - 1)], 1f, 0f - JCGBPCMJLJD);
					World.PKGNPACOIGI(World.LHHAICFCHKD(NJDGEELLAKG, BMFDFFLPBOJ), 3);
				}
			}
		}
		if (PJJFOALHEPF == IKJJIDKJOLM)
		{
			for (GKNIAFAOLJK = 1; GKNIAFAOLJK <= GIMNNPMAKNJ.DKCGNNPEHAI; GKNIAFAOLJK++)
			{
				JBGEBIDPBOK jBGEBIDPBOK = GIMNNPMAKNJ.NKHOABLELKA[GKNIAFAOLJK];
				if (jBGEBIDPBOK.JNNFMBCIDKP == 0 && PJJFOALHEPF == IKJJIDKJOLM && jBGEBIDPBOK.GBLDMIAPNEP(NJDGEELLAKG, FNNBCDPJBIO, BMFDFFLPBOJ) > 0 && jBGEBIDPBOK.GBLDMIAPNEP(IGJHLDNPBPL, DOEBJOGHIFL, IJPOGOBJCGN) == 0)
				{
					if (Random.Range(-1000f, HNHEMLEAKOM) > 0f)
					{
						jBGEBIDPBOK.EAJOONBPDFD(GPGOFIFBCLP, NJDGEELLAKG, FNNBCDPJBIO, BMFDFFLPBOJ);
					}
					else
					{
						CHLPMKEGJBJ.BPLLANFDDDP(GPGOFIFBCLP, CHLPMKEGJBJ.FCHAABNMIIH, -0.1f, 0f - JCGBPCMJLJD);
						ALIGLHEIAGO.BLJNNEDCMEI(111, new Color(0.8f, 0.85f, 0.9f), Random.Range(3f, 6f), null, NJDGEELLAKG, FNNBCDPJBIO, BMFDFFLPBOJ);
						MCFICEGPJPG(1);
					}
				}
			}
		}
		if (PJJFOALHEPF == IKJJIDKJOLM)
		{
			for (GKNIAFAOLJK = 1; GKNIAFAOLJK <= GIMNNPMAKNJ.CEIEEMCIOMD; GKNIAFAOLJK++)
			{
				KBNFBEFCJGO kBNFBEFCJGO = GIMNNPMAKNJ.LCJFMEAFLBH[GKNIAFAOLJK];
				if (kBNFBEFCJGO.AHBNKMMMGFI > 0)
				{
					CDEOFKOPINC(kBNFBEFCJGO);
					if (kBNFBEFCJGO.GMFOALGKLJK >= 0 && FNNBCDPJBIO >= kBNFBEFCJGO.FNNBCDPJBIO && FNNBCDPJBIO <= kBNFBEFCJGO.NALEIJHPOHN && PJJFOALHEPF == IKJJIDKJOLM && PJBDPHENJAD != -GKNIAFAOLJK && kBNFBEFCJGO.GBLDMIAPNEP(NJDGEELLAKG, FNNBCDPJBIO, BMFDFFLPBOJ) > 0 && kBNFBEFCJGO.GBLDMIAPNEP(IGJHLDNPBPL, DOEBJOGHIFL, IJPOGOBJCGN) == 0)
					{
						kBNFBEFCJGO.IEJANELLICE(null, NJDGEELLAKG, FNNBCDPJBIO, BMFDFFLPBOJ, EIFCLCNIPKA * 2f);
						MCFICEGPJPG(1);
					}
				}
			}
		}
		if (FDMEIKOELEO == 0)
		{
			if (BMFDFFLPBOJ > World.farNorth)
			{
				BMFDFFLPBOJ = World.farNorth;
				MCFICEGPJPG();
			}
			if (NJDGEELLAKG > World.farEast)
			{
				NJDGEELLAKG = World.farEast;
				MCFICEGPJPG();
			}
			if (BMFDFFLPBOJ < World.farSouth)
			{
				BMFDFFLPBOJ = World.farSouth;
				MCFICEGPJPG();
			}
			if (NJDGEELLAKG < World.farWest)
			{
				NJDGEELLAKG = World.farWest;
				MCFICEGPJPG();
			}
		}
	}

	public void FPAIHHENDNP(GDFKEAMIOAG ONOMPAJAFLP, int FHDCGFOCLHA = 0)
	{
		ONOMPAJAFLP.LPGGDECCCKL = PLFGKLGCOMD;
		BHKGKKLDDBC.SetActive(value: false);
		AHBNKMMMGFI = 0;
		if (FHDCGFOCLHA > 0)
		{
			ONOMPAJAFLP.IHPBNCPPKNJ(1f);
		}
	}

	public void OFLBLABNPOF(int DGJAEIBKLJO)
	{
		if (NAEEIFNFBBO.ECGKBJEKPPJ <= 0 || !(LIPNHOMGGHF.CMOMBJMMOBK > 10f) || GMKNMBGJOHO <= 0 || NAEEIFNFBBO.PMEEFNOLAGF(0, DGJAEIBKLJO) != 0)
		{
			return;
		}
		Debug.Log("Exploding " + CMECDGMCMLC + " " + PLFGKLGCOMD + "!!!");
		if (GMKNMBGJOHO == 101)
		{
			if (CMECDGMCMLC == "Extinguisher")
			{
				CHLPMKEGJBJ.DNNPEAOCDOG(CHLPMKEGJBJ.BJHJBDPHOLF[NAEEIFNFBBO.PMEEFNOLAGF(1, CHLPMKEGJBJ.BJHJBDPHOLF.Length - 1)], -0.1f, 0.4f);
				ALIGLHEIAGO.BLJNNEDCMEI(91, OJNPFNEELLF, 4f, null, NJDGEELLAKG, FNNBCDPJBIO, BMFDFFLPBOJ, 0f, 0f, 0.1f);
			}
			else if (BPJFLJPKKJK >= 23 && BPJFLJPKKJK <= 25)
			{
				CHLPMKEGJBJ.DNNPEAOCDOG(CHLPMKEGJBJ.ABFKJANFLIP[1], 1f, 0.25f);
			}
			CHLPMKEGJBJ.DNNPEAOCDOG(CHLPMKEGJBJ.GHLPCCNMFOM, 1f);
			ALIGLHEIAGO.MDFJMAEDJMG(3, GMKNMBGJOHO, OJNPFNEELLF, Random.Range(7f, 10f), null, NJDGEELLAKG, FNNBCDPJBIO, BMFDFFLPBOJ, 0f, 0f, 0.1f);
			if (HBCKJOKMGFN > 0)
			{
				ALIGLHEIAGO.MGBPDGFJLBM(1, Random.Range(4f, 5f), NJDGEELLAKG, FNNBCDPJBIO, BMFDFFLPBOJ);
			}
		}
		else if (GMKNMBGJOHO == 11)
		{
			CHLPMKEGJBJ.DNNPEAOCDOG(CHLPMKEGJBJ.ABFKJANFLIP[1], 1f, 0.5f);
			ALIGLHEIAGO.MGBPDGFJLBM(GMKNMBGJOHO, Random.Range(3f, 5f), NJDGEELLAKG, FNNBCDPJBIO, BMFDFFLPBOJ);
			if (GMNHNDEEIBA > 0)
			{
				ALIGLHEIAGO.BLJNNEDCMEI(GMNHNDEEIBA, OJNPFNEELLF, 4f, null, NJDGEELLAKG, FNNBCDPJBIO, BMFDFFLPBOJ, 0f, 0f, 0.1f);
			}
		}
		else
		{
			ALIGLHEIAGO.MGBPDGFJLBM(GMKNMBGJOHO, Random.Range(6f, 9f), NJDGEELLAKG, FNNBCDPJBIO, BMFDFFLPBOJ);
			if (GMNHNDEEIBA > 0)
			{
				ALIGLHEIAGO.BLJNNEDCMEI(GMNHNDEEIBA, OJNPFNEELLF, 4f, null, NJDGEELLAKG, FNNBCDPJBIO, BMFDFFLPBOJ, 0f, 0f, 0.1f);
			}
			ALIGLHEIAGO.BLJNNEDCMEI(111, new Color(0.25f, 0.25f, 0.25f), 4f, null, NJDGEELLAKG, FNNBCDPJBIO, BMFDFFLPBOJ, 0f, 0f, 0.1f);
		}
		KGDDAIEPJOE();
	}

	public void OILCIILGCBI(KBNFBEFCJGO LCJFMEAFLBH, int EJKLACFPCOF, float APGBHKEPNMJ)
	{
		if (LIPNHOMGGHF.FAKHAFKOBPB != 50 || LCJFMEAFLBH == null || LCJFMEAFLBH.FDMEIKOELEO == null)
		{
			return;
		}
		int num = 1;
		if (LCJFMEAFLBH.HHFIFJPHINJ == "Phone" && NONJIHAJAKC != "Pay Phone")
		{
			num = 0;
		}
		if (NONJIHAJAKC == "Pay Phone" && LCJFMEAFLBH.HHFIFJPHINJ != "Phone")
		{
			num = 0;
		}
		if (num <= 0 || (LCJFMEAFLBH.GBLDMIAPNEP(NJDGEELLAKG, FNNBCDPJBIO, BMFDFFLPBOJ) <= 0 && EJKLACFPCOF <= 0))
		{
			return;
		}
		int num2 = 0;
		if (EJKLACFPCOF > 0 && EJKLACFPCOF < LCJFMEAFLBH.FDMEIKOELEO.Length)
		{
			num2 = EJKLACFPCOF;
			if (APGBHKEPNMJ == 1f && LCJFMEAFLBH.LCLNGLHIFNA(LCJFMEAFLBH.FDMEIKOELEO[EJKLACFPCOF], PLFGKLGCOMD) > 0)
			{
				num2 = 0;
			}
		}
		else
		{
			num2 = LCJFMEAFLBH.MDALDHBOBIE(NJDGEELLAKG, FNNBCDPJBIO, BMFDFFLPBOJ, PLFGKLGCOMD);
		}
		if (num2 > 0)
		{
			PJBDPHENJAD = -LCJFMEAFLBH.PLFGKLGCOMD;
			FDMEIKOELEO = num2;
			EKOHAKPAOGN = LCJFMEAFLBH.FDMEIKOELEO[num2].position.y;
			EGAGEEIJFOE = 0f;
			FNNBCDPJBIO = NAEEIFNFBBO.IFDOICDHAFC(FNNBCDPJBIO, LCJFMEAFLBH.FDMEIKOELEO[num2].position.y, APGBHKEPNMJ, 0.1f);
			DOEBJOGHIFL = FNNBCDPJBIO;
			NJDGEELLAKG = NAEEIFNFBBO.IFDOICDHAFC(NJDGEELLAKG, LCJFMEAFLBH.FDMEIKOELEO[num2].position.x, APGBHKEPNMJ, 0.1f);
			IGJHLDNPBPL = NJDGEELLAKG;
			BMFDFFLPBOJ = NAEEIFNFBBO.IFDOICDHAFC(BMFDFFLPBOJ, LCJFMEAFLBH.FDMEIKOELEO[num2].position.z, APGBHKEPNMJ, 0.1f);
			IJPOGOBJCGN = BMFDFFLPBOJ;
			JCGBPCMJLJD = 0f;
		}
	}

	public int JHMBLAJNNHK(int DGJAEIBKLJO = 0)
	{
		int result = 0;
		if (OFEFGOADEBM != null && NAEEIFNFBBO.ECGKBJEKPPJ > 0 && NAEEIFNFBBO.PMEEFNOLAGF(0, DGJAEIBKLJO) == 0 && HBCKJOKMGFN < 200)
		{
			result = PLFGKLGCOMD;
			OFEFGOADEBM.SetActive(value: true);
			HBCKJOKMGFN = NAEEIFNFBBO.PMEEFNOLAGF(200, 1000);
			GCMPJBKKAFE.volume = (float)HBCKJOKMGFN / 200f;
			if (GCMPJBKKAFE.volume > 1f)
			{
				GCMPJBKKAFE.volume = 1f;
			}
			PFKAPGFJKHH.DHBKDENEHOD(EFEJEFHDNAM, GCMPJBKKAFE.volume);
			if (FBAMIOMCLKM <= 1f || NIMHPNKOPAE <= 1f)
			{
				GCMPJBKKAFE.volume /= 4f;
			}
			GCMPJBKKAFE.volume *= CHLPMKEGJBJ.LPEEMOBBPDE * CHLPMKEGJBJ.LPEEMOBBPDE;
			CHLPMKEGJBJ.BPLLANFDDDP(GPGOFIFBCLP, CHLPMKEGJBJ.LHHBDNBCCMJ, -0.1f, GCMPJBKKAFE.volume);
			FFCEGMEAIBP.IJOIMLGJION += 100f * FFCEGMEAIBP.EIFFHBOJHCJ;
			if (FFCEGMEAIBP.FEAOFHKANPP == 5)
			{
				FFCEGMEAIBP.MBJFIEPNHPP -= 50f;
				CHLPMKEGJBJ.KIKKPCJGDLM(0, 3, 1f);
			}
			else
			{
				FFCEGMEAIBP.MBJFIEPNHPP += 50f * FFCEGMEAIBP.EIFFHBOJHCJ;
				CHLPMKEGJBJ.KIKKPCJGDLM(0, -1, 0f);
			}
			if (FFCEGMEAIBP.NHMKFGOLHJA == 5)
			{
				FFCEGMEAIBP.MBJFIEPNHPP += 50f * FFCEGMEAIBP.EIFFHBOJHCJ;
				CHLPMKEGJBJ.KIKKPCJGDLM(0, 2, 1f);
			}
		}
		return result;
	}

	public void DIJBHIAAIOF()
	{
		if (BGPEKDFJGII == 0)
		{
			if (PJBDPHENJAD > 0)
			{
				GGKBLABCJFN gGKBLABCJFN = HAPFAOIMGOL.OMOGPIJGMKO[PJBDPHENJAD];
				EKOHAKPAOGN = gGKBLABCJFN.ECLMADMIKNM(NJDGEELLAKG, BMFDFFLPBOJ);
				if (IKMJNDOACJN[1] + IKMJNDOACJN[2] + IKMJNDOACJN[3] == 0f && (gGKBLABCJFN.IKMJNDOACJN[1] + gGKBLABCJFN.IKMJNDOACJN[2] + gGKBLABCJFN.IKMJNDOACJN[3] != 0f || gGKBLABCJFN.GOCLLOCALEO > 0))
				{
					PLCHJJPIAIH(0.2f);
				}
				if (gGKBLABCJFN.JCGBPCMJLJD > JCGBPCMJLJD)
				{
					JCGBPCMJLJD = gGKBLABCJFN.JCGBPCMJLJD;
					PJJFOALHEPF = gGKBLABCJFN.PJJFOALHEPF;
				}
				if (NJDGEELLAKG == IGJHLDNPBPL && BMFDFFLPBOJ == IJPOGOBJCGN && JCGBPCMJLJD == 0f && (gGKBLABCJFN.LOBDMDPMFLK <= 0 || gGKBLABCJFN.GBLDMIAPNEP(NJDGEELLAKG, gGKBLABCJFN.FNNBCDPJBIO, BMFDFFLPBOJ, -2f) == 0))
				{
					PJBDPHENJAD = 0;
					EGAGEEIJFOE = 1f;
					PJJFOALHEPF = NAEEIFNFBBO.IBHAGKMAKLE(gGKBLABCJFN.NJDGEELLAKG, gGKBLABCJFN.BMFDFFLPBOJ, NJDGEELLAKG, BMFDFFLPBOJ);
					JCGBPCMJLJD = 0.1f;
				}
			}
			if (LHNPOFPOGDJ != 0)
			{
				GOFLFFFLBKN();
			}
			if (JCGBPCMJLJD != 0f)
			{
				if (CMECDGMCMLC == "Skateboard" && PBFPKLBNELN < JCGBPCMJLJD * (10f * MBLIOKEDHHB.MCJHGEHEPMD))
				{
					PBFPKLBNELN = JCGBPCMJLJD * (10f * MBLIOKEDHHB.MCJHGEHEPMD);
				}
				if (CMECDGMCMLC == "Chainsaw" && PBFPKLBNELN < JCGBPCMJLJD)
				{
					PBFPKLBNELN = JCGBPCMJLJD;
				}
				if (World.gWater != null && FNNBCDPJBIO < World.waterLevel)
				{
					JCGBPCMJLJD *= NAEEIFNFBBO.NFKGHIGAMEI(0.95f);
				}
				if (FNNBCDPJBIO <= EKOHAKPAOGN)
				{
					float num = 0.85f + NJKGLFMAKNK / 10f;
					if (CMECDGMCMLC == "Skateboard")
					{
						num = 1f;
					}
					if (LHNPOFPOGDJ != 0)
					{
						num = 1f;
					}
					if (PJBDPHENJAD != 0)
					{
						JCGBPCMJLJD *= 0.85f;
					}
					if (num < 1f)
					{
						JCGBPCMJLJD *= NAEEIFNFBBO.NFKGHIGAMEI(num);
					}
				}
				IPDDNOLDFLE(PJJFOALHEPF, JCGBPCMJLJD);
				if (LHNPOFPOGDJ != 0 && FNNBCDPJBIO <= EKOHAKPAOGN + 1f)
				{
					JCGBPCMJLJD = NAEEIFNFBBO.IFDOICDHAFC(JCGBPCMJLJD, 0f, 0.001f, 0.01f);
				}
				else
				{
					JCGBPCMJLJD = NAEEIFNFBBO.IFDOICDHAFC(JCGBPCMJLJD, 0f, 0.025f, 0.01f);
				}
				if (LHNPOFPOGDJ != 0 || CMECDGMCMLC == "Skateboard")
				{
					AAPMLHAGBGF = Mathf.LerpAngle(AAPMLHAGBGF, PJJFOALHEPF, JCGBPCMJLJD / 10f);
				}
				if (LHNPOFPOGDJ > 0)
				{
					EGLIIACBMNF += JCGBPCMJLJD * (45f * MBLIOKEDHHB.MCJHGEHEPMD);
				}
				if (LHNPOFPOGDJ < 0)
				{
					IOMPAPDGKGP += JCGBPCMJLJD * (45f * MBLIOKEDHHB.MCJHGEHEPMD);
				}
			}
			if (NJDGEELLAKG != IGJHLDNPBPL || BMFDFFLPBOJ != IJPOGOBJCGN)
			{
				PJBDPHENJAD = 0;
				IKJJIDKJOLM = PJJFOALHEPF;
				BNOJLGECODL();
				NHKFKPMMKNG();
				if (JCGBPCMJLJD > 0.1f && FNNBCDPJBIO > EKOHAKPAOGN)
				{
					NDHLEAEDNAK();
				}
			}
			if (NONJIHAJAKC == "Pay Phone" && GIMNNPMAKNJ.CEIEEMCIOMD > 0 && PJBDPHENJAD == 0 && FDMEIKOELEO == 0 && JCGBPCMJLJD < 1f)
			{
				int num2 = NAEEIFNFBBO.PMEEFNOLAGF(1, GIMNNPMAKNJ.CEIEEMCIOMD);
				if (GIMNNPMAKNJ.LCJFMEAFLBH[num2].HHFIFJPHINJ == "Phone" && GIMNNPMAKNJ.LCJFMEAFLBH[num2].FDMEIKOELEO.Length != 0 && GIMNNPMAKNJ.LCJFMEAFLBH[num2].AHBNKMMMGFI > 0 && GIMNNPMAKNJ.LCJFMEAFLBH[num2].LCLNGLHIFNA(GIMNNPMAKNJ.LCJFMEAFLBH[num2].FDMEIKOELEO[1], 0) == 0)
				{
					if (LIPNHOMGGHF.ANFMAHGLGJN > 1)
					{
						CHLPMKEGJBJ.BPLLANFDDDP(GPGOFIFBCLP, CBBOMMJEMEF[0], -0.2f, 0.5f);
					}
					PJBDPHENJAD = -num2;
					FDMEIKOELEO = 1;
				}
			}
			if (PJBDPHENJAD < 0)
			{
				OILCIILGCBI(GIMNNPMAKNJ.LCJFMEAFLBH[-PJBDPHENJAD], FDMEIKOELEO, 0.2f);
			}
			if (PJBDPHENJAD == 0)
			{
				FDMEIKOELEO = 0;
			}
			if (FDMEIKOELEO == 0)
			{
				if (FNNBCDPJBIO > EKOHAKPAOGN || EGAGEEIJFOE > 0f)
				{
					HNNHBIJDBNH = Mathf.MoveTowards(HNNHBIJDBNH, 1f, 0.1f * MBLIOKEDHHB.MCJHGEHEPMD);
					if (EGAGEEIJFOE > -3f)
					{
						EGAGEEIJFOE -= EIFCLCNIPKA * HNNHBIJDBNH * MBLIOKEDHHB.MCJHGEHEPMD;
					}
					if (World.gWater != null && FNNBCDPJBIO < World.waterLevel)
					{
						FNNBCDPJBIO += EGAGEEIJFOE / (8f * MBLIOKEDHHB.GJGFOKOEANG);
					}
					else
					{
						FNNBCDPJBIO += EGAGEEIJFOE * HNNHBIJDBNH * MBLIOKEDHHB.MCJHGEHEPMD;
					}
					if (FNNBCDPJBIO <= EKOHAKPAOGN)
					{
						Debug.Log(PLFGKLGCOMD + ". Hitting ground=" + EKOHAKPAOGN + " with gravity=" + EGAGEEIJFOE + " travel=" + JCGBPCMJLJD + " stacked=" + PJBDPHENJAD);
						if (NONJIHAJAKC == "Bag")
						{
							if (EGAGEEIJFOE <= -0.25f)
							{
								ALIGLHEIAGO.BLJNNEDCMEI(-69, Color.white, Random.Range(0.9f, 1.25f), null, NJDGEELLAKG + Random.Range(EGAGEEIJFOE, Mathf.Abs(EGAGEEIJFOE)), EKOHAKPAOGN, BMFDFFLPBOJ + Random.Range(EGAGEEIJFOE, Mathf.Abs(EGAGEEIJFOE)));
							}
						}
						else if (GMNHNDEEIBA > 0 && EGAGEEIJFOE <= -1f)
						{
							ALIGLHEIAGO.BLJNNEDCMEI(GMNHNDEEIBA, OJNPFNEELLF, Mathf.Abs(EGAGEEIJFOE) * Random.Range(1f, FBAMIOMCLKM), null, NJDGEELLAKG, FNNBCDPJBIO, BMFDFFLPBOJ, PJJFOALHEPF, JCGBPCMJLJD / 2f, 0.1f);
							KKKBHNKBGIA += 1f;
						}
						FNNBCDPJBIO = EKOHAKPAOGN;
						EGAGEEIJFOE = Mathf.Abs(EGAGEEIJFOE) * NJKGLFMAKNK;
						if (EGAGEEIJFOE < JCGBPCMJLJD / 2f)
						{
							EGAGEEIJFOE = JCGBPCMJLJD / 2f;
						}
						if (EGAGEEIJFOE <= EIFCLCNIPKA * NJKGLFMAKNK)
						{
							EGAGEEIJFOE = 0f;
						}
						if (EGAGEEIJFOE >= 0.5f)
						{
							INFIPEAODMN(EGAGEEIJFOE / 5f);
						}
						if (LHNPOFPOGDJ != 0 && JCGBPCMJLJD < EGAGEEIJFOE / 5f)
						{
							JCGBPCMJLJD = EGAGEEIJFOE / 5f;
						}
						HNNHBIJDBNH = 0.5f;
						if (LIPNHOMGGHF.CMOMBJMMOBK > 1f && EGAGEEIJFOE >= 0.5f)
						{
							PLCHJJPIAIH(EGAGEEIJFOE);
						}
						if (PJBDPHENJAD > 0 && EGAGEEIJFOE >= 0.5f)
						{
							GGKBLABCJFN gGKBLABCJFN2 = HAPFAOIMGOL.OMOGPIJGMKO[PJBDPHENJAD];
							gGKBLABCJFN2.INFIPEAODMN(EGAGEEIJFOE / 5f);
							gGKBLABCJFN2.PLCHJJPIAIH(EGAGEEIJFOE / 5f * gGKBLABCJFN2.NOLKIINBMHA);
						}
					}
				}
				if (FNNBCDPJBIO < EKOHAKPAOGN)
				{
					FNNBCDPJBIO = NAEEIFNFBBO.IFDOICDHAFC(FNNBCDPJBIO, EKOHAKPAOGN, 0.2f, 0.05f);
				}
				if (FNNBCDPJBIO > World.ceiling && EGAGEEIJFOE > 0f)
				{
					FNNBCDPJBIO = World.ceiling;
					EGAGEEIJFOE = (0f - EGAGEEIJFOE) * NJKGLFMAKNK;
					INFIPEAODMN(Mathf.Abs(EGAGEEIJFOE) / 5f);
				}
			}
			if (World.gWater != null && FNNBCDPJBIO < World.waterLevel && DOEBJOGHIFL >= World.waterLevel)
			{
				CHLPMKEGJBJ.BPLLANFDDDP(GPGOFIFBCLP, CHLPMKEGJBJ.EGFMILKKHJL[NAEEIFNFBBO.PMEEFNOLAGF(1, 3)], -0.2f, Mathf.Abs(EGAGEEIJFOE));
				ALIGLHEIAGO.MDFJMAEDJMG(1, 101, World.waterColour, Random.Range(4f, 6f), PCNHIIPBNEK, 0f, 0f, 0f, 0f, 0f, 0f, 0);
			}
			if (World.no_baskets > 0)
			{
				for (int i = 1; i <= World.no_baskets; i++)
				{
					float x = World.gBasket[i].transform.position.x;
					float y = World.gBasket[i].transform.position.y;
					float z = World.gBasket[i].transform.position.z;
					if (!(FNNBCDPJBIO <= y) || !(DOEBJOGHIFL > y))
					{
						continue;
					}
					float num3 = NAEEIFNFBBO.FHPCDHIGILG(NJDGEELLAKG, BMFDFFLPBOJ, x, z);
					if (!(num3 < 3f))
					{
						continue;
					}
					float num4 = 0f;
					if (NHPBJKEKNGA > 0)
					{
						num4 = (NJBJIIIACEP.OAAMGFLINOB[NHPBJKEKNGA].HNFHLLJOFKI[3] - 50f) * 3f / 100f;
					}
					if (Random.Range(0f - num4, num3) > 1f)
					{
						CHLPMKEGJBJ.DNNPEAOCDOG(CHLPMKEGJBJ.JOPLJHCBICG[NAEEIFNFBBO.AOCKLDOMEKJ(3, 5, 8)], -0.1f, Random.Range(0.1f, 0.2f));
						MCFICEGPJPG();
						EGAGEEIJFOE = Random.Range(0.5f, 1f);
						HNNHBIJDBNH = 0.5f;
						if (NHPBJKEKNGA > 0)
						{
							NJBJIIIACEP.OAAMGFLINOB[NHPBJKEKNGA].PFHOHKJMLLN = NAEEIFNFBBO.OMOADEKHHHO(MBLIOKEDHHB.PPGHCFMOKNB);
							NJBJIIIACEP.OAAMGFLINOB[NHPBJKEKNGA].BBBGPIILOBB -= 10f;
						}
						continue;
					}
					CHLPMKEGJBJ.DNNPEAOCDOG(CHLPMKEGJBJ.JOPLJHCBICG[NAEEIFNFBBO.AOCKLDOMEKJ(2, 4, 9)], -0.1f, Random.Range(0.1f, 0.2f));
					CHLPMKEGJBJ.BPLLANFDDDP(GPGOFIFBCLP, CHLPMKEGJBJ.KIKDDNHAOBA, -0.1f);
					World.basketSwish[i] = 100f;
					EGAGEEIJFOE = 0f;
					PJJFOALHEPF = NAEEIFNFBBO.IBHAGKMAKLE(NJDGEELLAKG, BMFDFFLPBOJ, x, z);
					JCGBPCMJLJD = num3 / 5f;
					if (NHPBJKEKNGA <= 0)
					{
						continue;
					}
					DFOGOCNBECG dFOGOCNBECG = NJBJIIIACEP.OAAMGFLINOB[NHPBJKEKNGA];
					dFOGOCNBECG.PFHOHKJMLLN = NAEEIFNFBBO.OMOADEKHHHO(MBLIOKEDHHB.PAFFJIKBGAN);
					dFOGOCNBECG.BBBGPIILOBB += 50f;
					if (FFCEGMEAIBP.LOBDMDPMFLK != 0)
					{
						continue;
					}
					for (int j = 3; j <= 5; j++)
					{
						if (Random.Range(0f, 99f) > dFOGOCNBECG.EMDMDLNJFKP.stat[j])
						{
							dFOGOCNBECG.EMDMDLNJFKP.IMMIIDECGCF(j, 1f);
						}
					}
				}
			}
			HEEBOAENLBN = Mathf.MoveTowards(HEEBOAENLBN, 1f, 0.1f);
			if (PJBDPHENJAD < 0 && FDMEIKOELEO > 0 && NONJIHAJAKC == "Pay Phone")
			{
				if (GIMNNPMAKNJ.LCJFMEAFLBH[-PJBDPHENJAD].HHFIFJPHINJ == "Phone")
				{
					if (LIPNHOMGGHF.ANFMAHGLGJN <= 1)
					{
						HEEBOAENLBN = 1f;
					}
					CFFPIMLHAPC(PCNHIIPBNEK, DAFHMKMKIFF, GIMNNPMAKNJ.LCJFMEAFLBH[-PJBDPHENJAD].FDMEIKOELEO[FDMEIKOELEO].localEulerAngles);
					AAPMLHAGBGF = Mathf.LerpAngle(AAPMLHAGBGF, GIMNNPMAKNJ.LCJFMEAFLBH[-PJBDPHENJAD].GMBNIJFILBA.transform.eulerAngles.y, 0.1f);
				}
			}
			else
			{
				if (LHNPOFPOGDJ != 0)
				{
					ONNIHNBMCBD = new Vector3(EGLIIACBMNF, 0f, IOMPAPDGKGP);
				}
				CFFPIMLHAPC(PCNHIIPBNEK, DAFHMKMKIFF, ONNIHNBMCBD);
			}
			for (int k = 1; k <= 3; k++)
			{
				if (IKMJNDOACJN[k] == DGCEFCDCPLD[k])
				{
					continue;
				}
				IKMJNDOACJN[k] += IOJPNOJLHIM[k];
				if ((IOJPNOJLHIM[k] > 0f && IKMJNDOACJN[k] >= DGCEFCDCPLD[k]) || (IOJPNOJLHIM[k] < 0f && IKMJNDOACJN[k] <= DGCEFCDCPLD[k]))
				{
					DGCEFCDCPLD[k] = 0f - DGCEFCDCPLD[k] * 0.75f;
					if (Mathf.Abs(DGCEFCDCPLD[k]) <= 0.05f)
					{
						DGCEFCDCPLD[k] = 0f;
					}
					IOJPNOJLHIM[k] = (DGCEFCDCPLD[k] - IKMJNDOACJN[k]) / (15f * MBLIOKEDHHB.GJGFOKOEANG);
				}
			}
			if (AAPMLHAGBGF != BEIBGCMEHCA || IKMJNDOACJN[1] != 0f || IKMJNDOACJN[2] != 0f || IKMJNDOACJN[3] != 0f || KJNEOFOPBMO != 0f)
			{
				if (BHKGKKLDDBC != null)
				{
					BHKGKKLDDBC.transform.eulerAngles = new Vector3(IKMJNDOACJN[1], AAPMLHAGBGF + IKMJNDOACJN[2], IKMJNDOACJN[3]);
				}
				BEIBGCMEHCA = AAPMLHAGBGF;
			}
			float num5 = 0f;
			if (World.ringShape > 0 && EKOHAKPAOGN < World.ringGround && FNNBCDPJBIO < EKOHAKPAOGN + 2f && GIMNNPMAKNJ.MDLFHNCMFDO(NJDGEELLAKG, BMFDFFLPBOJ, 11f) > 0)
			{
				num5 += 0.25f;
			}
			if ((NJDGEELLAKG != IGJHLDNPBPL || FNNBCDPJBIO != DOEBJOGHIFL || BMFDFFLPBOJ != IJPOGOBJCGN || num5 != 0f || KJNEOFOPBMO != 0f || FDMEIKOELEO > 0) && BHKGKKLDDBC != null)
			{
				BHKGKKLDDBC.transform.position = new Vector3(NJDGEELLAKG, FNNBCDPJBIO + num5, BMFDFFLPBOJ);
			}
			if (KJNEOFOPBMO != 0f && BHKGKKLDDBC != null)
			{
				BHKGKKLDDBC.transform.eulerAngles += new Vector3(Random.Range(-5f, 5f) * KJNEOFOPBMO, Random.Range(-5f, 5f) * KJNEOFOPBMO, Random.Range(-5f, 5f) * KJNEOFOPBMO);
				BHKGKKLDDBC.transform.position += new Vector3(Random.Range(-0.05f, 0.05f) * KJNEOFOPBMO, Random.Range(-0.05f, 0.05f) * KJNEOFOPBMO, Random.Range(-0.05f, 0.05f) * KJNEOFOPBMO);
			}
		}
		IGJHLDNPBPL = NJDGEELLAKG;
		DOEBJOGHIFL = FNNBCDPJBIO;
		IJPOGOBJCGN = BMFDFFLPBOJ;
		IHPBNCPPKNJ();
		ABOPBNILIAK();
		MNFAPKKCBDP();
	}

	public string MKMNNLLMLAJ(string DOEEMNKCGCA = "")
	{
		string text = CMECDGMCMLC;
		if (DOEEMNKCGCA == "l")
		{
			text = text.ToLower();
		}
		if (DOEEMNKCGCA == "a")
		{
			text = NAEEIFNFBBO.AHHAICPLIIL(text.ToLower());
		}
		if (DOEEMNKCGCA == "S")
		{
			text = NAEEIFNFBBO.GLIHJCLCJNL(text);
		}
		if (DOEEMNKCGCA == "s")
		{
			text = NAEEIFNFBBO.GLIHJCLCJNL(text.ToLower());
		}
		return text;
	}

	public void KMOINLEIEFP(int EOACDBFKAJN)
	{
		BPJFLJPKKJK = EOACDBFKAJN;
		if (BPJFLJPKKJK < 0)
		{
			CMECDGMCMLC = "Belt";
			NONJIHAJAKC = CMECDGMCMLC;
			CBBOMMJEMEF = new AudioClip[1] { CHLPMKEGJBJ.OECAJKLOMIC };
			GMNHNDEEIBA = 111;
			OJNPFNEELLF = new Color(0.9f, 0.8f, 0.5f);
			NALEIJHPOHN = 0.2f;
			FBAMIOMCLKM = 2f;
			NIMHPNKOPAE = 3f;
			EIFCLCNIPKA = 0.25f;
			NJKGLFMAKNK = 0.5f;
			IKONDJPBOGP = 0;
			HNHEMLEAKOM = 150f;
			BEMKANDCFCP = 1f;
			CHKGDFAGEBI = 1000;
			KCANMKBKDEJ = 5;
			DAFHMKMKIFF = new Vector3(0f, NALEIJHPOHN + (float)PLFGKLGCOMD / 100f, 0f);
			ONNIHNBMCBD = new Vector3(-90f, 0f, 0f);
			IPEFDKPLIAA = new Vector3(-0.6f, -1.1f, 0.35f);
			AGNNECLKOCH = new Vector3(0f, 0f, 0f);
			JFNOICCHGMO = new Vector3(0.4f, -1.1f, -0.1f);
			IONAHCBOOIJ = new Vector3(0f, 90f, -7f);
			FJBNEAKPHDH = 94;
			FOEHOAJMLFN = 95;
			BCBNIBNNDKF = 10;
		}
		if (BPJFLJPKKJK == 1)
		{
			CMECDGMCMLC = "Microphone";
			NONJIHAJAKC = CMECDGMCMLC;
			CBBOMMJEMEF = CHLPMKEGJBJ.LEBMOICIFHH;
			GMNHNDEEIBA = 111;
			OJNPFNEELLF = new Color(0.4f, 0.4f, 0.4f);
			NALEIJHPOHN = 0.3f;
			FBAMIOMCLKM = 2f;
			NIMHPNKOPAE = 2f;
			EIFCLCNIPKA = 0.2f;
			NJKGLFMAKNK = 0.5f;
			IKONDJPBOGP = 0;
			HNHEMLEAKOM = 50f;
			BEMKANDCFCP = 1f;
			KCANMKBKDEJ = 0;
			DAFHMKMKIFF = new Vector3(0f, NALEIJHPOHN + (float)PLFGKLGCOMD / 100f, 0f);
			ONNIHNBMCBD = new Vector3(-90f, 180f, 0f);
			IPEFDKPLIAA = new Vector3(-0.7f, 0.3f, -0.4f);
			AGNNECLKOCH = new Vector3(0f, 180f, 0f);
			JFNOICCHGMO = new Vector3(-0.3f, 0.4f, -0.7f);
			IONAHCBOOIJ = new Vector3(0f, 0f, 0f);
			BCBNIBNNDKF = 10;
		}
		if (BPJFLJPKKJK == 2)
		{
			CMECDGMCMLC = "Camera";
			NONJIHAJAKC = CMECDGMCMLC;
			CBBOMMJEMEF = new AudioClip[1] { CHLPMKEGJBJ.IGIEDDBCEMK[1] };
			GMNHNDEEIBA = 111;
			OJNPFNEELLF = new Color(0.4f, 0.4f, 0.4f);
			NALEIJHPOHN = 0.65f;
			FBAMIOMCLKM = 2f;
			NIMHPNKOPAE = 3f;
			EIFCLCNIPKA = 0.25f;
			NJKGLFMAKNK = 0.5f;
			IKONDJPBOGP = 0;
			HNHEMLEAKOM = 100f;
			BEMKANDCFCP = 1f;
			GMKNMBGJOHO = 1;
			ALHFBJLEELL = 20;
			CHKGDFAGEBI = 200;
			KCANMKBKDEJ = 0;
			DAFHMKMKIFF = new Vector3(0f, NALEIJHPOHN + (float)PLFGKLGCOMD / 100f, 0f);
			ONNIHNBMCBD = new Vector3(90f, -90f, -90f);
			IPEFDKPLIAA = new Vector3(-0.8f, -0.2f, -0.9f);
			AGNNECLKOCH = new Vector3(0f, -180f, 180f);
			JFNOICCHGMO = new Vector3(-0.9f, -0.2f, -0.8f);
			IONAHCBOOIJ = new Vector3(0f, 90f, 180f);
			FJBNEAKPHDH = 100;
			FOEHOAJMLFN = 99;
			BCBNIBNNDKF = 10;
		}
		if (BPJFLJPKKJK == 3)
		{
			CMECDGMCMLC = "Bell";
			NONJIHAJAKC = CMECDGMCMLC;
			CBBOMMJEMEF = CHLPMKEGJBJ.HNBGBKJKIAO;
			GMNHNDEEIBA = 111;
			OJNPFNEELLF = new Color(0.9f, 0.8f, 0.5f);
			NALEIJHPOHN = 0.3f;
			FBAMIOMCLKM = 2f;
			NIMHPNKOPAE = 2f;
			EIFCLCNIPKA = 0.3f;
			NJKGLFMAKNK = 0.5f;
			IKONDJPBOGP = 0;
			HNHEMLEAKOM = 150f;
			BEMKANDCFCP = 1.5f;
			CHKGDFAGEBI = 50;
			KCANMKBKDEJ = 0;
			DAFHMKMKIFF = new Vector3(0f, NALEIJHPOHN + (float)PLFGKLGCOMD / 100f, 0f);
			ONNIHNBMCBD = new Vector3(-90f, 180f, 0f);
			IPEFDKPLIAA = new Vector3(-1f, 0f, -1.5f);
			AGNNECLKOCH = new Vector3(0f, -90f, 0f);
			JFNOICCHGMO = new Vector3(-1.5f, 0f, -1f);
			IONAHCBOOIJ = new Vector3(0f, 180f, 0f);
		}
		if (BPJFLJPKKJK == 4)
		{
			CMECDGMCMLC = "Explosive";
			NONJIHAJAKC = "Dynamite";
			CBBOMMJEMEF = new AudioClip[2]
			{
				CHLPMKEGJBJ.ECIOBFDMNBB[0],
				CHLPMKEGJBJ.IOJJKOEGBOM[0]
			};
			GMNHNDEEIBA = 111;
			OJNPFNEELLF = new Color(0.8f, 0.1f, 0.1f);
			NALEIJHPOHN = 0.4f;
			FBAMIOMCLKM = 2f;
			NIMHPNKOPAE = 2f;
			EIFCLCNIPKA = 0.2f;
			NJKGLFMAKNK = 0.5f;
			IKONDJPBOGP = 0;
			HNHEMLEAKOM = 50f;
			BEMKANDCFCP = 0f;
			GMKNMBGJOHO = 1;
			ALHFBJLEELL = 2;
			KCANMKBKDEJ = 0;
			DAFHMKMKIFF = new Vector3(0f, NALEIJHPOHN + (float)PLFGKLGCOMD / 100f, 0f);
			ONNIHNBMCBD = new Vector3(0f, -90f, 0f);
			IPEFDKPLIAA = new Vector3(-0.9f, 0f, -0.8f);
			AGNNECLKOCH = new Vector3(0f, 0f, 90f);
			JFNOICCHGMO = new Vector3(-0.8f, 0f, -0.9f);
			IONAHCBOOIJ = new Vector3(0f, 0f, 90f);
		}
		if (BPJFLJPKKJK == 5 || BPJFLJPKKJK == 11)
		{
			if (BPJFLJPKKJK == 11)
			{
				CMECDGMCMLC = "Barbed Bat";
				OJNPFNEELLF = new Color(0.9f, 0.9f, 0.9f);
				HNHEMLEAKOM = 150f;
				BEMKANDCFCP = 2f;
				CHKGDFAGEBI = 100;
			}
			else
			{
				CMECDGMCMLC = "Baseball Bat";
				OJNPFNEELLF = new Color(0.9f, 0.8f, 0.6f);
				HNHEMLEAKOM = 100f;
				BEMKANDCFCP = 1.1f;
				CHKGDFAGEBI = 50;
			}
			NONJIHAJAKC = CMECDGMCMLC;
			CBBOMMJEMEF = CHLPMKEGJBJ.EPKLAHIIPFG;
			GMNHNDEEIBA = 111;
			NALEIJHPOHN = 0.4f;
			FBAMIOMCLKM = 2f;
			NIMHPNKOPAE = 4f;
			EIFCLCNIPKA = 0.2f;
			NJKGLFMAKNK = 0.6f;
			IKONDJPBOGP = 1;
			KCANMKBKDEJ = 0;
			DAFHMKMKIFF = new Vector3(0f, NALEIJHPOHN + (float)PLFGKLGCOMD / 100f, 0f);
			ONNIHNBMCBD = new Vector3(1f, 180f, 0f);
			IPEFDKPLIAA = new Vector3(-0.8f, 2.8f, -0.3f);
			AGNNECLKOCH = new Vector3(90f, 180f, 0f);
			JFNOICCHGMO = new Vector3(-0.3f, 2.8f, -0.8f);
			IONAHCBOOIJ = new Vector3(90f, 0f, 0f);
		}
		if (BPJFLJPKKJK == 6)
		{
			CMECDGMCMLC = "Chair";
			NONJIHAJAKC = "Folded Chair";
			CBBOMMJEMEF = new AudioClip[2]
			{
				CHLPMKEGJBJ.JBLPOIALIEB[2],
				CHLPMKEGJBJ.JBLPOIALIEB[3]
			};
			GMNHNDEEIBA = 111;
			OJNPFNEELLF = new Color(0.4f, 0.5f, 0.6f);
			NALEIJHPOHN = 0.3f;
			FBAMIOMCLKM = 3f;
			NIMHPNKOPAE = 5f;
			EIFCLCNIPKA = 0.25f;
			NJKGLFMAKNK = 0.5f;
			IKONDJPBOGP = 2;
			HNHEMLEAKOM = 150f;
			BEMKANDCFCP = 1.5f;
			KCANMKBKDEJ = -1;
			DAFHMKMKIFF = new Vector3(0f, NALEIJHPOHN + (float)PLFGKLGCOMD / 100f, 0f);
			ONNIHNBMCBD = new Vector3(90f, 90f, 90f);
			IPEFDKPLIAA = new Vector3(-1.1f, 2f, -2.7f);
			AGNNECLKOCH = new Vector3(350f, 92f, 0f);
			JFNOICCHGMO = new Vector3(-2.4f, 2.6f, -1.6f);
			IONAHCBOOIJ = new Vector3(13f, 163f, 1f);
		}
		if (BPJFLJPKKJK == 7)
		{
			CMECDGMCMLC = "Cage Piece";
			NONJIHAJAKC = CMECDGMCMLC;
			CBBOMMJEMEF = CHLPMKEGJBJ.FNANBIEFHNB;
			GMNHNDEEIBA = 111;
			OJNPFNEELLF = new Color(0.6f, 0.6f, 0.6f);
			NALEIJHPOHN = 0.3f;
			FBAMIOMCLKM = 3f;
			NIMHPNKOPAE = 5f;
			EIFCLCNIPKA = 0.25f;
			NJKGLFMAKNK = 0.5f;
			IKONDJPBOGP = 2;
			HNHEMLEAKOM = 100f;
			BEMKANDCFCP = 1.5f;
			KCANMKBKDEJ = -1;
			DAFHMKMKIFF = new Vector3(0f, NALEIJHPOHN + (float)PLFGKLGCOMD / 100f, 0f);
			ONNIHNBMCBD = new Vector3(90f, 90f, 90f);
			IPEFDKPLIAA = new Vector3(-1.1f, 2f, -2.7f);
			AGNNECLKOCH = new Vector3(350f, 92f, 0f);
			JFNOICCHGMO = new Vector3(-2.4f, 2.6f, -1.6f);
			IONAHCBOOIJ = new Vector3(13f, 163f, 1f);
		}
		if (BPJFLJPKKJK == 8)
		{
			CMECDGMCMLC = "Wooden Board";
			NONJIHAJAKC = CMECDGMCMLC;
			CBBOMMJEMEF = CHLPMKEGJBJ.EPKLAHIIPFG;
			GMNHNDEEIBA = 111;
			OJNPFNEELLF = new Color(0.7f, 0.4f, 0.2f);
			NALEIJHPOHN = 0.25f;
			FBAMIOMCLKM = 3f;
			NIMHPNKOPAE = 4f;
			EIFCLCNIPKA = 0.25f;
			NJKGLFMAKNK = 0.5f;
			IKONDJPBOGP = 2;
			HNHEMLEAKOM = 100f;
			BEMKANDCFCP = 1.1f;
			CHKGDFAGEBI = 50;
			KCANMKBKDEJ = -1;
			DAFHMKMKIFF = new Vector3(0f, NALEIJHPOHN + (float)PLFGKLGCOMD / 100f, 0f);
			ONNIHNBMCBD = new Vector3(90f, 90f, 90f);
			IPEFDKPLIAA = new Vector3(-1.1f, 2f, -2.7f);
			AGNNECLKOCH = new Vector3(350f, 92f, 0f);
			JFNOICCHGMO = new Vector3(-2.4f, 2.6f, -1.6f);
			IONAHCBOOIJ = new Vector3(13f, 163f, 1f);
		}
		if (BPJFLJPKKJK == 9)
		{
			CMECDGMCMLC = "Table Piece";
			NONJIHAJAKC = CMECDGMCMLC;
			CBBOMMJEMEF = new AudioClip[2]
			{
				CHLPMKEGJBJ.EPKLAHIIPFG[1],
				CHLPMKEGJBJ.EPKLAHIIPFG[2]
			};
			GMNHNDEEIBA = 111;
			OJNPFNEELLF = new Color(0.6f, 0.4f, 0.2f);
			NALEIJHPOHN = 0.3f;
			FBAMIOMCLKM = 3f;
			NIMHPNKOPAE = 4f;
			EIFCLCNIPKA = 0.25f;
			NJKGLFMAKNK = 0.5f;
			IKONDJPBOGP = 2;
			HNHEMLEAKOM = 100f;
			BEMKANDCFCP = 1.5f;
			CHKGDFAGEBI = 50;
			DAFHMKMKIFF = new Vector3(0f, NALEIJHPOHN + (float)PLFGKLGCOMD / 100f, 0f);
			ONNIHNBMCBD = new Vector3(90f, 90f, 90f);
			IPEFDKPLIAA = new Vector3(-1.1f, 2f, -2.7f);
			AGNNECLKOCH = new Vector3(350f, 92f, 0f);
			JFNOICCHGMO = new Vector3(-2.4f, 2.6f, -1.6f);
			IONAHCBOOIJ = new Vector3(13f, 163f, 1f);
		}
		if (BPJFLJPKKJK == 10)
		{
			CMECDGMCMLC = "Table Leg";
			NONJIHAJAKC = CMECDGMCMLC;
			CBBOMMJEMEF = new AudioClip[1] { CHLPMKEGJBJ.JBLPOIALIEB[4] };
			GMNHNDEEIBA = 111;
			OJNPFNEELLF = new Color(0.3f, 0.3f, 0.3f);
			NALEIJHPOHN = 0.4f;
			FBAMIOMCLKM = 1f;
			NIMHPNKOPAE = 4f;
			EIFCLCNIPKA = 0.15f;
			NJKGLFMAKNK = 0.6f;
			IKONDJPBOGP = 1;
			HNHEMLEAKOM = 75f;
			BEMKANDCFCP = 1.25f;
			CHKGDFAGEBI = 10;
			KCANMKBKDEJ = 0;
			DAFHMKMKIFF = new Vector3(0f, NALEIJHPOHN - 0.2f + (float)PLFGKLGCOMD / 100f, 0f);
			ONNIHNBMCBD = new Vector3(-90f, 180f, 0f);
			IPEFDKPLIAA = new Vector3(-0.65f, 2f, -0.2f);
			AGNNECLKOCH = new Vector3(0f, 180f, 0f);
			JFNOICCHGMO = new Vector3(-0.3f, 2.1f, -0.6f);
			IONAHCBOOIJ = new Vector3(0f, 0f, 0f);
		}
		if (BPJFLJPKKJK == 12)
		{
			CMECDGMCMLC = "Cardboard";
			NONJIHAJAKC = CMECDGMCMLC;
			CBBOMMJEMEF = new AudioClip[1] { CHLPMKEGJBJ.EPKLAHIIPFG[2] };
			GMNHNDEEIBA = 111;
			OJNPFNEELLF = new Color(1f, 0.8f, 0.6f);
			NALEIJHPOHN = 0.1f;
			FBAMIOMCLKM = 3f;
			NIMHPNKOPAE = 4f;
			EIFCLCNIPKA = 0.15f;
			NJKGLFMAKNK = 0.5f;
			IKONDJPBOGP = 2;
			HNHEMLEAKOM = 25f;
			BEMKANDCFCP = 0f;
			CHKGDFAGEBI = 10;
			KCANMKBKDEJ = -1;
			DAFHMKMKIFF = new Vector3(0f, NALEIJHPOHN + (float)PLFGKLGCOMD / 100f, 0f);
			ONNIHNBMCBD = new Vector3(90f, 90f, 90f);
			IPEFDKPLIAA = new Vector3(-1.1f, 2f, -2.7f);
			AGNNECLKOCH = new Vector3(350f, 92f, 0f);
			JFNOICCHGMO = new Vector3(-2.4f, 2f, -1.6f);
			IONAHCBOOIJ = new Vector3(13f, 163f, 1f);
		}
		if (BPJFLJPKKJK == 13)
		{
			CMECDGMCMLC = "Ladder Piece";
			NONJIHAJAKC = CMECDGMCMLC;
			CBBOMMJEMEF = new AudioClip[2]
			{
				CHLPMKEGJBJ.JBLPOIALIEB[2],
				CHLPMKEGJBJ.FNANBIEFHNB[2]
			};
			GMNHNDEEIBA = 111;
			OJNPFNEELLF = new Color(0.6f, 0.6f, 0.6f);
			NALEIJHPOHN = 0.4f;
			FBAMIOMCLKM = 3f;
			NIMHPNKOPAE = 6f;
			EIFCLCNIPKA = 0.3f;
			NJKGLFMAKNK = 0.5f;
			IKONDJPBOGP = 2;
			HNHEMLEAKOM = 150f;
			BEMKANDCFCP = 1.5f;
			KCANMKBKDEJ = 0;
			DAFHMKMKIFF = new Vector3(0f, NALEIJHPOHN + (float)PLFGKLGCOMD / 100f, 0f);
			ONNIHNBMCBD = new Vector3(90f, 90f, 90f);
			IPEFDKPLIAA = new Vector3(-0.5f, 2f, -2.7f);
			AGNNECLKOCH = new Vector3(-5f, 92f, 0f);
			JFNOICCHGMO = new Vector3(-2.6f, 2f, -1.3f);
			IONAHCBOOIJ = new Vector3(5f, 165f, 0f);
		}
		if (BPJFLJPKKJK == 14)
		{
			CMECDGMCMLC = "Plank";
			NONJIHAJAKC = CMECDGMCMLC;
			CBBOMMJEMEF = CHLPMKEGJBJ.EPKLAHIIPFG;
			GMNHNDEEIBA = 111;
			OJNPFNEELLF = new Color(0.8f, 0.65f, 0.5f);
			NALEIJHPOHN = 0.4f;
			FBAMIOMCLKM = 2f;
			NIMHPNKOPAE = 4f;
			EIFCLCNIPKA = 0.2f;
			NJKGLFMAKNK = 0.6f;
			IKONDJPBOGP = 1;
			HNHEMLEAKOM = 100f;
			BEMKANDCFCP = 1.1f;
			CHKGDFAGEBI = 25;
			KCANMKBKDEJ = 0;
			DAFHMKMKIFF = new Vector3(0f, NALEIJHPOHN + (float)PLFGKLGCOMD / 100f, 0f);
			ONNIHNBMCBD = new Vector3(85f, -90f, 90f);
			IPEFDKPLIAA = new Vector3(-0.6f, 2f, -0.5f);
			AGNNECLKOCH = new Vector3(180f, 90f, 0f);
			JFNOICCHGMO = new Vector3(-0.5f, 2f, -0.6f);
			IONAHCBOOIJ = new Vector3(180f, 0f, 0f);
		}
		if (BPJFLJPKKJK == 15)
		{
			CMECDGMCMLC = "Pipe";
			NONJIHAJAKC = CMECDGMCMLC;
			CBBOMMJEMEF = new AudioClip[2]
			{
				CHLPMKEGJBJ.JBLPOIALIEB[1],
				CHLPMKEGJBJ.JBLPOIALIEB[4]
			};
			GMNHNDEEIBA = 111;
			OJNPFNEELLF = new Color(0.9f, 0.9f, 0.9f);
			NALEIJHPOHN = 0.4f;
			FBAMIOMCLKM = 2f;
			NIMHPNKOPAE = 3.5f;
			EIFCLCNIPKA = 0.2f;
			NJKGLFMAKNK = 0.6f;
			IKONDJPBOGP = 1;
			HNHEMLEAKOM = 100f;
			BEMKANDCFCP = 1.1f;
			CHKGDFAGEBI = 25;
			KCANMKBKDEJ = 0;
			DAFHMKMKIFF = new Vector3(0f, NALEIJHPOHN + (float)PLFGKLGCOMD / 100f, 0f);
			ONNIHNBMCBD = new Vector3(0f, 180f, 0f);
			IPEFDKPLIAA = new Vector3(-0.6f, 1f, -0.4f);
			AGNNECLKOCH = new Vector3(90f, 0f, 0f);
			JFNOICCHGMO = new Vector3(-0.4f, 1f, -0.6f);
			IONAHCBOOIJ = new Vector3(90f, 0f, 0f);
		}
		if (BPJFLJPKKJK == 16)
		{
			CMECDGMCMLC = "Nightstick";
			NONJIHAJAKC = CMECDGMCMLC;
			CBBOMMJEMEF = CHLPMKEGJBJ.EPKLAHIIPFG;
			GMNHNDEEIBA = 111;
			OJNPFNEELLF = new Color(0.25f, 0.25f, 0.25f);
			NALEIJHPOHN = 0.2f;
			FBAMIOMCLKM = 2f;
			NIMHPNKOPAE = 3f;
			EIFCLCNIPKA = 0.2f;
			NJKGLFMAKNK = 0.6f;
			IKONDJPBOGP = 1;
			HNHEMLEAKOM = 50f;
			BEMKANDCFCP = 1.1f;
			KCANMKBKDEJ = 0;
			DAFHMKMKIFF = new Vector3(0f, NALEIJHPOHN + (float)PLFGKLGCOMD / 100f, 0f);
			ONNIHNBMCBD = new Vector3(0f, 0f, 0f);
			IPEFDKPLIAA = new Vector3(-0.7f, 1.5f, -0.4f);
			AGNNECLKOCH = new Vector3(-90f, 180f, 0f);
			JFNOICCHGMO = new Vector3(-0.4f, 1.5f, -0.7f);
			IONAHCBOOIJ = new Vector3(-90f, 90f, 0f);
		}
		if (BPJFLJPKKJK == 17)
		{
			CMECDGMCMLC = "Cane";
			NONJIHAJAKC = CMECDGMCMLC;
			CBBOMMJEMEF = CHLPMKEGJBJ.EPKLAHIIPFG;
			GMNHNDEEIBA = 111;
			OJNPFNEELLF = new Color(0.9f, 0.8f, 0.6f);
			NALEIJHPOHN = 0.2f;
			FBAMIOMCLKM = 2f;
			NIMHPNKOPAE = 6f;
			EIFCLCNIPKA = 0.15f;
			NJKGLFMAKNK = 0.7f;
			IKONDJPBOGP = 1;
			HNHEMLEAKOM = 50f;
			BEMKANDCFCP = 1.1f;
			CHKGDFAGEBI = 50;
			KCANMKBKDEJ = 0;
			DAFHMKMKIFF = new Vector3(0f, NALEIJHPOHN + (float)PLFGKLGCOMD / 100f, 0f);
			ONNIHNBMCBD = new Vector3(0f, 0f, 0f);
			IPEFDKPLIAA = new Vector3(-0.7f, 0.4f, -0.4f);
			AGNNECLKOCH = new Vector3(-90f, 0f, 0f);
			JFNOICCHGMO = new Vector3(-0.4f, 0.4f, -0.7f);
			IONAHCBOOIJ = new Vector3(-90f, 0f, 0f);
			FJBNEAKPHDH = 141;
		}
		if (BPJFLJPKKJK == 18)
		{
			CMECDGMCMLC = "Step";
			NONJIHAJAKC = CMECDGMCMLC;
			CBBOMMJEMEF = new AudioClip[3]
			{
				CHLPMKEGJBJ.JBLPOIALIEB[1],
				CHLPMKEGJBJ.JBLPOIALIEB[2],
				CHLPMKEGJBJ.JBLPOIALIEB[3]
			};
			GMNHNDEEIBA = 111;
			OJNPFNEELLF = new Color(0.75f, 0.75f, 0.75f);
			NALEIJHPOHN = 0.4f;
			FBAMIOMCLKM = 3f;
			NIMHPNKOPAE = 4f;
			EIFCLCNIPKA = 0.3f;
			NJKGLFMAKNK = 0.5f;
			IKONDJPBOGP = 2;
			HNHEMLEAKOM = 150f;
			BEMKANDCFCP = 1.5f;
			KCANMKBKDEJ = 0;
			DAFHMKMKIFF = new Vector3(0f, NALEIJHPOHN + (float)PLFGKLGCOMD / 100f, 0f);
			ONNIHNBMCBD = new Vector3(90f, 180f, 0f);
			IPEFDKPLIAA = new Vector3(-0.5f, 1f, -2.75f);
			AGNNECLKOCH = new Vector3(180f, 90f, 0f);
			JFNOICCHGMO = new Vector3(-2.75f, 1f, -1.3f);
			IONAHCBOOIJ = new Vector3(-9f, -15f, 180f);
		}
		if (BPJFLJPKKJK == 19)
		{
			CMECDGMCMLC = "Dumbbell";
			NONJIHAJAKC = CMECDGMCMLC;
			CBBOMMJEMEF = new AudioClip[1] { CHLPMKEGJBJ.JMBMELDCIDA[2] };
			GMNHNDEEIBA = 111;
			OJNPFNEELLF = new Color(0.5f, 0.5f, 0.5f);
			NALEIJHPOHN = 1f;
			FBAMIOMCLKM = 2f;
			NIMHPNKOPAE = 2f;
			EIFCLCNIPKA = 0.35f;
			NJKGLFMAKNK = 0.6f;
			IKONDJPBOGP = 0;
			HNHEMLEAKOM = 200f;
			BEMKANDCFCP = 1.25f;
			CHKGDFAGEBI = 50;
			KCANMKBKDEJ = 0;
			DAFHMKMKIFF = new Vector3(0f, NALEIJHPOHN + (float)PLFGKLGCOMD / 100f, 0f);
			ONNIHNBMCBD = new Vector3(0f, 180f, 0f);
			IPEFDKPLIAA = new Vector3(-0.75f, 0f, -0.4f);
			AGNNECLKOCH = new Vector3(90f, 0f, 0f);
			JFNOICCHGMO = new Vector3(-0.4f, 0f, -0.75f);
			IONAHCBOOIJ = new Vector3(90f, 0f, 0f);
			FJBNEAKPHDH = 136;
			FOEHOAJMLFN = 135;
			BCBNIBNNDKF = 10;
		}
		if (BPJFLJPKKJK == 20)
		{
			CMECDGMCMLC = "Weight";
			NONJIHAJAKC = CMECDGMCMLC;
			CBBOMMJEMEF = new AudioClip[1] { CHLPMKEGJBJ.JMBMELDCIDA[2] };
			GMNHNDEEIBA = 111;
			OJNPFNEELLF = new Color(0.25f, 0.25f, 0.25f);
			NALEIJHPOHN = 0.3f;
			FBAMIOMCLKM = 3f;
			NIMHPNKOPAE = 3f;
			EIFCLCNIPKA = 0.35f;
			NJKGLFMAKNK = 0.5f;
			IKONDJPBOGP = 2;
			HNHEMLEAKOM = 150f;
			BEMKANDCFCP = 1.25f;
			CHKGDFAGEBI = 50;
			KCANMKBKDEJ = 0;
			DAFHMKMKIFF = new Vector3(0f, NALEIJHPOHN + (float)PLFGKLGCOMD / 100f, 0f);
			ONNIHNBMCBD = new Vector3(90f, 0f, 0f);
			IPEFDKPLIAA = new Vector3(-0.7f, 0.75f, -2.7f);
			AGNNECLKOCH = new Vector3(0f, 90f, 0f);
			JFNOICCHGMO = new Vector3(-2.6f, 0.75f, -1.4f);
			IONAHCBOOIJ = new Vector3(10f, 165f, 0f);
		}
		if (BPJFLJPKKJK == 21)
		{
			CMECDGMCMLC = "Trashcan Lid";
			NONJIHAJAKC = CMECDGMCMLC;
			CBBOMMJEMEF = new AudioClip[3]
			{
				CHLPMKEGJBJ.JBLPOIALIEB[1],
				CHLPMKEGJBJ.JBLPOIALIEB[2],
				CHLPMKEGJBJ.JBLPOIALIEB[3]
			};
			GMNHNDEEIBA = 111;
			OJNPFNEELLF = new Color(0.75f, 0.75f, 0.75f);
			NALEIJHPOHN = 0.3f;
			FBAMIOMCLKM = 3f;
			NIMHPNKOPAE = 3f;
			EIFCLCNIPKA = 0.2f;
			NJKGLFMAKNK = 0.5f;
			IKONDJPBOGP = 2;
			HNHEMLEAKOM = 100f;
			BEMKANDCFCP = 1.1f;
			CHKGDFAGEBI = 25;
			KCANMKBKDEJ = 0;
			DAFHMKMKIFF = new Vector3(0f, NALEIJHPOHN + (float)PLFGKLGCOMD / 100f, 0f);
			ONNIHNBMCBD = new Vector3(-90f, 0f, 0f);
			IPEFDKPLIAA = new Vector3(-1f, 0.5f, -2.7f);
			AGNNECLKOCH = new Vector3(180f, 90f, 0f);
			JFNOICCHGMO = new Vector3(-2.6f, 0.5f, -1.7f);
			IONAHCBOOIJ = new Vector3(10f, 165f, 0f);
		}
		if (BPJFLJPKKJK == 22)
		{
			CMECDGMCMLC = "Skateboard";
			NONJIHAJAKC = CMECDGMCMLC;
			CBBOMMJEMEF = new AudioClip[1] { CHLPMKEGJBJ.IGIEDDBCEMK[1] };
			GMNHNDEEIBA = 111;
			OJNPFNEELLF = new Color(0.7f, 0.6f, 0.5f);
			NALEIJHPOHN = 0.7f;
			FBAMIOMCLKM = 3f;
			NIMHPNKOPAE = 5f;
			EIFCLCNIPKA = 0.25f;
			NJKGLFMAKNK = 0.5f;
			IKONDJPBOGP = 1;
			HNHEMLEAKOM = 150f;
			BEMKANDCFCP = 1.5f;
			CHKGDFAGEBI = 200;
			KCANMKBKDEJ = 0;
			DAFHMKMKIFF = new Vector3(0f, NALEIJHPOHN + (float)PLFGKLGCOMD / 100f, 0f);
			ONNIHNBMCBD = new Vector3(-90f, 180f, 0f);
			IPEFDKPLIAA = new Vector3(-0.7f, 0.5f, -1.55f);
			AGNNECLKOCH = new Vector3(0f, 90f, 0f);
			JFNOICCHGMO = new Vector3(-1.6f, 0.5f, -0.75f);
			IONAHCBOOIJ = new Vector3(-5f, 0f, 0f);
			BCBNIBNNDKF = 1;
		}
		if (BPJFLJPKKJK >= 23 && BPJFLJPKKJK <= 25)
		{
			if (BPJFLJPKKJK == 23)
			{
				CMECDGMCMLC = "Water Bottle";
				NONJIHAJAKC = CMECDGMCMLC;
				GMNHNDEEIBA = 101;
				OJNPFNEELLF = new Color(0.85f, 0.925f, 1f);
			}
			if (BPJFLJPKKJK == 24)
			{
				CMECDGMCMLC = "Milk Bottle";
				NONJIHAJAKC = CMECDGMCMLC;
				GMNHNDEEIBA = 101;
				OJNPFNEELLF = new Color(1f, 1f, 1f);
			}
			if (BPJFLJPKKJK == 25)
			{
				CMECDGMCMLC = "Beer Bottle";
				NONJIHAJAKC = CMECDGMCMLC;
				GMNHNDEEIBA = 101;
				OJNPFNEELLF = new Color(0.6f, 0.4f, 0.2f);
			}
			CBBOMMJEMEF = new AudioClip[1] { CHLPMKEGJBJ.ACCMKDBCMOG };
			NALEIJHPOHN = 0.4f;
			FBAMIOMCLKM = 2f;
			NIMHPNKOPAE = 3f;
			EIFCLCNIPKA = 0.25f;
			NJKGLFMAKNK = 0.5f;
			IKONDJPBOGP = 0;
			HNHEMLEAKOM = 100f;
			BEMKANDCFCP = 1f;
			GMKNMBGJOHO = 101;
			ALHFBJLEELL = 3;
			CHKGDFAGEBI = 10;
			KCANMKBKDEJ = 0;
			DAFHMKMKIFF = new Vector3(0f, NALEIJHPOHN + (float)PLFGKLGCOMD / 100f, 0f);
			ONNIHNBMCBD = new Vector3(90f, 0f, 0f);
			IPEFDKPLIAA = new Vector3(-0.7f, 0f, -0.4f);
			AGNNECLKOCH = new Vector3(180f, 0f, -180f);
			JFNOICCHGMO = new Vector3(-0.4f, 0f, -0.7f);
			IONAHCBOOIJ = new Vector3(180f, 0f, 180f);
			FJBNEAKPHDH = 126;
			FOEHOAJMLFN = 125;
			BCBNIBNNDKF = 10;
		}
		if (BPJFLJPKKJK == 26)
		{
			CMECDGMCMLC = "Light Tube";
			NONJIHAJAKC = CMECDGMCMLC;
			CBBOMMJEMEF = new AudioClip[1] { CHLPMKEGJBJ.FCHAABNMIIH };
			GMNHNDEEIBA = 111;
			OJNPFNEELLF = new Color(1f, 0.95f, 0.9f);
			NALEIJHPOHN = 0.2f;
			FBAMIOMCLKM = 2f;
			NIMHPNKOPAE = 4f;
			EIFCLCNIPKA = 0.15f;
			NJKGLFMAKNK = 0.7f;
			IKONDJPBOGP = 1;
			HNHEMLEAKOM = 150f;
			BEMKANDCFCP = 2f;
			GMKNMBGJOHO = 11;
			ALHFBJLEELL = 4;
			CHKGDFAGEBI = 50;
			KCANMKBKDEJ = -1;
			DAFHMKMKIFF = new Vector3(0f, NALEIJHPOHN + (float)PLFGKLGCOMD / 100f, 0f);
			ONNIHNBMCBD = new Vector3(0f, 0f, 0f);
			IPEFDKPLIAA = new Vector3(-0.7f, 3.5f, -0.4f);
			AGNNECLKOCH = new Vector3(-90f, 0f, 0f);
			JFNOICCHGMO = new Vector3(-0.4f, 3.5f, -0.7f);
			IONAHCBOOIJ = new Vector3(-90f, 0f, 0f);
		}
		if (BPJFLJPKKJK == 27)
		{
			CMECDGMCMLC = "Hammer";
			NONJIHAJAKC = CMECDGMCMLC;
			CBBOMMJEMEF = new AudioClip[1] { CHLPMKEGJBJ.GNCEDIGEILC[1] };
			GMNHNDEEIBA = 111;
			OJNPFNEELLF = new Color(0.75f, 0.75f, 0.75f);
			NALEIJHPOHN = 0.35f;
			FBAMIOMCLKM = 2f;
			NIMHPNKOPAE = 3f;
			EIFCLCNIPKA = 0.35f;
			NJKGLFMAKNK = 0.6f;
			IKONDJPBOGP = 1;
			HNHEMLEAKOM = 150f;
			BEMKANDCFCP = 1.5f;
			KCANMKBKDEJ = 0;
			DAFHMKMKIFF = new Vector3(0f, NALEIJHPOHN + (float)PLFGKLGCOMD / 100f, 0f);
			ONNIHNBMCBD = new Vector3(0f, 0f, 0f);
			IPEFDKPLIAA = new Vector3(-0.7f, 1.5f, -0.3f);
			AGNNECLKOCH = new Vector3(-90f, 0f, 0f);
			JFNOICCHGMO = new Vector3(-0.3f, 1.5f, -0.7f);
			IONAHCBOOIJ = new Vector3(-90f, 90f, 0f);
		}
		if (BPJFLJPKKJK == 28)
		{
			CMECDGMCMLC = "Console";
			NONJIHAJAKC = CMECDGMCMLC;
			CBBOMMJEMEF = new AudioClip[1] { CHLPMKEGJBJ.IGIEDDBCEMK[1] };
			GMNHNDEEIBA = 111;
			OJNPFNEELLF = new Color(0.5f, 0.5f, 0.5f);
			NALEIJHPOHN = 0.5f;
			FBAMIOMCLKM = 3f;
			NIMHPNKOPAE = 3f;
			EIFCLCNIPKA = 0.25f;
			NJKGLFMAKNK = 0.5f;
			IKONDJPBOGP = 2;
			HNHEMLEAKOM = 100f;
			BEMKANDCFCP = 1f;
			GMKNMBGJOHO = 1;
			ALHFBJLEELL = 20;
			CHKGDFAGEBI = 200;
			KCANMKBKDEJ = 0;
			DAFHMKMKIFF = new Vector3(0f, NALEIJHPOHN + (float)PLFGKLGCOMD / 100f, 0f);
			ONNIHNBMCBD = new Vector3(-90f, 0f, 0f);
			IPEFDKPLIAA = new Vector3(-0.75f, 0f, -2.7f);
			AGNNECLKOCH = new Vector3(0f, 270f, 180f);
			JFNOICCHGMO = new Vector3(-2.6f, 0f, -1.3f);
			IONAHCBOOIJ = new Vector3(15f, 165f, 180f);
		}
		if (BPJFLJPKKJK == 29)
		{
			CMECDGMCMLC = "Briefcase";
			NONJIHAJAKC = CMECDGMCMLC;
			CBBOMMJEMEF = new AudioClip[1] { CHLPMKEGJBJ.IOJJKOEGBOM[4] };
			GMNHNDEEIBA = 111;
			OJNPFNEELLF = new Color(0.6f, 0.4f, 0.2f);
			NALEIJHPOHN = 0.4f;
			FBAMIOMCLKM = 3f;
			NIMHPNKOPAE = 5f;
			EIFCLCNIPKA = 0.2f;
			NJKGLFMAKNK = 0.5f;
			IKONDJPBOGP = 2;
			HNHEMLEAKOM = 50f;
			BEMKANDCFCP = 1f;
			KCANMKBKDEJ = 0;
			DAFHMKMKIFF = new Vector3(0f, NALEIJHPOHN + (float)PLFGKLGCOMD / 100f, 0f);
			ONNIHNBMCBD = new Vector3(90f, 0f, 180f);
			IPEFDKPLIAA = new Vector3(-0.6f, 0f, -3f);
			AGNNECLKOCH = new Vector3(180f, -90f, 180f);
			JFNOICCHGMO = new Vector3(-2.9f, 0f, -1.3f);
			IONAHCBOOIJ = new Vector3(170f, -12f, 180f);
		}
		if (BPJFLJPKKJK == 30)
		{
			CMECDGMCMLC = "Brass Knucks";
			NONJIHAJAKC = CMECDGMCMLC;
			CBBOMMJEMEF = CHLPMKEGJBJ.ODHNONGFMBD;
			GMNHNDEEIBA = 111;
			OJNPFNEELLF = new Color(0.9f, 0.8f, 0.5f);
			NALEIJHPOHN = 0.2f;
			FBAMIOMCLKM = 1f;
			NIMHPNKOPAE = 1f;
			EIFCLCNIPKA = 0.2f;
			NJKGLFMAKNK = 0.5f;
			IKONDJPBOGP = 0;
			HNHEMLEAKOM = 100f;
			BEMKANDCFCP = 2f;
			KCANMKBKDEJ = 0;
			DAFHMKMKIFF = new Vector3(0f, NALEIJHPOHN + (float)PLFGKLGCOMD / 100f, 0f);
			ONNIHNBMCBD = new Vector3(90f, 90f, 0f);
			IPEFDKPLIAA = new Vector3(-0.7f, 0f, 0.05f);
			AGNNECLKOCH = new Vector3(0f, 60f, 0f);
			JFNOICCHGMO = new Vector3(0.05f, 0f, -0.7f);
			IONAHCBOOIJ = new Vector3(0f, 210f, 0f);
		}
		if (BPJFLJPKKJK == 31)
		{
			CMECDGMCMLC = "Extinguisher";
			NONJIHAJAKC = CMECDGMCMLC;
			GMNHNDEEIBA = 101;
			OJNPFNEELLF = new Color(1f, 1f, 1f);
			CBBOMMJEMEF = new AudioClip[2]
			{
				CHLPMKEGJBJ.ACCMKDBCMOG,
				CHLPMKEGJBJ.JBLPOIALIEB[1]
			};
			NALEIJHPOHN = 0.5f;
			FBAMIOMCLKM = 2f;
			NIMHPNKOPAE = 3f;
			EIFCLCNIPKA = 0.25f;
			NJKGLFMAKNK = 0.5f;
			IKONDJPBOGP = 0;
			HNHEMLEAKOM = 100f;
			BEMKANDCFCP = 1f;
			GMKNMBGJOHO = 101;
			ALHFBJLEELL = 2;
			KCANMKBKDEJ = 0;
			DAFHMKMKIFF = new Vector3(0f, NALEIJHPOHN + (float)PLFGKLGCOMD / 100f, 0f);
			ONNIHNBMCBD = new Vector3(0f, 0f, -155f);
			IPEFDKPLIAA = new Vector3(-0.4f, 0f, -0.9f);
			AGNNECLKOCH = new Vector3(-70f, 90f, -180f);
			JFNOICCHGMO = new Vector3(-0.9f, 0f, -0.4f);
			IONAHCBOOIJ = new Vector3(-90f, 200f, -180f);
		}
		if (BPJFLJPKKJK == 32)
		{
			CMECDGMCMLC = "Trophy";
			NONJIHAJAKC = CMECDGMCMLC;
			CBBOMMJEMEF = new AudioClip[2]
			{
				CHLPMKEGJBJ.JBLPOIALIEB[1],
				CHLPMKEGJBJ.JBLPOIALIEB[2]
			};
			GMNHNDEEIBA = 111;
			OJNPFNEELLF = new Color(0.9f, 0.8f, 0.5f);
			NALEIJHPOHN = 1.2f;
			FBAMIOMCLKM = 2f;
			NIMHPNKOPAE = 2.5f;
			EIFCLCNIPKA = 0.25f;
			NJKGLFMAKNK = 0.5f;
			IKONDJPBOGP = 1;
			HNHEMLEAKOM = 100f;
			BEMKANDCFCP = 1.1f;
			CHKGDFAGEBI = 500;
			KCANMKBKDEJ = 0;
			DAFHMKMKIFF = new Vector3(0f, NALEIJHPOHN + (float)PLFGKLGCOMD / 100f, 0f);
			ONNIHNBMCBD = new Vector3(180f, 180f, -40f);
			IPEFDKPLIAA = new Vector3(-0.6f, 1.4f, -0.7f);
			AGNNECLKOCH = new Vector3(270f, 150f, 180f);
			JFNOICCHGMO = new Vector3(-0.7f, 1.3f, -0.6f);
			IONAHCBOOIJ = new Vector3(270f, 320f, 180f);
			FJBNEAKPHDH = 35;
			FOEHOAJMLFN = 35;
			BCBNIBNNDKF = 10;
		}
		if (BPJFLJPKKJK == 33)
		{
			CMECDGMCMLC = "Gun";
			NONJIHAJAKC = CMECDGMCMLC;
			CBBOMMJEMEF = new AudioClip[1] { CHLPMKEGJBJ.IGIEDDBCEMK[1] };
			GMNHNDEEIBA = 111;
			OJNPFNEELLF = new Color(0.5f, 0.5f, 0.5f);
			NALEIJHPOHN = 0.3f;
			FBAMIOMCLKM = 2f;
			NIMHPNKOPAE = 2f;
			EIFCLCNIPKA = 0.25f;
			NJKGLFMAKNK = 0.5f;
			IKONDJPBOGP = 0;
			HNHEMLEAKOM = 150f;
			BEMKANDCFCP = 1f;
			GMKNMBGJOHO = 1;
			ALHFBJLEELL = 20;
			CHKGDFAGEBI = 500;
			KCANMKBKDEJ = 0;
			DAFHMKMKIFF = new Vector3(0f, NALEIJHPOHN + (float)PLFGKLGCOMD / 100f, 0f);
			ONNIHNBMCBD = new Vector3(0f, 270f, -90f);
			IPEFDKPLIAA = new Vector3(-1.35f, 0.6f, -0.3f);
			AGNNECLKOCH = new Vector3(270f, 180f, -90f);
			JFNOICCHGMO = new Vector3(-0.3f, 0.65f, -1.35f);
			IONAHCBOOIJ = new Vector3(-90f, 180f, 180f);
			FJBNEAKPHDH = 192;
			FOEHOAJMLFN = 192;
			BCBNIBNNDKF = 5;
		}
		if (BPJFLJPKKJK == 34)
		{
			CMECDGMCMLC = "Broom";
			NONJIHAJAKC = CMECDGMCMLC;
			CBBOMMJEMEF = CHLPMKEGJBJ.EPKLAHIIPFG;
			GMNHNDEEIBA = 111;
			OJNPFNEELLF = new Color(0.6f, 0.4f, 0.2f);
			NALEIJHPOHN = 0.2f;
			FBAMIOMCLKM = 2f;
			NIMHPNKOPAE = 5f;
			EIFCLCNIPKA = 0.15f;
			NJKGLFMAKNK = 0.7f;
			IKONDJPBOGP = 1;
			HNHEMLEAKOM = 50f;
			BEMKANDCFCP = 1f;
			CHKGDFAGEBI = 50;
			KCANMKBKDEJ = 0;
			DAFHMKMKIFF = new Vector3(0f, NALEIJHPOHN + (float)PLFGKLGCOMD / 100f, 0f);
			ONNIHNBMCBD = new Vector3(-90f, 180f, 0f);
			IPEFDKPLIAA = new Vector3(-0.7f, 4f, -0.3f);
			AGNNECLKOCH = new Vector3(0f, 90f, 0f);
			JFNOICCHGMO = new Vector3(-0.3f, 1f, -0.7f);
			IONAHCBOOIJ = new Vector3(0f, 0f, 0f);
			FJBNEAKPHDH = 141;
			BCBNIBNNDKF = 1;
		}
		if (BPJFLJPKKJK == 35)
		{
			CMECDGMCMLC = "Sign";
			NONJIHAJAKC = CMECDGMCMLC;
			CBBOMMJEMEF = new AudioClip[1] { CHLPMKEGJBJ.EPKLAHIIPFG[2] };
			GMNHNDEEIBA = 111;
			OJNPFNEELLF = new Color(1f, 0.95f, 0.9f);
			NALEIJHPOHN = 0.15f;
			FBAMIOMCLKM = 3f;
			NIMHPNKOPAE = 4f;
			EIFCLCNIPKA = 0.15f;
			NJKGLFMAKNK = 0.5f;
			IKONDJPBOGP = 2;
			HNHEMLEAKOM = 25f;
			BEMKANDCFCP = 0f;
			CHKGDFAGEBI = 10;
			KCANMKBKDEJ = 0;
			DAFHMKMKIFF = new Vector3(0f, NALEIJHPOHN + (float)PLFGKLGCOMD / 100f, 0f);
			ONNIHNBMCBD = new Vector3(90f, 90f, 90f);
			IPEFDKPLIAA = new Vector3(-0.9f, 1f, -2.7f);
			AGNNECLKOCH = new Vector3(350f, 92f, 0f);
			JFNOICCHGMO = new Vector3(-2.4f, 1f, -1.4f);
			IONAHCBOOIJ = new Vector3(13f, 163f, 1f);
			FJBNEAKPHDH = 134;
			FOEHOAJMLFN = 133;
			BCBNIBNNDKF = 10;
		}
		if (BPJFLJPKKJK == 36)
		{
			CMECDGMCMLC = "Picture";
			NONJIHAJAKC = CMECDGMCMLC;
			CBBOMMJEMEF = new AudioClip[1] { CHLPMKEGJBJ.EPKLAHIIPFG[2] };
			GMNHNDEEIBA = 111;
			OJNPFNEELLF = new Color(0.8f, 0.65f, 0.5f);
			NALEIJHPOHN = 0.1f;
			FBAMIOMCLKM = 3f;
			NIMHPNKOPAE = 4f;
			EIFCLCNIPKA = 0.25f;
			NJKGLFMAKNK = 0.5f;
			IKONDJPBOGP = 2;
			HNHEMLEAKOM = 100f;
			BEMKANDCFCP = 1f;
			CHKGDFAGEBI = 200;
			KCANMKBKDEJ = -1;
			DAFHMKMKIFF = new Vector3(0f, NALEIJHPOHN + (float)PLFGKLGCOMD / 100f, 0f);
			ONNIHNBMCBD = new Vector3(180f, 90f, 0f);
			IPEFDKPLIAA = new Vector3(-0.75f, 1f, -2.7f);
			AGNNECLKOCH = new Vector3(180f, 182f, 90f);
			JFNOICCHGMO = new Vector3(-2.5f, 1f, -1.5f);
			IONAHCBOOIJ = new Vector3(180f, 75f, 100f);
			FJBNEAKPHDH = 134;
			FOEHOAJMLFN = 133;
			BCBNIBNNDKF = 5;
		}
		if (BPJFLJPKKJK == 37)
		{
			CMECDGMCMLC = "Glass Pane";
			NONJIHAJAKC = CMECDGMCMLC;
			CBBOMMJEMEF = new AudioClip[1] { CHLPMKEGJBJ.FCHAABNMIIH };
			GMNHNDEEIBA = 111;
			OJNPFNEELLF = new Color(0.8f, 0.85f, 0.9f);
			NALEIJHPOHN = 0.1f;
			FBAMIOMCLKM = 3f;
			NIMHPNKOPAE = 4f;
			EIFCLCNIPKA = 0.25f;
			NJKGLFMAKNK = 0.5f;
			IKONDJPBOGP = 2;
			HNHEMLEAKOM = 200f;
			BEMKANDCFCP = 2f;
			CHKGDFAGEBI = 100;
			KCANMKBKDEJ = -1;
			DAFHMKMKIFF = new Vector3(0f, NALEIJHPOHN + (float)PLFGKLGCOMD / 100f, 0f);
			ONNIHNBMCBD = new Vector3(180f, 90f, 0f);
			IPEFDKPLIAA = new Vector3(-0.75f, 1f, -2.7f);
			AGNNECLKOCH = new Vector3(180f, 182f, 90f);
			JFNOICCHGMO = new Vector3(-2.5f, 1f, -1.5f);
			IONAHCBOOIJ = new Vector3(180f, 75f, 100f);
		}
		if (BPJFLJPKKJK == 38)
		{
			CMECDGMCMLC = "Guitar";
			NONJIHAJAKC = CMECDGMCMLC;
			CBBOMMJEMEF = new AudioClip[2]
			{
				CHLPMKEGJBJ.LEFMLCDFKFO,
				CHLPMKEGJBJ.EPKLAHIIPFG[2]
			};
			GMNHNDEEIBA = 111;
			OJNPFNEELLF = new Color(0.6f, 0.4f, 0.2f);
			NALEIJHPOHN = 0.3f;
			FBAMIOMCLKM = 2f;
			NIMHPNKOPAE = 4f;
			EIFCLCNIPKA = 0.2f;
			NJKGLFMAKNK = 0.6f;
			IKONDJPBOGP = 1;
			HNHEMLEAKOM = 100f;
			BEMKANDCFCP = 1.1f;
			CHKGDFAGEBI = 200;
			KCANMKBKDEJ = 0;
			DAFHMKMKIFF = new Vector3(0f, NALEIJHPOHN + (float)PLFGKLGCOMD / 100f, 0f);
			ONNIHNBMCBD = new Vector3(0f, 90f, -3f);
			IPEFDKPLIAA = new Vector3(-0.65f, 4f, -0.7f);
			AGNNECLKOCH = new Vector3(180f, 90f, 90f);
			JFNOICCHGMO = new Vector3(-0.65f, 4f, -0.7f);
			IONAHCBOOIJ = new Vector3(180f, 180f, 90f);
			BCBNIBNNDKF = 10;
		}
		if (BPJFLJPKKJK == 39)
		{
			CMECDGMCMLC = "Tennis Racket";
			NONJIHAJAKC = CMECDGMCMLC;
			CBBOMMJEMEF = new AudioClip[2]
			{
				CHLPMKEGJBJ.PHHBFPOPEGN,
				CHLPMKEGJBJ.EPKLAHIIPFG[2]
			};
			GMNHNDEEIBA = 111;
			OJNPFNEELLF = new Color(0.5f, 0.6f, 0.7f);
			NALEIJHPOHN = 0.2f;
			FBAMIOMCLKM = 2f;
			NIMHPNKOPAE = 3f;
			EIFCLCNIPKA = 0.2f;
			NJKGLFMAKNK = 0.6f;
			IKONDJPBOGP = 1;
			HNHEMLEAKOM = 50f;
			BEMKANDCFCP = 1.1f;
			CHKGDFAGEBI = 100;
			KCANMKBKDEJ = 0;
			DAFHMKMKIFF = new Vector3(0f, NALEIJHPOHN + (float)PLFGKLGCOMD / 100f, 0f);
			ONNIHNBMCBD = new Vector3(90f, 0f, 0f);
			IPEFDKPLIAA = new Vector3(-0.7f, 2.8f, -0.25f);
			AGNNECLKOCH = new Vector3(0f, 0f, 0f);
			JFNOICCHGMO = new Vector3(-0.25f, 2.8f, -0.7f);
			IONAHCBOOIJ = new Vector3(0f, 90f, 0f);
		}
		if (BPJFLJPKKJK == 40)
		{
			CMECDGMCMLC = "Phone";
			NONJIHAJAKC = "Mobile Phone";
			CBBOMMJEMEF = new AudioClip[1] { CHLPMKEGJBJ.IGIEDDBCEMK[0] };
			GMNHNDEEIBA = 111;
			OJNPFNEELLF = new Color(0.4f, 0.4f, 0.4f);
			NALEIJHPOHN = 0.1f;
			FBAMIOMCLKM = 2f;
			NIMHPNKOPAE = 2f;
			EIFCLCNIPKA = 0.2f;
			NJKGLFMAKNK = 0.5f;
			IKONDJPBOGP = 0;
			HNHEMLEAKOM = 50f;
			BEMKANDCFCP = 1f;
			GMKNMBGJOHO = 1;
			ALHFBJLEELL = 20;
			CHKGDFAGEBI = 500;
			KCANMKBKDEJ = 0;
			DAFHMKMKIFF = new Vector3(0f, NALEIJHPOHN + (float)PLFGKLGCOMD / 100f, 0f);
			ONNIHNBMCBD = new Vector3(-90f, 180f, 0f);
			IPEFDKPLIAA = new Vector3(-0.7f, 0f, -0.3f);
			AGNNECLKOCH = new Vector3(0f, 180f, 0f);
			JFNOICCHGMO = new Vector3(-0.25f, 0f, -0.7f);
			IONAHCBOOIJ = new Vector3(0f, -90f, 0f);
			BCBNIBNNDKF = 10;
		}
		if (BPJFLJPKKJK == 41)
		{
			CMECDGMCMLC = "Cue";
			NONJIHAJAKC = CMECDGMCMLC;
			CBBOMMJEMEF = CHLPMKEGJBJ.EPKLAHIIPFG;
			GMNHNDEEIBA = 111;
			OJNPFNEELLF = new Color(0.6f, 0.4f, 0.2f);
			NALEIJHPOHN = 0.2f;
			FBAMIOMCLKM = 2f;
			NIMHPNKOPAE = 6.5f;
			EIFCLCNIPKA = 0.2f;
			NJKGLFMAKNK = 0.7f;
			IKONDJPBOGP = 1;
			HNHEMLEAKOM = 100f;
			BEMKANDCFCP = 1.25f;
			CHKGDFAGEBI = 200;
			KCANMKBKDEJ = 0;
			DAFHMKMKIFF = new Vector3(0f, NALEIJHPOHN + (float)PLFGKLGCOMD / 100f, 0f);
			ONNIHNBMCBD = new Vector3(0f, 90f, 90f);
			IPEFDKPLIAA = new Vector3(-0.7f, 4f, -0.2f);
			AGNNECLKOCH = new Vector3(0f, 0f, 0f);
			JFNOICCHGMO = new Vector3(-0.3f, 4f, -0.7f);
			IONAHCBOOIJ = new Vector3(0f, 0f, 0f);
			FJBNEAKPHDH = 141;
			FOEHOAJMLFN = 140;
			BCBNIBNNDKF = 10;
		}
		if (BPJFLJPKKJK == 42)
		{
			CMECDGMCMLC = "Tombstone";
			NONJIHAJAKC = CMECDGMCMLC;
			CBBOMMJEMEF = new AudioClip[1] { CHLPMKEGJBJ.GNCEDIGEILC[1] };
			GMNHNDEEIBA = 111;
			OJNPFNEELLF = new Color(0.6f, 0.6f, 0.6f);
			NALEIJHPOHN = 0.4f;
			FBAMIOMCLKM = 3f;
			NIMHPNKOPAE = 4f;
			EIFCLCNIPKA = 0.35f;
			NJKGLFMAKNK = 0.5f;
			IKONDJPBOGP = 2;
			HNHEMLEAKOM = 150f;
			BEMKANDCFCP = 1.25f;
			KCANMKBKDEJ = 0;
			DAFHMKMKIFF = new Vector3(0f, NALEIJHPOHN + (float)PLFGKLGCOMD / 100f, 0f);
			ONNIHNBMCBD = new Vector3(-90f, 0f, 90f);
			IPEFDKPLIAA = new Vector3(-0.5f, 1f, -2.75f);
			AGNNECLKOCH = new Vector3(0f, -90f, 90f);
			JFNOICCHGMO = new Vector3(-2.7f, 1f, -1.3f);
			IONAHCBOOIJ = new Vector3(-9f, -15f, -270f);
		}
		if (BPJFLJPKKJK == 43)
		{
			CMECDGMCMLC = "Cash";
			NONJIHAJAKC = CMECDGMCMLC;
			CBBOMMJEMEF = new AudioClip[1] { CHLPMKEGJBJ.CPJAPKAKGEE[3] };
			GMNHNDEEIBA = 111;
			OJNPFNEELLF = new Color(0.85f, 0.9f, 0.8f);
			NALEIJHPOHN = 0.15f;
			FBAMIOMCLKM = 2f;
			NIMHPNKOPAE = 2f;
			EIFCLCNIPKA = 0.175f;
			NJKGLFMAKNK = 0.5f;
			IKONDJPBOGP = 0;
			HNHEMLEAKOM = 25f;
			BEMKANDCFCP = 0f;
			KCANMKBKDEJ = 0;
			DAFHMKMKIFF = new Vector3(0f, NALEIJHPOHN + (float)PLFGKLGCOMD / 100f, 0f);
			ONNIHNBMCBD = new Vector3(270f, 90f, 0f);
			IPEFDKPLIAA = new Vector3(-0.7f, 0f, -0.6f);
			AGNNECLKOCH = new Vector3(0f, -90f, 90f);
			JFNOICCHGMO = new Vector3(-0.6f, 0f, -0.7f);
			IONAHCBOOIJ = new Vector3(0f, 0f, -90f);
		}
		if (BPJFLJPKKJK == 44)
		{
			CMECDGMCMLC = "Burger";
			NONJIHAJAKC = CMECDGMCMLC;
			CBBOMMJEMEF = new AudioClip[1] { CHLPMKEGJBJ.EPJLFDMCKHL };
			GMNHNDEEIBA = 111;
			OJNPFNEELLF = new Color(0.9f, 0.6f, 0.3f);
			NALEIJHPOHN = 0.15f;
			FBAMIOMCLKM = 2f;
			NIMHPNKOPAE = 2f;
			EIFCLCNIPKA = 0.2f;
			NJKGLFMAKNK = 0.5f;
			IKONDJPBOGP = 0;
			HNHEMLEAKOM = 25f;
			BEMKANDCFCP = 0f;
			CHKGDFAGEBI = 10;
			KCANMKBKDEJ = 0;
			DAFHMKMKIFF = new Vector3(0f, NALEIJHPOHN + (float)PLFGKLGCOMD / 100f, 0f);
			ONNIHNBMCBD = new Vector3(0f, 0f, 0f);
			IPEFDKPLIAA = new Vector3(-0.3f, 0f, -0.8f);
			AGNNECLKOCH = new Vector3(0f, 0f, 90f);
			JFNOICCHGMO = new Vector3(-0.8f, 0f, -0.3f);
			IONAHCBOOIJ = new Vector3(-90f, 0f, 0f);
			FJBNEAKPHDH = 167;
			FOEHOAJMLFN = 168;
			BCBNIBNNDKF = 10;
		}
		if (BPJFLJPKKJK == 45)
		{
			CMECDGMCMLC = "Pizza";
			NONJIHAJAKC = CMECDGMCMLC;
			CBBOMMJEMEF = new AudioClip[1] { CHLPMKEGJBJ.EPJLFDMCKHL };
			GMNHNDEEIBA = 111;
			OJNPFNEELLF = new Color(0.9f, 0.6f, 0.3f);
			NALEIJHPOHN = 0.1f;
			FBAMIOMCLKM = 2f;
			NIMHPNKOPAE = 2f;
			EIFCLCNIPKA = 0.2f;
			NJKGLFMAKNK = 0.5f;
			IKONDJPBOGP = 0;
			HNHEMLEAKOM = 25f;
			BEMKANDCFCP = 0f;
			CHKGDFAGEBI = 10;
			KCANMKBKDEJ = 0;
			DAFHMKMKIFF = new Vector3(0f, NALEIJHPOHN + (float)PLFGKLGCOMD / 100f, 0f);
			ONNIHNBMCBD = new Vector3(0f, 0f, 0f);
			IPEFDKPLIAA = new Vector3(-0.85f, 0f, -0.8f);
			AGNNECLKOCH = new Vector3(0f, 20f, 90f);
			JFNOICCHGMO = new Vector3(-0.7f, 0f, -0.85f);
			IONAHCBOOIJ = new Vector3(0f, 70f, -90f);
			FJBNEAKPHDH = 167;
			FOEHOAJMLFN = 168;
			BCBNIBNNDKF = 10;
		}
		if (BPJFLJPKKJK == 46)
		{
			CMECDGMCMLC = "Hotdog";
			NONJIHAJAKC = CMECDGMCMLC;
			CBBOMMJEMEF = new AudioClip[1] { CHLPMKEGJBJ.EPJLFDMCKHL };
			GMNHNDEEIBA = 111;
			OJNPFNEELLF = new Color(0.9f, 0.6f, 0.3f);
			NALEIJHPOHN = 0.15f;
			FBAMIOMCLKM = 2f;
			NIMHPNKOPAE = 2f;
			EIFCLCNIPKA = 0.2f;
			NJKGLFMAKNK = 0.5f;
			IKONDJPBOGP = 0;
			HNHEMLEAKOM = 25f;
			BEMKANDCFCP = 0f;
			CHKGDFAGEBI = 10;
			KCANMKBKDEJ = 0;
			DAFHMKMKIFF = new Vector3(0f, NALEIJHPOHN + (float)PLFGKLGCOMD / 100f, 0f);
			ONNIHNBMCBD = new Vector3(0f, 0f, 0f);
			IPEFDKPLIAA = new Vector3(-0.65f, 0f, -0.7f);
			AGNNECLKOCH = new Vector3(0f, 0f, 90f);
			JFNOICCHGMO = new Vector3(-0.7f, 0f, -0.65f);
			IONAHCBOOIJ = new Vector3(0f, -90f, 90f);
			FJBNEAKPHDH = 167;
			FOEHOAJMLFN = 168;
			BCBNIBNNDKF = 10;
		}
		if (BPJFLJPKKJK == 47)
		{
			CMECDGMCMLC = "Apple";
			NONJIHAJAKC = CMECDGMCMLC;
			CBBOMMJEMEF = new AudioClip[1] { CHLPMKEGJBJ.EPJLFDMCKHL };
			GMNHNDEEIBA = 101;
			OJNPFNEELLF = new Color(0.8f, 0.85f, 0.75f);
			NALEIJHPOHN = 0.3f;
			FBAMIOMCLKM = 2f;
			NIMHPNKOPAE = 2f;
			EIFCLCNIPKA = 0.2f;
			NJKGLFMAKNK = 0.5f;
			IKONDJPBOGP = 0;
			HNHEMLEAKOM = 25f;
			BEMKANDCFCP = 0f;
			CHKGDFAGEBI = 5;
			KCANMKBKDEJ = 0;
			DAFHMKMKIFF = new Vector3(0f, NALEIJHPOHN + (float)PLFGKLGCOMD / 100f, 0f);
			ONNIHNBMCBD = new Vector3(0f, 0f, 0f);
			IPEFDKPLIAA = new Vector3(-0.7f, 0f, -0.7f);
			AGNNECLKOCH = new Vector3(0f, 150f, 0f);
			JFNOICCHGMO = new Vector3(-0.7f, 0f, -0.7f);
			IONAHCBOOIJ = new Vector3(0f, 225f, 0f);
			FJBNEAKPHDH = 167;
			FOEHOAJMLFN = 168;
			BCBNIBNNDKF = 10;
		}
		if (BPJFLJPKKJK == 48)
		{
			CMECDGMCMLC = "Orange";
			NONJIHAJAKC = CMECDGMCMLC;
			CBBOMMJEMEF = new AudioClip[1] { CHLPMKEGJBJ.EPJLFDMCKHL };
			GMNHNDEEIBA = 101;
			OJNPFNEELLF = new Color(1.2f, 0.8f, 0.1f);
			NALEIJHPOHN = 0.4f;
			FBAMIOMCLKM = 2f;
			NIMHPNKOPAE = 2f;
			EIFCLCNIPKA = 0.2f;
			NJKGLFMAKNK = 0.5f;
			LHNPOFPOGDJ = 1;
			IKONDJPBOGP = 0;
			HNHEMLEAKOM = 25f;
			BEMKANDCFCP = 0f;
			CHKGDFAGEBI = 5;
			KCANMKBKDEJ = 0;
			DAFHMKMKIFF = new Vector3(0f, NALEIJHPOHN + (float)PLFGKLGCOMD / 100f, 0f);
			ONNIHNBMCBD = new Vector3(0f, 0f, 0f);
			IPEFDKPLIAA = new Vector3(-0.7f, 0f, -0.7f);
			AGNNECLKOCH = new Vector3(0f, 150f, 0f);
			JFNOICCHGMO = new Vector3(-0.7f, 0f, -0.7f);
			IONAHCBOOIJ = new Vector3(0f, 225f, 0f);
			FJBNEAKPHDH = 167;
			FOEHOAJMLFN = 168;
			BCBNIBNNDKF = 10;
		}
		if (BPJFLJPKKJK == 49)
		{
			CMECDGMCMLC = "Banana";
			NONJIHAJAKC = CMECDGMCMLC;
			CBBOMMJEMEF = new AudioClip[1] { CHLPMKEGJBJ.EPJLFDMCKHL };
			GMNHNDEEIBA = 111;
			OJNPFNEELLF = new Color(1.1f, 0.95f, 0.6f);
			NALEIJHPOHN = 0.1f;
			FBAMIOMCLKM = 2f;
			NIMHPNKOPAE = 2f;
			EIFCLCNIPKA = 0.2f;
			NJKGLFMAKNK = 0.5f;
			IKONDJPBOGP = 0;
			HNHEMLEAKOM = 25f;
			BEMKANDCFCP = 0f;
			CHKGDFAGEBI = 5;
			KCANMKBKDEJ = 0;
			DAFHMKMKIFF = new Vector3(0.1f, NALEIJHPOHN + (float)PLFGKLGCOMD / 100f, 0f);
			ONNIHNBMCBD = new Vector3(0f, 0f, 180f);
			IPEFDKPLIAA = new Vector3(-0.6f, 0f, -0.4f);
			AGNNECLKOCH = new Vector3(-90f, 130f, 0f);
			JFNOICCHGMO = new Vector3(-0.4f, 0f, -0.6f);
			IONAHCBOOIJ = new Vector3(-90f, 130f, 0f);
			FJBNEAKPHDH = 167;
			FOEHOAJMLFN = 168;
			BCBNIBNNDKF = 10;
		}
		if (BPJFLJPKKJK == 50)
		{
			CMECDGMCMLC = "Crutch";
			NONJIHAJAKC = CMECDGMCMLC;
			CBBOMMJEMEF = new AudioClip[1] { CHLPMKEGJBJ.JBLPOIALIEB[4] };
			GMNHNDEEIBA = 111;
			OJNPFNEELLF = new Color(0.75f, 0.75f, 0.75f);
			NALEIJHPOHN = 0.4f;
			FBAMIOMCLKM = 1f;
			NIMHPNKOPAE = 5f;
			EIFCLCNIPKA = 0.15f;
			NJKGLFMAKNK = 0.6f;
			IKONDJPBOGP = 1;
			HNHEMLEAKOM = 125f;
			BEMKANDCFCP = 1.25f;
			CHKGDFAGEBI = 50;
			KCANMKBKDEJ = 0;
			DAFHMKMKIFF = new Vector3(0f, NALEIJHPOHN + (float)PLFGKLGCOMD / 100f, 0f);
			ONNIHNBMCBD = new Vector3(-94f, 180f, 0f);
			IPEFDKPLIAA = new Vector3(-2.6f, -1f, -0.3f);
			AGNNECLKOCH = new Vector3(0f, 0f, 100f);
			JFNOICCHGMO = new Vector3(-0.3f, -1f, -2.6f);
			IONAHCBOOIJ = new Vector3(180f, 90f, -80f);
		}
		if (BPJFLJPKKJK == 51)
		{
			CMECDGMCMLC = "Backpack";
			NONJIHAJAKC = CMECDGMCMLC;
			CBBOMMJEMEF = new AudioClip[1] { CHLPMKEGJBJ.OECAJKLOMIC };
			GMNHNDEEIBA = 111;
			OJNPFNEELLF = new Color(0.45f, 0.5f, 0.55f);
			NALEIJHPOHN = 1.5f;
			FBAMIOMCLKM = 3f;
			NIMHPNKOPAE = 4f;
			EIFCLCNIPKA = 0.3f;
			NJKGLFMAKNK = 0.5f;
			IKONDJPBOGP = 2;
			HNHEMLEAKOM = 50f;
			BEMKANDCFCP = 0f;
			CHKGDFAGEBI = 100;
			KCANMKBKDEJ = 3;
			DAFHMKMKIFF = new Vector3(0f, NALEIJHPOHN + (float)PLFGKLGCOMD / 100f, 0f);
			ONNIHNBMCBD = new Vector3(0f, -90f, -75f);
			IPEFDKPLIAA = new Vector3(-1f, 0.2f, -2.6f);
			AGNNECLKOCH = new Vector3(30f, 0f, 10f);
			JFNOICCHGMO = new Vector3(-2.3f, 0.2f, -1.3f);
			IONAHCBOOIJ = new Vector3(-30f, -130f, 40f);
			BCBNIBNNDKF = 10;
		}
		if (BPJFLJPKKJK == 52)
		{
			CMECDGMCMLC = "Shovel";
			NONJIHAJAKC = CMECDGMCMLC;
			CBBOMMJEMEF = new AudioClip[1] { CHLPMKEGJBJ.GNCEDIGEILC[1] };
			GMNHNDEEIBA = 111;
			OJNPFNEELLF = new Color(0.6f, 0.6f, 0.6f);
			NALEIJHPOHN = 0.5f;
			FBAMIOMCLKM = 2f;
			NIMHPNKOPAE = 5f;
			EIFCLCNIPKA = 0.35f;
			NJKGLFMAKNK = 0.6f;
			IKONDJPBOGP = 1;
			HNHEMLEAKOM = 150f;
			BEMKANDCFCP = 1.5f;
			KCANMKBKDEJ = 0;
			DAFHMKMKIFF = new Vector3(0f, NALEIJHPOHN + (float)PLFGKLGCOMD / 100f, 0f);
			ONNIHNBMCBD = new Vector3(90f, 0f, 0f);
			IPEFDKPLIAA = new Vector3(-0.7f, 4f, -0.3f);
			AGNNECLKOCH = new Vector3(0f, 270f, 0f);
			JFNOICCHGMO = new Vector3(-0.3f, 2f, -0.7f);
			IONAHCBOOIJ = new Vector3(0f, 180f, 0f);
			FJBNEAKPHDH = 141;
			BCBNIBNNDKF = 1;
		}
		if (BPJFLJPKKJK == 53)
		{
			CMECDGMCMLC = "Book";
			NONJIHAJAKC = CMECDGMCMLC;
			CBBOMMJEMEF = new AudioClip[1] { CHLPMKEGJBJ.CPJAPKAKGEE[3] };
			GMNHNDEEIBA = 111;
			OJNPFNEELLF = new Color(0.8f, 0.7f, 0.6f);
			NALEIJHPOHN = 0.35f;
			FBAMIOMCLKM = 2f;
			NIMHPNKOPAE = 2f;
			EIFCLCNIPKA = 0.25f;
			NJKGLFMAKNK = 0.5f;
			IKONDJPBOGP = 0;
			HNHEMLEAKOM = 50f;
			BEMKANDCFCP = 1f;
			CHKGDFAGEBI = 15;
			KCANMKBKDEJ = 1;
			DAFHMKMKIFF = new Vector3(0f, NALEIJHPOHN + (float)PLFGKLGCOMD / 100f, 0f);
			ONNIHNBMCBD = new Vector3(180f, 180f, 0f);
			IPEFDKPLIAA = new Vector3(-0.7f, 0f, -1f);
			AGNNECLKOCH = new Vector3(-90f, 0f, -90f);
			JFNOICCHGMO = new Vector3(-1f, 0f, -0.7f);
			IONAHCBOOIJ = new Vector3(-90f, 0f, 0f);
			FJBNEAKPHDH = 182;
			FOEHOAJMLFN = 181;
			BCBNIBNNDKF = 10;
		}
		if (BPJFLJPKKJK == 54)
		{
			CMECDGMCMLC = "Magazine";
			NONJIHAJAKC = CMECDGMCMLC;
			CBBOMMJEMEF = new AudioClip[1] { CHLPMKEGJBJ.CPJAPKAKGEE[3] };
			GMNHNDEEIBA = 111;
			OJNPFNEELLF = new Color(0.6f, 0.5f, 0.4f);
			NALEIJHPOHN = 0.25f;
			FBAMIOMCLKM = 3f;
			NIMHPNKOPAE = 3f;
			EIFCLCNIPKA = 0.15f;
			NJKGLFMAKNK = 0.5f;
			IKONDJPBOGP = 0;
			HNHEMLEAKOM = 25f;
			BEMKANDCFCP = 1f;
			CHKGDFAGEBI = 10;
			KCANMKBKDEJ = 1;
			DAFHMKMKIFF = new Vector3(0f, NALEIJHPOHN + (float)PLFGKLGCOMD / 100f, 0f);
			ONNIHNBMCBD = new Vector3(180f, 180f, 0f);
			IPEFDKPLIAA = new Vector3(-0.7f, 0f, -1.2f);
			AGNNECLKOCH = new Vector3(-90f, 0f, -90f);
			JFNOICCHGMO = new Vector3(-1.2f, 0f, -0.7f);
			IONAHCBOOIJ = new Vector3(-90f, 0f, 0f);
			FJBNEAKPHDH = 182;
			FOEHOAJMLFN = 181;
			BCBNIBNNDKF = 10;
		}
		if (BPJFLJPKKJK == 55)
		{
			CMECDGMCMLC = "Tablet";
			NONJIHAJAKC = "iPad";
			CBBOMMJEMEF = new AudioClip[1] { CHLPMKEGJBJ.IGIEDDBCEMK[1] };
			GMNHNDEEIBA = 111;
			OJNPFNEELLF = new Color(0.4f, 0.4f, 0.4f);
			NALEIJHPOHN = 0.1f;
			FBAMIOMCLKM = 3f;
			NIMHPNKOPAE = 3f;
			EIFCLCNIPKA = 0.25f;
			NJKGLFMAKNK = 0.5f;
			IKONDJPBOGP = 0;
			HNHEMLEAKOM = 50f;
			BEMKANDCFCP = 1f;
			GMKNMBGJOHO = 1;
			ALHFBJLEELL = 20;
			CHKGDFAGEBI = 1000;
			KCANMKBKDEJ = 0;
			DAFHMKMKIFF = new Vector3(0f, NALEIJHPOHN + (float)PLFGKLGCOMD / 100f, 0f);
			ONNIHNBMCBD = new Vector3(-90f, 180f, 0f);
			IPEFDKPLIAA = new Vector3(-0.7f, 0.3f, -1.3f);
			AGNNECLKOCH = new Vector3(0f, 90f, 0f);
			JFNOICCHGMO = new Vector3(-1.3f, 0.3f, -0.7f);
			IONAHCBOOIJ = new Vector3(0f, 0f, 0f);
			FJBNEAKPHDH = 184;
			FOEHOAJMLFN = 183;
			BCBNIBNNDKF = 10;
		}
		if (BPJFLJPKKJK == 56)
		{
			CMECDGMCMLC = "Thumbtacks";
			NONJIHAJAKC = "Bag";
			CBBOMMJEMEF = new AudioClip[1] { CHLPMKEGJBJ.PDEJLPLDDPO };
			GMNHNDEEIBA = 111;
			OJNPFNEELLF = new Color(0.9f, 0.8f, 0.5f);
			NALEIJHPOHN = 0.25f;
			FBAMIOMCLKM = 2f;
			NIMHPNKOPAE = 2f;
			EIFCLCNIPKA = 0.3f;
			NJKGLFMAKNK = 0.5f;
			IKONDJPBOGP = 0;
			HNHEMLEAKOM = 100f;
			BEMKANDCFCP = 0f;
			CHKGDFAGEBI = 50;
			KCANMKBKDEJ = 1;
			DAFHMKMKIFF = new Vector3(0f, NALEIJHPOHN + (float)PLFGKLGCOMD / 100f, 0.5f);
			ONNIHNBMCBD = new Vector3(0f, 0f, 0f);
			IPEFDKPLIAA = new Vector3(-0.75f, 0.9f, -0.5f);
			AGNNECLKOCH = new Vector3(-120f, -190f, 0f);
			JFNOICCHGMO = new Vector3(-0.7f, 0.75f, -0.7f);
			IONAHCBOOIJ = new Vector3(-65f, 100f, 0f);
		}
		if (BPJFLJPKKJK == 57)
		{
			CMECDGMCMLC = "Football";
			NONJIHAJAKC = CMECDGMCMLC;
			CBBOMMJEMEF = new AudioClip[2]
			{
				CHLPMKEGJBJ.PKJCEOOHMAI[1],
				CHLPMKEGJBJ.PKJCEOOHMAI[2]
			};
			GMNHNDEEIBA = 111;
			OJNPFNEELLF = new Color(0.85f, 0.8f, 0.75f);
			NALEIJHPOHN = 1.25f;
			FBAMIOMCLKM = 2f;
			NIMHPNKOPAE = FBAMIOMCLKM;
			EIFCLCNIPKA = 0.15f;
			NJKGLFMAKNK = 0.75f;
			LHNPOFPOGDJ = 1;
			IKONDJPBOGP = 0;
			HNHEMLEAKOM = 25f;
			BEMKANDCFCP = 0f;
			CHKGDFAGEBI = 20;
			KCANMKBKDEJ = 0;
			DAFHMKMKIFF = new Vector3(0f, NALEIJHPOHN + (float)PLFGKLGCOMD / 100f, 0f);
			ONNIHNBMCBD = new Vector3(0f, 0f, 0f);
			IPEFDKPLIAA = new Vector3(-0.7f, 0f, 0f - NALEIJHPOHN);
			AGNNECLKOCH = new Vector3(0f, 0f, 0f);
			JFNOICCHGMO = new Vector3(0f - (NALEIJHPOHN + 0.05f), 0f, -0.7f);
			IONAHCBOOIJ = new Vector3(0f, 0f, 0f);
		}
		if (BPJFLJPKKJK == 58)
		{
			CMECDGMCMLC = "Basketball";
			NONJIHAJAKC = CMECDGMCMLC;
			CBBOMMJEMEF = new AudioClip[2]
			{
				CHLPMKEGJBJ.PKJCEOOHMAI[1],
				CHLPMKEGJBJ.PKJCEOOHMAI[2]
			};
			GMNHNDEEIBA = 111;
			OJNPFNEELLF = new Color(0.65f, 0.5f, 0.25f);
			NALEIJHPOHN = 1.4f;
			FBAMIOMCLKM = 2.2f;
			NIMHPNKOPAE = FBAMIOMCLKM;
			EIFCLCNIPKA = 0.15f;
			NJKGLFMAKNK = 0.75f;
			LHNPOFPOGDJ = 1;
			IKONDJPBOGP = 0;
			HNHEMLEAKOM = 25f;
			BEMKANDCFCP = 0f;
			CHKGDFAGEBI = 20;
			KCANMKBKDEJ = 0;
			DAFHMKMKIFF = new Vector3(0f, NALEIJHPOHN + (float)PLFGKLGCOMD / 100f, 0f);
			ONNIHNBMCBD = new Vector3(0f, 0f, 0f);
			IPEFDKPLIAA = new Vector3(-0.7f, 0f, 0f - NALEIJHPOHN);
			AGNNECLKOCH = new Vector3(0f, 0f, 0f);
			JFNOICCHGMO = new Vector3(0f - (NALEIJHPOHN + 0.05f), 0f, -0.7f);
			IONAHCBOOIJ = new Vector3(0f, 0f, 0f);
		}
		if (BPJFLJPKKJK == 59)
		{
			CMECDGMCMLC = "American Football";
			NONJIHAJAKC = CMECDGMCMLC;
			CBBOMMJEMEF = new AudioClip[2]
			{
				CHLPMKEGJBJ.PKJCEOOHMAI[1],
				CHLPMKEGJBJ.PKJCEOOHMAI[2]
			};
			GMNHNDEEIBA = 111;
			OJNPFNEELLF = new Color(0.6f, 0.5f, 0.3f);
			NALEIJHPOHN = 1.1f;
			FBAMIOMCLKM = 2f;
			NIMHPNKOPAE = FBAMIOMCLKM;
			EIFCLCNIPKA = 0.15f;
			NJKGLFMAKNK = 0.75f;
			LHNPOFPOGDJ = -1;
			IKONDJPBOGP = 0;
			HNHEMLEAKOM = 25f;
			BEMKANDCFCP = 1f;
			CHKGDFAGEBI = 20;
			KCANMKBKDEJ = 0;
			DAFHMKMKIFF = new Vector3(0f, NALEIJHPOHN + (float)PLFGKLGCOMD / 100f, 0f);
			ONNIHNBMCBD = new Vector3(0f, 0f, 0f);
			IPEFDKPLIAA = new Vector3(-0.7f, 0f, 0f - NALEIJHPOHN);
			AGNNECLKOCH = new Vector3(-90f, 100f, 0f);
			JFNOICCHGMO = new Vector3(0f - NALEIJHPOHN, 0f, -0.7f);
			IONAHCBOOIJ = new Vector3(-90f, -15f, 0f);
		}
		if (BPJFLJPKKJK == 60)
		{
			CMECDGMCMLC = "Baseball";
			NONJIHAJAKC = CMECDGMCMLC;
			CBBOMMJEMEF = new AudioClip[3]
			{
				CHLPMKEGJBJ.ECIOBFDMNBB[0],
				CHLPMKEGJBJ.IOJJKOEGBOM[0],
				CHLPMKEGJBJ.IOJJKOEGBOM[1]
			};
			GMNHNDEEIBA = 111;
			OJNPFNEELLF = new Color(0.9f, 0.85f, 0.8f);
			NALEIJHPOHN = 0.4f;
			FBAMIOMCLKM = 1f;
			NIMHPNKOPAE = FBAMIOMCLKM;
			EIFCLCNIPKA = 0.15f;
			NJKGLFMAKNK = 0.5f;
			LHNPOFPOGDJ = 1;
			IKONDJPBOGP = 0;
			HNHEMLEAKOM = 50f;
			BEMKANDCFCP = 1f;
			CHKGDFAGEBI = 20;
			KCANMKBKDEJ = 0;
			DAFHMKMKIFF = new Vector3(0f, NALEIJHPOHN + (float)PLFGKLGCOMD / 100f, 0f);
			ONNIHNBMCBD = new Vector3(0f, 0f, 0f);
			IPEFDKPLIAA = new Vector3(-0.7f, 0f, -0.55f);
			AGNNECLKOCH = new Vector3(0f, 0f, 0f);
			JFNOICCHGMO = new Vector3(-0.55f, 0f, -0.7f);
			IONAHCBOOIJ = new Vector3(0f, 0f, 0f);
		}
		if (BPJFLJPKKJK == 61)
		{
			CMECDGMCMLC = "Tennis Ball";
			NONJIHAJAKC = CMECDGMCMLC;
			CBBOMMJEMEF = new AudioClip[2]
			{
				CHLPMKEGJBJ.PKJCEOOHMAI[1],
				CHLPMKEGJBJ.PKJCEOOHMAI[2]
			};
			GMNHNDEEIBA = 111;
			OJNPFNEELLF = new Color(0.65f, 0.7f, 0.6f);
			NALEIJHPOHN = 0.4f;
			FBAMIOMCLKM = 1f;
			NIMHPNKOPAE = FBAMIOMCLKM;
			EIFCLCNIPKA = 0.15f;
			NJKGLFMAKNK = 0.8f;
			LHNPOFPOGDJ = 1;
			IKONDJPBOGP = 0;
			HNHEMLEAKOM = 25f;
			BEMKANDCFCP = 0f;
			CHKGDFAGEBI = 20;
			KCANMKBKDEJ = 0;
			DAFHMKMKIFF = new Vector3(0f, NALEIJHPOHN + (float)PLFGKLGCOMD / 100f, 0f);
			ONNIHNBMCBD = new Vector3(0f, 0f, 0f);
			IPEFDKPLIAA = new Vector3(-0.7f, 0f, -0.55f);
			AGNNECLKOCH = new Vector3(0f, 0f, 0f);
			JFNOICCHGMO = new Vector3(-0.55f, 0f, -0.7f);
			IONAHCBOOIJ = new Vector3(0f, 0f, 0f);
		}
		if (BPJFLJPKKJK == 62)
		{
			CMECDGMCMLC = "Beach Ball";
			NONJIHAJAKC = CMECDGMCMLC;
			CBBOMMJEMEF = new AudioClip[2]
			{
				CHLPMKEGJBJ.PKJCEOOHMAI[1],
				CHLPMKEGJBJ.PKJCEOOHMAI[2]
			};
			GMNHNDEEIBA = 111;
			OJNPFNEELLF = new Color(0.9f, 0.85f, 0.7f);
			NALEIJHPOHN = 1.4f;
			FBAMIOMCLKM = 2.2f;
			NIMHPNKOPAE = FBAMIOMCLKM;
			EIFCLCNIPKA = 0.1f;
			NJKGLFMAKNK = 0.9f;
			LHNPOFPOGDJ = 1;
			IKONDJPBOGP = 0;
			HNHEMLEAKOM = 10f;
			BEMKANDCFCP = 0f;
			CHKGDFAGEBI = 10;
			KCANMKBKDEJ = 0;
			DAFHMKMKIFF = new Vector3(0f, NALEIJHPOHN + (float)PLFGKLGCOMD / 100f, 0f);
			ONNIHNBMCBD = new Vector3(0f, 0f, 0f);
			IPEFDKPLIAA = new Vector3(-0.7f, 0f, 0f - NALEIJHPOHN);
			AGNNECLKOCH = new Vector3(0f, 0f, 0f);
			JFNOICCHGMO = new Vector3(0f - (NALEIJHPOHN + 0.05f), 0f, -0.7f);
			IONAHCBOOIJ = new Vector3(0f, 0f, 0f);
		}
		if (BPJFLJPKKJK == 63)
		{
			CMECDGMCMLC = "Tyre";
			NONJIHAJAKC = CMECDGMCMLC;
			CBBOMMJEMEF = new AudioClip[1] { CHLPMKEGJBJ.JMBMELDCIDA[1] };
			GMNHNDEEIBA = 111;
			OJNPFNEELLF = new Color(0.25f, 0.25f, 0.25f);
			NALEIJHPOHN = 0.5f;
			FBAMIOMCLKM = 3f;
			NIMHPNKOPAE = 3f;
			EIFCLCNIPKA = 0.3f;
			NJKGLFMAKNK = 0.5f;
			IKONDJPBOGP = 2;
			HNHEMLEAKOM = 100f;
			BEMKANDCFCP = 1.1f;
			CHKGDFAGEBI = 100;
			KCANMKBKDEJ = 0;
			DAFHMKMKIFF = new Vector3(0f, NALEIJHPOHN + (float)PLFGKLGCOMD / 100f, 0f);
			ONNIHNBMCBD = new Vector3(0f, 0f, 90f);
			IPEFDKPLIAA = new Vector3(-0.4f, 0f, -2.7f);
			AGNNECLKOCH = new Vector3(0f, 180f, 0f);
			JFNOICCHGMO = new Vector3(-2.6f, 0f, -0.9f);
			IONAHCBOOIJ = new Vector3(0f, 73f, -5f);
		}
		if (BPJFLJPKKJK == 64)
		{
			CMECDGMCMLC = "Large Gift";
			NONJIHAJAKC = "Gift_Large";
			CBBOMMJEMEF = new AudioClip[1] { CHLPMKEGJBJ.EPKLAHIIPFG[2] };
			GMNHNDEEIBA = 111;
			OJNPFNEELLF = new Color(1f, 0.9f, 0.5f);
			NALEIJHPOHN = 1f;
			FBAMIOMCLKM = 3f;
			NIMHPNKOPAE = 3f;
			EIFCLCNIPKA = 0.3f;
			NJKGLFMAKNK = 0.5f;
			IKONDJPBOGP = 2;
			HNHEMLEAKOM = 100f;
			BEMKANDCFCP = 1.1f;
			CHKGDFAGEBI = 100;
			GMKNMBGJOHO = 1;
			ALHFBJLEELL = 20;
			KCANMKBKDEJ = 0;
			DAFHMKMKIFF = new Vector3(0f, NALEIJHPOHN + (float)PLFGKLGCOMD / 100f, 0f);
			ONNIHNBMCBD = new Vector3(-90f, 0f, 0f);
			IPEFDKPLIAA = new Vector3(-0.7f, 0f, -2.7f);
			AGNNECLKOCH = new Vector3(-90f, 0f, -90f);
			JFNOICCHGMO = new Vector3(-2.6f, 0f, -1.2f);
			IONAHCBOOIJ = new Vector3(-105f, -15f, 0f);
			BCBNIBNNDKF = 1;
		}
		if (BPJFLJPKKJK == 65)
		{
			CMECDGMCMLC = "Gift";
			NONJIHAJAKC = CMECDGMCMLC;
			CBBOMMJEMEF = new AudioClip[1] { CHLPMKEGJBJ.EPKLAHIIPFG[2] };
			GMNHNDEEIBA = 111;
			OJNPFNEELLF = new Color(0.9f, 0.85f, 0.8f);
			NALEIJHPOHN = 0.4f * JNLAJNFCDHA;
			FBAMIOMCLKM = 1f + JNLAJNFCDHA;
			NIMHPNKOPAE = 1f + JNLAJNFCDHA;
			EIFCLCNIPKA = 0.2f;
			NJKGLFMAKNK = 0.5f;
			IKONDJPBOGP = 0;
			HNHEMLEAKOM = 50f;
			BEMKANDCFCP = 1f;
			CHKGDFAGEBI = 50;
			GMKNMBGJOHO = 1;
			ALHFBJLEELL = 20;
			KCANMKBKDEJ = 0;
			DAFHMKMKIFF = new Vector3(0f, NALEIJHPOHN + (float)PLFGKLGCOMD / 100f, 0f);
			ONNIHNBMCBD = new Vector3(-90f, 0f, 0f);
			IPEFDKPLIAA = new Vector3(0f - 0.7f / JNLAJNFCDHA, 0f, -1.2f);
			AGNNECLKOCH = new Vector3(-90f, 45f, -90f);
			JFNOICCHGMO = new Vector3(-1.2f, 0f, 0f - 0.8f / JNLAJNFCDHA);
			IONAHCBOOIJ = new Vector3(-90f, -45f, 0f);
			BCBNIBNNDKF = 1;
		}
		if (BPJFLJPKKJK == 66)
		{
			CMECDGMCMLC = "Chainsaw";
			NONJIHAJAKC = CMECDGMCMLC;
			CBBOMMJEMEF = new AudioClip[1] { CHLPMKEGJBJ.IGIEDDBCEMK[1] };
			GMNHNDEEIBA = 111;
			OJNPFNEELLF = new Color(0.75f, 0.75f, 0.75f);
			NALEIJHPOHN = 1f;
			FBAMIOMCLKM = 3f;
			NIMHPNKOPAE = 4f;
			EIFCLCNIPKA = 0.35f;
			NJKGLFMAKNK = 0.5f;
			IKONDJPBOGP = 1;
			HNHEMLEAKOM = 150f;
			BEMKANDCFCP = 4f;
			GMKNMBGJOHO = 1;
			ALHFBJLEELL = 100;
			CHKGDFAGEBI = 100;
			KCANMKBKDEJ = 0;
			DAFHMKMKIFF = new Vector3(0f, NALEIJHPOHN + (float)PLFGKLGCOMD / 100f, 0f);
			ONNIHNBMCBD = new Vector3(-90f, 0f, 0f);
			IPEFDKPLIAA = new Vector3(-3.15f, 2.5f, -0.57f);
			AGNNECLKOCH = new Vector3(-135f, -90f, 0f);
			JFNOICCHGMO = new Vector3(-0.1f, 2.95f, -2.5f);
			IONAHCBOOIJ = new Vector3(-145f, 180f, 0f);
		}
		if (BPJFLJPKKJK == 67)
		{
			CMECDGMCMLC = "Handcuffs";
			NONJIHAJAKC = CMECDGMCMLC;
			CBBOMMJEMEF = CHLPMKEGJBJ.GECGKPDCCCG;
			GMNHNDEEIBA = 111;
			OJNPFNEELLF = new Color(0.7f, 0.7f, 0.7f);
			NALEIJHPOHN = 0.2f;
			FBAMIOMCLKM = 1f;
			NIMHPNKOPAE = 1f;
			EIFCLCNIPKA = 0.2f;
			NJKGLFMAKNK = 0.5f;
			IKONDJPBOGP = 0;
			HNHEMLEAKOM = 100f;
			BEMKANDCFCP = 1f;
			CHKGDFAGEBI = 10;
			KCANMKBKDEJ = 0;
			DAFHMKMKIFF = new Vector3(0f, NALEIJHPOHN + (float)PLFGKLGCOMD / 100f, 0f);
			ONNIHNBMCBD = new Vector3(-90f, 0f, 0f);
			IPEFDKPLIAA = new Vector3(-1f, 0f, -0.3f);
			AGNNECLKOCH = new Vector3(0f, 0f, -90f);
			JFNOICCHGMO = new Vector3(-0.3f, 0f, -1f);
			IONAHCBOOIJ = new Vector3(0f, 90f, 90f);
		}
		if (BPJFLJPKKJK == 68)
		{
			CMECDGMCMLC = "Rubber Chicken";
			NONJIHAJAKC = CMECDGMCMLC;
			CBBOMMJEMEF = new AudioClip[3]
			{
				CHLPMKEGJBJ.EPJLFDMCKHL,
				CHLPMKEGJBJ.PKJCEOOHMAI[1],
				CHLPMKEGJBJ.PKJCEOOHMAI[2]
			};
			GMNHNDEEIBA = 111;
			OJNPFNEELLF = new Color(1f, 0.8f, 0.2f);
			NALEIJHPOHN = 0.25f;
			FBAMIOMCLKM = 2f;
			NIMHPNKOPAE = 2f;
			EIFCLCNIPKA = 0.15f;
			NJKGLFMAKNK = 0.5f;
			IKONDJPBOGP = 0;
			HNHEMLEAKOM = 25f;
			BEMKANDCFCP = 0f;
			CHKGDFAGEBI = 10;
			KCANMKBKDEJ = 0;
			DAFHMKMKIFF = new Vector3(0f, NALEIJHPOHN + (float)PLFGKLGCOMD / 100f, 0f);
			ONNIHNBMCBD = new Vector3(0f, -90f, 90f);
			IPEFDKPLIAA = new Vector3(-0.6f, -1.1f, -0.4f);
			AGNNECLKOCH = new Vector3(-90f, 0f, 90f);
			JFNOICCHGMO = new Vector3(-0.5f, -1.1f, -0.6f);
			IONAHCBOOIJ = new Vector3(-90f, -90f, 90f);
		}
		if (BPJFLJPKKJK == 69)
		{
			CMECDGMCMLC = "Pillow";
			NONJIHAJAKC = CMECDGMCMLC;
			CBBOMMJEMEF = new AudioClip[1] { CHLPMKEGJBJ.IOJJKOEGBOM[0] };
			GMNHNDEEIBA = 111;
			OJNPFNEELLF = new Color(1f, 0.9f, 0.8f);
			NALEIJHPOHN = 0.6f;
			FBAMIOMCLKM = 3f;
			NIMHPNKOPAE = 3f;
			EIFCLCNIPKA = 0.1f;
			NJKGLFMAKNK = 0.5f;
			IKONDJPBOGP = 2;
			HNHEMLEAKOM = 0f;
			BEMKANDCFCP = 0f;
			CHKGDFAGEBI = 10;
			KCANMKBKDEJ = 0;
			DAFHMKMKIFF = new Vector3(-0.2f, 0.1f + (NALEIJHPOHN + (float)PLFGKLGCOMD / 100f), 0f);
			ONNIHNBMCBD = new Vector3(-65f, -90f, 0f);
			IPEFDKPLIAA = new Vector3(-0.8f, 0f, -2.5f);
			AGNNECLKOCH = new Vector3(-175f, 110f, -90f);
			JFNOICCHGMO = new Vector3(-2.65f, 0f, -1.3f);
			IONAHCBOOIJ = new Vector3(15f, 180f, 90f);
		}
		if (BPJFLJPKKJK == 70)
		{
			CMECDGMCMLC = "Cigarette";
			NONJIHAJAKC = CMECDGMCMLC;
			CBBOMMJEMEF = new AudioClip[1] { CHLPMKEGJBJ.CPJAPKAKGEE[3] };
			GMNHNDEEIBA = 111;
			OJNPFNEELLF = new Color(1f, 0.9f, 0.8f);
			NALEIJHPOHN = 0.1f;
			FBAMIOMCLKM = 1f;
			NIMHPNKOPAE = 1f;
			EIFCLCNIPKA = 0.15f;
			NJKGLFMAKNK = 0.5f;
			IKONDJPBOGP = 0;
			HNHEMLEAKOM = 25f;
			BEMKANDCFCP = 0f;
			CHKGDFAGEBI = 10;
			KCANMKBKDEJ = 0;
			DAFHMKMKIFF = new Vector3(0f, NALEIJHPOHN + (float)PLFGKLGCOMD / 100f, 0f);
			ONNIHNBMCBD = new Vector3(0f, 0f, 0f);
			IPEFDKPLIAA = new Vector3(-1.15f, 0.25f, 0.25f);
			AGNNECLKOCH = new Vector3(0f, -25f, 0f);
			JFNOICCHGMO = new Vector3(0.35f, 0.3f, -1f);
			IONAHCBOOIJ = new Vector3(0f, 115f, 0f);
			FJBNEAKPHDH = 188;
			FOEHOAJMLFN = 189;
			BCBNIBNNDKF = 10;
		}
		if (BPJFLJPKKJK == 71)
		{
			CMECDGMCMLC = "Hairdryer";
			NONJIHAJAKC = CMECDGMCMLC;
			CBBOMMJEMEF = new AudioClip[1] { CHLPMKEGJBJ.IGIEDDBCEMK[1] };
			GMNHNDEEIBA = 111;
			OJNPFNEELLF = new Color(0.5f, 0.5f, 0.5f);
			NALEIJHPOHN = 0.5f;
			FBAMIOMCLKM = 2f;
			NIMHPNKOPAE = 2f;
			EIFCLCNIPKA = 0.25f;
			NJKGLFMAKNK = 0.5f;
			IKONDJPBOGP = 0;
			HNHEMLEAKOM = 100f;
			BEMKANDCFCP = 1f;
			GMKNMBGJOHO = 1;
			ALHFBJLEELL = 20;
			CHKGDFAGEBI = 25;
			KCANMKBKDEJ = 0;
			DAFHMKMKIFF = new Vector3(0f, NALEIJHPOHN + (float)PLFGKLGCOMD / 100f, 0f);
			ONNIHNBMCBD = new Vector3(0f, 0f, 80f);
			IPEFDKPLIAA = new Vector3(-0.95f, 0.95f, -0.3f);
			AGNNECLKOCH = new Vector3(0f, -90f, 0f);
			JFNOICCHGMO = new Vector3(-0.3f, 1.1f, -0.95f);
			IONAHCBOOIJ = new Vector3(0f, 180f, 0f);
			FJBNEAKPHDH = 191;
			FOEHOAJMLFN = 190;
			BCBNIBNNDKF = 10;
		}
		if (BPJFLJPKKJK == 74)
		{
			CMECDGMCMLC = "Rock";
			NONJIHAJAKC = CMECDGMCMLC;
			CBBOMMJEMEF = new AudioClip[1] { CHLPMKEGJBJ.GNCEDIGEILC[1] };
			GMNHNDEEIBA = 111;
			OJNPFNEELLF = new Color(0.75f, 0.75f, 0.75f);
			NALEIJHPOHN = 0.4f;
			FBAMIOMCLKM = 2f;
			NIMHPNKOPAE = 2f;
			EIFCLCNIPKA = 0.25f;
			NJKGLFMAKNK = 0.4f;
			LHNPOFPOGDJ = 1;
			IKONDJPBOGP = 0;
			HNHEMLEAKOM = 100f;
			BEMKANDCFCP = 1.1f;
			CHKGDFAGEBI = 5;
			KCANMKBKDEJ = 0;
			DAFHMKMKIFF = new Vector3(0f, NALEIJHPOHN + (float)PLFGKLGCOMD / 100f, 0f);
			ONNIHNBMCBD = new Vector3(0f, 0f, 0f);
			IPEFDKPLIAA = new Vector3(-0.4f, 0f, -0.8f);
			AGNNECLKOCH = new Vector3(-90f, 0f, 0f);
			JFNOICCHGMO = new Vector3(-0.8f, 0f, -0.5f);
			IONAHCBOOIJ = new Vector3(-90f, 0f, 0f);
		}
		if (BPJFLJPKKJK == 83)
		{
			CMECDGMCMLC = "Bone";
			NONJIHAJAKC = CMECDGMCMLC;
			CBBOMMJEMEF = CHLPMKEGJBJ.EPKLAHIIPFG;
			GMNHNDEEIBA = 111;
			OJNPFNEELLF = new Color(0.9f, 0.8f, 0.7f);
			NALEIJHPOHN = 0.75f;
			FBAMIOMCLKM = 2f;
			NIMHPNKOPAE = 3f;
			EIFCLCNIPKA = 0.2f;
			NJKGLFMAKNK = 0.5f;
			IKONDJPBOGP = 1;
			HNHEMLEAKOM = 100f;
			BEMKANDCFCP = 1.1f;
			CHKGDFAGEBI = 10;
			KCANMKBKDEJ = 0;
			DAFHMKMKIFF = new Vector3(0f, NALEIJHPOHN + (float)PLFGKLGCOMD / 100f, 0f);
			ONNIHNBMCBD = new Vector3(-5f, -5f, 180f);
			IPEFDKPLIAA = new Vector3(-0.45f, 1f, -0.8f);
			AGNNECLKOCH = new Vector3(-100f, 0f, 180f);
			JFNOICCHGMO = new Vector3(0.3f, 1f, -0.45f);
			IONAHCBOOIJ = new Vector3(-85f, 90f, 0f);
		}
		if (BPJFLJPKKJK == 84)
		{
			CMECDGMCMLC = "Tissue";
			NONJIHAJAKC = CMECDGMCMLC;
			CBBOMMJEMEF = new AudioClip[1] { CHLPMKEGJBJ.CPJAPKAKGEE[3] };
			GMNHNDEEIBA = 111;
			OJNPFNEELLF = new Color(1f, 0.95f, 0.9f);
			NALEIJHPOHN = 0.6f;
			FBAMIOMCLKM = 2f;
			NIMHPNKOPAE = 2f;
			EIFCLCNIPKA = 0.15f;
			NJKGLFMAKNK = 0.5f;
			IKONDJPBOGP = 0;
			HNHEMLEAKOM = 25f;
			BEMKANDCFCP = 0f;
			CHKGDFAGEBI = 5;
			KCANMKBKDEJ = -1;
			DAFHMKMKIFF = new Vector3(0f, NALEIJHPOHN + (float)PLFGKLGCOMD / 100f, 0f);
			ONNIHNBMCBD = new Vector3(-90f, 0f, 0f);
			IPEFDKPLIAA = new Vector3(-0.8f, 0f, -0.8f);
			AGNNECLKOCH = new Vector3(-90f, 180f, 0f);
			JFNOICCHGMO = new Vector3(-0.75f, 0f, -0.8f);
			IONAHCBOOIJ = new Vector3(-90f, 180f, 0f);
			FJBNEAKPHDH = 138;
			FOEHOAJMLFN = 138;
		}
		if (BPJFLJPKKJK == 86)
		{
			CMECDGMCMLC = "Brick";
			NONJIHAJAKC = CMECDGMCMLC;
			CBBOMMJEMEF = new AudioClip[1] { CHLPMKEGJBJ.GNCEDIGEILC[1] };
			GMNHNDEEIBA = 111;
			OJNPFNEELLF = new Color(0.85f, 0.7f, 0.55f);
			NALEIJHPOHN = 0.4f;
			FBAMIOMCLKM = 2f;
			NIMHPNKOPAE = 2f;
			EIFCLCNIPKA = 0.25f;
			NJKGLFMAKNK = 0.4f;
			IKONDJPBOGP = 0;
			HNHEMLEAKOM = 100f;
			BEMKANDCFCP = 1.1f;
			CHKGDFAGEBI = 5;
			KCANMKBKDEJ = 0;
			DAFHMKMKIFF = new Vector3(0f, NALEIJHPOHN + (float)PLFGKLGCOMD / 100f, 0f);
			ONNIHNBMCBD = new Vector3(0f, 90f, 0f);
			IPEFDKPLIAA = new Vector3(-0.7f, 0f, -0.8f);
			AGNNECLKOCH = new Vector3(270f, 270f, 0f);
			JFNOICCHGMO = new Vector3(-0.8f, 0f, -0.7f);
			IONAHCBOOIJ = new Vector3(270f, 0f, 0f);
		}
		if (BPJFLJPKKJK == 87)
		{
			CMECDGMCMLC = "Egg";
			NONJIHAJAKC = CMECDGMCMLC;
			CBBOMMJEMEF = new AudioClip[1] { CHLPMKEGJBJ.EPJLFDMCKHL };
			GMNHNDEEIBA = 101;
			OJNPFNEELLF = new Color(1f, 0.75f, 0.1f);
			NALEIJHPOHN = 0.3f;
			FBAMIOMCLKM = 1f;
			NIMHPNKOPAE = 1f;
			EIFCLCNIPKA = 0.15f;
			NJKGLFMAKNK = 0.4f;
			LHNPOFPOGDJ = 1;
			IKONDJPBOGP = 0;
			HNHEMLEAKOM = 25f;
			BEMKANDCFCP = 0f;
			CHKGDFAGEBI = 10;
			GMKNMBGJOHO = 101;
			ALHFBJLEELL = 1;
			KCANMKBKDEJ = 0;
			DAFHMKMKIFF = new Vector3(0f, NALEIJHPOHN + (float)PLFGKLGCOMD / 100f, 0f);
			ONNIHNBMCBD = new Vector3(0f, 90f, 0f);
			IPEFDKPLIAA = new Vector3(-0.6f, 0f, -0.5f);
			AGNNECLKOCH = new Vector3(270f, 0f, 270f);
			JFNOICCHGMO = new Vector3(-0.5f, 0.15f, -0.6f);
			IONAHCBOOIJ = new Vector3(270f, 0f, 0f);
			FJBNEAKPHDH = 167;
			FOEHOAJMLFN = 168;
			BCBNIBNNDKF = 10;
		}
		if (BPJFLJPKKJK == 88)
		{
			CMECDGMCMLC = "Steak";
			NONJIHAJAKC = CMECDGMCMLC;
			CBBOMMJEMEF = new AudioClip[1] { CHLPMKEGJBJ.EPJLFDMCKHL };
			GMNHNDEEIBA = 101;
			OJNPFNEELLF = new Color(0.6f, 0.4f, 0.2f);
			NALEIJHPOHN = 0.15f;
			FBAMIOMCLKM = 2f;
			NIMHPNKOPAE = 2f;
			EIFCLCNIPKA = 0.2f;
			NJKGLFMAKNK = 0.5f;
			IKONDJPBOGP = 0;
			HNHEMLEAKOM = 25f;
			BEMKANDCFCP = 0f;
			CHKGDFAGEBI = 10;
			KCANMKBKDEJ = 0;
			DAFHMKMKIFF = new Vector3(0f, NALEIJHPOHN + (float)PLFGKLGCOMD / 100f, 0f);
			ONNIHNBMCBD = new Vector3(0f, 270f, 0f);
			IPEFDKPLIAA = new Vector3(-0.5f, -0.2f, -0.8f);
			AGNNECLKOCH = new Vector3(45f, 0f, 90f);
			JFNOICCHGMO = new Vector3(-0.75f, -0.2f, -0.8f);
			IONAHCBOOIJ = new Vector3(55f, 90f, 90f);
			FJBNEAKPHDH = 167;
			FOEHOAJMLFN = 168;
			BCBNIBNNDKF = 10;
		}
		if (BPJFLJPKKJK == 89)
		{
			CMECDGMCMLC = "Ribs";
			NONJIHAJAKC = CMECDGMCMLC;
			CBBOMMJEMEF = new AudioClip[1] { CHLPMKEGJBJ.EPJLFDMCKHL };
			GMNHNDEEIBA = 101;
			OJNPFNEELLF = new Color(0.6f, 0.4f, 0.2f);
			NALEIJHPOHN = 0.2f;
			FBAMIOMCLKM = 2f;
			NIMHPNKOPAE = 2f;
			EIFCLCNIPKA = 0.2f;
			NJKGLFMAKNK = 0.5f;
			IKONDJPBOGP = 0;
			HNHEMLEAKOM = 50f;
			BEMKANDCFCP = 1f;
			CHKGDFAGEBI = 10;
			KCANMKBKDEJ = 0;
			DAFHMKMKIFF = new Vector3(0f, NALEIJHPOHN + (float)PLFGKLGCOMD / 100f, 0.2f);
			ONNIHNBMCBD = new Vector3(0f, 270f, 0f);
			IPEFDKPLIAA = new Vector3(-0.8f, 0f, -0.8f);
			AGNNECLKOCH = new Vector3(90f, -45f, 0f);
			JFNOICCHGMO = new Vector3(-0.75f, 0f, -0.9f);
			IONAHCBOOIJ = new Vector3(-90f, -45f, 0f);
			FJBNEAKPHDH = 167;
			FOEHOAJMLFN = 168;
			BCBNIBNNDKF = 10;
		}
		if (BPJFLJPKKJK == 90)
		{
			CMECDGMCMLC = "Ham";
			NONJIHAJAKC = CMECDGMCMLC;
			CBBOMMJEMEF = new AudioClip[1] { CHLPMKEGJBJ.EPJLFDMCKHL };
			GMNHNDEEIBA = 101;
			OJNPFNEELLF = new Color(0.8f, 0.5f, 0.2f);
			NALEIJHPOHN = 0.4f;
			FBAMIOMCLKM = 2f;
			NIMHPNKOPAE = 2f;
			EIFCLCNIPKA = 0.25f;
			NJKGLFMAKNK = 0.5f;
			IKONDJPBOGP = 0;
			HNHEMLEAKOM = 25f;
			BEMKANDCFCP = 1f;
			CHKGDFAGEBI = 10;
			KCANMKBKDEJ = 0;
			DAFHMKMKIFF = new Vector3(0f, NALEIJHPOHN + (float)PLFGKLGCOMD / 100f, 0f);
			ONNIHNBMCBD = new Vector3(0f, 0f, 0f);
			IPEFDKPLIAA = new Vector3(-0.7f, 0.7f, -0.7f);
			AGNNECLKOCH = new Vector3(-100f, -45f, 100f);
			JFNOICCHGMO = new Vector3(-0.65f, 0.7f, -0.75f);
			IONAHCBOOIJ = new Vector3(-100f, 45f, 0f);
			FJBNEAKPHDH = 167;
			FOEHOAJMLFN = 168;
			BCBNIBNNDKF = 10;
		}
		if (BPJFLJPKKJK == 91)
		{
			CMECDGMCMLC = "Chicken Leg";
			NONJIHAJAKC = CMECDGMCMLC;
			CBBOMMJEMEF = new AudioClip[1] { CHLPMKEGJBJ.EPJLFDMCKHL };
			GMNHNDEEIBA = 101;
			OJNPFNEELLF = new Color(0.6f, 0.4f, 0.2f);
			NALEIJHPOHN = 0.3f;
			FBAMIOMCLKM = 2f;
			NIMHPNKOPAE = 2f;
			EIFCLCNIPKA = 0.2f;
			NJKGLFMAKNK = 0.5f;
			IKONDJPBOGP = 0;
			HNHEMLEAKOM = 25f;
			BEMKANDCFCP = 1f;
			CHKGDFAGEBI = 10;
			KCANMKBKDEJ = 0;
			DAFHMKMKIFF = new Vector3(0f, NALEIJHPOHN + (float)PLFGKLGCOMD / 100f, 0f);
			ONNIHNBMCBD = new Vector3(0f, 0f, 0f);
			IPEFDKPLIAA = new Vector3(-0.8f, 0.7f, -0.3f);
			AGNNECLKOCH = new Vector3(-90f, 0f, 180f);
			JFNOICCHGMO = new Vector3(-0.3f, 0.7f, -0.8f);
			IONAHCBOOIJ = new Vector3(-90f, 0f, 90f);
			FJBNEAKPHDH = 167;
			FOEHOAJMLFN = 168;
			BCBNIBNNDKF = 10;
		}
		if (BPJFLJPKKJK == 92)
		{
			CMECDGMCMLC = "Fish";
			NONJIHAJAKC = CMECDGMCMLC;
			CBBOMMJEMEF = new AudioClip[1] { CHLPMKEGJBJ.EPJLFDMCKHL };
			GMNHNDEEIBA = 101;
			OJNPFNEELLF = new Color(0.9f, 0.4f, 0.2f);
			NALEIJHPOHN = 0.25f;
			FBAMIOMCLKM = 2f;
			NIMHPNKOPAE = 2f;
			EIFCLCNIPKA = 0.2f;
			NJKGLFMAKNK = 0.5f;
			IKONDJPBOGP = 0;
			HNHEMLEAKOM = 25f;
			BEMKANDCFCP = 1f;
			CHKGDFAGEBI = 10;
			KCANMKBKDEJ = 0;
			DAFHMKMKIFF = new Vector3(0.6f, NALEIJHPOHN + (float)PLFGKLGCOMD / 100f, 0.1f);
			ONNIHNBMCBD = new Vector3(0f, 0f, 0f);
			IPEFDKPLIAA = new Vector3(0f, 0.8f, -0.4f);
			AGNNECLKOCH = new Vector3(-90f, 180f, 180f);
			JFNOICCHGMO = new Vector3(-0.4f, 0.8f, 0f);
			IONAHCBOOIJ = new Vector3(-90f, -90f, 0f);
			FJBNEAKPHDH = 167;
			FOEHOAJMLFN = 168;
			BCBNIBNNDKF = 10;
		}
		if (BPJFLJPKKJK == 93)
		{
			CMECDGMCMLC = "Corn";
			NONJIHAJAKC = CMECDGMCMLC;
			CBBOMMJEMEF = new AudioClip[1] { CHLPMKEGJBJ.EPJLFDMCKHL };
			GMNHNDEEIBA = 111;
			OJNPFNEELLF = new Color(1f, 0.8f, 0.25f);
			NALEIJHPOHN = 0.2f;
			FBAMIOMCLKM = 2f;
			NIMHPNKOPAE = 2f;
			EIFCLCNIPKA = 0.2f;
			NJKGLFMAKNK = 0.5f;
			IKONDJPBOGP = 0;
			HNHEMLEAKOM = 25f;
			BEMKANDCFCP = 0f;
			CHKGDFAGEBI = 10;
			KCANMKBKDEJ = 0;
			DAFHMKMKIFF = new Vector3(0f, NALEIJHPOHN + (float)PLFGKLGCOMD / 100f, 0f);
			ONNIHNBMCBD = new Vector3(0f, 0f, 0f);
			IPEFDKPLIAA = new Vector3(-0.7f, 0f, -0.5f);
			AGNNECLKOCH = new Vector3(-90f, 0f, 180f);
			JFNOICCHGMO = new Vector3(-0.5f, 0f, -0.7f);
			IONAHCBOOIJ = new Vector3(-90f, 0f, 90f);
			FJBNEAKPHDH = 167;
			FOEHOAJMLFN = 168;
			BCBNIBNNDKF = 10;
		}
		if (BPJFLJPKKJK == 94)
		{
			CMECDGMCMLC = "Watermelon";
			NONJIHAJAKC = CMECDGMCMLC;
			CBBOMMJEMEF = new AudioClip[1] { CHLPMKEGJBJ.EPJLFDMCKHL };
			GMNHNDEEIBA = 111;
			OJNPFNEELLF = new Color(1f, 0.5f, 0.5f);
			NALEIJHPOHN = 0.2f;
			FBAMIOMCLKM = 2f;
			NIMHPNKOPAE = 2f;
			EIFCLCNIPKA = 0.2f;
			NJKGLFMAKNK = 0.5f;
			IKONDJPBOGP = 0;
			HNHEMLEAKOM = 25f;
			BEMKANDCFCP = 0f;
			CHKGDFAGEBI = 10;
			KCANMKBKDEJ = 0;
			DAFHMKMKIFF = new Vector3(0.05f, NALEIJHPOHN + (float)PLFGKLGCOMD / 100f, -0.15f);
			ONNIHNBMCBD = new Vector3(0f, -90f, 0f);
			IPEFDKPLIAA = new Vector3(-0.7f, 0f, -0.9f);
			AGNNECLKOCH = new Vector3(90f, 0f, 90f);
			JFNOICCHGMO = new Vector3(-0.9f, 0f, -0.7f);
			IONAHCBOOIJ = new Vector3(-90f, 90f, -90f);
			FJBNEAKPHDH = 167;
			FOEHOAJMLFN = 168;
			BCBNIBNNDKF = 10;
		}
		if (BPJFLJPKKJK == 98)
		{
			CMECDGMCMLC = "Luggage";
			NONJIHAJAKC = CMECDGMCMLC;
			CBBOMMJEMEF = new AudioClip[1] { CHLPMKEGJBJ.IOJJKOEGBOM[4] };
			GMNHNDEEIBA = 111;
			OJNPFNEELLF = new Color(0.6f, 0.4f, 0.2f);
			NALEIJHPOHN = 0.8f;
			FBAMIOMCLKM = 3f;
			NIMHPNKOPAE = 5f;
			EIFCLCNIPKA = 0.2f;
			NJKGLFMAKNK = 0.5f;
			IKONDJPBOGP = 2;
			HNHEMLEAKOM = 50f;
			BEMKANDCFCP = 1f;
			CHKGDFAGEBI = 50;
			KCANMKBKDEJ = 0;
			DAFHMKMKIFF = new Vector3(0f, NALEIJHPOHN + (float)PLFGKLGCOMD / 100f, 0f);
			ONNIHNBMCBD = new Vector3(0f, 0f, -90f);
			IPEFDKPLIAA = new Vector3(-0.65f, 0f, -2.6f);
			AGNNECLKOCH = new Vector3(90f, 0f, 0f);
			JFNOICCHGMO = new Vector3(-2.5f, 0f, -1.3f);
			IONAHCBOOIJ = new Vector3(-90f, -105f, 0f);
		}
		if (BPJFLJPKKJK == 99)
		{
			CMECDGMCMLC = "Pallet";
			NONJIHAJAKC = CMECDGMCMLC;
			CBBOMMJEMEF = CHLPMKEGJBJ.EPKLAHIIPFG;
			GMNHNDEEIBA = 111;
			OJNPFNEELLF = new Color(0.7f, 0.5f, 0.3f);
			NALEIJHPOHN = 0.4f;
			FBAMIOMCLKM = 3f;
			NIMHPNKOPAE = 4f;
			EIFCLCNIPKA = 0.25f;
			NJKGLFMAKNK = 0.5f;
			IKONDJPBOGP = 2;
			HNHEMLEAKOM = 100f;
			BEMKANDCFCP = 1.1f;
			CHKGDFAGEBI = 25;
			KCANMKBKDEJ = 0;
			DAFHMKMKIFF = new Vector3(0f, NALEIJHPOHN + (float)PLFGKLGCOMD / 100f, 0f);
			ONNIHNBMCBD = new Vector3(0f, 90f, 0f);
			IPEFDKPLIAA = new Vector3(-0.6f, 1f, -2.7f);
			AGNNECLKOCH = new Vector3(0f, 3f, 90f);
			JFNOICCHGMO = new Vector3(-2.5f, 1f, -1.4f);
			IONAHCBOOIJ = new Vector3(0f, -108f, 110f);
		}
		if (BPJFLJPKKJK == 102)
		{
			CMECDGMCMLC = "Pay Phone";
			NONJIHAJAKC = CMECDGMCMLC;
			CBBOMMJEMEF = new AudioClip[1] { CHLPMKEGJBJ.IGIEDDBCEMK[0] };
			GMNHNDEEIBA = 111;
			OJNPFNEELLF = new Color(0.4f, 0.4f, 0.4f);
			NALEIJHPOHN = 0.35f;
			FBAMIOMCLKM = 2f;
			NIMHPNKOPAE = 2f;
			EIFCLCNIPKA = 0.2f;
			NJKGLFMAKNK = 0.5f;
			IKONDJPBOGP = 4;
			HNHEMLEAKOM = 50f;
			BEMKANDCFCP = 1f;
			CHKGDFAGEBI = 5;
			KCANMKBKDEJ = 0;
			DAFHMKMKIFF = new Vector3(0f, NALEIJHPOHN + (float)PLFGKLGCOMD / 100f, 0f);
			ONNIHNBMCBD = new Vector3(0f, -90f, 90f);
			IPEFDKPLIAA = new Vector3(-0.65f, 0.1f, -0.5f);
			AGNNECLKOCH = new Vector3(0f, 0f, 0f);
			JFNOICCHGMO = new Vector3(-0.5f, 0.1f, -0.65f);
			IONAHCBOOIJ = new Vector3(0f, 90f, 0f);
			BCBNIBNNDKF = 10;
		}
		if (BPJFLJPKKJK == 104)
		{
			CMECDGMCMLC = "Medical Kit";
			NONJIHAJAKC = CMECDGMCMLC;
			CBBOMMJEMEF = new AudioClip[1] { CHLPMKEGJBJ.CPJAPKAKGEE[3] };
			GMNHNDEEIBA = 111;
			OJNPFNEELLF = new Color(1f, 1f, 1f);
			NALEIJHPOHN = 0.3f;
			FBAMIOMCLKM = 2f;
			NIMHPNKOPAE = 2f;
			EIFCLCNIPKA = 0.25f;
			NJKGLFMAKNK = 0.5f;
			IKONDJPBOGP = 0;
			HNHEMLEAKOM = 50f;
			BEMKANDCFCP = 1f;
			CHKGDFAGEBI = 50;
			KCANMKBKDEJ = 0;
			DAFHMKMKIFF = new Vector3(0f, NALEIJHPOHN + (float)PLFGKLGCOMD / 100f, 0f);
			ONNIHNBMCBD = new Vector3(90f, 0f, 0f);
			IPEFDKPLIAA = new Vector3(-0.5f, 0f, -0.85f);
			AGNNECLKOCH = new Vector3(0f, 90f, -90f);
			JFNOICCHGMO = new Vector3(-0.9f, 0f, -0.4f);
			IONAHCBOOIJ = new Vector3(0f, 0f, 90f);
			FJBNEAKPHDH = 195;
			FOEHOAJMLFN = 195;
			BCBNIBNNDKF = 1;
		}
		if (BPJFLJPKKJK == 105)
		{
			CMECDGMCMLC = "Syringe";
			NONJIHAJAKC = CMECDGMCMLC;
			CBBOMMJEMEF = CHLPMKEGJBJ.GECGKPDCCCG;
			GMNHNDEEIBA = 101;
			OJNPFNEELLF = new Color(0.5f, 0.75f, 0.5f);
			NALEIJHPOHN = 0.2f;
			FBAMIOMCLKM = 2f;
			NIMHPNKOPAE = 2f;
			EIFCLCNIPKA = 0.15f;
			NJKGLFMAKNK = 0.5f;
			IKONDJPBOGP = 4;
			HNHEMLEAKOM = 100f;
			BEMKANDCFCP = 1.5f;
			GMKNMBGJOHO = 101;
			ALHFBJLEELL = 3;
			CHKGDFAGEBI = 50;
			KCANMKBKDEJ = 0;
			DAFHMKMKIFF = new Vector3(0f, NALEIJHPOHN + (float)PLFGKLGCOMD / 100f, 0f);
			ONNIHNBMCBD = new Vector3(0f, 180f, 180f);
			IPEFDKPLIAA = new Vector3(-0.65f, -0.5f, -0.3f);
			AGNNECLKOCH = new Vector3(-90f, -135f, 0f);
			JFNOICCHGMO = new Vector3(-0.3f, -0.5f, -0.65f);
			IONAHCBOOIJ = new Vector3(-90f, -90f, 0f);
			FJBNEAKPHDH = 196;
			FOEHOAJMLFN = 197;
			BCBNIBNNDKF = 1;
		}
		if (BPJFLJPKKJK == 108)
		{
			CMECDGMCMLC = "Railing";
			NONJIHAJAKC = CMECDGMCMLC;
			CBBOMMJEMEF = new AudioClip[2]
			{
				CHLPMKEGJBJ.JBLPOIALIEB[2],
				CHLPMKEGJBJ.FNANBIEFHNB[2]
			};
			GMNHNDEEIBA = 111;
			OJNPFNEELLF = new Color(0.75f, 0.75f, 0.75f);
			NALEIJHPOHN = 0.4f;
			FBAMIOMCLKM = 4f;
			NIMHPNKOPAE = 6f;
			EIFCLCNIPKA = 0.25f;
			NJKGLFMAKNK = 0.5f;
			IKONDJPBOGP = 2;
			HNHEMLEAKOM = 150f;
			BEMKANDCFCP = 1.5f;
			KCANMKBKDEJ = 0;
			DAFHMKMKIFF = new Vector3(0f, NALEIJHPOHN + (float)PLFGKLGCOMD / 100f, 0f);
			ONNIHNBMCBD = new Vector3(0f, -90f, 0f);
			IPEFDKPLIAA = new Vector3(-0.7f, 1f, -3.05f);
			AGNNECLKOCH = new Vector3(0f, 0f, 90f);
			JFNOICCHGMO = new Vector3(-2.8f, 1.25f, -1.6f);
			IONAHCBOOIJ = new Vector3(180f, -106f, -105f);
		}
		if (BPJFLJPKKJK == 109)
		{
			CMECDGMCMLC = "Barrier";
			NONJIHAJAKC = CMECDGMCMLC;
			CBBOMMJEMEF = new AudioClip[1] { CHLPMKEGJBJ.IOJJKOEGBOM[4] };
			GMNHNDEEIBA = 111;
			OJNPFNEELLF = new Color(0.25f, 0.25f, 0.25f);
			NALEIJHPOHN = 0.4f;
			FBAMIOMCLKM = 3f;
			NIMHPNKOPAE = 5f;
			EIFCLCNIPKA = 0.25f;
			NJKGLFMAKNK = 0.5f;
			IKONDJPBOGP = 2;
			HNHEMLEAKOM = 100f;
			BEMKANDCFCP = 1f;
			KCANMKBKDEJ = 0;
			DAFHMKMKIFF = new Vector3(0f, NALEIJHPOHN + (float)PLFGKLGCOMD / 100f, 0f);
			ONNIHNBMCBD = new Vector3(0f, -90f, 0f);
			IPEFDKPLIAA = new Vector3(-0.6f, 1f, -2.7f);
			AGNNECLKOCH = new Vector3(0f, 0f, 90f);
			JFNOICCHGMO = new Vector3(-2.5f, 1.25f, -1.25f);
			IONAHCBOOIJ = new Vector3(0f, 72f, 75f);
		}
		if (IKONDJPBOGP == 2)
		{
			if (FJBNEAKPHDH == 0)
			{
				FJBNEAKPHDH = 134;
			}
			if (FOEHOAJMLFN == 0)
			{
				FOEHOAJMLFN = 133;
			}
		}
	}

	public float FEKGEDKHHCH()
	{
		float num = (FBAMIOMCLKM + NIMHPNKOPAE) / 2f;
		num = 0f - (6f - num);
		if (num > 0f)
		{
			num = 0f;
		}
		return num;
	}

	public void DLLCOMELBMA(DFOGOCNBECG OAAMGFLINOB)
	{
		if (CMECDGMCMLC.Contains("Phone") && KJNEOFOPBMO != 0f)
		{
			CHLPMKEGJBJ.BPLLANFDDDP(GPGOFIFBCLP, CBBOMMJEMEF[0], -0.1f);
			KJNEOFOPBMO = 0f;
			CJPKAFMEIPM = 0f;
			OAAMGFLINOB.HKCCGBAOELE();
			if (OAAMGFLINOB.OJAJENJLBMF >= 0 && NEGAFEHECNL.LODPJDDLEKI == 0)
			{
				NEGAFEHECNL.ACHPNODPNGE(OAAMGFLINOB.PLFGKLGCOMD);
			}
		}
	}

	public void ABOPBNILIAK()
	{
		if (OFEFGOADEBM != null && GCMPJBKKAFE != null && HBCKJOKMGFN > 0 && NAEEIFNFBBO.ECGKBJEKPPJ > 0)
		{
			if (FFCEGMEAIBP.FEAOFHKANPP == 5)
			{
				FFCEGMEAIBP.MBJFIEPNHPP -= 0.05f * MBLIOKEDHHB.MCJHGEHEPMD;
			}
			if (FFCEGMEAIBP.NHMKFGOLHJA == 5)
			{
				FFCEGMEAIBP.MBJFIEPNHPP += 0.05f * MBLIOKEDHHB.MCJHGEHEPMD;
			}
			if (World.KMDDHMEINIO(NJDGEELLAKG, FNNBCDPJBIO, BMFDFFLPBOJ) > 0 && HBCKJOKMGFN > 31)
			{
				HBCKJOKMGFN = 31;
			}
			if (HBCKJOKMGFN < 200)
			{
				GCMPJBKKAFE.volume = (float)HBCKJOKMGFN / 200f;
				PFKAPGFJKHH.DHBKDENEHOD(EFEJEFHDNAM, GCMPJBKKAFE.volume);
				if (FBAMIOMCLKM <= 1f || NIMHPNKOPAE <= 1f)
				{
					GCMPJBKKAFE.volume /= 4f;
				}
				GCMPJBKKAFE.volume *= CHLPMKEGJBJ.LPEEMOBBPDE * CHLPMKEGJBJ.LPEEMOBBPDE;
			}
			HBCKJOKMGFN -= NAEEIFNFBBO.IDKPGPAHPGJ();
			if (NONJIHAJAKC == "Cigarette")
			{
				HBCKJOKMGFN -= NAEEIFNFBBO.IDKPGPAHPGJ();
			}
			if ((World.gRain != null || World.gSnow != null) && HBCKJOKMGFN > 30)
			{
				HBCKJOKMGFN -= NAEEIFNFBBO.IDKPGPAHPGJ();
			}
			if (HBCKJOKMGFN == 30 && FBAMIOMCLKM + NIMHPNKOPAE > 2f)
			{
				CHLPMKEGJBJ.BPLLANFDDDP(GPGOFIFBCLP, CHLPMKEGJBJ.ODBILMKJJKF, -0.1f, 0.25f);
			}
			if (HBCKJOKMGFN <= 0)
			{
				HBCKJOKMGFN = 0;
				OFEFGOADEBM.SetActive(value: false);
			}
			if (HBCKJOKMGFN == 0 && EHFEOGGGPLD != null)
			{
				HBCKJOKMGFN = -NAEEIFNFBBO.PMEEFNOLAGF(200, 1000);
			}
			if (HBCKJOKMGFN > 30 && GMKNMBGJOHO > 0)
			{
				OFLBLABNPOF(ALHFBJLEELL * 100 * (int)MBLIOKEDHHB.GJGFOKOEANG);
			}
			if (HBCKJOKMGFN > 30 && NJBJIIIACEP.MLLALIOOPEP > 0 && FFCEGMEAIBP.LOBDMDPMFLK == 0)
			{
				DFOGOCNBECG dFOGOCNBECG = NJBJIIIACEP.OAAMGFLINOB[NJBJIIIACEP.MLLALIOOPEP];
				float num = NAEEIFNFBBO.FHPCDHIGILG(NJDGEELLAKG, BMFDFFLPBOJ, dFOGOCNBECG.NJDGEELLAKG, dFOGOCNBECG.BMFDFFLPBOJ);
				if (OFEFGOADEBM.transform.position.y > dFOGOCNBECG.DFINJNKKMFL(3))
				{
					num += OFEFGOADEBM.transform.position.y - dFOGOCNBECG.DFINJNKKMFL(3);
				}
				if (OFEFGOADEBM.transform.position.y < dFOGOCNBECG.FNNBCDPJBIO)
				{
					num += dFOGOCNBECG.FNNBCDPJBIO - OFEFGOADEBM.transform.position.y;
				}
				if (num < (FBAMIOMCLKM + NIMHPNKOPAE) * 2f)
				{
					dFOGOCNBECG.KDCJHCFGGBG += (1f - num / ((FBAMIOMCLKM + NIMHPNKOPAE) * 2f)) / 4f;
				}
			}
			World.lightSources += Random.Range(0f, (FBAMIOMCLKM + NIMHPNKOPAE) / 20f);
			if (HBCKJOKMGFN > 100 && HAPFAOIMGOL.HOEGNFNHMOA > 0)
			{
				int num2 = NAEEIFNFBBO.PMEEFNOLAGF(-100, HAPFAOIMGOL.HOEGNFNHMOA);
				if (num2 > 0)
				{
					GGKBLABCJFN gGKBLABCJFN = HAPFAOIMGOL.OMOGPIJGMKO[num2];
					if (gGKBLABCJFN.LOBDMDPMFLK != 0 && gGKBLABCJFN.GBLDMIAPNEP(OFEFGOADEBM.transform.position.x, OFEFGOADEBM.transform.position.y, OFEFGOADEBM.transform.position.z, FBAMIOMCLKM) > 0)
					{
						gGKBLABCJFN.JHMBLAJNNHK();
					}
				}
			}
			if (HBCKJOKMGFN > 100 && JFLEBEBCGFA.LLODPDKEEJG > 0)
			{
				int num3 = NAEEIFNFBBO.PMEEFNOLAGF(-100 * (int)MBLIOKEDHHB.GJGFOKOEANG, JFLEBEBCGFA.LLODPDKEEJG);
				if (num3 > 0 && num3 != PLFGKLGCOMD)
				{
					GDFKEAMIOAG gDFKEAMIOAG = JFLEBEBCGFA.HLLBCKILNNG[num3];
					float num4 = FBAMIOMCLKM + gDFKEAMIOAG.FBAMIOMCLKM;
					if (gDFKEAMIOAG.AHBNKMMMGFI > 0 && Mathf.Abs(OFEFGOADEBM.transform.position.y - gDFKEAMIOAG.FNNBCDPJBIO) < num4 && NAEEIFNFBBO.FHPCDHIGILG(OFEFGOADEBM.transform.position.x, OFEFGOADEBM.transform.position.z, gDFKEAMIOAG.NJDGEELLAKG, gDFKEAMIOAG.BMFDFFLPBOJ) < num4)
					{
						gDFKEAMIOAG.JHMBLAJNNHK();
					}
				}
			}
		}
		if (HBCKJOKMGFN < 0)
		{
			HBCKJOKMGFN += NAEEIFNFBBO.IDKPGPAHPGJ();
		}
		if (EHFEOGGGPLD != null && HBCKJOKMGFN != 0)
		{
			EHFEOGGGPLD.SetActive(value: true);
			float num5 = (float)Mathf.Abs(HBCKJOKMGFN) / 200f;
			if (num5 > 0.5f)
			{
				num5 = 0.5f;
			}
			PFKAPGFJKHH.DHBKDENEHOD(JGECPGMJAMH, num5);
			if (HBCKJOKMGFN == -1)
			{
				CHLPMKEGJBJ.BPLLANFDDDP(GPGOFIFBCLP, CHLPMKEGJBJ.ODBILMKJJKF, -0.1f, 0.1f);
			}
			if (Mathf.Abs(HBCKJOKMGFN) <= 1)
			{
				HBCKJOKMGFN = 0;
				EHFEOGGGPLD.SetActive(value: false);
			}
		}
	}

	public int GBLDMIAPNEP(float MMBJPONJJGM, float EJOKLBHLEEJ, float FNFJENPGCHM, float GJGFOKOEANG = 0f)
	{
		int num = 0;
		float num2 = 2f;
		if (World.gWater != null && FNNBCDPJBIO < World.waterLevel - 5f)
		{
			num2 = 3f;
		}
		if (EJOKLBHLEEJ > FNNBCDPJBIO - (num2 + GJGFOKOEANG) && EJOKLBHLEEJ < FNNBCDPJBIO + (num2 + GJGFOKOEANG))
		{
			if (NIMHPNKOPAE + FBAMIOMCLKM < 4f)
			{
				GJGFOKOEANG += 1f;
			}
			if (NAEEIFNFBBO.FHPCDHIGILG(MMBJPONJJGM, FNFJENPGCHM, NJDGEELLAKG, BMFDFFLPBOJ) <= NIMHPNKOPAE + GJGFOKOEANG)
			{
				if (NAEEIFNFBBO.FHPCDHIGILG(MMBJPONJJGM, FNFJENPGCHM, NJDGEELLAKG, BMFDFFLPBOJ) <= FBAMIOMCLKM + GJGFOKOEANG)
				{
					num = 2;
				}
				if (num == 0 && NIMHPNKOPAE > FBAMIOMCLKM)
				{
					float fNKNEDNPJPL = NJDGEELLAKG + NAEEIFNFBBO.PDOBPEFCMCK(AAPMLHAGBGF, NIMHPNKOPAE - FBAMIOMCLKM);
					float gGBEKALFKIP = BMFDFFLPBOJ + NAEEIFNFBBO.GPMMBFPCFFL(AAPMLHAGBGF, NIMHPNKOPAE - FBAMIOMCLKM);
					if (NAEEIFNFBBO.FHPCDHIGILG(MMBJPONJJGM, FNFJENPGCHM, fNKNEDNPJPL, gGBEKALFKIP) <= FBAMIOMCLKM + GJGFOKOEANG)
					{
						num = 1;
					}
					if (num == 0)
					{
						fNKNEDNPJPL = NJDGEELLAKG + NAEEIFNFBBO.PDOBPEFCMCK(AAPMLHAGBGF, FBAMIOMCLKM - NIMHPNKOPAE);
						gGBEKALFKIP = BMFDFFLPBOJ + NAEEIFNFBBO.GPMMBFPCFFL(AAPMLHAGBGF, FBAMIOMCLKM - NIMHPNKOPAE);
						if (NAEEIFNFBBO.FHPCDHIGILG(MMBJPONJJGM, FNFJENPGCHM, fNKNEDNPJPL, gGBEKALFKIP) <= FBAMIOMCLKM + GJGFOKOEANG)
						{
							num = 3;
						}
					}
				}
			}
		}
		return num;
	}
}

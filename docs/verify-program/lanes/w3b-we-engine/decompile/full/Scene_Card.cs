using UnityEngine;
using UnityEngine.UI;

public class Scene_Card : MonoBehaviour
{
	public GameObject gDate;

	public GameObject gLeftPrompt;

	public GameObject gRightPrompt;

	public GameObject gManual;

	public GameObject gTapeHighlight;

	public GameObject gShowRating;

	public Text textDate;

	public GameObject[] gContext;

	public GameObject[] gMatch;

	public GameObject[] gLeft;

	public GameObject[] gRight;

	public GameObject[] gRating;

	public Text[] textContext;

	public Text[] textMatch;

	public Text[] textLeft;

	public Text[] textRight;

	public int preview;

	public int confirm;

	private void Start()
	{
		LIPNHOMGGHF.NMGIGLPKPCM(12);
		LIPNHOMGGHF.LODNAHGPBED(0);
		MCDCDEBALPI.AOBLBLNCFMM(LIPNHOMGGHF.GIBJMFJBELJ, 1f, NAEEIFNFBBO.DOFPCPKMACA);
		if (NAEEIFNFBBO.CBMHGKFFHJE > 0)
		{
			Progress.PDBLBLFNDHE(Progress.focDate);
			FFCEGMEAIBP.IOBFNECDOIH = Progress.card[Progress.focDate];
		}
		else
		{
			FFCEGMEAIBP.IOBFNECDOIH = new Card();
			FFCEGMEAIBP.IOBFNECDOIH.PIMGMPBCODM(0);
		}
		if (NAEEIFNFBBO.CBMHGKFFHJE > 0 && Progress.show[Progress.focDate] == 4)
		{
			Progress.rivalFed = FFCEGMEAIBP.IOBFNECDOIH.OEKHKKECGNF();
		}
		for (int i = 1; i <= FFCEGMEAIBP.IOBFNECDOIH.size; i++)
		{
			if (FFCEGMEAIBP.IOBFNECDOIH.segment[i].time == 0)
			{
				if (AvailableToWork(FFCEGMEAIBP.IOBFNECDOIH.segment[i].leftChar) == 0)
				{
					FFCEGMEAIBP.IOBFNECDOIH.segment[i].leftChar = 0;
				}
				if (AvailableToWork(FFCEGMEAIBP.IOBFNECDOIH.segment[i].rightChar) == 0)
				{
					FFCEGMEAIBP.IOBFNECDOIH.segment[i].rightChar = 0;
				}
			}
		}
		if (NAEEIFNFBBO.CBMHGKFFHJE > 0 && Progress.show[Progress.focDate] == 4)
		{
			FFCEGMEAIBP.IOBFNECDOIH.MBGDIFJMIHA(Progress.rivalFed);
		}
		FFCEGMEAIBP.EJBBMLKPNFK = new GameObject[FFCEGMEAIBP.IOBFNECDOIH.size + 2];
		if (FFCEGMEAIBP.IOBFNECDOIH.size == 6)
		{
			FFCEGMEAIBP.EJBBMLKPNFK[0] = GameObject.Find("Card x6");
			Object.Destroy(GameObject.Find("Card x10"));
		}
		else
		{
			FFCEGMEAIBP.EJBBMLKPNFK[0] = GameObject.Find("Card x10");
			Object.Destroy(GameObject.Find("Card x6"));
		}
		FFCEGMEAIBP.EJBBMLKPNFK[0].transform.localScale = new Vector3(1f, FFCEGMEAIBP.EJBBMLKPNFK[0].transform.localScale.y * NAEEIFNFBBO.DOFPCPKMACA, 1f);
		gContext = new GameObject[FFCEGMEAIBP.IOBFNECDOIH.size + 1];
		textContext = new Text[FFCEGMEAIBP.IOBFNECDOIH.size + 1];
		gMatch = new GameObject[FFCEGMEAIBP.IOBFNECDOIH.size + 1];
		textMatch = new Text[FFCEGMEAIBP.IOBFNECDOIH.size + 1];
		gLeft = new GameObject[FFCEGMEAIBP.IOBFNECDOIH.size + 1];
		textLeft = new Text[FFCEGMEAIBP.IOBFNECDOIH.size + 1];
		gRight = new GameObject[FFCEGMEAIBP.IOBFNECDOIH.size + 1];
		textRight = new Text[FFCEGMEAIBP.IOBFNECDOIH.size + 1];
		gRating = new GameObject[FFCEGMEAIBP.IOBFNECDOIH.size + 1];
		for (int j = 1; j <= FFCEGMEAIBP.IOBFNECDOIH.size; j++)
		{
			FFCEGMEAIBP.EJBBMLKPNFK[j] = FFCEGMEAIBP.EJBBMLKPNFK[0].transform.Find("Segment" + j.ToString("00")).gameObject;
			gContext[j] = FFCEGMEAIBP.EJBBMLKPNFK[j].transform.Find("Context").gameObject;
			textContext[j] = gContext[j].GetComponent<Text>();
			gMatch[j] = FFCEGMEAIBP.EJBBMLKPNFK[j].transform.Find("Match").gameObject;
			textMatch[j] = gMatch[j].GetComponent<Text>();
			gLeft[j] = FFCEGMEAIBP.EJBBMLKPNFK[j].transform.Find("Left").gameObject;
			textLeft[j] = gLeft[j].GetComponent<Text>();
			gRight[j] = FFCEGMEAIBP.EJBBMLKPNFK[j].transform.Find("Right").gameObject;
			textRight[j] = gRight[j].GetComponent<Text>();
			gRating[j] = FFCEGMEAIBP.EJBBMLKPNFK[j].transform.Find("Rating").gameObject;
			DescribeSegment(j);
		}
		FFCEGMEAIBP.EJBBMLKPNFK[FFCEGMEAIBP.IOBFNECDOIH.size + 1] = GameObject.Find("Submit");
		textDate.text = DescribeContext();
		if (LIPNHOMGGHF.ONPMBOMLHJM == LIPNHOMGGHF.FAKHAFKOBPB)
		{
			gDate.transform.localScale = new Vector3(0.9f, 0.9f, 1f);
		}
		MCDCDEBALPI.AOBLBLNCFMM(gDate, 1f, NAEEIFNFBBO.DOFPCPKMACA);
		if (NAEEIFNFBBO.CBMHGKFFHJE > 0 && NAEEIFNFBBO.JAGLANAHLMB > 0 && LIPNHOMGGHF.JAKMHECDDBI() > 0)
		{
			if (HKJOAJOKOIJ.NAADDLFFIHG[HKJOAJOKOIJ.EMLDNFEIKCK].BPJFLJPKKJK >= 11 && HKJOAJOKOIJ.NAADDLFFIHG[HKJOAJOKOIJ.EMLDNFEIKCK].BPJFLJPKKJK <= 12)
			{
				gLeftPrompt.GetComponent<Image>().sprite = MCDCDEBALPI.CLNPBCHLEDE;
				gRightPrompt.GetComponent<Image>().sprite = MCDCDEBALPI.EBAIPFKGNAH;
			}
			if (Progress.focDate <= 1)
			{
				gLeftPrompt.SetActive(value: false);
			}
			if (Progress.focDate >= Progress.date)
			{
				gRightPrompt.SetActive(value: false);
			}
		}
		else
		{
			gLeftPrompt.SetActive(value: false);
			gRightPrompt.SetActive(value: false);
		}
		MCDCDEBALPI.AOBLBLNCFMM(FFCEGMEAIBP.EJBBMLKPNFK[FFCEGMEAIBP.IOBFNECDOIH.size + 1], 1f, NAEEIFNFBBO.DOFPCPKMACA);
		if (NAEEIFNFBBO.CBMHGKFFHJE == 0 || Progress.focDate != Progress.date)
		{
			FFCEGMEAIBP.EJBBMLKPNFK[FFCEGMEAIBP.IOBFNECDOIH.size + 1].SetActive(value: false);
		}
		else
		{
			FFCEGMEAIBP.GADAJGJBMIB(gShowRating, FFCEGMEAIBP.IOBFNECDOIH.EHHFIMCNNDD(), 5000f);
			if (NAEEIFNFBBO.CBMHGKFFHJE > 0 && Progress.show[Progress.focDate] == 4)
			{
				gShowRating.SetActive(value: false);
			}
		}
		MCDCDEBALPI.AOBLBLNCFMM(gManual, 1f, NAEEIFNFBBO.DOFPCPKMACA);
		if (NAEEIFNFBBO.CBMHGKFFHJE > 0 || NAEEIFNFBBO.GAABAPFHBPM >= 5)
		{
			gManual.SetActive(value: false);
		}
		LIPNHOMGGHF.DADOHOENFJJ();
		LIPNHOMGGHF.NNMDEFLLNBF = FFCEGMEAIBP.CPAEBBDOGNN;
		if (LIPNHOMGGHF.NNMDEFLLNBF > FFCEGMEAIBP.IOBFNECDOIH.size)
		{
			LIPNHOMGGHF.NNMDEFLLNBF = FFCEGMEAIBP.IOBFNECDOIH.size;
		}
		if (LIPNHOMGGHF.NNMDEFLLNBF == 0 && LIPNHOMGGHF.JAKMHECDDBI() > 0)
		{
			LIPNHOMGGHF.NNMDEFLLNBF = FFCEGMEAIBP.IOBFNECDOIH.size;
		}
		for (int k = 1; k <= FFCEGMEAIBP.IOBFNECDOIH.size; k++)
		{
			HighlightSegment(k);
		}
		if (LIPNHOMGGHF.ONPMBOMLHJM != 26)
		{
			CHLPMKEGJBJ.DNNPEAOCDOG(CHLPMKEGJBJ.CPJAPKAKGEE[1]);
		}
	}

	private void Update()
	{
		LIPNHOMGGHF.PGKOMOIMNJN = LIPNHOMGGHF.NNMDEFLLNBF;
		HKJOAJOKOIJ.NCOEPCFFBJA();
		BJMGCKGNCHO bJMGCKGNCHO = HKJOAJOKOIJ.NAADDLFFIHG[HKJOAJOKOIJ.EMLDNFEIKCK];
		if (LIPNHOMGGHF.JAKMHECDDBI() > 0)
		{
			LIPNHOMGGHF.JCHEJAJJCMJ(bJMGCKGNCHO.IMBKMMOCBBF, bJMGCKGNCHO.PNLIFOBMMGG);
		}
		for (int i = 1; i <= FFCEGMEAIBP.IOBFNECDOIH.size; i++)
		{
			if (LIPNHOMGGHF.CMOMBJMMOBK > 10f && LIPNHOMGGHF.PIEMLEPEDFN == 0 && HKJOAJOKOIJ.EOOBMIDCKIF > 0f && InsideBox(i, HKJOAJOKOIJ.GMCCPOAIBHC, HKJOAJOKOIJ.MINFPCEENFN) > 0 && LIPNHOMGGHF.NNMDEFLLNBF != i)
			{
				LIPNHOMGGHF.NNMDEFLLNBF = i;
			}
			HighlightSegment(i);
		}
		if (LIPNHOMGGHF.NNMDEFLLNBF != LIPNHOMGGHF.PGKOMOIMNJN)
		{
			CHLPMKEGJBJ.DNNPEAOCDOG(CHLPMKEGJBJ.OPFEBOFFGAF[NAEEIFNFBBO.PMEEFNOLAGF(1, 2)], 0f, 0.5f);
		}
		if (preview > 0 && LIPNHOMGGHF.NNMDEFLLNBF != preview)
		{
			ToggleDescription(preview, DMEPNPKLGFG: true);
			preview = 0;
		}
		if (LIPNHOMGGHF.NNMDEFLLNBF >= 1 && LIPNHOMGGHF.NNMDEFLLNBF <= FFCEGMEAIBP.IOBFNECDOIH.size)
		{
			FFCEGMEAIBP.CPAEBBDOGNN = LIPNHOMGGHF.NNMDEFLLNBF;
		}
		if (LIPNHOMGGHF.CMOMBJMMOBK > 10f && LIPNHOMGGHF.PIEMLEPEDFN == 0)
		{
			if ((HKJOAJOKOIJ.EOOBMIDCKIF > 0f && InsideBox(LIPNHOMGGHF.NNMDEFLLNBF, HKJOAJOKOIJ.GMCCPOAIBHC, HKJOAJOKOIJ.MINFPCEENFN) > 0) || (bJMGCKGNCHO.IOIJFFLMBCH[1] + bJMGCKGNCHO.IOIJFFLMBCH[2] + bJMGCKGNCHO.IOIJFFLMBCH[3] + bJMGCKGNCHO.IOIJFFLMBCH[4] != 0 && bJMGCKGNCHO.PBCGIACDENG() == 0))
			{
				if (LIPNHOMGGHF.NNMDEFLLNBF >= 1 && LIPNHOMGGHF.NNMDEFLLNBF <= FFCEGMEAIBP.IOBFNECDOIH.size)
				{
					FFCEGMEAIBP.CPAEBBDOGNN = LIPNHOMGGHF.NNMDEFLLNBF;
					if ((Progress.focDate == Progress.date && FFCEGMEAIBP.IOBFNECDOIH.segment[LIPNHOMGGHF.NNMDEFLLNBF].time == 0) || NAEEIFNFBBO.CBMHGKFFHJE == 0)
					{
						CHLPMKEGJBJ.DNNPEAOCDOG(CHLPMKEGJBJ.OPFEBOFFGAF[3], 1f);
						LIPNHOMGGHF.PIEMLEPEDFN = 1;
						if (HKJOAJOKOIJ.EOOBMIDCKIF == 0f)
						{
							LIPNHOMGGHF.PIEMLEPEDFN = 5;
							HighlightSegment(LIPNHOMGGHF.NNMDEFLLNBF);
						}
					}
					if (FFCEGMEAIBP.IOBFNECDOIH.segment[LIPNHOMGGHF.NNMDEFLLNBF].time > 0)
					{
						ToggleDescription(LIPNHOMGGHF.NNMDEFLLNBF, DMEPNPKLGFG: false);
						preview = LIPNHOMGGHF.NNMDEFLLNBF;
					}
				}
			}
			else if (preview > 0)
			{
				ToggleDescription(preview, DMEPNPKLGFG: true);
				preview = 0;
			}
		}
		if (NAEEIFNFBBO.CBMHGKFFHJE == 0 && LIPNHOMGGHF.PIEMLEPEDFN >= 5)
		{
			if (LIPNHOMGGHF.NNMDEFLLNBF == 1)
			{
				FFCEGMEAIBP.LEFJHPKBCNO(Characters.edit, Characters.fedData[Characters.school].booker, 26);
			}
			if (LIPNHOMGGHF.NNMDEFLLNBF == 2)
			{
				FFCEGMEAIBP.LEFJHPKBCNO(Characters.edit, Characters.fedData[Characters.school].booker);
			}
			if (LIPNHOMGGHF.NNMDEFLLNBF == 3)
			{
				FFCEGMEAIBP.LEFJHPKBCNO(Characters.edit, Characters.fedData[Characters.school].booker, 5);
			}
			if (LIPNHOMGGHF.NNMDEFLLNBF == 4)
			{
				FFCEGMEAIBP.LEFJHPKBCNO(Characters.edit, Characters.fedData[Characters.school].booker, 9);
			}
			if (LIPNHOMGGHF.NNMDEFLLNBF == 5)
			{
				FFCEGMEAIBP.LEFJHPKBCNO(Characters.edit, Characters.fedData[Characters.school].booker, 20);
			}
			if (LIPNHOMGGHF.NNMDEFLLNBF == 6)
			{
				FFCEGMEAIBP.LEFJHPKBCNO(Characters.edit, Characters.fedData[Characters.school].booker, 23);
			}
		}
		if (NAEEIFNFBBO.CBMHGKFFHJE > 0 && LIPNHOMGGHF.PIEMLEPEDFN >= 5 && LIPNHOMGGHF.NNMDEFLLNBF >= 1 && LIPNHOMGGHF.NNMDEFLLNBF <= FFCEGMEAIBP.IOBFNECDOIH.size)
		{
			if (World.location > 1 && Progress.arenaVenue <= 1)
			{
				World.CIEFJFNEEFJ();
			}
			if (FFCEGMEAIBP.CFOHECFGOJG == 0)
			{
				for (int j = 1; j <= FFCEGMEAIBP.EHIDHAPMAKG; j++)
				{
					if (FFCEGMEAIBP.NMMABDGIJNC[j] > 0 && (Characters.c[FFCEGMEAIBP.NMMABDGIJNC[j]].fed != Progress.fed || Characters.c[FFCEGMEAIBP.NMMABDGIJNC[j]].absent != 0))
					{
						FFCEGMEAIBP.CFOHECFGOJG = 1;
					}
				}
			}
			if (FFCEGMEAIBP.CFOHECFGOJG > 0 || FFCEGMEAIBP.IOBFNECDOIH.segment[FFCEGMEAIBP.CPAEBBDOGNN].leftChar > 0 || FFCEGMEAIBP.IOBFNECDOIH.segment[FFCEGMEAIBP.CPAEBBDOGNN].rightChar > 0)
			{
				FFCEGMEAIBP.JELMGJMKKEK(2);
				if (Progress.fed == 8 || (Progress.show[Progress.date] == 4 && Progress.rivalFed == 8))
				{
					FFCEGMEAIBP.JELMGJMKKEK(11);
				}
				if (Progress.show[Progress.date] == 4 && FFCEGMEAIBP.CPAEBBDOGNN == 3)
				{
					FFCEGMEAIBP.JELMGJMKKEK(14);
				}
				FFCEGMEAIBP.NLPNEAAANMO(0);
				World.CIEFJFNEEFJ();
				if (FFCEGMEAIBP.IOBFNECDOIH.segment[FFCEGMEAIBP.CPAEBBDOGNN].leftChar > 0)
				{
					Characters.foc = FFCEGMEAIBP.IOBFNECDOIH.segment[FFCEGMEAIBP.CPAEBBDOGNN].leftChar;
				}
				else
				{
					Characters.foc = Characters.fedData[Progress.fed].GJOGCKNBPIM();
					if (Progress.show[Progress.date] == 4)
					{
						if (FFCEGMEAIBP.CPAEBBDOGNN == 1)
						{
							Characters.foc = Characters.fedData[Progress.fed].champ[1, 1];
						}
						if (FFCEGMEAIBP.CPAEBBDOGNN == 2)
						{
							Characters.foc = Characters.fedData[Progress.fed].champ[2, 1];
						}
						if (FFCEGMEAIBP.CPAEBBDOGNN == 3)
						{
							Characters.foc = Characters.fedData[Progress.fed].champ[4, 1];
						}
						if (FFCEGMEAIBP.CPAEBBDOGNN == 4)
						{
							Characters.foc = Characters.fedData[Progress.fed].champ[3, 1];
						}
						if (FFCEGMEAIBP.CPAEBBDOGNN == 6)
						{
							Characters.foc = Characters.fedData[Progress.fed].booker;
						}
						if (Characters.c[Characters.foc].fed != Progress.fed || Characters.c[Characters.foc].absent != 0)
						{
							Characters.foc = 0;
						}
						if (Characters.foc == 0)
						{
							Characters.foc = Characters.fedData[Progress.fed].GJOGCKNBPIM();
						}
					}
				}
				FFCEGMEAIBP.JHADAFNNIPC(Characters.foc, FFCEGMEAIBP.IOBFNECDOIH.segment[FFCEGMEAIBP.CPAEBBDOGNN].rightChar);
				FFCEGMEAIBP.CFOHECFGOJG = 0;
			}
			LIPNHOMGGHF.PMIIOCMHEAE(14);
		}
		if (confirm > 0)
		{
			confirm++;
			if (confirm > 100 || LIPNHOMGGHF.NNMDEFLLNBF != FFCEGMEAIBP.IOBFNECDOIH.size + 1)
			{
				confirm = 0;
				textDate.text = DescribeContext();
			}
		}
		if (FFCEGMEAIBP.EJBBMLKPNFK[FFCEGMEAIBP.IOBFNECDOIH.size + 1].activeSelf)
		{
			if (LIPNHOMGGHF.CMOMBJMMOBK > 10f && LIPNHOMGGHF.PIEMLEPEDFN == 0)
			{
				int num = 0;
				if (HKJOAJOKOIJ.EOOBMIDCKIF == 1f && Mathf.Abs(HKJOAJOKOIJ.MINFPCEENFN - FFCEGMEAIBP.EJBBMLKPNFK[FFCEGMEAIBP.IOBFNECDOIH.size + 1].transform.position.y) < 25f * NAEEIFNFBBO.PNHIGOBEEBB && Mathf.Abs(HKJOAJOKOIJ.GMCCPOAIBHC - FFCEGMEAIBP.EJBBMLKPNFK[FFCEGMEAIBP.IOBFNECDOIH.size + 1].transform.position.x) < 50f * NAEEIFNFBBO.IADPBBEPJKF)
				{
					LIPNHOMGGHF.NNMDEFLLNBF = FFCEGMEAIBP.IOBFNECDOIH.size + 1;
					num = 1;
				}
				if (LIPNHOMGGHF.NNMDEFLLNBF == FFCEGMEAIBP.IOBFNECDOIH.size + 1 && bJMGCKGNCHO.IOIJFFLMBCH[1] + bJMGCKGNCHO.IOIJFFLMBCH[2] + bJMGCKGNCHO.IOIJFFLMBCH[3] + bJMGCKGNCHO.IOIJFFLMBCH[4] != 0 && bJMGCKGNCHO.PBCGIACDENG() == 0)
				{
					num = 1;
				}
				if (bJMGCKGNCHO.DHBFOHLEFOD[1] + bJMGCKGNCHO.DHBFOHLEFOD[2] != 0)
				{
					LIPNHOMGGHF.NNMDEFLLNBF = FFCEGMEAIBP.IOBFNECDOIH.size + 1;
					num = 1;
				}
				if (num > 0)
				{
					if (confirm == 0)
					{
						CHLPMKEGJBJ.DNNPEAOCDOG(CHLPMKEGJBJ.PBNNKBDGKEH[1], -0.1f);
						confirm = 1;
						textDate.text = "Are you sure you want to broadcast " + FFCEGMEAIBP.IOBFNECDOIH.KECOMKPCMFF() + " segments?";
						if (Progress.show[Progress.date] == 4 && FFCEGMEAIBP.IOBFNECDOIH.KECOMKPCMFF() < FFCEGMEAIBP.IOBFNECDOIH.size)
						{
							textDate.text = FFCEGMEAIBP.IOBFNECDOIH.size - FFCEGMEAIBP.IOBFNECDOIH.KECOMKPCMFF() + " matches remaining...";
						}
					}
					else if (confirm > 10)
					{
						if (Progress.show[Progress.date] == 4 && FFCEGMEAIBP.IOBFNECDOIH.KECOMKPCMFF() < FFCEGMEAIBP.IOBFNECDOIH.size)
						{
							CHLPMKEGJBJ.DNNPEAOCDOG(CHLPMKEGJBJ.LCJFMEAFLBH, 1f);
							confirm = 0;
						}
						else
						{
							CHLPMKEGJBJ.DNNPEAOCDOG(CHLPMKEGJBJ.PBNNKBDGKEH[2], -0.1f);
							LIPNHOMGGHF.PIEMLEPEDFN = 1;
							textDate.text = "Broadcasting " + FFCEGMEAIBP.IOBFNECDOIH.KECOMKPCMFF() + " segments...";
						}
					}
				}
			}
			if (LIPNHOMGGHF.JAKMHECDDBI() > 0 && LIPNHOMGGHF.NNMDEFLLNBF == FFCEGMEAIBP.IOBFNECDOIH.size + 1 && LIPNHOMGGHF.PIEMLEPEDFN == 0)
			{
				gTapeHighlight.SetActive(value: true);
			}
			else
			{
				gTapeHighlight.SetActive(value: false);
			}
			float num2 = 1f;
			if (LIPNHOMGGHF.JAKMHECDDBI() > 0 && LIPNHOMGGHF.NNMDEFLLNBF == FFCEGMEAIBP.IOBFNECDOIH.size + 1 && confirm == 0)
			{
				num2 = 1.25f;
			}
			if (confirm >= 1 && confirm <= 10)
			{
				num2 = 0.75f;
			}
			if (LIPNHOMGGHF.NNMDEFLLNBF == FFCEGMEAIBP.IOBFNECDOIH.size + 1 && LIPNHOMGGHF.PIEMLEPEDFN > 0)
			{
				num2 = 0f;
			}
			MCDCDEBALPI.DLIDABDNHDN(FFCEGMEAIBP.EJBBMLKPNFK[FFCEGMEAIBP.IOBFNECDOIH.size + 1], num2, num2, 0.1f, 0.01f);
			if (LIPNHOMGGHF.PIEMLEPEDFN >= 15 && LIPNHOMGGHF.NNMDEFLLNBF == FFCEGMEAIBP.IOBFNECDOIH.size + 1)
			{
				float num3 = FFCEGMEAIBP.IOBFNECDOIH.EHHFIMCNNDD();
				if (Progress.show[Progress.date] != 4)
				{
					Characters.fedData[Progress.fed].FPLEDLCKLCA(50f + num3 / 100f, Progress.show[Progress.date]);
				}
				Progress.rating[Progress.date] = Mathf.RoundToInt(num3);
				LIPNHOMGGHF.PMIIOCMHEAE(25);
			}
		}
		if (gManual.activeSelf)
		{
			MCDCDEBALPI.DLIDABDNHDN(gManual, 1f, 1f, 0.05f, 0.001f);
			if (LIPNHOMGGHF.CMOMBJMMOBK > 10f && HKJOAJOKOIJ.LMADDGDMBGB == 0f && LIPNHOMGGHF.PIEMLEPEDFN == 0 && HKJOAJOKOIJ.EOOBMIDCKIF == 1f && Mathf.Abs(HKJOAJOKOIJ.MINFPCEENFN - gManual.transform.position.y) < 25f * NAEEIFNFBBO.PNHIGOBEEBB && Mathf.Abs(HKJOAJOKOIJ.GMCCPOAIBHC - gManual.transform.position.x) < 50f * NAEEIFNFBBO.IADPBBEPJKF)
			{
				CHLPMKEGJBJ.DNNPEAOCDOG(CHLPMKEGJBJ.OPFEBOFFGAF[3]);
				HKJOAJOKOIJ.LMADDGDMBGB = 10f;
				Application.OpenURL("http://www.MDickie.com/guides/wempire.pdf");
				MCDCDEBALPI.DLIDABDNHDN(gManual, 0.9f, 0.9f, 1f, 1f);
			}
		}
		if (LIPNHOMGGHF.CMOMBJMMOBK > 10f && LIPNHOMGGHF.PIEMLEPEDFN == 0)
		{
			if (HKJOAJOKOIJ.NAADDLFFIHG[HKJOAJOKOIJ.EMLDNFEIKCK].PBCGIACDENG() != 0 || Input.GetKeyDown(KeyCode.Escape))
			{
				CHLPMKEGJBJ.DNNPEAOCDOG(CHLPMKEGJBJ.AKLKPBJBEBK);
				LIPNHOMGGHF.PIEMLEPEDFN = -1;
			}
			if (HKJOAJOKOIJ.EOOBMIDCKIF == 1f && Mathf.Abs(HKJOAJOKOIJ.MINFPCEENFN - LIPNHOMGGHF.GIBJMFJBELJ.transform.position.y) < 25f * NAEEIFNFBBO.PNHIGOBEEBB && Mathf.Abs(HKJOAJOKOIJ.GMCCPOAIBHC - LIPNHOMGGHF.GIBJMFJBELJ.transform.position.x) < 50f * NAEEIFNFBBO.IADPBBEPJKF)
			{
				CHLPMKEGJBJ.DNNPEAOCDOG(CHLPMKEGJBJ.AKLKPBJBEBK);
				LIPNHOMGGHF.PIEMLEPEDFN = -1;
			}
		}
		if (LIPNHOMGGHF.PIEMLEPEDFN < 0)
		{
			MCDCDEBALPI.MJIGCIEMLHK(LIPNHOMGGHF.GIBJMFJBELJ, 1f);
			LIPNHOMGGHF.NNMDEFLLNBF = 0;
		}
		if (LIPNHOMGGHF.PIEMLEPEDFN <= -5)
		{
			if (NAEEIFNFBBO.CBMHGKFFHJE > 0)
			{
				LIPNHOMGGHF.PMIIOCMHEAE(20);
			}
			else
			{
				LIPNHOMGGHF.PMIIOCMHEAE(1);
			}
		}
		if (NAEEIFNFBBO.CBMHGKFFHJE <= 0)
		{
			return;
		}
		if (LIPNHOMGGHF.ONPMBOMLHJM == LIPNHOMGGHF.FAKHAFKOBPB)
		{
			MCDCDEBALPI.DLIDABDNHDN(gDate, 1f, 1f, 0.05f, 0.001f);
		}
		if (!(LIPNHOMGGHF.CMOMBJMMOBK > 10f) || LIPNHOMGGHF.PIEMLEPEDFN != 0)
		{
			return;
		}
		if ((float)bJMGCKGNCHO.FHBEOIPFFDA + bJMGCKGNCHO.PNGFDALFGLE > 0.5f && Progress.focDate > 1)
		{
			Progress.focDate--;
			LIPNHOMGGHF.PMIIOCMHEAE(12);
		}
		if ((float)bJMGCKGNCHO.OHEIJEDGKLJ + bJMGCKGNCHO.EMJMDDNMFFA > 0.5f && Progress.focDate < Progress.date)
		{
			Progress.focDate++;
			LIPNHOMGGHF.PMIIOCMHEAE(12);
		}
		if (HKJOAJOKOIJ.EOOBMIDCKIF == 1f && Mathf.Abs(HKJOAJOKOIJ.GMCCPOAIBHC - gDate.transform.position.x) < 450f * NAEEIFNFBBO.IADPBBEPJKF && Mathf.Abs(HKJOAJOKOIJ.MINFPCEENFN - gDate.transform.position.y) < 35f * NAEEIFNFBBO.PNHIGOBEEBB)
		{
			if (HKJOAJOKOIJ.GMCCPOAIBHC < (float)(Screen.width / 2) && Progress.focDate > 1)
			{
				Progress.focDate--;
				LIPNHOMGGHF.PMIIOCMHEAE(12);
			}
			if (HKJOAJOKOIJ.GMCCPOAIBHC >= (float)(Screen.width / 2) && Progress.focDate < Progress.date)
			{
				Progress.focDate++;
				LIPNHOMGGHF.PMIIOCMHEAE(12);
			}
		}
	}

	public int AvailableToWork(int GOOKPABIPBC)
	{
		int result = 0;
		if (GOOKPABIPBC > 0)
		{
			result = 1;
			if (Characters.c[GOOKPABIPBC].absent != 0)
			{
				result = 0;
			}
		}
		return result;
	}

	public string DescribeContext()
	{
		string text = "Training Schedule:";
		if (NAEEIFNFBBO.CBMHGKFFHJE > 0)
		{
			text = Progress.CNAMECMHPLK(Progress.focDate, Progress.year);
			if (Progress.show[Progress.focDate] > 0)
			{
				if (Progress.territory[Progress.focDate] > 0)
				{
					text = text + " @ " + Atlas.name[Progress.territory[Progress.focDate]];
				}
				if (Progress.attendance[Progress.focDate] > 0)
				{
					text = text + " (" + NAEEIFNFBBO.OHLEIAPHGOH("", Progress.attendance[Progress.focDate]) + ")";
				}
			}
		}
		return text;
	}

	public void DescribeSegment(int CPAEBBDOGNN)
	{
		_ = FFCEGMEAIBP.EJBBMLKPNFK[CPAEBBDOGNN];
		if (FFCEGMEAIBP.IOBFNECDOIH.segment[CPAEBBDOGNN].time == 0 && FFCEGMEAIBP.IOBFNECDOIH.segment[CPAEBBDOGNN].leftChar + FFCEGMEAIBP.IOBFNECDOIH.segment[CPAEBBDOGNN].rightChar == 0)
		{
			textContext[CPAEBBDOGNN].text = FFCEGMEAIBP.IOBFNECDOIH.LLGKMFDLEJC(CPAEBBDOGNN);
			gMatch[CPAEBBDOGNN].SetActive(value: false);
			gLeft[CPAEBBDOGNN].SetActive(value: false);
			gRight[CPAEBBDOGNN].SetActive(value: false);
			gRating[CPAEBBDOGNN].SetActive(value: false);
			return;
		}
		textMatch[CPAEBBDOGNN].text = FFCEGMEAIBP.IOBFNECDOIH.segment[CPAEBBDOGNN].match;
		textMatch[CPAEBBDOGNN].color = new Color(0.3f, 0.4f, 0.5f);
		textContext[CPAEBBDOGNN].text = "v";
		textLeft[CPAEBBDOGNN].text = FFCEGMEAIBP.IOBFNECDOIH.segment[CPAEBBDOGNN].leftName;
		if (FFCEGMEAIBP.IOBFNECDOIH.segment[CPAEBBDOGNN].time == 0 && FFCEGMEAIBP.IOBFNECDOIH.segment[CPAEBBDOGNN].leftChar == 0)
		{
			textLeft[CPAEBBDOGNN].text = "???";
		}
		textRight[CPAEBBDOGNN].text = FFCEGMEAIBP.IOBFNECDOIH.segment[CPAEBBDOGNN].rightName;
		if (FFCEGMEAIBP.IOBFNECDOIH.segment[CPAEBBDOGNN].time == 0 && FFCEGMEAIBP.IOBFNECDOIH.segment[CPAEBBDOGNN].rightChar == 0)
		{
			textRight[CPAEBBDOGNN].text = "???";
		}
		if (FFCEGMEAIBP.IOBFNECDOIH.segment[CPAEBBDOGNN].winner == 0)
		{
			textLeft[CPAEBBDOGNN].color = new Color(0f, 0f, 0f);
			textRight[CPAEBBDOGNN].color = new Color(0f, 0f, 0f);
		}
		else
		{
			if (FFCEGMEAIBP.IOBFNECDOIH.segment[CPAEBBDOGNN].winner == FFCEGMEAIBP.IOBFNECDOIH.segment[CPAEBBDOGNN].leftChar)
			{
				textLeft[CPAEBBDOGNN].color = new Color(0.2f, 0.4f, 0.2f);
				textRight[CPAEBBDOGNN].color = new Color(0.4f, 0.2f, 0.2f);
			}
			if (FFCEGMEAIBP.IOBFNECDOIH.segment[CPAEBBDOGNN].winner == FFCEGMEAIBP.IOBFNECDOIH.segment[CPAEBBDOGNN].rightChar)
			{
				textLeft[CPAEBBDOGNN].color = new Color(0.4f, 0.2f, 0.2f);
				textRight[CPAEBBDOGNN].color = new Color(0.2f, 0.4f, 0.2f);
			}
		}
		float num = 5f;
		num += 256f * ((float)FFCEGMEAIBP.IOBFNECDOIH.segment[CPAEBBDOGNN].rating / 5250f);
		RectTransform component = gRating[CPAEBBDOGNN].transform.Find("Mask").GetComponent<RectTransform>();
		component.sizeDelta = new Vector2(num, component.sizeDelta.y);
		gRating[CPAEBBDOGNN].transform.localPosition = new Vector3((261f - num) / 2f * gRating[CPAEBBDOGNN].transform.localScale.x, gRating[CPAEBBDOGNN].transform.localPosition.y, 1f);
		if (Progress.show[Progress.focDate] == 4)
		{
			gRating[CPAEBBDOGNN].SetActive(value: false);
		}
	}

	public void ToggleDescription(int CPAEBBDOGNN, bool DMEPNPKLGFG)
	{
		_ = FFCEGMEAIBP.EJBBMLKPNFK[CPAEBBDOGNN];
		if (FFCEGMEAIBP.IOBFNECDOIH.segment[CPAEBBDOGNN].time > 0)
		{
			if (!DMEPNPKLGFG)
			{
				textContext[CPAEBBDOGNN].text = "'..." + FFCEGMEAIBP.IOBFNECDOIH.segment[LIPNHOMGGHF.NNMDEFLLNBF].result + ".'";
			}
			else
			{
				textContext[CPAEBBDOGNN].text = "v";
			}
			gMatch[CPAEBBDOGNN].SetActive(DMEPNPKLGFG);
			gLeft[CPAEBBDOGNN].SetActive(DMEPNPKLGFG);
			gRight[CPAEBBDOGNN].SetActive(DMEPNPKLGFG);
			gRating[CPAEBBDOGNN].SetActive(DMEPNPKLGFG);
			if (Progress.show[Progress.focDate] == 4)
			{
				gRating[CPAEBBDOGNN].SetActive(value: false);
			}
		}
	}

	public int InsideBox(int KJELLNJFNGO, float MMBJPONJJGM, float EJOKLBHLEEJ)
	{
		int result = 0;
		if (KJELLNJFNGO > 0 && KJELLNJFNGO <= FFCEGMEAIBP.IOBFNECDOIH.size && Mathf.Abs(EJOKLBHLEEJ - FFCEGMEAIBP.EJBBMLKPNFK[KJELLNJFNGO].transform.position.y) < FFCEGMEAIBP.EJBBMLKPNFK[KJELLNJFNGO].GetComponent<RectTransform>().rect.height * 0.485f * NAEEIFNFBBO.PNHIGOBEEBB && Mathf.Abs(MMBJPONJJGM - FFCEGMEAIBP.EJBBMLKPNFK[KJELLNJFNGO].transform.position.x) < FFCEGMEAIBP.EJBBMLKPNFK[KJELLNJFNGO].GetComponent<RectTransform>().rect.width * 0.485f * NAEEIFNFBBO.IADPBBEPJKF)
		{
			result = 1;
		}
		return result;
	}

	public void HighlightSegment(int CPAEBBDOGNN)
	{
		GameObject gameObject = FFCEGMEAIBP.EJBBMLKPNFK[CPAEBBDOGNN];
		if (LIPNHOMGGHF.NNMDEFLLNBF == CPAEBBDOGNN)
		{
			if (LIPNHOMGGHF.JAKMHECDDBI() > 0 && LIPNHOMGGHF.PIEMLEPEDFN >= 5)
			{
				MCDCDEBALPI.BBLJCJMDDLO(gameObject, 1f, 1f, 1f);
			}
			else
			{
				MCDCDEBALPI.BBLJCJMDDLO(gameObject, 1f, 0.9f, 0.1f);
			}
			gameObject.GetComponent<Outline>().enabled = true;
			gameObject.transform.SetAsLastSibling();
		}
		else
		{
			MCDCDEBALPI.BBLJCJMDDLO(gameObject, 0f, 0f, 0f);
			gameObject.GetComponent<Outline>().enabled = false;
		}
	}
}

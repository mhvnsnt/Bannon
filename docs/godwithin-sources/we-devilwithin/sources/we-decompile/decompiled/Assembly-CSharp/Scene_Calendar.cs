using UnityEngine;
using UnityEngine.UI;

public class Scene_Calendar : MonoBehaviour
{
	public GameObject gRetirePrompt;

	public GameObject gFed;

	public Image gBG;

	public GameObject[] gMonth = (GameObject[])(object)new GameObject[13];

	public GameObject[] gMonthHighlight = (GameObject[])(object)new GameObject[13];

	public GameObject[] gWeekHighlight = (GameObject[])(object)new GameObject[13];

	public GameObject[] gWeekPrompts = (GameObject[])(object)new GameObject[13];

	public GameObject[,] gWeek = new GameObject[13, 5];

	public GameObject[,] gWeekIcon = new GameObject[13, 5];

	public GameObject[] gDeadline = (GameObject[])(object)new GameObject[13];

	public int flashTim;

	public float calendarY;

	public float monthSpacing;

	public float scrollX;

	public float scrollTX;

	public float scrollSpeedX;

	public float scrollDelay;

	public int oldDate = -1;

	public GameObject gEventSummary;

	public Text[] textLine = (Text[])(object)new Text[3];

	public string[] lineString = new string[3];

	public Color[] lineColour = (Color[])(object)new Color[3];

	public GameObject gRuleSummary;

	public Text[] textRule = (Text[])(object)new Text[3];

	public int exitRequest;

	private void Start()
	{
		//IL_014b: Unknown result type (might be due to invalid IL or missing references)
		//IL_01ab: Unknown result type (might be due to invalid IL or missing references)
		//IL_016f: Unknown result type (might be due to invalid IL or missing references)
		//IL_0179: Unknown result type (might be due to invalid IL or missing references)
		//IL_07fd: Unknown result type (might be due to invalid IL or missing references)
		//IL_0802: Unknown result type (might be due to invalid IL or missing references)
		//IL_080c: Unknown result type (might be due to invalid IL or missing references)
		//IL_0811: Unknown result type (might be due to invalid IL or missing references)
		//IL_081d: Unknown result type (might be due to invalid IL or missing references)
		//IL_0823: Unknown result type (might be due to invalid IL or missing references)
		//IL_0829: Unknown result type (might be due to invalid IL or missing references)
		//IL_084f: Unknown result type (might be due to invalid IL or missing references)
		//IL_0859: Unknown result type (might be due to invalid IL or missing references)
		//IL_086f: Unknown result type (might be due to invalid IL or missing references)
		//IL_0879: Unknown result type (might be due to invalid IL or missing references)
		//IL_0546: Unknown result type (might be due to invalid IL or missing references)
		LIPNHOMGGHF.NMGIGLPKPCM(20);
		LIPNHOMGGHF.LODNAHGPBED();
		Progress.FNIEOAKDNKE();
		Progress.focDate = Progress.date;
		Characters.foc = Characters.star;
		Progress.fed = Characters.c[Characters.foc].fed;
		Characters.fed = Progress.fed;
		if (NAEEIFNFBBO.CBMHGKFFHJE == 1 && Progress.show[Progress.date] > 0 && (FFCEGMEAIBP.LAJPKLHLDDJ == 0 || FFCEGMEAIBP.HNOLAHDEFDK == 0))
		{
			FFCEGMEAIBP.JELMGJMKKEK(2);
			FFCEGMEAIBP.NLPNEAAANMO(0);
			FFCEGMEAIBP.JHADAFNNIPC(0);
			FFCEGMEAIBP.LAJPKLHLDDJ = FFCEGMEAIBP.NMMABDGIJNC[1];
			FFCEGMEAIBP.HNOLAHDEFDK = FFCEGMEAIBP.NMMABDGIJNC[2];
		}
		calendarY = 50f * NAEEIFNFBBO.DOFPCPKMACA;
		monthSpacing = 425f;
		if (NAEEIFNFBBO.DOFPCPKMACA < 1f)
		{
			monthSpacing *= NAEEIFNFBBO.DOFPCPKMACA;
		}
		scrollTX = (float)Progress.PAFPKEILCDE(Progress.focDate) * (0f - monthSpacing);
		scrollX = scrollTX;
		for (int i = 1; i <= 12; i++)
		{
			gMonth[i] = Object.Instantiate<GameObject>(MCDCDEBALPI.CNPMFFKJFBM);
			((Object)gMonth[i]).name = "Month " + i.ToString("00");
			gMonth[i].transform.localScale = new Vector3(0.9f, 0.9f, 0f);
			if (NAEEIFNFBBO.DOFPCPKMACA < 1f)
			{
				Transform transform = gMonth[i].transform;
				transform.localScale *= NAEEIFNFBBO.DOFPCPKMACA;
			}
			gMonth[i].transform.position = new Vector3((float)i * monthSpacing + scrollX, calendarY, 0f);
			gMonth[i].transform.SetParent(LIPNHOMGGHF.JPABICKOAEO.transform, false);
			((Component)gMonth[i].transform.Find("Title")).gameObject.GetComponent<Text>().text = Progress.LAKCOMFCBKL(i) + " " + Progress.year;
			gMonthHighlight[i] = ((Component)gMonth[i].transform.Find("Month Highlight")).gameObject;
			gWeekHighlight[i] = ((Component)gMonth[i].transform.Find("Week Highlight")).gameObject;
			gWeekPrompts[i] = ((Component)gWeekHighlight[i].transform.Find("Prompts")).gameObject;
			LIPNHOMGGHF.GPBLLAFNAFC(gWeekPrompts[i]);
			if (i != Progress.PAFPKEILCDE(Progress.focDate))
			{
				gMonthHighlight[i].SetActive(false);
				gWeekHighlight[i].SetActive(false);
			}
			if (i != Progress.PAFPKEILCDE(Progress.date))
			{
				MCDCDEBALPI.BBLJCJMDDLO(gMonth[i], 0.75f, 0.75f, 0.75f);
			}
			gDeadline[i] = ((Component)gMonth[i].transform.Find("Deadline")).gameObject;
			gDeadline[i].SetActive(false);
			for (int j = 1; j <= 4; j++)
			{
				int num = Progress.ICNGJHENMEN(i, j);
				gWeek[i, j] = ((Component)gMonth[i].transform.Find("Week" + j.ToString("00"))).gameObject;
				gWeekIcon[i, j] = ((Component)gWeek[i, j].transform.Find("Icon")).gameObject;
				if (Progress.show[num] == -2)
				{
					gWeekIcon[i, j].GetComponent<Image>().sprite = MCDCDEBALPI.JFOFCHHMJEP;
				}
				else if (Progress.CLLCHJGBOFO(num) > 0)
				{
					gWeekIcon[i, j].GetComponent<Image>().sprite = MCDCDEBALPI.ONJEOHBIDBD;
				}
				else
				{
					gWeekIcon[i, j].GetComponent<Image>().sprite = MCDCDEBALPI.FKMHIJMJGGO[Progress.show[num]];
				}
				if (num != Progress.date)
				{
					MCDCDEBALPI.BBLJCJMDDLO(gWeek[i, j], 0.75f, 0.75f, 0.75f);
					MCDCDEBALPI.BBLJCJMDDLO(gWeekIcon[i, j], 0.75f, 0.75f, 0.75f);
				}
				if ((NAEEIFNFBBO.CBMHGKFFHJE == 1 || Progress.show[num] == -2) && (num < Progress.date || (num == Progress.date && Progress.progress > 10)))
				{
					if (Progress.result[num] < 0)
					{
						MCDCDEBALPI.BBLJCJMDDLO(gWeek[i, j], 1f, 0.25f, 0.25f);
						MCDCDEBALPI.BBLJCJMDDLO(gWeekIcon[i, j], 1f, 0.25f, 0.25f);
					}
					if (Progress.result[num] > 0)
					{
						MCDCDEBALPI.BBLJCJMDDLO(gWeek[i, j], 0.25f, 1f, 0.25f);
						MCDCDEBALPI.BBLJCJMDDLO(gWeekIcon[i, j], 0.25f, 1f, 0.25f);
					}
				}
				if (num == Progress.focDate)
				{
					gWeekHighlight[i].SetActive(true);
					gWeekHighlight[i].transform.localPosition = gWeek[i, j].transform.localPosition;
					if (HKJOAJOKOIJ.NAADDLFFIHG[HKJOAJOKOIJ.EMLDNFEIKCK].BPJFLJPKKJK <= 1 || NAEEIFNFBBO.JAGLANAHLMB == 0)
					{
						gWeekPrompts[i].SetActive(false);
					}
				}
				DepictCard(gWeek[i, j], num);
			}
		}
		NJBJIIIACEP.PIMGMPBCODM(3);
		Characters.BHJOGCIDMII(Characters.foc);
		for (int k = 1; k <= NJBJIIIACEP.NBBBLJDBLNM; k++)
		{
			NJBJIIIACEP.OAAMGFLINOB[k].ICGNAJFLAHL(k, Characters.profileChar[k], Characters.profileRole[k]);
			DFOGOCNBECG dFOGOCNBECG = NJBJIIIACEP.OAAMGFLINOB[k];
			dFOGOCNBECG.NLDPMDNKGIC = 0;
			dFOGOCNBECG.NJDGEELLAKG = -(6 - 2 * k);
			dFOGOCNBECG.FNNBCDPJBIO = 16.9f + 0.1f * (float)k;
			dFOGOCNBECG.BMFDFFLPBOJ = 1 - k;
			dFOGOCNBECG.NJDGEELLAKG *= NAEEIFNFBBO.JHECHHGBFEK;
			if (Characters.profileChar[k] == 0)
			{
				dFOGOCNBECG.PCNHIIPBNEK[0].SetActive(false);
			}
		}
		JFLEBEBCGFA.GBENKOEOEGF();
		LIPNHOMGGHF.BCKLOCJPIMD = 0;
		if (NAEEIFNFBBO.CBMHGKFFHJE == 2)
		{
			GameObject.Find("Profile").SetActive(false);
			Characters.BGGLAOEGEAH(Progress.fed);
			Characters.gFedProfile.transform.SetAsLastSibling();
			if (NAEEIFNFBBO.DOFPCPKMACA < 1f)
			{
				MCDCDEBALPI.AOBLBLNCFMM(Characters.gFedProfile, 1f, (NAEEIFNFBBO.DOFPCPKMACA + 1f) / 2f);
			}
			if (NAEEIFNFBBO.DOFPCPKMACA > 1f)
			{
				MCDCDEBALPI.AOBLBLNCFMM(Characters.gFedProfile, 1f, NAEEIFNFBBO.DOFPCPKMACA);
			}
		}
		else
		{
			GameObject.Find("Fed Profile").SetActive(false);
			Characters.IDGMJPFGHPA();
			Characters.ACAEDFNBMEP(Characters.foc);
			Characters.gProfile.transform.SetAsLastSibling();
			if (NAEEIFNFBBO.DOFPCPKMACA < 1f)
			{
				MCDCDEBALPI.AOBLBLNCFMM(Characters.gProfile, 1f, (NAEEIFNFBBO.DOFPCPKMACA + 1f) / 2f);
			}
			if (NAEEIFNFBBO.DOFPCPKMACA > 1f)
			{
				MCDCDEBALPI.AOBLBLNCFMM(Characters.gProfile, 1f, NAEEIFNFBBO.DOFPCPKMACA);
			}
		}
		gFed.GetComponent<Image>().sprite = MCDCDEBALPI.HJMMBCFGCKA[Characters.fed];
		if (NAEEIFNFBBO.DOFPCPKMACA < 1f)
		{
			MCDCDEBALPI.AOBLBLNCFMM(gFed, 1f, (NAEEIFNFBBO.DOFPCPKMACA + 1f) / 2f);
		}
		if (NAEEIFNFBBO.DOFPCPKMACA > 1f)
		{
			MCDCDEBALPI.AOBLBLNCFMM(gFed, 1f, NAEEIFNFBBO.DOFPCPKMACA);
		}
		Color val = Color.Lerp(new Color(Characters.fedData[Characters.fed].colourR, Characters.fedData[Characters.fed].colourG, Characters.fedData[Characters.fed].colourB), Color.white, 0.75f);
		MCDCDEBALPI.BBLJCJMDDLO(((Component)gBG).gameObject, val.r, val.g, val.b);
		if (NAEEIFNFBBO.DOFPCPKMACA < 1f)
		{
			Transform transform2 = gEventSummary.transform;
			transform2.localScale *= NAEEIFNFBBO.DOFPCPKMACA;
			Transform transform3 = gRuleSummary.transform;
			transform3.localScale *= NAEEIFNFBBO.DOFPCPKMACA;
			if (NAEEIFNFBBO.DOFPCPKMACA < 1f)
			{
				MCDCDEBALPI.AOBLBLNCFMM(gEventSummary, 1f, NAEEIFNFBBO.DOFPCPKMACA);
				MCDCDEBALPI.AOBLBLNCFMM(gRuleSummary, 1f, NAEEIFNFBBO.DOFPCPKMACA);
			}
			textRule[1].text = FFCEGMEAIBP.PINELIAMNBN(1);
			textRule[2].text = FFCEGMEAIBP.PINELIAMNBN(2);
			gRuleSummary.SetActive(false);
		}
		LIPNHOMGGHF.ICGNAJFLAHL();
		if (LIPNHOMGGHF.BCKLOCJPIMD != 3)
		{
			if (LIPNHOMGGHF.ONPMBOMLHJM == 11)
			{
				LIPNHOMGGHF.NNMDEFLLNBF = 1;
			}
			if (LIPNHOMGGHF.ONPMBOMLHJM == 29 || LIPNHOMGGHF.ONPMBOMLHJM == 60)
			{
				LIPNHOMGGHF.NNMDEFLLNBF = 2;
			}
			if (LIPNHOMGGHF.ONPMBOMLHJM == 27)
			{
				LIPNHOMGGHF.NNMDEFLLNBF = 3;
			}
		}
	}

	private void Update()
	{
		//IL_0233: Unknown result type (might be due to invalid IL or missing references)
		//IL_0376: Unknown result type (might be due to invalid IL or missing references)
		//IL_03f6: Unknown result type (might be due to invalid IL or missing references)
		//IL_04ac: Unknown result type (might be due to invalid IL or missing references)
		//IL_0429: Unknown result type (might be due to invalid IL or missing references)
		//IL_0570: Unknown result type (might be due to invalid IL or missing references)
		//IL_057f: Unknown result type (might be due to invalid IL or missing references)
		//IL_068c: Unknown result type (might be due to invalid IL or missing references)
		//IL_06b9: Unknown result type (might be due to invalid IL or missing references)
		//IL_08f8: Unknown result type (might be due to invalid IL or missing references)
		//IL_0925: Unknown result type (might be due to invalid IL or missing references)
		//IL_09c8: Unknown result type (might be due to invalid IL or missing references)
		//IL_0962: Unknown result type (might be due to invalid IL or missing references)
		//IL_096c: Unknown result type (might be due to invalid IL or missing references)
		//IL_07aa: Unknown result type (might be due to invalid IL or missing references)
		//IL_07d1: Unknown result type (might be due to invalid IL or missing references)
		//IL_0a1d: Unknown result type (might be due to invalid IL or missing references)
		//IL_0a49: Unknown result type (might be due to invalid IL or missing references)
		int fed = Characters.fed;
		int foc = Characters.foc;
		HKJOAJOKOIJ.NCOEPCFFBJA();
		BJMGCKGNCHO bJMGCKGNCHO = HKJOAJOKOIJ.NAADDLFFIHG[HKJOAJOKOIJ.EMLDNFEIKCK];
		LIPNHOMGGHF.PIELJFKJFKF();
		for (int i = 1; i <= LIPNHOMGGHF.HOAOLPGEBKJ; i++)
		{
			if (LIPNHOMGGHF.FKANHDIMMBJ[i].CLMDCNDEBGD == 0f || LIPNHOMGGHF.PIEMLEPEDFN != 0)
			{
				continue;
			}
			if (i < 4 || (Progress.focDate == Progress.date && HKJOAJOKOIJ.LMADDGDMBGB == 0f) || (NAEEIFNFBBO.CBMHGKFFHJE == 2 && Progress.show[Progress.focDate] > 0 && Progress.focDate <= Progress.date && HKJOAJOKOIJ.LMADDGDMBGB == 0f))
			{
				CHLPMKEGJBJ.DNNPEAOCDOG(CHLPMKEGJBJ.PAJJMPLBDPL, 1f);
				LIPNHOMGGHF.PIEMLEPEDFN = 1;
				continue;
			}
			if (HKJOAJOKOIJ.LMADDGDMBGB == 0f)
			{
				CHLPMKEGJBJ.DNNPEAOCDOG(CHLPMKEGJBJ.AOBGGJFFPIC, 1f);
				HKJOAJOKOIJ.LMADDGDMBGB = 10f;
			}
			Progress.focDate = Progress.date;
			scrollDelay = 0f;
		}
		LIPNHOMGGHF.BBICLKGGIGB();
		if ((float)bJMGCKGNCHO.FHBEOIPFFDA + bJMGCKGNCHO.PNGFDALFGLE > 0.5f && HKJOAJOKOIJ.LMADDGDMBGB == 0f && Progress.focDate > 1)
		{
			Progress.focDate--;
			scrollDelay = 0f;
			CHLPMKEGJBJ.DNNPEAOCDOG(CHLPMKEGJBJ.ONLPNAANOAH, 1f);
			HKJOAJOKOIJ.LMADDGDMBGB = 8f;
		}
		if ((float)bJMGCKGNCHO.OHEIJEDGKLJ + bJMGCKGNCHO.EMJMDDNMFFA > 0.5f && HKJOAJOKOIJ.LMADDGDMBGB == 0f && Progress.focDate < 48)
		{
			Progress.focDate++;
			scrollDelay = 0f;
			CHLPMKEGJBJ.DNNPEAOCDOG(CHLPMKEGJBJ.ONLPNAANOAH, 1f);
			HKJOAJOKOIJ.LMADDGDMBGB = 8f;
		}
		if (bJMGCKGNCHO.DHBFOHLEFOD[2] > 0 && LIPNHOMGGHF.PIEMLEPEDFN == 0)
		{
			CHLPMKEGJBJ.DNNPEAOCDOG(CHLPMKEGJBJ.PAJJMPLBDPL, 1f);
			Progress.focDate = Progress.date;
			scrollDelay = 0f;
			LIPNHOMGGHF.PIEMLEPEDFN = 1;
			LIPNHOMGGHF.NNMDEFLLNBF = LIPNHOMGGHF.HOAOLPGEBKJ;
			LIPNHOMGGHF.BBICLKGGIGB();
		}
		if (HKJOAJOKOIJ.EOOBMIDCKIF > 1f && Mathf.Abs(HKJOAJOKOIJ.NAHLPJKCPAO - gMonth[1].transform.position.y) < 90f * NAEEIFNFBBO.PNHIGOBEEBB)
		{
			scrollSpeedX = (HKJOAJOKOIJ.GMCCPOAIBHC - HKJOAJOKOIJ.AOLDBFNCPBD) / NAEEIFNFBBO.IADPBBEPJKF;
			scrollDelay = 100f;
		}
		if (scrollDelay <= 0f)
		{
			scrollTX = (float)Progress.PAFPKEILCDE(Progress.focDate) * (0f - monthSpacing);
			scrollX = NAEEIFNFBBO.IFDOICDHAFC(scrollX, scrollTX, 0.05f, 1f);
		}
		else
		{
			scrollX += scrollSpeedX;
			scrollSpeedX = NAEEIFNFBBO.IFDOICDHAFC(scrollSpeedX, 0f, 0.05f, 0.001f);
			scrollDelay -= 1f;
		}
		if (scrollX < 0f - 12f * monthSpacing)
		{
			scrollX = 0f - 12f * monthSpacing;
		}
		if (scrollX > 0f - monthSpacing)
		{
			scrollX = 0f - monthSpacing;
		}
		for (int j = 1; j <= 12; j++)
		{
			gMonth[j].transform.localPosition = new Vector3((float)j * monthSpacing + scrollX, calendarY, 0f);
			gMonthHighlight[j].SetActive(false);
			gWeekHighlight[j].SetActive(false);
			for (int k = 1; k <= 4; k++)
			{
				int num = Progress.ICNGJHENMEN(j, k);
				float num2 = 50f;
				if (NAEEIFNFBBO.DOFPCPKMACA < 1f)
				{
					num2 *= NAEEIFNFBBO.DOFPCPKMACA;
				}
				if (HKJOAJOKOIJ.EOOBMIDCKIF == 1f && Mathf.Abs(HKJOAJOKOIJ.NAHLPJKCPAO - gWeek[j, k].transform.position.y) < num2 * NAEEIFNFBBO.PNHIGOBEEBB && Mathf.Abs(HKJOAJOKOIJ.OLGCBGHOKDA - gWeek[j, k].transform.position.x) < num2 * NAEEIFNFBBO.IADPBBEPJKF)
				{
					if (Progress.focDate != num)
					{
						CHLPMKEGJBJ.DNNPEAOCDOG(CHLPMKEGJBJ.ONLPNAANOAH, 1f);
					}
					Progress.focDate = num;
					scrollDelay = 0f;
				}
				if (num == Progress.focDate)
				{
					gWeekHighlight[j].SetActive(true);
					gWeekHighlight[j].transform.localPosition = gWeek[j, k].transform.localPosition;
					if (HKJOAJOKOIJ.NAADDLFFIHG[HKJOAJOKOIJ.EMLDNFEIKCK].BPJFLJPKKJK <= 1 || NAEEIFNFBBO.JAGLANAHLMB == 0)
					{
						gWeekPrompts[j].SetActive(false);
					}
				}
			}
			if (j == Progress.PAFPKEILCDE(Progress.focDate))
			{
				gMonthHighlight[j].SetActive(true);
			}
			if (Progress.mission > 0)
			{
				if (j == Progress.PAFPKEILCDE(Progress.missionDeadline) && flashTim >= 15)
				{
					gDeadline[j].SetActive(true);
					float num3 = Progress.CLNPDMEMOCP(Progress.missionDeadline) * 104 - 312;
					gDeadline[j].transform.localPosition = new Vector3(num3, gDeadline[j].transform.localPosition.y, 0f);
				}
				else
				{
					gDeadline[j].SetActive(false);
				}
			}
		}
		flashTim++;
		if (flashTim >= 30)
		{
			flashTim = 0;
		}
		if (NAEEIFNFBBO.CBMHGKFFHJE == 1 && Progress.focDate != oldDate && Progress.match[Progress.focDate] > 0)
		{
			Progress.MGPKKCMAAGE(Progress.focDate);
			textRule[1].text = FFCEGMEAIBP.PINELIAMNBN(1);
			textRule[2].text = FFCEGMEAIBP.PINELIAMNBN(2);
		}
		oldDate = Progress.focDate;
		int num4 = 0;
		if (NAEEIFNFBBO.CBMHGKFFHJE == 1 && Progress.focDate >= Progress.date && Progress.show[Progress.focDate] > 0 && Progress.match[Progress.focDate] > 0)
		{
			if (HKJOAJOKOIJ.EOOBMIDCKIF > 0f && LIPNHOMGGHF.CMOMBJMMOBK > 10f && Mathf.Abs(HKJOAJOKOIJ.GMCCPOAIBHC - gRuleSummary.transform.position.x) < 500f * NAEEIFNFBBO.IADPBBEPJKF && Mathf.Abs(HKJOAJOKOIJ.MINFPCEENFN - gRuleSummary.transform.position.y) < 40f * NAEEIFNFBBO.PNHIGOBEEBB)
			{
				num4 = 1;
			}
			if (bJMGCKGNCHO.IOIJFFLMBCH[1] != 0)
			{
				num4 = 1;
			}
		}
		if (num4 > 0)
		{
			gEventSummary.SetActive(false);
			gRuleSummary.SetActive(true);
		}
		else
		{
			gRuleSummary.SetActive(false);
			gEventSummary.SetActive(true);
			DescribeEvent();
		}
		Characters.foc = Characters.star;
		if (NAEEIFNFBBO.CBMHGKFFHJE == 1 && Progress.show[Progress.focDate] > 0 && Progress.opponent[Progress.focDate] > 0 && Progress.gimmick[Progress.focDate] != 24)
		{
			if (bJMGCKGNCHO.IOIJFFLMBCH[1] != 0)
			{
				Characters.foc = Progress.opponent[Progress.focDate];
			}
			if (HKJOAJOKOIJ.EOOBMIDCKIF > 0f && LIPNHOMGGHF.CMOMBJMMOBK > 10f && HKJOAJOKOIJ.GMCCPOAIBHC > Characters.gProfile.transform.position.x - 300f * NAEEIFNFBBO.IADPBBEPJKF && HKJOAJOKOIJ.MINFPCEENFN > Characters.gProfile.transform.position.y - 100f * NAEEIFNFBBO.PNHIGOBEEBB)
			{
				Characters.foc = Progress.opponent[Progress.focDate];
			}
		}
		DFOGOCNBECG dFOGOCNBECG = NJBJIIIACEP.OAAMGFLINOB[1];
		if (Characters.foc != foc)
		{
			Characters.BHJOGCIDMII(Characters.foc);
			for (int l = 1; l <= NJBJIIIACEP.NBBBLJDBLNM; l++)
			{
				dFOGOCNBECG = NJBJIIIACEP.OAAMGFLINOB[l];
				if (Characters.profileChar[l] > 0)
				{
					dFOGOCNBECG.PCNHIIPBNEK[0].SetActive(true);
					dFOGOCNBECG.FIEMGOLBHIO = Characters.profileRole[l];
					dFOGOCNBECG.IIAHHOIOBMF(Characters.profileChar[l]);
				}
				else
				{
					dFOGOCNBECG.PCNHIIPBNEK[0].SetActive(false);
				}
			}
			JFLEBEBCGFA.GBENKOEOEGF();
			if (NAEEIFNFBBO.CBMHGKFFHJE == 1)
			{
				Characters.ACAEDFNBMEP(Characters.foc);
			}
		}
		Characters.fed = Characters.c[Characters.foc].fed;
		if (Characters.fed != fed)
		{
			gFed.GetComponent<Image>().sprite = MCDCDEBALPI.HJMMBCFGCKA[Characters.fed];
		}
		if (HKJOAJOKOIJ.EOOBMIDCKIF == 1f && LIPNHOMGGHF.PIEMLEPEDFN == 0 && Mathf.Abs(HKJOAJOKOIJ.GMCCPOAIBHC - gFed.transform.position.x) < 160f * NAEEIFNFBBO.IADPBBEPJKF && Mathf.Abs(HKJOAJOKOIJ.MINFPCEENFN - gFed.transform.position.y) < 85f * NAEEIFNFBBO.PNHIGOBEEBB)
		{
			CHLPMKEGJBJ.DNNPEAOCDOG(CHLPMKEGJBJ.PAJJMPLBDPL, 1f);
			Transform transform = gFed.transform;
			transform.localScale *= 1.1f;
			LIPNHOMGGHF.PIEMLEPEDFN = 5;
			LIPNHOMGGHF.NNMDEFLLNBF = 1;
		}
		for (int m = 1; m <= NJBJIIIACEP.NBBBLJDBLNM; m++)
		{
			if (Characters.profileChar[m] > 0)
			{
				dFOGOCNBECG = NJBJIIIACEP.OAAMGFLINOB[m];
				dFOGOCNBECG.NNNNEHCGICG();
				dFOGOCNBECG.BBICLKGGIGB();
				dFOGOCNBECG.PCNHIIPBNEK[0].transform.eulerAngles = new Vector3(8f, 345f, -2f);
			}
		}
		if (LIPNHOMGGHF.CMOMBJMMOBK > 10f && LIPNHOMGGHF.PIEMLEPEDFN == 0)
		{
			int num5 = exitRequest;
			if (HKJOAJOKOIJ.EOOBMIDCKIF > 0f && Mathf.Abs(HKJOAJOKOIJ.MINFPCEENFN - LIPNHOMGGHF.GIBJMFJBELJ.transform.position.y) < 35f * NAEEIFNFBBO.PNHIGOBEEBB && Mathf.Abs(HKJOAJOKOIJ.GMCCPOAIBHC - LIPNHOMGGHF.GIBJMFJBELJ.transform.position.x) < 70f * NAEEIFNFBBO.IADPBBEPJKF)
			{
				exitRequest++;
			}
			if (bJMGCKGNCHO.PBCGIACDENG() != 0 || bJMGCKGNCHO.DHBFOHLEFOD[1] > 0 || Input.GetKeyDown((KeyCode)27))
			{
				exitRequest++;
			}
			if (num5 == 0 && exitRequest > 0)
			{
				CHLPMKEGJBJ.DNNPEAOCDOG(CHLPMKEGJBJ.AKLKPBJBEBK);
			}
			if (num5 > 0 && exitRequest == num5)
			{
				LIPNHOMGGHF.PIEMLEPEDFN = -5;
			}
			if (exitRequest > 50)
			{
				CHLPMKEGJBJ.DNNPEAOCDOG(CHLPMKEGJBJ.IKONDJPBOGP[4], 1f);
				if (NAEEIFNFBBO.CBMHGKFFHJE == 2)
				{
					NEGAFEHECNL.GOEACIHJCCJ = 1545;
					NEGAFEHECNL.FEAIGHFCIBK = Characters.fedData[Progress.fed].owner;
					NEGAFEHECNL.DHAKKDKJGCE = 3;
				}
				else
				{
					NEGAFEHECNL.GOEACIHJCCJ = 1542;
					NEGAFEHECNL.FEAIGHFCIBK = Characters.fedData[Progress.fed].booker;
					NEGAFEHECNL.DHAKKDKJGCE = 3;
				}
				if (NEGAFEHECNL.FEAIGHFCIBK > 0)
				{
					LIPNHOMGGHF.PMIIOCMHEAE(70);
				}
				else
				{
					LIPNHOMGGHF.PMIIOCMHEAE(28);
				}
			}
		}
		if (exitRequest > 0)
		{
			gRetirePrompt.SetActive(true);
		}
		else
		{
			gRetirePrompt.SetActive(false);
		}
		if (LIPNHOMGGHF.PIEMLEPEDFN < 0 || exitRequest > 0)
		{
			MCDCDEBALPI.MJIGCIEMLHK(LIPNHOMGGHF.GIBJMFJBELJ, 1f);
		}
		if (LIPNHOMGGHF.PIEMLEPEDFN <= -5)
		{
			LIPNHOMGGHF.PMIIOCMHEAE(1);
		}
		if (LIPNHOMGGHF.PIEMLEPEDFN >= 5 && LIPNHOMGGHF.NNMDEFLLNBF == 1)
		{
			Characters.fed = Progress.fed;
			Characters.foc = Characters.star;
			LIPNHOMGGHF.BCKLOCJPIMD = 4 + NAEEIFNFBBO.CBMHGKFFHJE;
			LIPNHOMGGHF.PMIIOCMHEAE(11);
		}
		if (NAEEIFNFBBO.CBMHGKFFHJE == 1 && LIPNHOMGGHF.NNMDEFLLNBF == 2 && LIPNHOMGGHF.PIEMLEPEDFN >= 5)
		{
			if (NAEEIFNFBBO.EPNLHPHFEOB > 0)
			{
				NAEEIFNFBBO.EPNLHPHFEOB = 0;
			}
			Characters.edit = Characters.star;
			LIPNHOMGGHF.PMIIOCMHEAE(60);
		}
		if (NAEEIFNFBBO.CBMHGKFFHJE == 2 && LIPNHOMGGHF.NNMDEFLLNBF == 2 && LIPNHOMGGHF.PIEMLEPEDFN >= 5)
		{
			Atlas.foc = FFCEGMEAIBP.KGPAKLDDOFA;
			LIPNHOMGGHF.BCKLOCJPIMD = 0;
			LIPNHOMGGHF.PMIIOCMHEAE(29);
		}
		if (LIPNHOMGGHF.PIEMLEPEDFN >= 5 && LIPNHOMGGHF.NNMDEFLLNBF == 3)
		{
			LIPNHOMGGHF.PMIIOCMHEAE(27);
		}
		if (LIPNHOMGGHF.PIEMLEPEDFN >= 2 && LIPNHOMGGHF.NNMDEFLLNBF == 4)
		{
			if (NAEEIFNFBBO.EPNLHPHFEOB > 0)
			{
				NAEEIFNFBBO.EPNLHPHFEOB = 0;
			}
			if (NAEEIFNFBBO.CBMHGKFFHJE == 1 && Progress.show[Progress.date] > 0 && Progress.progress == 10)
			{
				if (Progress.show[Progress.date] >= 2 && FFCEGMEAIBP.CBIPLGLDCAG >= 2 && FFCEGMEAIBP.FFABCMJINFF <= 2 && Progress.hours < Progress.callTime && Progress.gimmick[Progress.date] != 24 && Progress.gimmick[Progress.date] != 25)
				{
					NEGAFEHECNL.DHAKKDKJGCE = 21;
					NEGAFEHECNL.GOEACIHJCCJ = 980;
					NEGAFEHECNL.FEAIGHFCIBK = Progress.opponent[Progress.date];
					LIPNHOMGGHF.PMIIOCMHEAE(70);
				}
				else
				{
					Progress.EEANPLJLLMA();
					FFCEGMEAIBP.LOBDMDPMFLK = 1;
					LIPNHOMGGHF.PMIIOCMHEAE(50);
				}
			}
			if (Progress.hours >= 8 && Progress.hours < Progress.callTime)
			{
				Progress.hours = Progress.callTime;
			}
			if (Progress.show[Progress.date] == -2 && Progress.result[Progress.date] == 0)
			{
				NEGAFEHECNL.GOEACIHJCCJ = Progress.promo[Progress.date];
				NEGAFEHECNL.MKEBAFANECN = Progress.promoVariable[Progress.date];
				NEGAFEHECNL.FEAIGHFCIBK = Progress.opponent[Progress.date];
				NEGAFEHECNL.DHAKKDKJGCE = 20;
				LIPNHOMGGHF.PMIIOCMHEAE(70);
			}
			if (NAEEIFNFBBO.CBMHGKFFHJE == 1 && Progress.progress >= 12)
			{
				LIPNHOMGGHF.PMIIOCMHEAE(23);
			}
			if (NAEEIFNFBBO.CBMHGKFFHJE == 2 && Progress.show[Progress.focDate] > 0)
			{
				LIPNHOMGGHF.PMIIOCMHEAE(12);
			}
			if (LIPNHOMGGHF.FAKHAFKOBPB == 20 && LIPNHOMGGHF.PIEMLEPEDFN >= 5)
			{
				LIPNHOMGGHF.PMIIOCMHEAE(25);
			}
		}
		if (LIPNHOMGGHF.PIEMLEPEDFN >= 2 && LIPNHOMGGHF.NNMDEFLLNBF == 5)
		{
			NAEEIFNFBBO.EPNLHPHFEOB = 1;
			FFCEGMEAIBP.LOBDMDPMFLK = 0;
			if (Progress.hours >= 8 && Progress.hours < Progress.callTime - 2)
			{
				if (Progress.show[Progress.date] == 6)
				{
					if (Progress.hours < Progress.callTime - 4)
					{
						Progress.hours = Progress.callTime - 4;
					}
				}
				else
				{
					Progress.hours = Progress.callTime - 2;
				}
			}
			BLNKDHIGFAN.ONOKPJKPEFL = 1;
			BLNKDHIGFAN.GMJKGKDFHOH = 0;
			Character character = Characters.c[Characters.star];
			if (character.experience[0] == 0)
			{
				if (NAEEIFNFBBO.EALPMJIAPLA <= 2)
				{
					Characters.c[Characters.fedData[Progress.fed].booker].promo = 54;
				}
				NEGAFEHECNL.PCMJIACMFFN(1726, 0, Progress.fed);
				NEGAFEHECNL.PCMJIACMFFN(1727, 0, Progress.fed);
				Progress.hours = Progress.callTime - 3;
			}
			character.experience[0]++;
			if (character.location == 1)
			{
				character.IBPHHBIPICL(2, 0f, -125f);
			}
			if (character.location <= 0 || World.COMEDPJDBKM(character.location) == 0)
			{
				character.IBPHHBIPICL(2, 0f, 40f, 180f);
			}
			World.location = character.location;
			World.oldLocation = World.location;
			LIPNHOMGGHF.PMIIOCMHEAE(50);
		}
		if (NAEEIFNFBBO.GAABAPFHBPM == 0 && Input.GetKey((KeyCode)112))
		{
			NEGAFEHECNL.GOEACIHJCCJ = 980;
			NEGAFEHECNL.FEAIGHFCIBK = Progress.opponent[Progress.date];
			NEGAFEHECNL.DHAKKDKJGCE = 21;
			LIPNHOMGGHF.PMIIOCMHEAE(70);
		}
	}

	private void LateUpdate()
	{
		NJBJIIIACEP.MKFMMIPFKKC();
	}

	public void DescribeEvent()
	{
		//IL_0023: Unknown result type (might be due to invalid IL or missing references)
		//IL_0028: Unknown result type (might be due to invalid IL or missing references)
		//IL_0050: Unknown result type (might be due to invalid IL or missing references)
		//IL_0055: Unknown result type (might be due to invalid IL or missing references)
		//IL_007d: Unknown result type (might be due to invalid IL or missing references)
		//IL_0082: Unknown result type (might be due to invalid IL or missing references)
		//IL_00b9: Unknown result type (might be due to invalid IL or missing references)
		//IL_00be: Unknown result type (might be due to invalid IL or missing references)
		//IL_01c8: Unknown result type (might be due to invalid IL or missing references)
		//IL_01cd: Unknown result type (might be due to invalid IL or missing references)
		//IL_0117: Unknown result type (might be due to invalid IL or missing references)
		//IL_011c: Unknown result type (might be due to invalid IL or missing references)
		//IL_072a: Unknown result type (might be due to invalid IL or missing references)
		//IL_0758: Unknown result type (might be due to invalid IL or missing references)
		//IL_0786: Unknown result type (might be due to invalid IL or missing references)
		//IL_07ed: Unknown result type (might be due to invalid IL or missing references)
		//IL_07c3: Unknown result type (might be due to invalid IL or missing references)
		//IL_0309: Unknown result type (might be due to invalid IL or missing references)
		//IL_030e: Unknown result type (might be due to invalid IL or missing references)
		//IL_032d: Unknown result type (might be due to invalid IL or missing references)
		//IL_0332: Unknown result type (might be due to invalid IL or missing references)
		//IL_0351: Unknown result type (might be due to invalid IL or missing references)
		//IL_0356: Unknown result type (might be due to invalid IL or missing references)
		//IL_0375: Unknown result type (might be due to invalid IL or missing references)
		//IL_037a: Unknown result type (might be due to invalid IL or missing references)
		//IL_0399: Unknown result type (might be due to invalid IL or missing references)
		//IL_039e: Unknown result type (might be due to invalid IL or missing references)
		//IL_03bd: Unknown result type (might be due to invalid IL or missing references)
		//IL_03c2: Unknown result type (might be due to invalid IL or missing references)
		//IL_0488: Unknown result type (might be due to invalid IL or missing references)
		//IL_048d: Unknown result type (might be due to invalid IL or missing references)
		lineString[0] = "";
		lineColour[0] = new Color(1f, 0.2f, 0.2f);
		lineString[1] = "";
		lineColour[1] = new Color(0.15f, 0.75f, 0.9f);
		lineString[2] = "";
		lineColour[2] = new Color(1f, 1f, 1f);
		int num = Progress.show[Progress.focDate];
		if (num == 0)
		{
			lineString[1] = "No Show";
			lineColour[1] = new Color(0.75f, 0.75f, 0.75f);
			lineString[2] = "Nothing scheduled";
		}
		Character character = Characters.c[Characters.star];
		if (Progress.CLLCHJGBOFO(Progress.focDate) > 0 && num != -2)
		{
			lineString[1] = "Injured";
			lineColour[1] = new Color(1f, 0f, 0f);
			lineString[2] = "Unable to compete";
			if (Progress.focDate >= Progress.date)
			{
				lineString[2] = character.MBAJGNCDJBA(character.injury) + " (" + character.injuryTime + " " + NAEEIFNFBBO.GLIHJCLCJNL("week", character.injuryTime) + ")";
			}
		}
		else
		{
			if (num == -2)
			{
				lineString[1] = "Court Case";
				lineColour[1] = new Color(0.6f, 0.4f, 0.2f);
				int num2 = Progress.opponent[Progress.focDate];
				if (num2 > 0)
				{
					lineString[2] = "Vs " + Characters.c[num2].name;
					if (Progress.focDate < Progress.date || (Progress.focDate == Progress.date && Progress.progress > 10))
					{
						if (Progress.result[Progress.focDate] < 0)
						{
							lineString[2] = "Lost to " + Characters.c[num2].name;
						}
						if (Progress.result[Progress.focDate] > 0)
						{
							lineString[2] = "Defeated " + Characters.c[num2].name;
						}
					}
				}
				if (NAEEIFNFBBO.CBMHGKFFHJE == 1 && NAEEIFNFBBO.EPNLHPHFEOB >= 0 && Progress.focDate == Progress.date && Progress.progress <= 10)
				{
					ref string reference = ref lineString[2];
					reference = reference + " @ " + Progress.callTime + ":00";
				}
			}
			if (num > 0 && num < 10)
			{
				lineString[1] = Progress.NDJENMEHCOE(Progress.focDate, Progress.fed);
				if (num == 1)
				{
					lineColour[1] = new Color(0.15f, 0.75f, 0.9f);
				}
				if (num == 2)
				{
					lineColour[1] = new Color(0.75f, 0.5f, 1f);
				}
				if (num == 3)
				{
					lineColour[1] = new Color(0.15f, 0.75f, 0.9f);
				}
				if (num == 4)
				{
					lineColour[1] = new Color(0.1f, 0.9f, 0.1f);
				}
				if (num == 5)
				{
					lineColour[1] = new Color(1f, 0.5f, 0.75f);
				}
				if (num == 6)
				{
					lineColour[1] = new Color(0.6f, 0.5f, 0.4f);
				}
				if (NAEEIFNFBBO.CBMHGKFFHJE == 1 && Progress.match[Progress.focDate] > 0)
				{
					lineString[1] = FFCEGMEAIBP.ANMHOOBBIPL();
					lineString[0] = FFCEGMEAIBP.IHGGIEKCDCB();
					if ((Progress.focDate < Progress.date || (Progress.focDate == Progress.date && Progress.progress > 10)) && Progress.gimmick[Progress.focDate] < 0)
					{
						lineString[0] = Progress.IPLJNLCLDAB(Progress.focDate);
					}
					if (NAEEIFNFBBO.GGEAMHLEAHN(lineString[0]) == "Championship" || NAEEIFNFBBO.GGEAMHLEAHN(lineString[0]) == "Title")
					{
						lineColour[0] = new Color(1f, 0.8f, 0.1f);
					}
				}
				if (NAEEIFNFBBO.CBMHGKFFHJE == 1)
				{
					int num3 = Progress.opponent[Progress.focDate];
					lineString[2] = "Vs ???";
					if (num3 < 0)
					{
						lineString[2] = "Vs " + Characters.fedData[Mathf.Abs(num3)].name;
					}
					if (num3 > 0)
					{
						string text = Characters.c[num3].name;
						if (FFCEGMEAIBP.OLJFOJOLLOM > 0 && FFCEGMEAIBP.FFABCMJINFF >= 4)
						{
							text = Characters.c[num3].name + "'s Team";
							if (Characters.c[num3].teamName != "")
							{
								text = Characters.c[num3].teamName;
							}
						}
						lineString[2] = "Vs " + text;
						if (FFCEGMEAIBP.OLJFOJOLLOM <= 0 && FFCEGMEAIBP.FFABCMJINFF > 2)
						{
							lineString[2] = "Vs Multiple Opponents";
						}
						if (Progress.focDate < Progress.date || (Progress.focDate == Progress.date && Progress.progress > 10))
						{
							if (Progress.result[Progress.focDate] == 0)
							{
								lineString[2] = "Tied with " + text;
							}
							if (Progress.result[Progress.focDate] < 0)
							{
								lineString[2] = "Lost to " + text;
							}
							if (Progress.result[Progress.focDate] > 0)
							{
								lineString[2] = "Defeated " + text;
							}
						}
						else if (Progress.gimmick[Progress.focDate] == 24)
						{
							if (FFCEGMEAIBP.OLJFOJOLLOM > 0)
							{
								lineString[2] = "Vs Mystery Team";
							}
							else
							{
								lineString[2] = "Vs Mystery Opponent";
							}
						}
					}
					if (NAEEIFNFBBO.EPNLHPHFEOB >= 0 && Progress.focDate == Progress.date && Progress.progress <= 10)
					{
						ref string reference2 = ref lineString[2];
						reference2 = reference2 + " @ " + Progress.callTime + ":00";
					}
				}
				if (NAEEIFNFBBO.CBMHGKFFHJE == 2)
				{
					if (Progress.focDate > Progress.date)
					{
						lineString[2] = "Card Subject To Change";
					}
					else
					{
						if (Progress.focDate < Progress.date && Progress.attendance[Progress.focDate] == 0)
						{
							lineString[2] = "Cancelled";
						}
						else
						{
							lineString[2] = NAEEIFNFBBO.OHLEIAPHGOH("", Progress.attendance[Progress.focDate]);
						}
						ref string reference3 = ref lineString[2];
						reference3 = reference3 + " @ " + Atlas.name[Progress.territory[Progress.focDate]];
					}
				}
			}
		}
		textLine[0].text = lineString[0];
		((Graphic)textLine[0]).color = lineColour[0];
		textLine[1].text = lineString[1];
		((Graphic)textLine[1]).color = lineColour[1];
		textLine[2].text = lineString[2];
		((Graphic)textLine[2]).color = lineColour[2];
		if (lineString[0] == "")
		{
			gEventSummary.transform.Find("Title").localPosition = new Vector3(0f, 30f);
		}
		else
		{
			gEventSummary.transform.Find("Title").localPosition = new Vector3(0f, 20f);
		}
	}

	public void DepictCard(GameObject HIPONMNHJBN, int CIKMKFAFMEO)
	{
		((Component)HIPONMNHJBN.transform.Find("Card_x6")).gameObject.SetActive(false);
		((Component)HIPONMNHJBN.transform.Find("Card_x10")).gameObject.SetActive(false);
		if (NAEEIFNFBBO.CBMHGKFFHJE != 2 || Progress.show[CIKMKFAFMEO] <= 0 || Progress.card[CIKMKFAFMEO] == null || Progress.card[CIKMKFAFMEO].KECOMKPCMFF() <= 0)
		{
			return;
		}
		GameObject gameObject;
		if (Progress.card[CIKMKFAFMEO].size == 6)
		{
			gameObject = ((Component)HIPONMNHJBN.transform.Find("Card_x6")).gameObject;
			gameObject.SetActive(true);
		}
		else
		{
			gameObject = ((Component)HIPONMNHJBN.transform.Find("Card_x10")).gameObject;
			gameObject.SetActive(true);
		}
		for (int i = 1; i <= Progress.card[CIKMKFAFMEO].size; i++)
		{
			GameObject gameObject2 = ((Component)gameObject.transform.Find("Segment" + i.ToString("00"))).gameObject;
			if (Progress.card[CIKMKFAFMEO].segment[i].time > 0)
			{
				int rating = Progress.card[CIKMKFAFMEO].segment[i].rating;
				if (rating < 1500)
				{
					MCDCDEBALPI.BBLJCJMDDLO(gameObject2, 0.8f, 0f, 1f);
				}
				if (rating >= 1500 && rating < 2500)
				{
					MCDCDEBALPI.BBLJCJMDDLO(gameObject2, 1f, 0f, 0f);
				}
				if (rating >= 2500 && rating < 3500)
				{
					MCDCDEBALPI.BBLJCJMDDLO(gameObject2, 1f, 0.5f, 0f);
				}
				if (rating >= 3500 && rating < 4500)
				{
					MCDCDEBALPI.BBLJCJMDDLO(gameObject2, 1f, 0.8f, 0f);
				}
				if (rating >= 4500)
				{
					MCDCDEBALPI.BBLJCJMDDLO(gameObject2, 1f, 0.9f, 0.5f);
				}
			}
			else
			{
				gameObject2.SetActive(false);
			}
		}
	}
}

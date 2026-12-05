using UnityEngine;
using UnityEngine.UI;

public class Scene_News : MonoBehaviour
{
	public GameObject gMagLogo;

	public GameObject gHeadline;

	public GameObject gSummary;

	public GameObject gArticle;

	public GameObject gDate;

	public GameObject gPages;

	public GameObject gPhoto;

	public GameObject gPhotoBG;

	public GameObject gRating;

	public Sprite[] tPhotoBG = (Sprite[])(object)new Sprite[13];

	public Text textHeadline;

	public Text textArticle;

	public Text textDate;

	public Text textPages;

	public Text[] textSummary = (Text[])(object)new Text[3];

	private void KALIJLMGNNH(int EJDHFNIJFHI)
	{
		//IL_0298: Unknown result type (might be due to invalid IL or missing references)
		//IL_02d6: Unknown result type (might be due to invalid IL or missing references)
		BFBKLJHKKGE bFBKLJHKKGE = IMNHOCBFGHJ.OLMOLOOOIJM[IMNHOCBFGHJ.ODOAPLMOJPD];
		if (!gPhoto.activeSelf)
		{
			if (bFBKLJHKKGE.BCIDFOBFPEH < 0)
			{
				Atlas.gMap.SetActive(true);
				Atlas.foc = -bFBKLJHKKGE.BCIDFOBFPEH;
				Atlas.oldFoc = Atlas.foc;
				Atlas.targetScale = 0.75f;
				Atlas.BBICLKGGIGB(1);
			}
			else
			{
				gPhotoBG.GetComponent<Image>().sprite = tPhotoBG[bFBKLJHKKGE.BCIDFOBFPEH];
				Atlas.gMap.SetActive(false);
			}
			if (EJDHFNIJFHI > 0)
			{
				NJBJIIIACEP.OAAMGFLINOB[1].IIAHHOIOBMF(bFBKLJHKKGE.GOOKPABIPBC[1], bFBKLJHKKGE.BDHHBIIKMLP[1]);
				if (bFBKLJHKKGE.GOOKPABIPBC[2] > 0)
				{
					NJBJIIIACEP.OAAMGFLINOB[2].IIAHHOIOBMF(bFBKLJHKKGE.GOOKPABIPBC[2], bFBKLJHKKGE.BDHHBIIKMLP[2]);
				}
			}
			else
			{
				NJBJIIIACEP.PIMGMPBCODM(2);
				NJBJIIIACEP.OAAMGFLINOB[1].ICGNAJFLAHL(1, bFBKLJHKKGE.GOOKPABIPBC[1], bFBKLJHKKGE.BDHHBIIKMLP[1]);
				NJBJIIIACEP.OAAMGFLINOB[2].ICGNAJFLAHL(2, bFBKLJHKKGE.GOOKPABIPBC[2], bFBKLJHKKGE.BDHHBIIKMLP[2]);
			}
			for (int i = 1; i <= NJBJIIIACEP.NBBBLJDBLNM; i++)
			{
				DFOGOCNBECG dFOGOCNBECG = NJBJIIIACEP.OAAMGFLINOB[i];
				if (bFBKLJHKKGE.GOOKPABIPBC[i] > 0)
				{
					dFOGOCNBECG.PCNHIIPBNEK[0].SetActive(true);
					dFOGOCNBECG.NJDGEELLAKG = 0f;
					dFOGOCNBECG.FNNBCDPJBIO = 0f;
					dFOGOCNBECG.BMFDFFLPBOJ = 0f;
					if (bFBKLJHKKGE.GOOKPABIPBC[2] > 0 && i == 1)
					{
						dFOGOCNBECG.NJDGEELLAKG = Random.Range(3f, 4f);
						dFOGOCNBECG.BMFDFFLPBOJ = 0f - Random.Range(1f, 2f);
					}
					if (bFBKLJHKKGE.GOOKPABIPBC[2] > 0 && i == 2)
					{
						dFOGOCNBECG.NJDGEELLAKG = 0f - Random.Range(3f, 4f);
						dFOGOCNBECG.BMFDFFLPBOJ = Random.Range(1f, 2f);
					}
					if (bFBKLJHKKGE.BCIDFOBFPEH < 0 && i == 1)
					{
						if (NAEEIFNFBBO.DOFPCPKMACA > 1f)
						{
							dFOGOCNBECG.NJDGEELLAKG = 5f;
						}
						else
						{
							dFOGOCNBECG.NJDGEELLAKG = 6f;
						}
					}
					if (bFBKLJHKKGE.BCIDFOBFPEH < 0 && i == 2)
					{
						if (NAEEIFNFBBO.DOFPCPKMACA > 1f)
						{
							dFOGOCNBECG.NJDGEELLAKG = -5f;
						}
						else
						{
							dFOGOCNBECG.NJDGEELLAKG = -6f;
						}
					}
					dFOGOCNBECG.NJDGEELLAKG += (NAEEIFNFBBO.DOFPCPKMACA - 1f) * 10f;
					if (dFOGOCNBECG.EMDMDLNJFKP.height > 1f)
					{
						dFOGOCNBECG.FNNBCDPJBIO -= dFOGOCNBECG.EMDMDLNJFKP.height - 1f;
					}
					dFOGOCNBECG.PCNHIIPBNEK[0].transform.position = new Vector3(dFOGOCNBECG.NJDGEELLAKG, dFOGOCNBECG.FNNBCDPJBIO, dFOGOCNBECG.BMFDFFLPBOJ);
					dFOGOCNBECG.MPFFANIIEDG = NAEEIFNFBBO.PMEEFNOLAGF(135, 225);
					dFOGOCNBECG.PCNHIIPBNEK[0].transform.eulerAngles = new Vector3(0f, dFOGOCNBECG.MPFFANIIEDG, 0f);
					dFOGOCNBECG.FEOFDJFFNMN = bFBKLJHKKGE.ABIKGGALIBJ[i];
					dFOGOCNBECG.LMALJJFEHGH = bFBKLJHKKGE.DNJKEIJPMGH[i];
					dFOGOCNBECG.FJHHJGONAFO(dFOGOCNBECG.FEOFDJFFNMN, dFOGOCNBECG.LMALJJFEHGH);
					dFOGOCNBECG.GJIMPDDOGID = bFBKLJHKKGE.GJIMPDDOGID[i];
					dFOGOCNBECG.KOLHFFPPCEE(dFOGOCNBECG.GJIMPDDOGID);
				}
				else
				{
					dFOGOCNBECG.PCNHIIPBNEK[0].SetActive(false);
				}
			}
			JFLEBEBCGFA.GBENKOEOEGF();
		}
		if (bFBKLJHKKGE.JLAGEEAEOFL > 0)
		{
			Characters.gFedProfile.SetActive(true);
			Characters.BGGLAOEGEAH(bFBKLJHKKGE.JLAGEEAEOFL, 0);
			Characters.gProfile.SetActive(false);
		}
		else
		{
			Characters.gProfile.SetActive(true);
			Characters.ACAEDFNBMEP(bFBKLJHKKGE.GOOKPABIPBC[1]);
			Characters.gFedProfile.SetActive(false);
		}
		if (gPhoto.activeSelf)
		{
			DisplayPhoto(-1);
		}
		textDate.text = Progress.CNAMECMHPLK(Progress.date, Progress.year, -1);
		textPages.text = "Page " + IMNHOCBFGHJ.ODOAPLMOJPD + " / " + IMNHOCBFGHJ.FCOBPNCBOLP;
		if (gHeadline.activeSelf)
		{
			textHeadline.text = bFBKLJHKKGE.PKLAJJAGGAK.ToUpper();
		}
		textArticle.text = bFBKLJHKKGE.CLCLFBAAMOM;
	}

	private void Update()
	{
		HKJOAJOKOIJ.NCOEPCFFBJA();
		BJMGCKGNCHO bJMGCKGNCHO = HKJOAJOKOIJ.NAADDLFFIHG[HKJOAJOKOIJ.EMLDNFEIKCK];
		Character character = Characters.c[IMNHOCBFGHJ.OLMOLOOOIJM[IMNHOCBFGHJ.ODOAPLMOJPD].GOOKPABIPBC[1]];
		if (IMNHOCBFGHJ.OJECIALOFCF == -1 && IMNHOCBFGHJ.GLJALDBGMKL == -1f)
		{
			int pFHOHKJMLLN = IMNHOCBFGHJ.OLMOLOOOIJM[IMNHOCBFGHJ.ODOAPLMOJPD].PFHOHKJMLLN;
			if (pFHOHKJMLLN == -2)
			{
				CHLPMKEGJBJ.DNNPEAOCDOG(CHLPMKEGJBJ.MOCKGJCFIDJ, 1f, 0.5f);
			}
			if (pFHOHKJMLLN == -1)
			{
				CHLPMKEGJBJ.OGCBMJIIKPP.pitch = 0.5f;
				CHLPMKEGJBJ.DNNPEAOCDOG(CHLPMKEGJBJ.JOPLJHCBICG[7], 1f);
			}
			if (pFHOHKJMLLN > 0)
			{
				CHLPMKEGJBJ.DNNPEAOCDOG(CHLPMKEGJBJ.JOPLJHCBICG[pFHOHKJMLLN], 1f, 0.25f);
			}
		}
		if (IMNHOCBFGHJ.GLJALDBGMKL < 0f)
		{
			IMNHOCBFGHJ.GLJALDBGMKL += 1f;
		}
		if (IMNHOCBFGHJ.GLJALDBGMKL > 0f)
		{
			IMNHOCBFGHJ.GLJALDBGMKL -= 1f;
		}
		if (IMNHOCBFGHJ.GLJALDBGMKL >= 0f)
		{
			for (int i = 0; i <= 6; i++)
			{
				if (IMNHOCBFGHJ.OJECIALOFCF == i && Mathf.RoundToInt(character.stat[i]) != Mathf.RoundToInt(character.newStat[i]))
				{
					int num = Mathf.RoundToInt(character.stat[i]);
					if (HKJOAJOKOIJ.EOOBMIDCKIF > 0f || bJMGCKGNCHO.HPOKFBBGEBG() != 0f || Input.GetKey((KeyCode)27))
					{
						character.stat[i] = NAEEIFNFBBO.IFDOICDHAFC(character.stat[i], character.newStat[i], 0.5f, 0.5f);
						IMNHOCBFGHJ.GLJALDBGMKL = 1f;
					}
					else
					{
						character.stat[i] = NAEEIFNFBBO.IFDOICDHAFC(character.stat[i], character.newStat[i], 0.1f, 0.2f);
						IMNHOCBFGHJ.GLJALDBGMKL = 5f;
					}
					if (i == 0)
					{
						character.health = character.stat[0];
					}
					if (i > 0 && num != Mathf.RoundToInt(character.stat[i]))
					{
						CHLPMKEGJBJ.DNNPEAOCDOG(CHLPMKEGJBJ.AOBGGJFFPIC, 1f);
					}
				}
			}
		}
		if (IMNHOCBFGHJ.GLJALDBGMKL == 0f && IMNHOCBFGHJ.OJECIALOFCF <= 6)
		{
			IMNHOCBFGHJ.OJECIALOFCF++;
			IMNHOCBFGHJ.GLJALDBGMKL = -1f;
			if (IMNHOCBFGHJ.OJECIALOFCF > 6 && IMNHOCBFGHJ.ODOAPLMOJPD == IMNHOCBFGHJ.FCOBPNCBOLP && NAEEIFNFBBO.CBMHGKFFHJE == 2)
			{
				LPCGIBCKCLO.LJJKNNODIBJ();
			}
		}
		if (IMNHOCBFGHJ.OLMOLOOOIJM[IMNHOCBFGHJ.ODOAPLMOJPD].JLAGEEAEOFL == 0)
		{
			Characters.ACAEDFNBMEP(character.id, 0);
		}
		if ((!(HKJOAJOKOIJ.EOOBMIDCKIF > 0f) && bJMGCKGNCHO.HPOKFBBGEBG() == 0f && !Input.GetKey((KeyCode)27)) || IMNHOCBFGHJ.OJECIALOFCF <= 6 || IMNHOCBFGHJ.GLJALDBGMKL != 0f)
		{
			return;
		}
		CHLPMKEGJBJ.DNNPEAOCDOG(CHLPMKEGJBJ.CPJAPKAKGEE[1], -0.1f, 0.5f);
		if (IMNHOCBFGHJ.ODOAPLMOJPD < IMNHOCBFGHJ.FCOBPNCBOLP)
		{
			IMNHOCBFGHJ.ODOAPLMOJPD++;
			IMNHOCBFGHJ.OJECIALOFCF = -1;
			IMNHOCBFGHJ.GLJALDBGMKL = -10f;
			KALIJLMGNNH(1);
			return;
		}
		if (LIPNHOMGGHF.FAKHAFKOBPB == 21)
		{
			if (NEGAFEHECNL.ONMHENKFKEA() > 0)
			{
				LIPNHOMGGHF.PMIIOCMHEAE(70);
			}
			else
			{
				LIPNHOMGGHF.PMIIOCMHEAE(20);
			}
		}
		if (LIPNHOMGGHF.FAKHAFKOBPB == 26)
		{
			if (Progress.progress < 10)
			{
				LIPNHOMGGHF.PMIIOCMHEAE(20);
			}
			else
			{
				if (NAEEIFNFBBO.CBMHGKFFHJE == 1)
				{
					if (Progress.progress <= 10)
					{
						if (NAEEIFNFBBO.EPNLHPHFEOB > 0)
						{
							FFCEGMEAIBP.LOBDMDPMFLK = 0;
							LIPNHOMGGHF.PMIIOCMHEAE(50);
						}
						else
						{
							LIPNHOMGGHF.PMIIOCMHEAE(20);
						}
					}
					if (Progress.progress > 10 && Progress.progress < 12)
					{
						LIPNHOMGGHF.PMIIOCMHEAE(25);
					}
					if (Progress.progress >= 12)
					{
						LIPNHOMGGHF.PMIIOCMHEAE(23);
					}
				}
				if (NAEEIFNFBBO.CBMHGKFFHJE == 2)
				{
					Debug.Log((object)("Finding booking meetings after news when existing meeting=" + NEGAFEHECNL.GOEACIHJCCJ));
					if (NEGAFEHECNL.GOEACIHJCCJ > 0 || (FFCEGMEAIBP.IOBFNECDOIH.KECOMKPCMFF() < FFCEGMEAIBP.IOBFNECDOIH.size && NEGAFEHECNL.ONMHENKFKEA() > 0))
					{
						LIPNHOMGGHF.PMIIOCMHEAE(70);
					}
					else
					{
						LIPNHOMGGHF.PMIIOCMHEAE(12);
					}
				}
			}
		}
		if (LIPNHOMGGHF.FAKHAFKOBPB == 28)
		{
			Progress.GKBNACPMFDB(Characters.star);
			LIPNHOMGGHF.PMIIOCMHEAE(27);
		}
		if (Characters.c[Characters.star].fed == 0 && LIPNHOMGGHF.FAKHAFKOBPB != 27 && LIPNHOMGGHF.FAKHAFKOBPB != 28)
		{
			LIPNHOMGGHF.PMIIOCMHEAE(28);
		}
	}

	public void DisplayPhoto(int AMEKGGJIANB)
	{
		//IL_00f6: Unknown result type (might be due to invalid IL or missing references)
		//IL_0105: Unknown result type (might be due to invalid IL or missing references)
		//IL_00a7: Unknown result type (might be due to invalid IL or missing references)
		//IL_00b6: Unknown result type (might be due to invalid IL or missing references)
		if (AMEKGGJIANB < 0 && (Object)(object)MCDCDEBALPI.ANGDCJJHGAP[0] != (Object)null)
		{
			do
			{
				AMEKGGJIANB = NAEEIFNFBBO.PMEEFNOLAGF(0, MCDCDEBALPI.JIPFBHAKFLJ);
			}
			while ((Object)(object)MCDCDEBALPI.ANGDCJJHGAP[AMEKGGJIANB] == (Object)null);
		}
		if (AMEKGGJIANB < 0 || !((Object)(object)gPhoto != (Object)null))
		{
			return;
		}
		if ((Object)(object)MCDCDEBALPI.JIOIOANEFIG[AMEKGGJIANB] == (Object)null && (Object)(object)MCDCDEBALPI.ANGDCJJHGAP[AMEKGGJIANB] != (Object)null)
		{
			if (NAEEIFNFBBO.FBIOCJBMOPD > 0)
			{
				MCDCDEBALPI.ANGDCJJHGAP[AMEKGGJIANB].Apply();
				MCDCDEBALPI.JIOIOANEFIG[AMEKGGJIANB] = Sprite.Create(MCDCDEBALPI.ANGDCJJHGAP[AMEKGGJIANB], new Rect(0f, 0f, (float)MCDCDEBALPI.BDHHJKEIGMH[AMEKGGJIANB], (float)MCDCDEBALPI.APKBBAINFIJ[AMEKGGJIANB]), new Vector2(0f, 0f));
			}
			else
			{
				MCDCDEBALPI.JIOIOANEFIG[AMEKGGJIANB] = Sprite.Create(MCDCDEBALPI.ANGDCJJHGAP[AMEKGGJIANB], new Rect((float)(-MCDCDEBALPI.BDHHJKEIGMH[AMEKGGJIANB] / 2), (float)(-MCDCDEBALPI.APKBBAINFIJ[AMEKGGJIANB] / 2), (float)MCDCDEBALPI.BDHHJKEIGMH[AMEKGGJIANB], (float)MCDCDEBALPI.APKBBAINFIJ[AMEKGGJIANB]), new Vector2(0.5f, 0.5f));
			}
		}
		if ((Object)(object)MCDCDEBALPI.JIOIOANEFIG[AMEKGGJIANB] != (Object)null)
		{
			gPhoto.GetComponent<Image>().sprite = MCDCDEBALPI.JIOIOANEFIG[AMEKGGJIANB];
		}
	}

	private void LateUpdate()
	{
		if (LIPNHOMGGHF.FAKHAFKOBPB != 26 || NAEEIFNFBBO.FBIOCJBMOPD == 0)
		{
			NJBJIIIACEP.MKFMMIPFKKC();
		}
	}

	private void Start()
	{
		//IL_0092: Unknown result type (might be due to invalid IL or missing references)
		//IL_01bc: Unknown result type (might be due to invalid IL or missing references)
		//IL_01d1: Unknown result type (might be due to invalid IL or missing references)
		//IL_01e6: Unknown result type (might be due to invalid IL or missing references)
		//IL_0206: Unknown result type (might be due to invalid IL or missing references)
		//IL_021b: Unknown result type (might be due to invalid IL or missing references)
		//IL_0230: Unknown result type (might be due to invalid IL or missing references)
		//IL_0250: Unknown result type (might be due to invalid IL or missing references)
		//IL_0265: Unknown result type (might be due to invalid IL or missing references)
		//IL_027a: Unknown result type (might be due to invalid IL or missing references)
		//IL_0292: Unknown result type (might be due to invalid IL or missing references)
		//IL_029d: Unknown result type (might be due to invalid IL or missing references)
		//IL_02ad: Unknown result type (might be due to invalid IL or missing references)
		LIPNHOMGGHF.NMGIGLPKPCM(LIPNHOMGGHF.FAKHAFKOBPB);
		if (LIPNHOMGGHF.FAKHAFKOBPB == 28)
		{
			IMNHOCBFGHJ.FCOBPNCBOLP = 0;
			IMNHOCBFGHJ.ODOAPLMOJPD = 1;
			IMNHOCBFGHJ.OJECIALOFCF = -1;
			IMNHOCBFGHJ.GLJALDBGMKL = -10f;
			IMNHOCBFGHJ.OLMOLOOOIJM = new BFBKLJHKKGE[IMNHOCBFGHJ.FCOBPNCBOLP + 1];
			IMNHOCBFGHJ.KGCDOLKIFDE(Characters.star, 999);
		}
		if (LIPNHOMGGHF.FAKHAFKOBPB == 26 && NAEEIFNFBBO.FBIOCJBMOPD != 0)
		{
			gPhoto.SetActive(true);
			if (NAEEIFNFBBO.DOFPCPKMACA > 1f)
			{
				gPhoto.transform.localScale = new Vector3(1f, 1f, 1f);
			}
			MCDCDEBALPI.JIOIOANEFIG = (Sprite[])(object)new Sprite[MCDCDEBALPI.JIPFBHAKFLJ + 1];
			GameObject.Find("Map").SetActive(false);
		}
		else
		{
			gPhoto.SetActive(false);
			Atlas.FBIKCFADNII();
		}
		if (LIPNHOMGGHF.FAKHAFKOBPB == 26 && FFCEGMEAIBP.AEKLGCEFIHM > 0)
		{
			FFCEGMEAIBP.GADAJGJBMIB(gRating, FFCEGMEAIBP.LPCIJOCKGHB);
			MCDCDEBALPI.AOBLBLNCFMM(gRating, 1f, NAEEIFNFBBO.DOFPCPKMACA);
		}
		else
		{
			gRating.SetActive(false);
		}
		if (LIPNHOMGGHF.FAKHAFKOBPB == 26)
		{
			gHeadline.SetActive(false);
			textSummary[1].text = IMNHOCBFGHJ.OAODMFBHCGA();
			textSummary[2].text = IMNHOCBFGHJ.CIIDDMMENME();
		}
		else
		{
			gSummary.SetActive(false);
		}
		if (NAEEIFNFBBO.DOFPCPKMACA != 1f)
		{
			if (NAEEIFNFBBO.DOFPCPKMACA < 1f)
			{
				MCDCDEBALPI.PKBDPLIFEIL(gMagLogo, NAEEIFNFBBO.DOFPCPKMACA, NAEEIFNFBBO.DOFPCPKMACA);
				MCDCDEBALPI.AOBLBLNCFMM(gMagLogo, 1f, NAEEIFNFBBO.DOFPCPKMACA);
			}
			gHeadline.transform.localPosition = new Vector3(gHeadline.transform.localPosition.x, gHeadline.transform.localPosition.y * NAEEIFNFBBO.DOFPCPKMACA, 1f);
			gSummary.transform.localPosition = new Vector3(gSummary.transform.localPosition.x, gSummary.transform.localPosition.y * NAEEIFNFBBO.DOFPCPKMACA, 1f);
			gArticle.transform.localPosition = new Vector3(gArticle.transform.localPosition.x, gArticle.transform.localPosition.y * NAEEIFNFBBO.DOFPCPKMACA, 1f);
			RectTransform component = gArticle.GetComponent<RectTransform>();
			component.sizeDelta = new Vector2(component.sizeDelta.x, component.sizeDelta.y * NAEEIFNFBBO.DOFPCPKMACA);
		}
		Characters.IDGMJPFGHPA();
		Characters.gFedProfile = GameObject.Find("Fed Profile");
		KALIJLMGNNH(0);
		if (LIPNHOMGGHF.ONPMBOMLHJM != 26)
		{
			CHLPMKEGJBJ.DNNPEAOCDOG(CHLPMKEGJBJ.CPJAPKAKGEE[1], -0.1f, 0.5f);
		}
	}
}

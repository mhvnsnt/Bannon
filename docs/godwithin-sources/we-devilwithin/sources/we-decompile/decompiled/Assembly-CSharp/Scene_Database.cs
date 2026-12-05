using UnityEngine;
using UnityEngine.UI;

public class Scene_Database : MonoBehaviour
{
	public GameObject gTitle;

	public GameObject gFed;

	public GameObject gFedPrompts;

	public GameObject[] gRank = (GameObject[])(object)new GameObject[11];

	public Text textTitle;

	public int category;

	public int scope;

	public int oldCategory;

	public int oldScope;

	public float logoChange;

	public float categoryChange;

	private void Start()
	{
		LIPNHOMGGHF.NMGIGLPKPCM(27);
		LIPNHOMGGHF.LODNAHGPBED();
		category = 0;
		scope = 11;
		if (NAEEIFNFBBO.CBMHGKFFHJE > 0 && Progress.fed > 0)
		{
			scope = Progress.fed;
		}
		if (LIPNHOMGGHF.ONPMBOMLHJM == 28)
		{
			category = -4;
			scope = 11;
		}
		UpdateRankings();
		if (LIPNHOMGGHF.ONPMBOMLHJM == 28)
		{
			Characters.foc = Characters.star;
		}
		NJBJIIIACEP.PIMGMPBCODM(1);
		for (int i = 1; i <= NJBJIIIACEP.NBBBLJDBLNM; i++)
		{
			DFOGOCNBECG dFOGOCNBECG = NJBJIIIACEP.OAAMGFLINOB[i];
			dFOGOCNBECG.ICGNAJFLAHL(i, Characters.foc, Characters.c[Characters.foc].role);
			dFOGOCNBECG.NLDPMDNKGIC = 0;
			dFOGOCNBECG.HKCCGBAOELE(dFOGOCNBECG.EMDMDLNJFKP.taunt[3]);
			dFOGOCNBECG.NJDGEELLAKG = 15f;
			dFOGOCNBECG.FNNBCDPJBIO = 3f;
			dFOGOCNBECG.BMFDFFLPBOJ = 10f;
			dFOGOCNBECG.MPFFANIIEDG = 300f;
			dFOGOCNBECG.LMIBEICJNNC = dFOGOCNBECG.MPFFANIIEDG;
			dFOGOCNBECG.NJDGEELLAKG *= NAEEIFNFBBO.IADPBBEPJKF / NAEEIFNFBBO.PNHIGOBEEBB;
			if (Characters.foc == 0)
			{
				dFOGOCNBECG.PCNHIIPBNEK[0].SetActive(false);
			}
		}
		gFed.GetComponent<Image>().sprite = MCDCDEBALPI.HJMMBCFGCKA[scope];
		gFedPrompts = ((Component)gFed.transform.Find("Prompts")).gameObject;
		if (HKJOAJOKOIJ.NAADDLFFIHG[HKJOAJOKOIJ.EMLDNFEIKCK].BPJFLJPKKJK <= 1 || NAEEIFNFBBO.JAGLANAHLMB == 0)
		{
			gFedPrompts.SetActive(false);
		}
		for (int j = 1; j <= 10; j++)
		{
			if (NAEEIFNFBBO.DOFPCPKMACA != 1f)
			{
				MCDCDEBALPI.AOBLBLNCFMM(gRank[j], 1f, NAEEIFNFBBO.DOFPCPKMACA);
			}
			if (NAEEIFNFBBO.DOFPCPKMACA < 1f)
			{
				MCDCDEBALPI.PKBDPLIFEIL(gRank[j], NAEEIFNFBBO.DOFPCPKMACA, NAEEIFNFBBO.DOFPCPKMACA);
			}
		}
		if (NAEEIFNFBBO.DOFPCPKMACA != 1f)
		{
			MCDCDEBALPI.AOBLBLNCFMM(gTitle, 1f, NAEEIFNFBBO.DOFPCPKMACA);
		}
		if (NAEEIFNFBBO.DOFPCPKMACA < 1f)
		{
			MCDCDEBALPI.PKBDPLIFEIL(gTitle, NAEEIFNFBBO.DOFPCPKMACA, NAEEIFNFBBO.DOFPCPKMACA);
		}
	}

	private void Update()
	{
		//IL_0074: Unknown result type (might be due to invalid IL or missing references)
		//IL_0114: Unknown result type (might be due to invalid IL or missing references)
		//IL_00a0: Unknown result type (might be due to invalid IL or missing references)
		//IL_0142: Unknown result type (might be due to invalid IL or missing references)
		//IL_046e: Unknown result type (might be due to invalid IL or missing references)
		//IL_0164: Unknown result type (might be due to invalid IL or missing references)
		//IL_0315: Unknown result type (might be due to invalid IL or missing references)
		//IL_032c: Unknown result type (might be due to invalid IL or missing references)
		//IL_0645: Unknown result type (might be due to invalid IL or missing references)
		HKJOAJOKOIJ.NCOEPCFFBJA();
		BJMGCKGNCHO bJMGCKGNCHO = HKJOAJOKOIJ.NAADDLFFIHG[HKJOAJOKOIJ.EMLDNFEIKCK];
		if (LIPNHOMGGHF.CMOMBJMMOBK > 10f)
		{
			if (HKJOAJOKOIJ.NAADDLFFIHG[HKJOAJOKOIJ.EMLDNFEIKCK].PBCGIACDENG() != 0 || Input.GetKeyDown((KeyCode)27))
			{
				CHLPMKEGJBJ.DNNPEAOCDOG(CHLPMKEGJBJ.AKLKPBJBEBK);
				LIPNHOMGGHF.CMOMBJMMOBK = -1f;
			}
			if (HKJOAJOKOIJ.EOOBMIDCKIF == 1f && Mathf.Abs(HKJOAJOKOIJ.MINFPCEENFN - LIPNHOMGGHF.GIBJMFJBELJ.transform.position.y) < 35f * NAEEIFNFBBO.PNHIGOBEEBB && Mathf.Abs(HKJOAJOKOIJ.GMCCPOAIBHC - LIPNHOMGGHF.GIBJMFJBELJ.transform.position.x) < 70f * NAEEIFNFBBO.IADPBBEPJKF)
			{
				CHLPMKEGJBJ.DNNPEAOCDOG(CHLPMKEGJBJ.AKLKPBJBEBK);
				LIPNHOMGGHF.CMOMBJMMOBK = -1f;
			}
		}
		if (LIPNHOMGGHF.CMOMBJMMOBK > 10f && HKJOAJOKOIJ.EOOBMIDCKIF > 0f)
		{
			for (int i = 1; i <= 10; i++)
			{
				if (!(HKJOAJOKOIJ.GMCCPOAIBHC > gRank[i].transform.position.x - 450f * NAEEIFNFBBO.IADPBBEPJKF) || !(HKJOAJOKOIJ.GMCCPOAIBHC < gRank[i].transform.position.x) || !(Mathf.Abs(HKJOAJOKOIJ.MINFPCEENFN - gRank[i].transform.position.y) < 30f * NAEEIFNFBBO.PNHIGOBEEBB))
				{
					continue;
				}
				if (LIPNHOMGGHF.JJKLBHGFJNF[i] > 0)
				{
					if (category < 0 && Characters.foc != Progress.hiChar[LIPNHOMGGHF.JJKLBHGFJNF[i]])
					{
						CHLPMKEGJBJ.DNNPEAOCDOG(CHLPMKEGJBJ.AOBGGJFFPIC, 1f);
						Characters.foc = Progress.hiChar[LIPNHOMGGHF.JJKLBHGFJNF[i]];
					}
					if (category == 0)
					{
						int booker = Characters.fedData[LIPNHOMGGHF.JJKLBHGFJNF[i]].booker;
						if (booker > 0 && Characters.foc != booker)
						{
							CHLPMKEGJBJ.DNNPEAOCDOG(CHLPMKEGJBJ.AOBGGJFFPIC, 1f);
							Characters.foc = booker;
						}
					}
					if (category > 0 && Characters.foc != LIPNHOMGGHF.JJKLBHGFJNF[i])
					{
						CHLPMKEGJBJ.DNNPEAOCDOG(CHLPMKEGJBJ.AOBGGJFFPIC, 1f);
						Characters.foc = LIPNHOMGGHF.JJKLBHGFJNF[i];
					}
				}
				HKJOAJOKOIJ.LMADDGDMBGB = 5f;
			}
		}
		oldScope = scope;
		if (category > 0)
		{
			if (HKJOAJOKOIJ.LMADDGDMBGB == 0f && LIPNHOMGGHF.CMOMBJMMOBK > 10f)
			{
				if (bJMGCKGNCHO.FHBEOIPFFDA != 0)
				{
					scope--;
					logoChange = -1f;
					HKJOAJOKOIJ.LMADDGDMBGB = 5f;
				}
				if (bJMGCKGNCHO.OHEIJEDGKLJ != 0)
				{
					scope++;
					logoChange = 1f;
					HKJOAJOKOIJ.LMADDGDMBGB = 5f;
				}
				if (HKJOAJOKOIJ.EOOBMIDCKIF == 1f)
				{
					float x = gFed.transform.position.x;
					float y = gFed.transform.position.y;
					if (Mathf.Abs(HKJOAJOKOIJ.GMCCPOAIBHC - x) < 100f * NAEEIFNFBBO.IADPBBEPJKF && Mathf.Abs(HKJOAJOKOIJ.MINFPCEENFN - y) < 50f * NAEEIFNFBBO.PNHIGOBEEBB)
					{
						if (HKJOAJOKOIJ.GMCCPOAIBHC < x)
						{
							scope--;
							logoChange = -1f;
						}
						else
						{
							scope++;
							logoChange = 1f;
						}
						HKJOAJOKOIJ.LMADDGDMBGB = 5f;
					}
				}
			}
			if (scope < 1)
			{
				scope = Characters.no_feds + 1;
			}
			if (scope > Characters.no_feds + 1)
			{
				scope = 1;
			}
			if (scope != oldScope)
			{
				gFed.GetComponent<Image>().sprite = MCDCDEBALPI.HJMMBCFGCKA[scope];
			}
			logoChange = Mathf.MoveTowards(logoChange, 0f, 0.05f);
			gFed.SetActive(true);
			gFed.transform.localScale = new Vector3(0.5f - Mathf.Abs(logoChange / 20f), 0.5f - Mathf.Abs(logoChange / 20f), 0.5f);
		}
		else
		{
			gFed.SetActive(false);
		}
		oldCategory = category;
		if (HKJOAJOKOIJ.LMADDGDMBGB == 0f && LIPNHOMGGHF.CMOMBJMMOBK > 10f)
		{
			if (bJMGCKGNCHO.PBCGIACDENG() == 0)
			{
				if (bJMGCKGNCHO.IOIJFFLMBCH[4] != 0 || bJMGCKGNCHO.IOIJFFLMBCH[1] != 0 || bJMGCKGNCHO.IMBKMMOCBBF < -0.5f)
				{
					category--;
					categoryChange = -1f;
					HKJOAJOKOIJ.LMADDGDMBGB = 5f;
				}
				if (bJMGCKGNCHO.IOIJFFLMBCH[2] != 0 || bJMGCKGNCHO.IOIJFFLMBCH[3] != 0 || bJMGCKGNCHO.IMBKMMOCBBF > 0.5f)
				{
					category++;
					categoryChange = 1f;
					HKJOAJOKOIJ.LMADDGDMBGB = 5f;
				}
			}
			if (HKJOAJOKOIJ.EOOBMIDCKIF == 1f && Mathf.Abs(logoChange) != 1f)
			{
				if (HKJOAJOKOIJ.GMCCPOAIBHC < (float)(Screen.width / 2))
				{
					category--;
					categoryChange = -1f;
				}
				else
				{
					category++;
					categoryChange = 1f;
				}
				HKJOAJOKOIJ.LMADDGDMBGB = 5f;
			}
		}
		int num = -6;
		int num2 = 16;
		if (NAEEIFNFBBO.CBMHGKFFHJE == 2)
		{
			num = 0;
		}
		if (LIPNHOMGGHF.ONPMBOMLHJM == 28)
		{
			num = -6;
			num2 = -1;
		}
		if (category < num)
		{
			category = num2;
		}
		if (category > num2)
		{
			category = num;
		}
		categoryChange = Mathf.MoveTowards(categoryChange, 0f, 0.05f);
		gTitle.transform.localScale = new Vector3(1f - Mathf.Abs(categoryChange / 10f), 1f - Mathf.Abs(categoryChange / 10f), 1f);
		if (category != oldCategory || scope != oldScope)
		{
			CHLPMKEGJBJ.DNNPEAOCDOG(CHLPMKEGJBJ.CPJAPKAKGEE[1]);
			UpdateRankings();
		}
		DFOGOCNBECG dFOGOCNBECG = NJBJIIIACEP.OAAMGFLINOB[1];
		if (dFOGOCNBECG.GOOKPABIPBC != Characters.foc)
		{
			for (int j = 1; j <= NJBJIIIACEP.NBBBLJDBLNM; j++)
			{
				dFOGOCNBECG = NJBJIIIACEP.OAAMGFLINOB[j];
				dFOGOCNBECG.FIEMGOLBHIO = Characters.c[Characters.foc].role;
				dFOGOCNBECG.IIAHHOIOBMF(Characters.foc);
				dFOGOCNBECG.EILHAANBNDF = NJBJIIIACEP.OAAMGFLINOB[j].EMDMDLNJFKP.stance;
				if (dFOGOCNBECG.GOOKPABIPBC == LIPNHOMGGHF.JJKLBHGFJNF[1])
				{
					dFOGOCNBECG.HKCCGBAOELE(dFOGOCNBECG.EMDMDLNJFKP.taunt[3]);
				}
				if (dFOGOCNBECG.GOOKPABIPBC == 0)
				{
					dFOGOCNBECG.PCNHIIPBNEK[0].SetActive(false);
				}
				else
				{
					dFOGOCNBECG.PCNHIIPBNEK[0].SetActive(true);
				}
			}
		}
		for (int k = 1; k <= NJBJIIIACEP.NBBBLJDBLNM; k++)
		{
			dFOGOCNBECG = NJBJIIIACEP.OAAMGFLINOB[k];
			if (dFOGOCNBECG.NLDPMDNKGIC != 0)
			{
				dFOGOCNBECG.PDECNBJMEIL(0);
			}
			dFOGOCNBECG.NNNNEHCGICG();
			dFOGOCNBECG.BBICLKGGIGB();
		}
		if (LIPNHOMGGHF.CMOMBJMMOBK < 0f)
		{
			MCDCDEBALPI.MJIGCIEMLHK(LIPNHOMGGHF.GIBJMFJBELJ, 1f);
		}
		if (LIPNHOMGGHF.CMOMBJMMOBK <= -5f)
		{
			if (LIPNHOMGGHF.ONPMBOMLHJM == 28 || NAEEIFNFBBO.CBMHGKFFHJE == 0)
			{
				LIPNHOMGGHF.PMIIOCMHEAE(1);
			}
			else
			{
				LIPNHOMGGHF.PMIIOCMHEAE(20);
			}
		}
	}

	public void UpdateRankings()
	{
		//IL_03c5: Unknown result type (might be due to invalid IL or missing references)
		//IL_03d4: Unknown result type (might be due to invalid IL or missing references)
		//IL_065b: Unknown result type (might be due to invalid IL or missing references)
		//IL_064e: Unknown result type (might be due to invalid IL or missing references)
		//IL_04ba: Unknown result type (might be due to invalid IL or missing references)
		//IL_04ad: Unknown result type (might be due to invalid IL or missing references)
		//IL_073f: Unknown result type (might be due to invalid IL or missing references)
		//IL_068f: Unknown result type (might be due to invalid IL or missing references)
		//IL_069e: Unknown result type (might be due to invalid IL or missing references)
		//IL_0732: Unknown result type (might be due to invalid IL or missing references)
		if (category < 0)
		{
			Progress.AJBPLJAELHK(Mathf.Abs(category));
			Characters.foc = Progress.hiChar[LIPNHOMGGHF.JJKLBHGFJNF[1]];
			if (category == -6)
			{
				textTitle.text = "Most Sociable Careers:";
			}
			if (category == -5)
			{
				textTitle.text = "Most Talented Careers:";
			}
			if (category == -4)
			{
				textTitle.text = "Wealthiest Careers:";
			}
			if (category == -3)
			{
				textTitle.text = "Most Decorated Careers:";
			}
			if (category == -2)
			{
				textTitle.text = "Most Successful Careers:";
			}
			if (category == -1)
			{
				textTitle.text = "Longest Careers:";
			}
		}
		if (category == 0)
		{
			Characters.CPOIANBPKOO(category);
			Characters.foc = Characters.fedData[LIPNHOMGGHF.JJKLBHGFJNF[1]].booker;
			textTitle.text = "Most Popular Brands:";
		}
		if (category > 0)
		{
			Characters.MKFNIFJNLEK(category, scope);
			Characters.foc = LIPNHOMGGHF.JJKLBHGFJNF[1];
			if (category == 1)
			{
				textTitle.text = "Most Popular Wrestlers:";
			}
			if (category == 2)
			{
				textTitle.text = "Strongest Wrestlers:";
			}
			if (category == 3)
			{
				textTitle.text = "Most Skillful Wrestlers:";
			}
			if (category == 4)
			{
				textTitle.text = "Most Agile Wrestlers:";
			}
			if (category == 5)
			{
				textTitle.text = "Toughest Wrestlers:";
			}
			if (category == 6)
			{
				textTitle.text = "Most Reliable Wrestlers:";
			}
			if (category == 7)
			{
				textTitle.text = "Best Overall Wrestlers:";
			}
			if (category == 8)
			{
				textTitle.text = "Highest Paid Wrestlers:";
			}
			if (category == 9)
			{
				textTitle.text = "Most Committed Wrestlers:";
			}
			if (category == 10)
			{
				textTitle.text = "Oldest Wrestlers:";
			}
			if (category == 11)
			{
				textTitle.text = "Youngest Wrestlers:";
			}
			if (category == 12)
			{
				if (scope == 0 || scope > Characters.no_feds)
				{
					textTitle.text = "No Booking History:";
				}
				else
				{
					textTitle.text = "Booking History:";
				}
			}
			if (category >= 13 && category <= 16)
			{
				textTitle.text = "Title History:";
				if (scope >= 0 && scope <= Characters.school)
				{
					textTitle.text = Characters.fedData[scope].beltName[category - 12] + " Title History:";
				}
				if (scope == 0 || scope > Characters.school || (scope == 8 && category == 16))
				{
					textTitle.text = "No " + Characters.fedData[0].beltName[category - 12] + " Division:";
				}
			}
		}
		for (int i = 1; i <= 10; i++)
		{
			Text component = ((Component)gRank[i].transform.Find("Rank")).gameObject.GetComponent<Text>();
			Text component2 = ((Component)gRank[i].transform.Find("Name")).gameObject.GetComponent<Text>();
			Transform val = gRank[i].transform.Find("Company");
			Text component3 = ((Component)val).gameObject.GetComponent<Text>();
			val.localPosition = new Vector3(-270f, val.localPosition.y, 0f);
			Text component4 = ((Component)gRank[i].transform.Find("Value")).gameObject.GetComponent<Text>();
			component.text = i + ".";
			component2.text = "-";
			component3.text = "-";
			component4.text = "-";
			if (LIPNHOMGGHF.JJKLBHGFJNF[i] <= 0)
			{
				continue;
			}
			if (category < 0)
			{
				component2.text = Progress.hiName[LIPNHOMGGHF.JJKLBHGFJNF[i]];
				if (Progress.charUnlock[Progress.hiChar[LIPNHOMGGHF.JJKLBHGFJNF[i]]] == 0)
				{
					component2.text = "???";
				}
				if (Progress.hiEntry > 0 && Progress.hiEntry == LIPNHOMGGHF.JJKLBHGFJNF[i])
				{
					((Graphic)component2).color = new Color(1f, 0.9f, 0.1f);
				}
				else
				{
					((Graphic)component2).color = Color.white;
				}
				component3.text = Characters.fedData[Progress.hiFed[LIPNHOMGGHF.JJKLBHGFJNF[i]]].name;
				if (category == -1)
				{
					component4.text = Progress.hiWeeks[LIPNHOMGGHF.JJKLBHGFJNF[i]] + " weeks";
				}
				if (category == -2)
				{
					component4.text = Progress.hiWins[LIPNHOMGGHF.JJKLBHGFJNF[i]].ToString("0") + "% wins";
				}
				if (category == -3)
				{
					component4.text = Progress.hiTitles[LIPNHOMGGHF.JJKLBHGFJNF[i]] + " titles";
				}
				if (category == -4)
				{
					component4.text = NAEEIFNFBBO.OHLEIAPHGOH("$", Progress.hiWealth[LIPNHOMGGHF.JJKLBHGFJNF[i]]);
				}
				if (category == -5)
				{
					component4.text = Progress.hiStats[LIPNHOMGGHF.JJKLBHGFJNF[i]].ToString("0") + "%";
				}
				if (category == -6)
				{
					component4.text = Progress.hiFriends[LIPNHOMGGHF.JJKLBHGFJNF[i]] + " friends";
				}
			}
			if (category == 0)
			{
				Roster roster = Characters.fedData[LIPNHOMGGHF.JJKLBHGFJNF[i]];
				component2.text = roster.name;
				if (LIPNHOMGGHF.JJKLBHGFJNF[i] == Progress.fed)
				{
					((Graphic)component2).color = new Color(1f, 0.9f, 0.1f);
				}
				else
				{
					((Graphic)component2).color = Color.white;
				}
				if (roster.booker > 0)
				{
					component3.text = Characters.c[roster.booker].name;
				}
				val.localPosition = new Vector3(-200f, val.localPosition.y, 0f);
				component4.text = roster.rating.ToString("0") + "%";
			}
			if (category <= 0)
			{
				continue;
			}
			Character character = Characters.c[LIPNHOMGGHF.JJKLBHGFJNF[i]];
			component2.text = character.name;
			if (Progress.charUnlock[LIPNHOMGGHF.JJKLBHGFJNF[i]] == 0)
			{
				component2.text = "???";
			}
			if (NAEEIFNFBBO.CBMHGKFFHJE == 1 && LIPNHOMGGHF.JJKLBHGFJNF[i] == Characters.star)
			{
				((Graphic)component2).color = new Color(1f, 0.9f, 0.1f);
			}
			else
			{
				((Graphic)component2).color = Color.white;
			}
			component3.text = Characters.fedData[character.fed].name;
			if (category >= 1 && category <= 6)
			{
				component4.text = character.stat[category].ToString("0") + "%";
			}
			if (category == 7)
			{
				component4.text = character.FOOLOEEKEAJ().ToString("0") + "%";
			}
			if (category == 8)
			{
				component4.text = NAEEIFNFBBO.OHLEIAPHGOH("$", character.salary);
			}
			if (category == 9)
			{
				component4.text = character.contract + " weeks";
			}
			if (category == 10 || category == 11)
			{
				component4.text = character.KKONGLJPBAG() + " years";
			}
			if (category >= 12 && category <= 16 && scope > 0 && scope < Characters.no_feds)
			{
				component4.text = Characters.fedData[scope].champDate[category - 12, i];
				if (category == 16 && Characters.fedData[scope].champ[5, i] > 0)
				{
					component3.text = "";
					component2.text = component2.text + " & " + Characters.c[Characters.fedData[scope].champ[5, i]].name;
					component2.text = Characters.c[Characters.fedData[scope].champ[4, i]].BEMDBFHJFAB(Characters.c[Characters.fedData[scope].champ[5, i]].id);
				}
			}
		}
	}
}

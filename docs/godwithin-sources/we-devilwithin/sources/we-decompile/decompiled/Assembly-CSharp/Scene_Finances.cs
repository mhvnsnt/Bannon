using UnityEngine;
using UnityEngine.UI;

public class Scene_Finances : MonoBehaviour
{
	public GameObject gFed;

	public Text textDate;

	public Text textEvent;

	public Text textAttendance;

	public int n;

	public int foc;

	public int focDelay = 30;

	public int no_finances;

	public GameObject[] gFinances = (GameObject[])(object)new GameObject[6];

	public Text[] textFinances = (Text[])(object)new Text[6];

	public int[] targetFinances = new int[6];

	public int[] showFinances = new int[6];

	public int oldBank;

	public int ticketPrice;

	public string[] disclaimer = new string[6];

	private void Start()
	{
		LIPNHOMGGHF.NMGIGLPKPCM(22);
		if (Progress.progress < 12)
		{
			Progress.progress = 12;
		}
		Character character = Characters.c[Characters.star];
		Roster roster = Characters.fedData[Progress.fed];
		gFed.GetComponent<Image>().sprite = MCDCDEBALPI.HJMMBCFGCKA[Progress.fed];
		textDate.text = Progress.CNAMECMHPLK(Progress.date, Progress.year);
		textEvent.text = Progress.NDJENMEHCOE(Progress.date, Progress.fed);
		if (Progress.show[Progress.date] <= 0)
		{
			Progress.attendance[Progress.date] = 0;
			ticketPrice = 0;
		}
		if (Progress.show[Progress.date] == 0)
		{
			textEvent.text = "None";
		}
		if (Progress.show[Progress.date] > 0)
		{
			ticketPrice = 10;
			if (Progress.show[Progress.date] >= 2)
			{
				ticketPrice = 15;
			}
			if (NAEEIFNFBBO.CBMHGKFFHJE == 2 && FFCEGMEAIBP.IOBFNECDOIH != null)
			{
				float num = 1f;
				if (Atlas.dislike[Progress.territory[Progress.date]] == 32)
				{
					num = 0.5f;
				}
				if (Atlas.like[Progress.territory[Progress.date]] == 32)
				{
					num += 1f;
				}
				ticketPrice = 4 + Mathf.RoundToInt((float)FFCEGMEAIBP.IOBFNECDOIH.KECOMKPCMFF() * num);
				if (FFCEGMEAIBP.IOBFNECDOIH.KECOMKPCMFF() == 0)
				{
					textEvent.text = "Cancelled";
					Progress.show[Progress.date] = 0;
					Progress.attendance[Progress.date] = 0;
					ticketPrice = 0;
				}
			}
		}
		textAttendance.text = NAEEIFNFBBO.OHLEIAPHGOH("", Progress.attendance[Progress.date]) + " x $" + ticketPrice;
		gFinances[0] = GameObject.Find("Career Finances");
		n = 1;
		gFinances[n] = GameObject.Find("Revenue");
		targetFinances[n] = Progress.attendance[Progress.date] * ticketPrice;
		showFinances[n] = 0;
		if (NAEEIFNFBBO.CBMHGKFFHJE == 1)
		{
			n = 2;
			gFinances[n] = GameObject.Find("Income");
			targetFinances[n] = 0;
			showFinances[n] = 0;
			if (character.salary > 0)
			{
				if (Progress.show[Progress.date] > 0)
				{
					targetFinances[n] = character.salary;
					if (Progress.result[Progress.date] < 0)
					{
						targetFinances[n] = Mathf.RoundToInt((float)targetFinances[n] * 0.5f);
						disclaimer[n] = " (Lost)";
					}
					if (Progress.show[Progress.date] >= 2)
					{
						targetFinances[n] = Mathf.RoundToInt((float)targetFinances[n] * 1.25f);
						disclaimer[n] = " (PPV Bonus)";
					}
					if (character.clause == -4 && Progress.result[Progress.date] <= 0)
					{
						targetFinances[n] = 0;
						disclaimer[n] = " (Paid to win)";
					}
					if (character.clause == -3 && Progress.result[Progress.date] > 0)
					{
						targetFinances[n] = 0;
						disclaimer[n] = " (Paid to lose)";
					}
					if (character.clause == 3 && Progress.result[Progress.date] > 0)
					{
						targetFinances[n] = Mathf.RoundToInt((float)targetFinances[n] * 1.25f);
						disclaimer[n] = " (Win Bonus)";
					}
				}
				if (character.clause == 4 && targetFinances[n] < character.salary)
				{
					targetFinances[n] = character.salary;
					disclaimer[n] = " (Guaranteed)";
				}
			}
			if (character.injury != 0 && character.clause == 5 && targetFinances[n] < character.worth)
			{
				targetFinances[n] = character.worth;
				disclaimer[n] = " (Insurance)";
			}
			if (Progress.show[Progress.date] == 5 || Progress.show[Progress.date] == 6)
			{
				targetFinances[n] = 0;
				disclaimer[n] = " (Donated)";
			}
			n = 3;
			gFinances[n] = GameObject.Find("Expenses");
			targetFinances[n] = character.salary / 10;
			showFinances[n] = 0;
			if (targetFinances[n] < character.worth / 10)
			{
				targetFinances[n] = character.worth / 10;
			}
			if (targetFinances[n] < Progress.bank / 100)
			{
				targetFinances[n] = Progress.bank / 100;
			}
			if (targetFinances[n] < 100)
			{
				targetFinances[n] = 100;
			}
			if (targetFinances[n] > character.worth / 2)
			{
				targetFinances[n] = character.worth / 2;
			}
			if (character.prop > 0 && character.agreement != 10)
			{
				GDFKEAMIOAG gDFKEAMIOAG = new GDFKEAMIOAG();
				gDFKEAMIOAG.KMOINLEIEFP(character.prop);
				targetFinances[n] += gDFKEAMIOAG.CHKGDFAGEBI;
				disclaimer[n] = " (Prop)";
			}
			if (character.relationship[1] > 0)
			{
				int num2 = 0;
				num2 = character.salary / 10;
				if (num2 < character.worth / 10)
				{
					num2 = character.worth / 10;
				}
				if (num2 < 100)
				{
					num2 = 100;
				}
				targetFinances[n] += num2;
				disclaimer[n] = " (Management)";
			}
			n = 4;
			gFinances[n] = GameObject.Find("Balance");
			showFinances[n] = Progress.bank;
			targetFinances[n] = Progress.bank + (targetFinances[2] - targetFinances[3]);
			oldBank = Progress.bank;
			Progress.bank = targetFinances[n];
		}
		if (NAEEIFNFBBO.CBMHGKFFHJE == 2)
		{
			if (Progress.show[Progress.date] == 5 || Progress.show[Progress.date] == 6)
			{
				targetFinances[n] = 0;
				disclaimer[n] = " (Donated)";
			}
			n = 2;
			gFinances[n] = GameObject.Find("Income");
			showFinances[n] = 0;
			targetFinances[n] = roster.GOJBCMJNOLL(Progress.date);
			n = 3;
			gFinances[n] = GameObject.Find("Expenses");
			targetFinances[n] = 0;
			showFinances[n] = 0;
			int num3 = Atlas.BHBLNLBAHFM(Progress.fed);
			targetFinances[n] = num3 * num3 * 50;
			if (roster.bank > 0)
			{
				int num4 = roster.bank / 50;
				if (num4 > targetFinances[1] / 2)
				{
					num4 = targetFinances[1] / 2;
				}
				targetFinances[n] += num4;
			}
			if (targetFinances[n] < 1000)
			{
				targetFinances[n] = 1000;
			}
			n = 4;
			gFinances[n] = GameObject.Find("Balance");
			showFinances[n] = roster.bank;
			Progress.profit[Progress.date] = targetFinances[1] - (targetFinances[2] + targetFinances[3]);
			targetFinances[n] = roster.bank + Progress.profit[Progress.date];
			oldBank = roster.bank;
			roster.bank = targetFinances[n];
		}
		no_finances = n;
		for (n = 1; n <= no_finances; n++)
		{
			textFinances[n] = ((Component)gFinances[n].transform.Find("Value")).gameObject.GetComponent<Text>();
		}
		if (NAEEIFNFBBO.DOFPCPKMACA != 1f)
		{
			MCDCDEBALPI.PKBDPLIFEIL(gFinances[0], (NAEEIFNFBBO.DOFPCPKMACA + 1f) / 2f, (NAEEIFNFBBO.DOFPCPKMACA + 1f) / 2f);
		}
	}

	private void Update()
	{
		//IL_021e: Unknown result type (might be due to invalid IL or missing references)
		//IL_0249: Unknown result type (might be due to invalid IL or missing references)
		//IL_0267: Unknown result type (might be due to invalid IL or missing references)
		//IL_00b2: Unknown result type (might be due to invalid IL or missing references)
		//IL_00dd: Unknown result type (might be due to invalid IL or missing references)
		//IL_00fb: Unknown result type (might be due to invalid IL or missing references)
		//IL_0330: Unknown result type (might be due to invalid IL or missing references)
		//IL_037b: Unknown result type (might be due to invalid IL or missing references)
		HKJOAJOKOIJ.NCOEPCFFBJA();
		BJMGCKGNCHO bJMGCKGNCHO = HKJOAJOKOIJ.NAADDLFFIHG[HKJOAJOKOIJ.EMLDNFEIKCK];
		if (focDelay > 0 && LPCGIBCKCLO.DMEPNPKLGFG <= 0)
		{
			focDelay--;
		}
		if (focDelay == 0 && foc == 0)
		{
			foc = 1;
		}
		for (n = 1; n <= no_finances; n++)
		{
			if (foc == n && focDelay == 0)
			{
				if (showFinances[n] != targetFinances[n])
				{
					gFinances[n].transform.localScale = new Vector3(Mathf.Lerp(gFinances[n].transform.localScale.x, 1.1f, 0.1f), Mathf.Lerp(gFinances[n].transform.localScale.y, 1.1f, 0.1f), 1f);
					float aPGBHKEPNMJ = 0.1f;
					if (HKJOAJOKOIJ.EOOBMIDCKIF != 0f || Input.GetKey((KeyCode)27) || bJMGCKGNCHO.HPOKFBBGEBG() != 0f)
					{
						aPGBHKEPNMJ = 0.5f;
					}
					showFinances[n] = NAEEIFNFBBO.JBPKPPIDCAB(showFinances[n], targetFinances[n], aPGBHKEPNMJ, 1);
					if (showFinances[n] == targetFinances[n])
					{
						foc++;
						focDelay = 10;
						if (foc > no_finances)
						{
							CHLPMKEGJBJ.DNNPEAOCDOG(CHLPMKEGJBJ.MOCKGJCFIDJ, 1f);
						}
						else
						{
							CHLPMKEGJBJ.DNNPEAOCDOG(CHLPMKEGJBJ.OPFEBOFFGAF[2], 1f);
						}
					}
				}
				else
				{
					foc++;
					focDelay = 5;
				}
				if (foc > no_finances)
				{
					RiskAd();
				}
			}
			else
			{
				gFinances[n].transform.localScale = new Vector3(Mathf.Lerp(gFinances[n].transform.localScale.x, 1f, 0.1f), Mathf.Lerp(gFinances[n].transform.localScale.y, 1f, 0.1f), 1f);
			}
			textFinances[n].text = NAEEIFNFBBO.OHLEIAPHGOH("$", showFinances[n]);
			if (foc >= n && showFinances[n] == targetFinances[n])
			{
				Text obj = textFinances[n];
				obj.text += disclaimer[n];
			}
			if (n == no_finances)
			{
				if (showFinances[n] > oldBank)
				{
					((Graphic)textFinances[n]).color = new Color(0f, 0.5f, 0f);
				}
				if (showFinances[n] < oldBank || showFinances[n] < 0)
				{
					((Graphic)textFinances[n]).color = new Color(0.6f, 0f, 0f);
				}
			}
		}
		if (foc <= no_finances || focDelay != 0 || (HKJOAJOKOIJ.EOOBMIDCKIF == 0f && !Input.GetKey((KeyCode)27) && bJMGCKGNCHO.HPOKFBBGEBG() == 0f))
		{
			return;
		}
		CHLPMKEGJBJ.DNNPEAOCDOG(CHLPMKEGJBJ.CPJAPKAKGEE[1], -0.1f, 0.5f);
		LIPNHOMGGHF.PMIIOCMHEAE(23);
		if (NAEEIFNFBBO.CBMHGKFFHJE == 1)
		{
			Progress.showBank = Progress.bank;
			if (NEGAFEHECNL.ONMHENKFKEA() > 0)
			{
				LIPNHOMGGHF.PMIIOCMHEAE(70);
			}
		}
	}

	public void RiskAd()
	{
		if (LPCGIBCKCLO.JENKPJKGNHE())
		{
			int num = 1;
			if (NAEEIFNFBBO.CBMHGKFFHJE == 1 && NAEEIFNFBBO.EPNLHPHFEOB <= 0 && Progress.date <= 47 && Characters.c[Characters.star].injury == 0 && Progress.show[Progress.date + 1] > 0 && Progress.promo[Progress.date + 1] == 0 && NAEEIFNFBBO.PMEEFNOLAGF(0, 2) == 0)
			{
				num = 0;
			}
			if (num > 0)
			{
				LPCGIBCKCLO.LJJKNNODIBJ();
				focDelay = 15;
			}
		}
	}
}

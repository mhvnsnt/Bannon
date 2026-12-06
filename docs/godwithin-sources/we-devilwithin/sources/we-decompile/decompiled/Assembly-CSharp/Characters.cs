using System;
using System.IO;
using System.Runtime.Serialization.Formatters.Binary;
using UnityEngine;
using UnityEngine.UI;

[Serializable]
public static class Characters
{
	public static float latestVersion = 1.8f;

	public static float currentVersion = latestVersion;

	public static int no_chars = 350;

	public static Character[] c = new Character[no_chars + 1];

	public static int star;

	public static int wrestler;

	public static int booker;

	public static int cyc;

	public static int foc = 1;

	public static int edit = 1;

	public static int clone;

	public static int cloneAgenda;

	public static int no_costumes = 3;

	public static int cloneCost;

	public static int[] podcasters = new int[15]
	{
		4, 10, 14, 28, 44, 93, 112, 115, 169, 213,
		281, 317, 329, 334, 338
	};

	public static int fraud = 0;

	public static int fed = 1;

	public static int no_feds = 10;

	public static int school = 9;

	public static int fedLimit = 48;

	public static Roster[] fedData = new Roster[no_feds + 1];

	public static int topFed;

	public static int bottomFed;

	public static GameObject gProfile;

	public static GameObject gName;

	public static GameObject gFed;

	public static GameObject gStatPrompt;

	public static GameObject gFedProfile;

	public static GameObject[] gMeter = (GameObject[])(object)new GameObject[8];

	public static string[] statName = new string[7] { "", "Popularity", "Strength", "Skill", "Agility", "Stamina", "Attitude" };

	public static Text[] textStatTitle = (Text[])(object)new Text[7];

	public static Text[] textStatValue = (Text[])(object)new Text[7];

	public static GameObject gContract;

	public static GameObject gCash;

	public static GameObject gSum;

	public static Text textName;

	public static Text textSalary;

	public static Text textContract;

	public static Text textClause;

	public static Text textCash;

	public static int[] profileChar = new int[4];

	public static int[] profileRole = new int[4];

	public static GameObject gOverlay;

	public static void CPKGFHMGIKA()
	{
		if (NAEEIFNFBBO.CBMHGKFFHJE == 2)
		{
			for (int i = 1; i <= Atlas.no_territories; i++)
			{
				if ((i != Progress.territory[Progress.date] || Progress.show[Progress.date] == 0) && Atlas.fans[i] > 1000)
				{
					Atlas.fans[i] = Mathf.RoundToInt((float)Atlas.fans[i] * 0.95f);
					if (Atlas.fans[i] < 1000)
					{
						Atlas.fans[i] = 1000;
					}
				}
			}
		}
		for (int j = 1; j <= 8; j++)
		{
			if (NAEEIFNFBBO.CBMHGKFFHJE == 1 || j != Progress.fed)
			{
				int num = Progress.show[Progress.date];
				if (j != Progress.fed && num <= 0)
				{
					num = 1;
				}
				if (num > 0)
				{
					int num2 = NAEEIFNFBBO.PMEEFNOLAGF(0, 4);
					if (num2 == 1)
					{
						fedData[j].FPLEDLCKLCA(Random.Range(70f, 99f), 1);
					}
					if (num2 == 2)
					{
						fedData[j].rating += Random.Range(-2f, 2f);
					}
					if (fedData[j].champ[1, 1] > 0 && c[fedData[j].champ[1, 1]].fed == j && (num2 == 3 || (NAEEIFNFBBO.CBMHGKFFHJE == 1 && star == fedData[j].champ[1, 1])))
					{
						fedData[j].rating = Mathf.MoveTowards(fedData[j].rating, c[fedData[j].champ[1, 1]].stat[1], 1f);
					}
				}
				if (NAEEIFNFBBO.CBMHGKFFHJE == 2)
				{
					int num2 = Atlas.IEAIDIKOFGA(j);
					if (num2 != Progress.territory[Progress.date])
					{
						Atlas.fans[num2] = World.KJJJAHKNCOH(j);
					}
				}
			}
			if (fedData[j].rating < 60f)
			{
				fedData[j].rating = 60f;
			}
			if (fedData[j].rating > 99f)
			{
				fedData[j].rating = 99f;
			}
		}
		CPOIANBPKOO();
	}

	public static string DBAHDHJBCLN(float NALEIJHPOHN)
	{
		int num = (Mathf.RoundToInt(NALEIJHPOHN * 100f) - 26) / 12;
		string text = num + "ft";
		int num2 = Mathf.RoundToInt(NALEIJHPOHN * 100f) - (num * 12 + 26);
		if (num2 > 0)
		{
			text = text + " " + num2 + "in";
		}
		return text;
	}

	public static void CDMLNPKHNEC(int KJELLNJFNGO, int GKNIAFAOLJK, int PKBFPMCEHCM)
	{
		int num = Progress.BGCPGLHJMPJ();
		for (int i = 1; i <= no_chars; i++)
		{
			if (i == KJELLNJFNGO || i == GKNIAFAOLJK || i == star || c[i].fed <= 0)
			{
				continue;
			}
			if (PKBFPMCEHCM > 0)
			{
				if ((KJELLNJFNGO == star && c[i].FCLMBNCBFLE(GKNIAFAOLJK) > 0 && c[i].FCLMBNCBFLE(KJELLNJFNGO) <= 0) || (GKNIAFAOLJK == star && c[i].FCLMBNCBFLE(KJELLNJFNGO) > 0 && c[i].FCLMBNCBFLE(GKNIAFAOLJK) <= 0))
				{
					Debug.Log((object)(c[i].name + " reacting to " + c[KJELLNJFNGO]?.ToString() + "'s new friendship with " + c[GKNIAFAOLJK].name + " (existing friend)"));
					Progress.opponent[num] = i;
				}
				if ((KJELLNJFNGO == star && c[i].FCLMBNCBFLE(GKNIAFAOLJK) < 0 && c[i].FCLMBNCBFLE(KJELLNJFNGO) >= 0) || (GKNIAFAOLJK == star && c[i].FCLMBNCBFLE(KJELLNJFNGO) < 0 && c[i].FCLMBNCBFLE(GKNIAFAOLJK) >= 0))
				{
					Debug.Log((object)(c[i].name + " reacting to " + c[KJELLNJFNGO]?.ToString() + "'s new friendship with " + c[GKNIAFAOLJK].name + " (existing enemy)"));
					c[i].relationship[4] = star;
				}
			}
			if (PKBFPMCEHCM < 0 && ((KJELLNJFNGO == star && c[i].FCLMBNCBFLE(GKNIAFAOLJK) > 0) || (GKNIAFAOLJK == star && c[i].FCLMBNCBFLE(KJELLNJFNGO) > 0)))
			{
				Debug.Log((object)(c[i].name + " reacting to " + c[KJELLNJFNGO]?.ToString() + "'s new rivalry with " + c[GKNIAFAOLJK].name));
				c[i].relationship[4] = star;
			}
		}
	}

	public static void HOHOENJOBGL()
	{
		for (int i = 1; i <= no_feds; i++)
		{
			for (int j = 0; j <= 5; j++)
			{
				int num = Progress.date;
				int num2 = Progress.year;
				for (int k = 1; k <= 10; k++)
				{
					num -= NAEEIFNFBBO.PMEEFNOLAGF(1, 6) * 4;
					if (num < 1)
					{
						num += 48;
						num2--;
					}
					fedData[i].champDate[j, k] = Progress.CNAMECMHPLK(num, num2, 0);
				}
			}
		}
	}

	public static void BGGLAOEGEAH(int MIKJECJFADB, int IDHFOGNOIFC = 1)
	{
		if ((Object)(object)gFedProfile == (Object)null)
		{
			gFedProfile = GameObject.Find("Fed Profile");
		}
		((Component)gFedProfile.transform.Find("Header/Name")).GetComponent<Text>().text = fedData[MIKJECJFADB].name;
		((Component)gFedProfile.transform.Find("Contract/Company")).GetComponent<Image>().sprite = MCDCDEBALPI.HJMMBCFGCKA[MIKJECJFADB];
		IJFFELJIMMH(((Component)gFedProfile.transform.Find("Header/Meter")).gameObject, fedData[MIKJECJFADB].MIDHGBFOMOH(0));
		IJFFELJIMMH(((Component)gFedProfile.transform.Find("Stat01/Meter")).gameObject, fedData[MIKJECJFADB].rating);
		((Component)gFedProfile.transform.Find("Stat01/Value")).GetComponent<Text>().text = fedData[MIKJECJFADB].rating.ToString("0");
		float bOHABCMHGMB = 0f;
		if (fedData[MIKJECJFADB].champ[1, 1] > 0)
		{
			bOHABCMHGMB = c[fedData[MIKJECJFADB].champ[1, 1]].stat[1];
		}
		IJFFELJIMMH(((Component)gFedProfile.transform.Find("Stat02/Meter")).gameObject, bOHABCMHGMB);
		((Component)gFedProfile.transform.Find("Stat02/Value")).GetComponent<Text>().text = bOHABCMHGMB.ToString("0");
		IJFFELJIMMH(((Component)gFedProfile.transform.Find("Stat03/Meter")).gameObject, fedData[MIKJECJFADB].MIDHGBFOMOH(7));
		((Component)gFedProfile.transform.Find("Stat03/Value")).GetComponent<Text>().text = fedData[MIKJECJFADB].MIDHGBFOMOH(7).ToString("0");
		IJFFELJIMMH(((Component)gFedProfile.transform.Find("Stat04/Meter")).gameObject, fedData[MIKJECJFADB].MIDHGBFOMOH(8));
		((Component)gFedProfile.transform.Find("Stat04/Value")).GetComponent<Text>().text = fedData[MIKJECJFADB].MIDHGBFOMOH(8).ToString("0");
		IJFFELJIMMH(((Component)gFedProfile.transform.Find("Stat05/Meter")).gameObject, fedData[MIKJECJFADB].CEHILACADNN(100));
		((Component)gFedProfile.transform.Find("Stat05/Value")).GetComponent<Text>().text = fedData[MIKJECJFADB].CEHILACADNN(100).ToString("0");
		IJFFELJIMMH(((Component)gFedProfile.transform.Find("Stat06/Meter")).gameObject, Atlas.BHBLNLBAHFM(MIKJECJFADB, 100));
		MCDCDEBALPI.BBLJCJMDDLO(((Component)gFedProfile.transform.Find("Stat06/Meter")).gameObject, fedData[MIKJECJFADB].colourR, fedData[MIKJECJFADB].colourG, fedData[MIKJECJFADB].colourB);
		((Component)gFedProfile.transform.Find("Stat06/Value")).GetComponent<Text>().text = Atlas.BHBLNLBAHFM(MIKJECJFADB, 100).ToString("0");
		((Component)gFedProfile.transform.Find("Contract/Wages")).GetComponent<Text>().text = NAEEIFNFBBO.OHLEIAPHGOH("$", fedData[MIKJECJFADB].GOJBCMJNOLL());
		((Component)gFedProfile.transform.Find("Contract/Staff")).GetComponent<Text>().text = fedData[MIKJECJFADB].size + " staff";
		LCOPIKBOMFL(((Component)gFedProfile.transform.Find("Contract/Cash")).gameObject, fedData[MIKJECJFADB].bank);
	}

	public static void PKFMPDIHKIA()
	{
		for (int i = 1; i <= no_chars; i++)
		{
			c[i].news = 0;
			c[i].IHKBFBKBGIB();
			float num = 1f - 0.1f * (float)NAEEIFNFBBO.LPNCPCPAIAF;
			if (NAEEIFNFBBO.CBMHGKFFHJE == 1 && NAEEIFNFBBO.EPNLHPHFEOB >= 0 && i == star && Progress.sleepHours > 1)
			{
				num = 0f;
			}
			if (NAEEIFNFBBO.CBMHGKFFHJE == 2)
			{
				num = 0.75f;
			}
			c[i].health += c[i].stat[5] * num;
			if (c[i].health > 100f)
			{
				c[i].health = 100f;
			}
			if (c[i].injury != 0)
			{
				c[i].health = 0f;
			}
			for (int j = 1; j <= 16; j++)
			{
				if (c[i].scar[j] > 0)
				{
					c[i].scar[j]--;
				}
			}
			if (i == star && num > 0f)
			{
				c[i].spirit = (c[i].spirit + 50f) / 2f;
			}
			if (i != star)
			{
				c[i].spirit = (c[i].spirit + (float)NAEEIFNFBBO.PMEEFNOLAGF(25, 75)) / 2f;
			}
			if (c[i].spirit < 25f)
			{
				c[i].spirit = 25f;
			}
			if (i == star)
			{
				for (int k = 2; k <= 5; k++)
				{
					if (Random.Range(-150f, c[i].stat[k]) > 60f)
					{
						c[i].stat[k] -= Random.Range(0f, c[i].stat[k] / 100f);
					}
				}
				if (NAEEIFNFBBO.PMEEFNOLAGF(1, NAEEIFNFBBO.CBMHGKFFHJE) == 1)
				{
					c[i].CGCGAAFNCED(Random.Range(-1f, 1f), Random.Range(-1f, 1f));
				}
				if (NAEEIFNFBBO.CBMHGKFFHJE == 2 && i != wrestler)
				{
					c[i].salary = c[i].BKKEKEGBAGJ();
					c[i].contract = 0;
					c[i].clause = 0;
				}
			}
			if (NAEEIFNFBBO.CBMHGKFFHJE == 2 && i == fedData[c[i].fed].booker && c[i].health > 50f)
			{
				c[i].health = 50f;
			}
			if (i != star && c[i].fed > 0 && c[i].fed <= school)
			{
				if ((c[i].fed != Progress.fed || NAEEIFNFBBO.CBMHGKFFHJE == 1) && (c[i].role == 1 || NAEEIFNFBBO.PMEEFNOLAGF(0, 2) == 0) && Random.Range(0f, c[i].health) > 75f && i != Progress.opponent[Progress.date])
				{
					c[i].health *= Random.Range(0f, c[i].stat[5] / 100f);
					if (Random.Range(0f, c[i].stat[5] * 2f) <= 1f && c[i].fed != Progress.fed)
					{
						c[i].injury = NAEEIFNFBBO.PMEEFNOLAGF(1, 10);
						c[i].injuryTime = NAEEIFNFBBO.PMEEFNOLAGF(1, 8);
					}
				}
				for (int l = 1; l <= 6; l++)
				{
					float num2 = c[i].stat[l];
					if (NAEEIFNFBBO.PMEEFNOLAGF(1, 6) == l)
					{
						c[i].stat[l] += Random.Range(-1f, 1f);
					}
					if (NAEEIFNFBBO.PMEEFNOLAGF(1, 12) == l)
					{
						float num3 = Random.Range(60f, 99f);
						c[i].stat[l] = Mathf.MoveTowards(c[i].stat[l], num3, Random.Range(0.1f, 1f));
					}
					if (l == 1)
					{
						if (c[i].FBIIPBMKAGK() > 0 && c[i].stat[l] < num2 && c[i].stat[1] < fedData[c[i].fed].rating)
						{
							c[i].stat[1] = Mathf.Lerp(c[i].stat[1], num2, Random.Range(0.5f, 1f));
						}
						if (c[i].FBIIPBMKAGK(1) > 0 && c[i].stat[1] < fedData[c[i].fed].rating)
						{
							c[i].stat[1] += Random.Range(0f, 1f);
						}
						if (c[i].stat[1] > fedData[c[i].fed].rating && c[i].stat[1] > num2)
						{
							c[i].stat[1] = Mathf.Lerp(num2, c[i].stat[1], Random.Range(0f, 1f));
						}
					}
					if (c[i].KKONGLJPBAG() >= 40 && c[i].stat[l] > num2 && l >= 2 && l <= 5)
					{
						c[i].stat[l] = Mathf.Lerp(num2, c[i].stat[l], Random.Range(0.5f, 1f));
					}
					if (l == 2 && c[i].stat[l] > num2)
					{
						c[i].CGCGAAFNCED(Random.Range(0f, 1f), 1f);
					}
					if (l == 2 && c[i].stat[l] < num2)
					{
						c[i].CGCGAAFNCED(0f - Random.Range(0f, 1f), -1f);
					}
					if (l == 3 && c[i].stat[l] != num2)
					{
						c[i].CGCGAAFNCED(Random.Range(-1f, 1f), Random.Range(-1f, 1f));
					}
					if (l >= 4 && l <= 5 && c[i].stat[l] > num2)
					{
						c[i].CGCGAAFNCED(-1f, 0f - Random.Range(0f, 1f));
					}
					if (l >= 4 && l <= 5 && c[i].stat[l] < num2)
					{
						c[i].CGCGAAFNCED(1f, Random.Range(0f, 1f));
					}
				}
			}
			c[i].DHJJAFGEJML();
			c[i].LLJKACBKKJM();
			for (int m = 1; m <= 2; m++)
			{
				if (c[i].relationship[m] > 0)
				{
					Debug.Log((object)("Relationship " + m + " for char" + i + " (" + c[i].name + ") = " + c[i].relationship[m]));
					if (c[c[i].relationship[m]].fed != c[i].fed)
					{
						c[i].relationship[m] = 0;
					}
				}
			}
			if (i == fedData[c[i].fed].champ[4, 1])
			{
				c[i].relationship[2] = fedData[c[i].fed].champ[5, 1];
			}
			if (i == fedData[c[i].fed].champ[5, 1])
			{
				c[i].relationship[2] = fedData[c[i].fed].champ[4, 1];
			}
			for (int n = 1; n <= 6; n++)
			{
				if (c[i].relationship[n] == c[i].id || c[i].relationship[n] > no_chars)
				{
					c[i].relationship[n] = 0;
				}
			}
			if (c[i].age < 16)
			{
				c[i].age++;
			}
			if (NAEEIFNFBBO.CBMHGKFFHJE == 1 && c[i].clause == 8 && c[i].relationship[4] == 0)
			{
				c[i].relationship[4] = fedData[c[i].fed].champ[NAEEIFNFBBO.PMEEFNOLAGF(1, 2), 1];
				if (c[i].gender == 1)
				{
					c[i].relationship[4] = fedData[c[i].fed].champ[3, 1];
				}
				if (c[i].relationship[2] > 0)
				{
					c[i].relationship[4] = fedData[c[i].fed].champ[NAEEIFNFBBO.PMEEFNOLAGF(4, 5), 1];
				}
			}
			if (c[i].fed == no_feds && i != fedData[c[i].fed].booker && i != wrestler)
			{
				c[i].contract = 0;
			}
		}
		LIPNHOMGGHF.IOMOGCLAPFD = 0;
	}

	public static void IBPHHBIPICL()
	{
		Debug.Log((object)"Relocating characters");
		for (int i = 1; i <= no_chars; i++)
		{
			if (i == star || c[i].dead > 0)
			{
				continue;
			}
			if (c[i].fed == 0 || c[i].absent != 0)
			{
				c[i].IBPHHBIPICL(0);
				continue;
			}
			int num = c[i].LNANBDHGONM();
			if (c[i].location != num)
			{
				c[i].IBPHHBIPICL(num);
			}
		}
		if (LIPNHOMGGHF.FAKHAFKOBPB == 50 && NAEEIFNFBBO.CBMHGKFFHJE == 1 && NAEEIFNFBBO.EPNLHPHFEOB > 0 && Progress.show[Progress.date] == 6 && Progress.hours == Progress.callTime - 3 && c[star].location == 14)
		{
			OPCAAOFCOOE();
		}
	}

	public static void GPHPAEIGCOB()
	{
		for (int i = 341; i <= no_chars; i++)
		{
			c[i] = new Character();
			c[i].PNNCNPKGGGD(i);
			c[i].fed = -1;
			int num = 0;
			if (fedData[num].size >= fedLimit)
			{
				num = 10;
			}
			c[i].HOIEFGAPONH(num);
			clone = 242;
			c[i].GNKFAMLICHJ(c[clone]);
			for (int j = 1; j <= 3; j++)
			{
				c[i].costume[j].GOJJIPDDJPI(c[clone].costume[j]);
			}
			c[i].OPGJPHFIOEN(c[clone]);
			c[i].KCFGMALGOJI(c[clone]);
			c[i].DOIDHMGAHBL(c[clone]);
		}
	}

	public static void IDGMJPFGHPA()
	{
		gProfile = GameObject.Find("Profile");
		gName = ((Component)gProfile.transform.Find("Header/Name")).gameObject;
		textName = gName.GetComponent<Text>();
		gMeter[0] = ((Component)gProfile.transform.Find("Header/Meter")).gameObject;
		for (cyc = 1; cyc <= 6; cyc++)
		{
			gMeter[cyc] = ((Component)gProfile.transform.Find("Stat" + cyc.ToString("00") + "/Meter")).gameObject;
			textStatTitle[cyc] = ((Component)gProfile.transform.Find("Stat" + cyc.ToString("00") + "/Title")).gameObject.GetComponent<Text>();
			textStatValue[cyc] = ((Component)gProfile.transform.Find("Stat" + cyc.ToString("00") + "/Value")).gameObject.GetComponent<Text>();
		}
		gContract = ((Component)gProfile.transform.Find("Contract")).gameObject;
		gFed = ((Component)gContract.transform.Find("Company")).gameObject;
		textSalary = ((Component)gContract.transform.Find("Salary")).gameObject.GetComponent<Text>();
		textContract = ((Component)gContract.transform.Find("Weeks")).gameObject.GetComponent<Text>();
		textClause = ((Component)gContract.transform.Find("Clause")).gameObject.GetComponent<Text>();
		gCash = ((Component)gContract.transform.Find("Cash")).gameObject;
		gSum = ((Component)gCash.transform.Find("Sum")).gameObject;
		textCash = gSum.GetComponent<Text>();
		gStatPrompt = ((Component)gProfile.transform.Find("Prompt")).gameObject;
		if ((LIPNHOMGGHF.FAKHAFKOBPB == 11 || LIPNHOMGGHF.FAKHAFKOBPB == 20) && HKJOAJOKOIJ.NAADDLFFIHG[HKJOAJOKOIJ.EMLDNFEIKCK].BPJFLJPKKJK > 1)
		{
			gStatPrompt.SetActive(true);
		}
		else
		{
			gStatPrompt.SetActive(false);
		}
	}

	public static void BHJOGCIDMII(int IEJFDJCMPPD)
	{
		int num = 1;
		profileChar = new int[no_costumes + 1];
		profileRole = new int[no_costumes + 1];
		profileChar[1] = IEJFDJCMPPD;
		profileRole[1] = c[IEJFDJCMPPD].role;
		if (LIPNHOMGGHF.FAKHAFKOBPB == 11)
		{
			if (LIPNHOMGGHF.BCKLOCJPIMD == 1 || LIPNHOMGGHF.BCKLOCJPIMD == 3 || LIPNHOMGGHF.BCKLOCJPIMD == 7)
			{
				for (num = 1; num <= no_costumes; num++)
				{
					profileChar[num] = IEJFDJCMPPD;
					profileRole[num] = num;
				}
			}
			if (LIPNHOMGGHF.BCKLOCJPIMD == 2)
			{
				profileRole[1] = FFCEGMEAIBP.DJCDPNPLICD[FFCEGMEAIBP.JAJNDBDHNGH];
			}
			if (LIPNHOMGGHF.BCKLOCJPIMD == 4)
			{
				if (FFCEGMEAIBP.JAJNDBDHNGH == 1)
				{
					profileRole[1] = 2;
				}
				if (FFCEGMEAIBP.JAJNDBDHNGH == 2)
				{
					profileRole[1] = 1;
				}
			}
		}
		if (profileChar[2] != 0)
		{
			return;
		}
		num = 1;
		int num2 = 0;
		if (((NAEEIFNFBBO.CBMHGKFFHJE == 2 && LIPNHOMGGHF.FAKHAFKOBPB == 20) || LIPNHOMGGHF.FAKHAFKOBPB == 15) && IEJFDJCMPPD == fedData[c[IEJFDJCMPPD].fed].booker)
		{
			num2 = 1;
		}
		if (num2 != 0)
		{
			profileRole[1] = 2;
			if (fedData[c[IEJFDJCMPPD].fed].champ[1, 1] > 0 && fedData[c[IEJFDJCMPPD].fed].champ[1, 1] != IEJFDJCMPPD)
			{
				num++;
				profileChar[num] = fedData[c[IEJFDJCMPPD].fed].champ[1, 1];
				profileRole[num] = 1;
			}
			if (fedData[c[IEJFDJCMPPD].fed].owner > 0 && fedData[c[IEJFDJCMPPD].fed].owner != fedData[c[IEJFDJCMPPD].fed].champ[1, 1] && fedData[c[IEJFDJCMPPD].fed].owner != IEJFDJCMPPD)
			{
				num++;
				profileChar[num] = fedData[c[IEJFDJCMPPD].fed].owner;
				profileRole[num] = 2;
			}
		}
		else
		{
			if (c[IEJFDJCMPPD].relationship[2] > 0 && c[IEJFDJCMPPD].fed == c[c[IEJFDJCMPPD].relationship[2]].fed)
			{
				num++;
				profileChar[num] = c[IEJFDJCMPPD].relationship[2];
				profileRole[num] = 1;
			}
			if (c[IEJFDJCMPPD].relationship[1] > 0 && c[IEJFDJCMPPD].relationship[1] != c[IEJFDJCMPPD].relationship[2] && c[IEJFDJCMPPD].fed == c[c[IEJFDJCMPPD].relationship[1]].fed)
			{
				num++;
				profileChar[num] = c[IEJFDJCMPPD].relationship[1];
				profileRole[num] = 2;
			}
		}
	}

	public static void KADHGHDMENL()
	{
		if (fedData == null)
		{
			fedData = new Roster[no_feds + 1];
		}
		for (cyc = 0; cyc <= no_feds; cyc++)
		{
			if (fedData[cyc] == null)
			{
				fedData[cyc] = new Roster();
				fedData[cyc].PIMGMPBCODM(cyc, 1);
			}
			else
			{
				fedData[cyc].size = 0;
				fedData[cyc].roster = new int[fedLimit + 1];
			}
		}
		for (cyc = 1; cyc <= no_chars; cyc++)
		{
			c[cyc].fed = -1;
		}
		for (cyc = 1; cyc <= no_chars; cyc++)
		{
			if (c[cyc].fed == -1)
			{
				int num = NAEEIFNFBBO.PMEEFNOLAGF(1, no_feds);
				if (fedData[num].size >= 35 && num != school)
				{
					num = NAEEIFNFBBO.PMEEFNOLAGF(0, no_feds);
				}
				while (fedData[num].size >= fedLimit)
				{
					num = NAEEIFNFBBO.PMEEFNOLAGF(0, no_feds);
				}
				c[cyc].HOIEFGAPONH(num);
				if (num > 0 && c[cyc].relationship[2] > 0 && fedData[num].size < fedLimit)
				{
					c[c[cyc].relationship[2]].HOIEFGAPONH(num);
				}
			}
		}
		for (cyc = 0; cyc <= no_feds; cyc++)
		{
			fedData[cyc].DCBBAJADDFH();
		}
	}

	public static void MKFNIFJNLEK(int DLMLPINGCBA, int GMJKGKDFHOH, int ADKBAGHAIGH = 10)
	{
		LIPNHOMGGHF.JGNMFJLONMA = ADKBAGHAIGH;
		LIPNHOMGGHF.JJKLBHGFJNF = new int[LIPNHOMGGHF.JGNMFJLONMA + 1];
		LIPNHOMGGHF.ILEGPMAAJAJ = new int[no_chars + 1];
		for (int i = 1; i <= LIPNHOMGGHF.JGNMFJLONMA; i++)
		{
			int num = 0;
			if (LIPNHOMGGHF.FAKHAFKOBPB == 11 && DLMLPINGCBA == 0 && GMJKGKDFHOH >= 0 && GMJKGKDFHOH <= no_feds)
			{
				num = fedData[GMJKGKDFHOH].roster[i];
			}
			if (DLMLPINGCBA == 12 && GMJKGKDFHOH >= 1 && GMJKGKDFHOH <= no_feds)
			{
				num = fedData[GMJKGKDFHOH].champ[0, i];
			}
			if (DLMLPINGCBA >= 13 && DLMLPINGCBA <= 16 && GMJKGKDFHOH >= 1 && GMJKGKDFHOH <= 9)
			{
				num = fedData[GMJKGKDFHOH].champ[DLMLPINGCBA - 12, i];
			}
			if (num == 0)
			{
				float num2 = -1f;
				string strB = "zzz";
				for (int j = 1; j <= no_chars; j++)
				{
					if (LIPNHOMGGHF.ILEGPMAAJAJ[j] != 0 || ((GMJKGKDFHOH < 0 || GMJKGKDFHOH > no_feds || c[j].fed != GMJKGKDFHOH) && (GMJKGKDFHOH <= no_feds || c[j].fed < 1 || c[j].fed >= no_feds)))
					{
						continue;
					}
					if (LIPNHOMGGHF.FAKHAFKOBPB == 11)
					{
						if (DLMLPINGCBA == 1 && string.Compare(c[j].name, strB) <= 0)
						{
							num = j;
							strB = c[j].name;
						}
						if (DLMLPINGCBA == 1 && string.Compare(c[j].name, "zzz") > 0)
						{
							num = j;
						}
						if (DLMLPINGCBA == 2 && c[j].health > num2)
						{
							num = j;
							num2 = c[j].health;
						}
						if (DLMLPINGCBA >= 3 && DLMLPINGCBA <= 8 && c[j].stat[DLMLPINGCBA - 2] > num2)
						{
							num = j;
							num2 = c[j].stat[DLMLPINGCBA - 2];
						}
						if (DLMLPINGCBA == 9 && (float)(c[j].salary * (c[j].contract + 1)) > num2)
						{
							num = j;
							num2 = c[j].salary * (c[j].contract + 1);
						}
						continue;
					}
					if (DLMLPINGCBA >= 1 && DLMLPINGCBA <= 6 && c[j].stat[DLMLPINGCBA] > num2)
					{
						num = j;
						num2 = c[j].stat[DLMLPINGCBA];
					}
					if (DLMLPINGCBA == 7 && c[j].FOOLOEEKEAJ() > num2)
					{
						num = j;
						num2 = c[j].FOOLOEEKEAJ();
					}
					if (DLMLPINGCBA == 8 && (float)c[j].salary > num2)
					{
						num = j;
						num2 = c[j].salary;
					}
					if (DLMLPINGCBA == 9 && (float)c[j].contract > num2)
					{
						num = j;
						num2 = c[j].contract;
					}
					if (DLMLPINGCBA == 10 && (float)c[j].age > num2)
					{
						num = j;
						num2 = c[j].age;
					}
					if (DLMLPINGCBA == 11 && ((float)c[j].age < num2 || num2 < 0f))
					{
						num = j;
						num2 = c[j].age;
					}
				}
			}
			if (num > 0)
			{
				LIPNHOMGGHF.JJKLBHGFJNF[i] = num;
				LIPNHOMGGHF.ILEGPMAAJAJ[num] = i;
			}
		}
	}

	public static void LCOPIKBOMFL(GameObject GOCJBKNMFND, int NEJAGOANPLP)
	{
		//IL_005e: Unknown result type (might be due to invalid IL or missing references)
		//IL_0042: Unknown result type (might be due to invalid IL or missing references)
		//IL_015b: Unknown result type (might be due to invalid IL or missing references)
		//IL_0172: Unknown result type (might be due to invalid IL or missing references)
		//IL_0182: Unknown result type (might be due to invalid IL or missing references)
		//IL_018c: Unknown result type (might be due to invalid IL or missing references)
		//IL_01a4: Unknown result type (might be due to invalid IL or missing references)
		//IL_01b4: Unknown result type (might be due to invalid IL or missing references)
		//IL_01be: Unknown result type (might be due to invalid IL or missing references)
		GameObject gameObject = ((Component)GOCJBKNMFND.transform.Find("Sum")).gameObject;
		Text component = gameObject.GetComponent<Text>();
		component.text = NAEEIFNFBBO.OHLEIAPHGOH("$", NEJAGOANPLP);
		if (NEJAGOANPLP <= 0)
		{
			((Graphic)component).color = new Color(0.9f, 0.3f, 0.15f);
		}
		else
		{
			((Graphic)component).color = new Color(1f, 0.95f, 0.45f);
		}
		float num = 0.7f;
		float num2 = -65f;
		float num3 = 130f;
		if (Mathf.Abs(NEJAGOANPLP) < 10)
		{
			num = 0.7f;
			num2 = -35f;
			num3 = 130f;
		}
		if (Mathf.Abs(NEJAGOANPLP) >= 10)
		{
			num = 0.7f;
			num2 = -45f;
			num3 = 130f;
		}
		if (Mathf.Abs(NEJAGOANPLP) >= 100)
		{
			num = 0.7f;
			num2 = -55f;
			num3 = 130f;
		}
		if (Mathf.Abs(NEJAGOANPLP) >= 1000)
		{
			num = 0.7f;
			num2 = -65f;
			num3 = 130f;
		}
		if (Mathf.Abs(NEJAGOANPLP) >= 10000)
		{
			num = 0.7f;
			num2 = -70f;
			num3 = 125f;
		}
		if (Mathf.Abs(NEJAGOANPLP) >= 100000)
		{
			num = 0.6f;
			num2 = -75f;
			num3 = 125f;
		}
		if (Mathf.Abs(NEJAGOANPLP) >= 1000000)
		{
			num = 0.525f;
			num2 = -75f;
			num3 = 125f;
		}
		GOCJBKNMFND.transform.localScale = new Vector3(num, num, num);
		GOCJBKNMFND.transform.localPosition = new Vector3(num2, GOCJBKNMFND.transform.localPosition.y, GOCJBKNMFND.transform.localPosition.z);
		gameObject.transform.localPosition = new Vector3(num3, gameObject.transform.localPosition.y, gameObject.transform.localPosition.z);
	}

	public static void OPCAAOFCOOE()
	{
		Debug.Log((object)"Organizing funeral");
		for (int i = 1; i <= no_chars; i++)
		{
			if (c[i].location == 14 && i != star)
			{
				c[i].IBPHHBIPICL(0);
			}
		}
		HAPFAOIMGOL.DFJPIIBOEME(14, 1);
		float num = 15f;
		int num2 = NAEEIFNFBBO.ILLMCDIFFON;
		if (num2 > 18)
		{
			num2 = 18;
		}
		for (int j = 0; j <= num2; j++)
		{
			int num3 = 0;
			do
			{
				num3 = NAEEIFNFBBO.PMEEFNOLAGF(1, no_chars);
			}
			while (num3 == star || c[num3].fed == 0 || c[num3].dead > 0 || c[num3].location == 14);
			if (j == 0)
			{
				c[num3].IBPHHBIPICL(14, 0.1f, 15f, 180f);
			}
			else
			{
				if (j == NAEEIFNFBBO.ILLMCDIFFON / 2 + 1)
				{
					num = 15f;
				}
				if (j <= NAEEIFNFBBO.ILLMCDIFFON / 2)
				{
					c[num3].IBPHHBIPICL(14, -15f, 0f - num, 45f);
				}
				else
				{
					c[num3].IBPHHBIPICL(14, 15f, 0f - num, 315f);
				}
				num += 6f;
			}
			if (c[num3].z > 80f || c[num3].z < -60f)
			{
				c[num3].IBPHHBIPICL(14);
			}
			Debug.Log((object)(j + ". placing " + c[num3].name + " at " + c[num3].x + " x " + c[num3].z));
		}
	}

	public static void CNMBMLONMCH(int CCIOOHCDMIO, int GOOKPABIPBC, int IDHFOGNOIFC = 1)
	{
		//IL_019c: Unknown result type (might be due to invalid IL or missing references)
		//IL_01bc: Unknown result type (might be due to invalid IL or missing references)
		//IL_015b: Unknown result type (might be due to invalid IL or missing references)
		//IL_017b: Unknown result type (might be due to invalid IL or missing references)
		//IL_0214: Unknown result type (might be due to invalid IL or missing references)
		//IL_0250: Unknown result type (might be due to invalid IL or missing references)
		Character character = c[GOOKPABIPBC];
		float bOHABCMHGMB = 100f;
		if (CCIOOHCDMIO == 0 && NAEEIFNFBBO.CBMHGKFFHJE > 0 && LIPNHOMGGHF.BCKLOCJPIMD != 3)
		{
			bOHABCMHGMB = character.health;
		}
		if (CCIOOHCDMIO >= 1 && CCIOOHCDMIO <= 6)
		{
			bOHABCMHGMB = character.stat[CCIOOHCDMIO];
		}
		IJFFELJIMMH(gMeter[CCIOOHCDMIO], bOHABCMHGMB);
		int num = -1;
		if (LIPNHOMGGHF.FAKHAFKOBPB == 11)
		{
			num = LIPNHOMGGHF.IOMOGCLAPFD - 2;
		}
		if ((LIPNHOMGGHF.FAKHAFKOBPB == 21 || LIPNHOMGGHF.FAKHAFKOBPB == 26 || LIPNHOMGGHF.FAKHAFKOBPB == 28) && IMNHOCBFGHJ.GLJALDBGMKL > 0f)
		{
			num = IMNHOCBFGHJ.OJECIALOFCF;
		}
		if (num == CCIOOHCDMIO)
		{
			MCDCDEBALPI.BBLJCJMDDLO(gMeter[CCIOOHCDMIO], 1f, 0.9f, 0f);
		}
		else
		{
			if (character.heel > 0)
			{
				MCDCDEBALPI.BBLJCJMDDLO(gMeter[CCIOOHCDMIO], 0.9f, 0.5f, 1f);
			}
			else
			{
				MCDCDEBALPI.BBLJCJMDDLO(gMeter[CCIOOHCDMIO], 0f, 1f, 0f);
			}
			if (NAEEIFNFBBO.CBMHGKFFHJE > 0 && LIPNHOMGGHF.BCKLOCJPIMD != 3 && character.injury != 0)
			{
				MCDCDEBALPI.BBLJCJMDDLO(gMeter[CCIOOHCDMIO], 0.75f, 0f, 0f);
			}
		}
		if (CCIOOHCDMIO < 1 || CCIOOHCDMIO > 6)
		{
			return;
		}
		textStatValue[CCIOOHCDMIO].text = bOHABCMHGMB.ToString("0");
		if (num == CCIOOHCDMIO)
		{
			((Graphic)textStatTitle[CCIOOHCDMIO]).color = new Color(1f, 0.9f, 0f);
			((Graphic)textStatValue[CCIOOHCDMIO]).color = new Color(1f, 0.9f, 0f);
			return;
		}
		((Graphic)textStatTitle[CCIOOHCDMIO]).color = new Color(1f, 1f, 1f);
		((Graphic)textStatValue[CCIOOHCDMIO]).color = new Color(1f, 1f, 1f);
		if (NAEEIFNFBBO.CBMHGKFFHJE > 0 && (LIPNHOMGGHF.BCKLOCJPIMD != 3 || LIPNHOMGGHF.FAKHAFKOBPB != 11))
		{
			if (Mathf.RoundToInt(character.stat[CCIOOHCDMIO]) > Mathf.RoundToInt(character.oldStat[CCIOOHCDMIO]))
			{
				((Graphic)textStatValue[CCIOOHCDMIO]).color = new Color(0.25f, 1f, 0.25f);
			}
			if (Mathf.RoundToInt(character.stat[CCIOOHCDMIO]) < Mathf.RoundToInt(character.oldStat[CCIOOHCDMIO]))
			{
				((Graphic)textStatValue[CCIOOHCDMIO]).color = new Color(1f, 0.25f, 0.25f);
			}
		}
	}

	public static void IJFFELJIMMH(GameObject GLNBCDEJDEJ, float BOHABCMHGMB)
	{
		//IL_0017: Unknown result type (might be due to invalid IL or missing references)
		//IL_0039: Unknown result type (might be due to invalid IL or missing references)
		GLNBCDEJDEJ.transform.localScale = new Vector3(BOHABCMHGMB / 100f, 1f, 1f);
		GLNBCDEJDEJ.GetComponent<RectTransform>().anchoredPosition = new Vector2(2f - BOHABCMHGMB / 50f, 0f);
	}

	public static int CPOIANBPKOO(int DLMLPINGCBA = 0)
	{
		LIPNHOMGGHF.JGNMFJLONMA = 10;
		LIPNHOMGGHF.JJKLBHGFJNF = new int[LIPNHOMGGHF.JGNMFJLONMA + 1];
		LIPNHOMGGHF.ILEGPMAAJAJ = new int[no_feds + 1];
		for (int i = 1; i <= LIPNHOMGGHF.JGNMFJLONMA; i++)
		{
			int num = 0;
			float num2 = -1f;
			if (DLMLPINGCBA < 0)
			{
				num2 = 999f;
			}
			if (i == school)
			{
				num = i;
			}
			else
			{
				for (int j = 1; j < school; j++)
				{
					if (LIPNHOMGGHF.ILEGPMAAJAJ[j] == 0)
					{
						if (DLMLPINGCBA == 0 && fedData[j].rating > num2)
						{
							num = j;
							num2 = fedData[j].rating;
						}
						if (DLMLPINGCBA < 0 && fedData[j].rating < num2)
						{
							num = j;
							num2 = fedData[j].rating;
						}
					}
				}
			}
			if (num > 0)
			{
				LIPNHOMGGHF.JJKLBHGFJNF[i] = num;
				LIPNHOMGGHF.ILEGPMAAJAJ[num] = i;
				fedData[num].rank = i;
			}
		}
		return LIPNHOMGGHF.JJKLBHGFJNF[1];
	}

	public static void CBLEEDHMPBP(int JNNBBJKLEFK, int NFCNFEIIFMA)
	{
		if (NAEEIFNFBBO.CBMHGKFFHJE != 1)
		{
			return;
		}
		for (int i = 1; i <= no_chars; i++)
		{
			if (NFCNFEIIFMA == star && JNNBBJKLEFK == i)
			{
				if (NAEEIFNFBBO.PMEEFNOLAGF(0, 1) == 0)
				{
					c[i].GMAJBAENBCP(105);
				}
				else
				{
					c[i].GMAJBAENBCP(NAEEIFNFBBO.CFPJBJFFJFH(104, 107));
				}
			}
			if (JNNBBJKLEFK == star && NFCNFEIIFMA == i)
			{
				c[i].GMAJBAENBCP(NAEEIFNFBBO.CFPJBJFFJFH(104, 106));
				if (c[i].promo != 104)
				{
					c[i].grudge = JNNBBJKLEFK;
				}
			}
			if (i != JNNBBJKLEFK && i != NFCNFEIIFMA)
			{
				if (JNNBBJKLEFK == star && c[i].FCLMBNCBFLE(NFCNFEIIFMA) > 0)
				{
					c[i].GMAJBAENBCP(153, NFCNFEIIFMA);
				}
				if (JNNBBJKLEFK == star && c[i].FCLMBNCBFLE(NFCNFEIIFMA) < 0)
				{
					c[i].GMAJBAENBCP(154, NFCNFEIIFMA);
				}
			}
		}
	}

	public static int GGOKEJGINPJ()
	{
		int num = 0;
		int num2 = 0;
		int num3;
		do
		{
			num3 = NAEEIFNFBBO.PMEEFNOLAGF(1, no_chars);
			if (World.location == 21 && num <= 1)
			{
				num3 = fedData[NJBJIIIACEP.OAAMGFLINOB[NAEEIFNFBBO.PMEEFNOLAGF(1, 2)].EMDMDLNJFKP.fed].booker;
			}
			num++;
			num2 = 1;
			if (num3 == NJBJIIIACEP.OAAMGFLINOB[1].GOOKPABIPBC || num3 == NJBJIIIACEP.OAAMGFLINOB[2].GOOKPABIPBC)
			{
				num2 = 0;
			}
			if (World.location == 20 && (c[num3].fed == NJBJIIIACEP.OAAMGFLINOB[1].EMDMDLNJFKP.fed || c[num3].fed == NJBJIIIACEP.OAAMGFLINOB[2].EMDMDLNJFKP.fed))
			{
				num2 = 0;
			}
			if (c[num3].fed == 0 || c[num3].dead != 0 || c[num3].scar[3] < 0)
			{
				num2 = 0;
			}
			if (num < 100 && c[num3].role == 1)
			{
				num2 = 0;
			}
		}
		while (num2 == 0 && num < 500);
		return num3;
	}

	public static void ACAEDFNBMEP(int GOOKPABIPBC, int IDHFOGNOIFC = 1)
	{
		//IL_00d0: Unknown result type (might be due to invalid IL or missing references)
		//IL_00b0: Unknown result type (might be due to invalid IL or missing references)
		//IL_021d: Unknown result type (might be due to invalid IL or missing references)
		//IL_0243: Unknown result type (might be due to invalid IL or missing references)
		//IL_026a: Unknown result type (might be due to invalid IL or missing references)
		Character character = c[GOOKPABIPBC];
		textName.text = character.name;
		if (NAEEIFNFBBO.CBMHGKFFHJE == 1 && GOOKPABIPBC == star && character.relationship[2] > 0 && character.teamName != "")
		{
			textName.text = character.teamName;
		}
		if (LIPNHOMGGHF.FAKHAFKOBPB == 11 && Progress.charUnlock[GOOKPABIPBC] == 0 && (NAEEIFNFBBO.CBMHGKFFHJE != 2 || character.fed != Progress.fed))
		{
			textName.text = "???";
		}
		if (LIPNHOMGGHF.FAKHAFKOBPB == 11 && LIPNHOMGGHF.IOMOGCLAPFD == 1)
		{
			((Graphic)textName).color = new Color(1f, 0.9f, 0f);
		}
		else
		{
			((Graphic)textName).color = new Color(1f, 1f, 1f);
		}
		for (cyc = 0; cyc <= 6; cyc++)
		{
			CNMBMLONMCH(cyc, GOOKPABIPBC, IDHFOGNOIFC);
		}
		if (LIPNHOMGGHF.FAKHAFKOBPB == 21 || LIPNHOMGGHF.FAKHAFKOBPB == 26 || LIPNHOMGGHF.FAKHAFKOBPB == 28 || LIPNHOMGGHF.FAKHAFKOBPB == 70)
		{
			if (IDHFOGNOIFC == 1)
			{
				gFed.GetComponent<Image>().sprite = MCDCDEBALPI.HJMMBCFGCKA[character.fed];
			}
		}
		else
		{
			gFed.SetActive(false);
		}
		textSalary.text = NAEEIFNFBBO.OHLEIAPHGOH("$", character.salary);
		textContract.text = character.contract + " weeks";
		if (LIPNHOMGGHF.FAKHAFKOBPB == 11 && LIPNHOMGGHF.IOMOGCLAPFD == 9)
		{
			MCDCDEBALPI.BBLJCJMDDLO(gContract, 1f, 0.9f, 0f);
		}
		else
		{
			MCDCDEBALPI.BBLJCJMDDLO(gContract, 1f, 1f, 1f);
		}
		if (character.clause != 0)
		{
			textClause.text = HJMNFNHBABO.KDDDGLMLBOJ(character.clause);
		}
		else
		{
			textClause.text = "";
		}
		if (character.clause < 0)
		{
			((Graphic)textClause).color = new Color(0.6f, 0f, 0f);
		}
		if (character.clause == 0)
		{
			((Graphic)textClause).color = new Color(0f, 0f, 0f);
		}
		if (character.clause > 0)
		{
			((Graphic)textClause).color = new Color(0f, 0.6f, 0f);
		}
		if (NAEEIFNFBBO.CBMHGKFFHJE == 1 && (GOOKPABIPBC == star || LIPNHOMGGHF.FAKHAFKOBPB == 70))
		{
			gCash.SetActive(true);
			if (NAEEIFNFBBO.CBMHGKFFHJE == 2)
			{
				LCOPIKBOMFL(gCash, fedData[character.fed].bank);
			}
			else
			{
				LCOPIKBOMFL(gCash, Progress.bank);
			}
		}
		else
		{
			gCash.SetActive(false);
		}
	}

	public static void EHIJCBAEJFN()
	{
		c = new Character[no_chars + 1];
		for (cyc = 1; cyc <= no_chars; cyc++)
		{
			c[cyc] = new Character();
			c[cyc].PNNCNPKGGGD(cyc);
		}
	}

	public static T OPOLKPFEHOM<T>(T KHFBHDAFFLE)
	{
		using MemoryStream memoryStream = new MemoryStream();
		BinaryFormatter binaryFormatter = new BinaryFormatter();
		binaryFormatter.Serialize(memoryStream, KHFBHDAFFLE);
		memoryStream.Position = 0L;
		return (T)binaryFormatter.Deserialize(memoryStream);
	}

	public static void KCBPPGMKFNE()
	{
		for (int i = 1; i <= school; i++)
		{
			int num = 5;
			if (i == 8)
			{
				num = 3;
			}
			for (int num2 = num; num2 >= 1; num2--)
			{
				int num3 = fedData[i].champ[num2, 1];
				if (num3 > 0 && c[num3].fed == i)
				{
					for (int j = 1; j < JFLEBEBCGFA.LOHDDEFHOIF.Length; j++)
					{
						Stock stock = JFLEBEBCGFA.LOHDDEFHOIF[j];
						if (num2 == 5)
						{
							stock = JFLEBEBCGFA.LOHDDEFHOIF[JFLEBEBCGFA.LOHDDEFHOIF.Length - j];
						}
						int num4 = i * 10 + num2;
						if (num2 == 5)
						{
							num4 = i * 10 + 4;
						}
						if (stock.type == -num4 && stock.holder != num3)
						{
							if (c[num3].GPFPPJEOJPE(2) == 0)
							{
								stock.holder = num3;
								stock.wear = NAEEIFNFBBO.PMEEFNOLAGF(1, 2);
								stock.owner = num3;
							}
							if (stock.holder != num3 && c[num3].GPFPPJEOJPE(1) == 0)
							{
								stock.holder = num3;
								stock.wear = 10;
								stock.owner = num3;
							}
							if (stock.holder != num3 && c[num3].GPFPPJEOJPE(0) == 0)
							{
								stock.holder = num3;
								stock.wear = 13;
								stock.owner = num3;
							}
							if (stock.holder == num3)
							{
								JFLEBEBCGFA.AINKECNJGLK(j);
							}
							break;
						}
					}
				}
			}
		}
		for (int k = 1; k <= no_chars; k++)
		{
			int num5 = c[k].prop;
			if (c[k].injury != 0 && c[k].platform == 0 && NAEEIFNFBBO.PMEEFNOLAGF(0, 1) == 0)
			{
				num5 = 50;
			}
			if (num5 == 0 || k == star || c[k].fed <= 0 || c[k].dead != 0 || c[k].location <= 0 || NAEEIFNFBBO.PMEEFNOLAGF(0, 1) != 0)
			{
				continue;
			}
			int num6 = NAEEIFNFBBO.PMEEFNOLAGF(0, 1);
			if (c[k].GPFPPJEOJPE() != 0)
			{
				continue;
			}
			for (int l = 1; l < JFLEBEBCGFA.LOHDDEFHOIF.Length; l++)
			{
				Stock stock2 = JFLEBEBCGFA.LOHDDEFHOIF[l];
				if (stock2.type == num5 && stock2.type != 43 && stock2.holder == 0)
				{
					Debug.Log((object)("Assigning stock" + l + " type=" + stock2.type + " to " + c[k].name + " as prop in hand=" + num6));
					stock2.holder = k;
					stock2.wear = 13 - num6 * 3;
					stock2.owner = k;
					if ((stock2.type == 38 || stock2.type == 51) && c[k].GPFPPJEOJPE(2) == 0)
					{
						stock2.wear = 2;
					}
					if (c[k].possessive == 0)
					{
						c[k].possessive = l;
					}
					JFLEBEBCGFA.AINKECNJGLK(l);
					break;
				}
			}
		}
	}

	public static void LPGPAKHJMMA(int JNNBBJKLEFK, int NFCNFEIIFMA)
	{
		if (NAEEIFNFBBO.CBMHGKFFHJE != 1)
		{
			return;
		}
		for (int i = 1; i <= no_chars; i++)
		{
			if (NFCNFEIIFMA == star && JNNBBJKLEFK == i)
			{
				if (NAEEIFNFBBO.PMEEFNOLAGF(0, 1) == 0)
				{
					c[i].GMAJBAENBCP(105);
				}
				else
				{
					c[i].GMAJBAENBCP(NAEEIFNFBBO.CFPJBJFFJFH(104, 107));
				}
			}
			if (JNNBBJKLEFK == star && NFCNFEIIFMA == i)
			{
				if (NAEEIFNFBBO.PMEEFNOLAGF(0, 1) == 0)
				{
					c[i].GMAJBAENBCP(129);
				}
				else
				{
					c[i].GMAJBAENBCP(NAEEIFNFBBO.CFPJBJFFJFH(104, 106));
				}
			}
			if (i != JNNBBJKLEFK && i != NFCNFEIIFMA)
			{
				if (JNNBBJKLEFK == star && c[i].FCLMBNCBFLE(NFCNFEIIFMA) > 0)
				{
					c[i].GMAJBAENBCP(153, NFCNFEIIFMA);
				}
				if (JNNBBJKLEFK == star && c[i].FCLMBNCBFLE(NFCNFEIIFMA) < 0)
				{
					c[i].GMAJBAENBCP(154, NFCNFEIIFMA);
				}
			}
		}
	}
}

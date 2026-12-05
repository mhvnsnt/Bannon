using System;
using UnityEngine;

[Serializable]
public static class Progress
{
	public static int progress;

	public static int tuition;

	public static int fed;

	public static int rivalFed;

	public static int clockSpeed = 1;

	public static int seconds;

	public static int minutes;

	public static int hours;

	public static int callTime;

	public static int sleepHours;

	public static float sleepQuality;

	public static int year = 2020;

	public static int years;

	public static int resetRequest;

	public static int date = 1;

	public static int focDate;

	public static int mission;

	public static int missionClient;

	public static int missionTarget;

	public static int missionDeadline;

	public static int ticketPrice = 15;

	public static int bestAttendance;

	public static int worstAttendance;

	public static int bestEverAttendance;

	public static int bestRating = 3000;

	public static int worstRating = 3000;

	public static int bank;

	public static int showBank;

	public static int bankChange;

	public static int bankMilestone;

	public static int[] matches = new int[11];

	public static int[] wins = new int[11];

	public static int[,] titles = new int[11, 5];

	public static int[,] trophies = new int[11, 6];

	public static int[] charUnlock = new int[Characters.no_chars + 1];

	public static int[] show = new int[49];

	public static int[] opponent = new int[49];

	public static int[] match = new int[49];

	public static int[] matchSize = new int[49];

	public static int[] gimmick = new int[49];

	public static int[] promo = new int[49];

	public static int[] promoVariable = new int[49];

	public static int[] result = new int[49];

	public static int[] territory = new int[49];

	public static int[] attendance = new int[49];

	public static int[] rating = new int[49];

	public static int[] profit = new int[49];

	public static Card[] card = new Card[49];

	public static int arenaVenue;

	public static int arenaFog;

	public static int arenaBarriers;

	public static int arenaCage;

	public static float ringSize;

	public static int ringShape;

	public static int ringRopes;

	public static int ringCanvas;

	public static int ringApron;

	public static int ringPosts;

	public static int ringPads;

	public static int ringMat;

	public static float[] ringColourR = new float[6] { 1f, 1f, 1f, 1f, 1f, 1f };

	public static float[] ringColourG = new float[6] { 1f, 1f, 1f, 1f, 1f, 1f };

	public static float[] ringColourB = new float[6] { 1f, 1f, 1f, 1f, 1f, 1f };

	public static int incident;

	public static int hiEntry;

	public static int[] hiChar = new int[11];

	public static string[] hiName = new string[11];

	public static int[] hiFed = new int[11];

	public static int[] hiWeeks = new int[11];

	public static float[] hiWins = new float[11];

	public static int[] hiTitles = new int[11];

	public static int[] hiWealth = new int[11];

	public static int[] hiFriends = new int[11];

	public static float[] hiStats = new float[11];

	public static string CNAMECMHPLK(int HAAJHJFGODL, int DCAENOKLMHK, int BJAPDEEFOCG = 1)
	{
		string text = "";
		int num = CLNPDMEMOCP(HAAJHJFGODL);
		if (num > 0 && BJAPDEEFOCG != 0)
		{
			text = NAEEIFNFBBO.DMAPPBHPHKD(num) + " ";
			if (BJAPDEEFOCG > 0)
			{
				text += "week of ";
			}
		}
		int num2 = PAFPKEILCDE(HAAJHJFGODL);
		if (num2 > 0)
		{
			text += LAKCOMFCBKL(num2);
		}
		if (DCAENOKLMHK > 0)
		{
			text = text + " " + DCAENOKLMHK;
		}
		return text;
	}

	public static int MIMPJNCDLOG()
	{
		int num = 0;
		for (int i = 1; i < date; i++)
		{
			if (show[i] > 0 && opponent[i] > 0)
			{
				num = opponent[i];
			}
		}
		return num;
	}

	public static int GOKKDENEBDD(int MIKJECJFADB = 0)
	{
		int num = 0;
		if (MIKJECJFADB >= 1 && MIKJECJFADB <= Characters.no_feds)
		{
			for (int i = 1; i <= 4; i++)
			{
				num += titles[MIKJECJFADB, i];
			}
		}
		else
		{
			for (int j = 1; j <= Characters.school; j++)
			{
				for (int k = 1; k <= 4; k++)
				{
					num += titles[j, k];
				}
			}
		}
		return num;
	}

	public static void AJBPLJAELHK(int DLMLPINGCBA)
	{
		LIPNHOMGGHF.JJKLBHGFJNF = new int[11];
		LIPNHOMGGHF.ILEGPMAAJAJ = new int[11];
		for (int i = 1; i <= 10; i++)
		{
			int num = 0;
			float num2 = -1f;
			for (int j = 1; j <= 10; j++)
			{
				if (LIPNHOMGGHF.ILEGPMAAJAJ[j] == 0)
				{
					if (DLMLPINGCBA == 1 && (float)hiWeeks[j] > num2)
					{
						num = j;
						num2 = hiWeeks[j];
					}
					if (DLMLPINGCBA == 2 && hiWins[j] > num2)
					{
						num = j;
						num2 = hiWins[j];
					}
					if (DLMLPINGCBA == 3 && (float)hiTitles[j] > num2)
					{
						num = j;
						num2 = hiTitles[j];
					}
					if (DLMLPINGCBA == 4 && (float)hiWealth[j] > num2)
					{
						num = j;
						num2 = hiWealth[j];
					}
					if (DLMLPINGCBA == 5 && hiStats[j] > num2)
					{
						num = j;
						num2 = hiStats[j];
					}
					if (DLMLPINGCBA == 6 && (float)hiFriends[j] > num2)
					{
						num = j;
						num2 = hiFriends[j];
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

	public static void PDBLBLFNDHE(int DCODOPDDJOA)
	{
		if (card[DCODOPDDJOA] == null)
		{
			card[DCODOPDDJOA] = new Card();
			if (show[DCODOPDDJOA] == 2)
			{
				card[DCODOPDDJOA].PIMGMPBCODM(DCODOPDDJOA, 10);
			}
			else
			{
				card[DCODOPDDJOA].PIMGMPBCODM(DCODOPDDJOA);
			}
		}
	}

	public static int FAIIMBCHEAG()
	{
		int num = 0;
		if (hours == callTime - 1 && progress == 10 && match[date] >= 2 && matchSize[date] <= 2)
		{
			if (show[date] > 0 && fed != Characters.school)
			{
				num = 1;
			}
			if (show[date] > 1)
			{
				num = 2;
			}
		}
		return num;
	}

	public static int BNMKOFKMJBI(int CCEPCALDCPA = 1)
	{
		int num = 0;
		for (int i = 1; i < Characters.school; i++)
		{
			if (trophies[i, 5] >= CCEPCALDCPA)
			{
				num++;
			}
		}
		return num;
	}

	public static float JHILPMMACMK()
	{
		float num = 0f;
		float num2 = 0f;
		for (int i = 1; i <= 48; i++)
		{
			if (show[i] > 0 && match[i] >= 2 && opponent[i] > 0 && (i < date || (i == date && progress > 10)))
			{
				num += 1f;
				if (result[i] > 0)
				{
					num2 += 1f;
				}
			}
		}
		if (num > 0f)
		{
			return num2 / num * 100f;
		}
		return 0f;
	}

	public static void LIBJPJALKCB(int GOOKPABIPBC)
	{
		Debug.Log((object)"Inheriting trophies...");
		Character character = Characters.c[GOOKPABIPBC];
		for (int i = 1; i <= Characters.no_feds; i++)
		{
			if (GOOKPABIPBC > 0)
			{
				if (character.experience[i] > 0 && trophies[i, 0] < 1)
				{
					trophies[i, 0] = 1;
				}
				for (int j = 1; j <= 4; j++)
				{
					if (character.EFONNLJEMGB(i, j) > 0 && trophies[i, j] < 1)
					{
						trophies[i, j] = 1;
					}
				}
			}
			if (GLPGLJAJJOP.APPDIBENDAH.fedUnlock == null)
			{
				continue;
			}
			if (GLPGLJAJJOP.APPDIBENDAH.fedUnlock[i] > 0 && trophies[i, 0] < 1)
			{
				trophies[i, 0] = 1;
			}
			if (GLPGLJAJJOP.APPDIBENDAH.fedUnlock[i] == 2 && trophies[i, 1] + trophies[i, 2] + trophies[i, 3] + trophies[i, 4] < 1)
			{
				if (i == 8)
				{
					trophies[i, NAEEIFNFBBO.PMEEFNOLAGF(1, 3)] = 1;
				}
				else
				{
					trophies[i, NAEEIFNFBBO.PMEEFNOLAGF(1, 4)] = 1;
				}
			}
		}
	}

	public static void EEANPLJLLMA()
	{
		int num = 0;
		if (promo[date] == 0 && LPCGIBCKCLO.JENKPJKGNHE() && NAEEIFNFBBO.PMEEFNOLAGF(0, 2) == 0)
		{
			num = 1;
		}
		Character character = Characters.c[Characters.star];
		Character character2 = Characters.c[opponent[date]];
		Roster roster = Characters.fedData[character.fed];
		int num2 = 0;
		int num3 = 0;
		if (FFCEGMEAIBP.OLJFOJOLLOM > 0 && FFCEGMEAIBP.LCCCCENGFOK > 2)
		{
			for (int i = 1; i <= FFCEGMEAIBP.EHIDHAPMAKG; i++)
			{
				if (FFCEGMEAIBP.DJCDPNPLICD[i] == 1 && FFCEGMEAIBP.NMMABDGIJNC[i] == Characters.star)
				{
					num3 = FFCEGMEAIBP.EKKIPMFPMEE[i];
				}
			}
			if (num3 > 0)
			{
				for (int j = 1; j <= FFCEGMEAIBP.EHIDHAPMAKG; j++)
				{
					if (FFCEGMEAIBP.DJCDPNPLICD[j] == 1 && FFCEGMEAIBP.NMMABDGIJNC[j] != Characters.star && FFCEGMEAIBP.EKKIPMFPMEE[j] == num3 && num2 == 0)
					{
						num2 = FFCEGMEAIBP.NMMABDGIJNC[j];
					}
				}
				Debug.Log((object)("starTeam=" + num3 + " partner=" + Characters.c[num2].name));
			}
		}
		int num4 = 1;
		if (character.FCLMBNCBFLE(character2.id) == 0)
		{
			num4 = 2;
		}
		if (character.FCLMBNCBFLE(character2.id) > 0)
		{
			num4 = 3;
		}
		if (promo[date] == 0)
		{
			int num5 = MEMJPLGOMAF();
			if (NAEEIFNFBBO.PMEEFNOLAGF(-((NAEEIFNFBBO.EALPMJIAPLA + 2) * (NAEEIFNFBBO.EALPMJIAPLA + 2) * (NAEEIFNFBBO.EALPMJIAPLA + 2)), num5) > 4 && NAEEIFNFBBO.EALPMJIAPLA < 4 && NEGAFEHECNL.NJKBIHMAOBO(1125) == 0 && NEGAFEHECNL.NJKBIHMAOBO(1262) == 0)
			{
				promo[date] = -1125;
				promoVariable[date] = num5;
			}
			int num6;
			if (character.gender == 1)
			{
				num6 = NAEEIFNFBBO.PMEEFNOLAGF(0, 28 * num4);
				if (num6 == 0 && character2.gender == 0)
				{
					promo[date] = -1057;
				}
				if (num6 == 1 && character2.gender == 0)
				{
					promo[date] = 1058;
				}
				if (num6 == 2 && character2.gender == 1)
				{
					promo[date] = 1059 * NAEEIFNFBBO.CFPJBJFFJFH(-1, 1);
				}
				if (num6 == 3 && character2.gender == 0 && character.salary > 0 && character.salary < character2.salary)
				{
					promo[date] = 1118;
				}
			}
			if (character2.gender == 1 && character.gender == 0)
			{
				num6 = NAEEIFNFBBO.PMEEFNOLAGF(0, 9 * num4);
				if (num6 == 0)
				{
					promo[date] = 1057;
				}
				if (num6 == 1)
				{
					promo[date] = -1058;
				}
				if (num6 == 2 && character.salary > 0 && character.salary < character2.salary)
				{
					promo[date] = -1118;
				}
			}
			if (character.FCLMBNCBFLE(character2.id) >= 0)
			{
				num6 = NAEEIFNFBBO.PMEEFNOLAGF(0, 28);
				if (character.fed != 10 && character2.fed != 10)
				{
					if (character.FBIIPBMKAGK() == 0 && character.clause == 8)
					{
						num6 = NAEEIFNFBBO.PMEEFNOLAGF(0, 6);
					}
					if (character.FBIIPBMKAGK() == 0 && num6 >= 1 && num6 <= 3 && FFCEGMEAIBP.OLJFOJOLLOM <= 0 && character.fed != 10 && roster.champ[num6, 1] > 0 && character.BENEBMIOFBD(num6) > 0 && FFCEGMEAIBP.CADGOLBBAEC(roster.champ[num6, 1]) == 0)
					{
						promo[date] = 1080 + num6;
						promoVariable[date] = roster.champ[num6, 1];
						if (character2.FBIIPBMKAGK() == 0 && NAEEIFNFBBO.PMEEFNOLAGF(0, 2) == 0)
						{
							promo[date] = -promo[date];
						}
					}
					if (num6 >= 4 && num6 <= 7 && FFCEGMEAIBP.OLJFOJOLLOM > 0 && FFCEGMEAIBP.FFABCMJINFF == 4 && character.fed != 8 && character.fed != 10 && roster.champ[4, 1] > 0 && FFCEGMEAIBP.CADGOLBBAEC(roster.champ[4, 1]) == 0 && FFCEGMEAIBP.CADGOLBBAEC(roster.champ[5, 1]) == 0)
					{
						if (character.FBIIPBMKAGK() == 0 && character.relationship[2] > 0)
						{
							promo[date] = 1084;
							promoVariable[date] = roster.champ[4, 1];
						}
						if (character2.FBIIPBMKAGK() == 0 && character2.relationship[2] > 0)
						{
							promo[date] = -1084;
							promoVariable[date] = roster.champ[4, 1];
						}
					}
				}
				if (character.relationship[4] > 0 && num6 == 8 && FFCEGMEAIBP.CADGOLBBAEC(character.relationship[4]) == 0)
				{
					promo[date] = 1080;
					promoVariable[date] = character.relationship[4];
				}
				if (character2.relationship[4] > 0 && num6 == 9 && FFCEGMEAIBP.CADGOLBBAEC(character2.relationship[4]) == 0)
				{
					promo[date] = -1080;
					promoVariable[date] = character2.relationship[4];
				}
			}
			if (character.health < 50f && character2.health > character.health + 50f && Random.Range(0f, 50f + character.health) <= (float)(5 * (3 - num4)))
			{
				promo[date] = -1105;
			}
			if (character2.health < 50f && character.health > character2.health + 50f && Random.Range(0f, 50f + character2.health) <= (float)(5 * (3 - num4)))
			{
				promo[date] = 1105;
			}
			if (character.spirit > 50f && Random.Range(-100f, character.spirit) > character2.spirit)
			{
				promo[date] = -1119;
			}
			if (character2.spirit > 50f && Random.Range(-100f, character2.spirit) > character.spirit)
			{
				promo[date] = 1119;
			}
			if (character.contract == 1 && Random.Range(0f, character.stat[1]) > 50f)
			{
				if (character.heel > 0)
				{
					promo[date] = 1013;
				}
				else
				{
					promo[date] = 1012;
				}
			}
			if (character2.contract == 1 && Random.Range(0f, character2.stat[1]) > 25f)
			{
				if (character2.heel > 0)
				{
					promo[date] = -1013;
				}
				else
				{
					promo[date] = -1012;
				}
			}
			num6 = NAEEIFNFBBO.PMEEFNOLAGF(0, 30 * num4);
			if (num6 == 0)
			{
				promo[date] = 1027 * NAEEIFNFBBO.CFPJBJFFJFH(-1, 1);
			}
			if (num6 == 1 && World.crowdSize > 0f)
			{
				if (character.heel > 0)
				{
					promo[date] = 1047;
				}
				else
				{
					promo[date] = -1047;
				}
			}
			if (num6 == 2)
			{
				promo[date] = 1048 * NAEEIFNFBBO.CFPJBJFFJFH(-1, 1);
			}
			if (num6 == 3)
			{
				promo[date] = 1049 * NAEEIFNFBBO.CFPJBJFFJFH(-1, 1);
			}
			if (num6 == 4 && character.moveFront[0] != character2.moveFront[0])
			{
				promo[date] = 1050 * NAEEIFNFBBO.CFPJBJFFJFH(-1, 1);
			}
			if (num6 == 5 && (character.fed != Characters.school || character2.fed != Characters.school))
			{
				promo[date] = 1052 * NAEEIFNFBBO.CFPJBJFFJFH(-1, 1);
			}
			if (num6 == 6)
			{
				if (character.stat[1] > character2.stat[1] && character.age < character2.age)
				{
					promo[date] = -1073;
				}
				if (character.stat[1] < character2.stat[1] && character.age > character2.age)
				{
					promo[date] = 1073;
				}
			}
			if (num6 == 7)
			{
				if (character.heel > 0 && num5 > 1)
				{
					promo[date] = 1078;
				}
				if (character2.heel > 0)
				{
					promo[date] = -1078;
				}
			}
			num6 = NAEEIFNFBBO.PMEEFNOLAGF(0, 48);
			if (num6 == 0 && character.fed != 10 && character2.fed != 10)
			{
				promo[date] = 1043 * NAEEIFNFBBO.CFPJBJFFJFH(-1, 1);
			}
			if (num6 == 1 && fed != Characters.school)
			{
				promo[date] = 1069 * NAEEIFNFBBO.CFPJBJFFJFH(-1, 1);
			}
			if (num6 == 2 && fed < Characters.school && fed != Characters.topFed)
			{
				promo[date] = 1124 * NAEEIFNFBBO.CFPJBJFFJFH(-1, 1);
			}
			num6 = NAEEIFNFBBO.PMEEFNOLAGF(0, 60);
			if (num6 == 0 || (num6 == 3 && mission == 9) || (num6 == 2 && bank <= 0))
			{
				promo[date] = -1040;
			}
			if (bank > 0)
			{
				if (num6 == 1)
				{
					promo[date] = -1039;
				}
				if (num6 == 2 || (num6 == 4 && mission == 9))
				{
					promo[date] = -1041;
				}
			}
			num6 = NAEEIFNFBBO.PMEEFNOLAGF(1, 15);
			if (num6 == 1 && num5 > 4)
			{
				promo[date] = 1031;
				promoVariable[date] = num5;
			}
			if (num6 == 2 && CNIKHBAGKFC() > 4 && OGIFKLFHIAA() >= 100f)
			{
				promo[date] = 1096;
				promoVariable[date] = CNIKHBAGKFC();
			}
			if (num6 == 3 && CNIKHBAGKFC(fed) > 4 && OGIFKLFHIAA(fed) >= 100f)
			{
				promo[date] = 1097;
				promoVariable[date] = CNIKHBAGKFC(fed);
			}
			if (num6 == 4 || num6 == 5)
			{
				int num7 = NNDBKGPNCGE(opponent[date]);
				if (num7 < 0)
				{
					promo[date] = -1024;
					promoVariable[date] = Mathf.Abs(num7);
				}
				if (num7 > 0)
				{
					promo[date] = -1025;
					promoVariable[date] = Mathf.Abs(num7);
				}
			}
			if (opponent[date - 1] > 0 && CMCNBOCGINF(character2.id, -1) == 0)
			{
				num6 = NAEEIFNFBBO.PMEEFNOLAGF(0, 15);
				if (num6 == 0 && result[date - 1] > 0)
				{
					promo[date] = -1087;
					promoVariable[date] = opponent[date - 1];
				}
				if (num6 <= 1 && result[date - 1] < 0)
				{
					promo[date] = -1088;
					promoVariable[date] = opponent[date - 1];
				}
			}
			for (int k = 1; k <= 50; k++)
			{
				int num8 = NAEEIFNFBBO.PMEEFNOLAGF(1, Characters.no_chars);
				if (num8 == character.id || num8 == character2.id || Characters.c[num8].fed <= 0)
				{
					continue;
				}
				if (character.FCLMBNCBFLE(num8) > 0 && character2.FCLMBNCBFLE(num8) > 0)
				{
					promo[date] = 1034 * NAEEIFNFBBO.CFPJBJFFJFH(-1, 1);
					promoVariable[date] = num8;
				}
				if (character2.FCLMBNCBFLE(character.id) > 0)
				{
					if (character.FCLMBNCBFLE(num8) > 0)
					{
						promo[date] = -1035;
						promoVariable[date] = num8;
					}
					if (character2.FCLMBNCBFLE(num8) > 0)
					{
						promo[date] = 1035;
						promoVariable[date] = num8;
					}
				}
				if (character2.FCLMBNCBFLE(character.id) == 0)
				{
					if (character.FCLMBNCBFLE(num8) > 0 && character2.FCLMBNCBFLE(num8) < 0)
					{
						promo[date] = -1036;
						promoVariable[date] = num8;
					}
					if (character.FCLMBNCBFLE(num8) < 0 && character2.FCLMBNCBFLE(num8) > 0)
					{
						promo[date] = 1036;
						promoVariable[date] = num8;
					}
				}
				if (character2.FCLMBNCBFLE(character.id) < 0 && character2.heel > 0 && character.FCLMBNCBFLE(num8) > 0 && NAEEIFNFBBO.PMEEFNOLAGF(0, 12 * num4) == 0 && (Characters.c[num8].fed == character2.fed || NAEEIFNFBBO.PMEEFNOLAGF(0, 1) == 0))
				{
					promo[date] = -1117;
					promoVariable[date] = num8;
				}
			}
			if (character.FBIIPBMKAGK() > 0 && character2.FBIIPBMKAGK() == 0)
			{
				if (((FFCEGMEAIBP.OLJFOJOLLOM > 0 && character.FBIIPBMKAGK(4) > 0) || (FFCEGMEAIBP.OLJFOJOLLOM <= 0 && character.FBIIPBMKAGK() != 4)) && FFCEGMEAIBP.JMBGHDFADHN >= 0)
				{
					num6 = NAEEIFNFBBO.PMEEFNOLAGF(0, 12);
					if (num6 == 0)
					{
						if (NAEEIFNFBBO.PMEEFNOLAGF(0, 1) == 0)
						{
							promo[date] = 1098;
							promoVariable[date] = GOKKDENEBDD();
						}
						else
						{
							promo[date] = 1099;
							promoVariable[date] = GOKKDENEBDD(character.fed);
						}
					}
					if (num6 == 1)
					{
						promo[date] = -1028;
					}
					if (num6 == 2)
					{
						promo[date] = -1070;
					}
					if (character.FCLMBNCBFLE(character2.id) == 0 && NAEEIFNFBBO.PMEEFNOLAGF(0, 3) == 0 && CMCNBOCGINF(character2.id, -1) == 0)
					{
						promo[date] = -1079;
					}
					if (character2.EFONNLJEMGB(character.fed, character.FBIIPBMKAGK()) > 0 && NAEEIFNFBBO.PMEEFNOLAGF(0, 3) == 0)
					{
						promo[date] = -1103;
					}
					if (FFCEGMEAIBP.OLJFOJOLLOM <= 0 && character.fed == character2.fed && NAEEIFNFBBO.PMEEFNOLAGF(-2, FFCEGMEAIBP.FFABCMJINFF) > 2)
					{
						promo[date] = 1032;
					}
				}
				if (FFCEGMEAIBP.JMBGHDFADHN < 0 && NAEEIFNFBBO.PMEEFNOLAGF(-3, character.heel * 2) >= 0)
				{
					promo[date] = 1033;
				}
				if (((FFCEGMEAIBP.OLJFOJOLLOM > 0 && character.FBIIPBMKAGK(4) == 0) || (FFCEGMEAIBP.OLJFOJOLLOM <= 0 && character.FBIIPBMKAGK(4) > 0)) && NAEEIFNFBBO.PMEEFNOLAGF(-3, character.heel) > 0)
				{
					promo[date] = 1033;
				}
			}
			if (character.FBIIPBMKAGK() == 0 && character2.FBIIPBMKAGK() > 0)
			{
				if (((FFCEGMEAIBP.OLJFOJOLLOM > 0 && character2.FBIIPBMKAGK(4) > 0) || (FFCEGMEAIBP.OLJFOJOLLOM <= 0 && character2.FBIIPBMKAGK() != 4)) && FFCEGMEAIBP.JMBGHDFADHN >= 0)
				{
					num6 = NAEEIFNFBBO.PMEEFNOLAGF(0, 12);
					if (num6 == 0)
					{
						promo[date] = 1028;
					}
					if (num6 == 1)
					{
						promo[date] = 1070;
					}
					if (character.FCLMBNCBFLE(character2.id) == 0 && NAEEIFNFBBO.PMEEFNOLAGF(0, 3) == 0 && CMCNBOCGINF(character2.id, -1) == 0)
					{
						promo[date] = 1079;
					}
					if (character.EFONNLJEMGB(character2.fed, character2.FBIIPBMKAGK()) > 0 && NAEEIFNFBBO.PMEEFNOLAGF(0, 3) == 0)
					{
						promo[date] = 1103;
					}
					if (FFCEGMEAIBP.OLJFOJOLLOM <= 0 && character.fed == character2.fed && NAEEIFNFBBO.PMEEFNOLAGF(-2, FFCEGMEAIBP.FFABCMJINFF) > 2)
					{
						promo[date] = -1032;
					}
				}
				if (FFCEGMEAIBP.JMBGHDFADHN < 0 && NAEEIFNFBBO.PMEEFNOLAGF(-3, character2.heel * 2) >= 0)
				{
					promo[date] = -1033;
				}
				if (((FFCEGMEAIBP.OLJFOJOLLOM > 0 && character2.FBIIPBMKAGK(4) == 0) || (FFCEGMEAIBP.OLJFOJOLLOM <= 0 && character2.FBIIPBMKAGK(4) > 0)) && NAEEIFNFBBO.PMEEFNOLAGF(-3, character2.heel) > 0)
				{
					promo[date] = -1033;
				}
			}
			if (character2.id == roster.booker && character.contract * character.salary > 0 && promo[date] == 0)
			{
				if (character2.heel > 0 || character2.FCLMBNCBFLE(character.id) < 0)
				{
					promo[date] = -1086;
				}
				else
				{
					promo[date] = -1085;
				}
			}
			if (character2.fed == character.fed && character2.oldFed != character2.fed && character.experience[character.fed] > 1 && NAEEIFNFBBO.PMEEFNOLAGF(1, character2.experience[character2.fed]) <= 1 && CMCNBOCGINF(character2.id, -1) == 0)
			{
				if (character2.fed < Characters.school)
				{
					promo[date] = NAEEIFNFBBO.CFPJBJFFJFH(-1014, 1016);
				}
				if (character2.fed != Characters.school)
				{
					promo[date] = 1016;
				}
				if (character2.fed == Characters.school || Characters.fedData[character2.fed].rating < Characters.fedData[character2.oldFed].rating)
				{
					promo[date] = NAEEIFNFBBO.CFPJBJFFJFH(1108, -1110);
					if (character2.experience[character2.fed] > 1)
					{
						if (NAEEIFNFBBO.PMEEFNOLAGF(0, 2) == 0)
						{
							promo[date] = NAEEIFNFBBO.PMEEFNOLAGF(1107, 1108);
						}
						if (NAEEIFNFBBO.PMEEFNOLAGF(0, 2) == 0)
						{
							promo[date] = -NAEEIFNFBBO.PMEEFNOLAGF(1109, 1110);
						}
						if (character2.fed != Characters.school && NAEEIFNFBBO.PMEEFNOLAGF(0, 2) == 0)
						{
							promo[date] = NAEEIFNFBBO.CFPJBJFFJFH(1111, -1112);
						}
					}
					if (character2.oldFed == Characters.no_feds && NAEEIFNFBBO.PMEEFNOLAGF(0, 1) == 0)
					{
						promo[date] = NAEEIFNFBBO.CFPJBJFFJFH(-1071, 1072);
					}
				}
				if (NAEEIFNFBBO.PMEEFNOLAGF(0, 2) == 0)
				{
					promo[date] = -1015;
				}
			}
			if (character.fed != character.oldFed && character2.fed == character.fed && character2.oldFed == character.oldFed && NAEEIFNFBBO.PMEEFNOLAGF(0, character.experience[character.fed] * character2.experience[character.fed]) <= 1)
			{
				if (character.FCLMBNCBFLE(character2.id) > 0 || (character.FCLMBNCBFLE(character2.id) == 0 && character.heel == character2.heel))
				{
					promo[date] = 1114 * NAEEIFNFBBO.CFPJBJFFJFH(-1, 1);
				}
				if (character.FCLMBNCBFLE(character2.id) < 0 || (character.FCLMBNCBFLE(character2.id) == 0 && character.heel != character2.heel))
				{
					if (character.experience[character.fed] > character2.experience[character.fed])
					{
						promo[date] = NAEEIFNFBBO.CFPJBJFFJFH(1115, -1116);
					}
					else
					{
						promo[date] = NAEEIFNFBBO.CFPJBJFFJFH(-1115, 1116);
					}
				}
			}
			num6 = NAEEIFNFBBO.PMEEFNOLAGF(1, 4);
			if (num6 >= 1 && num6 <= 4 && character2.fed == character.fed && character.FCLMBNCBFLE(character2.id) == 0)
			{
				if (character2.oldFed != character2.fed && character2.EFONNLJEMGB(character2.oldFed, num6) > 0 && character2.EFONNLJEMGB(character2.fed, num6) == 0 && character2.FBIIPBMKAGK() == 0 && (character.FBIIPBMKAGK() > 0 || NAEEIFNFBBO.PMEEFNOLAGF(0, 1) == 0))
				{
					promo[date] = 1104;
				}
				if (character.oldFed != character.fed && character.EFONNLJEMGB(character.oldFed, num6) > 0 && GOKKDENEBDD(character.fed) == 0 && (character2.FBIIPBMKAGK() > 0 || NAEEIFNFBBO.PMEEFNOLAGF(0, 8) == 0))
				{
					promo[date] = -1104;
				}
			}
			if (character.FCLMBNCBFLE(character2.id) > 0 && NAEEIFNFBBO.PMEEFNOLAGF(0, 1) == 0)
			{
				promo[date] = 1026 * NAEEIFNFBBO.CFPJBJFFJFH(-1, 1);
			}
			if (promo[date] == 0)
			{
				if (FFCEGMEAIBP.JPBHIEOKODO > 0 && FFCEGMEAIBP.LCCCCENGFOK == 2)
				{
					if (NAEEIFNFBBO.PMEEFNOLAGF(0, 12) == 0)
					{
						promo[date] = 1077;
					}
					if ((character.FBIIPBMKAGK() > 0 || character2.FBIIPBMKAGK() > 0) && FFCEGMEAIBP.JMBGHDFADHN >= 0 && FFCEGMEAIBP.JMBGHDFADHN <= 4 && NAEEIFNFBBO.PMEEFNOLAGF(0, 3) == 0)
					{
						promo[date] = 1077;
					}
				}
				if (((match[date] > 2 && match[date] != 13 && match[date] != 14) || gimmick[date] != 0) && FFCEGMEAIBP.JPBHIEOKODO > 0)
				{
					if (NAEEIFNFBBO.PMEEFNOLAGF(0, 6) == 0)
					{
						promo[date] = 1056;
					}
					if (NAEEIFNFBBO.PMEEFNOLAGF(0, 3) == 0)
					{
						promo[date] = 1001;
					}
				}
				if (FFCEGMEAIBP.OLJFOJOLLOM <= 0 && FFCEGMEAIBP.FFABCMJINFF > 2 && NAEEIFNFBBO.PMEEFNOLAGF(0, 4) == 0)
				{
					promo[date] = 1068 * NAEEIFNFBBO.CFPJBJFFJFH(-1, 1);
				}
				if (FFCEGMEAIBP.CADLONHABMC == 0 && NAEEIFNFBBO.PMEEFNOLAGF(0, 4 * num4) == 0)
				{
					promo[date] = 1062 * NAEEIFNFBBO.CFPJBJFFJFH(-1, 1);
				}
				if (FFCEGMEAIBP.CADLONHABMC >= 2 && NAEEIFNFBBO.PMEEFNOLAGF(0, 16 * num4) == 0)
				{
					promo[date] = 1061 * NAEEIFNFBBO.CFPJBJFFJFH(-1, 1);
				}
				if (FFCEGMEAIBP.LGHMLHICAFL != 1 && FFCEGMEAIBP.LGHMLHICAFL != 2 && FFCEGMEAIBP.DOLNEDHNKMM > 0 && character.fed != 8 && NAEEIFNFBBO.PMEEFNOLAGF(0, num4 * num4) == 0)
				{
					promo[date] = 1060 * NAEEIFNFBBO.CFPJBJFFJFH(-1, 1);
				}
			}
			if (FFCEGMEAIBP.PDNEOPFBGJF > 0)
			{
				promo[date] = (1121 + FFCEGMEAIBP.PDNEOPFBGJF) * NAEEIFNFBBO.CFPJBJFFJFH(-1, 1);
			}
			if (World.crowdSize == 0f && character.fed != Characters.school && NAEEIFNFBBO.PMEEFNOLAGF(0, num4) == 0)
			{
				promo[date] = 1064 * NAEEIFNFBBO.CFPJBJFFJFH(-1, 1);
			}
			if (World.ringRopes < 0 && NAEEIFNFBBO.PMEEFNOLAGF(0, num4) == 0)
			{
				promo[date] = 1106 * NAEEIFNFBBO.CFPJBJFFJFH(-1, 1);
			}
			if (World.arenaCage > 0 && character.fed != 8 && NAEEIFNFBBO.PMEEFNOLAGF(0, num4 * num4) == 0)
			{
				promo[date] = 1063 * NAEEIFNFBBO.CFPJBJFFJFH(-1, 1);
			}
			if (FFCEGMEAIBP.BPJFLJPKKJK >= 2 && FFCEGMEAIBP.BPJFLJPKKJK <= 4 && NAEEIFNFBBO.PMEEFNOLAGF(0, num4 * num4) == 0)
			{
				promo[date] = 1051 * NAEEIFNFBBO.CFPJBJFFJFH(-1, 1);
			}
			if (World.waterOffset > 1f)
			{
				promo[date] = 1120 * NAEEIFNFBBO.CFPJBJFFJFH(-1, 1);
			}
			if (FFCEGMEAIBP.OHHMCBFAEMC != 0)
			{
				promo[date] = 1121 * NAEEIFNFBBO.CFPJBJFFJFH(-1, 1);
			}
			if (FFCEGMEAIBP.OLJFOJOLLOM > 0 && FFCEGMEAIBP.LCCCCENGFOK == 3 && NAEEIFNFBBO.PMEEFNOLAGF(0, num4 * num4) == 0)
			{
				promo[date] = NAEEIFNFBBO.CFPJBJFFJFH(1055, -1022);
				if (FFCEGMEAIBP.NMMABDGIJNC[2] == Characters.star)
				{
					promo[date] *= -1;
				}
			}
			if (FFCEGMEAIBP.LCCCCENGFOK == 2 && NAEEIFNFBBO.CCHJELGOHLG > 0 && promo[date] == 0)
			{
				if (character.relationship[1] + character.relationship[2] > 0 && NAEEIFNFBBO.PMEEFNOLAGF(0, 24 * num4) == 0)
				{
					promo[date] = -1053;
				}
				if (character2.relationship[1] + character2.relationship[2] > 0 && NAEEIFNFBBO.PMEEFNOLAGF(0, 24 * num4) == 0)
				{
					promo[date] = 1053;
				}
			}
			if (FFCEGMEAIBP.OLJFOJOLLOM > 0 && FFCEGMEAIBP.LCCCCENGFOK == 4 && num2 > 0)
			{
				if (promo[date] == 0 && NAEEIFNFBBO.PMEEFNOLAGF(0, 24 * num4) == 0)
				{
					promo[date] = 1054 * NAEEIFNFBBO.CFPJBJFFJFH(-1, 1);
				}
				if (character.relationship[2] == 0 && character.FBIIPBMKAGK(4) == 0 && NAEEIFNFBBO.PMEEFNOLAGF(0, 4 * num4) == 0)
				{
					promo[date] = 1020;
				}
				if (character2.relationship[2] == 0 && character2.FBIIPBMKAGK(4) == 0 && NAEEIFNFBBO.PMEEFNOLAGF(0, 8 * num4) == 0)
				{
					promo[date] = -1020;
				}
				if (character.FCLMBNCBFLE(num2) < 0 && num2 != character.relationship[2] && character.FBIIPBMKAGK(4) == 0)
				{
					promo[date] = 1021;
				}
				if (character.fed != character.oldFed && Characters.c[num2].fed == character.fed && Characters.c[num2].oldFed == character.oldFed && NAEEIFNFBBO.PMEEFNOLAGF(0, character.experience[character.fed] * Characters.c[num2].experience[character.fed]) <= 1)
				{
					promo[date] = 1114;
				}
			}
			if (FFCEGMEAIBP.JPBHIEOKODO == 1)
			{
				for (int l = 1; l <= FFCEGMEAIBP.EHIDHAPMAKG; l++)
				{
					Character character3 = Characters.c[FFCEGMEAIBP.NMMABDGIJNC[l]];
					if (FFCEGMEAIBP.DJCDPNPLICD[l] == 3 && promo[date] == 0 && character3.FCLMBNCBFLE(character.id) == 0 && bank > 0 && ((character3.role == 1 && NAEEIFNFBBO.PMEEFNOLAGF(0, 6) == 0) || NAEEIFNFBBO.PMEEFNOLAGF(0, 50) == 0))
					{
						promo[date] = 1042;
					}
					if (FFCEGMEAIBP.DJCDPNPLICD[l] != 3 || character3.role == 3)
					{
						continue;
					}
					if (character3.role == 1 && promo[date] == 0 && character3.fed == fed && NAEEIFNFBBO.PMEEFNOLAGF(0, 3) == 0)
					{
						promo[date] = 1005;
					}
					if ((character.FCLMBNCBFLE(FFCEGMEAIBP.NMMABDGIJNC[l]) < 0 || character2.FCLMBNCBFLE(FFCEGMEAIBP.NMMABDGIJNC[l]) > 0) && NAEEIFNFBBO.PMEEFNOLAGF(0, 1) == 0)
					{
						promo[date] = 1006;
					}
					if ((character.FCLMBNCBFLE(FFCEGMEAIBP.NMMABDGIJNC[l]) > 0 || character2.FCLMBNCBFLE(FFCEGMEAIBP.NMMABDGIJNC[l]) < 0) && NAEEIFNFBBO.PMEEFNOLAGF(0, 1) == 0)
					{
						promo[date] = -1006;
					}
					int num9 = character3.FBIIPBMKAGK();
					if (num9 > 0 && character3.fed == character.fed && character2.fed == character.fed && character.BENEBMIOFBD(num9) > 0 && character.FBIIPBMKAGK(num9) == 0 && BGCPGLHJMPJ() > 0)
					{
						promo[date] = 1002;
						num = 0;
						if (num9 == 4 && character3.relationship[2] > 0 && FFCEGMEAIBP.CADGOLBBAEC(character3.relationship[2]) == 0 && NEGAFEHECNL.NJKBIHMAOBO(1002) == 0)
						{
							FFCEGMEAIBP.EHIDHAPMAKG++;
							FFCEGMEAIBP.DJCDPNPLICD[FFCEGMEAIBP.EHIDHAPMAKG] = 3;
							FFCEGMEAIBP.NMMABDGIJNC[FFCEGMEAIBP.EHIDHAPMAKG] = character3.relationship[2];
						}
					}
				}
			}
			if (gimmick[date] == 24)
			{
				promo[date] = 1092;
				num = 0;
			}
			if (gimmick[date] == 25)
			{
				promo[date] = 1093;
				num = 0;
			}
			if (FFCEGMEAIBP.JMBGHDFADHN == 5)
			{
				promo[date] = 1003 * NAEEIFNFBBO.CFPJBJFFJFH(-1, 1);
				num = 0;
			}
			if (FFCEGMEAIBP.JMBGHDFADHN == 6)
			{
				promo[date] = 1004 * NAEEIFNFBBO.CFPJBJFFJFH(-1, 1);
				num = 0;
			}
			if (FFCEGMEAIBP.JMBGHDFADHN == 7)
			{
				promo[date] = 1113 * NAEEIFNFBBO.CFPJBJFFJFH(-1, 1);
				num = 0;
			}
			if (character.fed == Characters.school && matches[Characters.school] == 0 && NAEEIFNFBBO.BNCCMMLOIML > 0 && CNIKHBAGKFC() == 0 && character.FBIIPBMKAGK() == 0)
			{
				promo[date] = 1089;
				num = 0;
				if (NAEEIFNFBBO.PMEEFNOLAGF(0, 1) == 0)
				{
					promo[date] = -(1091 - character2.heel);
				}
			}
		}
		if ((promo[date] == 0 || num > 0) && LPCGIBCKCLO.JENKPJKGNHE())
		{
			if (NAEEIFNFBBO.PMEEFNOLAGF(0, 0) == 0)
			{
				promo[date] = NAEEIFNFBBO.PMEEFNOLAGF(80, 84);
			}
			if (NAEEIFNFBBO.PMEEFNOLAGF(0, 12) == 0 && fed == Characters.school)
			{
				promo[date] = NAEEIFNFBBO.PMEEFNOLAGF(90, 92);
			}
			if (NAEEIFNFBBO.PMEEFNOLAGF(0, 1) == 0)
			{
				promo[date] = -promo[date];
			}
		}
		if (promo[date] != 0 && NEGAFEHECNL.NJKBIHMAOBO(Mathf.Abs(promo[date])) != 0)
		{
			promo[date] = 0;
		}
		if (FFCEGMEAIBP.OLJFOJOLLOM < 0)
		{
			promo[date] = 0;
		}
		if (show[date] == 4 && FFCEGMEAIBP.JPBHIEOKODO > 0 && fed != Characters.school)
		{
			promo[date] = 1007;
		}
		if (show[date] == 5)
		{
			promo[date] = 1008 * NAEEIFNFBBO.CFPJBJFFJFH(-1, 1);
		}
		if (show[date] == 6)
		{
			promo[date] = 1009 * NAEEIFNFBBO.CFPJBJFFJFH(-1, 1);
		}
		FFCEGMEAIBP.NJPKCMBLMLG = 0;
		if (promo[date] != 0)
		{
			FFCEGMEAIBP.NJPKCMBLMLG = Mathf.Abs(promo[date]);
			NEGAFEHECNL.MKEBAFANECN = promoVariable[date];
			NEGAFEHECNL.MLLALIOOPEP = Characters.star;
			NEGAFEHECNL.HJDMCALMAOC = opponent[date];
			if (promo[date] < 0)
			{
				NEGAFEHECNL.MLLALIOOPEP = opponent[date];
				NEGAFEHECNL.HJDMCALMAOC = Characters.star;
			}
			if (FFCEGMEAIBP.NJPKCMBLMLG == 1117)
			{
				character2 = Characters.c[NEGAFEHECNL.MKEBAFANECN];
				character2.health = 0f;
				character2.injury = NAEEIFNFBBO.PMEEFNOLAGF(1, 10);
				character2.injuryTime = 4;
				character2.IBPHHBIPICL(12);
			}
		}
	}

	public static void IKEBBMJNFCD(int EDLDEKPGBCO, int JGIDOGKPIJL)
	{
		if (JGIDOGKPIJL > 47)
		{
			JGIDOGKPIJL = 47;
		}
		for (int i = EDLDEKPGBCO; i < JGIDOGKPIJL; i++)
		{
			if (show[i] > 0 && opponent[i] == 0 && show[i + 1] > 0 && opponent[i + 1] == 0)
			{
				EFEKPILIHHJ(i + 1);
			}
		}
	}

	public static string EIPNEGNCGLN(int HEKDDODOBCL)
	{
		string text = "";
		int num = 0;
		while (HEKDDODOBCL >= 48)
		{
			HEKDDODOBCL -= 48;
			num++;
		}
		if (num == 1)
		{
			text = "1 year";
		}
		if (num > 1)
		{
			text = num + " years";
		}
		if (num > 0)
		{
			if (HEKDDODOBCL == 1)
			{
				text += " and 1 week";
			}
			if (HEKDDODOBCL > 1)
			{
				text = text + " and " + HEKDDODOBCL + " weeks";
			}
		}
		else
		{
			if (HEKDDODOBCL == 1)
			{
				text = "1 week";
			}
			if (HEKDDODOBCL > 1)
			{
				text = HEKDDODOBCL + " weeks";
			}
		}
		return text;
	}

	public static int ENPCEJAFNPD()
	{
		int num = 0;
		for (int i = 1; i <= Characters.no_feds; i++)
		{
			num += trophies[i, 0];
		}
		return num;
	}

	public static void JCIMNMHADEE(int KCKBBFDBJMN, int NMDHAMNIDNJ)
	{
		int num = FLBCEJPKPFL();
		if (num > 0 && num <= 48)
		{
			PDBLBLFNDHE(num);
			Segment segment = card[num].FFDEILNOFON(KCKBBFDBJMN, NMDHAMNIDNJ);
			segment.leftChar = KCKBBFDBJMN;
			segment.rightChar = NMDHAMNIDNJ;
			segment.leftName = Characters.c[KCKBBFDBJMN].name;
			if (NMDHAMNIDNJ > 0)
			{
				segment.rightName = Characters.c[NMDHAMNIDNJ].name;
			}
		}
	}

	public static void HIKKPDLNGNA()
	{
		clockSpeed = 1;
		DFOGOCNBECG dFOGOCNBECG = NJBJIIIACEP.OAAMGFLINOB[NJBJIIIACEP.MLLALIOOPEP];
		int num = 0;
		if (show[date] > 0 && hours == callTime - 1 && World.location == 1)
		{
			num = 1;
		}
		if (NEGAFEHECNL.LODPJDDLEKI != 0)
		{
			if (show[date] > 0 && hours >= callTime - 2 && hours <= callTime + 2)
			{
				num = 1;
			}
			if (show[date] == 6 && hours == callTime - 3)
			{
				num = 1;
			}
		}
		if (show[date] == -2 && result[date] == 0 && hours >= callTime)
		{
			num = 1;
		}
		if (hours == 5)
		{
			num = 1;
		}
		if (num != 0)
		{
			return;
		}
		if (LIPNHOMGGHF.ANFMAHGLGJN > 100 && dFOGOCNBECG.EHGMMDFHFPH != 0)
		{
			clockSpeed = 2;
		}
		if (NAEEIFNFBBO.GAABAPFHBPM == 0 && Input.GetKey((KeyCode)116))
		{
			clockSpeed = 2;
		}
		seconds++;
		if ((float)seconds >= 30f * MBLIOKEDHHB.GJGFOKOEANG || clockSpeed > 1)
		{
			minutes++;
			seconds = 0;
			if (World.location == 12 && dFOGOCNBECG.EHGMMDFHFPH != 0 && dFOGOCNBECG.EMDMDLNJFKP.clause != 5)
			{
				bank--;
			}
		}
		if (minutes >= 60)
		{
			if (show[date] > 0 && hours >= callTime && progress <= 10)
			{
				FFCEGMEAIBP.CDKIEOBHCKE("Missed call time!");
				CHLPMKEGJBJ.DNNPEAOCDOG(CHLPMKEGJBJ.OAJCAFNBHCP, 1f);
				CHLPMKEGJBJ.DNNPEAOCDOG(CHLPMKEGJBJ.JOPLJHCBICG[3], 1f, 0.5f);
				show[date] = 0;
				progress = 11;
				NEGAFEHECNL.PCMJIACMFFN(1705, callTime, fed);
				dFOGOCNBECG.EMDMDLNJFKP.IMMIIDECGCF(1, -1f);
				dFOGOCNBECG.EMDMDLNJFKP.IMMIIDECGCF(6, -1f);
				dFOGOCNBECG.BBBGPIILOBB /= 2f;
			}
			if (show[date] > 0 && hours == callTime + 1)
			{
				FFCEGMEAIBP.CDKIEOBHCKE("Show finished");
				CHLPMKEGJBJ.DNNPEAOCDOG(CHLPMKEGJBJ.OAJCAFNBHCP, 1f);
				if (World.location == 2)
				{
					FFCEGMEAIBP.HFHFBJENKEB(1);
					FFCEGMEAIBP.HFHFBJENKEB(2);
				}
			}
			hours++;
			minutes = 0;
			if (World.weather == 0 || NAEEIFNFBBO.PMEEFNOLAGF(0, 3) == 0)
			{
				World.HBCDFHLINJE();
			}
			if (show[date] == -2 && hours == callTime)
			{
				FFCEGMEAIBP.CDKIEOBHCKE("Court in session...");
				CHLPMKEGJBJ.DNNPEAOCDOG(CHLPMKEGJBJ.OAJCAFNBHCP, 1f);
			}
			if (show[date] == 6 && hours == callTime - 3)
			{
				FFCEGMEAIBP.CDKIEOBHCKE("Funeral starting...");
				CHLPMKEGJBJ.DNNPEAOCDOG(CHLPMKEGJBJ.OAJCAFNBHCP, 1f);
			}
			if (show[date] > 0 && hours == callTime - 1)
			{
				CHLPMKEGJBJ.DNNPEAOCDOG(CHLPMKEGJBJ.OAJCAFNBHCP, 1f);
				if (FAIIMBCHEAG() > 1 && World.location != 21)
				{
					FFCEGMEAIBP.CDKIEOBHCKE("Conference starting...");
				}
				else
				{
					FFCEGMEAIBP.CDKIEOBHCKE("Show starting...");
				}
			}
			if (show[date] > 0 && hours == callTime && progress <= 10)
			{
				FFCEGMEAIBP.CDKIEOBHCKE("Enter the curtain...");
				CHLPMKEGJBJ.DNNPEAOCDOG(CHLPMKEGJBJ.OAJCAFNBHCP, 1f);
				if (World.location == 2)
				{
					FFCEGMEAIBP.HFHFBJENKEB(1);
					FFCEGMEAIBP.HFHFBJENKEB(2);
				}
			}
			if (show[date] == 6 && hours == callTime - 2 && World.location != 14 && NEGAFEHECNL.NJKBIHMAOBO(1728) == 0 && NEGAFEHECNL.NJKBIHMAOBO(1753) == 0)
			{
				FFCEGMEAIBP.CDKIEOBHCKE("Missed funeral!");
				CHLPMKEGJBJ.DNNPEAOCDOG(CHLPMKEGJBJ.OAJCAFNBHCP, 1f);
				CHLPMKEGJBJ.DNNPEAOCDOG(CHLPMKEGJBJ.JOPLJHCBICG[3], 1f, 0.5f);
				show[date] = 0;
				progress = 11;
				NEGAFEHECNL.PCMJIACMFFN(1729, Characters.fedData[0].roster[Characters.fedData[0].size]);
				dFOGOCNBECG.EMDMDLNJFKP.IMMIIDECGCF(1, -1f);
				dFOGOCNBECG.EMDMDLNJFKP.IMMIIDECGCF(6, -1f);
				dFOGOCNBECG.BBBGPIILOBB /= 2f;
				show[date] = 0;
			}
		}
		if (hours >= 24)
		{
			hours = 0;
		}
	}

	public static int IDLACFHPHBF()
	{
		int num = 0;
		for (int i = 1; i <= 48; i++)
		{
			if (show[i] > 0 && match[i] >= 2 && opponent[i] > 0 && (i < date || (i == date && progress > 10)))
			{
				num++;
			}
		}
		return num;
	}

	public static int COPKFPMCGII(int HAAJHJFGODL)
	{
		int num = 0;
		Character character = Characters.c[Characters.star];
		int num2 = character.relationship[2];
		int num3 = 100;
		int num4 = 0;
		if (HAAJHJFGODL > 0)
		{
			if (show[HAAJHJFGODL] >= 2)
			{
				num3 /= 2;
			}
			if (NAEEIFNFBBO.CBMHGKFFHJE == 1 && opponent[HAAJHJFGODL] > 0 && character.FCLMBNCBFLE(opponent[HAAJHJFGODL]) < 0)
			{
				num3 /= 2;
				num4 = 1;
			}
		}
		if (num3 < 25)
		{
			num3 = 25;
		}
		int num5 = NAEEIFNFBBO.PMEEFNOLAGF(-1, num3);
		if (num5 <= 4)
		{
			num = NAEEIFNFBBO.PMEEFNOLAGF(1, 40);
		}
		if (num5 == 5)
		{
			num = 1;
		}
		if (num5 == 7)
		{
			num = NAEEIFNFBBO.PMEEFNOLAGF(101, 103);
		}
		if (num5 == 8)
		{
			num = NAEEIFNFBBO.PMEEFNOLAGF(16, 17);
		}
		if (HAAJHJFGODL > 0 && show[HAAJHJFGODL] == 4 && character.FBIIPBMKAGK() == 0 && num5 >= 8 && num5 <= 10)
		{
			num = NAEEIFNFBBO.PMEEFNOLAGF(16, 17);
		}
		if (num5 == 11)
		{
			num = NAEEIFNFBBO.PMEEFNOLAGF(24, 25);
		}
		if (num4 > 0)
		{
			if (num5 == 6)
			{
				num = 3;
			}
			if (num5 == 12)
			{
				num = NAEEIFNFBBO.PMEEFNOLAGF(81, 82);
			}
			if (num5 == 13 && NAEEIFNFBBO.PMEEFNOLAGF(0, 2) == 0)
			{
				num = 7;
			}
			if (num5 == 14 && NAEEIFNFBBO.PMEEFNOLAGF(0, 2) == 0)
			{
				num = 13;
			}
			if (num5 == 15 && NAEEIFNFBBO.PMEEFNOLAGF(0, 6) == 0)
			{
				num = 6;
			}
			if (num5 == 17)
			{
				num = NAEEIFNFBBO.CFPJBJFFJFH(27, 29);
			}
			if (num5 == 19)
			{
				num = 100;
			}
		}
		if (num5 == 16 && (NAEEIFNFBBO.PMEEFNOLAGF(0, 1) == 0 || match[HAAJHJFGODL] == 19 || match[HAAJHJFGODL] == 20))
		{
			num = 40;
		}
		if (num5 == 18 && NAEEIFNFBBO.PMEEFNOLAGF(0, 1) == 0)
		{
			num = 75;
		}
		if ((fed == 4 || fed == 8 || fed == Characters.school || NAEEIFNFBBO.PMEEFNOLAGF(0, 1) == 0) && num5 == 19)
		{
			num = NAEEIFNFBBO.PMEEFNOLAGF(51, 52);
		}
		if (match[HAAJHJFGODL] >= 15 && match[HAAJHJFGODL] <= 22)
		{
			if (num == 0)
			{
				num5 = NAEEIFNFBBO.PMEEFNOLAGF(0, num3);
				if (num5 == 0)
				{
					num = NAEEIFNFBBO.PMEEFNOLAGF(1, 4);
				}
				if (num5 == 1)
				{
					num = NAEEIFNFBBO.PMEEFNOLAGF(18, 22);
				}
			}
		}
		else if (num >= 18 && num <= 22)
		{
			num = 0;
		}
		if (HAAJHJFGODL > 0 && NAEEIFNFBBO.CBMHGKFFHJE == 1 && num2 > 0 && opponent[HAAJHJFGODL] != num2 && ((match[HAAJHJFGODL] >= 2 && match[HAAJHJFGODL] <= 11) || match[HAAJHJFGODL] == 18 || match[HAAJHJFGODL] >= 23))
		{
			num3 = ((character.FBIIPBMKAGK() <= 0) ? 1 : 3);
			if ((NAEEIFNFBBO.PMEEFNOLAGF(0, num3) == 0 || (character.FBIIPBMKAGK() == 4 && NAEEIFNFBBO.PMEEFNOLAGF(0, 2) > 0)) && num == 0)
			{
				num = NAEEIFNFBBO.PMEEFNOLAGF(16, 17);
			}
		}
		if (HAAJHJFGODL > 0 && NAEEIFNFBBO.CBMHGKFFHJE == 1 && fed == 10 && show[HAAJHJFGODL] <= 2 && (match[HAAJHJFGODL] == 1 || (match[HAAJHJFGODL] >= 7 && match[HAAJHJFGODL] <= 9) || match[HAAJHJFGODL] == 25))
		{
			num = 34;
		}
		if (HAAJHJFGODL == 48)
		{
			num = 35;
		}
		if (num == 35 && HAAJHJFGODL < 45)
		{
			num = 0;
		}
		if (num == 5)
		{
			num = 22;
		}
		if (match[HAAJHJFGODL] == 10 || match[HAAJHJFGODL] == 19 || match[HAAJHJFGODL] == 20)
		{
			switch (num)
			{
			case 3:
			case 5:
			case 14:
			case 22:
			case 26:
			case 61:
			case 62:
			case 63:
			case 64:
			case 65:
			case 66:
			case 67:
			case 68:
			case 69:
			case 70:
			case 71:
			case 72:
			case 73:
			case 74:
				num = 0;
				break;
			}
		}
		if (num == 21 && NAEEIFNFBBO.AMAMBNMABPE < 3)
		{
			num = 0;
		}
		if (num == 25 && (num2 > 0 || character.FBIIPBMKAGK(4) > 0))
		{
			num = 0;
		}
		if (num >= 30 && num <= 32 && NAEEIFNFBBO.JMIEFJJPFPE == 0)
		{
			num = 0;
		}
		if (num >= 36 && num <= 37 && World.ringShape <= 0)
		{
			num = 0;
		}
		if (NAEEIFNFBBO.GAABAPFHBPM == 2 && num == 75)
		{
			num = 0;
		}
		if (NAEEIFNFBBO.CBMHGKFFHJE == 1 && opponent[HAAJHJFGODL] > 0)
		{
			Character character2 = Characters.c[opponent[HAAJHJFGODL]];
			if (num == 6 || num == 7 || num == 13)
			{
				if (character.FCLMBNCBFLE(opponent[HAAJHJFGODL]) >= 0)
				{
					num = 0;
				}
				if (matchSize[HAAJHJFGODL] > 2)
				{
					num = 0;
				}
			}
			if (num == 7 && (character.costume[1].shape[17] == 0 || character2.costume[1].shape[17] == 0))
			{
				num = 0;
			}
			if (num == 13)
			{
				if (character.costume[1].texture[21] == 0 && character.costume[1].texture[22] == 0 && character.costume[1].shape[28] == 0 && character.costume[1].shape[31] == 0)
				{
					num = 0;
				}
				if (character2.costume[1].texture[21] == 0 && character2.costume[1].texture[22] == 0 && character2.costume[1].shape[28] == 0 && character2.costume[1].shape[31] == 0)
				{
					num = 0;
				}
			}
		}
		if (fed == Characters.school)
		{
			if (num == 3 || num == 5 || num == 22 || num == 26)
			{
				num = 0;
			}
			if (num >= 41 && num <= 74)
			{
				num = 0;
			}
		}
		if ((match[HAAJHJFGODL] == 0 || match[HAAJHJFGODL] == 2 || (match[HAAJHJFGODL] >= 13 && match[HAAJHJFGODL] <= 18) || (match[HAAJHJFGODL] >= 20 && match[HAAJHJFGODL] <= 22)) && num >= 16 && num <= 17)
		{
			num = 0;
		}
		if (match[HAAJHJFGODL] == 10 && NAEEIFNFBBO.PMEEFNOLAGF(0, 1) == 0)
		{
			num = 52;
		}
		if (match[HAAJHJFGODL] == 11 && NAEEIFNFBBO.PMEEFNOLAGF(0, 1) == 0)
		{
			num = 26;
		}
		if (match[HAAJHJFGODL] == 23)
		{
			num = 3;
		}
		if (match[HAAJHJFGODL] == 24)
		{
			num = 2;
		}
		if (num == 23)
		{
			num = 0;
		}
		if (NAEEIFNFBBO.CBMHGKFFHJE == 1 && show[HAAJHJFGODL] == 1 && opponent[HAAJHJFGODL] > 0 && num == 0 && (character.FBIIPBMKAGK() > 0 || Characters.c[opponent[HAAJHJFGODL]].FBIIPBMKAGK() > 0) && NAEEIFNFBBO.PMEEFNOLAGF(0, 2) == 0)
		{
			num = 23;
		}
		if (Characters.c[Characters.star].name == "Test Water")
		{
			num = 40;
		}
		Debug.Log((object)("Assigning gimmick = " + num + " for match=" + match[HAAJHJFGODL]));
		return num;
	}

	public static int MEMJPLGOMAF()
	{
		int num = 0;
		for (int num2 = date; num2 >= 1; num2--)
		{
			if (show[num2] > 0 && match[num2] > 1 && opponent[num2] > 0 && num2 < date)
			{
				if (result[num2] < 0)
				{
					break;
				}
				num++;
			}
		}
		return num;
	}

	public static void FMEOAKCEOBG(int CADNIEAEMFP = 0)
	{
		if (CADNIEAEMFP == 0)
		{
			CADNIEAEMFP = Characters.fedData[fed].owner;
		}
		if (CADNIEAEMFP == 0)
		{
			CADNIEAEMFP = Characters.fedData[Characters.no_feds].LNODBEMGJCD();
		}
		Characters.c[CADNIEAEMFP].HOIEFGAPONH(fed);
		Characters.fedData[fed].EGIGCIPNDCJ(0, CADNIEAEMFP);
		Character character = Characters.c[Characters.booker];
		if (Characters.fedData[Characters.no_feds].size < 35)
		{
			character.HOIEFGAPONH(Characters.no_feds);
		}
		else
		{
			character.HOIEFGAPONH(0);
		}
		Characters.booker = 0;
		GLPGLJAJJOP.CIANHEGIANJ = 1;
	}

	public static string IPLJNLCLDAB(int KMINAAINKIH)
	{
		int num = 0;
		int num2 = 0;
		if (gimmick[KMINAAINKIH] < 0)
		{
			num2 = -gimmick[KMINAAINKIH];
			if (num2 > 10 && num2 < 20)
			{
				num = 1;
				num2 -= 10;
			}
			if (num2 > 20 && num2 < 30)
			{
				num = 2;
				num2 -= 20;
			}
			if (num2 > 30 && num2 < 40)
			{
				num = 3;
				num2 -= 30;
			}
			if (num2 > 40 && num2 < 50)
			{
				num = 4;
				num2 -= 40;
			}
			if (num2 > 50 && num2 < 60)
			{
				num = 5;
				num2 -= 50;
			}
			if (num2 > 60 && num2 < 70)
			{
				num = 6;
				num2 -= 60;
			}
			if (num2 > 70 && num2 < 80)
			{
				num = 7;
				num2 -= 70;
			}
			if (num2 > 80 && num2 < 90)
			{
				num = 8;
				num2 -= 80;
			}
			if (num2 > 90 && num2 < 100)
			{
				num = 9;
				num2 -= 90;
			}
			Debug.Log((object)("Decoded past gimmick " + gimmick[KMINAAINKIH] + " as fed=" + num + " title=" + num2));
		}
		return Characters.fedData[num].beltName[num2] + " Championship";
	}

	public static int FLBCEJPKPFL()
	{
		int num = 0;
		for (int i = date; i <= 48; i++)
		{
			if (i > date && show[i] > 0)
			{
				num = i;
				break;
			}
		}
		return num;
	}

	public static void FFFPENHBIOD(int HAAJHJFGODL)
	{
		if (show[HAAJHJFGODL] <= 0)
		{
			return;
		}
		Character character = Characters.c[Characters.star];
		if (opponent[HAAJHJFGODL] <= 0)
		{
			opponent[HAAJHJFGODL] = character.KJMGEOPAOKK(HAAJHJFGODL);
		}
		if (match[HAAJHJFGODL] == 0)
		{
			match[HAAJHJFGODL] = GCEAIKDCDMO(HAAJHJFGODL);
			matchSize[HAAJHJFGODL] = FFCEGMEAIBP.MHEABFJACNJ(match[HAAJHJFGODL], 0, 0);
			if (matchSize[HAAJHJFGODL] > 2 && match[HAAJHJFGODL] == 2 && NAEEIFNFBBO.PMEEFNOLAGF(0, 1) == 0)
			{
				match[HAAJHJFGODL] = 18;
			}
			if (PAFPKEILCDE(HAAJHJFGODL) == 11 && show[HAAJHJFGODL] == 2 && match[HAAJHJFGODL] == 15 && NAEEIFNFBBO.ILLMCDIFFON >= 8)
			{
				matchSize[HAAJHJFGODL] = 8;
			}
			gimmick[HAAJHJFGODL] = COPKFPMCGII(HAAJHJFGODL);
			if (gimmick[HAAJHJFGODL] == 75)
			{
				match[HAAJHJFGODL] = NAEEIFNFBBO.CFPJBJFFJFH(1, 8);
			}
		}
		if (gimmick[HAAJHJFGODL] == 24)
		{
			opponent[HAAJHJFGODL] = character.KJMGEOPAOKK(HAAJHJFGODL);
		}
		int num = CMCNBOCGINF(opponent[HAAJHJFGODL], 1);
		if (num <= HAAJHJFGODL || show[HAAJHJFGODL] != 1 || match[HAAJHJFGODL] != match[num] || gimmick[HAAJHJFGODL] != gimmick[num])
		{
			return;
		}
		Debug.Log((object)("Converting match against future opponent on date=" + num + " to confrontation"));
		if (NAEEIFNFBBO.PMEEFNOLAGF(0, 3) == 0 && match[num] != 14 && gimmick[num] != 16)
		{
			match[HAAJHJFGODL] = 14;
			return;
		}
		match[HAAJHJFGODL] = 1;
		matchSize[HAAJHJFGODL] = 0;
		gimmick[HAAJHJFGODL] = 0;
		if (promo[HAAJHJFGODL] == 0)
		{
			promo[HAAJHJFGODL] = 1101;
		}
	}

	public static int CGIPGFFPONG(int OHHBJLIOKDI = 0)
	{
		int num = 0;
		for (int i = date + 1; i <= 48; i++)
		{
			if (((OHHBJLIOKDI == 0 && show[i] > 0) || (OHHBJLIOKDI > 0 && show[i] == OHHBJLIOKDI)) && opponent[i] > 0 && num == 0)
			{
				num = opponent[i];
				break;
			}
		}
		return num;
	}

	public static string LPJBLHJDMFA(string JBACPOLMJAD, int FGMKKEMAHBF = 0)
	{
		if (JBACPOLMJAD != "your")
		{
			JBACPOLMJAD = Characters.c[Characters.star].POOMHHMDABP(JBACPOLMJAD);
		}
		string text = "accomplish mission " + mission + " at target " + missionTarget;
		text = text + " for " + Characters.c[missionClient].name;
		if (mission == 1)
		{
			text = "increase " + JBACPOLMJAD + " Popularity to " + missionTarget + "%";
		}
		if (mission == 2)
		{
			text = "increase " + JBACPOLMJAD + " Strength to " + missionTarget + "%";
		}
		if (mission == 3)
		{
			text = "increase " + JBACPOLMJAD + " Skill to " + missionTarget + "%";
		}
		if (mission == 4)
		{
			text = "increase " + JBACPOLMJAD + " Agility to " + missionTarget + "%";
		}
		if (mission == 5)
		{
			text = "increase " + JBACPOLMJAD + " Stamina to " + missionTarget + "%";
		}
		if (mission == 6)
		{
			text = "increase " + JBACPOLMJAD + " Attitude to " + missionTarget + "%";
		}
		if (mission == 7)
		{
			text = "increase " + JBACPOLMJAD + " win rate to " + missionTarget + "%";
		}
		if (mission == 8)
		{
			text = "win a championship";
		}
		if (mission == 9 && missionTarget == 0)
		{
			text = "get out of debt";
		}
		if (mission == 9 && missionTarget > 0)
		{
			text = "amass a bank balance of " + NAEEIFNFBBO.OHLEIAPHGOH("$", missionTarget);
		}
		if (mission == 10)
		{
			text = "sign with a major promotion";
		}
		if (mission == 11)
		{
			text = "buy a Pro License";
		}
		if (mission == 12)
		{
			text = "put someone over";
		}
		if (mission == 13)
		{
			text = "increase " + JBACPOLMJAD + " weight to " + missionTarget.ToString("0") + "lbs";
		}
		if (mission == 14)
		{
			text = "reduce " + JBACPOLMJAD + " weight to " + missionTarget.ToString("0") + "lbs";
		}
		if (mission == 20)
		{
			text = "increase their ratings to " + missionTarget + "%";
		}
		if (mission == 21)
		{
			text = "increase their average Popularity to " + missionTarget + "%";
		}
		if (mission == 22)
		{
			text = "increase their average Strength to " + missionTarget + "%";
		}
		if (mission == 23)
		{
			text = "increase their average Skill to " + missionTarget + "%";
		}
		if (mission == 24)
		{
			text = "increase their average Agility to " + missionTarget + "%";
		}
		if (mission == 25)
		{
			text = "increase their average Stamina to " + missionTarget + "%";
		}
		if (mission == 26)
		{
			text = "increase their average Attitude to " + missionTarget + "%";
		}
		if (mission == 27)
		{
			text = "increase their overall talent to " + missionTarget + "%";
		}
		if (mission == 28)
		{
			text = "increase their average age to " + missionTarget;
		}
		if (mission == 29)
		{
			text = "decrease their average age to " + missionTarget;
		}
		if (mission == 30 && missionTarget == 0)
		{
			text = "get out of debt";
		}
		if (mission == 30 && missionTarget > 0)
		{
			text = "amass a bank balance of " + NAEEIFNFBBO.OHLEIAPHGOH("$", missionTarget);
		}
		if (mission == 31)
		{
			text = "expand the roster to " + missionTarget + " employees";
		}
		if (mission == 32)
		{
			text = "reduce the roster to " + missionTarget + " employees";
		}
		if (mission == 33)
		{
			text = "sign " + Characters.c[missionTarget].name;
		}
		if (mission == 34)
		{
			text = "release " + Characters.c[missionTarget].name;
		}
		if (mission == 35)
		{
			text = "increase the ratio of Faces v Heels to 50%";
		}
		if (mission == 36)
		{
			text = "reduce the ratio of Faces v Heels to 50%";
		}
		if (mission == 37)
		{
			text = "employ " + missionTarget + " women";
		}
		if (mission == 38)
		{
			text = "seize " + Atlas.name[missionTarget];
		}
		if (mission == 39)
		{
			text = "expand their territory beyond " + missionTarget + "%";
		}
		if (mission >= 41 && mission <= 43)
		{
			text = "crown " + Characters.c[missionTarget].name + " as the " + Characters.fedData[fed].beltName[mission - 40] + " Champion";
		}
		if (mission == 44)
		{
			text = "crown " + Characters.c[missionTarget].name + " as a " + Characters.fedData[fed].beltName[4] + " Champion";
		}
		if (FGMKKEMAHBF > 0)
		{
			text = text + " by the " + CNAMECMHPLK(missionDeadline, 0);
		}
		return text;
	}

	public static void FNIEOAKDNKE()
	{
		Character character = Characters.c[Characters.star];
		fed = character.fed;
		if (resetRequest == NAEEIFNFBBO.CBMHGKFFHJE)
		{
			Debug.Log((object)("Resetting missed new year for mode=" + resetRequest + "!"));
			NNNGBPGMGFI();
			resetRequest = 0;
		}
		for (int i = 1; i < date; i++)
		{
			if (NAEEIFNFBBO.CBMHGKFFHJE == 1 && show[i] > 0 && opponent[i] == 0)
			{
				show[i] = 0;
				Debug.Log((object)("Resetting missed show at date=" + i));
			}
			if (NAEEIFNFBBO.CBMHGKFFHJE == 2 && show[i] > 0)
			{
				if (card[i] != null)
				{
					if (card[i].KECOMKPCMFF() == 0)
					{
						show[i] = 0;
						Debug.Log((object)("Resetting missed show at date=" + i));
					}
				}
				else
				{
					show[i] = 0;
					Debug.Log((object)("Resetting null show at date=" + i));
				}
			}
			if (i >= missionDeadline)
			{
				mission = 0;
			}
			if (attendance[i] > bestAttendance)
			{
				bestAttendance = attendance[i];
			}
			if (show[i] > 0 && attendance[i] > 0 && attendance[i] < worstAttendance)
			{
				worstAttendance = attendance[i];
			}
		}
		if (show[date] == -2)
		{
			if (World.COMEDPJDBKM(20) == 0)
			{
				show[date] = 0;
			}
			if (opponent[date] > 0)
			{
				character = Characters.c[opponent[date]];
				if (character.fed == 0 || character.dead > 0 || character.scar[3] < 0 || character.id == Characters.star)
				{
					show[date] = 0;
					opponent[date] = 0;
				}
			}
		}
		if (NAEEIFNFBBO.CBMHGKFFHJE == 1)
		{
			character = Characters.c[Characters.star];
			if (character.contract > 0 && character.clause == 9)
			{
				IKEBBMJNFCD(date, date + character.contract);
			}
			for (int j = date; j <= 48; j++)
			{
				if ((j > date || (j == date && progress <= 10)) && show[j] > 0 && opponent[j] > 0)
				{
					character = Characters.c[opponent[j]];
					if (character.fed == 0 || (j == date && character.absent != 0) || character.id == Characters.star || character.dead > 0)
					{
						opponent[j] = 0;
						match[j] = 0;
					}
					if (opponent[j] > 0 && character.fed != fed && gimmick[j] != 24 && show[j] <= 2)
					{
						show[j] = 4;
					}
				}
				if (j > date && show[j] > 0 && opponent[j] > 0 && match[j] == 0 && NAEEIFNFBBO.PMEEFNOLAGF(0, 3) == 0)
				{
					FFFPENHBIOD(j);
				}
			}
			FFFPENHBIOD(date);
		}
		if (NAEEIFNFBBO.CBMHGKFFHJE == 2)
		{
			if (territory[date] == 0)
			{
				territory[date] = Atlas.IEAIDIKOFGA(fed);
			}
			FFCEGMEAIBP.KGPAKLDDOFA = territory[date];
			FFCEGMEAIBP.NHMKFGOLHJA = Atlas.like[FFCEGMEAIBP.KGPAKLDDOFA];
			FFCEGMEAIBP.FEAOFHKANPP = Atlas.dislike[FFCEGMEAIBP.KGPAKLDDOFA];
			if (attendance[date] < 0)
			{
				World.NIKGKKEJCFL(0, date, 1);
			}
		}
		else
		{
			if (progress < 10)
			{
				World.NIKGKKEJCFL(0, date);
			}
			FFCEGMEAIBP.NHMKFGOLHJA = 0;
			FFCEGMEAIBP.FEAOFHKANPP = 0;
		}
		if (progress < 10)
		{
			progress = 10;
		}
		if (show[date] == -2 && callTime > 17)
		{
			callTime = NAEEIFNFBBO.PMEEFNOLAGF(14, 17);
		}
	}

	public static string LAKCOMFCBKL(int BAOKKKGPCHF)
	{
		string text = "";
		if (BAOKKKGPCHF == 1)
		{
			text = "January";
		}
		if (BAOKKKGPCHF == 2)
		{
			text = "February";
		}
		if (BAOKKKGPCHF == 3)
		{
			text = "March";
		}
		if (BAOKKKGPCHF == 4)
		{
			text = "April";
		}
		if (BAOKKKGPCHF == 5)
		{
			text = "May";
		}
		if (BAOKKKGPCHF == 6)
		{
			text = "June";
		}
		if (BAOKKKGPCHF == 7)
		{
			text = "July";
		}
		if (BAOKKKGPCHF == 8)
		{
			text = "August";
		}
		if (BAOKKKGPCHF == 9)
		{
			text = "September";
		}
		if (BAOKKKGPCHF == 10)
		{
			text = "October";
		}
		if (BAOKKKGPCHF == 11)
		{
			text = "November";
		}
		if (BAOKKKGPCHF == 12)
		{
			text = "December";
		}
		return text;
	}

	public static int CLLCHJGBOFO(int CIKMKFAFMEO)
	{
		int num = 0;
		int injuryTime = Characters.c[Characters.star].injuryTime;
		if (NAEEIFNFBBO.CBMHGKFFHJE == 1 && CIKMKFAFMEO <= 48)
		{
			if (show[CIKMKFAFMEO] == -1)
			{
				num = 1;
			}
			if (injuryTime > 0 && CIKMKFAFMEO > date && CIKMKFAFMEO < date + injuryTime)
			{
				num = 1;
			}
		}
		return num;
	}

	public static int CLNPDMEMOCP(int GEPODIHBIAD)
	{
		return GEPODIHBIAD - 4 * (PAFPKEILCDE(GEPODIHBIAD) - 1);
	}

	public static int EFGLFMFLILF(int OOIKJBHDKDK, int KGMIGDOMFII, int FAMIBNALNEH = 0)
	{
		int num = 0;
		for (int num2 = date; num2 >= 1; num2--)
		{
			if (show[num2] > 0 && card[num2] != null)
			{
				int num3 = card[num2].LKGFCGHLFMI(OOIKJBHDKDK, KGMIGDOMFII);
				Debug.Log((object)(num2 + ". Card result for Char" + OOIKJBHDKDK + " vs Char" + KGMIGDOMFII + " = " + num3));
				if (KGMIGDOMFII > 0)
				{
					if ((num3 > 0 && FAMIBNALNEH > 0) || (num3 < 0 && FAMIBNALNEH < 0) || FAMIBNALNEH == 0)
					{
						num = KGMIGDOMFII;
					}
				}
				else
				{
					if (num3 > 0 && FAMIBNALNEH >= 0)
					{
						num = num3;
					}
					if (num3 < 0 && FAMIBNALNEH < 0)
					{
						num = -num3;
					}
				}
			}
			if (num != 0)
			{
				break;
			}
		}
		return num;
	}

	public static int EECNBHBIHGG()
	{
		int num = 0;
		for (int i = date; i <= 48; i++)
		{
			if ((i > date || (i == date && progress <= 10 && (LIPNHOMGGHF.FAKHAFKOBPB != 50 || FFCEGMEAIBP.LOBDMDPMFLK == 0))) && show[i] > 0)
			{
				num = i;
				break;
			}
		}
		return num;
	}

	public static int BECJNLLGJMH(int KCKBBFDBJMN, int NMDHAMNIDNJ, int AMNLDHJLNOH, int DGJAEIBKLJO = 1)
	{
		int num = 0;
		if (NAEEIFNFBBO.CBMHGKFFHJE == 1 && AMNLDHJLNOH < 0)
		{
			AMNLDHJLNOH = BGCPGLHJMPJ();
			if (show[date] > 0 && opponent[date] == 0)
			{
				AMNLDHJLNOH = date;
			}
		}
		if (NAEEIFNFBBO.CBMHGKFFHJE == 1 && AMNLDHJLNOH > 0)
		{
			Debug.Log((object)("Risking match between " + Characters.c[KCKBBFDBJMN].name + " and " + Characters.c[NMDHAMNIDNJ].name + " on date=" + AMNLDHJLNOH));
			if (Characters.c[KCKBBFDBJMN].fed != Characters.c[NMDHAMNIDNJ].fed)
			{
				DGJAEIBKLJO *= 2;
			}
			if (NAEEIFNFBBO.CBMHGKFFHJE == 1 && AMNLDHJLNOH > 0 && KCKBBFDBJMN > 0 && NMDHAMNIDNJ > 0 && NAEEIFNFBBO.PMEEFNOLAGF(0, DGJAEIBKLJO) == 0)
			{
				if (KCKBBFDBJMN == Characters.star)
				{
					opponent[AMNLDHJLNOH] = NMDHAMNIDNJ;
					num = AMNLDHJLNOH;
				}
				if (NMDHAMNIDNJ == Characters.star)
				{
					opponent[AMNLDHJLNOH] = KCKBBFDBJMN;
					num = AMNLDHJLNOH;
				}
				if (num > 0 && Characters.c[opponent[num]].FBIIPBMKAGK() == 4)
				{
					match[num] = 14;
				}
			}
		}
		return num;
	}

	public static int BGCPGLHJMPJ(int GDNHJIIPCKE = 0)
	{
		int num = 0;
		for (int i = date + 1; i <= 48; i++)
		{
			if ((show[i] == GDNHJIIPCKE || (GDNHJIIPCKE == 0 && show[i] >= 1 && show[i] <= 2)) && opponent[i] == 0 && num == 0)
			{
				num = i;
				break;
			}
		}
		return num;
	}

	public static void MGPKKCMAAGE(int CIKMKFAFMEO)
	{
		Debug.Log((object)("Preparing match for date=" + CIKMKFAFMEO + " (" + match[CIKMKFAFMEO] + ")"));
		World.CIEFJFNEEFJ();
		int num = World.arenaCage;
		World.crowdSize = World.HKBDMAKPOML(attendance[CIKMKFAFMEO]);
		FFCEGMEAIBP.JELMGJMKKEK(match[CIKMKFAFMEO]);
		if (matchSize[CIKMKFAFMEO] > 0)
		{
			FFCEGMEAIBP.MHEABFJACNJ(match[CIKMKFAFMEO], matchSize[CIKMKFAFMEO], 1);
		}
		FFCEGMEAIBP.NLPNEAAANMO(gimmick[CIKMKFAFMEO]);
		if (num != 0 && World.arenaCage == 0)
		{
			World.arenaCage = num;
		}
		FFCEGMEAIBP.JHADAFNNIPC(Characters.star, opponent[CIKMKFAFMEO]);
		FFCEGMEAIBP.LOBDMDPMFLK = 1;
		FFCEGMEAIBP.NJPKCMBLMLG = 0;
	}

	public static void GKBNACPMFDB(int GOOKPABIPBC)
	{
		Character character = Characters.c[GOOKPABIPBC];
		hiChar[0] = GOOKPABIPBC;
		hiName[0] = character.name;
		hiFed[0] = character.fed;
		if (hiFed[0] == 0 && character.oldFed > 0)
		{
			hiFed[0] = character.oldFed;
		}
		hiWeeks[0] = character.ICBIMCKOOFL();
		hiWins[0] = OGIFKLFHIAA();
		hiTitles[0] = GOKKDENEBDD();
		hiWealth[0] = bank;
		if (hiWealth[0] < 0)
		{
			hiWealth[0] = 0;
		}
		hiStats[0] = character.FOOLOEEKEAJ();
		hiFriends[0] = character.NIJHIIEIBHI();
		int num = 9999999;
		int num2 = 0;
		for (int i = 1; i <= 10; i++)
		{
			int num3 = hiWeeks[i] + (int)hiWins[i] + hiTitles[i] + (int)hiStats[i] + hiWealth[i] / 100;
			if (num3 < num)
			{
				num2 = i;
				num = num3;
			}
		}
		for (int j = 1; j <= 10; j++)
		{
			if (hiChar[j] == GOOKPABIPBC)
			{
				num2 = j;
			}
		}
		hiEntry = num2;
		if (num2 > 0)
		{
			hiChar[num2] = hiChar[0];
			hiName[num2] = hiName[0];
			hiFed[num2] = hiFed[0];
			hiWeeks[num2] = hiWeeks[0];
			hiWins[num2] = hiWins[0];
			hiTitles[num2] = hiTitles[0];
			hiWealth[num2] = hiWealth[0];
			hiStats[num2] = hiStats[0];
			hiFriends[num2] = hiFriends[0];
		}
		if (character.fed > 0 && character.fed < Characters.no_feds && Characters.fedData[Characters.no_feds].size < 35)
		{
			character.HOIEFGAPONH(Characters.no_feds);
		}
		else
		{
			character.HOIEFGAPONH(0);
		}
		if (NAEEIFNFBBO.CBMHGKFFHJE == 1)
		{
			Characters.wrestler = 0;
		}
		if (NAEEIFNFBBO.CBMHGKFFHJE == 2)
		{
			Characters.booker = 0;
		}
		GLPGLJAJJOP.CIANHEGIANJ = 1;
	}

	public static int GCEAIKDCDMO(int HAAJHJFGODL)
	{
		Character character = Characters.c[Characters.star];
		Character character2 = Characters.c[opponent[HAAJHJFGODL]];
		int num = 2;
		if (NAEEIFNFBBO.PMEEFNOLAGF(0, 6) == 0)
		{
			num = 14;
		}
		int num2 = 16;
		if (HAAJHJFGODL > 0 && (show[HAAJHJFGODL] == 2 || (NAEEIFNFBBO.CBMHGKFFHJE == 1 && character.FCLMBNCBFLE(opponent[HAAJHJFGODL]) < 0)))
		{
			num2 /= 2;
		}
		int num3 = NAEEIFNFBBO.PMEEFNOLAGF(0, num2);
		if (num3 <= 2)
		{
			num = NAEEIFNFBBO.PMEEFNOLAGF(1, FFCEGMEAIBP.LNIJFKCLNBI);
		}
		if (HAAJHJFGODL > 0 && show[HAAJHJFGODL] == 4)
		{
			if (num3 == 3 && character.FBIIPBMKAGK() == 0)
			{
				num = NAEEIFNFBBO.PMEEFNOLAGF(14, 17);
			}
			if (num3 == 4)
			{
				num = NAEEIFNFBBO.PMEEFNOLAGF(3, 5);
			}
		}
		if (fed == 8 || (NAEEIFNFBBO.CBMHGKFFHJE == 1 && character2.fed == 8))
		{
			if (num3 == 5)
			{
				num = NAEEIFNFBBO.PMEEFNOLAGF(6, 10);
			}
			if (NAEEIFNFBBO.PMEEFNOLAGF(0, 1) == 0)
			{
				num = 11;
			}
		}
		if (fed == 10 && show[HAAJHJFGODL] <= 2 && NAEEIFNFBBO.PMEEFNOLAGF(0, 1) == 0)
		{
			num = NAEEIFNFBBO.CFPJBJFFJFH(1, 8);
		}
		if (NAEEIFNFBBO.CBMHGKFFHJE == 1 && show[HAAJHJFGODL] == 2)
		{
			if ((fed == 2 || fed == 7 || NAEEIFNFBBO.PMEEFNOLAGF(0, 1) == 0) && PAFPKEILCDE(HAAJHJFGODL) == 1)
			{
				num = 20;
			}
			if ((fed == 2 || fed == 7 || NAEEIFNFBBO.PMEEFNOLAGF(0, 1) == 0) && PAFPKEILCDE(HAAJHJFGODL) == 11)
			{
				num = 15;
			}
		}
		if (num == 9 && NAEEIFNFBBO.AMAMBNMABPE < 3)
		{
			num = 8;
		}
		if (num == 23 && Characters.fed == Characters.school)
		{
			num = 19;
		}
		if (NAEEIFNFBBO.CBMHGKFFHJE == 1 && (character.FBIIPBMKAGK() > 0 || character2.FBIIPBMKAGK() > 0) && num >= 19 && num <= 22)
		{
			num = 2;
		}
		if (show[HAAJHJFGODL] == 2 && num < 2 && fed != Characters.no_feds)
		{
			num = 2;
		}
		if (HAAJHJFGODL > 0 && NAEEIFNFBBO.CBMHGKFFHJE == 1 && character.relationship[2] > 0 && opponent[HAAJHJFGODL] != character.relationship[2] && character.fed != 8 && (NAEEIFNFBBO.PMEEFNOLAGF(0, 1) == 0 || (character.FBIIPBMKAGK() == 4 && NAEEIFNFBBO.PMEEFNOLAGF(0, 2) > 0)))
		{
			num2 = 2;
			if (character.FBIIPBMKAGK() > 0 && character.FBIIPBMKAGK(4) == 0)
			{
				num2 *= 4;
			}
			if ((num == 2 && NAEEIFNFBBO.PMEEFNOLAGF(2, num2) == 2) || NAEEIFNFBBO.PMEEFNOLAGF(0, num2) == 0)
			{
				num = 14;
			}
			if (num == 18 || NAEEIFNFBBO.PMEEFNOLAGF(0, num2 * 2) == 0)
			{
				num = NAEEIFNFBBO.PMEEFNOLAGF(15, 17);
			}
		}
		Debug.Log((object)("Assigning match preset = " + num));
		return num;
	}

	public static int FEEFCAJHAII()
	{
		int num = 0;
		int num2 = 0;
		for (int i = 1; i <= Characters.school; i++)
		{
			if (trophies[i, 1] > 0 || trophies[i, 2] > 0 || trophies[i, 3] > 0 || trophies[i, 4] > 0)
			{
				num2++;
			}
		}
		if (num2 >= 9 || MLKIHFDCAEE() >= 35)
		{
			num++;
		}
		if (BNMKOFKMJBI(2) >= 8)
		{
			num += 2;
		}
		return num;
	}

	public static int ONJFIGLNJJF()
	{
		int num = 0;
		for (int i = 1; i <= Characters.no_chars; i++)
		{
			if (charUnlock[i] == 0 && Characters.c[i].fed > 0)
			{
				num++;
			}
		}
		return num;
	}

	public static int MLKIHFDCAEE()
	{
		int num = 0;
		for (int i = 1; i <= Characters.school; i++)
		{
			for (int j = 1; j <= 4; j++)
			{
				if (trophies[i, j] > 0)
				{
					num++;
				}
			}
		}
		return num;
	}

	public static int NNDBKGPNCGE(int KGMIGDOMFII = 0)
	{
		int num = 0;
		for (int i = 1; i < date; i++)
		{
			if (((KGMIGDOMFII > 0 && opponent[i] == KGMIGDOMFII) || (KGMIGDOMFII == 0 && opponent[i] != 0)) && show[i] > 0 && match[i] != 1 && result[i] != 0)
			{
				num = result[i];
			}
		}
		return num;
	}

	public static void EFEKPILIHHJ(int KJELLNJFNGO)
	{
		show[KJELLNJFNGO] = 0;
		result[KJELLNJFNGO] = 0;
		opponent[KJELLNJFNGO] = 0;
		matchSize[KJELLNJFNGO] = 0;
		match[KJELLNJFNGO] = 0;
		gimmick[KJELLNJFNGO] = 0;
		promo[KJELLNJFNGO] = 0;
		promoVariable[KJELLNJFNGO] = 0;
		territory[KJELLNJFNGO] = 0;
		attendance[KJELLNJFNGO] = -1;
		profit[KJELLNJFNGO] = 0;
		rating[KJELLNJFNGO] = 0;
		card[KJELLNJFNGO] = null;
	}

	public static string NDJENMEHCOE(int CIKMKFAFMEO, int KICKODIFBGG)
	{
		string text = "No Show";
		if (show[CIKMKFAFMEO] == -2)
		{
			text = "Court Case";
		}
		if (show[CIKMKFAFMEO] == -1)
		{
			text = "Injured";
		}
		if (show[CIKMKFAFMEO] == 1)
		{
			text = "TV Taping";
			if (KICKODIFBGG == Characters.school)
			{
				text = "Training Session";
			}
			if (KICKODIFBGG == Characters.no_feds)
			{
				text = "TV Spot";
			}
		}
		if (show[CIKMKFAFMEO] == 2)
		{
			text = "Pay-Per-View";
			if (KICKODIFBGG == Characters.school)
			{
				text = "Public Show";
			}
			if (KICKODIFBGG == Characters.no_feds)
			{
				text = "Movie Shoot";
			}
		}
		if (show[CIKMKFAFMEO] == 3)
		{
			text = "Tournament";
		}
		if (show[CIKMKFAFMEO] == 4)
		{
			text = "Inter-Promotional Contest";
		}
		if (show[CIKMKFAFMEO] == 5)
		{
			text = "Charity Event";
		}
		if (show[CIKMKFAFMEO] == 6)
		{
			text = "Memorial";
			if (CIKMKFAFMEO >= date)
			{
				int num = Characters.fedData[0].roster[Characters.fedData[0].size];
				if (num > 0)
				{
					text = Characters.c[num].name + " Memorial";
				}
			}
		}
		return text;
	}

	public static void IPOKBJBFJAG()
	{
		if (NAEEIFNFBBO.CBMHGKFFHJE == 1)
		{
			Characters.star = Characters.wrestler;
		}
		if (NAEEIFNFBBO.CBMHGKFFHJE == 2)
		{
			Characters.star = Characters.booker;
		}
		Character character = Characters.c[Characters.star];
		if (NAEEIFNFBBO.CBMHGKFFHJE == 1)
		{
			if (NAEEIFNFBBO.GGKDOJFJLDA > 0)
			{
				if (character.fed == 0)
				{
					character.HOIEFGAPONH(Characters.school);
				}
			}
			else if (character.fed != Characters.school)
			{
				character.HOIEFGAPONH(Characters.school);
			}
			matches = new int[11];
			wins = new int[11];
			titles = new int[11, 5];
			if (NAEEIFNFBBO.GGKDOJFJLDA > 0)
			{
				for (int i = 1; i <= 4; i++)
				{
					if (character.FBIIPBMKAGK(i) > 0 && titles[character.fed, i] < 1)
					{
						titles[character.fed, i] = 1;
					}
				}
			}
		}
		if (NAEEIFNFBBO.CBMHGKFFHJE == 2)
		{
			if (character.fed == 0 || character.fed > Characters.school)
			{
				character.HOIEFGAPONH(1);
			}
			character.salary = character.BKKEKEGBAGJ();
			character.contract = 0;
			character.clause = 0;
		}
		Characters.fed = character.fed;
		fed = character.fed;
		character.role = NAEEIFNFBBO.CBMHGKFFHJE;
		character.absent = 0;
		if (NAEEIFNFBBO.CBMHGKFFHJE == 1 && character.id == Characters.fedData[character.fed].booker)
		{
			int gOOKPABIPBC = Characters.fedData[character.fed].NCNHMBFKKPK(0);
			Characters.fedData[character.fed].EGIGCIPNDCJ(0, gOOKPABIPBC);
			character.GPKKLIIIENE();
		}
		if (NAEEIFNFBBO.CBMHGKFFHJE == 2)
		{
			if (character.id != Characters.fedData[character.fed].booker)
			{
				Characters.fedData[character.fed].owner = Characters.fedData[character.fed].booker;
				Characters.c[Characters.fedData[character.fed].owner].HOIEFGAPONH(Characters.no_feds);
				Characters.fedData[character.fed].EGIGCIPNDCJ(0, character.id);
			}
			if (Characters.c[Characters.fedData[character.fed].owner].fed == character.fed || Characters.fedData[character.fed].owner == Characters.fedData[character.fed].booker)
			{
				Characters.fedData[character.fed].owner = Characters.fedData[Characters.no_feds].booker;
				if (Characters.fedData[character.fed].owner == 0)
				{
					Characters.fedData[character.fed].owner = Characters.fedData[Characters.no_feds].LNODBEMGJCD();
				}
			}
			Debug.Log((object)("Starting booking career with owner = " + Characters.c[Characters.fedData[character.fed].owner].name));
		}
		if (NAEEIFNFBBO.GGKDOJFJLDA == 0)
		{
			character.relationship = new int[7];
		}
		if (NAEEIFNFBBO.CBMHGKFFHJE == 1 && NAEEIFNFBBO.GGKDOJFJLDA == 0)
		{
			character.stat[1] = 55f;
			character.stat[6] = 75f;
			if (character.age >= 40)
			{
				character.age = NAEEIFNFBBO.PMEEFNOLAGF(30, 38);
			}
			for (int j = 1; j <= 4; j++)
			{
				if (character.FBIIPBMKAGK(j) > 0)
				{
					int gOOKPABIPBC2 = Characters.fedData[character.fed].NCNHMBFKKPK(j);
					int aJBBDOOCFDG = 0;
					if (j == 4)
					{
						aJBBDOOCFDG = character.OOGMADLJNFA(-1);
					}
					Characters.fedData[character.fed].EGIGCIPNDCJ(j, gOOKPABIPBC2, aJBBDOOCFDG);
				}
			}
		}
		character.health = 100f;
		character.injury = 0;
		character.injuryTime = 0;
		character.spirit = 50f;
		for (int k = 1; k <= 16; k++)
		{
			character.scar[k] = 0;
		}
		if (NAEEIFNFBBO.CBMHGKFFHJE == 1)
		{
			bank = 5000;
			if (NAEEIFNFBBO.EALPMJIAPLA >= 3)
			{
				bank = 4000;
			}
			if (NAEEIFNFBBO.EALPMJIAPLA >= 4)
			{
				bank = 3000;
			}
			if (NAEEIFNFBBO.EALPMJIAPLA >= 5)
			{
				bank = 2000;
			}
			if (character.fed < Characters.school && character.salary > 0 && bank < character.salary * (6 - NAEEIFNFBBO.EALPMJIAPLA))
			{
				bank = character.salary * (6 - NAEEIFNFBBO.EALPMJIAPLA);
			}
			showBank = bank;
			bankMilestone = bank;
		}
		else
		{
			bankMilestone = 0;
		}
		if ((NAEEIFNFBBO.CBMHGKFFHJE == 1 && Characters.booker == 0) || (NAEEIFNFBBO.CBMHGKFFHJE == 2 && Characters.wrestler == 0))
		{
			HEPPCLJCKHM();
			if (NAEEIFNFBBO.FOJJELIEGBM != 0)
			{
				year = NAEEIFNFBBO.FOJJELIEGBM;
			}
		}
		if (NAEEIFNFBBO.CBMHGKFFHJE == 1)
		{
			hours = DateTime.Now.Hour;
			if (hours < 12)
			{
				hours = 12;
			}
			if (hours > 19)
			{
				hours = 19;
			}
			minutes = DateTime.Now.Minute;
			seconds = 0;
			callTime = hours + 3;
		}
		World.HBCDFHLINJE();
		NNNGBPGMGFI();
		if (resetRequest == NAEEIFNFBBO.CBMHGKFFHJE)
		{
			resetRequest = 0;
		}
		for (int l = 1; l < date; l++)
		{
			show[l] = 0;
		}
		if (NAEEIFNFBBO.CBMHGKFFHJE > 0)
		{
			if (show[date] < 1)
			{
				show[date] = 1;
			}
			if (NAEEIFNFBBO.CBMHGKFFHJE == 1)
			{
				match[date] = 2;
				gimmick[date] = 0;
				matchSize[date] = 2;
				if (character.fed == Characters.no_feds)
				{
					match[date] = 1;
					gimmick[date] = 34;
					character.contract = NAEEIFNFBBO.PMEEFNOLAGF(4, 12);
				}
			}
		}
		if (NAEEIFNFBBO.CBMHGKFFHJE == 1)
		{
			progress = 9;
		}
		else
		{
			progress = 10;
		}
		mission = 0;
		incident = 0;
		if ((NAEEIFNFBBO.CBMHGKFFHJE == 1 && Characters.booker == 0) || (NAEEIFNFBBO.CBMHGKFFHJE == 2 && Characters.wrestler == 0))
		{
			Characters.HOHOENJOBGL();
		}
		if (NAEEIFNFBBO.EPNLHPHFEOB >= 0)
		{
			HAPFAOIMGOL.HGNCHEPMLMI();
			Characters.IBPHHBIPICL();
			character.IBPHHBIPICL(2, 0f, 40f, 180f);
			character.anim = 0;
		}
		for (int m = 1; m <= Characters.no_chars; m++)
		{
			character = Characters.c[m];
			character.IHKBFBKBGIB();
			character.DHJJAFGEJML();
			character.dead = 0;
			character.spirit = 50f;
			for (int n = 1; n <= 16; n++)
			{
				if (character.scar[n] > 0)
				{
					character.scar[n] = 0;
				}
			}
			if (NAEEIFNFBBO.GGKDOJFJLDA == 0)
			{
				for (int num = 1; num <= 6; num++)
				{
					if (character.relationship[num] == Characters.star)
					{
						character.relationship[num] = 0;
					}
				}
			}
			character.HFGNBFPAALM();
			if (NAEEIFNFBBO.CBMHGKFFHJE == 1)
			{
				character.promo = 0;
				character.anim = 0;
			}
			if (character.experience == null || m == Characters.star)
			{
				character.experience = new int[11];
			}
			if (character.experience[character.fed] < 1)
			{
				character.experience[character.fed] = 1;
			}
			character.agreement = 0;
			character.negotiated = 0;
			if (NAEEIFNFBBO.CBMHGKFFHJE == 2 && character.fed != Characters.school && m != Characters.wrestler && m != Characters.booker)
			{
				character.contract = NAEEIFNFBBO.PMEEFNOLAGF(1, 48);
			}
			if (NAEEIFNFBBO.CBMHGKFFHJE == 2)
			{
				character.worked = 0;
			}
		}
		Characters.CPOIANBPKOO();
		for (int num2 = 1; num2 <= Characters.no_feds; num2++)
		{
			Characters.fedData[num2].oldRating = Characters.fedData[num2].rating;
			Characters.fedData[num2].oldRank = Characters.fedData[num2].rank;
		}
		if (NAEEIFNFBBO.CBMHGKFFHJE == 2)
		{
			Atlas.PIMGMPBCODM(NAEEIFNFBBO.LABMINFKHJG, NAEEIFNFBBO.LABMINFKHJG);
			bestAttendance = Atlas.NMCMEPPCPBA(fed);
			worstAttendance = 0;
			bestRating = 3000;
			worstRating = 3000;
			territory[date] = Atlas.IEAIDIKOFGA(Characters.fed);
			Atlas.launchFoc = territory[date];
			FFCEGMEAIBP.JELMGJMKKEK(2);
			FFCEGMEAIBP.NLPNEAAANMO(0);
			World.NIKGKKEJCFL(fed, date);
			HAPFAOIMGOL.CCFGHKNBOEL = HAPFAOIMGOL.KFKFKMMEFFG(World.location);
			Characters.foc = Characters.fedData[Characters.fed].GJOGCKNBPIM();
			FFCEGMEAIBP.JHADAFNNIPC(Characters.foc);
		}
		GLPGLJAJJOP.CIANHEGIANJ = 1;
	}

	public static void IEBJOHGILNF()
	{
		date++;
		if (date > 48)
		{
			date = 1;
			year++;
			years++;
			NNNGBPGMGFI();
			if (NAEEIFNFBBO.CBMHGKFFHJE == 1)
			{
				resetRequest = 2;
			}
			if (NAEEIFNFBBO.CBMHGKFFHJE == 2)
			{
				resetRequest = 1;
			}
			if (mission > 0)
			{
				mission = 0;
			}
		}
		if (NAEEIFNFBBO.CBMHGKFFHJE == 1 && NAEEIFNFBBO.EPNLHPHFEOB >= 0)
		{
			sleepHours = 1;
			sleepQuality = 0.6f;
			Character character = Characters.c[Characters.star];
			if (character.platform != 0)
			{
				sleepQuality = 0.7f;
			}
			if (character.platform > 0 && (HAPFAOIMGOL.LOHDDEFHOIF[character.platform].type == 12 || HAPFAOIMGOL.LOHDDEFHOIF[character.platform].type == 33))
			{
				sleepQuality = 0.9f;
			}
			if (NAEEIFNFBBO.EPNLHPHFEOB == 0)
			{
				sleepQuality = 0.8f;
			}
			World.PANFNBJABEK(1);
			Characters.IBPHHBIPICL();
			Debug.Log((object)("Advancing date at hours=" + hours + " callTime=" + callTime));
			if (hours < 6 || hours > callTime + 1)
			{
				while ((hours < 8 || hours > callTime + 1) && sleepHours < 10)
				{
					hours++;
					sleepHours++;
					if (hours >= 24)
					{
						hours = 0;
					}
					character.health += character.stat[5] / 10f * sleepQuality;
					character.spirit = Mathf.Lerp(character.spirit, 15f + character.stat[6] / 2f, 0.1f);
					Debug.Log((object)("Counting " + sleepHours + " hours of sleep at quality=" + sleepQuality + " health=" + character.health));
				}
				if (Random.Range(0.5f, 0.8f) > sleepQuality)
				{
					NEGAFEHECNL.PCMJIACMFFN(56, 0, fed, 2);
				}
				if (sleepHours < 6 && NAEEIFNFBBO.PMEEFNOLAGF(-6, sleepHours) < 0)
				{
					NEGAFEHECNL.PCMJIACMFFN(57, 0, fed, 2);
				}
				NAEEIFNFBBO.EPNLHPHFEOB = 1;
			}
		}
		callTime = NAEEIFNFBBO.PMEEFNOLAGF(18, 22);
		hours = 12;
		minutes = 0;
		seconds = 0;
		progress = 0;
		incident = 0;
		FFCEGMEAIBP.LAJPKLHLDDJ = 0;
		FFCEGMEAIBP.HNOLAHDEFDK = 0;
		FFCEGMEAIBP.CFOHECFGOJG = 1;
		World.HBCDFHLINJE();
	}

	public static int CMCNBOCGINF(int OOIKJBHDKDK, int KLIPLKFPCEN = 0)
	{
		int num = 0;
		for (int i = 1; i <= 48; i++)
		{
			if ((KLIPLKFPCEN == 0 || (KLIPLKFPCEN < 0 && i < date) || (KLIPLKFPCEN > 0 && i > date && num == 0)) && show[i] > 0 && opponent[i] == OOIKJBHDKDK)
			{
				num = i;
			}
		}
		return num;
	}

	public static void LHKMDFAOBFF()
	{
		for (int i = 1; i <= 10; i++)
		{
			hiChar[i] = NAEEIFNFBBO.PMEEFNOLAGF(1, Characters.no_chars);
			hiName[i] = Characters.c[hiChar[i]].name;
			hiFed[i] = Characters.c[hiChar[i]].fed;
			hiWeeks[i] = i;
			hiWins[i] = i * 5;
			hiTitles[i] = i;
			hiWealth[i] = i * 1000;
			hiStats[i] = i * 5;
			hiFriends[i] = i;
		}
	}

	public static int CMEIIIINMGJ(int EOBPKDNIKIL = 0)
	{
		int num = 0;
		if (EOBPKDNIKIL >= date && show[EOBPKDNIKIL] > 0 && opponent[EOBPKDNIKIL] == 0)
		{
			num = EOBPKDNIKIL;
		}
		if (num == 0)
		{
			num = BGCPGLHJMPJ(2);
		}
		if (num == 0 || num > date + 4)
		{
			num = BGCPGLHJMPJ();
		}
		if (num == 0)
		{
			num = date;
		}
		return num;
	}

	public static float OGIFKLFHIAA(int MIKJECJFADB = 0)
	{
		float num = 0f;
		float num2 = 0f;
		if (MIKJECJFADB >= 1 && MIKJECJFADB <= Characters.no_feds)
		{
			num += (float)matches[MIKJECJFADB];
			num2 += (float)wins[MIKJECJFADB];
		}
		else
		{
			for (int i = 1; i <= Characters.no_feds; i++)
			{
				num += (float)matches[i];
				num2 += (float)wins[i];
			}
		}
		if (num > 0f)
		{
			return num2 / num * 100f;
		}
		return 0f;
	}

	public static void NNNGBPGMGFI(int EDLDEKPGBCO = 0)
	{
		for (int i = EDLDEKPGBCO; i <= 48; i++)
		{
			EFEKPILIHHJ(i);
			if (CLNPDMEMOCP(i) == 4)
			{
				show[i] = 2;
			}
			else
			{
				show[i] = 1;
			}
			if (NAEEIFNFBBO.PMEEFNOLAGF(0, 8) == 0)
			{
				show[i] = 0;
			}
		}
		if (NAEEIFNFBBO.CBMHGKFFHJE == 2)
		{
			bestRating = 3000;
			worstRating = 3000;
		}
		FFCEGMEAIBP.LAJPKLHLDDJ = 0;
		FFCEGMEAIBP.HNOLAHDEFDK = 0;
	}

	public static int CNIKHBAGKFC(int MIKJECJFADB = 0)
	{
		int num = 0;
		if (MIKJECJFADB >= 1 && MIKJECJFADB <= Characters.no_feds)
		{
			num += matches[MIKJECJFADB];
		}
		else
		{
			for (int i = 1; i <= Characters.no_feds; i++)
			{
				num += matches[i];
			}
		}
		return num;
	}

	public static void HEPPCLJCKHM()
	{
		int day = DateTime.Now.Day;
		int fMKCNPHBDME = 1;
		if (day > 7)
		{
			fMKCNPHBDME = 2;
		}
		if (day > 14)
		{
			fMKCNPHBDME = 3;
		}
		if (day > 21)
		{
			fMKCNPHBDME = 4;
		}
		date = ICNGJHENMEN(DateTime.Now.Month, fMKCNPHBDME);
		year = DateTime.Now.Year;
		years = 0;
		hours = DateTime.Now.Hour;
		minutes = DateTime.Now.Minute;
		seconds = 0;
	}

	public static void MBGDIFJMIHA(int DCODOPDDJOA)
	{
		show[DCODOPDDJOA] = 4;
		card[DCODOPDDJOA] = new Card();
		card[DCODOPDDJOA].PIMGMPBCODM(DCODOPDDJOA);
		card[DCODOPDDJOA].MBGDIFJMIHA(rivalFed);
		World.NIKGKKEJCFL(rivalFed, date);
		for (int i = 1; i <= Characters.fedData[rivalFed].size; i++)
		{
			Character character = Characters.c[Characters.fedData[rivalFed].roster[i]];
			if (character.id != Characters.fedData[rivalFed].booker)
			{
				character.health = (character.health + 100f) / 2f;
			}
		}
	}

	public static int ICNGJHENMEN(int BAOKKKGPCHF, int FMKCNPHBDME)
	{
		return (BAOKKKGPCHF - 1) * 4 + FMKCNPHBDME;
	}

	public static int PAFPKEILCDE(int GEPODIHBIAD)
	{
		int num = 1;
		while (GEPODIHBIAD > 0)
		{
			GEPODIHBIAD -= 4;
			if (GEPODIHBIAD > 0)
			{
				num++;
			}
		}
		return num;
	}
}

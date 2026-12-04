using UnityEngine;

public static class IMNHOCBFGHJ
{
	public static int ODOAPLMOJPD;

	public static int FCOBPNCBOLP;

	public static BFBKLJHKKGE[] OLMOLOOOIJM;

	public static int OJECIALOFCF;

	public static float GLJALDBGMKL;

	public static void PBOFPNBOONL()
	{
		Debug.Log("Finding weekly news");
		FFCEGMEAIBP.LOBDMDPMFLK = 0;
		Progress.progress = 1;
		FCOBPNCBOLP = 0;
		ODOAPLMOJPD = 1;
		OJECIALOFCF = -1;
		GLJALDBGMKL = -10f;
		OLMOLOOOIJM = new BFBKLJHKKGE[FCOBPNCBOLP + 1];
		if (NAEEIFNFBBO.CBMHGKFFHJE == 2)
		{
			Characters.star = Characters.booker;
		}
		else
		{
			Characters.star = Characters.wrestler;
		}
		Progress.fed = Characters.c[Characters.star].fed;
		Characters.PKFMPDIHKIA();
		for (int i = 1; i <= Characters.no_feds; i++)
		{
			Roster roster = Characters.fedData[i];
			if (roster.size < Characters.fedLimit && (i != Progress.fed || NAEEIFNFBBO.CBMHGKFFHJE != 2))
			{
				int num = ((i != Characters.school) ? 2000 : 200);
				if (roster.size >= 35)
				{
					num *= 5;
				}
				if (Characters.c[199].fed == 0 && Progress.charUnlock[199] == 0)
				{
					num /= 2;
				}
				if (Characters.c[232].fed == 0 && Progress.charUnlock[232] == 0)
				{
					num /= 2;
				}
				if (NAEEIFNFBBO.PMEEFNOLAGF(-num, Characters.fedData[0].size) > 0)
				{
					KGCDOLKIFDE(-i, 27);
				}
			}
		}
		Characters.CPOIANBPKOO();
		int num3;
		for (int j = 1; j <= Characters.no_feds; j++)
		{
			Roster roster2 = Characters.fedData[j];
			if (roster2.size > 0 && (roster2.booker != Characters.booker || Characters.booker == 0) && (roster2.booker == 0 || Characters.c[roster2.booker].fed != j || roster2.booker == Characters.wrestler || NAEEIFNFBBO.PMEEFNOLAGF(0, 500) == 0))
			{
				KGCDOLKIFDE(-j, 200);
			}
			if (Characters.booker > 0 && j == Characters.c[Characters.booker].fed)
			{
				if (NAEEIFNFBBO.CBMHGKFFHJE == 2 && (roster2.owner == 0 || Characters.c[roster2.owner].fed == 0 || NAEEIFNFBBO.PMEEFNOLAGF(0, 100) == 0))
				{
					KGCDOLKIFDE(-j, 235);
				}
			}
			else
			{
				roster2.owner = roster2.booker;
			}
			Character character;
			if (j >= 1 && j <= Characters.school && roster2.size > 0)
			{
				int num2 = 5;
				if (j == 8)
				{
					num2 = 3;
				}
				for (int k = 1; k <= num2; k++)
				{
					roster2.champ[k, 0] = roster2.champ[k, 1];
					character = Characters.c[roster2.champ[k, 1]];
					if (character.id > 0 && character.fed != j && character.fed > 0 && character.fed <= Characters.school && j < Characters.school && k <= 3 && (character.id == Characters.star || j == Progress.fed || character.fed == Progress.fed || Random.Range(0f, character.stat[1]) > 50f) && (roster2.ENILFPLDMFM() > 1 || k != 3))
					{
						KGCDOLKIFDE(-j, 203, k);
					}
					if (NAEEIFNFBBO.CBMHGKFFHJE == 2 && j == Progress.fed)
					{
						if (roster2.champ[k, 1] == 0 || character.fed != j)
						{
							KGCDOLKIFDE(-j, 232, k);
						}
					}
					else if ((roster2.size >= 4 || k <= 3) && (roster2.ENILFPLDMFM() > 1 || k != 3))
					{
						if (roster2.champ[k, 1] == 0 || character.fed != j)
						{
							KGCDOLKIFDE(-j, 201, k);
						}
						if (character.id > 0 && character.fed == j && roster2.size > 1)
						{
							if (character.injuryTime > 4 || character.absent > 4)
							{
								KGCDOLKIFDE(character.id, 14, k);
								KGCDOLKIFDE(-j, 201, k);
							}
							else if (k < 5 && NAEEIFNFBBO.PMEEFNOLAGF(0, 48) == 0 && character.id != Characters.star)
							{
								KGCDOLKIFDE(-j, 202, k);
							}
						}
					}
					if (character.id > 0 && character.fed == j && k == 3 && character.BENEBMIOFBD(k) == 0 && roster2.ENILFPLDMFM() > 1)
					{
						KGCDOLKIFDE(character.id, 15, k);
						if (NAEEIFNFBBO.CBMHGKFFHJE == 1 || j != Progress.fed)
						{
							KGCDOLKIFDE(-j, 201, k);
						}
					}
				}
			}
			character = Characters.c[Characters.star];
			if (NAEEIFNFBBO.CBMHGKFFHJE == 1 && character.fed == Characters.school && j != Characters.school && character.injury == 0 && roster2.size > 0)
			{
				num3 = Progress.date + NAEEIFNFBBO.PMEEFNOLAGF(1, 4);
				if (num3 <= 48 && Progress.show[num3] > 0 && Progress.opponent[num3] == 0 && NAEEIFNFBBO.PMEEFNOLAGF(0, 240) == 0)
				{
					if (character.gender == 0 && roster2.champ[1, 1] > 0 && Characters.c[roster2.champ[1, 1]].fed > 0)
					{
						KGCDOLKIFDE(roster2.champ[1, 1], 229, num3);
					}
					if (character.gender == 1 && roster2.champ[3, 1] > 0 && Characters.c[roster2.champ[3, 1]].fed > 0)
					{
						KGCDOLKIFDE(roster2.champ[3, 1], 229, num3);
					}
				}
			}
			if (NAEEIFNFBBO.CBMHGKFFHJE == 1 || (NAEEIFNFBBO.CBMHGKFFHJE == 2 && j != Progress.fed))
			{
				int num = roster2.size;
				if (roster2.size < 10)
				{
					num = 0;
				}
				if (j == Characters.no_feds)
				{
					num *= 5;
				}
				if (roster2.size >= 35)
				{
					num *= 10;
				}
				if (NAEEIFNFBBO.PMEEFNOLAGF(0, num) == 0 && j != Characters.school && roster2.size < Characters.fedLimit)
				{
					KGCDOLKIFDE(-j, 26);
				}
			}
			if (j > 0 && j < Characters.school && roster2.booker > 0)
			{
				if (Random.Range(-1000f, 99f) > roster2.rating)
				{
					KGCDOLKIFDE(-j, 225);
				}
				if (Random.Range(-2000f, roster2.rating) > 70f)
				{
					KGCDOLKIFDE(-j, 226);
				}
				if (roster2.champ[1, 1] > 0)
				{
					character = Characters.c[roster2.champ[1, 1]];
					int num = -500;
					if (NAEEIFNFBBO.CBMHGKFFHJE == 1 && j == Progress.fed)
					{
						num = -100;
					}
					if (NAEEIFNFBBO.CBMHGKFFHJE == 1 && character.id == Characters.star)
					{
						num = 0;
					}
					if (NAEEIFNFBBO.CBMHGKFFHJE == 2 && j == Progress.fed)
					{
						num = 0;
					}
					if (Random.Range(num, character.stat[1]) > roster2.rating)
					{
						KGCDOLKIFDE(character.id, 227);
					}
					if (Random.Range((float)num * 2f, roster2.rating) > character.stat[1])
					{
						KGCDOLKIFDE(character.id, 228);
					}
				}
				num3 = NAEEIFNFBBO.PMEEFNOLAGF(0, 800);
				if (num3 <= 3)
				{
					Characters.MKFNIFJNLEK(1, j, 1);
					KGCDOLKIFDE(LIPNHOMGGHF.JJKLBHGFJNF[1], 247);
				}
				if (num3 == 4)
				{
					KGCDOLKIFDE(-j, 248);
				}
				if (num3 == 5)
				{
					KGCDOLKIFDE(-j, 249);
				}
				if (NAEEIFNFBBO.CBMHGKFFHJE == 2)
				{
					int num4 = Atlas.BHBLNLBAHFM(j);
					int num5 = Atlas.IEAIDIKOFGA(j);
					int num6 = Atlas.IEAIDIKOFGA(0, num5);
					Debug.Log(roster2.name + " travelling from " + Atlas.name[num5] + " to " + Atlas.name[num6] + " connected=" + Atlas.JNALJGECOMJ(num5, num6) + " territories=" + num4);
					if (num4 > 0 && num5 > 0 && num6 > 0 && Atlas.JNALJGECOMJ(num5, num6) > 0 && Atlas.owner[num6] != j && j != Progress.fed)
					{
						int num7 = World.KJJJAHKNCOH(j);
						Roster roster3 = Characters.fedData[Atlas.owner[num6]];
						int num8 = 2;
						if (roster3.rating < roster2.rating)
						{
							num8 *= 2;
						}
						if (Atlas.BHBLNLBAHFM(roster3.id) < num4)
						{
							num8 *= 2;
						}
						Debug.Log(roster2.name + " challenging " + roster3.name + " in " + Atlas.name[num6] + " with " + num7 + " Vs " + Atlas.fans[num6]);
						if (NAEEIFNFBBO.PMEEFNOLAGF(num7 / num8, num7) > Atlas.fans[num6] && NAEEIFNFBBO.PMEEFNOLAGF(1, num4) <= 4 && Atlas.BHBLNLBAHFM(Atlas.owner[num6]) > 1)
						{
							Atlas.fans[num6] = num7;
							Atlas.oldOwner[num6] = Atlas.owner[num6];
							Atlas.owner[num6] = j;
							KGCDOLKIFDE(-j, 240, num6);
						}
					}
					if (NAEEIFNFBBO.PMEEFNOLAGF(0, num4 * 8) == 0 && num4 < Atlas.no_territories)
					{
						do
						{
							num6 = NAEEIFNFBBO.PMEEFNOLAGF(1, Atlas.no_territories);
						}
						while (Atlas.owner[num6] == j);
						KGCDOLKIFDE(-j, 241, num6);
					}
					if (num5 > 0 && Atlas.owner[num5] == j && NAEEIFNFBBO.PMEEFNOLAGF(0, 32) == 0)
					{
						KGCDOLKIFDE(-j, 242, num5);
					}
					if (j == Progress.fed && Progress.date > 1 && Progress.attendance[Progress.date - 1] > 0)
					{
						if (Progress.bestAttendance > 0 && Progress.attendance[Progress.date - 1] > Progress.bestAttendance)
						{
							Progress.bestAttendance = Progress.attendance[Progress.date - 1];
							KGCDOLKIFDE(-Progress.fed, 245, Progress.date - 1);
						}
						if (Progress.worstAttendance > 0 && Progress.attendance[Progress.date - 1] < Progress.worstAttendance)
						{
							Progress.worstAttendance = Progress.attendance[Progress.date - 1];
							KGCDOLKIFDE(-Progress.fed, 244, Progress.date - 1);
						}
						if (Progress.bestAttendance == 0)
						{
							Progress.bestAttendance = Progress.attendance[Progress.date - 1];
						}
						if (Progress.worstAttendance == 0)
						{
							Progress.worstAttendance = Progress.attendance[Progress.date - 1];
						}
					}
				}
				Character character2 = Characters.c[Characters.star];
				if (NAEEIFNFBBO.CBMHGKFFHJE == 1 && j == Progress.fed && j != Characters.school && character2.FCLMBNCBFLE(roster2.booker) < 0 && character2.contract > 2 && NEGAFEHECNL.ICKAKILAKBB(Progress.date + 1, -819, roster2.booker, 0, 10) > 0)
				{
					KGCDOLKIFDE(roster2.booker, 819, Characters.star);
				}
				if (NAEEIFNFBBO.CBMHGKFFHJE == 2 && j == Progress.fed)
				{
					int num9 = Progress.territory[Progress.date - 1];
					if (Progress.date > 1 && Progress.show[Progress.date - 1] > 0 && Progress.show[Progress.date - 1] < 5 && Atlas.like[num9] == 32 && Atlas.dislike[num9] == 7)
					{
						KGCDOLKIFDE(-j, 246, num9);
					}
					if (Progress.date > 1 && Progress.show[Progress.date - 1] > 0 && Progress.card[Progress.date - 1] != null)
					{
						int num10 = Progress.card[Progress.date - 1].LPDAGHDFFOF();
						int rating = Progress.card[Progress.date - 1].segment[num10].rating;
						if ((float)NAEEIFNFBBO.PMEEFNOLAGF(0, rating) > roster2.rating * roster2.rating / 1.75f)
						{
							KGCDOLKIFDE(-j, 409, num10);
						}
					}
					if (roster2.bank >= 1000000 && Progress.bankMilestone < 1000000)
					{
						KGCDOLKIFDE(-j, 414);
					}
					num3 = Progress.date + NAEEIFNFBBO.PMEEFNOLAGF(1, 4);
					if (num3 <= 48 && Progress.show[num3] <= 2 && NAEEIFNFBBO.PMEEFNOLAGF(0, 24) == 0)
					{
						KGCDOLKIFDE(-j, 222, num3);
					}
				}
			}
			for (int l = 1; l <= roster2.size; l++)
			{
				character = Characters.c[roster2.roster[l]];
				if (character.dead > 0 && character.location > 0)
				{
					if ((NAEEIFNFBBO.PMEEFNOLAGF(-100, character.KKONGLJPBAG()) > 0 || character.scar[3] < 0) && character.id != Characters.wrestler && character.id != Characters.booker && Characters.fedData[0].size < Characters.fedLimit)
					{
						KGCDOLKIFDE(character.id, 36);
					}
					else
					{
						KGCDOLKIFDE(character.id, 35);
					}
				}
				if (character.contract == 0 && character.id != Characters.wrestler && character.id != Characters.booker)
				{
					if ((NAEEIFNFBBO.CBMHGKFFHJE == 1 || (NAEEIFNFBBO.CBMHGKFFHJE == 2 && j != Progress.fed)) && (j < Characters.school || (j == Characters.school && character.id == roster2.booker)))
					{
						int num = 30;
						if (roster2.size > 35 && j != Characters.school)
						{
							num *= 2;
						}
						num3 = NAEEIFNFBBO.PMEEFNOLAGF(0, num);
						if (character.id == roster2.booker)
						{
							num3 = NAEEIFNFBBO.PMEEFNOLAGF(-num, num);
						}
						if (num3 <= 10)
						{
							character.GPKKLIIIENE();
							float minInclusive = -10000f;
							if (character.fed == Progress.fed || character.FCLMBNCBFLE(Characters.star) != 0 || character.FBIIPBMKAGK() > 0 || character.id == roster2.booker)
							{
								minInclusive = -300f;
							}
							if (Random.Range(minInclusive, character.stat[1]) > 50f)
							{
								KGCDOLKIFDE(character.id, 22);
							}
						}
					}
					if (character.contract == 0 && roster2.size > 20 && j <= Characters.school && (character.role != 3 || NAEEIFNFBBO.CBMHGKFFHJE == 2))
					{
						int num = 100;
						if (roster2.size > 35 && j != Characters.school)
						{
							num /= 10;
						}
						if (character.FBIIPBMKAGK() > 0)
						{
							num *= 2;
						}
						if (j == Characters.school && character.id != roster2.booker)
						{
							float num11 = 100f - character.FOOLOEEKEAJ(1);
							num11 *= num11 / 10f;
							if (num11 < 10f)
							{
								num11 = 10f;
							}
							if (roster2.size <= 35)
							{
								num11 *= 2f;
							}
							if (roster2.size > 42)
							{
								num11 /= 2f;
							}
							num = Mathf.RoundToInt(num11);
						}
						if (NAEEIFNFBBO.PMEEFNOLAGF(0, num) == 0)
						{
							KGCDOLKIFDE(character.id, 23);
						}
						if ((NAEEIFNFBBO.CBMHGKFFHJE == 1 || (NAEEIFNFBBO.CBMHGKFFHJE == 2 && j != Progress.fed)) && character.contract == 0 && j < Characters.school && character.id != roster2.booker && character.FBIIPBMKAGK() == 0 && Characters.fedData[Characters.school].size < Characters.fedLimit && (roster2.size > 35 || NAEEIFNFBBO.PMEEFNOLAGF(0, 10) == 0) && Random.Range(0f, roster2.rating) > character.stat[1])
						{
							KGCDOLKIFDE(character.id, 24);
						}
						num = (100 - character.KKONGLJPBAG()) * (110 - Mathf.RoundToInt(character.stat[1]));
						if (num < 100)
						{
							num = 100;
						}
						if (j != Characters.school && roster2.size > 35)
						{
							num /= 10;
						}
						if (j == Characters.school && character.id != roster2.booker)
						{
							num *= 10;
						}
						if (Characters.fedData[Characters.no_feds].size >= 35)
						{
							num *= 10;
						}
						num3 = NAEEIFNFBBO.PMEEFNOLAGF(0, num);
						if (num3 <= character.injuryTime && character.contract == 0 && Characters.fedData[Characters.no_feds].size < Characters.fedLimit)
						{
							KGCDOLKIFDE(character.id, 25);
						}
					}
				}
				if (character.absent >= 0 && character.contract > 0)
				{
					character.contract--;
					if (j < Characters.school)
					{
						if (character.contract <= 1)
						{
							if (NAEEIFNFBBO.CBMHGKFFHJE == 1 && character.id == Characters.star)
							{
								KGCDOLKIFDE(character.id, 20 - character.contract);
							}
							if (NAEEIFNFBBO.CBMHGKFFHJE == 2 && j == Progress.fed && character.id != Characters.star && Random.Range(25f, character.FOOLOEEKEAJ(1)) > 50f)
							{
								KGCDOLKIFDE(character.id, 20 - character.contract);
							}
						}
						if (NAEEIFNFBBO.CBMHGKFFHJE == 2 && j != Progress.fed && character.contract == 0 && Random.Range(-100f, character.FOOLOEEKEAJ(1)) > 70f)
						{
							KGCDOLKIFDE(character.id, 21);
						}
					}
				}
				if (NAEEIFNFBBO.CBMHGKFFHJE == 2 && j == Progress.fed && character.id != Characters.star && Progress.show[Progress.date - 1] > 0 && Progress.show[Progress.date - 1] != 4 && character.worked == 0)
				{
					if (character.absent == 0 && character.injury == 0 && character.health >= 100f && character.clause != 4)
					{
						if (character.home > 0 && (character.home < 7 || character.home > 10) && Progress.territory[Progress.date - 1] == character.home)
						{
							KGCDOLKIFDE(character.id, 100);
						}
						else if (Random.Range(0f, character.oldStat[0]) > 50f && Random.Range(0f, character.stat[1]) > Random.Range(50f, character.stat[6]))
						{
							KGCDOLKIFDE(character.id, 101);
						}
					}
					if (Random.Range(-500f, character.stat[1]) > 50f)
					{
						KGCDOLKIFDE(character.id, 408);
					}
				}
				if (character.absent < 0)
				{
					character.absent++;
					if (character.absent == 0 && NAEEIFNFBBO.CBMHGKFFHJE == 2 && j == Progress.fed)
					{
						KGCDOLKIFDE(character.id, 34);
					}
				}
				if (character.absent > 0)
				{
					character.absent--;
					if (character.absent == 0 && j == Progress.fed)
					{
						KGCDOLKIFDE(character.id, 28);
					}
				}
				if (character.absent == 0)
				{
					character.experience[j]++;
					if (NAEEIFNFBBO.CBMHGKFFHJE == 1 && character.id == Characters.star && character.experience[j] == 1)
					{
						PMPEFLPILOJ(character.id);
					}
					if (NAEEIFNFBBO.CBMHGKFFHJE == 2 && character.fed == Progress.fed && character.clause == 9 && character.worked > 0)
					{
						character.absent = 1;
					}
				}
				if (NAEEIFNFBBO.CBMHGKFFHJE == 1 && NAEEIFNFBBO.EPNLHPHFEOB >= 0 && character.id == Characters.star && Progress.sleepHours > 1 && character.injury == 0 && character.injuryTime == 0)
				{
					KGCDOLKIFDE(character.id, 412);
				}
				if (character.injuryTime > 0)
				{
					character.injuryTime--;
					if (character.injuryTime == 0)
					{
						character.injury = 0;
					}
					if (character.injuryTime == 0 && (j == Progress.fed || character.agreement == 15))
					{
						KGCDOLKIFDE(character.id, 13);
					}
					int num = 0;
					if (j == Progress.fed)
					{
						num = 48;
					}
					if (NAEEIFNFBBO.CBMHGKFFHJE == 1 && character.id == Characters.star)
					{
						num = 12;
					}
					if (character.injuryTime > 0 && num > 0)
					{
						num3 = NAEEIFNFBBO.PMEEFNOLAGF(0, num);
						if (num3 == 0)
						{
							KGCDOLKIFDE(character.id, 17);
						}
						if (num3 == 1 && character.injuryTime >= 2)
						{
							KGCDOLKIFDE(character.id, 18);
						}
					}
					if (character.injury != 0 && NAEEIFNFBBO.CBMHGKFFHJE == 1 && character.id == Characters.star && Progress.show[Progress.date] >= 0)
					{
						Progress.show[Progress.date] = -1;
					}
				}
				if (character.id != Characters.star && (j != Progress.fed || NAEEIFNFBBO.CBMHGKFFHJE == 1))
				{
					num3 = NAEEIFNFBBO.PMEEFNOLAGF(3, 15);
					if (character.scar[num3] < 0)
					{
						KGCDOLKIFDE(character.id, 37, num3);
					}
				}
				if (character.agreement == 12)
				{
					KGCDOLKIFDE(character.id, 64);
					character.agreement = 0;
				}
				if (character.agreement == 13)
				{
					KGCDOLKIFDE(character.id, 65);
					character.agreement = 0;
				}
				if (character.clause == 6 && character.fed == j)
				{
					int num12 = character.ICICHIAODHL();
					if (num12 > 0)
					{
						if (Progress.fed == character.fed)
						{
							KGCDOLKIFDE(character.id, 66, num12);
						}
						else
						{
							character.salary = Characters.c[num12].salary;
						}
					}
				}
				if (character.id != Characters.wrestler && character.id != Characters.booker && character.id != Progress.opponent[Progress.date] && character.news == 0)
				{
					int num = Mathf.RoundToInt(character.stat[5]) * Mathf.RoundToInt(character.stat[5]) * 50;
					num3 = NAEEIFNFBBO.PMEEFNOLAGF(0, num);
					if (NAEEIFNFBBO.CBMHGKFFHJE == 1 && character.fed == Progress.fed)
					{
						if (num3 <= 9)
						{
							KGCDOLKIFDE(character.id, 1);
						}
						if (num3 >= 10 && num3 <= 12)
						{
							KGCDOLKIFDE(character.id, 2);
						}
					}
					if (character.fed == Progress.fed)
					{
						if (num3 >= 20 && num3 <= 29)
						{
							KGCDOLKIFDE(character.id, 5);
						}
						if (num3 >= 30 && num3 <= 32)
						{
							KGCDOLKIFDE(character.id, 6);
						}
					}
					if ((NAEEIFNFBBO.CBMHGKFFHJE == 1 || character.fed != Progress.fed) && character.fed <= Characters.school)
					{
						if (num3 == 40)
						{
							KGCDOLKIFDE(character.id, 3);
						}
						if (num3 == 41 && Characters.fedData[0].size < 35)
						{
							KGCDOLKIFDE(character.id, 4);
							break;
						}
					}
					if (num3 == 42)
					{
						KGCDOLKIFDE(character.id, 7);
					}
					if (Characters.fedData[0].size < 35)
					{
						if (num3 == 43)
						{
							KGCDOLKIFDE(character.id, 8);
							break;
						}
						num = Mathf.RoundToInt(character.stat[6]) * Mathf.RoundToInt(character.stat[6]) * 50;
						num3 = NAEEIFNFBBO.PMEEFNOLAGF(0, num);
						if (num3 == 0)
						{
							KGCDOLKIFDE(character.id, 9);
							break;
						}
						if (character.relationship[6] > 0 && character.relationship[6] != Characters.star && num3 == 1)
						{
							KGCDOLKIFDE(character.id, 10, character.relationship[6]);
							break;
						}
						if (num3 == 2)
						{
							KGCDOLKIFDE(character.id, 11);
							break;
						}
						num = (100 - character.KKONGLJPBAG()) * (100 - character.KKONGLJPBAG()) * 4;
						if (num < 400)
						{
							num = 400;
						}
						if (character.KKONGLJPBAG() > 50 && NAEEIFNFBBO.PMEEFNOLAGF(0, num) == 0)
						{
							KGCDOLKIFDE(character.id, 12);
							break;
						}
					}
				}
				if (NAEEIFNFBBO.CBMHGKFFHJE == 1 && character.id != Characters.star && character.injury != 0)
				{
					if (character.agreement == 14)
					{
						if (NAEEIFNFBBO.PMEEFNOLAGF(0, 1) == 0)
						{
							KGCDOLKIFDE(character.id, 406, Characters.star);
						}
						character.agreement = 0;
					}
					if (character.agreement == 15)
					{
						if (NAEEIFNFBBO.PMEEFNOLAGF(0, 1) == 0)
						{
							if (character.fed == 0)
							{
								KGCDOLKIFDE(Characters.star, 407, character.id);
							}
							else
							{
								KGCDOLKIFDE(Characters.star, 406, character.id);
							}
						}
						character.agreement = 0;
					}
				}
				if (j == Progress.fed)
				{
					int num = (110 - Mathf.RoundToInt(character.stat[6])) * 50;
					num3 = NAEEIFNFBBO.PMEEFNOLAGF(0, num);
					if (num3 >= 1 && num3 <= 6 && character.stat[num3] < 90f && character.injury == 0)
					{
						KGCDOLKIFDE(character.id, 47, num3);
					}
					num = Mathf.RoundToInt(character.stat[6]) * 20;
					num3 = NAEEIFNFBBO.PMEEFNOLAGF(0, num);
					if (num3 >= 1 && num3 <= 6 && character.stat[num3] > 60f)
					{
						KGCDOLKIFDE(character.id, 55, num3);
					}
					num3 = ((character.id != Characters.star) ? NAEEIFNFBBO.PMEEFNOLAGF(0, 1000) : NAEEIFNFBBO.PMEEFNOLAGF(0, 100));
					if (num3 == 0 && character.bodyMass >= -75f)
					{
						KGCDOLKIFDE(character.id, 46);
					}
					if (num3 == 1 && character.bodyMass <= 75f)
					{
						KGCDOLKIFDE(character.id, 45);
					}
					num = ((character.id != Characters.star) ? 1000 : 100);
					if (num3 == 0 && NAEEIFNFBBO.PMEEFNOLAGF(-num, 30) > character.KKONGLJPBAG() && Random.Range(0f, 1.2f) > character.height)
					{
						KGCDOLKIFDE(character.id, 43);
					}
					if (num3 == 1 && NAEEIFNFBBO.PMEEFNOLAGF(-num, character.KKONGLJPBAG()) >= 40 && Random.Range(0f, character.height) > 0.9f)
					{
						KGCDOLKIFDE(character.id, 44);
					}
					num3 = ((character.id != Characters.star) ? NAEEIFNFBBO.PMEEFNOLAGF(0, 1000) : NAEEIFNFBBO.PMEEFNOLAGF(0, 100));
					if (num3 == 0 && character.health >= 25f && character.injury == 0)
					{
						KGCDOLKIFDE(character.id, 41);
					}
					if (num3 == 1 && character.health <= 75f && character.injury == 0)
					{
						KGCDOLKIFDE(character.id, 42);
					}
					num = ((NAEEIFNFBBO.CBMHGKFFHJE == 1 && character.id == Characters.star) ? 50 : 0);
					num3 = NAEEIFNFBBO.PMEEFNOLAGF(2, 6);
					if (Random.Range(num, character.stat[num3]) >= 75f && Random.Range(num, character.stat[6]) > 70f && Random.Range(num, character.stat[1]) > 70f)
					{
						KGCDOLKIFDE(character.id, 62, num3);
					}
				}
				if (NAEEIFNFBBO.CBMHGKFFHJE == 1 && character.FCLMBNCBFLE(Characters.star) < 0 && character.id != Characters.star && character.id != Characters.c[Characters.star].relationship[4] && NAEEIFNFBBO.PMEEFNOLAGF(0, 48) == 0)
				{
					if (character.fed == Progress.fed)
					{
						KGCDOLKIFDE(character.id, 109, Characters.star);
					}
					else
					{
						character.DADEOGCFAAN(character.id, 0);
					}
				}
				int num13;
				if (NAEEIFNFBBO.CBMHGKFFHJE == 2 && j == Progress.fed)
				{
					num13 = roster2.LNODBEMGJCD();
					if (character.FCLMBNCBFLE(num13) < 0 && character.id != num13 && character.fed == Characters.c[num13].fed && Random.Range(0f, character.stat[1]) < 20f)
					{
						KGCDOLKIFDE(character.id, 109, num13);
					}
				}
				num13 = NAEEIFNFBBO.PMEEFNOLAGF(1, Characters.no_chars);
				Character character3 = Characters.c[num13];
				if (j == Progress.fed && character.id != num13 && character.id != Characters.star && num13 != Characters.star)
				{
					num3 = NAEEIFNFBBO.PMEEFNOLAGF(0, 300);
					if (num3 == 0 && character.FCLMBNCBFLE(num13) <= 0)
					{
						KGCDOLKIFDE(character.id, 92, num13);
					}
					if (num3 == 1 && character.FCLMBNCBFLE(num13) >= 0)
					{
						KGCDOLKIFDE(character.id, 93, num13);
					}
					if (NAEEIFNFBBO.CBMHGKFFHJE == 1 && character3.fed == character.fed && character3.heel == character.heel && character.role == 1)
					{
						num3 = NAEEIFNFBBO.PMEEFNOLAGF(1, 100);
						if (num3 == 1 && character.relationship[1] == 0)
						{
							KGCDOLKIFDE(character.id, 80, num13);
						}
						if (num3 == 2 && character.relationship[2] == 0 && character3.relationship[2] != Characters.star && character3.role == 1 && character.FBIIPBMKAGK(4) == 0 && character3.FBIIPBMKAGK(4) == 0)
						{
							KGCDOLKIFDE(character.id, 83, num13);
						}
					}
				}
				if (j == Progress.fed && character.id != Characters.star)
				{
					num3 = NAEEIFNFBBO.PMEEFNOLAGF(1, 1000);
					if (num3 >= 1 && num3 <= 2)
					{
						if (num3 == 1 && character.relationship[num3] > 0 && character.relationship[num3] != Characters.star)
						{
							KGCDOLKIFDE(character.id, 81, character.relationship[num3]);
						}
						if (num3 == 2 && character.relationship[num3] > 0 && character.relationship[num3] != Characters.star && character.FBIIPBMKAGK(4) == 0)
						{
							KGCDOLKIFDE(character.id, 84, character.relationship[num3]);
						}
					}
				}
				if (j == Progress.fed)
				{
					num3 = NAEEIFNFBBO.PMEEFNOLAGF(0, 1000);
					if (num3 == 0 || (num3 <= 10 && character.id == Characters.star))
					{
						KGCDOLKIFDE(character.id, 97);
					}
					if (NAEEIFNFBBO.CBMHGKFFHJE == 1 && num3 >= 1 && num3 <= 2 && character.id != Characters.star)
					{
						if (roster2.CEHILACADNN() < roster2.size / 2)
						{
							if (character.heel > 0)
							{
								KGCDOLKIFDE(character.id, 96);
							}
						}
						else if (character.heel == 0)
						{
							KGCDOLKIFDE(character.id, 96);
						}
					}
					num3 = NAEEIFNFBBO.PMEEFNOLAGF(0, 500);
					if (character.id == Characters.star)
					{
						num3 = NAEEIFNFBBO.PMEEFNOLAGF(0, 50);
					}
					if (num3 >= 1 && num3 <= 5 && character.relationship[num3] > 0 && num3 != 4)
					{
						num13 = character.relationship[num3];
						character3 = Characters.c[num13];
						num3 = NAEEIFNFBBO.PMEEFNOLAGF(0, 6);
						if (num3 <= 0 && character.heel != character3.heel)
						{
							KGCDOLKIFDE(character.id, 98, num13);
						}
						if (num3 >= 1 && num3 <= 6)
						{
							if (character.stat[num3] < character3.stat[num3])
							{
								KGCDOLKIFDE(character.id, 47 + num3, num13);
							}
							if (character.stat[num3] > character3.stat[num3])
							{
								KGCDOLKIFDE(character.id, 55 + num3, num13);
							}
						}
					}
				}
				if (j == Progress.fed)
				{
					int num = -1000;
					if (character.id == Characters.star)
					{
						num = ((character.FBIIPBMKAGK(1) > 0) ? (-100) : 0);
					}
					if (Random.Range(num, character.stat[1]) > roster2.rating && j != Characters.no_feds)
					{
						KGCDOLKIFDE(character.id, 110);
					}
					num3 = NAEEIFNFBBO.PMEEFNOLAGF(0, 15000);
					if (character.id == Characters.star)
					{
						num3 = NAEEIFNFBBO.PMEEFNOLAGF(0, 1000);
					}
					if (num3 == 0)
					{
						KGCDOLKIFDE(character.id, 107);
					}
					if (num3 == 1)
					{
						KGCDOLKIFDE(character.id, 108);
					}
					if (num3 == 2 && character.id != Characters.star)
					{
						KGCDOLKIFDE(character.id, 111);
					}
					if (num3 == 3 && character.id != Characters.star)
					{
						KGCDOLKIFDE(character.id, 112);
					}
					if (num3 == 4 && character.id != Characters.star)
					{
						KGCDOLKIFDE(character.id, 113);
					}
					if (num3 == 5 && (character.gender == 1 || NAEEIFNFBBO.PMEEFNOLAGF(0, 5) == 0))
					{
						KGCDOLKIFDE(character.id, 114);
					}
					if (num3 == 6 && NAEEIFNFBBO.PMEEFNOLAGF(0, 10) == 0)
					{
						KGCDOLKIFDE(character.id, 115);
					}
					if (num3 == 7 && character.id != Characters.star && (character.gender == 1 || NAEEIFNFBBO.PMEEFNOLAGF(0, 5) == 0))
					{
						KGCDOLKIFDE(character.id, 116);
					}
					if (num3 == 8 && character.id != Characters.star)
					{
						KGCDOLKIFDE(character.id, 117);
						if (NAEEIFNFBBO.PMEEFNOLAGF(0, 1) == 0)
						{
							KGCDOLKIFDE(character.id, 118);
						}
					}
					if (num3 == 9 && character.id != Characters.star)
					{
						KGCDOLKIFDE(character.id, 119);
					}
					if (num3 == 10 && character.id != Characters.star)
					{
						KGCDOLKIFDE(character.id, 120);
					}
					if (num3 == 11 && character.id != Characters.star)
					{
						KGCDOLKIFDE(character.id, NAEEIFNFBBO.PMEEFNOLAGF(120, 121));
					}
				}
				if (j < Characters.school)
				{
					int num = -500;
					if (j != Progress.fed)
					{
						num *= 10;
					}
					if (NAEEIFNFBBO.CBMHGKFFHJE == 1 && character.id == Characters.star)
					{
						num = -50;
					}
					if (Random.Range(num, character.stat[1]) > roster2.rating)
					{
						KGCDOLKIFDE(character.id, 224);
					}
				}
				if (NAEEIFNFBBO.CBMHGKFFHJE == 2 && j == Progress.fed && character.id != Characters.star)
				{
					if (Progress.show[Progress.date] > 0 && character.absent == 0 && character.injury == 0)
					{
						int num = (Mathf.RoundToInt(character.stat[6]) - 40) * 10;
						num3 = NAEEIFNFBBO.PMEEFNOLAGF(0, num);
						if (num3 == 0)
						{
							KGCDOLKIFDE(character.id, 102);
						}
						if (num3 == 1)
						{
							KGCDOLKIFDE(character.id, 103);
						}
						if (num3 == 2)
						{
							num13 = roster2.LNODBEMGJCD();
							if (num13 != character.id && num13 != Characters.star && Characters.c[num13].injury == 0 && Characters.c[num13].absent == 0 && (character.FCLMBNCBFLE(num13, 0) < 0 || NAEEIFNFBBO.PMEEFNOLAGF(0, 1) == 0))
							{
								KGCDOLKIFDE(character.id, 106, num13);
							}
						}
					}
					if (character.absent == 0 && character.injury == 0 && character.clause == 8 && character.experience[j] > 1 && character.FBIIPBMKAGK() == 0 && Random.Range(0f, character.stat[6]) < 25f)
					{
						KGCDOLKIFDE(character.id, 99);
					}
				}
				if (character.agreement == 807 && character.id != Characters.star)
				{
					if (NAEEIFNFBBO.CBMHGKFFHJE == 2 && character.oldFed == Progress.fed && j != Progress.fed && Random.Range(0f, character.stat[6]) < 10f && NEGAFEHECNL.ICKAKILAKBB(Progress.date + 1, -807, character.id, character.oldFed, 0) > 0)
					{
						KGCDOLKIFDE(character.id, 807);
					}
					character.agreement = 0;
				}
				if (j != Characters.school)
				{
					if (NAEEIFNFBBO.CBMHGKFFHJE == 1 && character.id == Characters.star)
					{
						int num14 = character.BKKEKEGBAGJ();
						if (NAEEIFNFBBO.PMEEFNOLAGF(0, character.worth) > num14 && NEGAFEHECNL.ICKAKILAKBB(Progress.date + 1, -808, roster2.booker, num14, character.contract) > 0)
						{
							KGCDOLKIFDE(character.id, 808);
						}
					}
					if (NAEEIFNFBBO.CBMHGKFFHJE == 2 && j == Progress.fed && character.id != Characters.star)
					{
						int num15 = character.BKKEKEGBAGJ();
						if (NAEEIFNFBBO.PMEEFNOLAGF(0, character.worth) > num15 && Random.Range(0f, character.stat[6]) < 25f && NEGAFEHECNL.ICKAKILAKBB(Progress.date + 1, -809, character.id, num15, character.contract) > 0)
						{
							KGCDOLKIFDE(character.id, 809);
						}
					}
				}
				if (Progress.show[Progress.date] == -2 && Progress.opponent[Progress.date] == character.id && j == Progress.fed && Mathf.Abs(Progress.promo[Progress.date]) == 807)
				{
					KGCDOLKIFDE(character.id, 800);
				}
			}
		}
		if (Progress.mission > 0)
		{
			KGCDOLKIFDE(Characters.star, 402);
		}
		if (NAEEIFNFBBO.CBMHGKFFHJE == 1)
		{
			Character character = Characters.c[Characters.star];
			if (Progress.date == 1)
			{
				KGCDOLKIFDE(character.id, 400);
			}
			if (Progress.date == 48)
			{
				KGCDOLKIFDE(character.id, 401);
			}
			if (Progress.bank >= 1000000 && Progress.bankMilestone < 1000000)
			{
				KGCDOLKIFDE(character.id, 413);
			}
			if (Progress.date > 1 && Progress.show[Progress.date - 1] <= 0 && Random.Range(-150f, character.stat[1]) > 50f)
			{
				KGCDOLKIFDE(character.id, 408);
			}
			num3 = Progress.date + NAEEIFNFBBO.PMEEFNOLAGF(1, 4);
			if (num3 <= 48)
			{
				if (Progress.show[num3] > 0 && NAEEIFNFBBO.PMEEFNOLAGF(0, 36) == 0)
				{
					KGCDOLKIFDE(character.id, 220, num3);
				}
				if (Progress.show[num3] > 0 && Progress.opponent[num3] > 0 && NAEEIFNFBBO.PMEEFNOLAGF(0, 12) == 0)
				{
					KGCDOLKIFDE(character.id, 404, num3);
				}
				if (Progress.opponent[num3] == 0 && Progress.CLLCHJGBOFO(num3) == 0)
				{
					if ((Progress.show[num3] == 2 && NAEEIFNFBBO.PMEEFNOLAGF(0, 2) == 0) || (Progress.show[num3] == 1 && NAEEIFNFBBO.PMEEFNOLAGF(0, 20) == 0))
					{
						KGCDOLKIFDE(character.id, 403, num3);
					}
					if (Progress.show[num3] <= 2 && NAEEIFNFBBO.PMEEFNOLAGF(0, 36) == 0)
					{
						KGCDOLKIFDE(-character.fed, 222, num3);
					}
					int num13 = NAEEIFNFBBO.PMEEFNOLAGF(1, 8);
					if (Progress.show[num3] <= 2 && num13 != character.fed && character.fed != Characters.school && NAEEIFNFBBO.PMEEFNOLAGF(0, 36) == 0)
					{
						KGCDOLKIFDE(-num13, 221, num3);
					}
				}
			}
		}
		num3 = NAEEIFNFBBO.PMEEFNOLAGF(0, 100);
		if (num3 == 0)
		{
			KGCDOLKIFDE(Characters.star, 311);
		}
		if (num3 == 1)
		{
			KGCDOLKIFDE(Characters.star, 312);
		}
		if (Progress.show[Progress.date] == 6 && Characters.fedData[0].size > 0)
		{
			KGCDOLKIFDE(Characters.fedData[0].roster[Characters.fedData[0].size], 310);
		}
		num3 = NAEEIFNFBBO.PMEEFNOLAGF(1, 50);
		if (num3 >= 1 && num3 <= 8)
		{
			int num16 = NAEEIFNFBBO.PMEEFNOLAGF(1, 20);
			if (num16 > 11)
			{
				num16 = 11;
			}
			if (num16 <= Characters.no_feds && Characters.fedData[num16].size < 10)
			{
				num16 = 11;
			}
			Characters.MKFNIFJNLEK(num3, num16, 1);
			if (num16 == 11)
			{
				KGCDOLKIFDE(LIPNHOMGGHF.JJKLBHGFJNF[1], 300, num3);
			}
			else
			{
				KGCDOLKIFDE(LIPNHOMGGHF.JJKLBHGFJNF[1], 301, num3);
			}
		}
		if (Progress.date == 21 && NAEEIFNFBBO.PMEEFNOLAGF(0, 2) == 0)
		{
			num3 = NAEEIFNFBBO.PMEEFNOLAGF(1, 8);
			if (NAEEIFNFBBO.CBMHGKFFHJE == 1 || num3 != Progress.fed)
			{
				KGCDOLKIFDE(-num3, 236);
				if (NAEEIFNFBBO.PMEEFNOLAGF(0, 1) == 0)
				{
					KGCDOLKIFDE(-num3, 237);
				}
			}
		}
		if (NAEEIFNFBBO.CBMHGKFFHJE == 2)
		{
			int num17 = 0;
			for (int l = 1; l <= Atlas.no_territories; l++)
			{
				if (Atlas.fans[l] > Progress.bestEverAttendance)
				{
					Progress.bestEverAttendance = Atlas.fans[l];
					num17 = l;
				}
			}
			if (num17 > 0)
			{
				Progress.bestEverAttendance = Atlas.fans[num17];
				KGCDOLKIFDE(-Atlas.owner[num17], 243, num17);
			}
		}
		for (int m = 1; m <= Characters.no_feds; m++)
		{
			Roster roster4 = Characters.fedData[m];
			if (roster4.rating < 60f)
			{
				roster4.rating = 60f;
			}
			if (roster4.rating > 99f)
			{
				roster4.rating = 99f;
			}
			if (roster4.booker > 0)
			{
				Character character4 = Characters.c[roster4.booker];
				if (character4.stat[1] > roster4.rating)
				{
					character4.stat[1] = Mathf.MoveTowards(character4.stat[1], roster4.rating, 1f);
				}
				if (character4.stat[1] < roster4.rating)
				{
					character4.stat[1] = Mathf.MoveTowards(character4.stat[1], roster4.rating, 0.25f);
				}
			}
			if (m == Characters.school && Characters.fedData[m].rating > 65f)
			{
				Characters.fedData[m].rating -= 1f;
			}
			if (NAEEIFNFBBO.CBMHGKFFHJE == 1 || Progress.fed != m)
			{
				int nEJAGOANPLP = roster4.PAPKCMOKNIM(roster4.rating * Random.Range(0.8f, 1.2f));
				nEJAGOANPLP = NAEEIFNFBBO.HCAHNIBLCMI(nEJAGOANPLP);
				roster4.bank = Mathf.RoundToInt(NAEEIFNFBBO.IFDOICDHAFC(roster4.bank, nEJAGOANPLP, 0.1f, 100f));
			}
		}
		Characters.CPOIANBPKOO();
		if (Characters.topFed > 0 && Characters.topFed != LIPNHOMGGHF.JJKLBHGFJNF[1])
		{
			KGCDOLKIFDE(-LIPNHOMGGHF.JJKLBHGFJNF[1], 209);
		}
		if (Characters.bottomFed > 0 && Characters.bottomFed != LIPNHOMGGHF.JJKLBHGFJNF[8])
		{
			KGCDOLKIFDE(-LIPNHOMGGHF.JJKLBHGFJNF[8], 210);
		}
		for (int n = 1; n <= Characters.no_feds; n++)
		{
			Roster roster5 = Characters.fedData[n];
			if (NAEEIFNFBBO.CBMHGKFFHJE == 1 && n < Characters.school && n == Progress.fed && roster5.champ[1, 1] > 0)
			{
				if (roster5.rating > roster5.oldRating && roster5.rank < roster5.oldRank)
				{
					if (Characters.star == roster5.champ[1, 1])
					{
						NEGAFEHECNL.PCMJIACMFFN(1746, 0, n);
					}
					else
					{
						NEGAFEHECNL.PCMJIACMFFN(1750, 0, n);
						Characters.c[roster5.champ[1, 1]].GMAJBAENBCP(1748);
					}
				}
				if (roster5.rating < roster5.oldRating && roster5.rank > roster5.oldRank)
				{
					if (Characters.star == roster5.champ[1, 1])
					{
						NEGAFEHECNL.PCMJIACMFFN(1747, 0, n);
					}
					else
					{
						NEGAFEHECNL.PCMJIACMFFN(1751, 0, n);
						Characters.c[roster5.champ[1, 1]].GMAJBAENBCP(1749);
					}
				}
			}
			roster5.oldRating = roster5.rating;
			roster5.oldRank = roster5.rank;
		}
		Characters.topFed = LIPNHOMGGHF.JJKLBHGFJNF[1];
		Characters.bottomFed = LIPNHOMGGHF.JJKLBHGFJNF[8];
		if (NAEEIFNFBBO.CBMHGKFFHJE == 2)
		{
			if (Progress.rating[Progress.date - 1] > 0 && Progress.trophies[Progress.fed, 5] < 1)
			{
				Progress.trophies[Progress.fed, 5] = 1;
			}
			if (Characters.topFed == Progress.fed && Progress.trophies[Progress.fed, 5] < 2)
			{
				Progress.trophies[Progress.fed, 5] = 2;
			}
		}
		for (int l = 1; l <= Characters.no_chars; l++)
		{
			Character character = Characters.c[l];
			character.LLJKACBKKJM();
			if (character.relationship[1] > 0 && character.fed != Characters.c[character.relationship[1]].fed)
			{
				character.relationship[1] = 0;
			}
			if (character.relationship[2] > 0 && character.fed != Characters.c[character.relationship[2]].fed)
			{
				character.relationship[2] = 0;
			}
			if (character.agreement != 0 && (character.agreement < 11 || character.agreement > 15) && NAEEIFNFBBO.PMEEFNOLAGF(0, 4) == 0)
			{
				character.agreement = 0;
			}
			character.negotiated = 0;
			character.worked = 0;
		}
		if (FCOBPNCBOLP > 0)
		{
			Debug.Log("Proceeding to show " + FCOBPNCBOLP + " pages");
			LIPNHOMGGHF.PMIIOCMHEAE(21);
			return;
		}
		Debug.Log("Skipping because no news!");
		if (NEGAFEHECNL.ONMHENKFKEA() > 0)
		{
			LIPNHOMGGHF.PMIIOCMHEAE(70);
		}
		else
		{
			LIPNHOMGGHF.PMIIOCMHEAE(20);
		}
	}

	public static void CBFCCOAECAJ(Character BBPPMGDKCBJ, int HLCCLBPPCEC)
	{
		if (HLCCLBPPCEC > 0)
		{
			BBPPMGDKCBJ.newStat[1] += NAEEIFNFBBO.PMEEFNOLAGF(0, HLCCLBPPCEC);
			BBPPMGDKCBJ.newStat[6] += NAEEIFNFBBO.PMEEFNOLAGF(0, HLCCLBPPCEC);
		}
		else
		{
			BBPPMGDKCBJ.newStat[1] -= NAEEIFNFBBO.PMEEFNOLAGF(0, HLCCLBPPCEC);
			BBPPMGDKCBJ.newStat[6] -= NAEEIFNFBBO.PMEEFNOLAGF(0, HLCCLBPPCEC);
		}
	}

	public static int BCOCHPAECPF()
	{
		int result = 0;
		if (FFCEGMEAIBP.OOODPHNGHGD > 0 && FFCEGMEAIBP.IDFIHECKHBH > 0)
		{
			DFOGOCNBECG dFOGOCNBECG = NJBJIIIACEP.OAAMGFLINOB[FFCEGMEAIBP.OOODPHNGHGD];
			DFOGOCNBECG dFOGOCNBECG2 = NJBJIIIACEP.OAAMGFLINOB[FFCEGMEAIBP.IDFIHECKHBH];
			if (dFOGOCNBECG.NEMJMNEGAAH(dFOGOCNBECG2.PLFGKLGCOMD) == 0 && FFCEGMEAIBP.FAILCDALMKJ >= 1 && FFCEGMEAIBP.FAILCDALMKJ <= 4 && FFCEGMEAIBP.DOLNEDHNKMM >= 0 && FFCEGMEAIBP.GDKCEGBINCM <= 2 && dFOGOCNBECG2.PGJEOKAEPCL == 0)
			{
				if (FFCEGMEAIBP.FFABCMJINFF == 2 && dFOGOCNBECG.DDGDGJAKPIA > dFOGOCNBECG2.DDGDGJAKPIA + 50f && dFOGOCNBECG.CGHNIJCIKKA > 50f && dFOGOCNBECG2.CGHNIJCIKKA > 50f)
				{
					result = 1;
				}
				if (FFCEGMEAIBP.IBGAIDBHGED <= NAEEIFNFBBO.LPNCPCPAIAF - 1)
				{
					result = 1;
				}
				if (FFCEGMEAIBP.BPJFLJPKKJK >= 2 && FFCEGMEAIBP.BPJFLJPKKJK <= 3)
				{
					if (FFCEGMEAIBP.OLJFOJOLLOM <= 0 && FFCEGMEAIBP.FFABCMJINFF == 2 && dFOGOCNBECG.MBJFIEPNHPP >= dFOGOCNBECG2.MBJFIEPNHPP + 2)
					{
						result = 1;
					}
					if (FFCEGMEAIBP.OLJFOJOLLOM > 0 && FFCEGMEAIBP.HILIBGEOOGK[dFOGOCNBECG.LBCFAJGDKJP] >= FFCEGMEAIBP.HILIBGEOOGK[dFOGOCNBECG2.LBCFAJGDKJP] + 2)
					{
						result = 1;
					}
				}
			}
			if (FFCEGMEAIBP.OLJFOJOLLOM > 0 && FFCEGMEAIBP.BPJFLJPKKJK != 5 && FFCEGMEAIBP.HDOIPEAMDHL[dFOGOCNBECG.LBCFAJGDKJP] > FFCEGMEAIBP.HDOIPEAMDHL[dFOGOCNBECG2.LBCFAJGDKJP])
			{
				result = 0;
			}
		}
		return result;
	}

	public static void KGCDOLKIFDE(int FALKOLDHFCO, int CCFJBGHCFHL, int MKEBAFANECN = 0)
	{
		if (OLMOLOOOIJM != null)
		{
			BFBKLJHKKGE[] array = new BFBKLJHKKGE[OLMOLOOOIJM.Length + 1];
			for (int i = 1; i <= FCOBPNCBOLP; i++)
			{
				array[i] = OLMOLOOOIJM[i];
			}
			OLMOLOOOIJM = array;
			FCOBPNCBOLP++;
			OLMOLOOOIJM[FCOBPNCBOLP] = new BFBKLJHKKGE();
			OLMOLOOOIJM[FCOBPNCBOLP].KLGCCKHONCK(FALKOLDHFCO, CCFJBGHCFHL, MKEBAFANECN);
		}
	}

	public static string CIIDDMMENME()
	{
		string text = "";
		string text2 = FFCEGMEAIBP.IBGAIDBHGED + ":" + FFCEGMEAIBP.LCLHNINHLHO.ToString("00");
		string text3 = FFCEGMEAIBP.ANMHOOBBIPL(2);
		if (FFCEGMEAIBP.AEKLGCEFIHM > 0)
		{
			string text4 = FFCEGMEAIBP.MFDGNHDEMDH();
			text3 = ((!(NAEEIFNFBBO.FLBPMILCAAL(text3) == "Singles")) ? (text4 + " " + text3) : (text4 + " match"));
		}
		if (FFCEGMEAIBP.OOODPHNGHGD > 0)
		{
			DFOGOCNBECG dFOGOCNBECG = NJBJIIIACEP.OAAMGFLINOB[FFCEGMEAIBP.OOODPHNGHGD];
			DFOGOCNBECG dFOGOCNBECG2 = NJBJIIIACEP.OAAMGFLINOB[FFCEGMEAIBP.IDFIHECKHBH];
			Character eMDMDLNJFKP = dFOGOCNBECG.EMDMDLNJFKP;
			Character eMDMDLNJFKP2 = dFOGOCNBECG2.EMDMDLNJFKP;
			text = eMDMDLNJFKP.name + " won " + NAEEIFNFBBO.AHHAICPLIIL(text3, 0) + " " + text3;
			if (FFCEGMEAIBP.OLJFOJOLLOM > 0 && FFCEGMEAIBP.FFABCMJINFF > 2)
			{
				text = eMDMDLNJFKP.BEMDBFHJFAB();
				if (Characters.fed == 0)
				{
					text = Characters.fedData[dFOGOCNBECG.EMDMDLNJFKP.fed].name;
				}
				text = text + " won " + NAEEIFNFBBO.AHHAICPLIIL(text3, 0) + " " + text3;
			}
			if (FFCEGMEAIBP.IDFIHECKHBH > 0 && dFOGOCNBECG.NEMJMNEGAAH(dFOGOCNBECG2.PLFGKLGCOMD) == 0)
			{
				if (FFCEGMEAIBP.FFABCMJINFF <= 2)
				{
					text = eMDMDLNJFKP.name + " defeated " + eMDMDLNJFKP2.name;
					if (FFCEGMEAIBP.FAILCDALMKJ < 0)
					{
						text = eMDMDLNJFKP2.name + " forfeited to " + eMDMDLNJFKP.name;
					}
					if (FFCEGMEAIBP.FAILCDALMKJ == 1)
					{
						text = eMDMDLNJFKP.name + " pinned " + eMDMDLNJFKP2.name;
					}
					if (FFCEGMEAIBP.FAILCDALMKJ == 2)
					{
						text = eMDMDLNJFKP.name + " made " + eMDMDLNJFKP2.name + " submit";
					}
					if (FFCEGMEAIBP.FAILCDALMKJ == 3)
					{
						text = eMDMDLNJFKP.name + " knocked out " + eMDMDLNJFKP2.name;
					}
					if (FFCEGMEAIBP.FAILCDALMKJ == 3 && FFCEGMEAIBP.DOLNEDHNKMM == 3)
					{
						text = eMDMDLNJFKP.name + " stopped " + eMDMDLNJFKP2.name;
					}
					if (FFCEGMEAIBP.FAILCDALMKJ == 6)
					{
						text = eMDMDLNJFKP2.name + " was disqualified";
					}
					if (FFCEGMEAIBP.BPJFLJPKKJK >= 2 && FFCEGMEAIBP.BPJFLJPKKJK <= 3)
					{
						text = eMDMDLNJFKP.name + " beat " + eMDMDLNJFKP2.name + " " + dFOGOCNBECG.MBJFIEPNHPP + "-" + dFOGOCNBECG2.MBJFIEPNHPP;
					}
					if (text3 != "Singles match" && FFCEGMEAIBP.CBIPLGLDCAG >= 2)
					{
						text = text + " in " + NAEEIFNFBBO.AHHAICPLIIL(text3, 0) + " " + text3;
					}
				}
				if (FFCEGMEAIBP.OLJFOJOLLOM > 0 && FFCEGMEAIBP.FFABCMJINFF >= 4)
				{
					text = eMDMDLNJFKP.BEMDBFHJFAB(dFOGOCNBECG.BJCDPBNOGOB());
					if (Characters.fed == 0)
					{
						text = Characters.fedData[dFOGOCNBECG.EMDMDLNJFKP.fed].name;
					}
					text = text + " won " + NAEEIFNFBBO.AHHAICPLIIL(text3, 0) + " " + text3;
					if (FFCEGMEAIBP.BPJFLJPKKJK == 3)
					{
						text = text + " by " + FFCEGMEAIBP.HILIBGEOOGK[dFOGOCNBECG.LBCFAJGDKJP] + " falls to " + FFCEGMEAIBP.HILIBGEOOGK[dFOGOCNBECG2.LBCFAJGDKJP];
					}
				}
			}
			if (FFCEGMEAIBP.OLJFOJOLLOM >= 0 && text.Length < 60)
			{
				text = ((FFCEGMEAIBP.BPJFLJPKKJK < 2 || FFCEGMEAIBP.BPJFLJPKKJK > 4) ? (text + " at " + text2) : (text + " after " + text2));
			}
		}
		else
		{
			int num = 0;
			int num2 = 0;
			for (int i = 1; i <= NJBJIIIACEP.NBBBLJDBLNM; i++)
			{
				if (NJBJIIIACEP.OAAMGFLINOB[i].FIEMGOLBHIO == 1 && num == 0)
				{
					num = i;
				}
			}
			for (int j = 1; j <= NJBJIIIACEP.NBBBLJDBLNM; j++)
			{
				if (NJBJIIIACEP.OAAMGFLINOB[j].FIEMGOLBHIO == 1 && NJBJIIIACEP.OAAMGFLINOB[j].NEMJMNEGAAH(num) == 0 && num2 == 0)
				{
					num2 = j;
				}
			}
			DFOGOCNBECG dFOGOCNBECG3 = NJBJIIIACEP.OAAMGFLINOB[num];
			DFOGOCNBECG dFOGOCNBECG4 = NJBJIIIACEP.OAAMGFLINOB[num2];
			Character eMDMDLNJFKP3 = dFOGOCNBECG3.EMDMDLNJFKP;
			Character eMDMDLNJFKP4 = dFOGOCNBECG4.EMDMDLNJFKP;
			text = NAEEIFNFBBO.AHHAICPLIIL(text3, 0) + " " + text3 + " failed to produce a winner";
			if (FFCEGMEAIBP.AEKLGCEFIHM == 0)
			{
				if (FFCEGMEAIBP.FFABCMJINFF <= 2)
				{
					text = eMDMDLNJFKP3.name + " tied with " + eMDMDLNJFKP4.name;
				}
				if (FFCEGMEAIBP.OLJFOJOLLOM > 0 && FFCEGMEAIBP.FFABCMJINFF >= 3)
				{
					text = eMDMDLNJFKP3.BEMDBFHJFAB(dFOGOCNBECG3.BJCDPBNOGOB()) + " tied with " + eMDMDLNJFKP4.BEMDBFHJFAB(dFOGOCNBECG4.BJCDPBNOGOB());
				}
			}
			if (FFCEGMEAIBP.OLJFOJOLLOM >= 0)
			{
				text = text + " after " + text2;
			}
			if (FFCEGMEAIBP.EBMPAEBEMNE == -1)
			{
				text = eMDMDLNJFKP3.name + " sparred with " + eMDMDLNJFKP4.name;
			}
		}
		if (NAEEIFNFBBO.CBMHGKFFHJE == 2 && FFCEGMEAIBP.EBMPAEBEMNE == 2)
		{
			FFCEGMEAIBP.IOBFNECDOIH.segment[FFCEGMEAIBP.CPAEBBDOGNN].result = text;
		}
		return text + ".";
	}

	public static float PMCELEJKDHM(float DMMNCCMGCJJ, float GJGFOKOEANG = 0f)
	{
		float num = DMMNCCMGCJJ;
		if (Random.Range(50f - GJGFOKOEANG * 5f, 99f) > DMMNCCMGCJJ)
		{
			num += 1f;
		}
		if (Random.Range(0f - GJGFOKOEANG * 50f, DMMNCCMGCJJ) > 50f)
		{
			num -= 1f;
		}
		if (num > 99f)
		{
			num = 99f;
		}
		if (num < 50f)
		{
			num = 50f;
		}
		return num;
	}

	public static void LEHPBNDOJAP()
	{
		Debug.Log("Sanction=" + FFCEGMEAIBP.EBMPAEBEMNE + " result=" + Progress.result[Progress.date] + " star=" + NJBJIIIACEP.MLLALIOOPEP + " progress=" + Progress.progress);
		DFOGOCNBECG dFOGOCNBECG = NJBJIIIACEP.OAAMGFLINOB[NJBJIIIACEP.MLLALIOOPEP];
		if (NAEEIFNFBBO.CBMHGKFFHJE == 1 && FFCEGMEAIBP.EBMPAEBEMNE == 1 && NJBJIIIACEP.MLLALIOOPEP > 0 && dFOGOCNBECG.FIEMGOLBHIO == 1)
		{
			if (FFCEGMEAIBP.CBIPLGLDCAG >= 2)
			{
				Progress.matches[Progress.fed]++;
			}
			if (FFCEGMEAIBP.OOODPHNGHGD > 0)
			{
				if (FFCEGMEAIBP.FAILCDALMKJ == 0)
				{
					FFCEGMEAIBP.FAILCDALMKJ = 6;
				}
				if (dFOGOCNBECG.NEMJMNEGAAH(FFCEGMEAIBP.OOODPHNGHGD) > 0)
				{
					if (FFCEGMEAIBP.CBIPLGLDCAG >= 2)
					{
						Progress.wins[Progress.fed]++;
					}
					if (Progress.progress < 11)
					{
						Progress.result[Progress.date] = FFCEGMEAIBP.FAILCDALMKJ;
						if (FFCEGMEAIBP.IDFIHECKHBH > 0 && dFOGOCNBECG.NEMJMNEGAAH(FFCEGMEAIBP.IDFIHECKHBH) == 0)
						{
							Progress.opponent[Progress.date] = NJBJIIIACEP.OAAMGFLINOB[FFCEGMEAIBP.IDFIHECKHBH].GOOKPABIPBC;
						}
						if (FFCEGMEAIBP.JJIPEKCLJOL > 0 && dFOGOCNBECG.NEMJMNEGAAH(FFCEGMEAIBP.JJIPEKCLJOL) == 0)
						{
							Progress.opponent[Progress.date] = NJBJIIIACEP.OAAMGFLINOB[FFCEGMEAIBP.JJIPEKCLJOL].GOOKPABIPBC;
						}
						if (Progress.charUnlock[Progress.opponent[Progress.date]] < 2)
						{
							Progress.charUnlock[Progress.opponent[Progress.date]] = 2;
						}
						if (FFCEGMEAIBP.CBIPLGLDCAG >= 2)
						{
							NEGAFEHECNL.PCMJIACMFFN(1741, Progress.opponent[Progress.date], Progress.fed, Progress.matches[Progress.fed]);
							NEGAFEHECNL.PCMJIACMFFN(1743, Progress.opponent[Progress.date], Progress.fed, Progress.matches[Progress.fed]);
						}
					}
				}
				else if (Progress.progress < 11)
				{
					if (FFCEGMEAIBP.IDFIHECKHBH == 0)
					{
						FFCEGMEAIBP.IDFIHECKHBH = NJBJIIIACEP.MLLALIOOPEP;
					}
					Progress.result[Progress.date] = -FFCEGMEAIBP.FAILCDALMKJ;
					if (FFCEGMEAIBP.FAILCDALMKJ < 0)
					{
						Progress.result[Progress.date] = -6;
					}
					Progress.opponent[Progress.date] = NJBJIIIACEP.OAAMGFLINOB[FFCEGMEAIBP.OOODPHNGHGD].GOOKPABIPBC;
					if (FFCEGMEAIBP.CBIPLGLDCAG >= 2)
					{
						NEGAFEHECNL.PCMJIACMFFN(1742, Progress.opponent[Progress.date], Progress.fed, Progress.matches[Progress.fed]);
						NEGAFEHECNL.PCMJIACMFFN(1744, Progress.opponent[Progress.date], Progress.fed, Progress.matches[Progress.fed]);
					}
				}
			}
			if (Progress.progress < 11)
			{
				Progress.progress = 11;
			}
		}
		GLPGLJAJJOP.CIANHEGIANJ = 1;
		if (NAEEIFNFBBO.CBMHGKFFHJE == 2 && FFCEGMEAIBP.EBMPAEBEMNE == 2)
		{
			FFCEGMEAIBP.PJFOEJPCLFB();
			if (Progress.progress < 11)
			{
				Progress.progress = 11;
			}
		}
		if (FFCEGMEAIBP.EBMPAEBEMNE > 0 && Progress.progress == 11)
		{
			NEGAFEHECNL.MKPKBKCNJAL();
		}
		FCOBPNCBOLP = 0;
		OLMOLOOOIJM = new BFBKLJHKKGE[FCOBPNCBOLP + 1];
		for (int i = 1; i <= NJBJIIIACEP.NBBBLJDBLNM; i++)
		{
			DFOGOCNBECG dFOGOCNBECG2 = NJBJIIIACEP.OAAMGFLINOB[i];
			Character eMDMDLNJFKP = dFOGOCNBECG2.EMDMDLNJFKP;
			Roster roster = Characters.fedData[eMDMDLNJFKP.fed];
			if (dFOGOCNBECG2.AHBNKMMMGFI != 0f)
			{
				eMDMDLNJFKP.IHKBFBKBGIB();
				eMDMDLNJFKP.DHJJAFGEJML();
				eMDMDLNJFKP.news = 0;
				int news = eMDMDLNJFKP.news;
				eMDMDLNJFKP.health = dFOGOCNBECG2.DDGDGJAKPIA;
				eMDMDLNJFKP.stat[0] = eMDMDLNJFKP.health;
				eMDMDLNJFKP.newStat[0] = eMDMDLNJFKP.health + eMDMDLNJFKP.stat[5] / 5f;
				if (eMDMDLNJFKP.newStat[0] > dFOGOCNBECG2.CGHNIJCIKKA)
				{
					eMDMDLNJFKP.newStat[0] = dFOGOCNBECG2.CGHNIJCIKKA;
				}
				if (dFOGOCNBECG2.FIEMGOLBHIO == 1 && eMDMDLNJFKP.newStat[0] > dFOGOCNBECG2.CGHNIJCIKKA * 0.75f)
				{
					eMDMDLNJFKP.newStat[0] = dFOGOCNBECG2.CGHNIJCIKKA * 0.75f;
				}
				eMDMDLNJFKP.spirit = (50f + dFOGOCNBECG2.BBBGPIILOBB / 10f) / 2f;
				if (FFCEGMEAIBP.EBMPAEBEMNE == 2)
				{
					if (dFOGOCNBECG2.FIEMGOLBHIO == 1)
					{
						eMDMDLNJFKP.worked++;
						if (eMDMDLNJFKP.worked < 1)
						{
							eMDMDLNJFKP.worked = 1;
						}
						if (eMDMDLNJFKP.clause == -5 && eMDMDLNJFKP.worked > 1)
						{
							eMDMDLNJFKP.worked = 1;
						}
					}
					else if ((dFOGOCNBECG2.FIEMGOLBHIO != 0 || dFOGOCNBECG2.NLDPMDNKGIC != 50) && eMDMDLNJFKP.worked == 0)
					{
						eMDMDLNJFKP.worked--;
					}
				}
				if (dFOGOCNBECG2.FIEMGOLBHIO == 1)
				{
					if (FFCEGMEAIBP.IBGAIDBHGED > NAEEIFNFBBO.LPNCPCPAIAF || (FFCEGMEAIBP.EBMPAEBEMNE < 0 && FFCEGMEAIBP.IBGAIDBHGED > 0))
					{
						for (int j = 2; j <= 5; j++)
						{
							if (NAEEIFNFBBO.PMEEFNOLAGF(2, 5) == j || FFCEGMEAIBP.EBMPAEBEMNE == -1)
							{
								eMDMDLNJFKP.newStat[j] += Random.Range(-1f, 1f);
							}
							if (eMDMDLNJFKP.age >= 40 && eMDMDLNJFKP.newStat[j] > eMDMDLNJFKP.oldStat[j])
							{
								eMDMDLNJFKP.newStat[j] = (eMDMDLNJFKP.oldStat[j] + eMDMDLNJFKP.newStat[j]) / 2f;
							}
							if (FFCEGMEAIBP.EBMPAEBEMNE == -1 && eMDMDLNJFKP.newStat[j] < eMDMDLNJFKP.oldStat[j])
							{
								eMDMDLNJFKP.newStat[j] = eMDMDLNJFKP.oldStat[j];
							}
							if (eMDMDLNJFKP.oldStat[j] < 99f && eMDMDLNJFKP.newStat[j] > eMDMDLNJFKP.oldStat[j] && eMDMDLNJFKP.news == 0)
							{
								eMDMDLNJFKP.news = -(100 + j);
							}
						}
					}
					news = eMDMDLNJFKP.news;
					int num = 0;
					float num2 = 0f;
					if (FFCEGMEAIBP.OOODPHNGHGD > 0 && dFOGOCNBECG2.NEMJMNEGAAH(FFCEGMEAIBP.OOODPHNGHGD) > 0 && FFCEGMEAIBP.BPJFLJPKKJK > 0 && FFCEGMEAIBP.EBMPAEBEMNE != -1)
					{
						num = FFCEGMEAIBP.IDFIHECKHBH;
						if (FFCEGMEAIBP.BPJFLJPKKJK == 5 && FFCEGMEAIBP.JJIPEKCLJOL > 0 && dFOGOCNBECG2.NEMJMNEGAAH(FFCEGMEAIBP.JJIPEKCLJOL) == 0)
						{
							num = FFCEGMEAIBP.JJIPEKCLJOL;
						}
						float num3 = NJBJIIIACEP.OAAMGFLINOB[num].HNFHLLJOFKI[1] / 100f;
						if (FFCEGMEAIBP.OOODPHNGHGD == i)
						{
							num2 = (NJBJIIIACEP.OAAMGFLINOB[num].HNFHLLJOFKI[1] - eMDMDLNJFKP.stat[1]) / 10f;
						}
						if (num2 < num3)
						{
							num2 = num3;
						}
						if (dFOGOCNBECG2.MGPDGDCIBGC > 0f)
						{
							num3 /= 2f;
						}
						if (eMDMDLNJFKP.stat[1] >= 90f)
						{
							num3 /= 2f;
						}
						if (FFCEGMEAIBP.JMBGHDFADHN == 4 && FFCEGMEAIBP.FAILCDALMKJ != 6 && FFCEGMEAIBP.EBMPAEBEMNE > 0 && eMDMDLNJFKP.FBIIPBMKAGK(FFCEGMEAIBP.JMBGHDFADHN) > 0)
						{
							num2 += num3;
						}
						if (FFCEGMEAIBP.EBMPAEBEMNE > 0)
						{
							eMDMDLNJFKP.news = -1;
						}
						if (FFCEGMEAIBP.OOODPHNGHGD == i)
						{
							if (FFCEGMEAIBP.EBMPAEBEMNE <= -2)
							{
								eMDMDLNJFKP.news = -35;
								eMDMDLNJFKP.newStat[6] -= 1f;
							}
							if (FFCEGMEAIBP.EBMPAEBEMNE > 0)
							{
								if (FFCEGMEAIBP.FAILCDALMKJ >= 1 && FFCEGMEAIBP.FAILCDALMKJ <= 4)
								{
									if (HBGLMOBLNJB(i, FFCEGMEAIBP.IDFIHECKHBH) == i)
									{
										eMDMDLNJFKP.news = -4;
										num2 += num3;
									}
									if (BCOCHPAECPF() > 0)
									{
										eMDMDLNJFKP.news = -5;
										num2 += num3;
									}
								}
								if (FFCEGMEAIBP.FAILCDALMKJ != 6)
								{
									if (FFCEGMEAIBP.OLJFOJOLLOM <= 0 && FFCEGMEAIBP.FFABCMJINFF > 2)
									{
										eMDMDLNJFKP.news = -2;
										num2 += num3 * ((float)FFCEGMEAIBP.FFABCMJINFF / 3f);
									}
									if (FFCEGMEAIBP.OLJFOJOLLOM > 0 && FFCEGMEAIBP.FFABCMJINFF >= 4)
									{
										eMDMDLNJFKP.news = -2;
										num2 += num3 * ((float)FFCEGMEAIBP.FFABCMJINFF / 4f);
									}
									if (Progress.show[Progress.date] >= 2 && Progress.show[Progress.date] != 4)
									{
										eMDMDLNJFKP.news = -3;
										num2 += num3;
									}
									if (FFCEGMEAIBP.JMBGHDFADHN >= 1 && FFCEGMEAIBP.JMBGHDFADHN <= 3 && eMDMDLNJFKP.FBIIPBMKAGK(FFCEGMEAIBP.JMBGHDFADHN) > 0)
									{
										eMDMDLNJFKP.news = -(5 + FFCEGMEAIBP.JMBGHDFADHN);
										news = eMDMDLNJFKP.news;
										num2 += num3;
									}
									if (FFCEGMEAIBP.JMBGHDFADHN == 4 && eMDMDLNJFKP.FBIIPBMKAGK(FFCEGMEAIBP.JMBGHDFADHN) > 0)
									{
										eMDMDLNJFKP.news = -9;
										news = eMDMDLNJFKP.news;
									}
								}
							}
							int fed = NJBJIIIACEP.OAAMGFLINOB[FFCEGMEAIBP.IDFIHECKHBH].EMDMDLNJFKP.fed;
							if (eMDMDLNJFKP.fed > 0 && eMDMDLNJFKP.fed < Characters.school && eMDMDLNJFKP.fed != fed && fed > 0 && fed < Characters.school)
							{
								eMDMDLNJFKP.news = -16;
								news = eMDMDLNJFKP.news;
								num2 += num3;
								float num4 = 1f;
								if (FFCEGMEAIBP.EBMPAEBEMNE == 2 && Progress.show[Progress.date] == 4)
								{
									num4 = 3f * FFCEGMEAIBP.IOBFNECDOIH.LBLPJFDOICO(FFCEGMEAIBP.CPAEBBDOGNN);
								}
								if (eMDMDLNJFKP.fed == Progress.fed && roster.rating > Characters.fedData[fed].rating)
								{
									num4 /= 2f;
								}
								roster.rating += num4;
								Debug.Log("Interpromotional win points = " + num4);
							}
							if (FFCEGMEAIBP.EBMPAEBEMNE == -3 && eMDMDLNJFKP.id == Characters.star)
							{
								eMDMDLNJFKP.news = -55;
								eMDMDLNJFKP.newStat[6] += 1f;
								num2 += num3;
								roster.rating += 1f;
							}
						}
					}
					if (FFCEGMEAIBP.OOODPHNGHGD > 0 && dFOGOCNBECG2.NEMJMNEGAAH(FFCEGMEAIBP.OOODPHNGHGD) == 0 && FFCEGMEAIBP.BPJFLJPKKJK > 0 && FFCEGMEAIBP.EBMPAEBEMNE != -1)
					{
						float num3 = eMDMDLNJFKP.stat[1] / 100f;
						num2 = 0f - num3;
						if (FFCEGMEAIBP.IDFIHECKHBH == i)
						{
							num2 = (NJBJIIIACEP.OAAMGFLINOB[FFCEGMEAIBP.OOODPHNGHGD].HNFHLLJOFKI[1] - eMDMDLNJFKP.stat[1]) / 10f;
							if (dFOGOCNBECG2.MGPDGDCIBGC > 0f && dFOGOCNBECG2.GJBNAHOPKAP > 0)
							{
								num2 = (NJBJIIIACEP.OAAMGFLINOB[dFOGOCNBECG2.GJBNAHOPKAP].HNFHLLJOFKI[1] - eMDMDLNJFKP.stat[1]) / 10f;
							}
						}
						if (num2 > 0f - num3)
						{
							num2 = 0f - num3;
						}
						if (FFCEGMEAIBP.EBMPAEBEMNE > 0)
						{
							eMDMDLNJFKP.news = -21;
						}
						if (FFCEGMEAIBP.IDFIHECKHBH == i)
						{
							if (FFCEGMEAIBP.EBMPAEBEMNE <= -2)
							{
								eMDMDLNJFKP.news = -34;
								eMDMDLNJFKP.newStat[6] -= 1f;
							}
							if (FFCEGMEAIBP.EBMPAEBEMNE > 0)
							{
								if (FFCEGMEAIBP.FAILCDALMKJ >= 1 && FFCEGMEAIBP.FAILCDALMKJ <= 4)
								{
									if (HBGLMOBLNJB(FFCEGMEAIBP.OOODPHNGHGD, i) == FFCEGMEAIBP.OOODPHNGHGD)
									{
										eMDMDLNJFKP.news = -24;
										num2 -= num3;
									}
									if (BCOCHPAECPF() > 0)
									{
										eMDMDLNJFKP.news = -25;
										num2 -= num3;
									}
								}
								if (FFCEGMEAIBP.FAILCDALMKJ != 6)
								{
									if (FFCEGMEAIBP.OLJFOJOLLOM <= 0 && FFCEGMEAIBP.FFABCMJINFF > 2)
									{
										eMDMDLNJFKP.news = -22;
										num2 -= num3;
									}
									if (FFCEGMEAIBP.OLJFOJOLLOM > 0 && FFCEGMEAIBP.FFABCMJINFF >= 4)
									{
										eMDMDLNJFKP.news = -22;
										num2 -= num3;
									}
									if (Progress.show[Progress.date] >= 2 && Progress.show[Progress.date] != 4)
									{
										eMDMDLNJFKP.news = -23;
										num2 -= num3;
									}
									if (FFCEGMEAIBP.JMBGHDFADHN >= 1 && FFCEGMEAIBP.JMBGHDFADHN <= 3 && eMDMDLNJFKP.id == roster.champ[FFCEGMEAIBP.JMBGHDFADHN, 0] && eMDMDLNJFKP.FBIIPBMKAGK(FFCEGMEAIBP.JMBGHDFADHN) == 0)
									{
										eMDMDLNJFKP.news = -(25 + FFCEGMEAIBP.JMBGHDFADHN);
										news = eMDMDLNJFKP.news;
										num2 -= num3;
									}
									if (FFCEGMEAIBP.JMBGHDFADHN == 4 && eMDMDLNJFKP.FBIIPBMKAGK(4) == 0 && (eMDMDLNJFKP.id == roster.champ[4, 0] || eMDMDLNJFKP.id == roster.champ[5, 0]))
									{
										eMDMDLNJFKP.news = -29;
										news = eMDMDLNJFKP.news;
										num2 -= num3;
									}
								}
							}
							int fed2 = NJBJIIIACEP.OAAMGFLINOB[FFCEGMEAIBP.OOODPHNGHGD].EMDMDLNJFKP.fed;
							if (eMDMDLNJFKP.fed > 0 && eMDMDLNJFKP.fed < Characters.school && eMDMDLNJFKP.fed != fed2 && eMDMDLNJFKP.fed < Characters.school && fed2 > 0)
							{
								eMDMDLNJFKP.news = -39;
								news = eMDMDLNJFKP.news;
								num2 -= num3;
								float num5 = 1f;
								if (FFCEGMEAIBP.EBMPAEBEMNE == 2 && Progress.show[Progress.date] == 4)
								{
									num5 = 3f * FFCEGMEAIBP.IOBFNECDOIH.LBLPJFDOICO(FFCEGMEAIBP.CPAEBBDOGNN);
								}
								if (eMDMDLNJFKP.fed != Progress.fed && roster.rating < Characters.fedData[fed2].rating)
								{
									num5 /= 2f;
								}
								roster.rating -= num5;
								Debug.Log("Interpromotional win points = " + num5);
							}
							if (FFCEGMEAIBP.EBMPAEBEMNE == -3 && eMDMDLNJFKP.id == Characters.star)
							{
								eMDMDLNJFKP.news = -54;
								num2 -= num3;
								roster.rating -= 1f;
							}
						}
						if (FFCEGMEAIBP.JMBGHDFADHN == 5)
						{
							eMDMDLNJFKP.news = -60;
							news = eMDMDLNJFKP.news;
						}
						if (FFCEGMEAIBP.JMBGHDFADHN == 6)
						{
							if (NAEEIFNFBBO.CBMHGKFFHJE == 2)
							{
								eMDMDLNJFKP.absent = 4;
							}
							eMDMDLNJFKP.news = -61;
							news = eMDMDLNJFKP.news;
						}
						if (FFCEGMEAIBP.JMBGHDFADHN == 7)
						{
							eMDMDLNJFKP.news = -59;
							news = eMDMDLNJFKP.news;
						}
					}
					if (FFCEGMEAIBP.FAILCDALMKJ == -1 && FFCEGMEAIBP.IDFIHECKHBH == i && FFCEGMEAIBP.EBMPAEBEMNE != -1)
					{
						eMDMDLNJFKP.news = -20;
						num2 -= 1f;
					}
					if (FFCEGMEAIBP.EBMPAEBEMNE > 0)
					{
						if (eMDMDLNJFKP.fed < Characters.school && eMDMDLNJFKP.stat[1] < 60f)
						{
							num2 += 1f;
							if (num2 > 0f)
							{
								eMDMDLNJFKP.news = -11;
							}
						}
						if (eMDMDLNJFKP.fed == Characters.no_feds && Random.Range(50f, 100f) > eMDMDLNJFKP.stat[1] && eMDMDLNJFKP.id == Characters.wrestler)
						{
							num2 += 1f;
							if (num2 > 0f)
							{
								eMDMDLNJFKP.news = -38;
							}
						}
						if (Characters.fed > 0 && eMDMDLNJFKP.fed != Characters.no_feds && Random.Range(0f, eMDMDLNJFKP.stat[1]) > roster.rating && num2 > 0f)
						{
							eMDMDLNJFKP.news = -47;
							num2 = 0f - eMDMDLNJFKP.stat[1] / 100f;
						}
					}
					if (FFCEGMEAIBP.AEKLGCEFIHM > 0)
					{
						if (Random.Range(FFCEGMEAIBP.LPCIJOCKGHB / 75f, FFCEGMEAIBP.LPCIJOCKGHB / 50f) > eMDMDLNJFKP.stat[1])
						{
							num2 += 1f;
							if (num2 >= 0f)
							{
								eMDMDLNJFKP.news = -14;
							}
						}
						if (Random.Range(eMDMDLNJFKP.stat[1] * 0.75f, eMDMDLNJFKP.stat[1]) > 50f + FFCEGMEAIBP.LPCIJOCKGHB / 100f)
						{
							num2 -= 1f;
							if (num2 <= 0f)
							{
								eMDMDLNJFKP.news = -15;
							}
						}
					}
					if (FFCEGMEAIBP.EBMPAEBEMNE > 0 && FFCEGMEAIBP.BPJFLJPKKJK == 5)
					{
						if (FFCEGMEAIBP.FFABCMJINFF >= 4 && dFOGOCNBECG2.MBJFIEPNHPP > 1)
						{
							num2 += (float)dFOGOCNBECG2.MBJFIEPNHPP * Random.Range(0.1f, 0.5f);
							if (num2 >= 0f && FFCEGMEAIBP.OOODPHNGHGD != i)
							{
								eMDMDLNJFKP.news = -37;
							}
						}
						else if (dFOGOCNBECG2.MBJFIEPNHPP > 0 && FFCEGMEAIBP.OOODPHNGHGD != i)
						{
							num2 += (100f - eMDMDLNJFKP.stat[1]) / 100f * (float)dFOGOCNBECG2.MBJFIEPNHPP;
							if (num2 >= 0f && dFOGOCNBECG2.NEMJMNEGAAH(FFCEGMEAIBP.OOODPHNGHGD) == 0)
							{
								eMDMDLNJFKP.news = -37;
							}
						}
						if (((FFCEGMEAIBP.FFABCMJINFF >= 4 && FFCEGMEAIBP.OLJFOJOLLOM <= 0) || (FFCEGMEAIBP.FFABCMJINFF >= 6 && FFCEGMEAIBP.OLJFOJOLLOM > 0)) && FFCEGMEAIBP.BPJFLJPKKJK == 5 && FFCEGMEAIBP.JJIPEKCLJOL == i && dFOGOCNBECG2.NEMJMNEGAAH(FFCEGMEAIBP.OOODPHNGHGD) == 0)
						{
							num2 = ((FFCEGMEAIBP.OLJFOJOLLOM <= 0) ? (num2 + (100f - eMDMDLNJFKP.stat[1]) / 100f * (float)(FFCEGMEAIBP.FFABCMJINFF - 2)) : (num2 + (100f - eMDMDLNJFKP.stat[1]) / 200f * (float)(FFCEGMEAIBP.FFABCMJINFF / 2)));
							if (num2 >= 0f)
							{
								eMDMDLNJFKP.news = -36;
							}
						}
					}
					if (FFCEGMEAIBP.EBMPAEBEMNE > 0 && FFCEGMEAIBP.IBGAIDBHGED >= NAEEIFNFBBO.LPNCPCPAIAF * 3 && FFCEGMEAIBP.BPJFLJPKKJK > 0 && FFCEGMEAIBP.FFABCMJINFF == 2)
					{
						int num6 = 0;
						for (int k = 1; k <= NJBJIIIACEP.NBBBLJDBLNM; k++)
						{
							if (NJBJIIIACEP.OAAMGFLINOB[k].FIEMGOLBHIO == 1 && num6 == 0 && k != i)
							{
								num6 = k;
							}
						}
						int num7 = HBGLMOBLNJB(i, num6);
						if (num7 > 0 && FFCEGMEAIBP.OOODPHNGHGD == 0)
						{
							if (num7 == i)
							{
								num2 += NJBJIIIACEP.OAAMGFLINOB[num6].HNFHLLJOFKI[1] / 100f;
								if (num2 >= 0f)
								{
									eMDMDLNJFKP.news = -10;
								}
							}
							else
							{
								num2 -= dFOGOCNBECG2.HNFHLLJOFKI[1] / 100f;
								if (num2 <= 0f)
								{
									eMDMDLNJFKP.news = -30;
								}
							}
						}
						else if (FFCEGMEAIBP.AEKLGCEFIHM == 0 && Mathf.Abs(dFOGOCNBECG2.DDGDGJAKPIA - NJBJIIIACEP.OAAMGFLINOB[num6].DDGDGJAKPIA) < 25f && NAEEIFNFBBO.PMEEFNOLAGF(0, 1) == 0)
						{
							num2 += NJBJIIIACEP.OAAMGFLINOB[num6].HNFHLLJOFKI[1] / 100f;
							if (num2 >= 0f)
							{
								eMDMDLNJFKP.news = -14;
							}
						}
					}
					if (FFCEGMEAIBP.EBMPAEBEMNE == -3 && FFCEGMEAIBP.OOODPHNGHGD == 0 && eMDMDLNJFKP.id == Characters.star)
					{
						eMDMDLNJFKP.news = -54;
						num2 -= eMDMDLNJFKP.stat[1] / 100f;
						roster.rating -= 1f;
					}
					if (Random.Range(0f, eMDMDLNJFKP.stat[1] + num2) > eMDMDLNJFKP.stat[1] + 1f)
					{
						num2 = 0f - num2;
						eMDMDLNJFKP.news = -32;
						news = eMDMDLNJFKP.news;
					}
					if (num2 > 5f)
					{
						num2 = 5f;
					}
					eMDMDLNJFKP.newStat[1] += num2;
					float num8 = (150f - eMDMDLNJFKP.stat[6]) / 100f;
					if (num2 > 0f)
					{
						eMDMDLNJFKP.newStat[6] += Random.Range(0f, num2 * num8);
					}
					else if (eMDMDLNJFKP.clause != -3)
					{
						eMDMDLNJFKP.newStat[6] += Random.Range(num2, 0f);
					}
					if (eMDMDLNJFKP.news != news && Mathf.RoundToInt(eMDMDLNJFKP.newStat[1]) == Mathf.RoundToInt(eMDMDLNJFKP.oldStat[1]))
					{
						eMDMDLNJFKP.news = news;
					}
					if (eMDMDLNJFKP.newStat[1] > eMDMDLNJFKP.stat[1] && Characters.fed > 0)
					{
						if (eMDMDLNJFKP.newStat[1] > roster.rating)
						{
							if (eMDMDLNJFKP.stat[1] < roster.rating)
							{
								eMDMDLNJFKP.newStat[1] = roster.rating;
							}
							else
							{
								eMDMDLNJFKP.newStat[1] = eMDMDLNJFKP.stat[1] + roster.rating / 150f;
							}
							eMDMDLNJFKP.newStat[6] -= Random.Range(0f, 1f);
							eMDMDLNJFKP.news = -18;
						}
						if (eMDMDLNJFKP.newStat[1] > roster.rating + 5f)
						{
							if (eMDMDLNJFKP.stat[1] < roster.rating + 5f)
							{
								eMDMDLNJFKP.newStat[1] = roster.rating + 5f;
							}
							else
							{
								eMDMDLNJFKP.newStat[1] = eMDMDLNJFKP.stat[1];
							}
							eMDMDLNJFKP.newStat[6] -= Random.Range(0f, 1f);
							eMDMDLNJFKP.news = -19;
						}
					}
					if (dFOGOCNBECG2.AHBNKMMMGFI >= 200f && dFOGOCNBECG2.AHBNKMMMGFI < 2000f && FFCEGMEAIBP.IBGAIDBHGED > NAEEIFNFBBO.LPNCPCPAIAF && NAEEIFNFBBO.PMEEFNOLAGF(0, FFCEGMEAIBP.FFABCMJINFF) <= 2 && FFCEGMEAIBP.OOODPHNGHGD != i && eMDMDLNJFKP.clause != -3)
					{
						eMDMDLNJFKP.newStat[6] -= 1f;
						if (eMDMDLNJFKP.newStat[6] < eMDMDLNJFKP.oldStat[6])
						{
							eMDMDLNJFKP.news = -75;
						}
					}
					if (FFCEGMEAIBP.EBMPAEBEMNE == 2 && eMDMDLNJFKP.clause != -5 && eMDMDLNJFKP.id != Characters.booker)
					{
						if (Random.Range(0f, eMDMDLNJFKP.stat[6]) < 40f)
						{
							if (dFOGOCNBECG2.PGJEOKAEPCL != 0 && eMDMDLNJFKP.injury != 0)
							{
								eMDMDLNJFKP.newStat[5] += 1f;
								eMDMDLNJFKP.newStat[6] -= 1f;
								eMDMDLNJFKP.news = -67;
							}
							if (eMDMDLNJFKP.worked >= 2)
							{
								eMDMDLNJFKP.newStat[5] += 1f;
								eMDMDLNJFKP.newStat[6] -= 1f;
								eMDMDLNJFKP.news = -66;
							}
						}
						if (Random.Range(-100f, 100f - eMDMDLNJFKP.stat[6]) > dFOGOCNBECG2.CGHNIJCIKKA)
						{
							eMDMDLNJFKP.newStat[5] += 1f;
							eMDMDLNJFKP.newStat[6] -= 1f;
							eMDMDLNJFKP.news = -65;
						}
					}
					if (NAEEIFNFBBO.PMEEFNOLAGF(0, (int)dFOGOCNBECG2.HNFHLLJOFKI[5]) <= 1 && eMDMDLNJFKP.health > 25f && FFCEGMEAIBP.IBGAIDBHGED > NAEEIFNFBBO.LPNCPCPAIAF)
					{
						eMDMDLNJFKP.newStat[0] = 0f;
						eMDMDLNJFKP.news = -46;
					}
				}
				if (FFCEGMEAIBP.EBMPAEBEMNE > 0)
				{
					if (dFOGOCNBECG2.FIEMGOLBHIO < 0)
					{
						if (NAEEIFNFBBO.PMEEFNOLAGF(0, 1) == 0)
						{
							if (Random.Range(50f, 100f) > eMDMDLNJFKP.stat[1])
							{
								eMDMDLNJFKP.newStat[1] += 1f;
								eMDMDLNJFKP.newStat[6] -= 1f;
								eMDMDLNJFKP.news = -62;
							}
						}
						else if (Random.Range(0f, eMDMDLNJFKP.stat[1]) > 50f)
						{
							eMDMDLNJFKP.newStat[1] -= 1f;
							eMDMDLNJFKP.newStat[6] -= 1f;
							eMDMDLNJFKP.news = -64;
						}
					}
					if (dFOGOCNBECG2.FIEMGOLBHIO == 2 && FFCEGMEAIBP.OOODPHNGHGD > 0)
					{
						if (dFOGOCNBECG2.FHMLNCBCALP == FFCEGMEAIBP.OOODPHNGHGD && Random.Range(50f, NJBJIIIACEP.OAAMGFLINOB[dFOGOCNBECG2.FHMLNCBCALP].HNFHLLJOFKI[1]) > Random.Range(50f, eMDMDLNJFKP.stat[1]))
						{
							eMDMDLNJFKP.newStat[1] += Random.Range(0.1f, 1f);
							eMDMDLNJFKP.newStat[6] += 1f;
							eMDMDLNJFKP.news = -13;
						}
						if (FFCEGMEAIBP.IDFIHECKHBH > 0 && dFOGOCNBECG2.FHMLNCBCALP == FFCEGMEAIBP.IDFIHECKHBH && Random.Range(50f, eMDMDLNJFKP.stat[1]) > Random.Range(50f, NJBJIIIACEP.OAAMGFLINOB[dFOGOCNBECG2.FHMLNCBCALP].HNFHLLJOFKI[1]))
						{
							eMDMDLNJFKP.newStat[1] -= Random.Range(0.1f, 1f);
							eMDMDLNJFKP.newStat[6] -= 1f;
							eMDMDLNJFKP.news = -33;
						}
					}
				}
				if (dFOGOCNBECG2.COEEFEFDEEG != eMDMDLNJFKP.heel)
				{
					eMDMDLNJFKP.news = -63;
				}
				if (dFOGOCNBECG2.OJAJENJLBMF >= 0 && dFOGOCNBECG2.KEKMCGBCEAJ > 1)
				{
					eMDMDLNJFKP.newStat[1] += (float)dFOGOCNBECG2.KEKMCGBCEAJ / 10f;
					eMDMDLNJFKP.newStat[6] += (float)dFOGOCNBECG2.KEKMCGBCEAJ / 10f;
					if (eMDMDLNJFKP.newStat[1] > eMDMDLNJFKP.oldStat[1] + 5f)
					{
						eMDMDLNJFKP.newStat[1] = eMDMDLNJFKP.oldStat[1] + 5f;
					}
					if (Mathf.RoundToInt(eMDMDLNJFKP.newStat[1]) >= Mathf.RoundToInt(eMDMDLNJFKP.oldStat[1]))
					{
						eMDMDLNJFKP.news = -68;
					}
				}
				if (FFCEGMEAIBP.JMBGHDFADHN >= 1 && FFCEGMEAIBP.JMBGHDFADHN <= 4 && Characters.fed > 0 && eMDMDLNJFKP.FBIIPBMKAGK(FFCEGMEAIBP.JMBGHDFADHN) > 0)
				{
					if (FFCEGMEAIBP.JMBGHDFADHN == 4)
					{
						if (eMDMDLNJFKP.id != roster.champ[4, 0] && eMDMDLNJFKP.id != roster.champ[5, 0] && FFCEGMEAIBP.OOODPHNGHGD == i)
						{
							eMDMDLNJFKP.news = -9;
						}
					}
					else if (eMDMDLNJFKP.id != roster.champ[FFCEGMEAIBP.JMBGHDFADHN, 0])
					{
						eMDMDLNJFKP.news = -(5 + FFCEGMEAIBP.JMBGHDFADHN);
					}
				}
				if (NAEEIFNFBBO.CBMHGKFFHJE == 1 && FFCEGMEAIBP.HDCPGPGPLBM == i && dFOGOCNBECG2.FIEMGOLBHIO != -1 && dFOGOCNBECG2.FIEMGOLBHIO != 1 && FFCEGMEAIBP.EBMPAEBEMNE != -1)
				{
					eMDMDLNJFKP.news = -20;
					eMDMDLNJFKP.newStat[1] = Mathf.Lerp(eMDMDLNJFKP.stat[1], 50f, 0.1f);
					eMDMDLNJFKP.newStat[6] = Mathf.Lerp(eMDMDLNJFKP.stat[6], 50f, 0.1f);
					if (dFOGOCNBECG2.FIEMGOLBHIO == 2 && dFOGOCNBECG2.FHMLNCBCALP > 0)
					{
						eMDMDLNJFKP.DADEOGCFAAN(NJBJIIIACEP.OAAMGFLINOB[dFOGOCNBECG2.FHMLNCBCALP].GOOKPABIPBC, -1);
					}
					if (dFOGOCNBECG2.FIEMGOLBHIO != 2)
					{
						eMDMDLNJFKP.DADEOGCFAAN(roster.booker, -1);
					}
				}
				if (FFCEGMEAIBP.EBMPAEBEMNE == 2 && dFOGOCNBECG2.FIEMGOLBHIO != 0 && dFOGOCNBECG2.FIEMGOLBHIO != 3)
				{
					int num9 = NAEEIFNFBBO.PMEEFNOLAGF(1, NJBJIIIACEP.NBBBLJDBLNM);
					if (num9 != i && NJBJIIIACEP.OAAMGFLINOB[num9].FIEMGOLBHIO != 0 && NJBJIIIACEP.OAAMGFLINOB[num9].FIEMGOLBHIO != 3)
					{
						if (Random.Range(0f, eMDMDLNJFKP.stat[6]) < 10f && Random.Range(0f, NJBJIIIACEP.OAAMGFLINOB[num9].EMDMDLNJFKP.stat[6]) < 10f)
						{
							eMDMDLNJFKP.DADEOGCFAAN(NJBJIIIACEP.OAAMGFLINOB[num9].GOOKPABIPBC, -1, 0);
							eMDMDLNJFKP.newStat[6] -= 1f;
							eMDMDLNJFKP.news = -73;
						}
						if (Random.Range(-100f, eMDMDLNJFKP.stat[6]) > 50f && Random.Range(-100f, NJBJIIIACEP.OAAMGFLINOB[num9].EMDMDLNJFKP.stat[6]) > 50f)
						{
							eMDMDLNJFKP.DADEOGCFAAN(NJBJIIIACEP.OAAMGFLINOB[num9].GOOKPABIPBC, 1, 0);
							eMDMDLNJFKP.newStat[6] += 1f;
							eMDMDLNJFKP.news = -74;
						}
					}
				}
				if (FFCEGMEAIBP.EBMPAEBEMNE == 2 && dFOGOCNBECG2.FIEMGOLBHIO != 0 && eMDMDLNJFKP.id != Characters.booker && eMDMDLNJFKP.fed == Progress.fed)
				{
					if (news == -32)
					{
						eMDMDLNJFKP.news = news;
					}
					if (eMDMDLNJFKP.clause != -5 && NAEEIFNFBBO.PMEEFNOLAGF(0, Mathf.RoundToInt(eMDMDLNJFKP.stat[6])) == 0 && FFCEGMEAIBP.IOBFNECDOIH.KECOMKPCMFF() < FFCEGMEAIBP.IOBFNECDOIH.size)
					{
						eMDMDLNJFKP.news = -72;
					}
					if (eMDMDLNJFKP.clause != -5 && eMDMDLNJFKP.clause != -3)
					{
						float num10 = 100f - eMDMDLNJFKP.stat[6];
						if (dFOGOCNBECG2.FIEMGOLBHIO == 1 && FFCEGMEAIBP.IDFIHECKHBH == i && BCOCHPAECPF() > 0)
						{
							num10 *= 2f;
						}
						if (dFOGOCNBECG2.FIEMGOLBHIO != 3 && dFOGOCNBECG2.NEMJMNEGAAH(FFCEGMEAIBP.OOODPHNGHGD) == 0 && FFCEGMEAIBP.AEKLGCEFIHM > 0 && Random.Range(0f, FFCEGMEAIBP.LPCIJOCKGHB) <= num10)
						{
							eMDMDLNJFKP.news = -71;
						}
					}
				}
				if (dFOGOCNBECG2.PGJEOKAEPCL == 0 && dFOGOCNBECG2.GEPLNBJEDLH[3] > eMDMDLNJFKP.scar[3])
				{
					int kLDJKHPCDHM = 15 / dFOGOCNBECG2.GEPLNBJEDLH[3];
					if (NAEEIFNFBBO.PMEEFNOLAGF(0, kLDJKHPCDHM) == 0)
					{
						eMDMDLNJFKP.injury = 3;
						eMDMDLNJFKP.injuryTime = 2;
						eMDMDLNJFKP.newStat[0] = 0f;
						eMDMDLNJFKP.newStat[6] -= 1f;
						eMDMDLNJFKP.news = -45;
					}
				}
				if (dFOGOCNBECG2.DMEDPMIPBAO > 0 && dFOGOCNBECG2.PGJEOKAEPCL == 0)
				{
					dFOGOCNBECG2.PGJEOKAEPCL = 3;
				}
				if (dFOGOCNBECG2.PGJEOKAEPCL > 0 && eMDMDLNJFKP.injury == 0)
				{
					int num11 = NAEEIFNFBBO.PMEEFNOLAGF(0, 10);
					if (dFOGOCNBECG2.DMEDPMIPBAO > 0 && num11 > 0 && num11 <= 6)
					{
						num11 = NAEEIFNFBBO.PMEEFNOLAGF(7, 10);
					}
					for (int l = 1; l <= 16; l++)
					{
						if (dFOGOCNBECG2.GEPLNBJEDLH[l] < 0 && eMDMDLNJFKP.scar[l] >= 0 && num11 >= 1 && num11 <= 6)
						{
							if (NAEEIFNFBBO.PMEEFNOLAGF(0, 1) == 0)
							{
								num11 = 7;
							}
							if (NAEEIFNFBBO.PMEEFNOLAGF(0, 3) == 0)
							{
								num11 = 0;
							}
							if (NAEEIFNFBBO.PMEEFNOLAGF(0, 3) == 0)
							{
								num11 = 9;
							}
							if (NAEEIFNFBBO.PMEEFNOLAGF(0, 3) == 0)
							{
								num11 = 10;
							}
						}
					}
					if (num11 == 10 && Characters.fedData[0].size >= 35)
					{
						num11 = NAEEIFNFBBO.PMEEFNOLAGF(0, 9);
					}
					if (num11 == 0)
					{
						for (int m = 1; m <= 16; m++)
						{
							if (dFOGOCNBECG2.GEPLNBJEDLH[m] < 0)
							{
								dFOGOCNBECG2.GEPLNBJEDLH[m] = 3;
							}
						}
						dFOGOCNBECG2.PGJEOKAEPCL = 0;
						eMDMDLNJFKP.newStat[6] += 1f;
						eMDMDLNJFKP.news = -40;
					}
					if (num11 >= 1 && num11 <= 6)
					{
						eMDMDLNJFKP.JPLFPBALEKI(dFOGOCNBECG2.PGJEOKAEPCL);
						eMDMDLNJFKP.news = -41;
					}
					if (num11 >= 7 && num11 <= 8)
					{
						eMDMDLNJFKP.JPLFPBALEKI(dFOGOCNBECG2.PGJEOKAEPCL, 2f);
						eMDMDLNJFKP.news = -42;
					}
					if (num11 == 9)
					{
						eMDMDLNJFKP.JPLFPBALEKI(dFOGOCNBECG2.PGJEOKAEPCL, 10f);
						eMDMDLNJFKP.news = -43;
					}
					if (num11 == 10)
					{
						eMDMDLNJFKP.news = -44;
					}
				}
				if (dFOGOCNBECG2.GEPLNBJEDLH[3] < 0 && Characters.fedData[0].size < Characters.fedLimit)
				{
					eMDMDLNJFKP.news = -44;
				}
				if (eMDMDLNJFKP.news == -44)
				{
					Characters.CBLEEDHMPBP(NJBJIIIACEP.OAAMGFLINOB[dFOGOCNBECG2.JNNBBJKLEFK].GOOKPABIPBC, eMDMDLNJFKP.id);
				}
				if (eMDMDLNJFKP.news != 0 || FCOBPNCBOLP == 0 || (dFOGOCNBECG2.FIEMGOLBHIO == 1 && FFCEGMEAIBP.FFABCMJINFF <= 4) || (dFOGOCNBECG2.FIEMGOLBHIO == 1 && eMDMDLNJFKP.id == Characters.star))
				{
					if (eMDMDLNJFKP.news == -68)
					{
						KGCDOLKIFDE(eMDMDLNJFKP.id, eMDMDLNJFKP.news, dFOGOCNBECG2.KEKMCGBCEAJ);
					}
					else
					{
						KGCDOLKIFDE(eMDMDLNJFKP.id, eMDMDLNJFKP.news);
					}
					OLMOLOOOIJM[FCOBPNCBOLP].BDHHBIIKMLP[1] = dFOGOCNBECG2.OEGJEBDBGJA.id;
				}
				else
				{
					eMDMDLNJFKP.health = eMDMDLNJFKP.newStat[0];
				}
				if (NAEEIFNFBBO.CBMHGKFFHJE == 2 && eMDMDLNJFKP.id != Characters.star && eMDMDLNJFKP.news >= -43 && eMDMDLNJFKP.news <= -41 && NAEEIFNFBBO.PMEEFNOLAGF(-12, eMDMDLNJFKP.injuryTime) > 0 && NEGAFEHECNL.ICKAKILAKBB(Progress.date + 1, -802, eMDMDLNJFKP.id, 0, 0) > 0)
				{
					KGCDOLKIFDE(eMDMDLNJFKP.id, -48, Characters.star);
				}
				if (eMDMDLNJFKP.id != Characters.star && eMDMDLNJFKP.news == -44 && NAEEIFNFBBO.PMEEFNOLAGF(0, 1) == 0 && (NAEEIFNFBBO.CBMHGKFFHJE == 2 || (dFOGOCNBECG2.NEMJMNEGAAH(NJBJIIIACEP.MLLALIOOPEP) == 0 && dFOGOCNBECG2.FIEMGOLBHIO != 3)) && NEGAFEHECNL.ICKAKILAKBB(Progress.date + 2, -(815 + NAEEIFNFBBO.CBMHGKFFHJE), eMDMDLNJFKP.DJMELGAHFHF(), eMDMDLNJFKP.id, 0) > 0)
				{
					KGCDOLKIFDE(eMDMDLNJFKP.id, -51, Characters.star);
				}
				if (NAEEIFNFBBO.CBMHGKFFHJE == 1 && FFCEGMEAIBP.JMBGHDFADHN <= 0 && FFCEGMEAIBP.OOODPHNGHGD == NJBJIIIACEP.MLLALIOOPEP && dFOGOCNBECG2.NEMJMNEGAAH(FFCEGMEAIBP.OOODPHNGHGD) == 0 && dFOGOCNBECG2.FIEMGOLBHIO == 1 && NEGAFEHECNL.ICKAKILAKBB(Progress.date + 1, -810, eMDMDLNJFKP.id, 0, FFCEGMEAIBP.FFABCMJINFF * 10) > 0)
				{
					KGCDOLKIFDE(eMDMDLNJFKP.id, -49);
				}
				if (NAEEIFNFBBO.CBMHGKFFHJE == 1 && dFOGOCNBECG2.NEMJMNEGAAH(FFCEGMEAIBP.OOODPHNGHGD) == 0 && dFOGOCNBECG2.FIEMGOLBHIO == 1 && dFOGOCNBECG.FIEMGOLBHIO != 1)
				{
					int num12 = FFCEGMEAIBP.FFABCMJINFF * 3;
					if (dFOGOCNBECG.FIEMGOLBHIO >= 2)
					{
						num12 *= 2;
					}
					if (NEGAFEHECNL.ICKAKILAKBB(Progress.date + 1, -811, eMDMDLNJFKP.id, 0, num12) > 0)
					{
						KGCDOLKIFDE(eMDMDLNJFKP.id, -50, Characters.star);
					}
				}
				eMDMDLNJFKP.LLJKACBKKJM();
			}
			for (int n = 1; n <= 16; n++)
			{
				if (eMDMDLNJFKP.news == -40 && dFOGOCNBECG2.GEPLNBJEDLH[n] < 0)
				{
					dFOGOCNBECG2.GEPLNBJEDLH[n] = 3;
				}
				eMDMDLNJFKP.scar[n] = dFOGOCNBECG2.GEPLNBJEDLH[n];
				if (NAEEIFNFBBO.EPNLHPHFEOB <= 0 && eMDMDLNJFKP.scar[n] > 0)
				{
					eMDMDLNJFKP.scar[n]--;
				}
				eMDMDLNJFKP.toilet = 0;
			}
		}
		if (NAEEIFNFBBO.CBMHGKFFHJE == 2 && FFCEGMEAIBP.EBMPAEBEMNE == 2 && FFCEGMEAIBP.AEKLGCEFIHM > 0 && Progress.fed >= 1 && Progress.fed < Characters.school)
		{
			if (Mathf.RoundToInt(FFCEGMEAIBP.LPCIJOCKGHB) < Progress.worstRating)
			{
				Progress.worstRating = Mathf.RoundToInt(FFCEGMEAIBP.LPCIJOCKGHB);
				if (Progress.date >= 5 && Characters.c[Characters.booker].experience[Progress.fed] >= 5)
				{
					KGCDOLKIFDE(-Progress.fed, -86);
				}
			}
			if (Mathf.RoundToInt(FFCEGMEAIBP.LPCIJOCKGHB) > Progress.bestRating)
			{
				Progress.bestRating = Mathf.RoundToInt(FFCEGMEAIBP.LPCIJOCKGHB);
				if (Progress.date >= 5 && Characters.c[Characters.booker].experience[Progress.fed] >= 5)
				{
					KGCDOLKIFDE(-Progress.fed, -85);
				}
			}
			if (Progress.attendance[Progress.date] > Atlas.fans[FFCEGMEAIBP.KGPAKLDDOFA])
			{
				Atlas.fans[FFCEGMEAIBP.KGPAKLDDOFA] = Progress.attendance[Progress.date];
				if (Atlas.owner[FFCEGMEAIBP.KGPAKLDDOFA] != Progress.fed)
				{
					Atlas.oldOwner[FFCEGMEAIBP.KGPAKLDDOFA] = Atlas.owner[FFCEGMEAIBP.KGPAKLDDOFA];
					Atlas.owner[FFCEGMEAIBP.KGPAKLDDOFA] = Progress.fed;
					KGCDOLKIFDE(-Progress.fed, -81, FFCEGMEAIBP.KGPAKLDDOFA);
					Roster roster2 = Characters.fedData[Atlas.oldOwner[FFCEGMEAIBP.KGPAKLDDOFA]];
					int kPJANCMHICM = (Atlas.BHBLNLBAHFM(roster2.id) + 1) * 2;
					if (NEGAFEHECNL.ICKAKILAKBB(Progress.date + 1, -818, roster2.booker, FFCEGMEAIBP.KGPAKLDDOFA, kPJANCMHICM) > 0)
					{
						KGCDOLKIFDE(roster2.booker, -91, FFCEGMEAIBP.KGPAKLDDOFA);
					}
				}
				else if (FFCEGMEAIBP.IOBFNECDOIH.KECOMKPCMFF() >= FFCEGMEAIBP.IOBFNECDOIH.size)
				{
					KGCDOLKIFDE(-Progress.fed, -80, FFCEGMEAIBP.KGPAKLDDOFA);
				}
				if (Atlas.fans[FFCEGMEAIBP.KGPAKLDDOFA] > Progress.bestAttendance && FFCEGMEAIBP.IOBFNECDOIH.KECOMKPCMFF() >= FFCEGMEAIBP.IOBFNECDOIH.size)
				{
					Progress.bestAttendance = Atlas.fans[FFCEGMEAIBP.KGPAKLDDOFA];
					KGCDOLKIFDE(-Progress.fed, -83, FFCEGMEAIBP.KGPAKLDDOFA);
				}
			}
			else if (FFCEGMEAIBP.IOBFNECDOIH.KECOMKPCMFF() >= FFCEGMEAIBP.IOBFNECDOIH.size)
			{
				KGCDOLKIFDE(-Progress.fed, -82, FFCEGMEAIBP.KGPAKLDDOFA);
				if (Progress.worstAttendance > 0 && Progress.attendance[Progress.date] < Progress.worstAttendance)
				{
					Progress.worstAttendance = Progress.attendance[Progress.date];
					KGCDOLKIFDE(-Progress.fed, -84, FFCEGMEAIBP.KGPAKLDDOFA);
				}
				if (Progress.worstAttendance == 0)
				{
					Progress.worstAttendance = Progress.attendance[Progress.date];
				}
			}
		}
		if (NAEEIFNFBBO.CBMHGKFFHJE == 2 && FFCEGMEAIBP.EBMPAEBEMNE == 2 && Progress.show[Progress.date] == 4 && FFCEGMEAIBP.IOBFNECDOIH.KECOMKPCMFF() >= FFCEGMEAIBP.IOBFNECDOIH.size)
		{
			Atlas.fans[FFCEGMEAIBP.KGPAKLDDOFA] = Progress.attendance[Progress.date];
			int num13 = 0;
			int num14 = 0;
			for (int num15 = 1; num15 <= FFCEGMEAIBP.IOBFNECDOIH.size; num15++)
			{
				if (FFCEGMEAIBP.IOBFNECDOIH.segment[num15].winner > 0)
				{
					num14++;
					if (Characters.c[FFCEGMEAIBP.IOBFNECDOIH.segment[num15].winner].fed == Progress.fed)
					{
						num13++;
					}
				}
			}
			if (num13 < num14 / 2)
			{
				if (Atlas.owner[FFCEGMEAIBP.KGPAKLDDOFA] != Progress.rivalFed)
				{
					Atlas.oldOwner[FFCEGMEAIBP.KGPAKLDDOFA] = Atlas.owner[FFCEGMEAIBP.KGPAKLDDOFA];
					Atlas.owner[FFCEGMEAIBP.KGPAKLDDOFA] = Progress.rivalFed;
					KGCDOLKIFDE(-Progress.rivalFed, -87, num14 - num13);
				}
				else
				{
					KGCDOLKIFDE(-Progress.rivalFed, -88, num14 - num13);
				}
			}
			if (num13 == num14 / 2)
			{
				KGCDOLKIFDE(-Atlas.owner[FFCEGMEAIBP.KGPAKLDDOFA], -88, num13);
			}
			if (num13 > num14 / 2)
			{
				if (Atlas.owner[FFCEGMEAIBP.KGPAKLDDOFA] != Progress.fed)
				{
					Atlas.oldOwner[FFCEGMEAIBP.KGPAKLDDOFA] = Atlas.owner[FFCEGMEAIBP.KGPAKLDDOFA];
					Atlas.owner[FFCEGMEAIBP.KGPAKLDDOFA] = Progress.fed;
					KGCDOLKIFDE(-Progress.fed, -87, num13);
				}
				else
				{
					KGCDOLKIFDE(-Progress.fed, -88, num13);
				}
			}
		}
		if (NAEEIFNFBBO.CBMHGKFFHJE == 2 && FFCEGMEAIBP.EBMPAEBEMNE == -2)
		{
			if (NJBJIIIACEP.OAAMGFLINOB[FFCEGMEAIBP.OOODPHNGHGD].EMDMDLNJFKP.fed == Progress.fed)
			{
				KGCDOLKIFDE(-Progress.fed, -90);
			}
			else
			{
				KGCDOLKIFDE(-Progress.fed, -89);
			}
		}
		if (FCOBPNCBOLP == 0)
		{
			KGCDOLKIFDE(Characters.star, 0);
		}
		ODOAPLMOJPD = 1;
		OJECIALOFCF = -1;
		GLJALDBGMKL = -10f;
	}

	public static int HBGLMOBLNJB(int KJELLNJFNGO, int GKNIAFAOLJK)
	{
		int result = 0;
		DFOGOCNBECG dFOGOCNBECG = NJBJIIIACEP.OAAMGFLINOB[KJELLNJFNGO];
		DFOGOCNBECG dFOGOCNBECG2 = NJBJIIIACEP.OAAMGFLINOB[GKNIAFAOLJK];
		Character eMDMDLNJFKP = dFOGOCNBECG.EMDMDLNJFKP;
		Character eMDMDLNJFKP2 = dFOGOCNBECG2.EMDMDLNJFKP;
		if (eMDMDLNJFKP.FBIIPBMKAGK(1) == 0)
		{
			if (eMDMDLNJFKP.stat[1] <= eMDMDLNJFKP2.stat[1] - 10f)
			{
				result = KJELLNJFNGO;
			}
			if (eMDMDLNJFKP.FOOLOEEKEAJ() < eMDMDLNJFKP2.FOOLOEEKEAJ() * 0.75f)
			{
				result = KJELLNJFNGO;
			}
		}
		if (eMDMDLNJFKP2.FBIIPBMKAGK(1) == 0)
		{
			if (eMDMDLNJFKP2.stat[1] <= eMDMDLNJFKP.stat[1] - 10f)
			{
				result = GKNIAFAOLJK;
			}
			if (eMDMDLNJFKP2.FOOLOEEKEAJ() < eMDMDLNJFKP.FOOLOEEKEAJ() * 0.75f)
			{
				result = GKNIAFAOLJK;
			}
		}
		if (dFOGOCNBECG.CGHNIJCIKKA < dFOGOCNBECG2.CGHNIJCIKKA / 2f && dFOGOCNBECG2.CGHNIJCIKKA > 50f)
		{
			result = KJELLNJFNGO;
		}
		if (dFOGOCNBECG2.CGHNIJCIKKA < dFOGOCNBECG.CGHNIJCIKKA / 2f && dFOGOCNBECG.CGHNIJCIKKA > 50f)
		{
			result = GKNIAFAOLJK;
		}
		if (dFOGOCNBECG.PGJEOKAEPCL != 0 && dFOGOCNBECG2.PGJEOKAEPCL == 0)
		{
			result = KJELLNJFNGO;
		}
		if (dFOGOCNBECG.PGJEOKAEPCL == 0 && dFOGOCNBECG2.PGJEOKAEPCL != 0)
		{
			result = GKNIAFAOLJK;
		}
		if (FFCEGMEAIBP.OLJFOJOLLOM > 0 && FFCEGMEAIBP.BPJFLJPKKJK != 5)
		{
			if (FFCEGMEAIBP.HDOIPEAMDHL[1] == 1 && FFCEGMEAIBP.HDOIPEAMDHL[2] > 1)
			{
				if (dFOGOCNBECG.LBCFAJGDKJP == 1)
				{
					result = KJELLNJFNGO;
				}
				if (dFOGOCNBECG2.LBCFAJGDKJP == 1)
				{
					result = GKNIAFAOLJK;
				}
			}
			if (FFCEGMEAIBP.HDOIPEAMDHL[1] > 1 && FFCEGMEAIBP.HDOIPEAMDHL[2] == 1)
			{
				if (dFOGOCNBECG.LBCFAJGDKJP == 2)
				{
					result = KJELLNJFNGO;
				}
				if (dFOGOCNBECG2.LBCFAJGDKJP == 2)
				{
					result = GKNIAFAOLJK;
				}
			}
		}
		return result;
	}

	public static void PMPEFLPILOJ(int GEKKDEHGEIF)
	{
		Character character = Characters.c[GEKKDEHGEIF];
		for (int i = 1; i <= Characters.no_chars; i++)
		{
			Character character2 = Characters.c[i];
			if (character2.fed <= 0 || i == GEKKDEHGEIF || i == Characters.wrestler || i == Characters.booker || NAEEIFNFBBO.PMEEFNOLAGF(0, 1) != 0)
			{
				continue;
			}
			if (character2.fed == character.fed)
			{
				if (character2.FCLMBNCBFLE(GEKKDEHGEIF, 0) > 0)
				{
					KGCDOLKIFDE(i, 30, GEKKDEHGEIF);
				}
				if (character2.FCLMBNCBFLE(GEKKDEHGEIF, 0) < 0)
				{
					KGCDOLKIFDE(i, 31, GEKKDEHGEIF);
				}
			}
			if (character2.fed == character.oldFed)
			{
				if (character2.FCLMBNCBFLE(GEKKDEHGEIF, 0) < 0)
				{
					KGCDOLKIFDE(i, 32, GEKKDEHGEIF);
				}
				if (character2.FCLMBNCBFLE(GEKKDEHGEIF, 0) > 0)
				{
					KGCDOLKIFDE(i, 33, GEKKDEHGEIF);
				}
			}
		}
	}

	public static string OAODMFBHCGA()
	{
		int num = Progress.show[Progress.date];
		string text = "In all the latest action from ";
		if (NAEEIFNFBBO.CBMHGKFFHJE == 2 && num != 4 && num != 6)
		{
			text = text + Characters.fedData[Progress.fed].name + "'s ";
			text += Progress.NDJENMEHCOE(Progress.date, Progress.fed);
		}
		else if (Characters.fed > 0 && num >= 1 && num <= 2)
		{
			text = text + Characters.fedData[Characters.fed].name + "'s ";
			text += Progress.NDJENMEHCOE(Progress.date, Characters.fed);
		}
		else
		{
			text = text + "the " + Progress.NDJENMEHCOE(Progress.date, Characters.fed);
		}
		if (FFCEGMEAIBP.EBMPAEBEMNE == 2)
		{
			text = text + " before " + NAEEIFNFBBO.OHLEIAPHGOH("", Progress.attendance[Progress.date]) + " fans";
		}
		if (FFCEGMEAIBP.EBMPAEBEMNE < 0 || (NAEEIFNFBBO.CBMHGKFFHJE == 1 && FFCEGMEAIBP.MINKNAEGMIH == 75))
		{
			text = "In all the latest gossip from behind the scenes";
		}
		if (FFCEGMEAIBP.EBMPAEBEMNE == -3)
		{
			text = "In all the latest news from " + Characters.fedData[Progress.fed].name + "'s media scrum";
		}
		return text + ",";
	}
}

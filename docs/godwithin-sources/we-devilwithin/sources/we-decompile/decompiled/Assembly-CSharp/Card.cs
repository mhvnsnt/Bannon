using System;
using UnityEngine;

[Serializable]
public class Card
{
	public int size;

	public int date;

	public Segment[] segment;

	public int LKKHDOMNCMG(int OOIKJBHDKDK)
	{
		int result = 0;
		for (int i = 1; i <= size; i++)
		{
			if (segment[i].leftChar == OOIKJBHDKDK || segment[i].rightChar == OOIKJBHDKDK)
			{
				result = ((segment[i].winner != OOIKJBHDKDK) ? (-i) : i);
				break;
			}
		}
		return result;
	}

	public int IDLHCOCBJKE(int BLAFJOCICME)
	{
		Character character = Characters.c[BLAFJOCICME];
		int num = 0;
		for (int i = 1; i <= size; i++)
		{
			int num2 = 1;
			if (i == 1 && character.stat[1] < Characters.fedData[Progress.fed].rating && character.FBIIPBMKAGK() == 0)
			{
				num2 = 0;
			}
			if (i <= 3 && character.fed == Characters.school)
			{
				num2 = 0;
			}
			if (num2 > 0 && num == 0 && segment[i].leftChar == 0 && segment[i].rightChar == 0)
			{
				num = i;
				if (NAEEIFNFBBO.PMEEFNOLAGF(0, 1) == 99)
				{
					segment[i].leftChar = BLAFJOCICME;
					segment[i].leftName = character.name;
				}
				else
				{
					segment[i].rightChar = BLAFJOCICME;
					segment[i].rightName = character.name;
				}
			}
		}
		return num;
	}

	public string LLGKMFDLEJC(int KJELLNJFNGO)
	{
		string result = "No Show";
		if (date > 0)
		{
			if (Progress.show[date] > 0)
			{
				if (KJELLNJFNGO == 1)
				{
					result = "Main Event";
				}
				if (size == 10)
				{
					if (KJELLNJFNGO == 2 || KJELLNJFNGO == 3)
					{
						result = "Semi Main";
					}
					if (KJELLNJFNGO >= 4)
					{
						result = "Mid Card";
					}
				}
				else
				{
					if (KJELLNJFNGO == 2 || KJELLNJFNGO == 3)
					{
						result = "Mid Card";
					}
					if (KJELLNJFNGO >= 4)
					{
						result = "Under Card";
					}
					if (KJELLNJFNGO >= 4 && Progress.fed == 8)
					{
						result = "Prelim";
					}
				}
				if (KJELLNJFNGO >= 7)
				{
					result = "Under Card";
				}
				if (KJELLNJFNGO >= 7 && Progress.fed == 8)
				{
					result = "Prelim";
				}
			}
			if (Progress.show[date] == 4)
			{
				if (KJELLNJFNGO == 1)
				{
					result = Characters.fedData[Progress.rivalFed].beltName[1] + " Championship Round";
				}
				if (KJELLNJFNGO == 2)
				{
					result = Characters.fedData[Progress.rivalFed].beltName[2] + " Round";
				}
				if (KJELLNJFNGO == 3)
				{
					result = Characters.fedData[Progress.rivalFed].beltName[4] + " Round";
				}
				if (KJELLNJFNGO == 4)
				{
					result = Characters.fedData[Progress.rivalFed].beltName[3] + " Round";
				}
				if (KJELLNJFNGO == 5)
				{
					result = "Open Round";
				}
				if (KJELLNJFNGO == 6)
				{
					result = "Boss Round";
				}
			}
		}
		if (NAEEIFNFBBO.CBMHGKFFHJE == 0 && date == 0)
		{
			if (KJELLNJFNGO == 1)
			{
				result = "Sparring";
			}
			if (KJELLNJFNGO == 2)
			{
				result = "Footwork";
			}
			if (KJELLNJFNGO == 3)
			{
				result = "Striking";
			}
			if (KJELLNJFNGO == 4)
			{
				result = "Grappling";
			}
			if (KJELLNJFNGO == 5)
			{
				result = "Showmanship";
			}
			if (KJELLNJFNGO == 6)
			{
				result = "Weapons";
			}
		}
		return result;
	}

	public int LKGFCGHLFMI(int OOIKJBHDKDK, int HJDMCALMAOC = 0)
	{
		int num = 0;
		for (int i = 1; i <= size; i++)
		{
			if (segment[i].time == 0 || (segment[i].leftChar != OOIKJBHDKDK && segment[i].rightChar != OOIKJBHDKDK))
			{
				continue;
			}
			if (HJDMCALMAOC > 0)
			{
				if (segment[i].leftChar == HJDMCALMAOC || segment[i].rightChar == HJDMCALMAOC)
				{
					num = ((segment[i].winner != OOIKJBHDKDK) ? (-i) : i);
					break;
				}
				continue;
			}
			if (segment[i].leftChar == OOIKJBHDKDK)
			{
				num = segment[i].rightChar;
			}
			if (segment[i].rightChar == OOIKJBHDKDK)
			{
				num = segment[i].leftChar;
			}
			if (segment[i].winner != OOIKJBHDKDK)
			{
				num = -num;
			}
			break;
		}
		return num;
	}

	public float EHHFIMCNNDD()
	{
		float num = 0f;
		for (int i = 1; i <= size; i++)
		{
			if (segment[i].time != 0)
			{
				num += (float)segment[i].rating * LBLPJFDOICO(i);
			}
		}
		return num;
	}

	public void PIMGMPBCODM(int DCODOPDDJOA, int EDCMPAAEHFO = 6)
	{
		date = DCODOPDDJOA;
		size = EDCMPAAEHFO;
		segment = new Segment[size + 1];
		for (int i = 1; i <= size; i++)
		{
			segment[i] = new Segment();
			segment[i].id = i;
		}
		Debug.Log((object)("Resetting card at date" + DCODOPDDJOA + " with size=" + size));
	}

	public int KECOMKPCMFF()
	{
		int num = 0;
		for (int i = 1; i <= size; i++)
		{
			if (segment[i].time != 0)
			{
				num++;
			}
		}
		return num;
	}

	public int LPDAGHDFFOF()
	{
		int num = 0;
		int result = 0;
		for (int i = 1; i <= size; i++)
		{
			if (segment[i].time != 0 && segment[i].rating > num)
			{
				num = segment[i].rating;
				result = i;
			}
		}
		return result;
	}

	public int CMCNBOCGINF(int OOIKJBHDKDK)
	{
		int num = 0;
		for (int i = 1; i <= size; i++)
		{
			if (segment[i].leftChar == OOIKJBHDKDK)
			{
				num = segment[i].rightChar;
				if (segment[i].winner != OOIKJBHDKDK)
				{
					num = -num;
				}
			}
			if (segment[i].rightChar == OOIKJBHDKDK)
			{
				num = segment[i].leftChar;
				if (segment[i].winner != OOIKJBHDKDK)
				{
					num = -num;
				}
			}
		}
		return num;
	}

	public int OEKHKKECGNF()
	{
		int result = 0;
		for (int i = 1; i <= size; i++)
		{
			if (segment[i].leftChar > 0 && Characters.c[segment[i].leftChar].fed != Progress.fed)
			{
				result = Characters.c[segment[i].leftChar].fed;
			}
			if (segment[i].rightChar > 0 && Characters.c[segment[i].rightChar].fed != Progress.fed)
			{
				result = Characters.c[segment[i].rightChar].fed;
			}
		}
		return result;
	}

	public float LBLPJFDOICO(int IEGJLAHFINH)
	{
		float result = 0f;
		if (size == 10)
		{
			if (IEGJLAHFINH == 1)
			{
				result = 0.2f;
			}
			if (IEGJLAHFINH == 2 || IEGJLAHFINH == 3)
			{
				result = 0.15f;
			}
			if (IEGJLAHFINH >= 4 && IEGJLAHFINH <= 6)
			{
				result = 0.1f;
			}
			if (IEGJLAHFINH >= 7)
			{
				result = 0.05f;
			}
		}
		else
		{
			if (IEGJLAHFINH == 1)
			{
				result = 0.3f;
			}
			if (IEGJLAHFINH == 2 || IEGJLAHFINH == 3)
			{
				result = 0.2f;
			}
			if (IEGJLAHFINH >= 4)
			{
				result = 0.1f;
			}
		}
		return result;
	}

	public Segment FFDEILNOFON(int KCKBBFDBJMN, int NMDHAMNIDNJ)
	{
		int num = 1;
		for (int i = 1; i <= size; i++)
		{
			if (segment[i].leftChar != 0 || segment[i].rightChar != 0)
			{
				continue;
			}
			int num2 = 1;
			if (i == 1)
			{
				num2 = 0;
				if (KCKBBFDBJMN > 0)
				{
					Character character = Characters.c[KCKBBFDBJMN];
					if (character.FBIIPBMKAGK(1) > 0 || character.stat[1] >= Characters.fedData[character.fed].rating || character.stat[1] >= Characters.c[Characters.fedData[character.fed].champ[1, 1]].stat[1] || character.clause == 8)
					{
						num2 = 1;
					}
				}
				if (NMDHAMNIDNJ > 0)
				{
					Character character = Characters.c[NMDHAMNIDNJ];
					if (character.FBIIPBMKAGK(1) > 0 || character.stat[1] >= Characters.fedData[character.fed].rating || character.stat[1] >= Characters.c[Characters.fedData[character.fed].champ[1, 1]].stat[1] || character.clause == 8)
					{
						num2 = 1;
					}
				}
			}
			if (num2 > 0)
			{
				num = i;
				break;
			}
		}
		Debug.Log((object)("Identifying segment " + num + " as free for " + Characters.c[KCKBBFDBJMN].name));
		return segment[num];
	}

	public void MBGDIFJMIHA(int IFCNNDMIDPL)
	{
		Debug.Log((object)("Booking interpromotional card vs fed" + IFCNNDMIDPL));
		Roster roster = Characters.fedData[IFCNNDMIDPL];
		for (int i = 1; i <= size; i++)
		{
			segment[i].match = LLGKMFDLEJC(i);
			if (segment[i].time != 0)
			{
				continue;
			}
			if (i == 1)
			{
				segment[i].rightChar = roster.champ[1, 1];
			}
			if (i == 2)
			{
				segment[i].rightChar = roster.champ[2, 1];
			}
			if (i == 3)
			{
				segment[i].rightChar = roster.champ[4, 1];
			}
			if (i == 4)
			{
				segment[i].rightChar = roster.champ[3, 1];
			}
			if (i == 6)
			{
				segment[i].rightChar = roster.booker;
			}
			if (segment[i].rightChar == 0)
			{
				segment[i].rightChar = roster.LNODBEMGJCD();
			}
			if (segment[i].rightChar > 0)
			{
				segment[i].rightName = Characters.c[segment[i].rightChar].name;
				if (i == 3 && roster.champ[5, 1] > 0)
				{
					Segment obj = segment[i];
					obj.rightName = obj.rightName + " & " + Characters.c[roster.champ[5, 1]].name;
				}
				if (i <= 5)
				{
					Characters.c[segment[i].rightChar].health = 100f;
				}
			}
		}
	}
}

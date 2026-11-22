using System;
using UnityEngine;

[Serializable]
public class Roster
{
	public int id;

	public string name;

	public string shortName;

	public int size;

	public int[] roster;

	public int[,] champ;

	public string[,] champDate;

	public string[] beltName;

	public float[] beltR;

	public float[] beltG;

	public float[] beltB;

	public int booker;

	public int owner;

	public int territory;

	public float colourR;

	public float colourG;

	public float colourB;

	public float rating;

	public float oldRating;

	public int rank;

	public int oldRank;

	public int bank;

	public int home;

	public void DCBBAJADDFH()
	{
		int[] array = new int[6];
		if (champ != null)
		{
			array[0] = booker;
			for (int i = 1; i <= 5; i++)
			{
				array[i] = champ[i, 1];
			}
		}
		if (champ == null)
		{
			champ = new int[6, 11];
		}
		if (champDate == null)
		{
			champDate = new string[6, 11];
		}
		for (int i = 0; i <= 4; i++)
		{
			if ((id <= 0 || id >= Characters.no_feds) && (i != 0 || id <= 0))
			{
				continue;
			}
			int num = array[i];
			if (num == 0 || Characters.c[num].fed != id)
			{
				num = NCNHMBFKKPK(i);
			}
			if (id == 8 && i >= 4)
			{
				num = 0;
			}
			if (num <= 0)
			{
				continue;
			}
			int aJBBDOOCFDG = 0;
			if (i == 4)
			{
				aJBBDOOCFDG = array[5];
				if (num != array[i])
				{
					aJBBDOOCFDG = Characters.c[num].OOGMADLJNFA(-1);
				}
			}
			EGIGCIPNDCJ(i, num, aJBBDOOCFDG);
		}
	}

	public void PIMGMPBCODM(int APCLJHNGGFM, int JFBDIIPHOHJ = 0)
	{
		id = APCLJHNGGFM;
		beltName = new string[5] { "", "Heavyweight", "Middleweight", "Lightweight", "Tag Team" };
		beltR = new float[5];
		beltG = new float[5];
		beltB = new float[5];
		for (int i = 0; i <= 4; i++)
		{
			beltR[i] = 0f;
			beltG[i] = 0f;
			beltB[i] = 0f;
		}
		colourR = 0.5f;
		colourG = 0.5f;
		colourB = 0.5f;
		if (id == 0)
		{
			name = "Legends";
			shortName = "LEG";
			rating = 95f;
			home = 0;
		}
		if (id == 1)
		{
			name = "Wrestling Revolution";
			shortName = "WR";
			rating = 70f;
			home = 16;
			colourR = 1f;
			colourG = 0.8f;
			colourB = 0.1f;
			beltName[1] = "World";
			beltR[1] = 1f;
			beltG[1] = 0.25f;
			beltB[1] = 0.25f;
			beltName[2] = "Inter";
			beltR[2] = 0.6f;
			beltG[2] = 0.8f;
			beltB[2] = 1f;
			beltName[3] = "Lightweight";
			beltR[3] = 1f;
			beltG[3] = 0.5f;
			beltB[3] = 0.5f;
			beltName[4] = "Tag Team";
			beltR[4] = 1f;
			beltG[4] = 0.7f;
			beltB[4] = 0.4f;
		}
		if (id == 2)
		{
			name = "All American Wrestling";
			shortName = "AAW";
			rating = 90f;
			home = 7;
			colourR = 0.1f;
			colourG = 0.1f;
			colourB = 0.9f;
			beltName[1] = "World";
			beltName[2] = "United States";
			beltName[3] = "Women's";
		}
		if (id == 3)
		{
			name = "Strong Style Wrestling";
			shortName = "SSW";
			rating = 75f;
			home = 10;
			colourR = 0.75f;
			colourG = 0.5f;
			colourB = 1f;
			beltName[1] = "World";
			beltName[2] = "Television";
		}
		if (id == 4)
		{
			name = "Rising Sun Puroresu";
			shortName = "RSP";
			rating = 85f;
			home = 24;
			colourR = 1f;
			colourG = 0.5f;
			colourB = 0.1f;
			beltName[1] = "International";
			beltName[2] = "Super Junior";
			beltName[3] = "Joshi";
		}
		if (id == 5)
		{
			name = "Maple Leaf Grappling";
			shortName = "MLG";
			rating = 80f;
			home = 2;
			colourR = 0.9f;
			colourG = 0.9f;
			colourB = 0.9f;
			beltName[1] = "World";
			beltName[2] = "Television";
			beltName[3] = "Women's";
		}
		if (id == 6)
		{
			name = "Super Lucha Libre";
			shortName = "SLL";
			rating = 80f;
			home = 12;
			colourR = 0.1f;
			colourG = 0.9f;
			colourB = 0.1f;
			beltName[1] = "Heavyweight";
			beltName[2] = "Cruiserweight";
			beltName[3] = "Featherweight";
		}
		if (id == 7)
		{
			name = "Federation Online";
			shortName = "FedOn";
			rating = 90f;
			home = 8;
			colourR = 0.9f;
			colourG = 0.1f;
			colourB = 0.1f;
			beltName[1] = "Universal";
			beltName[2] = "Intercontinental";
			beltName[3] = "Women's";
		}
		if (id == 8)
		{
			name = "Weekend Warriors";
			shortName = "MMA";
			rating = 90f;
			home = 9;
			colourR = 0.5f;
			colourG = 0.5f;
			colourB = 0.5f;
		}
		if (id == 9)
		{
			name = "Wrestling School";
			shortName = "School";
			rating = 65f;
			home = 0;
			colourR = 0.6f;
			colourG = 0.4f;
			colourB = 0.2f;
			beltName[1] = "Post Graduate";
			beltR[1] = 1f;
			beltG[1] = 0.8f;
			beltB[1] = 0.1f;
			beltName[2] = "Under Graduate";
			beltR[2] = 0.6f;
			beltG[2] = 0.4f;
			beltB[2] = 0.2f;
			beltName[3] = "Co Ed";
			beltR[3] = 1f;
			beltG[3] = 1f;
			beltB[3] = 1f;
			beltName[4] = "Group Project";
			beltR[4] = 0f;
			beltG[4] = 0f;
			beltB[4] = 0f;
		}
		if (id == 10)
		{
			name = "Hollywood";
			shortName = "Hollywood";
			rating = 95f;
			home = 9;
		}
		oldRating = rating;
		rank = id;
		oldRank = rank;
		bank = PAPKCMOKNIM(rating);
		if (JFBDIIPHOHJ > 0)
		{
			size = 0;
			roster = new int[Characters.fedLimit + 1];
		}
	}

	public int LNODBEMGJCD()
	{
		if (size > 0)
		{
			return roster[NAEEIFNFBBO.PMEEFNOLAGF(1, size)];
		}
		return 0;
	}

	public void EGIGCIPNDCJ(int NKEDCLBOOMJ, int GOOKPABIPBC, int AJBBDOOCFDG = 0)
	{
		if (GOOKPABIPBC <= 0)
		{
			return;
		}
		Character character = Characters.c[GOOKPABIPBC];
		if ((NKEDCLBOOMJ > 3 || champ[NKEDCLBOOMJ, 1] == GOOKPABIPBC) && (NKEDCLBOOMJ < 4 || character.FBIIPBMKAGK(4) != 0) && (NKEDCLBOOMJ < 4 || AJBBDOOCFDG <= 0 || Characters.c[AJBBDOOCFDG].FBIIPBMKAGK(4) != 0))
		{
			return;
		}
		for (int num = 10; num >= 2; num--)
		{
			champ[NKEDCLBOOMJ, num] = champ[NKEDCLBOOMJ, num - 1];
			if (NKEDCLBOOMJ == 4)
			{
				champ[NKEDCLBOOMJ + 1, num] = champ[NKEDCLBOOMJ + 1, num - 1];
			}
			champDate[NKEDCLBOOMJ, num] = champDate[NKEDCLBOOMJ, num - 1];
		}
		champ[NKEDCLBOOMJ, 1] = GOOKPABIPBC;
		if (NKEDCLBOOMJ == 0)
		{
			booker = GOOKPABIPBC;
		}
		if (NKEDCLBOOMJ == 4)
		{
			champ[NKEDCLBOOMJ + 1, 1] = AJBBDOOCFDG;
		}
		champDate[NKEDCLBOOMJ, 1] = Progress.CNAMECMHPLK(Progress.date, Progress.year, 0);
		if (NAEEIFNFBBO.CBMHGKFFHJE == 1 && (GOOKPABIPBC == Characters.wrestler || AJBBDOOCFDG == Characters.wrestler) && NKEDCLBOOMJ >= 1 && NKEDCLBOOMJ <= 4 && character.fed > 0)
		{
			Progress.titles[character.fed, NKEDCLBOOMJ]++;
			Progress.trophies[character.fed, NKEDCLBOOMJ]++;
			Debug.Log("Recording title #" + Progress.titles[character.fed, NKEDCLBOOMJ] + " for star at fed=" + character.fed);
		}
	}

	public int NCNHMBFKKPK(int NKEDCLBOOMJ)
	{
		int num = 0;
		int num2 = 0;
		int num3 = 0;
		float num4 = 90f;
		do
		{
			num = LNODBEMGJCD();
			Character character = Characters.c[num];
			num3 = 1;
			num2++;
			if (NKEDCLBOOMJ == 0)
			{
				if (num4 > 60f)
				{
					num4 = 60f;
				}
				if ((float)NAEEIFNFBBO.PMEEFNOLAGF(0, character.KKONGLJPBAG()) < num4)
				{
					num3 = 0;
					num4 -= 1f;
				}
				if (num == booker)
				{
					num3 = 0;
				}
				if (character.role == 1 && NAEEIFNFBBO.PMEEFNOLAGF(0, 4) > 0)
				{
					num3 = 0;
				}
			}
			if (NKEDCLBOOMJ == 1 && UnityEngine.Random.Range(50f, num4) > character.FOOLOEEKEAJ(1))
			{
				num3 = 0;
				num4 -= 1f;
			}
			if (NKEDCLBOOMJ == 2 && UnityEngine.Random.Range(50f, num4) > (character.stat[3] + character.stat[4]) / 2f)
			{
				num3 = 0;
				num4 -= 1f;
			}
			if (NKEDCLBOOMJ == 3 && character.gender == 0 && NAEEIFNFBBO.PMEEFNOLAGF(0, 10) > 0)
			{
				num3 = 0;
			}
			if (NKEDCLBOOMJ >= 4)
			{
				if (character.relationship[2] == 0 && NAEEIFNFBBO.PMEEFNOLAGF(0, 3) > 0)
				{
					num3 = 0;
				}
				if (character.relationship[2] + character.relationship[3] == 0 && NAEEIFNFBBO.PMEEFNOLAGF(0, 1) > 0)
				{
					num3 = 0;
				}
				if (character.relationship[1] + character.relationship[2] + character.relationship[3] == 0 && NAEEIFNFBBO.PMEEFNOLAGF(0, 1) > 0)
				{
					num3 = 0;
				}
			}
			if (character.BENEBMIOFBD(NKEDCLBOOMJ) == 0)
			{
				num3 = 0;
			}
			if (character.FBIIPBMKAGK() > 0)
			{
				num3 = 0;
			}
			if (NKEDCLBOOMJ > 0 && character.role != 1)
			{
				num3 = 0;
			}
			if (character.id == Characters.wrestler || character.id == Characters.booker)
			{
				num3 = 0;
			}
		}
		while (num2 < 100 && num3 == 0);
		return num;
	}

	public float MIDHGBFOMOH(int DLMLPINGCBA)
	{
		float num = 0f;
		float num2 = 0f;
		for (int i = 1; i <= size; i++)
		{
			if (roster[i] > 0)
			{
				Character character = Characters.c[roster[i]];
				if (DLMLPINGCBA == 0)
				{
					num += character.health;
				}
				if (DLMLPINGCBA >= 1 && DLMLPINGCBA <= 6)
				{
					num += character.stat[DLMLPINGCBA];
				}
				if (DLMLPINGCBA == 7)
				{
					num += character.FOOLOEEKEAJ();
				}
				if (DLMLPINGCBA == 8)
				{
					num += (float)character.KKONGLJPBAG();
				}
				num2 += 1f;
			}
		}
		if (num2 > 0f)
		{
			num /= num2;
		}
		return num;
	}

	public int DGFCCGOPALO(int GOOKPABIPBC)
	{
		int result = 0;
		for (int i = 1; i <= size; i++)
		{
			if (roster[i] == GOOKPABIPBC)
			{
				result = i;
				break;
			}
		}
		return result;
	}

	public int PAPKCMOKNIM(float NCEMHKIMGOH)
	{
		NCEMHKIMGOH -= 40f;
		float num = NCEMHKIMGOH * NCEMHKIMGOH * NCEMHKIMGOH;
		num *= NCEMHKIMGOH * 0.05f;
		if (id == 10)
		{
			num *= 2f;
		}
		if (id == 0)
		{
			num = 0f;
		}
		return NAEEIFNFBBO.HCAHNIBLCMI(Mathf.RoundToInt(num), 100);
	}

	public void FPLEDLCKLCA(float NAPNCLOFBEM, int IFAMGHMFPIB)
	{
		if (NAPNCLOFBEM > 99f)
		{
			NAPNCLOFBEM = 99f;
		}
		if (NAPNCLOFBEM < 60f)
		{
			NAPNCLOFBEM = 60f;
		}
		float t = 0.1f;
		if (IFAMGHMFPIB >= 2)
		{
			t = 0.2f;
		}
		float num = Mathf.Lerp(rating, NAPNCLOFBEM, t);
		if ((IFAMGHMFPIB == 5 || IFAMGHMFPIB == 6) && num < 99f)
		{
			num += 1f;
		}
		if (NAPNCLOFBEM > rating && num < rating + 1f && rating < 99f)
		{
			num = rating + 1f;
		}
		if (NAPNCLOFBEM < rating && num > rating - 1f && rating > 60f)
		{
			num = rating - 1f;
		}
		rating = num;
	}

	public int GJOGCKNBPIM()
	{
		int num = 0;
		int num2 = 0;
		int num3;
		do
		{
			num3 = LNODBEMGJCD();
			Character character = Characters.c[num3];
			num2++;
			num = 1;
			if (character.absent != 0 || character.injury != 0 || character.role != 1)
			{
				num = 0;
			}
			if (num2 < 50 && (character.worked > 0 || character.health < 50f))
			{
				num = 0;
			}
		}
		while (num2 < 100 && num == 0);
		return num3;
	}

	public int GOJBCMJNOLL(int NDKKDMKCDBH = 0)
	{
		int num = 0;
		for (int i = 1; i <= size; i++)
		{
			if (roster[i] <= 0)
			{
				continue;
			}
			Character character = Characters.c[roster[i]];
			if (NDKKDMKCDBH > 0)
			{
				if ((character.worked != 0 || character.clause == 4 || (character.injury != 0 && character.clause == 5)) && character.absent >= 0)
				{
					if (character.worked == 0)
					{
						num += character.salary;
					}
					if (character.worked > 0)
					{
						num += character.salary * character.worked;
					}
					if (character.worked < 0)
					{
						num += character.salary / 2;
					}
				}
			}
			else
			{
				num += character.salary;
			}
		}
		return num;
	}

	public int ENILFPLDMFM(int BOHABCMHGMB = 0)
	{
		int num = 0;
		for (int i = 1; i <= size; i++)
		{
			if (roster[i] > 0 && Characters.c[roster[i]].gender > 0)
			{
				num++;
			}
		}
		if (BOHABCMHGMB > 0)
		{
			num = Mathf.RoundToInt((float)num / (float)size * 100f);
		}
		return num;
	}

	public int CEHILACADNN(int BOHABCMHGMB = 0)
	{
		int num = 0;
		for (int i = 1; i <= size; i++)
		{
			if (roster[i] > 0 && Characters.c[roster[i]].heel == 0)
			{
				num++;
			}
		}
		if (BOHABCMHGMB > 0)
		{
			num = Mathf.RoundToInt((float)num / (float)size * 100f);
		}
		return num;
	}

	public int GEEEKGNBGKD(int FIEMGOLBHIO)
	{
		int num = 0;
		int num2 = 0;
		int num3 = 1;
		do
		{
			num = LNODBEMGJCD();
			Character character = Characters.c[num];
			num2++;
			num3 = 1;
			if (character.role != FIEMGOLBHIO)
			{
				num3 = 0;
			}
			if (FIEMGOLBHIO == 3 && character.role != 1 && NAEEIFNFBBO.PMEEFNOLAGF(0, 2) == 0)
			{
				num3 = 1;
			}
			if (FIEMGOLBHIO == 3 && num == booker && (id == Characters.school || (NAEEIFNFBBO.CBMHGKFFHJE == 2 && id == Progress.fed)))
			{
				num3 = 1;
			}
			if (FIEMGOLBHIO == 3 && NAEEIFNFBBO.CBMHGKFFHJE == 1 && character.FCLMBNCBFLE(Characters.star) != 0)
			{
				num3 = 0;
			}
		}
		while (num2 < size * 2 && num > 0 && num3 == 0);
		if (num3 == 0)
		{
			num = 0;
		}
		return num;
	}

	public void BIDMDHABIGJ(int GOOKPABIPBC)
	{
		int num = DGFCCGOPALO(GOOKPABIPBC);
		if (num > 0)
		{
			for (int i = num; i < size; i++)
			{
				roster[i] = roster[i + 1];
			}
			size--;
		}
	}
}

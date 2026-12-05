using System;
using UnityEngine;

[Serializable]
public class Character
{
	public int id;

	public int player;

	public string name;

	public float voice = 1f;

	public int role = 1;

	public int heel;

	public int team;

	public string teamName;

	public int music = 2;

	public int light;

	public int prop;

	public int pyro;

	public float musicSpeed = 1f;

	public int gender;

	public float height = 1f;

	public int age = 18;

	public float headSize;

	public float bodyMass;

	public float muscleMass;

	public float armMass;

	public float legMass;

	public Costume[] costume = new Costume[4];

	public int[] scar = new int[17];

	public int costumeChange = 1;

	public float[] stat = new float[7];

	public float[] oldStat = new float[7];

	public float[] newStat = new float[7];

	public float health = 100f;

	public float spirit = 50f;

	public int injury;

	public int injuryTime;

	public int dead;

	public int absent;

	public int worked;

	public int news;

	public int worth;

	public int contract;

	public int salary;

	public int clause;

	public int fed = 1;

	public int oldFed;

	public int[] experience = new int[Characters.no_feds + 1];

	public int[] relationship = new int[7];

	public int negotiated;

	public int agreement;

	public int[] moveFront = new int[17];

	public int[] moveBack = new int[9];

	public int[] moveGround = new int[7];

	public int[] moveAttack = new int[9];

	public int[] moveCrush = new int[9];

	public int[] taunt = new int[4];

	public int tauntWave = 178;

	public int tauntHandshake;

	public int stance;

	public int location;

	public float x;

	public float y;

	public float z;

	public int platform;

	public int seat;

	public int anim;

	public int promo;

	public int promoVariable;

	public int home;

	public float angle;

	public int toilet;

	public int grudge;

	public int possessive;

	public int cuffed;

	public int NIJHIIEIBHI(int JGOOFGHCOFP = 1)
	{
		int num = 0;
		for (int i = 1; i <= Characters.no_chars; i++)
		{
			if (id != i)
			{
				if (JGOOFGHCOFP > 0 && FCLMBNCBFLE(i) > 0)
				{
					num++;
				}
				if (JGOOFGHCOFP < 0 && FCLMBNCBFLE(i) < 0)
				{
					num++;
				}
			}
		}
		return num;
	}

	public void DADEOGCFAAN(int GKNIAFAOLJK, int PKBFPMCEHCM, int FPMKDDJHELJ = 1)
	{
		if (NAEEIFNFBBO.CBMHGKFFHJE <= 0)
		{
			return;
		}
		if (FPMKDDJHELJ > 0)
		{
			if (PKBFPMCEHCM > 0)
			{
				relationship[3] = GKNIAFAOLJK;
				Characters.c[GKNIAFAOLJK].relationship[3] = id;
				if (relationship[4] == GKNIAFAOLJK)
				{
					relationship[4] = 0;
				}
				if (Characters.c[GKNIAFAOLJK].relationship[4] == id)
				{
					Characters.c[GKNIAFAOLJK].relationship[4] = 0;
				}
			}
			if (PKBFPMCEHCM < 0)
			{
				relationship[4] = GKNIAFAOLJK;
				Characters.c[GKNIAFAOLJK].relationship[4] = id;
				for (int i = 1; i <= 3; i++)
				{
					if (relationship[i] == GKNIAFAOLJK)
					{
						relationship[i] = 0;
					}
					if (Characters.c[GKNIAFAOLJK].relationship[i] == id)
					{
						Characters.c[GKNIAFAOLJK].relationship[i] = 0;
					}
				}
				if (teamName == Characters.c[GKNIAFAOLJK].teamName)
				{
					teamName = "";
					Characters.c[GKNIAFAOLJK].teamName = "";
				}
			}
			if (PKBFPMCEHCM == 0)
			{
				for (int j = 1; j <= 4; j++)
				{
					if (relationship[j] == GKNIAFAOLJK)
					{
						relationship[j] = 0;
					}
					if (Characters.c[GKNIAFAOLJK].relationship[j] == id)
					{
						Characters.c[GKNIAFAOLJK].relationship[j] = 0;
					}
				}
			}
			if (PKBFPMCEHCM >= 0)
			{
				if (grudge == GKNIAFAOLJK)
				{
					grudge = 0;
				}
				if (Characters.c[GKNIAFAOLJK].grudge == id)
				{
					Characters.c[GKNIAFAOLJK].grudge = 0;
				}
			}
		}
		if (FPMKDDJHELJ == 0 || NAEEIFNFBBO.CBMHGKFFHJE == 1)
		{
			if (PKBFPMCEHCM > 0)
			{
				relationship[5] = GKNIAFAOLJK;
				Characters.c[GKNIAFAOLJK].relationship[5] = id;
				if (relationship[6] == GKNIAFAOLJK)
				{
					relationship[6] = 0;
				}
				if (Characters.c[GKNIAFAOLJK].relationship[6] == id)
				{
					Characters.c[GKNIAFAOLJK].relationship[6] = 0;
				}
			}
			if (PKBFPMCEHCM < 0)
			{
				relationship[6] = GKNIAFAOLJK;
				Characters.c[GKNIAFAOLJK].relationship[6] = id;
				if (relationship[5] == GKNIAFAOLJK)
				{
					relationship[5] = 0;
				}
				if (Characters.c[GKNIAFAOLJK].relationship[5] == id)
				{
					Characters.c[GKNIAFAOLJK].relationship[5] = 0;
				}
			}
			if (PKBFPMCEHCM == 0)
			{
				for (int k = 5; k <= 6; k++)
				{
					if (relationship[k] == GKNIAFAOLJK)
					{
						relationship[k] = 0;
					}
					if (Characters.c[GKNIAFAOLJK].relationship[k] == id)
					{
						Characters.c[GKNIAFAOLJK].relationship[k] = 0;
					}
				}
			}
		}
		if (LIPNHOMGGHF.FAKHAFKOBPB == 50 && player > 0 && player <= NJBJIIIACEP.NBBBLJDBLNM && Characters.c[GKNIAFAOLJK].player > 0 && Characters.c[GKNIAFAOLJK].player <= NJBJIIIACEP.NBBBLJDBLNM && PKBFPMCEHCM > 0)
		{
			NJBJIIIACEP.OAAMGFLINOB[player].CJLFJNJJKOA[Characters.c[GKNIAFAOLJK].player] = 1;
			NJBJIIIACEP.OAAMGFLINOB[Characters.c[GKNIAFAOLJK].player].CJLFJNJJKOA[player] = 1;
		}
	}

	public int DJMELGAHFHF()
	{
		int num = 0;
		int num2 = 0;
		do
		{
			num = NAEEIFNFBBO.PMEEFNOLAGF(1, Characters.no_chars);
			int num3 = NAEEIFNFBBO.PMEEFNOLAGF(0, 3);
			if (num3 > 0 && relationship[num3] > 0)
			{
				num = relationship[num3];
			}
			Character character = Characters.c[num];
			num2 = 1;
			if (num == id || num == Characters.star)
			{
				num2 = 0;
			}
			if (character.fed == 0 || character.dead != 0)
			{
				num2 = 0;
			}
		}
		while (num2 == 0);
		return num;
	}

	public int KKONGLJPBAG()
	{
		if (NAEEIFNFBBO.CBMHGKFFHJE > 0 && NAEEIFNFBBO.PLCMIONCNKP > 0)
		{
			return age + Progress.years;
		}
		return age;
	}

	public int HGBGOLKDAHD()
	{
		int result = 0;
		if (LIPNHOMGGHF.FAKHAFKOBPB == 11 || LIPNHOMGGHF.FAKHAFKOBPB == 20)
		{
			if (NAEEIFNFBBO.CBMHGKFFHJE > 0 && absent != 0)
			{
				result = -1;
			}
			if (NAEEIFNFBBO.CBMHGKFFHJE > 0 && dead > 0)
			{
				result = -1;
			}
			if (NAEEIFNFBBO.CBMHGKFFHJE == 2 && LIPNHOMGGHF.FAKHAFKOBPB == 20 && fed != Progress.fed && id == Characters.fedData[Progress.fed].champ[1, 1])
			{
				result = -1;
			}
			if (Progress.charUnlock[id] == 0 && (NAEEIFNFBBO.CBMHGKFFHJE != 2 || fed != Progress.fed || fed == 0 || LIPNHOMGGHF.BCKLOCJPIMD == 3))
			{
				result = 1;
			}
		}
		if (LIPNHOMGGHF.FAKHAFKOBPB == 27 && Progress.charUnlock[id] == 0)
		{
			result = 1;
		}
		return result;
	}

	public void GPKKLIIIENE()
	{
		worth = BKKEKEGBAGJ();
		worth = Mathf.RoundToInt((float)worth * Random.Range(0.9f, 1.1f));
		salary = Mathf.RoundToInt((float)worth * Random.Range(0.9f, 1.1f));
		contract = NAEEIFNFBBO.PMEEFNOLAGF(4, 48);
		if (NEGAFEHECNL.LODPJDDLEKI != 1660 && (fed == 0 || (fed >= Characters.school && Characters.fedData[fed].booker != id) || fed == Characters.no_feds))
		{
			contract = 0;
		}
		clause = NAEEIFNFBBO.PMEEFNOLAGF(HJMNFNHBABO.LKJAHIGCCIF, HJMNFNHBABO.FKKCKHCBABH);
		if (clause > 0 && HJMNFNHBABO.ABOFMHEDFLI(this, fed, clause) == 0)
		{
			clause = 0;
		}
		if (clause >= 6 && clause <= 8 && NAEEIFNFBBO.PMEEFNOLAGF(0, 1) == 0)
		{
			clause = 0;
		}
		salary = NAEEIFNFBBO.HCAHNIBLCMI(salary, 100);
		if (fed == Characters.school && id != Characters.fedData[fed].booker)
		{
			salary = 0;
			contract = 0;
			clause = 1;
		}
	}

	public string BEMDBFHJFAB(int AJBBDOOCFDG = 0, int IGICONBADJG = 1)
	{
		string text = name;
		if (AJBBDOOCFDG != 0 && AJBBDOOCFDG != id)
		{
			text = name + "'s Team";
		}
		if (AJBBDOOCFDG > 0 && AJBBDOOCFDG != id)
		{
			text = name + " & " + Characters.c[AJBBDOOCFDG].name;
			if (text.Length >= 30 && IGICONBADJG > 0)
			{
				text = HLCNDKJOKPN(1) + " & " + Characters.c[AJBBDOOCFDG].HLCNDKJOKPN(1);
				if (HLCNDKJOKPN(1) == Characters.c[AJBBDOOCFDG].HLCNDKJOKPN(1))
				{
					text = HLCNDKJOKPN() + " & " + Characters.c[AJBBDOOCFDG].HLCNDKJOKPN();
				}
			}
		}
		if (AJBBDOOCFDG != 0 && AJBBDOOCFDG != id)
		{
			if (AJBBDOOCFDG < 0)
			{
				AJBBDOOCFDG = Mathf.Abs(AJBBDOOCFDG);
			}
			if (Characters.c[AJBBDOOCFDG].teamName != "")
			{
				text = Characters.c[AJBBDOOCFDG].teamName;
			}
			if (teamName != "")
			{
				text = teamName;
			}
		}
		return text;
	}

	public string GOJPNIJDBJO(int ECMNFCGEPDJ = 0)
	{
		string result = name;
		if (ECMNFCGEPDJ > 0 && ECMNFCGEPDJ != id)
		{
			Character character = Characters.c[ECMNFCGEPDJ];
			int num = FCLMBNCBFLE(character.id);
			if (num > 0)
			{
				result = HLCNDKJOKPN();
			}
			if (num < 0)
			{
				result = HLCNDKJOKPN(1);
			}
		}
		return result;
	}

	public float FOOLOEEKEAJ(int HJBJOPDNOHH = 0)
	{
		float num = 0f;
		for (int i = 1; i <= 5; i++)
		{
			num += stat[i];
			if (HJBJOPDNOHH == i)
			{
				num += stat[i] * 3f;
			}
		}
		if (HJBJOPDNOHH > 0)
		{
			return num / 8f;
		}
		return num / 5f;
	}

	public void ELAJAIDPJAD(DFOGOCNBECG OAAMGFLINOB)
	{
		if (OAAMGFLINOB.AHBNKMMMGFI >= 0f)
		{
			location = World.location;
			x = OAAMGFLINOB.NJDGEELLAKG;
			y = OAAMGFLINOB.FNNBCDPJBIO;
			z = OAAMGFLINOB.BMFDFFLPBOJ;
		}
		else if (location == World.location)
		{
			location = 0;
		}
		angle = OAAMGFLINOB.MPFFANIIEDG;
		platform = OAAMGFLINOB.NELODEMHJHN;
		if (OAAMGFLINOB.NELODEMHJHN > 0)
		{
			platform = HAPFAOIMGOL.OMOGPIJGMKO[OAAMGFLINOB.NELODEMHJHN].LDMGKMEGLIN;
		}
		seat = OAAMGFLINOB.OHLENIHCHAP;
		if (OAAMGFLINOB.LENLLJGGCCF > 0 && OAAMGFLINOB.LENLLJGGCCF <= JFLEBEBCGFA.LLODPDKEEJG)
		{
			possessive = JFLEBEBCGFA.HLLBCKILNNG[OAAMGFLINOB.LENLLJGGCCF].LDMGKMEGLIN;
		}
		dead = OAAMGFLINOB.DMEDPMIPBAO;
		health = OAAMGFLINOB.DDGDGJAKPIA;
		if (OAAMGFLINOB.PGJEOKAEPCL != 0 && injuryTime == 0)
		{
			injuryTime = 2;
		}
		injury = OAAMGFLINOB.PGJEOKAEPCL;
		if (injury == 0)
		{
			injuryTime = 0;
		}
		for (int i = 1; i <= 16; i++)
		{
			scar[i] = OAAMGFLINOB.GEPLNBJEDLH[i];
		}
		toilet = (int)OAAMGFLINOB.ALDNLNHJADO;
		cuffed = (int)OAAMGFLINOB.MIJBBKOFMDI;
		spirit = OAAMGFLINOB.BBBGPIILOBB / 10f;
		if (OAAMGFLINOB.LLGHFGNMCGF < 0f)
		{
			spirit = OAAMGFLINOB.LLGHFGNMCGF;
		}
		if (OAAMGFLINOB.LLGHFGNMCGF > 0f)
		{
			spirit = 100f + OAAMGFLINOB.LLGHFGNMCGF;
		}
		anim = 0;
		int num = OAAMGFLINOB.KFHGMKAKGDC();
		if (num == 2)
		{
			anim = 996;
		}
		if (num == 3)
		{
			anim = 994;
		}
		if (num == 4)
		{
			anim = 991;
		}
		if (num == 5)
		{
			anim = 990;
		}
		if (OAAMGFLINOB.NLDPMDNKGIC == 25 || OAAMGFLINOB.NLDPMDNKGIC == 28 || OAAMGFLINOB.NLDPMDNKGIC == 50 || OAAMGFLINOB.NLDPMDNKGIC == 90 || OAAMGFLINOB.NLDPMDNKGIC == 950 || OAAMGFLINOB.NLDPMDNKGIC == 960 || OAAMGFLINOB.NLDPMDNKGIC == 980)
		{
			anim = OAAMGFLINOB.NLDPMDNKGIC;
		}
		if (OAAMGFLINOB.NLDPMDNKGIC == 54)
		{
			anim = 995;
		}
		if (OAAMGFLINOB.NLDPMDNKGIC == 55)
		{
			anim = 54;
		}
		if (OAAMGFLINOB.NLDPMDNKGIC == 959)
		{
			anim = 960;
		}
		GLPGLJAJJOP.CIANHEGIANJ = 1;
	}

	public int CAGBADHDFEF(int GKNIAFAOLJK)
	{
		int result = 0;
		int num = 0;
		do
		{
			int num2 = NAEEIFNFBBO.PMEEFNOLAGF(0, 5);
			num++;
			if (num2 <= 1 && salary > Characters.c[GKNIAFAOLJK].salary)
			{
				result = 1;
			}
			if (num2 == 2 && contract > 0 && contract > Characters.c[GKNIAFAOLJK].contract && NAEEIFNFBBO.PMEEFNOLAGF(0, 1) == 0)
			{
				result = num2;
			}
			if (num2 == 3 && contract > 0 && contract < Characters.c[GKNIAFAOLJK].contract && NAEEIFNFBBO.PMEEFNOLAGF(0, 1) == 0)
			{
				result = num2;
			}
			if (num2 == 4 && clause > 0 && Characters.c[GKNIAFAOLJK].clause <= 0)
			{
				result = num2;
			}
			if (num2 == 5 && clause >= 0 && Characters.c[GKNIAFAOLJK].clause < 0)
			{
				result = num2;
			}
		}
		while (num < 10);
		return result;
	}

	public void HOIEFGAPONH(int CHGGBAODFLD)
	{
		Debug.Log((object)("Attempting to trade " + name + " from fed=" + fed + " to newFed=" + CHGGBAODFLD));
		if (fed == CHGGBAODFLD || Characters.fedData[CHGGBAODFLD].size >= Characters.fedLimit)
		{
			return;
		}
		Debug.Log((object)("Leaving fed" + fed));
		if (fed >= 0)
		{
			oldFed = fed;
			Characters.fedData[fed].BIDMDHABIGJ(id);
		}
		else
		{
			oldFed = CHGGBAODFLD;
		}
		Characters.fedData[CHGGBAODFLD].size++;
		Characters.fedData[CHGGBAODFLD].roster[Characters.fedData[CHGGBAODFLD].size] = id;
		fed = CHGGBAODFLD;
		GPKKLIIIENE();
		if (oldFed == Characters.school && Random.Range(50f, Characters.fedData[CHGGBAODFLD].rating) > stat[1])
		{
			clause = NAEEIFNFBBO.PMEEFNOLAGF(HJMNFNHBABO.LKJAHIGCCIF, -1);
		}
		agreement = 0;
		if (NAEEIFNFBBO.CBMHGKFFHJE > 0 && id == Characters.star)
		{
			FFCEGMEAIBP.LAJPKLHLDDJ = 0;
			FFCEGMEAIBP.HNOLAHDEFDK = 0;
			if (CHGGBAODFLD == Characters.school)
			{
				IMMIIDECGCF(1, (40f - stat[1]) / 100f);
			}
			if (Progress.trophies[CHGGBAODFLD, 0] < 1)
			{
				Progress.trophies[CHGGBAODFLD, 0] = 1;
			}
			if (NAEEIFNFBBO.CBMHGKFFHJE == 1 && (Progress.progress > 10 || (LIPNHOMGGHF.FAKHAFKOBPB == 50 && FFCEGMEAIBP.LOBDMDPMFLK != 0)))
			{
				Progress.NNNGBPGMGFI(Progress.date + 1);
			}
			else
			{
				Progress.NNNGBPGMGFI(Progress.date);
				Progress.territory[Progress.date] = Atlas.IEAIDIKOFGA(fed);
			}
			if (NAEEIFNFBBO.CBMHGKFFHJE == 1 && Progress.progress == 10)
			{
				if (Progress.hours < Progress.callTime)
				{
					Progress.progress = 9;
				}
				else
				{
					Progress.show[Progress.date] = 0;
				}
			}
			if (NAEEIFNFBBO.CBMHGKFFHJE == 1 && Progress.progress <= 10)
			{
				int num = Progress.EECNBHBIHGG();
				if (experience[fed] < 1)
				{
					experience[fed] = 1;
					int num2 = NAEEIFNFBBO.PMEEFNOLAGF(0, 2);
					if (fed != Characters.school && num2 == 1)
					{
						Progress.promo[num] = -1016;
					}
					if (fed <= Characters.school && num2 == 2)
					{
						Progress.promo[num] = 1014;
					}
				}
				else
				{
					int num2 = NAEEIFNFBBO.PMEEFNOLAGF(0, 3);
					if (Characters.fedData[fed].rating < Characters.fedData[oldFed].rating || fed == Characters.school)
					{
						if (num2 == 0)
						{
							Progress.promo[num] = -NAEEIFNFBBO.PMEEFNOLAGF(1107, 1108);
						}
						if (num2 == 1)
						{
							Progress.promo[num] = NAEEIFNFBBO.PMEEFNOLAGF(1109, 1110);
						}
					}
					if (fed != Characters.school && num2 == 2)
					{
						Progress.promo[num] = -1111;
					}
					if (fed != Characters.school && num2 == 3)
					{
						Progress.promo[num] = 1112;
					}
				}
				if (fed != Characters.school && NAEEIFNFBBO.PMEEFNOLAGF(0, 3) == 0 && (heel > 0 || NAEEIFNFBBO.PMEEFNOLAGF(0, 1) == 0))
				{
					Progress.promo[num] = 1015;
				}
				if (oldFed == Characters.no_feds && NAEEIFNFBBO.PMEEFNOLAGF(0, 1) == 0)
				{
					Progress.promo[num] = NAEEIFNFBBO.CFPJBJFFJFH(1071, -1072);
				}
			}
			if (NAEEIFNFBBO.CBMHGKFFHJE == 1)
			{
				NEGAFEHECNL.PCMJIACMFFN(1733, 0, CHGGBAODFLD);
				NEGAFEHECNL.PCMJIACMFFN(1734, 0, oldFed);
				if (id != 58 && Characters.c[58].fed == CHGGBAODFLD && Characters.c[58].promo == 0)
				{
					Characters.c[58].promo = 1745;
					Characters.c[58].promoVariable = Characters.c[Characters.wrestler].moveFront[0];
				}
				if (CHGGBAODFLD == Characters.school)
				{
					FEPCOMKLPLD(-50f);
				}
			}
			if (Progress.missionClient == Characters.fedData[oldFed].booker)
			{
				Progress.mission = 0;
			}
			if (Progress.missionClient == Characters.fedData[oldFed].owner)
			{
				Progress.mission = 0;
			}
		}
		if (NAEEIFNFBBO.CBMHGKFFHJE > 0 && id == Progress.missionClient)
		{
			if (Progress.missionClient == Characters.fedData[oldFed].booker)
			{
				Progress.mission = 0;
			}
			if (Progress.missionClient == Characters.fedData[oldFed].owner)
			{
				Progress.mission = 0;
			}
		}
		if (CHGGBAODFLD == 0 && Progress.charUnlock[id] < 1)
		{
			Progress.charUnlock[id] = 1;
		}
		if (NAEEIFNFBBO.CBMHGKFFHJE == 2)
		{
			GLPGLJAJJOP.CIANHEGIANJ = 1;
		}
		Debug.Log((object)("Adding character" + id + " to slot" + Characters.fedData[CHGGBAODFLD].size + " of fed" + CHGGBAODFLD));
	}

	public int GPFPPJEOJPE(int IPAHPEIKGPE = 69)
	{
		int result = 0;
		for (int i = 1; i < JFLEBEBCGFA.LOHDDEFHOIF.Length; i++)
		{
			if (JFLEBEBCGFA.LOHDDEFHOIF[i].holder == id)
			{
				if (IPAHPEIKGPE <= 0 && JFLEBEBCGFA.LOHDDEFHOIF[i].wear == 13)
				{
					result = i;
					break;
				}
				if (IPAHPEIKGPE == 1 && JFLEBEBCGFA.LOHDDEFHOIF[i].wear == 10)
				{
					result = i;
					break;
				}
				if (IPAHPEIKGPE == 2 && JFLEBEBCGFA.LOHDDEFHOIF[i].wear >= 1 && JFLEBEBCGFA.LOHDDEFHOIF[i].wear <= 2)
				{
					result = i;
					break;
				}
				if (IPAHPEIKGPE == 69)
				{
					result = i;
					break;
				}
			}
		}
		return result;
	}

	public void HLCNIAPDBLG()
	{
		moveFront = new int[17];
		moveFront[0] = 237;
		moveFront[1] = 240;
		moveFront[2] = 263;
		moveFront[3] = 263;
		moveFront[4] = 295;
		moveFront[5] = 241;
		moveFront[6] = 215;
		moveFront[7] = 216;
		moveFront[8] = 214;
		moveFront[9] = 280;
		moveFront[10] = 242;
		moveFront[11] = 242;
		moveFront[12] = 214;
		moveFront[13] = 280;
		moveFront[14] = 280;
		moveFront[15] = 280;
		moveFront[16] = 512;
		moveBack = new int[9];
		moveBack[0] = 330;
		moveBack[1] = 317;
		moveBack[2] = 330;
		moveBack[3] = 317;
		moveBack[4] = 331;
		moveBack[5] = 317;
		moveBack[6] = 330;
		moveBack[7] = 331;
		moveBack[8] = 330;
		moveGround = new int[7];
		moveGround[1] = 412;
		moveGround[2] = 412;
		moveGround[3] = 413;
		moveGround[4] = 452;
		moveGround[5] = 452;
		moveGround[6] = 452;
		moveAttack = new int[9];
		moveAttack[1] = 1002;
		moveAttack[2] = 1051;
		moveAttack[3] = 1103;
		moveAttack[4] = 1103;
		moveAttack[5] = 1307;
		moveAttack[6] = 1307;
		moveAttack[7] = 1307;
		moveAttack[8] = 1311;
		moveCrush = new int[9];
		moveCrush[1] = NAEEIFNFBBO.PMEEFNOLAGF(1201, 1205);
		moveCrush[2] = moveCrush[1];
		moveCrush[3] = 1213;
		moveCrush[4] = 1213;
		moveCrush[5] = 1352;
		moveCrush[6] = 1311;
		moveCrush[7] = 1352;
		moveCrush[8] = 1352;
	}

	public int OOGMADLJNFA(int IOOEGAFELJM = 0)
	{
		int num = 0;
		int num2 = 1;
		int num3 = 0;
		Roster roster = Characters.fedData[fed];
		int num4 = roster.ENILFPLDMFM();
		do
		{
			int num5 = 1;
			int num6 = 1;
			if (NAEEIFNFBBO.CBMHGKFFHJE == 2 && FFCEGMEAIBP.EBMPAEBEMNE == -2)
			{
				num6 = 0;
				num5 = 0;
			}
			num = roster.LNODBEMGJCD();
			if (roster.size <= 4 || num3 >= 99)
			{
				num = NAEEIFNFBBO.PMEEFNOLAGF(1, Characters.no_chars);
			}
			if (NAEEIFNFBBO.CBMHGKFFHJE == 1 && IOOEGAFELJM == 0)
			{
				if (Progress.gimmick[Progress.date] == 25 && id == Characters.star && relationship[2] == 0)
				{
					num5 = 0;
					if (NAEEIFNFBBO.PMEEFNOLAGF(0, 3) == 0)
					{
						num = NAEEIFNFBBO.PMEEFNOLAGF(1, Characters.no_chars);
					}
				}
				if (Progress.show[Progress.date] >= 5 && Progress.show[Progress.date] <= 6)
				{
					num = NAEEIFNFBBO.PMEEFNOLAGF(1, Characters.no_chars);
					num5 = 0;
				}
			}
			if (num5 > 0)
			{
				if (IOOEGAFELJM != 0 && FFCEGMEAIBP.FFABCMJINFF <= 4 && NAEEIFNFBBO.PMEEFNOLAGF(0, 8) == 0)
				{
					num6 = 0;
				}
				if (num3 == 1 && num6 == 0 && relationship[4] > 0 && Characters.c[relationship[4]].fed == fed)
				{
					num = relationship[4];
				}
				if (num3 >= 1 && num3 <= 2 && num6 > 0)
				{
					if (NAEEIFNFBBO.PMEEFNOLAGF(0, 1) == 0 && relationship[1] > 0 && Characters.c[relationship[1]].fed == fed && FFCEGMEAIBP.FFABCMJINFF > 4)
					{
						num = relationship[1];
					}
					if (NAEEIFNFBBO.PMEEFNOLAGF(0, 1) == 0 && relationship[3] > 0 && Characters.c[relationship[3]].fed == fed)
					{
						num = relationship[3];
					}
				}
				if ((num3 == 0 || NAEEIFNFBBO.PMEEFNOLAGF(0, 10) > 0) && relationship[2] > 0 && Characters.c[relationship[2]].fed == fed && FFCEGMEAIBP.CADGOLBBAEC(relationship[2]) == 0)
				{
					num = relationship[2];
				}
			}
			Character character = Characters.c[num];
			num2 = 1;
			num3++;
			if (num != relationship[2])
			{
				if (((heel != character.heel && FCLMBNCBFLE(num) <= 0) || FCLMBNCBFLE(num) < 0) && NAEEIFNFBBO.PMEEFNOLAGF(0, 10) > 0)
				{
					num2 = 0;
				}
				if (num5 > 0)
				{
					if (num4 > 2 && character.gender != gender && FCLMBNCBFLE(num) <= 0 && NAEEIFNFBBO.PMEEFNOLAGF(0, 1) > 0)
					{
						num2 = 0;
					}
					if ((NAEEIFNFBBO.PMEEFNOLAGF(0, 1) > 0 && character.role != 1) || character.role == 3)
					{
						num2 = 0;
					}
					if (IOOEGAFELJM == 0 && FFCEGMEAIBP.FFABCMJINFF == 4 && character.relationship[2] > 0 && character.relationship[2] != id && relationship[2] != num && NAEEIFNFBBO.PMEEFNOLAGF(0, 10) > 0)
					{
						num2 = 0;
					}
				}
			}
			if (FCLMBNCBFLE(num) < 0 && num6 == 0)
			{
				num2 = 1;
			}
			if (NAEEIFNFBBO.CBMHGKFFHJE > 0 && character.absent != 0)
			{
				num2 = 0;
			}
			if (FFCEGMEAIBP.FFABCMJINFF == 4 && num3 <= 10 && FBIIPBMKAGK(4) != character.FBIIPBMKAGK(4))
			{
				num2 = 0;
			}
			if (NAEEIFNFBBO.CBMHGKFFHJE == 2 && fed == Progress.fed)
			{
				if (character.injuryTime > 0)
				{
					num2 = 0;
				}
				if (character.worked > 0 && num3 < 50)
				{
					num2 = 0;
				}
			}
			if (NAEEIFNFBBO.CBMHGKFFHJE == 1 && id != Characters.star && (num == Characters.c[Characters.star].relationship[1] || num == Characters.c[Characters.star].relationship[2]))
			{
				num2 = 0;
			}
			if (NAEEIFNFBBO.CBMHGKFFHJE > 0 && character.fed == 0)
			{
				num2 = 0;
			}
			if (NAEEIFNFBBO.CBMHGKFFHJE == 0 && Progress.charUnlock[num] == 0)
			{
				num2 = 0;
			}
			if (id == num || (NAEEIFNFBBO.CBMHGKFFHJE == 1 && num == Characters.star))
			{
				num2 = 0;
			}
			if (IOOEGAFELJM >= 0 && num2 > 0 && FFCEGMEAIBP.CADGOLBBAEC(num) > 0)
			{
				num2 = 0;
			}
		}
		while (num2 == 0 && num3 < 100);
		Debug.Log((object)("its=" + num3 + " to find partner " + num + " for " + id));
		return num;
	}

	public int DKFABGIMCDB(int GNFGDIHCOKK)
	{
		int result = 2;
		if (GNFGDIHCOKK == 1 || GNFGDIHCOKK == 3)
		{
			result = GNFGDIHCOKK;
		}
		if (LIPNHOMGGHF.FAKHAFKOBPB == 50 && FFCEGMEAIBP.LOBDMDPMFLK != 0)
		{
			if (FFCEGMEAIBP.LOBDMDPMFLK == 1 && costumeChange > 0 && player > 0 && player <= NJBJIIIACEP.NBBBLJDBLNM && GNFGDIHCOKK == 1 && (NJBJIIIACEP.OAAMGFLINOB[player].AHBNKMMMGFI < 100f || (NAEEIFNFBBO.PPOOFMKBBEB == 0 && FFCEGMEAIBP.CPIENHFFDCN > 70f)))
			{
				result = 2;
			}
			if (FFCEGMEAIBP.CBIPLGLDCAG == 1 || FFCEGMEAIBP.EBMPAEBEMNE == -2)
			{
				result = 2;
			}
		}
		if (LIPNHOMGGHF.FAKHAFKOBPB == 50 && FFCEGMEAIBP.LOBDMDPMFLK == 0 && id == Characters.star && role == 1 && costumeChange == 0 && Progress.show[Progress.date] > 0 && Progress.hours >= Progress.callTime && Progress.hours <= Progress.callTime + 1 && World.location == 2)
		{
			result = 1;
		}
		if (LIPNHOMGGHF.FAKHAFKOBPB == 60)
		{
			if (GNFGDIHCOKK <= -2)
			{
				result = 1;
			}
			if (LIPNHOMGGHF.CHLJMEPFJOK == 4 && LIPNHOMGGHF.ODOAPLMOJPD == 1 && LIPNHOMGGHF.NNMDEFLLNBF >= 2 && LIPNHOMGGHF.NNMDEFLLNBF <= 4)
			{
				result = LIPNHOMGGHF.NNMDEFLLNBF - 1;
			}
		}
		if (LIPNHOMGGHF.FAKHAFKOBPB == 70)
		{
			if ((NEGAFEHECNL.GOEACIHJCCJ == 1305 || NEGAFEHECNL.GOEACIHJCCJ == 1339 || NEGAFEHECNL.GOEACIHJCCJ == 1342) && id == Characters.star)
			{
				result = 1;
			}
			if ((NEGAFEHECNL.GOEACIHJCCJ == 1343 || NEGAFEHECNL.GOEACIHJCCJ == 1405 || NEGAFEHECNL.GOEACIHJCCJ == 1423 || NEGAFEHECNL.GOEACIHJCCJ == 1435 || NEGAFEHECNL.GOEACIHJCCJ == 1607) && id == NEGAFEHECNL.FEAIGHFCIBK)
			{
				result = 1;
			}
			if (NEGAFEHECNL.GOEACIHJCCJ == 1617 && (id == Characters.star || id == NEGAFEHECNL.FEAIGHFCIBK))
			{
				result = 1;
			}
			if (NEGAFEHECNL.GOEACIHJCCJ == 1618 && (id == NEGAFEHECNL.FEAIGHFCIBK || id == Characters.c[NEGAFEHECNL.FEAIGHFCIBK].relationship[2]))
			{
				result = 1;
			}
		}
		return result;
	}

	public void HFGNBFPAALM()
	{
		if (relationship[1] > 0 && relationship[3] == 0)
		{
			relationship[3] = relationship[1];
		}
		if (relationship[1] > 0 && Characters.c[relationship[1]].relationship[3] == 0)
		{
			Characters.c[relationship[1]].relationship[3] = id;
		}
		if (relationship[1] > 0 && Characters.c[relationship[1]].relationship[5] == 0)
		{
			Characters.c[relationship[1]].relationship[5] = id;
		}
		if (relationship[2] > 0 && relationship[3] == 0)
		{
			relationship[3] = relationship[2];
		}
		if (relationship[5] > 0 && relationship[3] == 0)
		{
			relationship[3] = relationship[5];
		}
		if (relationship[3] > 0 && relationship[5] == 0)
		{
			relationship[5] = relationship[3];
		}
		if (relationship[6] > 0 && relationship[4] == 0)
		{
			relationship[4] = relationship[6];
		}
		if (relationship[4] > 0 && relationship[6] == 0)
		{
			relationship[6] = relationship[4];
		}
	}

	public void KDLENDDFLKJ(Character NEACJOFCKBJ, int NHACBLDALJH, int CFADNKEDIOB = 0)
	{
		for (int i = NHACBLDALJH; i <= Characters.no_costumes; i++)
		{
			costume[i].GOJJIPDDJPI(NEACJOFCKBJ.costume[i], CFADNKEDIOB);
		}
	}

	public void GMAJBAENBCP(int MCAAMBNJJOO, int PFBEPPLGIMC = 0, int KPJANCMHICM = 0)
	{
		if (promo == 0 && NAEEIFNFBBO.PMEEFNOLAGF(0, KPJANCMHICM) == 0)
		{
			if (MCAAMBNJJOO == 203 && OKLCBJCGAPJ(Characters.star) > 0 && NAEEIFNFBBO.PMEEFNOLAGF(0, 2) > 0)
			{
				MCAAMBNJJOO = 204;
			}
			promo = MCAAMBNJJOO;
			promoVariable = PFBEPPLGIMC;
		}
	}

	public float PMOHCLPCHDC()
	{
		return 1f + (bodyMass + muscleMass) / 400f;
	}

	public int HCCDIJGDKCJ()
	{
		int num = 0;
		for (int i = 1; i <= 16; i++)
		{
			if (scar[i] < 0)
			{
				num++;
			}
		}
		return num;
	}

	public void ABLOPFIHKAL(Character NEACJOFCKBJ, int DHAKCNMMKAI = 1)
	{
		KDLENDDFLKJ(NEACJOFCKBJ, 1);
		if (DHAKCNMMKAI > 0)
		{
			KFCCIPFNPBF(NEACJOFCKBJ);
		}
		OPGJPHFIOEN(NEACJOFCKBJ);
		KCFGMALGOJI(NEACJOFCKBJ);
		DOIDHMGAHBL(NEACJOFCKBJ);
		DPGPCEHJJCC(NEACJOFCKBJ);
		prop = NEACJOFCKBJ.prop;
	}

	public void KFCCIPFNPBF(Character NEACJOFCKBJ, int PFNOAEOBCJA = 1)
	{
		//IL_005e: Unknown result type (might be due to invalid IL or missing references)
		//IL_005f: Unknown result type (might be due to invalid IL or missing references)
		//IL_0079: Unknown result type (might be due to invalid IL or missing references)
		//IL_008e: Unknown result type (might be due to invalid IL or missing references)
		//IL_00a3: Unknown result type (might be due to invalid IL or missing references)
		Color val = default(Color);
		for (int i = 1; i <= Characters.no_costumes; i++)
		{
			for (int j = 17; j <= 20; j++)
			{
				((Color)(ref val))._002Ector(costume[i].r[j], costume[i].g[j], costume[i].b[j]);
				costume[i].JIIFJIOKOON(NEACJOFCKBJ.costume[i], j, j);
				if (PFNOAEOBCJA > 0 && val != Color.white)
				{
					costume[i].r[j] = val.r;
					costume[i].g[j] = val.g;
					costume[i].b[j] = val.b;
				}
			}
			costume[i].PNOMFBOCAFF();
		}
	}

	public void FEPCOMKLPLD(float AOBGGJFFPIC)
	{
		if (AOBGGJFFPIC <= -50f)
		{
			spirit /= 2f;
			if (LIPNHOMGGHF.FAKHAFKOBPB == 50)
			{
				NJBJIIIACEP.OAAMGFLINOB[player].BBBGPIILOBB /= 2f;
			}
		}
		if (AOBGGJFFPIC >= 50f)
		{
			spirit = Mathf.Lerp(spirit, 100f, 0.5f);
			if (LIPNHOMGGHF.FAKHAFKOBPB == 50)
			{
				NJBJIIIACEP.OAAMGFLINOB[player].BBBGPIILOBB = Mathf.Lerp(NJBJIIIACEP.OAAMGFLINOB[player].BBBGPIILOBB, 1000f, 0.5f);
			}
		}
		if (Mathf.Abs(AOBGGJFFPIC) < 50f)
		{
			spirit += AOBGGJFFPIC;
			if (LIPNHOMGGHF.FAKHAFKOBPB == 50)
			{
				NJBJIIIACEP.OAAMGFLINOB[player].BBBGPIILOBB += AOBGGJFFPIC * 10f;
			}
		}
	}

	public string POOMHHMDABP(string NMOBKBLHDFK)
	{
		string result = NMOBKBLHDFK;
		if (gender > 0)
		{
			if (NMOBKBLHDFK == "He")
			{
				result = "She";
			}
			if (NMOBKBLHDFK == "he")
			{
				result = "she";
			}
			if (NMOBKBLHDFK == "His" || NMOBKBLHDFK == "Him")
			{
				result = "Her";
			}
			if (NMOBKBLHDFK == "his" || NMOBKBLHDFK == "him")
			{
				result = "her";
			}
			if (NMOBKBLHDFK == "Male")
			{
				result = "Female";
			}
			if (NMOBKBLHDFK == "male")
			{
				result = "female";
			}
			if (NMOBKBLHDFK == "Man")
			{
				result = "Woman";
			}
			if (NMOBKBLHDFK == "man")
			{
				result = "woman";
			}
			if (NMOBKBLHDFK == "Guy")
			{
				result = "Girl";
			}
			if (NMOBKBLHDFK == "guy")
			{
				result = "girl";
			}
			if (NMOBKBLHDFK == "Boy")
			{
				result = "Girl";
			}
			if (NMOBKBLHDFK == "boy")
			{
				result = "girl";
			}
			if (NMOBKBLHDFK == "Son")
			{
				result = "Daughter";
			}
			if (NMOBKBLHDFK == "son")
			{
				result = "daughter";
			}
			if (NMOBKBLHDFK == "Husband")
			{
				result = "Wife";
			}
			if (NMOBKBLHDFK == "husband")
			{
				result = "wife";
			}
			if (NMOBKBLHDFK == "Father")
			{
				result = "Mother";
			}
			if (NMOBKBLHDFK == "father")
			{
				result = "mother";
			}
			if (NMOBKBLHDFK == "Dad")
			{
				result = "Mum";
			}
			if (NMOBKBLHDFK == "dad")
			{
				result = "mum";
			}
		}
		return result;
	}

	public void KCFGMALGOJI(Character NEACJOFCKBJ)
	{
		for (int i = 1; i <= 8; i++)
		{
			moveAttack[i] = NEACJOFCKBJ.moveAttack[i];
		}
		for (int j = 1; j <= 8; j++)
		{
			moveCrush[j] = NEACJOFCKBJ.moveCrush[j];
		}
	}

	public float CLDFPOBFKKK()
	{
		float num = 200f * height;
		if (bodyMass < 0f)
		{
			num += bodyMass / 2f;
		}
		if (bodyMass > 0f)
		{
			num += bodyMass * 2f;
		}
		if (muscleMass > 0f)
		{
			num += muscleMass * 0.85f;
		}
		num += armMass / 5f;
		if (gender == 1)
		{
			num *= 0.75f;
		}
		num *= BKDJPJKGHMD() * BKDJPJKGHMD();
		for (int i = 3; i <= 15; i++)
		{
			if (scar[i] < 0)
			{
				num *= 0.96f;
			}
		}
		return num;
	}

	public void GNKFAMLICHJ(Character NEACJOFCKBJ, int KDDMLNDHIHG = 1)
	{
		if (KDDMLNDHIHG > 0)
		{
			for (int i = 1; i <= Characters.no_costumes; i++)
			{
				costume[i].GOJJIPDDJPI(NEACJOFCKBJ.costume[i], -1);
			}
		}
		gender = NEACJOFCKBJ.gender;
		age = NEACJOFCKBJ.age;
		height = NEACJOFCKBJ.height;
		headSize = PIMDNGJLDLM();
		bodyMass = NEACJOFCKBJ.bodyMass;
		muscleMass = NEACJOFCKBJ.muscleMass;
		armMass = NEACJOFCKBJ.armMass;
		legMass = NEACJOFCKBJ.legMass;
		voice = MAFAKOFAFCG();
		if (NAEEIFNFBBO.CBMHGKFFHJE == 0)
		{
			for (int j = 2; j <= 5; j++)
			{
				stat[j] = NEACJOFCKBJ.stat[j];
			}
		}
	}

	public int LNANBDHGONM()
	{
		int num = location;
		Character character = Characters.c[Characters.star];
		Roster roster = Characters.fedData[Progress.fed];
		if ((id == 14 || id == 281) && NAEEIFNFBBO.PMEEFNOLAGF(0, 1) == 0)
		{
			num = 4;
		}
		if ((name.Contains("Doctor") || injury != 0) && NAEEIFNFBBO.PMEEFNOLAGF(0, 1) == 0)
		{
			num = 12;
		}
		if (NAEEIFNFBBO.PMEEFNOLAGF(0, 10) == 0)
		{
			num = NAEEIFNFBBO.PMEEFNOLAGF(0, 30);
			if ((num == 1 || num == 6 || num == 7 || num == 12) && NAEEIFNFBBO.PMEEFNOLAGF(0, 3) > 0)
			{
				num = NAEEIFNFBBO.AOCKLDOMEKJ(22, 24, 49);
			}
			if ((num == 3 || num == 4) && NAEEIFNFBBO.PMEEFNOLAGF(0, 9) > 0)
			{
				num = NAEEIFNFBBO.AOCKLDOMEKJ(22, 24, 49);
			}
			if (num == 2 && fed != Progress.fed && NAEEIFNFBBO.PMEEFNOLAGF(0, 1) == 0)
			{
				num = NAEEIFNFBBO.AOCKLDOMEKJ(22, 24, 49);
			}
		}
		if (FCLMBNCBFLE(Characters.star) > 0)
		{
			if (fed == Progress.fed && NAEEIFNFBBO.PMEEFNOLAGF(0, 3) == 0)
			{
				num = character.location;
			}
		}
		else if (num == 13 || num == 25 || num == 55)
		{
			num = 0;
		}
		if (Progress.show[Progress.date] > 0 && Progress.hours >= Progress.callTime - 2 && Progress.hours <= Progress.callTime + 1 && fed == Progress.fed && NAEEIFNFBBO.PMEEFNOLAGF(0, 12) == 0)
		{
			num = 2;
		}
		if (id == roster.booker && Progress.hours >= 9 && Progress.hours <= Progress.callTime + 1 && NAEEIFNFBBO.PMEEFNOLAGF(0, 1) == 0)
		{
			num = 3;
		}
		if (Progress.show[Progress.date] > 0)
		{
			if (Progress.hours >= Progress.callTime - 1 && Progress.hours <= Progress.callTime)
			{
				if (id == character.relationship[1] || id == character.relationship[2])
				{
					num = 2;
				}
				if (id == Progress.opponent[Progress.date])
				{
					num = 1;
				}
			}
			if ((Progress.hours <= Progress.callTime - 1 || Progress.hours == Progress.callTime + 1) && (id == FFCEGMEAIBP.LAJPKLHLDDJ || id == FFCEGMEAIBP.HNOLAHDEFDK))
			{
				num = 1;
			}
		}
		if (possessive > 0 && possessive < JFLEBEBCGFA.LOHDDEFHOIF.Length && JFLEBEBCGFA.LOHDDEFHOIF[possessive].holder > 0 && JFLEBEBCGFA.LOHDDEFHOIF[possessive].holder != id && NAEEIFNFBBO.PMEEFNOLAGF(0, 1) == 0)
		{
			num = Characters.c[JFLEBEBCGFA.LOHDDEFHOIF[possessive].holder].location;
		}
		if (promo > 0 && promo != 200 && promo != 1798 && promo != 1799 && character.location != 13 && character.location != 25 && character.location != 55 && (NAEEIFNFBBO.PMEEFNOLAGF(0, 1) == 0 || id == roster.booker))
		{
			num = character.location;
		}
		if ((Progress.hours > Progress.callTime + 1 || Progress.hours <= 6) && location != 8 && num != 8 && NAEEIFNFBBO.PMEEFNOLAGF(0, 1) > 0)
		{
			num = 0;
		}
		if (platform > 0 && platform == character.platform)
		{
			num = character.location;
		}
		return num;
	}

	public void IBPHHBIPICL(int AFAOIFFJENF, float EIEJIKMJHGG = 0f, float DDBIEEDPMNO = 0f, float APNHLFEIDKE = 0f)
	{
		//IL_0029: Unknown result type (might be due to invalid IL or missing references)
		//IL_002e: Unknown result type (might be due to invalid IL or missing references)
		int num = location;
		location = AFAOIFFJENF;
		World.JOLFKJKNBLP(location);
		if (EIEJIKMJHGG + DDBIEEDPMNO == 0f)
		{
			Vector3 val = World.DIHKHJLKFNC(location);
			EIEJIKMJHGG = val.x;
			DDBIEEDPMNO = val.z;
			APNHLFEIDKE = NAEEIFNFBBO.PMEEFNOLAGF(0, 359);
		}
		x = EIEJIKMJHGG;
		z = DDBIEEDPMNO;
		angle = APNHLFEIDKE;
		y = World.ground;
		if (num != location)
		{
			if (platform < 0 || platform >= HAPFAOIMGOL.LOHDDEFHOIF.Length)
			{
				platform = 0;
				seat = 0;
			}
			if (platform > 0)
			{
				Stock stock = HAPFAOIMGOL.LOHDDEFHOIF[platform];
				int num2 = 0;
				if (HAPFAOIMGOL.GCGECNOGEJP(stock.type) > 0)
				{
					num2 = 1;
				}
				if (HAPFAOIMGOL.GCGECNOGEJP(stock.type) >= 4 && World.EAEBFCBBMCN(location) <= 0)
				{
					num2 = 0;
				}
				if (num2 > 0)
				{
					if (seat == 1 && id == Characters.star)
					{
						float num3 = 0f;
						if (stock.type == 18)
						{
							num3 = 4f;
						}
						if (stock.type == 20 || stock.type == 21)
						{
							num3 = 13f;
						}
						if (HAPFAOIMGOL.GCGECNOGEJP(stock.type) >= 4)
						{
							num3 = 20f;
						}
						if (num3 > 0f)
						{
							float aAPMLHAGBGF = angle;
							x += NAEEIFNFBBO.PDOBPEFCMCK(aAPMLHAGBGF, num3);
							z += NAEEIFNFBBO.GPMMBFPCFFL(aAPMLHAGBGF, num3);
						}
						if (HAPFAOIMGOL.GCGECNOGEJP(stock.type) >= 4)
						{
							if (location == 16)
							{
								if (z > 0f)
								{
									z = 105f;
								}
								else
								{
									z = -105f;
								}
								if (x < 0f)
								{
									x = -60f;
									angle = 90f;
								}
								else
								{
									x = 60f;
									angle = 270f;
								}
							}
							if (location == 18 && z > -35f)
							{
								z = -35f;
								x = NAEEIFNFBBO.CFPJBJFFJFH(-200, 200);
								if (x < 0f)
								{
									angle = 90f;
								}
								else
								{
									angle = 270f;
								}
							}
						}
						HAPFAOIMGOL.LOHDDEFHOIF[platform].location = location;
						HAPFAOIMGOL.LOHDDEFHOIF[platform].x = x;
						HAPFAOIMGOL.LOHDDEFHOIF[platform].y = y;
						HAPFAOIMGOL.LOHDDEFHOIF[platform].z = z;
						HAPFAOIMGOL.LOHDDEFHOIF[platform].angle = angle;
					}
				}
				else
				{
					platform = 0;
					seat = 0;
				}
			}
			if (id != Characters.star)
			{
				for (int i = 1; i < HAPFAOIMGOL.LOHDDEFHOIF.Length; i++)
				{
					if (HAPFAOIMGOL.LOHDDEFHOIF[i].holder == id)
					{
						HAPFAOIMGOL.LOHDDEFHOIF[i].holder = 0;
					}
				}
			}
		}
		if (platform == 0 && anim == 50)
		{
			anim = 0;
		}
		World.JOLFKJKNBLP(World.location);
		if (NAEEIFNFBBO.CBMHGKFFHJE != 1 || id != Characters.star || NAEEIFNFBBO.EPNLHPHFEOB <= 0 || LIPNHOMGGHF.FAKHAFKOBPB != 50)
		{
			return;
		}
		if (AFAOIFFJENF == 1)
		{
			if (Progress.show[Progress.date] > 0 && Progress.hours >= Progress.callTime - 1 && Progress.hours <= Progress.callTime + 1)
			{
				if (Progress.progress < 10)
				{
					Progress.FNIEOAKDNKE();
				}
				if (Progress.hours == Progress.callTime && Progress.progress <= 10)
				{
					Debug.Log((object)("Roaming into match at newLocation=" + AFAOIFFJENF));
					Progress.MGPKKCMAAGE(Progress.date);
					Progress.EEANPLJLLMA();
					Debug.Log((object)("World.location=" + World.location));
				}
				else
				{
					Debug.Log((object)("Interrupting match at newLocation=" + AFAOIFFJENF));
					FFCEGMEAIBP.JMNBPEJAFEG();
					Debug.Log((object)("World.location=" + World.location));
				}
			}
			else
			{
				World.CIEFJFNEEFJ();
				World.crowdSize = 0f;
			}
			if (World.location > 1 && Progress.gimmick[Progress.date] != 34)
			{
				World.location = -1;
				if (FFCEGMEAIBP.LOBDMDPMFLK > 0)
				{
					HAPFAOIMGOL.CCFGHKNBOEL = HAPFAOIMGOL.KFKFKMMEFFG(World.location);
				}
			}
		}
		if (AFAOIFFJENF == 21 && Progress.FAIIMBCHEAG() > 0)
		{
			NEGAFEHECNL.DHAKKDKJGCE = AFAOIFFJENF;
			NEGAFEHECNL.GOEACIHJCCJ = 980;
			NEGAFEHECNL.FEAIGHFCIBK = Progress.opponent[Progress.date];
			LIPNHOMGGHF.MJJOLLNDEEH = 70;
			LIPNHOMGGHF.KPGECHOBMDG = 30;
		}
		if (AFAOIFFJENF == 20 && Progress.show[Progress.date] == -2 && Progress.result[Progress.date] == 0)
		{
			NEGAFEHECNL.DHAKKDKJGCE = AFAOIFFJENF;
			NEGAFEHECNL.GOEACIHJCCJ = Progress.promo[Progress.date];
			NEGAFEHECNL.MKEBAFANECN = Progress.promoVariable[Progress.date];
			NEGAFEHECNL.FEAIGHFCIBK = Progress.opponent[Progress.date];
			LIPNHOMGGHF.MJJOLLNDEEH = 70;
			LIPNHOMGGHF.KPGECHOBMDG = 30;
		}
	}

	public void IHKBFBKBGIB()
	{
		stat[0] = health;
		oldStat[0] = stat[0];
		for (int i = 1; i <= 6; i++)
		{
			oldStat[i] = stat[i];
		}
	}

	public void LLJKACBKKJM()
	{
		if (health < 0f)
		{
			health = 0f;
		}
		if (health > 100f)
		{
			health = 100f;
		}
		if (oldStat[0] < 0f)
		{
			oldStat[0] = 0f;
		}
		if (oldStat[0] > 100f)
		{
			oldStat[0] = 100f;
		}
		if (newStat[0] < 0f)
		{
			newStat[0] = 0f;
		}
		if (newStat[0] > 100f)
		{
			newStat[0] = 100f;
		}
		for (int i = 1; i <= 6; i++)
		{
			if (stat[i] < 50f)
			{
				stat[i] = 50f;
			}
			if (stat[i] > 99f)
			{
				stat[i] = 99f;
			}
			if (oldStat[i] < 50f)
			{
				oldStat[i] = 50f;
			}
			if (oldStat[i] > 99f)
			{
				oldStat[i] = 99f;
			}
			if (newStat[i] < 50f)
			{
				newStat[i] = 50f;
			}
			if (newStat[i] > 99f)
			{
				newStat[i] = 99f;
			}
		}
		if (id == Characters.fraud)
		{
			stat[1] = 110f;
			oldStat[1] = stat[1];
			newStat[1] = stat[1];
		}
	}

	public int EFONNLJEMGB(int KICKODIFBGG, int IHKALCHGODC)
	{
		int result = 0;
		for (int i = 2; i <= 10; i++)
		{
			if (Characters.fedData[KICKODIFBGG].champ[IHKALCHGODC, i] == id)
			{
				result = i;
			}
		}
		if (NAEEIFNFBBO.CBMHGKFFHJE == 1 && id == Characters.star && Progress.titles[KICKODIFBGG, IHKALCHGODC] > 1)
		{
			result = Progress.titles[KICKODIFBGG, IHKALCHGODC];
		}
		return result;
	}

	public void CGCGAAFNCED(float JIJABCGMCAG, float FHMHIGJBMHO)
	{
		//IL_01ed: Unknown result type (might be due to invalid IL or missing references)
		//IL_0240: Unknown result type (might be due to invalid IL or missing references)
		JIJABCGMCAG *= MBLIOKEDHHB.MCJHGEHEPMD;
		FHMHIGJBMHO *= MBLIOKEDHHB.MCJHGEHEPMD;
		JIJABCGMCAG *= 1.5f;
		FHMHIGJBMHO *= 1.5f;
		int num = Mathf.RoundToInt(CLDFPOBFKKK());
		bodyMass += JIJABCGMCAG;
		if (bodyMass < -100f)
		{
			bodyMass = -100f;
		}
		if (bodyMass > 100f)
		{
			bodyMass = 100f;
		}
		muscleMass += FHMHIGJBMHO;
		if (muscleMass < 0f)
		{
			muscleMass = 0f;
		}
		if (muscleMass > 100f)
		{
			muscleMass = 100f;
		}
		armMass += (JIJABCGMCAG + FHMHIGJBMHO) / 2f;
		if (armMass < -100f)
		{
			armMass = -100f;
		}
		if (armMass > 100f)
		{
			armMass = 100f;
		}
		if ((LIPNHOMGGHF.FAKHAFKOBPB == 50 || LIPNHOMGGHF.FAKHAFKOBPB == 60 || LIPNHOMGGHF.FAKHAFKOBPB == 70) && player >= 1 && player <= NJBJIIIACEP.NBBBLJDBLNM)
		{
			NJBJIIIACEP.OAAMGFLINOB[player].CAOJENFCEPF();
		}
		if (LIPNHOMGGHF.FAKHAFKOBPB != 50 || NAEEIFNFBBO.CBMHGKFFHJE != 1 || id != Characters.star || player != NJBJIIIACEP.MLLALIOOPEP || NJBJIIIACEP.DCAFAIGGFCC == null)
		{
			return;
		}
		int num2 = Mathf.RoundToInt(CLDFPOBFKKK());
		if (NJBJIIIACEP.DCAFAIGGFCC[1].GHGLMKCECOI == 0f && num2 == NAEEIFNFBBO.HCAHNIBLCMI(num2, 5))
		{
			if (num2 < num)
			{
				CHLPMKEGJBJ.DNNPEAOCDOG(CHLPMKEGJBJ.MBEMMCMOJFF, 1f, 0.5f);
				NJBJIIIACEP.DCAFAIGGFCC[1].BFBKLJHKKGE("Weight: " + num2.ToString("0") + "lbs", new Color(0.1f, 0.9f, 0.1f));
			}
			if (num2 > num)
			{
				CHLPMKEGJBJ.DNNPEAOCDOG(CHLPMKEGJBJ.AEJEOKACNBJ, 1f, 0.5f);
				NJBJIIIACEP.DCAFAIGGFCC[1].BFBKLJHKKGE("Weight: " + num2.ToString("0") + "lbs", new Color(0.9f, 0.1f, 0.1f));
				NEGAFEHECNL.PCMJIACMFFN(67, 0, Progress.fed, 10);
			}
		}
	}

	public int JEDHBABOAFI(int GKNIAFAOLJK)
	{
		int result = BBCGJHJLNNL(GKNIAFAOLJK);
		int num = NAEEIFNFBBO.PMEEFNOLAGF(-2, 10);
		if (num < 0)
		{
			result = num;
		}
		if (num == 0 && fed == Characters.c[GKNIAFAOLJK].fed && fed != Characters.c[GKNIAFAOLJK].oldFed)
		{
			result = 115;
		}
		if (num == 1 && salary > Characters.c[GKNIAFAOLJK].salary)
		{
			result = 101;
		}
		if (num == 2 && contract > 0 && contract > Characters.c[GKNIAFAOLJK].contract)
		{
			result = 102;
		}
		if ((relationship[1] > 0 || relationship[2] > 0) && num == 3 && Characters.c[GKNIAFAOLJK].relationship[1] == 0 && Characters.c[GKNIAFAOLJK].relationship[2] == 0)
		{
			result = 103;
		}
		if (gender < Characters.c[GKNIAFAOLJK].gender && NAEEIFNFBBO.PMEEFNOLAGF(0, 2) == 0)
		{
			result = 104;
		}
		if (fed != Characters.c[GKNIAFAOLJK].fed)
		{
			if (num == 5 && Characters.fedData[fed].rating > Characters.fedData[Characters.c[GKNIAFAOLJK].fed].rating)
			{
				result = 105;
			}
			if (num == 6 && Characters.fedData[fed].rating < Characters.fedData[Characters.c[GKNIAFAOLJK].fed].rating)
			{
				result = 106;
			}
		}
		if (num == 7 && role == 1 && Characters.c[GKNIAFAOLJK].role != 1)
		{
			result = 107;
		}
		if (health > Characters.c[GKNIAFAOLJK].health + 50f && NAEEIFNFBBO.PMEEFNOLAGF(0, 1) == 0)
		{
			result = 108;
		}
		if (num == 9 && FBIIPBMKAGK() > 0 && Characters.c[GKNIAFAOLJK].FBIIPBMKAGK() == 0)
		{
			result = 109;
		}
		if (num == 10 && FBIIPBMKAGK() == 0 && Characters.c[GKNIAFAOLJK].FBIIPBMKAGK() > 0)
		{
			result = 110;
		}
		if (NAEEIFNFBBO.CBMHGKFFHJE == 1)
		{
			if (id == Characters.star)
			{
				int num2 = Progress.NNDBKGPNCGE(GKNIAFAOLJK);
				if (num2 > 0 && NAEEIFNFBBO.PMEEFNOLAGF(0, 2) == 0)
				{
					result = 111;
				}
				if (num2 < 0 && NAEEIFNFBBO.PMEEFNOLAGF(0, 2) == 0)
				{
					result = 112;
				}
				if (Progress.MEMJPLGOMAF() >= 4 && NAEEIFNFBBO.PMEEFNOLAGF(0, 4) == 0)
				{
					result = 116;
				}
				if (Progress.OGIFKLFHIAA(fed) >= 100f && NAEEIFNFBBO.PMEEFNOLAGF(0, 2) == 0)
				{
					result = 113;
				}
			}
			if (GKNIAFAOLJK == Characters.star)
			{
				int num3 = Progress.NNDBKGPNCGE(id);
				if (num3 > 0 && NAEEIFNFBBO.PMEEFNOLAGF(0, 2) == 0)
				{
					result = 112;
				}
				if (num3 < 0 && NAEEIFNFBBO.PMEEFNOLAGF(0, 2) == 0)
				{
					result = 111;
				}
				if (Progress.MEMJPLGOMAF() >= 4 && NAEEIFNFBBO.PMEEFNOLAGF(0, 4) == 0)
				{
					result = 117;
				}
				if (Progress.OGIFKLFHIAA(fed) >= 100f && NAEEIFNFBBO.PMEEFNOLAGF(0, 2) == 0)
				{
					result = 114;
				}
			}
		}
		return result;
	}

	public void DOIDHMGAHBL(Character NEACJOFCKBJ)
	{
		for (int i = 0; i <= 3; i++)
		{
			taunt[i] = NEACJOFCKBJ.taunt[i];
		}
		stance = NEACJOFCKBJ.stance;
	}

	public void AAEMIGJFEAI()
	{
		int num = Characters.school;
		if (num == fed || Random.Range(50f, stat[1]) > 60f || NAEEIFNFBBO.PMEEFNOLAGF(20, Characters.fedData[num].size) > 35 || Characters.fedData[num].size >= Characters.fedLimit)
		{
			do
			{
				num = NAEEIFNFBBO.PMEEFNOLAGF(1, Characters.school);
				if (NAEEIFNFBBO.CBMHGKFFHJE == 0)
				{
					num = NAEEIFNFBBO.PMEEFNOLAGF(0, Characters.school);
				}
			}
			while (num == fed || NAEEIFNFBBO.PMEEFNOLAGF(20, Characters.fedData[num].size) > 35 || Characters.fedData[num].size >= Characters.fedLimit);
		}
		if (Characters.fedData[Characters.no_feds].size < Characters.fedLimit && fed != Characters.no_feds && Random.Range(30f, stat[1]) > 80f)
		{
			num = Characters.no_feds;
		}
		if (oldFed > 0 && oldFed != fed && oldFed != Characters.school && Characters.fedData[oldFed].size < Characters.fedLimit && (Random.Range(50f, stat[1]) > 65f || oldFed == Characters.no_feds))
		{
			num = oldFed;
		}
		if (clause == -2 && Characters.fedData[Characters.school].size < Characters.fedLimit)
		{
			num = Characters.school;
		}
		agreement = 807;
		Debug.Log((object)("Releasing " + name + " to newFed=" + num + " from oldFed=" + fed));
		HOIEFGAPONH(num);
	}

	public float LMGDMDBABAJ(int LGLHGGDPNPD)
	{
		float num = (110f - stat[LGLHGGDPNPD]) / 2500f;
		if (KKONGLJPBAG() >= 40)
		{
			num *= 38f / (float)KKONGLJPBAG();
		}
		Debug.Log((object)("Training effectiveness for stat" + LGLHGGDPNPD + "=" + stat[LGLHGGDPNPD] + " at age " + KKONGLJPBAG() + " = " + num));
		return num;
	}

	public void JFNEBOIEIFE()
	{
		if (spirit == 0f)
		{
			spirit = 50f;
		}
		for (int i = 1; i <= 6; i++)
		{
			if (relationship[i] > Characters.no_chars)
			{
				Debug.Log((object)("Fixing " + name + "'s relationship " + i + " of " + relationship[i]));
				relationship[i] = 0;
			}
		}
		if (prop > 0 && JFLEBEBCGFA.COMEDPJDBKM(prop) == 0)
		{
			prop = 0;
		}
		if (teamName == null)
		{
			teamName = "";
		}
		if (tauntWave == 0)
		{
			tauntWave = 178;
		}
	}

	public void GCEIOIMDFPL(Costume NEACJOFCKBJ)
	{
		int[] array = new int[Characters.no_costumes + 1];
		int[] array2 = new int[Characters.no_costumes + 1];
		int[] array3 = new int[Characters.no_costumes + 1];
		int[] array4 = new int[Characters.no_costumes + 1];
		int[] array5 = new int[Characters.no_costumes + 1];
		for (int i = 1; i <= Characters.no_costumes; i++)
		{
			array[i] = costume[i].shape[17];
			array2[i] = costume[i].texture[17];
			array3[i] = costume[i].flesh[17];
			array4[i] = costume[i].shape[18];
			array5[i] = costume[i].texture[19];
		}
		for (int j = 1; j <= Characters.no_costumes; j++)
		{
			if (j != NEACJOFCKBJ.id)
			{
				costume[j].GOJJIPDDJPI(NEACJOFCKBJ, -1);
				if (PFKAPGFJKHH.JFBMPJEABFE == 0)
				{
					costume[j].shape[17] = array[j];
					costume[j].texture[17] = array2[j];
					costume[j].flesh[17] = array3[j];
					costume[j].shape[18] = array4[j];
					costume[j].texture[19] = array5[j];
				}
			}
		}
	}

	public void EINPCPHAGNN()
	{
		if (NAEEIFNFBBO.CBMHGKFFHJE <= 0)
		{
			return;
		}
		if (NAEEIFNFBBO.CBMHGKFFHJE == 1 && id == Characters.star && relationship[1] > 0 && relationship[2] == 0)
		{
			int num = Progress.EECNBHBIHGG();
			if (Progress.match[num] >= 13 && Progress.match[num] <= 17)
			{
				Progress.match[num] = 2;
			}
			if (Progress.promo[num] == 0 && NAEEIFNFBBO.PMEEFNOLAGF(0, 1) == 0)
			{
				Progress.promo[num] = 1023;
				Progress.promoVariable[num] = relationship[1];
			}
		}
		if (Characters.c[relationship[1]].relationship[1] == id)
		{
			Characters.c[relationship[1]].relationship[1] = 0;
		}
		relationship[1] = 0;
	}

	public void IMMIIDECGCF(int LGLHGGDPNPD, float OEGLNPMNEOE)
	{
		//IL_013f: Unknown result type (might be due to invalid IL or missing references)
		//IL_01b3: Unknown result type (might be due to invalid IL or missing references)
		if (NAEEIFNFBBO.CBMHGKFFHJE <= 0)
		{
			return;
		}
		OEGLNPMNEOE *= MBLIOKEDHHB.MCJHGEHEPMD;
		int num = Mathf.RoundToInt(stat[LGLHGGDPNPD]);
		if (LGLHGGDPNPD == 6 && OEGLNPMNEOE > 0f)
		{
			OEGLNPMNEOE *= (150f - stat[LGLHGGDPNPD]) / 100f;
		}
		stat[LGLHGGDPNPD] += OEGLNPMNEOE;
		if (stat[LGLHGGDPNPD] < 50f)
		{
			stat[LGLHGGDPNPD] = 50f;
		}
		if (stat[LGLHGGDPNPD] > 99f)
		{
			stat[LGLHGGDPNPD] = 99f;
		}
		if (LIPNHOMGGHF.FAKHAFKOBPB == 50 && FFCEGMEAIBP.LOBDMDPMFLK == 0 && id == Characters.star && NJBJIIIACEP.DCAFAIGGFCC != null && NJBJIIIACEP.DCAFAIGGFCC[1].GHGLMKCECOI == 0f)
		{
			if (Mathf.RoundToInt(stat[LGLHGGDPNPD]) < num)
			{
				CHLPMKEGJBJ.DNNPEAOCDOG(CHLPMKEGJBJ.AEJEOKACNBJ, 1f);
				NJBJIIIACEP.DCAFAIGGFCC[1].BFBKLJHKKGE(Characters.statName[LGLHGGDPNPD] + ": " + Mathf.RoundToInt(stat[LGLHGGDPNPD]).ToString("0") + "%", new Color(0.9f, 0.1f, 0.1f));
			}
			if (Mathf.RoundToInt(stat[LGLHGGDPNPD]) > num)
			{
				CHLPMKEGJBJ.DNNPEAOCDOG(CHLPMKEGJBJ.MBEMMCMOJFF, 1f);
				NJBJIIIACEP.DCAFAIGGFCC[1].BFBKLJHKKGE(Characters.statName[LGLHGGDPNPD] + ": " + Mathf.RoundToInt(stat[LGLHGGDPNPD]).ToString("0") + "%", new Color(0.1f, 0.9f, 0.1f));
			}
		}
	}

	public float MAFAKOFAFCG()
	{
		float num = 1f / (height * BKDJPJKGHMD());
		num = ((!(muscleMass > bodyMass)) ? (num - bodyMass / 1000f) : (num - muscleMass / 1000f));
		if (costume[1].DOMMLLHKCFO() == 1)
		{
			num *= 0.975f;
		}
		if (costume[1].DOMMLLHKCFO() == 2)
		{
			num *= 0.95f;
		}
		if (gender > 0)
		{
			if (num < 1f)
			{
				num = 1f;
			}
			num *= 1.1f;
		}
		if (num < 0.7f)
		{
			num = 0.7f;
		}
		if (num > 1.3f)
		{
			num = 1.3f;
		}
		return num;
	}

	public int FHBNGJAFCAC(float JOKLIBNKPIF = 0.5f)
	{
		int num = worth;
		num = Mathf.RoundToInt((float)num * Random.Range(0.75f, 1.25f));
		num = Mathf.RoundToInt((float)num * JOKLIBNKPIF);
		num = NAEEIFNFBBO.HCAHNIBLCMI(num, 10);
		if (num < 100)
		{
			num = 100;
		}
		return num;
	}

	public void DHJJAFGEJML()
	{
		stat[0] = health;
		newStat[0] = stat[0];
		for (int i = 1; i <= 6; i++)
		{
			newStat[i] = stat[i];
		}
	}

	public void ALBFLFNGPMN(int AOBGGJFFPIC, float CDNNGHGFALM = 1f)
	{
		if (NAEEIFNFBBO.CBMHGKFFHJE == 1 && FFCEGMEAIBP.LOBDMDPMFLK == 0 && id == Characters.star)
		{
			Progress.bankChange = AOBGGJFFPIC;
			Progress.bank += AOBGGJFFPIC;
			if (LIPNHOMGGHF.FAKHAFKOBPB == 50)
			{
				CHLPMKEGJBJ.BPLLANFDDDP(NJBJIIIACEP.OAAMGFLINOB[player].GPGOFIFBCLP, CHLPMKEGJBJ.MOCKGJCFIDJ, 1f, CDNNGHGFALM);
			}
			else
			{
				CHLPMKEGJBJ.DNNPEAOCDOG(CHLPMKEGJBJ.MOCKGJCFIDJ, 1f, CDNNGHGFALM);
			}
			if (LIPNHOMGGHF.FAKHAFKOBPB == 50 && NJBJIIIACEP.DCAFAIGGFCC != null)
			{
				NJBJIIIACEP.DCAFAIGGFCC[1].EFJMHPGALPE(Progress.bankChange);
			}
		}
	}

	public void MIODHDMJILJ(int GKNIAFAOLJK)
	{
		if (NAEEIFNFBBO.CBMHGKFFHJE <= 0)
		{
			return;
		}
		Character character = Characters.c[GKNIAFAOLJK];
		if (relationship[3] == 0)
		{
			DADEOGCFAAN(GKNIAFAOLJK, 1);
		}
		if (relationship[4] == GKNIAFAOLJK)
		{
			relationship[4] = 0;
		}
		if (character.relationship[4] == GKNIAFAOLJK)
		{
			character.relationship[4] = 0;
		}
		heel = Characters.c[GKNIAFAOLJK].heel;
		relationship[1] = GKNIAFAOLJK;
		character.relationship[3] = id;
		if (NAEEIFNFBBO.CBMHGKFFHJE == 1 && id == Characters.star && NEGAFEHECNL.LODPJDDLEKI != 1017 && NEGAFEHECNL.LODPJDDLEKI != 1019)
		{
			int num = Progress.EECNBHBIHGG();
			if (NAEEIFNFBBO.PMEEFNOLAGF(0, 1) == 0)
			{
				Progress.promo[num] = 1017;
			}
			if (relationship[2] > 0 && relationship[1] != relationship[2] && NAEEIFNFBBO.PMEEFNOLAGF(0, 1) == 0)
			{
				Progress.promo[num] = 1019;
			}
		}
	}

	public void BMEDNFEKBDA()
	{
		if (NAEEIFNFBBO.CBMHGKFFHJE <= 0)
		{
			return;
		}
		if (NAEEIFNFBBO.CBMHGKFFHJE == 1 && id == Characters.star && relationship[2] > 0 && relationship[1] == 0)
		{
			int num = Progress.EECNBHBIHGG();
			if (Progress.match[num] >= 13 && Progress.match[num] <= 17)
			{
				Progress.match[num] = 2;
			}
			if (Progress.promo[Progress.date] == 1018 || Progress.promo[Progress.date] == 1019 || Progress.promo[Progress.date] == 1093)
			{
				Progress.promo[Progress.date] = 0;
			}
			if (Progress.promo[num] == 1018 || Progress.promo[num] == 1019 || Progress.promo[num] == 1093)
			{
				Progress.promo[num] = 0;
			}
			if (Progress.promo[num] == 0 && NAEEIFNFBBO.PMEEFNOLAGF(0, 1) == 0)
			{
				Progress.promo[num] = 1023;
				Progress.promoVariable[num] = relationship[2];
			}
		}
		if (Characters.c[relationship[2]].relationship[2] == id)
		{
			Characters.c[relationship[2]].relationship[2] = 0;
			Characters.c[relationship[2]].teamName = "";
		}
		teamName = "";
		relationship[2] = 0;
	}

	public float BKDJPJKGHMD()
	{
		float result = 1f;
		float num = KKONGLJPBAG();
		if (num < 18f)
		{
			result = (1f + num / 18f) / 2f;
		}
		return result;
	}

	public int BCNLCNBOHAG()
	{
		int num = 0;
		for (int i = 1; i <= Characters.no_costumes; i++)
		{
			for (int j = 1; j <= PFKAPGFJKHH.EFEBBMDJMEE; j++)
			{
				if (costume[i].texture[j] != Characters.c[0].costume[i].texture[j])
				{
					num += 5;
					Debug.Log((object)("Charged for changes to texture " + i + ":" + j));
					if (j == 3)
					{
						num += 245;
					}
				}
				if (costume[i].shape[j] != 0 && costume[i].shape[j] != Characters.c[0].costume[i].shape[j] && j != 10 && j != 13)
				{
					num += 5;
					Debug.Log((object)("Charged for changes to shape " + i + ":" + j));
					if (j == 3)
					{
						num += 245;
					}
					if (j == 17 || j == 18)
					{
						num += 5;
					}
					if (j == 28 || j == 31)
					{
						num += 20;
					}
				}
				if (costume[i].flesh[j] != Characters.c[0].costume[i].flesh[j])
				{
					num += 5;
					Debug.Log((object)("Charged for changes to flesh " + i + ":" + j));
				}
			}
		}
		if (music != 0 && music != Characters.c[0].music)
		{
			num += 1000;
		}
		if (light != 0 && light != Characters.c[0].light)
		{
			num += 100;
		}
		if (pyro != 0 && pyro != Characters.c[0].pyro)
		{
			num += 100;
		}
		if (prop != 0 && prop != Characters.c[0].prop)
		{
			GDFKEAMIOAG gDFKEAMIOAG = new GDFKEAMIOAG();
			gDFKEAMIOAG.KMOINLEIEFP(prop);
			num += gDFKEAMIOAG.CHKGDFAGEBI;
		}
		return num;
	}

	public int BKKEKEGBAGJ()
	{
		float num = FOOLOEEKEAJ(1) - 40f;
		if (num < 15f)
		{
			num = 15f;
		}
		float num2 = num / 15f;
		num = num * num * num2;
		if (fed == Characters.school)
		{
			num /= 2f;
		}
		if (fed == 10)
		{
			num *= 1.5f;
		}
		if (injury != 0)
		{
			num *= 0.75f;
		}
		int num3 = FBIIPBMKAGK();
		if (num3 == 1)
		{
			num *= 1.5f;
		}
		if (num3 == 2)
		{
			num *= 1.25f;
		}
		if (num3 >= 3)
		{
			num *= 1.1f;
		}
		if (id == Characters.fedData[fed].booker && id != Characters.booker)
		{
			num *= 2f;
		}
		if (num < 100f)
		{
			num = 100f;
		}
		return NAEEIFNFBBO.HCAHNIBLCMI(Mathf.RoundToInt(num), 100);
	}

	public void MFICBPFFDLC(int GKNIAFAOLJK, int KPJANCMHICM = 0)
	{
		if (NAEEIFNFBBO.CBMHGKFFHJE <= 0)
		{
			return;
		}
		if (GKNIAFAOLJK > 0)
		{
			Debug.Log((object)("Risking turn from " + name + " (" + heel + ") to " + Characters.c[GKNIAFAOLJK].name + " (" + Characters.c[GKNIAFAOLJK].heel + ") mode=" + NAEEIFNFBBO.CBMHGKFFHJE));
			if (NAEEIFNFBBO.PMEEFNOLAGF(0, KPJANCMHICM) == 0 || NAEEIFNFBBO.CBMHGKFFHJE == 2 || relationship[4] + Characters.c[GKNIAFAOLJK].relationship[4] == 0)
			{
				DADEOGCFAAN(GKNIAFAOLJK, -1);
				if (Characters.c[GKNIAFAOLJK].heel == heel && (NAEEIFNFBBO.PMEEFNOLAGF(0, 1) == 0 || NAEEIFNFBBO.CBMHGKFFHJE == 2))
				{
					Characters.c[GKNIAFAOLJK].heel = 0;
					heel = 1;
				}
			}
		}
		else
		{
			heel = Mathf.Abs(GKNIAFAOLJK);
		}
	}

	public void JPLFPBALEKI(int IKBHGAKKJMM, float FPLEMEKHJLD = 1f)
	{
		injury = IKBHGAKKJMM;
		injuryTime = NAEEIFNFBBO.PMEEFNOLAGF(1, 5);
		if (FPLEMEKHJLD > 1f)
		{
			injuryTime *= 2;
		}
		newStat[6] -= NAEEIFNFBBO.PMEEFNOLAGF(0, 5);
		if (FPLEMEKHJLD > 1f)
		{
			newStat[6] -= NAEEIFNFBBO.PMEEFNOLAGF(0, 5);
		}
		if (FPLEMEKHJLD >= 10f)
		{
			injuryTime = NAEEIFNFBBO.PMEEFNOLAGF(8, 12);
			newStat[1] += NAEEIFNFBBO.PMEEFNOLAGF(1, 5);
			for (int i = 2; i <= 5; i++)
			{
				newStat[i] = Mathf.Lerp(50f, newStat[i], 0.25f);
			}
		}
		else
		{
			for (int j = 2; j <= 5; j++)
			{
				newStat[j] -= (float)NAEEIFNFBBO.PMEEFNOLAGF(1, 5) * FPLEMEKHJLD;
			}
			if (IKBHGAKKJMM == 2 || (IKBHGAKKJMM >= 8 && IKBHGAKKJMM <= 13) || (IKBHGAKKJMM >= 24 && IKBHGAKKJMM <= 28))
			{
				newStat[2] -= (float)NAEEIFNFBBO.PMEEFNOLAGF(1, 5) * FPLEMEKHJLD;
			}
			if (IKBHGAKKJMM == 1 || (IKBHGAKKJMM >= 4 && IKBHGAKKJMM <= 7) || (IKBHGAKKJMM >= 14 && IKBHGAKKJMM <= 15))
			{
				newStat[4] -= (float)NAEEIFNFBBO.PMEEFNOLAGF(1, 5) * FPLEMEKHJLD;
			}
		}
		newStat[0] = 0f;
	}

	public int FNEKJIMFFBE(int GKNIAFAOLJK)
	{
		int result = 0;
		if (FFCEGMEAIBP.JMBGHDFADHN >= 1 && FFCEGMEAIBP.JMBGHDFADHN <= 4)
		{
			if (FBIIPBMKAGK() > 0 && Characters.c[GKNIAFAOLJK].FBIIPBMKAGK() == 0 && NAEEIFNFBBO.PMEEFNOLAGF(0, 1) == 0)
			{
				result = 1;
			}
			if (FBIIPBMKAGK() == 0 && Characters.c[GKNIAFAOLJK].FBIIPBMKAGK() > 0 && NAEEIFNFBBO.PMEEFNOLAGF(0, 1) == 0)
			{
				result = 2;
			}
		}
		if (gender != Characters.c[GKNIAFAOLJK].gender && NAEEIFNFBBO.PMEEFNOLAGF(0, 1) == 0)
		{
			result = 3;
		}
		if (fed != Characters.c[GKNIAFAOLJK].fed && NAEEIFNFBBO.PMEEFNOLAGF(0, 1) == 0)
		{
			result = 4;
		}
		if (FCLMBNCBFLE(GKNIAFAOLJK) < 0 && NAEEIFNFBBO.PMEEFNOLAGF(0, 1) == 0)
		{
			result = 5;
		}
		if (NAEEIFNFBBO.CBMHGKFFHJE == 1)
		{
			if (id == Characters.star)
			{
				int num = Progress.NNDBKGPNCGE(GKNIAFAOLJK);
				if (num > 0 && NAEEIFNFBBO.PMEEFNOLAGF(0, 1) == 0)
				{
					result = 6;
				}
				if (num < 0 && NAEEIFNFBBO.PMEEFNOLAGF(0, 1) == 0)
				{
					result = 7;
				}
				if (Progress.MEMJPLGOMAF() >= 4 && NAEEIFNFBBO.PMEEFNOLAGF(0, 2) == 0)
				{
					result = 12;
				}
				if (Progress.OGIFKLFHIAA(fed) >= 100f && NAEEIFNFBBO.PMEEFNOLAGF(0, 1) == 0)
				{
					result = 8;
				}
				if (Progress.OGIFKLFHIAA(fed) <= 0f && NAEEIFNFBBO.PMEEFNOLAGF(0, 1) == 0)
				{
					result = 10;
				}
			}
			if (GKNIAFAOLJK == Characters.star)
			{
				int num2 = Progress.NNDBKGPNCGE(id);
				if (num2 > 0 && NAEEIFNFBBO.PMEEFNOLAGF(0, 1) == 0)
				{
					result = 7;
				}
				if (num2 < 0 && NAEEIFNFBBO.PMEEFNOLAGF(0, 1) == 0)
				{
					result = 6;
				}
				if (Progress.MEMJPLGOMAF() >= 4 && NAEEIFNFBBO.PMEEFNOLAGF(0, 2) == 0)
				{
					result = 13;
				}
				if (Progress.OGIFKLFHIAA(fed) >= 100f && NAEEIFNFBBO.PMEEFNOLAGF(0, 1) == 0)
				{
					result = 9;
				}
				if (Progress.OGIFKLFHIAA(fed) <= 0f && NAEEIFNFBBO.PMEEFNOLAGF(0, 1) == 0)
				{
					result = 11;
				}
			}
		}
		return result;
	}

	public int FBIIPBMKAGK(int DALPIHKOBFO = 0)
	{
		int result = 0;
		if (id > 0 && fed > 0 && fed < Characters.no_feds)
		{
			if ((DALPIHKOBFO >= 4 || DALPIHKOBFO == 0) && (id == Characters.fedData[fed].champ[4, 1] || id == Characters.fedData[fed].champ[5, 1]))
			{
				result = 4;
			}
			if ((DALPIHKOBFO == 3 || DALPIHKOBFO == 0) && id == Characters.fedData[fed].champ[3, 1])
			{
				result = 3;
			}
			if ((DALPIHKOBFO == 2 || DALPIHKOBFO == 0) && id == Characters.fedData[fed].champ[2, 1])
			{
				result = 2;
			}
			if ((DALPIHKOBFO == 1 || DALPIHKOBFO == 0) && id == Characters.fedData[fed].champ[1, 1])
			{
				result = 1;
			}
		}
		return result;
	}

	public int KJMGEOPAOKK(int HAAJHJFGODL, int IOOEGAFELJM = 0)
	{
		Debug.Log((object)("Assigning opponent for date=" + HAAJHJFGODL));
		int num = 0;
		int num2 = 1;
		int num3 = 0;
		int num4 = 0;
		Roster roster = Characters.fedData[fed];
		int num5 = roster.ENILFPLDMFM();
		do
		{
			num = roster.LNODBEMGJCD();
			if (Progress.gimmick[HAAJHJFGODL] != 24)
			{
				num4 = NAEEIFNFBBO.PMEEFNOLAGF(1, roster.size);
				if (id > 0 && Characters.c[roster.roster[num4]].relationship[4] == id)
				{
					num = roster.roster[num4];
				}
				if (NAEEIFNFBBO.PMEEFNOLAGF(0, 3) == 0 && relationship[4] > 0 && Characters.c[relationship[4]].fed == fed)
				{
					num = relationship[4];
				}
				if (IOOEGAFELJM == 0 && clause == 8 && fed <= Characters.school && FBIIPBMKAGK() == 0 && NAEEIFNFBBO.PMEEFNOLAGF(0, 1) == 0)
				{
					num4 = NAEEIFNFBBO.PMEEFNOLAGF(1, 2);
					if (gender > 0)
					{
						num4 = 3;
					}
					if (relationship[2] > 0 && fed != 8)
					{
						num4 = 4;
					}
					num = roster.champ[num4, 1];
				}
			}
			if (num3 >= 99 || (NAEEIFNFBBO.CBMHGKFFHJE == 0 && Characters.fed == 0) || roster.size <= 1)
			{
				num = NAEEIFNFBBO.PMEEFNOLAGF(1, Characters.no_chars);
			}
			if (NAEEIFNFBBO.CBMHGKFFHJE == 1 && IOOEGAFELJM == 0 && Progress.gimmick[HAAJHJFGODL] == 24 && NAEEIFNFBBO.PMEEFNOLAGF(0, 1) == 0)
			{
				num = NAEEIFNFBBO.PMEEFNOLAGF(1, Characters.no_chars);
			}
			if (NAEEIFNFBBO.CBMHGKFFHJE == 1 && Progress.show[HAAJHJFGODL] >= 5 && Progress.show[HAAJHJFGODL] <= 6)
			{
				num = NAEEIFNFBBO.PMEEFNOLAGF(1, Characters.no_chars);
			}
			if (NAEEIFNFBBO.CBMHGKFFHJE > 0 && Progress.show[HAAJHJFGODL] == 4 && (IOOEGAFELJM == 0 || (IOOEGAFELJM == 1 && FFCEGMEAIBP.OLJFOJOLLOM > 0) || (IOOEGAFELJM == 1 && FFCEGMEAIBP.OLJFOJOLLOM <= 0 && NAEEIFNFBBO.PMEEFNOLAGF(0, 1) == 0)))
			{
				int num6 = Mathf.Abs(Progress.opponent[HAAJHJFGODL]);
				if (Progress.opponent[HAAJHJFGODL] > 0)
				{
					num6 = Characters.c[Progress.opponent[HAAJHJFGODL]].fed;
				}
				num = Characters.fedData[num6].LNODBEMGJCD();
				if (num3 == 1)
				{
					for (int num7 = 4; num7 >= 1; num7--)
					{
						if (FBIIPBMKAGK(num7) > 0 && Characters.fedData[num6].champ[num7, 1] > 0)
						{
							num = Characters.fedData[num6].champ[num7, 1];
						}
					}
				}
			}
			num2 = 1;
			num3++;
			Character character = Characters.c[num];
			if (IOOEGAFELJM == 0 && (FFCEGMEAIBP.FFABCMJINFF == 2 || FFCEGMEAIBP.OLJFOJOLLOM > 0) && NAEEIFNFBBO.PMEEFNOLAGF(0, 3) > 0 && character.heel == heel && FCLMBNCBFLE(num) >= 0 && character.FBIIPBMKAGK() == 0)
			{
				num2 = 0;
			}
			int num8 = 0;
			if (gender > 0)
			{
				if (FBIIPBMKAGK(1) > 0 || FBIIPBMKAGK(2) > 0 || FBIIPBMKAGK(4) > 0)
				{
					num8 = 1;
				}
			}
			else if (FBIIPBMKAGK(3) > 0)
			{
				num8 = 1;
			}
			if (num8 == 0 && num5 > 2 && character.gender != gender && FCLMBNCBFLE(num) >= 0)
			{
				if (NAEEIFNFBBO.PMEEFNOLAGF(0, 5) > 0)
				{
					num2 = 0;
				}
				if (character.gender == 1 && gender == 0 && (height >= 1f || bodyMass > 0f) && NAEEIFNFBBO.PMEEFNOLAGF(0, 5) > 0)
				{
					num2 = 0;
				}
				if (gender == 1 && character.gender == 0 && character.height >= 1f && NAEEIFNFBBO.PMEEFNOLAGF(0, 5) > 0)
				{
					num2 = 0;
				}
				if (gender == 1 && character.gender == 0 && character.bodyMass >= 0f && NAEEIFNFBBO.PMEEFNOLAGF(0, 5) > 0)
				{
					num2 = 0;
				}
			}
			if (((character.role != 1 && NAEEIFNFBBO.PMEEFNOLAGF(0, 4) > 0) || character.role == 3) && character.FBIIPBMKAGK() == 0)
			{
				num2 = 0;
			}
			if (NAEEIFNFBBO.CBMHGKFFHJE > 0 && (Random.Range(0f, 100f) > character.health || character.injury != 0 || character.absent != 0 || character.dead > 0))
			{
				num2 = 0;
			}
			if (NAEEIFNFBBO.CBMHGKFFHJE == 2 && character.fed == Progress.fed && character.worked > 0 && num3 < 50)
			{
				num2 = 0;
			}
			if (NAEEIFNFBBO.CBMHGKFFHJE > 0 && character.FBIIPBMKAGK() > 0 && fed == character.fed)
			{
				if (IOOEGAFELJM == 1)
				{
					num2 = 0;
				}
				if (FCLMBNCBFLE(num) >= 0 && FCLMBNCBFLE(roster.booker) <= 0 && clause != 8 && Progress.mission != 8)
				{
					if (stat[1] < roster.rating && stat[1] < character.stat[1] && Random.Range(50f, stat[1]) < Random.Range(50f, character.stat[1]))
					{
						num2 = 0;
					}
					if (NAEEIFNFBBO.CBMHGKFFHJE == 1 && id == Characters.star && Progress.NNDBKGPNCGE() < 1 && Random.Range(50f, stat[1]) < Random.Range(50f, character.stat[1]))
					{
						num2 = 0;
					}
				}
				if (NAEEIFNFBBO.CBMHGKFFHJE == 1 && id == Characters.star && FBIIPBMKAGK() > 0 && NAEEIFNFBBO.PMEEFNOLAGF(0, 1) > 0)
				{
					num2 = 0;
				}
			}
			if (NAEEIFNFBBO.CBMHGKFFHJE == 1)
			{
				if (relationship[1] > 0 && num == relationship[1])
				{
					num2 = 0;
				}
				if (relationship[2] > 0 && num == relationship[2])
				{
					num2 = 0;
				}
				if (id == roster.champ[4, 1] && num == roster.champ[5, 1])
				{
					num2 = 0;
				}
				if (id == roster.champ[5, 1] && num == roster.champ[4, 1])
				{
					num2 = 0;
				}
			}
			if (NAEEIFNFBBO.CBMHGKFFHJE > 0 && character.fed == 0)
			{
				num2 = 0;
			}
			if (NAEEIFNFBBO.CBMHGKFFHJE == 0 && Progress.charUnlock[num] == 0)
			{
				num2 = 0;
			}
			if (id == num || (NAEEIFNFBBO.CBMHGKFFHJE == 1 && num == Characters.star))
			{
				num2 = 0;
			}
			if (NAEEIFNFBBO.CBMHGKFFHJE == 1 && num2 > 0 && Progress.CMCNBOCGINF(num, 1) > 0 && NAEEIFNFBBO.PMEEFNOLAGF(0, 1) > 0)
			{
				num2 = 0;
			}
			if (IOOEGAFELJM == 1 && num2 > 0 && FFCEGMEAIBP.CADGOLBBAEC(num) > 0)
			{
				num2 = 0;
			}
		}
		while (num2 == 0 && num3 < 100);
		Debug.Log((object)("its=" + num3 + " to find opponent " + num + " for " + id));
		return num;
	}

	public void PCDGNPANFBI(int JBOLDNLFBKF, float JOKLIBNKPIF = 1f)
	{
		//IL_03c4: Unknown result type (might be due to invalid IL or missing references)
		//IL_04ae: Unknown result type (might be due to invalid IL or missing references)
		JOKLIBNKPIF *= MBLIOKEDHHB.MCJHGEHEPMD;
		DFOGOCNBECG dFOGOCNBECG = NJBJIIIACEP.OAAMGFLINOB[player];
		if (JBOLDNLFBKF >= 2 && JBOLDNLFBKF <= 5 && ((dFOGOCNBECG.OJAJENJLBMF >= 0 && dFOGOCNBECG.DDGDGJAKPIA >= 1f) || LIPNHOMGGHF.FAKHAFKOBPB != 50))
		{
			if (LIPNHOMGGHF.FAKHAFKOBPB == 50)
			{
				dFOGOCNBECG.HLGALFAGDGC -= 16f * JOKLIBNKPIF;
				if (dFOGOCNBECG.BBBGPIILOBB < 1000f)
				{
					dFOGOCNBECG.BBBGPIILOBB += 0.4f * JOKLIBNKPIF;
				}
			}
			else
			{
				health -= 0.4f * JOKLIBNKPIF;
				spirit += 0.04f * JOKLIBNKPIF;
				if (relationship[2] > 0 && relationship[1] == 0)
				{
					health += Characters.c[relationship[2]].stat[6] / 1000f;
					spirit += 0.01f * JOKLIBNKPIF;
				}
				if (relationship[1] > 0)
				{
					health += Characters.c[relationship[1]].stat[6] / 1000f;
					spirit += 0.01f * JOKLIBNKPIF;
				}
			}
			if (JOKLIBNKPIF <= 1f && NAEEIFNFBBO.PMEEFNOLAGF(0, Mathf.RoundToInt(20f * (1f / JOKLIBNKPIF))) == 0)
			{
				dFOGOCNBECG.JHOHLBMBOLF(-0.75f);
			}
			float num = LMGDMDBABAJ(JBOLDNLFBKF) * JOKLIBNKPIF;
			int[] array = new int[7];
			for (int i = 1; i <= 6; i++)
			{
				array[i] = Mathf.RoundToInt(stat[i]);
			}
			if (NAEEIFNFBBO.CBMHGKFFHJE > 0)
			{
				stat[JBOLDNLFBKF] += num;
				if (dFOGOCNBECG.NLDPMDNKGIC < 60 || dFOGOCNBECG.NLDPMDNKGIC >= 70)
				{
					stat[6] += num * ((110f - stat[6]) / 125f);
				}
				if (JBOLDNLFBKF == 2)
				{
					CGCGAAFNCED(Random.Range(0f, num * 2f), num * 2f);
				}
				if (JBOLDNLFBKF == 3)
				{
					CGCGAAFNCED(Random.Range(0f - num, num), Random.Range(0f - num, num));
				}
				if (JBOLDNLFBKF == 4 || JBOLDNLFBKF == 5)
				{
					CGCGAAFNCED(0f - num, 0f - Random.Range(0f, num));
				}
				for (int i = 2; i <= 5; i++)
				{
					float num2 = num * (stat[i] / 800f);
					if (anim >= 1000 && anim < 1400)
					{
						num2 /= 2f;
					}
					if (JBOLDNLFBKF >= 4 && JBOLDNLFBKF <= 5 && i >= 4 && i <= 5)
					{
						num2 /= 2f;
					}
					if (i != JBOLDNLFBKF)
					{
						stat[i] -= num2;
					}
				}
			}
			LLJKACBKKJM();
			if (id == Characters.star)
			{
				for (int i = 1; i <= 6; i++)
				{
					if (Mathf.RoundToInt(stat[i]) < array[i])
					{
						if (LIPNHOMGGHF.FAKHAFKOBPB != 50 && i >= 2 && i <= 5)
						{
							CHLPMKEGJBJ.DNNPEAOCDOG(CHLPMKEGJBJ.AEJEOKACNBJ, 1f);
							GLPGLJAJJOP.CIANHEGIANJ = 1;
						}
						if (LIPNHOMGGHF.FAKHAFKOBPB == 50 && NAEEIFNFBBO.CBMHGKFFHJE == 1)
						{
							dFOGOCNBECG.BBBGPIILOBB -= 20f * JOKLIBNKPIF;
							if (NJBJIIIACEP.DCAFAIGGFCC != null)
							{
								if (NJBJIIIACEP.DCAFAIGGFCC[1].GHGLMKCECOI == 0f)
								{
									CHLPMKEGJBJ.DNNPEAOCDOG(CHLPMKEGJBJ.AEJEOKACNBJ, 1f);
								}
								NJBJIIIACEP.DCAFAIGGFCC[1].BFBKLJHKKGE(Characters.statName[i] + ": " + Mathf.RoundToInt(stat[i]).ToString("0") + "%", new Color(0.9f, 0.1f, 0.1f));
							}
						}
					}
					if (Mathf.RoundToInt(stat[i]) <= array[i])
					{
						continue;
					}
					if (LIPNHOMGGHF.FAKHAFKOBPB != 50 && i >= 2 && i <= 5)
					{
						CHLPMKEGJBJ.DNNPEAOCDOG(CHLPMKEGJBJ.MBEMMCMOJFF, 1f);
						GLPGLJAJJOP.CIANHEGIANJ = 1;
					}
					if (LIPNHOMGGHF.FAKHAFKOBPB != 50 || NAEEIFNFBBO.CBMHGKFFHJE != 1)
					{
						continue;
					}
					dFOGOCNBECG.BBBGPIILOBB += 40f * JOKLIBNKPIF;
					if (NJBJIIIACEP.DCAFAIGGFCC != null)
					{
						if (NJBJIIIACEP.DCAFAIGGFCC[1].GHGLMKCECOI == 0f)
						{
							CHLPMKEGJBJ.DNNPEAOCDOG(CHLPMKEGJBJ.MBEMMCMOJFF, 1f);
						}
						NJBJIIIACEP.DCAFAIGGFCC[1].BFBKLJHKKGE(Characters.statName[i] + ": " + Mathf.RoundToInt(stat[i]).ToString("0") + "%", new Color(0.1f, 0.9f, 0.1f));
					}
				}
			}
			if (NAEEIFNFBBO.CBMHGKFFHJE == 1 && id == Characters.star && dFOGOCNBECG.DDGDGJAKPIA < 50f && Progress.progress == 10 && Progress.show[Progress.date] > 0)
			{
				NEGAFEHECNL.PCMJIACMFFN(1724, JBOLDNLFBKF, Progress.fed, (int)dFOGOCNBECG.HLGALFAGDGC);
			}
		}
		if (LIPNHOMGGHF.FAKHAFKOBPB == 50 && dFOGOCNBECG.HLGALFAGDGC < 50f && ((dFOGOCNBECG.NLDPMDNKGIC == 0 && dFOGOCNBECG.LHFJJPOPIAA > 0f && dFOGOCNBECG.AAFGJIPIMDE > 30f) || (dFOGOCNBECG.NLDPMDNKGIC == 10 && dFOGOCNBECG.FDIDJMFDFBO > 30f)))
		{
			dFOGOCNBECG.JHOHLBMBOLF(-0.5f);
			dFOGOCNBECG.BBBGPIILOBB -= 25f;
			dFOGOCNBECG.PDECNBJMEIL(805);
			dFOGOCNBECG.LHFJJPOPIAA = 0f;
			dFOGOCNBECG.OHBOIDGNIOE[0] = 3;
			dFOGOCNBECG.EJPKJOFMIAI[0] = 88f;
			for (int j = 1; j <= 3; j++)
			{
				dFOGOCNBECG.OHBOIDGNIOE[j] = -1;
			}
		}
	}

	public int FCLMBNCBFLE(int GKNIAFAOLJK, int FPMKDDJHELJ = 1)
	{
		Character character = Characters.c[GKNIAFAOLJK];
		int num = 0;
		for (int i = 1; i <= 6; i++)
		{
			int num2 = 1;
			if (FPMKDDJHELJ > 0)
			{
				if (i >= 5)
				{
					num2 = 0;
				}
			}
			else if (i <= 4)
			{
				num2 = 0;
			}
			if (num2 <= 0)
			{
				continue;
			}
			if (i <= 3 || i == 5)
			{
				if (relationship[i] == GKNIAFAOLJK || character.relationship[i] == id)
				{
					num = 1;
				}
			}
			else if (relationship[i] == GKNIAFAOLJK || character.relationship[i] == id)
			{
				num = -1;
			}
		}
		if (NAEEIFNFBBO.LFIGGMFBHFB > 0 && num > 0 && gender != character.gender && ((age >= 16 && character.age >= 16 && Mathf.Abs(age - character.age) < 16) || (age >= 10 && character.age >= 10 && age == character.age)))
		{
			num = 69;
		}
		if (grudge == GKNIAFAOLJK || character.grudge == id)
		{
			num = -1;
		}
		if (LIPNHOMGGHF.FAKHAFKOBPB == 50 && NAEEIFNFBBO.CBMHGKFFHJE == 1 && Progress.show[Progress.date] == 6 && World.location == 14 && num == 0)
		{
			num = 1;
		}
		return num;
	}

	public void PNNCNPKGGGD(int APCLJHNGGFM, int MFPNGMKGMFA = 0, int OHGOLBJEPGL = 0)
	{
		int num = 0;
		int num2 = 0;
		id = APCLJHNGGFM;
		Debug.Log((object)("Generating character " + id));
		for (int i = 1; i <= Characters.no_costumes; i++)
		{
			if (costume[i] == null)
			{
				costume[i] = new Costume();
			}
		}
		scar = new int[17];
		num = NAEEIFNFBBO.PMEEFNOLAGF(1, Characters.no_chars);
		Debug.Log((object)("Copying " + Characters.c[num].name + "'s build"));
		GNKFAMLICHJ(Characters.c[num], 0);
		age = NAEEIFNFBBO.PMEEFNOLAGF(18, 40);
		if (MFPNGMKGMFA > 0 || OHGOLBJEPGL > 0)
		{
			age = 1;
		}
		headSize = PIMDNGJLDLM();
		voice = MAFAKOFAFCG();
		num2 = 0;
		do
		{
			num = NAEEIFNFBBO.PMEEFNOLAGF(1, Characters.no_chars);
			num2++;
		}
		while (num2 < 1000 && Characters.c[num].gender != gender);
		if (MFPNGMKGMFA > 0 && gender == 1)
		{
			num = MFPNGMKGMFA;
		}
		if (OHGOLBJEPGL > 0 && gender == 0)
		{
			num = OHGOLBJEPGL;
		}
		Debug.Log((object)("Copying " + Characters.c[num].name + "'s face"));
		for (int j = 1; j <= Characters.no_costumes; j++)
		{
			costume[j].JIIFJIOKOON(Characters.c[num].costume[j], 3, 3);
		}
		num2 = 0;
		do
		{
			num = NAEEIFNFBBO.PMEEFNOLAGF(1, Characters.no_chars);
			num2++;
		}
		while (num2 < 1000 && (Characters.c[num].costume[1].DOMMLLHKCFO() != costume[1].DOMMLLHKCFO() || Characters.c[num].costume[1].shape[17] == 0));
		if (costume[1].DOMMLLHKCFO() == 2)
		{
			Debug.Log((object)("Copying " + Characters.c[num].name + "'s hair colour for black person"));
		}
		KFCCIPFNPBF(Characters.c[num], 0);
		num2 = 0;
		do
		{
			num = NAEEIFNFBBO.PMEEFNOLAGF(1, Characters.no_chars);
			num2++;
		}
		while (num2 < 1000 && Characters.c[num].gender != gender);
		KFCCIPFNPBF(Characters.c[num]);
		num2 = 0;
		do
		{
			num = NAEEIFNFBBO.PMEEFNOLAGF(1, Characters.no_chars);
			num2++;
		}
		while (num2 < 1000 && Characters.c[num].gender != gender);
		KDLENDDFLKJ(Characters.c[num], 1);
		num = NAEEIFNFBBO.PMEEFNOLAGF(1, Characters.no_chars);
		OPGJPHFIOEN(Characters.c[num]);
		num = NAEEIFNFBBO.PMEEFNOLAGF(1, Characters.no_chars);
		KCFGMALGOJI(Characters.c[num]);
		num = NAEEIFNFBBO.PMEEFNOLAGF(1, Characters.no_chars);
		DOIDHMGAHBL(Characters.c[num]);
		num = NAEEIFNFBBO.PMEEFNOLAGF(1, Characters.no_chars);
		DPGPCEHJJCC(Characters.c[num]);
		prop = 0;
		name = HIJCAIAJJGJ();
		if (MFPNGMKGMFA > 0)
		{
			name = HLCNDKJOKPN() + " " + Characters.c[MFPNGMKGMFA].HLCNDKJOKPN(1);
		}
		if (OHGOLBJEPGL > 0)
		{
			name = HLCNDKJOKPN() + " " + Characters.c[OHGOLBJEPGL].HLCNDKJOKPN(1);
		}
		role = 1;
		heel = NAEEIFNFBBO.PMEEFNOLAGF(0, 1);
		health = 100f;
		injury = 0;
		injuryTime = 0;
		dead = 0;
		for (int k = 1; k <= 6; k++)
		{
			stat[k] = NAEEIFNFBBO.PMEEFNOLAGF(60, 80);
		}
		experience = new int[11];
		relationship = new int[7];
		negotiated = 0;
		agreement = 0;
		promo = 0;
		GPKKLIIIENE();
	}

	public void DPGPCEHJJCC(Character NEACJOFCKBJ)
	{
		music = NEACJOFCKBJ.music;
		musicSpeed = NEACJOFCKBJ.musicSpeed;
		light = NEACJOFCKBJ.light;
		pyro = NEACJOFCKBJ.pyro;
	}

	public int EMADICAHCBN(int PHLCOEJAPHB = 1)
	{
		int num = 0;
		int num2 = 0;
		int num3 = 0;
		do
		{
			num = NAEEIFNFBBO.PMEEFNOLAGF(1, Characters.no_chars);
			num2 = 1;
			num3++;
			if (PHLCOEJAPHB > 0 && Characters.c[num].gender != gender)
			{
				num2 = 0;
			}
			if (num == id || Characters.c[num].fed == fed)
			{
				num2 = 0;
			}
		}
		while (num3 < 1000 && num2 == 0);
		return num;
	}

	public int ICICHIAODHL()
	{
		int num = salary;
		int result = 0;
		for (int i = 1; i <= Characters.fedData[fed].size; i++)
		{
			Character character = Characters.c[Characters.fedData[fed].roster[i]];
			if (character.salary > num && character.absent == 0 && character.fed == fed)
			{
				result = character.id;
				num = character.salary;
			}
		}
		return result;
	}

	public int BENEBMIOFBD(int NKEDCLBOOMJ)
	{
		int result = 1;
		if (NKEDCLBOOMJ == 1 && gender > 0 && height < 1f && bodyMass <= 0f)
		{
			result = 0;
		}
		if (NKEDCLBOOMJ == 3 && gender == 0)
		{
			string text = Characters.fedData[fed].beltName[3];
			if (text.Length >= 5 && (text.Substring(0, 5) == "Women" || text.Substring(0, 4) == "Diva" || text == "Female"))
			{
				result = 0;
			}
			if (height >= 1f || bodyMass + muscleMass > (1f - height) * 100f)
			{
				result = 0;
			}
		}
		return result;
	}

	public string DBAHDHJBCLN()
	{
		float num = height * BKDJPJKGHMD();
		int num2 = (Mathf.RoundToInt(num * 100f) - 26) / 12;
		string text = num2 + "ft";
		int num3 = Mathf.RoundToInt(num * 100f) - (num2 * 12 + 26);
		if (num3 > 0)
		{
			text = text + " " + num3 + "in";
		}
		return text;
	}

	public int ICBIMCKOOFL()
	{
		int num = 0;
		for (int i = 1; i <= Characters.no_feds; i++)
		{
			num += experience[i];
		}
		return num;
	}

	public float EMGGNLCKOHF()
	{
		float num = stat[1];
		if (NAEEIFNFBBO.CBMHGKFFHJE == 1)
		{
			Debug.Log((object)(name + "'s height+mass=" + height + bodyMass / 1000f));
			if (FFCEGMEAIBP.NHMKFGOLHJA == 18 && (height + bodyMass / 1000f >= 1.05f || height >= 1.05f))
			{
				num *= 1.1f;
			}
			if (FFCEGMEAIBP.FEAOFHKANPP == 18 && (height + bodyMass / 1000f >= 1.05f || height >= 1.05f))
			{
				num = (num + 50f) / 2f;
			}
			if (FFCEGMEAIBP.NHMKFGOLHJA == 19 && height < 1f)
			{
				num *= 1.1f;
			}
			if (FFCEGMEAIBP.NHMKFGOLHJA == 19 && stat[4] > num)
			{
				num = stat[4];
			}
			if (FFCEGMEAIBP.FEAOFHKANPP == 19 && height < 1f)
			{
				num = (num + 50f) / 2f;
			}
			if (FFCEGMEAIBP.NHMKFGOLHJA == 20 && muscleMass > num)
			{
				num = muscleMass;
			}
			if (FFCEGMEAIBP.NHMKFGOLHJA == 20 && stat[2] > num)
			{
				num = stat[2];
			}
			if (FFCEGMEAIBP.FEAOFHKANPP == 20 && stat[2] > 75f)
			{
				num -= stat[2] - 75f;
			}
			if (FFCEGMEAIBP.FEAOFHKANPP == 20 && muscleMass == 0f)
			{
				num = (num + 50f) / 2f;
			}
			if (FFCEGMEAIBP.NHMKFGOLHJA == -id)
			{
				num *= 1.1f;
			}
			if (FFCEGMEAIBP.FEAOFHKANPP == -id)
			{
				num = (num + 50f) / 2f;
			}
			if (FFCEGMEAIBP.NHMKFGOLHJA == 7 && gender == 1)
			{
				num *= 1.1f;
			}
			if ((FFCEGMEAIBP.NHMKFGOLHJA == 7 && gender == 0) || (FFCEGMEAIBP.FEAOFHKANPP == 7 && gender == 1))
			{
				num = (num + 50f) / 2f;
			}
			if (FFCEGMEAIBP.NHMKFGOLHJA == 26 && heel == 0)
			{
				num *= 1.1f;
			}
			if (FFCEGMEAIBP.FEAOFHKANPP == 26 && heel == 0)
			{
				num = (num + 50f) / 2f;
			}
			if (FFCEGMEAIBP.NHMKFGOLHJA == 27 && heel == 1)
			{
				num *= 1.1f;
			}
			if (FFCEGMEAIBP.FEAOFHKANPP == 27 && heel == 1)
			{
				num = (num + 50f) / 2f;
			}
			if (home > 0 && (home < 7 || home > 10) && FFCEGMEAIBP.KGPAKLDDOFA == home)
			{
				num *= 1.1f;
			}
		}
		return num;
	}

	public void OPGJPHFIOEN(Character NEACJOFCKBJ)
	{
		for (int i = 0; i <= 16; i++)
		{
			moveFront[i] = NEACJOFCKBJ.moveFront[i];
		}
		for (int j = 0; j <= 8; j++)
		{
			moveBack[j] = NEACJOFCKBJ.moveBack[j];
		}
		for (int k = 1; k <= 6; k++)
		{
			moveGround[k] = NEACJOFCKBJ.moveGround[k];
		}
	}

	public string LFEPPKMEOEM()
	{
		return CLDFPOBFKKK().ToString("0") + "lbs";
	}

	public float PIMDNGJLDLM()
	{
		float result = 1f;
		float num = KKONGLJPBAG();
		if (num < 18f)
		{
			result = 2f - num / 18f;
			result = (result + 1f) / 2f;
		}
		return result;
	}

	public int OKLCBJCGAPJ(int GKNIAFAOLJK)
	{
		int result = 0;
		int num = FCLMBNCBFLE(GKNIAFAOLJK);
		if (num == 0 && role == 1 && Characters.c[GKNIAFAOLJK].role == 1)
		{
			result = ((heel == Characters.c[GKNIAFAOLJK].heel) ? 1 : (-1));
		}
		if (num > 0)
		{
			result = 2;
		}
		if (num < 0)
		{
			result = -2;
		}
		return result;
	}

	public int BBCGJHJLNNL(int GKNIAFAOLJK)
	{
		int num = 0;
		int num2 = 0;
		int num3 = 0;
		do
		{
			num = NAEEIFNFBBO.PMEEFNOLAGF(1, 10);
			if (num3 > 10)
			{
				num = NAEEIFNFBBO.PMEEFNOLAGF(0, 10);
			}
			num3++;
			num2 = 1;
			if (num >= 1 && num <= 6 && stat[num] <= Characters.c[GKNIAFAOLJK].stat[num])
			{
				num2 = 0;
			}
			if (num == 7)
			{
				if (stat[1] <= Characters.c[GKNIAFAOLJK].stat[1])
				{
					num2 = 0;
				}
				if (stat[2] <= Characters.c[GKNIAFAOLJK].stat[2])
				{
					num2 = 0;
				}
				if (stat[3] <= Characters.c[GKNIAFAOLJK].stat[3])
				{
					num2 = 0;
				}
				if (stat[4] <= Characters.c[GKNIAFAOLJK].stat[4])
				{
					num2 = 0;
				}
				if (stat[5] <= Characters.c[GKNIAFAOLJK].stat[5])
				{
					num2 = 0;
				}
				if (stat[6] <= Characters.c[GKNIAFAOLJK].stat[6])
				{
					num2 = 0;
				}
			}
			if (num == 8 && age <= Characters.c[GKNIAFAOLJK].age)
			{
				num2 = 0;
			}
			if (num == 9 && age >= Characters.c[GKNIAFAOLJK].age)
			{
				num2 = 0;
			}
			if (num == 10 && height <= Characters.c[GKNIAFAOLJK].height)
			{
				num2 = 0;
			}
		}
		while (num > 0 && num2 == 0);
		return num;
	}

	public string LHHLFJJGHBB(int BLDKCPIDLJB, int DGEMNIAJKLE = 1)
	{
		string text = "Limb " + BLDKCPIDLJB;
		if (BLDKCPIDLJB == 1)
		{
			text = "Hip";
		}
		if (BLDKCPIDLJB == 2)
		{
			text = "Rib";
		}
		if (BLDKCPIDLJB == 3)
		{
			text = "Head";
		}
		if (BLDKCPIDLJB == 4 || BLDKCPIDLJB == 6)
		{
			text = "Thigh";
		}
		if (BLDKCPIDLJB == 5 || BLDKCPIDLJB == 7)
		{
			text = "Shin";
		}
		if (BLDKCPIDLJB == 8 || BLDKCPIDLJB == 11)
		{
			text = "Shoulder";
		}
		if (BLDKCPIDLJB == 9 || BLDKCPIDLJB == 12)
		{
			text = "Forearm";
		}
		if (BLDKCPIDLJB == 10 || BLDKCPIDLJB == 13)
		{
			text = "Hand";
		}
		if (BLDKCPIDLJB == 14 || BLDKCPIDLJB == 15)
		{
			text = "Foot";
		}
		if (BLDKCPIDLJB == 16)
		{
			text = "Neck";
		}
		if (DGEMNIAJKLE > 0)
		{
			if (BLDKCPIDLJB == 4 || BLDKCPIDLJB == 5 || (BLDKCPIDLJB >= 8 && BLDKCPIDLJB <= 10) || BLDKCPIDLJB == 14)
			{
				text = "Right " + text;
			}
			if (BLDKCPIDLJB == 6 || BLDKCPIDLJB == 7 || (BLDKCPIDLJB >= 11 && BLDKCPIDLJB <= 13) || BLDKCPIDLJB == 15)
			{
				text = "Left " + text;
			}
		}
		return text;
	}

	public void EPBEIEDHBOG(int GKNIAFAOLJK)
	{
		Debug.Log((object)(name + " forming team with " + GKNIAFAOLJK));
		if (NAEEIFNFBBO.CBMHGKFFHJE <= 0)
		{
			return;
		}
		Character character = Characters.c[GKNIAFAOLJK];
		if (relationship[3] == 0)
		{
			DADEOGCFAAN(GKNIAFAOLJK, 1);
		}
		if (relationship[4] == GKNIAFAOLJK)
		{
			relationship[4] = 0;
		}
		if (character.relationship[4] == GKNIAFAOLJK)
		{
			character.relationship[4] = 0;
		}
		heel = character.heel;
		relationship[2] = GKNIAFAOLJK;
		character.relationship[2] = id;
		Debug.Log((object)("Setting " + name + "'s team mate to " + relationship[2] + " (" + character.name + ")"));
		if (NAEEIFNFBBO.CBMHGKFFHJE == 1 && id == Characters.star && NEGAFEHECNL.LODPJDDLEKI != 1018 && NEGAFEHECNL.LODPJDDLEKI != 1019)
		{
			int num = Progress.EECNBHBIHGG();
			Progress.match[num] = 14;
			if (NAEEIFNFBBO.PMEEFNOLAGF(0, 1) == 0)
			{
				Progress.promo[num] = 1018;
			}
			if (relationship[1] > 0 && relationship[1] != relationship[2] && NAEEIFNFBBO.PMEEFNOLAGF(0, 1) == 0)
			{
				Progress.promo[num] = 1019;
			}
			if (Progress.promo[num] == 0 && NAEEIFNFBBO.PMEEFNOLAGF(0, 1) == 0)
			{
				Progress.gimmick[num] = 25;
				Progress.promo[num] = 1093;
			}
		}
	}

	public string HLCNDKJOKPN(int NMOBKBLHDFK = 0)
	{
		string[] array = name.Split(' ');
		if (NMOBKBLHDFK == 0)
		{
			return array[0];
		}
		return array[^1];
	}

	public string HIJCAIAJJGJ()
	{
		string text = "Character " + id;
		int num = 0;
		int num2 = 0;
		string[] array = new string[125]
		{
			"Vic", "Eddie", "Matt", "Liam", "Stuart", "Scott", "Mike", "Gez", "Adam", "Joe",
			"Lee", "Alan", "Dennis", "Peter", "Leon", "Andy", "Theo", "Dan", "Henry", "Grant",
			"Anton", "Desmond", "Arnie", "Tom", "Paul", "Tony", "Nick", "Steve", "Vince", "John",
			"Gordon", "Chris", "Rob", "Ray", "Mick", "Rick", "Abe", "Nate", "Dave", "David",
			"Ian", "Trent", "Fred", "Kanye", "Sean", "Shawn", "Nasir", "George", "Obie", "Robin",
			"Keith", "Tyler", "Theo", "Tim", "Jerry", "Larry", "Ted", "Lance", "Gareth", "Kevin",
			"Frank", "Bruce", "Gavin", "Cody", "Noel", "Simon", "Raul", "Patrick", "Martin", "Michael",
			"Eric", "James", "Pedro", "Jordan", "Kristoff", "Kendrick", "Jose", "Luvy", "Jay", "Ollie",
			"Marshall", "Nicholas", "Christopher", "Jesus", "Muhammad", "Will", "William", "Bill", "Todd", "Toby",
			"Thomas", "Arthur", "Howard", "Rupert", "Harold", "Phil", "Philip", "Jonathan", "Wyatt", "Jeremiah",
			"Jim", "Jimmy", "Vincent", "Ross", "Raymond", "Pete", "Tommy", "Billy", "Danny", "Matty",
			"Matthew", "Perry", "Douglas", "Leondre", "Leon", "Victor", "Andrew", "Silvio", "Edward", "Wayne",
			"Dwayne", "Randy", "Brian", "Barney", "Alfonso"
		};
		string[] array2 = new string[76]
		{
			"Vivian", "Elizabeth", "Deborah", "Rachel", "Ruth", "Mary", "Miriam", "Esther", "Sarah", "Jessica",
			"Leah", "Delilah", "Judith", "Veronica", "Catherine", "Emma", "Rebecca", "Vannessa", "Clara", "Naomi",
			"Nicola", "Monica", "Jezebel", "Victoria", "Jane", "Louisa", "Louise", "Emily", "Dawn", "Sharon",
			"Wendy", "Helen", "Samantha", "Heather", "Sheila", "Beth", "Rose", "Cassandra", "Laura", "Angelina",
			"Caroline", "Helen", "Karen", "Pamela", "Penelope", "Lisa", "Eliza", "Beatrice", "Fanny", "Jennifer",
			"Lucy", "Fay", "Amy", "Margaret", "Nancy", "Sally", "Sandra", "Claire", "Clare", "Lauren",
			"Tamara", "Jenny", "Trish", "Patricia", "Matilda", "Tawny", "Carmela", "Susan", "Kay", "Janet",
			"Deborah", "Debbie", "Stacey", "Linda", "Imogen", "Ruth"
		};
		string[] array3 = new string[127]
		{
			"Aceveda", "Sanders", "Grimm", "Clark", "Evans", "Bryant", "Madison", "Jackson", "Mackey", "Rooney",
			"Trump", "Collins", "Dickin", "Loveday", "Atkins", "Luther", "Walsch", "Vessey", "Osborne", "Diaz",
			"Sipowicz", "Taylor", "Jones", "Smith", "McCall", "Neeson", "Samson", "Simpson", "McMahon", "Hardass",
			"Compton", "Clapson", "Walker", "Kiljoy", "Cameron", "Blair", "Hawksbee", "Galloway", "Madden", "Austin",
			"Simmons", "Medavoy", "Lister", "Rimmer", "Bishop", "Hogan", "Duggan", "Lawler", "Brown", "Keaton",
			"Steiner", "Combs", "Carter", "Bush", "Nixon", "Mathers", "Schwarz", "Foster", "Robson", "Manson",
			"Pearce", "Epton", "Dearden", "Mitchell", "Mendoza", "Sayers", "Silva", "Calhoun", "Claudio", "Malinov",
			"Swanson", "Meekin", "Dickie", "James", "Zhmayev", "Beattie", "Milan", "MacDonald", "Wishnowski", "Santos",
			"Zimmermann", "Lindley", "Dones", "Martins", "Pedroso", "Law", "Corrigan", "Wright", "Kadir", "Perry",
			"Lopez", "Horn", "Hinkles", "Johnson", "Soprano", "Drebin", "Dufresne", "Dante", "Cena", "Orton",
			"Brooks", "Michaels", "Nash", "Honda", "Heyman", "Delgado", "McMahon", "Chan", "Ambrose", "White",
			"Lamar", "McIntyre", "Bryan", "Stinson", "Stanson", "McCarthy", "Clinton", "Thatcher", "Hitchens", "Kaufman",
			"Lawler", "McQueen", "Bronson", "Manson", "Tookey", "Lector", "Denker"
		};
		do
		{
			num++;
			num2 = 1;
			string text2 = "";
			string text3 = "";
			if (NAEEIFNFBBO.PMEEFNOLAGF(0, 1) == 0)
			{
				int num3;
				do
				{
					num3 = NAEEIFNFBBO.PMEEFNOLAGF(1, Characters.no_chars);
				}
				while (Characters.c[num3].gender != gender);
				text2 = NAEEIFNFBBO.FLBPMILCAAL(Characters.c[num3].name);
				do
				{
					num3 = NAEEIFNFBBO.PMEEFNOLAGF(1, Characters.no_chars);
				}
				while (Characters.c[num3].gender != gender);
				text3 = NAEEIFNFBBO.GGEAMHLEAHN(Characters.c[num3].name);
			}
			else
			{
				text2 = ((gender != 1) ? array[NAEEIFNFBBO.PMEEFNOLAGF(0, array.Length - 1)] : array2[NAEEIFNFBBO.PMEEFNOLAGF(0, array2.Length - 1)]);
				text3 = array3[NAEEIFNFBBO.PMEEFNOLAGF(0, array3.Length - 1)];
			}
			text = text2 + " " + text3;
			for (int i = 1; i <= Characters.no_chars; i++)
			{
				if (Characters.c[i].name == text)
				{
					num2 = 0;
				}
			}
		}
		while (num < 100 && num2 == 0);
		return text;
	}

	public string MBAJGNCDJBA(int EALKOPFOFKK = 0)
	{
		if (EALKOPFOFKK == 0)
		{
			EALKOPFOFKK = injury;
		}
		if (EALKOPFOFKK >= 1 && EALKOPFOFKK <= 16)
		{
			return LHHLFJJGHBB(EALKOPFOFKK, 0);
		}
		return EALKOPFOFKK switch
		{
			21 => "Head", 
			22 => "Neck", 
			23 => "Neck", 
			24 => "Shoulder", 
			25 => "Rib", 
			26 => "Back", 
			27 => "Rib", 
			28 => "Groin", 
			29 => "Leg", 
			30 => "Leg", 
			_ => "Body", 
		};
	}
}

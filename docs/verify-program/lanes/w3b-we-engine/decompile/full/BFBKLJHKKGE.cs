using UnityEngine;

public class BFBKLJHKKGE
{
	public int PLFGKLGCOMD;

	public int FBFELKJFBKG;

	public int BCIDFOBFPEH;

	public int JLAGEEAEOFL;

	public int[] GOOKPABIPBC = new int[3];

	public int[] BDHHBIIKMLP = new int[3];

	public int[] ABIKGGALIBJ = new int[3];

	public float[] DNJKEIJPMGH = new float[3];

	public float[] GJIMPDDOGID = new float[3];

	public string PKLAJJAGGAK;

	public string CLCLFBAAMOM;

	public int PFHOHKJMLLN;

	public int HAAJHJFGODL;

	public void KLGCCKHONCK(int FALKOLDHFCO, int CCFJBGHCFHL, int MKEBAFANECN = 0)
	{
		FBFELKJFBKG = CCFJBGHCFHL;
		BCIDFOBFPEH = NAEEIFNFBBO.PMEEFNOLAGF(0, 12);
		if (NAEEIFNFBBO.PMEEFNOLAGF(0, 1) == 0)
		{
			BCIDFOBFPEH = 1;
		}
		if (BCIDFOBFPEH == 9)
		{
			BCIDFOBFPEH = 1;
		}
		if (FBFELKJFBKG <= 0)
		{
			if (NAEEIFNFBBO.PMEEFNOLAGF(0, 1) == 0)
			{
				BCIDFOBFPEH = 1;
			}
			else
			{
				BCIDFOBFPEH = NAEEIFNFBBO.PMEEFNOLAGF(4, 6);
			}
			if (BCIDFOBFPEH == 4 && World.crowdSize == 0f)
			{
				BCIDFOBFPEH = 6;
			}
			if (FFCEGMEAIBP.EBMPAEBEMNE < 0)
			{
				BCIDFOBFPEH = 1;
			}
		}
		PFHOHKJMLLN = 0;
		int num = 0;
		int num2 = 0;
		Character character = Characters.c[0];
		Roster roster = Characters.fedData[0];
		JLAGEEAEOFL = 0;
		if (FALKOLDHFCO > 0)
		{
			character = Characters.c[FALKOLDHFCO];
			roster = Characters.fedData[character.fed];
		}
		if (FALKOLDHFCO < 0)
		{
			roster = Characters.fedData[Mathf.Abs(FALKOLDHFCO)];
			FALKOLDHFCO = roster.booker;
			character = Characters.c[FALKOLDHFCO];
		}
		GOOKPABIPBC[1] = FALKOLDHFCO;
		GOOKPABIPBC[2] = 0;
		for (int i = 1; i <= 2; i++)
		{
			BDHHBIIKMLP[i] = 0;
			KNEMIPFNDHP(i);
		}
		PKLAJJAGGAK = "HEADLINE " + FBFELKJFBKG;
		CLCLFBAAMOM = "This is the article for story " + FBFELKJFBKG + ", which is about " + character.name + ".";
		if (FBFELKJFBKG < 0)
		{
			if ((FBFELKJFBKG >= -14 && FBFELKJFBKG <= -1) || FBFELKJFBKG == -16 || (FBFELKJFBKG >= -38 && FBFELKJFBKG <= -35) || FBFELKJFBKG == -40 || FBFELKJFBKG == -62 || (FBFELKJFBKG >= -105 && FBFELKJFBKG <= -102))
			{
				KNEMIPFNDHP(1, 100);
			}
			else
			{
				KNEMIPFNDHP(1, -100);
			}
		}
		if (FBFELKJFBKG == -105)
		{
			CLCLFBAAMOM = character.name + "'s stamina has risen to " + character.newStat[5].ToString("0") + "% after participating in that match.";
		}
		if (FBFELKJFBKG == -104)
		{
			CLCLFBAAMOM = character.name + "'s agility has risen to " + character.newStat[4].ToString("0") + "% after participating in that match.";
		}
		if (FBFELKJFBKG == -103)
		{
			CLCLFBAAMOM = character.name + "'s skill has risen to " + character.newStat[3].ToString("0") + "% after participating in that match.";
		}
		if (FBFELKJFBKG == -102)
		{
			CLCLFBAAMOM = character.name + "'s strength has risen to " + character.newStat[2].ToString("0") + "% after participating in that match.";
		}
		if (FBFELKJFBKG == -91)
		{
			CLCLFBAAMOM = roster.name + " have disputed " + Characters.fedData[Atlas.owner[MKEBAFANECN]].name + "'s claim to " + Atlas.name[MKEBAFANECN] + "!";
			CLCLFBAAMOM += " The case will be heard in court at the nearest opportunity.";
			BCIDFOBFPEH = 12;
			PFHOHKJMLLN = 3;
		}
		if (FBFELKJFBKG == -90)
		{
			JLAGEEAEOFL = roster.id;
			KNEMIPFNDHP(1, 100);
			GOOKPABIPBC[2] = Characters.fedData[Progress.rivalFed].booker;
			KNEMIPFNDHP(2, -100);
			CLCLFBAAMOM = roster.name + "'s show in " + Atlas.name[FFCEGMEAIBP.KGPAKLDDOFA];
			CLCLFBAAMOM = CLCLFBAAMOM + " can go ahead after fending off " + Characters.fedData[Characters.c[GOOKPABIPBC[2]].fed].name + "!";
			BCIDFOBFPEH = 1;
			PFHOHKJMLLN = 4;
		}
		if (FBFELKJFBKG == -89)
		{
			JLAGEEAEOFL = roster.id;
			KNEMIPFNDHP(1, -100);
			GOOKPABIPBC[2] = Characters.fedData[Progress.rivalFed].booker;
			KNEMIPFNDHP(2, 100);
			CLCLFBAAMOM = roster.name + "'s proposed show in " + Atlas.name[FFCEGMEAIBP.KGPAKLDDOFA] + " has been cancelled after ";
			CLCLFBAAMOM = CLCLFBAAMOM + Characters.fedData[Characters.c[GOOKPABIPBC[2]].fed].name + " destroyed the venue!";
			Progress.show[Progress.date] = 0;
			BCIDFOBFPEH = 1;
			PFHOHKJMLLN = 3;
		}
		if (FBFELKJFBKG == -88)
		{
			JLAGEEAEOFL = roster.id;
			KNEMIPFNDHP(1, 100);
			if (roster.id == Progress.fed)
			{
				GOOKPABIPBC[2] = Characters.fedData[Progress.rivalFed].booker;
			}
			else
			{
				GOOKPABIPBC[2] = Characters.booker;
			}
			KNEMIPFNDHP(2, -100);
			CLCLFBAAMOM = roster.name + " have fended off " + Characters.fedData[Characters.c[GOOKPABIPBC[2]].fed].name + " in " + Atlas.name[FFCEGMEAIBP.KGPAKLDDOFA];
			CLCLFBAAMOM = CLCLFBAAMOM + " after winning " + MKEBAFANECN + " matches.";
			BCIDFOBFPEH = -FFCEGMEAIBP.KGPAKLDDOFA;
			PFHOHKJMLLN = 5;
		}
		if (FBFELKJFBKG == -87)
		{
			JLAGEEAEOFL = roster.id;
			KNEMIPFNDHP(1, 100);
			GOOKPABIPBC[2] = Characters.fedData[Atlas.oldOwner[FFCEGMEAIBP.KGPAKLDDOFA]].booker;
			KNEMIPFNDHP(2, -100);
			roster.rating += 1f;
			Characters.fedData[Atlas.oldOwner[FFCEGMEAIBP.KGPAKLDDOFA]].rating -= 1f;
			CLCLFBAAMOM = roster.name + " have beaten " + Characters.fedData[Atlas.oldOwner[FFCEGMEAIBP.KGPAKLDDOFA]].name + " in ";
			CLCLFBAAMOM = CLCLFBAAMOM + Atlas.name[FFCEGMEAIBP.KGPAKLDDOFA] + " after winning " + MKEBAFANECN + " matches!";
			BCIDFOBFPEH = -FFCEGMEAIBP.KGPAKLDDOFA;
			PFHOHKJMLLN = 6;
		}
		if (FBFELKJFBKG == -86)
		{
			GOOKPABIPBC[1] = FFCEGMEAIBP.IOBFNECDOIH.segment[FFCEGMEAIBP.CPAEBBDOGNN].leftChar;
			GOOKPABIPBC[2] = FFCEGMEAIBP.IOBFNECDOIH.segment[FFCEGMEAIBP.CPAEBBDOGNN].rightChar;
			CLCLFBAAMOM = "With a score of just " + NAEEIFNFBBO.OHLEIAPHGOH("", Mathf.RoundToInt(FFCEGMEAIBP.LPCIJOCKGHB)) + ", this has been " + roster.name + "'s lowest rated segment of the year.";
			BCIDFOBFPEH = 3;
			PFHOHKJMLLN = 3;
		}
		if (FBFELKJFBKG == -85)
		{
			GOOKPABIPBC[1] = FFCEGMEAIBP.IOBFNECDOIH.segment[FFCEGMEAIBP.CPAEBBDOGNN].leftChar;
			GOOKPABIPBC[2] = FFCEGMEAIBP.IOBFNECDOIH.segment[FFCEGMEAIBP.CPAEBBDOGNN].rightChar;
			CLCLFBAAMOM = "With a score of " + NAEEIFNFBBO.OHLEIAPHGOH("", Mathf.RoundToInt(FFCEGMEAIBP.LPCIJOCKGHB)) + ", this is now " + roster.name + "'s highest rated segment of the year!";
			BCIDFOBFPEH = 3;
			PFHOHKJMLLN = 6;
		}
		if (FBFELKJFBKG == -84)
		{
			JLAGEEAEOFL = roster.id;
			CLCLFBAAMOM = roster.name + "'s attendance of just " + NAEEIFNFBBO.OHLEIAPHGOH("", Progress.worstAttendance) + " fans in ";
			CLCLFBAAMOM = CLCLFBAAMOM + Atlas.name[MKEBAFANECN] + " has set a new low for the company.";
			BCIDFOBFPEH = -MKEBAFANECN;
			PFHOHKJMLLN = 3;
		}
		if (FBFELKJFBKG == -83)
		{
			JLAGEEAEOFL = roster.id;
			CLCLFBAAMOM = roster.name + "'s attendance of " + NAEEIFNFBBO.OHLEIAPHGOH("", Atlas.fans[MKEBAFANECN]) + " fans in ";
			CLCLFBAAMOM = CLCLFBAAMOM + Atlas.name[MKEBAFANECN] + " has set a new record high for the company!";
			BCIDFOBFPEH = -MKEBAFANECN;
			PFHOHKJMLLN = 9;
		}
		if (FBFELKJFBKG == -82)
		{
			if (Atlas.owner[MKEBAFANECN] == roster.id)
			{
				JLAGEEAEOFL = roster.id;
				CLCLFBAAMOM = roster.name + " have failed to improve on their existing attendance record of ";
				CLCLFBAAMOM = CLCLFBAAMOM + NAEEIFNFBBO.OHLEIAPHGOH("", Atlas.fans[MKEBAFANECN]) + " in " + Atlas.name[MKEBAFANECN] + ".";
			}
			else
			{
				JLAGEEAEOFL = Atlas.owner[MKEBAFANECN];
				CLCLFBAAMOM = roster.name + " have failed to beat " + Characters.fedData[Atlas.owner[MKEBAFANECN]].name + "'s attendance record of ";
				CLCLFBAAMOM = CLCLFBAAMOM + NAEEIFNFBBO.OHLEIAPHGOH("", Atlas.fans[MKEBAFANECN]) + " in " + Atlas.name[MKEBAFANECN] + ".";
				PFHOHKJMLLN = 3;
			}
			BCIDFOBFPEH = -MKEBAFANECN;
		}
		if (FBFELKJFBKG == -81)
		{
			JLAGEEAEOFL = roster.id;
			if (Characters.fedData[Atlas.oldOwner[MKEBAFANECN]].rating > 60f)
			{
				Characters.fedData[Atlas.oldOwner[MKEBAFANECN]].rating -= 1f;
			}
			if (roster.rating <= Characters.fedData[Atlas.oldOwner[MKEBAFANECN]].rating)
			{
				roster.rating += 1f;
				Characters.fedData[Atlas.oldOwner[MKEBAFANECN]].rating -= 1f;
			}
			else
			{
				roster.rating += 0.5f;
				Characters.fedData[Atlas.oldOwner[MKEBAFANECN]].rating -= 0.5f;
			}
			if (Characters.fedData[Atlas.oldOwner[MKEBAFANECN]].rating < 60f)
			{
				Characters.fedData[Atlas.oldOwner[MKEBAFANECN]].rating = 60f;
			}
			if (roster.rating > 99f)
			{
				roster.rating = 99f;
			}
			string[] array = new string[22]
			{
				"ousted", "replaced", "undermined", "usurped", "displaced", "dethroned", "dislodged", "driven out", "toppled", "beaten out",
				"forced out", "pushed out", "evicted", "ejected", "banished", "cast out", "outperformed", "surpassed", "exceeded", "conquered",
				"vanquished", "overcome"
			};
			CLCLFBAAMOM = roster.name + " have " + array[NAEEIFNFBBO.PMEEFNOLAGF(0, array.Length - 1)] + " " + Characters.fedData[Atlas.oldOwner[MKEBAFANECN]].name + " in ";
			CLCLFBAAMOM = CLCLFBAAMOM + Atlas.name[MKEBAFANECN] + " after setting a new attendance record of " + NAEEIFNFBBO.OHLEIAPHGOH("", Atlas.fans[MKEBAFANECN]) + "!";
			CLCLFBAAMOM = CLCLFBAAMOM + " Their reach now extends to " + Atlas.BHBLNLBAHFM(roster.id, 100) + "% of the world.";
			BCIDFOBFPEH = -MKEBAFANECN;
			PFHOHKJMLLN = 9;
		}
		if (FBFELKJFBKG == -80)
		{
			JLAGEEAEOFL = roster.id;
			string[] array2 = new string[8] { "bolstered", "cemented", "fortified", "reinforced", "buttressed", "shored up", "strengthened", "sustained" };
			CLCLFBAAMOM = roster.name + " have " + array2[NAEEIFNFBBO.PMEEFNOLAGF(0, array2.Length - 1)] + " their following in " + Atlas.name[MKEBAFANECN];
			CLCLFBAAMOM = CLCLFBAAMOM + " after setting a new attendance record of " + NAEEIFNFBBO.OHLEIAPHGOH("", Atlas.fans[MKEBAFANECN]) + "!";
			BCIDFOBFPEH = -MKEBAFANECN;
			PFHOHKJMLLN = 9;
		}
		if (FBFELKJFBKG == -75)
		{
			CLCLFBAAMOM = character.name + " is upset that " + character.POOMHHMDABP("he") + " was barely involved in that match!";
		}
		if (FBFELKJFBKG == -74)
		{
			GOOKPABIPBC[2] = character.relationship[5];
			KNEMIPFNDHP(1, 100);
			KNEMIPFNDHP(2, 100);
			CLCLFBAAMOM = character.name + " has become friends with " + Characters.c[GOOKPABIPBC[2]].name + " after working that match.";
			BCIDFOBFPEH = 1;
		}
		if (FBFELKJFBKG == -73)
		{
			GOOKPABIPBC[2] = character.relationship[6];
			KNEMIPFNDHP(1, -100);
			KNEMIPFNDHP(2, -100);
			CLCLFBAAMOM = character.name + " has legitimately fallen out with " + Characters.c[GOOKPABIPBC[2]].name + " after working that match.";
			BCIDFOBFPEH = 1;
		}
		if (FBFELKJFBKG == -72)
		{
			KNEMIPFNDHP(1, -100);
			character.absent = 1;
			character.newStat[6] -= 1f;
			CLCLFBAAMOM = character.name + " has gone home early after that match and will not be available for the rest of the show.";
			BCIDFOBFPEH = 11;
		}
		if (FBFELKJFBKG == -71)
		{
			KNEMIPFNDHP(1, -100);
			character.absent = 2;
			character.newStat[6] -= 2f;
			CLCLFBAAMOM = character.name + " was upset at the outcome of that match and has stormed out of the arena!";
			BCIDFOBFPEH = 11;
		}
		if (FBFELKJFBKG == -68)
		{
			KNEMIPFNDHP(1, 100);
			CLCLFBAAMOM = character.name + " has endeared " + character.POOMHHMDABP("him") + "self to ";
			if (NAEEIFNFBBO.CBMHGKFFHJE == 2)
			{
				CLCLFBAAMOM = CLCLFBAAMOM + "fans in " + Atlas.name[Progress.territory[Progress.date]];
			}
			else
			{
				CLCLFBAAMOM += "the fans";
			}
			CLCLFBAAMOM = CLCLFBAAMOM + " after posing for " + MKEBAFANECN.ToString("0") + " selfies.";
			BCIDFOBFPEH = 4;
		}
		if (FBFELKJFBKG == -67)
		{
			KNEMIPFNDHP(1, -100);
			CLCLFBAAMOM = character.name + " is upset about being forced to work through an injury!";
			BCIDFOBFPEH = 8;
		}
		if (FBFELKJFBKG == -66)
		{
			KNEMIPFNDHP(1, -100);
			CLCLFBAAMOM = character.name + " is upset about having to work " + character.worked + " times on the same show!";
		}
		if (FBFELKJFBKG == -65)
		{
			KNEMIPFNDHP(1, -100);
			CLCLFBAAMOM = character.name + " is upset about having to work when tired.";
		}
		if (FBFELKJFBKG == -64)
		{
			CLCLFBAAMOM = character.name + " has been accused of going into business for " + character.POOMHHMDABP("him") + "self by interfering in that match.";
		}
		if (FBFELKJFBKG == -63)
		{
			if (character.heel > 0)
			{
				CLCLFBAAMOM = "That encounter established " + character.name + " as a 'Heel' who is despised by the fans.";
				character.newStat[1] -= 1f;
				character.newStat[6] -= 1f;
				KNEMIPFNDHP(1, -100);
			}
			else
			{
				CLCLFBAAMOM = "That encounter established " + character.name + " as a 'Face' who has the support of the fans.";
				if (character.newStat[1] < roster.rating)
				{
					character.newStat[1] += 1f;
				}
				character.newStat[6] += 1f;
				KNEMIPFNDHP(1, 100);
			}
		}
		if (FBFELKJFBKG == -62)
		{
			CLCLFBAAMOM = character.name + " has generated a buzz by interfering in that match!";
		}
		if (FBFELKJFBKG == -61)
		{
			if (NAEEIFNFBBO.CBMHGKFFHJE == 1)
			{
				CLCLFBAAMOM = "In accordance with the stipulation of that match, " + character.name + " must leave " + Characters.fedData[character.oldFed].name + "!";
			}
			if (NAEEIFNFBBO.CBMHGKFFHJE == 2)
			{
				CLCLFBAAMOM = character.name + " must stay out of the ring for the next " + character.absent + " weeks to sell the stipulation of that match.";
			}
		}
		if (FBFELKJFBKG == -60)
		{
			CLCLFBAAMOM = "In accordance with the stipulation of that match, " + character.name + " has had " + character.POOMHHMDABP("his") + " hair shaved off!";
		}
		if (FBFELKJFBKG == -59)
		{
			CLCLFBAAMOM = "In accordance with the stipulation of that match, " + character.name + " must lose " + character.POOMHHMDABP("his") + " mask!";
		}
		if (FBFELKJFBKG == -55)
		{
			CLCLFBAAMOM = character.name + " has defended the business after coming out on top in that altercation!";
		}
		if (FBFELKJFBKG == -54)
		{
			CLCLFBAAMOM = character.name + " has exposed the business after losing that altercation.";
			if (FFCEGMEAIBP.OOODPHNGHGD == 0)
			{
				CLCLFBAAMOM = character.name + " has exposed the business after failing to win that altercation.";
			}
		}
		if (FBFELKJFBKG == -51)
		{
			CLCLFBAAMOM = "The friends & family of " + character.name + " are holding ";
			if (NAEEIFNFBBO.CBMHGKFFHJE == 2)
			{
				CLCLFBAAMOM += Characters.fedData[Progress.fed].name;
			}
			else
			{
				CLCLFBAAMOM += Characters.c[MKEBAFANECN].name;
			}
			CLCLFBAAMOM = CLCLFBAAMOM + " responsible " + character.POOMHHMDABP("his") + " untimely death!";
			CLCLFBAAMOM += " The case will be heard in court after the funeral.";
			BCIDFOBFPEH = 12;
		}
		if (FBFELKJFBKG == -50)
		{
			CLCLFBAAMOM = character.name + " blames " + Characters.c[MKEBAFANECN].name + " for influencing the result of that match!";
			CLCLFBAAMOM += " The case will be heard in court at the nearest opportunity.";
			character.newStat[6] -= 1f;
			BCIDFOBFPEH = 12;
		}
		if (FBFELKJFBKG == -49)
		{
			CLCLFBAAMOM = character.name + " has questioned the result of that match and intends to appeal it in court!";
			character.newStat[6] -= 1f;
			BCIDFOBFPEH = 12;
		}
		if (FBFELKJFBKG == -48)
		{
			CLCLFBAAMOM = character.name + " has accused " + Characters.fedData[Progress.fed].name + " of causing " + character.POOMHHMDABP("his") + " injury!";
			CLCLFBAAMOM += " The case will be heard in court at the nearest opportunity.";
			character.newStat[6] -= 1f;
			BCIDFOBFPEH = 12;
		}
		if (FBFELKJFBKG == -47)
		{
			CLCLFBAAMOM = character.name + " has damaged " + character.POOMHHMDABP("his") + " reputation by appearing for an inferior promotion with ratings of " + roster.rating.ToString("0") + "%.";
		}
		if (FBFELKJFBKG == -46)
		{
			CLCLFBAAMOM = character.name + " appears to have been sustained by adrenaline in that match and is suffering from exhaustion now that it's over.";
			BCIDFOBFPEH = 8;
		}
		if (FBFELKJFBKG == -45)
		{
			CLCLFBAAMOM = character.name + " required stitches after incurring some facial damage in that match";
			CLCLFBAAMOM += " and will be nursing the wound until next week.";
			ABIKGGALIBJ[1] = 4;
			DNJKEIJPMGH[1] = NAEEIFNFBBO.PMEEFNOLAGF(24, 25);
			if (character.agreement == 15)
			{
				character.agreement = 0;
			}
			if (NAEEIFNFBBO.CBMHGKFFHJE == 1 && character.id == Characters.star)
			{
				for (int j = 1; j <= Characters.no_chars; j++)
				{
					if (Characters.c[j].agreement == 14)
					{
						Characters.c[j].agreement = 0;
					}
				}
			}
			BCIDFOBFPEH = 8;
		}
		if (FBFELKJFBKG == -44)
		{
			CLCLFBAAMOM = character.name + " sustained an extremely serious injury in that match. ";
			CLCLFBAAMOM = CLCLFBAAMOM + "Despite their best efforts, medics were not able to resuscitate the " + character.KKONGLJPBAG() + " year old ";
			CLCLFBAAMOM = CLCLFBAAMOM + "who has died as a result of " + character.POOMHHMDABP("his") + " injuries. ";
			BCIDFOBFPEH = 9;
			PFHOHKJMLLN = -1;
			character.HOIEFGAPONH(0);
			character.newStat[0] = 0f;
			if (Progress.date < 48)
			{
				Progress.show[Progress.date + 1] = 6;
			}
		}
		if (FBFELKJFBKG == -43)
		{
			CLCLFBAAMOM = character.name + " sustained an extremely serious injury in that match and was rushed to hospital, where it's feared " + character.POOMHHMDABP("he") + " may be paralyzed. ";
			CLCLFBAAMOM = CLCLFBAAMOM + character.POOMHHMDABP("His") + " wrestling career is almost certainly over.";
			BCIDFOBFPEH = 8;
			PFHOHKJMLLN = -1;
		}
		if (FBFELKJFBKG == -42)
		{
			CLCLFBAAMOM = character.name + " severely injured " + character.POOMHHMDABP("his") + " " + character.MBAJGNCDJBA(character.injury).ToLower() + " in that match ";
			if (character.injuryTime > 1)
			{
				CLCLFBAAMOM = CLCLFBAAMOM + "and will be unable to wrestle for the next " + character.injuryTime + " weeks.";
			}
			else
			{
				CLCLFBAAMOM += "and will be out of action for a week.";
			}
			CLCLFBAAMOM = CLCLFBAAMOM + " Even then, " + character.POOMHHMDABP("he") + " may be a shadow of " + character.POOMHHMDABP("his") + " former self.";
			character.injuryTime++;
			BCIDFOBFPEH = 8;
		}
		if (FBFELKJFBKG == -41)
		{
			CLCLFBAAMOM = character.name + " injured " + character.POOMHHMDABP("his") + " " + character.MBAJGNCDJBA(character.injury).ToLower() + " in that match ";
			if (character.injuryTime > 1)
			{
				CLCLFBAAMOM = CLCLFBAAMOM + "and will be out of action for the next " + character.injuryTime + " weeks.";
			}
			else
			{
				CLCLFBAAMOM += "and will be out of action for a week.";
			}
			character.injuryTime++;
			BCIDFOBFPEH = 8;
		}
		if (FBFELKJFBKG == -40)
		{
			CLCLFBAAMOM = "Upon closer inspection, " + character.name + "'s injury appears to have been a false alarm and no lasting damage has been done.";
			BCIDFOBFPEH = 8;
		}
		if (FBFELKJFBKG == -39)
		{
			CLCLFBAAMOM = character.name + " has damaged the reputation of " + Characters.fedData[character.fed].name + " by failing to win that inter-promotional contest.";
		}
		if (FBFELKJFBKG == -38)
		{
			CLCLFBAAMOM = character.name + " has benefitted from the exposure of appearing in a movie!";
			BCIDFOBFPEH = 3;
		}
		if (FBFELKJFBKG == -37)
		{
			CLCLFBAAMOM = character.name + " has emerged from that match with some credit after ";
			if (NJBJIIIACEP.OAAMGFLINOB[character.player].MBJFIEPNHPP > 1)
			{
				CLCLFBAAMOM = CLCLFBAAMOM + "eliminating " + NJBJIIIACEP.OAAMGFLINOB[character.player].MBJFIEPNHPP + " opponents!";
			}
			else
			{
				CLCLFBAAMOM += "scoring an elimination.";
			}
		}
		if (FBFELKJFBKG == -36)
		{
			CLCLFBAAMOM = character.name + " has emerged from that match with some credit after surviving to the end.";
		}
		if (FBFELKJFBKG == -35)
		{
			CLCLFBAAMOM = character.name + "'s reputation has benefited from coming out on top in that altercation.";
		}
		if (FBFELKJFBKG == -34)
		{
			CLCLFBAAMOM = character.name + "'s reputation has been damaged after losing that altercation.";
		}
		if (FBFELKJFBKG == -33)
		{
			CLCLFBAAMOM = character.name + " is disappointed that " + character.POOMHHMDABP("his") + " client lost that match.";
		}
		if (FBFELKJFBKG == -32)
		{
			if (NAEEIFNFBBO.CBMHGKFFHJE == 2)
			{
				CLCLFBAAMOM = "Fans in " + Atlas.name[FFCEGMEAIBP.KGPAKLDDOFA] + " have rejected " + roster.name + "'s attempts to smash " + character.name + " over.";
			}
			else
			{
				CLCLFBAAMOM = roster.name + " fans have rejected their attempts to smash " + character.name + " over.";
			}
			BCIDFOBFPEH = 4;
			PFHOHKJMLLN = 3;
		}
		if (FBFELKJFBKG == -31)
		{
			CLCLFBAAMOM = character.name + " has been firmly established as a jobber and is no longer expected to win matches.";
		}
		if (FBFELKJFBKG == -30)
		{
			CLCLFBAAMOM = character.name + "'s reputation has suffered after failing to finish off an inferior opponent in that match.";
		}
		if (FBFELKJFBKG == -29)
		{
			if (character.id == roster.champ[4, 0])
			{
				GOOKPABIPBC[2] = roster.champ[5, 0];
			}
			else
			{
				GOOKPABIPBC[2] = roster.champ[4, 0];
			}
			KNEMIPFNDHP(2, -100);
			CLCLFBAAMOM = character.BEMDBFHJFAB(GOOKPABIPBC[2], 0) + " have damaged their profiles by losing the " + roster.beltName[4] + " Championships in that match.";
		}
		if (FBFELKJFBKG >= -28 && FBFELKJFBKG <= -26)
		{
			CLCLFBAAMOM = character.name + "'s status has dropped after losing the " + roster.beltName[Mathf.Abs(FBFELKJFBKG) - 25] + " Championship in that match.";
		}
		if (FBFELKJFBKG == -25)
		{
			CLCLFBAAMOM = character.name + "'s profile has suffered considerably after being defeated so easily in that match.";
		}
		if (FBFELKJFBKG == -24)
		{
			CLCLFBAAMOM = character.name + "'s profile has suffered considerably after losing to an inferior opponent in that match.";
		}
		if (FBFELKJFBKG == -23)
		{
			CLCLFBAAMOM = character.name + "'s profile has suffered considerably after incurring a loss at a major event.";
		}
		if (FBFELKJFBKG == -22)
		{
			CLCLFBAAMOM = character.name + "'s profile has suffered considerably from being the losing participant in that match.";
		}
		if (FBFELKJFBKG == -21)
		{
			if (FFCEGMEAIBP.OLJFOJOLLOM <= 0 && FFCEGMEAIBP.FFABCMJINFF <= 2)
			{
				CLCLFBAAMOM = character.name + "'s profile has suffered after losing that match.";
			}
			if (FFCEGMEAIBP.OLJFOJOLLOM <= 0 && FFCEGMEAIBP.FFABCMJINFF > 2)
			{
				CLCLFBAAMOM = character.name + "'s profile has suffered after failing to win that match.";
			}
			if (FFCEGMEAIBP.OLJFOJOLLOM > 0)
			{
				CLCLFBAAMOM = character.name + "'s profile has suffered from being on the losing team in that match.";
			}
		}
		if (FBFELKJFBKG == -20)
		{
			CLCLFBAAMOM = character.name + "'s reputation has been damaged considerably by bailing out of that match before it had finished?!";
			PFHOHKJMLLN = 3;
		}
		if (FBFELKJFBKG == -19)
		{
			CLCLFBAAMOM = character.name + " has reached the limit of " + roster.name + "'s popularity and must find new audiences elsewhere.";
		}
		if (FBFELKJFBKG == -18)
		{
			CLCLFBAAMOM = character.name + "'s progress is being hindered by the limitations of " + roster.name + ".";
		}
		if (FBFELKJFBKG == -16)
		{
			CLCLFBAAMOM = character.name + " has raised the profile of " + roster.name + " by winning that inter-promotional contest!";
		}
		if (FBFELKJFBKG == -15)
		{
			CLCLFBAAMOM = character.name + "'s reputation has been damaged after taking part in such a disappointing match.";
		}
		if (FBFELKJFBKG == -14)
		{
			CLCLFBAAMOM = character.name + "'s profile has risen after taking part in such a compelling match!";
			PFHOHKJMLLN = 9;
		}
		if (FBFELKJFBKG == -13)
		{
			CLCLFBAAMOM = character.name + " is happy that " + character.POOMHHMDABP("his") + " client won that match.";
		}
		if (FBFELKJFBKG == -11)
		{
			CLCLFBAAMOM = character.name + " has benefitted from the exposure of wrestling for a major promotion.";
		}
		if (FBFELKJFBKG == -10)
		{
			CLCLFBAAMOM = character.name + "'s profile has improved by going the distance with a superior opponent in that match!";
		}
		if (FBFELKJFBKG == -9)
		{
			if (character.id == roster.champ[4, 1])
			{
				GOOKPABIPBC[2] = roster.champ[5, 1];
			}
			else
			{
				GOOKPABIPBC[2] = roster.champ[4, 1];
			}
			if (character.id == roster.champ[4, 0] || character.id == roster.champ[5, 0])
			{
				CLCLFBAAMOM = Characters.c[roster.champ[4, 1]].BEMDBFHJFAB(roster.champ[5, 1], 0) + " have cemented their reign by defending the " + roster.beltName[4] + " Championships in that match.";
			}
			else
			{
				CLCLFBAAMOM = "Congratulations to " + Characters.c[roster.champ[4, 1]].BEMDBFHJFAB(roster.champ[5, 1], 0) + " for becoming the NEW " + roster.beltName[4] + " Champions of " + roster.name + "!";
				PFHOHKJMLLN = 9;
			}
			KNEMIPFNDHP(2, 100);
		}
		if (FBFELKJFBKG >= -8 && FBFELKJFBKG <= -6)
		{
			if (character.id == roster.champ[Mathf.Abs(FBFELKJFBKG) - 5, 0])
			{
				CLCLFBAAMOM = character.name + " has cemented " + character.POOMHHMDABP("his") + " reign by defending the " + roster.beltName[Mathf.Abs(FBFELKJFBKG) - 5] + " Championship in that match.";
			}
			else
			{
				CLCLFBAAMOM = "Congratulations to " + character.name + " for becoming the NEW " + roster.beltName[Mathf.Abs(FBFELKJFBKG) - 5] + " Champion of " + roster.name + "!";
				PFHOHKJMLLN = 9;
			}
		}
		if (FBFELKJFBKG == -5)
		{
			CLCLFBAAMOM = character.name + "'s profile has improved considerably by winning so convincingly in that match!";
		}
		if (FBFELKJFBKG == -4)
		{
			CLCLFBAAMOM = character.name + "'s profile has improved considerably by defying the odds to be the unlikely winner of that match!";
		}
		if (FBFELKJFBKG == -3)
		{
			CLCLFBAAMOM = character.name + "'s profile has improved considerably by winning at a major event.";
		}
		if (FBFELKJFBKG == -2)
		{
			CLCLFBAAMOM = character.name + "'s profile has improved significantly by being the winning participant in that match.";
		}
		if (FBFELKJFBKG == -1)
		{
			if (FFCEGMEAIBP.OLJFOJOLLOM <= 0)
			{
				CLCLFBAAMOM = character.name + "'s profile has improved after winning that match.";
			}
			if (FFCEGMEAIBP.OLJFOJOLLOM > 0)
			{
				CLCLFBAAMOM = character.name + "'s profile has improved after being on the winning team in that match.";
			}
		}
		if (FBFELKJFBKG == 0)
		{
			PKLAJJAGGAK = "Nothing To Report";
			CLCLFBAAMOM = character.name + "'s status has not been affected by that match.";
		}
		if (FBFELKJFBKG == 1 || FBFELKJFBKG == 5)
		{
			character.JPLFPBALEKI(NAEEIFNFBBO.PMEEFNOLAGF(1, 10));
			KNEMIPFNDHP(1, -100);
			PKLAJJAGGAK = "Don't Try This At Home";
			CLCLFBAAMOM = character.name + " injured " + character.POOMHHMDABP("his") + " " + character.MBAJGNCDJBA(character.injury).ToLower();
			if (FBFELKJFBKG == 1)
			{
				CLCLFBAAMOM += " in a recent match";
			}
			else
			{
				CLCLFBAAMOM += " in an accident";
			}
			if (character.injuryTime > 1)
			{
				CLCLFBAAMOM = CLCLFBAAMOM + " and will be out of action for the next " + character.injuryTime + " weeks.";
			}
			else
			{
				CLCLFBAAMOM += " and will be out of action for a week.";
			}
			BCIDFOBFPEH = 8;
		}
		if (FBFELKJFBKG == 2 || FBFELKJFBKG == 6)
		{
			character.JPLFPBALEKI(NAEEIFNFBBO.PMEEFNOLAGF(1, 10), 2f);
			KNEMIPFNDHP(1, -100);
			PKLAJJAGGAK = "Career Threatening Injury";
			CLCLFBAAMOM = character.name + " severely injured " + character.POOMHHMDABP("his") + " " + character.MBAJGNCDJBA(character.injury).ToLower();
			if (FBFELKJFBKG == 2)
			{
				CLCLFBAAMOM += " in a recent match";
			}
			else
			{
				CLCLFBAAMOM += " in an accident";
			}
			if (character.injuryTime > 1)
			{
				CLCLFBAAMOM = CLCLFBAAMOM + " and will be unable to wrestle for the next " + character.injuryTime + " weeks.";
			}
			else
			{
				CLCLFBAAMOM += " and will be out of action for a week.";
			}
			CLCLFBAAMOM = CLCLFBAAMOM + " Even then, " + character.POOMHHMDABP("he") + " may be a shadow of " + character.POOMHHMDABP("his") + " former self.";
			BCIDFOBFPEH = 8;
		}
		if (FBFELKJFBKG == 3 || FBFELKJFBKG == 7)
		{
			character.JPLFPBALEKI(NAEEIFNFBBO.PMEEFNOLAGF(1, 10), 10f);
			KNEMIPFNDHP(1, -100);
			PKLAJJAGGAK = "Paralyzed";
			CLCLFBAAMOM = character.name + " sustained an extremely serious injury";
			if (FBFELKJFBKG == 3)
			{
				CLCLFBAAMOM += " in a recent match";
			}
			else
			{
				CLCLFBAAMOM += " in an accident";
			}
			CLCLFBAAMOM = CLCLFBAAMOM + " and was rushed to hospital, where it's feared " + character.POOMHHMDABP("he") + " may be paralyzed. ";
			CLCLFBAAMOM = CLCLFBAAMOM + character.POOMHHMDABP("His") + " wrestling career is almost certainly over.";
			BCIDFOBFPEH = 8;
			PFHOHKJMLLN = -1;
		}
		if (FBFELKJFBKG == 4 || (FBFELKJFBKG >= 8 && FBFELKJFBKG <= 12) || FBFELKJFBKG == 36)
		{
			PKLAJJAGGAK = character.name + " " + (Progress.year - character.KKONGLJPBAG()) + " - " + Progress.year;
			if (FBFELKJFBKG == 4)
			{
				CLCLFBAAMOM = character.name + " sustained an extremely serious injury in a recent match. ";
				CLCLFBAAMOM = CLCLFBAAMOM + "Despite their best efforts, medics were not able to resuscitate the " + character.KKONGLJPBAG() + " year old ";
				CLCLFBAAMOM = CLCLFBAAMOM + "who later died as a result of " + character.POOMHHMDABP("his") + " injuries.";
			}
			if (FBFELKJFBKG == 8)
			{
				CLCLFBAAMOM = character.name + " was involved in a horrific accident and later died in hospital. ";
				CLCLFBAAMOM = CLCLFBAAMOM + roster.name + " has been shaken by the untimely death of the " + character.KKONGLJPBAG() + " year old.";
			}
			if (FBFELKJFBKG == 9)
			{
				CLCLFBAAMOM = character.name + " was found dead in " + character.POOMHHMDABP("his") + " hotel room this morning. ";
				CLCLFBAAMOM = CLCLFBAAMOM + "The hedonistic " + character.KKONGLJPBAG() + " year old is thought to have died of a drug overdose.";
			}
			if (FBFELKJFBKG == 10)
			{
				GOOKPABIPBC[2] = MKEBAFANECN;
				KNEMIPFNDHP(2, -100);
				CLCLFBAAMOM = character.name + " never arrived home last night. ";
				CLCLFBAAMOM = CLCLFBAAMOM + "The " + character.KKONGLJPBAG() + " year old's death is thought to be related to a dispute with " + Characters.c[GOOKPABIPBC[2]].name;
				CLCLFBAAMOM += ", who is now wanted by police for questioning.";
				Characters.c[GOOKPABIPBC[2]].absent = 4;
			}
			if (FBFELKJFBKG == 11)
			{
				CLCLFBAAMOM = character.name + " was found dead at " + character.POOMHHMDABP("his") + " home this morning. ";
				CLCLFBAAMOM = CLCLFBAAMOM + "The troubled " + character.KKONGLJPBAG() + " year old is thought to have taken " + character.POOMHHMDABP("his") + " own life.";
			}
			if (FBFELKJFBKG == 12)
			{
				CLCLFBAAMOM = character.name + " could not be woken from " + character.POOMHHMDABP("his") + " sleep this morning. ";
				CLCLFBAAMOM = CLCLFBAAMOM + "The " + character.KKONGLJPBAG() + " year old veteran is thought to have died of natural causes.";
			}
			if (FBFELKJFBKG == 36)
			{
				CLCLFBAAMOM = character.name + " was found dead in " + World.CIHOMEHEECL(character.location, "the") + " this morning. ";
				CLCLFBAAMOM = CLCLFBAAMOM + "Police are appealing for any information about the " + character.KKONGLJPBAG() + " year old's death.";
			}
			BCIDFOBFPEH = 9;
			PFHOHKJMLLN = -1;
			character.newStat[0] = 0f;
			character.HOIEFGAPONH(0);
			character.IBPHHBIPICL(0);
			if ((Characters.c[Characters.star].injury == 0 || NAEEIFNFBBO.CBMHGKFFHJE == 2) && Progress.show[Progress.date] != -2)
			{
				Progress.show[Progress.date] = 6;
				if (NAEEIFNFBBO.CBMHGKFFHJE == 1)
				{
					Progress.opponent[Progress.date] = 0;
				}
			}
			if (character.FCLMBNCBFLE(Characters.star) < 0)
			{
				NEGAFEHECNL.ICKAKILAKBB(Progress.date + 1, -(815 + NAEEIFNFBBO.CBMHGKFFHJE), character.DJMELGAHFHF(), character.id, 1);
			}
		}
		if (FBFELKJFBKG == 13)
		{
			PKLAJJAGGAK = "Back In Action";
			CLCLFBAAMOM = character.name + " has recovered from " + character.POOMHHMDABP("his") + " injury and looks forward to ";
			if (character.role == 1)
			{
				CLCLFBAAMOM += "getting back into the ring.";
			}
			else
			{
				CLCLFBAAMOM += "getting back to work.";
			}
			character.newStat[0] = character.stat[5] * 0.5f;
			character.newStat[1] += 1f;
			character.newStat[6] += 1f;
			HAAJHJFGODL = Progress.EECNBHBIHGG();
			if (NAEEIFNFBBO.CBMHGKFFHJE == 1 && character.id == Characters.star && Progress.date > 2)
			{
				if (Progress.show[Progress.date - 2] <= 0 && NAEEIFNFBBO.PMEEFNOLAGF(0, 1) == 0)
				{
					if (character.heel > 0)
					{
						Progress.promo[HAAJHJFGODL] = 1094;
					}
					else
					{
						Progress.promo[HAAJHJFGODL] = 1010;
					}
				}
				for (int k = 1; k <= Characters.no_chars; k++)
				{
					if (Characters.c[k].agreement == 14)
					{
						Debug.Log("Blaming " + Characters.c[k].name + " for star's injury");
						if (Characters.c[k].fed == character.fed && Progress.opponent[HAAJHJFGODL] == 0 && Progress.show[Progress.date - 2] <= 0 && NAEEIFNFBBO.PMEEFNOLAGF(0, 1) == 0)
						{
							Progress.opponent[HAAJHJFGODL] = k;
							Progress.match[HAAJHJFGODL] = 1;
						}
						Characters.c[k].agreement = 0;
					}
				}
			}
			if (NAEEIFNFBBO.CBMHGKFFHJE == 1 && character.agreement == 15)
			{
				Debug.Log("Blaming star for " + character.name + "'s injury");
				if (character.fed == Progress.fed && Progress.opponent[HAAJHJFGODL] == 0 && NAEEIFNFBBO.PMEEFNOLAGF(0, 1) == 0)
				{
					Progress.opponent[HAAJHJFGODL] = character.id;
					Progress.match[HAAJHJFGODL] = 1;
					if (character.heel > 0)
					{
						Progress.promo[HAAJHJFGODL] = -1094;
					}
					else
					{
						Progress.promo[HAAJHJFGODL] = -1010;
					}
				}
				character.agreement = 0;
			}
			BCIDFOBFPEH = 8;
		}
		if (FBFELKJFBKG == 14)
		{
			if (MKEBAFANECN >= 4)
			{
				if (GOOKPABIPBC[1] == roster.champ[4, 1])
				{
					GOOKPABIPBC[2] = roster.champ[5, 1];
				}
				else
				{
					GOOKPABIPBC[2] = roster.champ[4, 1];
				}
				KNEMIPFNDHP(2, -100);
				PKLAJJAGGAK = "Champions Stripped";
				CLCLFBAAMOM = roster.name + " have stripped " + character.BEMDBFHJFAB(GOOKPABIPBC[2], 0) + " of the Tag Team titles due to being unable to defend them.";
			}
			else
			{
				PKLAJJAGGAK = "Champion Stripped";
				CLCLFBAAMOM = roster.name + " have stripped " + character.name + " of the " + roster.beltName[MKEBAFANECN] + " title due to being unable to defend it.";
			}
			KNEMIPFNDHP(1, -100);
			character.newStat[1] -= 1f;
			character.newStat[6] -= 1f;
			BCIDFOBFPEH = 8;
		}
		if (FBFELKJFBKG == 15)
		{
			PKLAJJAGGAK = "Strip Tease";
			PFHOHKJMLLN = 8;
			CLCLFBAAMOM = character.name + "'s title reign has been criticized for making a mockery of " + roster.name + "'s " + roster.beltName[MKEBAFANECN] + " division!";
			KNEMIPFNDHP(1, -100);
			character.newStat[1] -= 1f;
			character.newStat[6] -= 1f;
			roster.rating -= 1f;
		}
		if (FBFELKJFBKG == 17)
		{
			character.injuryTime += NAEEIFNFBBO.PMEEFNOLAGF(1, 4);
			character.newStat[5] -= 1f;
			character.newStat[6] -= 1f;
			PKLAJJAGGAK = "Critical Condition";
			CLCLFBAAMOM = character.name + "'s injury is worse than first thought.";
			CLCLFBAAMOM = CLCLFBAAMOM + " The " + character.KKONGLJPBAG() + " year old may not be better for another " + character.injuryTime + " weeks.";
			BCIDFOBFPEH = 8;
		}
		if (FBFELKJFBKG == 18)
		{
			character.injuryTime /= 2;
			character.newStat[5] += 1f;
			character.newStat[6] += 1f;
			PKLAJJAGGAK = "Rapid Recovery";
			CLCLFBAAMOM = character.name + "'s rehabilitation is going better than expected!";
			if (character.injuryTime > 1)
			{
				CLCLFBAAMOM = CLCLFBAAMOM + " The " + character.KKONGLJPBAG() + " year old could be better in just " + character.injuryTime + " weeks.";
			}
			else
			{
				CLCLFBAAMOM = CLCLFBAAMOM + " The " + character.KKONGLJPBAG() + " year old could be better by next week.";
			}
			BCIDFOBFPEH = 8;
		}
		if (FBFELKJFBKG == 19)
		{
			PKLAJJAGGAK = "The End Is Nigh";
			CLCLFBAAMOM = character.name + "'s contract with " + roster.name + " expires next week.";
			CLCLFBAAMOM = CLCLFBAAMOM + " This could be the " + character.KKONGLJPBAG() + " year old's last appearance for the company.";
			if (NAEEIFNFBBO.PMEEFNOLAGF(0, 1) == 0)
			{
				BCIDFOBFPEH = 2;
			}
		}
		if (FBFELKJFBKG == 20)
		{
			GOOKPABIPBC[2] = roster.booker;
			BDHHBIIKMLP[2] = 2;
			PKLAJJAGGAK = "The End Is Nigh";
			CLCLFBAAMOM = character.name + "'s contract with " + roster.name + " has expired.";
			CLCLFBAAMOM = CLCLFBAAMOM + " The " + character.KKONGLJPBAG() + " year old will meet with " + Characters.c[roster.booker].name + " later to discuss " + character.POOMHHMDABP("his") + " future.";
			if (NAEEIFNFBBO.PMEEFNOLAGF(0, 1) == 0)
			{
				BCIDFOBFPEH = 2;
			}
		}
		if (FBFELKJFBKG == 21)
		{
			PKLAJJAGGAK = "Transfer Window";
			CLCLFBAAMOM = character.name + "'s contract with " + roster.name + " has expired, which may be an ideal time to poach the " + character.KKONGLJPBAG() + " year old.";
			if (NAEEIFNFBBO.PMEEFNOLAGF(0, 1) == 0)
			{
				BCIDFOBFPEH = 2;
			}
		}
		if (FBFELKJFBKG == 22)
		{
			character.newStat[6] += 1f;
			PKLAJJAGGAK = "Contract Extension";
			CLCLFBAAMOM = character.name + " has renewed " + character.POOMHHMDABP("his") + " contract with " + roster.name + " and will remain ";
			if (character.id == roster.booker)
			{
				CLCLFBAAMOM += "in charge";
			}
			else
			{
				CLCLFBAAMOM += "on the roster";
			}
			CLCLFBAAMOM = CLCLFBAAMOM + " for the next " + (character.contract - 1) + " weeks.";
			if (NAEEIFNFBBO.PMEEFNOLAGF(0, 1) == 0)
			{
				BCIDFOBFPEH = 2;
			}
		}
		if (FBFELKJFBKG == 23)
		{
			int num3;
			do
			{
				num3 = NAEEIFNFBBO.PMEEFNOLAGF(1, 8);
				num = 1;
				num2++;
				if (Characters.fedData[num3].size > 35 && NAEEIFNFBBO.PMEEFNOLAGF(35, Characters.fedData[num3].size) > 35)
				{
					num = 0;
				}
				if (Characters.fedData[num3].size >= Characters.fedLimit)
				{
					num = 0;
				}
				if (num3 == character.fed || (NAEEIFNFBBO.CBMHGKFFHJE == 2 && num3 == Progress.fed))
				{
					num = 0;
				}
			}
			while (num2 < 100 && num == 0);
			character.HOIEFGAPONH(num3);
			IMNHOCBFGHJ.PMPEFLPILOJ(character.id);
			if (Characters.fedData[num3].rating >= Characters.fedData[character.oldFed].rating)
			{
				character.newStat[1] += 1f;
			}
			else
			{
				character.newStat[1] -= 1f;
			}
			character.newStat[6] += 1f;
			PKLAJJAGGAK = "Moving On";
			CLCLFBAAMOM = character.name + " has left " + Characters.fedData[character.oldFed].name + " to pursue a career at " + Characters.fedData[num3].name + ".";
			if (NAEEIFNFBBO.PMEEFNOLAGF(0, 1) == 0)
			{
				BCIDFOBFPEH = 2;
			}
		}
		if (FBFELKJFBKG == 24)
		{
			PKLAJJAGGAK = "Free Agent";
			CLCLFBAAMOM = character.name + " has been released by " + roster.name + " and must now make ends meet on the independent circuit.";
			character.newStat[1] -= NAEEIFNFBBO.PMEEFNOLAGF(1, 5);
			character.newStat[6] -= NAEEIFNFBBO.PMEEFNOLAGF(1, 5);
			character.HOIEFGAPONH(Characters.school);
			IMNHOCBFGHJ.PMPEFLPILOJ(character.id);
			if (NAEEIFNFBBO.PMEEFNOLAGF(0, 1) == 0)
			{
				BCIDFOBFPEH = 2;
			}
		}
		if (FBFELKJFBKG == 25)
		{
			PKLAJJAGGAK = "Retirement Plan";
			CLCLFBAAMOM = "At the age of " + character.KKONGLJPBAG() + ", " + character.name + " has retired from professional wrestling to pursue other ambitions.";
			character.newStat[1] += NAEEIFNFBBO.PMEEFNOLAGF(1, 5);
			character.newStat[6] += NAEEIFNFBBO.PMEEFNOLAGF(1, 5);
			character.HOIEFGAPONH(Characters.no_feds);
			IMNHOCBFGHJ.PMPEFLPILOJ(character.id);
			BCIDFOBFPEH = 11;
		}
		if (FBFELKJFBKG == 26)
		{
			do
			{
				GOOKPABIPBC[1] = NAEEIFNFBBO.PMEEFNOLAGF(1, Characters.no_chars);
				if (roster.id < Characters.school && NAEEIFNFBBO.PMEEFNOLAGF(0, 2) == 0)
				{
					GOOKPABIPBC[1] = Characters.fedData[10].LNODBEMGJCD();
				}
				character = Characters.c[GOOKPABIPBC[1]];
				num = 1;
				num2++;
				if (character.fed != 10 && Characters.fedData[character.fed].size < 35 && NAEEIFNFBBO.PMEEFNOLAGF(0, 1) == 0)
				{
					num = 0;
				}
				if (character.fed == roster.id || character.fed == 0)
				{
					num = 0;
				}
				if (character.id == Characters.wrestler || character.id == Characters.booker)
				{
					num = 0;
				}
				if (NAEEIFNFBBO.CBMHGKFFHJE == 2 && character.fed == Progress.fed)
				{
					num = 0;
				}
			}
			while (num2 < 100 && num == 0);
			PKLAJJAGGAK = "Sold Out";
			CLCLFBAAMOM = roster.name + " have poached " + character.name + " from " + Characters.fedData[character.fed].name;
			character.HOIEFGAPONH(roster.id);
			IMNHOCBFGHJ.PMPEFLPILOJ(character.id);
			CLCLFBAAMOM += " in a deal estimated to be worth ";
			if (character.contract == 0)
			{
				CLCLFBAAMOM = CLCLFBAAMOM + NAEEIFNFBBO.OHLEIAPHGOH("$", character.salary) + " per appearance.";
			}
			if (character.contract > 0)
			{
				CLCLFBAAMOM = CLCLFBAAMOM + NAEEIFNFBBO.OHLEIAPHGOH("$", Mathf.RoundToInt(character.contract * character.salary)) + ".";
			}
			character.newStat[1] += 1f;
			character.newStat[6] += 1f;
			KNEMIPFNDHP(1);
			if (NAEEIFNFBBO.PMEEFNOLAGF(0, 1) == 0)
			{
				BCIDFOBFPEH = 2;
			}
			PFHOHKJMLLN = -2;
		}
		if (FBFELKJFBKG == 27)
		{
			do
			{
				GOOKPABIPBC[1] = NAEEIFNFBBO.PMEEFNOLAGF(1, Characters.no_chars);
				if (Characters.fedData[0].size > 0 && NAEEIFNFBBO.PMEEFNOLAGF(0, 9) > 0)
				{
					GOOKPABIPBC[1] = Characters.fedData[0].LNODBEMGJCD();
				}
				character = Characters.c[GOOKPABIPBC[1]];
				num = 1;
				num2++;
				if (character.fed != 10 && Characters.fedData[character.fed].size < 35 && NAEEIFNFBBO.PMEEFNOLAGF(0, 1) == 0)
				{
					num = 0;
				}
				if (character.fed == roster.id || character.fed == Progress.fed)
				{
					num = 0;
				}
				if (character.id == Characters.wrestler || character.id == Characters.booker)
				{
					num = 0;
				}
				if (character.FBIIPBMKAGK() > 0)
				{
					num = 0;
				}
			}
			while (num2 < 100 && num == 0);
			if (Characters.c[199].fed == 0 && Progress.charUnlock[199] == 0)
			{
				GOOKPABIPBC[1] = 199;
				character = Characters.c[GOOKPABIPBC[1]];
			}
			if (Characters.c[232].fed == 0 && Progress.charUnlock[232] == 0)
			{
				GOOKPABIPBC[1] = 232;
				character = Characters.c[GOOKPABIPBC[1]];
			}
			character.PNNCNPKGGGD(character.id);
			character.stat[1] = 50f;
			character.HOIEFGAPONH(roster.id);
			character.newStat[0] = 100f;
			character.newStat[1] = 55f;
			for (int l = 2; l <= 6; l++)
			{
				character.newStat[l] = character.stat[l];
				character.stat[l] = 50f;
			}
			character.IHKBFBKBGIB();
			KNEMIPFNDHP(1);
			PKLAJJAGGAK = "Fresh Meat";
			if (roster.id == Characters.school)
			{
				CLCLFBAAMOM = "A new wrestler by the name of '" + character.name + "' has started training.";
			}
			else
			{
				CLCLFBAAMOM = roster.name + " have discovered a new talent known as '" + character.name + "'.";
			}
		}
		if (FBFELKJFBKG == 28)
		{
			PKLAJJAGGAK = "Back To Work";
			CLCLFBAAMOM = character.name + " has returned from " + character.POOMHHMDABP("his") + " absence and is ready to ";
			if (character.role == 1)
			{
				CLCLFBAAMOM += "get back into the ring.";
			}
			else
			{
				CLCLFBAAMOM += "get back to work.";
			}
			if (NAEEIFNFBBO.CBMHGKFFHJE != 2)
			{
				character.newStat[1] += 1f;
				character.newStat[6] += 1f;
			}
		}
		if (FBFELKJFBKG == 30)
		{
			GOOKPABIPBC[2] = MKEBAFANECN;
			PKLAJJAGGAK = "Warm Welcome";
			CLCLFBAAMOM = character.name + " is pleased that " + Characters.c[GOOKPABIPBC[2]].name + " has joined " + roster.name + "!";
			character.newStat[6] += 1f;
			KNEMIPFNDHP(1, 100);
		}
		if (FBFELKJFBKG == 31)
		{
			GOOKPABIPBC[2] = MKEBAFANECN;
			PKLAJJAGGAK = "Hostile Reception";
			CLCLFBAAMOM = character.name + " is disappointed that " + Characters.c[GOOKPABIPBC[2]].name + " has joined " + roster.name + ".";
			character.newStat[6] -= 1f;
			KNEMIPFNDHP(1, -100);
		}
		if (FBFELKJFBKG == 32)
		{
			GOOKPABIPBC[2] = MKEBAFANECN;
			PKLAJJAGGAK = "Good Riddance";
			CLCLFBAAMOM = character.name + " is glad that " + Characters.c[GOOKPABIPBC[2]].name + " has left " + roster.name + "!";
			character.newStat[6] += 1f;
			KNEMIPFNDHP(1, 100);
		}
		if (FBFELKJFBKG == 33)
		{
			GOOKPABIPBC[2] = MKEBAFANECN;
			PKLAJJAGGAK = "Empty Nest";
			CLCLFBAAMOM = character.name + " is sad that " + Characters.c[GOOKPABIPBC[2]].name + " has left " + roster.name + ".";
			character.newStat[6] -= 1f;
			KNEMIPFNDHP(1, -100);
		}
		if (FBFELKJFBKG == 34)
		{
			PKLAJJAGGAK = "New Arrival";
			CLCLFBAAMOM = character.name + " has arrived to work for " + roster.name + "!";
			if (character.newStat[1] < roster.rating)
			{
				character.newStat[1] += 1f;
			}
			character.newStat[6] += 1f;
		}
		if (FBFELKJFBKG == 35)
		{
			PKLAJJAGGAK = "Hit And Run";
			CLCLFBAAMOM = character.name + " was found unconscious in " + World.CIHOMEHEECL(character.location, "the");
			if (character.injuryTime < 2)
			{
				character.injury = NAEEIFNFBBO.CFPJBJFFJFH(NAEEIFNFBBO.PMEEFNOLAGF(1, 16), NAEEIFNFBBO.PMEEFNOLAGF(21, 28));
				character.injuryTime = NAEEIFNFBBO.PMEEFNOLAGF(2, 7);
			}
			CLCLFBAAMOM += ", and will be resting up ";
			if (character.location != 12)
			{
				CLCLFBAAMOM += "in hospital ";
			}
			CLCLFBAAMOM = CLCLFBAAMOM + "for the next " + (character.injuryTime - 1) + " " + NAEEIFNFBBO.GLIHJCLCJNL("week", character.injuryTime - 1) + ".";
			character.dead = 0;
			character.newStat[0] = 0f;
			character.IBPHHBIPICL(12);
			BCIDFOBFPEH = 8;
		}
		if (FBFELKJFBKG == 37)
		{
			PKLAJJAGGAK = "Give Me A Hand";
			CLCLFBAAMOM = character.name + " has undergone reconstructive surgery to replace " + character.POOMHHMDABP("his") + " missing " + character.LHHLFJJGHBB(MKEBAFANECN, 0).ToLower() + ".";
			character.newStat[0] = 100f;
			character.newStat[2] += NAEEIFNFBBO.PMEEFNOLAGF(1, 5);
			character.newStat[3] += NAEEIFNFBBO.PMEEFNOLAGF(1, 5);
			character.newStat[4] += NAEEIFNFBBO.PMEEFNOLAGF(1, 5);
			character.newStat[5] -= 1f;
			character.newStat[6] += NAEEIFNFBBO.PMEEFNOLAGF(1, 5);
			character.injuryTime = 0;
			character.injury = 0;
			for (int m = 1; m <= 16; m++)
			{
				if (character.scar[m] < 0)
				{
					character.scar[m] = 0;
				}
			}
			BCIDFOBFPEH = 8;
		}
		if (FBFELKJFBKG == 41)
		{
			PKLAJJAGGAK = "Under The Weather";
			CLCLFBAAMOM = character.name + " has come down with an illness and is in poor health this week.";
			character.newStat[0] = 0f;
			character.newStat[6] -= 1f;
			BCIDFOBFPEH = 8;
		}
		if (FBFELKJFBKG == 42)
		{
			PKLAJJAGGAK = "High Energy";
			CLCLFBAAMOM = character.name + " feels great today and is in perfect health!";
			character.newStat[0] = 100f;
			character.newStat[6] += 1f;
			BCIDFOBFPEH = 7;
		}
		if (FBFELKJFBKG == 43)
		{
			character.height += 0.01f;
			character.newStat[2] += 1f;
			character.newStat[6] += 1f;
			for (int n = 3; n <= 5; n++)
			{
				character.newStat[n] -= Random.Range(0f, 1f);
			}
			PKLAJJAGGAK = "Growth Spurt";
			CLCLFBAAMOM = character.name + " appears to have grown taller. The " + character.KKONGLJPBAG() + " year old now stands at " + character.DBAHDHJBCLN() + ".";
			BCIDFOBFPEH = 7;
		}
		if (FBFELKJFBKG == 44)
		{
			character.height -= 0.01f;
			character.newStat[2] -= 1f;
			character.newStat[6] -= 1f;
			for (int num4 = 3; num4 <= 5; num4++)
			{
				character.newStat[num4] += Random.Range(0f, 1f);
			}
			PKLAJJAGGAK = "Head Shrinker";
			CLCLFBAAMOM = character.name + " appears to be getting shorter. The " + character.KKONGLJPBAG() + " year old now stands at " + character.DBAHDHJBCLN() + ".";
			BCIDFOBFPEH = 8;
		}
		if (FBFELKJFBKG == 45)
		{
			character.CGCGAAFNCED(NAEEIFNFBBO.PMEEFNOLAGF(10, 25), NAEEIFNFBBO.PMEEFNOLAGF(0, 25));
			character.newStat[2] += Random.Range(1f, (100f - character.stat[2]) / 10f);
			character.newStat[6] -= 1f;
			for (int num5 = 3; num5 <= 5; num5++)
			{
				character.newStat[num5] -= Random.Range(1f, (character.stat[num5] - 50f) / 10f);
			}
			PKLAJJAGGAK = "Piling On The Pounds";
			CLCLFBAAMOM = character.name + " appears to have gained weight. The " + character.KKONGLJPBAG() + " year old now weighs " + character.CLDFPOBFKKK().ToString("0") + "lbs.";
			BCIDFOBFPEH = 7;
		}
		if (FBFELKJFBKG == 46)
		{
			character.CGCGAAFNCED(-NAEEIFNFBBO.PMEEFNOLAGF(10, 25), -NAEEIFNFBBO.PMEEFNOLAGF(0, 25));
			character.newStat[2] -= Random.Range(1f, (character.stat[2] - 50f) / 10f);
			character.newStat[6] += 1f;
			for (int num6 = 3; num6 <= 5; num6++)
			{
				character.newStat[num6] += (100f - character.stat[num6]) / 10f;
			}
			PKLAJJAGGAK = "The Biggest Loser";
			CLCLFBAAMOM = character.name + " appears to have lost weight. The " + character.KKONGLJPBAG() + " year old now weighs " + character.CLDFPOBFKKK().ToString("0") + "lbs.";
			BCIDFOBFPEH = 7;
		}
		if (FBFELKJFBKG == 47)
		{
			character.newStat[MKEBAFANECN] += NAEEIFNFBBO.PMEEFNOLAGF(1, 5);
			GJIMPDDOGID[1] = NAEEIFNFBBO.PMEEFNOLAGF(0, 100);
			if (MKEBAFANECN == 1)
			{
				PKLAJJAGGAK = "The Next Big Thing";
				CLCLFBAAMOM = character.name + "'s profile has risen considerably after being hyped by the press!";
			}
			if (MKEBAFANECN == 2)
			{
				PKLAJJAGGAK = "Getting Stronger";
				CLCLFBAAMOM = character.name + "'s strength has improved considerably in recent weeks.";
			}
			if (MKEBAFANECN == 3)
			{
				PKLAJJAGGAK = "Excellence Of Execution";
				CLCLFBAAMOM = character.name + "'s skills have improved considerably in recent weeks.";
			}
			if (MKEBAFANECN == 4)
			{
				PKLAJJAGGAK = "Fancy Footwork";
				CLCLFBAAMOM = character.name + "'s agility has improved considerably in recent weeks.";
			}
			if (MKEBAFANECN == 5)
			{
				PKLAJJAGGAK = "Tough Enough";
				CLCLFBAAMOM = character.name + "'s stamina has improved considerably in recent weeks.";
			}
			if (MKEBAFANECN == 6)
			{
				PKLAJJAGGAK = "Model Employee";
				CLCLFBAAMOM = character.name + "'s attitude has improved considerably in recent weeks.";
			}
			if (MKEBAFANECN >= 2 && MKEBAFANECN <= 5)
			{
				BCIDFOBFPEH = 7;
			}
		}
		if (FBFELKJFBKG >= 48 && FBFELKJFBKG <= 53)
		{
			GOOKPABIPBC[2] = MKEBAFANECN;
			KNEMIPFNDHP(1, 100);
			KNEMIPFNDHP(2, 100);
			PKLAJJAGGAK = "Friends In High Places";
			CLCLFBAAMOM = character.name + "'s association with " + Characters.c[GOOKPABIPBC[2]].name + " has had a positive effect on " + character.POOMHHMDABP("his");
			if (FBFELKJFBKG == 48)
			{
				CLCLFBAAMOM += " Popularity.";
				character.newStat[1] += 1f;
			}
			if (FBFELKJFBKG == 49)
			{
				CLCLFBAAMOM += " Strength.";
				character.newStat[2] += 1f;
			}
			if (FBFELKJFBKG == 50)
			{
				CLCLFBAAMOM += " Skill.";
				character.newStat[3] += 1f;
			}
			if (FBFELKJFBKG == 51)
			{
				CLCLFBAAMOM += " Agility.";
				character.newStat[4] += 1f;
			}
			if (FBFELKJFBKG == 52)
			{
				CLCLFBAAMOM += " Stamina.";
				character.newStat[5] += 1f;
			}
			if (FBFELKJFBKG == 53)
			{
				CLCLFBAAMOM += " Attitude.";
			}
			if (FBFELKJFBKG >= 49 && FBFELKJFBKG <= 52)
			{
				BCIDFOBFPEH = 7;
			}
			character.newStat[6] += 1f;
		}
		if (FBFELKJFBKG == 55)
		{
			character.newStat[MKEBAFANECN] -= NAEEIFNFBBO.PMEEFNOLAGF(1, 5);
			GJIMPDDOGID[1] = -NAEEIFNFBBO.PMEEFNOLAGF(0, 100);
			if (MKEBAFANECN == 1)
			{
				PKLAJJAGGAK = "Old News";
				CLCLFBAAMOM = character.name + "'s profile has dropped considerably after being criticized by the press.";
			}
			if (MKEBAFANECN == 2)
			{
				PKLAJJAGGAK = "Power Cut";
				CLCLFBAAMOM = character.name + "'s strength has deteriorated considerably in recent weeks.";
			}
			if (MKEBAFANECN == 3)
			{
				PKLAJJAGGAK = "Out Of Touch";
				CLCLFBAAMOM = character.name + "'s skills have deteriorated considerably in recent weeks.";
			}
			if (MKEBAFANECN == 4)
			{
				PKLAJJAGGAK = "Slow Motion";
				CLCLFBAAMOM = character.name + "'s agility has deteriorated considerably in recent weeks.";
			}
			if (MKEBAFANECN == 5)
			{
				PKLAJJAGGAK = "Handle With Care";
				CLCLFBAAMOM = character.name + "'s stamina has deteriorated considerably in recent weeks.";
			}
			if (MKEBAFANECN == 6)
			{
				PKLAJJAGGAK = "Problem Child";
				CLCLFBAAMOM = character.name + "'s attitude has deteriorated considerably in recent weeks.";
			}
			if (MKEBAFANECN >= 2 && MKEBAFANECN <= 5)
			{
				BCIDFOBFPEH = 7;
			}
		}
		if (FBFELKJFBKG >= 56 && FBFELKJFBKG <= 61)
		{
			GOOKPABIPBC[2] = MKEBAFANECN;
			KNEMIPFNDHP(1, -100);
			KNEMIPFNDHP(2, -100);
			PKLAJJAGGAK = "Bad Influence";
			CLCLFBAAMOM = character.name + "'s association with " + Characters.c[GOOKPABIPBC[2]].name + " has had a negative effect on " + character.POOMHHMDABP("his");
			if (FBFELKJFBKG == 56)
			{
				CLCLFBAAMOM += " Popularity.";
				character.newStat[1] -= 1f;
			}
			if (FBFELKJFBKG == 57)
			{
				CLCLFBAAMOM += " Strength.";
				character.newStat[2] -= 1f;
			}
			if (FBFELKJFBKG == 58)
			{
				CLCLFBAAMOM += " Skill.";
				character.newStat[3] -= 1f;
			}
			if (FBFELKJFBKG == 59)
			{
				CLCLFBAAMOM += " Agility.";
				character.newStat[4] -= 1f;
			}
			if (FBFELKJFBKG == 60)
			{
				CLCLFBAAMOM += " Stamina.";
				character.newStat[5] -= 1f;
			}
			if (FBFELKJFBKG == 61)
			{
				CLCLFBAAMOM += " Attitude.";
			}
			if (FBFELKJFBKG >= 49 && FBFELKJFBKG <= 52)
			{
				BCIDFOBFPEH = 7;
			}
			character.newStat[6] -= 1f;
		}
		if (FBFELKJFBKG == 62)
		{
			character.newStat[6] += 1f;
			GJIMPDDOGID[1] = 100f;
			PKLAJJAGGAK = "Locker Room Leader";
			CLCLFBAAMOM = character.name + "'s influence has inspired everybody else on the " + roster.name + " roster to improve their ";
			if (MKEBAFANECN == 2)
			{
				CLCLFBAAMOM += "Strength.";
			}
			if (MKEBAFANECN == 3)
			{
				CLCLFBAAMOM += "Skill.";
			}
			if (MKEBAFANECN == 4)
			{
				CLCLFBAAMOM += "Agility.";
			}
			if (MKEBAFANECN == 5)
			{
				CLCLFBAAMOM += "Stamina.";
			}
			if (MKEBAFANECN == 6)
			{
				CLCLFBAAMOM += "Attitude.";
			}
			for (int num7 = 1; num7 <= Characters.no_chars; num7++)
			{
				if (Characters.c[num7].stat[MKEBAFANECN] < character.stat[MKEBAFANECN])
				{
					Characters.c[num7].stat[MKEBAFANECN] += 1f;
					Characters.c[num7].newStat[MKEBAFANECN] += 1f;
				}
			}
			BCIDFOBFPEH = 7;
		}
		if (FBFELKJFBKG == 64)
		{
			BDHHBIIKMLP[1] = 2;
			KNEMIPFNDHP(1, 100);
			GOOKPABIPBC[2] = Characters.star;
			BDHHBIIKMLP[2] = 2;
			KNEMIPFNDHP(2, 100);
			character.newStat[1] += 1f;
			character.newStat[6] += 1f;
			for (int num8 = 1; num8 <= Characters.no_chars; num8++)
			{
				Character character2 = Characters.c[num8];
				if (character2.fed == character.fed && num8 != roster.booker && character2.clause <= 0)
				{
					character2.clause = NAEEIFNFBBO.PMEEFNOLAGF(1, 5);
				}
			}
			PKLAJJAGGAK = "Fight For Your Rights";
			CLCLFBAAMOM = character.name + " has successfully led a campaign against " + roster.name + " to improve the rights of every employee on the roster.";
			BCIDFOBFPEH = 2;
			PFHOHKJMLLN = 9;
		}
		if (FBFELKJFBKG == 65)
		{
			KNEMIPFNDHP(1, -100);
			GOOKPABIPBC[2] = roster.booker;
			BDHHBIIKMLP[2] = 2;
			KNEMIPFNDHP(2, -100);
			PKLAJJAGGAK = "The Enemy Within";
			CLCLFBAAMOM = character.name + " has been fired from " + roster.name + " after attempting to lead a union against " + Characters.c[roster.booker].name + ".";
			character.newStat[1] -= 1f;
			character.newStat[6] -= NAEEIFNFBBO.PMEEFNOLAGF(1, 5);
			character.AAEMIGJFEAI();
			BCIDFOBFPEH = 2;
			PFHOHKJMLLN = 3;
		}
		if (FBFELKJFBKG == 66)
		{
			KNEMIPFNDHP(1, 100);
			GOOKPABIPBC[2] = MKEBAFANECN;
			KNEMIPFNDHP(2);
			character.salary = Characters.c[GOOKPABIPBC[2]].salary;
			character.newStat[6] += 1f;
			PKLAJJAGGAK = "Favoured Nations";
			CLCLFBAAMOM = "As " + character.POOMHHMDABP("his") + " contract stipulates, " + character.name + "'s salary has risen to " + NAEEIFNFBBO.OHLEIAPHGOH("$", character.salary) + " to match that of " + Characters.c[GOOKPABIPBC[2]].name + ".";
			BCIDFOBFPEH = 2;
		}
		if (FBFELKJFBKG == 80)
		{
			GOOKPABIPBC[2] = MKEBAFANECN;
			KNEMIPFNDHP(1, 100);
			KNEMIPFNDHP(2, 100);
			PKLAJJAGGAK = "Under New Management";
			CLCLFBAAMOM = character.name + " will now be wrestling under the management of " + Characters.c[GOOKPABIPBC[2]].name + ".";
			character.MIODHDMJILJ(MKEBAFANECN);
			character.newStat[6] += 1f;
			BCIDFOBFPEH = 2;
		}
		if (FBFELKJFBKG == 81)
		{
			GOOKPABIPBC[2] = MKEBAFANECN;
			KNEMIPFNDHP(1, -100);
			KNEMIPFNDHP(2, -100);
			PKLAJJAGGAK = "Flying Solo";
			CLCLFBAAMOM = character.name + " will no longer be managed by " + Characters.c[GOOKPABIPBC[2]].name + ".";
			character.DADEOGCFAAN(MKEBAFANECN, -1);
			character.newStat[6] -= 1f;
			BCIDFOBFPEH = 2;
		}
		if (FBFELKJFBKG == 83)
		{
			GOOKPABIPBC[2] = MKEBAFANECN;
			KNEMIPFNDHP(1, 100);
			KNEMIPFNDHP(2, 100);
			PKLAJJAGGAK = "Double Up";
			CLCLFBAAMOM = character.name + " has formed a new team with " + Characters.c[GOOKPABIPBC[2]].name + ".";
			character.EPBEIEDHBOG(MKEBAFANECN);
			character.newStat[6] += 1f;
		}
		if (FBFELKJFBKG == 84)
		{
			GOOKPABIPBC[2] = MKEBAFANECN;
			KNEMIPFNDHP(1, -100);
			KNEMIPFNDHP(2, -100);
			PKLAJJAGGAK = "Separate Ways";
			CLCLFBAAMOM = character.name + " will no longer be teaming with " + Characters.c[GOOKPABIPBC[2]].name + ".";
			character.DADEOGCFAAN(MKEBAFANECN, -1);
			character.newStat[6] -= 1f;
		}
		if (FBFELKJFBKG == 92)
		{
			GOOKPABIPBC[2] = MKEBAFANECN;
			KNEMIPFNDHP(1, 100);
			KNEMIPFNDHP(2, 100);
			if (character.FCLMBNCBFLE(MKEBAFANECN, 2 - NAEEIFNFBBO.CBMHGKFFHJE) < 0)
			{
				PKLAJJAGGAK = "Bury The Hatchet";
				CLCLFBAAMOM = character.name + " has made peace with " + character.POOMHHMDABP("his") + " former rival, " + Characters.c[GOOKPABIPBC[2]].name;
			}
			else
			{
				PKLAJJAGGAK = "Friend Request";
				CLCLFBAAMOM = character.name + " has developed a friendship with " + Characters.c[GOOKPABIPBC[2]].name;
			}
			if (character.fed != Characters.c[MKEBAFANECN].fed)
			{
				CLCLFBAAMOM = CLCLFBAAMOM + " of " + Characters.fedData[Characters.c[MKEBAFANECN].fed].name + ".";
			}
			else
			{
				CLCLFBAAMOM += ".";
			}
			character.DADEOGCFAAN(MKEBAFANECN, 1, 2 - NAEEIFNFBBO.CBMHGKFFHJE);
			character.newStat[6] += 1f;
		}
		if (FBFELKJFBKG == 93)
		{
			GOOKPABIPBC[2] = MKEBAFANECN;
			KNEMIPFNDHP(1, -100);
			KNEMIPFNDHP(2, -100);
			if (character.FCLMBNCBFLE(MKEBAFANECN, 2 - NAEEIFNFBBO.CBMHGKFFHJE) > 0)
			{
				PKLAJJAGGAK = "Good Friends, Better Enemies";
				CLCLFBAAMOM = character.name + " has fallen out with " + character.POOMHHMDABP("his") + " friend, " + Characters.c[GOOKPABIPBC[2]].name;
			}
			else
			{
				PKLAJJAGGAK = "Grudge Match";
				CLCLFBAAMOM = character.name + " has developed a heated rivalry with " + Characters.c[GOOKPABIPBC[2]].name;
			}
			if (character.fed != Characters.c[MKEBAFANECN].fed)
			{
				CLCLFBAAMOM = CLCLFBAAMOM + " of " + Characters.fedData[Characters.c[MKEBAFANECN].fed].name + ".";
			}
			else
			{
				CLCLFBAAMOM += ".";
			}
			character.DADEOGCFAAN(MKEBAFANECN, -1, 2 - NAEEIFNFBBO.CBMHGKFFHJE);
			character.newStat[6] -= 1f;
		}
		if (FBFELKJFBKG == 96)
		{
			if (character.heel > 0)
			{
				character.heel = 0;
				character.newStat[1] += 1f;
				character.newStat[6] += 1f;
				KNEMIPFNDHP(1, 100);
				PFHOHKJMLLN = 4;
				PKLAJJAGGAK = "Turn The Other Cheek";
				CLCLFBAAMOM = character.name + " has turned 'Face' and will now be portrayed in a positive light.";
			}
			else
			{
				character.heel = 1;
				character.newStat[1] -= 1f;
				character.newStat[6] -= 1f;
				KNEMIPFNDHP(1, -100);
				PFHOHKJMLLN = 3;
				PKLAJJAGGAK = "Breaking Bad";
				CLCLFBAAMOM = character.name + " has turned 'Heel' and will now be portrayed as a villain.";
			}
		}
		if (FBFELKJFBKG == 97)
		{
			if (character.heel > 0)
			{
				character.heel = 0;
				character.newStat[1] += 1f;
				character.newStat[6] += 1f;
				KNEMIPFNDHP(1, 100);
				PFHOHKJMLLN = 4;
				PKLAJJAGGAK = "Too Good To Be Bad";
				CLCLFBAAMOM = "The fans insist on treating " + character.name + " as a Face despite " + character.POOMHHMDABP("his") + " attempts to play Heel!";
			}
			else
			{
				character.heel = 1;
				character.newStat[1] -= 1f;
				character.newStat[6] -= 1f;
				KNEMIPFNDHP(1, -100);
				PFHOHKJMLLN = 3;
				PKLAJJAGGAK = "Heel Heat";
				CLCLFBAAMOM = "The fans insist on treating " + character.name + " as a Heel despite " + character.POOMHHMDABP("his") + " attempts to play Face!";
			}
		}
		if (FBFELKJFBKG == 98)
		{
			GOOKPABIPBC[2] = MKEBAFANECN;
			if (Characters.c[GOOKPABIPBC[2]].heel == 0)
			{
				character.heel = 0;
				character.newStat[1] += 1f;
				character.newStat[6] += 1f;
				KNEMIPFNDHP(1, 100);
				KNEMIPFNDHP(2, 100);
				PFHOHKJMLLN = 4;
				PKLAJJAGGAK = "Good Company";
				CLCLFBAAMOM = character.name + "'s association with " + Characters.c[GOOKPABIPBC[2]].name + " has established " + character.POOMHHMDABP("him") + " as a Face.";
			}
			else
			{
				character.heel = 1;
				character.newStat[1] -= 1f;
				character.newStat[6] -= 1f;
				KNEMIPFNDHP(1, -100);
				KNEMIPFNDHP(2, -100);
				PFHOHKJMLLN = 3;
				PKLAJJAGGAK = "Bad Company";
				CLCLFBAAMOM = character.name + "'s association with " + Characters.c[GOOKPABIPBC[2]].name + " has established " + character.POOMHHMDABP("him") + " as a Heel.";
			}
		}
		if (FBFELKJFBKG == 99)
		{
			KNEMIPFNDHP(1, -100);
			PKLAJJAGGAK = "Gold Digger";
			CLCLFBAAMOM = character.name + " is upset that " + character.POOMHHMDABP("he") + " was promised a title push but doesn't currently hold one.";
			character.newStat[6] -= 1f;
		}
		if (FBFELKJFBKG == 100)
		{
			KNEMIPFNDHP(1, -100);
			PKLAJJAGGAK = "Missing Home";
			CLCLFBAAMOM = character.name + " is especially upset that " + character.POOMHHMDABP("he") + " wasn't able to appear in front of " + character.POOMHHMDABP("his") + " home crowd in " + Atlas.name[character.home] + " last week.";
			BCIDFOBFPEH = -character.home;
			character.newStat[6] -= 1f;
		}
		if (FBFELKJFBKG == 101)
		{
			KNEMIPFNDHP(1, -100);
			PKLAJJAGGAK = "Left Out";
			CLCLFBAAMOM = character.name + " is upset that " + character.POOMHHMDABP("he") + " wasn't used on last week's show.";
			character.newStat[6] -= 1f;
		}
		if (FBFELKJFBKG == 102)
		{
			PKLAJJAGGAK = "No Show";
			CLCLFBAAMOM = character.name + " has failed to turn up at the arena and will not be available for this week's show.";
			character.newStat[6] -= 1f;
		}
		if (FBFELKJFBKG == 103)
		{
			PKLAJJAGGAK = "Under The Influence";
			CLCLFBAAMOM = character.name + " has turned up drunk and is in no condition to perform!";
			character.newStat[0] = 0f;
			character.newStat[6] -= 1f;
			GJIMPDDOGID[1] = -100f;
			ABIKGGALIBJ[1] = 3;
			DNJKEIJPMGH[1] = NAEEIFNFBBO.CFPJBJFFJFH(57, 60);
		}
		if (FBFELKJFBKG == 106)
		{
			character.injury = NAEEIFNFBBO.PMEEFNOLAGF(1, 10);
			character.injuryTime = 1;
			KNEMIPFNDHP(1, -100);
			character.newStat[0] = 0f;
			character.newStat[6] -= 1f;
			GOOKPABIPBC[2] = MKEBAFANECN;
			Characters.c[GOOKPABIPBC[2]].injury = NAEEIFNFBBO.CFPJBJFFJFH(NAEEIFNFBBO.PMEEFNOLAGF(1, 16), NAEEIFNFBBO.PMEEFNOLAGF(21, 28));
			Characters.c[GOOKPABIPBC[2]].injuryTime = 2;
			KNEMIPFNDHP(2, -100);
			Characters.c[GOOKPABIPBC[2]].health = 0f;
			Characters.c[GOOKPABIPBC[2]].stat[6] -= 1f;
			character.DADEOGCFAAN(MKEBAFANECN, -1, 2 - NAEEIFNFBBO.CBMHGKFFHJE);
			PKLAJJAGGAK = "Backstage Brawl";
			CLCLFBAAMOM = "A fight erupted backstage between " + character.name + " and " + Characters.c[GOOKPABIPBC[2]].name + ", leaving them both bruised up!";
			BCIDFOBFPEH = 1;
		}
		if (FBFELKJFBKG == 107)
		{
			PKLAJJAGGAK = "Botchamania";
			CLCLFBAAMOM = character.name + "'s botched spot from a recent match has been mocked in an online video!";
			character.newStat[1] -= 1f;
			character.newStat[6] -= 1f;
			BCIDFOBFPEH = 3;
			PFHOHKJMLLN = 8;
		}
		if (FBFELKJFBKG == 108)
		{
			PKLAJJAGGAK = "Everybody Talks Too Much";
			CLCLFBAAMOM = character.name + " was overheard calling spots in a recent match and has been ridiculed in an online video!";
			character.newStat[1] -= 1f;
			character.newStat[6] -= 1f;
			BCIDFOBFPEH = 3;
			PFHOHKJMLLN = 8;
		}
		if (FBFELKJFBKG == 109)
		{
			GOOKPABIPBC[2] = MKEBAFANECN;
			KNEMIPFNDHP(1, -100);
			KNEMIPFNDHP(2, -100);
			PKLAJJAGGAK = "Old Rivals";
			CLCLFBAAMOM = character.name + "'s feud with " + Characters.c[GOOKPABIPBC[2]].name + " appears to have lost momentum and is no longer over with the fans.";
			character.DADEOGCFAAN(MKEBAFANECN, 0);
			character.newStat[1] -= 1f;
			character.newStat[6] -= 1f;
		}
		if (FBFELKJFBKG == 110)
		{
			PKLAJJAGGAK = "Over Qualified";
			CLCLFBAAMOM = character.name + "'s status is being compromised by the limitations of " + roster.name + ".";
			character.newStat[1] -= 1f;
			character.newStat[6] -= 1f;
		}
		if (FBFELKJFBKG == 111)
		{
			PKLAJJAGGAK = "Cancel Culture";
			CLCLFBAAMOM = character.name + " has been villified for expressing an independent thought on social media.";
			character.newStat[1] -= 1f;
			character.newStat[6] -= 1f;
			BCIDFOBFPEH = 0;
		}
		if (FBFELKJFBKG == 112)
		{
			PKLAJJAGGAK = "Virtue Signal";
			CLCLFBAAMOM = character.name + "'s reputation has improved after expressing a fashionable opinion in lockstep with every other celebrity.";
			character.newStat[1] += 1f;
			character.newStat[6] += 1f;
			BCIDFOBFPEH = 3;
		}
		if (FBFELKJFBKG == 113)
		{
			PKLAJJAGGAK = "Political Animal";
			CLCLFBAAMOM = character.name + " has needlessly alienated half of " + character.POOMHHMDABP("his") + " audience after expressing a political opinion.";
			character.newStat[1] = Mathf.Lerp(character.stat[1], 50f, 0.2f);
			character.newStat[6] = Mathf.Lerp(character.stat[6], 99f, 0.2f);
			BCIDFOBFPEH = 12;
		}
		if (FBFELKJFBKG == 114)
		{
			PKLAJJAGGAK = "Sex Scandal";
			CLCLFBAAMOM = character.name + "'s reputation is in tatters after naked images of " + character.POOMHHMDABP("him") + " were leaked online!";
			character.newStat[1] = Mathf.Lerp(character.stat[1], 50f, 0.2f);
			character.newStat[6] = Mathf.Lerp(character.stat[6], 50f, 0.2f);
		}
		if (FBFELKJFBKG == 115)
		{
			KNEMIPFNDHP(1, -100);
			PKLAJJAGGAK = "Me Too";
			CLCLFBAAMOM = character.name + "'s reputation is in tatters after somebody remembered they were sexually abused by " + character.POOMHHMDABP("him") + " decades ago.";
			character.newStat[1] = Mathf.Lerp(character.stat[1], 50f, 0.2f);
			character.newStat[6] = Mathf.Lerp(character.stat[6], 50f, 0.2f);
			BCIDFOBFPEH = 12;
		}
		if (FBFELKJFBKG == 116)
		{
			KNEMIPFNDHP(1, 100);
			PKLAJJAGGAK = "X Rated";
			CLCLFBAAMOM = character.name + "'s profile has risen after stripping off for a pornographic magazine!";
			character.newStat[1] += 5f;
			character.newStat[6] -= 5f;
			BCIDFOBFPEH = 3;
		}
		if (FBFELKJFBKG == 117)
		{
			PKLAJJAGGAK = "Lost In Translation";
			CLCLFBAAMOM = "Despite " + character.POOMHHMDABP("his") + " best efforts to learn the language, " + character.name + " has angered a foreign government after accidentally referring to a contested region as a country.";
			character.newStat[1] -= 1f;
			character.newStat[6] -= 1f;
			BCIDFOBFPEH = 10;
		}
		if (FBFELKJFBKG == 118)
		{
			PKLAJJAGGAK = "Apology Tour";
			CLCLFBAAMOM = character.name + "'s reputation has been further damaged after apologizing for referring to the contested region as a country.";
			character.newStat[1] -= 1f;
			character.newStat[6] -= 1f;
			BCIDFOBFPEH = 12;
			PFHOHKJMLLN = 3;
		}
		if (FBFELKJFBKG == 119)
		{
			PKLAJJAGGAK = "Campus Culture";
			CLCLFBAAMOM = character.name + "'s speaking tour has been mired in controversy after sharing some inflammatory views with the students.";
			character.newStat[1] -= 1f;
			character.newStat[6] -= 1f;
			KNEMIPFNDHP(1, -100);
			BCIDFOBFPEH = 12;
		}
		if (FBFELKJFBKG == 120)
		{
			PKLAJJAGGAK = "King Of The Ring";
			CLCLFBAAMOM = "In " + character.POOMHHMDABP("his") + " quest for privacy, " + character.name + " has married into the Royal Family and agreed to be interviewed by the most famous broadcaster on earth.";
			character.newStat[1] = Mathf.Lerp(character.stat[1], 99f, 0.2f);
			character.newStat[6] = Mathf.Lerp(character.stat[6], 99f, 0.2f);
			KNEMIPFNDHP(1, 100);
			BCIDFOBFPEH = 3;
		}
		if (FBFELKJFBKG == 121)
		{
			PKLAJJAGGAK = "Half Horse";
			CLCLFBAAMOM = character.name + " has been mocked for advocating the health benefits of the horse drink 'Dihydrogen Monoxide'.";
			character.newStat[1] -= 1f;
			character.newStat[6] -= 1f;
			KNEMIPFNDHP(1, -100);
			BCIDFOBFPEH = 0;
		}
		if (FBFELKJFBKG == 122)
		{
			PKLAJJAGGAK = "Eat Like A Horse";
			CLCLFBAAMOM = character.name + " has been accused of eating like a horse after he picked up a carrot in catering.";
			character.newStat[1] -= 1f;
			character.newStat[6] -= 1f;
			KNEMIPFNDHP(1, -100);
			BCIDFOBFPEH = 0;
		}
		if (FBFELKJFBKG == 200)
		{
			if (Progress.missionClient == roster.booker)
			{
				Progress.mission = 0;
			}
			GOOKPABIPBC[1] = roster.NCNHMBFKKPK(0);
			roster.EGIGCIPNDCJ(0, GOOKPABIPBC[1]);
			character = Characters.c[GOOKPABIPBC[1]];
			character.role = 2;
			BDHHBIIKMLP[1] = 2;
			KNEMIPFNDHP(1);
			character.newStat[1] += 1f;
			character.newStat[6] += 1f;
			PKLAJJAGGAK = "Game Of Thrones";
			CLCLFBAAMOM = character.name + " has been appointed as the new booker of " + roster.name + ".";
			BCIDFOBFPEH = 2;
		}
		if (FBFELKJFBKG == 201 || FBFELKJFBKG == 202)
		{
			if (MKEBAFANECN > 4)
			{
				MKEBAFANECN = 4;
			}
			GOOKPABIPBC[1] = roster.NCNHMBFKKPK(MKEBAFANECN);
			character = Characters.c[GOOKPABIPBC[1]];
			if (FBFELKJFBKG == 202 && MKEBAFANECN <= 3)
			{
				GOOKPABIPBC[2] = roster.champ[MKEBAFANECN, 1];
				BDHHBIIKMLP[2] = 1;
				KNEMIPFNDHP(2, -100);
			}
			if (MKEBAFANECN == 4)
			{
				GOOKPABIPBC[2] = character.OOGMADLJNFA(-1);
				roster.EGIGCIPNDCJ(4, GOOKPABIPBC[1], GOOKPABIPBC[2]);
				Characters.c[GOOKPABIPBC[2]].role = 1;
				BDHHBIIKMLP[2] = 1;
				KNEMIPFNDHP(2, 100);
			}
			else
			{
				roster.EGIGCIPNDCJ(MKEBAFANECN, GOOKPABIPBC[1]);
			}
			character.role = 1;
			BDHHBIIKMLP[1] = 1;
			KNEMIPFNDHP(1, 100);
			character.newStat[1] += 1f;
			character.newStat[6] += 1f;
			if (MKEBAFANECN == 4)
			{
				PKLAJJAGGAK = "New " + roster.beltName[MKEBAFANECN] + " Champions";
				if (FBFELKJFBKG == 202)
				{
					CLCLFBAAMOM = character.name + " and " + Characters.c[GOOKPABIPBC[2]].name + " have defeated ";
					CLCLFBAAMOM = CLCLFBAAMOM + Characters.c[roster.champ[4, 2]].name + " and " + Characters.c[roster.champ[5, 2]].name;
					CLCLFBAAMOM = CLCLFBAAMOM + " to become the new " + roster.beltName[MKEBAFANECN] + " Champions of " + roster.name + ".";
				}
				else
				{
					CLCLFBAAMOM = roster.name + " have crowned " + character.name + " and " + Characters.c[GOOKPABIPBC[2]].name + " as their new " + roster.beltName[MKEBAFANECN] + " Champions.";
				}
			}
			else
			{
				PKLAJJAGGAK = "New " + roster.beltName[MKEBAFANECN] + " Champion";
				if (FBFELKJFBKG == 202)
				{
					CLCLFBAAMOM = character.name + " has defeated " + Characters.c[GOOKPABIPBC[2]].name + " to become the new " + roster.beltName[MKEBAFANECN] + " Champion of " + roster.name + ".";
				}
				else
				{
					CLCLFBAAMOM = roster.name + " have crowned " + character.name + " as their new " + roster.beltName[MKEBAFANECN] + " Champion.";
				}
			}
			BCIDFOBFPEH = NAEEIFNFBBO.PMEEFNOLAGF(4, 5);
			PFHOHKJMLLN = 9;
		}
		if (FBFELKJFBKG == 203)
		{
			GOOKPABIPBC[1] = roster.champ[MKEBAFANECN, 1];
			BDHHBIIKMLP[1] = 1;
			KNEMIPFNDHP(1, -100);
			character = Characters.c[GOOKPABIPBC[1]];
			character.newStat[1] += 1f;
			character.newStat[6] -= 1f;
			roster.rating -= (float)MKEBAFANECN * 0.35f;
			Characters.fedData[character.fed].rating += (float)MKEBAFANECN * 0.35f;
			PKLAJJAGGAK = "Sacrilege";
			if (MKEBAFANECN > 4)
			{
				MKEBAFANECN = 4;
			}
			CLCLFBAAMOM = character.name + " has damaged the reputation of " + roster.name + " by appearing at " + Characters.fedData[character.fed].name + " with their " + roster.beltName[MKEBAFANECN] + " title!";
			if (NAEEIFNFBBO.CBMHGKFFHJE == 1 && character.id == Characters.star && NEGAFEHECNL.ICKAKILAKBB(Progress.date + 1, -803, roster.booker, MKEBAFANECN, 1) > 0)
			{
				CLCLFBAAMOM += " The case will be heard in court next week.";
			}
			PFHOHKJMLLN = 3;
		}
		if (FBFELKJFBKG == 209)
		{
			JLAGEEAEOFL = roster.id;
			BDHHBIIKMLP[1] = 2;
			KNEMIPFNDHP(1, 100);
			if (character.newStat[1] < roster.rating)
			{
				character.newStat[1] += 1f;
			}
			character.newStat[6] += 1f;
			GOOKPABIPBC[2] = Characters.fedData[Characters.topFed].booker;
			BDHHBIIKMLP[2] = 2;
			KNEMIPFNDHP(2, -100);
			PKLAJJAGGAK = "Greatest Show On Earth";
			CLCLFBAAMOM = roster.name + " have overtaken " + Characters.fedData[Characters.topFed].name;
			CLCLFBAAMOM = CLCLFBAAMOM + " to become the most popular brand of wrestling with ratings of " + roster.rating.ToString("0") + "%.";
			BCIDFOBFPEH = 3;
		}
		if (FBFELKJFBKG == 210)
		{
			JLAGEEAEOFL = roster.id;
			BDHHBIIKMLP[1] = 2;
			KNEMIPFNDHP(1, -100);
			character.newStat[1] -= 1f;
			character.newStat[6] -= 1f;
			GOOKPABIPBC[2] = Characters.fedData[Characters.bottomFed].booker;
			BDHHBIIKMLP[2] = 2;
			KNEMIPFNDHP(2, 100);
			PKLAJJAGGAK = "Rock Bottom";
			CLCLFBAAMOM = roster.name + " have sunk below " + Characters.fedData[Characters.bottomFed].name;
			CLCLFBAAMOM = CLCLFBAAMOM + " to become the least popular brand of wrestling with ratings of " + roster.rating.ToString("0") + "%.";
			BCIDFOBFPEH = 3;
			PFHOHKJMLLN = 8;
		}
		if (FBFELKJFBKG == 220)
		{
			JLAGEEAEOFL = roster.id;
			KNEMIPFNDHP(1, -100);
			PKLAJJAGGAK = "No Show";
			CLCLFBAAMOM = roster.name + "'s proposed '" + Progress.NDJENMEHCOE(MKEBAFANECN, roster.id) + "' on the " + Progress.CNAMECMHPLK(MKEBAFANECN, 0) + " has been cancelled.";
			Progress.EFEKPILIHHJ(MKEBAFANECN);
			PFHOHKJMLLN = 5;
		}
		if (FBFELKJFBKG == 221)
		{
			JLAGEEAEOFL = roster.id;
			KNEMIPFNDHP(1, -100);
			GOOKPABIPBC[2] = Characters.fedData[Progress.fed].booker;
			BDHHBIIKMLP[2] = 2;
			KNEMIPFNDHP(2, -100);
			PKLAJJAGGAK = "Super Show";
			CLCLFBAAMOM = roster.name + " have challenged " + Characters.fedData[Progress.fed].name + " to an inter-promotional showdown on the " + Progress.CNAMECMHPLK(MKEBAFANECN, 0) + "!";
			Progress.show[MKEBAFANECN] = 4;
			Progress.opponent[MKEBAFANECN] = -character.fed;
			BCIDFOBFPEH = 10;
			PFHOHKJMLLN = 6;
		}
		if (FBFELKJFBKG == 222)
		{
			if (NAEEIFNFBBO.CBMHGKFFHJE == 2)
			{
				JLAGEEAEOFL = roster.id;
			}
			PKLAJJAGGAK = "Tough Love";
			CLCLFBAAMOM = "The industry will ";
			if (NAEEIFNFBBO.CBMHGKFFHJE == 1)
			{
				CLCLFBAAMOM += "come together to ";
			}
			CLCLFBAAMOM = CLCLFBAAMOM + "stage a special event on the " + Progress.CNAMECMHPLK(MKEBAFANECN, 0);
			CLCLFBAAMOM += ", where all proceeds are expected to be donated to charity.";
			Progress.show[MKEBAFANECN] = 5;
			BCIDFOBFPEH = 10;
			PFHOHKJMLLN = 9;
		}
		if (FBFELKJFBKG == 224)
		{
			JLAGEEAEOFL = roster.id;
			KNEMIPFNDHP(1, 100);
			character.newStat[6] += 1f;
			roster.rating += 1f;
			if (roster.rating > 99f)
			{
				roster.rating = 99f;
			}
			PKLAJJAGGAK = "Star Power";
			CLCLFBAAMOM = character.name + "'s presence on the " + roster.name + " roster has elevated their ratings to " + roster.rating.ToString("0") + "%.";
			BCIDFOBFPEH = 3;
		}
		if (FBFELKJFBKG == 225)
		{
			JLAGEEAEOFL = roster.id;
			BDHHBIIKMLP[1] = 2;
			KNEMIPFNDHP(1, 100);
			character.newStat[1] += 1f;
			character.newStat[6] += 1f;
			roster.rating += NAEEIFNFBBO.PMEEFNOLAGF(1, 5);
			if (roster.rating > 99f)
			{
				roster.rating = 99f;
			}
			PKLAJJAGGAK = "Getting Over";
			CLCLFBAAMOM = roster.name + " has become significantly more popular in recent weeks, with ratings up to " + roster.rating.ToString("0") + "%.";
			BCIDFOBFPEH = 3;
		}
		if (FBFELKJFBKG == 226)
		{
			JLAGEEAEOFL = roster.id;
			BDHHBIIKMLP[1] = 2;
			KNEMIPFNDHP(1, -100);
			character.newStat[1] -= 1f;
			character.newStat[6] -= 1f;
			roster.rating -= NAEEIFNFBBO.PMEEFNOLAGF(1, 5);
			if (roster.rating < 50f)
			{
				roster.rating = 50f;
			}
			PKLAJJAGGAK = "Losing Viewers";
			CLCLFBAAMOM = roster.name + "'s product has come under criticism in recent weeks, with ratings down to " + roster.rating.ToString("0") + "%.";
			BCIDFOBFPEH = 3;
		}
		if (FBFELKJFBKG == 227)
		{
			JLAGEEAEOFL = roster.id;
			KNEMIPFNDHP(1, 100);
			character.newStat[6] += 1f;
			roster.rating += 1f;
			if (roster.rating > 99f)
			{
				roster.rating = 99f;
			}
			PKLAJJAGGAK = "Big Draw";
			CLCLFBAAMOM = roster.name + "'s ratings have risen to " + roster.rating.ToString("0") + "% since " + character.name + " became their " + roster.beltName[1] + " Champion.";
			BCIDFOBFPEH = 3;
		}
		if (FBFELKJFBKG == 228)
		{
			JLAGEEAEOFL = roster.id;
			KNEMIPFNDHP(1, -100);
			character.newStat[6] -= 1f;
			roster.rating -= NAEEIFNFBBO.PMEEFNOLAGF(1, 5);
			if (roster.rating < 50f)
			{
				roster.rating = 50f;
			}
			PKLAJJAGGAK = "Turn Off";
			CLCLFBAAMOM = roster.name + "'s ratings have slumped to " + roster.rating.ToString("0") + "% since " + character.name + " became their " + roster.beltName[1] + " Champion.";
			BCIDFOBFPEH = 3;
		}
		if (FBFELKJFBKG == 229)
		{
			Progress.opponent[MKEBAFANECN] = character.id;
			if (NAEEIFNFBBO.PMEEFNOLAGF(0, 1) == 0)
			{
				Progress.match[MKEBAFANECN] = 18;
			}
			if (NAEEIFNFBBO.PMEEFNOLAGF(0, 1) == 0)
			{
				Progress.matchSize[MKEBAFANECN] = 4;
			}
			character.newStat[6] += 1f;
			PKLAJJAGGAK = "Masterclass";
			CLCLFBAAMOM = character.name + " will visit school on the " + Progress.CNAMECMHPLK(MKEBAFANECN, 0) + " to inspire the students!";
			PFHOHKJMLLN = 6;
		}
		if (FBFELKJFBKG == 232)
		{
			JLAGEEAEOFL = roster.id;
			if (MKEBAFANECN >= 4)
			{
				GOOKPABIPBC[1] = roster.champ[4, 1];
				GOOKPABIPBC[2] = roster.champ[5, 1];
				PKLAJJAGGAK = "Paper Champions";
				CLCLFBAAMOM = "The Tag Team titles are currently vacant, so " + roster.name + " will be looking to crown new champions as soon as possible.";
			}
			else
			{
				PKLAJJAGGAK = "Paper Champion";
				CLCLFBAAMOM = "The " + roster.beltName[MKEBAFANECN] + " title is currently vacant, so " + roster.name + " will be looking to crown a new champion as soon as possible.";
			}
		}
		if (FBFELKJFBKG == 235)
		{
			JLAGEEAEOFL = roster.id;
			float num9 = 50f;
			do
			{
				GOOKPABIPBC[1] = Characters.fedData[Characters.no_feds].LNODBEMGJCD();
				character = Characters.c[GOOKPABIPBC[1]];
				num = 1;
				num2++;
				if ((float)NAEEIFNFBBO.PMEEFNOLAGF(0, character.KKONGLJPBAG()) < num9)
				{
					num = 0;
					num9 -= 1f;
				}
				if (character.id == Characters.wrestler || character.id == Characters.booker || character.id == roster.owner)
				{
					num = 0;
				}
			}
			while (num2 < 100 && num == 0);
			roster.owner = GOOKPABIPBC[1];
			character.role = 2;
			BDHHBIIKMLP[1] = 2;
			KNEMIPFNDHP(1);
			character.newStat[1] += 1f;
			character.newStat[6] += 1f;
			PKLAJJAGGAK = "Higher Power";
			CLCLFBAAMOM = character.name + " has become the new owner of " + roster.name;
			if (roster.booker > 0 && roster.booker != roster.owner)
			{
				CLCLFBAAMOM = CLCLFBAAMOM + ", so " + Characters.c[roster.booker].name + " will now be reporting to " + character.POOMHHMDABP("him") + ".";
				if (NAEEIFNFBBO.CBMHGKFFHJE == 2 && roster.booker == Characters.star)
				{
					Progress.mission = 0;
				}
			}
			else
			{
				CLCLFBAAMOM += ".";
			}
			BCIDFOBFPEH = 2;
		}
		if (FBFELKJFBKG == 236)
		{
			JLAGEEAEOFL = roster.id;
			KNEMIPFNDHP(1, 100);
			character.newStat[1] += 1f;
			character.newStat[6] += 1f;
			roster.rating += 1f;
			PKLAJJAGGAK = "Lip Service";
			CLCLFBAAMOM = roster.name + "'s ESG score has improved after pretending to champion a fashionable cause wherever it is safe and convenient to do so.";
			BCIDFOBFPEH = 4;
			PFHOHKJMLLN = 9;
		}
		if (FBFELKJFBKG == 237)
		{
			JLAGEEAEOFL = roster.id;
			KNEMIPFNDHP(1, -100);
			character.newStat[1] -= 1f;
			character.newStat[6] -= 1f;
			roster.rating -= 1f;
			PKLAJJAGGAK = "End Of The Rainbow";
			CLCLFBAAMOM = roster.name + " have abandoned their quest for equality in any region where it would actually make a difference.";
			BCIDFOBFPEH = 10;
			PFHOHKJMLLN = 3;
		}
		if (FBFELKJFBKG == 240)
		{
			JLAGEEAEOFL = roster.id;
			if (roster.rating <= Characters.fedData[Atlas.oldOwner[MKEBAFANECN]].rating)
			{
				character.newStat[1] += 1f;
				roster.rating += 1f;
				Characters.fedData[Atlas.oldOwner[MKEBAFANECN]].rating -= 1f;
			}
			else
			{
				roster.rating += 0.5f;
				Characters.fedData[Atlas.oldOwner[MKEBAFANECN]].rating -= 0.5f;
			}
			PKLAJJAGGAK = "Land Grab";
			string[] array3 = new string[22]
			{
				"ousted", "replaced", "undermined", "usurped", "displaced", "dethroned", "dislodged", "driven out", "toppled", "beaten out",
				"forced out", "pushed out", "evicted", "ejected", "banished", "cast out", "outperformed", "surpassed", "exceeded", "conquered",
				"vanquished", "overcome"
			};
			CLCLFBAAMOM = roster.name + " have " + array3[NAEEIFNFBBO.PMEEFNOLAGF(0, array3.Length - 1)] + " " + Characters.fedData[Atlas.oldOwner[MKEBAFANECN]].name + " in ";
			CLCLFBAAMOM = CLCLFBAAMOM + Atlas.name[MKEBAFANECN] + " after drawing " + NAEEIFNFBBO.OHLEIAPHGOH("", Atlas.fans[MKEBAFANECN]) + " fans.";
			CLCLFBAAMOM = CLCLFBAAMOM + " Their reach now extends to " + Atlas.BHBLNLBAHFM(roster.id, 100) + "% of the world.";
			BCIDFOBFPEH = -MKEBAFANECN;
		}
		if (FBFELKJFBKG == 241)
		{
			JLAGEEAEOFL = roster.id;
			Atlas.fans[MKEBAFANECN] = World.KJJJAHKNCOH(roster.id);
			Atlas.oldOwner[MKEBAFANECN] = Atlas.owner[MKEBAFANECN];
			Atlas.owner[MKEBAFANECN] = roster.id;
			character.newStat[1] += 1f;
			roster.rating += 1f;
			PKLAJJAGGAK = "Cult Following";
			CLCLFBAAMOM = "A cult following of " + NAEEIFNFBBO.OHLEIAPHGOH("", Atlas.fans[MKEBAFANECN]) + " fans in ";
			CLCLFBAAMOM = CLCLFBAAMOM + Atlas.name[MKEBAFANECN] + " have risen up in support of " + roster.name + "!";
			BCIDFOBFPEH = -MKEBAFANECN;
		}
		if (FBFELKJFBKG == 242)
		{
			JLAGEEAEOFL = roster.id;
			Atlas.HPNJJOKEKNO(MKEBAFANECN);
			PKLAJJAGGAK = "Sign Of The Times";
			CLCLFBAAMOM = "After being exposed to " + roster.name + "'s product, fans in " + Atlas.name[MKEBAFANECN] + " have developed ";
			if (Atlas.like[MKEBAFANECN] != 0)
			{
				CLCLFBAAMOM = CLCLFBAAMOM + "a preference for " + Atlas.DBFEEPCMHEM(Atlas.like[MKEBAFANECN], 1);
			}
			if (Atlas.like[MKEBAFANECN] != 0 && Atlas.dislike[MKEBAFANECN] != 0)
			{
				CLCLFBAAMOM += " and ";
			}
			if (Atlas.dislike[MKEBAFANECN] != 0)
			{
				CLCLFBAAMOM = CLCLFBAAMOM + "a distaste for " + Atlas.DBFEEPCMHEM(Atlas.dislike[MKEBAFANECN], -1);
			}
			CLCLFBAAMOM += ".";
			BCIDFOBFPEH = -MKEBAFANECN;
		}
		if (FBFELKJFBKG == 243)
		{
			JLAGEEAEOFL = roster.id;
			character.newStat[1] += 1f;
			roster.rating += 1f;
			PKLAJJAGGAK = "Attendance Record";
			CLCLFBAAMOM = roster.name + "'s attendance of " + NAEEIFNFBBO.OHLEIAPHGOH("", Atlas.fans[MKEBAFANECN]) + " fans in ";
			CLCLFBAAMOM = CLCLFBAAMOM + Atlas.name[MKEBAFANECN] + " is the highest ever recorded!";
			BCIDFOBFPEH = -MKEBAFANECN;
			PFHOHKJMLLN = 9;
		}
		if (FBFELKJFBKG == 244)
		{
			JLAGEEAEOFL = roster.id;
			PKLAJJAGGAK = "Rock Bottom";
			CLCLFBAAMOM = roster.name + "'s attendance of just " + NAEEIFNFBBO.OHLEIAPHGOH("", Progress.worstAttendance) + " fans in ";
			CLCLFBAAMOM = CLCLFBAAMOM + Atlas.name[Progress.territory[MKEBAFANECN]] + " has set a new low for the company.";
			BCIDFOBFPEH = -Progress.territory[MKEBAFANECN];
			PFHOHKJMLLN = 3;
		}
		if (FBFELKJFBKG == 245)
		{
			JLAGEEAEOFL = roster.id;
			PKLAJJAGGAK = "New Normal";
			CLCLFBAAMOM = roster.name + "'s attendance of " + NAEEIFNFBBO.OHLEIAPHGOH("", Progress.bestAttendance) + " fans in ";
			CLCLFBAAMOM = CLCLFBAAMOM + Atlas.name[Progress.territory[MKEBAFANECN]] + " has set a new record high for the company!";
			BCIDFOBFPEH = -Progress.territory[MKEBAFANECN];
			PFHOHKJMLLN = 9;
		}
		if (FBFELKJFBKG == 246)
		{
			JLAGEEAEOFL = roster.id;
			roster.rating -= 1f;
			PKLAJJAGGAK = "Blood Money";
			CLCLFBAAMOM = roster.name + " have been criticized for compromising their values to stage a show in ";
			CLCLFBAAMOM = CLCLFBAAMOM + Atlas.name[MKEBAFANECN] + ".";
			BCIDFOBFPEH = -MKEBAFANECN;
			PFHOHKJMLLN = 3;
		}
		if (FBFELKJFBKG == 247)
		{
			JLAGEEAEOFL = roster.id;
			PKLAJJAGGAK = "Cover Star";
			if (character.stat[1] > roster.rating)
			{
				KNEMIPFNDHP(1, 100);
				character.newStat[6] += 1f;
				roster.rating += 1f;
				if (roster.rating > 99f)
				{
					roster.rating = 99f;
				}
				CLCLFBAAMOM = roster.name + "'s profile has risen to " + roster.rating.ToString("0") + "%";
				CLCLFBAAMOM = CLCLFBAAMOM + " after putting " + character.name + " on the cover of their " + Progress.year + " videogame!";
				PFHOHKJMLLN = 4;
			}
			else
			{
				KNEMIPFNDHP(1, -100);
				character.newStat[6] -= 1f;
				roster.rating -= 1f;
				CLCLFBAAMOM = "Sales of " + roster.name + "'s " + Progress.year + " videogame have been disappointing";
				CLCLFBAAMOM = CLCLFBAAMOM + " after choosing " + character.name + " as the cover star.";
				PFHOHKJMLLN = 3;
			}
			BCIDFOBFPEH = 3;
		}
		if (FBFELKJFBKG == 248)
		{
			JLAGEEAEOFL = roster.id;
			KNEMIPFNDHP(1, -100);
			roster.rating -= 1f;
			PKLAJJAGGAK = "Inconsolable";
			CLCLFBAAMOM = "Sales of " + roster.name + "'s " + Progress.year + " videogame have been disappointing";
			CLCLFBAAMOM += " after they prioritized graphics over gameplay and gouged loyal customers with micro-transactions.";
			BCIDFOBFPEH = 3;
			PFHOHKJMLLN = 3;
		}
		if (FBFELKJFBKG == 249)
		{
			JLAGEEAEOFL = roster.id;
			KNEMIPFNDHP(1, 100);
			roster.rating += 1f;
			PKLAJJAGGAK = "Retro Wrestling";
			CLCLFBAAMOM = roster.name + "'s profile has risen after going with a retro developer for their " + Progress.year + " videogame,";
			CLCLFBAAMOM += " which has since been downloaded millions of times!";
			BCIDFOBFPEH = 3;
			PFHOHKJMLLN = 4;
		}
		if (FBFELKJFBKG == 300 || FBFELKJFBKG == 301)
		{
			if (FBFELKJFBKG == 300)
			{
				PKLAJJAGGAK = "Best In The World";
			}
			else
			{
				PKLAJJAGGAK = "Best In Show";
			}
			CLCLFBAAMOM = "An online poll has identified " + character.name + " as the ";
			if (MKEBAFANECN == 1)
			{
				CLCLFBAAMOM += "most popular wrestler";
			}
			if (MKEBAFANECN == 2)
			{
				CLCLFBAAMOM += "strongest wrestler";
			}
			if (MKEBAFANECN == 3)
			{
				CLCLFBAAMOM += "most skilful wrestler";
			}
			if (MKEBAFANECN == 4)
			{
				CLCLFBAAMOM += "most agile wrestler";
			}
			if (MKEBAFANECN == 5)
			{
				CLCLFBAAMOM += "toughest wrestler";
			}
			if (MKEBAFANECN == 6)
			{
				CLCLFBAAMOM += "most reliable wrestler";
			}
			if (MKEBAFANECN == 7)
			{
				CLCLFBAAMOM += "best overall wrestler";
			}
			if (MKEBAFANECN == 8)
			{
				CLCLFBAAMOM += "highest paid wrestler";
			}
			if (FBFELKJFBKG == 300)
			{
				CLCLFBAAMOM += " in the world!";
			}
			else
			{
				CLCLFBAAMOM = CLCLFBAAMOM + " in " + roster.name + "!";
			}
			character.newStat[1] += 1f;
			character.newStat[6] += 1f;
			BCIDFOBFPEH = 10;
		}
		if (FBFELKJFBKG == 310)
		{
			KNEMIPFNDHP(1, 100);
			PKLAJJAGGAK = "In Memory Of";
			CLCLFBAAMOM = "The industry will come together this week to stage a special tribute in memory of " + character.name + ".";
			if (NAEEIFNFBBO.CBMHGKFFHJE == 1 && NAEEIFNFBBO.EPNLHPHFEOB >= 0)
			{
				CLCLFBAAMOM = CLCLFBAAMOM + " Prior to the public show, a private funeral will take place in the cemetery at " + (Progress.callTime - 15) + "pm.";
			}
			Progress.show[MKEBAFANECN] = 6;
			BCIDFOBFPEH = 9;
			PFHOHKJMLLN = 9;
		}
		if (FBFELKJFBKG == 311)
		{
			if (NAEEIFNFBBO.CBMHGKFFHJE == 2)
			{
				JLAGEEAEOFL = roster.id;
			}
			KNEMIPFNDHP(1, 100);
			PKLAJJAGGAK = "Golden Age";
			CLCLFBAAMOM = "The entire sport of wrestling has enjoyed increased popularity throughout " + Progress.year + "!";
			for (int num10 = 1; num10 <= Characters.no_chars; num10++)
			{
				if (Characters.c[num10].fed > 0 && Characters.c[num10].fed <= 8)
				{
					Characters.c[num10].stat[1] += 1f;
				}
			}
			for (int num11 = 1; num11 <= 8; num11++)
			{
				Characters.fedData[num11].rating += 1f;
			}
			BCIDFOBFPEH = 10;
		}
		if (FBFELKJFBKG == 312)
		{
			if (NAEEIFNFBBO.CBMHGKFFHJE == 2)
			{
				JLAGEEAEOFL = roster.id;
			}
			KNEMIPFNDHP(1, -100);
			PKLAJJAGGAK = "Old News";
			CLCLFBAAMOM = "The entire sport of wrestling seems to have suffered a lull in popularity throughout " + Progress.year + ".";
			for (int num12 = 1; num12 <= Characters.no_chars; num12++)
			{
				if (Characters.c[num12].fed > 0 && Characters.c[num12].fed <= 8)
				{
					Characters.c[num12].stat[1] += 1f;
				}
			}
			for (int num13 = 1; num13 <= 8; num13++)
			{
				Characters.fedData[num13].rating -= 1f;
			}
			BCIDFOBFPEH = 10;
		}
		if (FBFELKJFBKG == 400)
		{
			character.newStat[6] += 1f;
			PKLAJJAGGAK = "Happy New Year!";
			CLCLFBAAMOM = "The year is now " + Progress.year + " and " + character.name + " has turned " + character.KKONGLJPBAG() + " years old. ";
			CLCLFBAAMOM = CLCLFBAAMOM + character.POOMHHMDABP("He") + " has been wrestling for " + Progress.EIPNEGNCGLN(character.ICBIMCKOOFL());
			CLCLFBAAMOM = CLCLFBAAMOM + ", during which time " + character.POOMHHMDABP("he") + " has won ";
			CLCLFBAAMOM = CLCLFBAAMOM + Progress.OGIFKLFHIAA().ToString("0") + "% of " + character.POOMHHMDABP("his") + " " + Progress.CNIKHBAGKFC() + " matches.";
		}
		if (FBFELKJFBKG == 401)
		{
			PKLAJJAGGAK = "Vital Statistics";
			CLCLFBAAMOM = "Looking back on " + Progress.year + ", " + character.name + " won ";
			CLCLFBAAMOM = CLCLFBAAMOM + Progress.JHILPMMACMK().ToString("0") + "% of " + character.POOMHHMDABP("his") + " " + Progress.IDLACFHPHBF() + " matches.";
		}
		if (FBFELKJFBKG == 402)
		{
			PKLAJJAGGAK = "Mission Impossible";
			if (NAEEIFNFBBO.CBMHGKFFHJE == 2)
			{
				JLAGEEAEOFL = roster.id;
				CLCLFBAAMOM = roster.name + " have been challenged to " + Progress.LPJBLHJDMFA("their", 1) + ".";
				if (Progress.mission == 33 || Progress.mission == 34)
				{
					GOOKPABIPBC[2] = Progress.missionTarget;
				}
			}
			else
			{
				CLCLFBAAMOM = character.name + " has been challenged to " + Progress.LPJBLHJDMFA("his", 1) + ".";
			}
		}
		if (FBFELKJFBKG == 403)
		{
			Progress.FFFPENHBIOD(MKEBAFANECN);
			FFCEGMEAIBP.JELMGJMKKEK(Progress.match[MKEBAFANECN]);
			if (Progress.matchSize[MKEBAFANECN] > 0)
			{
				FFCEGMEAIBP.MHEABFJACNJ(Progress.match[MKEBAFANECN], Progress.matchSize[MKEBAFANECN], 1);
			}
			FFCEGMEAIBP.NLPNEAAANMO(Progress.gimmick[MKEBAFANECN]);
			if (Progress.gimmick[MKEBAFANECN] == 24)
			{
				Progress.opponent[MKEBAFANECN] = 0;
			}
			PKLAJJAGGAK = "Coming Soon";
			if (Progress.opponent[MKEBAFANECN] > 0)
			{
				GOOKPABIPBC[2] = Progress.opponent[MKEBAFANECN];
				BDHHBIIKMLP[2] = 1;
				KNEMIPFNDHP(2, -100);
				CLCLFBAAMOM = character.name + " has been booked to face " + Characters.c[GOOKPABIPBC[2]].name;
			}
			else
			{
				CLCLFBAAMOM = character.name + " has been booked to face a mystery opponent";
			}
			CLCLFBAAMOM = CLCLFBAAMOM + " in a " + FFCEGMEAIBP.ANMHOOBBIPL(2) + " on the " + Progress.CNAMECMHPLK(MKEBAFANECN, 0) + ".";
			PFHOHKJMLLN = 6;
		}
		if (FBFELKJFBKG == 404)
		{
			GOOKPABIPBC[2] = Progress.opponent[MKEBAFANECN];
			BDHHBIIKMLP[2] = 1;
			KNEMIPFNDHP(2, -100);
			PKLAJJAGGAK = "Card Subject To Change";
			CLCLFBAAMOM = character.name + "'s proposed match against " + Characters.c[GOOKPABIPBC[2]].name;
			CLCLFBAAMOM = CLCLFBAAMOM + " on the " + Progress.CNAMECMHPLK(MKEBAFANECN, 0) + " has been cancelled.";
			Progress.EFEKPILIHHJ(MKEBAFANECN);
			PFHOHKJMLLN = 5;
		}
		if (FBFELKJFBKG == 406)
		{
			GOOKPABIPBC[2] = MKEBAFANECN;
			KNEMIPFNDHP(1, -100);
			KNEMIPFNDHP(2, -100);
			PKLAJJAGGAK = "Career Killer";
			CLCLFBAAMOM = character.name + " has been branded negligent for injuring " + Characters.c[GOOKPABIPBC[2]].name;
			if (NAEEIFNFBBO.CBMHGKFFHJE == 1 && character.id == Characters.star && GOOKPABIPBC[2] == Progress.opponent[Progress.date - 1])
			{
				CLCLFBAAMOM += " after their recent match!";
			}
			else
			{
				CLCLFBAAMOM += "!";
			}
			if (NAEEIFNFBBO.CBMHGKFFHJE == 1 && character.id == Characters.star && NEGAFEHECNL.ICKAKILAKBB(Progress.date + 1, -801, GOOKPABIPBC[2], 0, 1) > 0)
			{
				CLCLFBAAMOM += " The case will be heard in court next week.";
			}
			if (NAEEIFNFBBO.CBMHGKFFHJE == 1 && GOOKPABIPBC[2] == Characters.star && NEGAFEHECNL.ICKAKILAKBB(Progress.date + 1, 801, GOOKPABIPBC[2], 0, 1) > 0)
			{
				CLCLFBAAMOM += " The case will be heard in court next week.";
			}
			character.DADEOGCFAAN(MKEBAFANECN, -1);
			character.newStat[1] = Mathf.Lerp(character.stat[1], 50f, 0.1f);
			character.newStat[6] = Mathf.Lerp(character.stat[6], 50f, 0.1f);
			BCIDFOBFPEH = 8;
			PFHOHKJMLLN = 3;
		}
		if (FBFELKJFBKG == 407)
		{
			GOOKPABIPBC[2] = MKEBAFANECN;
			KNEMIPFNDHP(1, -100);
			KNEMIPFNDHP(2, -100);
			PKLAJJAGGAK = "Doctor Death";
			CLCLFBAAMOM = character.name + " has been blamed for the death of " + Characters.c[GOOKPABIPBC[2]].name;
			if (NAEEIFNFBBO.CBMHGKFFHJE == 1 && character.id == Characters.star && GOOKPABIPBC[2] == Progress.opponent[Progress.date - 1])
			{
				CLCLFBAAMOM += " after their recent match!";
			}
			else
			{
				CLCLFBAAMOM += "!";
			}
			character.newStat[1] = Mathf.Lerp(character.stat[1], 50f, 0.2f);
			character.newStat[6] = Mathf.Lerp(character.stat[6], 50f, 0.2f);
			BCIDFOBFPEH = 9;
			PFHOHKJMLLN = 3;
		}
		if (FBFELKJFBKG == 408)
		{
			PKLAJJAGGAK = "Keeping Up Appearances";
			CLCLFBAAMOM = character.name + "'s profile has suffered from a lack of exposure in recent weeks.";
			character.newStat[1] -= 1f;
			character.newStat[6] -= 1f;
			BCIDFOBFPEH = 6;
		}
		if (FBFELKJFBKG == 409)
		{
			JLAGEEAEOFL = roster.id;
			roster.rating += 1f;
			GOOKPABIPBC[1] = FFCEGMEAIBP.IOBFNECDOIH.segment[MKEBAFANECN].leftChar;
			GOOKPABIPBC[2] = FFCEGMEAIBP.IOBFNECDOIH.segment[MKEBAFANECN].rightChar;
			Characters.c[GOOKPABIPBC[1]].stat[1] += 1f;
			Characters.c[GOOKPABIPBC[1]].newStat[1] += 1f;
			Characters.c[GOOKPABIPBC[2]].stat[1] += 1f;
			Characters.c[GOOKPABIPBC[2]].newStat[1] += 1f;
			PKLAJJAGGAK = "5-Star Classic";
			CLCLFBAAMOM = "Footage of when " + Progress.card[Progress.date - 1].segment[MKEBAFANECN].result + " has gone viral!";
			BCIDFOBFPEH = 4;
			PFHOHKJMLLN = 6;
		}
		if (FBFELKJFBKG == 412)
		{
			character.newStat[0] = character.health;
			character.stat[0] = character.health / 2f;
			KNEMIPFNDHP(1, -100 + Mathf.RoundToInt(150f * Progress.sleepQuality));
			PKLAJJAGGAK = "Sleeper Hold";
			string text = "uncomfortable";
			if (Progress.sleepQuality > 0.75f)
			{
				text = "comfortable";
			}
			if (Progress.sleepQuality > 1f)
			{
				text = "luxurious";
			}
			CLCLFBAAMOM = "After " + Progress.sleepHours + " hours of " + text + " sleep, ";
			CLCLFBAAMOM = CLCLFBAAMOM + character.name + "'s energy levels are now at " + Mathf.RoundToInt(character.health) + "%.";
			BCIDFOBFPEH = 8;
		}
		if (FBFELKJFBKG == 413)
		{
			KNEMIPFNDHP(1, 100);
			PKLAJJAGGAK = "Million Dollar " + character.POOMHHMDABP("Man");
			CLCLFBAAMOM = "Congratulations to " + character.name + " for becoming a millionaire with an estimated fortune of " + NAEEIFNFBBO.OHLEIAPHGOH("$", Progress.bank) + "!";
			character.newStat[1] += 1f;
			character.newStat[6] = Mathf.Lerp(character.stat[6], 99f, 0.2f);
			Progress.bankMilestone = Progress.bank;
			PFHOHKJMLLN = 9;
		}
		if (FBFELKJFBKG == 414)
		{
			JLAGEEAEOFL = roster.id;
			KNEMIPFNDHP(1, 100);
			character.newStat[1] += 1f;
			character.newStat[6] += 1f;
			roster.rating += 1f;
			PKLAJJAGGAK = "Rich List";
			CLCLFBAAMOM = roster.name + " has risen to become a million dollar company with an estimated fortune of " + NAEEIFNFBBO.OHLEIAPHGOH("$", roster.bank) + "!";
			Progress.bankMilestone = roster.bank;
			PFHOHKJMLLN = 9;
		}
		if (FBFELKJFBKG == 800)
		{
			PKLAJJAGGAK = "Case Dropped";
			CLCLFBAAMOM = character.name + " has dropped " + character.POOMHHMDABP("his") + " case against ";
			if (NAEEIFNFBBO.CBMHGKFFHJE == 2)
			{
				CLCLFBAAMOM += Characters.fedData[Progress.fed].name;
			}
			else
			{
				CLCLFBAAMOM += Characters.c[Characters.star].name;
			}
			CLCLFBAAMOM += " after agreeing to a settlement.";
			if (Progress.show[Progress.date] == -2)
			{
				Progress.show[Progress.date] = 0;
			}
			character.newStat[6] += 1f;
			KNEMIPFNDHP(1, 100);
			BCIDFOBFPEH = 12;
		}
		if (FBFELKJFBKG == 807)
		{
			PKLAJJAGGAK = "Unfair Dismissal";
			CLCLFBAAMOM = character.name + " claims " + character.POOMHHMDABP("he") + " was unfairly dismissed from " + Characters.fedData[character.oldFed].name + "!";
			CLCLFBAAMOM += " The case will be heard in court at the nearest opportunity.";
			character.newStat[6] -= 1f;
			KNEMIPFNDHP(1, -100);
			BCIDFOBFPEH = 12;
		}
		if (FBFELKJFBKG == 808)
		{
			GOOKPABIPBC[2] = roster.booker;
			BDHHBIIKMLP[2] = 2;
			KNEMIPFNDHP(2, -100);
			PKLAJJAGGAK = "Sabotage";
			CLCLFBAAMOM = roster.name + " claim that " + character.name + " is no longer worth the contract " + character.POOMHHMDABP("he") + " was originally signed to!";
			CLCLFBAAMOM += " The case will be heard in court at the nearest opportunity.";
			character.newStat[1] -= 1f;
			character.newStat[6] -= 1f;
			KNEMIPFNDHP(1, -100);
			BCIDFOBFPEH = 12;
		}
		if (FBFELKJFBKG == 809)
		{
			PKLAJJAGGAK = "Sabotage";
			CLCLFBAAMOM = character.name + " claims " + character.POOMHHMDABP("his") + " career has been sabotaged at " + roster.name + "!";
			CLCLFBAAMOM += " The case will be heard in court at the nearest opportunity.";
			character.newStat[1] -= 1f;
			character.newStat[6] -= 1f;
			KNEMIPFNDHP(1, -100);
			BCIDFOBFPEH = 12;
		}
		if (FBFELKJFBKG == 819)
		{
			BDHHBIIKMLP[1] = 2;
			KNEMIPFNDHP(1, -100);
			GOOKPABIPBC[2] = MKEBAFANECN;
			BDHHBIIKMLP[2] = 2;
			KNEMIPFNDHP(2, -100);
			Character character3 = Characters.c[MKEBAFANECN];
			PKLAJJAGGAK = "Conspiracy Theory";
			CLCLFBAAMOM = character.name + " has been conspiring to have " + character3.name + " removed from " + roster.name + "!";
			CLCLFBAAMOM += " The case will be heard in court at the nearest opportunity.";
			character.newStat[6] -= 1f;
			BCIDFOBFPEH = 12;
		}
		if (FBFELKJFBKG == 999)
		{
			character.DHJJAFGEJML();
			PKLAJJAGGAK = "GAME OVER";
			if (character.fed == Characters.school)
			{
				BCIDFOBFPEH = 6;
			}
			if (character.injury != 0)
			{
				BCIDFOBFPEH = 8;
			}
			int num14 = character.ICBIMCKOOFL();
			if (character.fed > 0 || Progress.gimmick[Progress.date] == 6)
			{
				CLCLFBAAMOM = "After " + Progress.EIPNEGNCGLN(num14) + ", ";
				if (num14 < 10)
				{
					CLCLFBAAMOM = "After just " + num14 + " weeks, ";
				}
				CLCLFBAAMOM = CLCLFBAAMOM + character.name + " has retired from wrestling at the age of " + character.KKONGLJPBAG();
			}
			else
			{
				CLCLFBAAMOM = "After " + Progress.EIPNEGNCGLN(num14) + ", ";
				CLCLFBAAMOM = CLCLFBAAMOM + character.name + " has died at the age of " + character.KKONGLJPBAG();
				BCIDFOBFPEH = 9;
			}
			if (Progress.bank < 0)
			{
				CLCLFBAAMOM = CLCLFBAAMOM + " with debts of " + NAEEIFNFBBO.OHLEIAPHGOH("$", Mathf.Abs(Progress.bank)) + ".";
			}
			if (Progress.bank == 0)
			{
				CLCLFBAAMOM += " with no money.";
			}
			if (Progress.bank > 0 && Progress.bank < 10000)
			{
				CLCLFBAAMOM = CLCLFBAAMOM + " with meagre savings of " + NAEEIFNFBBO.OHLEIAPHGOH("$", Progress.bank) + ".";
			}
			if (Progress.bank >= 10000)
			{
				CLCLFBAAMOM = CLCLFBAAMOM + " with an estimated fortune of " + NAEEIFNFBBO.OHLEIAPHGOH("$", Progress.bank) + ".";
			}
			int num15 = Progress.CNIKHBAGKFC();
			int num16 = Progress.GOKKDENEBDD();
			int num17 = 0;
			int num18 = character.fed;
			for (int num19 = 1; num19 <= Characters.no_feds; num19++)
			{
				if (character.experience[num19] > 0)
				{
					num17++;
					num18 = num19;
				}
			}
			if (num17 > 1)
			{
				if (num16 == 0)
				{
					CLCLFBAAMOM = CLCLFBAAMOM + " " + character.POOMHHMDABP("He") + " worked for " + num17 + " different promotions without ever holding a title, winning ";
				}
				if (num16 == 1)
				{
					CLCLFBAAMOM = CLCLFBAAMOM + " " + character.POOMHHMDABP("He") + " only held 1 title across " + num17 + " different promotions, where " + character.POOMHHMDABP("he") + " won ";
				}
				if (num16 > 1)
				{
					CLCLFBAAMOM = CLCLFBAAMOM + " " + character.POOMHHMDABP("He") + " held " + num16 + " titles across " + num17 + " different promotions, where " + character.POOMHHMDABP("he") + " won ";
				}
				CLCLFBAAMOM = CLCLFBAAMOM + Progress.OGIFKLFHIAA().ToString("0") + "% of " + character.POOMHHMDABP("his") + " " + num15 + " matches.";
			}
			else
			{
				CLCLFBAAMOM = CLCLFBAAMOM + " " + character.POOMHHMDABP("He") + " only ever worked for " + Characters.fedData[num18].name + ",";
				CLCLFBAAMOM = CLCLFBAAMOM + " where " + character.POOMHHMDABP("he");
				if (num16 == 1)
				{
					CLCLFBAAMOM += " held a title and";
				}
				if (num16 > 1)
				{
					CLCLFBAAMOM = CLCLFBAAMOM + " held " + num16 + " titles and";
				}
				CLCLFBAAMOM = CLCLFBAAMOM + " won " + Progress.OGIFKLFHIAA().ToString("0") + "%";
				CLCLFBAAMOM = CLCLFBAAMOM + " of " + character.POOMHHMDABP("his") + " " + Progress.CNIKHBAGKFC() + " matches.";
			}
			if (character.fed > 0)
			{
				if (num15 == 0)
				{
					CLCLFBAAMOM = character.name + " has announced " + character.POOMHHMDABP("his") + " retirement from wrestling before " + character.POOMHHMDABP("he") + " even wrestled a single match?!";
					CLCLFBAAMOM = CLCLFBAAMOM + " This deluded fantasist will not be remembered for anything except the opportunity " + character.POOMHHMDABP("he") + " wasted.";
				}
				if (num15 == 1)
				{
					CLCLFBAAMOM = "After just one match, " + character.name + " has realized that a life in wrestling is not for " + character.POOMHHMDABP("him") + "!";
					CLCLFBAAMOM = CLCLFBAAMOM + " " + character.POOMHHMDABP("He") + " gave up at the first opportunity and will spend the rest of " + character.POOMHHMDABP("his") + " life dreaming of what might have been.";
				}
				if (num15 <= 1)
				{
					character.newStat[1] -= 1f;
					character.newStat[6] -= 1f;
				}
			}
			PFHOHKJMLLN = -1;
		}
		character.news = FBFELKJFBKG;
		for (int num20 = 1; num20 <= 2; num20++)
		{
			if (BDHHBIIKMLP[num20] == 0 && GOOKPABIPBC[num20] > 0)
			{
				character = Characters.c[GOOKPABIPBC[num20]];
				BDHHBIIKMLP[num20] = character.DKFABGIMCDB(character.role);
			}
		}
		if (BCIDFOBFPEH == 4 && character.fed == Characters.school)
		{
			BCIDFOBFPEH = 6;
		}
	}

	public void KNEMIPFNDHP(int KJELLNJFNGO, int FANNHINKABI = 0)
	{
		GJIMPDDOGID[KJELLNJFNGO] = NAEEIFNFBBO.PMEEFNOLAGF(-100, 100);
		if (FANNHINKABI > 0)
		{
			GJIMPDDOGID[KJELLNJFNGO] = NAEEIFNFBBO.PMEEFNOLAGF(25, 100);
		}
		if (FANNHINKABI < 0)
		{
			GJIMPDDOGID[KJELLNJFNGO] = -NAEEIFNFBBO.PMEEFNOLAGF(25, 100);
		}
		int num = NAEEIFNFBBO.OMOADEKHHHO(MBLIOKEDHHB.ABJFEMNCIMI);
		ABIKGGALIBJ[KJELLNJFNGO] = MBLIOKEDHHB.LHFJJPOPIAA[num].PFDGHMKKHOF;
		DNJKEIJPMGH[KJELLNJFNGO] = MBLIOKEDHHB.LHFJJPOPIAA[num].EJPKJOFMIAI[NAEEIFNFBBO.PMEEFNOLAGF(0, MBLIOKEDHHB.LHFJJPOPIAA[num].EJPKJOFMIAI.Length - 1)];
		if (GOOKPABIPBC[KJELLNJFNGO] <= 0)
		{
			return;
		}
		Character obj = Characters.c[GOOKPABIPBC[KJELLNJFNGO]];
		if (obj.heel > 0)
		{
			GJIMPDDOGID[KJELLNJFNGO] = Mathf.Lerp(GJIMPDDOGID[KJELLNJFNGO], -100f, 0.25f);
		}
		else
		{
			GJIMPDDOGID[KJELLNJFNGO] = Mathf.Lerp(GJIMPDDOGID[KJELLNJFNGO], 100f, 0.25f);
		}
		if (NAEEIFNFBBO.PMEEFNOLAGF(0, 3) == 0)
		{
			ABIKGGALIBJ[KJELLNJFNGO] = 3;
			DNJKEIJPMGH[KJELLNJFNGO] = NAEEIFNFBBO.PMEEFNOLAGF(12, 28);
		}
		if (obj.gender > 0 && NAEEIFNFBBO.PMEEFNOLAGF(0, 1) == 0)
		{
			ABIKGGALIBJ[KJELLNJFNGO] = 0;
			DNJKEIJPMGH[KJELLNJFNGO] = NAEEIFNFBBO.PMEEFNOLAGF(82, 83);
		}
		if (obj.injury != 0)
		{
			ABIKGGALIBJ[KJELLNJFNGO] = 4;
			DNJKEIJPMGH[KJELLNJFNGO] = NAEEIFNFBBO.PMEEFNOLAGF(1, 6);
			int num2 = NAEEIFNFBBO.PMEEFNOLAGF(-5, 5);
			if (num2 == 1)
			{
				ABIKGGALIBJ[KJELLNJFNGO] = 4;
				DNJKEIJPMGH[KJELLNJFNGO] = NAEEIFNFBBO.PMEEFNOLAGF(13, 14);
			}
			if (num2 == 2)
			{
				ABIKGGALIBJ[KJELLNJFNGO] = 4;
				DNJKEIJPMGH[KJELLNJFNGO] = 20f;
			}
			if (num2 == 3)
			{
				ABIKGGALIBJ[KJELLNJFNGO] = 4;
				DNJKEIJPMGH[KJELLNJFNGO] = NAEEIFNFBBO.CFPJBJFFJFH(22, 27);
			}
			if (num2 == 4)
			{
				ABIKGGALIBJ[KJELLNJFNGO] = 4;
				DNJKEIJPMGH[KJELLNJFNGO] = NAEEIFNFBBO.CFPJBJFFJFH(29, 31);
			}
			if (num2 == 5)
			{
				ABIKGGALIBJ[KJELLNJFNGO] = 4;
				DNJKEIJPMGH[KJELLNJFNGO] = NAEEIFNFBBO.CFPJBJFFJFH(33, 34);
			}
			if (GJIMPDDOGID[KJELLNJFNGO] >= 0f)
			{
				GJIMPDDOGID[KJELLNJFNGO] = NAEEIFNFBBO.PMEEFNOLAGF(-100, 0);
			}
		}
	}
}

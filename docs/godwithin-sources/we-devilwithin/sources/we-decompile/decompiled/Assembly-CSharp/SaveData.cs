using System;
using UnityEngine;

[Serializable]
public class SaveData
{
	public Character[] savedChars;

	public Roster[] savedFeds;

	public Character[] backupChars;

	public Roster[] backupFeds;

	public int wrestler;

	public int booker;

	public int progress;

	public int minutes;

	public int hours;

	public int callTime;

	public int date;

	public int year;

	public int years;

	public int resetRequest;

	public int mission;

	public int missionClient;

	public int missionTarget;

	public int missionDeadline;

	public int bookingMission;

	public int bookingMissionClient;

	public int bookingMissionTarget;

	public int bookingMissionDeadline;

	public int bestAttendance;

	public int worstAttendance;

	public int bestEverAttendance;

	public int bestRating = 3000;

	public int worstRating = 3000;

	public int bank;

	public int bankMilestone;

	public int fedBankMilestone;

	public int[] matches = new int[11];

	public int[] wins = new int[11];

	public int[,] titles = new int[11, 5];

	public int[,] trophies = new int[11, 6];

	public int[] charUnlock = new int[Characters.no_chars + 1];

	public int[] fedUnlock = new int[11];

	public int[] show = new int[49];

	public int[] opponent = new int[49];

	public int[] match = new int[49];

	public int[] matchSize = new int[49];

	public int[] gimmick = new int[49];

	public int[] promo = new int[49];

	public int[] promoVariable = new int[49];

	public int[] result = new int[49];

	public int[] territory = new int[49];

	public int[] attendance = new int[49];

	public int[] rating = new int[49];

	public int arenaVenue;

	public int arenaFog;

	public int arenaBarriers;

	public int arenaCage;

	public float ringSize;

	public int ringShape;

	public int ringRopes;

	public int ringCanvas;

	public int ringApron;

	public int ringPosts;

	public int ringPads;

	public int ringMat;

	public float[] ringColourR = new float[6];

	public float[] ringColourG = new float[6];

	public float[] ringColourB = new float[6];

	public int optMaiDan;

	public float optVersion;

	public int optLevel;

	public int optLength;

	public int optRoam;

	public int optTagControl;

	public int optSizeDifference;

	public int optEntrances;

	public int optExit;

	public int optMap;

	public int optPopulation;

	public int optReferees;

	public int optManagers;

	public int optAnnouncers;

	public int optIntruders;

	public int optInherit;

	public int optMeters;

	public int optRatings;

	public int optFX;

	public int optGore;

	public int optPhotos;

	public int optPrompts;

	public float buttonScale;

	public float buttonAlpha;

	public float musicVol;

	public float soundVol;

	public int camType;

	public int camScope;

	public int camDistracted = 1;

	public int camRoamType;

	public int camRoamScope;

	public float camZoom;

	public float camHeight;

	public float optFrameRate;

	public float camSaturation;

	public float optOutline = 1f;

	public int optResolution;

	public int optLight;

	public int optShadows;

	public int optSigns;

	public int optExpressions;

	public float charsVersion;

	public int incident;

	public int[] bookingShow = new int[49];

	public int[] bookingOpponent = new int[49];

	public int[] bookingResult = new int[49];

	public int[] bookingPromo = new int[49];

	public int[] bookingPromoVariable = new int[49];

	public int[] profit = new int[49];

	public Card[] card = new Card[49];

	public int optLabels;

	public int optAging;

	public int[] atlasOwner = new int[47];

	public int[] atlasOldOwner = new int[47];

	public int[] atlasFans = new int[47];

	public int[] atlasLike = new int[47];

	public int[] atlasDislike = new int[47];

	public int atlasLaunch;

	public int[] hiChar = new int[11];

	public string[] hiName = new string[11];

	public int[] hiFed = new int[11];

	public int[] hiWeeks = new int[11];

	public float[] hiWins = new float[11];

	public int[] hiTitles = new int[11];

	public int[] hiWealth = new int[11];

	public int[] hiFriends = new int[11];

	public float[] hiStats = new float[11];

	public float stockVersion;

	public Stock[] stockFurniture;

	public Stock[] stockWeapons;

	public int weather;

	public float floodLevel;

	public float floodTarget;

	public int[] padType = new int[5];

	public string[] padName = new string[5];

	public int backButton = 3;

	public int optDPad;

	public string calibrated;

	public int[] calibInputType = new int[21];

	public int[] calibInputID = new int[21];

	public int controllersDisconnected;

	public void FCMMKIBFKHK()
	{
		NAEEIFNFBBO.EBAOEELKOPG = optVersion;
		if (optVersion >= 1f && optVersion < NAEEIFNFBBO.KJBJNGEKOGB)
		{
			Debug.Log((object)("Upgrading version from v" + optVersion + " to v" + NAEEIFNFBBO.KJBJNGEKOGB));
			if (Characters.wrestler > 0)
			{
				NAEEIFNFBBO.CBMHGKFFHJE = 1;
				NEGAFEHECNL.PCMJIACMFFN(1798);
				NEGAFEHECNL.PCMJIACMFFN(1799);
			}
			if (NAEEIFNFBBO.KJBJNGEKOGB == 1.02f)
			{
				for (int i = 1; i <= Characters.no_chars; i++)
				{
					Characters.c[i].moveFront[16] = GLPGLJAJJOP.DPACJDJFLKM.savedChars[i].moveFront[16];
				}
				GLPGLJAJJOP.CIANHEGIANJ = 1;
			}
			if (optVersion < 1.04f && NAEEIFNFBBO.KJBJNGEKOGB >= 1.04f)
			{
				NAEEIFNFBBO.JMIEFJJPFPE = 2;
				NAEEIFNFBBO.GJPKGEMOMFB = 1;
				NAEEIFNFBBO.GNCLMNEDIPL = 2;
				NAEEIFNFBBO.EHCHMPAKDLD = 3;
				GLPGLJAJJOP.CIANHEGIANJ = 1;
			}
			if (optVersion < 1.07f && NAEEIFNFBBO.KJBJNGEKOGB >= 1.07f)
			{
				Progress.LIBJPJALKCB(Characters.wrestler);
				GLPGLJAJJOP.CIANHEGIANJ = 1;
			}
			if (optVersion < 1.09f && NAEEIFNFBBO.KJBJNGEKOGB >= 1.09f && Progress.promo[Progress.date] == 1115)
			{
				Progress.promo[Progress.date] = 1015;
			}
			if (optVersion < 1.12f && NAEEIFNFBBO.KJBJNGEKOGB >= 1.12f && Characters.c[5].height < 1f)
			{
				Characters.c[5].height = 1f;
			}
			if (optVersion < 1.13f && NAEEIFNFBBO.KJBJNGEKOGB >= 1.13f)
			{
				for (int j = 1; j <= Characters.no_chars; j++)
				{
					Characters.c[j].pyro = GLPGLJAJJOP.DPACJDJFLKM.savedChars[j].pyro;
				}
			}
			if (optVersion < 1.25f && NAEEIFNFBBO.KJBJNGEKOGB >= 1.25f)
			{
				Atlas.like[10] = 31;
				Atlas.like[16] = 31;
				Atlas.dislike[24] = 31;
				Atlas.like[32] = 32;
				Atlas.dislike[32] = 7;
				Atlas.dislike[39] = 32;
			}
			if (optVersion < 1.26f && NAEEIFNFBBO.KJBJNGEKOGB >= 1.26f)
			{
				NAEEIFNFBBO.LHHDNDLPIKH = 1;
				for (int k = 1; k <= Characters.no_chars; k++)
				{
					Characters.c[k].home = GLPGLJAJJOP.DPACJDJFLKM.savedChars[k].home;
				}
				GLPGLJAJJOP.CIANHEGIANJ = 1;
			}
			if (optVersion < 1.3f && NAEEIFNFBBO.KJBJNGEKOGB >= 1.3f)
			{
				NAEEIFNFBBO.PLCMIONCNKP = 1;
			}
			if (optVersion < 1.32f && NAEEIFNFBBO.KJBJNGEKOGB >= 1.32f && Characters.c[339].fed == 0 && Characters.fedData[10].size < Characters.fedLimit && Progress.charUnlock[339] == 0)
			{
				Characters.c[339] = Characters.OPOLKPFEHOM(GLPGLJAJJOP.DPACJDJFLKM.savedChars[339]);
				Characters.c[339].fed = 0;
				Characters.c[339].HOIEFGAPONH(10);
				GLPGLJAJJOP.CIANHEGIANJ = 1;
			}
			if (optVersion < 1.38f && NAEEIFNFBBO.KJBJNGEKOGB >= 1.38f)
			{
				for (int l = 1; l <= Characters.no_chars; l++)
				{
					Characters.c[l].spirit = 50f;
				}
				GLPGLJAJJOP.CIANHEGIANJ = 1;
			}
			if (optVersion < 1.41f && NAEEIFNFBBO.KJBJNGEKOGB >= 1.41f)
			{
				for (int m = 1; m <= Characters.no_chars; m++)
				{
					Characters.c[m].promo = 0;
				}
				NAEEIFNFBBO.JMIEFJJPFPE = 3;
				GLPGLJAJJOP.CIANHEGIANJ = 1;
			}
			if (optVersion < 1.42f && NAEEIFNFBBO.KJBJNGEKOGB >= 1.42f && Characters.wrestler > 0)
			{
				Characters.c[58].promo = 1745;
				Characters.c[58].promoVariable = Characters.c[Characters.wrestler].moveFront[0];
				GLPGLJAJJOP.CIANHEGIANJ = 1;
			}
			if (optVersion < 1.61f && NAEEIFNFBBO.KJBJNGEKOGB >= 1.61f)
			{
				for (int n = 1; n <= Characters.no_chars; n++)
				{
					for (int num = 1; num <= 3; num++)
					{
						Character character = Characters.c[n];
						if (character.costume[num].JOBBMFONMFA(2) >= 2 && character.costume[num].texture[23] > 0)
						{
							character.costume[num].texture[23] = 0;
						}
						if (backupChars != null && n < backupChars.Length && backupChars[n].costume[num].JOBBMFONMFA(2) >= 2 && backupChars[n].costume[num].texture[23] > 0)
						{
							backupChars[n].costume[num].texture[23] = 0;
						}
					}
				}
			}
			if (NAEEIFNFBBO.KJBJNGEKOGB >= 1.65f && optVersion < 1.65f)
			{
				Character character2 = Characters.c[11];
				for (int num2 = 1; num2 <= 3; num2++)
				{
					if (character2.costume[num2].shape[31] == 8)
					{
						character2.costume[num2].r[31] = 0.85f;
						character2.costume[num2].g[31] = 0.1f;
						character2.costume[num2].b[31] = 0.1f;
					}
				}
				if (Characters.wrestler > 0)
				{
					Progress.gimmick[Progress.date] = 75;
					Progress.match[Progress.date] = 8;
				}
			}
			if (NAEEIFNFBBO.KJBJNGEKOGB >= 1.67f && optVersion < 1.67f && NAEEIFNFBBO.KOJHOLFFKFG > 0 && NAEEIFNFBBO.AMAMBNMABPE == 4)
			{
				NAEEIFNFBBO.AMAMBNMABPE = 5;
			}
			if (NAEEIFNFBBO.KJBJNGEKOGB >= 1.7f && optVersion < 1.7f)
			{
				for (int num3 = 1; num3 <= Characters.no_chars; num3++)
				{
					for (int num4 = 1; num4 <= 3; num4++)
					{
						Characters.c[num3].costume[num4].FDNLLCIIDME();
					}
				}
				NAEEIFNFBBO.LFIGGMFBHFB = 1;
				GLPGLJAJJOP.CIANHEGIANJ = 1;
			}
			if (NAEEIFNFBBO.KJBJNGEKOGB >= 1.71f && optVersion < 1.71f)
			{
				for (int num5 = 1; num5 <= Characters.no_chars; num5++)
				{
					Characters.c[num5].tauntHandshake = GLPGLJAJJOP.DPACJDJFLKM.savedChars[num5].tauntHandshake;
				}
				GLPGLJAJJOP.CIANHEGIANJ = 1;
			}
			if (NAEEIFNFBBO.KJBJNGEKOGB >= 1.73f && optVersion < 1.73f)
			{
				for (int num6 = 1; num6 <= Characters.no_chars; num6++)
				{
					Characters.c[num6].costumeChange = GLPGLJAJJOP.DPACJDJFLKM.savedChars[num6].costumeChange;
				}
				BLNKDHIGFAN.FNMBKNJGKFD = 1;
				GLPGLJAJJOP.CIANHEGIANJ = 1;
			}
			if ((NAEEIFNFBBO.KJBJNGEKOGB >= 1.75f && optVersion < 1.75f) || (NAEEIFNFBBO.GAABAPFHBPM >= 3 && NAEEIFNFBBO.KJBJNGEKOGB >= 1.76f && optVersion < 1.76f))
			{
				NAEEIFNFBBO.NPMAKKNEPAJ = 1f;
				GLPGLJAJJOP.CIANHEGIANJ = 1;
			}
			if (NAEEIFNFBBO.KJBJNGEKOGB >= 1.76f && optVersion < 1.76f)
			{
				NAEEIFNFBBO.CNHOLDDBMLG = 1;
				GLPGLJAJJOP.CIANHEGIANJ = 1;
			}
		}
		optVersion = NAEEIFNFBBO.KJBJNGEKOGB;
	}

	public void AAEHGICDEAE(int FIHDANPPMGC = 0)
	{
		Debug.Log((object)("Saving rosters with backup" + FIHDANPPMGC));
		if (FIHDANPPMGC > 0)
		{
			backupChars = new Character[Characters.no_chars + 1];
			for (int i = 1; i <= Characters.no_chars; i++)
			{
				backupChars[i] = Characters.OPOLKPFEHOM(Characters.c[i]);
			}
			backupFeds = new Roster[Characters.no_feds + 1];
			for (int j = 0; j <= Characters.no_feds; j++)
			{
				backupFeds[j] = Characters.OPOLKPFEHOM(Characters.fedData[j]);
			}
		}
		else
		{
			savedChars = new Character[Characters.no_chars + 1];
			for (int k = 1; k <= Characters.no_chars; k++)
			{
				savedChars[k] = Characters.OPOLKPFEHOM(Characters.c[k]);
			}
			savedFeds = new Roster[Characters.no_feds + 1];
			for (int l = 0; l <= Characters.no_feds; l++)
			{
				savedFeds[l] = Characters.OPOLKPFEHOM(Characters.fedData[l]);
			}
		}
		charsVersion = Characters.currentVersion;
	}

	public void PEDMCEBEOCE(int IPBOLLAFINB = 1)
	{
		Debug.Log((object)("Restoring progress with loadMode=" + IPBOLLAFINB));
		Characters.wrestler = wrestler;
		Characters.booker = booker;
		if (IPBOLLAFINB == 1 && Characters.booker > 0 && Characters.wrestler == 0)
		{
			IPBOLLAFINB = 2;
			Debug.Log((object)"Loading booking progress if no wrestler");
		}
		Progress.progress = progress;
		Progress.callTime = callTime;
		Progress.minutes = minutes;
		Progress.hours = hours;
		if (Progress.callTime == 0)
		{
			Progress.callTime = NAEEIFNFBBO.PMEEFNOLAGF(18, 22);
			Progress.hours = Progress.callTime - 4;
			Progress.minutes = 0;
		}
		Progress.date = date;
		Progress.year = year;
		if (year != 0)
		{
			NAEEIFNFBBO.FOJJELIEGBM = year;
		}
		Progress.years = years;
		Progress.resetRequest = resetRequest;
		if (IPBOLLAFINB == 2)
		{
			Progress.bankMilestone = fedBankMilestone;
		}
		else
		{
			Progress.bank = bank;
			Progress.showBank = bank;
			Progress.bankMilestone = bankMilestone;
		}
		if (IPBOLLAFINB == 2)
		{
			Progress.mission = bookingMission;
			Progress.missionClient = bookingMissionClient;
			Progress.missionTarget = bookingMissionTarget;
			Progress.missionDeadline = bookingMissionDeadline;
		}
		else
		{
			Progress.mission = mission;
			Progress.missionClient = missionClient;
			Progress.missionTarget = missionTarget;
			Progress.missionDeadline = missionDeadline;
		}
		for (int i = 0; i <= Characters.no_feds; i++)
		{
			Progress.matches[i] = matches[i];
			Progress.wins[i] = wins[i];
			for (int j = 1; j <= 4; j++)
			{
				Progress.titles[i, j] = titles[i, j];
			}
			if (trophies != null)
			{
				for (int k = 0; k <= 5; k++)
				{
					Progress.trophies[i, k] = trophies[i, k];
				}
			}
		}
		if (trophies == null)
		{
			trophies = new int[11, 6];
		}
		int num = 0;
		for (int l = 1; l <= Characters.no_chars; l++)
		{
			Progress.charUnlock[l] = charUnlock[l];
			if (Progress.charUnlock[l] == 0)
			{
				num++;
			}
		}
		if (num > Characters.no_chars / 4)
		{
			for (int m = 1; m <= Characters.no_chars; m++)
			{
				if (Progress.charUnlock[m] == 0 && NAEEIFNFBBO.PMEEFNOLAGF(0, 1) == 0)
				{
					Progress.charUnlock[m] = 1;
				}
			}
		}
		if (IPBOLLAFINB == 2)
		{
			Progress.bestRating = bestRating;
			Progress.worstRating = worstRating;
			if (Progress.bestRating + Progress.worstRating == 0)
			{
				Progress.bestRating = 3000;
				Progress.worstRating = 3000;
			}
		}
		if (bookingShow == null)
		{
			bookingShow = new int[49];
		}
		if (bookingOpponent == null)
		{
			bookingOpponent = new int[49];
		}
		if (bookingPromo == null)
		{
			bookingPromo = new int[49];
		}
		if (bookingPromoVariable == null)
		{
			bookingPromoVariable = new int[49];
		}
		if (bookingResult == null)
		{
			bookingResult = new int[49];
		}
		if (profit == null)
		{
			profit = new int[49];
		}
		if (card == null)
		{
			card = new Card[49];
		}
		for (int n = 1; n <= 48; n++)
		{
			if (IPBOLLAFINB == 1)
			{
				Progress.show[n] = show[n];
				Progress.opponent[n] = opponent[n];
				Progress.match[n] = match[n];
				Progress.matchSize[n] = matchSize[n];
				Progress.gimmick[n] = gimmick[n];
				Progress.promo[n] = promo[n];
				Progress.promoVariable[n] = promoVariable[n];
				Progress.result[n] = result[n];
				if (n > Progress.date && Progress.result[n] != 0)
				{
					Progress.resetRequest = IPBOLLAFINB;
				}
			}
			if (IPBOLLAFINB != 2)
			{
				continue;
			}
			Progress.show[n] = bookingShow[n];
			Progress.territory[n] = territory[n];
			Progress.attendance[n] = attendance[n];
			Progress.rating[n] = rating[n];
			Progress.profit[n] = profit[n];
			Progress.card[n] = card[n];
			Progress.opponent[n] = bookingOpponent[n];
			Progress.promo[n] = bookingPromo[n];
			Progress.promoVariable[n] = bookingPromoVariable[n];
			Progress.result[n] = bookingResult[n];
			if (n > Progress.date && Progress.rating[n] > 0)
			{
				Progress.resetRequest = IPBOLLAFINB;
			}
			if (card[n] == null)
			{
				continue;
			}
			for (int num2 = 1; num2 <= card[n].size; num2++)
			{
				if (card[n].segment[num2].time != 0)
				{
					if (card[n].segment[num2].rating > Progress.bestRating)
					{
						Progress.bestRating = card[n].segment[num2].rating;
					}
					if (card[n].segment[num2].rating < Progress.worstRating)
					{
						Progress.worstRating = card[n].segment[num2].rating;
					}
				}
			}
		}
		if (IPBOLLAFINB == 2)
		{
			if (atlasOwner == null)
			{
				atlasOwner = new int[47];
			}
			if (atlasOldOwner == null)
			{
				atlasOldOwner = new int[47];
			}
			if (atlasFans == null)
			{
				atlasFans = new int[47];
			}
			if (atlasLike == null)
			{
				atlasLike = new int[47];
			}
			if (atlasDislike == null)
			{
				atlasDislike = new int[47];
			}
			for (int num3 = 1; num3 <= Atlas.no_territories; num3++)
			{
				if (atlasOwner[num3] > 0)
				{
					Atlas.owner[num3] = atlasOwner[num3];
					Atlas.oldOwner[num3] = atlasOldOwner[num3];
					Atlas.fans[num3] = atlasFans[num3];
					Atlas.like[num3] = atlasLike[num3];
					Atlas.dislike[num3] = atlasDislike[num3];
				}
			}
			Atlas.launchFoc = atlasLaunch;
			Progress.bestAttendance = bestAttendance;
			Progress.worstAttendance = worstAttendance;
			Progress.bestEverAttendance = bestEverAttendance;
		}
		if (IPBOLLAFINB == 2)
		{
			Progress.arenaVenue = arenaVenue;
			Progress.arenaBarriers = arenaBarriers;
			Progress.arenaCage = arenaCage;
			Progress.ringSize = ringSize;
			Progress.ringShape = ringShape;
			Progress.ringRopes = ringRopes;
			Progress.ringCanvas = ringCanvas;
			Progress.ringApron = ringApron;
			Progress.ringPosts = ringPosts;
			Progress.ringPads = ringPads;
			Progress.ringMat = ringMat;
			Progress.ringColourR = ringColourR;
			Progress.ringColourG = ringColourG;
			Progress.ringColourB = ringColourB;
			Progress.incident = incident;
			Progress.arenaFog = arenaFog;
			World.fog = Progress.arenaFog;
		}
		else if (Characters.wrestler > 0)
		{
			Debug.Log((object)("Restoring star wrestler as " + Characters.wrestler));
			NAEEIFNFBBO.CBMHGKFFHJE = 1;
			Progress.fed = Characters.c[Characters.wrestler].fed;
			World.NIKGKKEJCFL(0, Progress.date);
		}
		NAEEIFNFBBO.EALPMJIAPLA = optLevel;
		NAEEIFNFBBO.LPNCPCPAIAF = optLength;
		NAEEIFNFBBO.IBKBAHJCIBB = optTagControl;
		NAEEIFNFBBO.AOANDECDAMC = optSizeDifference;
		NAEEIFNFBBO.PPOOFMKBBEB = optEntrances;
		NAEEIFNFBBO.CEABDLGGFHP = optExit;
		NAEEIFNFBBO.CNHOLDDBMLG = optMap;
		NAEEIFNFBBO.ILLMCDIFFON = optPopulation;
		NAEEIFNFBBO.BNCCMMLOIML = optReferees;
		NAEEIFNFBBO.CCHJELGOHLG = optManagers;
		NAEEIFNFBBO.EHHNKPOAAFP = optAnnouncers;
		NAEEIFNFBBO.AGEJNDBOGKF = optIntruders;
		NAEEIFNFBBO.GGKDOJFJLDA = optInherit;
		NAEEIFNFBBO.HJDAFAKMJAP = optMeters;
		NAEEIFNFBBO.CGOHLKMAFOB = optRatings;
		NAEEIFNFBBO.ECGKBJEKPPJ = optFX;
		NAEEIFNFBBO.AMAMBNMABPE = optGore;
		NAEEIFNFBBO.FBIOCJBMOPD = optPhotos;
		NAEEIFNFBBO.JAGLANAHLMB = optPrompts;
		NAEEIFNFBBO.NPMAKKNEPAJ = optOutline;
		if (buttonScale > 0f)
		{
			HKJOAJOKOIJ.NFHOMHPHMBP = buttonScale;
		}
		if (buttonAlpha > 0f)
		{
			HKJOAJOKOIJ.DMJOPKOIJHL = buttonAlpha;
		}
		CHLPMKEGJBJ.FGFOLDGNLND = musicVol;
		CHLPMKEGJBJ.LPEEMOBBPDE = soundVol;
		if ((Object)(object)CHLPMKEGJBJ.OGCBMJIIKPP != (Object)null)
		{
			CHLPMKEGJBJ.OGCBMJIIKPP.volume = CHLPMKEGJBJ.FGFOLDGNLND * CHLPMKEGJBJ.LPEEMOBBPDE;
		}
		BLNKDHIGFAN.BKMPKCDDMLF = camType;
		BLNKDHIGFAN.CJJEGOLMCMF = camScope;
		if (camRoamType > 0)
		{
			BLNKDHIGFAN.BEMIDHDBAPB = camRoamType;
		}
		BLNKDHIGFAN.MLEFLJDMHJL = camRoamScope;
		BLNKDHIGFAN.FNMBKNJGKFD = camDistracted;
		BLNKDHIGFAN.JHGPIHNAADD = camZoom;
		BLNKDHIGFAN.AMMOCBAOABP = camHeight;
		if (optFrameRate >= 1f)
		{
			NAEEIFNFBBO.NAIJHIHKJOP = optFrameRate;
		}
		BLNKDHIGFAN.HJOKIDPBKJL = camSaturation;
		NAEEIFNFBBO.GJPKGEMOMFB = optShadows;
		NAEEIFNFBBO.LHHDNDLPIKH = optLabels;
		NAEEIFNFBBO.PLCMIONCNKP = optAging;
		if (NAEEIFNFBBO.GAABAPFHBPM == 10 && HKJOAJOKOIJ.NAADDLFFIHG[0].BPJFLJPKKJK == 10)
		{
			NAEEIFNFBBO.FOMDEHCHDEA = optResolution;
			if (NAEEIFNFBBO.FOMDEHCHDEA == 1)
			{
				Screen.SetResolution(1920, 1080, true);
				NJBJIIIACEP.BOLKAGBPGAG = NJBJIIIACEP.KLDJKHPCDHM;
			}
		}
		Debug.Log((object)("Calibrated device = " + calibrated));
		if (NAEEIFNFBBO.GAABAPFHBPM < 10 && HKJOAJOKOIJ.NGCNKGDDKGF > 0)
		{
			for (int num4 = 1; num4 <= HKJOAJOKOIJ.NGCNKGDDKGF; num4++)
			{
				if (HKJOAJOKOIJ.NAADDLFFIHG[num4].AHBNKMMMGFI > 0 && calibrated == "Calibrated " + HKJOAJOKOIJ.NAADDLFFIHG[num4].CMECDGMCMLC)
				{
					Debug.Log((object)("Restoring calibration for '" + calibrated + "' at port" + num4));
					HKJOAJOKOIJ.GADIFHCKGON = calibrated;
					for (int num5 = 1; num5 <= 20; num5++)
					{
						HKJOAJOKOIJ.NAADDLFFIHG[num4].GLNKHGMAAJJ[num5] = calibInputType[num5];
						HKJOAJOKOIJ.NAADDLFFIHG[num4].AONLBFHIEEI[num5] = calibInputID[num5];
					}
					HKJOAJOKOIJ.GLLPCHHBEJH(num4);
					break;
				}
			}
			if (padName == null)
			{
				padName = new string[5];
			}
			if (padType == null)
			{
				padType = new int[5];
			}
			for (int num6 = 1; num6 <= HKJOAJOKOIJ.NGCNKGDDKGF; num6++)
			{
				if (padType[num6] >= 3 && padType[num6] <= 9 && padType[num6] != HKJOAJOKOIJ.APPLGAOCIOP && HKJOAJOKOIJ.NAADDLFFIHG[num6].AHBNKMMMGFI > 0 && HKJOAJOKOIJ.NAADDLFFIHG[num6].CMECDGMCMLC == padName[num6])
				{
					HKJOAJOKOIJ.NAADDLFFIHG[num6].BPJFLJPKKJK = padType[num6];
					Debug.Log((object)("Restoring port " + num6 + " as type=" + HKJOAJOKOIJ.NAADDLFFIHG[num6].BPJFLJPKKJK + " (" + padName[num6] + ")"));
				}
			}
			if (backButton >= 2 && backButton <= 3)
			{
				HKJOAJOKOIJ.OKJGPLCBHEO = backButton;
			}
			NAEEIFNFBBO.JPNIIADMEIE = optDPad;
		}
		if (NAEEIFNFBBO.GAABAPFHBPM < 10)
		{
			HKJOAJOKOIJ.OLJFIDHJALH = controllersDisconnected;
		}
		for (int num7 = 1; num7 <= 10; num7++)
		{
			Progress.hiChar[num7] = hiChar[num7];
			Progress.hiName[num7] = hiName[num7];
			Progress.hiFed[num7] = hiFed[num7];
			Progress.hiWeeks[num7] = hiWeeks[num7];
			Progress.hiWins[num7] = hiWins[num7];
			Progress.hiTitles[num7] = hiTitles[num7];
			Progress.hiWealth[num7] = hiWealth[num7];
			Progress.hiStats[num7] = hiStats[num7];
			Progress.hiFriends[num7] = hiFriends[num7];
		}
		if (IPBOLLAFINB == 1 && NAEEIFNFBBO.EPNLHPHFEOB >= 0 && NAEEIFNFBBO.GAABAPFHBPM > 0)
		{
			if (HAPFAOIMGOL.IGAKAIPCCKM > 0f && stockVersion == HAPFAOIMGOL.IGAKAIPCCKM)
			{
				if (stockFurniture != null)
				{
					HAPFAOIMGOL.LOHDDEFHOIF = stockFurniture;
				}
				if (stockWeapons != null)
				{
					JFLEBEBCGFA.LOHDDEFHOIF = stockWeapons;
					Debug.Log((object)("Restoring stock from v" + stockVersion));
				}
			}
			else
			{
				Debug.Log((object)("Resetting stock from v" + stockVersion + " to v" + HAPFAOIMGOL.IGAKAIPCCKM));
			}
		}
		World.weather = weather;
		World.floodLevel = floodLevel;
		World.floodTarget = 0f;
		FCMMKIBFKHK();
		GLPGLJAJJOP.CCCPBPCNCDE = IPBOLLAFINB;
	}

	public void CGPDKPBPKMP()
	{
		if (NAEEIFNFBBO.GAABAPFHBPM >= 2 && NAEEIFNFBBO.GAABAPFHBPM <= 3)
		{
			if (NAEEIFNFBBO.KOJHOLFFKFG > 0)
			{
				NAEEIFNFBBO.KOJHOLFFKFG = 0;
			}
			else
			{
				NAEEIFNFBBO.KOJHOLFFKFG = optMaiDan;
			}
		}
	}

	public void CDLIDDFKFEL(int FIHDANPPMGC = 0)
	{
		Debug.Log((object)("Loading rosters with backup" + FIHDANPPMGC));
		if (FIHDANPPMGC > 0)
		{
			if (backupChars != null)
			{
				for (int i = 1; i <= Characters.no_chars; i++)
				{
					if (i < backupChars.Length && backupChars[i] != null)
					{
						Characters.c[i] = Characters.OPOLKPFEHOM(backupChars[i]);
					}
				}
				for (int j = 0; j <= Characters.no_feds; j++)
				{
					if (j < backupFeds.Length && backupFeds[j] != null)
					{
						Characters.fedData[j] = Characters.OPOLKPFEHOM(backupFeds[j]);
					}
				}
			}
			else
			{
				Debug.Log((object)"No backup data!");
			}
		}
		else if (savedChars != null)
		{
			for (int k = 1; k <= Characters.no_chars; k++)
			{
				if (k < savedChars.Length && savedChars[k] != null)
				{
					Characters.c[k] = Characters.OPOLKPFEHOM(savedChars[k]);
				}
			}
			for (int l = 0; l <= Characters.no_feds; l++)
			{
				if (l < savedFeds.Length && savedFeds[l] != null)
				{
					Characters.fedData[l] = Characters.OPOLKPFEHOM(savedFeds[l]);
				}
			}
		}
		Characters.c[0] = new Character();
		Characters.c[0].PNNCNPKGGGD(0);
		for (int m = 0; m <= Characters.no_chars; m++)
		{
			Characters.c[m].JFNEBOIEIFE();
		}
		Characters.CPOIANBPKOO();
		Characters.topFed = LIPNHOMGGHF.JJKLBHGFJNF[1];
		Characters.bottomFed = LIPNHOMGGHF.JJKLBHGFJNF[8];
		Characters.currentVersion = charsVersion;
		for (int n = 0; n <= Characters.no_feds; n++)
		{
			for (int num = 1; num <= Characters.fedData[n].size; num++)
			{
				if (Characters.fedData[n].roster[num] <= Characters.no_chars)
				{
					Character character = Characters.c[Characters.fedData[n].roster[num]];
					if (character.fed != n)
					{
						Debug.Log((object)(character.name + " found on roster " + n + " instead of " + character.fed));
						Characters.fedData[n].BIDMDHABIGJ(character.id);
					}
					continue;
				}
				Debug.Log((object)(Characters.fedData[n].roster[num] + ". BEYOND NO_CHARS=" + Characters.no_chars));
				for (int num2 = 0; num2 <= 5; num2++)
				{
					if (Characters.fedData[n].roster[num] == Characters.fedData[n].champ[num2, 1])
					{
						Debug.Log((object)("Removing char" + Characters.fedData[n].roster[num] + " as champion" + num2));
						Characters.fedData[n].EGIGCIPNDCJ(num2, Characters.fedData[n].NCNHMBFKKPK(num2));
					}
				}
				Characters.fedData[n].BIDMDHABIGJ(Characters.fedData[n].roster[num]);
			}
		}
	}

	public void PLCEMOKLLCP(int NAOMGHCFPKK = 1)
	{
		Debug.Log((object)("Saving progress with saveMode=" + NAOMGHCFPKK));
		wrestler = Characters.wrestler;
		booker = Characters.booker;
		progress = Progress.progress;
		callTime = Progress.callTime;
		minutes = Progress.minutes;
		hours = Progress.hours;
		date = Progress.date;
		year = Progress.year;
		years = Progress.years;
		resetRequest = Progress.resetRequest;
		if (NAOMGHCFPKK == 2)
		{
			fedBankMilestone = Progress.bankMilestone;
		}
		else
		{
			bank = Progress.bank;
			bankMilestone = Progress.bankMilestone;
		}
		if (NAOMGHCFPKK == 2)
		{
			bookingMission = Progress.mission;
			bookingMissionClient = Progress.missionClient;
			bookingMissionTarget = Progress.missionTarget;
			bookingMissionDeadline = Progress.missionDeadline;
		}
		else
		{
			mission = Progress.mission;
			missionClient = Progress.missionClient;
			missionTarget = Progress.missionTarget;
			missionDeadline = Progress.missionDeadline;
		}
		for (int i = 0; i <= Characters.no_feds; i++)
		{
			matches[i] = Progress.matches[i];
			wins[i] = Progress.wins[i];
			for (int j = 1; j <= 4; j++)
			{
				titles[i, j] = Progress.titles[i, j];
			}
			for (int k = 0; k <= 5; k++)
			{
				trophies[i, k] = Progress.trophies[i, k];
			}
		}
		for (int l = 1; l <= Characters.no_chars; l++)
		{
			charUnlock[l] = Progress.charUnlock[l];
		}
		if (NAOMGHCFPKK == 2)
		{
			bestRating = Progress.bestRating;
			worstRating = Progress.worstRating;
		}
		if (bookingShow == null)
		{
			bookingShow = new int[49];
		}
		if (bookingOpponent == null)
		{
			bookingOpponent = new int[49];
		}
		if (bookingPromo == null)
		{
			bookingPromo = new int[49];
		}
		if (bookingPromoVariable == null)
		{
			bookingPromoVariable = new int[49];
		}
		if (bookingResult == null)
		{
			bookingResult = new int[49];
		}
		if (profit == null)
		{
			profit = new int[49];
		}
		if (card == null)
		{
			card = new Card[49];
		}
		for (int m = 1; m <= 48; m++)
		{
			if (NAOMGHCFPKK == 1)
			{
				show[m] = Progress.show[m];
				opponent[m] = Progress.opponent[m];
				match[m] = Progress.match[m];
				matchSize[m] = Progress.matchSize[m];
				gimmick[m] = Progress.gimmick[m];
				promo[m] = Progress.promo[m];
				promoVariable[m] = Progress.promoVariable[m];
				result[m] = Progress.result[m];
			}
			if (NAOMGHCFPKK == 2)
			{
				bookingShow[m] = Progress.show[m];
				territory[m] = Progress.territory[m];
				attendance[m] = Progress.attendance[m];
				rating[m] = Progress.rating[m];
				profit[m] = Progress.profit[m];
				card[m] = Progress.card[m];
				bookingOpponent[m] = Progress.opponent[m];
				bookingPromo[m] = Progress.promo[m];
				bookingPromoVariable[m] = Progress.promoVariable[m];
				bookingResult[m] = Progress.result[m];
			}
		}
		if (NAOMGHCFPKK == 2)
		{
			if (atlasOwner == null)
			{
				atlasOwner = new int[47];
				Debug.Log((object)"Declaring non-existent atlasOwner array");
			}
			if (atlasOldOwner == null)
			{
				atlasOldOwner = new int[47];
			}
			if (atlasFans == null)
			{
				atlasFans = new int[47];
			}
			if (atlasLike == null)
			{
				atlasLike = new int[47];
			}
			if (atlasDislike == null)
			{
				atlasDislike = new int[47];
			}
			for (int n = 1; n <= Atlas.no_territories; n++)
			{
				atlasOwner[n] = Atlas.owner[n];
				atlasOldOwner[n] = Atlas.oldOwner[n];
				atlasFans[n] = Atlas.fans[n];
				atlasLike[n] = Atlas.like[n];
				atlasDislike[n] = Atlas.dislike[n];
			}
			atlasLaunch = Atlas.launchFoc;
			bestAttendance = Progress.bestAttendance;
			worstAttendance = Progress.worstAttendance;
			bestEverAttendance = Progress.bestEverAttendance;
		}
		if (NAOMGHCFPKK == 2)
		{
			arenaVenue = Progress.arenaVenue;
			arenaBarriers = Progress.arenaBarriers;
			arenaCage = Progress.arenaCage;
			ringSize = Progress.ringSize;
			ringShape = Progress.ringShape;
			ringRopes = Progress.ringRopes;
			ringCanvas = Progress.ringCanvas;
			ringApron = Progress.ringApron;
			ringPosts = Progress.ringPosts;
			ringPads = Progress.ringPads;
			ringMat = Progress.ringMat;
			ringColourR = Progress.ringColourR;
			ringColourG = Progress.ringColourG;
			ringColourB = Progress.ringColourB;
			incident = Progress.incident;
			arenaFog = Progress.arenaFog;
		}
		if (NAEEIFNFBBO.GAABAPFHBPM >= 2 && NAEEIFNFBBO.GAABAPFHBPM <= 3)
		{
			optMaiDan = NAEEIFNFBBO.KOJHOLFFKFG;
		}
		else
		{
			optMaiDan = 0;
		}
		optVersion = NAEEIFNFBBO.KJBJNGEKOGB;
		optLevel = NAEEIFNFBBO.EALPMJIAPLA;
		optLength = NAEEIFNFBBO.LPNCPCPAIAF;
		optRoam = NAEEIFNFBBO.EPNLHPHFEOB;
		optTagControl = NAEEIFNFBBO.IBKBAHJCIBB;
		optSizeDifference = NAEEIFNFBBO.AOANDECDAMC;
		optEntrances = NAEEIFNFBBO.PPOOFMKBBEB;
		optExit = NAEEIFNFBBO.CEABDLGGFHP;
		optMap = NAEEIFNFBBO.CNHOLDDBMLG;
		optPopulation = NAEEIFNFBBO.ILLMCDIFFON;
		optReferees = NAEEIFNFBBO.BNCCMMLOIML;
		optManagers = NAEEIFNFBBO.CCHJELGOHLG;
		optAnnouncers = NAEEIFNFBBO.EHHNKPOAAFP;
		optIntruders = NAEEIFNFBBO.AGEJNDBOGKF;
		optInherit = NAEEIFNFBBO.GGKDOJFJLDA;
		optMeters = NAEEIFNFBBO.HJDAFAKMJAP;
		optRatings = NAEEIFNFBBO.CGOHLKMAFOB;
		optFX = NAEEIFNFBBO.ECGKBJEKPPJ;
		optGore = NAEEIFNFBBO.AMAMBNMABPE;
		optPhotos = NAEEIFNFBBO.FBIOCJBMOPD;
		optPrompts = NAEEIFNFBBO.JAGLANAHLMB;
		buttonScale = HKJOAJOKOIJ.NFHOMHPHMBP;
		buttonAlpha = HKJOAJOKOIJ.DMJOPKOIJHL;
		optOutline = NAEEIFNFBBO.NPMAKKNEPAJ;
		musicVol = CHLPMKEGJBJ.FGFOLDGNLND;
		soundVol = CHLPMKEGJBJ.LPEEMOBBPDE;
		camType = BLNKDHIGFAN.BKMPKCDDMLF;
		camScope = BLNKDHIGFAN.CJJEGOLMCMF;
		camRoamType = BLNKDHIGFAN.BEMIDHDBAPB;
		camRoamScope = BLNKDHIGFAN.MLEFLJDMHJL;
		camDistracted = BLNKDHIGFAN.FNMBKNJGKFD;
		camZoom = BLNKDHIGFAN.JHGPIHNAADD;
		camHeight = BLNKDHIGFAN.AMMOCBAOABP;
		optFrameRate = NAEEIFNFBBO.NAIJHIHKJOP;
		camSaturation = BLNKDHIGFAN.HJOKIDPBKJL;
		optLight = NAEEIFNFBBO.JMIEFJJPFPE;
		optShadows = NAEEIFNFBBO.GJPKGEMOMFB;
		optSigns = NAEEIFNFBBO.GNCLMNEDIPL;
		optExpressions = NAEEIFNFBBO.EHCHMPAKDLD;
		optLabels = NAEEIFNFBBO.LHHDNDLPIKH;
		optAging = NAEEIFNFBBO.PLCMIONCNKP;
		if (NAEEIFNFBBO.GAABAPFHBPM == 10 && HKJOAJOKOIJ.NAADDLFFIHG[0].BPJFLJPKKJK == 10)
		{
			optResolution = NAEEIFNFBBO.FOMDEHCHDEA;
		}
		if (NAEEIFNFBBO.GAABAPFHBPM < 10 && HKJOAJOKOIJ.NGCNKGDDKGF > 0)
		{
			if (padName == null)
			{
				padName = new string[5];
			}
			if (padType == null)
			{
				padType = new int[5];
			}
			for (int num = 1; num <= HKJOAJOKOIJ.NGCNKGDDKGF; num++)
			{
				if (HKJOAJOKOIJ.NAADDLFFIHG[num].AHBNKMMMGFI > 0)
				{
					padName[num] = HKJOAJOKOIJ.NAADDLFFIHG[num].CMECDGMCMLC;
					padType[num] = HKJOAJOKOIJ.NAADDLFFIHG[num].BPJFLJPKKJK;
					Debug.Log((object)("Saving port " + num + " as type=" + padType[num] + " (" + padName[num] + ")"));
				}
			}
			for (int num2 = 1; num2 <= HKJOAJOKOIJ.NGCNKGDDKGF; num2++)
			{
				if (HKJOAJOKOIJ.NAADDLFFIHG[num2].AHBNKMMMGFI > 0 && HKJOAJOKOIJ.GADIFHCKGON == "Calibrated " + HKJOAJOKOIJ.NAADDLFFIHG[num2].CMECDGMCMLC)
				{
					Debug.Log((object)("Saving calibration for '" + HKJOAJOKOIJ.GADIFHCKGON + "' at port" + num2));
					calibrated = HKJOAJOKOIJ.GADIFHCKGON;
					if (calibInputType == null)
					{
						calibInputType = new int[21];
					}
					if (calibInputID == null)
					{
						calibInputID = new int[21];
					}
					for (int num3 = 1; num3 <= 20; num3++)
					{
						calibInputType[num3] = HKJOAJOKOIJ.NAADDLFFIHG[num2].GLNKHGMAAJJ[num3];
						calibInputID[num3] = HKJOAJOKOIJ.NAADDLFFIHG[num2].AONLBFHIEEI[num3];
					}
					break;
				}
			}
			backButton = HKJOAJOKOIJ.OKJGPLCBHEO;
			optDPad = NAEEIFNFBBO.JPNIIADMEIE;
		}
		if (NAEEIFNFBBO.GAABAPFHBPM < 10)
		{
			controllersDisconnected = HKJOAJOKOIJ.OLJFIDHJALH;
		}
		for (int num4 = 1; num4 <= 10; num4++)
		{
			hiChar[num4] = Progress.hiChar[num4];
			hiName[num4] = Progress.hiName[num4];
			hiFed[num4] = Progress.hiFed[num4];
			hiWeeks[num4] = Progress.hiWeeks[num4];
			hiWins[num4] = Progress.hiWins[num4];
			hiTitles[num4] = Progress.hiTitles[num4];
			hiWealth[num4] = Progress.hiWealth[num4];
			hiStats[num4] = Progress.hiStats[num4];
			hiFriends[num4] = Progress.hiFriends[num4];
		}
		if (NAOMGHCFPKK == 1 && NAEEIFNFBBO.EPNLHPHFEOB >= 0)
		{
			stockFurniture = HAPFAOIMGOL.LOHDDEFHOIF;
			stockWeapons = JFLEBEBCGFA.LOHDDEFHOIF;
			stockVersion = HAPFAOIMGOL.IGAKAIPCCKM;
		}
		weather = World.weather;
		floodLevel = World.floodLevel;
		floodTarget = World.floodTarget;
	}
}

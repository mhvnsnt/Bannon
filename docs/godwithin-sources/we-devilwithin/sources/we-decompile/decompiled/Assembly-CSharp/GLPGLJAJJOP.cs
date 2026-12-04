using System.IO;
using System.Runtime.Serialization.Formatters.Binary;
using UnityEngine;

public static class GLPGLJAJJOP
{
	public static int CIANHEGIANJ;

	public static int MECAGJICPKN;

	public static int CCCPBPCNCDE = 1;

	public static string LJEOFOHOKNK;

	public static string NONJIHAJAKC;

	public static SaveData DPACJDJFLKM = new SaveData();

	public static SaveData APPDIBENDAH = new SaveData();

	public static void NJMFCPGCKNL()
	{
		TextAsset textAsset = Resources.Load("DefaultData") as TextAsset;
		MemoryStream memoryStream = new MemoryStream(textAsset.bytes);
		Debug.Log("Restoring default data = " + textAsset.bytes.Length);
		DPACJDJFLKM = new BinaryFormatter().Deserialize(memoryStream) as SaveData;
		DPACJDJFLKM.CDLIDDFKFEL();
		memoryStream.Close();
		for (int i = 1; i <= Characters.no_chars; i++)
		{
			Characters.c[i].GPKKLIIIENE();
			if (Characters.c[i].contract > 0)
			{
				Characters.c[i].contract = NAEEIFNFBBO.PMEEFNOLAGF(1, 48);
			}
			Characters.c[i].IHKBFBKBGIB();
			Characters.c[i].DHJJAFGEJML();
			for (int j = 1; j <= 6; j++)
			{
				Characters.c[i].stat[j] = Mathf.RoundToInt(Characters.c[i].stat[j] / 5f);
				Characters.c[i].stat[j] *= 5f;
			}
			Characters.c[i].HFGNBFPAALM();
			Characters.c[i].promo = 0;
		}
		Characters.currentVersion = Characters.latestVersion;
		if (NAEEIFNFBBO.FOJJELIEGBM != 0)
		{
			Progress.year = NAEEIFNFBBO.FOJJELIEGBM;
		}
		for (int k = 0; k <= Characters.no_feds; k++)
		{
			Characters.fedData[k].PIMGMPBCODM(k);
			Characters.fedData[k].DCBBAJADDFH();
		}
		Characters.CPOIANBPKOO();
		for (int l = 0; l <= Characters.no_feds; l++)
		{
			Characters.fedData[l].oldRank = Characters.fedData[l].rank;
		}
		Atlas.PIMGMPBCODM(0, 0);
		if (NAEEIFNFBBO.EPNLHPHFEOB >= 0)
		{
			HAPFAOIMGOL.HGNCHEPMLMI();
		}
	}

	public static void CDMOFHKCFLL()
	{
		if (NAEEIFNFBBO.GAABAPFHBPM == 0)
		{
			NONJIHAJAKC = "DefaultData";
			LJEOFOHOKNK = Application.persistentDataPath + "/" + NONJIHAJAKC + ".bytes";
			Debug.Log("Saving new default data to " + LJEOFOHOKNK);
			FileStream fileStream = new FileStream(LJEOFOHOKNK, FileMode.Create);
			DPACJDJFLKM.AAEHGICDEAE();
			new BinaryFormatter().Serialize(fileStream, DPACJDJFLKM);
			fileStream.Close();
		}
	}

	public static void AIGPDLDMGFP()
	{
	}

	public static void NBKINICNEMG()
	{
		Progress.HEPPCLJCKHM();
		if (NAEEIFNFBBO.FOJJELIEGBM == 0)
		{
			NAEEIFNFBBO.FOJJELIEGBM = Progress.year;
		}
		NJMFCPGCKNL();
		for (int i = 1; i <= Characters.no_chars; i++)
		{
			Progress.charUnlock[i] = 0;
			if (Characters.c[i].fed > 0 && NAEEIFNFBBO.PMEEFNOLAGF(0, 2) > 0)
			{
				Progress.charUnlock[i] = 1;
			}
			if (NAEEIFNFBBO.EKFJCKLKELN == 1 && NAEEIFNFBBO.PMEEFNOLAGF(0, 2) > 0)
			{
				Progress.charUnlock[i] = 0;
			}
			if (Characters.c[i].role == 3)
			{
				Progress.charUnlock[i] = 1;
			}
			if (NAEEIFNFBBO.GAABAPFHBPM == 0)
			{
				Progress.charUnlock[i] = 1;
			}
			Characters.c[i].oldFed = Characters.c[i].fed;
		}
		Debug.Log("Default locks = " + Progress.ONJFIGLNJJF());
		Progress.trophies[Characters.school, 0] = 1;
		Progress.trophies[0, 0] = 1;
		Progress.LHKMDFAOBFF();
		if (NAEEIFNFBBO.GAABAPFHBPM == 10)
		{
			NAEEIFNFBBO.NFDLLJCEGMO = 0;
			if (NAEEIFNFBBO.KOJHOLFFKFG > 0)
			{
				AIGPDLDMGFP();
			}
			if (NAEEIFNFBBO.NFDLLJCEGMO == 0)
			{
				Debug.Log("Failed to mount Switch = will not be saving!");
			}
		}
		BONMDGJIBFP();
		if (NAEEIFNFBBO.GAABAPFHBPM == 10 && APPDIBENDAH.optVersion == 0f)
		{
			Debug.Log("Booted with no version data");
			CIANHEGIANJ = 1;
		}
		Debug.Log("Generating default exhibition");
		int num = 0;
		do
		{
			Characters.foc = NAEEIFNFBBO.PMEEFNOLAGF(1, Characters.no_chars);
			num++;
			Debug.Log("Starting exhibition with char=" + Characters.foc + " unlock=" + Progress.charUnlock[Characters.foc]);
		}
		while (num < 400 && Progress.charUnlock[Characters.foc] == 0);
		Characters.fed = Characters.c[Characters.foc].fed;
		FFCEGMEAIBP.JELMGJMKKEK(2);
		FFCEGMEAIBP.NLPNEAAANMO(0);
		World.NIKGKKEJCFL(Characters.fed, 0);
		HAPFAOIMGOL.CCFGHKNBOEL = HAPFAOIMGOL.KFKFKMMEFFG(World.location);
		FFCEGMEAIBP.JHADAFNNIPC(Characters.foc);
	}

	public static void BONMDGJIBFP(int FIHDANPPMGC = 0)
	{
		if (NAEEIFNFBBO.NFDLLJCEGMO <= 0)
		{
			return;
		}
		NONJIHAJAKC = "Save";
		LJEOFOHOKNK = Application.persistentDataPath + "/" + NONJIHAJAKC + ".bytes";
		if (File.Exists(LJEOFOHOKNK))
		{
			Debug.Log("Restoring user data from " + LJEOFOHOKNK);
			FileStream fileStream = new FileStream(LJEOFOHOKNK, FileMode.Open);
			APPDIBENDAH = new BinaryFormatter().Deserialize(fileStream) as SaveData;
			APPDIBENDAH.CDLIDDFKFEL(FIHDANPPMGC);
			if (FIHDANPPMGC == 0)
			{
				APPDIBENDAH.PEDMCEBEOCE();
			}
			if (FIHDANPPMGC == 0)
			{
				APPDIBENDAH.CGPDKPBPKMP();
			}
			fileStream.Close();
		}
		else
		{
			Debug.Log("File not found in " + LJEOFOHOKNK);
		}
	}

	public static void OIIAHNGBNIF(int FIHDANPPMGC = 0)
	{
		if (NAEEIFNFBBO.NFDLLJCEGMO > 0)
		{
			NONJIHAJAKC = "Save";
			LJEOFOHOKNK = Application.persistentDataPath + "/" + NONJIHAJAKC + ".bytes";
			Debug.Log("Saving user data to " + LJEOFOHOKNK);
			FileStream fileStream = new FileStream(LJEOFOHOKNK, FileMode.Create);
			APPDIBENDAH.AAEHGICDEAE(FIHDANPPMGC);
			if (FIHDANPPMGC == 0)
			{
				APPDIBENDAH.PLCEMOKLLCP(CCCPBPCNCDE);
			}
			new BinaryFormatter().Serialize(fileStream, APPDIBENDAH);
			fileStream.Close();
		}
		CIANHEGIANJ = 0;
	}
}

using System;
using UnityEngine;
using UnityEngine.UI;

[Serializable]
public static class Atlas
{
	public static int no_territories = 46;

	public static int foc = 16;

	public static int oldFoc;

	public static int startFoc;

	public static int launchFoc;

	public static int moveFoc;

	public static GameObject gMap;

	public static GameObject gSea;

	public static GameObject gVehicle;

	public static float scale = 1f;

	public static float targetScale = 0.75f;

	public static float scaleSpeed;

	public static float oldScale;

	public static float scrollX;

	public static float scrollY;

	public static float scrollTX;

	public static float scrollTY;

	public static float scrollSpeed;

	public static float scrollAccel = 1f;

	public static float scrollBrowseStartX;

	public static float scrollBrowseStartY;

	public static float glow;

	public static float glowSpeed = 0.025f;

	public static float takeOff;

	public static float travelA;

	public static float seaX;

	public static float seaY;

	public static float seaTX;

	public static float seaTY;

	public static float signWave;

	public static GameObject[] gTerritory = (GameObject[])(object)new GameObject[47];

	public static GameObject[] gBorder = (GameObject[])(object)new GameObject[47];

	public static GameObject[] gPinPoint = (GameObject[])(object)new GameObject[47];

	public static GameObject[] gPopulation = (GameObject[])(object)new GameObject[47];

	public static Text[] textPopulation = (Text[])(object)new Text[47];

	public static GameObject[] gLike = (GameObject[])(object)new GameObject[47];

	public static Text[] textLike = (Text[])(object)new Text[47];

	public static GameObject[] gDislike = (GameObject[])(object)new GameObject[47];

	public static Text[] textDislike = (Text[])(object)new Text[47];

	public static string[] name = new string[47];

	public static int[] owner = new int[47];

	public static int[] oldOwner = new int[47];

	public static int[] fans = new int[47];

	public static int[] like = new int[47];

	public static int[] dislike = new int[47];

	public static int no_likes = 32;

	public static void PIMGMPBCODM(int NBEKOMBNAEE, int OCALJKGDCCP)
	{
		Debug.Log((object)"Resetting map");
		OIAFOMBJKEO();
		if (NBEKOMBNAEE == 0)
		{
			for (int i = 1; i < Characters.school; i++)
			{
				owner[Characters.fedData[i].home] = -i;
			}
		}
		for (int j = 1; j <= no_territories; j++)
		{
			if (owner[j] < 0)
			{
				owner[j] = -owner[j];
			}
			else
			{
				owner[j] = NAEEIFNFBBO.PMEEFNOLAGF(1, 8);
			}
			oldOwner[j] = owner[j];
			HPNJJOKEKNO(j);
			fans[j] = World.KJJJAHKNCOH(owner[j]);
			fans[j] = NAEEIFNFBBO.PMEEFNOLAGF(fans[j] / 2, fans[j]);
		}
		if (OCALJKGDCCP == 0)
		{
			like[2] = 25;
			dislike[2] = 15;
			like[7] = NAEEIFNFBBO.CFPJBJFFJFH(18, 20);
			dislike[7] = 19;
			like[8] = 17;
			dislike[8] = 22;
			like[9] = 13;
			dislike[9] = 11;
			like[10] = NAEEIFNFBBO.CFPJBJFFJFH(2, 31);
			dislike[10] = 29;
			like[16] = NAEEIFNFBBO.CFPJBJFFJFH(14, 31);
			dislike[16] = 4;
			like[12] = 19;
			dislike[12] = 2;
			like[24] = NAEEIFNFBBO.CFPJBJFFJFH(9, 10);
			dislike[24] = NAEEIFNFBBO.AOCKLDOMEKJ(8, 11, 31);
			like[25] = 26;
			dislike[25] = 1;
			like[26] = 5;
			dislike[26] = 8;
			like[29] = 1;
			dislike[29] = 7;
			like[30] = 4;
			dislike[30] = 7;
			like[32] = 32;
			dislike[32] = 7;
			like[39] = 18;
			dislike[39] = 32;
		}
	}

	public static void OIAFOMBJKEO()
	{
		name[0] = "Parts Unknown";
		name[1] = "Alaska";
		name[2] = "Canada";
		name[3] = "Nunavut";
		name[4] = "Greenland";
		name[5] = "Iceland";
		name[6] = "Quebec";
		name[7] = "North East USA";
		name[8] = "South East USA";
		name[9] = "South West USA";
		name[10] = "North West USA";
		name[11] = "Caribbean";
		name[12] = "Mexico";
		name[13] = "Colombia";
		name[14] = "Brazil";
		name[15] = "Argentina";
		name[16] = "United Kingdom";
		name[17] = "West Europe";
		name[18] = "East Europe";
		name[19] = "Scandanavia";
		name[20] = "Svalbard";
		name[21] = "West Russia";
		name[22] = "Russia";
		name[23] = "Siberia";
		name[24] = "Japan";
		name[25] = "Korea";
		name[26] = "China";
		name[27] = "Mongolia";
		name[28] = "Kazakhstan";
		name[29] = "Afghanistan";
		name[30] = "Iran";
		name[31] = "Turkey";
		name[32] = "Arabia";
		name[33] = "Egypt";
		name[34] = "Nigeria";
		name[35] = "Congo";
		name[36] = "Ethiopia";
		name[37] = "South Africa";
		name[38] = "Madagascar";
		name[39] = "India";
		name[40] = "Thailand";
		name[41] = "Philippines";
		name[42] = "Indonesia";
		name[43] = "Papua New Guinea";
		name[44] = "Australia";
		name[45] = "New Zealand";
		name[46] = "Antarctica";
	}

	public static int IEAIDIKOFGA(int ANMBLMKJLFI, int NEACJOFCKBJ = 0)
	{
		int num = NAEEIFNFBBO.PMEEFNOLAGF(1, no_territories);
		int num2 = 0;
		int num3 = 0;
		do
		{
			num = NAEEIFNFBBO.PMEEFNOLAGF(1, no_territories);
			num2 = 1;
			num3++;
			if (ANMBLMKJLFI > 0 && owner[num] != ANMBLMKJLFI)
			{
				num2 = 0;
			}
			if (NEACJOFCKBJ > 0)
			{
				if (JNALJGECOMJ(num, NEACJOFCKBJ) == 0)
				{
					num2 = 0;
				}
				if (num == NEACJOFCKBJ)
				{
					num2 = 0;
				}
			}
		}
		while (num3 < 100 && num2 == 0);
		return num;
	}

	public static int JNALJGECOMJ(int PHMANJDCGPI, int GLFBNMDEGAD)
	{
		int result = 0;
		if (PHMANJDCGPI == 1 && GLFBNMDEGAD == 2)
		{
			result = 1;
		}
		if (PHMANJDCGPI == 2 && (GLFBNMDEGAD == 1 || GLFBNMDEGAD == 3 || GLFBNMDEGAD == 6 || GLFBNMDEGAD == 7 || GLFBNMDEGAD == 10))
		{
			result = 1;
		}
		if (PHMANJDCGPI == 3)
		{
			if (GLFBNMDEGAD == 2 || GLFBNMDEGAD == 6)
			{
				result = 1;
			}
			if (GLFBNMDEGAD == 4)
			{
				result = 2;
			}
		}
		if (PHMANJDCGPI == 4 && (GLFBNMDEGAD == 3 || GLFBNMDEGAD == 5 || GLFBNMDEGAD == 6 || GLFBNMDEGAD == 20))
		{
			result = 2;
		}
		if (PHMANJDCGPI == 5 && (GLFBNMDEGAD == 4 || GLFBNMDEGAD == 16 || GLFBNMDEGAD == 19 || GLFBNMDEGAD == 20))
		{
			result = 2;
		}
		if (PHMANJDCGPI == 6)
		{
			if (GLFBNMDEGAD == 2 || GLFBNMDEGAD == 7)
			{
				result = 1;
			}
			if (GLFBNMDEGAD == 3 || GLFBNMDEGAD == 4)
			{
				result = 2;
			}
		}
		if (PHMANJDCGPI == 7 && (GLFBNMDEGAD == 2 || GLFBNMDEGAD == 6 || GLFBNMDEGAD == 8 || GLFBNMDEGAD == 9 || GLFBNMDEGAD == 10))
		{
			result = 1;
		}
		if (PHMANJDCGPI == 8)
		{
			if (GLFBNMDEGAD == 7 || GLFBNMDEGAD == 9 || GLFBNMDEGAD == 10 || GLFBNMDEGAD == 12)
			{
				result = 1;
			}
			if (GLFBNMDEGAD == 11)
			{
				result = 2;
			}
		}
		if (PHMANJDCGPI == 9 && (GLFBNMDEGAD == 7 || GLFBNMDEGAD == 8 || GLFBNMDEGAD == 10 || GLFBNMDEGAD == 12))
		{
			result = 1;
		}
		if (PHMANJDCGPI == 10 && (GLFBNMDEGAD == 2 || GLFBNMDEGAD == 7 || GLFBNMDEGAD == 8 || GLFBNMDEGAD == 9))
		{
			result = 1;
		}
		if (PHMANJDCGPI == 11 && (GLFBNMDEGAD == 8 || GLFBNMDEGAD == 12 || GLFBNMDEGAD == 13))
		{
			result = 2;
		}
		if (PHMANJDCGPI == 12)
		{
			if (GLFBNMDEGAD == 8 || GLFBNMDEGAD == 9 || GLFBNMDEGAD == 13)
			{
				result = 1;
			}
			if (GLFBNMDEGAD == 11)
			{
				result = 2;
			}
		}
		if (PHMANJDCGPI == 13)
		{
			if (GLFBNMDEGAD == 12 || GLFBNMDEGAD == 14 || GLFBNMDEGAD == 15)
			{
				result = 1;
			}
			if (GLFBNMDEGAD == 11)
			{
				result = 2;
			}
		}
		if (PHMANJDCGPI == 14)
		{
			if (GLFBNMDEGAD == 13 || GLFBNMDEGAD == 15)
			{
				result = 1;
			}
			if (GLFBNMDEGAD == 34)
			{
				result = 2;
			}
		}
		if (PHMANJDCGPI == 15)
		{
			if (GLFBNMDEGAD == 13 || GLFBNMDEGAD == 14)
			{
				result = 1;
			}
			if (GLFBNMDEGAD == 46)
			{
				result = 2;
			}
		}
		if (PHMANJDCGPI == 16 && (GLFBNMDEGAD == 5 || GLFBNMDEGAD == 17 || GLFBNMDEGAD == 19 || GLFBNMDEGAD == 20))
		{
			result = 2;
		}
		if (PHMANJDCGPI == 17)
		{
			if (GLFBNMDEGAD == 18)
			{
				result = 1;
			}
			if (GLFBNMDEGAD == 16 || GLFBNMDEGAD == 19 || GLFBNMDEGAD == 33 || GLFBNMDEGAD == 34)
			{
				result = 2;
			}
		}
		if (PHMANJDCGPI == 18)
		{
			if (GLFBNMDEGAD == 21)
			{
				result = 1;
			}
			if (GLFBNMDEGAD == 17 || GLFBNMDEGAD == 19 || GLFBNMDEGAD == 30 || GLFBNMDEGAD == 31 || GLFBNMDEGAD == 33)
			{
				result = 2;
			}
		}
		if (PHMANJDCGPI == 19)
		{
			if (GLFBNMDEGAD == 21)
			{
				result = 1;
			}
			if (GLFBNMDEGAD == 5 || GLFBNMDEGAD == 16 || GLFBNMDEGAD == 17 || GLFBNMDEGAD == 18 || GLFBNMDEGAD == 20)
			{
				result = 2;
			}
		}
		if (PHMANJDCGPI == 20 && (GLFBNMDEGAD == 4 || GLFBNMDEGAD == 5 || GLFBNMDEGAD == 16 || GLFBNMDEGAD == 19))
		{
			result = 2;
		}
		if (PHMANJDCGPI == 21)
		{
			if (GLFBNMDEGAD == 19 || GLFBNMDEGAD == 18 || GLFBNMDEGAD == 22 || GLFBNMDEGAD == 30 || GLFBNMDEGAD == 28)
			{
				result = 1;
			}
			if (GLFBNMDEGAD == 31)
			{
				result = 2;
			}
		}
		if (PHMANJDCGPI == 22 && (GLFBNMDEGAD == 21 || GLFBNMDEGAD == 23 || GLFBNMDEGAD == 26 || GLFBNMDEGAD == 27 || GLFBNMDEGAD == 28))
		{
			result = 1;
		}
		if (PHMANJDCGPI == 23)
		{
			if (GLFBNMDEGAD == 22 || GLFBNMDEGAD == 25 || GLFBNMDEGAD == 26)
			{
				result = 1;
			}
			if (GLFBNMDEGAD == 24)
			{
				result = 2;
			}
		}
		if (PHMANJDCGPI == 24 && (GLFBNMDEGAD == 23 || GLFBNMDEGAD == 25 || GLFBNMDEGAD == 26 || GLFBNMDEGAD == 41))
		{
			result = 2;
		}
		if (PHMANJDCGPI == 25)
		{
			if (GLFBNMDEGAD == 23 || GLFBNMDEGAD == 26)
			{
				result = 1;
			}
			if (GLFBNMDEGAD == 24 || GLFBNMDEGAD == 41)
			{
				result = 2;
			}
		}
		if (PHMANJDCGPI == 26)
		{
			if (GLFBNMDEGAD == 22 || GLFBNMDEGAD == 23 || GLFBNMDEGAD == 25 || GLFBNMDEGAD == 27 || GLFBNMDEGAD == 28 || GLFBNMDEGAD == 29 || GLFBNMDEGAD == 39 || GLFBNMDEGAD == 40)
			{
				result = 1;
			}
			if (GLFBNMDEGAD == 24 || GLFBNMDEGAD == 41)
			{
				result = 2;
			}
		}
		if (PHMANJDCGPI == 27 && (GLFBNMDEGAD == 22 || GLFBNMDEGAD == 26 || GLFBNMDEGAD == 28))
		{
			result = 1;
		}
		if (PHMANJDCGPI == 28)
		{
			if (GLFBNMDEGAD == 21 || GLFBNMDEGAD == 22 || GLFBNMDEGAD == 26 || GLFBNMDEGAD == 27 || GLFBNMDEGAD == 29)
			{
				result = 1;
			}
			if (GLFBNMDEGAD == 30)
			{
				result = 2;
			}
		}
		if (PHMANJDCGPI == 29)
		{
			if (GLFBNMDEGAD == 26 || GLFBNMDEGAD == 28 || GLFBNMDEGAD == 30 || GLFBNMDEGAD == 39)
			{
				result = 1;
			}
			if (GLFBNMDEGAD == 21)
			{
				result = 2;
			}
		}
		if (PHMANJDCGPI == 30)
		{
			if (GLFBNMDEGAD == 21 || GLFBNMDEGAD == 29 || GLFBNMDEGAD == 31 || GLFBNMDEGAD == 39)
			{
				result = 1;
			}
			if (GLFBNMDEGAD == 18 || GLFBNMDEGAD == 28 || GLFBNMDEGAD == 32)
			{
				result = 2;
			}
		}
		if (PHMANJDCGPI == 31)
		{
			if (GLFBNMDEGAD == 30 || GLFBNMDEGAD == 32 || GLFBNMDEGAD == 33)
			{
				result = 1;
			}
			if (GLFBNMDEGAD == 18 || GLFBNMDEGAD == 21)
			{
				result = 2;
			}
		}
		if (PHMANJDCGPI == 32)
		{
			if (GLFBNMDEGAD == 31 || GLFBNMDEGAD == 33)
			{
				result = 1;
			}
			if (GLFBNMDEGAD == 30 || GLFBNMDEGAD == 36 || GLFBNMDEGAD == 39)
			{
				result = 2;
			}
		}
		if (PHMANJDCGPI == 33)
		{
			if (GLFBNMDEGAD == 31 || GLFBNMDEGAD == 32 || GLFBNMDEGAD == 34 || GLFBNMDEGAD == 35 || GLFBNMDEGAD == 36)
			{
				result = 1;
			}
			if (GLFBNMDEGAD == 17 || GLFBNMDEGAD == 18)
			{
				result = 2;
			}
		}
		if (PHMANJDCGPI == 34)
		{
			if (GLFBNMDEGAD == 33 || GLFBNMDEGAD == 35)
			{
				result = 1;
			}
			if (GLFBNMDEGAD == 17 || GLFBNMDEGAD == 14)
			{
				result = 2;
			}
		}
		if (PHMANJDCGPI == 35 && (GLFBNMDEGAD == 33 || GLFBNMDEGAD == 34 || GLFBNMDEGAD == 36 || GLFBNMDEGAD == 37))
		{
			result = 1;
		}
		if (PHMANJDCGPI == 36)
		{
			if (GLFBNMDEGAD == 33 || GLFBNMDEGAD == 35 || GLFBNMDEGAD == 37)
			{
				result = 1;
			}
			if (GLFBNMDEGAD == 32 || GLFBNMDEGAD == 38)
			{
				result = 2;
			}
		}
		if (PHMANJDCGPI == 37)
		{
			if (GLFBNMDEGAD == 35 || GLFBNMDEGAD == 36)
			{
				result = 1;
			}
			if (GLFBNMDEGAD == 46 || GLFBNMDEGAD == 38)
			{
				result = 2;
			}
		}
		if (PHMANJDCGPI == 38 && (GLFBNMDEGAD == 46 || GLFBNMDEGAD == 36 || GLFBNMDEGAD == 37))
		{
			result = 2;
		}
		if (PHMANJDCGPI == 39)
		{
			if (GLFBNMDEGAD == 26 || GLFBNMDEGAD == 29 || GLFBNMDEGAD == 30 || GLFBNMDEGAD == 40)
			{
				result = 1;
			}
			if (GLFBNMDEGAD == 32 || GLFBNMDEGAD == 42)
			{
				result = 2;
			}
		}
		if (PHMANJDCGPI == 40)
		{
			if (GLFBNMDEGAD == 26 || GLFBNMDEGAD == 39)
			{
				result = 1;
			}
			if (GLFBNMDEGAD == 41 || GLFBNMDEGAD == 42)
			{
				result = 2;
			}
		}
		if (PHMANJDCGPI == 41 && (GLFBNMDEGAD == 24 || GLFBNMDEGAD == 25 || GLFBNMDEGAD == 26 || GLFBNMDEGAD == 40 || GLFBNMDEGAD == 42 || GLFBNMDEGAD == 43))
		{
			result = 2;
		}
		if (PHMANJDCGPI == 42 && (GLFBNMDEGAD == 39 || GLFBNMDEGAD == 40 || GLFBNMDEGAD == 41 || GLFBNMDEGAD == 43 || GLFBNMDEGAD == 44))
		{
			result = 2;
		}
		if (PHMANJDCGPI == 43 && (GLFBNMDEGAD == 41 || GLFBNMDEGAD == 42 || GLFBNMDEGAD == 44))
		{
			result = 2;
		}
		if (PHMANJDCGPI == 44 && (GLFBNMDEGAD == 42 || GLFBNMDEGAD == 43 || GLFBNMDEGAD == 45))
		{
			result = 2;
		}
		if (PHMANJDCGPI == 45 && GLFBNMDEGAD == 44)
		{
			result = 2;
		}
		if (PHMANJDCGPI == 46 && (GLFBNMDEGAD == 15 || GLFBNMDEGAD == 37 || GLFBNMDEGAD == 38))
		{
			result = 2;
		}
		return result;
	}

	public static int BHBLNLBAHFM(int ANMBLMKJLFI, int BOHABCMHGMB = 0)
	{
		int num = 0;
		for (int i = 1; i <= no_territories; i++)
		{
			if (owner[i] == ANMBLMKJLFI)
			{
				num++;
			}
		}
		if (BOHABCMHGMB > 0)
		{
			num = Mathf.RoundToInt((float)num / (float)no_territories * 100f);
		}
		return num;
	}

	public static void CNLEFEDANEA()
	{
		//IL_0029: Unknown result type (might be due to invalid IL or missing references)
		gVehicle = GameObject.Find("Vehicle");
		gVehicle.transform.eulerAngles = new Vector3(0f, 0f, 0f - travelA);
		gVehicle.SetActive(false);
	}

	public static void BBICLKGGIGB(int JNCFFGOIJMF = 0)
	{
		//IL_015a: Unknown result type (might be due to invalid IL or missing references)
		//IL_0195: Unknown result type (might be due to invalid IL or missing references)
		//IL_01bb: Unknown result type (might be due to invalid IL or missing references)
		//IL_01ec: Unknown result type (might be due to invalid IL or missing references)
		//IL_0212: Unknown result type (might be due to invalid IL or missing references)
		//IL_0254: Unknown result type (might be due to invalid IL or missing references)
		//IL_027f: Unknown result type (might be due to invalid IL or missing references)
		//IL_06ab: Unknown result type (might be due to invalid IL or missing references)
		//IL_073d: Unknown result type (might be due to invalid IL or missing references)
		//IL_0864: Unknown result type (might be due to invalid IL or missing references)
		//IL_0869: Unknown result type (might be due to invalid IL or missing references)
		//IL_087f: Unknown result type (might be due to invalid IL or missing references)
		//IL_0884: Unknown result type (might be due to invalid IL or missing references)
		//IL_082e: Unknown result type (might be due to invalid IL or missing references)
		//IL_0833: Unknown result type (might be due to invalid IL or missing references)
		//IL_0849: Unknown result type (might be due to invalid IL or missing references)
		//IL_084e: Unknown result type (might be due to invalid IL or missing references)
		//IL_088d: Unknown result type (might be due to invalid IL or missing references)
		//IL_0894: Unknown result type (might be due to invalid IL or missing references)
		//IL_089b: Unknown result type (might be due to invalid IL or missing references)
		//IL_09c9: Unknown result type (might be due to invalid IL or missing references)
		//IL_08f5: Unknown result type (might be due to invalid IL or missing references)
		//IL_08fa: Unknown result type (might be due to invalid IL or missing references)
		//IL_0910: Unknown result type (might be due to invalid IL or missing references)
		//IL_0915: Unknown result type (might be due to invalid IL or missing references)
		//IL_08c2: Unknown result type (might be due to invalid IL or missing references)
		//IL_08c7: Unknown result type (might be due to invalid IL or missing references)
		//IL_08dd: Unknown result type (might be due to invalid IL or missing references)
		//IL_08e2: Unknown result type (might be due to invalid IL or missing references)
		//IL_091e: Unknown result type (might be due to invalid IL or missing references)
		//IL_0925: Unknown result type (might be due to invalid IL or missing references)
		//IL_092c: Unknown result type (might be due to invalid IL or missing references)
		//IL_094e: Unknown result type (might be due to invalid IL or missing references)
		//IL_0a25: Unknown result type (might be due to invalid IL or missing references)
		//IL_0a51: Unknown result type (might be due to invalid IL or missing references)
		//IL_0a9a: Unknown result type (might be due to invalid IL or missing references)
		//IL_0acc: Unknown result type (might be due to invalid IL or missing references)
		//IL_0b15: Unknown result type (might be due to invalid IL or missing references)
		//IL_0b47: Unknown result type (might be due to invalid IL or missing references)
		//IL_0b90: Unknown result type (might be due to invalid IL or missing references)
		//IL_0bc2: Unknown result type (might be due to invalid IL or missing references)
		BJMGCKGNCHO bJMGCKGNCHO = HKJOAJOKOIJ.NAADDLFFIHG[HKJOAJOKOIJ.EMLDNFEIKCK];
		scaleSpeed = 0.005f;
		if (LIPNHOMGGHF.FAKHAFKOBPB == 29 && LIPNHOMGGHF.CMOMBJMMOBK > 10f)
		{
			if (HKJOAJOKOIJ.MDJNMIJLGFF != 0f)
			{
				targetScale += HKJOAJOKOIJ.MDJNMIJLGFF * 0.025f;
				scrollAccel = 1f;
			}
			if (bJMGCKGNCHO.FHBEOIPFFDA != 0 || bJMGCKGNCHO.PNGFDALFGLE > 0.5f || bJMGCKGNCHO.IOIJFFLMBCH[1] > 0)
			{
				targetScale -= 0.01f;
				scrollAccel = 1f;
			}
			if (bJMGCKGNCHO.OHEIJEDGKLJ != 0 || bJMGCKGNCHO.EMJMDDNMFFA > 0.5f)
			{
				targetScale += 0.01f;
				scrollAccel = 1f;
			}
			if (LIPNHOMGGHF.PIEMLEPEDFN > 0)
			{
				targetScale = 2f;
				scaleSpeed = 0.01f;
			}
		}
		if (targetScale < 0.325f)
		{
			targetScale = 0.325f;
		}
		if (LIPNHOMGGHF.PIEMLEPEDFN == 0 && targetScale > 1f)
		{
			targetScale = 1f;
		}
		scale = NAEEIFNFBBO.IFDOICDHAFC(scale, targetScale, scaleSpeed, 0.01f);
		if (JNCFFGOIJMF > 0)
		{
			scale = targetScale;
		}
		gMap.transform.localScale = new Vector3(scale, scale, scale);
		scrollAccel = Mathf.MoveTowards(scrollAccel, 1f, 0.01f);
		if (foc > 0)
		{
			scrollTX = (0f - gTerritory[foc].transform.localPosition.x) * scale;
			scrollTY = (0f - gTerritory[foc].transform.localPosition.y) * scale;
		}
		if (startFoc > 0)
		{
			scrollTX = (0f - gTerritory[startFoc].transform.localPosition.x) * scale;
			scrollTY = (0f - gTerritory[startFoc].transform.localPosition.y) * scale;
			if (moveFoc > 0 && HKJOAJOKOIJ.EOOBMIDCKIF <= 0f)
			{
				scrollTX -= gTerritory[moveFoc].transform.localPosition.x * scale;
				scrollTY -= gTerritory[moveFoc].transform.localPosition.y * scale;
				scrollTX /= 2f;
				scrollTY /= 2f;
			}
		}
		if (LIPNHOMGGHF.FAKHAFKOBPB != 29)
		{
			scrollTX += -316f;
			scrollTY += 10f;
		}
		if (LIPNHOMGGHF.FAKHAFKOBPB == 29 && LIPNHOMGGHF.CMOMBJMMOBK > 10f && startFoc == 0 && moveFoc == 0 && LIPNHOMGGHF.PIEMLEPEDFN == 0)
		{
			if (HKJOAJOKOIJ.EOOBMIDCKIF > 0f && Input.touchCount <= 1 && (GNMALFKDLHN(HKJOAJOKOIJ.OLGCBGHOKDA, HKJOAJOKOIJ.NAHLPJKCPAO, 0, 0) != foc || foc == 0))
			{
				if (HKJOAJOKOIJ.EOOBMIDCKIF == 1f)
				{
					scrollBrowseStartX = scrollX;
					scrollBrowseStartY = scrollY;
				}
				Debug.Log((object)("Scrolling by " + (HKJOAJOKOIJ.GMCCPOAIBHC - HKJOAJOKOIJ.OLGCBGHOKDA) + " from swipe at click=" + HKJOAJOKOIJ.EOOBMIDCKIF));
				if (HKJOAJOKOIJ.GMCCPOAIBHC - HKJOAJOKOIJ.OLGCBGHOKDA != 0f)
				{
					scrollTX = scrollBrowseStartX + (HKJOAJOKOIJ.GMCCPOAIBHC - HKJOAJOKOIJ.OLGCBGHOKDA) * (scale * 2f);
					scrollAccel = 0f;
				}
				if (HKJOAJOKOIJ.MINFPCEENFN - HKJOAJOKOIJ.NAHLPJKCPAO != 0f)
				{
					scrollTY = scrollBrowseStartY + (HKJOAJOKOIJ.MINFPCEENFN - HKJOAJOKOIJ.NAHLPJKCPAO) * (scale * 2f);
					scrollAccel = 0f;
				}
			}
			if (Mathf.Abs(bJMGCKGNCHO.JFOFJEGBKGM) > 0.1f || Mathf.Abs(bJMGCKGNCHO.NADKBGCANCN) > 0.1f)
			{
				scrollTX -= bJMGCKGNCHO.JFOFJEGBKGM * (1000f * scale);
				scrollTY -= bJMGCKGNCHO.NADKBGCANCN * (1000f * scale);
				scrollAccel = 0f;
			}
		}
		if (LIPNHOMGGHF.FAKHAFKOBPB == 29)
		{
			if (scrollTX < 0f - (2040f * scale - 640f))
			{
				scrollTX = 0f - (2040f * scale - 640f);
			}
			if (scrollTX > 1940f * scale - 640f)
			{
				scrollTX = 1940f * scale - 640f;
			}
			if (scrollTY < 0f - (1060f * scale - 360f))
			{
				scrollTY = 0f - (1060f * scale - 360f);
			}
			if (scrollTY > 1250f * scale - 360f)
			{
				scrollTY = 1250f * scale - 360f;
			}
		}
		scrollSpeed = 0.05f;
		if (scrollAccel > 0f)
		{
			scrollSpeed *= scrollAccel;
		}
		scrollX = NAEEIFNFBBO.IFDOICDHAFC(scrollX, scrollTX, scrollSpeed, 0.1f);
		scrollY = NAEEIFNFBBO.IFDOICDHAFC(scrollY, scrollTY, scrollSpeed, 0.1f);
		if (JNCFFGOIJMF > 0)
		{
			scrollX = scrollTX;
			scrollY = scrollTY;
		}
		if (LIPNHOMGGHF.FAKHAFKOBPB == 29)
		{
			if (scrollX < 0f - (2040f * scale - 640f))
			{
				scrollX = 0f - (2040f * scale - 640f);
			}
			if (scrollX > 1940f * scale - 640f)
			{
				scrollX = 1940f * scale - 640f;
			}
			if (scrollY < 0f - (1060f * scale - 360f))
			{
				scrollY = 0f - (1060f * scale - 360f);
			}
			if (scrollY > 1250f * scale - 360f)
			{
				scrollY = 1250f * scale - 360f;
			}
		}
		gMap.transform.localPosition = new Vector3(scrollX, scrollY, 0f);
		if (NAEEIFNFBBO.PMEEFNOLAGF(0, 30) == 0)
		{
			seaTX = Random.Range(-20f, 20f);
			seaTY = Random.Range(-20f, 20f);
		}
		seaX = NAEEIFNFBBO.IFDOICDHAFC(seaX, seaTX, 0.01f, 0.01f);
		seaY = NAEEIFNFBBO.IFDOICDHAFC(seaY, seaTY, 0.01f, 0.01f);
		gSea.transform.localPosition = new Vector3(seaX, seaY, 0f);
		glow += glowSpeed;
		if (glow > 1f)
		{
			glow = 1f;
			glowSpeed = 0f - glowSpeed;
		}
		if (glow < 0f)
		{
			glow = 0f;
			glowSpeed = 0f - glowSpeed;
		}
		signWave += 0.75f;
		if (signWave > 160f)
		{
			signWave = 0f;
		}
		if (LIPNHOMGGHF.FAKHAFKOBPB != 29 || JNCFFGOIJMF > 0)
		{
			glow = 0.5f;
			signWave = 35f;
		}
		for (int i = 1; i <= no_territories; i++)
		{
			Roster roster = Characters.fedData[owner[i]];
			if (foc == i || startFoc == i || moveFoc == i)
			{
				Color val = ((!(glow >= 0.5f)) ? Color.Lerp(new Color(roster.colourR, roster.colourG, roster.colourB), Color.black, 0.25f - glow / 2f) : Color.Lerp(new Color(roster.colourR, roster.colourG, roster.colourB), Color.white, glow / 2f - 0.25f));
				MCDCDEBALPI.BBLJCJMDDLO(gTerritory[i], val.r, val.g, val.b);
				val = ((!(glow >= 0.5f)) ? Color.Lerp(new Color(1f, 0.9f, 0f), Color.black, 0.5f - glow * 1f) : Color.Lerp(new Color(1f, 0.9f, 0f), Color.white, glow * 1f - 0.5f));
				MCDCDEBALPI.BBLJCJMDDLO(gBorder[i], val.r, val.g, val.b);
				((Graphic)textPopulation[i]).color = new Color(1f, 0.9f, 0f);
				if (moveFoc == i || moveFoc == 0)
				{
					gTerritory[i].transform.SetAsLastSibling();
				}
			}
			else
			{
				MCDCDEBALPI.BBLJCJMDDLO(gTerritory[i], roster.colourR, roster.colourG, roster.colourB);
				MCDCDEBALPI.BBLJCJMDDLO(gBorder[i], 0f, 0f, 0f);
				((Graphic)textPopulation[i]).color = new Color(1f, 1f, 1f);
			}
			if (foc == i)
			{
				gLike[i].SetActive(true);
				gDislike[i].SetActive(true);
				if (signWave <= 40f)
				{
					gLike[i].transform.eulerAngles = new Vector3(0f, 0f, 10f + signWave);
					gDislike[i].transform.eulerAngles = new Vector3(0f, 0f, 0f - (10f + signWave));
				}
				if (signWave >= 41f && signWave <= 80f)
				{
					gLike[i].transform.eulerAngles = new Vector3(0f, 0f, 50f - (signWave - 40f));
					gDislike[i].transform.eulerAngles = new Vector3(0f, 0f, 0f - (50f - (signWave - 40f)));
				}
				if (signWave >= 81f && signWave <= 120f)
				{
					gLike[i].transform.eulerAngles = new Vector3(0f, 0f, 10f + (signWave - 80f));
					gDislike[i].transform.eulerAngles = new Vector3(0f, 0f, 0f - (10f + (signWave - 80f)));
				}
				if (signWave >= 121f && signWave <= 160f)
				{
					gLike[i].transform.eulerAngles = new Vector3(0f, 0f, 50f - (signWave - 120f));
					gDislike[i].transform.eulerAngles = new Vector3(0f, 0f, 0f - (50f - (signWave - 120f)));
				}
				if (signWave >= 41f && signWave <= 120f)
				{
					gLike[i].transform.SetAsFirstSibling();
				}
				else
				{
					gDislike[i].transform.SetAsFirstSibling();
				}
				if (like[i] == 0)
				{
					gLike[i].SetActive(false);
				}
				if (dislike[i] == 0)
				{
					gDislike[i].SetActive(false);
				}
			}
			else
			{
				gLike[i].SetActive(false);
				gDislike[i].SetActive(false);
			}
		}
	}

	public static void CIHJBPIMGFF()
	{
		//IL_0303: Unknown result type (might be due to invalid IL or missing references)
		//IL_031d: Unknown result type (might be due to invalid IL or missing references)
		//IL_028e: Unknown result type (might be due to invalid IL or missing references)
		//IL_02b2: Unknown result type (might be due to invalid IL or missing references)
		//IL_02cc: Unknown result type (might be due to invalid IL or missing references)
		//IL_02db: Unknown result type (might be due to invalid IL or missing references)
		//IL_007a: Unknown result type (might be due to invalid IL or missing references)
		//IL_01b7: Unknown result type (might be due to invalid IL or missing references)
		//IL_00a9: Unknown result type (might be due to invalid IL or missing references)
		//IL_00c3: Unknown result type (might be due to invalid IL or missing references)
		//IL_00ee: Unknown result type (might be due to invalid IL or missing references)
		//IL_0108: Unknown result type (might be due to invalid IL or missing references)
		//IL_0128: Unknown result type (might be due to invalid IL or missing references)
		//IL_013c: Unknown result type (might be due to invalid IL or missing references)
		//IL_0150: Unknown result type (might be due to invalid IL or missing references)
		//IL_016a: Unknown result type (might be due to invalid IL or missing references)
		//IL_0184: Unknown result type (might be due to invalid IL or missing references)
		//IL_01eb: Unknown result type (might be due to invalid IL or missing references)
		//IL_0205: Unknown result type (might be due to invalid IL or missing references)
		//IL_021f: Unknown result type (might be due to invalid IL or missing references)
		//IL_0239: Unknown result type (might be due to invalid IL or missing references)
		if (LIPNHOMGGHF.FAKHAFKOBPB == 29 && LIPNHOMGGHF.BCKLOCJPIMD == 10)
		{
			if (startFoc > 0 || LIPNHOMGGHF.PIEMLEPEDFN > 0)
			{
				gVehicle.SetActive(true);
				takeOff = Mathf.MoveTowards(takeOff, 1f, 0.02f);
				gVehicle.transform.localScale = new Vector3(scale * takeOff, scale * takeOff, scale * takeOff);
				if (LIPNHOMGGHF.PIEMLEPEDFN > 0)
				{
					gVehicle.transform.position = new Vector3(Mathf.Lerp(gPinPoint[launchFoc].transform.position.x, gPinPoint[foc].transform.position.x, (float)LIPNHOMGGHF.PIEMLEPEDFN / 50f), Mathf.Lerp(gPinPoint[launchFoc].transform.position.y, gPinPoint[foc].transform.position.y, (float)LIPNHOMGGHF.PIEMLEPEDFN / 50f), 0f);
					travelA = NAEEIFNFBBO.IBHAGKMAKLE(gVehicle.transform.position.x, gVehicle.transform.position.y, gPinPoint[foc].transform.position.x, gPinPoint[foc].transform.position.y);
				}
				else
				{
					gVehicle.transform.position = gPinPoint[startFoc].transform.position;
					if (moveFoc > 0 && moveFoc != startFoc)
					{
						travelA = NAEEIFNFBBO.IBHAGKMAKLE(gPinPoint[startFoc].transform.position.x, gPinPoint[startFoc].transform.position.y, gPinPoint[moveFoc].transform.position.x, gPinPoint[moveFoc].transform.position.y);
					}
				}
			}
			else
			{
				gVehicle.SetActive(false);
			}
		}
		else if (FFCEGMEAIBP.KGPAKLDDOFA > 0)
		{
			gVehicle.SetActive(true);
			gVehicle.transform.localScale = new Vector3(scale, scale, scale);
			gVehicle.transform.position = new Vector3(gPinPoint[FFCEGMEAIBP.KGPAKLDDOFA].transform.position.x, gPinPoint[FFCEGMEAIBP.KGPAKLDDOFA].transform.position.y, 0f);
		}
		gVehicle.transform.eulerAngles = new Vector3(0f, 0f, Mathf.LerpAngle(gVehicle.transform.eulerAngles.z, 0f - travelA, 0.1f));
	}

	public static void FBIKCFADNII()
	{
		gMap = GameObject.Find("Map");
		gSea = ((Component)gMap.transform.Find("Sea")).gameObject;
		for (int i = 1; i <= no_territories; i++)
		{
			gTerritory[i] = ((Component)gMap.transform.Find(name[i])).gameObject;
			if ((Object)(object)gTerritory[i] != (Object)null)
			{
				gBorder[i] = ((Component)gTerritory[i].transform.Find("Border")).gameObject;
				gPinPoint[i] = ((Component)gTerritory[i].transform.Find("Icons")).gameObject;
				gPopulation[i] = ((Component)gPinPoint[i].transform.Find("Value")).gameObject;
				textPopulation[i] = gPopulation[i].GetComponent<Text>();
				gLike[i] = ((Component)gPinPoint[i].transform.Find("Like")).gameObject;
				textLike[i] = ((Component)gLike[i].transform.Find("Card/Message")).GetComponent<Text>();
				gDislike[i] = ((Component)gPinPoint[i].transform.Find("Dislike")).gameObject;
				textDislike[i] = ((Component)gDislike[i].transform.Find("Card/Message")).GetComponent<Text>();
			}
		}
		ALCLCFHDFLK();
		startFoc = 0;
		moveFoc = 0;
	}

	public static int NMCMEPPCPBA(int ANMBLMKJLFI)
	{
		int num = 0;
		for (int i = 1; i <= no_territories; i++)
		{
			if ((owner[i] == ANMBLMKJLFI || ANMBLMKJLFI == 0) && fans[i] > num)
			{
				num = fans[i];
			}
		}
		return num;
	}

	public static int GNMALFKDLHN(float MMBJPONJJGM, float EJOKLBHLEEJ, int OEFGCMCBLEM, int BOHOGDLIJBJ)
	{
		//IL_001c: Unknown result type (might be due to invalid IL or missing references)
		//IL_0038: Unknown result type (might be due to invalid IL or missing references)
		//IL_003d: Unknown result type (might be due to invalid IL or missing references)
		//IL_0064: Unknown result type (might be due to invalid IL or missing references)
		//IL_0080: Unknown result type (might be due to invalid IL or missing references)
		//IL_0085: Unknown result type (might be due to invalid IL or missing references)
		//IL_00c1: Unknown result type (might be due to invalid IL or missing references)
		//IL_00d7: Unknown result type (might be due to invalid IL or missing references)
		int result = OEFGCMCBLEM;
		float num = 99999f;
		for (int i = 1; i <= no_territories; i++)
		{
			float num2 = Mathf.Abs(MMBJPONJJGM - gTerritory[i].transform.position.x);
			Rect rect = gTerritory[i].GetComponent<RectTransform>().rect;
			if (!(num2 < ((Rect)(ref rect)).width / 2f * scale))
			{
				continue;
			}
			float num3 = Mathf.Abs(EJOKLBHLEEJ - gTerritory[i].transform.position.y);
			rect = gTerritory[i].GetComponent<RectTransform>().rect;
			if (num3 < ((Rect)(ref rect)).height / 2f * scale && (JNALJGECOMJ(OEFGCMCBLEM, i) > 0 || BOHOGDLIJBJ == 0 || i == OEFGCMCBLEM))
			{
				float num4 = NAEEIFNFBBO.FHPCDHIGILG(MMBJPONJJGM, EJOKLBHLEEJ, gTerritory[i].transform.position.x, gTerritory[i].transform.position.y);
				Debug.Log((object)("Search co-ords " + MMBJPONJJGM + " x " + EJOKLBHLEEJ + " inside " + name[i] + " at distance=" + num4));
				if (num4 < num)
				{
					result = i;
					num = num4;
				}
			}
		}
		return result;
	}

	public static void KHGDEBJPJON(float KPOFOJOJGDF, float AIEOAPKICPM, float IHEDIODNPFI, float HALIOKJGKDO)
	{
		float num = Mathf.Max(KPOFOJOJGDF, AIEOAPKICPM);
		float num2 = Mathf.Max(IHEDIODNPFI, HALIOKJGKDO);
		float num3 = num2 - num;
		if (num3 > 0f)
		{
			targetScale = oldScale + num2 / num / 10f;
			scrollAccel = 0f;
		}
		if (num3 < 0f)
		{
			targetScale = oldScale - num / num2 / 10f;
			scrollAccel = 0f;
		}
		if (targetScale < 0.325f)
		{
			targetScale = 0.325f;
		}
		if (targetScale > 1f)
		{
			targetScale = 1f;
		}
		scale = NAEEIFNFBBO.IFDOICDHAFC(scale, targetScale, 0.25f, 0.01f);
	}

	public static void ALCLCFHDFLK()
	{
		for (int i = 1; i <= no_territories; i++)
		{
			string text = ((float)fans[i] / 1000f).ToString("0.0");
			text = text.Replace(".0", "");
			textPopulation[i].text = text + "k";
			textLike[i].text = "We love " + DBFEEPCMHEM(like[i], 1) + "!";
			textDislike[i].text = "We hate " + DBFEEPCMHEM(dislike[i], -1) + "!";
		}
	}

	public static void HPNJJOKEKNO(int KJELLNJFNGO)
	{
		like[KJELLNJFNGO] = NAEEIFNFBBO.PMEEFNOLAGF(-1, no_likes + 1);
		if (like[KJELLNJFNGO] < 0)
		{
			like[KJELLNJFNGO] = -NAEEIFNFBBO.PMEEFNOLAGF(1, Characters.no_chars);
		}
		if (like[KJELLNJFNGO] > no_likes)
		{
			like[KJELLNJFNGO] = NAEEIFNFBBO.OMOADEKHHHO(MBLIOKEDHHB.APGCICKNCFO);
		}
		dislike[KJELLNJFNGO] = NAEEIFNFBBO.PMEEFNOLAGF(-1, no_likes + 1);
		if (dislike[KJELLNJFNGO] < 0)
		{
			dislike[KJELLNJFNGO] = -NAEEIFNFBBO.PMEEFNOLAGF(1, Characters.no_chars);
		}
		if (dislike[KJELLNJFNGO] > no_likes)
		{
			dislike[KJELLNJFNGO] = NAEEIFNFBBO.OMOADEKHHHO(MBLIOKEDHHB.APGCICKNCFO);
		}
		if (like[KJELLNJFNGO] == dislike[KJELLNJFNGO])
		{
			dislike[KJELLNJFNGO] = 0;
		}
	}

	public static void PIELJFKJFKF()
	{
		BJMGCKGNCHO bJMGCKGNCHO = HKJOAJOKOIJ.NAADDLFFIHG[HKJOAJOKOIJ.EMLDNFEIKCK];
		if (bJMGCKGNCHO.DPGGMLLEEDP() != 0f && HKJOAJOKOIJ.LMADDGDMBGB == 0f)
		{
			int num = 0;
			num = ((startFoc <= 0) ? IALIIHFMOAP(bJMGCKGNCHO.IMBKMMOCBBF, bJMGCKGNCHO.PNLIFOBMMGG, foc, 1) : IALIIHFMOAP(bJMGCKGNCHO.IMBKMMOCBBF, bJMGCKGNCHO.PNLIFOBMMGG, startFoc, 1));
			if (num > 0 && foc != num)
			{
				foc = num;
				HKJOAJOKOIJ.LMADDGDMBGB = 6f;
			}
		}
		if (LIPNHOMGGHF.BCKLOCJPIMD == 10)
		{
			if (bJMGCKGNCHO.IOIJFFLMBCH[2] + bJMGCKGNCHO.IOIJFFLMBCH[3] + bJMGCKGNCHO.IOIJFFLMBCH[4] > 0 && bJMGCKGNCHO.PBCGIACDENG() == 0)
			{
				if (bJMGCKGNCHO.DPGGMLLEEDP() != 0f)
				{
					if (foc > 0 && startFoc > 0 && foc != startFoc && foc != moveFoc)
					{
						CHLPMKEGJBJ.DNNPEAOCDOG(CHLPMKEGJBJ.ONLPNAANOAH, 1f);
						moveFoc = foc;
					}
				}
				else if (moveFoc > 0 && HKJOAJOKOIJ.EOOBMIDCKIF <= 0f)
				{
					CHLPMKEGJBJ.DNNPEAOCDOG(CHLPMKEGJBJ.ONLPNAANOAH, 1f);
					moveFoc = 0;
					foc = startFoc;
				}
				if (foc > 0 && startFoc == 0)
				{
					if (owner[foc] == Progress.fed)
					{
						CHLPMKEGJBJ.DNNPEAOCDOG(CHLPMKEGJBJ.EKGHMFKIJLP[0], 1f);
						startFoc = foc;
						takeOff = 0.5f;
					}
					else
					{
						LIPNHOMGGHF.PCAIBGPDOFI();
					}
				}
			}
			if (HKJOAJOKOIJ.EOOBMIDCKIF == 1f)
			{
				int num2 = GNMALFKDLHN(HKJOAJOKOIJ.GMCCPOAIBHC, HKJOAJOKOIJ.MINFPCEENFN, 0, 0);
				if (num2 > 0 && num2 == foc)
				{
					if (owner[foc] == Progress.fed)
					{
						CHLPMKEGJBJ.DNNPEAOCDOG(CHLPMKEGJBJ.EKGHMFKIJLP[0], 1f);
						startFoc = foc;
						takeOff = 0.5f;
					}
					else
					{
						LIPNHOMGGHF.PCAIBGPDOFI();
					}
				}
			}
			if (HKJOAJOKOIJ.EOOBMIDCKIF > 0f && startFoc > 0)
			{
				foc = GNMALFKDLHN(HKJOAJOKOIJ.GMCCPOAIBHC, HKJOAJOKOIJ.MINFPCEENFN, startFoc, 1);
				Debug.Log((object)("moveFoc=" + name[moveFoc]));
				moveFoc = foc;
			}
			if (HKJOAJOKOIJ.EOOBMIDCKIF <= 0f && bJMGCKGNCHO.HPOKFBBGEBG() == 0f)
			{
				if (startFoc > 0 && moveFoc > 0 && moveFoc != startFoc)
				{
					CHLPMKEGJBJ.DNNPEAOCDOG(CHLPMKEGJBJ.EKGHMFKIJLP[1], 1f);
					scrollAccel = 1f;
					launchFoc = startFoc;
					Progress.territory[Progress.date] = foc;
					LIPNHOMGGHF.PIEMLEPEDFN = 1;
				}
				startFoc = 0;
				moveFoc = 0;
			}
		}
		else
		{
			startFoc = 0;
			moveFoc = 0;
		}
		if (HKJOAJOKOIJ.EOOBMIDCKIF < 0f && HKJOAJOKOIJ.EOOBMIDCKIF > -15f)
		{
			int num3 = GNMALFKDLHN(HKJOAJOKOIJ.OLGCBGHOKDA, HKJOAJOKOIJ.NAHLPJKCPAO, 0, 0);
			int num4 = GNMALFKDLHN(HKJOAJOKOIJ.GMCCPOAIBHC, HKJOAJOKOIJ.MINFPCEENFN, 0, 0);
			if (num3 > 0 && num3 == num4)
			{
				foc = num3;
			}
		}
		if (foc != oldFoc)
		{
			CHLPMKEGJBJ.DNNPEAOCDOG(CHLPMKEGJBJ.ONLPNAANOAH, 1f);
			oldFoc = foc;
			scrollAccel = 1f;
		}
	}

	public static string DBFEEPCMHEM(int OGPEJMGFEJJ, int HDGKGKBOHJN)
	{
		string result = "Topic " + OGPEJMGFEJJ;
		if (OGPEJMGFEJJ < 0)
		{
			result = Characters.c[-OGPEJMGFEJJ].name;
		}
		if (OGPEJMGFEJJ > 200)
		{
			result = NAEEIFNFBBO.GLIHJCLCJNL(MBLIOKEDHHB.DDIJBPJLEBF(OGPEJMGFEJJ));
		}
		if (OGPEJMGFEJJ == 1)
		{
			result = "gore";
		}
		if (OGPEJMGFEJJ == 2)
		{
			result = "weapons";
		}
		if (OGPEJMGFEJJ == 3)
		{
			result = "furniture";
		}
		if (OGPEJMGFEJJ == 4)
		{
			result = "explosions";
		}
		if (OGPEJMGFEJJ == 5)
		{
			result = "fire";
		}
		if (OGPEJMGFEJJ == 6)
		{
			result = ((HDGKGKBOHJN >= 0) ? "hot tags" : "tag teams");
		}
		if (OGPEJMGFEJJ == 7)
		{
			result = "women";
		}
		if (OGPEJMGFEJJ == 8)
		{
			result = "promos";
		}
		if (OGPEJMGFEJJ == 9)
		{
			result = "near falls";
		}
		if (OGPEJMGFEJJ == 10)
		{
			result = "finishers";
		}
		if (OGPEJMGFEJJ == 11)
		{
			result = "intruders";
		}
		if (OGPEJMGFEJJ == 12)
		{
			result = "barbed wire";
		}
		if (OGPEJMGFEJJ == 13)
		{
			result = "cages";
		}
		if (OGPEJMGFEJJ == 14)
		{
			result = "reversals";
		}
		if (OGPEJMGFEJJ == 15)
		{
			result = "botches";
		}
		if (OGPEJMGFEJJ == 16)
		{
			result = "injuries";
		}
		if (OGPEJMGFEJJ == 17)
		{
			result = "time limits";
		}
		if (OGPEJMGFEJJ == 18)
		{
			result = "giants";
		}
		if (OGPEJMGFEJJ == 19)
		{
			result = ((HDGKGKBOHJN >= 0) ? "high flyers" : "vanilla midgets");
		}
		if (OGPEJMGFEJJ == 20)
		{
			result = "body builders";
		}
		if (OGPEJMGFEJJ == 21)
		{
			result = "referees";
		}
		if (OGPEJMGFEJJ == 22)
		{
			result = "managers";
		}
		if (OGPEJMGFEJJ == 23)
		{
			result = "high spots";
		}
		if (OGPEJMGFEJJ == 24)
		{
			result = "strikes";
		}
		if (OGPEJMGFEJJ == 25)
		{
			result = "holds";
		}
		if (OGPEJMGFEJJ == 26)
		{
			result = "Faces";
		}
		if (OGPEJMGFEJJ == 27)
		{
			result = "Heels";
		}
		if (OGPEJMGFEJJ == 28)
		{
			result = "feuds";
		}
		if (OGPEJMGFEJJ == 29)
		{
			result = "count outs";
		}
		if (OGPEJMGFEJJ == 30)
		{
			result = "busy matches";
		}
		if (OGPEJMGFEJJ == 31)
		{
			result = ((HDGKGKBOHJN >= 0) ? "hot crowds" : "noisy crowds");
		}
		if (OGPEJMGFEJJ == 32)
		{
			result = "ticket prices";
		}
		return result;
	}

	public static int IALIIHFMOAP(float JADDGDGNJEE, float MHEBLIIFIFH, int OEFGCMCBLEM, int BOHOGDLIJBJ)
	{
		//IL_0021: Unknown result type (might be due to invalid IL or missing references)
		//IL_0039: Unknown result type (might be due to invalid IL or missing references)
		//IL_006b: Unknown result type (might be due to invalid IL or missing references)
		//IL_0084: Unknown result type (might be due to invalid IL or missing references)
		int result = OEFGCMCBLEM;
		float num = 99999f;
		float num2 = 0f;
		float num3 = 90f;
		float x = gPinPoint[OEFGCMCBLEM].transform.position.x;
		float y = gPinPoint[OEFGCMCBLEM].transform.position.y;
		for (int i = 1; i <= no_territories; i++)
		{
			if (JNALJGECOMJ(OEFGCMCBLEM, i) <= 0 && BOHOGDLIJBJ != 0)
			{
				continue;
			}
			float x2 = gPinPoint[i].transform.position.x;
			float y2 = gPinPoint[i].transform.position.y;
			float num4 = NAEEIFNFBBO.FHPCDHIGILG(x, y, x2, y2);
			if (OEFGCMCBLEM > 0)
			{
				float num5 = NAEEIFNFBBO.IBHAGKMAKLE(x, y, x + JADDGDGNJEE, y + MHEBLIIFIFH);
				float num6 = NAEEIFNFBBO.IBHAGKMAKLE(x, y, x2, y2);
				if (OEFGCMCBLEM == 6 && i == 2)
				{
					num4 /= 2f;
				}
				if (OEFGCMCBLEM == 6 && i == 3)
				{
					num6 = 0f;
					num4 /= 2f;
				}
				if (OEFGCMCBLEM == 16 && i == 19)
				{
					num4 /= 2f;
				}
				if (OEFGCMCBLEM == 16 && i == 20)
				{
					num6 = 0f;
					num4 /= 2f;
				}
				if (OEFGCMCBLEM == 17 && i == 19)
				{
					num6 = 0f;
				}
				if (OEFGCMCBLEM == 18 && i == 21)
				{
					num4 /= 2f;
				}
				if (OEFGCMCBLEM == 19 && i == 17)
				{
					num6 = -135f;
				}
				if (OEFGCMCBLEM == 19 && i == 18)
				{
					num6 = 180f;
				}
				if (OEFGCMCBLEM == 21 && i == 22)
				{
					num4 /= 2f;
				}
				if (OEFGCMCBLEM == 21 && i == 30)
				{
					num4 /= 2f;
				}
				if (OEFGCMCBLEM == 21 && i == 31)
				{
					num4 /= 2f;
				}
				if (OEFGCMCBLEM == 22 && i == 23)
				{
					num4 /= 2f;
				}
				if (OEFGCMCBLEM == 22 && i == 26)
				{
					num6 = 135f;
					num4 /= 2f;
				}
				if (OEFGCMCBLEM == 23 && i == 26)
				{
					num6 = -135f;
				}
				if (OEFGCMCBLEM == 24 && i == 23)
				{
					num6 = 0f;
					num4 /= 4f;
				}
				if (OEFGCMCBLEM == 24 && i == 26)
				{
					num6 = -135f;
					num4 /= 2f;
				}
				if (OEFGCMCBLEM == 24 && i == 41)
				{
					num6 = 180f;
				}
				if (OEFGCMCBLEM == 26 && i == 22)
				{
					num6 = 30f;
					num4 /= 2f;
				}
				if (OEFGCMCBLEM == 26 && i == 23)
				{
					num6 = 60f;
					num4 /= 2f;
				}
				if (OEFGCMCBLEM == 29 && i == 21)
				{
					num6 = -45f;
					num4 /= 2f;
				}
				if (OEFGCMCBLEM == 30 && i == 21)
				{
					num6 = -45f;
					num4 /= 2f;
				}
				if (OEFGCMCBLEM == 30 && i == 28)
				{
					num6 = 0f;
				}
				if (OEFGCMCBLEM == 32 && i == 31)
				{
					num6 = 0f;
				}
				if (OEFGCMCBLEM == 42 && i == 39)
				{
					num6 = -80f;
				}
				num2 = Mathf.DeltaAngle(num5, num6);
				num2 = Mathf.Abs(num2);
			}
			if (num2 < num3 && i != OEFGCMCBLEM)
			{
				Debug.Log((object)("angleDifference=" + num2 + " to " + name[i]));
				Debug.Log((object)("Distance to " + name[i] + " = " + num4));
				num4 *= (num2 + 20f) / 2f;
				if (num4 < num && i != OEFGCMCBLEM)
				{
					result = i;
					num = num4;
				}
			}
		}
		return result;
	}
}

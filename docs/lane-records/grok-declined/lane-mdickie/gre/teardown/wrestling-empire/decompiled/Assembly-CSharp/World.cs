using System;
using UnityEngine;

[Serializable]
public static class World
{
	public static int[] library;

	public static int libraryFoc = 0;

	public static int no_locations = 55;

	public static int location = 1;

	public static int oldLocation;

	public static float ground = 0f;

	public static float ceiling = 30f;

	public static float farNorth;

	public static float farSouth;

	public static float farEast;

	public static float farWest;

	public static float camNorth = 50f;

	public static float camSouth = -50f;

	public static float camEast = 50f;

	public static float camWest = -50f;

	public static int no_baskets;

	public static GameObject[] gBasket;

	public static SkinnedMeshRenderer[] basketNet;

	public static float[] basketSwish;

	public static GameObject gWater;

	public static GameObject gRain;

	public static GameObject gSnow;

	public static int weather;

	public static float waterDefault = 0f;

	public static float waterLevel = waterDefault;

	public static float waterOffset = 0f;

	public static float floodLevel;

	public static float floodTarget;

	public static Color waterColour = new Color(0.85f, 0.925f, 1f);

	public static GameObject gVehicle;

	public static GameObject gVehicleDoorsLeft;

	public static GameObject gVehicleDoorsRight;

	public static float vehiclePosition;

	public static float vehicleTarget;

	public static float vehicleAccel;

	public static float vehicleDoors;

	public static GameObject[] gMap;

	public static float mapVersion = 2f;

	public static Transform[] gScreen;

	public static GameObject gLight;

	public static Light gBulb;

	public static int lightSetting;

	public static int lightDefault;

	public static int lightsMin = -4;

	public static int lightsMax = 9;

	public static int lightOverrideSetting;

	public static int lightOverrideTim;

	public static Color lightColour;

	public static Color lightTarget;

	public static Color bulbColour;

	public static Color bulbTarget;

	public static float bulbBright = 0.6f;

	public static float bulbTargetBright;

	public static Vector3 lightPosition;

	public static Vector3 lightTargetPosition;

	public static Vector3 lightAngle;

	public static Vector3 lightTargetAngle;

	public static float lightSpeed = 1f;

	public static float lightSources = 0f;

	public static float lightOldSources = 0f;

	public static int fog;

	public static GameObject gArena;

	public static int arenaShape = 3;

	public static int arenaBarriers = 1;

	public static Animator arenaAnimator;

	public static float crowdSize = 1f;

	public static int[] crowdTexture = new int[28];

	public static int ringPreset = 1;

	public static int no_rings = 16;

	public static int ringShape = 1;

	public static int no_sides = 4;

	public static GameObject gRing;

	public static GameObject gCanvas;

	public static GameObject gApron;

	public static GameObject gPosts;

	public static GameObject gSupports;

	public static GameObject gPads;

	public static GameObject gMat;

	public static int ringCanvas = 2;

	public static int ringApron = 1;

	public static int ringPosts = 1;

	public static int ringPads = 3;

	public static int ringMat = 2;

	public static float[] ringColourR = new float[6] { 1f, 1f, 1f, 1f, 1f, 1f };

	public static float[] ringColourG = new float[6] { 1f, 1f, 1f, 1f, 1f, 1f };

	public static float[] ringColourB = new float[6] { 1f, 1f, 1f, 1f, 1f, 1f };

	public static float ringSize = 0.9f;

	public static float ringGround = 10.5f;

	public static float ringMiddle = 16.85f;

	public static float ringTop = 20.85f;

	public static Animator ringAnimator;

	public static int ringAnim;

	public static float ringAnimTim;

	public static float ringFrame;

	public static float ringTransition;

	public static int ringRopes;

	public static int no_ropes = 4;

	public static int cyc;

	public static GameObject[] gRope;

	public static float[] ropeX;

	public static float[] ropeY;

	public static float[] ropeZ;

	public static float[] ropeA;

	public static int[] ropeTexture = new int[4];

	public static Animator[] ropeAnimator;

	public static int[] ropeAnim;

	public static float[] ropeAnimTim;

	public static float[] ropeFrame;

	public static float[] ropeTransition;

	public static float[] cornerX = new float[4];

	public static float[] cornerZ = new float[4];

	public static float[] cornerA = new float[4];

	public static int arenaCage;

	public static GameObject[] gCage;

	public static float[] cageX;

	public static float[] cageY;

	public static float[] cageZ;

	public static Animator[] cageAnimator;

	public static int[] cageAnim;

	public static int[] cageAnimTim;

	public static float[] cageFrame;

	public static float[] cageTransition;

	public static float cageTop;

	public static string CIHOMEHEECL(int DHONCJINBMN, string DOEEMNKCGCA = "")
	{
		string text = "Location " + DHONCJINBMN;
		if (DHONCJINBMN == -2)
		{
			text = "Epic Arena";
		}
		if (DHONCJINBMN == -1)
		{
			text = "Indoor Arena";
		}
		if (DHONCJINBMN == 0)
		{
			text = "Outdoor Arena";
		}
		if (DHONCJINBMN == 1)
		{
			text = "Classic Arena";
		}
		if (DHONCJINBMN <= 1 && (DOEEMNKCGCA == "the" || NAEEIFNFBBO.CBMHGKFFHJE == 1))
		{
			text = "Arena";
		}
		if (DHONCJINBMN == 2)
		{
			text = ((!(DOEEMNKCGCA == "the")) ? "Backstage" : "Backstage Area");
		}
		if (DHONCJINBMN == 3)
		{
			text = "Office";
		}
		if (DHONCJINBMN == 4)
		{
			text = "Studio";
		}
		if (DHONCJINBMN == 5)
		{
			text = "Gym";
		}
		if (DHONCJINBMN == 6)
		{
			text = "Toilet";
		}
		if (DHONCJINBMN == 7)
		{
			text = "Barber Shop";
		}
		if (DHONCJINBMN == 8)
		{
			text = "Bar";
		}
		if (DHONCJINBMN == 9)
		{
			text = "Subway";
		}
		if (DHONCJINBMN == 10)
		{
			text = "Street";
		}
		if (DHONCJINBMN == 11)
		{
			text = "Train";
		}
		if (DHONCJINBMN == 12)
		{
			text = "Hospital";
		}
		if (DHONCJINBMN == 13)
		{
			text = "Hotel";
		}
		if (DHONCJINBMN == 14)
		{
			text = "Cemetery";
		}
		if (DHONCJINBMN == 15)
		{
			text = "Plane";
		}
		if (DHONCJINBMN == 16)
		{
			text = "Airport";
		}
		if (DHONCJINBMN == 17)
		{
			text = "Cinema";
		}
		if (DHONCJINBMN == 18)
		{
			text = "Beach Resort";
		}
		if (DHONCJINBMN == 19)
		{
			text = "Swimming Pool";
		}
		if (DHONCJINBMN == 20)
		{
			text = "Court";
		}
		if (DHONCJINBMN == 21)
		{
			text = "Press Conference";
		}
		if (DHONCJINBMN == 22)
		{
			text = "Junction";
		}
		if (DHONCJINBMN == 23)
		{
			text = "Forest";
		}
		if (DHONCJINBMN == 24)
		{
			text = "Suburbs";
		}
		if (DHONCJINBMN == 25)
		{
			text = "House";
		}
		if (DHONCJINBMN == 26)
		{
			text = "Basketball Court";
		}
		if (DHONCJINBMN == 27)
		{
			text = "TV Studio";
		}
		if (DHONCJINBMN == 39)
		{
			text = "Bus";
		}
		if (DHONCJINBMN == 40)
		{
			text = "Arcade";
		}
		if (DHONCJINBMN == 49)
		{
			text = "Trailer Park";
		}
		if (DHONCJINBMN == 50)
		{
			text = "Grocery Store";
		}
		if (DHONCJINBMN == 51)
		{
			text = "Clothes Store";
		}
		if (DHONCJINBMN == 52)
		{
			text = "Sports Store";
		}
		if (DHONCJINBMN == 53)
		{
			text = "Hardware Store";
		}
		if (DHONCJINBMN == 54)
		{
			text = "Technology Store";
		}
		if (DHONCJINBMN == 55)
		{
			text = "Trailer";
		}
		if (DOEEMNKCGCA != "")
		{
			text = DOEEMNKCGCA + " " + text.ToLower();
		}
		return text;
	}

	public static void DGJPEPJGIAN()
	{
		for (int i = 1; i <= no_sides; i++)
		{
			if (cageAnim[i] == 0)
			{
				cageFrame[i] = 0f;
				cageTransition[i] = 24f;
			}
			if (cageAnim[i] > 0)
			{
				int num = 0;
				int num2 = 1;
				if (cageAnim[i] == 1)
				{
					num = 1;
					num2 = 2;
				}
				if (cageAnim[i] == 2)
				{
					num = 3;
					num2 = 4;
				}
				if (cageAnim[i] == 3)
				{
					num = 5;
					num2 = 6;
				}
				if (cageAnim[i] == 11)
				{
					num = 2;
					num2 = 1;
				}
				if (cageAnim[i] == 12)
				{
					num = 4;
					num2 = 3;
				}
				if (cageAnim[i] == 13)
				{
					num = 6;
					num2 = 5;
				}
				if (cageAnimTim[i] < 10)
				{
					cageFrame[i] = num;
					cageTransition[i] = 6f;
				}
				if (cageAnimTim[i] >= 10 && cageAnimTim[i] < 20)
				{
					cageFrame[i] = num2;
					cageTransition[i] = 6f;
				}
				if (cageAnimTim[i] >= 21 && cageAnimTim[i] < 31)
				{
					cageFrame[i] = num;
					cageTransition[i] = 12f;
				}
				if (cageAnimTim[i] >= 32 && cageAnimTim[i] < 42)
				{
					cageFrame[i] = num2;
					cageTransition[i] = 12f;
				}
				if (cageAnimTim[i] >= 46 && cageAnimTim[i] < 57)
				{
					cageFrame[i] = num;
					cageTransition[i] = 24f;
				}
				if (cageAnimTim[i] >= 57 && cageAnimTim[i] < 68)
				{
					cageFrame[i] = num2;
					cageTransition[i] = 24f;
				}
				if (cageAnimTim[i] >= 68 && cageAnimTim[i] < 79)
				{
					cageFrame[i] = num;
					cageTransition[i] = 48f;
				}
				if (cageAnimTim[i] >= 79 && cageAnimTim[i] < 90)
				{
					cageFrame[i] = num2;
					cageTransition[i] = 48f;
				}
				if (cageAnimTim[i] >= 90 && cageAnimTim[i] < 101)
				{
					cageFrame[i] = num;
					cageTransition[i] = 96f;
				}
				if (cageAnimTim[i] >= 101 && cageAnimTim[i] < 112)
				{
					cageFrame[i] = num2;
					cageTransition[i] = 96f;
				}
				if (cageAnimTim[i] >= 112)
				{
					cageAnim[i] = 0;
					cageAnimTim[i] = 0;
				}
			}
			if (cageAnim[i] <= 0 || cageTransition[i] > 24f)
			{
				if (ringFrame == 1f)
				{
					cageFrame[i] = 1f;
					cageTransition[i] = ringTransition * 1f;
					cageAnim[i] = 0;
				}
				if (ringFrame == 3f)
				{
					cageFrame[i] = 2f;
					cageTransition[i] = ringTransition * 1f;
					cageAnim[i] = 0;
				}
			}
			float num3 = 6f;
			float normalizedTransitionDuration = 1f / num3 * (cageTransition[i] * MBLIOKEDHHB.GJGFOKOEANG);
			cageAnimator[i].CrossFade("Frames", normalizedTransitionDuration, 0, cageFrame[i] / num3);
			cageAnimTim[i]++;
		}
	}

	public static void LCKBDNEOBFE(int PLFGKLGCOMD, string CMECDGMCMLC, Material AFFJPPCGHLN)
	{
		gRope[PLFGKLGCOMD].transform.Find(CMECDGMCMLC + "01").gameObject.GetComponent<Renderer>().sharedMaterial = AFFJPPCGHLN;
		gRope[PLFGKLGCOMD].transform.Find(CMECDGMCMLC + "01/" + CMECDGMCMLC + "02").gameObject.GetComponent<Renderer>().sharedMaterial = AFFJPPCGHLN;
		gRope[PLFGKLGCOMD].transform.Find(CMECDGMCMLC + "01/" + CMECDGMCMLC + "02/" + CMECDGMCMLC + "03").gameObject.GetComponent<Renderer>().sharedMaterial = AFFJPPCGHLN;
		gRope[PLFGKLGCOMD].transform.Find(CMECDGMCMLC + "01/" + CMECDGMCMLC + "02/" + CMECDGMCMLC + "03/" + CMECDGMCMLC + "04").gameObject.GetComponent<Renderer>().sharedMaterial = AFFJPPCGHLN;
	}

	public static float MBODMLMEHEP(float MMBJPONJJGM, float EJOKLBHLEEJ, float FNFJENPGCHM)
	{
		float result = ceiling;
		if (location == 8 && MMBJPONJJGM > 45f && FNFJENPGCHM > -12f)
		{
			result = 60f;
		}
		if (location == 9 && FNFJENPGCHM > -10f && FNFJENPGCHM < 10f && (MMBJPONJJGM < -100f || MMBJPONJJGM > 124f))
		{
			result = 60f;
		}
		if (location == 16 && ((FNFJENPGCHM > -78f && FNFJENPGCHM < -48f) || (FNFJENPGCHM > 48f && FNFJENPGCHM < 78f)))
		{
			result = 40f;
		}
		if (location == 25 && FNFJENPGCHM > -2f && FNFJENPGCHM < 20f)
		{
			result = 17f;
		}
		return result;
	}

	public static void DKGHLEGHEBE(int KJELLNJFNGO)
	{
		if (gCage == null || KJELLNJFNGO >= gCage.Length || !(gCage[KJELLNJFNGO] != null))
		{
			return;
		}
		float num = 33.41f * ringSize;
		if (no_sides == 4)
		{
			gCage[KJELLNJFNGO].transform.localScale = new Vector3(17f * ringSize, 17f * ringSize, 17f * ringSize);
			cageY[KJELLNJFNGO] = ringGround + 1.27f * ringSize;
			if (KJELLNJFNGO == 1)
			{
				cageX[KJELLNJFNGO] = 0f;
				cageZ[KJELLNJFNGO] = num;
			}
			if (KJELLNJFNGO == 2)
			{
				cageX[KJELLNJFNGO] = num;
				cageZ[KJELLNJFNGO] = 0f;
			}
			if (KJELLNJFNGO == 3)
			{
				cageX[KJELLNJFNGO] = 0f;
				cageZ[KJELLNJFNGO] = 0f - num;
			}
			if (KJELLNJFNGO == 4)
			{
				cageX[KJELLNJFNGO] = 0f - num;
				cageZ[KJELLNJFNGO] = 0f;
			}
		}
		if (no_sides == 6)
		{
			gCage[KJELLNJFNGO].transform.localScale = new Vector3(9.8f * ringSize, 14f * ringSize, 17f * ringSize);
			cageY[KJELLNJFNGO] = ringGround + 0.85f * ringSize;
			num = 33.3f * ringSize;
			cageX[KJELLNJFNGO] = NAEEIFNFBBO.PDOBPEFCMCK(ropeA[KJELLNJFNGO], 0f - num);
			cageZ[KJELLNJFNGO] = NAEEIFNFBBO.GPMMBFPCFFL(ropeA[KJELLNJFNGO], 0f - num);
		}
		gCage[KJELLNJFNGO].transform.position = new Vector3(cageX[KJELLNJFNGO], cageY[KJELLNJFNGO], cageZ[KJELLNJFNGO]);
	}

	public static int AHMNGKNJHNA()
	{
		int result = 0;
		if (NAEEIFNFBBO.CBMHGKFFHJE == 1)
		{
			if (Progress.hours > Progress.callTime && mapVersion < 2f)
			{
				result = 13;
			}
			if (Progress.show[Progress.date] > 0 && Progress.hours == Progress.callTime - 1)
			{
				result = ((Progress.FAIIMBCHEAG() < 2) ? 2 : 21);
			}
			if (Characters.c[Characters.star].injury != 0)
			{
				result = 12;
			}
			if (Characters.c[Characters.star].toilet != 0)
			{
				result = 6;
			}
			if (Progress.show[Progress.date] > 0 && Progress.hours == Progress.callTime)
			{
				result = 1;
			}
			if (Progress.show[Progress.date] == 6 && Progress.hours == Progress.callTime - 3)
			{
				result = 14;
			}
		}
		return result;
	}

	public static float MNCIAPLCFDM()
	{
		float num = 1f;
		float num2 = Mathf.Abs(farEast - farWest);
		float num3 = Mathf.Abs(farNorth - farSouth);
		float num4 = num2;
		if (num3 < num2)
		{
			num4 = num3;
		}
		if (num4 < 90f)
		{
			num *= num4 / 90f;
		}
		if (num < 0.7f)
		{
			num = 0f;
		}
		if (location == 8 && num > 0.8f)
		{
			num = 0.8f;
		}
		if (location == 6 || (location >= 17 && location <= 21) || location == 27)
		{
			num = 0f;
		}
		if (ceiling - ground < 25f)
		{
			num = 0f;
		}
		return num;
	}

	public static void BNIAGHOEDHA()
	{
		Debug.Log("Measuring ring for no_sides=" + no_sides + " from ringShape=" + ringShape);
		cornerX = new float[no_sides + 1];
		cornerZ = new float[no_sides + 1];
		cornerA = new float[no_sides + 1];
		float num = 27.5f * ringSize;
		if (no_sides == 4)
		{
			cornerX[1] = num;
			cornerZ[1] = num;
			cornerA[1] = 225f;
			cornerX[2] = num;
			cornerZ[2] = 0f - num;
			cornerA[2] = 315f;
			cornerX[3] = 0f - num;
			cornerZ[3] = 0f - num;
			cornerA[3] = 45f;
			cornerX[4] = 0f - num;
			cornerZ[4] = num;
			cornerA[4] = 135f;
		}
		if (no_sides == 6)
		{
			float num2 = 16f * ringSize;
			float num3 = 28f * ringSize;
			cornerA[1] = 210f;
			cornerX[1] = num2;
			cornerZ[1] = num3;
			cornerA[2] = 270f;
			cornerX[2] = 32f * ringSize;
			cornerZ[2] = 0f;
			cornerA[3] = 330f;
			cornerX[3] = num2;
			cornerZ[3] = 0f - num3;
			cornerA[4] = 30f;
			cornerX[4] = 0f - num2;
			cornerZ[4] = 0f - num3;
			cornerA[5] = 90f;
			cornerX[5] = -32f * ringSize;
			cornerZ[5] = 0f;
			cornerA[6] = 150f;
			cornerX[6] = 0f - num2;
			cornerZ[6] = num3;
		}
		ropeX = new float[no_sides + 1];
		ropeY = new float[no_sides + 1];
		ropeZ = new float[no_sides + 1];
		ropeA = new float[no_sides + 1];
		num = 27.75f * ringSize;
		for (cyc = 1; cyc <= no_sides; cyc++)
		{
			ropeY[cyc] = ringGround + 6.5f;
			if (no_sides == 4)
			{
				if (cyc == 1)
				{
					ropeX[cyc] = 0f;
					ropeZ[cyc] = num;
					ropeA[cyc] = 180f;
				}
				if (cyc == 2)
				{
					ropeX[cyc] = num;
					ropeZ[cyc] = 0f;
					ropeA[cyc] = 270f;
				}
				if (cyc == 3)
				{
					ropeX[cyc] = 0f;
					ropeZ[cyc] = 0f - num;
					ropeA[cyc] = 0f;
				}
				if (cyc == 4)
				{
					ropeX[cyc] = 0f - num;
					ropeZ[cyc] = 0f;
					ropeA[cyc] = 90f;
				}
			}
			if (no_sides == 6)
			{
				if (cyc == 1)
				{
					ropeA[cyc] = 180f;
				}
				if (cyc == 2)
				{
					ropeA[cyc] = 240f;
				}
				if (cyc == 3)
				{
					ropeA[cyc] = 300f;
				}
				if (cyc == 4)
				{
					ropeA[cyc] = 0f;
				}
				if (cyc == 5)
				{
					ropeA[cyc] = 60f;
				}
				if (cyc == 6)
				{
					ropeA[cyc] = 120f;
				}
				ropeX[cyc] = NAEEIFNFBBO.PDOBPEFCMCK(ropeA[cyc], 0f - num);
				ropeZ[cyc] = NAEEIFNFBBO.GPMMBFPCFFL(ropeA[cyc], 0f - num);
			}
		}
	}

	public static void KINBPOGFAML(int ANMBLMKJLFI = 0)
	{
		ringColourR = new float[6] { 1f, 1f, 1f, 1f, 1f, 1f };
		ringColourG = new float[6] { 1f, 1f, 1f, 1f, 1f, 1f };
		ringColourB = new float[6] { 1f, 1f, 1f, 1f, 1f, 1f };
		ringShape = 1;
		ringSize = 0.9f;
		arenaCage = 0;
		if (ringPreset == 0)
		{
			ringShape = 0;
		}
		if (ringPreset <= 1)
		{
			ringRopes = 6;
			ringCanvas = 0;
			ringApron = 1;
			ringPosts = 1;
			ringPads = 1;
			ringMat = 3;
		}
		if (ringPreset == 2)
		{
			ringRopes = 5;
			ringCanvas = 1;
			ringApron = 2;
			ringPosts = 1;
			ringPads = 1;
			ringMat = 1;
			ringSize = 0.95f;
		}
		if (ringPreset == 3)
		{
			ringRopes = 1;
			ringCanvas = 0;
			ringApron = 2;
			ringPosts = 2;
			ringPads = 3;
			ringMat = 1;
			ringSize = 0.95f;
		}
		if (ringPreset == 4)
		{
			ringRopes = 2;
			ringCanvas = 0;
			ringApron = 2;
			ringPosts = 1;
			ringPads = 3;
			ringMat = 1;
			ringSize = 0.95f;
		}
		if (ringPreset == 5)
		{
			ringRopes = 3;
			ringCanvas = 0;
			ringApron = 2;
			ringPosts = 1;
			ringPads = 3;
			ringMat = 2;
			ringSize = 0.95f;
		}
		if (ringPreset == 6)
		{
			ringRopes = 10;
			ringCanvas = 2;
			ringMat = 2;
			ringSize = 0.95f;
			ringApron = -2;
			ringColourR[2] = 0.25f;
			ringColourG[2] = 0.4f;
			ringColourB[2] = 0.75f;
			ringPosts = 2;
			ringColourR[3] = 0.25f;
			ringColourG[3] = 0.4f;
			ringColourB[3] = 0.75f;
			ringPads = 4;
			ringColourR[4] = 0.2f;
			ringColourG[4] = 0.3f;
			ringColourB[4] = 0.5f;
		}
		if (ringPreset == 7)
		{
			ringRopes = NAEEIFNFBBO.PMEEFNOLAGF(13, 14);
			ringCanvas = 2;
			ringMat = 2;
			ringApron = -2;
			ringColourR[2] = 0.25f;
			ringColourG[2] = 0.4f;
			ringColourB[2] = 0.75f;
			ringPosts = 1;
			ringColourR[3] = 1f;
			ringColourG[3] = 1f;
			ringColourB[3] = 1f;
			ringPads = 2;
			ringColourR[4] = 1f;
			ringColourG[4] = 0.9f;
			ringColourB[4] = 0.1f;
		}
		if (ringPreset == 8)
		{
			ringRopes = 4;
			ringCanvas = 0;
			ringMat = 1;
			ringApron = 2;
			ringPosts = 1;
			ringPads = 2;
			ringColourR[4] = 0.8f;
			ringColourG[4] = 0.2f;
			ringColourB[4] = 0.2f;
		}
		if (ringPreset == 9)
		{
			ringRopes = 4;
			ringCanvas = 2;
			ringMat = 2;
			ringApron = -2;
			ringColourR[2] = 1f;
			ringColourG[2] = 1f;
			ringColourB[2] = 1f;
			ringPosts = 2;
			ringPads = 2;
		}
		if (ringPreset == 10)
		{
			ringRopes = 4;
			ringCanvas = 2;
			ringMat = 2;
			ringApron = -2;
			ringColourR[2] = 1f;
			ringColourG[2] = 1f;
			ringColourB[2] = 1f;
			ringPosts = 2;
			ringColourR[3] = 0.25f;
			ringColourG[3] = 0.35f;
			ringColourB[3] = 0.6f;
			ringPads = 2;
			ringColourR[4] = 0.8f;
			ringColourG[4] = 0.2f;
			ringColourB[4] = 0.2f;
		}
		if (ringPreset == 11)
		{
			ringRopes = 15;
			ringCanvas = 3;
			ringApron = 2;
			ringPosts = 1;
			ringPads = 3;
			ringMat = 2;
			ringShape = 2;
			ringSize = 0.95f;
		}
		if (ringPreset == 12)
		{
			ringRopes = NAEEIFNFBBO.PMEEFNOLAGF(11, 12);
			ringCanvas = 0;
			ringApron = 2;
			ringPosts = 1;
			ringPads = 3;
			ringMat = 2;
		}
		if (ringPreset == 13)
		{
			ringRopes = 4;
			ringCanvas = 2;
			ringApron = 2;
			ringPosts = 1;
			ringPads = 1;
			ringMat = 1;
		}
		if (ringPreset == 14)
		{
			ringRopes = 4;
			ringCanvas = -1;
			ringApron = 2;
			ringPosts = 1;
			ringPads = 1;
			ringMat = 1;
		}
		if (ringPreset == 15)
		{
			ringCanvas = -1;
			ringApron = 2;
			ringPosts = 1;
			ringPads = 1;
			ringMat = 1;
			ringRopes = 0;
			arenaCage = 3;
			ringShape = 2;
			ringSize = 0.95f;
		}
		if (ringPreset == 16)
		{
			ringRopes = 2;
			ringCanvas = 3;
			ringApron = 2;
			ringPosts = 1;
			ringPads = 3;
			ringMat = 1;
			ringShape = 2;
			ringSize = 0.95f;
		}
		FIPPFDFLBLL(ANMBLMKJLFI);
	}

	public static int HGDGBEPEKEB(int HJANGKEJCJE = 0)
	{
		int result = 0;
		if (HJANGKEJCJE == 4 || HJANGKEJCJE == 5 || HJANGKEJCJE == 7 || HJANGKEJCJE == 8 || HJANGKEJCJE == 12 || HJANGKEJCJE == 17 || HJANGKEJCJE == 21)
		{
			result = 1;
		}
		if (HJANGKEJCJE >= 50 && HJANGKEJCJE <= 59)
		{
			result = 1;
		}
		return result;
	}

	public static void PANFNBJABEK(int CDFLOIFGILH = 0)
	{
		Debug.Log("Refurbishing locations...");
		for (int i = 1; i <= no_locations; i++)
		{
			if (COMEDPJDBKM(i) > 0)
			{
				HAPFAOIMGOL.DFJPIIBOEME(i, CDFLOIFGILH);
			}
		}
		if (JFLEBEBCGFA.LOHDDEFHOIF != null)
		{
			JFLEBEBCGFA.MPNKBGNOJGO();
		}
	}

	public static void MDJMMGCBBFM(int EJDHFNIJFHI = 0)
	{
		Debug.Log("Loading cage with no_sides=" + no_sides + " replace=" + EJDHFNIJFHI);
		if (EJDHFNIJFHI > 0 && gCage != null)
		{
			for (cyc = 1; cyc < gCage.Length; cyc++)
			{
				UnityEngine.Object.Destroy(gCage[cyc]);
			}
		}
		gCage = new GameObject[no_sides + 1];
		cageX = new float[no_sides + 1];
		cageY = new float[no_sides + 1];
		cageZ = new float[no_sides + 1];
		cageAnimator = new Animator[no_sides + 1];
		cageAnim = new int[no_sides + 1];
		cageAnimTim = new int[no_sides + 1];
		cageFrame = new float[no_sides + 1];
		cageTransition = new float[no_sides + 1];
		if (arenaCage > 0)
		{
			gCage[0] = Resources.Load("World/Rings/Cage_Wall" + arenaCage.ToString("00")) as GameObject;
		}
		else
		{
			gCage[0] = Resources.Load("World/Rings/Cage_Wall01") as GameObject;
		}
		for (cyc = 1; cyc <= no_sides; cyc++)
		{
			gCage[cyc] = UnityEngine.Object.Instantiate(gCage[0]);
			gCage[cyc].name = "Cage" + cyc.ToString("00");
			DKGHLEGHEBE(cyc);
			gCage[cyc].transform.eulerAngles = new Vector3(0f, ropeA[cyc], 0f);
			cageAnimator[cyc] = gCage[cyc].GetComponentInChildren<Animator>();
			if (LIPNHOMGGHF.FAKHAFKOBPB == 14)
			{
				cageAnimator[cyc].enabled = false;
			}
			cageAnim[cyc] = 0;
			cageAnimTim[cyc] = 0;
			cageFrame[cyc] = 0f;
			cageTransition[cyc] = 10f;
		}
		cageTop = 25.9f * ringSize;
		if (no_sides == 6)
		{
			cageTop *= 0.82f;
		}
		cageTop += cageY[1];
	}

	public static void CMJJFLCOPFL(int ANMBLMKJLFI)
	{
		arenaCage = 1;
		if (ANMBLMKJLFI == 2)
		{
			arenaCage = 2;
		}
		if (ANMBLMKJLFI == 8)
		{
			arenaCage = 3;
		}
	}

	public static float IJAPJEJBBDO(int GKNIAFAOLJK, float MMBJPONJJGM, float FNFJENPGCHM)
	{
		if (ringShape > 0)
		{
			return NAEEIFNFBBO.FHPCDHIGILG(MMBJPONJJGM, FNFJENPGCHM, cornerX[GKNIAFAOLJK], cornerZ[GKNIAFAOLJK]);
		}
		return 0f;
	}

	public static void DBKOAJKLBIF(int EJDHFNIJFHI = 0)
	{
		if (EJDHFNIJFHI != 0 && gRing != null)
		{
			UnityEngine.Object.Destroy(gRing);
			if (gRope != null)
			{
				for (cyc = 1; cyc < gRope.Length; cyc++)
				{
					UnityEngine.Object.Destroy(gRope[cyc]);
				}
			}
			if (gCage != null)
			{
				for (cyc = 1; cyc < gCage.Length; cyc++)
				{
					UnityEngine.Object.Destroy(gCage[cyc]);
				}
			}
		}
		if (ringShape <= 1)
		{
			no_sides = 4;
			gRing = UnityEngine.Object.Instantiate(Resources.Load("World/Rings/Square") as GameObject);
		}
		if (ringShape == 2)
		{
			no_sides = 6;
			gRing = UnityEngine.Object.Instantiate(Resources.Load("World/Rings/Hexagon") as GameObject);
		}
		gRing.name = "Ring";
		ringGround = 10.5f;
		ringMiddle = 16.85f;
		ringTop = 20.85f;
		if (ground != 0f)
		{
			if (location != 24)
			{
				ringGround += ground;
				ringMiddle += ground;
				ringTop += ground;
			}
			gRing.transform.position += new Vector3(0f, ringGround - 10.5f, 0f);
		}
		if (MNCIAPLCFDM() > 0f && ringSize > MNCIAPLCFDM())
		{
			ringSize = MNCIAPLCFDM();
		}
		if (ringSize < 0.7f)
		{
			ringSize = 0.7f;
		}
		gRing.transform.localScale = new Vector3(16.67f * ringSize, 16.67f, 16.67f * ringSize);
		ringAnimator = gRing.GetComponentInChildren<Animator>();
		if (LIPNHOMGGHF.FAKHAFKOBPB == 14)
		{
			ringAnimator.enabled = false;
		}
		gCanvas = gRing.transform.Find("Canvas").gameObject;
		gApron = gRing.transform.Find("Apron").gameObject;
		gPosts = gRing.transform.Find("Posts").gameObject;
		gSupports = gRing.transform.Find("Supports").gameObject;
		gPads = gRing.transform.Find("Pads").gameObject;
		gMat = gRing.transform.Find("Matting").gameObject;
		BNIAGHOEDHA();
		if (ringRopes != 0 || LIPNHOMGGHF.FAKHAFKOBPB == 14)
		{
			no_ropes = no_sides;
		}
		else
		{
			no_ropes = 0;
		}
		if (no_ropes > 0)
		{
			NMLIMFKIKLC();
		}
		else
		{
			LFOCKJJLFLI(AHBNKMMMGFI: false);
		}
		if (arenaCage > 0)
		{
			MDJMMGCBBFM(EJDHFNIJFHI);
		}
		EJEOJKPCNCJ();
	}

	public static void OIMDOLMFMMO(int FPLEMEKHJLD = 1, int KJELLNJFNGO = 0)
	{
		if (ringShape > 0 && no_ropes > 0 && (KJELLNJFNGO == 0 || (KJELLNJFNGO > 0 && NJBJIIIACEP.OAAMGFLINOB[KJELLNJFNGO].EKOHAKPAOGN == ringGround)))
		{
			if (FPLEMEKHJLD == 1 && (ringAnimTim > 40f || ringAnim <= 0))
			{
				ringAnim = 1;
				ringAnimTim = 40f;
			}
			if (FPLEMEKHJLD == 2 && (ringAnimTim > 20f || ringAnim <= 0))
			{
				ringAnim = 1;
				ringAnimTim = 20f;
			}
			if (FPLEMEKHJLD == 3)
			{
				ringAnim = 1;
				ringAnimTim = 0f;
			}
		}
	}

	public static int OEBKIDNOPOP(int KJELLNJFNGO, float MMBJPONJJGM, float FNFJENPGCHM)
	{
		int result = 2;
		if (no_ropes == 4)
		{
			float num = 8f * ringSize;
			if (KJELLNJFNGO == 1)
			{
				if (MMBJPONJJGM < 0f - num)
				{
					result = 1;
				}
				if (MMBJPONJJGM > num)
				{
					result = 3;
				}
			}
			if (KJELLNJFNGO == 2)
			{
				if (FNFJENPGCHM > num)
				{
					result = 1;
				}
				if (FNFJENPGCHM < 0f - num)
				{
					result = 3;
				}
			}
			if (KJELLNJFNGO == 3)
			{
				if (MMBJPONJJGM < 0f - num)
				{
					result = 3;
				}
				if (MMBJPONJJGM > num)
				{
					result = 1;
				}
			}
			if (KJELLNJFNGO == 4)
			{
				if (FNFJENPGCHM > num)
				{
					result = 3;
				}
				if (FNFJENPGCHM < 0f - num)
				{
					result = 1;
				}
			}
		}
		if (no_ropes == 6)
		{
			float num2 = 7f * ringSize;
			if (KJELLNJFNGO == 1)
			{
				if (MMBJPONJJGM < 0f - num2)
				{
					result = 1;
				}
				if (MMBJPONJJGM > num2)
				{
					result = 3;
				}
			}
			if (KJELLNJFNGO == 2 || KJELLNJFNGO == 3)
			{
				if (FNFJENPGCHM > ropeZ[KJELLNJFNGO] + num2)
				{
					result = 1;
				}
				if (FNFJENPGCHM < ropeZ[KJELLNJFNGO] - num2)
				{
					result = 3;
				}
			}
			if (KJELLNJFNGO == 4)
			{
				if (MMBJPONJJGM < 0f - num2)
				{
					result = 3;
				}
				if (MMBJPONJJGM > num2)
				{
					result = 1;
				}
			}
			if (KJELLNJFNGO == 5 || KJELLNJFNGO == 6)
			{
				if (FNFJENPGCHM < ropeZ[KJELLNJFNGO] - num2)
				{
					result = 1;
				}
				if (FNFJENPGCHM > ropeZ[KJELLNJFNGO] + num2)
				{
					result = 3;
				}
			}
		}
		return result;
	}

	public static void KKJICBHPPEL()
	{
		Debug.Log("Backing up arena at location=" + location);
		Progress.arenaVenue = location;
		Progress.arenaFog = fog;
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
		for (int i = 0; i <= 5; i++)
		{
			Progress.ringColourR = ringColourR;
			Progress.ringColourG = ringColourG;
			Progress.ringColourB = ringColourB;
		}
	}

	public static void EJEOJKPCNCJ(int ILGJHINIPGF = 0)
	{
		Debug.Log("Painting ring with part=" + ILGJHINIPGF);
		if (gCanvas != null)
		{
			if (ILGJHINIPGF == 1 || ILGJHINIPGF == 2 || ILGJHINIPGF == 0)
			{
				int num = 1;
				int num2 = 0;
				int num3 = 0;
				int num4 = 0;
				num2 = num;
				num++;
				if (LIPNHOMGGHF.FAKHAFKOBPB == 14 || ringCanvas < 0)
				{
					num3 = num;
					num++;
				}
				if ((LIPNHOMGGHF.FAKHAFKOBPB == 14 || no_ropes > 0) && NAEEIFNFBBO.GJPKGEMOMFB > 0)
				{
					num4 = num;
					num++;
				}
				Material[] array = new Material[num];
				for (int i = 0; i < num; i++)
				{
					array[i] = new Material(gCanvas.GetComponent<Renderer>().materials[i]);
				}
				if (ILGJHINIPGF == 1 || ILGJHINIPGF == 0)
				{
					int i = 0;
					if (ringCanvas >= 0)
					{
						array[i].SetTexture("_MainTex", NAEEIFNFBBO.JFHPHDKKECG("World/Rings", "canvas" + ringCanvas.ToString("00")) as Texture);
					}
					else
					{
						array[i].SetTexture("_MainTex", NAEEIFNFBBO.JFHPHDKKECG("World/Rings", "canvas00") as Texture);
					}
				}
				if ((ILGJHINIPGF == 2 || ILGJHINIPGF == 0) && num2 > 0)
				{
					int i = num2;
					string text = "square";
					string text2 = "black";
					if (ringShape == 2)
					{
						text = "hexagon";
					}
					if (ringApron < 0)
					{
						text2 = "white";
					}
					array[i].SetTexture("_MainTex", NAEEIFNFBBO.JFHPHDKKECG("World/Rings", "trim_" + text + "_" + text2) as Texture);
				}
				if ((ILGJHINIPGF == 1 || ILGJHINIPGF == 0) && num3 > 0)
				{
					int i = num3;
					if (ringCanvas < 0)
					{
						array[i].SetTexture("_MainTex", NAEEIFNFBBO.JFHPHDKKECG("World/Rings", "canvas_logo" + Mathf.Abs(ringCanvas).ToString("00")) as Texture);
					}
					else
					{
						array[i].SetTexture("_MainTex", PFKAPGFJKHH.LCHCFDDIDJH);
					}
				}
				if ((ILGJHINIPGF == 1 || ILGJHINIPGF == 0) && num4 > 0)
				{
					int i = num4;
					if (ringShape == 2)
					{
						array[i].SetTexture("_MainTex", NAEEIFNFBBO.JFHPHDKKECG("World/Rings", "canvas_shadows_hexagon") as Texture);
					}
					else
					{
						array[i].SetTexture("_MainTex", NAEEIFNFBBO.JFHPHDKKECG("World/Rings", "canvas_shadows_square") as Texture);
					}
				}
				gCanvas.GetComponent<Renderer>().materials = array;
			}
			if (Mathf.Abs(ILGJHINIPGF) == 1 || ILGJHINIPGF == 0)
			{
				PFKAPGFJKHH.DCHOONCENIP(gCanvas.GetComponent<Renderer>().materials[0], ringColourR[1], ringColourG[1], ringColourB[1]);
			}
			if (Mathf.Abs(ILGJHINIPGF) == 2 || ILGJHINIPGF == 0)
			{
				PFKAPGFJKHH.DCHOONCENIP(gCanvas.GetComponent<Renderer>().materials[1], ringColourR[2], ringColourG[2], ringColourB[2]);
			}
		}
		if (gApron != null)
		{
			if (ILGJHINIPGF == 2 || ILGJHINIPGF == 0)
			{
				int num = 1;
				if (LIPNHOMGGHF.FAKHAFKOBPB == 14 || Mathf.Abs(ringApron) >= 2)
				{
					num++;
				}
				Material[] array = new Material[num];
				int i;
				for (i = 0; i < num; i++)
				{
					array[i] = new Material(gApron.GetComponent<Renderer>().materials[i]);
				}
				i = 0;
				if (ringApron >= 0)
				{
					array[i].SetTexture("_MainTex", NAEEIFNFBBO.JFHPHDKKECG("World/Rings", "apron_black") as Texture);
				}
				else
				{
					array[i].SetTexture("_MainTex", NAEEIFNFBBO.JFHPHDKKECG("World/Rings", "apron_white") as Texture);
				}
				if (num >= 2)
				{
					i = 1;
					if (Mathf.Abs(ringApron) >= 2)
					{
						array[i].SetTexture("_MainTex", NAEEIFNFBBO.JFHPHDKKECG("World/Rings", "apron_logo" + (Mathf.Abs(ringApron) - 1).ToString("00")) as Texture);
					}
					else
					{
						array[i].SetTexture("_MainTex", PFKAPGFJKHH.LCHCFDDIDJH);
					}
				}
				gApron.GetComponent<Renderer>().materials = array;
			}
			if (Mathf.Abs(ILGJHINIPGF) == 2 || ILGJHINIPGF == 0)
			{
				PFKAPGFJKHH.DCHOONCENIP(gApron.GetComponent<Renderer>().materials[0], ringColourR[2], ringColourG[2], ringColourB[2]);
			}
		}
		if (gPosts != null)
		{
			if (ILGJHINIPGF == 3 || (ILGJHINIPGF == 0 && ringRopes != 0))
			{
				gPosts.GetComponent<Renderer>().material.SetTexture("_MainTex", NAEEIFNFBBO.JFHPHDKKECG("World/Rings", "post" + ringPosts.ToString("00")) as Texture);
				gPosts.GetComponent<Renderer>().material.SetFloat("_Glossiness", 0.5f);
			}
			if (Mathf.Abs(ILGJHINIPGF) == 3 || (ILGJHINIPGF == 0 && ringRopes != 0))
			{
				PFKAPGFJKHH.DCHOONCENIP(gPosts.GetComponent<Renderer>().material, ringColourR[3], ringColourG[3], ringColourB[3]);
			}
		}
		if (gPads != null && gSupports != null)
		{
			if (ILGJHINIPGF == 4 || (ILGJHINIPGF == 0 && ringRopes != 0))
			{
				int num = 1;
				if (LIPNHOMGGHF.FAKHAFKOBPB == 14 || ringPads == 4)
				{
					num++;
				}
				Material[] array = new Material[num];
				int i;
				for (i = 0; i < num; i++)
				{
					array[i] = new Material(gPads.GetComponent<Renderer>().materials[i]);
				}
				i = 0;
				if (ringPads == 1)
				{
					array[i].SetTexture("_MainTex", NAEEIFNFBBO.JFHPHDKKECG("World/Rings", "turnbuckle_black") as Texture);
				}
				if (ringPads == 2 || ringPads == 4)
				{
					array[i].SetTexture("_MainTex", NAEEIFNFBBO.JFHPHDKKECG("World/Rings", "turnbuckle_white") as Texture);
				}
				if (ringPads == 3)
				{
					array[i].SetTexture("_MainTex", NAEEIFNFBBO.JFHPHDKKECG("World/Rings", "turnbuckle_baked") as Texture);
				}
				if (num >= 2)
				{
					i = 1;
					if (ringPads == 4)
					{
						array[i].SetTexture("_MainTex", NAEEIFNFBBO.JFHPHDKKECG("World/Rings", "pad_logo00") as Texture);
					}
					else
					{
						array[i].SetTexture("_MainTex", PFKAPGFJKHH.LCHCFDDIDJH);
					}
				}
				gPads.GetComponent<Renderer>().materials = array;
			}
			if (Mathf.Abs(ILGJHINIPGF) == 4 || (ILGJHINIPGF == 0 && ringRopes != 0))
			{
				if (ringPads == 2 || ringPads == 4)
				{
					PFKAPGFJKHH.DCHOONCENIP(gPads.GetComponent<Renderer>().materials[0], ringColourR[4], ringColourG[4], ringColourB[4]);
					PFKAPGFJKHH.DCHOONCENIP(gSupports.GetComponent<Renderer>().materials[1], ringColourR[4], ringColourG[4], ringColourB[4]);
				}
				else
				{
					PFKAPGFJKHH.DCHOONCENIP(gPads.GetComponent<Renderer>().materials[0], 1f, 1f, 1f);
					PFKAPGFJKHH.DCHOONCENIP(gSupports.GetComponent<Renderer>().materials[1], 0.15f, 0.15f, 0.15f);
				}
			}
		}
		if (gSupports != null && ILGJHINIPGF == 0 && ringRopes != 0 && LIPNHOMGGHF.FAKHAFKOBPB != 14 && (ringPads == 1 || ringPads == 3))
		{
			Material[] array = new Material[1]
			{
				new Material(gSupports.GetComponent<Renderer>().materials[0])
			};
			gSupports.GetComponent<Renderer>().materials = array;
		}
		if (!(gMat != null))
		{
			return;
		}
		if (ILGJHINIPGF == 5 || ILGJHINIPGF == 0)
		{
			if (ringMat > 0)
			{
				gMat.SetActive(value: true);
				gMat.GetComponent<Renderer>().material.SetTexture("_MainTex", NAEEIFNFBBO.JFHPHDKKECG("World/Rings", "mat" + ringMat.ToString("00")) as Texture);
			}
			else
			{
				gMat.SetActive(value: false);
			}
		}
		if (Mathf.Abs(ILGJHINIPGF) == 5 || (ILGJHINIPGF == 0 && ringMat > 0))
		{
			PFKAPGFJKHH.DCHOONCENIP(gMat.GetComponent<Renderer>().material, ringColourR[5], ringColourG[5], ringColourB[5]);
		}
	}

	public static int ANHHHOGMAKH(float MMBJPONJJGM, float EJOKLBHLEEJ, float FNFJENPGCHM)
	{
		int result = 0;
		if (location == 18 && (EJOKLBHLEEJ < -12f || (FNFJENPGCHM > -3f && EJOKLBHLEEJ < 0f) || MMBJPONJJGM <= -159f || (MMBJPONJJGM <= -137f && FNFJENPGCHM > 50f) || (MMBJPONJJGM > 50f && FNFJENPGCHM > 50f) || FNFJENPGCHM > 112f))
		{
			result = 1;
		}
		if (arenaShape == 5 && EJOKLBHLEEJ > ground)
		{
			if (MMBJPONJJGM >= -10f && MMBJPONJJGM <= 10f && FNFJENPGCHM >= 51f && FNFJENPGCHM <= 160f)
			{
				result = 3;
			}
			if (MMBJPONJJGM >= -70f && MMBJPONJJGM <= 70f && FNFJENPGCHM > 135f && FNFJENPGCHM <= 160f)
			{
				result = 3;
			}
		}
		if (gWater != null && EJOKLBHLEEJ < waterLevel - 0.5f)
		{
			result = -1;
		}
		return result;
	}

	public static int KMDDHMEINIO(float MMBJPONJJGM, float EJOKLBHLEEJ, float FNFJENPGCHM)
	{
		int result = 0;
		if (gWater != null && EJOKLBHLEEJ < waterLevel)
		{
			result = 1;
		}
		if (location == 6 && MMBJPONJJGM < -5f && FNFJENPGCHM > 25f)
		{
			result = 1;
		}
		if (location == 19 && MMBJPONJJGM > 70f && FNFJENPGCHM > 50f)
		{
			result = 1;
		}
		return result;
	}

	public static void NIKGKKEJCFL(int ANMBLMKJLFI, int HAAJHJFGODL, int PAEGOBOIKPN = 0)
	{
		if (NAEEIFNFBBO.CBMHGKFFHJE == 1 && HAAJHJFGODL > 0 && ANMBLMKJLFI == 0)
		{
			ANMBLMKJLFI = Progress.fed;
			if (Progress.opponent[HAAJHJFGODL] > 0)
			{
				Character character = Characters.c[Progress.opponent[HAAJHJFGODL]];
				if (character.fed != Progress.fed && (Progress.fed != Characters.school || (character.FBIIPBMKAGK() == 0 && NAEEIFNFBBO.PMEEFNOLAGF(0, 1) == 0)))
				{
					ANMBLMKJLFI = character.fed;
				}
			}
		}
		if (NAEEIFNFBBO.CBMHGKFFHJE == 2 && ANMBLMKJLFI == 0)
		{
			ANMBLMKJLFI = Progress.fed;
		}
		Debug.Log("Generating arena for fed=" + ANMBLMKJLFI + " date=" + HAAJHJFGODL);
		location = 1;
		arenaBarriers = NAEEIFNFBBO.CFPJBJFFJFH(-1, 1);
		ringPreset = NAEEIFNFBBO.PMEEFNOLAGF(1, no_rings);
		if (ANMBLMKJLFI == 1)
		{
			ringPreset = 12;
		}
		if (ANMBLMKJLFI == 2)
		{
			ringPreset = 6;
			arenaBarriers = -1;
		}
		if (ANMBLMKJLFI == 3)
		{
			ringPreset = NAEEIFNFBBO.CFPJBJFFJFH(NAEEIFNFBBO.PMEEFNOLAGF(13, 14), 16);
		}
		if (ANMBLMKJLFI == 4)
		{
			ringPreset = NAEEIFNFBBO.PMEEFNOLAGF(9, 10);
			arenaBarriers = -1;
		}
		if (ANMBLMKJLFI == 5)
		{
			ringPreset = NAEEIFNFBBO.CFPJBJFFJFH(6, 7);
			arenaBarriers = -1;
		}
		if (ANMBLMKJLFI == 6)
		{
			ringPreset = NAEEIFNFBBO.CFPJBJFFJFH(8, 11);
			arenaBarriers = -1;
		}
		if (ANMBLMKJLFI == 7)
		{
			ringPreset = NAEEIFNFBBO.PMEEFNOLAGF(3, 5);
			arenaBarriers = 1;
		}
		if (ANMBLMKJLFI == 8)
		{
			ringPreset = 14;
			arenaBarriers = 1;
			if (HAAJHJFGODL > 0)
			{
				ringPreset = NAEEIFNFBBO.PMEEFNOLAGF(14, 15);
			}
		}
		if (ANMBLMKJLFI == 9)
		{
			location = NAEEIFNFBBO.CFPJBJFFJFH(-1, 5);
			ringPreset = NAEEIFNFBBO.PMEEFNOLAGF(1, 2);
			if (HAAJHJFGODL > 0)
			{
				if (Progress.show[HAAJHJFGODL] >= 2)
				{
					location = -1;
					ringPreset = 2;
				}
				else
				{
					location = 5;
					ringPreset = 1;
				}
			}
			if (NAEEIFNFBBO.EKFJCKLKELN == 1)
			{
				location = -1;
			}
			arenaBarriers = -1;
		}
		if (HAAJHJFGODL > 0 && ANMBLMKJLFI != Characters.school && Progress.show[HAAJHJFGODL] >= 2)
		{
			location = -2;
		}
		if (NAEEIFNFBBO.PMEEFNOLAGF(0, 10) == 0)
		{
			switch (HAAJHJFGODL)
			{
			case 0:
			case 12:
			case 13:
			case 14:
			case 15:
			case 16:
			case 17:
			case 18:
			case 19:
			case 20:
			case 21:
			case 22:
			case 23:
			case 24:
			case 25:
			case 26:
			case 27:
			case 28:
			case 29:
			case 30:
			case 31:
			case 32:
			case 33:
			case 34:
			case 35:
			case 36:
				location = 0;
				break;
			}
		}
		if (NAEEIFNFBBO.EKFJCKLKELN == 1 && location > 1)
		{
			location = 1;
		}
		if (ringPreset == 15 && LIPNHOMGGHF.FAKHAFKOBPB == 0)
		{
			ringPreset = 12;
		}
		KINBPOGFAML(ANMBLMKJLFI);
		if ((ANMBLMKJLFI != Characters.school && NAEEIFNFBBO.PMEEFNOLAGF(0, 6) == 0) || (Progress.show[HAAJHJFGODL] >= 2 && NAEEIFNFBBO.PMEEFNOLAGF(0, 2) == 0))
		{
			if (ringShape == 1)
			{
				ringCanvas = -10;
			}
			if (ringShape == 2)
			{
				ringCanvas = -11;
			}
			if (ANMBLMKJLFI >= 1 && ANMBLMKJLFI <= 9 && NAEEIFNFBBO.PMEEFNOLAGF(0, 1) == 0)
			{
				ringCanvas = -ANMBLMKJLFI;
			}
			if (ringCanvas < 0)
			{
				ringColourR[1] = (float)NAEEIFNFBBO.PMEEFNOLAGF(5, 9) * 0.1f;
				ringColourG[1] = ringColourR[1];
				ringColourB[1] = ringColourR[1];
			}
		}
		EFNENMKELIA();
		Progress.arenaFog = fog;
		if (HAAJHJFGODL > 0)
		{
			Progress.attendance[HAAJHJFGODL] = KJJJAHKNCOH(ANMBLMKJLFI, HAAJHJFGODL);
			if (ANMBLMKJLFI != Progress.fed || (Progress.show[HAAJHJFGODL] >= 4 && Progress.show[HAAJHJFGODL] <= 6))
			{
				FIPPFDFLBLL();
			}
			if (NAEEIFNFBBO.CBMHGKFFHJE == 2 && PAEGOBOIKPN > 0 && Progress.ringShape != 0 && Progress.show[HAAJHJFGODL - 1] != 4)
			{
				int num = location;
				CIEFJFNEEFJ();
				location = num;
			}
			KKJICBHPPEL();
		}
	}

	public static float HKBDMAKPOML(int ECNENOHNFMH)
	{
		float num = (float)ECNENOHNFMH / 1000f * 0.25f;
		if (num > 0.25f)
		{
			num = 0.25f;
		}
		float num2 = (float)ECNENOHNFMH / 11000f * 0.75f;
		if (num2 > 0.75f)
		{
			num2 = 0.75f;
		}
		return num + num2;
	}

	public static void HMGDGHKDGFJ()
	{
		int num = AHMNGKNJHNA();
		for (int i = 1; i <= no_locations; i++)
		{
			if (!(gMap[i] != null))
			{
				continue;
			}
			int num2 = 0;
			if (LIPNHOMGGHF.FAKHAFKOBPB == 30)
			{
				if (LIPNHOMGGHF.CMOMBJMMOBK < 20f && i == oldLocation)
				{
					num2 = 1;
				}
				if (LIPNHOMGGHF.CMOMBJMMOBK > 10f)
				{
					if (FFCEGMEAIBP.LOBDMDPMFLK == 0 && i == Characters.c[Characters.star].location)
					{
						num2 = 1;
					}
					if (FFCEGMEAIBP.LOBDMDPMFLK != 0 && i == 1)
					{
						num2 = 1;
					}
				}
			}
			else if (i == location)
			{
				num2 = 1;
			}
			if (num2 > 0)
			{
				MCDCDEBALPI.BBLJCJMDDLO(gMap[i], 1f, 0.95f, 0.5f);
			}
			else if (num == i)
			{
				MCDCDEBALPI.BBLJCJMDDLO(gMap[i], 0.5f, 0.9f, 0.5f);
			}
			else
			{
				MCDCDEBALPI.BBLJCJMDDLO(gMap[i], 1f, 1f, 1f);
			}
		}
	}

	public static int FMPMHDDNGNK(int GGFPEJCFLAE = 0)
	{
		int num = 0;
		do
		{
			num = NAEEIFNFBBO.PMEEFNOLAGF(1, no_locations);
		}
		while (COMEDPJDBKM(num) == 0 || num == GGFPEJCFLAE);
		return num;
	}

	public static void HLNLHDOIBIC()
	{
		if (ringAnim == 0)
		{
			ringFrame = 0f;
			ringTransition = 25f;
		}
		if (ringAnim > 0)
		{
			if (ringAnimTim <= 6f)
			{
				ringFrame = 1f;
				ringTransition = 5f;
			}
			if (ringAnimTim >= 7f && ringAnimTim <= 19f)
			{
				ringFrame = 3f;
				ringTransition = 8f;
			}
			if (ringAnimTim >= 20f && ringAnimTim <= 29f)
			{
				ringFrame = 1f;
				ringTransition = 10f;
			}
			if (ringAnimTim >= 30f && ringAnimTim <= 39f)
			{
				ringFrame = 3f;
				ringTransition = 10f;
			}
			if (ringAnimTim >= 40f && ringAnimTim <= 49f)
			{
				ringFrame = 1f;
				ringTransition = 20f;
			}
			if (ringAnimTim >= 50f && ringAnimTim <= 59f)
			{
				ringFrame = 3f;
				ringTransition = 20f;
			}
			if (ringAnimTim >= 60f && ringAnimTim <= 69f)
			{
				ringFrame = 1f;
				ringTransition = 30f;
			}
			if (ringAnimTim >= 70f && ringAnimTim <= 79f)
			{
				ringFrame = 3f;
				ringTransition = 30f;
			}
			if (ringAnimTim >= 80f && ringAnimTim <= 89f)
			{
				ringFrame = 1f;
				ringTransition = 40f;
			}
			if (ringAnimTim >= 90f && ringAnimTim <= 99f)
			{
				ringFrame = 3f;
				ringTransition = 40f;
			}
			if (ringAnimTim >= 100f)
			{
				ringAnim = 0;
				ringAnimTim = 0f;
			}
		}
		float num = 3f;
		float normalizedTransitionDuration = 1f / num * (ringTransition * MBLIOKEDHHB.GJGFOKOEANG);
		ringAnimator.CrossFade("Frames", normalizedTransitionDuration, 0, ringFrame / num);
		ringAnimTim += 1f * MBLIOKEDHHB.MCJHGEHEPMD;
		if (no_ropes > 0)
		{
			AJNPOIONHGO();
		}
		if (arenaCage > 0)
		{
			DGJPEPJGIAN();
		}
	}

	public static void JELAPBNNBHK()
	{
		if (ringRopes > 0)
		{
			if (ringRopes <= 9)
			{
				ropeTexture[1] = ringRopes;
				ropeTexture[2] = ringRopes;
				ropeTexture[3] = ringRopes;
			}
			if (ringRopes == 10)
			{
				ropeTexture[1] = 2;
				ropeTexture[2] = 1;
				ropeTexture[3] = 3;
			}
			if (ringRopes == 11)
			{
				ropeTexture[1] = 5;
				ropeTexture[2] = 7;
				ropeTexture[3] = 2;
			}
			if (ringRopes == 12)
			{
				ropeTexture[1] = 2;
				ropeTexture[2] = 7;
				ropeTexture[3] = 5;
			}
			if (ringRopes == 13)
			{
				ropeTexture[1] = 3;
				ropeTexture[2] = 4;
				ropeTexture[3] = 5;
			}
			if (ringRopes == 14)
			{
				ropeTexture[1] = 3;
				ropeTexture[2] = 1;
				ropeTexture[3] = 5;
			}
			if (ringRopes == 15)
			{
				ropeTexture[1] = 9;
				ropeTexture[2] = 1;
				ropeTexture[3] = 2;
			}
			if (ringRopes == 16)
			{
				ropeTexture[1] = 2;
				ropeTexture[2] = 7;
				ropeTexture[3] = 1;
			}
			Material material = new Material(PFKAPGFJKHH.BEKNPDFCADC);
			material.SetTexture("_MainTex", PFKAPGFJKHH.JEHFBFBEIJP[ropeTexture[1]]);
			for (cyc = 1; cyc <= no_ropes; cyc++)
			{
				LCKBDNEOBFE(cyc, "Top", material);
			}
			if (ropeTexture[2] != ropeTexture[1])
			{
				material = new Material(PFKAPGFJKHH.BEKNPDFCADC);
				material.SetTexture("_MainTex", PFKAPGFJKHH.JEHFBFBEIJP[ropeTexture[2]]);
			}
			for (cyc = 1; cyc <= no_ropes; cyc++)
			{
				LCKBDNEOBFE(cyc, "Middle", material);
			}
			if (ropeTexture[3] != ropeTexture[2])
			{
				material = new Material(PFKAPGFJKHH.BEKNPDFCADC);
				material.SetTexture("_MainTex", PFKAPGFJKHH.JEHFBFBEIJP[ropeTexture[3]]);
			}
			for (cyc = 1; cyc <= no_ropes; cyc++)
			{
				LCKBDNEOBFE(cyc, "Bottom", material);
			}
		}
		for (cyc = 1; cyc <= no_ropes; cyc++)
		{
			MHOAMHCGHPK(cyc, "Top");
			MHOAMHCGHPK(cyc, "Middle");
			MHOAMHCGHPK(cyc, "Bottom");
		}
	}

	public static int HLNHEDJIFNA(float EJOKLBHLEEJ)
	{
		int result = 0;
		float num = 99999f;
		if (ringShape > 0 && no_ropes > 0)
		{
			float num2 = Mathf.Abs(EJOKLBHLEEJ - 12f);
			if (num2 < num)
			{
				result = 1;
				num = num2;
			}
			num2 = Mathf.Abs(EJOKLBHLEEJ - ringMiddle);
			if (num2 < num)
			{
				result = 2;
				num = num2;
			}
			num2 = Mathf.Abs(EJOKLBHLEEJ - ringTop);
			if (num2 < num)
			{
				result = 3;
				num = num2;
			}
		}
		return result;
	}

	public static void BELKHFPFEHC()
	{
		for (int i = 1; i <= 2; i++)
		{
			if (i <= NJBJIIIACEP.NBBBLJDBLNM)
			{
				Character eMDMDLNJFKP = NJBJIIIACEP.OAAMGFLINOB[i].EMDMDLNJFKP;
				int num = eMDMDLNJFKP.FBIIPBMKAGK();
				if (num > 0)
				{
					GameObject gameObject = gArena.transform.Find("Desk0" + i + "/Belt0" + i).gameObject;
					gameObject.SetActive(value: true);
					PFKAPGFJKHH.KOEGCIGBHBG(gameObject, eMDMDLNJFKP.fed * 10 + num);
				}
			}
		}
	}

	public static int HBDDNGJDNIG(float MMBJPONJJGM, float FNFJENPGCHM)
	{
		int result = 0;
		if (location == 5 && ringShape <= 0)
		{
			if (MMBJPONJJGM >= 8f && MMBJPONJJGM <= 33f && FNFJENPGCHM >= 10f && FNFJENPGCHM <= 34f)
			{
				result = 1;
			}
			if (MMBJPONJJGM >= 8f && MMBJPONJJGM <= 33f && FNFJENPGCHM >= -32f && FNFJENPGCHM <= -8f)
			{
				result = 2;
			}
			if (MMBJPONJJGM >= -33f && MMBJPONJJGM <= -8f && FNFJENPGCHM >= -32f && FNFJENPGCHM <= -8f)
			{
				result = 3;
			}
			if (MMBJPONJJGM >= -33f && MMBJPONJJGM <= -8f && FNFJENPGCHM >= 10f && FNFJENPGCHM <= 34f)
			{
				result = 4;
			}
		}
		return result;
	}

	public static void CJMBGNBDOFI(int IDHFOGNOIFC = 1)
	{
		if (IDHFOGNOIFC > 0)
		{
			if (NAEEIFNFBBO.CBMHGKFFHJE == 1 || (NAEEIFNFBBO.CBMHGKFFHJE == 2 && LIPNHOMGGHF.FAKHAFKOBPB != 14 && LIPNHOMGGHF.FAKHAFKOBPB != 50))
			{
				EFNENMKELIA();
			}
			if (NAEEIFNFBBO.CBMHGKFFHJE == 1 && EAEBFCBBMCN(location) != 0)
			{
				if (weather == 1)
				{
					fog = 6;
				}
				if (weather == 2)
				{
					fog = 7;
				}
			}
		}
		if (NAEEIFNFBBO.JMIEFJJPFPE <= 2)
		{
			fog = 0;
		}
		if (fog != 0)
		{
			RenderSettings.fog = true;
			RenderSettings.fogMode = FogMode.ExponentialSquared;
			if (fog < 0)
			{
				RenderSettings.fogColor = Color.black;
				if (fog == -4)
				{
					RenderSettings.fogDensity = 0.01f;
				}
				if (fog == -3)
				{
					RenderSettings.fogDensity = 0.008f;
				}
				if (fog == -2)
				{
					RenderSettings.fogDensity = 0.006f;
				}
				if (fog == -1)
				{
					RenderSettings.fogDensity = 0.004f;
				}
			}
			if (fog == 1)
			{
				RenderSettings.fogColor = new Color(0.5f, 0.5f, 0.5f);
				RenderSettings.fogDensity = 0.002f;
			}
			if (fog == 2)
			{
				RenderSettings.fogColor = Color.white;
				RenderSettings.fogDensity = 0.00125f;
			}
			if (fog == 3)
			{
				RenderSettings.fogColor = new Color(0.5f, 0.1f, 0.1f);
				RenderSettings.fogDensity = 0.002f;
			}
			if (fog == 4)
			{
				RenderSettings.fogColor = new Color(0.1f, 0.2f, 0.5f);
				RenderSettings.fogDensity = 0.002f;
			}
			if (fog == 5)
			{
				Roster roster = Characters.fedData[Characters.fed];
				RenderSettings.fogColor = Color.Lerp(Color.black, new Color(roster.colourR, roster.colourG, roster.colourB), 0.5f);
				RenderSettings.fogDensity = 0.002f;
			}
			if (fog == 6)
			{
				RenderSettings.fogColor = new Color(0.45f, 0.5f, 0.55f);
				RenderSettings.fogDensity = 0.003f;
			}
			if (fog == 7)
			{
				RenderSettings.fogColor = Color.white;
				RenderSettings.fogDensity = 0.003f;
			}
			if (location == 14 && RenderSettings.fogDensity < 0.004f)
			{
				RenderSettings.fogDensity = 0.004f;
			}
			if (location == 39 && RenderSettings.fogDensity < 0.003f)
			{
				RenderSettings.fogDensity = 0.003f;
			}
			if (location == 3 || location == 7 || location == 13 || location == 25 || (location >= 50 && location <= 55) || location == 60)
			{
				if (fog == 6 && RenderSettings.fogDensity < 0.005f)
				{
					RenderSettings.fogDensity = 0.005f;
				}
				if (fog == 7 && RenderSettings.fogDensity < 0.004f)
				{
					RenderSettings.fogDensity = 0.004f;
				}
			}
			if (arenaShape == 5)
			{
				RenderSettings.fogDensity *= 0.75f;
			}
			if (fog > 0)
			{
				RenderSettings.fogColor *= RenderSettings.ambientLight;
			}
		}
		else
		{
			RenderSettings.fog = false;
		}
		JDFPHEOPDJN();
	}

	public static int LHHAICFCHKD(float MMBJPONJJGM, float FNFJENPGCHM)
	{
		int result = 0;
		float num = 99999f;
		if (ringShape > 0)
		{
			for (int i = 1; i <= no_sides; i++)
			{
				float num2 = ((no_ropes <= 0) ? NAEEIFNFBBO.FHPCDHIGILG(MMBJPONJJGM, FNFJENPGCHM, GIMNNPMAKNJ.LCJFMEAFLBH[GIMNNPMAKNJ.PGEMKGMPGON + i].APJMFOCJLNJ(), GIMNNPMAKNJ.LCJFMEAFLBH[GIMNNPMAKNJ.PGEMKGMPGON + i].OCPIPKGHABK()) : NAEEIFNFBBO.FHPCDHIGILG(MMBJPONJJGM, FNFJENPGCHM, ropeX[i], ropeZ[i]));
				if (num2 < num)
				{
					result = i;
					num = num2;
				}
			}
		}
		return result;
	}

	public static int KCGALJGMGLO(int DHONCJINBMN)
	{
		int result = 0;
		if (DHONCJINBMN == 11)
		{
			result = 10;
		}
		if (DHONCJINBMN == 13)
		{
			result = 100;
		}
		if (DHONCJINBMN == 15)
		{
			result = 100;
		}
		if (DHONCJINBMN == 25)
		{
			result = 50;
		}
		if (DHONCJINBMN == 55)
		{
			result = 25;
		}
		return result;
	}

	public static void HMIPIPCKMKJ(int JNCFFGOIJMF = 0)
	{
		if (LIPNHOMGGHF.FAKHAFKOBPB == 50 && NAEEIFNFBBO.JMIEFJJPFPE > 0 && FFCEGMEAIBP.LOBDMDPMFLK != 0 && lightOverrideTim == 0 && NAEEIFNFBBO.PMEEFNOLAGF(0, 1000000 * NAEEIFNFBBO.LPNCPCPAIAF, 1) == 0 && EAEBFCBBMCN(location) == 0)
		{
			CHLPMKEGJBJ.DNNPEAOCDOG(CHLPMKEGJBJ.NECJHHECGIG, -0.1f);
			CHLPMKEGJBJ.KIKKPCJGDLM(0, 7, 1f);
			CHLPMKEGJBJ.KIKKPCJGDLM(0, 8, 1f);
			FFCEGMEAIBP.MBJFIEPNHPP += 100f;
			lightOverrideSetting = -NAEEIFNFBBO.PMEEFNOLAGF(2, 4);
			lightOverrideTim = NAEEIFNFBBO.PMEEFNOLAGF(180, 1800);
		}
		int num = lightSetting;
		lightSetting = lightDefault;
		lightSpeed = 0.1f;
		if (NAEEIFNFBBO.CBMHGKFFHJE == 1 && NAEEIFNFBBO.EPNLHPHFEOB > 0 && FFCEGMEAIBP.LOBDMDPMFLK == 0)
		{
			if (Progress.hours >= 18 || Progress.hours <= 7)
			{
				lightSetting = -1;
			}
			if (Progress.hours >= 20 || Progress.hours <= 5)
			{
				lightSetting = -2;
			}
			if (Progress.hours >= 22 || Progress.hours <= 3)
			{
				lightSetting = -3;
			}
			lightSpeed = 0.002f;
			if (Progress.clockSpeed > 1)
			{
				lightSpeed *= 20f;
			}
			if (Progress.show[Progress.date] > 0 && Progress.hours >= 8 && Progress.hours <= Progress.callTime + 1 && ((location >= 2 && location <= 7) || location == 12 || (location == 21 && Progress.hours >= Progress.callTime - 1)))
			{
				lightSetting = 0;
				lightSpeed = 0.1f;
			}
			if (NEGAFEHECNL.LODPJDDLEKI >= 900 && NEGAFEHECNL.LODPJDDLEKI <= 999)
			{
				lightSetting = 0;
				lightSpeed = 0.1f;
			}
			if (location == 8 && (Progress.hours >= 19 || Progress.hours <= 2))
			{
				lightSetting = 2;
				lightSpeed = 0.1f;
			}
			if (location == 17 && lightSetting >= -1 && lightSetting <= 0)
			{
				lightSetting = -2;
			}
		}
		if (LIPNHOMGGHF.FAKHAFKOBPB == 50 && FFCEGMEAIBP.LOBDMDPMFLK == 1 && FFCEGMEAIBP.LPBCEGPJNMF > 0 && FFCEGMEAIBP.CPIENHFFDCN >= 0f && FFCEGMEAIBP.CPIENHFFDCN <= 5f && lightDefault > -3)
		{
			DFOGOCNBECG dFOGOCNBECG = NJBJIIIACEP.OAAMGFLINOB[FFCEGMEAIBP.LPBCEGPJNMF];
			if (dFOGOCNBECG.AHBNKMMMGFI < 170f)
			{
				lightSetting = dFOGOCNBECG.EMDMDLNJFKP.light;
				lightSpeed = 0.1f;
			}
		}
		if (LIPNHOMGGHF.FAKHAFKOBPB == 50 && lightOverrideTim > 0)
		{
			lightSetting = lightOverrideSetting;
			lightOverrideTim--;
		}
		if (FFCEGMEAIBP.LOBDMDPMFLK != 0 && EAEBFCBBMCN(location) > 0 && lightSetting > 0)
		{
			lightSetting = 0;
		}
		if (NAEEIFNFBBO.JMIEFJJPFPE == 0)
		{
			lightSetting = 0;
		}
		if (location != 17 || FFCEGMEAIBP.LOBDMDPMFLK == 1 || JNCFFGOIJMF == 1)
		{
			if (lightSetting == -4)
			{
				lightTarget = new Color(0.1f, 0.15f, 0.2f);
				bulbTarget = new Color(0.4f, 0.3f, 0.2f);
				bulbTargetBright = 0.3f;
			}
			if (lightSetting == -3)
			{
				lightTarget = new Color(0.25f, 0.3f, 0.35f);
				bulbTarget = new Color(0.5f, 0.4f, 0.3f);
				bulbTargetBright = 0.4f;
			}
			if (lightSetting == -2)
			{
				lightTarget = new Color(0.5f, 0.6f, 0.7f);
				bulbTarget = new Color(0.7f, 0.6f, 0.5f);
				bulbTargetBright = 0.4f;
			}
			if (lightSetting == -1)
			{
				lightTarget = new Color(0.9f, 0.8f, 0.7f);
				bulbTarget = new Color(0.9f, 0.8f, 0.7f);
				bulbTargetBright = 0.5f;
			}
			if (lightSetting == 0)
			{
				lightTarget = new Color(1f, 1f, 1f);
				bulbTarget = new Color(1f, 0.95f, 0.8f);
				bulbTargetBright = 0.6f;
			}
		}
		if (lightSetting == 1 && (NAEEIFNFBBO.PMEEFNOLAGF(0, 50, 1) == 0 || num != lightSetting))
		{
			lightTarget = new Color(UnityEngine.Random.Range(0.1f, 1f), UnityEngine.Random.Range(0.1f, 1f), UnityEngine.Random.Range(0.1f, 1f));
			bulbTarget = new Color(UnityEngine.Random.Range(0.1f, 1f), UnityEngine.Random.Range(0.1f, 1f), UnityEngine.Random.Range(0.1f, 1f));
			bulbTargetBright = UnityEngine.Random.Range(0.4f, 0.6f);
			lightSpeed = 0.01f;
		}
		if (lightSetting == 2 && (NAEEIFNFBBO.PMEEFNOLAGF(0, 5, 1) == 0 || num != lightSetting))
		{
			lightTarget = new Color(UnityEngine.Random.Range(0.1f, 1f), UnityEngine.Random.Range(0.1f, 1f), UnityEngine.Random.Range(0.1f, 1f));
			bulbTarget = new Color(UnityEngine.Random.Range(0.1f, 1f), UnityEngine.Random.Range(0.1f, 1f), UnityEngine.Random.Range(0.1f, 1f));
			bulbTargetBright = UnityEngine.Random.Range(0.4f, 0.6f);
			lightSpeed = 0.25f;
		}
		if (lightSetting == 3 && (NAEEIFNFBBO.PMEEFNOLAGF(0, 50, 1) == 0 || num != lightSetting))
		{
			lightTarget = new Color(UnityEngine.Random.Range(0f, 0.5f), UnityEngine.Random.Range(0f, 0.5f), UnityEngine.Random.Range(0f, 0.5f));
			bulbTarget = new Color(UnityEngine.Random.Range(0f, 0.5f), UnityEngine.Random.Range(0f, 0.5f), UnityEngine.Random.Range(0f, 0.5f));
			bulbTargetBright = UnityEngine.Random.Range(0.4f, 0.6f);
			lightSpeed = 0.01f;
		}
		if (lightSetting == 4 && (NAEEIFNFBBO.PMEEFNOLAGF(0, 5, 1) == 0 || num != lightSetting))
		{
			lightTarget = new Color(UnityEngine.Random.Range(0.1f, 0.5f), UnityEngine.Random.Range(0.1f, 0.5f), UnityEngine.Random.Range(0.1f, 0.5f));
			bulbTarget = new Color(UnityEngine.Random.Range(0.1f, 0.5f), UnityEngine.Random.Range(0.1f, 0.5f), UnityEngine.Random.Range(0.1f, 0.5f));
			bulbTargetBright = UnityEngine.Random.Range(0.4f, 0.6f);
			lightSpeed = 0.25f;
		}
		if (lightSetting == 5 && (NAEEIFNFBBO.PMEEFNOLAGF(0, 25, 1) == 0 || num != lightSetting))
		{
			lightTarget = new Color(UnityEngine.Random.Range(0.5f, 1f), 0f, 0f);
			bulbTarget = new Color(UnityEngine.Random.Range(0.5f, 1f), UnityEngine.Random.Range(0f, 0.5f), UnityEngine.Random.Range(0f, 0.5f));
			bulbTargetBright = UnityEngine.Random.Range(0.4f, 0.6f);
			lightSpeed = 0.05f;
		}
		if (lightSetting == 6 && (NAEEIFNFBBO.PMEEFNOLAGF(0, 25, 1) == 0 || num != lightSetting))
		{
			lightTarget = new Color(0f, UnityEngine.Random.Range(0.5f, 1f), 0f);
			bulbTarget = new Color(UnityEngine.Random.Range(0f, 0.5f), UnityEngine.Random.Range(0.5f, 1f), UnityEngine.Random.Range(0f, 0.5f));
			bulbTargetBright = UnityEngine.Random.Range(0.4f, 0.6f);
			lightSpeed = 0.05f;
		}
		if (lightSetting == 7 && (NAEEIFNFBBO.PMEEFNOLAGF(0, 25, 1) == 0 || num != lightSetting))
		{
			lightTarget = new Color(0f, 0f, UnityEngine.Random.Range(0.5f, 1f));
			bulbTarget = new Color(UnityEngine.Random.Range(0f, 0.5f), UnityEngine.Random.Range(0f, 0.5f), UnityEngine.Random.Range(0.5f, 1f));
			bulbTargetBright = UnityEngine.Random.Range(0.4f, 0.6f);
			lightSpeed = 0.05f;
		}
		if (lightSetting == 8 && (NAEEIFNFBBO.PMEEFNOLAGF(0, 25, 1) == 0 || num != lightSetting))
		{
			float num2 = UnityEngine.Random.Range(0.8f, 1f);
			float num3 = UnityEngine.Random.Range(num2 / 2f, num2);
			float b = UnityEngine.Random.Range(0f, num3);
			lightTarget = new Color(num2, num3, b);
			num2 = UnityEngine.Random.Range(0.8f, 1f);
			num3 = UnityEngine.Random.Range(num2 / 2f, num2);
			b = UnityEngine.Random.Range(0f, num3);
			bulbTarget = new Color(num2, num3, b);
			bulbTargetBright = UnityEngine.Random.Range(0.4f, 0.6f);
			lightSpeed = 0.05f;
		}
		if (lightSetting == 9 && (NAEEIFNFBBO.PMEEFNOLAGF(0, 25, 1) == 0 || num != lightSetting))
		{
			float num4 = UnityEngine.Random.Range(0.5f, 1f);
			float g = UnityEngine.Random.Range(num4 / 2f, num4);
			float b2 = UnityEngine.Random.Range(0.5f, 1f);
			lightTarget = new Color(num4, g, b2);
			num4 = UnityEngine.Random.Range(0.5f, 1f);
			g = UnityEngine.Random.Range(num4 / 2f, num4);
			b2 = UnityEngine.Random.Range(0.5f, 1f);
			bulbTarget = new Color(num4, g, b2);
			bulbTargetBright = UnityEngine.Random.Range(0.4f, 0.6f);
			lightSpeed = 0.05f;
		}
		if (lightSetting >= 5 && FFCEGMEAIBP.LOBDMDPMFLK == 2)
		{
			lightSpeed = 0.01f;
		}
		if (location == 17)
		{
			if (NAEEIFNFBBO.PMEEFNOLAGF(0, 30) == 0)
			{
				lightTargetAngle = new Vector3(NAEEIFNFBBO.PMEEFNOLAGF(-90, 90), NAEEIFNFBBO.PMEEFNOLAGF(90, 270), 0f);
			}
			if (NAEEIFNFBBO.PMEEFNOLAGF(0, 30) == 0)
			{
				bulbTarget = new Color(UnityEngine.Random.Range(0.5f, 1f), UnityEngine.Random.Range(0.5f, 1f), UnityEngine.Random.Range(0.5f, 1f));
			}
			if (NAEEIFNFBBO.PMEEFNOLAGF(0, 30) == 0)
			{
				bulbTargetBright = UnityEngine.Random.Range(0.4f, 0.8f);
			}
		}
		if (JNCFFGOIJMF > 0)
		{
			lightSpeed = 1f;
		}
		if (lightColour != lightTarget || JNCFFGOIJMF > 0)
		{
			lightColour = Color.Lerp(lightColour, lightTarget, lightSpeed * MBLIOKEDHHB.MCJHGEHEPMD);
			RenderSettings.ambientLight = lightColour;
			CJMBGNBDOFI(0);
		}
		if (gLight != null && NAEEIFNFBBO.JMIEFJJPFPE >= 2)
		{
			if (bulbColour != bulbTarget || JNCFFGOIJMF > 0)
			{
				bulbColour = Color.Lerp(bulbColour, bulbTarget, lightSpeed * MBLIOKEDHHB.MCJHGEHEPMD);
				gBulb.color = bulbColour;
			}
			if (bulbBright != bulbTargetBright || JNCFFGOIJMF > 0)
			{
				bulbBright = NAEEIFNFBBO.IFDOICDHAFC(bulbBright, bulbTargetBright, lightSpeed, 0.01f);
				gBulb.intensity = bulbBright;
			}
			if (lightAngle != lightTargetAngle)
			{
				lightAngle = Vector3.Lerp(lightAngle, lightTargetAngle, 0.05f * MBLIOKEDHHB.MCJHGEHEPMD);
				gLight.transform.eulerAngles = lightAngle;
			}
		}
		if (lightSources > 1f)
		{
			lightSources = 1f;
		}
		if (lightSetting == 0)
		{
			lightSources /= 2f;
		}
		if (lightSources > 0f || lightOldSources > 0f)
		{
			RenderSettings.ambientLight = Color.Lerp(lightColour, new Color(lightColour.r + 0.3f, lightColour.g + 0.2f, lightColour.b + 0.1f), lightSources);
			if (gLight != null)
			{
				gBulb.color = Color.Lerp(bulbColour, new Color(bulbColour.r + 0.3f, bulbColour.g + 0.2f, bulbColour.b + 0.1f), lightSources);
				gBulb.intensity = bulbBright + lightSources / 10f;
			}
		}
		lightOldSources = lightSources;
		lightSources = 0f;
	}

	public static void JDFPHEOPDJN()
	{
		GameObject gameObject = null;
		if (fog == 6)
		{
			if (gRain == null)
			{
				gRain = UnityEngine.Object.Instantiate(Resources.Load("Particles/Rain") as GameObject);
				gameObject = gRain;
			}
			if (gRain != null)
			{
				gRain.SetActive(value: true);
				if (LIPNHOMGGHF.FAKHAFKOBPB == 14)
				{
					gRain.GetComponent<ParticleSystem>().Play();
				}
			}
		}
		else if (gRain != null)
		{
			gRain.SetActive(value: false);
		}
		if (fog == 7)
		{
			if (gSnow == null)
			{
				gSnow = UnityEngine.Object.Instantiate(Resources.Load("Particles/Snow") as GameObject);
				gameObject = gSnow;
			}
			if (gSnow != null)
			{
				gSnow.SetActive(value: true);
				if (LIPNHOMGGHF.FAKHAFKOBPB == 14)
				{
					gSnow.GetComponent<ParticleSystem>().Play();
				}
			}
		}
		else if (gSnow != null)
		{
			gSnow.SetActive(value: false);
		}
		if (LIPNHOMGGHF.FAKHAFKOBPB == 14 || !(gameObject != null))
		{
			return;
		}
		ParticleSystem component = gameObject.GetComponent<ParticleSystem>();
		ParticleSystem.MainModule main = component.main;
		if (location == 3)
		{
			gameObject.transform.position = new Vector3(0f, gameObject.transform.position.y, 120f);
		}
		if (location == 7)
		{
			gameObject.transform.position = new Vector3(0f, gameObject.transform.position.y, 105f);
		}
		if (location == 13)
		{
			gameObject.transform.position = new Vector3(0f, gameObject.transform.position.y, 100f);
		}
		if (location == 20)
		{
			gameObject.transform.position = new Vector3(120f, gameObject.transform.position.y, 0f);
		}
		if (location == 25)
		{
			gameObject.transform.position = new Vector3(NAEEIFNFBBO.CFPJBJFFJFH(-110, 100), gameObject.transform.position.y, 0f);
		}
		if (location >= 50 && location <= 54)
		{
			gameObject.transform.position = new Vector3(0f, gameObject.transform.position.y, 107f);
		}
		if (location == 55)
		{
			gameObject.transform.position = new Vector3(-40f, gameObject.transform.position.y, -117f);
		}
		if (location == 3 || location == 7 || location == 13 || location == 20 || location == 25 || (location >= 50 && location <= 55))
		{
			gameObject.transform.localScale = new Vector3(3f, gameObject.transform.localScale.y * 0.75f, 3f);
			if (gameObject == gSnow)
			{
				main.startSize = new ParticleSystem.MinMaxCurve(0.5f, 1f);
			}
			if (gameObject == gRain)
			{
				main.startSize = new ParticleSystem.MinMaxCurve(0.1f, 0.2f);
				gameObject.GetComponent<AudioSource>().volume = 0.1f;
			}
		}
		if (location == 10 || location == 18 || location == 22 || location == 23 || location == 24 || location == 49)
		{
			gameObject.transform.localScale = new Vector3(10f, gameObject.transform.localScale.y, 10f);
		}
		component.Play();
		AudioSource component2 = gameObject.GetComponent<AudioSource>();
		if (component2 != null)
		{
			component2.volume *= CHLPMKEGJBJ.LPEEMOBBPDE * CHLPMKEGJBJ.LPEEMOBBPDE;
		}
	}

	public static void OJLPDBPHAEO(int JDMMIPFDLDG)
	{
		if (JFLEBEBCGFA.COMEDPJDBKM(58) > 0)
		{
			no_baskets = JDMMIPFDLDG;
			gBasket = new GameObject[no_baskets + 1];
			basketNet = new SkinnedMeshRenderer[no_baskets + 1];
			basketSwish = new float[no_baskets + 1];
			for (int i = 1; i <= no_baskets; i++)
			{
				gBasket[i] = gArena.transform.Find("Hoop0" + i + "/Net0" + i).gameObject;
				basketNet[i] = gBasket[i].GetComponent<SkinnedMeshRenderer>();
			}
		}
	}

	public static void PKGNPACOIGI(int COBFMGJIDJE, int NLDPMDNKGIC)
	{
		if (COBFMGJIDJE >= 1 && COBFMGJIDJE <= no_sides)
		{
			cageAnim[COBFMGJIDJE] = NLDPMDNKGIC;
			cageAnimTim[COBFMGJIDJE] = 0;
			return;
		}
		for (COBFMGJIDJE = 1; COBFMGJIDJE <= no_sides; COBFMGJIDJE++)
		{
			cageAnim[COBFMGJIDJE] = NLDPMDNKGIC;
			cageAnimTim[COBFMGJIDJE] = 0;
		}
	}

	public static string AAHLEKMEGKL(int NLAILIEMILA)
	{
		string result = "None";
		if (LIPNHOMGGHF.FAKHAFKOBPB == 14)
		{
			result = "Normal";
		}
		if (NLAILIEMILA == -4)
		{
			result = "Blackout";
		}
		if (NLAILIEMILA == -3)
		{
			result = "Dark";
		}
		if (NLAILIEMILA == -2)
		{
			result = "Twilight";
		}
		if (NLAILIEMILA == -1)
		{
			result = "Dusk";
		}
		if (NLAILIEMILA == 1)
		{
			result = "Smooth Disco";
		}
		if (NLAILIEMILA == 2)
		{
			result = "Fast Disco";
		}
		if (NLAILIEMILA == 3)
		{
			result = "Smooth Murkiness";
		}
		if (NLAILIEMILA == 4)
		{
			result = "Fast Murkiness";
		}
		if (NLAILIEMILA == 5)
		{
			result = "Reds";
		}
		if (NLAILIEMILA == 6)
		{
			result = "Greens";
		}
		if (NLAILIEMILA == 7)
		{
			result = "Blues";
		}
		if (NLAILIEMILA == 8)
		{
			result = "Yellows";
		}
		if (NLAILIEMILA == 9)
		{
			result = "Pinks";
		}
		return result;
	}

	public static float KJOEBADBOME(float MMBJPONJJGM, float EJOKLBHLEEJ, float FNFJENPGCHM)
	{
		float num = ground;
		if (Terrain.activeTerrain != null)
		{
			num = Terrain.activeTerrain.SampleHeight(new Vector3(MMBJPONJJGM, EJOKLBHLEEJ, FNFJENPGCHM));
		}
		if (arenaShape == 5)
		{
			if (MMBJPONJJGM >= -10f && MMBJPONJJGM <= 10f && FNFJENPGCHM >= 51f)
			{
				num += (80f - (131f - FNFJENPGCHM)) / 8f;
				if (num > 10f)
				{
					num = 10f;
				}
			}
			if (MMBJPONJJGM >= -70f && MMBJPONJJGM <= 70f && FNFJENPGCHM >= 137f)
			{
				num = 10f;
			}
		}
		if (location == 8 && MMBJPONJJGM > 49f && FNFJENPGCHM < 51f && FNFJENPGCHM > 10f)
		{
			num = 33f * (Mathf.Abs(FNFJENPGCHM - 51f) / 63f);
			if (num > 33f)
			{
				num = 33f;
			}
		}
		if (location == 9)
		{
			if (FNFJENPGCHM > -12f && FNFJENPGCHM < 12f)
			{
				if (MMBJPONJJGM < -102f)
				{
					num = 17f * ((Mathf.Abs(MMBJPONJJGM) - 102f) / 35f);
					if (num > 17f)
					{
						num = 17f;
					}
				}
				if (MMBJPONJJGM > 126f)
				{
					num = 32.5f * ((MMBJPONJJGM - 126f) / 52f);
					if (num > 32.5f)
					{
						num = 32.5f;
					}
				}
			}
			else if (MMBJPONJJGM < -127f)
			{
				num = -9f;
			}
			if (FNFJENPGCHM > 37f && FNFJENPGCHM < 62f)
			{
				num = ((!(Mathf.Abs(vehiclePosition) <= 5f) || !(Mathf.Abs(vehicleAccel) <= 0.01f) || !(MMBJPONJJGM > -90f) || !(MMBJPONJJGM < 90f) || !(EJOKLBHLEEJ >= ground)) ? (-9f) : ground);
			}
			if (FNFJENPGCHM < -37.5f)
			{
				num = -9f;
			}
		}
		if (location == 17 && FNFJENPGCHM < 28f)
		{
			num = 0.5f + 0.11f * Mathf.Abs(28f - FNFJENPGCHM);
			if (num > 10.4f)
			{
				num = 10.4f;
			}
		}
		if (location == 18)
		{
			if (FNFJENPGCHM >= -3f && FNFJENPGCHM < 50f)
			{
				num = ground;
				num -= 12f * (Mathf.Abs(FNFJENPGCHM - 50f) / 52f);
				if (num > ground)
				{
					num = ground;
				}
			}
			if (FNFJENPGCHM < -3f)
			{
				num = -12f;
				num -= 54f * (Mathf.Abs(FNFJENPGCHM + 3f) / 400f);
			}
			if (FNFJENPGCHM > 1f && FNFJENPGCHM <= 50f && MMBJPONJJGM > -156f && MMBJPONJJGM < 90f)
			{
				num = ground;
			}
			if (FNFJENPGCHM > -18f && FNFJENPGCHM < 1f)
			{
				if (MMBJPONJJGM > -103f && MMBJPONJJGM < -58f)
				{
					num = -12f;
					num += 12f * (Mathf.Abs(MMBJPONJJGM + 103f) / 28f);
					if (num > ground)
					{
						num = ground;
					}
				}
				if (MMBJPONJJGM > -9f && MMBJPONJJGM < 36f)
				{
					num = -12f;
					num += 12f * (Mathf.Abs(MMBJPONJJGM - 36f) / 27f);
					if (num > ground)
					{
						num = ground;
					}
				}
			}
			if (MMBJPONJJGM > -133f && MMBJPONJJGM < -88f && FNFJENPGCHM > 47f && FNFJENPGCHM < 100f)
			{
				num = ((!(FNFJENPGCHM > 50f)) ? 1.5f : 3.1f);
			}
		}
		if (location == 19 && LIPNHOMGGHF.FAKHAFKOBPB != 14 && MMBJPONJJGM > -53.5f && MMBJPONJJGM < 53.5f && FNFJENPGCHM > -37.5f && FNFJENPGCHM < 39.5f)
		{
			num = -18.5f;
		}
		if (location == 20)
		{
			if (FNFJENPGCHM > 47f && MMBJPONJJGM > -22f && MMBJPONJJGM < 29f)
			{
				num = 1f;
			}
			if (FNFJENPGCHM > 47f && MMBJPONJJGM > -18f && MMBJPONJJGM < 24f)
			{
				num = 2.5f;
			}
			if (FNFJENPGCHM > 43f && MMBJPONJJGM > -4f && MMBJPONJJGM < 10f)
			{
				num = 4f;
			}
		}
		if (location == 21 && FNFJENPGCHM > 24f)
		{
			num = ground + (FNFJENPGCHM - 24f);
			if (num > ground + 2.1f)
			{
				num = ground + 2.1f;
			}
		}
		if (location == 24)
		{
			if (num < ground)
			{
				num = ground;
			}
			if (MMBJPONJJGM > -124f && MMBJPONJJGM < -104f && FNFJENPGCHM > 50f && FNFJENPGCHM < 131f)
			{
				num = ground + (FNFJENPGCHM - 50f) / 1.8f;
				if (num > ground + 6.5f)
				{
					num = ground + 6.5f;
				}
			}
			if (MMBJPONJJGM > -31f && MMBJPONJJGM < 31f && FNFJENPGCHM > 50f && FNFJENPGCHM < 129f)
			{
				num = ground + 1.3f;
			}
			if (MMBJPONJJGM > 75f && MMBJPONJJGM < 153f && FNFJENPGCHM > 50f && FNFJENPGCHM < 113f)
			{
				num = ground + 1.3f;
			}
			if (MMBJPONJJGM > 104f && MMBJPONJJGM < 124f && FNFJENPGCHM > -128f && FNFJENPGCHM < -48f)
			{
				num = ground + (Mathf.Abs(FNFJENPGCHM) - 48f) / 1.8f;
				if (num > ground + 6.5f)
				{
					num = ground + 6.5f;
				}
			}
			if (MMBJPONJJGM > -31f && MMBJPONJJGM < 31f && FNFJENPGCHM > -126f && FNFJENPGCHM < -48f)
			{
				num = ground + 1.3f;
			}
			if (MMBJPONJJGM > -153f && MMBJPONJJGM < -74f && FNFJENPGCHM > -109f && FNFJENPGCHM < -48f)
			{
				num = ground + 1.3f;
			}
		}
		if (location == 27)
		{
			if (FNFJENPGCHM < 28f)
			{
				num = 0.5f + 0.11f * Mathf.Abs(28f - FNFJENPGCHM);
				if (num > 10.4f)
				{
					num = 10.4f;
				}
			}
			if (FNFJENPGCHM >= 77f)
			{
				num = ground + 7f;
				if (FNFJENPGCHM < 80f)
				{
					num += 1.3f;
				}
			}
		}
		if (location == 49)
		{
			if (MMBJPONJJGM > 95f && MMBJPONJJGM < 105f && FNFJENPGCHM < -50f && FNFJENPGCHM > -55f)
			{
				num += (Mathf.Abs(FNFJENPGCHM) - 50f) * 0.75f;
			}
			if (FNFJENPGCHM > 86.5f && FNFJENPGCHM < 96.5f && MMBJPONJJGM < -60.5f && MMBJPONJJGM > -65f)
			{
				num += (Mathf.Abs(MMBJPONJJGM) - 60.5f) * 0.75f;
			}
			if (num < ground)
			{
				num = ground;
			}
		}
		if (LIPNHOMGGHF.FAKHAFKOBPB == 60)
		{
			num = 0f;
		}
		if (num == ringGround)
		{
			num -= 0.01f;
		}
		return num;
	}

	public static Vector3 KDBMGNBHPGP(int EOACDBFKAJN, int HJANGKEJCJE)
	{
		float x = 0f;
		float z = 0f;
		if (HJANGKEJCJE == 8)
		{
			int num = NAEEIFNFBBO.PMEEFNOLAGF(0, 5);
			if (num <= 2)
			{
				x = UnityEngine.Random.Range(-30f, 15f);
				z = UnityEngine.Random.Range(34f, 37f);
			}
			if (num == 3)
			{
				x = -41f + UnityEngine.Random.Range(-2f, 2f);
				z = -42f + UnityEngine.Random.Range(-3f, 3f);
			}
			if (num == 4)
			{
				x = 7.5f + UnityEngine.Random.Range(-2f, 2f);
				z = -50f + UnityEngine.Random.Range(-3f, 3f);
			}
			if (num == 5)
			{
				x = 45f + UnityEngine.Random.Range(-2f, 2f);
				z = UnityEngine.Random.Range(-3f, 3f);
			}
		}
		return new Vector3(x, 0f, z);
	}

	public static void DAHIPNIAIDB(Transform HFDOJOOGECF, int GAKMCCCAIGM = 0)
	{
		if (HFDOJOOGECF != null)
		{
			string text = "";
			string text2 = "";
			int num = 0;
			if (NAEEIFNFBBO.PMEEFNOLAGF(0, 300, 1) == 0 || GAKMCCCAIGM != 0)
			{
				if (LIPNHOMGGHF.FAKHAFKOBPB == 50 && FFCEGMEAIBP.LOBDMDPMFLK > 0 && FFCEGMEAIBP.LPBCEGPJNMF > 0 && FFCEGMEAIBP.NJPKCMBLMLG != -1095)
				{
					DFOGOCNBECG dFOGOCNBECG = NJBJIIIACEP.OAAMGFLINOB[FFCEGMEAIBP.LPBCEGPJNMF];
					if (dFOGOCNBECG.AHBNKMMMGFI == 2f)
					{
						if (dFOGOCNBECG.FIEMGOLBHIO == 1 && dFOGOCNBECG.DEMGOJPEHLJ > 0)
						{
							text2 = "with " + NJBJIIIACEP.OAAMGFLINOB[dFOGOCNBECG.DEMGOJPEHLJ].EMDMDLNJFKP.name;
						}
						int num2 = dFOGOCNBECG.EMDMDLNJFKP.FBIIPBMKAGK();
						if (FFCEGMEAIBP.LOBDMDPMFLK == 1 && FFCEGMEAIBP.OLJFOJOLLOM > 0 && Mathf.Abs(FFCEGMEAIBP.NJPKCMBLMLG) != 1093)
						{
							text = dFOGOCNBECG.EMDMDLNJFKP.BEMDBFHJFAB(dFOGOCNBECG.BJCDPBNOGOB());
							if (num2 == 4 && FFCEGMEAIBP.LOBDMDPMFLK == 1 && FFCEGMEAIBP.OLJFOJOLLOM > 0)
							{
								text2 = Characters.fedData[dFOGOCNBECG.EMDMDLNJFKP.fed].beltName[num2] + " Champions";
							}
						}
						else
						{
							text = dFOGOCNBECG.EMDMDLNJFKP.name;
							if (num2 > 0)
							{
								text2 = Characters.fedData[dFOGOCNBECG.EMDMDLNJFKP.fed].beltName[num2] + " Champion";
							}
						}
						if (dFOGOCNBECG.EMDMDLNJFKP.fed != Characters.fed)
						{
							text2 = Characters.fedData[dFOGOCNBECG.EMDMDLNJFKP.fed].name;
						}
						if (FFCEGMEAIBP.LOBDMDPMFLK == 2 && dFOGOCNBECG.FIEMGOLBHIO == 1 && FFCEGMEAIBP.OLJFOJOLLOM < 0)
						{
							if (FFCEGMEAIBP.LAOPDIJDEGM - FFCEGMEAIBP.MJNCOHDHJKB == 0)
							{
								text2 = "Last entrant";
							}
							if (FFCEGMEAIBP.LAOPDIJDEGM - FFCEGMEAIBP.MJNCOHDHJKB == 1)
							{
								text2 = "1 entrant remaining";
							}
							if (FFCEGMEAIBP.LAOPDIJDEGM - FFCEGMEAIBP.MJNCOHDHJKB > 1)
							{
								text2 = FFCEGMEAIBP.LAOPDIJDEGM - FFCEGMEAIBP.MJNCOHDHJKB + " entrants remaining";
							}
						}
						if (GAKMCCCAIGM != 0)
						{
							num = -1;
						}
					}
				}
				if (FFCEGMEAIBP.LOBDMDPMFLK == 2 && FFCEGMEAIBP.OLJFOJOLLOM < 0 && FFCEGMEAIBP.NBAFIEALMHN > 0 && FFCEGMEAIBP.IBGAIDBHGED == FFCEGMEAIBP.NBAFIEALMHN - 1 && FFCEGMEAIBP.LCLHNINHLHO >= 50 && FFCEGMEAIBP.LAOPDIJDEGM > FFCEGMEAIBP.MJNCOHDHJKB)
				{
					text = (60 - FFCEGMEAIBP.LCLHNINHLHO).ToString() ?? "";
					if (FFCEGMEAIBP.LAOPDIJDEGM - FFCEGMEAIBP.MJNCOHDHJKB == 1)
					{
						text2 = "1 entrant remaining";
					}
					if (FFCEGMEAIBP.LAOPDIJDEGM - FFCEGMEAIBP.MJNCOHDHJKB > 1)
					{
						text2 = FFCEGMEAIBP.LAOPDIJDEGM - FFCEGMEAIBP.MJNCOHDHJKB + " entrants remaining";
					}
					if (GAKMCCCAIGM != 0)
					{
						num = -1;
					}
				}
				if (LIPNHOMGGHF.FAKHAFKOBPB == 50 && (GAKMCCCAIGM < 0 || FFCEGMEAIBP.LOBDMDPMFLK < 0))
				{
					text = FFCEGMEAIBP.PGPFHDLODFG[2].text;
					text2 = FFCEGMEAIBP.PGPFHDLODFG[1].text;
					if (text2 == "")
					{
						text2 = FFCEGMEAIBP.PGPFHDLODFG[3].text;
					}
					if (GAKMCCCAIGM != 0)
					{
						num = -1;
					}
				}
				if (LIPNHOMGGHF.FAKHAFKOBPB == 50 && LIPNHOMGGHF.ANFMAHGLGJN > 0 && NAEEIFNFBBO.FBIOCJBMOPD != 0 && MCDCDEBALPI.BKMFPMJIEMG != null && num == 0)
				{
					int num3 = MCDCDEBALPI.EGKAHAEMFPH;
					if (num3 > MCDCDEBALPI.JIPFBHAKFLJ)
					{
						num3 = MCDCDEBALPI.JIPFBHAKFLJ;
					}
					int num4 = NAEEIFNFBBO.PMEEFNOLAGF(0, num3);
					if (MCDCDEBALPI.BKMFPMJIEMG[num4] != null && NAEEIFNFBBO.PMEEFNOLAGF(-MCDCDEBALPI.JIPFBHAKFLJ, num3) >= 0)
					{
						Debug.Log("Displaying match photo #" + num4 + " / " + num3);
						HFDOJOOGECF.GetComponent<Renderer>().materials[0].SetTexture("_MainTex", MCDCDEBALPI.BKMFPMJIEMG[num4]);
						num = 1;
					}
				}
				if (num == 0)
				{
					if (LIPNHOMGGHF.FAKHAFKOBPB == 50 && NAEEIFNFBBO.PMEEFNOLAGF(0, 3) == 0)
					{
						int num4 = NAEEIFNFBBO.PMEEFNOLAGF(0, 9);
						text = "Let's take it outside...";
						text2 = "#RoamingEmpire";
						if (num4 == 1)
						{
							text = "Thanks for playing!";
							text2 = "25 Years";
						}
						if (num4 == 2)
						{
							text = "Hard Time III";
							text2 = "Out Now!";
						}
						if (num4 == 3)
						{
							text = "The most positively reviewed wrestling game!";
							text2 = "- Steam";
						}
						if (num4 == 4)
						{
							text = "The most downloaded combat sports game of all time!";
							text2 = "- Wrestling Revolution 3D";
						}
						if (num4 == 5)
						{
							text = "The longest reigning champion on the store!";
							text2 = "- Wrestling Revolution (2012)";
						}
						if (num4 == 6)
						{
							text = "Follow all the latest developments...";
							text2 = "@MDickieDotcom";
						}
						if (num4 == 7)
						{
							text = "4 more years!";
							text2 = "#WrestlingEmpire";
						}
						if (num4 == 8)
						{
							text = "Go back to school!";
							text2 = "#OldSchool";
						}
						if (num4 == 9)
						{
							text = "Don't try this at home!";
							text2 = "";
						}
						if (NAEEIFNFBBO.CBMHGKFFHJE > 0 && NAEEIFNFBBO.PMEEFNOLAGF(0, 3) > 0)
						{
							text = Progress.CNAMECMHPLK(Progress.date, Progress.year);
							text2 = Progress.NDJENMEHCOE(Progress.date, Progress.fed);
							if (NAEEIFNFBBO.CBMHGKFFHJE == 2)
							{
								num4 = NAEEIFNFBBO.PMEEFNOLAGF(-1, 4);
								if (num4 == 1 || num4 == 2)
								{
									text = NAEEIFNFBBO.OHLEIAPHGOH("", Progress.attendance[Progress.date]);
									text2 = "@ " + Atlas.name[Progress.territory[Progress.date]];
								}
								if (num4 == 3 && FFCEGMEAIBP.NHMKFGOLHJA != 0)
								{
									text = "We love " + Atlas.DBFEEPCMHEM(FFCEGMEAIBP.NHMKFGOLHJA, 1) + "!";
									text2 = "- " + Atlas.name[Progress.territory[Progress.date]];
								}
								if (num4 == 4 && FFCEGMEAIBP.FEAOFHKANPP != 0)
								{
									text = "We hate " + Atlas.DBFEEPCMHEM(FFCEGMEAIBP.FEAOFHKANPP, -1) + "!";
									text2 = "- " + Atlas.name[Progress.territory[Progress.date]];
								}
							}
						}
						if (Characters.fed > 0 && NAEEIFNFBBO.PMEEFNOLAGF(0, 3) == 0)
						{
							text = Characters.fedData[Characters.fed].name;
							text2 = "#" + Characters.fedData[Characters.fed].shortName;
							if (NAEEIFNFBBO.CBMHGKFFHJE > 0)
							{
								text2 = Progress.NDJENMEHCOE(Progress.date, Progress.fed);
							}
						}
						if (NAEEIFNFBBO.PMEEFNOLAGF(0, 3) == 0)
						{
							text = FFCEGMEAIBP.ANMHOOBBIPL(2);
							text = text.Replace("'", "");
							text2 = "";
							if (Characters.fed > 0)
							{
								text2 = Characters.fedData[Characters.fed].name;
							}
						}
						if (NAEEIFNFBBO.KOJHOLFFKFG <= 0 && NAEEIFNFBBO.PMEEFNOLAGF(0, 3) == 0)
						{
							text = "Turn Pro to see how far you could go!";
							text2 = "$3.99 per year";
						}
						num = -1;
					}
					else
					{
						Debug.Log("Displaying preset screen");
						HFDOJOOGECF.GetComponent<Renderer>().materials[0].SetTexture("_MainTex", PFKAPGFJKHH.COOPLGBNCLF[NAEEIFNFBBO.PMEEFNOLAGF(1, PFKAPGFJKHH.KCHBKLJOOCH)]);
						text = "";
						text2 = "";
						num = 2;
					}
				}
			}
			if (text != "" || text2 != "")
			{
				Debug.Log("Displaying message: " + text + " " + text2);
				HFDOJOOGECF.GetComponent<Renderer>().materials[0].SetTexture("_MainTex", PFKAPGFJKHH.COOPLGBNCLF[0]);
				text = text.Replace("&", "+");
				PFKAPGFJKHH.BMLILOJOGFO(HFDOJOOGECF.Find("Canvas/Text01"), text);
				if (text2 != "")
				{
					text2 = text2.Replace("&", "+");
				}
				PFKAPGFJKHH.BMLILOJOGFO(HFDOJOOGECF.Find("Canvas/Text02"), text2);
			}
			else if (num > 0)
			{
				PFKAPGFJKHH.BMLILOJOGFO(HFDOJOOGECF.Find("Canvas/Text01"), "");
				PFKAPGFJKHH.BMLILOJOGFO(HFDOJOOGECF.Find("Canvas/Text02"), "");
			}
			if (NAEEIFNFBBO.FBIOCJBMOPD != 0)
			{
				switch (num)
				{
				case 1:
					HFDOJOOGECF.GetComponent<Renderer>().materials[0].SetTextureScale("_MainTex", new Vector2(0.5f, 0.5f));
					HFDOJOOGECF.GetComponent<Renderer>().materials[0].SetTextureOffset("_MainTex", new Vector2(0.25f, 0.25f));
					break;
				default:
					HFDOJOOGECF.GetComponent<Renderer>().materials[0].SetTextureScale("_MainTex", new Vector2(1f, 1f));
					HFDOJOOGECF.GetComponent<Renderer>().materials[0].SetTextureOffset("_MainTex", new Vector2(0f, 0f));
					break;
				case 0:
					break;
				}
			}
		}
		else
		{
			Debug.Log("Screen transform does not exist?!");
		}
	}

	public static void KJKAGJNFCEG()
	{
		gRing.transform.localScale = new Vector3(16.67f * ringSize, 16.67f, 16.67f * ringSize);
		BNIAGHOEDHA();
		for (cyc = 1; cyc <= no_ropes; cyc++)
		{
			if (cyc < gRope.Length)
			{
				if (no_ropes == 6)
				{
					gRope[cyc].transform.localScale = new Vector3(9f * ringSize, 16.67f, 16.67f);
				}
				else
				{
					gRope[cyc].transform.localScale = new Vector3(16.67f * ringSize, 16.67f, 16.67f);
				}
				gRope[cyc].transform.position = new Vector3(ropeX[cyc], ropeY[cyc], ropeZ[cyc]);
			}
		}
		for (cyc = 1; cyc <= no_sides; cyc++)
		{
			DKGHLEGHEBE(cyc);
		}
	}

	public static void HBCDFHLINJE()
	{
		if (NAEEIFNFBBO.CBMHGKFFHJE == 1)
		{
			weather = 0;
			if (NAEEIFNFBBO.PMEEFNOLAGF(0, 7) == 0)
			{
				weather = 1;
			}
			int num = Progress.PAFPKEILCDE(Progress.date);
			if (num == 12 || num == 1)
			{
				weather = 2;
			}
		}
	}

	public static void LPHCHIMMLOK(int KJELLNJFNGO, float MMBJPONJJGM, float FNFJENPGCHM, int NLDPMDNKGIC, int FDIDJMFDFBO)
	{
		if (no_ropes > 0)
		{
			if (KJELLNJFNGO == 0)
			{
				KJELLNJFNGO = LHHAICFCHKD(MMBJPONJJGM, FNFJENPGCHM);
			}
			if (KJELLNJFNGO >= 1 && KJELLNJFNGO <= no_ropes)
			{
				ropeAnim[KJELLNJFNGO] = NLDPMDNKGIC + OEBKIDNOPOP(KJELLNJFNGO, MMBJPONJJGM, FNFJENPGCHM);
				ropeAnimTim[KJELLNJFNGO] = FDIDJMFDFBO;
			}
		}
	}

	public static void JCFHPFPCKOO()
	{
		if (!(gVehicle != null))
		{
			return;
		}
		if (vehiclePosition <= -85f)
		{
			if (NAEEIFNFBBO.PMEEFNOLAGF(0, 300, 1) == 0)
			{
				CHLPMKEGJBJ.DNNPEAOCDOG(CHLPMKEGJBJ.JOPLJHCBICG[0], -0.2f, -1f);
				vehiclePosition = 100f;
				vehicleTarget = -100f;
			}
			if (NAEEIFNFBBO.PMEEFNOLAGF(0, 300, 1) == 0)
			{
				CHLPMKEGJBJ.DNNPEAOCDOG(CHLPMKEGJBJ.JOPLJHCBICG[0], -0.2f, -1f);
				vehicleTarget = 100f;
			}
			if (NAEEIFNFBBO.PMEEFNOLAGF(0, 200, 1) == 0)
			{
				CHLPMKEGJBJ.DNNPEAOCDOG(CHLPMKEGJBJ.JOPLJHCBICG[0], -0.2f, -1f);
				vehicleTarget = 0f;
			}
		}
		if (vehiclePosition >= 55f)
		{
			if (NAEEIFNFBBO.PMEEFNOLAGF(0, 300, 1) == 0)
			{
				CHLPMKEGJBJ.DNNPEAOCDOG(CHLPMKEGJBJ.JOPLJHCBICG[0], -0.2f, -1f);
				vehiclePosition = -100f;
				vehicleTarget = 100f;
			}
			if (NAEEIFNFBBO.PMEEFNOLAGF(0, 300, 1) == 0)
			{
				CHLPMKEGJBJ.DNNPEAOCDOG(CHLPMKEGJBJ.JOPLJHCBICG[0], -0.2f, -1f);
				vehicleTarget = -100f;
			}
			if (NAEEIFNFBBO.PMEEFNOLAGF(0, 200, 1) == 0)
			{
				CHLPMKEGJBJ.DNNPEAOCDOG(CHLPMKEGJBJ.JOPLJHCBICG[0], -0.2f, -1f);
				vehicleTarget = 0f;
			}
		}
		if (vehiclePosition == 0f && (vehicleDoors == 0f || vehicleDoors >= 1f) && FFCEGMEAIBP.LOBDMDPMFLK != 1 && NAEEIFNFBBO.PMEEFNOLAGF(0, 200, 1) == 0)
		{
			CHLPMKEGJBJ.DNNPEAOCDOG(CHLPMKEGJBJ.JOPLJHCBICG[0], -0.2f, -1f);
			vehicleTarget = 100 * NAEEIFNFBBO.CFPJBJFFJFH(-1, 1);
		}
		if (FFCEGMEAIBP.LOBDMDPMFLK == 2 && FFCEGMEAIBP.OLJFOJOLLOM < 0 && FFCEGMEAIBP.NBAFIEALMHN > 0 && FFCEGMEAIBP.IBGAIDBHGED == FFCEGMEAIBP.NBAFIEALMHN - 1 && FFCEGMEAIBP.LCLHNINHLHO >= 51 && FFCEGMEAIBP.LAOPDIJDEGM > FFCEGMEAIBP.MJNCOHDHJKB)
		{
			vehicleTarget = 0f;
		}
		if (FFCEGMEAIBP.LOBDMDPMFLK == 2 && FFCEGMEAIBP.LPBCEGPJNMF > 0 && NJBJIIIACEP.OAAMGFLINOB[FFCEGMEAIBP.LPBCEGPJNMF].AHBNKMMMGFI < 2f)
		{
			vehicleTarget = 0f;
		}
		if (vehicleAccel < 0.1f)
		{
			vehicleAccel += 0.001f * MBLIOKEDHHB.MCJHGEHEPMD;
		}
		vehiclePosition = NAEEIFNFBBO.IFDOICDHAFC(vehiclePosition, vehicleTarget, 0.1f * vehicleAccel, 0.05f);
		if (vehiclePosition == vehicleTarget)
		{
			vehicleAccel = 0f;
		}
		gVehicle.transform.localPosition = new Vector3(vehiclePosition, gVehicle.transform.localPosition.y, gVehicle.transform.localPosition.z);
		GIMNNPMAKNJ.LCJFMEAFLBH[1].EONCNOGEOFC[4] = gVehicle.transform.position.x - 95f;
		GIMNNPMAKNJ.LCJFMEAFLBH[1].EONCNOGEOFC[1] = gVehicle.transform.position.x + 95f;
		GIMNNPMAKNJ.LCJFMEAFLBH[1].EONCNOGEOFC[3] = GIMNNPMAKNJ.LCJFMEAFLBH[1].EONCNOGEOFC[4];
		GIMNNPMAKNJ.LCJFMEAFLBH[1].EONCNOGEOFC[2] = GIMNNPMAKNJ.LCJFMEAFLBH[1].EONCNOGEOFC[1];
		if (!(vehiclePosition > -85f) || !(vehiclePosition < 55f))
		{
			return;
		}
		if (vehiclePosition == 0f && Progress.bank >= KCGALJGMGLO(11))
		{
			vehicleDoors = NAEEIFNFBBO.IFDOICDHAFC(vehicleDoors, 1f, 0.1f, 0.01f);
		}
		else
		{
			vehicleDoors = NAEEIFNFBBO.IFDOICDHAFC(vehicleDoors, 0f, 0.1f, 0.01f);
		}
		if (vehiclePosition == 0f)
		{
			for (int i = 1; i <= 8; i++)
			{
				GIMNNPMAKNJ.FBEMAEDLBLN[i].AHBNKMMMGFI = 1;
			}
		}
		else
		{
			for (int j = 1; j <= 8; j++)
			{
				GIMNNPMAKNJ.FBEMAEDLBLN[j].AHBNKMMMGFI = 0;
			}
		}
		gVehicleDoorsLeft.transform.localPosition = new Vector3(gVehicleDoorsLeft.transform.localPosition.x, 0f, 0.44f * vehicleDoors);
		gVehicleDoorsRight.transform.localPosition = new Vector3(gVehicleDoorsRight.transform.localPosition.x, 0f, -0.47f * vehicleDoors);
	}

	public static void PFKOJOFJHGB(int JNHFFNPHMOC = 0)
	{
		int num = NAEEIFNFBBO.PMEEFNOLAGF(1, 10);
		int num2 = 27;
		if (location == 21)
		{
			num2 = 5;
		}
		for (int i = 1; i <= num2; i++)
		{
			if (JNHFFNPHMOC == 0)
			{
				crowdTexture[i] = 0;
			}
			int num3 = crowdTexture[i];
			num = NAEEIFNFBBO.PMEEFNOLAGF(1, 10);
			float num4 = 1.25f;
			if (arenaShape == 5)
			{
				num4 = 2f;
			}
			if (i <= Mathf.RoundToInt((float)num2 * (crowdSize * num4)) || (arenaShape > 0 && arenaShape <= 4 && crowdSize > 0.75f) || (arenaShape >= 5 && crowdSize > 0.5f))
			{
				if (crowdTexture[i] < 0)
				{
					crowdTexture[i] = -crowdTexture[i];
				}
				if (crowdTexture[i] == 0 || (crowdSize <= 1f && crowdTexture[i] == 11))
				{
					crowdTexture[i] = num;
				}
				if (crowdSize > 1f || NAEEIFNFBBO.GNCLMNEDIPL < 0)
				{
					crowdTexture[i] = 11;
				}
			}
			else if (crowdTexture[i] > 0)
			{
				crowdTexture[i] = -crowdTexture[i];
			}
			if (LIPNHOMGGHF.FAKHAFKOBPB == 14 && location == 21 && i > 4 && crowdTexture[i] > 0)
			{
				crowdTexture[i] = -crowdTexture[i];
			}
			if (crowdTexture[i] == num3 && JNHFFNPHMOC != 0)
			{
				continue;
			}
			Transform transform = gArena.transform.Find("Crowd/Crowd" + i.ToString("00"));
			if (transform == null)
			{
				transform = gArena.transform.Find("Crowd" + i.ToString("00"));
			}
			if (transform != null)
			{
				if (crowdTexture[i] > 0)
				{
					transform.gameObject.SetActive(value: true);
					if (Mathf.Abs(crowdTexture[i]) != Mathf.Abs(num3))
					{
						Renderer component = transform.gameObject.GetComponent<Renderer>();
						if (component != null)
						{
							component.sharedMaterial = PFKAPGFJKHH.OAAOONFNNBI[crowdTexture[i]];
						}
					}
				}
				else if (LIPNHOMGGHF.FAKHAFKOBPB == 50)
				{
					UnityEngine.Object.Destroy(transform.gameObject);
				}
				else
				{
					transform.gameObject.SetActive(value: false);
				}
			}
			Transform transform2 = gArena.transform.Find("Seats/Seats" + i.ToString("00"));
			if (transform2 == null)
			{
				transform2 = gArena.transform.Find("Seats/Crowd" + i.ToString("00"));
			}
			if (transform2 != null)
			{
				if (crowdTexture[i] <= 0 && NAEEIFNFBBO.GNCLMNEDIPL >= 2)
				{
					transform2.gameObject.SetActive(value: true);
				}
				else if (LIPNHOMGGHF.FAKHAFKOBPB == 50)
				{
					UnityEngine.Object.Destroy(transform2.gameObject);
				}
				else
				{
					transform2.gameObject.SetActive(value: false);
				}
			}
		}
		int num5 = NAEEIFNFBBO.PMEEFNOLAGF(1, 6);
		int num6 = 35;
		if (location >= 2)
		{
			num6 = 0;
		}
		for (int i = 1; i <= num6; i++)
		{
			Transform transform3 = gArena.transform.Find("Signs/Sign" + i.ToString("00"));
			if (!(transform3 != null))
			{
				continue;
			}
			int num7 = 0;
			if (NAEEIFNFBBO.GNCLMNEDIPL > 0 && crowdSize > 0f && crowdSize <= 1f)
			{
				if ((i <= 18 && crowdSize >= 0.25f) || crowdSize >= 0.6f)
				{
					num7 = 1;
				}
				if (crowdSize < 0.7f && (i == 21 || i == 31 || i == 35))
				{
					num7 = 0;
				}
				if (LIPNHOMGGHF.FAKHAFKOBPB == 50 && NAEEIFNFBBO.GNCLMNEDIPL == 1 && NAEEIFNFBBO.PMEEFNOLAGF(0, 1) == 0)
				{
					num7 = 0;
				}
			}
			if (num7 > 0)
			{
				transform3.gameObject.SetActive(value: true);
				if (LIPNHOMGGHF.FAKHAFKOBPB == 50 && JNHFFNPHMOC == 0)
				{
					if (NAEEIFNFBBO.GNCLMNEDIPL >= 2)
					{
						num5 = NAEEIFNFBBO.PMEEFNOLAGF(1, 6);
					}
					transform3.gameObject.GetComponent<Renderer>().sharedMaterial = PFKAPGFJKHH.LILJCAEGEIP[num5];
				}
			}
			else if (LIPNHOMGGHF.FAKHAFKOBPB == 50)
			{
				UnityEngine.Object.Destroy(transform3.gameObject);
			}
			else
			{
				transform3.gameObject.SetActive(value: false);
			}
		}
		if (arenaShape < 5)
		{
			return;
		}
		Transform transform4 = gArena.transform.Find("ExtendedCrowd");
		if (transform4 != null)
		{
			int num8 = 0;
			if (crowdSize > 0.5f)
			{
				num8 = 1;
			}
			if (crowdSize > 0.65f)
			{
				num8 = 2;
			}
			transform4.gameObject.GetComponent<Renderer>().material.SetTexture("_MainTex", PFKAPGFJKHH.BLPBAIJJCAL[num8]);
		}
	}

	public static int GBLDMIAPNEP(float MMBJPONJJGM, float EJOKLBHLEEJ, float FNFJENPGCHM)
	{
		int num = 1;
		if (MMBJPONJJGM < farWest || MMBJPONJJGM > farEast || FNFJENPGCHM > farNorth || FNFJENPGCHM < farSouth)
		{
			num = 0;
			Debug.Log(MMBJPONJJGM + " x " + FNFJENPGCHM + " not inside far limits");
		}
		if (num > 0)
		{
			int num2 = GIMNNPMAKNJ.GBLDMIAPNEP(MMBJPONJJGM, EJOKLBHLEEJ, FNFJENPGCHM);
			if (num2 > 0 && GIMNNPMAKNJ.LCJFMEAFLBH[num2].EKOHAKPAOGN == 0 && GIMNNPMAKNJ.LCJFMEAFLBH[num2].GMFOALGKLJK == 0)
			{
				num = 0;
			}
		}
		return num;
	}

	public static void FIPPFDFLBLL(int ANMBLMKJLFI = 0)
	{
		Debug.Log("Adapting ring to fed=" + ANMBLMKJLFI);
		if (ANMBLMKJLFI == 0 || ANMBLMKJLFI == Characters.no_feds)
		{
			if (ringApron >= 0)
			{
				ringApron = 11;
			}
			else
			{
				ringApron = -11;
			}
		}
		if (ringApron >= 2)
		{
			if (ANMBLMKJLFI >= 1 && ANMBLMKJLFI <= 9)
			{
				ringApron = 1 + ANMBLMKJLFI;
			}
			else
			{
				ringApron = 11;
			}
		}
		if (ringApron <= -2)
		{
			if (ANMBLMKJLFI >= 1 && ANMBLMKJLFI <= 9)
			{
				ringApron = -(1 + ANMBLMKJLFI);
			}
			else
			{
				ringApron = -11;
			}
		}
		if (ringCanvas <= -1 && ringCanvas >= -8)
		{
			if (ANMBLMKJLFI >= 1 && ANMBLMKJLFI <= 8)
			{
				ringCanvas = -ANMBLMKJLFI;
			}
			else
			{
				ringCanvas = -9;
			}
		}
		if (ringCanvas <= -10 && ringCanvas >= -11)
		{
			if (ringShape == 2)
			{
				ringCanvas = -11;
			}
			else
			{
				ringCanvas = -10;
			}
		}
		Debug.Log("Adapted ring");
	}

	public static void EFNENMKELIA()
	{
		fog = 0;
		if (location == 1 || location == -2)
		{
			if (NAEEIFNFBBO.CBMHGKFFHJE > 0)
			{
				if (Progress.show[Progress.date] <= 1)
				{
					fog = -NAEEIFNFBBO.PMEEFNOLAGF(1, 2);
				}
				else
				{
					fog = NAEEIFNFBBO.CFPJBJFFJFH(0, 2);
				}
				if (ringPreset == 4 && NAEEIFNFBBO.PMEEFNOLAGF(0, 1) == 0)
				{
					fog = 3;
				}
				if (ringPreset == 5 && NAEEIFNFBBO.PMEEFNOLAGF(0, 1) == 0)
				{
					fog = 4;
				}
			}
			else
			{
				fog = NAEEIFNFBBO.PMEEFNOLAGF(-2, 4);
			}
		}
		if (location == -1)
		{
			fog = -1;
		}
		if (location == 0)
		{
			fog = NAEEIFNFBBO.CFPJBJFFJFH(0, NAEEIFNFBBO.PMEEFNOLAGF(1, 2));
		}
		if (location == 2)
		{
			fog = -2;
		}
		if (location == 4)
		{
			fog = -2;
		}
		if (location == 5)
		{
			fog = -1;
		}
		if (location == 6)
		{
			fog = -2;
		}
		if (location == 8)
		{
			fog = -2;
		}
		if (location == 9)
		{
			fog = -2;
		}
		if (location == 10)
		{
			fog = 1;
		}
		if (location == 11)
		{
			fog = -2;
		}
		if (location == 14)
		{
			fog = 1;
		}
		if (location == 16)
		{
			fog = 1;
		}
		if (location == 17)
		{
			fog = -2;
		}
		if (location == 18)
		{
			fog = 2;
		}
		if (location == 19)
		{
			fog = 2;
		}
		if (location == 20)
		{
			fog = -2;
		}
		if (location == 21)
		{
			fog = -2;
		}
		if (location == 22)
		{
			fog = 1;
		}
		if (location == 23)
		{
			fog = 1;
		}
		if (location == 24)
		{
			fog = 2;
		}
		if (location == 26)
		{
			fog = 1;
		}
		if (location == 27)
		{
			fog = -2;
		}
		if (location == 28)
		{
			fog = 1;
		}
		if (location == 39)
		{
			fog = 1;
		}
		if (location == 49)
		{
			fog = 1;
		}
		if (location == 56)
		{
			fog = -2;
		}
		if (location == 57)
		{
			fog = -2;
		}
		if (location == 58)
		{
			fog = -3;
		}
		if (location == 59)
		{
			fog = 1;
		}
	}

	public static void CIEFJFNEEFJ()
	{
		Debug.Log("Restoring arena from venue = " + Progress.arenaVenue);
		location = Progress.arenaVenue;
		fog = Progress.arenaFog;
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
		for (int i = 0; i <= 5; i++)
		{
			ringColourR = Progress.ringColourR;
			ringColourG = Progress.ringColourG;
			ringColourB = Progress.ringColourB;
		}
	}

	public static void NDAAOABPHLL()
	{
		arenaShape = 0;
		if (location == -2)
		{
			arenaShape = 5;
		}
		if (location == -1)
		{
			arenaShape = 2;
		}
		if (location == 0)
		{
			arenaShape = 4;
		}
		if (location == 1)
		{
			arenaShape = 3;
		}
	}

	public static void JOLFKJKNBLP(int HJANGKEJCJE)
	{
		if (HJANGKEJCJE <= 1)
		{
			ground = 0f;
			ceiling = 100f;
			if (arenaShape <= 2)
			{
				ceiling = 65f;
			}
			farNorth = 165f;
			farSouth = -67f;
			farWest = -67f;
			farEast = 67f;
			camNorth = 135f;
			camSouth = -135f;
			camWest = -135f;
			camEast = 135f;
			if (arenaShape == 5)
			{
				farNorth = 225f;
				farSouth = -150f;
				farWest = -150f;
				farEast = 150f;
				camNorth = 162f;
				camSouth = -135f;
				camWest = -135f;
				camEast = 135f;
			}
		}
		if (HJANGKEJCJE == 2)
		{
			ground = 0f;
			ceiling = 33f;
			farNorth = 52f;
			farSouth = -155f;
			farEast = 81f;
			farWest = -81f;
			camNorth = farNorth + 2f;
			camSouth = -58f;
			camEast = farEast + 2f;
			camWest = farWest - 2f;
		}
		if (HJANGKEJCJE == 3)
		{
			ground = 0f;
			ceiling = 29f;
			farNorth = 43f;
			farSouth = -41f;
			farEast = 40f;
			farWest = -40f;
			camNorth = farNorth + 2f;
			camSouth = -36f;
			camEast = 36f;
			camWest = -36f;
			if (LIPNHOMGGHF.FAKHAFKOBPB == 14)
			{
				camSouth = farSouth;
			}
		}
		if (HJANGKEJCJE == 4)
		{
			ground = 0f;
			ceiling = 29f;
			farNorth = 40f;
			farSouth = -40f;
			farEast = 20f;
			farWest = -20f;
			camNorth = farNorth + 2f;
			camSouth = farSouth - 2f;
			camEast = farEast + 2f;
			camWest = farWest - 2f;
		}
		if (HJANGKEJCJE == 5)
		{
			ground = 0f;
			ceiling = 45f;
			farNorth = 60f;
			farSouth = -59f;
			farWest = -80f;
			farEast = 80f;
			camNorth = farNorth + 2f;
			camSouth = farSouth;
			camWest = farWest - 2f;
			camEast = farEast + 2f;
		}
		if (HJANGKEJCJE == 6)
		{
			ground = 0f;
			ceiling = 28f;
			farNorth = 37f;
			farSouth = -38f;
			farEast = 54f;
			farWest = -54f;
			camNorth = 18f;
			camSouth = -34f;
			camEast = farEast + 2f;
			camWest = farWest - 2f;
		}
		if (HJANGKEJCJE == 7)
		{
			ground = 0f;
			ceiling = 29f;
			farNorth = 27f;
			farSouth = -25f;
			farEast = 40f;
			farWest = -40f;
			camNorth = farNorth + 2f;
			camSouth = farSouth - 2f;
			camEast = farEast + 2f;
			camWest = farWest - 2f;
		}
		if (HJANGKEJCJE == 8)
		{
			ground = 0f;
			ceiling = 28f;
			farNorth = 58f;
			farSouth = -59f;
			farWest = -58.5f;
			farEast = 56.5f;
			camNorth = 50f;
			camSouth = -56f;
			camWest = farWest - 2f;
			camEast = 44f;
		}
		if (HJANGKEJCJE == 9)
		{
			ground = 0f;
			ceiling = 24f;
			farNorth = 104f;
			farSouth = -63f;
			farWest = -150f;
			farEast = 232f;
			camNorth = 106f;
			camSouth = -65f;
			camWest = -99f;
			camEast = 123f;
		}
		if (HJANGKEJCJE == 10)
		{
			ground = 0f;
			ceiling = 70f;
			farNorth = 53.5f;
			farSouth = -52.5f;
			farWest = -225f;
			farEast = 320f;
			camNorth = farNorth + 2f;
			camSouth = farSouth - 2f;
			camWest = -150f;
			camEast = 250f;
		}
		if (HJANGKEJCJE == 11)
		{
			ground = 0f;
			ceiling = 22f;
			farNorth = 105f;
			farSouth = -105f;
			farWest = -12f;
			farEast = 12f;
			camNorth = 91f;
			camSouth = -91f;
			camWest = farWest - 1f;
			camEast = farEast + 1f;
		}
		if (HJANGKEJCJE == 12)
		{
			ground = 0f;
			ceiling = 28f;
			farNorth = 39f;
			farSouth = -39f;
			farWest = -37.5f;
			farEast = 38f;
			camNorth = 36f;
			camSouth = farSouth;
			camWest = farWest;
			camEast = farEast;
		}
		if (HJANGKEJCJE == 13)
		{
			ground = 0f;
			ceiling = 29f;
			farNorth = 23f;
			farSouth = -22.5f;
			farWest = -22.5f;
			farEast = 22.5f;
			camNorth = farNorth + 2f;
			camSouth = farSouth - 2f;
			camWest = -18f;
			camEast = farEast + 2f;
		}
		if (HJANGKEJCJE == 14)
		{
			ground = 0f;
			ceiling = 70f;
			farNorth = 81f;
			farSouth = -62f;
			farWest = -61.5f;
			farEast = 61.5f;
			camNorth = farNorth + 2f;
			camSouth = farSouth - 2f;
			camWest = farWest - 2f;
			camEast = farEast + 2f;
		}
		if (HJANGKEJCJE == 15)
		{
			ground = 0f;
			ceiling = 19f;
			farNorth = 113f;
			farSouth = -112f;
			farWest = -29f;
			farEast = 29f;
			camNorth = 85f;
			camSouth = -83f;
			camWest = -27f;
			camEast = 27f;
		}
		if (HJANGKEJCJE == 16)
		{
			ground = 0f;
			ceiling = 50f;
			farNorth = 165f;
			farSouth = -146f;
			farWest = -81f;
			farEast = 81f;
			camNorth = 56f;
			camSouth = -53f;
			camWest = farWest - 2f;
			camEast = farEast + 2f;
		}
		if (HJANGKEJCJE == 17)
		{
			ground = 0f;
			ceiling = 35f;
			farNorth = 72f;
			farSouth = -72.5f;
			farWest = -73f;
			farEast = 73f;
			camNorth = farNorth + 2f;
			camSouth = farSouth - 2f;
			camEast = farEast + 2f;
			camWest = farWest - 2f;
		}
		if (HJANGKEJCJE == 18)
		{
			ground = 0f;
			ceiling = 100f;
			farNorth = 160f;
			farSouth = -300f;
			farWest = -235f;
			farEast = 245f;
			camNorth = 39f;
			camSouth = -400f;
			camWest = -150f;
			camEast = 84f;
		}
		if (HJANGKEJCJE == 19)
		{
			ground = 0f;
			ceiling = 38f;
			farNorth = 60f;
			farSouth = -59f;
			farWest = -80f;
			farEast = 80f;
			camNorth = farNorth + 2f;
			camSouth = farSouth;
			camWest = farWest - 2f;
			camEast = farEast + 2f;
		}
		if (HJANGKEJCJE == 20)
		{
			ground = 0f;
			ceiling = 35f;
			farNorth = 62f;
			farSouth = -56f;
			farWest = -38f;
			farEast = 40f;
			camNorth = farNorth + 2f;
			camSouth = farSouth - 2f;
			camWest = farWest - 2f;
			camEast = farEast + 2f;
		}
		if (HJANGKEJCJE == 21)
		{
			ground = 0.9f;
			ceiling = 35f;
			farNorth = 51f;
			farSouth = -51f;
			farWest = -51f;
			farEast = 51f;
			camNorth = 40f;
			camSouth = farSouth - 2f;
			camWest = farWest - 2f;
			camEast = farEast + 2f;
		}
		if (HJANGKEJCJE == 22)
		{
			ground = 0f;
			ceiling = 70f;
			farNorth = 300f;
			farSouth = -300f;
			farWest = -300f;
			farEast = 350f;
			camNorth = 250f;
			camSouth = -250f;
			camWest = -250f;
			camEast = 300f;
		}
		if (HJANGKEJCJE == 23)
		{
			ground = 0f;
			ceiling = 100f;
			farNorth = 170f;
			farSouth = -185f;
			farWest = -190f;
			farEast = 175f;
			camNorth = 100f;
			camSouth = -100f;
			camWest = -100f;
			camEast = 100f;
		}
		if (HJANGKEJCJE == 24)
		{
			ground = 1f;
			ceiling = 70f;
			farNorth = 250f;
			farSouth = -250f;
			farWest = -250f;
			farEast = 250f;
			camNorth = 52f;
			camSouth = -50f;
			camWest = -200f;
			camEast = 200f;
		}
		if (HJANGKEJCJE == 25)
		{
			ground = 0f;
			ceiling = 21f;
			farNorth = 41f;
			farSouth = -39f;
			farWest = -23f;
			farEast = 23f;
			camNorth = 0f;
			camSouth = -26f;
			camWest = farWest - 2f;
			camEast = farEast + 2f;
		}
		if (HJANGKEJCJE == 26)
		{
			ground = 0f;
			ceiling = 100f;
			farNorth = 150f;
			farSouth = -150f;
			farWest = -200f;
			farEast = 200f;
			camNorth = 82f;
			camSouth = -82f;
			camWest = -127f;
			camEast = 127f;
		}
		if (HJANGKEJCJE == 27)
		{
			ground = 0f;
			ceiling = 35f;
			farNorth = 124f;
			farSouth = -72.5f;
			farWest = -73f;
			farEast = 73f;
			camNorth = farNorth + 2f;
			camSouth = farSouth - 2f;
			camWest = farWest - 2f;
			camEast = farEast + 2f;
		}
		if (HJANGKEJCJE == 49)
		{
			ground = 1f;
			ceiling = 100f;
			farNorth = 250f;
			farSouth = -250f;
			farWest = -225f;
			farEast = 225f;
			camNorth = 200f;
			camSouth = -200f;
			camWest = -225f;
			camEast = 225f;
		}
		if (HJANGKEJCJE == 55)
		{
			ground = 0f;
			ceiling = 20f;
			farNorth = 36f;
			farSouth = -36f;
			farWest = -16.5f;
			farEast = 16.75f;
			camNorth = farNorth + 2f;
			camSouth = farSouth - 2f;
			camWest = -9f;
			camEast = farEast + 2f;
		}
	}

	public static void NMLIMFKIKLC()
	{
		gRope = new GameObject[no_ropes + 1];
		ropeAnimator = new Animator[no_ropes + 1];
		ropeAnim = new int[no_ropes + 1];
		ropeAnimTim = new float[no_ropes + 1];
		ropeFrame = new float[no_ropes + 1];
		ropeTransition = new float[no_ropes + 1];
		gRope[0] = Resources.Load<GameObject>("World/Rings/Ropes");
		for (cyc = 1; cyc <= no_ropes; cyc++)
		{
			gRope[cyc] = UnityEngine.Object.Instantiate(gRope[0]);
			gRope[cyc].name = "Ropes" + cyc.ToString("00");
			if (no_ropes == 6)
			{
				if (cyc == 1 || cyc == 4)
				{
					gRope[cyc].transform.localScale = new Vector3(9f * ringSize, 16.67f, 16.67f);
				}
				else
				{
					gRope[cyc].transform.localScale = new Vector3(9.5f * ringSize, 16.67f, 16.67f);
				}
			}
			else
			{
				gRope[cyc].transform.localScale = new Vector3(16.67f * ringSize, 16.67f, 16.67f);
			}
			gRope[cyc].transform.position = new Vector3(ropeX[cyc], ropeY[cyc], ropeZ[cyc]);
			gRope[cyc].transform.eulerAngles = new Vector3(0f, ropeA[cyc], 0f);
			ropeAnimator[cyc] = gRope[cyc].GetComponentInChildren<Animator>();
			if (LIPNHOMGGHF.FAKHAFKOBPB != 50)
			{
				ropeAnimator[cyc].enabled = false;
			}
			ropeAnim[cyc] = 0;
			ropeAnimTim[cyc] = 0f;
			ropeFrame[cyc] = 0f;
			ropeTransition[cyc] = 2f;
		}
		JELAPBNNBHK();
	}

	public static void DIJBHIAAIOF()
	{
		if (NAEEIFNFBBO.JMIEFJJPFPE > 0)
		{
			HMIPIPCKMKJ();
		}
		CHLPMKEGJBJ.BDCIJJLIBKK();
		if (LIPNHOMGGHF.FAKHAFKOBPB == 50 && GIMNNPMAKNJ.MKAIGHEJEBJ > 0)
		{
			GIMNNPMAKNJ.DIJBHIAAIOF();
		}
		if (arenaShape == 5 && gScreen != null)
		{
			DAHIPNIAIDB(gScreen[1]);
			DAHIPNIAIDB(gScreen[2]);
		}
		if (location == 9)
		{
			JCFHPFPCKOO();
		}
		if (no_baskets > 0)
		{
			for (int i = 1; i <= no_baskets; i++)
			{
				float blendShapeWeight = basketNet[i].GetBlendShapeWeight(0);
				blendShapeWeight = Mathf.MoveTowards(blendShapeWeight, basketSwish[i], 10f);
				if (basketSwish[i] > 0f && blendShapeWeight >= basketSwish[i])
				{
					basketSwish[i] = 0f;
				}
				basketNet[i].SetBlendShapeWeight(0, blendShapeWeight);
			}
		}
		if (NAEEIFNFBBO.CBMHGKFFHJE != 1 || FFCEGMEAIBP.LOBDMDPMFLK != 0)
		{
			return;
		}
		if (NAEEIFNFBBO.GAABAPFHBPM == 0)
		{
			if (Input.GetKey(KeyCode.W) && floodLevel < 20f)
			{
				floodLevel += 0.1f;
				floodTarget = floodLevel;
			}
			if (Input.GetKey(KeyCode.E) && floodLevel > -30f)
			{
				floodLevel -= 0.1f;
				floodTarget = floodLevel;
			}
		}
		float num = waterLevel;
		if (FFCEGMEAIBP.LOBDMDPMFLK == 0)
		{
			if ((gRain != null || gSnow != null || (EAEBFCBBMCN(location) == 0 && NAEEIFNFBBO.PMEEFNOLAGF(0, 100) == 0) || floodTarget > 0f) && (NAEEIFNFBBO.PMEEFNOLAGF(0, 1000000, 1) == 0 || (floodTarget > 0f && NAEEIFNFBBO.PMEEFNOLAGF(0, 1000, 1) == 0)))
			{
				floodTarget = UnityEngine.Random.Range(1f, 20f);
			}
			if (waterDefault != 0f && ((gRain == null && gSnow == null) || (EAEBFCBBMCN(location) == 0 && NAEEIFNFBBO.PMEEFNOLAGF(0, 100) == 0) || floodTarget < 0f) && (NAEEIFNFBBO.PMEEFNOLAGF(0, 1000000, 1) == 0 || (floodTarget < 0f && NAEEIFNFBBO.PMEEFNOLAGF(0, 1000, 1) == 0)))
			{
				floodTarget = UnityEngine.Random.Range(-30f, -1f);
			}
			if (NAEEIFNFBBO.PMEEFNOLAGF(0, 1000, 1) == 0 || floodTarget == 9f)
			{
				floodTarget = 0f;
			}
		}
		floodLevel = Mathf.MoveTowards(floodLevel, floodTarget, 0.01f * MBLIOKEDHHB.MCJHGEHEPMD);
		waterOffset = floodLevel;
		waterLevel = waterDefault + waterOffset;
		if (waterLevel != num)
		{
			CJDEKIFNCPI();
		}
	}

	public static int GBCFIDJILDD(float MMBJPONJJGM, float FNFJENPGCHM)
	{
		int result = 0;
		if (no_sides == 4)
		{
			float num = 25f * ringSize;
			if ((cyc == 1 || cyc == 3) && MMBJPONJJGM >= 0f - num && MMBJPONJJGM <= num)
			{
				result = 1;
			}
			if ((cyc == 2 || cyc == 4) && FNFJENPGCHM >= 0f - num && FNFJENPGCHM <= num)
			{
				result = 1;
			}
		}
		if (no_sides == 6)
		{
			float num2 = 25f * ringSize;
			if (cyc == 1 || cyc == 4)
			{
				if (MMBJPONJJGM >= 0f - num2 && MMBJPONJJGM <= num2)
				{
					result = 1;
				}
			}
			else if (FNFJENPGCHM >= 0f - num2 && FNFJENPGCHM <= num2 && Mathf.Abs(FNFJENPGCHM) > 4f)
			{
				result = 1;
			}
		}
		return result;
	}

	public static void CJDEKIFNCPI()
	{
		if (waterDefault != ground || waterOffset > 0f)
		{
			if (gWater == null)
			{
				gWater = UnityEngine.Object.Instantiate(Resources.Load("Particles/Water") as GameObject);
			}
			if (gWater != null)
			{
				gWater.SetActive(value: true);
				gWater.transform.localScale = new Vector3(200f, 200f, 25f);
				gWater.transform.position = new Vector3(0f, waterLevel - 1f, 0f);
				if (location == 18)
				{
					gWater.transform.localScale = new Vector3(350f, 350f, 25f);
					gWater.transform.position = new Vector3(0f, waterLevel - 1f, -185f);
				}
				if (location == 19)
				{
					gWater.transform.localScale = new Vector3(100f, 100f, 25f);
				}
				if (location == 22 || location == 24)
				{
					gWater.transform.localScale = new Vector3(350f, 350f, 25f);
				}
				if (location == 23)
				{
					gWater.transform.localScale = new Vector3(200f, 200f, 15f);
				}
			}
		}
		else if (gWater != null)
		{
			gWater.SetActive(value: false);
		}
	}

	public static void LFOCKJJLFLI(bool AHBNKMMMGFI)
	{
		if (gRing != null)
		{
			gRing.transform.Find("Pads").gameObject.SetActive(AHBNKMMMGFI);
			gRing.transform.Find("Posts").gameObject.SetActive(AHBNKMMMGFI);
			gRing.transform.Find("Supports").gameObject.SetActive(AHBNKMMMGFI);
		}
	}

	public static void GEGCMDLMJAJ(int IBNAAOCLEKL = 0)
	{
		JFLEBEBCGFA.ELAJAIDPJAD();
		HAPFAOIMGOL.ELAJAIDPJAD();
		for (int i = 1; i <= NJBJIIIACEP.NBBBLJDBLNM; i++)
		{
			Characters.c[NJBJIIIACEP.OAAMGFLINOB[i].GOOKPABIPBC].ELAJAIDPJAD(NJBJIIIACEP.OAAMGFLINOB[i]);
		}
		NAEEIFNFBBO.LPNCPCPAIAF = FFCEGMEAIBP.NNLFGGNEOEJ;
		LIPNHOMGGHF.KPGECHOBMDG = 1;
		if (NAEEIFNFBBO.CBMHGKFFHJE <= 0)
		{
			return;
		}
		LIPNHOMGGHF.KPGECHOBMDG = 20;
		if (Progress.show[Progress.date] == 6 && Progress.hours == Progress.callTime - 3 && (NEGAFEHECNL.NJKBIHMAOBO(1728) > 0 || NEGAFEHECNL.NJKBIHMAOBO(1753) > 0))
		{
			Progress.hours = Progress.callTime - 2;
		}
		if (Progress.hours == 5)
		{
			IBNAAOCLEKL = 1;
		}
		if (NJBJIIIACEP.OAAMGFLINOB[NJBJIIIACEP.MLLALIOOPEP].EHGMMDFHFPH != 0 && (Progress.hours <= 5 || Progress.hours > Progress.callTime))
		{
			IBNAAOCLEKL = 1;
		}
		if (IBNAAOCLEKL > 0)
		{
			if (Progress.progress > 10)
			{
				Progress.progress = 13;
				LIPNHOMGGHF.KPGECHOBMDG = 23;
			}
			else if (Progress.show[Progress.date] <= 0)
			{
				Progress.progress = 13;
				LIPNHOMGGHF.KPGECHOBMDG = 25;
			}
		}
	}

	public static void KDNODNADFFD()
	{
		gMap = new GameObject[no_locations + 1];
		if (mapVersion >= 2f)
		{
			gMap[0] = UnityEngine.Object.Instantiate(Resources.Load<GameObject>("World/Map02"));
		}
		else
		{
			gMap[0] = UnityEngine.Object.Instantiate(Resources.Load<GameObject>("World/Map01"));
		}
		gMap[0].transform.SetParent(LIPNHOMGGHF.JPABICKOAEO.transform, worldPositionStays: false);
		for (int i = 1; i <= no_locations; i++)
		{
			Transform transform = gMap[0].transform.Find("Area" + i.ToString("00"));
			if (transform != null)
			{
				gMap[i] = transform.gameObject;
			}
		}
	}

	public static void KELMLPGMAPC(int JNHFFNPHMOC = 0)
	{
		NDAAOABPHLL();
		if (arenaShape <= 0)
		{
			return;
		}
		GameObject gameObject;
		if (arenaShape < 5)
		{
			gameObject = gArena.transform.Find("Sky").gameObject;
			if (arenaShape == 4)
			{
				gameObject.SetActive(value: true);
			}
			else
			{
				gameObject.SetActive(value: false);
			}
		}
		gameObject = gArena.transform.Find("DistantCrowd").gameObject;
		if (arenaShape == 3 || arenaShape >= 5)
		{
			gameObject.SetActive(value: true);
			if (JNHFFNPHMOC == 0 && ((arenaShape <= 4 && crowdSize > 0.75f) || (arenaShape >= 5 && crowdSize > 0.8f)))
			{
				gameObject.GetComponent<Renderer>().material.SetTexture("_MainTex", PFKAPGFJKHH.CAGDGBCFMIF[2]);
			}
		}
		else
		{
			gameObject.SetActive(value: false);
		}
		if (arenaShape < 5)
		{
			gameObject = gArena.transform.Find("CloseWalls").gameObject;
			if (arenaShape == 2)
			{
				gameObject.SetActive(value: true);
			}
			else
			{
				gameObject.SetActive(value: false);
			}
		}
		gameObject = gArena.transform.Find("Barriers").gameObject;
		if (arenaBarriers > 0)
		{
			gameObject.SetActive(value: true);
		}
		else
		{
			gameObject.SetActive(value: false);
		}
		gameObject = gArena.transform.Find("Railings").gameObject;
		if (arenaBarriers < 0)
		{
			gameObject.SetActive(value: true);
		}
		else
		{
			gameObject.SetActive(value: false);
		}
		if (LIPNHOMGGHF.FAKHAFKOBPB == 14 && gArena.transform.Find("Exit") != null)
		{
			gArena.transform.Find("Exit").gameObject.SetActive(value: false);
		}
	}

	public static void AJNPOIONHGO()
	{
		float num = 0f;
		for (int i = 1; i <= no_ropes; i++)
		{
			if (ropeAnim[i] == 0)
			{
				ropeFrame[i] = 0f;
				ropeTransition[i] = 25f;
			}
			if (ropeAnim[i] >= 11 && ropeAnim[i] <= 13)
			{
				if (ropeAnim[i] == 11)
				{
					ropeFrame[i] = 46f;
					ropeTransition[i] = 6f;
				}
				if (ropeAnim[i] == 12)
				{
					ropeFrame[i] = 41f;
					ropeTransition[i] = 6f;
				}
				if (ropeAnim[i] == 13)
				{
					ropeFrame[i] = 47f;
					ropeTransition[i] = 6f;
				}
				if (ropeAnimTim[i] >= 11f)
				{
					ropeAnim[i] += 30;
					ropeAnimTim[i] = 24f;
				}
			}
			if (ropeAnim[i] >= 21 && ropeAnim[i] <= 23)
			{
				if (ropeAnim[i] == 21)
				{
					ropeFrame[i] = 46f;
					ropeTransition[i] = 6f;
				}
				if (ropeAnim[i] == 22)
				{
					ropeFrame[i] = 41f;
					ropeTransition[i] = 6f;
				}
				if (ropeAnim[i] == 23)
				{
					ropeFrame[i] = 47f;
					ropeTransition[i] = 6f;
				}
				if (ropeAnimTim[i] >= 11f)
				{
					ropeAnim[i] += 20;
					ropeAnimTim[i] = 0f;
				}
			}
			if (ropeAnim[i] >= 31 && ropeAnim[i] <= 33)
			{
				if (ropeAnim[i] == 31)
				{
					num = 42f;
				}
				if (ropeAnim[i] == 32)
				{
					num = 39f;
				}
				if (ropeAnim[i] == 33)
				{
					num = 44f;
				}
				if (ropeAnimTim[i] < 12f)
				{
					ropeFrame[i] = num;
					ropeTransition[i] = 6f;
				}
				if (ropeAnimTim[i] >= 12f && ropeAnimTim[i] <= 23f)
				{
					ropeFrame[i] = num + 1f;
					ropeTransition[i] = 6f;
				}
				if (ropeAnimTim[i] >= 24f && ropeAnimTim[i] < 35f)
				{
					ropeFrame[i] = num;
					ropeTransition[i] = 12f;
				}
				if (ropeAnimTim[i] >= 35f && ropeAnimTim[i] < 46f)
				{
					ropeFrame[i] = num + 1f;
					ropeTransition[i] = 12f;
				}
				if (ropeAnimTim[i] >= 46f && ropeAnimTim[i] < 57f)
				{
					ropeFrame[i] = num;
					ropeTransition[i] = 24f;
				}
				if (ropeAnimTim[i] >= 57f && ropeAnimTim[i] < 68f)
				{
					ropeFrame[i] = num + 1f;
					ropeTransition[i] = 24f;
				}
				if (ropeAnimTim[i] >= 68f && ropeAnimTim[i] < 79f)
				{
					ropeFrame[i] = num;
					ropeTransition[i] = 48f;
				}
				if (ropeAnimTim[i] >= 79f && ropeAnimTim[i] < 90f)
				{
					ropeFrame[i] = num + 1f;
					ropeTransition[i] = 48f;
				}
				if (ropeAnimTim[i] >= 90f && ropeAnimTim[i] < 101f)
				{
					ropeFrame[i] = num;
					ropeTransition[i] = 96f;
				}
				if (ropeAnimTim[i] >= 101f && ropeAnimTim[i] < 112f)
				{
					ropeFrame[i] = num + 1f;
					ropeTransition[i] = 96f;
				}
				if (ropeAnimTim[i] >= 112f)
				{
					ropeAnim[i] = 0;
					ropeAnimTim[i] = 0f;
				}
			}
			if (ropeAnim[i] >= 41 && ropeAnim[i] <= 43)
			{
				if (ropeAnim[i] == 41)
				{
					num = 43f;
				}
				if (ropeAnim[i] == 42)
				{
					num = 40f;
				}
				if (ropeAnim[i] == 43)
				{
					num = 45f;
				}
				if (ropeAnimTim[i] < 12f)
				{
					ropeFrame[i] = num;
					ropeTransition[i] = 6f;
				}
				if (ropeAnimTim[i] >= 12f && ropeAnimTim[i] <= 23f)
				{
					ropeFrame[i] = num - 1f;
					ropeTransition[i] = 18f;
				}
				if (ropeAnimTim[i] >= 24f && ropeAnimTim[i] < 35f)
				{
					ropeFrame[i] = num;
					ropeTransition[i] = 12f;
				}
				if (ropeAnimTim[i] >= 35f && ropeAnimTim[i] < 46f)
				{
					ropeFrame[i] = num - 1f;
					ropeTransition[i] = 24f;
				}
				if (ropeAnimTim[i] >= 46f && ropeAnimTim[i] < 57f)
				{
					ropeFrame[i] = num;
					ropeTransition[i] = 24f;
				}
				if (ropeAnimTim[i] >= 57f && ropeAnimTim[i] < 68f)
				{
					ropeFrame[i] = num - 1f;
					ropeTransition[i] = 48f;
				}
				if (ropeAnimTim[i] >= 68f && ropeAnimTim[i] < 79f)
				{
					ropeFrame[i] = num;
					ropeTransition[i] = 48f;
				}
				if (ropeAnimTim[i] >= 79f && ropeAnimTim[i] < 90f)
				{
					ropeFrame[i] = num - 1f;
					ropeTransition[i] = 96f;
				}
				if (ropeAnimTim[i] >= 90f && ropeAnimTim[i] < 101f)
				{
					ropeFrame[i] = num;
					ropeTransition[i] = 72f;
				}
				if (ropeAnimTim[i] >= 101f && ropeAnimTim[i] < 112f)
				{
					ropeFrame[i] = num - 1f;
					ropeTransition[i] = 96f;
				}
				if (ropeAnimTim[i] >= 112f)
				{
					ropeAnim[i] = 0;
					ropeAnimTim[i] = 0f;
				}
			}
			if (ropeAnim[i] >= 51 && ropeAnim[i] <= 53)
			{
				if (ropeAnim[i] == 51)
				{
					num = 52f;
				}
				if (ropeAnim[i] == 52)
				{
					num = 50f;
				}
				if (ropeAnim[i] == 53)
				{
					num = 54f;
				}
				if (ropeAnimTim[i] < 12f)
				{
					ropeFrame[i] = num;
					ropeTransition[i] = 6f;
				}
				if (ropeAnimTim[i] >= 12f && ropeAnimTim[i] <= 23f)
				{
					ropeFrame[i] = num + 1f;
					ropeTransition[i] = 6f;
				}
				if (ropeAnimTim[i] >= 24f && ropeAnimTim[i] < 35f)
				{
					ropeFrame[i] = num;
					ropeTransition[i] = 12f;
				}
				if (ropeAnimTim[i] >= 35f && ropeAnimTim[i] < 46f)
				{
					ropeFrame[i] = num + 1f;
					ropeTransition[i] = 12f;
				}
				if (ropeAnimTim[i] >= 46f && ropeAnimTim[i] < 57f)
				{
					ropeFrame[i] = num;
					ropeTransition[i] = 24f;
				}
				if (ropeAnimTim[i] >= 57f && ropeAnimTim[i] < 68f)
				{
					ropeFrame[i] = num + 1f;
					ropeTransition[i] = 24f;
				}
				if (ropeAnimTim[i] >= 68f && ropeAnimTim[i] < 79f)
				{
					ropeFrame[i] = num;
					ropeTransition[i] = 48f;
				}
				if (ropeAnimTim[i] >= 79f && ropeAnimTim[i] < 90f)
				{
					ropeFrame[i] = num + 1f;
					ropeTransition[i] = 48f;
				}
				if (ropeAnimTim[i] >= 90f && ropeAnimTim[i] < 101f)
				{
					ropeFrame[i] = num;
					ropeTransition[i] = 96f;
				}
				if (ropeAnimTim[i] >= 101f)
				{
					ropeAnim[i] = 0;
					ropeAnimTim[i] = 0f;
				}
			}
			if (ropeAnim[i] >= 61 && ropeAnim[i] <= 63)
			{
				if (ropeAnim[i] == 61)
				{
					num = 58f;
				}
				if (ropeAnim[i] == 62)
				{
					num = 56f;
				}
				if (ropeAnim[i] == 63)
				{
					num = 60f;
				}
				if (ropeAnimTim[i] < 16f)
				{
					ropeFrame[i] = num;
					ropeTransition[i] = 8f;
				}
				if (ropeAnimTim[i] >= 16f && ropeAnimTim[i] < 28f)
				{
					ropeFrame[i] = num + 1f;
					ropeTransition[i] = 12f;
				}
				if (ropeAnimTim[i] >= 28f && ropeAnimTim[i] < 40f)
				{
					ropeFrame[i] = num;
					ropeTransition[i] = 16f;
				}
				if (ropeAnimTim[i] >= 40f)
				{
					ropeAnim[i] -= 30;
					ropeAnimTim[i] = 34f;
				}
			}
			if (ropeAnim[i] >= 71 && ropeAnim[i] <= 73)
			{
				if (ropeAnim[i] == 71)
				{
					num = 59f;
				}
				if (ropeAnim[i] == 72)
				{
					num = 57f;
				}
				if (ropeAnim[i] == 73)
				{
					num = 61f;
				}
				if (ropeAnimTim[i] < 16f)
				{
					ropeFrame[i] = num;
					ropeTransition[i] = 8f;
				}
				if (ropeAnimTim[i] >= 16f && ropeAnimTim[i] < 28f)
				{
					ropeFrame[i] = num - 1f;
					ropeTransition[i] = 12f;
				}
				if (ropeAnimTim[i] >= 28f && ropeAnimTim[i] < 40f)
				{
					ropeFrame[i] = num;
					ropeTransition[i] = 16f;
				}
				if (ropeAnimTim[i] >= 40f)
				{
					ropeAnim[i] -= 30;
					ropeAnimTim[i] = 34f;
				}
			}
			if (ropeAnim[i] <= 0 || ropeTransition[i] > 24f)
			{
				if (ringFrame == 1f)
				{
					ropeFrame[i] = 48f;
					ropeTransition[i] = ringTransition * 1f;
					ropeAnim[i] = 0;
				}
				if (ringFrame == 3f)
				{
					ropeFrame[i] = 49f;
					ropeTransition[i] = ringTransition * 1f;
					ropeAnim[i] = 0;
				}
			}
			float num2 = 61f;
			float normalizedTransitionDuration = 1f / num2 * (ropeTransition[i] * MBLIOKEDHHB.GJGFOKOEANG);
			ropeAnimator[i].CrossFade("Frames", normalizedTransitionDuration, 0, ropeFrame[i] / num2);
			ropeAnimTim[i] += 1f * MBLIOKEDHHB.MCJHGEHEPMD;
		}
	}

	public static void MHOAMHCGHPK(int PLFGKLGCOMD, string CMECDGMCMLC)
	{
		bool enabled = true;
		if (ringRopes < 0)
		{
			enabled = false;
		}
		gRope[PLFGKLGCOMD].transform.Find(CMECDGMCMLC + "01").gameObject.GetComponent<Renderer>().enabled = enabled;
		gRope[PLFGKLGCOMD].transform.Find(CMECDGMCMLC + "01/" + CMECDGMCMLC + "02").gameObject.GetComponent<Renderer>().enabled = enabled;
		gRope[PLFGKLGCOMD].transform.Find(CMECDGMCMLC + "01/" + CMECDGMCMLC + "02/" + CMECDGMCMLC + "03").gameObject.GetComponent<Renderer>().enabled = enabled;
		gRope[PLFGKLGCOMD].transform.Find(CMECDGMCMLC + "01/" + CMECDGMCMLC + "02/" + CMECDGMCMLC + "03/" + CMECDGMCMLC + "04").gameObject.GetComponent<Renderer>().enabled = enabled;
		if (LIPNHOMGGHF.FAKHAFKOBPB == 50 && ringRopes > 0)
		{
			UnityEngine.Object.Destroy(gRope[PLFGKLGCOMD].transform.Find(CMECDGMCMLC + "01/Barbed").gameObject);
			UnityEngine.Object.Destroy(gRope[PLFGKLGCOMD].transform.Find(CMECDGMCMLC + "01/" + CMECDGMCMLC + "02/Barbed").gameObject);
			UnityEngine.Object.Destroy(gRope[PLFGKLGCOMD].transform.Find(CMECDGMCMLC + "01/" + CMECDGMCMLC + "02/" + CMECDGMCMLC + "03/Barbed").gameObject);
			UnityEngine.Object.Destroy(gRope[PLFGKLGCOMD].transform.Find(CMECDGMCMLC + "01/" + CMECDGMCMLC + "02/" + CMECDGMCMLC + "03/" + CMECDGMCMLC + "04/Barbed").gameObject);
			return;
		}
		enabled = false;
		if (ringRopes < 0)
		{
			enabled = true;
		}
		gRope[PLFGKLGCOMD].transform.Find(CMECDGMCMLC + "01/Barbed").gameObject.SetActive(enabled);
		gRope[PLFGKLGCOMD].transform.Find(CMECDGMCMLC + "01/" + CMECDGMCMLC + "02/Barbed").gameObject.SetActive(enabled);
		gRope[PLFGKLGCOMD].transform.Find(CMECDGMCMLC + "01/" + CMECDGMCMLC + "02/" + CMECDGMCMLC + "03/Barbed").gameObject.SetActive(enabled);
		gRope[PLFGKLGCOMD].transform.Find(CMECDGMCMLC + "01/" + CMECDGMCMLC + "02/" + CMECDGMCMLC + "03/" + CMECDGMCMLC + "04/Barbed").gameObject.SetActive(enabled);
	}

	public static int HFJLPBDMMEB(int LBCFAJGDKJP)
	{
		int result = 1;
		if (LBCFAJGDKJP == 1)
		{
			if (ringShape == 1)
			{
				result = 3;
			}
			if (ringShape == 2)
			{
				result = 4;
			}
		}
		return result;
	}

	public static Vector3 DIHKHJLKFNC(int HJANGKEJCJE, int HPJACBFOLCI = 0)
	{
		JOLFKJKNBLP(HJANGKEJCJE);
		float num = UnityEngine.Random.Range(farWest, farEast);
		float z = UnityEngine.Random.Range(farSouth, farNorth);
		float y = ground;
		if (HJANGKEJCJE <= 1)
		{
			num = UnityEngine.Random.Range(-51f, 51f);
			z = UnityEngine.Random.Range(-51f, 51f);
			if (HPJACBFOLCI == 0 && NAEEIFNFBBO.PMEEFNOLAGF(0, 9) == 0)
			{
				num = UnityEngine.Random.Range(-12f, 12f);
				z = UnityEngine.Random.Range(51f, 135f);
				if (arenaShape >= 5)
				{
					num = UnityEngine.Random.Range(-12f, 12f);
					z = UnityEngine.Random.Range(51f, 160f);
					if (NAEEIFNFBBO.PMEEFNOLAGF(0, 1) == 0)
					{
						num = UnityEngine.Random.Range(-70f, 70f);
						z = UnityEngine.Random.Range(135f, 160f);
					}
				}
			}
			if (arenaShape >= 5 && HPJACBFOLCI == 1 && NAEEIFNFBBO.PMEEFNOLAGF(0, 3) == 0)
			{
				num = UnityEngine.Random.Range(16f, 65f) * (float)NAEEIFNFBBO.CFPJBJFFJFH(-1, 1);
				z = UnityEngine.Random.Range(51f, 160f);
			}
			if (arenaShape >= 5 && HPJACBFOLCI == 2 && NAEEIFNFBBO.PMEEFNOLAGF(0, 3) == 0)
			{
				num = UnityEngine.Random.Range(-65f, 65f);
				z = UnityEngine.Random.Range(51f, 160f);
			}
		}
		if (HJANGKEJCJE == 2)
		{
			num = UnityEngine.Random.Range(farWest, farEast);
			z = UnityEngine.Random.Range(-58f, farNorth);
			if (HPJACBFOLCI != 1 && NAEEIFNFBBO.PMEEFNOLAGF(0, 12) == 0)
			{
				num = UnityEngine.Random.Range(-14f, 14f);
				z = UnityEngine.Random.Range(-125f, -58f);
			}
		}
		if (HJANGKEJCJE == 9)
		{
			num = UnityEngine.Random.Range(-99f, 123f);
			if (HPJACBFOLCI == 0)
			{
				z = UnityEngine.Random.Range(-37f, 35f);
			}
		}
		if (HJANGKEJCJE == 10)
		{
			num = UnityEngine.Random.Range(camWest, camEast);
			z = UnityEngine.Random.Range(farSouth, farNorth);
		}
		if (HJANGKEJCJE == 15)
		{
			num = UnityEngine.Random.Range(farWest, farEast);
			z = UnityEngine.Random.Range(camSouth, camNorth);
		}
		_ = 16;
		if (HJANGKEJCJE == 17)
		{
			if (HPJACBFOLCI == 1 && NAEEIFNFBBO.PMEEFNOLAGF(0, 3) > 0)
			{
				z = UnityEngine.Random.Range(28f, farNorth);
			}
			if (HPJACBFOLCI == 2 && NAEEIFNFBBO.PMEEFNOLAGF(0, 3) == 0)
			{
				z = UnityEngine.Random.Range(28f, farNorth);
			}
		}
		if (HJANGKEJCJE == 18)
		{
			z = UnityEngine.Random.Range(-150f, 39f);
		}
		if (HJANGKEJCJE == 19)
		{
			int num2 = NAEEIFNFBBO.PMEEFNOLAGF(-1, 4);
			if (num2 == 1)
			{
				num = UnityEngine.Random.Range(-50f, 50f);
				z = UnityEngine.Random.Range(40f, farNorth);
			}
			if (num2 == 2)
			{
				num = UnityEngine.Random.Range(50f, farEast);
				z = UnityEngine.Random.Range(farSouth, farNorth);
			}
			if (num2 == 3)
			{
				num = UnityEngine.Random.Range(-50f, 50f);
				z = UnityEngine.Random.Range(farSouth, -40f);
			}
			if (num2 == 4)
			{
				num = UnityEngine.Random.Range(farWest, -50f);
				z = UnityEngine.Random.Range(farSouth, farNorth);
			}
		}
		if (HJANGKEJCJE == 22)
		{
			int num3 = NAEEIFNFBBO.PMEEFNOLAGF(0, 4);
			if (num3 == 0)
			{
				num = UnityEngine.Random.Range(-52f, 51.5f);
				z = UnityEngine.Random.Range(-47f, 50f);
			}
			if (num3 == 1)
			{
				num = UnityEngine.Random.Range(-52f, 51.5f);
				z = UnityEngine.Random.Range(0f, farNorth);
			}
			if (num3 == 2)
			{
				num = UnityEngine.Random.Range(0f, farEast);
				z = UnityEngine.Random.Range(-47f, 50f);
			}
			if (num3 == 3)
			{
				num = UnityEngine.Random.Range(-52f, 51.5f);
				z = UnityEngine.Random.Range(farSouth, 0f);
			}
			if (num3 == 4)
			{
				num = UnityEngine.Random.Range(farWest, 0f);
				z = UnityEngine.Random.Range(-47f, 50f);
			}
		}
		if (HJANGKEJCJE == 24)
		{
			num = UnityEngine.Random.Range(-200f, 200f);
			z = UnityEngine.Random.Range(-48f, 50f);
			int num4 = NAEEIFNFBBO.PMEEFNOLAGF(-8, 4);
			if (num4 == 1)
			{
				num = UnityEngine.Random.Range(-200f, -153f);
				z = UnityEngine.Random.Range(-100f, 100f);
			}
			if (num4 == 2)
			{
				num = UnityEngine.Random.Range(-73f, -32f);
				z = UnityEngine.Random.Range(-100f, 100f);
			}
			if (num4 == 3)
			{
				num = UnityEngine.Random.Range(32f, 73f);
				z = UnityEngine.Random.Range(-100f, 100f);
			}
			if (num4 == 4)
			{
				num = UnityEngine.Random.Range(153f, 200f);
				z = UnityEngine.Random.Range(-100f, 100f);
			}
		}
		if (HJANGKEJCJE == 25)
		{
			int num5 = NAEEIFNFBBO.PMEEFNOLAGF(1, 4);
			if (num5 == 1)
			{
				num = UnityEngine.Random.Range(-23f, -3.5f);
				z = UnityEngine.Random.Range(-39f, 6f);
			}
			if (num5 == 2)
			{
				num = UnityEngine.Random.Range(-23f, 23f);
				z = UnityEngine.Random.Range(-24f, -2f);
			}
			if (num5 == 3)
			{
				num = UnityEngine.Random.Range(-23f, -3.5f);
				z = UnityEngine.Random.Range(13.5f, 41f);
			}
			if (num5 == 4)
			{
				num = UnityEngine.Random.Range(5f, 23f);
				z = UnityEngine.Random.Range(5.5f, 41f);
			}
		}
		if (HJANGKEJCJE == 26)
		{
			num = UnityEngine.Random.Range(camWest, camEast);
			z = UnityEngine.Random.Range(camSouth, camNorth);
		}
		if (HJANGKEJCJE == 27)
		{
			int num6 = NAEEIFNFBBO.PMEEFNOLAGF(0, 2);
			if (num6 == 1)
			{
				z = UnityEngine.Random.Range(77f, 124f);
			}
			if (num6 == 2)
			{
				z = UnityEngine.Random.Range(28f, 73f);
			}
		}
		if (HJANGKEJCJE == 49)
		{
			num = UnityEngine.Random.Range(-200f, 200f);
			z = UnityEngine.Random.Range(-50f, 50f);
			if (NAEEIFNFBBO.PMEEFNOLAGF(0, 5) == 0)
			{
				num = UnityEngine.Random.Range(-72f, 11f);
				z = UnityEngine.Random.Range(farSouth, 50f);
			}
			if (NAEEIFNFBBO.PMEEFNOLAGF(0, 5) == 0)
			{
				num = UnityEngine.Random.Range(-64f, 52f);
				z = UnityEngine.Random.Range(-50f, farNorth);
			}
			if (NAEEIFNFBBO.PMEEFNOLAGF(0, 5) == 0)
			{
				num = UnityEngine.Random.Range(farWest, -108f);
				z = UnityEngine.Random.Range(farSouth, farNorth);
			}
			if (NAEEIFNFBBO.PMEEFNOLAGF(0, 5) == 0)
			{
				num = UnityEngine.Random.Range(125.5f, farEast);
				z = UnityEngine.Random.Range(farSouth, farNorth);
			}
		}
		if (HJANGKEJCJE == 55 && num < -9f && HPJACBFOLCI != 2)
		{
			num = UnityEngine.Random.Range(-9f, farEast);
		}
		JOLFKJKNBLP(location);
		return new Vector3(num, y, z);
	}

	public static int COMEDPJDBKM(int HJANGKEJCJE)
	{
		int result = 1;
		if (mapVersion < 2f && HJANGKEJCJE >= 17 && HJANGKEJCJE != 20 && HJANGKEJCJE != 21 && HJANGKEJCJE != 27)
		{
			result = 0;
		}
		if (mapVersion >= 2f && HJANGKEJCJE == 10)
		{
			result = 0;
		}
		if (HJANGKEJCJE == 17 || HJANGKEJCJE == 19 || HJANGKEJCJE == 23 || HJANGKEJCJE == 26)
		{
			result = 0;
		}
		if (HJANGKEJCJE >= 28 && HJANGKEJCJE != 49 && HJANGKEJCJE != 55)
		{
			result = 0;
		}
		if (HJANGKEJCJE > no_locations)
		{
			result = 0;
		}
		return result;
	}

	public static int EAEBFCBBMCN(int HJANGKEJCJE = 0)
	{
		if (HJANGKEJCJE == 0)
		{
			HJANGKEJCJE = location;
		}
		int result = 0;
		if (HJANGKEJCJE == 0 || HJANGKEJCJE == 14 || HJANGKEJCJE == 18 || HJANGKEJCJE == 26 || HJANGKEJCJE == 63)
		{
			result = 1;
		}
		if (HJANGKEJCJE == 16 || HJANGKEJCJE == 23 || HJANGKEJCJE == 58 || HJANGKEJCJE == 59 || HJANGKEJCJE == 64 || HJANGKEJCJE == 65)
		{
			result = 2;
		}
		if (HJANGKEJCJE == 10 || HJANGKEJCJE == 22 || HJANGKEJCJE == 24 || HJANGKEJCJE == 28 || HJANGKEJCJE == 46 || HJANGKEJCJE == 48 || HJANGKEJCJE == 49 || HJANGKEJCJE == 61)
		{
			result = 2;
		}
		if (HJANGKEJCJE == 3 || HJANGKEJCJE == 7 || HJANGKEJCJE == 13 || HJANGKEJCJE == 20 || HJANGKEJCJE == 25 || (HJANGKEJCJE >= 50 && HJANGKEJCJE <= 55) || HJANGKEJCJE == 60)
		{
			result = -1;
		}
		return result;
	}

	public static void DOGCAIADJOP()
	{
		gLight = GameObject.Find("Light");
		if (gLight != null)
		{
			gBulb = gLight.GetComponent<Light>();
			if (location == 17)
			{
				gLight.transform.position = new Vector3(0f, 20f, 72f);
				gLight.transform.eulerAngles = new Vector3(0f, -180f, 0f);
			}
			if (location == 20)
			{
				gLight.transform.position = new Vector3(0f, 20f, 0f);
				gLight.transform.eulerAngles = new Vector3(200f, -180f, 0f);
			}
			lightPosition = gLight.transform.position;
			lightTargetPosition = lightPosition;
			lightAngle = gLight.transform.eulerAngles;
			lightTargetAngle = lightAngle;
			if (NAEEIFNFBBO.JMIEFJJPFPE <= 1)
			{
				gLight.SetActive(value: false);
			}
		}
		lightOverrideSetting = 0;
		lightOverrideTim = 0;
		lightSources = 0f;
		lightOldSources = 0f;
		if (NAEEIFNFBBO.CBMHGKFFHJE == 1 && NAEEIFNFBBO.EPNLHPHFEOB > 0 && FFCEGMEAIBP.LOBDMDPMFLK == 0)
		{
			lightDefault = 0;
		}
		if (NAEEIFNFBBO.JMIEFJJPFPE > 0)
		{
			HMIPIPCKMKJ(1);
		}
		CJMBGNBDOFI();
	}

	public static void ICGNAJFLAHL(int EJDHFNIJFHI = 0)
	{
		Debug.Log("Loading location " + location);
		waterDefault = 0f;
		no_baskets = 0;
		if (EJDHFNIJFHI != 0 && gArena != null)
		{
			UnityEngine.Object.Destroy(gArena);
		}
		NDAAOABPHLL();
		if (location <= 1)
		{
			if (arenaShape >= 5)
			{
				gArena = UnityEngine.Object.Instantiate(Resources.Load("World/Rings/Arena_Ramp") as GameObject);
				gScreen = new Transform[3];
				gScreen[1] = gArena.transform.Find("Screen01");
				gScreen[2] = gArena.transform.Find("Screen02");
				Debug.Log("Displaying screen 1 / " + gScreen.Length);
				if (gScreen.Length > 1)
				{
					DAHIPNIAIDB(gScreen[1], 1);
				}
				Debug.Log("Displaying screen 2 / " + gScreen.Length);
				if (gScreen.Length > 2)
				{
					DAHIPNIAIDB(gScreen[2], 1);
				}
			}
			else
			{
				gArena = UnityEngine.Object.Instantiate(Resources.Load("World/Rings/Arena") as GameObject);
			}
			KELMLPGMAPC();
			PFKOJOFJHGB();
		}
		if (location == 2)
		{
			gArena = UnityEngine.Object.Instantiate(Resources.Load("World/Backstage") as GameObject);
			if (LIPNHOMGGHF.FAKHAFKOBPB == 60)
			{
				gArena.transform.position = new Vector3(-15f, gArena.transform.position.y, 45f);
				gArena.transform.eulerAngles = new Vector3(0f, 225f, 0f);
			}
			FFCEGMEAIBP.HFHFBJENKEB(1);
			FFCEGMEAIBP.HFHFBJENKEB(2);
		}
		if (location == 3)
		{
			gArena = UnityEngine.Object.Instantiate(Resources.Load("World/Office") as GameObject);
			if (LIPNHOMGGHF.FAKHAFKOBPB == 60)
			{
				gArena.transform.eulerAngles = new Vector3(0f, 45f, 0f);
			}
		}
		if (location == 4)
		{
			gArena = UnityEngine.Object.Instantiate(Resources.Load("World/Studio") as GameObject);
			if (LIPNHOMGGHF.FAKHAFKOBPB == 60)
			{
				gArena.transform.eulerAngles = new Vector3(0f, 65f, 0f);
			}
		}
		if (location == 5)
		{
			gArena = UnityEngine.Object.Instantiate(Resources.Load("World/Gym") as GameObject);
			if (LIPNHOMGGHF.FAKHAFKOBPB == 60)
			{
				gArena.transform.eulerAngles = new Vector3(0f, -65f, 0f);
			}
			OJLPDBPHAEO(1);
		}
		if (location == 6)
		{
			gArena = UnityEngine.Object.Instantiate(Resources.Load("World/Bathroom") as GameObject);
			if (LIPNHOMGGHF.FAKHAFKOBPB == 60)
			{
				gArena.transform.eulerAngles = new Vector3(0f, 225f, 0f);
			}
		}
		if (location == 7)
		{
			gArena = UnityEngine.Object.Instantiate(Resources.Load("World/Barber Shop") as GameObject);
			if (LIPNHOMGGHF.FAKHAFKOBPB == 60)
			{
				gArena.transform.position = new Vector3(-12f, gArena.transform.position.y, 25f);
				gArena.transform.eulerAngles = new Vector3(0f, 240f, 0f);
			}
		}
		if (location == 8)
		{
			gArena = UnityEngine.Object.Instantiate(Resources.Load("World/Bar") as GameObject);
			if (ringShape > 0)
			{
				gArena.transform.Find("Beams").gameObject.SetActive(value: false);
				gArena.transform.Find("LightsCeiling").gameObject.SetActive(value: false);
			}
			if (LIPNHOMGGHF.FAKHAFKOBPB == 60)
			{
				gArena.transform.eulerAngles = new Vector3(0f, 115f, 0f);
			}
		}
		if (location == 9)
		{
			gArena = UnityEngine.Object.Instantiate(Resources.Load("World/Subway") as GameObject);
			gVehicle = gArena.transform.Find("Train").gameObject;
			gVehicleDoorsLeft = gVehicle.transform.Find("SideDoorsB").gameObject;
			gVehicleDoorsRight = gVehicle.transform.Find("SideDoorsA").gameObject;
			vehiclePosition = 0f;
			vehicleTarget = 0f;
			vehicleAccel = 0f;
			vehicleDoors = 0f;
			if (LIPNHOMGGHF.FAKHAFKOBPB == 60)
			{
				gArena.transform.eulerAngles = new Vector3(0f, 62f, 0f);
			}
		}
		if (location == 10)
		{
			gArena = UnityEngine.Object.Instantiate(Resources.Load("World/Street") as GameObject);
			if (LIPNHOMGGHF.FAKHAFKOBPB == 60)
			{
				gArena.transform.eulerAngles = new Vector3(0f, 200f, 0f);
			}
		}
		if (location == 11)
		{
			gArena = UnityEngine.Object.Instantiate(Resources.Load("World/Train") as GameObject);
			if (LIPNHOMGGHF.FAKHAFKOBPB == 14)
			{
				gArena.transform.position = new Vector3(0f, gArena.transform.position.y, 14f);
			}
			if (LIPNHOMGGHF.FAKHAFKOBPB == 60)
			{
				gArena.transform.position = new Vector3(7f, gArena.transform.position.y, 25f);
				gArena.transform.eulerAngles = new Vector3(0f, 15f, 0f);
			}
		}
		if (location == 12)
		{
			gArena = UnityEngine.Object.Instantiate(Resources.Load("World/Hospital") as GameObject);
			if (LIPNHOMGGHF.FAKHAFKOBPB == 60)
			{
				gArena.transform.eulerAngles = new Vector3(0f, 25f, 0f);
			}
		}
		if (location == 13)
		{
			gArena = UnityEngine.Object.Instantiate(Resources.Load("World/Hotel") as GameObject);
			if (LIPNHOMGGHF.FAKHAFKOBPB == 60)
			{
				gArena.transform.eulerAngles = new Vector3(0f, 125f, 0f);
			}
		}
		if (location == 14)
		{
			gArena = UnityEngine.Object.Instantiate(Resources.Load("World/Cemetery") as GameObject);
			if (LIPNHOMGGHF.FAKHAFKOBPB == 60)
			{
				gArena.transform.eulerAngles = new Vector3(0f, 170f, 0f);
			}
		}
		if (location == 15)
		{
			gArena = UnityEngine.Object.Instantiate(Resources.Load("World/Plane") as GameObject);
			if (LIPNHOMGGHF.FAKHAFKOBPB == 60)
			{
				gArena.transform.position = new Vector3(15f, gArena.transform.position.y, -4f);
				gArena.transform.eulerAngles = new Vector3(0f, 10f, 0f);
			}
		}
		if (location == 16)
		{
			gArena = UnityEngine.Object.Instantiate(Resources.Load("World/Airport") as GameObject);
			if (LIPNHOMGGHF.FAKHAFKOBPB == 60)
			{
				gArena.transform.position = new Vector3(0f, gArena.transform.position.y, -90f);
				gArena.transform.eulerAngles = new Vector3(0f, 330f, 0f);
			}
		}
		if (location == 17)
		{
			gArena = UnityEngine.Object.Instantiate(Resources.Load("World/Cinema") as GameObject);
			if (LIPNHOMGGHF.FAKHAFKOBPB == 60)
			{
				gArena.transform.position = new Vector3(-12f, gArena.transform.position.y, 30f);
				gArena.transform.eulerAngles = new Vector3(0f, 335f, 0f);
			}
		}
		if (location == 18)
		{
			gArena = UnityEngine.Object.Instantiate(Resources.Load("World/Beach") as GameObject);
			if (LIPNHOMGGHF.FAKHAFKOBPB == 60)
			{
				gArena.transform.position = new Vector3(13f, gArena.transform.position.y, 7f);
				gArena.transform.eulerAngles = new Vector3(0f, 45f, 0f);
			}
			waterDefault = -20f;
		}
		if (location == 19)
		{
			gArena = UnityEngine.Object.Instantiate(Resources.Load("World/Swimming Pool") as GameObject);
			if (LIPNHOMGGHF.FAKHAFKOBPB == 60)
			{
				gArena.transform.position = new Vector3(-42f, gArena.transform.position.y, 50f);
				gArena.transform.eulerAngles = new Vector3(0f, 30f, 0f);
			}
			waterDefault = -3f;
		}
		if (location == 20)
		{
			gArena = UnityEngine.Object.Instantiate(Resources.Load("World/Court") as GameObject);
			if (LIPNHOMGGHF.FAKHAFKOBPB == 60)
			{
				gArena.transform.position = new Vector3(0f, gArena.transform.position.y, 21f);
				gArena.transform.eulerAngles = new Vector3(0f, 335f, 0f);
			}
		}
		if (location == 21)
		{
			gArena = UnityEngine.Object.Instantiate(Resources.Load("World/Conference") as GameObject);
			gArena.transform.Find("Desk01/Belt01").gameObject.SetActive(value: false);
			gArena.transform.Find("Desk02/Belt02").gameObject.SetActive(value: false);
			if (LIPNHOMGGHF.FAKHAFKOBPB == 50 && NAEEIFNFBBO.CBMHGKFFHJE == 1)
			{
				if (Progress.show[Progress.date] > 0 && Progress.hours >= Progress.callTime - 1 && Progress.hours <= Progress.callTime + 1)
				{
					crowdSize = Characters.c[Characters.star].stat[1] / 100f;
				}
				else
				{
					crowdSize = 0f;
				}
			}
			if (LIPNHOMGGHF.FAKHAFKOBPB == 60)
			{
				gArena.transform.position = new Vector3(0f, -0.9f, 10f);
				gArena.transform.eulerAngles = new Vector3(0f, 350f, 0f);
				crowdSize = 0f;
			}
			if (LIPNHOMGGHF.FAKHAFKOBPB == 70)
			{
				crowdSize = Characters.c[Characters.star].stat[1] / 100f;
			}
			PFKOJOFJHGB();
		}
		if (location == 22)
		{
			gArena = UnityEngine.Object.Instantiate(Resources.Load("World/Junction") as GameObject);
		}
		if (location == 23)
		{
			gArena = UnityEngine.Object.Instantiate(Resources.Load("World/Forest") as GameObject);
			waterDefault = 1.5f;
		}
		if (location == 24)
		{
			gArena = UnityEngine.Object.Instantiate(Resources.Load("World/Suburbs") as GameObject);
			if (LIPNHOMGGHF.FAKHAFKOBPB == 60)
			{
				gArena.transform.position = new Vector3(0f, -1f, 0f);
			}
		}
		if (location == 25)
		{
			gArena = UnityEngine.Object.Instantiate(Resources.Load("World/Interior") as GameObject);
			if (LIPNHOMGGHF.FAKHAFKOBPB == 60)
			{
				gArena.transform.eulerAngles = new Vector3(0f, 335f, 0f);
			}
		}
		if (location == 26)
		{
			gArena = UnityEngine.Object.Instantiate(Resources.Load("World/Basketball Court") as GameObject);
			OJLPDBPHAEO(2);
		}
		if (location == 27)
		{
			gArena = UnityEngine.Object.Instantiate(Resources.Load("World/TV Studio") as GameObject);
			if (LIPNHOMGGHF.FAKHAFKOBPB == 60)
			{
				gArena.transform.position = new Vector3(-12f, gArena.transform.position.y, 30f);
				gArena.transform.eulerAngles = new Vector3(0f, 335f, 0f);
			}
		}
		if (location == 49)
		{
			gArena = UnityEngine.Object.Instantiate(Resources.Load("World/Trailer Park") as GameObject);
			if (LIPNHOMGGHF.FAKHAFKOBPB == 60)
			{
				gArena.transform.position = new Vector3(0f, -1f, 0f);
			}
		}
		if (location == 55)
		{
			gArena = UnityEngine.Object.Instantiate(Resources.Load("World/Trailer") as GameObject);
			if (LIPNHOMGGHF.FAKHAFKOBPB == 60)
			{
				gArena.transform.eulerAngles = new Vector3(0f, 135f, 0f);
			}
		}
		if (LIPNHOMGGHF.FAKHAFKOBPB != 60)
		{
			JOLFKJKNBLP(location);
			if (LIPNHOMGGHF.FAKHAFKOBPB != 14)
			{
				CHLPMKEGJBJ.LCKFJMHBGAH();
			}
			if (EJDHFNIJFHI == 0)
			{
				if (ringShape > 0)
				{
					DBKOAJKLBIF();
				}
				DOGCAIADJOP();
			}
			GIMNNPMAKNJ.NALPMNNGKAE();
		}
		if (waterDefault == 0f)
		{
			waterDefault = ground;
		}
		if (Mathf.Abs(waterOffset) <= 1f)
		{
			waterOffset = 0f;
		}
		if (NAEEIFNFBBO.CBMHGKFFHJE == 1 && FFCEGMEAIBP.LOBDMDPMFLK == 0)
		{
			waterOffset = floodLevel;
		}
		if (NAEEIFNFBBO.CBMHGKFFHJE == 1 && FFCEGMEAIBP.LOBDMDPMFLK != 0)
		{
			floodLevel = waterOffset;
			floodTarget = 0f;
		}
		waterLevel = waterDefault + waterOffset;
		CJDEKIFNCPI();
	}

	public static int KBPPBOFMHDN(float MMBJPONJJGM, float FNFJENPGCHM)
	{
		int result = 0;
		float num = 99999f;
		if (ringShape > 0)
		{
			for (int i = 1; i <= no_sides; i++)
			{
				float num2 = NAEEIFNFBBO.FHPCDHIGILG(MMBJPONJJGM, FNFJENPGCHM, cornerX[i], cornerZ[i]);
				if (num2 < num)
				{
					result = i;
					num = num2;
				}
			}
		}
		return result;
	}

	public static int KJJJAHKNCOH(int ANMBLMKJLFI, int HAAJHJFGODL = 0)
	{
		float num = 0f;
		float num2 = NAEEIFNFBBO.PMEEFNOLAGF(40, 70);
		float num3 = NAEEIFNFBBO.PMEEFNOLAGF(40, 70);
		if (ANMBLMKJLFI > 0)
		{
			num2 = Characters.fedData[ANMBLMKJLFI].rating - 30f;
			num3 = num2 * 0.75f;
			int num4 = Characters.fedData[ANMBLMKJLFI].champ[1, 1];
			if (num4 > 0)
			{
				Character character = Characters.c[num4];
				if (character.fed == ANMBLMKJLFI && character.absent == 0 && character.injury == 0)
				{
					num3 = character.EMGGNLCKOHF() - 30f;
				}
			}
		}
		num = num2 * num3;
		if (NAEEIFNFBBO.CBMHGKFFHJE != 2 || ANMBLMKJLFI != Progress.fed || HAAJHJFGODL == 0)
		{
			num *= (num2 + num3) / 50f;
		}
		num *= UnityEngine.Random.Range(0.8f, 1.1f);
		if (HAAJHJFGODL > 0)
		{
			if (NAEEIFNFBBO.CBMHGKFFHJE == 1 && Progress.gimmick[HAAJHJFGODL] == 4)
			{
				num = 0f;
			}
			if (Progress.show[HAAJHJFGODL] <= 0)
			{
				num = 0f;
			}
			if (ANMBLMKJLFI == Characters.school && Progress.show[HAAJHJFGODL] == 1)
			{
				num = 0f;
			}
		}
		return Mathf.RoundToInt(num);
	}
}

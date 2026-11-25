using UnityEngine;

public static class HAPFAOIMGOL
{
	public static float IGAKAIPCCKM = 1.8f;

	public static int HOEGNFNHMOA = 0;

	public static int KLDJKHPCDHM = 100;

	public static int FACCLLDILBH;

	public static int JECOJHEMKFP = 36;

	public static int CCFGHKNBOEL = 6;

	public static int OOKPLJBLDBG;

	public static int LGPEMCGEEPN = -1;

	public static Stock[] LOHDDEFHOIF;

	public static GGKBLABCJFN[] OMOGPIJGMKO;

	public static int KJELLNJFNGO = 0;

	public static int COMEDPJDBKM(int EOACDBFKAJN)
	{
		int result = 1;
		if ((EOACDBFKAJN >= 27 && EOACDBFKAJN <= 28) || (EOACDBFKAJN >= 31 && EOACDBFKAJN <= 32))
		{
			result = 0;
		}
		if (EOACDBFKAJN > JECOJHEMKFP)
		{
			result = 0;
		}
		return result;
	}

	public static Vector3 OEHJMCFNEHJ(int HJANGKEJCJE, int EOACDBFKAJN)
	{
		float num = 0f;
		float num2 = 0f;
		float num3 = 0f;
		int num4 = 1;
		int num5 = 0;
		do
		{
			num4 = 1;
			Vector3 vector = World.DIHKHJLKFNC(HJANGKEJCJE, 1);
			num = vector.x;
			num2 = vector.z;
			num3 = Random.Range(0f, 360f);
			if (HJANGKEJCJE == 16 && GCGECNOGEJP(EOACDBFKAJN) >= 4)
			{
				num2 = ((NAEEIFNFBBO.PMEEFNOLAGF(0, 1) != 0) ? Random.Range(100f, 110f) : Random.Range(-125f, -105f));
				num3 = NAEEIFNFBBO.CFPJBJFFJFH(90, 270);
			}
			if (HJANGKEJCJE == 18)
			{
				if (GCGECNOGEJP(EOACDBFKAJN) < 4 && NAEEIFNFBBO.PMEEFNOLAGF(0, 1) == 0)
				{
					num = Random.Range(-125f, 70f);
					num2 = 18f;
					num3 = NAEEIFNFBBO.CFPJBJFFJFH(90, 270);
				}
				else
				{
					num2 = 0f - Random.Range(30f, 40f);
					num3 = NAEEIFNFBBO.CFPJBJFFJFH(90, 270);
				}
			}
			if (HJANGKEJCJE == 22 && GCGECNOGEJP(EOACDBFKAJN) >= 4)
			{
				if (NAEEIFNFBBO.PMEEFNOLAGF(0, 1) == 0)
				{
					num = Random.Range(-200f, 200f);
					num2 = NAEEIFNFBBO.CFPJBJFFJFH(-10, 14);
					num3 = NAEEIFNFBBO.CFPJBJFFJFH(90, 270);
				}
				else
				{
					num = NAEEIFNFBBO.CFPJBJFFJFH(-14, 10);
					num2 = Random.Range(-200f, 200f);
					num3 = NAEEIFNFBBO.CFPJBJFFJFH(0, 180);
				}
			}
			if (HJANGKEJCJE == 24)
			{
				if (GCGECNOGEJP(EOACDBFKAJN) >= 4)
				{
					num = Random.Range(-200f, 200f);
					num2 = NAEEIFNFBBO.CFPJBJFFJFH(-9, 15);
					num3 = NAEEIFNFBBO.CFPJBJFFJFH(90, 270);
				}
				num5 = NAEEIFNFBBO.PMEEFNOLAGF(-4, 4);
				if (GCGECNOGEJP(EOACDBFKAJN) >= 4)
				{
					num5 = NAEEIFNFBBO.PMEEFNOLAGF(-1, 4);
				}
				if (num5 == 1)
				{
					num = -45f;
					num2 = 80f;
					num3 = NAEEIFNFBBO.CFPJBJFFJFH(0, 180);
				}
				if (num5 == 2)
				{
					num = 54f;
					num2 = 70f;
					num3 = NAEEIFNFBBO.CFPJBJFFJFH(0, 180);
				}
				if (num5 == 3)
				{
					num = -52f;
					num2 = -70f;
					num3 = NAEEIFNFBBO.CFPJBJFFJFH(0, 180);
				}
				if (num5 == 4)
				{
					num = 50f;
					num2 = -70f;
					num3 = NAEEIFNFBBO.CFPJBJFFJFH(0, 180);
				}
			}
			if (HJANGKEJCJE == 49)
			{
				if (GCGECNOGEJP(EOACDBFKAJN) >= 4)
				{
					num = Random.Range(-200f, 200f);
					num2 = NAEEIFNFBBO.CFPJBJFFJFH(-9, 15);
					num3 = NAEEIFNFBBO.CFPJBJFFJFH(90, 270);
				}
				num5 = NAEEIFNFBBO.PMEEFNOLAGF(-2, 2);
				if (num5 == 1)
				{
					num = NAEEIFNFBBO.CFPJBJFFJFH(-16, -52);
					num2 = -75f;
					num3 = NAEEIFNFBBO.CFPJBJFFJFH(0, 180);
				}
				if (num5 == 2)
				{
					num = NAEEIFNFBBO.PMEEFNOLAGF(-10, 34);
					num2 = 75f;
					num3 = NAEEIFNFBBO.CFPJBJFFJFH(0, 180);
				}
			}
			for (int i = 1; i < LOHDDEFHOIF.Length; i++)
			{
				if (LOHDDEFHOIF[i].location == HJANGKEJCJE && NAEEIFNFBBO.FHPCDHIGILG(num, num2, LOHDDEFHOIF[i].x, LOHDDEFHOIF[i].z) < 20f)
				{
					num4 = 0;
					break;
				}
			}
		}
		while (num4 == 0);
		return new Vector3(num, num3, num2);
	}

	public static int NBHIGELKAPL(int HJANGKEJCJE)
	{
		int num = 0;
		for (int i = 1; i < LOHDDEFHOIF.Length; i++)
		{
			if (LOHDDEFHOIF[i].location == HJANGKEJCJE)
			{
				num += GCGECNOGEJP(LOHDDEFHOIF[i].type);
			}
		}
		return num;
	}

	public static int AGPMGEKLILB()
	{
		int num = 0;
		do
		{
			num = NAEEIFNFBBO.PMEEFNOLAGF(1, JECOJHEMKFP);
		}
		while (COMEDPJDBKM(num) == 0);
		return num;
	}

	public static void ELAJAIDPJAD()
	{
		for (int i = 1; i <= HOEGNFNHMOA; i++)
		{
			if (OMOGPIJGMKO[i].LDMGKMEGLIN == 0)
			{
				OMOGPIJGMKO[i].LDMGKMEGLIN = NIIIJBJFHMN();
			}
			if (OMOGPIJGMKO[i].LDMGKMEGLIN > 0)
			{
				LOHDDEFHOIF[OMOGPIJGMKO[i].LDMGKMEGLIN].ANDONAAHMGH(OMOGPIJGMKO[i]);
			}
		}
	}

	public static void DIJBHIAAIOF()
	{
		for (KJELLNJFNGO = 1; KJELLNJFNGO <= HOEGNFNHMOA; KJELLNJFNGO++)
		{
			if (OMOGPIJGMKO[KJELLNJFNGO].LOBDMDPMFLK != 0)
			{
				OMOGPIJGMKO[KJELLNJFNGO].DIJBHIAAIOF();
			}
		}
	}

	public static void HGNCHEPMLMI()
	{
		Debug.Log("Generating stock for first time");
		LOHDDEFHOIF = new Stock[1];
		LOHDDEFHOIF[0] = new Stock();
		World.PANFNBJABEK();
		JFLEBEBCGFA.HGNCHEPMLMI();
	}

	public static int NIIIJBJFHMN()
	{
		int num = 0;
		for (int i = 1; i < LOHDDEFHOIF.Length; i++)
		{
			if (LOHDDEFHOIF[i].location == 0)
			{
				Debug.Log("Replacing old stock at slot" + i);
				num = i;
				break;
			}
		}
		if (num == 0 && LOHDDEFHOIF.Length < 1000)
		{
			num = LOHDDEFHOIF.Length;
			Stock[] array = new Stock[LOHDDEFHOIF.Length + 1];
			for (int j = 0; j < LOHDDEFHOIF.Length; j++)
			{
				array[j] = LOHDDEFHOIF[j];
			}
			LOHDDEFHOIF = array;
		}
		if (num > 0)
		{
			LOHDDEFHOIF[num] = new Stock();
			LOHDDEFHOIF[num].id = num;
		}
		return num;
	}

	public static int PKIDFEPEMIC(int DHAKKDKJGCE, int KPHPHMODHPO, int MBIOIEAIDLD = 0)
	{
		int num = 0;
		if (LOHDDEFHOIF == null)
		{
			LOHDDEFHOIF = new Stock[1];
		}
		LOHDDEFHOIF[0] = new Stock();
		if (DHAKKDKJGCE <= 1)
		{
			DHAKKDKJGCE = 1;
		}
		if (DHAKKDKJGCE == 1)
		{
			if (KPHPHMODHPO == 1)
			{
				LOHDDEFHOIF[0].EGGPOIPPDPM(3, DHAKKDKJGCE, 44f, 43f, 180f);
			}
			if (NAEEIFNFBBO.EHHNKPOAAFP <= 1 || MBIOIEAIDLD > 0)
			{
				if (KPHPHMODHPO == 2)
				{
					LOHDDEFHOIF[0].EGGPOIPPDPM(2, DHAKKDKJGCE, 44f, 50.5f, 180f);
				}
				if (KPHPHMODHPO == 7)
				{
					LOHDDEFHOIF[0].EGGPOIPPDPM(19, DHAKKDKJGCE, -44f, -50.5f, 0f);
				}
			}
			else
			{
				if (KPHPHMODHPO == 2)
				{
					LOHDDEFHOIF[0].EGGPOIPPDPM(2, DHAKKDKJGCE, 39.5f, 50.5f, 180f);
				}
				if (KPHPHMODHPO == 7)
				{
					LOHDDEFHOIF[0].EGGPOIPPDPM(2, DHAKKDKJGCE, 48.5f, 50.5f, 180f);
				}
				if (KPHPHMODHPO == 8)
				{
					LOHDDEFHOIF[0].EGGPOIPPDPM(19, DHAKKDKJGCE, -44f, -50.5f, 0f);
				}
			}
			if (World.ringShape == 1 || (MBIOIEAIDLD >= 0 && World.ringShape != 2))
			{
				if (KPHPHMODHPO == 3)
				{
					LOHDDEFHOIF[0].EGGPOIPPDPM(4, DHAKKDKJGCE, -35f * World.ringSize, 35f * World.ringSize, 315f);
				}
				if (KPHPHMODHPO == 4)
				{
					LOHDDEFHOIF[0].EGGPOIPPDPM(4, DHAKKDKJGCE, 35f * World.ringSize, -35f * World.ringSize, 135f);
				}
			}
			if (World.ringShape == 2)
			{
				if (KPHPHMODHPO == 3)
				{
					LOHDDEFHOIF[0].EGGPOIPPDPM(4, DHAKKDKJGCE, -21f * World.ringSize, 35f * World.ringSize, 330f);
				}
				if (KPHPHMODHPO == 4)
				{
					LOHDDEFHOIF[0].EGGPOIPPDPM(4, DHAKKDKJGCE, 21f * World.ringSize, -35f * World.ringSize, 150f);
				}
			}
			if (KPHPHMODHPO == 5)
			{
				LOHDDEFHOIF[0].EGGPOIPPDPM(1, DHAKKDKJGCE, -44f, -43f, 0f);
			}
			if (KPHPHMODHPO == 6)
			{
				LOHDDEFHOIF[0].EGGPOIPPDPM(NAEEIFNFBBO.CFPJBJFFJFH(7, 33), DHAKKDKJGCE, 0f, -46f, 0f);
			}
		}
		if (DHAKKDKJGCE == 2)
		{
			if (KPHPHMODHPO == 1)
			{
				LOHDDEFHOIF[0].EGGPOIPPDPM(3, DHAKKDKJGCE, -29f, -47f, 0f);
			}
			if (KPHPHMODHPO == 2)
			{
				LOHDDEFHOIF[0].EGGPOIPPDPM(2, DHAKKDKJGCE, -29f, -54.5f, 0f);
			}
			if (KPHPHMODHPO == 3)
			{
				LOHDDEFHOIF[0].EGGPOIPPDPM(5, DHAKKDKJGCE, 29f, -47f, 0f);
			}
			if (KPHPHMODHPO == 4)
			{
				LOHDDEFHOIF[0].EGGPOIPPDPM(19, DHAKKDKJGCE, 29f, -54.5f, 0f);
			}
			if (KPHPHMODHPO == 5)
			{
				LOHDDEFHOIF[0].EGGPOIPPDPM(NAEEIFNFBBO.CFPJBJFFJFH(7, 10), DHAKKDKJGCE, -73f, 48f, 0f);
			}
			if (KPHPHMODHPO == 6)
			{
				LOHDDEFHOIF[0].EGGPOIPPDPM(8, DHAKKDKJGCE, -77f, -53f, 0f);
			}
			if (COMEDPJDBKM(24) > 0)
			{
				if (KPHPHMODHPO == 7)
				{
					LOHDDEFHOIF[0].EGGPOIPPDPM(24, DHAKKDKJGCE, 80f, 51f, 225f);
				}
			}
			else if (KPHPHMODHPO == 7)
			{
				LOHDDEFHOIF[0].EGGPOIPPDPM(9, DHAKKDKJGCE, 77f, 47f, 0f);
			}
		}
		if (DHAKKDKJGCE == 3)
		{
			if (KPHPHMODHPO == 1)
			{
				if (LIPNHOMGGHF.FAKHAFKOBPB == 70 || COMEDPJDBKM(25) == 0)
				{
					LOHDDEFHOIF[0].EGGPOIPPDPM(5, DHAKKDKJGCE, 0f, 20f, 180f);
				}
				else
				{
					LOHDDEFHOIF[0].EGGPOIPPDPM(25, DHAKKDKJGCE, 0f, 20f, 180f);
				}
			}
			if (KPHPHMODHPO == 2)
			{
				LOHDDEFHOIF[0].EGGPOIPPDPM(2, DHAKKDKJGCE, 0f, 27.5f, 180f);
			}
			if (KPHPHMODHPO == 3)
			{
				LOHDDEFHOIF[0].EGGPOIPPDPM(2, DHAKKDKJGCE, 0f, 6f, 0f);
			}
		}
		if (DHAKKDKJGCE == 4)
		{
			if (KPHPHMODHPO == 1)
			{
				LOHDDEFHOIF[0].EGGPOIPPDPM(5, DHAKKDKJGCE, 0.1f, 0.1f, 270f);
			}
			if (KPHPHMODHPO == 2)
			{
				LOHDDEFHOIF[0].EGGPOIPPDPM(2, DHAKKDKJGCE, 7.5f, 0f, 270f);
			}
			if (KPHPHMODHPO == 3)
			{
				LOHDDEFHOIF[0].EGGPOIPPDPM(2, DHAKKDKJGCE, -7.5f, 0f, 90f);
			}
			if (KPHPHMODHPO == 4)
			{
				LOHDDEFHOIF[0].EGGPOIPPDPM(1, DHAKKDKJGCE, 0f, -21f, 270f);
			}
			if (KPHPHMODHPO == 5)
			{
				if (COMEDPJDBKM(25) > 0)
				{
					LOHDDEFHOIF[0].EGGPOIPPDPM(25, DHAKKDKJGCE, 0f, 17f, 180f);
				}
				else
				{
					LOHDDEFHOIF[0].EGGPOIPPDPM(3, DHAKKDKJGCE, 0f, 17f, 180f);
				}
			}
			if (KPHPHMODHPO == 6)
			{
				LOHDDEFHOIF[0].EGGPOIPPDPM(2, DHAKKDKJGCE, 0f, 24.5f, 180f);
			}
			if (KPHPHMODHPO == 7)
			{
				LOHDDEFHOIF[0].EGGPOIPPDPM(19, DHAKKDKJGCE, 7.5f, -21f, 270f);
			}
			if (KPHPHMODHPO == 8)
			{
				LOHDDEFHOIF[0].EGGPOIPPDPM(19, DHAKKDKJGCE, -7.5f, -21f, 90f);
			}
		}
		if (DHAKKDKJGCE == 5)
		{
			if (KPHPHMODHPO == 1)
			{
				LOHDDEFHOIF[0].EGGPOIPPDPM(1, DHAKKDKJGCE, -65f, 50f, 180f);
			}
			if (KPHPHMODHPO == 2)
			{
				LOHDDEFHOIF[0].EGGPOIPPDPM(19, DHAKKDKJGCE, -69f, 57f, 180f);
			}
			if (KPHPHMODHPO == 3)
			{
				LOHDDEFHOIF[0].EGGPOIPPDPM(19, DHAKKDKJGCE, -61f, 57f, 180f);
			}
			if (KPHPHMODHPO == 4)
			{
				LOHDDEFHOIF[0].EGGPOIPPDPM(33, DHAKKDKJGCE, 77f, 50f, 270f);
			}
		}
		if (DHAKKDKJGCE == 6)
		{
			if (KPHPHMODHPO == 1)
			{
				LOHDDEFHOIF[0].EGGPOIPPDPM(11, DHAKKDKJGCE, 9f, 33f, 180f);
			}
			if (KPHPHMODHPO == 2)
			{
				LOHDDEFHOIF[0].EGGPOIPPDPM(11, DHAKKDKJGCE, 23f, 33f, 180f);
			}
			if (KPHPHMODHPO == 3)
			{
				LOHDDEFHOIF[0].EGGPOIPPDPM(11, DHAKKDKJGCE, 38f, 33f, 180f);
			}
			if (KPHPHMODHPO == 4)
			{
				LOHDDEFHOIF[0].EGGPOIPPDPM(11, DHAKKDKJGCE, 53f, 33f, 180f);
			}
			if (KPHPHMODHPO == 5)
			{
				LOHDDEFHOIF[0].EGGPOIPPDPM(10, DHAKKDKJGCE, 53f, -36f);
			}
		}
		if (DHAKKDKJGCE == 7)
		{
			if (KPHPHMODHPO == 1)
			{
				LOHDDEFHOIF[0].EGGPOIPPDPM(2, DHAKKDKJGCE, 25f, 6f, 90f);
			}
			if (KPHPHMODHPO == 2)
			{
				LOHDDEFHOIF[0].EGGPOIPPDPM(2, DHAKKDKJGCE, 25f, -6f, 90f);
			}
			if (COMEDPJDBKM(25) > 0)
			{
				if (KPHPHMODHPO == 3)
				{
					LOHDDEFHOIF[0].EGGPOIPPDPM(25, DHAKKDKJGCE, -16f, -24f, 180f);
				}
			}
			else if (KPHPHMODHPO == 3)
			{
				LOHDDEFHOIF[0].EGGPOIPPDPM(5, DHAKKDKJGCE, -16f, -24f, 180f);
			}
			if (KPHPHMODHPO == 4)
			{
				LOHDDEFHOIF[0].EGGPOIPPDPM(2, DHAKKDKJGCE, -16f, -16f, 180f);
			}
		}
		if (DHAKKDKJGCE == 8)
		{
			if (KPHPHMODHPO == 1)
			{
				LOHDDEFHOIF[0].EGGPOIPPDPM(13, DHAKKDKJGCE, 37f, -30f, 90f, 0.9f);
			}
			if (KPHPHMODHPO == 2)
			{
				LOHDDEFHOIF[0].EGGPOIPPDPM(15, DHAKKDKJGCE, -41f, -42f, -1f, 1.05f);
			}
			if (KPHPHMODHPO == 3)
			{
				LOHDDEFHOIF[0].EGGPOIPPDPM(14, DHAKKDKJGCE, -34f, -42f, 270f);
			}
			if (KPHPHMODHPO == 4)
			{
				LOHDDEFHOIF[0].EGGPOIPPDPM(14, DHAKKDKJGCE, -41f, -35f, 180f);
			}
			if (KPHPHMODHPO == 5)
			{
				LOHDDEFHOIF[0].EGGPOIPPDPM(26, DHAKKDKJGCE, -58f, -10f, 270f);
			}
			if (KPHPHMODHPO == 6)
			{
				LOHDDEFHOIF[0].EGGPOIPPDPM(14, DHAKKDKJGCE, -50.5f, -10f, 270f);
			}
			if (KPHPHMODHPO == 7)
			{
				LOHDDEFHOIF[0].EGGPOIPPDPM(15, DHAKKDKJGCE, 45f, 0f, -1f, 1.05f);
			}
			if (KPHPHMODHPO == 8)
			{
				LOHDDEFHOIF[0].EGGPOIPPDPM(14, DHAKKDKJGCE, 52f, 0f, 270f);
			}
			if (KPHPHMODHPO == 9)
			{
				LOHDDEFHOIF[0].EGGPOIPPDPM(14, DHAKKDKJGCE, 45f, 7f, 180f);
			}
			if (KPHPHMODHPO == 10)
			{
				LOHDDEFHOIF[0].EGGPOIPPDPM(14, DHAKKDKJGCE, 10f, 27f, 0f);
			}
			if (KPHPHMODHPO == 11)
			{
				LOHDDEFHOIF[0].EGGPOIPPDPM(14, DHAKKDKJGCE, 0f, 27f, 0f);
			}
			if (KPHPHMODHPO == 12)
			{
				LOHDDEFHOIF[0].EGGPOIPPDPM(14, DHAKKDKJGCE, -10f, 27f, 0f);
			}
			if (KPHPHMODHPO == 13)
			{
				LOHDDEFHOIF[0].EGGPOIPPDPM(14, DHAKKDKJGCE, -20f, 27f, 0f);
			}
			if (KPHPHMODHPO == 14)
			{
				LOHDDEFHOIF[0].EGGPOIPPDPM(16, DHAKKDKJGCE, 32f, 56f);
			}
			if (KPHPHMODHPO == 15)
			{
				LOHDDEFHOIF[0].EGGPOIPPDPM(15, DHAKKDKJGCE, 7.5f, -50f, -1f, 1.05f);
			}
			if (KPHPHMODHPO == 16)
			{
				LOHDDEFHOIF[0].EGGPOIPPDPM(14, DHAKKDKJGCE, 14.5f, -50f, 270f);
			}
			if (KPHPHMODHPO == 17)
			{
				LOHDDEFHOIF[0].EGGPOIPPDPM(14, DHAKKDKJGCE, 7.5f, -43f, 180f);
			}
		}
		if (DHAKKDKJGCE == 9 && KPHPHMODHPO == 1)
		{
			LOHDDEFHOIF[0].EGGPOIPPDPM(10, DHAKKDKJGCE, -95f, 19f);
		}
		if (DHAKKDKJGCE == 10)
		{
			if (KPHPHMODHPO == 1)
			{
				LOHDDEFHOIF[0].EGGPOIPPDPM(6, DHAKKDKJGCE, 46f, -35f, 0f);
			}
			if (KPHPHMODHPO == 2)
			{
				LOHDDEFHOIF[0].EGGPOIPPDPM(6, DHAKKDKJGCE, -88f, -35f, 0f);
			}
			if (KPHPHMODHPO == 3)
			{
				LOHDDEFHOIF[0].EGGPOIPPDPM(10, DHAKKDKJGCE, 61f, -51f, 0f);
			}
			if (KPHPHMODHPO == 4)
			{
				LOHDDEFHOIF[0].EGGPOIPPDPM(10, DHAKKDKJGCE, -54f, -51f, 0f);
			}
			if (KPHPHMODHPO == 5)
			{
				LOHDDEFHOIF[0].EGGPOIPPDPM(16, DHAKKDKJGCE, 10f, 53f);
			}
			if (KPHPHMODHPO == 6)
			{
				LOHDDEFHOIF[0].EGGPOIPPDPM(18, DHAKKDKJGCE, 205f, -48f, 0f);
			}
			if (KPHPHMODHPO == 7)
			{
				LOHDDEFHOIF[0].EGGPOIPPDPM(20, DHAKKDKJGCE, Random.Range(-200f, 200f), NAEEIFNFBBO.CFPJBJFFJFH(-20, 20), NAEEIFNFBBO.CFPJBJFFJFH(90, 270));
			}
		}
		if (DHAKKDKJGCE == 12)
		{
			if (KPHPHMODHPO == 1)
			{
				LOHDDEFHOIF[0].EGGPOIPPDPM(33, DHAKKDKJGCE, 31f, 25f, 0f);
			}
			if (KPHPHMODHPO == 2)
			{
				LOHDDEFHOIF[0].EGGPOIPPDPM(12, DHAKKDKJGCE, 31f, -25f, 0f);
			}
			if (KPHPHMODHPO == 3)
			{
				LOHDDEFHOIF[0].EGGPOIPPDPM(33, DHAKKDKJGCE, -30f, -25f, 180f);
			}
			if (KPHPHMODHPO == 4)
			{
				LOHDDEFHOIF[0].EGGPOIPPDPM(12, DHAKKDKJGCE, -30f, 25f, 180f);
			}
			if (KPHPHMODHPO == 5)
			{
				LOHDDEFHOIF[0].EGGPOIPPDPM(10, DHAKKDKJGCE, 35f, -35f);
			}
			if (KPHPHMODHPO == 6)
			{
				LOHDDEFHOIF[0].EGGPOIPPDPM(18, DHAKKDKJGCE, Random.Range(-17f, 17f), Random.Range(-17f, 17f));
			}
		}
		if (DHAKKDKJGCE == 13)
		{
			if (KPHPHMODHPO == 1)
			{
				LOHDDEFHOIF[0].EGGPOIPPDPM(12, DHAKKDKJGCE, -20f, 14f, 270f);
			}
			if (KPHPHMODHPO == 2)
			{
				LOHDDEFHOIF[0].EGGPOIPPDPM(11, DHAKKDKJGCE, 19f, -20f, 0f);
			}
		}
		if (DHAKKDKJGCE == 14)
		{
			if (KPHPHMODHPO == 1)
			{
				LOHDDEFHOIF[0].EGGPOIPPDPM(17, DHAKKDKJGCE, 0.1f, 0.1f, 270f);
			}
			if (KPHPHMODHPO == 2)
			{
				LOHDDEFHOIF[0].EGGPOIPPDPM(17, DHAKKDKJGCE, 30f, 30f);
			}
			if (KPHPHMODHPO == 3)
			{
				LOHDDEFHOIF[0].EGGPOIPPDPM(17, DHAKKDKJGCE, 30f, -30f);
			}
			if (KPHPHMODHPO == 4)
			{
				LOHDDEFHOIF[0].EGGPOIPPDPM(17, DHAKKDKJGCE, -30f, 30f);
			}
			if (KPHPHMODHPO == 5)
			{
				LOHDDEFHOIF[0].EGGPOIPPDPM(17, DHAKKDKJGCE, -30f, -30f);
			}
		}
		if (DHAKKDKJGCE == 16)
		{
			if (KPHPHMODHPO == 1)
			{
				LOHDDEFHOIF[0].EGGPOIPPDPM(8, DHAKKDKJGCE, -78f, 45f);
			}
			if (KPHPHMODHPO == 2)
			{
				LOHDDEFHOIF[0].EGGPOIPPDPM(9, DHAKKDKJGCE, 78f, 45f);
			}
			if (KPHPHMODHPO == 3)
			{
				LOHDDEFHOIF[0].EGGPOIPPDPM(7, DHAKKDKJGCE, -78f, -41f);
			}
			if (KPHPHMODHPO == 4)
			{
				LOHDDEFHOIF[0].EGGPOIPPDPM(16, DHAKKDKJGCE, 78f, -41f);
			}
			if (KPHPHMODHPO == 5)
			{
				LOHDDEFHOIF[0].EGGPOIPPDPM(18, DHAKKDKJGCE);
			}
			if (KPHPHMODHPO == 6)
			{
				LOHDDEFHOIF[0].EGGPOIPPDPM(20, DHAKKDKJGCE);
			}
		}
		if (DHAKKDKJGCE == 17)
		{
			if (KPHPHMODHPO == 1)
			{
				LOHDDEFHOIF[0].EGGPOIPPDPM(15, DHAKKDKJGCE, -38f, 32f);
			}
			if (KPHPHMODHPO == 2)
			{
				LOHDDEFHOIF[0].EGGPOIPPDPM(15, DHAKKDKJGCE, 38f, 32f);
			}
			if (KPHPHMODHPO == 3)
			{
				LOHDDEFHOIF[0].EGGPOIPPDPM(10, DHAKKDKJGCE, -69f, -69f);
			}
			if (KPHPHMODHPO == 4)
			{
				LOHDDEFHOIF[0].EGGPOIPPDPM(10, DHAKKDKJGCE, 69f, -69f);
			}
			if (KPHPHMODHPO == 5)
			{
				LOHDDEFHOIF[0].EGGPOIPPDPM(NAEEIFNFBBO.AOCKLDOMEKJ(8, 9, 16), DHAKKDKJGCE, -69f, 69f, 0f);
			}
			if (KPHPHMODHPO == 6)
			{
				LOHDDEFHOIF[0].EGGPOIPPDPM(NAEEIFNFBBO.AOCKLDOMEKJ(8, 9, 16), DHAKKDKJGCE, 69f, 69f, 0f);
			}
		}
		if (DHAKKDKJGCE == 20)
		{
			if (KPHPHMODHPO == 1)
			{
				LOHDDEFHOIF[0].EGGPOIPPDPM(2, DHAKKDKJGCE, -13f, 17f, 0f);
			}
			if (KPHPHMODHPO == 2)
			{
				LOHDDEFHOIF[0].EGGPOIPPDPM(2, DHAKKDKJGCE, 22f, 17f, 0f);
			}
			if (KPHPHMODHPO == 3)
			{
				LOHDDEFHOIF[0].EGGPOIPPDPM(2, DHAKKDKJGCE, 3f, 52f, 180f);
			}
			if (KPHPHMODHPO == 4)
			{
				LOHDDEFHOIF[0].EGGPOIPPDPM(5, DHAKKDKJGCE, -13f, 25f, 0f);
			}
			if (KPHPHMODHPO == 5)
			{
				LOHDDEFHOIF[0].EGGPOIPPDPM(5, DHAKKDKJGCE, 22f, 25f, 0f);
			}
		}
		if (DHAKKDKJGCE == 21)
		{
			if (KPHPHMODHPO == 1)
			{
				LOHDDEFHOIF[0].EGGPOIPPDPM(2, DHAKKDKJGCE, -12f, 41f, 180f);
			}
			if (KPHPHMODHPO == 2)
			{
				LOHDDEFHOIF[0].EGGPOIPPDPM(2, DHAKKDKJGCE, 12f, 41f, 180f);
			}
			if (KPHPHMODHPO == 3)
			{
				LOHDDEFHOIF[0].EGGPOIPPDPM(2, DHAKKDKJGCE, -25f, 41f, 180f);
			}
			if (KPHPHMODHPO == 4)
			{
				LOHDDEFHOIF[0].EGGPOIPPDPM(2, DHAKKDKJGCE, 25f, 41f, 180f);
			}
			if (KPHPHMODHPO == 5)
			{
				LOHDDEFHOIF[0].EGGPOIPPDPM(19, DHAKKDKJGCE, -48f, -48f, 0f);
			}
			if (KPHPHMODHPO == 6)
			{
				LOHDDEFHOIF[0].EGGPOIPPDPM(19, DHAKKDKJGCE, 48f, -48f, 0f);
			}
			if (KPHPHMODHPO == 7)
			{
				LOHDDEFHOIF[0].EGGPOIPPDPM(19, DHAKKDKJGCE, -40f, -48f, 0f);
			}
			if (KPHPHMODHPO == 8)
			{
				LOHDDEFHOIF[0].EGGPOIPPDPM(19, DHAKKDKJGCE, 40f, -48f, 0f);
			}
			if (KPHPHMODHPO == 9)
			{
				LOHDDEFHOIF[0].EGGPOIPPDPM(19, DHAKKDKJGCE, -32f, -48f, 0f);
			}
			if (KPHPHMODHPO == 10)
			{
				LOHDDEFHOIF[0].EGGPOIPPDPM(19, DHAKKDKJGCE, 32f, -48f, 0f);
			}
			if (KPHPHMODHPO == 11)
			{
				LOHDDEFHOIF[0].EGGPOIPPDPM(19, DHAKKDKJGCE, -24f, -48f, 0f);
			}
			if (KPHPHMODHPO == 12)
			{
				LOHDDEFHOIF[0].EGGPOIPPDPM(19, DHAKKDKJGCE, 24f, -48f, 0f);
			}
			if (KPHPHMODHPO == 13)
			{
				LOHDDEFHOIF[0].EGGPOIPPDPM(19, DHAKKDKJGCE, -16f, -48f, 0f);
			}
			if (KPHPHMODHPO == 14)
			{
				LOHDDEFHOIF[0].EGGPOIPPDPM(19, DHAKKDKJGCE, 16f, -48f, 0f);
			}
		}
		if (DHAKKDKJGCE == 22)
		{
			if (KPHPHMODHPO == 1)
			{
				LOHDDEFHOIF[0].EGGPOIPPDPM(6, DHAKKDKJGCE, 99f, -64f, -60f);
			}
			if (KPHPHMODHPO == 2)
			{
				LOHDDEFHOIF[0].EGGPOIPPDPM(6, DHAKKDKJGCE, 61f, -130f, -60f);
			}
			if (KPHPHMODHPO == 3)
			{
				LOHDDEFHOIF[0].EGGPOIPPDPM(10, DHAKKDKJGCE, 37f, -37f, 0f);
			}
			if (KPHPHMODHPO == 4)
			{
				LOHDDEFHOIF[0].EGGPOIPPDPM(10, DHAKKDKJGCE, -48f, 60f, 0f);
			}
			if (KPHPHMODHPO == 5)
			{
				LOHDDEFHOIF[0].EGGPOIPPDPM(16, DHAKKDKJGCE, 175f, 50f);
			}
			if (KPHPHMODHPO == 6)
			{
				LOHDDEFHOIF[0].EGGPOIPPDPM(18, DHAKKDKJGCE, 256f, -45f, 0f);
			}
			if (KPHPHMODHPO == 7)
			{
				LOHDDEFHOIF[0].EGGPOIPPDPM(20, DHAKKDKJGCE);
			}
			if (KPHPHMODHPO == 8)
			{
				LOHDDEFHOIF[0].EGGPOIPPDPM(21, DHAKKDKJGCE);
			}
			if (KPHPHMODHPO == 9)
			{
				LOHDDEFHOIF[0].EGGPOIPPDPM(35, DHAKKDKJGCE);
			}
			if (KPHPHMODHPO == 10)
			{
				LOHDDEFHOIF[0].EGGPOIPPDPM(23, DHAKKDKJGCE);
			}
			if (KPHPHMODHPO == 11)
			{
				LOHDDEFHOIF[0].EGGPOIPPDPM(36, DHAKKDKJGCE);
			}
		}
		if (DHAKKDKJGCE == 24)
		{
			if (KPHPHMODHPO == 1)
			{
				LOHDDEFHOIF[0].EGGPOIPPDPM(22, DHAKKDKJGCE);
			}
			if (KPHPHMODHPO == 2)
			{
				LOHDDEFHOIF[0].EGGPOIPPDPM(34, DHAKKDKJGCE);
			}
			if (KPHPHMODHPO == 3)
			{
				LOHDDEFHOIF[0].EGGPOIPPDPM(20, DHAKKDKJGCE);
			}
			if (KPHPHMODHPO == 4)
			{
				LOHDDEFHOIF[0].EGGPOIPPDPM(21, DHAKKDKJGCE);
			}
		}
		if (DHAKKDKJGCE == 25)
		{
			if (KPHPHMODHPO == 1)
			{
				LOHDDEFHOIF[0].EGGPOIPPDPM(12, DHAKKDKJGCE, 8f, 32.5f, 270f);
			}
			if (KPHPHMODHPO == 2)
			{
				LOHDDEFHOIF[0].EGGPOIPPDPM(11, DHAKKDKJGCE, -5f, 40f, 180f);
			}
			if (KPHPHMODHPO == 3)
			{
				LOHDDEFHOIF[0].EGGPOIPPDPM(25, DHAKKDKJGCE, -13.5f, -34.5f, 180f);
			}
			if (KPHPHMODHPO == 4)
			{
				LOHDDEFHOIF[0].EGGPOIPPDPM(2, DHAKKDKJGCE, -13.5f, -26f, 180f);
			}
		}
		if (DHAKKDKJGCE == 27)
		{
			if (KPHPHMODHPO == 1)
			{
				LOHDDEFHOIF[0].EGGPOIPPDPM(3, DHAKKDKJGCE, 10f, 96f, 215f);
			}
			if (KPHPHMODHPO == 2)
			{
				LOHDDEFHOIF[0].EGGPOIPPDPM(2, DHAKKDKJGCE, 15f, 102f, 215f);
			}
			if (KPHPHMODHPO == 3)
			{
				LOHDDEFHOIF[0].EGGPOIPPDPM(29, DHAKKDKJGCE, -10f, 100f, 160f);
			}
			if (KPHPHMODHPO == 4)
			{
				LOHDDEFHOIF[0].EGGPOIPPDPM(30, DHAKKDKJGCE, -25f, 94.5f, 160f);
			}
			if (KPHPHMODHPO == 5)
			{
				LOHDDEFHOIF[0].EGGPOIPPDPM(26, DHAKKDKJGCE, -72f, 51f, 270f);
			}
			if (KPHPHMODHPO == 6)
			{
				LOHDDEFHOIF[0].EGGPOIPPDPM(14, DHAKKDKJGCE, -64.5f, 51f, 270f);
			}
			if (KPHPHMODHPO == 7)
			{
				LOHDDEFHOIF[0].EGGPOIPPDPM(26, DHAKKDKJGCE, 72f, 51f, 90f);
			}
			if (KPHPHMODHPO == 8)
			{
				LOHDDEFHOIF[0].EGGPOIPPDPM(14, DHAKKDKJGCE, 64.5f, 51f, 90f);
			}
		}
		if (DHAKKDKJGCE == 49)
		{
			if (KPHPHMODHPO == 1)
			{
				LOHDDEFHOIF[0].EGGPOIPPDPM(23, DHAKKDKJGCE);
			}
			if (KPHPHMODHPO == 2)
			{
				LOHDDEFHOIF[0].EGGPOIPPDPM(22, DHAKKDKJGCE);
			}
			if (KPHPHMODHPO == 3)
			{
				LOHDDEFHOIF[0].EGGPOIPPDPM(20, DHAKKDKJGCE);
			}
			if (KPHPHMODHPO == 4)
			{
				LOHDDEFHOIF[0].EGGPOIPPDPM(21, DHAKKDKJGCE);
			}
		}
		if (DHAKKDKJGCE == 55)
		{
			if (KPHPHMODHPO == 1)
			{
				LOHDDEFHOIF[0].EGGPOIPPDPM(12, DHAKKDKJGCE, 15f, -30f, 90f);
			}
			if (KPHPHMODHPO == 2)
			{
				LOHDDEFHOIF[0].EGGPOIPPDPM(11, DHAKKDKJGCE, -15f, 18f, 90f);
			}
			if (KPHPHMODHPO == 3)
			{
				LOHDDEFHOIF[0].EGGPOIPPDPM(29, DHAKKDKJGCE, -15.5f, -21.5f, 90f);
			}
			if (KPHPHMODHPO == 4)
			{
				LOHDDEFHOIF[0].EGGPOIPPDPM(25, DHAKKDKJGCE, 14.5f, 29f, 90f);
			}
			if (KPHPHMODHPO == 5)
			{
				LOHDDEFHOIF[0].EGGPOIPPDPM(2, DHAKKDKJGCE, 6.5f, 29f, 90f);
			}
		}
		if (COMEDPJDBKM(LOHDDEFHOIF[0].type) == 0 || LOHDDEFHOIF[0].type > JECOJHEMKFP)
		{
			LOHDDEFHOIF[0].type = 0;
		}
		if (MBIOIEAIDLD != 0 && LOHDDEFHOIF[0].type != 0)
		{
			if (MBIOIEAIDLD > 0)
			{
				num = NIIIJBJFHMN();
				LOHDDEFHOIF[num].EGGPOIPPDPM(LOHDDEFHOIF[0].type, LOHDDEFHOIF[0].location, LOHDDEFHOIF[0].x, LOHDDEFHOIF[0].z, LOHDDEFHOIF[0].angle);
			}
			else
			{
				num = DFLLBNMHHIH(LOHDDEFHOIF[0].type);
				if (LOHDDEFHOIF[0].scale != 1f)
				{
					OMOGPIJGMKO[num].JNLAJNFCDHA = LOHDDEFHOIF[0].scale;
					OMOGPIJGMKO[num].KMOINLEIEFP(LOHDDEFHOIF[0].type);
					OMOGPIJGMKO[num].PCNHIIPBNEK.transform.localScale = new Vector3(OMOGPIJGMKO[num].JNLAJNFCDHA, OMOGPIJGMKO[num].JNLAJNFCDHA, OMOGPIJGMKO[num].JNLAJNFCDHA);
				}
				OMOGPIJGMKO[num].IBPHHBIPICL(LOHDDEFHOIF[0].x, World.ground, LOHDDEFHOIF[0].z, LOHDDEFHOIF[0].angle);
			}
		}
		if (MBIOIEAIDLD == 0 && LOHDDEFHOIF[0].type != 0)
		{
			num = KPHPHMODHPO;
		}
		return num;
	}

	public static int GBLDMIAPNEP(float MMBJPONJJGM, float EJOKLBHLEEJ, float FNFJENPGCHM)
	{
		int result = 0;
		for (int i = 1; i <= HOEGNFNHMOA; i++)
		{
			if (OMOGPIJGMKO[i].LOBDMDPMFLK > 0 && OMOGPIJGMKO[i].GBLDMIAPNEP(MMBJPONJJGM, EJOKLBHLEEJ, FNFJENPGCHM) > 0)
			{
				result = i;
				break;
			}
		}
		return result;
	}

	public static int DFLLBNMHHIH(int CHMHJJNEMKB, int CDBLEDLMLEF = 0)
	{
		int num = 0;
		if (COMEDPJDBKM(CHMHJJNEMKB) > 0)
		{
			num = IIACAIINEKD(0, CHMHJJNEMKB);
			if (num == 0 && HOEGNFNHMOA < KLDJKHPCDHM)
			{
				GGKBLABCJFN[] array = new GGKBLABCJFN[OMOGPIJGMKO.Length + 1];
				for (int i = 0; i <= HOEGNFNHMOA; i++)
				{
					array[i] = OMOGPIJGMKO[i];
				}
				OMOGPIJGMKO = array;
				HOEGNFNHMOA++;
				num = HOEGNFNHMOA;
				OMOGPIJGMKO[num] = new GGKBLABCJFN();
				OMOGPIJGMKO[num].ICGNAJFLAHL(num, CDBLEDLMLEF, CHMHJJNEMKB);
			}
		}
		return num;
	}

	public static int KDFFKEFCJEM(int PLFGKLGCOMD, int IHIIJLFCDPM = 0)
	{
		int num = PLFGKLGCOMD;
		int num2 = 0;
		do
		{
			num2 = 0;
			for (int i = 1; i <= HOEGNFNHMOA; i++)
			{
				if (num != i && OMOGPIJGMKO[i].LOBDMDPMFLK > 0 && OMOGPIJGMKO[i].PJBDPHENJAD == num && (OMOGPIJGMKO[i].GMFOALGKLJK != 6 || IHIIJLFCDPM == 0))
				{
					num = i;
					num2 = 1;
				}
			}
		}
		while (num2 > 0);
		return num;
	}

	public static string MKMNNLLMLAJ(int BPJFLJPKKJK, string DOEEMNKCGCA = "")
	{
		string result = "Thing";
		if (BPJFLJPKKJK > 0)
		{
			GGKBLABCJFN gGKBLABCJFN = new GGKBLABCJFN();
			gGKBLABCJFN.KMOINLEIEFP(BPJFLJPKKJK);
			result = gGKBLABCJFN.MKMNNLLMLAJ(DOEEMNKCGCA);
		}
		return result;
	}

	public static void DFJPIIBOEME(int DHAKKDKJGCE, int CDFLOIFGILH = 0)
	{
		if (CDFLOIFGILH != 0)
		{
			for (int i = 1; i < LOHDDEFHOIF.Length; i++)
			{
				LOHDDEFHOIF[i].DINAKNAEJGB();
			}
			return;
		}
		for (int j = 1; j < LOHDDEFHOIF.Length; j++)
		{
			if (LOHDDEFHOIF[j].origin != DHAKKDKJGCE)
			{
				continue;
			}
			LOHDDEFHOIF[j].location = 0;
			LOHDDEFHOIF[j].holder = 0;
			for (int k = 1; k <= Characters.no_chars; k++)
			{
				if (Characters.c[k].platform == j)
				{
					Characters.c[k].platform = 0;
				}
			}
		}
		int num = 0;
		do
		{
			num++;
			FACCLLDILBH = PKIDFEPEMIC(DHAKKDKJGCE, num, 1);
		}
		while (FACCLLDILBH != 0);
	}

	public static Color EGJMHPEKPBO(int BPJFLJPKKJK = 0)
	{
		float num = 1f;
		float num2 = 1f;
		float num3 = 1f;
		if (BPJFLJPKKJK == 21 || BPJFLJPKKJK == 22 || BPJFLJPKKJK == 23 || BPJFLJPKKJK == 34 || BPJFLJPKKJK == 35)
		{
			num = (float)NAEEIFNFBBO.PMEEFNOLAGF(2, 9) * 0.1f;
			num2 = (float)NAEEIFNFBBO.PMEEFNOLAGF(2, 9) * 0.1f;
			num3 = (float)NAEEIFNFBBO.PMEEFNOLAGF(2, 9) * 0.1f;
			int num4 = NAEEIFNFBBO.PMEEFNOLAGF(-1, 5);
			if (num4 < 0)
			{
				num = (float)NAEEIFNFBBO.PMEEFNOLAGF(2, 7) * 0.1f;
				num2 = num;
				num3 = num;
			}
			if (num4 == 0)
			{
				num = (float)NAEEIFNFBBO.PMEEFNOLAGF(7, 10) * 0.1f;
				num2 = num;
				num3 = num;
			}
			if (num4 == 1)
			{
				num = Random.Range(0.5f, 0.8f);
				num2 = num * Random.Range(0.5f, 0.95f);
				num3 = num2 * Random.Range(0.9f, 1.1f);
			}
			if (num4 == 2)
			{
				num2 = Random.Range(0.5f, 0.8f);
				num = num2 * Random.Range(0.5f, 0.95f);
				num3 = num2 * Random.Range(0.5f, 0.95f);
			}
			if (num4 == 3)
			{
				num3 = Random.Range(0.5f, 0.8f);
				num2 = num3 * Random.Range(0.5f, 0.95f);
				num = num2 * Random.Range(0.9f, 1.1f);
			}
			if (num4 == 4)
			{
				num = Random.Range(0.6f, 0.9f);
				num3 = Random.Range(0.6f, 0.9f);
				num2 = (num + num3) / 2f * Random.Range(0.6f, 0.9f);
			}
			if (num4 == 5)
			{
				num = Random.Range(0.75f, 0.95f);
				num2 = num * Random.Range(0.6f, 0.95f);
				num3 = num2 * Random.Range(0.4f, 0.75f);
			}
			if (BPJFLJPKKJK == 23 && NAEEIFNFBBO.PMEEFNOLAGF(0, 1) == 0)
			{
				num = 1f;
				num2 = 1f;
				num3 = 1f;
			}
		}
		return new Color(num, num2, num3);
	}

	public static int IIACAIINEKD(int APCLJHNGGFM, int CHMHJJNEMKB)
	{
		if (APCLJHNGGFM == 0)
		{
			for (int i = 1; i <= HOEGNFNHMOA; i++)
			{
				if (OMOGPIJGMKO[i].LOBDMDPMFLK == 0)
				{
					Debug.Log("Found inactive slot at " + i);
					APCLJHNGGFM = i;
					break;
				}
			}
		}
		if (APCLJHNGGFM > 0)
		{
			Debug.Log("Reloading item at slot" + APCLJHNGGFM);
			OMOGPIJGMKO[APCLJHNGGFM] = new GGKBLABCJFN();
			OMOGPIJGMKO[APCLJHNGGFM].ICGNAJFLAHL(APCLJHNGGFM, 0, CHMHJJNEMKB);
		}
		return APCLJHNGGFM;
	}

	public static void AKELNADFCNN()
	{
		Debug.Log("Loading items for scene with selection=" + OOKPLJBLDBG);
		HOEGNFNHMOA = 0;
		OMOGPIJGMKO = new GGKBLABCJFN[HOEGNFNHMOA + 1];
		OMOGPIJGMKO[0] = new GGKBLABCJFN();
		int hOEGNFNHMOA = HOEGNFNHMOA;
		int num = 0;
		int num2 = 0;
		int num3 = 0;
		if (CCFGHKNBOEL > KLDJKHPCDHM)
		{
			CCFGHKNBOEL = KLDJKHPCDHM;
		}
		if (LIPNHOMGGHF.FAKHAFKOBPB == 50 && OOKPLJBLDBG > 0 && CCFGHKNBOEL > 0)
		{
			FACCLLDILBH = DFLLBNMHHIH(OOKPLJBLDBG);
		}
		while ((LIPNHOMGGHF.FAKHAFKOBPB == 50 && HOEGNFNHMOA < CCFGHKNBOEL && HOEGNFNHMOA < KLDJKHPCDHM) || (LIPNHOMGGHF.FAKHAFKOBPB != 50 && num == 0))
		{
			hOEGNFNHMOA = HOEGNFNHMOA;
			num2 = NAEEIFNFBBO.PMEEFNOLAGF(0, 1);
			if (num2 > 1)
			{
				num2 = 0;
			}
			if (OOKPLJBLDBG == 0 && ((World.arenaShape > 0 && LGPEMCGEEPN < 0) || World.arenaShape <= 0))
			{
				num2 = 1;
			}
			if (num2 > 0 || LIPNHOMGGHF.FAKHAFKOBPB != 50)
			{
				num3++;
				EIODCAKJFKO(num3);
				if (HOEGNFNHMOA == hOEGNFNHMOA)
				{
					num = 1;
				}
			}
			if (LIPNHOMGGHF.FAKHAFKOBPB == 50 && HOEGNFNHMOA == hOEGNFNHMOA)
			{
				FACCLLDILBH = DFLLBNMHHIH(OOKPLJBLDBG);
			}
		}
		if (World.ringShape > 0)
		{
			for (KJELLNJFNGO = 1; KJELLNJFNGO <= HOEGNFNHMOA; KJELLNJFNGO++)
			{
				if (GIMNNPMAKNJ.MDLFHNCMFDO(OMOGPIJGMKO[KJELLNJFNGO].NJDGEELLAKG, OMOGPIJGMKO[KJELLNJFNGO].BMFDFFLPBOJ, -5f) > 0 && OMOGPIJGMKO[KJELLNJFNGO].FNNBCDPJBIO < World.ringGround && OMOGPIJGMKO[KJELLNJFNGO].GOCLLOCALEO == 0)
				{
					OMOGPIJGMKO[KJELLNJFNGO].EKOHAKPAOGN = World.ringGround;
					OMOGPIJGMKO[KJELLNJFNGO].FNNBCDPJBIO = OMOGPIJGMKO[KJELLNJFNGO].EKOHAKPAOGN;
				}
			}
		}
		if (LIPNHOMGGHF.FAKHAFKOBPB == 50 && HOEGNFNHMOA > 1 && World.location != 4)
		{
			for (KJELLNJFNGO = 1; KJELLNJFNGO <= HOEGNFNHMOA; KJELLNJFNGO++)
			{
				OMOGPIJGMKO[KJELLNJFNGO].JNCIPDCHJEO();
			}
		}
	}

	public static int EIODCAKJFKO(int KPHPHMODHPO)
	{
		if (World.location <= 1)
		{
			FACCLLDILBH = PKIDFEPEMIC(1, KPHPHMODHPO, -1);
			if (FACCLLDILBH > 0 && KPHPHMODHPO == 6)
			{
				OMOGPIJGMKO[FACCLLDILBH].LOBDMDPMFLK = -NAEEIFNFBBO.PMEEFNOLAGF(1, 4);
				OMOGPIJGMKO[FACCLLDILBH].EJPKJOFMIAI = 6 - OMOGPIJGMKO[FACCLLDILBH].LOBDMDPMFLK;
			}
		}
		else
		{
			FACCLLDILBH = PKIDFEPEMIC(World.location, KPHPHMODHPO, -1);
		}
		return FACCLLDILBH;
	}

	public static void OBNLOCICEEO()
	{
		HOEGNFNHMOA = 0;
		OMOGPIJGMKO = new GGKBLABCJFN[HOEGNFNHMOA + 1];
		OMOGPIJGMKO[0] = new GGKBLABCJFN();
		for (KJELLNJFNGO = 1; KJELLNJFNGO < LOHDDEFHOIF.Length; KJELLNJFNGO++)
		{
			if (LOHDDEFHOIF[KJELLNJFNGO].holder > 0 && LOHDDEFHOIF[KJELLNJFNGO].holder == Characters.star)
			{
				LOHDDEFHOIF[KJELLNJFNGO].location = Characters.c[LOHDDEFHOIF[KJELLNJFNGO].holder].location;
			}
			if (LOHDDEFHOIF[KJELLNJFNGO].location == World.location && COMEDPJDBKM(LOHDDEFHOIF[KJELLNJFNGO].type) > 0)
			{
				DFLLBNMHHIH(0, KJELLNJFNGO);
			}
		}
		for (KJELLNJFNGO = 1; KJELLNJFNGO <= HOEGNFNHMOA; KJELLNJFNGO++)
		{
			for (int i = 1; i <= HOEGNFNHMOA; i++)
			{
				if (KJELLNJFNGO != i && LOHDDEFHOIF[OMOGPIJGMKO[KJELLNJFNGO].LDMGKMEGLIN].stacked == OMOGPIJGMKO[i].LDMGKMEGLIN)
				{
					Debug.Log("Stacking " + OMOGPIJGMKO[KJELLNJFNGO].CMECDGMCMLC + " on " + OMOGPIJGMKO[i].CMECDGMCMLC);
					OMOGPIJGMKO[KJELLNJFNGO].PJBDPHENJAD = i;
					OMOGPIJGMKO[KJELLNJFNGO].NJDGEELLAKG = OMOGPIJGMKO[i].NJDGEELLAKG;
					OMOGPIJGMKO[KJELLNJFNGO].BMFDFFLPBOJ = OMOGPIJGMKO[i].BMFDFFLPBOJ;
					OMOGPIJGMKO[KJELLNJFNGO].FNNBCDPJBIO = OMOGPIJGMKO[i].FNNBCDPJBIO + OMOGPIJGMKO[i].NALEIJHPOHN;
				}
			}
			if (LOHDDEFHOIF[OMOGPIJGMKO[KJELLNJFNGO].LDMGKMEGLIN].stacked > 0 && OMOGPIJGMKO[KJELLNJFNGO].PJBDPHENJAD == 0)
			{
				Debug.Log(OMOGPIJGMKO[KJELLNJFNGO].CMECDGMCMLC + " failed to honour stacked=" + LOHDDEFHOIF[OMOGPIJGMKO[KJELLNJFNGO].LDMGKMEGLIN].stacked);
				LOHDDEFHOIF[OMOGPIJGMKO[KJELLNJFNGO].LDMGKMEGLIN].stacked = 0;
			}
		}
	}

	public static int KFKFKMMEFFG(int DHAKKDKJGCE)
	{
		int num = 0;
		for (int i = 1; i <= 20; i++)
		{
			if (PKIDFEPEMIC(DHAKKDKJGCE, i) > 0)
			{
				num++;
			}
		}
		return num;
	}

	public static void MKFMMIPFKKC()
	{
		for (KJELLNJFNGO = 1; KJELLNJFNGO <= HOEGNFNHMOA; KJELLNJFNGO++)
		{
			if (OMOGPIJGMKO[KJELLNJFNGO].LOBDMDPMFLK > 0 && (OMOGPIJGMKO[KJELLNJFNGO].EGOKCIDJLMM != null || OMOGPIJGMKO[KJELLNJFNGO].FBEMAEDLBLN != null))
			{
				OMOGPIJGMKO[KJELLNJFNGO].MKFMMIPFKKC();
			}
		}
	}

	public static int PCIDCMIAEMG(int PLFGKLGCOMD)
	{
		int result = 0;
		for (int i = 1; i <= HOEGNFNHMOA; i++)
		{
			if (OMOGPIJGMKO[i].PJBDPHENJAD == PLFGKLGCOMD)
			{
				result = i;
			}
		}
		return result;
	}

	public static int GCGECNOGEJP(int EOACDBFKAJN)
	{
		int result = 0;
		if (EOACDBFKAJN == 18 || EOACDBFKAJN == 20 || EOACDBFKAJN == 21)
		{
			result = 2;
		}
		if (EOACDBFKAJN == 22 || EOACDBFKAJN == 23 || EOACDBFKAJN == 34 || EOACDBFKAJN == 35 || EOACDBFKAJN == 36)
		{
			result = 4;
		}
		return result;
	}
}

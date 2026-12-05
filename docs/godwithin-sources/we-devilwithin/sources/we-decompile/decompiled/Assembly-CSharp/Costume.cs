using System;
using UnityEngine;

[Serializable]
public class Costume
{
	public int id;

	public int charID;

	public int limb;

	public int[] texture = new int[34];

	public float[] r = new float[34];

	public float[] g = new float[34];

	public float[] b = new float[34];

	public int[] flesh = new int[34];

	public int[] shape = new int[34];

	public int FIPINFFHDDO()
	{
		int num = shape[18];
		for (int i = 1; i <= 2; i++)
		{
			int num2 = shape[28];
			if (i == 2)
			{
				num2 = shape[31];
			}
			if (num2 == 11 || num2 == 12)
			{
				num = 0;
			}
			if ((num2 < 3 || num2 > 6) && (num2 < 11 || num2 > 28 || num2 == 15))
			{
				switch (num2)
				{
				case 31:
				case 36:
				case 37:
				case 38:
				case 39:
				case 40:
				case 41:
				case 42:
				case 43:
				case 44:
					break;
				default:
					continue;
				}
			}
			if (num >= 5)
			{
				num = 0;
			}
		}
		return num;
	}

	public void PNNCNPKGGGD(int FEJFPPLPOCF, int BKKMDOCMGBL)
	{
		id = BKKMDOCMGBL;
		charID = FEJFPPLPOCF;
		for (limb = 1; limb <= PFKAPGFJKHH.EFEBBMDJMEE; limb++)
		{
			texture[limb] = 0;
			shape[limb] = 0;
			flesh[limb] = 0;
			if ((limb <= 12 && limb != 10) || limb == 17)
			{
				texture[limb] = 1;
			}
			r[limb] = 1f;
			g[limb] = 1f;
			b[limb] = 1f;
		}
		flesh[10] = 1;
		flesh[13] = 1;
		flesh[16] = 1;
		shape[4] = 100;
		texture[3] = NAEEIFNFBBO.PMEEFNOLAGF(1, 3);
	}

	public float IDBKANAFCCH(int IKBHGAKKJMM)
	{
		float result = 0f;
		int num = texture[IKBHGAKKJMM];
		if (IKBHGAKKJMM == 1)
		{
			if (num == 2 || num == 5 || num == 11 || num == 30 || num == 31 || num == 32)
			{
				result = 0.5f;
			}
			if (num == 40)
			{
				result = 0.6f;
			}
		}
		if (IKBHGAKKJMM == 2)
		{
			if (num == 2 || num == 5 || num == 8 || num == 31)
			{
				result = 0.5f;
			}
			if (num == 52 || num == 53)
			{
				result = 0.6f;
			}
		}
		if (IKBHGAKKJMM == 8 || IKBHGAKKJMM == 11)
		{
			if (num == 2 || num == 9 || num == 13 || num == 20 || num == 21)
			{
				result = 0.5f;
			}
			if (num == 22)
			{
				result = 0.6f;
			}
		}
		if (IKBHGAKKJMM == 10 || IKBHGAKKJMM == 13)
		{
			if (num == 2 || num == 4)
			{
				result = 0.5f;
			}
			if (num == 12)
			{
				result = 0.6f;
			}
		}
		if (IKBHGAKKJMM == 14 || IKBHGAKKJMM == 15)
		{
			if (num > 0)
			{
				result = 0.5f;
			}
			if (num == 28)
			{
				result = 0.6f;
			}
		}
		if (IKBHGAKKJMM == 16 && num == 7)
		{
			result = 0.6f;
		}
		if (IKBHGAKKJMM == 21 || IKBHGAKKJMM == 22)
		{
			result = 0.5f;
			if (num == 42 || num == 43)
			{
				result = 0.6f;
			}
		}
		if (IKBHGAKKJMM == 23 || IKBHGAKKJMM == 24)
		{
			if (num == 7 || num == 8 || num == 24 || (num >= 26 && num <= 29) || num == 39 || num == 40 || num == 70 || (num >= 72 && num <= 74) || num == 78 || num == 79)
			{
				result = 0.5f;
			}
			if (num == 75 || num == 76 || num == 77)
			{
				result = 0.6f;
			}
		}
		if (IKBHGAKKJMM == 25 || IKBHGAKKJMM == 26)
		{
			if (num == 17 || num == 18 || num == 31)
			{
				result = 0.5f;
			}
			if (num == 48)
			{
				result = 0.6f;
			}
			if (num >= -8 && num <= -1)
			{
				result = 0.5f;
			}
		}
		if (IKBHGAKKJMM == 29 || IKBHGAKKJMM == 32)
		{
			if ((num >= 1 && num <= 4) || num == 12)
			{
				result = 0.5f;
			}
			if (num == 22 || num == 23)
			{
				result = 0.6f;
			}
		}
		if (IKBHGAKKJMM == 30 || IKBHGAKKJMM == 33)
		{
			if ((num >= 1 && num <= 2) || (num >= 9 && num <= 12) || (num == 15 && num <= 15))
			{
				result = 0.5f;
			}
			if (num == 18)
			{
				result = 0.6f;
			}
		}
		return result;
	}

	public float EMDGBOJGEJI(Costume KJIMNBBGGKC)
	{
		float num = 0f;
		float num2 = 0f;
		for (limb = 1; limb <= PFKAPGFJKHH.EFEBBMDJMEE; limb++)
		{
			if ((limb == 2 && Characters.c[charID].gender == Characters.c[KJIMNBBGGKC.charID].gender) || limb == 1 || limb == 8 || limb == 11)
			{
				num2 += 1f;
				if (flesh[limb] != KJIMNBBGGKC.flesh[limb])
				{
					num += 1f;
				}
			}
			if (limb != 3 && limb != 4 && limb != 5 && limb != 6 && limb != 7 && limb != 9 && limb != 11 && limb != 17 && limb != 18 && limb != 19 && limb != 20 && limb != 28 && limb != 31)
			{
				num2 += 1f;
				if (texture[limb] != KJIMNBBGGKC.texture[limb])
				{
					num += 1f;
				}
			}
			if (limb == 1 || limb == 2 || limb == 9 || limb == 12 || limb == 28 || limb == 31)
			{
				num2 += 1f;
				if (shape[limb] != KJIMNBBGGKC.shape[limb])
				{
					num += 1f;
				}
			}
		}
		return 100f - num / num2 * 100f;
	}

	public void FDNLLCIIDME()
	{
		if (texture[2] == 20)
		{
			texture[2] = 55;
		}
		for (int i = 23; i <= 24; i++)
		{
			if (texture[i] == 63)
			{
				texture[i] = 71;
			}
			if (texture[i] == 70)
			{
				texture[i] = 74;
			}
			if (texture[i] >= 66 && texture[i] <= 69)
			{
				texture[i]++;
			}
		}
	}

	public int FOEINCEMPDF()
	{
		int num = shape[17];
		for (int i = 1; i <= 2; i++)
		{
			int num2 = shape[28];
			if (i == 2)
			{
				num2 = shape[31];
			}
			if ((num2 >= 3 && num2 <= 5) || (num2 >= 13 && num2 <= 23) || num2 == 27 || (num2 >= 36 && num2 <= 39) || (num2 >= 41 && num2 <= 44) || (num2 >= 57 && num2 <= 63) || num2 == 66)
			{
				if ((shape[17] >= 3 && shape[17] <= 12) || shape[17] == -4 || (shape[17] >= 17 && shape[17] <= 19))
				{
					num = 1;
				}
				if (shape[17] == 9)
				{
					num = 2;
				}
				if (((num2 >= 3 && num2 <= 5) || num2 == 14 || num2 == 26 || num2 == 27 || num2 == 40 || num2 == 41 || num2 == 62) && shape[17] >= -3 && shape[17] <= -1)
				{
					num = 2;
				}
				if (num2 == 5 && (num == 2 || shape[17] == 16))
				{
					num = 1;
				}
				if (num == -3)
				{
					num = -2;
				}
				if (shape[17] == 13 || shape[17] == 14)
				{
					num = 0;
				}
			}
			switch (num2)
			{
			default:
				if (num2 != 64 && num2 != 67)
				{
					continue;
				}
				break;
			case 6:
			case 11:
			case 12:
			case 24:
			case 28:
			case 31:
			case 40:
			case 46:
			case 60:
			case 61:
			case 62:
				break;
			}
			num = 0;
		}
		return num;
	}

	public int BDEFODLPNMB()
	{
		int num = 0;
		if (flesh[8] == 3 || flesh[11] == 3)
		{
			num++;
		}
		if (flesh[8] == 4 || flesh[11] == 4)
		{
			num++;
		}
		if (flesh[8] == 11 || flesh[11] == 11)
		{
			num++;
		}
		if (flesh[8] == 12 || flesh[11] == 12)
		{
			num++;
		}
		if (flesh[2] == 6 || flesh[2] == 9 || flesh[2] == 12 || (flesh[2] >= 19 && flesh[2] <= 21))
		{
			num++;
		}
		if (flesh[1] == 16 || flesh[1] == 17)
		{
			num++;
		}
		return num;
	}

	public int DOMMLLHKCFO()
	{
		int result = 0;
		int num = texture[3];
		if ((num >= -21 && num <= -15) || (num >= 51 && num <= 60) || (num >= 76 && num <= 78) || num == 82)
		{
			result = 1;
		}
		if (num == -31 || (num >= -25 && num <= -22) || (num >= 61 && num <= 71))
		{
			result = 2;
		}
		return result;
	}

	public void PNOMFBOCAFF()
	{
		Character character = Characters.c[charID];
		if (character.KKONGLJPBAG() < 16 || character.gender > 0)
		{
			if (shape[17] == 1 || shape[17] == 2)
			{
				shape[17] = 0;
			}
			if (texture[19] == 1 || texture[19] == 2 || texture[19] == 8 || texture[19] == 17)
			{
				texture[19] = 0;
			}
			texture[20] = 0;
		}
		if (character.KKONGLJPBAG() < 16 || character.gender > 0)
		{
			texture[20] = 0;
		}
		if (shape[3] == 14 && (texture[20] < 1 || texture[20] > 3))
		{
			shape[3] = 4;
		}
		if (character.gender > 0)
		{
			if (JOBBMFONMFA(2) >= 2)
			{
				flesh[2] = -1;
			}
			if ((flesh[2] >= 7 && flesh[2] <= 14) || flesh[2] == 16)
			{
				flesh[2] = -5;
			}
			if (flesh[2] == 17)
			{
				flesh[2] = -12;
			}
			if (flesh[2] == 18)
			{
				flesh[2] = -13;
			}
			if (texture[2] >= 1 && texture[2] <= 3)
			{
				texture[2] += 6;
			}
			if (texture[2] >= 4 && texture[2] <= 6)
			{
				texture[2] += 3;
			}
		}
		else
		{
			if (flesh[2] == -8 || flesh[2] == -9)
			{
				flesh[2] = 15;
			}
			if (flesh[2] == -12)
			{
				flesh[2] = 17;
			}
			if (flesh[2] == -13)
			{
				flesh[2] = 18;
			}
			if (flesh[2] < 0 && flesh[2] != -7)
			{
				flesh[2] = 7;
			}
			if (texture[2] >= 7 && texture[2] <= 9)
			{
				texture[2] -= 3;
			}
			if (shape[1] == 3)
			{
				shape[1] = 4;
			}
		}
	}

	public void PJFCKKGFNCC(DFOGOCNBECG OAAMGFLINOB, int FACCLLDILBH, int IKBHGAKKJMM, int MDHCPDEDMNG, int KLIPLKFPCEN = 1)
	{
		if ((IKBHGAKKJMM == 28 || IKBHGAKKJMM == 31) && LIPNHOMGGHF.JAKMHECDDBI() > 0 && HKJOAJOKOIJ.EOOBMIDCKIF == 0f && LIPNHOMGGHF.NNMDEFLLNBF == FACCLLDILBH)
		{
			LIPNHOMGGHF.ODNKDLGIBCI = IKBHGAKKJMM;
		}
		if (LIPNHOMGGHF.FKANHDIMMBJ[FACCLLDILBH].CLMDCNDEBGD != 0f && LIPNHOMGGHF.ODNKDLGIBCI != IKBHGAKKJMM)
		{
			LIPNHOMGGHF.ODNKDLGIBCI = IKBHGAKKJMM;
			if (IKBHGAKKJMM == 28 || IKBHGAKKJMM == 31)
			{
				CHLPMKEGJBJ.DNNPEAOCDOG(CHLPMKEGJBJ.IKONDJPBOGP[0]);
				HKJOAJOKOIJ.LMADDGDMBGB = 10f;
			}
		}
		int num = shape[IKBHGAKKJMM];
		do
		{
			shape[IKBHGAKKJMM] = Mathf.RoundToInt(LIPNHOMGGHF.FKANHDIMMBJ[FACCLLDILBH].ODONMLDCHHF(shape[IKBHGAKKJMM], KLIPLKFPCEN, 10f, MDHCPDEDMNG, PFKAPGFJKHH.ONGGFJMFJDP[IKBHGAKKJMM], 1));
			if (LIPNHOMGGHF.FKANHDIMMBJ[FACCLLDILBH].HPHPNJIGCDC != 0 && COMEDPJDBKM(-IKBHGAKKJMM) == 0)
			{
				HKJOAJOKOIJ.LMADDGDMBGB = -1f;
			}
		}
		while (LIPNHOMGGHF.FKANHDIMMBJ[FACCLLDILBH].HPHPNJIGCDC != 0 && COMEDPJDBKM(-IKBHGAKKJMM) == 0);
		if (LIPNHOMGGHF.FKANHDIMMBJ[FACCLLDILBH].HPHPNJIGCDC != 0)
		{
			PFKAPGFJKHH.FOKAFJLHDOD[IKBHGAKKJMM] = 100;
			if (IKBHGAKKJMM == 1)
			{
				PFKAPGFJKHH.FOKAFJLHDOD[IKBHGAKKJMM] = 99;
				PFKAPGFJKHH.FOKAFJLHDOD[4] = 100;
				PFKAPGFJKHH.FOKAFJLHDOD[6] = 100;
				PFKAPGFJKHH.FOKAFJLHDOD[5] = 100;
				PFKAPGFJKHH.FOKAFJLHDOD[7] = 100;
			}
			if (IKBHGAKKJMM == 9)
			{
				shape[12] = shape[IKBHGAKKJMM];
				PFKAPGFJKHH.FOKAFJLHDOD[12] = 100;
			}
			if ((IKBHGAKKJMM == 17 && num == 0) || IKBHGAKKJMM == 18)
			{
				PFKAPGFJKHH.FOKAFJLHDOD[IKBHGAKKJMM] = 99;
			}
			if (IKBHGAKKJMM == 17)
			{
				NKDINPJOFEI(OAAMGFLINOB, 28);
				NKDINPJOFEI(OAAMGFLINOB, 31);
			}
			if (IKBHGAKKJMM == 28 || IKBHGAKKJMM == 31)
			{
				PFKAPGFJKHH.FOKAFJLHDOD[IKBHGAKKJMM] = 99;
				if (shape[17] != 0)
				{
					PFKAPGFJKHH.FOKAFJLHDOD[17] = 100;
				}
				if (shape[18] != 0)
				{
					PFKAPGFJKHH.FOKAFJLHDOD[18] = 100;
				}
			}
			if (IEKNFILBIOD(IKBHGAKKJMM) > 0)
			{
				OAAMGFLINOB.EMDMDLNJFKP.GCEIOIMDFPL(OAAMGFLINOB.OEGJEBDBGJA);
			}
		}
		if (LIPNHOMGGHF.ODNKDLGIBCI == 18)
		{
			LIPNHOMGGHF.ODNKDLGIBCI = 17;
		}
	}

	public int COMEDPJDBKM(int IKBHGAKKJMM)
	{
		int result = 1;
		if (IKBHGAKKJMM > 0)
		{
			_ = texture[IKBHGAKKJMM];
		}
		else
		{
			IKBHGAKKJMM = Mathf.Abs(IKBHGAKKJMM);
			int num = shape[IKBHGAKKJMM];
			if ((IKBHGAKKJMM == 28 || IKBHGAKKJMM == 31) && num == 41)
			{
				result = 0;
			}
		}
		return result;
	}

	public void GOJJIPDDJPI(Costume NEACJOFCKBJ, int CFADNKEDIOB = 0)
	{
		for (limb = 1; limb <= PFKAPGFJKHH.EFEBBMDJMEE; limb++)
		{
			int num = 0;
			if (IEKNFILBIOD(limb) > 0)
			{
				if (CFADNKEDIOB != 0)
				{
					num = 1;
				}
			}
			else if (CFADNKEDIOB >= 0)
			{
				num = 1;
			}
			if (num > 0)
			{
				JIIFJIOKOON(NEACJOFCKBJ, limb, limb);
			}
		}
		if (LIPNHOMGGHF.FAKHAFKOBPB != 60)
		{
			PNOMFBOCAFF();
		}
	}

	public void OMKMGGNDLNO()
	{
		JIIFJIOKOON(this, 8, 11);
		JIIFJIOKOON(this, 29, 32);
		JIIFJIOKOON(this, 30, 33);
	}

	public int DLFJNFBPBOM()
	{
		int result = 0;
		for (int i = 21; i <= 22; i++)
		{
			if ((texture[i] >= 3 && texture[i] <= 13) || texture[i] == 32)
			{
				result = 1;
			}
			if (texture[i] == 1 || texture[i] == 2 || texture[i] == 19 || texture[i] == 21 || texture[i] == 34)
			{
				result = 2;
			}
			if ((texture[i] >= 3 && texture[i] <= 6) || texture[i] == 13 || texture[i] == 32)
			{
				result = 3;
			}
		}
		return result;
	}

	public void FPLMFAFCKBL(DFOGOCNBECG OAAMGFLINOB, int FACCLLDILBH, int IKBHGAKKJMM, int MDHCPDEDMNG, int KLIPLKFPCEN = 1)
	{
		if (LIPNHOMGGHF.JAKMHECDDBI() > 0 && HKJOAJOKOIJ.EOOBMIDCKIF == 0f && LIPNHOMGGHF.NNMDEFLLNBF == FACCLLDILBH)
		{
			LIPNHOMGGHF.ODNKDLGIBCI = IKBHGAKKJMM;
		}
		if (LIPNHOMGGHF.FKANHDIMMBJ[FACCLLDILBH].CLMDCNDEBGD != 0f && LIPNHOMGGHF.ODNKDLGIBCI != IKBHGAKKJMM)
		{
			LIPNHOMGGHF.ODNKDLGIBCI = IKBHGAKKJMM;
			if (texture[IKBHGAKKJMM] != 0)
			{
				CHLPMKEGJBJ.DNNPEAOCDOG(CHLPMKEGJBJ.IKONDJPBOGP[0]);
				HKJOAJOKOIJ.LMADDGDMBGB = 10f;
			}
		}
		do
		{
			texture[IKBHGAKKJMM] = Mathf.RoundToInt(LIPNHOMGGHF.FKANHDIMMBJ[FACCLLDILBH].ODONMLDCHHF(texture[IKBHGAKKJMM], KLIPLKFPCEN, 10f, MDHCPDEDMNG, PFKAPGFJKHH.BFEEOEOEFPG[IKBHGAKKJMM], 1));
			if (LIPNHOMGGHF.FKANHDIMMBJ[FACCLLDILBH].HPHPNJIGCDC != 0 && COMEDPJDBKM(IKBHGAKKJMM) == 0)
			{
				HKJOAJOKOIJ.LMADDGDMBGB = -1f;
			}
		}
		while (LIPNHOMGGHF.FKANHDIMMBJ[FACCLLDILBH].HPHPNJIGCDC != 0 && COMEDPJDBKM(IKBHGAKKJMM) == 0);
		if (LIPNHOMGGHF.FKANHDIMMBJ[FACCLLDILBH].HPHPNJIGCDC == 0)
		{
			return;
		}
		PFKAPGFJKHH.FOKAFJLHDOD[IKBHGAKKJMM] = OAAMGFLINOB.LOMEJBENMIF[IKBHGAKKJMM];
		if (IKBHGAKKJMM == 3)
		{
			OAAMGFLINOB.KJFPMMCBFPA();
		}
		switch (IKBHGAKKJMM)
		{
		case 8:
		case 29:
		case 30:
			OMKMGGNDLNO();
			break;
		}
		if (IKBHGAKKJMM == 10 || IKBHGAKKJMM == 13)
		{
			Debug.Log((object)("Changing texture " + IKBHGAKKJMM + " to " + texture[IKBHGAKKJMM] + " while shape=" + shape[IKBHGAKKJMM]));
			if (texture[IKBHGAKKJMM] < 0 && shape[IKBHGAKKJMM] >= 0)
			{
				shape[IKBHGAKKJMM] = -1;
				PFKAPGFJKHH.FOKAFJLHDOD[IKBHGAKKJMM] = 99;
			}
			if (texture[IKBHGAKKJMM] >= 0 && shape[IKBHGAKKJMM] < 0)
			{
				shape[IKBHGAKKJMM] = 0;
				PFKAPGFJKHH.FOKAFJLHDOD[IKBHGAKKJMM] = 99;
			}
			if (IKBHGAKKJMM == 10 && PFKAPGFJKHH.FOKAFJLHDOD[IKBHGAKKJMM] == 99)
			{
				shape[13] = shape[IKBHGAKKJMM];
				PFKAPGFJKHH.FOKAFJLHDOD[13] = 100;
			}
		}
		if (IKBHGAKKJMM == 10)
		{
			JIIFJIOKOON(this, IKBHGAKKJMM, IKBHGAKKJMM + 3);
		}
		if ((IKBHGAKKJMM == 11 || IKBHGAKKJMM == 32 || IKBHGAKKJMM == 33) && IFBDDHNFDMO(11) > 0 && PFKAPGFJKHH.FOKAFJLHDOD[8] < 0)
		{
			PFKAPGFJKHH.FOKAFJLHDOD[8] = -3;
		}
		if (IKBHGAKKJMM == 13 && IFBDDHNFDMO(13) > 0 && PFKAPGFJKHH.FOKAFJLHDOD[10] < 0)
		{
			PFKAPGFJKHH.FOKAFJLHDOD[10] = -3;
		}
		if (IKBHGAKKJMM == 14)
		{
			if (BCAOLLOJHPB() != 0)
			{
				if (shape[14] == 0)
				{
					shape[14] = 1;
					flesh[14] = 1;
					PFKAPGFJKHH.FOKAFJLHDOD[14] = 99;
				}
				if (shape[15] == 0)
				{
					shape[15] = 1;
					flesh[15] = 1;
					PFKAPGFJKHH.FOKAFJLHDOD[15] = 99;
				}
			}
			else
			{
				if (shape[14] > 0)
				{
					shape[14] = 0;
					flesh[14] = 0;
					PFKAPGFJKHH.FOKAFJLHDOD[14] = 99;
				}
				if (shape[15] > 0)
				{
					shape[15] = 0;
					flesh[15] = 0;
					PFKAPGFJKHH.FOKAFJLHDOD[15] = 99;
				}
			}
		}
		if (IKBHGAKKJMM == 17)
		{
			PFKAPGFJKHH.FOKAFJLHDOD[18] = 0;
		}
		if (IEKNFILBIOD(IKBHGAKKJMM) > 0)
		{
			OAAMGFLINOB.EMDMDLNJFKP.GCEIOIMDFPL(OAAMGFLINOB.OEGJEBDBGJA);
		}
	}

	public int IFBDDHNFDMO(int IKBHGAKKJMM, int FHNKDPJPACL = 0)
	{
		int result = 1;
		if (IKBHGAKKJMM == 8 || IKBHGAKKJMM == 11)
		{
			if (flesh[8] != flesh[11])
			{
				result = 0;
			}
			if (texture[8] != texture[11])
			{
				result = 0;
			}
			if (r[8] != r[11] || g[8] != g[11] || b[8] != b[11])
			{
				result = 0;
			}
			if (texture[29] != texture[32])
			{
				result = 0;
			}
			if (r[29] != r[32] || g[29] != g[32] || b[29] != b[32])
			{
				result = 0;
			}
			if (texture[30] != texture[33])
			{
				result = 0;
			}
			if (r[30] != r[33] || g[30] != g[33] || b[30] != b[33])
			{
				result = 0;
			}
			if (FHNKDPJPACL > 0 && charID > 0 && NJBJIIIACEP.OAAMGFLINOB[Characters.c[charID].player].GEPLNBJEDLH[8] != NJBJIIIACEP.OAAMGFLINOB[Characters.c[charID].player].GEPLNBJEDLH[11])
			{
				result = 0;
			}
		}
		if (IKBHGAKKJMM == 10 || IKBHGAKKJMM == 13)
		{
			if (flesh[10] != flesh[13])
			{
				result = 0;
			}
			if (texture[10] != texture[13])
			{
				result = 0;
			}
			if (r[10] != r[13] || g[10] != g[13] || b[10] != b[13])
			{
				result = 0;
			}
			if (FHNKDPJPACL > 0 && charID > 0 && NJBJIIIACEP.OAAMGFLINOB[Characters.c[charID].player].GEPLNBJEDLH[10] != NJBJIIIACEP.OAAMGFLINOB[Characters.c[charID].player].GEPLNBJEDLH[13])
			{
				result = 0;
			}
		}
		return result;
	}

	public void IEOJNHBBICI()
	{
		for (int i = 21; i <= PFKAPGFJKHH.EFEBBMDJMEE; i++)
		{
			if (i == 28 || i == 31)
			{
				if (shape[i] == 0)
				{
					r[i] = 1f;
					g[i] = 1f;
					b[i] = 1f;
				}
			}
			else if (texture[i] == 0)
			{
				r[i] = 1f;
				g[i] = 1f;
				b[i] = 1f;
			}
		}
	}

	public float PECBLILPPAJ()
	{
		float result = 0.5f;
		int num = DOMMLLHKCFO();
		if (num == 1)
		{
			result = 0.4f;
		}
		if (num == 2)
		{
			result = 0.3f;
		}
		return result;
	}

	public int KNDHFANGOKA(int IKBHGAKKJMM)
	{
		int result = 0;
		if (texture[IKBHGAKKJMM] == 4 || texture[IKBHGAKKJMM] == 5 || texture[IKBHGAKKJMM] == 9 || texture[IKBHGAKKJMM] == 10 || texture[IKBHGAKKJMM] == 13 || texture[IKBHGAKKJMM] == 14)
		{
			result = 100;
		}
		if (texture[IKBHGAKKJMM] < 0)
		{
			result = -1;
		}
		return result;
	}

	public int JOBBMFONMFA(int IKBHGAKKJMM)
	{
		int result = 0;
		if (flesh[IKBHGAKKJMM] != 0)
		{
			result = 1;
		}
		if (IKBHGAKKJMM == 2 && ((flesh[IKBHGAKKJMM] >= 1 && flesh[IKBHGAKKJMM] <= 6) || (flesh[IKBHGAKKJMM] >= 19 && flesh[IKBHGAKKJMM] <= 21)))
		{
			result = 2;
		}
		if (IKBHGAKKJMM == 8 || IKBHGAKKJMM == 11)
		{
			if (flesh[IKBHGAKKJMM] >= 1 && flesh[IKBHGAKKJMM] <= 4)
			{
				result = 2;
			}
			if (flesh[IKBHGAKKJMM] == 11 || flesh[IKBHGAKKJMM] == 12)
			{
				result = 2;
			}
		}
		if (IKBHGAKKJMM == 10 || IKBHGAKKJMM == 13)
		{
			if (texture[IKBHGAKKJMM] >= 4 && texture[IKBHGAKKJMM] != 7)
			{
				result = 1;
			}
			if (texture[IKBHGAKKJMM] == 0)
			{
				result = 2;
			}
		}
		if (IKBHGAKKJMM == 16)
		{
			result = 0;
			if (texture[IKBHGAKKJMM] >= 3)
			{
				result = 1;
			}
			if (texture[IKBHGAKKJMM] == 0)
			{
				result = 2;
			}
		}
		return result;
	}

	public Color BMHCNCCGGPP()
	{
		//IL_0001: Unknown result type (might be due to invalid IL or missing references)
		//IL_0006: Unknown result type (might be due to invalid IL or missing references)
		//IL_002b: Unknown result type (might be due to invalid IL or missing references)
		//IL_003b: Unknown result type (might be due to invalid IL or missing references)
		//IL_0040: Unknown result type (might be due to invalid IL or missing references)
		//IL_0045: Unknown result type (might be due to invalid IL or missing references)
		//IL_0046: Unknown result type (might be due to invalid IL or missing references)
		Color val = EJKFJMMEFIK();
		if (texture[3] == -10 || (texture[3] >= 71 && texture[3] <= 75))
		{
			val *= new Color(0.25f, 0.25f, 0.25f);
		}
		return val;
	}

	public void MBHKBEMIIFL(DFOGOCNBECG OAAMGFLINOB, int APLLCJDCEIP = 0)
	{
		//IL_0047: Unknown result type (might be due to invalid IL or missing references)
		//IL_007c: Unknown result type (might be due to invalid IL or missing references)
		//IL_00d7: Unknown result type (might be due to invalid IL or missing references)
		//IL_00f5: Unknown result type (might be due to invalid IL or missing references)
		//IL_0113: Unknown result type (might be due to invalid IL or missing references)
		//IL_011f: Unknown result type (might be due to invalid IL or missing references)
		for (limb = 14; limb <= 15; limb++)
		{
			if (APLLCJDCEIP == limb || APLLCJDCEIP == 0)
			{
				if (limb == 14)
				{
					OAAMGFLINOB.PCNHIIPBNEK[limb].transform.localScale = new Vector3(1.38f, 1.22f, 1.28f);
				}
				if (limb == 15)
				{
					OAAMGFLINOB.PCNHIIPBNEK[limb].transform.localScale = new Vector3(1f, 1f, 1f);
				}
				if (OAAMGFLINOB.EMDMDLNJFKP.legMass < 0f)
				{
					float num = 1f + OAAMGFLINOB.EMDMDLNJFKP.legMass / 1000f;
					OAAMGFLINOB.PCNHIIPBNEK[limb].transform.localScale = new Vector3(OAAMGFLINOB.PCNHIIPBNEK[limb].transform.localScale.x * num, OAAMGFLINOB.PCNHIIPBNEK[limb].transform.localScale.y * num, OAAMGFLINOB.PCNHIIPBNEK[limb].transform.localScale.z * num);
				}
			}
		}
	}

	public Color EJKFJMMEFIK()
	{
		//IL_002e: Unknown result type (might be due to invalid IL or missing references)
		//IL_006c: Unknown result type (might be due to invalid IL or missing references)
		//IL_006d: Unknown result type (might be due to invalid IL or missing references)
		Color val = default(Color);
		((Color)(ref val))._002Ector(1f, 1f, 1f);
		Color val2 = new Color(r[3], g[3], b[3]);
		int num = DOMMLLHKCFO();
		if (num == 1)
		{
			((Color)(ref val))._002Ector(0.75f, 0.75f, 0.75f);
		}
		if (num == 2)
		{
			((Color)(ref val))._002Ector(0.5f, 0.45f, 0.3f);
		}
		return val2 * val;
	}

	public void IKJJFBMJAFA(Costume NEACJOFCKBJ, int LCFPLPEJGJL, int OBIHGENCJLH)
	{
		r[OBIHGENCJLH] = NEACJOFCKBJ.r[LCFPLPEJGJL];
		g[OBIHGENCJLH] = NEACJOFCKBJ.g[LCFPLPEJGJL];
		b[OBIHGENCJLH] = NEACJOFCKBJ.b[LCFPLPEJGJL];
	}

	public int IEKNFILBIOD(int IKBHGAKKJMM)
	{
		int result = 0;
		if (IKBHGAKKJMM == 3)
		{
			result = 1;
		}
		if (IKBHGAKKJMM >= 17 && IKBHGAKKJMM <= 18)
		{
			result = 1;
		}
		if (IKBHGAKKJMM >= 19 && IKBHGAKKJMM <= 20)
		{
			result = 1;
		}
		return result;
	}

	public void EOEMJCJAJNP(int GOOKPABIPBC, int KKHPBHCBOOG = 0)
	{
		Character character = Characters.c[GOOKPABIPBC];
		if (KKHPBHCBOOG == 3 || KKHPBHCBOOG == 0)
		{
			texture[21] = 0;
			texture[22] = 0;
			shape[28] = 0;
			shape[31] = 0;
			texture[16] = 0;
		}
		if (KKHPBHCBOOG == 2 || KKHPBHCBOOG == 0)
		{
			shape[2] = 0;
			int num = flesh[2];
			if ((flesh[2] >= 7 && flesh[2] <= 18) || flesh[2] <= 0)
			{
				if (character.gender > 0)
				{
					flesh[2] = -1;
				}
				else
				{
					flesh[2] = 2;
					if (num == 9 || num == 12)
					{
						flesh[2] = 6;
					}
					if (num == 8 || num == 11 || num == 13)
					{
						flesh[2] = 5;
					}
					if (num == 10 || num == 17 || num == 18)
					{
						flesh[2] = 3;
					}
					if (num == 16)
					{
						flesh[2] = 4;
					}
				}
			}
			texture[23] = 0;
			texture[24] = 0;
		}
		if (KKHPBHCBOOG == 8 || KKHPBHCBOOG == 0)
		{
			if (flesh[8] == 0 || (flesh[8] >= 5 && flesh[8] <= 10))
			{
				if (character.gender > 0)
				{
					flesh[8] = 1;
				}
				else
				{
					flesh[8] = 2;
				}
			}
			shape[9] = 0;
			texture[29] = 0;
			texture[30] = 0;
		}
		if (KKHPBHCBOOG == 11 || KKHPBHCBOOG == 0)
		{
			if (flesh[11] == 0 || (flesh[11] >= 5 && flesh[11] <= 10))
			{
				if (character.gender > 0)
				{
					flesh[11] = 1;
				}
				else
				{
					flesh[11] = 2;
				}
			}
			shape[12] = 0;
			texture[32] = 0;
			texture[33] = 0;
		}
		if (KKHPBHCBOOG == 10 || KKHPBHCBOOG == 0)
		{
			texture[10] = 0;
			shape[10] = 0;
		}
		if (KKHPBHCBOOG == 13 || KKHPBHCBOOG == 0)
		{
			texture[13] = 0;
			shape[13] = 0;
		}
		if (KKHPBHCBOOG == 1 || KKHPBHCBOOG == 0)
		{
			shape[1] = 0;
			if (flesh[1] != 16 && flesh[1] != 17)
			{
				flesh[1] = 5;
			}
			texture[14] = 0;
			shape[14] = 1;
			texture[15] = 0;
			shape[15] = 1;
			texture[25] = 0;
			texture[26] = 0;
			texture[27] = 0;
		}
	}

	public void NKDINPJOFEI(DFOGOCNBECG OAAMGFLINOB, int IKBHGAKKJMM)
	{
		//IL_0051: Unknown result type (might be due to invalid IL or missing references)
		//IL_0077: Unknown result type (might be due to invalid IL or missing references)
		//IL_00b3: Unknown result type (might be due to invalid IL or missing references)
		//IL_00d9: Unknown result type (might be due to invalid IL or missing references)
		//IL_010a: Unknown result type (might be due to invalid IL or missing references)
		//IL_0130: Unknown result type (might be due to invalid IL or missing references)
		//IL_0161: Unknown result type (might be due to invalid IL or missing references)
		//IL_0187: Unknown result type (might be due to invalid IL or missing references)
		//IL_040c: Unknown result type (might be due to invalid IL or missing references)
		//IL_0428: Unknown result type (might be due to invalid IL or missing references)
		//IL_0432: Unknown result type (might be due to invalid IL or missing references)
		//IL_0386: Unknown result type (might be due to invalid IL or missing references)
		//IL_039d: Unknown result type (might be due to invalid IL or missing references)
		//IL_03ba: Unknown result type (might be due to invalid IL or missing references)
		//IL_03c4: Unknown result type (might be due to invalid IL or missing references)
		//IL_01b9: Unknown result type (might be due to invalid IL or missing references)
		//IL_01df: Unknown result type (might be due to invalid IL or missing references)
		//IL_0211: Unknown result type (might be due to invalid IL or missing references)
		//IL_0237: Unknown result type (might be due to invalid IL or missing references)
		//IL_0269: Unknown result type (might be due to invalid IL or missing references)
		//IL_028f: Unknown result type (might be due to invalid IL or missing references)
		//IL_047c: Unknown result type (might be due to invalid IL or missing references)
		//IL_02c1: Unknown result type (might be due to invalid IL or missing references)
		//IL_02e7: Unknown result type (might be due to invalid IL or missing references)
		//IL_0626: Unknown result type (might be due to invalid IL or missing references)
		//IL_0321: Unknown result type (might be due to invalid IL or missing references)
		//IL_032b: Unknown result type (might be due to invalid IL or missing references)
		//IL_058d: Unknown result type (might be due to invalid IL or missing references)
		//IL_05b1: Unknown result type (might be due to invalid IL or missing references)
		//IL_05c8: Unknown result type (might be due to invalid IL or missing references)
		//IL_05d4: Unknown result type (might be due to invalid IL or missing references)
		//IL_06fe: Unknown result type (might be due to invalid IL or missing references)
		//IL_074b: Unknown result type (might be due to invalid IL or missing references)
		//IL_0798: Unknown result type (might be due to invalid IL or missing references)
		//IL_0698: Unknown result type (might be due to invalid IL or missing references)
		Character character = Characters.c[charID];
		if (!((Object)(object)OAAMGFLINOB.PCNHIIPBNEK[IKBHGAKKJMM] != (Object)null))
		{
			return;
		}
		if (LIPNHOMGGHF.FAKHAFKOBPB == 60 && shape[IKBHGAKKJMM] <= 12)
		{
			OAAMGFLINOB.PCNHIIPBNEK[IKBHGAKKJMM].transform.localScale = new Vector3(1f, 1f, 1f);
			OAAMGFLINOB.PCNHIIPBNEK[IKBHGAKKJMM].transform.localPosition = new Vector3(0.0006264f, 0.112059f, 0.567736f);
		}
		if (FOEINCEMPDF() == 0)
		{
			if (shape[IKBHGAKKJMM] == 3)
			{
				OAAMGFLINOB.PCNHIIPBNEK[IKBHGAKKJMM].transform.localScale = new Vector3(0.93f, 0.93f, 0.93f);
				OAAMGFLINOB.PCNHIIPBNEK[IKBHGAKKJMM].transform.localPosition = new Vector3(0.0006264f, 0.21f, 0.567736f);
			}
			if (shape[IKBHGAKKJMM] == 4)
			{
				OAAMGFLINOB.PCNHIIPBNEK[IKBHGAKKJMM].transform.localScale = new Vector3(0.92f, 0.92f, 0.92f);
				OAAMGFLINOB.PCNHIIPBNEK[IKBHGAKKJMM].transform.localPosition = new Vector3(0.0006264f, 0.21f, 0.567736f);
			}
			if (shape[IKBHGAKKJMM] == 5)
			{
				OAAMGFLINOB.PCNHIIPBNEK[IKBHGAKKJMM].transform.localScale = new Vector3(0.92f, 0.92f, 0.92f);
				OAAMGFLINOB.PCNHIIPBNEK[IKBHGAKKJMM].transform.localPosition = new Vector3(0.0006264f, 0.2f, 0.567736f);
			}
			if (shape[IKBHGAKKJMM] == 25)
			{
				OAAMGFLINOB.PCNHIIPBNEK[IKBHGAKKJMM].transform.localScale = new Vector3(1.1f, 1.3f, 1.1f);
				OAAMGFLINOB.PCNHIIPBNEK[IKBHGAKKJMM].transform.localPosition = new Vector3(0f, 0.15f, 1f);
			}
			if (shape[IKBHGAKKJMM] == 27)
			{
				OAAMGFLINOB.PCNHIIPBNEK[IKBHGAKKJMM].transform.localScale = new Vector3(2.3f, 2.5f, 2.5f);
				OAAMGFLINOB.PCNHIIPBNEK[IKBHGAKKJMM].transform.localPosition = new Vector3(0f, 0.1f, 1f);
			}
			if (shape[IKBHGAKKJMM] == 36)
			{
				OAAMGFLINOB.PCNHIIPBNEK[IKBHGAKKJMM].transform.localScale = new Vector3(2f, 2f, 1.9f);
				OAAMGFLINOB.PCNHIIPBNEK[IKBHGAKKJMM].transform.localPosition = new Vector3(0f, 0.15f, 1f);
			}
			if (shape[IKBHGAKKJMM] == 37)
			{
				OAAMGFLINOB.PCNHIIPBNEK[IKBHGAKKJMM].transform.localScale = new Vector3(2.3f, 2.3f, 2.2f);
				OAAMGFLINOB.PCNHIIPBNEK[IKBHGAKKJMM].transform.localPosition = new Vector3(0f, 0.25f, 0.79f);
			}
			if (shape[IKBHGAKKJMM] == 63)
			{
				OAAMGFLINOB.PCNHIIPBNEK[IKBHGAKKJMM].transform.localPosition = new Vector3(0f, 0.2f, OAAMGFLINOB.PCNHIIPBNEK[IKBHGAKKJMM].transform.localPosition.z);
			}
		}
		if (((shape[IKBHGAKKJMM] >= 1 && shape[IKBHGAKKJMM] <= 3) || shape[IKBHGAKKJMM] == 6) && shape[3] >= 6 && shape[3] <= 8)
		{
			OAAMGFLINOB.PCNHIIPBNEK[IKBHGAKKJMM].transform.localScale = new Vector3(OAAMGFLINOB.PCNHIIPBNEK[IKBHGAKKJMM].transform.localScale.x, OAAMGFLINOB.PCNHIIPBNEK[IKBHGAKKJMM].transform.localScale.y * 1.05f, OAAMGFLINOB.PCNHIIPBNEK[IKBHGAKKJMM].transform.localScale.z);
		}
		if ((shape[3] == 12 || shape[3] == 13) && shape[IKBHGAKKJMM] == 40)
		{
			OAAMGFLINOB.PCNHIIPBNEK[IKBHGAKKJMM].transform.localScale = new Vector3(OAAMGFLINOB.PCNHIIPBNEK[IKBHGAKKJMM].transform.localScale.x, 0.71f, OAAMGFLINOB.PCNHIIPBNEK[IKBHGAKKJMM].transform.localScale.z);
		}
		if (shape[18] >= 1 && shape[18] <= 3 && shape[IKBHGAKKJMM] == 46)
		{
			OAAMGFLINOB.PCNHIIPBNEK[IKBHGAKKJMM].transform.localEulerAngles = new Vector3(-15f, 0f, 0f);
		}
		if (shape[IKBHGAKKJMM] == 47)
		{
			float num = 1f;
			float num2 = 1f;
			float num3 = 1f;
			float num4 = 4.44f;
			if (shape[2] == 1)
			{
				if (character.bodyMass > 0f)
				{
					num += character.bodyMass / 1000f;
					num2 += character.bodyMass / 250f;
				}
				if (character.muscleMass > 0f)
				{
					num += character.muscleMass / 2000f;
					num2 += character.muscleMass / 1000f;
					num4 += character.muscleMass / 500f;
				}
			}
			else
			{
				if (character.bodyMass > 0f)
				{
					num2 += character.bodyMass / 850f;
				}
				if (character.muscleMass > 0f)
				{
					num += character.muscleMass / 3000f;
					num2 += character.muscleMass / 850f;
					num4 += character.muscleMass / 666f;
				}
			}
			OAAMGFLINOB.PCNHIIPBNEK[IKBHGAKKJMM].transform.localScale = new Vector3(num, num2, num3);
			OAAMGFLINOB.PCNHIIPBNEK[IKBHGAKKJMM].transform.localPosition = new Vector3(OAAMGFLINOB.PCNHIIPBNEK[IKBHGAKKJMM].transform.localPosition.x, OAAMGFLINOB.PCNHIIPBNEK[IKBHGAKKJMM].transform.localPosition.y, num4);
		}
		if (shape[IKBHGAKKJMM] == 49 && character.bodyMass != 0f)
		{
			OAAMGFLINOB.PCNHIIPBNEK[IKBHGAKKJMM].transform.localScale = new Vector3(0.56f + 0.04f * (character.bodyMass / 100f), 0.56f, 0.61f);
		}
		if (shape[17] > 0 && shape[17] != 12 && shape[17] != 13 && shape[17] != 14 && shape[17] != 15 && shape[IKBHGAKKJMM] == 53)
		{
			OAAMGFLINOB.PCNHIIPBNEK[IKBHGAKKJMM].transform.localScale = new Vector3(1f, 0.84f, 0.84f);
		}
		if ((shape[28] == 61 || shape[28] == 62 || shape[31] == 61 || shape[31] == 62) && shape[IKBHGAKKJMM] == 53)
		{
			OAAMGFLINOB.PCNHIIPBNEK[IKBHGAKKJMM].transform.localScale = new Vector3(1.03f, 0.84f, 0.84f);
		}
		if (shape[IKBHGAKKJMM] == 55 && character.bodyMass != 0f)
		{
			OAAMGFLINOB.PCNHIIPBNEK[IKBHGAKKJMM].transform.localPosition = new Vector3(0f, 0f - (0.4f + character.bodyMass / 1000f), -0.75f);
		}
		if (shape[IKBHGAKKJMM] == 56 && character.bodyMass != 0f)
		{
			OAAMGFLINOB.PCNHIIPBNEK[IKBHGAKKJMM].transform.localPosition = new Vector3(0f, 0f - (1.2f + character.bodyMass / 500f), 1.9f);
		}
	}

	public int CEOMGCPKGHD()
	{
		int result = 1;
		if ((texture[17] >= 6 && texture[17] <= 10) || texture[17] == 0)
		{
			result = 0;
		}
		if (texture[17] == -2 || texture[17] == -4 || texture[17] == -5)
		{
			result = 0;
		}
		return result;
	}

	public int BCAOLLOJHPB()
	{
		int result = 0;
		if (texture[14] < 0)
		{
			result = 1;
		}
		if (texture[14] == 0)
		{
			if ((flesh[1] >= 1 && flesh[1] <= 9) || flesh[1] >= 14)
			{
				result = 1;
			}
			if (texture[26] >= -7 && texture[26] <= -5)
			{
				result = 0;
			}
		}
		return result;
	}

	public void BBHNMPNMEPJ(DFOGOCNBECG OAAMGFLINOB, int FACCLLDILBH, int IKBHGAKKJMM, int MDHCPDEDMNG, int KLIPLKFPCEN = 1)
	{
		if (LIPNHOMGGHF.JAKMHECDDBI() > 0 && HKJOAJOKOIJ.EOOBMIDCKIF == 0f && LIPNHOMGGHF.NNMDEFLLNBF == FACCLLDILBH)
		{
			LIPNHOMGGHF.ODNKDLGIBCI = IKBHGAKKJMM;
		}
		if (LIPNHOMGGHF.FKANHDIMMBJ[FACCLLDILBH].CLMDCNDEBGD != 0f && LIPNHOMGGHF.ODNKDLGIBCI != IKBHGAKKJMM)
		{
			LIPNHOMGGHF.ODNKDLGIBCI = IKBHGAKKJMM;
		}
		flesh[IKBHGAKKJMM] = Mathf.RoundToInt(LIPNHOMGGHF.FKANHDIMMBJ[FACCLLDILBH].ODONMLDCHHF(flesh[IKBHGAKKJMM], KLIPLKFPCEN, 10f, MDHCPDEDMNG, PFKAPGFJKHH.HJHFIPCDPBD[IKBHGAKKJMM], 1));
		if (LIPNHOMGGHF.FKANHDIMMBJ[FACCLLDILBH].HPHPNJIGCDC == 0)
		{
			return;
		}
		PFKAPGFJKHH.FOKAFJLHDOD[IKBHGAKKJMM] = OAAMGFLINOB.CLNKCEBBDJG[IKBHGAKKJMM];
		if (IKBHGAKKJMM == 1)
		{
			flesh[4] = flesh[1];
			flesh[5] = flesh[1];
			flesh[6] = flesh[1];
			flesh[7] = flesh[1];
			flesh[14] = flesh[1];
			flesh[15] = flesh[1];
			if (BCAOLLOJHPB() != 0)
			{
				if (shape[14] == 0)
				{
					shape[14] = 1;
					flesh[14] = 1;
					PFKAPGFJKHH.FOKAFJLHDOD[14] = 99;
				}
				if (shape[15] == 0)
				{
					shape[15] = 1;
					flesh[15] = 1;
					PFKAPGFJKHH.FOKAFJLHDOD[15] = 100;
				}
			}
			else
			{
				if (shape[14] > 0)
				{
					shape[14] = 0;
					flesh[14] = 0;
					PFKAPGFJKHH.FOKAFJLHDOD[14] = 99;
				}
				if (shape[15] > 0)
				{
					shape[15] = 0;
					flesh[15] = 0;
					PFKAPGFJKHH.FOKAFJLHDOD[15] = 100;
				}
			}
		}
		if (IKBHGAKKJMM == 8)
		{
			OMKMGGNDLNO();
		}
		if (IKBHGAKKJMM == 10)
		{
			JIIFJIOKOON(this, IKBHGAKKJMM, IKBHGAKKJMM + 3);
		}
		if (IKBHGAKKJMM == 11)
		{
			flesh[12] = flesh[11];
		}
		if ((IKBHGAKKJMM == 11 || IKBHGAKKJMM == 32 || IKBHGAKKJMM == 33) && IFBDDHNFDMO(11) > 0 && PFKAPGFJKHH.FOKAFJLHDOD[8] < 0)
		{
			PFKAPGFJKHH.FOKAFJLHDOD[8] = -3;
		}
		if (IKBHGAKKJMM == 13 && IFBDDHNFDMO(13) > 0 && PFKAPGFJKHH.FOKAFJLHDOD[10] < 0)
		{
			PFKAPGFJKHH.FOKAFJLHDOD[10] = -3;
		}
	}

	public void JIIFJIOKOON(Costume NEACJOFCKBJ, int LCFPLPEJGJL, int OBIHGENCJLH)
	{
		shape[OBIHGENCJLH] = NEACJOFCKBJ.shape[LCFPLPEJGJL];
		texture[OBIHGENCJLH] = NEACJOFCKBJ.texture[LCFPLPEJGJL];
		flesh[OBIHGENCJLH] = NEACJOFCKBJ.flesh[LCFPLPEJGJL];
		r[OBIHGENCJLH] = NEACJOFCKBJ.r[LCFPLPEJGJL];
		g[OBIHGENCJLH] = NEACJOFCKBJ.g[LCFPLPEJGJL];
		b[OBIHGENCJLH] = NEACJOFCKBJ.b[LCFPLPEJGJL];
	}

	public int CBCDGCGFGJC(Costume KJIMNBBGGKC)
	{
		int num = 0;
		if (texture[1] != KJIMNBBGGKC.texture[1])
		{
			num++;
		}
		if (texture[25] != KJIMNBBGGKC.texture[25])
		{
			num++;
		}
		if (texture[26] != KJIMNBBGGKC.texture[26])
		{
			num++;
		}
		if (texture[14] != KJIMNBBGGKC.texture[14])
		{
			num++;
		}
		return num;
	}

	public int MOMHMPBNLPL()
	{
		int result = 0;
		if ((shape[1] == 1 || shape[1] == 2) && texture[14] != -1 && texture[14] != 0)
		{
			result = 1;
			if (texture[14] >= 5 && texture[14] <= 9)
			{
				result = 0;
			}
		}
		return result;
	}

	public float BMJJHEFILEF(int IKBHGAKKJMM)
	{
		float num = 0f;
		Debug.Log((object)("Checking shield for limb=" + IKBHGAKKJMM));
		if (IKBHGAKKJMM == 1 || (IKBHGAKKJMM >= 4 && IKBHGAKKJMM <= 7) || IKBHGAKKJMM == 14 || IKBHGAKKJMM == 15)
		{
			if (texture[1] == 40)
			{
				num = 1f;
			}
			if (texture[25] == 48 || texture[26] == 48)
			{
				num = 1f;
			}
		}
		if ((IKBHGAKKJMM == 5 || IKBHGAKKJMM == 7 || IKBHGAKKJMM == 14 || IKBHGAKKJMM == 15) && (texture[25] == 49 || texture[29] == 48))
		{
			num = 1f;
		}
		if ((IKBHGAKKJMM == 14 || IKBHGAKKJMM == 15) && texture[IKBHGAKKJMM] == 28)
		{
			num = 1f;
		}
		if (IKBHGAKKJMM == 2)
		{
			for (int i = 23; i <= 24; i++)
			{
				if (texture[i] == 76)
				{
					num = 0.5f;
				}
				if (texture[i] == 8 || texture[i] == 72 || texture[i] == 73 || texture[i] == 79)
				{
					num = 0.8f;
				}
				if (texture[i] == 75)
				{
					num = 1f;
				}
			}
			if (texture[2] == 52 || texture[2] == 53)
			{
				num = 1f;
			}
		}
		if (IKBHGAKKJMM == 3)
		{
			for (int j = 21; j <= 22; j++)
			{
				if (texture[j] == 42 || texture[j] == 43)
				{
					num = 1f;
				}
			}
			for (int k = 28; k <= 31; k += 3)
			{
				if ((shape[k] == 22 || shape[k] == 25 || shape[k] == 28 || shape[k] == 36) && num < 0.8f)
				{
					num = 0.8f;
				}
				if ((shape[k] == 18 || shape[k] == 19 || shape[k] == 24 || shape[k] == 39) && num < 0.9f)
				{
					num = 0.9f;
				}
				if ((shape[k] == 14 || shape[k] == 31) && num < 0.95f)
				{
					num = 0.95f;
				}
				if (shape[k] == 40 || shape[k] == 41)
				{
					num = 1f;
				}
			}
			if (num > 0f && (texture[2] == 52 || texture[23] == 75 || texture[24] == 75))
			{
				num = 1f;
			}
		}
		if (((IKBHGAKKJMM >= 8 && IKBHGAKKJMM <= 9) || (IKBHGAKKJMM >= 11 && IKBHGAKKJMM <= 12)) && texture[IKBHGAKKJMM] == 22)
		{
			num = 1f;
		}
		if ((IKBHGAKKJMM == 8 || IKBHGAKKJMM == 11) && (texture[IKBHGAKKJMM + 21] == 22 || texture[IKBHGAKKJMM + 21] == 23))
		{
			num = 0.5f;
		}
		if (IKBHGAKKJMM == 9 || IKBHGAKKJMM == 12)
		{
			if (texture[IKBHGAKKJMM + 21] == 18)
			{
				num = 0.5f;
			}
			if (texture[IKBHGAKKJMM + 21] == 19)
			{
				num = 1f;
			}
		}
		if (IKBHGAKKJMM == 10 || IKBHGAKKJMM == 13)
		{
			if (texture[IKBHGAKKJMM] == 12)
			{
				num = 1f;
			}
			if (texture[IKBHGAKKJMM - 2] == 22)
			{
				num = 1f;
			}
		}
		return num;
	}
}

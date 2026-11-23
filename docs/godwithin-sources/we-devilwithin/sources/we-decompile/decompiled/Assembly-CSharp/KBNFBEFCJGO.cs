using UnityEngine;

public class KBNFBEFCJGO
{
	public int PLFGKLGCOMD;

	public int AHBNKMMMGFI = 1;

	public string HHFIFJPHINJ;

	public float[] EONCNOGEOFC = new float[5];

	public float[] MKOCPPCIKEM = new float[5];

	public float FNNBCDPJBIO;

	public float NALEIJHPOHN;

	public float AMJOGFHEBKI;

	public float FFCOGFKLEEC = 1f;

	public float IIEOCOEAAKK;

	public int GMFOALGKLJK;

	public int EKOHAKPAOGN;

	public int AHJOJFOLALM;

	public GameObject GMBNIJFILBA;

	public AudioSource GPGOFIFBCLP;

	public AudioClip CBBOMMJEMEF;

	public Vector3 AECHPPEKCKO;

	public float[] IKONDJPBOGP = new float[4];

	public float[] GMAGPLJGCIC = new float[4];

	public float[] KKMFLDOCLCA = new float[4] { 0f, 1f, 1f, 1f };

	public float[] ECHJJLPFIIP = new float[4];

	public int OKCHILCKFOB;

	public float[] BPDFBLFOPNL;

	public float[] NEHKMCJAHCG;

	public float BANPAGIJLLL;

	public Transform[] FDMEIKOELEO;

	public float APJMFOCJLNJ()
	{
		if (AMJOGFHEBKI >= 0f)
		{
			return (EONCNOGEOFC[1] + EONCNOGEOFC[2] + EONCNOGEOFC[3] + EONCNOGEOFC[4]) / 4f;
		}
		return EONCNOGEOFC[0];
	}

	public void PLCHJJPIAIH(float FPLEMEKHJLD = 0.5f)
	{
		for (int i = 1; i <= 3; i++)
		{
			GMAGPLJGCIC[i] = Random.Range(-5f, 5f) * KKMFLDOCLCA[i] * FPLEMEKHJLD;
			ECHJJLPFIIP[i] = GMAGPLJGCIC[i] / (10f * MBLIOKEDHHB.GJGFOKOEANG);
		}
	}

	public int AJJFPFDCGCN(int DCIKHBOPBGB)
	{
		int result = 0;
		for (int i = 1; i <= NJBJIIIACEP.NBBBLJDBLNM; i++)
		{
			if (NJBJIIIACEP.OAAMGFLINOB[i].NELODEMHJHN == -PLFGKLGCOMD && NJBJIIIACEP.OAAMGFLINOB[i].OHLENIHCHAP == DCIKHBOPBGB)
			{
				result = i;
				return i;
			}
		}
		return result;
	}

	public float PDIKIFHGMCA(int MPFFANIIEDG, int GKKNIDCKBFD, float FNFJENPGCHM)
	{
		if (EONCNOGEOFC[GKKNIDCKBFD] == EONCNOGEOFC[MPFFANIIEDG])
		{
			return EONCNOGEOFC[MPFFANIIEDG];
		}
		float num;
		float num2;
		if (MKOCPPCIKEM[MPFFANIIEDG] < MKOCPPCIKEM[GKKNIDCKBFD])
		{
			num = MKOCPPCIKEM[MPFFANIIEDG];
			num2 = MKOCPPCIKEM[GKKNIDCKBFD];
		}
		else
		{
			num = MKOCPPCIKEM[GKKNIDCKBFD];
			num2 = MKOCPPCIKEM[MPFFANIIEDG];
		}
		float num3 = num2 - num;
		float num4;
		float num5;
		if (EONCNOGEOFC[MPFFANIIEDG] < EONCNOGEOFC[GKKNIDCKBFD])
		{
			num4 = EONCNOGEOFC[MPFFANIIEDG];
			num5 = EONCNOGEOFC[GKKNIDCKBFD];
		}
		else
		{
			num4 = EONCNOGEOFC[GKKNIDCKBFD];
			num5 = EONCNOGEOFC[MPFFANIIEDG];
		}
		float num6 = num5 - num4;
		float num7 = (num2 - FNFJENPGCHM) / num3;
		if ((num4 == EONCNOGEOFC[GKKNIDCKBFD] && MKOCPPCIKEM[MPFFANIIEDG] > MKOCPPCIKEM[GKKNIDCKBFD]) || (num4 == EONCNOGEOFC[MPFFANIIEDG] && MKOCPPCIKEM[MPFFANIIEDG] < MKOCPPCIKEM[GKKNIDCKBFD]))
		{
			return num5 - num6 * num7;
		}
		return num4 + num6 * num7;
	}

	public float OCPIPKGHABK()
	{
		if (AMJOGFHEBKI >= 0f)
		{
			return (MKOCPPCIKEM[1] + MKOCPPCIKEM[2] + MKOCPPCIKEM[3] + MKOCPPCIKEM[4]) / 4f;
		}
		return MKOCPPCIKEM[0];
	}

	public int LHHAICFCHKD(float MMBJPONJJGM, float FNFJENPGCHM)
	{
		int result = 0;
		float num = HBNLEGIBPJM(4, 1, MMBJPONJJGM);
		float num2 = Mathf.Abs(FNFJENPGCHM - num);
		float num3 = HBNLEGIBPJM(3, 2, MMBJPONJJGM);
		float num4 = Mathf.Abs(FNFJENPGCHM - num3);
		float num5 = PDIKIFHGMCA(1, 2, FNFJENPGCHM);
		float num6 = Mathf.Abs(MMBJPONJJGM - num5);
		float num7 = PDIKIFHGMCA(3, 4, FNFJENPGCHM);
		float num8 = Mathf.Abs(MMBJPONJJGM - num7);
		if (MMBJPONJJGM >= EONCNOGEOFC[4] && MMBJPONJJGM <= EONCNOGEOFC[1] && FNFJENPGCHM >= Mathf.Min(MKOCPPCIKEM[1], MKOCPPCIKEM[4]) && num2 <= num4)
		{
			result = 1;
		}
		if (MMBJPONJJGM >= EONCNOGEOFC[3] && MMBJPONJJGM <= EONCNOGEOFC[2] && FNFJENPGCHM <= Mathf.Max(MKOCPPCIKEM[2], MKOCPPCIKEM[3]) && num4 <= num2)
		{
			result = 3;
		}
		if (FNFJENPGCHM >= MKOCPPCIKEM[2] && FNFJENPGCHM <= MKOCPPCIKEM[1] && MMBJPONJJGM >= Mathf.Min(EONCNOGEOFC[1], EONCNOGEOFC[2]) && num6 <= num8)
		{
			result = 2;
		}
		if (FNFJENPGCHM >= MKOCPPCIKEM[3] && FNFJENPGCHM <= MKOCPPCIKEM[4] && MMBJPONJJGM <= Mathf.Max(EONCNOGEOFC[4], EONCNOGEOFC[3]) && num8 <= num6)
		{
			result = 4;
		}
		return result;
	}

	public void AEKLBDFABCL(float FPLEMEKHJLD = 1f)
	{
		if (AHBNKMMMGFI > 0 && IIEOCOEAAKK > 0f && Random.Range(0f - IIEOCOEAAKK, FPLEMEKHJLD * FPLEMEKHJLD) > 0f)
		{
			float cDNNGHGFALM = CHLPMKEGJBJ.DGNPEHAOGPD(new Vector3(APJMFOCJLNJ(), BEGBDJOJNDL(), OCPIPKGHABK()));
			if (CBBOMMJEMEF != null)
			{
				CHLPMKEGJBJ.DNNPEAOCDOG(CBBOMMJEMEF, -0.1f, cDNNGHGFALM);
			}
			CHLPMKEGJBJ.DNNPEAOCDOG(CHLPMKEGJBJ.GBNGMJEKJFH[NAEEIFNFBBO.PMEEFNOLAGF(0, 2)], -0.1f, cDNNGHGFALM);
			ALIGLHEIAGO.BLJNNEDCMEI(91, new Color(1f, 0.9f, 0.8f), Random.Range(5f, 8f), null, APJMFOCJLNJ(), BEGBDJOJNDL(), OCPIPKGHABK(), 0f, 0f, 0.2f);
			GMBNIJFILBA.SetActive(value: false);
			AHBNKMMMGFI = -1;
			CHLPMKEGJBJ.KIKKPCJGDLM(0, -1, 1f);
			FFCEGMEAIBP.MBJFIEPNHPP += 100f;
			FFCEGMEAIBP.IJOIMLGJION += 100f;
			if (World.arenaBarriers > 0 && HHFIFJPHINJ == "Barrier")
			{
				Vector3 vector = ODPKLFLDMGC(0.25f);
				ALIGLHEIAGO.BLJNNEDCMEI(91, new Color(1f, 0.9f, 0.8f), Random.Range(5f, 10f), null, vector.x, vector.y, vector.z, 0f, 0f, 0.2f);
				vector = ODPKLFLDMGC(0.25f);
				ALIGLHEIAGO.BLJNNEDCMEI(91, new Color(1f, 0.9f, 0.8f), Random.Range(5f, 10f), null, vector.x, vector.y, vector.z, 0f, 0f, 0.2f);
				DJKNGMMDNJN(10);
				DJKNGMMDNJN(109);
				DJKNGMMDNJN(10);
				DJKNGMMDNJN(109);
				DJKNGMMDNJN(10);
				DJKNGMMDNJN(109);
				CHLPMKEGJBJ.KIKKPCJGDLM(0, NAEEIFNFBBO.PMEEFNOLAGF(15, 18), 1f);
				FFCEGMEAIBP.MBJFIEPNHPP += 100f;
				FFCEGMEAIBP.IJOIMLGJION += 100f;
			}
			if (World.arenaBarriers < 0 && HHFIFJPHINJ == "Barrier")
			{
				Vector3 vector2 = ODPKLFLDMGC(0.25f);
				ALIGLHEIAGO.BLJNNEDCMEI(91, new Color(1f, 0.9f, 0.8f), Random.Range(5f, 10f), null, vector2.x, vector2.y, vector2.z, 0f, 0f, 0.2f);
				vector2 = ODPKLFLDMGC(0.25f);
				ALIGLHEIAGO.BLJNNEDCMEI(91, new Color(1f, 0.9f, 0.8f), Random.Range(5f, 10f), null, vector2.x, vector2.y, vector2.z, 0f, 0f, 0.2f);
				DJKNGMMDNJN(15);
				DJKNGMMDNJN(108);
				DJKNGMMDNJN(15);
				DJKNGMMDNJN(108);
				DJKNGMMDNJN(15);
				DJKNGMMDNJN(108);
				CHLPMKEGJBJ.KIKKPCJGDLM(0, NAEEIFNFBBO.PMEEFNOLAGF(15, 18), 1f);
				FFCEGMEAIBP.MBJFIEPNHPP += 100f;
				FFCEGMEAIBP.IJOIMLGJION += 100f;
			}
		}
	}

	public int MDALDHBOBIE(float MMBJPONJJGM, float EJOKLBHLEEJ, float FNFJENPGCHM, int CGCIFACJJFM = 0, float HAFBGEAMBMI = 0f)
	{
		int result = 0;
		float num = 999f;
		if (FDMEIKOELEO != null)
		{
			for (int i = 1; i < FDMEIKOELEO.Length; i++)
			{
				float num2 = NAEEIFNFBBO.FHPCDHIGILG(MMBJPONJJGM, FNFJENPGCHM, FDMEIKOELEO[i].position.x, FDMEIKOELEO[i].position.z);
				if ((!(num2 < HAFBGEAMBMI * 2f) || !(EJOKLBHLEEJ > FDMEIKOELEO[i].position.y - HAFBGEAMBMI / 2f) || !(EJOKLBHLEEJ < FDMEIKOELEO[i].position.y + HAFBGEAMBMI)) && HAFBGEAMBMI != 0f)
				{
					continue;
				}
				num2 += Mathf.Abs(EJOKLBHLEEJ - FDMEIKOELEO[i].position.y);
				if (num2 < num)
				{
					int num3 = 0;
					if (CGCIFACJJFM > 0)
					{
						num3 = LCLNGLHIFNA(FDMEIKOELEO[i], CGCIFACJJFM);
					}
					if (num3 == 0)
					{
						result = i;
						num = num2;
					}
				}
			}
		}
		return result;
	}

	public float BEGBDJOJNDL()
	{
		return (FNNBCDPJBIO + NALEIJHPOHN) / 2f;
	}

	public int LCLNGLHIFNA(Transform PLNGCFGHPNO, int FPMHLKLKJNA)
	{
		int result = 0;
		for (int i = 1; i <= JFLEBEBCGFA.LLODPDKEEJG; i++)
		{
			if (i == FPMHLKLKJNA)
			{
				continue;
			}
			if (HHFIFJPHINJ == "Phone")
			{
				if (JFLEBEBCGFA.HLLBCKILNNG[i].PJBDPHENJAD == -PLFGKLGCOMD && JFLEBEBCGFA.HLLBCKILNNG[i].FDMEIKOELEO > 0)
				{
					result = i;
					return i;
				}
			}
			else if (Mathf.Abs(JFLEBEBCGFA.HLLBCKILNNG[i].FNNBCDPJBIO - PLNGCFGHPNO.position.y) < 1f && NAEEIFNFBBO.FHPCDHIGILG(PLNGCFGHPNO.position.x, PLNGCFGHPNO.position.z, JFLEBEBCGFA.HLLBCKILNNG[i].NJDGEELLAKG, JFLEBEBCGFA.HLLBCKILNNG[i].BMFDFFLPBOJ) < 1f)
			{
				result = i;
				return i;
			}
		}
		return result;
	}

	public int GODGAJLFFLC(float MMBJPONJJGM, float FNFJENPGCHM, int GONBMDPCIIM = 0)
	{
		int result = 0;
		float num = 999f;
		if (OKCHILCKFOB > 1)
		{
			for (int i = 1; i <= OKCHILCKFOB; i++)
			{
				float num2 = NAEEIFNFBBO.FHPCDHIGILG(MMBJPONJJGM, FNFJENPGCHM, BPDFBLFOPNL[i], NEHKMCJAHCG[i]);
				if (num2 < num)
				{
					int num3 = 0;
					if (GONBMDPCIIM > 0)
					{
						num3 = AJJFPFDCGCN(i);
					}
					if (num3 == 0)
					{
						result = i;
						num = num2;
					}
				}
			}
		}
		else
		{
			result = OKCHILCKFOB;
		}
		return result;
	}

	public int DJKNGMMDNJN(int CHMHJJNEMKB)
	{
		int num = JFLEBEBCGFA.DFLLBNMHHIH(CHMHJJNEMKB);
		if (num > 0)
		{
			GDFKEAMIOAG gDFKEAMIOAG = JFLEBEBCGFA.HLLBCKILNNG[num];
			Vector3 vector = ODPKLFLDMGC(0.5f);
			gDFKEAMIOAG.NJDGEELLAKG = vector.x;
			gDFKEAMIOAG.FNNBCDPJBIO = vector.y;
			gDFKEAMIOAG.BMFDFFLPBOJ = vector.z;
			gDFKEAMIOAG.AAPMLHAGBGF = Random.Range(0f, 360f);
			gDFKEAMIOAG.PJJFOALHEPF = NAEEIFNFBBO.IBHAGKMAKLE(APJMFOCJLNJ(), OCPIPKGHABK(), gDFKEAMIOAG.NJDGEELLAKG, gDFKEAMIOAG.BMFDFFLPBOJ);
			gDFKEAMIOAG.JCGBPCMJLJD = Random.Range(0.25f, 1f);
			gDFKEAMIOAG.EGAGEEIJFOE = Random.Range(0f, 3f);
		}
		return num;
	}

	public float HBNLEGIBPJM(int MPFFANIIEDG, int GKKNIDCKBFD, float MMBJPONJJGM)
	{
		if (MKOCPPCIKEM[GKKNIDCKBFD] == MKOCPPCIKEM[MPFFANIIEDG])
		{
			return MKOCPPCIKEM[MPFFANIIEDG];
		}
		float num;
		float num2;
		if (MKOCPPCIKEM[MPFFANIIEDG] < MKOCPPCIKEM[GKKNIDCKBFD])
		{
			num = MKOCPPCIKEM[MPFFANIIEDG];
			num2 = MKOCPPCIKEM[GKKNIDCKBFD];
		}
		else
		{
			num = MKOCPPCIKEM[GKKNIDCKBFD];
			num2 = MKOCPPCIKEM[MPFFANIIEDG];
		}
		float num3 = num2 - num;
		float num4;
		float num5;
		if (EONCNOGEOFC[MPFFANIIEDG] < EONCNOGEOFC[GKKNIDCKBFD])
		{
			num4 = EONCNOGEOFC[MPFFANIIEDG];
			num5 = EONCNOGEOFC[GKKNIDCKBFD];
		}
		else
		{
			num4 = EONCNOGEOFC[GKKNIDCKBFD];
			num5 = EONCNOGEOFC[MPFFANIIEDG];
		}
		float num6 = num5 - num4;
		float num7 = (MMBJPONJJGM - num4) / num6;
		if ((num == MKOCPPCIKEM[GKKNIDCKBFD] && EONCNOGEOFC[MPFFANIIEDG] < EONCNOGEOFC[GKKNIDCKBFD]) || (num == MKOCPPCIKEM[MPFFANIIEDG] && EONCNOGEOFC[MPFFANIIEDG] > EONCNOGEOFC[GKKNIDCKBFD]))
		{
			return num2 - num3 * num7;
		}
		return num + num3 * num7;
	}

	public void DIJBHIAAIOF()
	{
		for (int i = 1; i <= 3; i++)
		{
			if (IKONDJPBOGP[i] == GMAGPLJGCIC[i])
			{
				continue;
			}
			IKONDJPBOGP[i] += ECHJJLPFIIP[i];
			if ((ECHJJLPFIIP[i] > 0f && IKONDJPBOGP[i] >= GMAGPLJGCIC[i]) || (ECHJJLPFIIP[i] < 0f && IKONDJPBOGP[i] <= GMAGPLJGCIC[i]))
			{
				GMAGPLJGCIC[i] = 0f - GMAGPLJGCIC[i] * 0.6f;
				if (Mathf.Abs(GMAGPLJGCIC[i]) <= 0.01f)
				{
					GMAGPLJGCIC[i] = 0f;
				}
				ECHJJLPFIIP[i] = (GMAGPLJGCIC[i] - IKONDJPBOGP[i]) / (15f * MBLIOKEDHHB.GJGFOKOEANG);
			}
		}
		GMBNIJFILBA.transform.localEulerAngles = AECHPPEKCKO + new Vector3(IKONDJPBOGP[1], IKONDJPBOGP[2], IKONDJPBOGP[3]);
	}

	public void IEJANELLICE(DFOGOCNBECG OAAMGFLINOB, float BKCOBKGNDAA, float JHCBBFEIKHL, float HCFCAFCHOKA, float FPLEMEKHJLD)
	{
		if (FPLEMEKHJLD > 1f)
		{
			FPLEMEKHJLD = 1f;
		}
		if (OAAMGFLINOB != null && CBBOMMJEMEF != null && FPLEMEKHJLD > 0.1f && HHFIFJPHINJ != "Punchbag")
		{
			CHLPMKEGJBJ.BPLLANFDDDP(OAAMGFLINOB.GPGOFIFBCLP, CBBOMMJEMEF, -0.1f, FPLEMEKHJLD);
		}
		if (!(GMBNIJFILBA != null))
		{
			return;
		}
		if (HHFIFJPHINJ == "Punchbag")
		{
			AudioSource component = GMBNIJFILBA.GetComponent<AudioSource>();
			if (component != null && FPLEMEKHJLD > 0.1f)
			{
				CHLPMKEGJBJ.BPLLANFDDDP(component, CHLPMKEGJBJ.IOJJKOEGBOM[NAEEIFNFBBO.PMEEFNOLAGF(1, 2)], -0.1f, FPLEMEKHJLD);
				CHLPMKEGJBJ.BPLLANFDDDP(component, CBBOMMJEMEF, -0.1f, FPLEMEKHJLD);
			}
			float num = 270f;
			float num2 = NAEEIFNFBBO.IBHAGKMAKLE(BKCOBKGNDAA, HCFCAFCHOKA, EONCNOGEOFC[0], MKOCPPCIKEM[0]);
			if (OAAMGFLINOB != null)
			{
				num2 = NAEEIFNFBBO.IBHAGKMAKLE(OAAMGFLINOB.NJDGEELLAKG, OAAMGFLINOB.BMFDFFLPBOJ, EONCNOGEOFC[0], MKOCPPCIKEM[0]);
			}
			float num3 = NAEEIFNFBBO.OOALBELFICL(num2, num + 90f);
			float num4 = NAEEIFNFBBO.OOALBELFICL(num2, num + 180f);
			Debug.Log("Hitting bag at hangAngle=" + num + " impactAngle=" + num2 + " differX=" + num3 + " differY=" + num4 + " level=" + FPLEMEKHJLD);
			if (num3 < 90f)
			{
				GMAGPLJGCIC[1] = 20f * FPLEMEKHJLD * ((90f - num3) / 90f);
			}
			if (num3 > 90f)
			{
				GMAGPLJGCIC[1] = -20f * FPLEMEKHJLD * ((num3 - 90f) / 90f);
			}
			if (num4 < 90f)
			{
				GMAGPLJGCIC[2] = 20f * FPLEMEKHJLD * ((90f - num4) / 90f);
			}
			if (num4 > 90f)
			{
				GMAGPLJGCIC[2] = -20f * FPLEMEKHJLD * ((num4 - 90f) / 90f);
			}
			GMAGPLJGCIC[3] = Random.Range(-45f, 45f) * FPLEMEKHJLD;
			for (int i = 1; i <= 3; i++)
			{
				ECHJJLPFIIP[i] = GMAGPLJGCIC[i] / (10f * MBLIOKEDHHB.GJGFOKOEANG);
			}
			if (FPLEMEKHJLD > 0.1f)
			{
				ALIGLHEIAGO.BLJNNEDCMEI(111, new Color(0.9f, 0.8f, 0.7f), Random.Range(2f, 4f), null, BKCOBKGNDAA, JHCBBFEIKHL, HCFCAFCHOKA, num2, 0.1f, 0f, 0);
			}
		}
		else
		{
			PLCHJJPIAIH(FPLEMEKHJLD);
			AEKLBDFABCL(FPLEMEKHJLD);
		}
	}

	public float ODDELPPMHNC(float MMBJPONJJGM, float FNFJENPGCHM)
	{
		float result = 0f;
		if (AMJOGFHEBKI == 0f)
		{
			if (MMBJPONJJGM > EONCNOGEOFC[4] && MMBJPONJJGM < EONCNOGEOFC[1])
			{
				result = ((!(FNFJENPGCHM < OCPIPKGHABK())) ? 180f : 0f);
			}
			if (FNFJENPGCHM > MKOCPPCIKEM[2] && FNFJENPGCHM < MKOCPPCIKEM[1])
			{
				result = ((!(MMBJPONJJGM < APJMFOCJLNJ())) ? 270f : 90f);
			}
		}
		else
		{
			result = NAEEIFNFBBO.IBHAGKMAKLE(MMBJPONJJGM, FNFJENPGCHM, APJMFOCJLNJ(), OCPIPKGHABK());
		}
		return result;
	}

	public float LNHOCMNBCNO()
	{
		if (AMJOGFHEBKI >= 0f)
		{
			return Mathf.Abs((MKOCPPCIKEM[4] + MKOCPPCIKEM[1]) / 2f - (MKOCPPCIKEM[2] + MKOCPPCIKEM[3]) / 2f);
		}
		return Mathf.Abs(AMJOGFHEBKI);
	}

	public int GBLDMIAPNEP(float MMBJPONJJGM, float EJOKLBHLEEJ, float FNFJENPGCHM, float GJGFOKOEANG = 0f)
	{
		int result = 0;
		if (AHBNKMMMGFI > 0 && EJOKLBHLEEJ >= FNNBCDPJBIO && EJOKLBHLEEJ < NALEIJHPOHN)
		{
			if (AMJOGFHEBKI == 0f && MMBJPONJJGM > EONCNOGEOFC[4] - GJGFOKOEANG && MMBJPONJJGM < EONCNOGEOFC[1] + GJGFOKOEANG && FNFJENPGCHM > MKOCPPCIKEM[3] - GJGFOKOEANG && FNFJENPGCHM < MKOCPPCIKEM[1] + GJGFOKOEANG)
			{
				result = 1;
			}
			if (AMJOGFHEBKI > 0f && MMBJPONJJGM >= Mathf.Min(EONCNOGEOFC[4], EONCNOGEOFC[3]) - GJGFOKOEANG && MMBJPONJJGM <= Mathf.Max(EONCNOGEOFC[1], EONCNOGEOFC[2]) + GJGFOKOEANG && FNFJENPGCHM >= Mathf.Min(MKOCPPCIKEM[2], MKOCPPCIKEM[3]) - GJGFOKOEANG && FNFJENPGCHM <= Mathf.Max(MKOCPPCIKEM[1], MKOCPPCIKEM[4]) + GJGFOKOEANG)
			{
				float num = PDIKIFHGMCA(1, 2, FNFJENPGCHM);
				float num2 = PDIKIFHGMCA(3, 4, FNFJENPGCHM);
				if (MMBJPONJJGM > num2 - GJGFOKOEANG && MMBJPONJJGM < num + GJGFOKOEANG)
				{
					float num3 = HBNLEGIBPJM(4, 1, MMBJPONJJGM);
					float num4 = HBNLEGIBPJM(3, 2, MMBJPONJJGM);
					if (FNFJENPGCHM > num4 - GJGFOKOEANG && FNFJENPGCHM < num3 + GJGFOKOEANG)
					{
						result = 1;
					}
				}
			}
			if (AMJOGFHEBKI < 0f)
			{
				float num5 = Mathf.Abs(AMJOGFHEBKI) + GJGFOKOEANG;
				if (NAEEIFNFBBO.FHPCDHIGILG(MMBJPONJJGM, FNFJENPGCHM, EONCNOGEOFC[0], MKOCPPCIKEM[0]) < num5)
				{
					result = 1;
				}
			}
		}
		return result;
	}

	public Vector3 ODPKLFLDMGC(float HPLFKJMLCEI = 0f)
	{
		float num = 0f;
		float num2 = 0f;
		float num3 = Random.Range(FNNBCDPJBIO, NALEIJHPOHN);
		if (AMJOGFHEBKI < 0f)
		{
			num = APJMFOCJLNJ() + Random.Range(0f - Mathf.Abs(AMJOGFHEBKI), Mathf.Abs(AMJOGFHEBKI));
			num2 = OCPIPKGHABK() + Random.Range(0f - Mathf.Abs(AMJOGFHEBKI), Mathf.Abs(AMJOGFHEBKI));
		}
		else if (AMJOGFHEBKI > 0f)
		{
			num = Random.Range((EONCNOGEOFC[4] + EONCNOGEOFC[3]) / 2f, (EONCNOGEOFC[1] + EONCNOGEOFC[2]) / 2f);
			num2 = Random.Range((MKOCPPCIKEM[2] + MKOCPPCIKEM[3]) / 2f, (MKOCPPCIKEM[1] + MKOCPPCIKEM[4]) / 2f);
		}
		else
		{
			num = Random.Range(EONCNOGEOFC[4], EONCNOGEOFC[1]);
			num2 = Random.Range(MKOCPPCIKEM[2], MKOCPPCIKEM[1]);
		}
		if (HPLFKJMLCEI > 0f)
		{
			num = Mathf.Lerp(num, APJMFOCJLNJ(), HPLFKJMLCEI);
			num3 = Mathf.Lerp(num3, BEGBDJOJNDL(), HPLFKJMLCEI);
			num2 = Mathf.Lerp(num2, OCPIPKGHABK(), HPLFKJMLCEI);
		}
		return new Vector3(num, num3, num2);
	}

	public float NHDJJEMNMBD()
	{
		if (AMJOGFHEBKI >= 0f)
		{
			return Mathf.Abs((EONCNOGEOFC[4] + EONCNOGEOFC[3]) / 2f - (EONCNOGEOFC[1] + EONCNOGEOFC[2]) / 2f);
		}
		return Mathf.Abs(AMJOGFHEBKI);
	}
}

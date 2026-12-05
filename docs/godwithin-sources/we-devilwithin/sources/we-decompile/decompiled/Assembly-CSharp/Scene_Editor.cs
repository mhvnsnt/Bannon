using UnityEngine;
using UnityEngine.UI;

public class Scene_Editor : MonoBehaviour
{
	public int n;

	public int cyc;

	public int limb;

	public int oldFed;

	public int newFed;

	public int partnerChar;

	public int partnerCoz;

	public int partnerShow;

	public int trainStat;

	public int oldLocation;

	public GameObject gCost;

	public Text textCost;

	public int cost;

	public int no_cloning_arrows = 4;

	public GameObject[] cloneArrow = (GameObject[])(object)new GameObject[5];

	public RectTransform[] cloneMask = (RectTransform[])(object)new RectTransform[5];

	public float[] cloneRequest = new float[5];

	public Text textDiagnostics;

	private void Start()
	{
		//IL_0230: Unknown result type (might be due to invalid IL or missing references)
		LIPNHOMGGHF.NMGIGLPKPCM(60);
		oldLocation = World.location;
		if (NAEEIFNFBBO.CBMHGKFFHJE == 1 && NAEEIFNFBBO.EPNLHPHFEOB >= 0 && LIPNHOMGGHF.BCKLOCJPIMD != 3)
		{
			World.location = Characters.c[Characters.edit].location;
			if (NAEEIFNFBBO.EPNLHPHFEOB <= 0 && Progress.show[Progress.date] == -1)
			{
				World.location = 12;
			}
			if (NAEEIFNFBBO.EPNLHPHFEOB <= 0 && Progress.show[Progress.date] == -2)
			{
				World.location = 20;
			}
		}
		if (World.location < 2 || World.COMEDPJDBKM(World.location) == 0 || NAEEIFNFBBO.CBMHGKFFHJE != 1 || LIPNHOMGGHF.BCKLOCJPIMD == 3)
		{
			World.location = 2;
		}
		World.ICGNAJFLAHL();
		textDiagnostics = ((Component)LIPNHOMGGHF.JPABICKOAEO.transform.Find("Diagnostics")).GetComponent<Text>();
		PFKAPGFJKHH.NPNMPPCACLE();
		MOIHOCAMOOE.OKDLEIMDMFO();
		PFKAPGFJKHH.JFBMPJEABFE = 1;
		Character character = Characters.c[Characters.edit];
		Characters.foc = Characters.edit;
		oldFed = character.fed;
		newFed = character.fed;
		for (int i = 1; i <= Characters.no_costumes; i++)
		{
			character.costume[i].IEOJNHBBICI();
		}
		if (NAEEIFNFBBO.CBMHGKFFHJE > 0 && LIPNHOMGGHF.BCKLOCJPIMD == 7)
		{
			Characters.cloneCost = character.BCNLCNBOHAG();
		}
		if (LIPNHOMGGHF.BCKLOCJPIMD != 4 && LIPNHOMGGHF.BCKLOCJPIMD != 7)
		{
			Characters.c[0] = Characters.OPOLKPFEHOM(character);
		}
		NJBJIIIACEP.PIMGMPBCODM(2);
		DFOGOCNBECG dFOGOCNBECG = NJBJIIIACEP.OAAMGFLINOB[1];
		int lGKGPDCGGCG = character.role;
		if (NAEEIFNFBBO.CBMHGKFFHJE == 1 && NAEEIFNFBBO.EPNLHPHFEOB > 0 && LIPNHOMGGHF.BCKLOCJPIMD != 3)
		{
			lGKGPDCGGCG = 2;
		}
		if (LIPNHOMGGHF.BCKLOCJPIMD == 7 && Characters.cloneAgenda >= 2 && Characters.cloneAgenda <= 4)
		{
			lGKGPDCGGCG = Characters.cloneAgenda - 1;
		}
		dFOGOCNBECG.ICGNAJFLAHL(1, Characters.edit, lGKGPDCGGCG);
		dFOGOCNBECG.NLDPMDNKGIC = 0;
		dFOGOCNBECG.MPFFANIIEDG = -20f;
		dFOGOCNBECG.LMIBEICJNNC = dFOGOCNBECG.MPFFANIIEDG;
		dFOGOCNBECG.NJDGEELLAKG = 0f;
		dFOGOCNBECG.FNNBCDPJBIO = 0f;
		dFOGOCNBECG.BMFDFFLPBOJ = 0f;
		if (dFOGOCNBECG.JNLAJNFCDHA > 1f)
		{
			((Component)Camera.main).transform.eulerAngles = new Vector3(5f - (dFOGOCNBECG.JNLAJNFCDHA - 1f) * 10f, 180f, 0f);
		}
		GetPartnerData();
		dFOGOCNBECG = NJBJIIIACEP.OAAMGFLINOB[2];
		dFOGOCNBECG.ICGNAJFLAHL(2, partnerChar, partnerCoz);
		dFOGOCNBECG.NLDPMDNKGIC = 0;
		dFOGOCNBECG.MPFFANIIEDG = -20f;
		dFOGOCNBECG.LMIBEICJNNC = dFOGOCNBECG.MPFFANIIEDG;
		dFOGOCNBECG.NJDGEELLAKG = 5f;
		dFOGOCNBECG.FNNBCDPJBIO = 0f;
		dFOGOCNBECG.BMFDFFLPBOJ = -5f;
		if (partnerShow == 0)
		{
			dFOGOCNBECG.PCNHIIPBNEK[0].SetActive(false);
		}
		World.cornerX[1] = 15f;
		World.cornerZ[1] = -15f;
		World.cornerA[1] = -45f;
		HAPFAOIMGOL.HOEGNFNHMOA = 0;
		if (World.location == 21)
		{
			World.BELKHFPFEHC();
		}
		LIPNHOMGGHF.ODNKDLGIBCI = 3;
		LIPNHOMGGHF.CHLJMEPFJOK = 1;
		LIPNHOMGGHF.ODOAPLMOJPD = 0;
		if (NAEEIFNFBBO.CBMHGKFFHJE == 1 && NAEEIFNFBBO.EPNLHPHFEOB > 0 && LIPNHOMGGHF.BCKLOCJPIMD != 3)
		{
			LIPNHOMGGHF.CHLJMEPFJOK = 2;
			LIPNHOMGGHF.ODOAPLMOJPD = 0;
			if (World.location == 7)
			{
				LIPNHOMGGHF.ODOAPLMOJPD = 17;
			}
		}
		if (LIPNHOMGGHF.BCKLOCJPIMD == 4)
		{
			LIPNHOMGGHF.CHLJMEPFJOK = 4;
		}
		if (LIPNHOMGGHF.BCKLOCJPIMD == 7)
		{
			LIPNHOMGGHF.CHLJMEPFJOK = 5;
			LIPNHOMGGHF.ODOAPLMOJPD = 0;
			if (Characters.cloneAgenda >= 1 && Characters.cloneAgenda <= 4)
			{
				LIPNHOMGGHF.CHLJMEPFJOK = 2;
			}
			if (Characters.cloneAgenda == 5)
			{
				LIPNHOMGGHF.CHLJMEPFJOK = 3;
			}
		}
		LIPNHOMGGHF.ICGNAJFLAHL();
		LIPNHOMGGHF.LKCDENJNCHL(5);
		LIPNHOMGGHF.MGMFGCBPODA[1] = 7;
		LIPNHOMGGHF.MGMFGCBPODA[2] = 6 + NJBJIIIACEP.OAAMGFLINOB[1].OEGJEBDBGJA.id;
		LIPNHOMGGHF.MGMFGCBPODA[3] = 3;
		LIPNHOMGGHF.MGMFGCBPODA[4] = 1;
		LIPNHOMGGHF.MGMFGCBPODA[5] = 6;
		if (LIPNHOMGGHF.ODOAPLMOJPD == LIPNHOMGGHF.HCGENLMDGDH[LIPNHOMGGHF.CHLJMEPFJOK])
		{
			LIPNHOMGGHF.NNMDEFLLNBF = LIPNHOMGGHF.MGMFGCBPODA[LIPNHOMGGHF.CHLJMEPFJOK];
		}
		if (LIPNHOMGGHF.BCKLOCJPIMD == 4)
		{
			LIPNHOMGGHF.NNMDEFLLNBF = FFCEGMEAIBP.JAJNDBDHNGH;
		}
		if (LIPNHOMGGHF.BCKLOCJPIMD == 7 && Characters.cloneAgenda > 0)
		{
			LIPNHOMGGHF.NNMDEFLLNBF = Characters.cloneAgenda;
			if (LIPNHOMGGHF.CHLJMEPFJOK == 2 && Characters.cloneAgenda == 1)
			{
				LIPNHOMGGHF.NNMDEFLLNBF = 1;
			}
			if (LIPNHOMGGHF.CHLJMEPFJOK == 2 && Characters.cloneAgenda >= 2 && Characters.cloneAgenda <= 4)
			{
				LIPNHOMGGHF.NNMDEFLLNBF = 5 + Characters.cloneAgenda;
			}
			if (LIPNHOMGGHF.CHLJMEPFJOK == 3 && Characters.cloneAgenda == 5)
			{
				LIPNHOMGGHF.NNMDEFLLNBF = 3;
			}
		}
		for (limb = 1; limb <= PFKAPGFJKHH.EFEBBMDJMEE; limb++)
		{
			PFKAPGFJKHH.FOKAFJLHDOD[limb] = -1;
		}
		if (LIPNHOMGGHF.BCKLOCJPIMD == 4 || LIPNHOMGGHF.BCKLOCJPIMD == 7)
		{
			if (NAEEIFNFBBO.CBMHGKFFHJE > 0)
			{
				LIPNHOMGGHF.BCKLOCJPIMD = 4 + NAEEIFNFBBO.CBMHGKFFHJE;
			}
			else
			{
				LIPNHOMGGHF.BCKLOCJPIMD = 1;
			}
		}
	}

	private void Update()
	{
		//IL_07a8: Unknown result type (might be due to invalid IL or missing references)
		//IL_07d7: Unknown result type (might be due to invalid IL or missing references)
		//IL_07f2: Unknown result type (might be due to invalid IL or missing references)
		//IL_0728: Unknown result type (might be due to invalid IL or missing references)
		//IL_0756: Unknown result type (might be due to invalid IL or missing references)
		//IL_0771: Unknown result type (might be due to invalid IL or missing references)
		//IL_034c: Unknown result type (might be due to invalid IL or missing references)
		//IL_0351: Unknown result type (might be due to invalid IL or missing references)
		//IL_0364: Unknown result type (might be due to invalid IL or missing references)
		//IL_0369: Unknown result type (might be due to invalid IL or missing references)
		//IL_0393: Unknown result type (might be due to invalid IL or missing references)
		//IL_0398: Unknown result type (might be due to invalid IL or missing references)
		//IL_039d: Unknown result type (might be due to invalid IL or missing references)
		//IL_09f4: Unknown result type (might be due to invalid IL or missing references)
		//IL_0a17: Unknown result type (might be due to invalid IL or missing references)
		//IL_087d: Unknown result type (might be due to invalid IL or missing references)
		//IL_08b1: Unknown result type (might be due to invalid IL or missing references)
		//IL_18bd: Unknown result type (might be due to invalid IL or missing references)
		//IL_18fe: Unknown result type (might be due to invalid IL or missing references)
		//IL_191a: Unknown result type (might be due to invalid IL or missing references)
		//IL_191f: Unknown result type (might be due to invalid IL or missing references)
		//IL_19cd: Unknown result type (might be due to invalid IL or missing references)
		//IL_37a0: Unknown result type (might be due to invalid IL or missing references)
		//IL_37e1: Unknown result type (might be due to invalid IL or missing references)
		//IL_1fa0: Unknown result type (might be due to invalid IL or missing references)
		//IL_1fdf: Unknown result type (might be due to invalid IL or missing references)
		DFOGOCNBECG dFOGOCNBECG = NJBJIIIACEP.OAAMGFLINOB[1];
		Character eMDMDLNJFKP = dFOGOCNBECG.EMDMDLNJFKP;
		int id = dFOGOCNBECG.OEGJEBDBGJA.id;
		HKJOAJOKOIJ.NCOEPCFFBJA();
		BJMGCKGNCHO bJMGCKGNCHO = HKJOAJOKOIJ.NAADDLFFIHG[HKJOAJOKOIJ.EMLDNFEIKCK];
		float num = 0f;
		if (dFOGOCNBECG.NLDPMDNKGIC == 0)
		{
			dFOGOCNBECG.LMIBEICJNNC = -20f;
			dFOGOCNBECG.GCDFHFMNGID = 0.5f;
		}
		if (LIPNHOMGGHF.ODOAPLMOJPD == 17 && LIPNHOMGGHF.NNMDEFLLNBF == 3)
		{
			dFOGOCNBECG.LMIBEICJNNC += 180f;
		}
		if (HKJOAJOKOIJ.EOOBMIDCKIF > 1f && MOIHOCAMOOE.DJGFBFPPGBC == 0 && HKJOAJOKOIJ.GMCCPOAIBHC > (float)Screen.width * 0.4f && HKJOAJOKOIJ.GMCCPOAIBHC < (float)Screen.width * 0.6f && HKJOAJOKOIJ.MINFPCEENFN < (float)Screen.height * 0.85f)
		{
			float oLGCBGHOKDA = HKJOAJOKOIJ.OLGCBGHOKDA;
			float nAHLPJKCPAO = HKJOAJOKOIJ.NAHLPJKCPAO;
			if (oLGCBGHOKDA > (float)Screen.width * 0.4f && oLGCBGHOKDA < (float)Screen.width * 0.6f && nAHLPJKCPAO > (float)Screen.height * 0.1f && nAHLPJKCPAO < (float)Screen.height * 0.85f)
			{
				num = (HKJOAJOKOIJ.AOLDBFNCPBD - HKJOAJOKOIJ.GMCCPOAIBHC) * 1.5f / NAEEIFNFBBO.IADPBBEPJKF;
				if (dFOGOCNBECG.NLDPMDNKGIC > 200 && dFOGOCNBECG.NLDPMDNKGIC < 800)
				{
					dFOGOCNBECG.NEFHMPLFOAF += num;
					dFOGOCNBECG.AGKBFHFGFJI = dFOGOCNBECG.NEFHMPLFOAF;
				}
				else
				{
					dFOGOCNBECG.LMIBEICJNNC = dFOGOCNBECG.MPFFANIIEDG + num;
					dFOGOCNBECG.MPFFANIIEDG = dFOGOCNBECG.LMIBEICJNNC;
				}
			}
		}
		if (HKJOAJOKOIJ.NAADDLFFIHG[HKJOAJOKOIJ.EMLDNFEIKCK].BPJFLJPKKJK >= 2)
		{
			float jFOFJEGBKGM = HKJOAJOKOIJ.NAADDLFFIHG[HKJOAJOKOIJ.EMLDNFEIKCK].JFOFJEGBKGM;
			if (Mathf.Abs(jFOFJEGBKGM) > 0.1f)
			{
				if (dFOGOCNBECG.NLDPMDNKGIC > 200 && dFOGOCNBECG.NLDPMDNKGIC < 800)
				{
					dFOGOCNBECG.NEFHMPLFOAF += jFOFJEGBKGM * 10f;
					dFOGOCNBECG.AGKBFHFGFJI = dFOGOCNBECG.NEFHMPLFOAF;
				}
				else
				{
					dFOGOCNBECG.LMIBEICJNNC -= jFOFJEGBKGM * 180f;
					dFOGOCNBECG.MPFFANIIEDG = dFOGOCNBECG.LMIBEICJNNC;
				}
			}
		}
		int num2 = 0;
		if (NAEEIFNFBBO.CBMHGKFFHJE == 1 && LIPNHOMGGHF.BCKLOCJPIMD != 3 && (eMDMDLNJFKP.clause == -1 || eMDMDLNJFKP.agreement == 99))
		{
			num2 = 1;
		}
		if (NAEEIFNFBBO.CBMHGKFFHJE == 2 && eMDMDLNJFKP.clause == 1 && Characters.edit != Characters.star)
		{
			num2 = 1;
		}
		Vector3 val;
		if ((LIPNHOMGGHF.CHLJMEPFJOK != 3 || LIPNHOMGGHF.ODOAPLMOJPD == 0) && LIPNHOMGGHF.PIEMLEPEDFN == 0 && num2 == 0 && LIPNHOMGGHF.CMOMBJMMOBK > 10f && MOIHOCAMOOE.DJGFBFPPGBC == 0 && HKJOAJOKOIJ.EOOBMIDCKIF < 0f && HKJOAJOKOIJ.EOOBMIDCKIF > -10f && HKJOAJOKOIJ.GMCCPOAIBHC > (float)Screen.width * 0.3f && HKJOAJOKOIJ.GMCCPOAIBHC < (float)Screen.width * 0.7f && HKJOAJOKOIJ.MINFPCEENFN < (float)Screen.height * 0.9f && HKJOAJOKOIJ.MINFPCEENFN > (float)Screen.height * 0.1f)
		{
			float gMCCPOAIBHC = HKJOAJOKOIJ.GMCCPOAIBHC;
			float mINFPCEENFN = HKJOAJOKOIJ.MINFPCEENFN;
			float num3 = NAEEIFNFBBO.IADPBBEPJKF * dFOGOCNBECG.JNLAJNFCDHA;
			float num4 = NAEEIFNFBBO.PNHIGOBEEBB * dFOGOCNBECG.JNLAJNFCDHA;
			int num5 = 0;
			val = Input.mousePosition;
			string text = val.x.ToString();
			val = Input.mousePosition;
			Debug.Log((object)("mouseX=" + text + " mouseY=" + val.y));
			Vector3 val2 = Camera.main.WorldToScreenPoint(dFOGOCNBECG.PCNHIIPBNEK[8].transform.position);
			Debug.Log((object)("limbX=" + val2.x + " limbY=" + val2.y + " limbZ=" + val2.z));
			if (Mathf.Abs(gMCCPOAIBHC - dFOGOCNBECG.JIAEBDELEFH(2)) < 70f * num3 && mINFPCEENFN > dFOGOCNBECG.PEKBCFNOMML(2) - 15f * num4 && mINFPCEENFN < dFOGOCNBECG.PEKBCFNOMML(3) - 15f * num4)
			{
				num5 = 2;
			}
			if (Mathf.Abs(gMCCPOAIBHC - dFOGOCNBECG.JIAEBDELEFH(3)) < 30f * num3 && mINFPCEENFN > dFOGOCNBECG.PEKBCFNOMML(3) - 15f * num4 && mINFPCEENFN < dFOGOCNBECG.PEKBCFNOMML(3) + 35f * num4)
			{
				num5 = 3;
			}
			if (Mathf.Abs(gMCCPOAIBHC - dFOGOCNBECG.JIAEBDELEFH(3)) < 35f * num3 && mINFPCEENFN > dFOGOCNBECG.PEKBCFNOMML(3) + 35f * num4 && mINFPCEENFN < dFOGOCNBECG.PEKBCFNOMML(3) + 90f * num4)
			{
				num5 = 17;
			}
			if (Mathf.Abs(gMCCPOAIBHC - dFOGOCNBECG.JIAEBDELEFH(1)) < 60f * num3 && mINFPCEENFN > dFOGOCNBECG.PEKBCFNOMML(14) && mINFPCEENFN < dFOGOCNBECG.PEKBCFNOMML(1) + 30f * num4)
			{
				num5 = 1;
			}
			if (gMCCPOAIBHC > dFOGOCNBECG.JIAEBDELEFH(9) - 25f * num3 && gMCCPOAIBHC < dFOGOCNBECG.JIAEBDELEFH(8) && mINFPCEENFN > dFOGOCNBECG.PEKBCFNOMML(10) && mINFPCEENFN < dFOGOCNBECG.PEKBCFNOMML(8))
			{
				num5 = 8;
			}
			if (Mathf.Abs(gMCCPOAIBHC - dFOGOCNBECG.JIAEBDELEFH(10)) < 25f * num3 && mINFPCEENFN > dFOGOCNBECG.PEKBCFNOMML(10) - 25f * num4 && mINFPCEENFN < dFOGOCNBECG.PEKBCFNOMML(10))
			{
				num5 = 8;
			}
			if (gMCCPOAIBHC > dFOGOCNBECG.JIAEBDELEFH(11) && gMCCPOAIBHC < dFOGOCNBECG.JIAEBDELEFH(13) + 25f * num3 && mINFPCEENFN > dFOGOCNBECG.PEKBCFNOMML(13) && mINFPCEENFN < dFOGOCNBECG.PEKBCFNOMML(11))
			{
				num5 = 11;
			}
			if (Mathf.Abs(gMCCPOAIBHC - dFOGOCNBECG.JIAEBDELEFH(13)) < 25f * num3 && mINFPCEENFN > dFOGOCNBECG.PEKBCFNOMML(13) - 25f * num4 && mINFPCEENFN < dFOGOCNBECG.PEKBCFNOMML(13))
			{
				num5 = 11;
			}
			if (gMCCPOAIBHC > dFOGOCNBECG.JIAEBDELEFH(14) - 35f * num3 && gMCCPOAIBHC < dFOGOCNBECG.JIAEBDELEFH(15) + 35f * num3 && mINFPCEENFN < dFOGOCNBECG.PEKBCFNOMML(15) + 45f * num4)
			{
				num5 = 1;
			}
			if (num5 > 0 && (num5 != LIPNHOMGGHF.ODNKDLGIBCI || LIPNHOMGGHF.CHLJMEPFJOK != 2 || LIPNHOMGGHF.ODOAPLMOJPD == 0 || LIPNHOMGGHF.ODOAPLMOJPD >= 50))
			{
				CHLPMKEGJBJ.DNNPEAOCDOG(CHLPMKEGJBJ.ONLPNAANOAH);
				LIPNHOMGGHF.CHLJMEPFJOK = 2;
				LIPNHOMGGHF.KPLDCACEOPI();
				LIPNHOMGGHF.ODNKDLGIBCI = num5;
				LIPNHOMGGHF.ODOAPLMOJPD = LIPNHOMGGHF.ODNKDLGIBCI;
				LIPNHOMGGHF.ICGNAJFLAHL();
			}
		}
		for (cyc = 1; cyc <= no_cloning_arrows; cyc++)
		{
			if (LIPNHOMGGHF.FKANHDIMMBJ[LIPNHOMGGHF.HOAOLPGEBKJ].AHBNKMMMGFI == 0)
			{
				num2 = 1;
			}
			if (LIPNHOMGGHF.CHLJMEPFJOK == 2 && LIPNHOMGGHF.ODOAPLMOJPD == 0 && LIPNHOMGGHF.PIEMLEPEDFN == 0 && num2 == 0)
			{
				cloneArrow[cyc].SetActive(true);
				if (cyc >= 1 && cyc <= 2)
				{
					cloneArrow[cyc].transform.position = new Vector3(LIPNHOMGGHF.FKANHDIMMBJ[6 + cyc].JGHBIPNIHBK.transform.position.x - 200f * NAEEIFNFBBO.IADPBBEPJKF, LIPNHOMGGHF.FKANHDIMMBJ[6 + cyc].JGHBIPNIHBK.transform.position.y - 75f * NAEEIFNFBBO.PNHIGOBEEBB, 0f);
				}
				else
				{
					cloneArrow[cyc].transform.position = new Vector3(LIPNHOMGGHF.FKANHDIMMBJ[11 - cyc].JGHBIPNIHBK.transform.position.x + 205f * NAEEIFNFBBO.IADPBBEPJKF, LIPNHOMGGHF.FKANHDIMMBJ[11 - cyc].JGHBIPNIHBK.transform.position.y - 75f * NAEEIFNFBBO.PNHIGOBEEBB, 0f);
				}
				float num6 = cloneRequest[cyc];
				if (cloneRequest[cyc] < 0f || cloneRequest[cyc] >= 1f)
				{
					cloneRequest[cyc] += 0.1f;
				}
				if (MOIHOCAMOOE.DJGFBFPPGBC == 0)
				{
					if (HKJOAJOKOIJ.EOOBMIDCKIF > 0f && Mathf.Abs(HKJOAJOKOIJ.GMCCPOAIBHC - cloneArrow[cyc].transform.position.x) < 40f * NAEEIFNFBBO.IADPBBEPJKF && Mathf.Abs(HKJOAJOKOIJ.MINFPCEENFN - cloneArrow[cyc].transform.position.y) < 55f * NAEEIFNFBBO.PNHIGOBEEBB)
					{
						cloneRequest[cyc] += 0.05f;
					}
					if (LIPNHOMGGHF.NNMDEFLLNBF == 7 && cyc == 1 && bJMGCKGNCHO.PNGFDALFGLE >= 1f)
					{
						cloneRequest[cyc] += 0.05f;
					}
					if ((LIPNHOMGGHF.NNMDEFLLNBF == 8 || LIPNHOMGGHF.NNMDEFLLNBF == 9) && cyc == 2 && bJMGCKGNCHO.PNGFDALFGLE >= 1f)
					{
						cloneRequest[cyc] += 0.05f;
					}
					if (LIPNHOMGGHF.NNMDEFLLNBF == 9 && cyc == 3 && bJMGCKGNCHO.EMJMDDNMFFA >= 1f)
					{
						cloneRequest[cyc] += 0.05f;
					}
					if ((LIPNHOMGGHF.NNMDEFLLNBF == 7 || LIPNHOMGGHF.NNMDEFLLNBF == 8) && cyc == 4 && bJMGCKGNCHO.EMJMDDNMFFA >= 1f)
					{
						cloneRequest[cyc] += 0.05f;
					}
				}
				cloneMask[cyc].sizeDelta = new Vector2(cloneMask[cyc].sizeDelta.x, 190f + 380f * cloneRequest[cyc]);
				if (cloneRequest[cyc] >= 1f && num6 < 1f)
				{
					CHLPMKEGJBJ.DNNPEAOCDOG(CHLPMKEGJBJ.DOIEFBGOCPA);
					HKJOAJOKOIJ.LMADDGDMBGB = 10f;
					if (cyc <= 2)
					{
						eMDMDLNJFKP.costume[cyc + 1].GOJJIPDDJPI(eMDMDLNJFKP.costume[cyc], 1);
						dFOGOCNBECG.OEGJEBDBGJA = eMDMDLNJFKP.costume[cyc + 1];
					}
					if (cyc == 3)
					{
						eMDMDLNJFKP.costume[2].GOJJIPDDJPI(eMDMDLNJFKP.costume[3], 1);
						dFOGOCNBECG.OEGJEBDBGJA = eMDMDLNJFKP.costume[2];
					}
					if (cyc == 4)
					{
						eMDMDLNJFKP.costume[1].GOJJIPDDJPI(eMDMDLNJFKP.costume[2], 1);
						dFOGOCNBECG.OEGJEBDBGJA = eMDMDLNJFKP.costume[1];
					}
					for (limb = 1; limb <= PFKAPGFJKHH.EFEBBMDJMEE; limb++)
					{
						if (dFOGOCNBECG.OEGJEBDBGJA.IEKNFILBIOD(limb) == 0)
						{
							PFKAPGFJKHH.FOKAFJLHDOD[limb] = 99;
						}
					}
					PFKAPGFJKHH.FOKAFJLHDOD[17] = 99;
					GLPGLJAJJOP.CIANHEGIANJ = 1;
					if (cyc == 1)
					{
						LIPNHOMGGHF.NNMDEFLLNBF = 8;
					}
					if (cyc == 2)
					{
						LIPNHOMGGHF.NNMDEFLLNBF = 9;
					}
					if (cyc == 3)
					{
						LIPNHOMGGHF.NNMDEFLLNBF = 8;
					}
					if (cyc == 4)
					{
						LIPNHOMGGHF.NNMDEFLLNBF = 7;
					}
				}
				if (cloneRequest[cyc] > 1.5f)
				{
					cloneRequest[cyc] = -1f;
				}
				if (cloneRequest[cyc] == num6)
				{
					cloneRequest[cyc] = 0f;
				}
			}
			else
			{
				cloneArrow[cyc].SetActive(false);
			}
		}
		LIPNHOMGGHF.KCDNPKLAIEC();
		LIPNHOMGGHF.PIELJFKJFKF();
		n = 0;
		if (trainStat < 0)
		{
			trainStat = 0;
		}
		if (trainStat > 0)
		{
			trainStat = -trainStat;
		}
		if (LIPNHOMGGHF.CHLJMEPFJOK == 1)
		{
			for (n = 1; n <= 6; n++)
			{
				if (NAEEIFNFBBO.CBMHGKFFHJE > 0)
				{
					LIPNHOMGGHF.FKANHDIMMBJ[1].AHBNKMMMGFI = 0;
					LIPNHOMGGHF.FKANHDIMMBJ[6].AHBNKMMMGFI = 0;
				}
				float num7 = eMDMDLNJFKP.stat[n];
				if (LIPNHOMGGHF.FKANHDIMMBJ[n].BPJFLJPKKJK == 6)
				{
					if (LIPNHOMGGHF.FKANHDIMMBJ[n].CLMDCNDEBGD != 0f && eMDMDLNJFKP.health > 0f)
					{
						trainStat = n;
						eMDMDLNJFKP.PCDGNPANFBI(n);
						dFOGOCNBECG.HLGALFAGDGC = eMDMDLNJFKP.health * 100f;
						dFOGOCNBECG.DDGDGJAKPIA = eMDMDLNJFKP.health;
						if (Mathf.RoundToInt(eMDMDLNJFKP.stat[n]) > Mathf.RoundToInt(num7))
						{
							LIPNHOMGGHF.FKANHDIMMBJ[n].EGBPCKEKLBF = 1.1f;
						}
					}
					LIPNHOMGGHF.FKANHDIMMBJ[n].FFCNPGPALPD = Mathf.RoundToInt(eMDMDLNJFKP.stat[n]).ToString("0") + "%";
				}
				else
				{
					eMDMDLNJFKP.stat[n] = LIPNHOMGGHF.FKANHDIMMBJ[n].ODONMLDCHHF(eMDMDLNJFKP.stat[n], 1f, 5f, 50f, 99f, 0);
					if (LIPNHOMGGHF.BCKLOCJPIMD == 3)
					{
						while (eMDMDLNJFKP.stat[n] > num7 && eMDMDLNJFKP.stat[n] > eMDMDLNJFKP.oldStat[n] && eMDMDLNJFKP.stat[2] + eMDMDLNJFKP.stat[3] + eMDMDLNJFKP.stat[4] + eMDMDLNJFKP.stat[5] > 280f)
						{
							eMDMDLNJFKP.stat[n] -= 1f;
						}
					}
					LIPNHOMGGHF.FKANHDIMMBJ[n].FFCNPGPALPD = Mathf.RoundToInt(eMDMDLNJFKP.stat[n]).ToString("0") + "%";
				}
			}
			n = 7;
			if (NAEEIFNFBBO.CBMHGKFFHJE > 0 && eMDMDLNJFKP.agreement == 3)
			{
				LIPNHOMGGHF.FKANHDIMMBJ[n].AHBNKMMMGFI = 0;
			}
			if (LIPNHOMGGHF.FKANHDIMMBJ[n].CLMDCNDEBGD != 0f && LIPNHOMGGHF.FKANHDIMMBJ[n].AHBNKMMMGFI > 0 && HKJOAJOKOIJ.LMADDGDMBGB == 0f)
			{
				CHLPMKEGJBJ.DNNPEAOCDOG(CHLPMKEGJBJ.ONLPNAANOAH, 0f, 0.5f);
				HKJOAJOKOIJ.LMADDGDMBGB = 5f;
				MOIHOCAMOOE.NICJHOIIPBK(n);
				GLPGLJAJJOP.CIANHEGIANJ = 1;
			}
			eMDMDLNJFKP.name = MOIHOCAMOOE.MLHCMOGEHDG(n, eMDMDLNJFKP.name);
			if (MOIHOCAMOOE.GAHGPNAADHF == n)
			{
				LIPNHOMGGHF.FKANHDIMMBJ[n].FFCNPGPALPD = "> " + eMDMDLNJFKP.name + " <";
			}
			else
			{
				LIPNHOMGGHF.FKANHDIMMBJ[n].FFCNPGPALPD = eMDMDLNJFKP.name;
			}
			n = 8;
			if (NAEEIFNFBBO.CBMHGKFFHJE > 0 && eMDMDLNJFKP.agreement == 6)
			{
				LIPNHOMGGHF.FKANHDIMMBJ[n].AHBNKMMMGFI = 0;
				LIPNHOMGGHF.FKANHDIMMBJ[n + 1].AHBNKMMMGFI = 0;
				LIPNHOMGGHF.FKANHDIMMBJ[n + 2].AHBNKMMMGFI = 0;
				LIPNHOMGGHF.FKANHDIMMBJ[n + 3].AHBNKMMMGFI = 0;
			}
			eMDMDLNJFKP.music = Mathf.RoundToInt(LIPNHOMGGHF.FKANHDIMMBJ[n].ODONMLDCHHF(eMDMDLNJFKP.music, 1f, 10f, 0f, CHLPMKEGJBJ.NABPGAFNBMP, 1));
			if (LIPNHOMGGHF.FKANHDIMMBJ[n].BPJFLJPKKJK == 3)
			{
				LIPNHOMGGHF.FKANHDIMMBJ[n].FFCNPGPALPD = eMDMDLNJFKP.music.ToString();
			}
			n = 9;
			eMDMDLNJFKP.musicSpeed = LIPNHOMGGHF.FKANHDIMMBJ[n].ODONMLDCHHF(eMDMDLNJFKP.musicSpeed, 0.01f, 10f, 0.7f, 1.2f, 0);
			LIPNHOMGGHF.FKANHDIMMBJ[n].FFCNPGPALPD = (eMDMDLNJFKP.musicSpeed * 100f).ToString("0") + "%";
			if ((LIPNHOMGGHF.NNMDEFLLNBF == n || LIPNHOMGGHF.NNMDEFLLNBF == n - 1) && CHLPMKEGJBJ.CNNKEACKKCD != eMDMDLNJFKP.music)
			{
				if (CHLPMKEGJBJ.CNNKEACKKCD == CHLPMKEGJBJ.GEDDILDLILI)
				{
					Debug.Log((object)("Interrupting main theme at " + CHLPMKEGJBJ.OGCBMJIIKPP.time));
					CHLPMKEGJBJ.GFJDCNMOMKD = CHLPMKEGJBJ.OGCBMJIIKPP.time;
				}
				CHLPMKEGJBJ.DGAGLLKPNJB(eMDMDLNJFKP.music, eMDMDLNJFKP.musicSpeed, (CHLPMKEGJBJ.FGFOLDGNLND + CHLPMKEGJBJ.LPEEMOBBPDE) / 2f);
			}
			if (LIPNHOMGGHF.NNMDEFLLNBF == n)
			{
				CHLPMKEGJBJ.OGCBMJIIKPP.pitch = eMDMDLNJFKP.musicSpeed;
			}
			n = 10;
			eMDMDLNJFKP.light = Mathf.RoundToInt(LIPNHOMGGHF.FKANHDIMMBJ[n].ODONMLDCHHF(eMDMDLNJFKP.light, 1f, 10f, World.lightsMin, World.lightsMax, 1));
			LIPNHOMGGHF.FKANHDIMMBJ[n].FFCNPGPALPD = World.AAHLEKMEGKL(eMDMDLNJFKP.light);
			n = 11;
			eMDMDLNJFKP.pyro = Mathf.RoundToInt(LIPNHOMGGHF.FKANHDIMMBJ[n].ODONMLDCHHF(eMDMDLNJFKP.pyro, 1f, 10f, -1f, 3f, 1));
			if (eMDMDLNJFKP.pyro == -1)
			{
				LIPNHOMGGHF.FKANHDIMMBJ[n].FFCNPGPALPD = "Full Works";
			}
			if (eMDMDLNJFKP.pyro == 0)
			{
				LIPNHOMGGHF.FKANHDIMMBJ[n].FFCNPGPALPD = "None";
			}
			if (eMDMDLNJFKP.pyro == 1)
			{
				LIPNHOMGGHF.FKANHDIMMBJ[n].FFCNPGPALPD = "Fireworks";
			}
			if (eMDMDLNJFKP.pyro == 2)
			{
				LIPNHOMGGHF.FKANHDIMMBJ[n].FFCNPGPALPD = "Fountains";
			}
			if (eMDMDLNJFKP.pyro == 3)
			{
				LIPNHOMGGHF.FKANHDIMMBJ[n].FFCNPGPALPD = "Smoke";
			}
			n = 12;
			if (NAEEIFNFBBO.CBMHGKFFHJE > 0 && eMDMDLNJFKP.agreement == 10)
			{
				LIPNHOMGGHF.FKANHDIMMBJ[n].AHBNKMMMGFI = 0;
			}
			LIPNHOMGGHF.FKANHDIMMBJ[n].NNMDEFLLNBF = Mathf.RoundToInt(LIPNHOMGGHF.FKANHDIMMBJ[n].ODONMLDCHHF(LIPNHOMGGHF.FKANHDIMMBJ[n].NNMDEFLLNBF, 1f, 10f, 0f, LIPNHOMGGHF.FKANHDIMMBJ[n].BLCPKGPIJAI.Length - 1, 1));
			LIPNHOMGGHF.FKANHDIMMBJ[n].FFCNPGPALPD = LIPNHOMGGHF.FKANHDIMMBJ[n].LAHOEGFGONO[LIPNHOMGGHF.FKANHDIMMBJ[n].NNMDEFLLNBF];
			eMDMDLNJFKP.prop = LIPNHOMGGHF.FKANHDIMMBJ[n].BLCPKGPIJAI[LIPNHOMGGHF.FKANHDIMMBJ[n].NNMDEFLLNBF];
		}
		else
		{
			if (CHLPMKEGJBJ.CNNKEACKKCD != CHLPMKEGJBJ.GEDDILDLILI)
			{
				Debug.Log((object)("Restoring main theme to " + CHLPMKEGJBJ.GFJDCNMOMKD));
				CHLPMKEGJBJ.DGAGLLKPNJB(CHLPMKEGJBJ.GEDDILDLILI, 1f, CHLPMKEGJBJ.FGFOLDGNLND);
				CHLPMKEGJBJ.OGCBMJIIKPP.time = CHLPMKEGJBJ.GFJDCNMOMKD;
			}
			CHLPMKEGJBJ.OGCBMJIIKPP.pitch = 1f;
		}
		if (LIPNHOMGGHF.CHLJMEPFJOK == 2)
		{
			if (LIPNHOMGGHF.ODOAPLMOJPD == 0)
			{
				for (n = 7; n <= 9; n++)
				{
					if (LIPNHOMGGHF.FKANHDIMMBJ[n].CLMDCNDEBGD != 0f && LIPNHOMGGHF.PIEMLEPEDFN == 0 && LIPNHOMGGHF.FKANHDIMMBJ[n].LJJINGNDEJN() == 0)
					{
						CHLPMKEGJBJ.DNNPEAOCDOG(CHLPMKEGJBJ.PAJJMPLBDPL, 1f);
						LIPNHOMGGHF.PIEMLEPEDFN = 1;
					}
				}
				if (LIPNHOMGGHF.NNMDEFLLNBF >= 7 && LIPNHOMGGHF.NNMDEFLLNBF <= 9 && dFOGOCNBECG.OEGJEBDBGJA.id != LIPNHOMGGHF.NNMDEFLLNBF - 6)
				{
					dFOGOCNBECG.OEGJEBDBGJA = eMDMDLNJFKP.costume[LIPNHOMGGHF.NNMDEFLLNBF - 6];
				}
				if (LIPNHOMGGHF.PIEMLEPEDFN >= 5)
				{
					LIPNHOMGGHF.MGMFGCBPODA[LIPNHOMGGHF.CHLJMEPFJOK] = LIPNHOMGGHF.NNMDEFLLNBF;
					LIPNHOMGGHF.ODOAPLMOJPD = 50;
					LIPNHOMGGHF.ICGNAJFLAHL();
					LIPNHOMGGHF.NNMDEFLLNBF = 7;
				}
				n = 10;
				eMDMDLNJFKP.costumeChange = Mathf.RoundToInt(LIPNHOMGGHF.FKANHDIMMBJ[n].ODONMLDCHHF(eMDMDLNJFKP.costumeChange, 1f, 10f, 0f, 1f, 1));
				if (eMDMDLNJFKP.costumeChange == 0)
				{
					LIPNHOMGGHF.FKANHDIMMBJ[n].FFCNPGPALPD = "Before Entrance";
				}
				if (eMDMDLNJFKP.costumeChange == 1)
				{
					LIPNHOMGGHF.FKANHDIMMBJ[n].FFCNPGPALPD = "During Entrance";
				}
			}
			if (LIPNHOMGGHF.ODOAPLMOJPD == 50)
			{
				for (n = 7; n <= 12; n++)
				{
					if (LIPNHOMGGHF.FKANHDIMMBJ[n].CLMDCNDEBGD != 0f && LIPNHOMGGHF.PIEMLEPEDFN == 0 && LIPNHOMGGHF.FKANHDIMMBJ[n].LJJINGNDEJN() == 0)
					{
						CHLPMKEGJBJ.DNNPEAOCDOG(CHLPMKEGJBJ.PAJJMPLBDPL, 1f);
						LIPNHOMGGHF.PIEMLEPEDFN = 1;
					}
				}
				if (LIPNHOMGGHF.PIEMLEPEDFN >= 5)
				{
					if (LIPNHOMGGHF.NNMDEFLLNBF == 7)
					{
						LIPNHOMGGHF.MGMFGCBPODA[LIPNHOMGGHF.CHLJMEPFJOK] = LIPNHOMGGHF.NNMDEFLLNBF;
						LIPNHOMGGHF.ODNKDLGIBCI = 17;
						LIPNHOMGGHF.ODOAPLMOJPD = LIPNHOMGGHF.ODNKDLGIBCI;
						LIPNHOMGGHF.ICGNAJFLAHL();
					}
					if (LIPNHOMGGHF.NNMDEFLLNBF == 8)
					{
						LIPNHOMGGHF.MGMFGCBPODA[LIPNHOMGGHF.CHLJMEPFJOK] = LIPNHOMGGHF.NNMDEFLLNBF;
						LIPNHOMGGHF.ODNKDLGIBCI = 3;
						LIPNHOMGGHF.ODOAPLMOJPD = LIPNHOMGGHF.ODNKDLGIBCI;
						LIPNHOMGGHF.ICGNAJFLAHL();
					}
					if (LIPNHOMGGHF.NNMDEFLLNBF == 9)
					{
						LIPNHOMGGHF.MGMFGCBPODA[LIPNHOMGGHF.CHLJMEPFJOK] = LIPNHOMGGHF.NNMDEFLLNBF;
						LIPNHOMGGHF.ODNKDLGIBCI = 2;
						LIPNHOMGGHF.ODOAPLMOJPD = LIPNHOMGGHF.ODNKDLGIBCI;
						LIPNHOMGGHF.ICGNAJFLAHL();
					}
					if (LIPNHOMGGHF.NNMDEFLLNBF == 10)
					{
						LIPNHOMGGHF.MGMFGCBPODA[LIPNHOMGGHF.CHLJMEPFJOK] = LIPNHOMGGHF.NNMDEFLLNBF;
						LIPNHOMGGHF.ODNKDLGIBCI = 8;
						LIPNHOMGGHF.ODOAPLMOJPD = LIPNHOMGGHF.ODNKDLGIBCI;
						LIPNHOMGGHF.ICGNAJFLAHL();
					}
					if (LIPNHOMGGHF.NNMDEFLLNBF == 11)
					{
						LIPNHOMGGHF.MGMFGCBPODA[LIPNHOMGGHF.CHLJMEPFJOK] = LIPNHOMGGHF.NNMDEFLLNBF;
						LIPNHOMGGHF.ODNKDLGIBCI = 11;
						LIPNHOMGGHF.ODOAPLMOJPD = LIPNHOMGGHF.ODNKDLGIBCI;
						LIPNHOMGGHF.ICGNAJFLAHL();
					}
					if (LIPNHOMGGHF.NNMDEFLLNBF == 12)
					{
						LIPNHOMGGHF.MGMFGCBPODA[LIPNHOMGGHF.CHLJMEPFJOK] = LIPNHOMGGHF.NNMDEFLLNBF;
						LIPNHOMGGHF.ODNKDLGIBCI = 1;
						LIPNHOMGGHF.ODOAPLMOJPD = LIPNHOMGGHF.ODNKDLGIBCI;
						LIPNHOMGGHF.ICGNAJFLAHL();
					}
				}
			}
			if (LIPNHOMGGHF.ODOAPLMOJPD == 0 || LIPNHOMGGHF.ODOAPLMOJPD == 50)
			{
				if (NAEEIFNFBBO.CBMHGKFFHJE > 0 && LIPNHOMGGHF.BCKLOCJPIMD != 3)
				{
					for (n = 1; n <= 6; n++)
					{
						LIPNHOMGGHF.FKANHDIMMBJ[n].AHBNKMMMGFI = 0;
					}
				}
				n = 1;
				eMDMDLNJFKP.gender = Mathf.RoundToInt(LIPNHOMGGHF.FKANHDIMMBJ[n].ODONMLDCHHF(eMDMDLNJFKP.gender, 1f, 20f, 0f, 1f, 1));
				if (eMDMDLNJFKP.gender == 1)
				{
					LIPNHOMGGHF.FKANHDIMMBJ[n].FFCNPGPALPD = "Female";
				}
				else
				{
					LIPNHOMGGHF.FKANHDIMMBJ[n].FFCNPGPALPD = "Male";
				}
				if (LIPNHOMGGHF.FKANHDIMMBJ[n].HPHPNJIGCDC != 0)
				{
					PFKAPGFJKHH.FOKAFJLHDOD[1] = 100;
					PFKAPGFJKHH.FOKAFJLHDOD[2] = 100;
					PFKAPGFJKHH.FOKAFJLHDOD[14] = 100;
					PFKAPGFJKHH.FOKAFJLHDOD[15] = 100;
					PFKAPGFJKHH.FOKAFJLHDOD[16] = 0;
					PFKAPGFJKHH.FOKAFJLHDOD[10] = 0;
					PFKAPGFJKHH.FOKAFJLHDOD[13] = 0;
					dFOGOCNBECG.CAOJENFCEPF();
				}
				int num8 = 18;
				if (eMDMDLNJFKP.age < num8)
				{
					num8 = eMDMDLNJFKP.age;
				}
				if (NAEEIFNFBBO.GAABAPFHBPM == 0)
				{
					num8 = 1;
				}
				n = 2;
				eMDMDLNJFKP.age = Mathf.RoundToInt(LIPNHOMGGHF.FKANHDIMMBJ[n].ODONMLDCHHF(eMDMDLNJFKP.age, 1f, 10f, num8, 99f, 0));
				LIPNHOMGGHF.FKANHDIMMBJ[n].FFCNPGPALPD = eMDMDLNJFKP.KKONGLJPBAG().ToString();
				if (LIPNHOMGGHF.FKANHDIMMBJ[n].HPHPNJIGCDC != 0)
				{
					dFOGOCNBECG.JNLAJNFCDHA = eMDMDLNJFKP.height * eMDMDLNJFKP.BKDJPJKGHMD();
					dFOGOCNBECG.PCNHIIPBNEK[0].transform.localScale = new Vector3(dFOGOCNBECG.JNLAJNFCDHA, dFOGOCNBECG.JNLAJNFCDHA, dFOGOCNBECG.JNLAJNFCDHA);
					eMDMDLNJFKP.headSize = eMDMDLNJFKP.PIMDNGJLDLM();
					dFOGOCNBECG.PCNHIIPBNEK[3].transform.localScale = new Vector3(0.935f * eMDMDLNJFKP.headSize, 0.935f * eMDMDLNJFKP.headSize, eMDMDLNJFKP.headSize);
					val = dFOGOCNBECG.PCNHIIPBNEK[3].transform.localScale;
					Debug.Log((object)("Rescaling head to " + ((object)(Vector3)(ref val)).ToString()));
				}
				n = 3;
				eMDMDLNJFKP.height = LIPNHOMGGHF.FKANHDIMMBJ[n].ODONMLDCHHF(eMDMDLNJFKP.height, 0.01f, 10f, 0.8f, 1.2f, 0);
				LIPNHOMGGHF.FKANHDIMMBJ[n].FFCNPGPALPD = eMDMDLNJFKP.DBAHDHJBCLN();
				if (LIPNHOMGGHF.FKANHDIMMBJ[n].HPHPNJIGCDC != 0)
				{
					dFOGOCNBECG.JNLAJNFCDHA = eMDMDLNJFKP.height * eMDMDLNJFKP.BKDJPJKGHMD();
					dFOGOCNBECG.PCNHIIPBNEK[0].transform.localScale = new Vector3(dFOGOCNBECG.JNLAJNFCDHA, dFOGOCNBECG.JNLAJNFCDHA, dFOGOCNBECG.JNLAJNFCDHA);
				}
				n = 4;
				eMDMDLNJFKP.bodyMass = LIPNHOMGGHF.FKANHDIMMBJ[n].ODONMLDCHHF(eMDMDLNJFKP.bodyMass, 5f, 10f, -100f, 100f, 0);
				LIPNHOMGGHF.FKANHDIMMBJ[n].FFCNPGPALPD = eMDMDLNJFKP.LFEPPKMEOEM();
				if (LIPNHOMGGHF.FKANHDIMMBJ[n].HPHPNJIGCDC != 0)
				{
					eMDMDLNJFKP.armMass = eMDMDLNJFKP.bodyMass + eMDMDLNJFKP.muscleMass;
					dFOGOCNBECG.CAOJENFCEPF();
				}
				n = 5;
				eMDMDLNJFKP.muscleMass = LIPNHOMGGHF.FKANHDIMMBJ[n].ODONMLDCHHF(eMDMDLNJFKP.muscleMass, 5f, 10f, 0f, 100f, 0);
				LIPNHOMGGHF.FKANHDIMMBJ[n].FFCNPGPALPD = eMDMDLNJFKP.LFEPPKMEOEM();
				if (LIPNHOMGGHF.FKANHDIMMBJ[n].HPHPNJIGCDC != 0)
				{
					eMDMDLNJFKP.armMass = eMDMDLNJFKP.bodyMass + eMDMDLNJFKP.muscleMass;
					dFOGOCNBECG.CAOJENFCEPF();
				}
				n = 6;
				eMDMDLNJFKP.armMass = LIPNHOMGGHF.FKANHDIMMBJ[n].ODONMLDCHHF(eMDMDLNJFKP.armMass, 5f, 10f, -100f, 100f, 0);
				LIPNHOMGGHF.FKANHDIMMBJ[n].FFCNPGPALPD = eMDMDLNJFKP.LFEPPKMEOEM();
				if (LIPNHOMGGHF.FKANHDIMMBJ[n].HPHPNJIGCDC != 0)
				{
					dFOGOCNBECG.CAOJENFCEPF();
				}
				eMDMDLNJFKP.voice = eMDMDLNJFKP.MAFAKOFAFCG();
			}
			if (LIPNHOMGGHF.ODOAPLMOJPD == 1)
			{
				dFOGOCNBECG.OEGJEBDBGJA.BBHNMPNMEPJ(dFOGOCNBECG, 1, 1, 0);
				dFOGOCNBECG.OEGJEBDBGJA.FPLMFAFCKBL(dFOGOCNBECG, 2, 1, 1);
				dFOGOCNBECG.OEGJEBDBGJA.FPLMFAFCKBL(dFOGOCNBECG, 3, 25, -PFKAPGFJKHH.BKMPEAALEEM);
				if (dFOGOCNBECG.OEGJEBDBGJA.texture[25] > 0)
				{
					LIPNHOMGGHF.FKANHDIMMBJ[3].FFCNPGPALPD = "Pattern " + LIPNHOMGGHF.FKANHDIMMBJ[3].FFCNPGPALPD;
				}
				if (dFOGOCNBECG.OEGJEBDBGJA.texture[25] < 0)
				{
					LIPNHOMGGHF.FKANHDIMMBJ[3].FFCNPGPALPD = "Kneepad " + Mathf.Abs(dFOGOCNBECG.OEGJEBDBGJA.texture[25]) + " / " + PFKAPGFJKHH.BKMPEAALEEM;
				}
				dFOGOCNBECG.OEGJEBDBGJA.FPLMFAFCKBL(dFOGOCNBECG, 4, 26, -PFKAPGFJKHH.BKMPEAALEEM, -1);
				if (dFOGOCNBECG.OEGJEBDBGJA.texture[26] > 0)
				{
					LIPNHOMGGHF.FKANHDIMMBJ[4].FFCNPGPALPD = "Pattern " + LIPNHOMGGHF.FKANHDIMMBJ[4].FFCNPGPALPD;
				}
				if (dFOGOCNBECG.OEGJEBDBGJA.texture[26] < 0)
				{
					LIPNHOMGGHF.FKANHDIMMBJ[4].FFCNPGPALPD = "Kneepad " + Mathf.Abs(dFOGOCNBECG.OEGJEBDBGJA.texture[26]) + " / " + PFKAPGFJKHH.BKMPEAALEEM;
				}
				n = 5;
				limb = 14;
				dFOGOCNBECG.OEGJEBDBGJA.FPLMFAFCKBL(dFOGOCNBECG, n, limb, -PFKAPGFJKHH.ABKAOIHDJPA);
				if (dFOGOCNBECG.OEGJEBDBGJA.texture[limb] == 0)
				{
					LIPNHOMGGHF.FKANHDIMMBJ[n].FFCNPGPALPD = "Default";
				}
				if (dFOGOCNBECG.OEGJEBDBGJA.texture[limb] == -1)
				{
					LIPNHOMGGHF.FKANHDIMMBJ[n].FFCNPGPALPD = "Bare Feet";
				}
				if (dFOGOCNBECG.OEGJEBDBGJA.texture[limb] == -2)
				{
					LIPNHOMGGHF.FKANHDIMMBJ[n].FFCNPGPALPD = "White Ankle Wrap";
				}
				if (dFOGOCNBECG.OEGJEBDBGJA.texture[limb] == -3)
				{
					LIPNHOMGGHF.FKANHDIMMBJ[n].FFCNPGPALPD = "Black Ankle Wrap";
				}
				dFOGOCNBECG.OEGJEBDBGJA.FPLMFAFCKBL(dFOGOCNBECG, 6, 27, 0);
				n = 7;
				limb = 1;
				dFOGOCNBECG.OEGJEBDBGJA.PJFCKKGFNCC(dFOGOCNBECG, n, limb, 0);
				if (dFOGOCNBECG.OEGJEBDBGJA.shape[limb] == 0)
				{
					LIPNHOMGGHF.FKANHDIMMBJ[n].FFCNPGPALPD = "Tight";
				}
				if (dFOGOCNBECG.OEGJEBDBGJA.shape[limb] == 1)
				{
					LIPNHOMGGHF.FKANHDIMMBJ[n].FFCNPGPALPD = "Untucked";
				}
				if (dFOGOCNBECG.OEGJEBDBGJA.shape[limb] == 2)
				{
					LIPNHOMGGHF.FKANHDIMMBJ[n].FFCNPGPALPD = "Baggy";
				}
				if (dFOGOCNBECG.OEGJEBDBGJA.shape[limb] == 3)
				{
					LIPNHOMGGHF.FKANHDIMMBJ[n].FFCNPGPALPD = "Skirt";
				}
				if (dFOGOCNBECG.OEGJEBDBGJA.shape[limb] == 4)
				{
					LIPNHOMGGHF.FKANHDIMMBJ[n].FFCNPGPALPD = "Shorts";
				}
				n = 8;
				if (dFOGOCNBECG.OEGJEBDBGJA.shape[1] == 3 || dFOGOCNBECG.OEGJEBDBGJA.shape[1] == 4)
				{
					LIPNHOMGGHF.FKANHDIMMBJ[n].AHBNKMMMGFI = 1;
				}
				else
				{
					LIPNHOMGGHF.FKANHDIMMBJ[n].AHBNKMMMGFI = 0;
				}
				dFOGOCNBECG.OEGJEBDBGJA.shape[4] = Mathf.RoundToInt(LIPNHOMGGHF.FKANHDIMMBJ[n].ODONMLDCHHF(dFOGOCNBECG.OEGJEBDBGJA.shape[4], 1f, 10f, 70f, 110f, 0));
				LIPNHOMGGHF.FKANHDIMMBJ[n].FFCNPGPALPD = dFOGOCNBECG.OEGJEBDBGJA.shape[4].ToString("0") + "%";
				if (LIPNHOMGGHF.FKANHDIMMBJ[n].HPHPNJIGCDC != 0)
				{
					dFOGOCNBECG.PCNHIIPBNEK[4].transform.Find("R_Short").localScale = new Vector3(1.02f, 1.02f, 0.009434f * (float)dFOGOCNBECG.OEGJEBDBGJA.shape[4]);
					dFOGOCNBECG.PCNHIIPBNEK[6].transform.Find("L_Short").localScale = new Vector3(1.02f, 1.02f, 0.01f * (float)dFOGOCNBECG.OEGJEBDBGJA.shape[4]);
				}
			}
			if (LIPNHOMGGHF.ODOAPLMOJPD == 2)
			{
				n = 1;
				limb = 2;
				dFOGOCNBECG.OEGJEBDBGJA.BBHNMPNMEPJ(dFOGOCNBECG, n, limb, -PFKAPGFJKHH.DAKBNPKLNGC);
				if (dFOGOCNBECG.OEGJEBDBGJA.flesh[limb] > 0)
				{
					LIPNHOMGGHF.FKANHDIMMBJ[n].FFCNPGPALPD = "Male " + LIPNHOMGGHF.FKANHDIMMBJ[n].FFCNPGPALPD;
				}
				if (dFOGOCNBECG.OEGJEBDBGJA.flesh[limb] < 0)
				{
					LIPNHOMGGHF.FKANHDIMMBJ[n].FFCNPGPALPD = "Female " + Mathf.Abs(dFOGOCNBECG.OEGJEBDBGJA.flesh[limb]) + " / " + PFKAPGFJKHH.DAKBNPKLNGC;
				}
				dFOGOCNBECG.OEGJEBDBGJA.FPLMFAFCKBL(dFOGOCNBECG, 2, 2, 1);
				dFOGOCNBECG.OEGJEBDBGJA.FPLMFAFCKBL(dFOGOCNBECG, 3, 23, 0);
				dFOGOCNBECG.OEGJEBDBGJA.FPLMFAFCKBL(dFOGOCNBECG, 4, 24, 0);
				dFOGOCNBECG.OEGJEBDBGJA.FPLMFAFCKBL(dFOGOCNBECG, 5, 16, 0);
				n = 6;
				limb = 2;
				dFOGOCNBECG.OEGJEBDBGJA.PJFCKKGFNCC(dFOGOCNBECG, n, limb, 0);
				if (dFOGOCNBECG.OEGJEBDBGJA.shape[limb] > 0)
				{
					LIPNHOMGGHF.FKANHDIMMBJ[n].FFCNPGPALPD = "Baggy";
				}
				else
				{
					LIPNHOMGGHF.FKANHDIMMBJ[n].FFCNPGPALPD = "Tight";
				}
			}
			if (LIPNHOMGGHF.ODOAPLMOJPD == 3)
			{
				n = 1;
				limb = 3;
				dFOGOCNBECG.OEGJEBDBGJA.FPLMFAFCKBL(dFOGOCNBECG, n, limb, -PFKAPGFJKHH.GFKAKKGLBOI);
				if (dFOGOCNBECG.OEGJEBDBGJA.texture[limb] >= 0)
				{
					LIPNHOMGGHF.FKANHDIMMBJ[n].FFCNPGPALPD = "Male " + dFOGOCNBECG.OEGJEBDBGJA.texture[limb] + " / " + PFKAPGFJKHH.BFEEOEOEFPG[limb];
				}
				if (dFOGOCNBECG.OEGJEBDBGJA.texture[limb] < 0)
				{
					LIPNHOMGGHF.FKANHDIMMBJ[n].FFCNPGPALPD = "Female " + Mathf.Abs(dFOGOCNBECG.OEGJEBDBGJA.texture[limb]) + " / " + PFKAPGFJKHH.GFKAKKGLBOI;
				}
				if (PFKAPGFJKHH.HOMMPBNDENO(eMDMDLNJFKP.id, 20) > 0)
				{
					LIPNHOMGGHF.FKANHDIMMBJ[2].AHBNKMMMGFI = 0;
				}
				dFOGOCNBECG.OEGJEBDBGJA.FPLMFAFCKBL(dFOGOCNBECG, 2, 20, 0);
				dFOGOCNBECG.OEGJEBDBGJA.FPLMFAFCKBL(dFOGOCNBECG, 3, 21, 0);
				dFOGOCNBECG.OEGJEBDBGJA.FPLMFAFCKBL(dFOGOCNBECG, 4, 22, 0);
				dFOGOCNBECG.OEGJEBDBGJA.PJFCKKGFNCC(dFOGOCNBECG, 5, 28, 0);
				dFOGOCNBECG.OEGJEBDBGJA.PJFCKKGFNCC(dFOGOCNBECG, 6, 31, 0);
				n = 7;
				limb = 3;
				dFOGOCNBECG.OEGJEBDBGJA.PJFCKKGFNCC(dFOGOCNBECG, n, limb, 1);
				LIPNHOMGGHF.FKANHDIMMBJ[n].FFCNPGPALPD = PFKAPGFJKHH.EPABADLMFDO(dFOGOCNBECG.OEGJEBDBGJA.shape[limb]);
			}
			if (LIPNHOMGGHF.ODOAPLMOJPD == 8 || LIPNHOMGGHF.ODOAPLMOJPD == 11)
			{
				int num9 = 0;
				if (LIPNHOMGGHF.ODOAPLMOJPD == 11)
				{
					num9 = 3;
				}
				dFOGOCNBECG.OEGJEBDBGJA.BBHNMPNMEPJ(dFOGOCNBECG, 1, 8 + num9, 0);
				dFOGOCNBECG.OEGJEBDBGJA.FPLMFAFCKBL(dFOGOCNBECG, 2, 8 + num9, 1);
				n = 3;
				dFOGOCNBECG.OEGJEBDBGJA.FPLMFAFCKBL(dFOGOCNBECG, n, 29 + num9, -PFKAPGFJKHH.BFEEOEOEFPG[30 + num9]);
				if (dFOGOCNBECG.OEGJEBDBGJA.texture[29 + num9] < 0)
				{
					LIPNHOMGGHF.FKANHDIMMBJ[n].FFCNPGPALPD = "Wristband " + Mathf.Abs(dFOGOCNBECG.OEGJEBDBGJA.texture[29 + num9]) + " / " + PFKAPGFJKHH.BFEEOEOEFPG[30 + num9];
				}
				n = 4;
				dFOGOCNBECG.OEGJEBDBGJA.FPLMFAFCKBL(dFOGOCNBECG, n, 30 + num9, -PFKAPGFJKHH.BFEEOEOEFPG[29 + num9]);
				if (dFOGOCNBECG.OEGJEBDBGJA.texture[30 + num9] < 0)
				{
					LIPNHOMGGHF.FKANHDIMMBJ[n].FFCNPGPALPD = "Elbow Pad " + Mathf.Abs(dFOGOCNBECG.OEGJEBDBGJA.texture[30 + num9]) + " / " + PFKAPGFJKHH.BFEEOEOEFPG[29 + num9];
				}
				n = 5;
				limb = 10 + num9;
				dFOGOCNBECG.OEGJEBDBGJA.FPLMFAFCKBL(dFOGOCNBECG, n, limb, -1);
				if (dFOGOCNBECG.OEGJEBDBGJA.texture[limb] < 0)
				{
					LIPNHOMGGHF.FKANHDIMMBJ[n].FFCNPGPALPD = "Boxing";
				}
				n = 6;
				limb = 9 + num9;
				dFOGOCNBECG.OEGJEBDBGJA.PJFCKKGFNCC(dFOGOCNBECG, n, limb, 0);
				if (dFOGOCNBECG.OEGJEBDBGJA.shape[limb] > 0)
				{
					LIPNHOMGGHF.FKANHDIMMBJ[n].FFCNPGPALPD = "Baggy Sleeves";
				}
				else
				{
					LIPNHOMGGHF.FKANHDIMMBJ[n].FFCNPGPALPD = "Tight";
				}
			}
			if (LIPNHOMGGHF.ODOAPLMOJPD == 17)
			{
				if (PFKAPGFJKHH.HOMMPBNDENO(eMDMDLNJFKP.id, 17) > 0)
				{
					for (n = 1; n < LIPNHOMGGHF.HOAOLPGEBKJ; n++)
					{
						LIPNHOMGGHF.FKANHDIMMBJ[n].AHBNKMMMGFI = 0;
					}
				}
				n = 1;
				limb = 17;
				dFOGOCNBECG.OEGJEBDBGJA.PJFCKKGFNCC(dFOGOCNBECG, n, limb, -PFKAPGFJKHH.NLHJDAEKLAB);
				if (dFOGOCNBECG.OEGJEBDBGJA.shape[limb] > 0)
				{
					LIPNHOMGGHF.FKANHDIMMBJ[n].FFCNPGPALPD = "Solid " + dFOGOCNBECG.OEGJEBDBGJA.shape[limb] + " / " + PFKAPGFJKHH.ONGGFJMFJDP[limb];
				}
				if (dFOGOCNBECG.OEGJEBDBGJA.shape[limb] < 0)
				{
					LIPNHOMGGHF.FKANHDIMMBJ[n].FFCNPGPALPD = "Transparent " + Mathf.Abs(dFOGOCNBECG.OEGJEBDBGJA.shape[limb]) + " / " + PFKAPGFJKHH.NLHJDAEKLAB;
				}
				dFOGOCNBECG.OEGJEBDBGJA.flesh[17] = Mathf.RoundToInt(LIPNHOMGGHF.FKANHDIMMBJ[2].ODONMLDCHHF(dFOGOCNBECG.OEGJEBDBGJA.flesh[17], 5f, 10f, 0f, 100f, 0));
				LIPNHOMGGHF.FKANHDIMMBJ[2].FFCNPGPALPD = dFOGOCNBECG.OEGJEBDBGJA.flesh[17].ToString("0") + "%";
				if (LIPNHOMGGHF.FKANHDIMMBJ[2].HPHPNJIGCDC != 0)
				{
					dFOGOCNBECG.EMDMDLNJFKP.GCEIOIMDFPL(dFOGOCNBECG.OEGJEBDBGJA);
					dFOGOCNBECG.HJHADGAGKJD(dFOGOCNBECG.PCNHIIPBNEK[17], 0, dFOGOCNBECG.OEGJEBDBGJA.flesh[17]);
				}
				n = 3;
				limb = 18;
				dFOGOCNBECG.OEGJEBDBGJA.PJFCKKGFNCC(dFOGOCNBECG, n, limb, 0);
				if (dFOGOCNBECG.OEGJEBDBGJA.shape[limb] == 1)
				{
					LIPNHOMGGHF.FKANHDIMMBJ[n].FFCNPGPALPD = "Straight Length";
				}
				if (dFOGOCNBECG.OEGJEBDBGJA.shape[limb] == 2)
				{
					LIPNHOMGGHF.FKANHDIMMBJ[n].FFCNPGPALPD = "Curly Length";
				}
				if (dFOGOCNBECG.OEGJEBDBGJA.shape[limb] == 3)
				{
					LIPNHOMGGHF.FKANHDIMMBJ[n].FFCNPGPALPD = "Tied Length";
				}
				if (dFOGOCNBECG.OEGJEBDBGJA.shape[limb] == 4)
				{
					LIPNHOMGGHF.FKANHDIMMBJ[n].FFCNPGPALPD = "Low Ponytail";
				}
				if (dFOGOCNBECG.OEGJEBDBGJA.shape[limb] == 5)
				{
					LIPNHOMGGHF.FKANHDIMMBJ[n].FFCNPGPALPD = "Middle Ponytail";
				}
				if (dFOGOCNBECG.OEGJEBDBGJA.shape[limb] == 6)
				{
					LIPNHOMGGHF.FKANHDIMMBJ[n].FFCNPGPALPD = "High Ponytail";
				}
				if (dFOGOCNBECG.OEGJEBDBGJA.shape[limb] == 7)
				{
					LIPNHOMGGHF.FKANHDIMMBJ[n].FFCNPGPALPD = "Pig Tails";
				}
				if (dFOGOCNBECG.OEGJEBDBGJA.shape[limb] == 8)
				{
					LIPNHOMGGHF.FKANHDIMMBJ[n].FFCNPGPALPD = "Bun";
				}
				n = 4;
				limb = 17;
				dFOGOCNBECG.OEGJEBDBGJA.FPLMFAFCKBL(dFOGOCNBECG, n, limb, -PFKAPGFJKHH.MHOGCFLJEFN);
				if (dFOGOCNBECG.OEGJEBDBGJA.texture[limb] >= 0)
				{
					LIPNHOMGGHF.FKANHDIMMBJ[n].FFCNPGPALPD = "Solid " + dFOGOCNBECG.OEGJEBDBGJA.texture[limb] + " / " + PFKAPGFJKHH.BFEEOEOEFPG[limb];
				}
				if (dFOGOCNBECG.OEGJEBDBGJA.texture[limb] < 0)
				{
					LIPNHOMGGHF.FKANHDIMMBJ[n].FFCNPGPALPD = "Transparent " + Mathf.Abs(dFOGOCNBECG.OEGJEBDBGJA.texture[limb]) + " / " + PFKAPGFJKHH.MHOGCFLJEFN;
				}
				dFOGOCNBECG.OEGJEBDBGJA.FPLMFAFCKBL(dFOGOCNBECG, 5, 19, 0);
				n = 6;
				PFKAPGFJKHH.JFBMPJEABFE = Mathf.RoundToInt(LIPNHOMGGHF.FKANHDIMMBJ[n].ODONMLDCHHF(PFKAPGFJKHH.JFBMPJEABFE, 1f, 10f, 0f, 1f, 1));
				if (PFKAPGFJKHH.JFBMPJEABFE > 0)
				{
					LIPNHOMGGHF.FKANHDIMMBJ[n].FFCNPGPALPD = "Apply To All";
				}
				else
				{
					LIPNHOMGGHF.FKANHDIMMBJ[n].FFCNPGPALPD = "Per Costume";
				}
			}
		}
		if (LIPNHOMGGHF.CHLJMEPFJOK == 3 && LIPNHOMGGHF.ODOAPLMOJPD >= 0)
		{
			if (LIPNHOMGGHF.ODOAPLMOJPD == 0 && NAEEIFNFBBO.CBMHGKFFHJE > 0)
			{
				if (eMDMDLNJFKP.agreement == 7)
				{
					LIPNHOMGGHF.FKANHDIMMBJ[1].AHBNKMMMGFI = 0;
					LIPNHOMGGHF.FKANHDIMMBJ[2].AHBNKMMMGFI = 0;
				}
				if (eMDMDLNJFKP.agreement == 8)
				{
					LIPNHOMGGHF.FKANHDIMMBJ[3].AHBNKMMMGFI = 0;
					LIPNHOMGGHF.FKANHDIMMBJ[4].AHBNKMMMGFI = 0;
					LIPNHOMGGHF.FKANHDIMMBJ[5].AHBNKMMMGFI = 0;
				}
				if (eMDMDLNJFKP.agreement == 5)
				{
					LIPNHOMGGHF.FKANHDIMMBJ[6].AHBNKMMMGFI = 0;
				}
			}
			if (LIPNHOMGGHF.ODOAPLMOJPD == 6 && (LIPNHOMGGHF.NNMDEFLLNBF == 5 || LIPNHOMGGHF.NNMDEFLLNBF == 7))
			{
				n = 5;
				eMDMDLNJFKP.stance = Mathf.RoundToInt(LIPNHOMGGHF.FKANHDIMMBJ[n].ODONMLDCHHF(eMDMDLNJFKP.stance, 1f, 10f, 0f, 7f, 1));
				if (LIPNHOMGGHF.FKANHDIMMBJ[n].HPHPNJIGCDC != 0)
				{
					dFOGOCNBECG.EILHAANBNDF = eMDMDLNJFKP.stance;
				}
				LIPNHOMGGHF.FKANHDIMMBJ[n].FFCNPGPALPD = MBLIOKEDHHB.NBOFFKEAILK(eMDMDLNJFKP.stance);
				n = 7;
				eMDMDLNJFKP.tauntHandshake = Mathf.RoundToInt(LIPNHOMGGHF.FKANHDIMMBJ[n].ODONMLDCHHF(eMDMDLNJFKP.tauntHandshake, 1f, 10f, 0f, 5f, 1));
				LIPNHOMGGHF.FKANHDIMMBJ[n].FFCNPGPALPD = MBLIOKEDHHB.EHHEOICHNME(eMDMDLNJFKP.tauntHandshake);
			}
			else
			{
				for (n = 1; n <= LIPNHOMGGHF.HOAOLPGEBKJ; n++)
				{
					if (LIPNHOMGGHF.FKANHDIMMBJ[n].CLMDCNDEBGD != 0f && LIPNHOMGGHF.PIEMLEPEDFN == 0)
					{
						if (LIPNHOMGGHF.FKANHDIMMBJ[n].AHBNKMMMGFI > 0)
						{
							if (LIPNHOMGGHF.ODOAPLMOJPD == 0)
							{
								CHLPMKEGJBJ.DNNPEAOCDOG(CHLPMKEGJBJ.PAJJMPLBDPL, 1f);
							}
							LIPNHOMGGHF.PIEMLEPEDFN = 1;
						}
						else if (HKJOAJOKOIJ.LMADDGDMBGB == 0f)
						{
							CHLPMKEGJBJ.DNNPEAOCDOG(CHLPMKEGJBJ.LCJFMEAFLBH, 1f);
							HKJOAJOKOIJ.LMADDGDMBGB = 10f;
						}
					}
				}
				if (LIPNHOMGGHF.ODOAPLMOJPD > 0)
				{
					if (LIPNHOMGGHF.PIEMLEPEDFN >= 5)
					{
						LIPNHOMGGHF.BCGNJIGEDBM();
					}
				}
				else if (LIPNHOMGGHF.PIEMLEPEDFN >= 5)
				{
					LIPNHOMGGHF.MGMFGCBPODA[LIPNHOMGGHF.CHLJMEPFJOK] = LIPNHOMGGHF.NNMDEFLLNBF;
					LIPNHOMGGHF.ODOAPLMOJPD = LIPNHOMGGHF.NNMDEFLLNBF;
					LIPNHOMGGHF.ICGNAJFLAHL();
				}
			}
		}
		if (LIPNHOMGGHF.CHLJMEPFJOK == 4 && LIPNHOMGGHF.ODOAPLMOJPD == 0)
		{
			for (n = 1; n <= 6; n++)
			{
				if (LIPNHOMGGHF.BCKLOCJPIMD == 3)
				{
					LIPNHOMGGHF.FKANHDIMMBJ[n].AHBNKMMMGFI = 0;
				}
				if (NAEEIFNFBBO.CBMHGKFFHJE > 0 && n >= 3)
				{
					LIPNHOMGGHF.FKANHDIMMBJ[n].AHBNKMMMGFI = 0;
				}
				if (NAEEIFNFBBO.CBMHGKFFHJE == 1 && NAEEIFNFBBO.EPNLHPHFEOB > 0)
				{
					LIPNHOMGGHF.FKANHDIMMBJ[n].AHBNKMMMGFI = 0;
				}
				if (eMDMDLNJFKP.relationship[n] > 0)
				{
					LIPNHOMGGHF.FKANHDIMMBJ[n].FFCNPGPALPD = Characters.c[eMDMDLNJFKP.relationship[n]].name;
				}
				else
				{
					LIPNHOMGGHF.FKANHDIMMBJ[n].FFCNPGPALPD = "None";
				}
				if (LIPNHOMGGHF.FKANHDIMMBJ[n].CLMDCNDEBGD != 0f && LIPNHOMGGHF.PIEMLEPEDFN == 0)
				{
					if (LIPNHOMGGHF.FKANHDIMMBJ[n].AHBNKMMMGFI > 0)
					{
						CHLPMKEGJBJ.DNNPEAOCDOG(CHLPMKEGJBJ.PAJJMPLBDPL, 1f);
						LIPNHOMGGHF.PIEMLEPEDFN = 1;
					}
					else if (HKJOAJOKOIJ.LMADDGDMBGB == 0f)
					{
						CHLPMKEGJBJ.DNNPEAOCDOG(CHLPMKEGJBJ.LCJFMEAFLBH, 1f);
						HKJOAJOKOIJ.LMADDGDMBGB = 10f;
					}
				}
			}
			n = 7;
			if (NAEEIFNFBBO.CBMHGKFFHJE > 0)
			{
				LIPNHOMGGHF.FKANHDIMMBJ[n].AHBNKMMMGFI = 0;
			}
			int num10 = 0;
			int no_feds = Characters.no_feds;
			if (LIPNHOMGGHF.BCKLOCJPIMD == 3)
			{
				num10 = 1;
			}
			newFed = Mathf.RoundToInt(LIPNHOMGGHF.FKANHDIMMBJ[n].ODONMLDCHHF(newFed, 1f, 10f, num10, no_feds, 1));
			LIPNHOMGGHF.FKANHDIMMBJ[n].FFCNPGPALPD = Characters.fedData[newFed].name;
			n = 8;
			if (NAEEIFNFBBO.CBMHGKFFHJE > 0 && eMDMDLNJFKP.id == Characters.star)
			{
				LIPNHOMGGHF.FKANHDIMMBJ[n].AHBNKMMMGFI = 0;
				eMDMDLNJFKP.role = NAEEIFNFBBO.CBMHGKFFHJE;
			}
			num10 = 1;
			no_feds = 3;
			if (NAEEIFNFBBO.CBMHGKFFHJE == 0)
			{
				num10 = -5;
			}
			if ((eMDMDLNJFKP.fed == 8 || eMDMDLNJFKP.relationship[2] == 0) && num10 < -4)
			{
				num10 = -4;
			}
			if ((eMDMDLNJFKP.fed == 0 || eMDMDLNJFKP.fed == Characters.no_feds) && num10 < -1)
			{
				num10 = -1;
			}
			eMDMDLNJFKP.role = Mathf.RoundToInt(LIPNHOMGGHF.FKANHDIMMBJ[n].ODONMLDCHHF(eMDMDLNJFKP.role, 1f, 10f, num10, no_feds, 1));
			if (eMDMDLNJFKP.role <= -2)
			{
				LIPNHOMGGHF.FKANHDIMMBJ[n].FFCNPGPALPD = Characters.fedData[eMDMDLNJFKP.fed].beltName[Mathf.Abs(eMDMDLNJFKP.role) - 1] + " Champion";
			}
			if (eMDMDLNJFKP.role == -1)
			{
				LIPNHOMGGHF.FKANHDIMMBJ[n].FFCNPGPALPD = "Booker";
			}
			if (eMDMDLNJFKP.role == 0)
			{
				LIPNHOMGGHF.FKANHDIMMBJ[n].FFCNPGPALPD = "Civilian";
			}
			if (eMDMDLNJFKP.role == 1)
			{
				LIPNHOMGGHF.FKANHDIMMBJ[n].FFCNPGPALPD = "Wrestler";
			}
			if (eMDMDLNJFKP.role == 2)
			{
				LIPNHOMGGHF.FKANHDIMMBJ[n].FFCNPGPALPD = "Manager";
			}
			if (eMDMDLNJFKP.role == 3)
			{
				LIPNHOMGGHF.FKANHDIMMBJ[n].FFCNPGPALPD = "Referee";
			}
			n = 9;
			if (NAEEIFNFBBO.CBMHGKFFHJE > 0 && LIPNHOMGGHF.BCKLOCJPIMD != 3)
			{
				LIPNHOMGGHF.FKANHDIMMBJ[n].AHBNKMMMGFI = 0;
			}
			eMDMDLNJFKP.heel = Mathf.RoundToInt(LIPNHOMGGHF.FKANHDIMMBJ[n].ODONMLDCHHF(eMDMDLNJFKP.heel, 1f, 10f, 0f, 1f, 1));
			if (eMDMDLNJFKP.heel > 0)
			{
				LIPNHOMGGHF.FKANHDIMMBJ[n].FFCNPGPALPD = "Heel";
			}
			else
			{
				LIPNHOMGGHF.FKANHDIMMBJ[n].FFCNPGPALPD = "Face";
			}
			n = 10;
			if (NAEEIFNFBBO.CBMHGKFFHJE > 0 && LIPNHOMGGHF.BCKLOCJPIMD != 3)
			{
				LIPNHOMGGHF.FKANHDIMMBJ[n].AHBNKMMMGFI = 0;
			}
			eMDMDLNJFKP.home = Mathf.RoundToInt(LIPNHOMGGHF.FKANHDIMMBJ[n].ODONMLDCHHF(eMDMDLNJFKP.home, 1f, 10f, 0f, Atlas.no_territories, 1));
			LIPNHOMGGHF.FKANHDIMMBJ[n].FFCNPGPALPD = Atlas.name[eMDMDLNJFKP.home];
			n = 11;
			if (NAEEIFNFBBO.CBMHGKFFHJE > 0 && eMDMDLNJFKP.agreement == 3)
			{
				LIPNHOMGGHF.FKANHDIMMBJ[n].AHBNKMMMGFI = 0;
			}
			if (LIPNHOMGGHF.FKANHDIMMBJ[n].CLMDCNDEBGD != 0f && LIPNHOMGGHF.FKANHDIMMBJ[n].AHBNKMMMGFI > 0 && HKJOAJOKOIJ.LMADDGDMBGB == 0f)
			{
				CHLPMKEGJBJ.DNNPEAOCDOG(CHLPMKEGJBJ.ONLPNAANOAH, 0f, 0.5f);
				HKJOAJOKOIJ.LMADDGDMBGB = 5f;
				MOIHOCAMOOE.NICJHOIIPBK(n);
				GLPGLJAJJOP.CIANHEGIANJ = 1;
			}
			eMDMDLNJFKP.teamName = MOIHOCAMOOE.MLHCMOGEHDG(n, eMDMDLNJFKP.teamName);
			if (MOIHOCAMOOE.GAHGPNAADHF == n)
			{
				LIPNHOMGGHF.FKANHDIMMBJ[n].FFCNPGPALPD = "> " + eMDMDLNJFKP.teamName + " <";
			}
			else
			{
				LIPNHOMGGHF.FKANHDIMMBJ[n].FFCNPGPALPD = eMDMDLNJFKP.teamName;
				if (eMDMDLNJFKP.teamName == "")
				{
					LIPNHOMGGHF.FKANHDIMMBJ[n].FFCNPGPALPD = eMDMDLNJFKP.name + "'s Team";
				}
			}
			if (eMDMDLNJFKP.relationship[2] > 0 && Characters.c[eMDMDLNJFKP.relationship[2]].relationship[2] == Characters.edit)
			{
				Characters.c[eMDMDLNJFKP.relationship[2]].teamName = eMDMDLNJFKP.teamName;
			}
		}
		if (LIPNHOMGGHF.CHLJMEPFJOK == 5 && LIPNHOMGGHF.ODOAPLMOJPD == 0 && LIPNHOMGGHF.PIEMLEPEDFN == 0)
		{
			int num11 = 0;
			if (NAEEIFNFBBO.CBMHGKFFHJE > 0)
			{
				LIPNHOMGGHF.FKANHDIMMBJ[1].AHBNKMMMGFI = 0;
				if (eMDMDLNJFKP.agreement == 5 || eMDMDLNJFKP.agreement == 7 || eMDMDLNJFKP.agreement == 8 || eMDMDLNJFKP.agreement == 99)
				{
					LIPNHOMGGHF.FKANHDIMMBJ[5].AHBNKMMMGFI = 0;
				}
			}
			for (n = 1; n <= 5; n++)
			{
				if (NAEEIFNFBBO.CBMHGKFFHJE > 0 && n >= 2 && n <= 4 && (eMDMDLNJFKP.agreement == 1 || eMDMDLNJFKP.agreement == 99))
				{
					LIPNHOMGGHF.FKANHDIMMBJ[n].AHBNKMMMGFI = 0;
				}
				if (LIPNHOMGGHF.BCKLOCJPIMD == 3)
				{
					LIPNHOMGGHF.FKANHDIMMBJ[n].AHBNKMMMGFI = 0;
				}
				if (LIPNHOMGGHF.FKANHDIMMBJ[n].CLMDCNDEBGD != 0f && HKJOAJOKOIJ.LMADDGDMBGB == 0f)
				{
					if (LIPNHOMGGHF.FKANHDIMMBJ[n].AHBNKMMMGFI > 0)
					{
						CHLPMKEGJBJ.DNNPEAOCDOG(CHLPMKEGJBJ.PAJJMPLBDPL, 1f);
						LIPNHOMGGHF.PIEMLEPEDFN = 1;
					}
					else
					{
						CHLPMKEGJBJ.DNNPEAOCDOG(CHLPMKEGJBJ.LCJFMEAFLBH, 1f);
						HKJOAJOKOIJ.LMADDGDMBGB = 10f;
					}
				}
			}
			n = 6;
			if (LIPNHOMGGHF.FKANHDIMMBJ[n].CLMDCNDEBGD != 0f && LIPNHOMGGHF.FKANHDIMMBJ[n].AHBNKMMMGFI > 0 && HKJOAJOKOIJ.LMADDGDMBGB == 0f)
			{
				if (LIPNHOMGGHF.FKANHDIMMBJ[n].AHBNKMMMGFI > 0)
				{
					if (LIPNHOMGGHF.FKANHDIMMBJ[n].HGKFMBOLIJL > 0)
					{
						CHLPMKEGJBJ.DNNPEAOCDOG(CHLPMKEGJBJ.IKONDJPBOGP[4], 1f);
						HKJOAJOKOIJ.LMADDGDMBGB = 10f;
						Characters.c[Characters.edit] = Characters.OPOLKPFEHOM(Characters.c[0]);
						dFOGOCNBECG.EMDMDLNJFKP = Characters.c[Characters.edit];
						dFOGOCNBECG.OEGJEBDBGJA = dFOGOCNBECG.EMDMDLNJFKP.costume[dFOGOCNBECG.OEGJEBDBGJA.id];
						eMDMDLNJFKP = dFOGOCNBECG.EMDMDLNJFKP;
						eMDMDLNJFKP.fed = newFed;
						num11 = 1;
						LIPNHOMGGHF.FKANHDIMMBJ[n].NKEDCLBOOMJ = "Reverted";
						LIPNHOMGGHF.FKANHDIMMBJ[n].HGKFMBOLIJL = 0;
						if (NAEEIFNFBBO.CBMHGKFFHJE > 0)
						{
							GLPGLJAJJOP.CIANHEGIANJ = 0;
						}
					}
					else
					{
						CHLPMKEGJBJ.DNNPEAOCDOG(CHLPMKEGJBJ.AOBGGJFFPIC);
						HKJOAJOKOIJ.LMADDGDMBGB = 15f;
						LIPNHOMGGHF.FKANHDIMMBJ[n].HGKFMBOLIJL = 1;
					}
				}
				else
				{
					CHLPMKEGJBJ.DNNPEAOCDOG(CHLPMKEGJBJ.LCJFMEAFLBH, 1f);
					HKJOAJOKOIJ.LMADDGDMBGB = 15f;
				}
			}
			n = 7;
			if (NAEEIFNFBBO.CBMHGKFFHJE > 0 && eMDMDLNJFKP.agreement > 0)
			{
				LIPNHOMGGHF.FKANHDIMMBJ[n].AHBNKMMMGFI = 0;
			}
			if (LIPNHOMGGHF.FKANHDIMMBJ[n].CLMDCNDEBGD != 0f && LIPNHOMGGHF.FKANHDIMMBJ[n].AHBNKMMMGFI > 0 && HKJOAJOKOIJ.LMADDGDMBGB == 0f)
			{
				if (LIPNHOMGGHF.FKANHDIMMBJ[n].AHBNKMMMGFI > 0)
				{
					if (LIPNHOMGGHF.FKANHDIMMBJ[n].HGKFMBOLIJL > 0)
					{
						CHLPMKEGJBJ.DNNPEAOCDOG(CHLPMKEGJBJ.IKONDJPBOGP[4], 1f);
						HKJOAJOKOIJ.LMADDGDMBGB = 10f;
						Character character = GLPGLJAJJOP.DPACJDJFLKM.savedChars[Characters.edit];
						if (NAEEIFNFBBO.CBMHGKFFHJE > 0)
						{
							eMDMDLNJFKP.KDLENDDFLKJ(character, 1);
							eMDMDLNJFKP.OPGJPHFIOEN(character);
							eMDMDLNJFKP.KCFGMALGOJI(character);
							eMDMDLNJFKP.DOIDHMGAHBL(character);
							eMDMDLNJFKP.DPGPCEHJJCC(character);
						}
						else
						{
							Characters.c[Characters.edit] = Characters.OPOLKPFEHOM(character);
							dFOGOCNBECG.EMDMDLNJFKP = Characters.c[Characters.edit];
							dFOGOCNBECG.OEGJEBDBGJA = dFOGOCNBECG.EMDMDLNJFKP.costume[dFOGOCNBECG.OEGJEBDBGJA.id];
							eMDMDLNJFKP = dFOGOCNBECG.EMDMDLNJFKP;
						}
						eMDMDLNJFKP.fed = newFed;
						num11 = 1;
						LIPNHOMGGHF.FKANHDIMMBJ[n].NKEDCLBOOMJ = "Restored";
						LIPNHOMGGHF.FKANHDIMMBJ[n].HGKFMBOLIJL = 0;
					}
					else
					{
						CHLPMKEGJBJ.DNNPEAOCDOG(CHLPMKEGJBJ.AOBGGJFFPIC);
						HKJOAJOKOIJ.LMADDGDMBGB = 15f;
						LIPNHOMGGHF.FKANHDIMMBJ[n].HGKFMBOLIJL = 1;
					}
				}
				else
				{
					CHLPMKEGJBJ.DNNPEAOCDOG(CHLPMKEGJBJ.LCJFMEAFLBH, 1f);
					HKJOAJOKOIJ.LMADDGDMBGB = 15f;
				}
			}
			if (num11 > 0)
			{
				dFOGOCNBECG.JNLAJNFCDHA = eMDMDLNJFKP.height * eMDMDLNJFKP.BKDJPJKGHMD();
				dFOGOCNBECG.PCNHIIPBNEK[0].transform.localScale = new Vector3(dFOGOCNBECG.JNLAJNFCDHA, dFOGOCNBECG.JNLAJNFCDHA, dFOGOCNBECG.JNLAJNFCDHA);
				eMDMDLNJFKP.headSize = eMDMDLNJFKP.PIMDNGJLDLM();
				dFOGOCNBECG.PCNHIIPBNEK[3].transform.localScale = new Vector3(0.935f * eMDMDLNJFKP.headSize, 0.935f * eMDMDLNJFKP.headSize, eMDMDLNJFKP.headSize);
				dFOGOCNBECG.CAOJENFCEPF();
				for (limb = 1; limb <= PFKAPGFJKHH.EFEBBMDJMEE; limb++)
				{
					PFKAPGFJKHH.FOKAFJLHDOD[limb] = 99;
				}
				dFOGOCNBECG.FLOPBFFLLDE = -30f;
			}
		}
		if (LIPNHOMGGHF.ODOAPLMOJPD == -1)
		{
			LIPNHOMGGHF.OGOMMBJBBDB();
		}
		if (LIPNHOMGGHF.CHLJMEPFJOK == 2 && LIPNHOMGGHF.ODOAPLMOJPD >= 1 && LIPNHOMGGHF.ODOAPLMOJPD < 40)
		{
			PFKAPGFJKHH.MMONDGGIMFP[0].SetActive(true);
			PFKAPGFJKHH.ANBOFIFKLFC[1] = dFOGOCNBECG.OEGJEBDBGJA.r[LIPNHOMGGHF.ODNKDLGIBCI];
			PFKAPGFJKHH.ANBOFIFKLFC[2] = dFOGOCNBECG.OEGJEBDBGJA.g[LIPNHOMGGHF.ODNKDLGIBCI];
			PFKAPGFJKHH.ANBOFIFKLFC[3] = dFOGOCNBECG.OEGJEBDBGJA.b[LIPNHOMGGHF.ODNKDLGIBCI];
			PFKAPGFJKHH.DLJJHDHDKGC(eMDMDLNJFKP.id);
		}
		else if (LIPNHOMGGHF.CHLJMEPFJOK > 0)
		{
			PFKAPGFJKHH.MMONDGGIMFP[0].SetActive(false);
		}
		if (LIPNHOMGGHF.CHLJMEPFJOK > 0 && LIPNHOMGGHF.CHLJMEPFJOK != 2)
		{
			dFOGOCNBECG.OEGJEBDBGJA = eMDMDLNJFKP.costume[eMDMDLNJFKP.DKFABGIMCDB(eMDMDLNJFKP.role)];
		}
		if (LIPNHOMGGHF.CHLJMEPFJOK == 2 && LIPNHOMGGHF.ODOAPLMOJPD == 0 && LIPNHOMGGHF.NNMDEFLLNBF == LIPNHOMGGHF.HOAOLPGEBKJ)
		{
			dFOGOCNBECG.OEGJEBDBGJA = eMDMDLNJFKP.costume[2];
		}
		if (LIPNHOMGGHF.CHLJMEPFJOK == 5 && LIPNHOMGGHF.ODOAPLMOJPD == 0)
		{
			if (LIPNHOMGGHF.NNMDEFLLNBF >= 2 && LIPNHOMGGHF.NNMDEFLLNBF <= 4)
			{
				dFOGOCNBECG.OEGJEBDBGJA = eMDMDLNJFKP.costume[LIPNHOMGGHF.NNMDEFLLNBF - 1];
			}
			else
			{
				dFOGOCNBECG.OEGJEBDBGJA = eMDMDLNJFKP.costume[eMDMDLNJFKP.DKFABGIMCDB(eMDMDLNJFKP.role)];
			}
		}
		if (dFOGOCNBECG.OEGJEBDBGJA.id != id)
		{
			for (limb = 1; limb <= PFKAPGFJKHH.EFEBBMDJMEE; limb++)
			{
				if (dFOGOCNBECG.OEGJEBDBGJA.IEKNFILBIOD(limb) == 0 || (limb >= 17 && limb <= 18))
				{
					PFKAPGFJKHH.FOKAFJLHDOD[limb] = 99;
				}
			}
			PFKAPGFJKHH.FOKAFJLHDOD[17] = 99;
		}
		PFKAPGFJKHH.HKJHJGIJPAN(dFOGOCNBECG);
		dFOGOCNBECG = NJBJIIIACEP.OAAMGFLINOB[2];
		GetPartnerData();
		if (partnerShow > 0)
		{
			if (!dFOGOCNBECG.PCNHIIPBNEK[0].activeSelf)
			{
				dFOGOCNBECG.FEOFDJFFNMN = 1;
				dFOGOCNBECG.LMALJJFEHGH = 62f;
			}
			dFOGOCNBECG.PCNHIIPBNEK[0].SetActive(true);
			if ((Object)(object)dFOGOCNBECG.IFOCOECLBAF != (Object)null)
			{
				dFOGOCNBECG.IFOCOECLBAF.SetActive(true);
			}
			if (dFOGOCNBECG.GOOKPABIPBC != partnerChar || dFOGOCNBECG.OEGJEBDBGJA.id != partnerCoz)
			{
				dFOGOCNBECG.IIAHHOIOBMF(partnerChar, partnerCoz);
			}
		}
		else
		{
			dFOGOCNBECG.PCNHIIPBNEK[0].SetActive(false);
			if ((Object)(object)dFOGOCNBECG.IFOCOECLBAF != (Object)null)
			{
				dFOGOCNBECG.IFOCOECLBAF.SetActive(false);
			}
		}
		for (int i = 1; i <= NJBJIIIACEP.NBBBLJDBLNM; i++)
		{
			dFOGOCNBECG = NJBJIIIACEP.OAAMGFLINOB[i];
			dFOGOCNBECG.PLIFAHLHEJJ = 0f;
			dFOGOCNBECG.OKPAGLBJIOH = 0f;
			if (i == 2 && dFOGOCNBECG.NLDPMDNKGIC == 0)
			{
				dFOGOCNBECG.LMIBEICJNNC = -20f;
				dFOGOCNBECG.GCDFHFMNGID = 0.2f;
			}
			int num12 = 0;
			if (LIPNHOMGGHF.CHLJMEPFJOK == 1)
			{
				if (i == 1)
				{
					if (trainStat < 0)
					{
						dFOGOCNBECG.HKCCGBAOELE(33);
					}
					if (trainStat == 2)
					{
						dFOGOCNBECG.HKCCGBAOELE(6);
					}
					if (trainStat == 3)
					{
						dFOGOCNBECG.HKCCGBAOELE(31);
					}
					if (trainStat == 4)
					{
						dFOGOCNBECG.HKCCGBAOELE(4);
					}
					if (trainStat == 5)
					{
						dFOGOCNBECG.HKCCGBAOELE(30);
					}
				}
				if (i == 2)
				{
					if (trainStat < 0)
					{
						dFOGOCNBECG.HKCCGBAOELE(39);
					}
					if (trainStat > 0)
					{
						dFOGOCNBECG.HKCCGBAOELE(28);
					}
				}
			}
			if (LIPNHOMGGHF.CHLJMEPFJOK == 3)
			{
				if (i == 1)
				{
					if (LIPNHOMGGHF.ODOAPLMOJPD == 3)
					{
						num12 = 201;
					}
					if (LIPNHOMGGHF.ODOAPLMOJPD == 4)
					{
						num12 = 301;
					}
					if (LIPNHOMGGHF.ODOAPLMOJPD == 5)
					{
						num12 = ((LIPNHOMGGHF.NNMDEFLLNBF > 3) ? 450 : 410);
					}
				}
				if (i == 2 && LIPNHOMGGHF.ODOAPLMOJPD >= 3 && LIPNHOMGGHF.ODOAPLMOJPD <= 5)
				{
					num12 = -1;
				}
			}
			if (LIPNHOMGGHF.CHLJMEPFJOK == 3 && LIPNHOMGGHF.ODOAPLMOJPD < 0)
			{
				if (i == 1)
				{
					if (LIPNHOMGGHF.OIJPJHEHLCK <= 5)
					{
						num12 = LIPNHOMGGHF.KOPIMDCOBOC[LIPNHOMGGHF.EEIOBJNCHGN];
					}
					if (LIPNHOMGGHF.OIJPJHEHLCK == 1 || LIPNHOMGGHF.OIJPJHEHLCK == 2)
					{
						dFOGOCNBECG.NNMDEFLLNBF = 0;
						dFOGOCNBECG.NELODEMHJHN = 0;
					}
					if (LIPNHOMGGHF.OIJPJHEHLCK == 3 && LIPNHOMGGHF.HLAIPJMLBPF == 14)
					{
						dFOGOCNBECG.PLIFAHLHEJJ = 5f;
					}
					if (LIPNHOMGGHF.OIJPJHEHLCK == 3 && LIPNHOMGGHF.HLAIPJMLBPF == 15)
					{
						dFOGOCNBECG.PLIFAHLHEJJ = 5f;
					}
					if (LIPNHOMGGHF.OIJPJHEHLCK == 4 && LIPNHOMGGHF.HLAIPJMLBPF == 7)
					{
						dFOGOCNBECG.PLIFAHLHEJJ = 5f;
					}
					if (LIPNHOMGGHF.OIJPJHEHLCK == 4 && LIPNHOMGGHF.HLAIPJMLBPF == 8)
					{
						dFOGOCNBECG.PLIFAHLHEJJ = 5f;
					}
					if (LIPNHOMGGHF.OIJPJHEHLCK == 6 && LIPNHOMGGHF.EEIOBJNCHGN >= 0)
					{
						dFOGOCNBECG.HKCCGBAOELE(LIPNHOMGGHF.KOPIMDCOBOC[LIPNHOMGGHF.EEIOBJNCHGN]);
					}
				}
				if (i == 2)
				{
					if (NJBJIIIACEP.OAAMGFLINOB[1].NLDPMDNKGIC > 0 && NJBJIIIACEP.OAAMGFLINOB[1].NLDPMDNKGIC < 800)
					{
						num12 = -1;
					}
					if (LIPNHOMGGHF.OIJPJHEHLCK == 3 && LIPNHOMGGHF.HLAIPJMLBPF == 13)
					{
						dFOGOCNBECG.PLIFAHLHEJJ = 5f;
					}
					if (LIPNHOMGGHF.OIJPJHEHLCK == 3 && LIPNHOMGGHF.HLAIPJMLBPF == 15)
					{
						dFOGOCNBECG.PLIFAHLHEJJ = -5f;
					}
				}
			}
			if (dFOGOCNBECG.NLDPMDNKGIC != num12 && (LIPNHOMGGHF.NNMDEFLLNBF != LIPNHOMGGHF.PGKOMOIMNJN || LIPNHOMGGHF.CHLJMEPFJOK != 3 || LIPNHOMGGHF.ODOAPLMOJPD == 0 || dFOGOCNBECG.NLDPMDNKGIC <= 0 || dFOGOCNBECG.NLDPMDNKGIC == 201 || dFOGOCNBECG.NLDPMDNKGIC == 301 || dFOGOCNBECG.NLDPMDNKGIC == 410 || dFOGOCNBECG.NLDPMDNKGIC == 450))
			{
				Debug.Log((object)("P" + i + ". changing anim from " + dFOGOCNBECG.NLDPMDNKGIC + " to " + num12));
				if (i == 1 && num12 >= 200 && num12 < 800)
				{
					dFOGOCNBECG.JOMGNBHDNBB(NJBJIIIACEP.OAAMGFLINOB[2], num12);
				}
				else
				{
					dFOGOCNBECG.PDECNBJMEIL(num12);
					if (num12 >= 1000)
					{
						dFOGOCNBECG.FDIDJMFDFBO = -10f;
					}
					if (num12 > 1300)
					{
						dFOGOCNBECG.PKAOKJAIEIF = Random.Range(-10, 10);
						dFOGOCNBECG.LHKDKNACOMB = Random.Range(-10, 10);
						dFOGOCNBECG.PJAIIEHPOCH();
						dFOGOCNBECG.JOBLMNGKEON();
						dFOGOCNBECG.OHNKNFJMIHO *= 0.75f;
					}
				}
				if (i == 1)
				{
					dFOGOCNBECG.NJDGEELLAKG = 0f;
					dFOGOCNBECG.FNNBCDPJBIO = 0f;
					dFOGOCNBECG.BMFDFFLPBOJ = 0f;
					NJBJIIIACEP.OAAMGFLINOB[2].NJDGEELLAKG = 5f;
					NJBJIIIACEP.OAAMGFLINOB[2].FNNBCDPJBIO = 0f;
					NJBJIIIACEP.OAAMGFLINOB[2].BMFDFFLPBOJ = -5f;
				}
			}
			if ((LIPNHOMGGHF.CHLJMEPFJOK != 3 || (LIPNHOMGGHF.CHLJMEPFJOK == 3 && LIPNHOMGGHF.ODOAPLMOJPD >= 0 && LIPNHOMGGHF.ODOAPLMOJPD <= 2)) && i == 1)
			{
				dFOGOCNBECG.NJDGEELLAKG = 0f;
				dFOGOCNBECG.FNNBCDPJBIO = 0f;
				dFOGOCNBECG.BMFDFFLPBOJ = 0f;
				NJBJIIIACEP.OAAMGFLINOB[2].NJDGEELLAKG = 5f;
				NJBJIIIACEP.OAAMGFLINOB[2].FNNBCDPJBIO = 0f;
				NJBJIIIACEP.OAAMGFLINOB[2].BMFDFFLPBOJ = -5f;
			}
			dFOGOCNBECG.MOIMCJOBJME = dFOGOCNBECG.NJDGEELLAKG;
			dFOGOCNBECG.CEKNDFGOILP = dFOGOCNBECG.BMFDFFLPBOJ;
			dFOGOCNBECG.DNOMKDPFLGA();
			dFOGOCNBECG.NNNNEHCGICG();
			if (dFOGOCNBECG.NLDPMDNKGIC > 1300 && dFOGOCNBECG.NLDPMDNKGIC < 1400 && dFOGOCNBECG.FDIDJMFDFBO < 0f)
			{
				dFOGOCNBECG.OHBOIDGNIOE[0] = 9;
				dFOGOCNBECG.EJPKJOFMIAI[0] = 0f;
				dFOGOCNBECG.APGBHKEPNMJ[0] = 3f;
			}
			dFOGOCNBECG.EKOHAKPAOGN = 0f;
			dFOGOCNBECG.BBICLKGGIGB();
		}
		LIPNHOMGGHF.BBICLKGGIGB();
		cost = 0;
		if (NAEEIFNFBBO.CBMHGKFFHJE > 0 && LIPNHOMGGHF.BCKLOCJPIMD != 3)
		{
			cost = Characters.cloneCost + eMDMDLNJFKP.BCNLCNBOHAG();
		}
		if (cost > 0)
		{
			gCost.SetActive(true);
			textCost.text = NAEEIFNFBBO.OHLEIAPHGOH("$", cost);
		}
		else
		{
			gCost.SetActive(false);
		}
		if (LIPNHOMGGHF.CHLJMEPFJOK == 4 && LIPNHOMGGHF.ODOAPLMOJPD == 0 && LIPNHOMGGHF.NNMDEFLLNBF <= 6 && LIPNHOMGGHF.PIEMLEPEDFN >= 5)
		{
			FFCEGMEAIBP.JAJNDBDHNGH = LIPNHOMGGHF.NNMDEFLLNBF;
			if (newFed != eMDMDLNJFKP.fed)
			{
				eMDMDLNJFKP.HOIEFGAPONH(newFed);
			}
			Characters.fed = eMDMDLNJFKP.fed;
			Characters.foc = Characters.edit;
			if (eMDMDLNJFKP.relationship[FFCEGMEAIBP.JAJNDBDHNGH] > 0)
			{
				Characters.foc = eMDMDLNJFKP.relationship[FFCEGMEAIBP.JAJNDBDHNGH];
			}
			Characters.fed = Characters.c[Characters.foc].fed;
			if (NAEEIFNFBBO.CBMHGKFFHJE == 2 && Characters.fed != Progress.fed)
			{
				Characters.fed = Progress.fed;
				Characters.foc = Characters.edit;
			}
			LIPNHOMGGHF.BCKLOCJPIMD = 4;
			if (NAEEIFNFBBO.CBMHGKFFHJE == 1 && FFCEGMEAIBP.JAJNDBDHNGH >= 1 && FFCEGMEAIBP.JAJNDBDHNGH <= 2 && eMDMDLNJFKP.relationship[FFCEGMEAIBP.JAJNDBDHNGH] > 0)
			{
				NEGAFEHECNL.FEAIGHFCIBK = Characters.foc;
				if (FFCEGMEAIBP.JAJNDBDHNGH == 1)
				{
					NEGAFEHECNL.GOEACIHJCCJ = 1602;
				}
				else
				{
					NEGAFEHECNL.GOEACIHJCCJ = 1612;
				}
				NEGAFEHECNL.PGGOGEFHKML();
				LIPNHOMGGHF.PMIIOCMHEAE(70);
			}
			else
			{
				LIPNHOMGGHF.PMIIOCMHEAE(11);
			}
		}
		if (LIPNHOMGGHF.CHLJMEPFJOK == 5 && LIPNHOMGGHF.PIEMLEPEDFN >= 5)
		{
			ApplyChanges();
			Characters.fed = eMDMDLNJFKP.fed;
			Characters.foc = Characters.edit;
			Characters.cloneAgenda = LIPNHOMGGHF.NNMDEFLLNBF;
			LIPNHOMGGHF.BCKLOCJPIMD = 7;
			LIPNHOMGGHF.PMIIOCMHEAE(11);
		}
		if (NAEEIFNFBBO.CBMHGKFFHJE == 0)
		{
			GLPGLJAJJOP.MECAGJICPKN++;
		}
		if (LIPNHOMGGHF.PIEMLEPEDFN <= -5)
		{
			ApplyChanges();
			if (NAEEIFNFBBO.CBMHGKFFHJE == 0 && NAEEIFNFBBO.GAABAPFHBPM == 0)
			{
				GLPGLJAJJOP.CDMOFHKCFLL();
			}
			Characters.fed = eMDMDLNJFKP.fed;
			if (NAEEIFNFBBO.CBMHGKFFHJE == 2 && LIPNHOMGGHF.BCKLOCJPIMD == 3)
			{
				NEGAFEHECNL.FEAIGHFCIBK = Characters.fedData[eMDMDLNJFKP.fed].owner;
				NEGAFEHECNL.DHAKKDKJGCE = 3;
				NEGAFEHECNL.GOEACIHJCCJ = 1401;
				LIPNHOMGGHF.PMIIOCMHEAE(70);
			}
			else if (NAEEIFNFBBO.CBMHGKFFHJE == 1 && NAEEIFNFBBO.EPNLHPHFEOB > 0 && LIPNHOMGGHF.BCKLOCJPIMD != 3)
			{
				LIPNHOMGGHF.PMIIOCMHEAE(50);
			}
			else if (NAEEIFNFBBO.CBMHGKFFHJE == 1 || LIPNHOMGGHF.BCKLOCJPIMD == 3)
			{
				LIPNHOMGGHF.PMIIOCMHEAE(20);
			}
			else
			{
				LIPNHOMGGHF.PMIIOCMHEAE(11);
			}
			World.location = oldLocation;
		}
	}

	public void ApplyChanges()
	{
		Character character = Characters.c[Characters.edit];
		if (newFed > 0 && character.fed == 0)
		{
			character.scar = new int[17];
			character.dead = 0;
		}
		if (newFed != character.fed)
		{
			character.HOIEFGAPONH(newFed);
			character.dead = 0;
		}
		if (character.role == -1)
		{
			Characters.fedData[character.fed].EGIGCIPNDCJ(0, character.id);
			character.role = 2;
		}
		if (character.role >= -4 && character.role <= -2)
		{
			Characters.fedData[character.fed].EGIGCIPNDCJ(Mathf.Abs(character.role) - 1, character.id);
			character.role = 1;
		}
		if (character.role == -5)
		{
			Characters.fedData[character.fed].EGIGCIPNDCJ(4, character.id, character.relationship[2]);
			character.role = 1;
		}
		if (cost > 0)
		{
			CHLPMKEGJBJ.DNNPEAOCDOG(CHLPMKEGJBJ.MOCKGJCFIDJ, 1f);
			if (NAEEIFNFBBO.CBMHGKFFHJE == 2)
			{
				Characters.fedData[character.fed].bank -= cost;
			}
			else
			{
				Progress.bank -= cost;
			}
			Characters.cloneCost = 0;
		}
		if (Characters.edit != Characters.wrestler || LIPNHOMGGHF.BCKLOCJPIMD == 3)
		{
			return;
		}
		int i;
		for (i = 1; i < Characters.no_costumes; i++)
		{
			for (int j = 1; j <= PFKAPGFJKHH.EFEBBMDJMEE; j++)
			{
				if (character.costume[i].texture[j] != Characters.c[0].costume[i].texture[j] || character.costume[i].shape[j] != Characters.c[0].costume[i].shape[j] || character.costume[i].flesh[j] != Characters.c[0].costume[i].flesh[j])
				{
					int kPJANCMHICM = 20;
					if (j >= 17 && j <= 20)
					{
						kPJANCMHICM = 5;
					}
					NEGAFEHECNL.PCMJIACMFFN(200, j, Progress.fed, kPJANCMHICM);
					if (NAEEIFNFBBO.CBMHGKFFHJE > 0 && j == 3 && i == 1)
					{
						character.health *= 0.75f;
						character.scar[j] = 3;
					}
				}
			}
		}
		i = character.DKFABGIMCDB(character.role);
		if (character.costume[i].BDEFODLPNMB() > 0 && Characters.c[0].costume[i].BDEFODLPNMB() == 0)
		{
			NEGAFEHECNL.PCMJIACMFFN(155, 0, 0, 1);
			NEGAFEHECNL.PCMJIACMFFN(156, 0, 0, 1);
			if (character.KKONGLJPBAG() < 18)
			{
				NEGAFEHECNL.PCMJIACMFFN(156, 0, 10, 1);
			}
		}
		if (character.music != Characters.c[0].music)
		{
			NEGAFEHECNL.PCMJIACMFFN(200, 100, 0, 1);
		}
		if (character.moveFront[0] != Characters.c[0].moveFront[0])
		{
			NEGAFEHECNL.PCMJIACMFFN(200, 101, 0, 2);
		}
	}

	public void GetPartnerData()
	{
		Character character = Characters.c[Characters.edit];
		if (partnerChar == 0 || (LIPNHOMGGHF.CHLJMEPFJOK >= 1 && LIPNHOMGGHF.CHLJMEPFJOK <= 2 && character.FCLMBNCBFLE(partnerChar) < 0))
		{
			partnerChar = Characters.edit;
			partnerCoz = 2;
			if (character.relationship[2] > 0)
			{
				partnerChar = character.relationship[2];
				partnerCoz = 1;
			}
			if (character.relationship[1] > 0)
			{
				partnerChar = character.relationship[1];
				partnerCoz = 2;
			}
		}
		if (LIPNHOMGGHF.CHLJMEPFJOK > 0)
		{
			if (partnerChar != Characters.edit)
			{
				partnerShow = 1;
			}
			else
			{
				partnerShow = 0;
			}
		}
		if (LIPNHOMGGHF.CHLJMEPFJOK == 3)
		{
			if (LIPNHOMGGHF.ODOAPLMOJPD >= 3 && LIPNHOMGGHF.ODOAPLMOJPD <= 5)
			{
				partnerShow = 1;
			}
			if (LIPNHOMGGHF.ODOAPLMOJPD < 0 && LIPNHOMGGHF.OIJPJHEHLCK >= 3 && LIPNHOMGGHF.OIJPJHEHLCK <= 5)
			{
				partnerShow = 1;
			}
		}
		if (LIPNHOMGGHF.CHLJMEPFJOK == 4 && LIPNHOMGGHF.ODOAPLMOJPD == 0 && LIPNHOMGGHF.NNMDEFLLNBF >= 1 && LIPNHOMGGHF.NNMDEFLLNBF <= 6 && character.relationship[LIPNHOMGGHF.NNMDEFLLNBF] > 0)
		{
			partnerChar = character.relationship[LIPNHOMGGHF.NNMDEFLLNBF];
			partnerShow = 1;
			if (LIPNHOMGGHF.NNMDEFLLNBF == 2)
			{
				partnerCoz = 1;
			}
			else
			{
				partnerCoz = 2;
			}
		}
	}
}

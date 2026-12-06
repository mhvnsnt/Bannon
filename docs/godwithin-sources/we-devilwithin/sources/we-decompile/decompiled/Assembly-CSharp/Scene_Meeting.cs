using UnityEngine;
using UnityEngine.UI;

public class Scene_Meeting : MonoBehaviour
{
	public GameObject gLeftInfo;

	public GameObject gRightInfo;

	public Text textLeftPrompt;

	public Text textRightPrompt;

	public int leftPreview;

	public int rightPreview;

	public GameObject gDiagnostics;

	public Text textDiagnostics;

	private void Start()
	{
		LIPNHOMGGHF.NMGIGLPKPCM(70);
		Debug.Log((object)("Loading meeting " + NEGAFEHECNL.GOEACIHJCCJ));
		textDiagnostics.text = "Loading meeting " + NEGAFEHECNL.GOEACIHJCCJ;
		NEGAFEHECNL.IKIGLHLNOEO();
		World.location = NEGAFEHECNL.DHAKKDKJGCE;
		World.oldLocation = World.location;
		NEGAFEHECNL.DAEPIEPBIBA = World.location;
		if (World.ringShape > 0)
		{
			World.ringShape = -World.ringShape;
		}
		World.lightDefault = 0;
		World.ICGNAJFLAHL();
		HAPFAOIMGOL.AKELNADFCNN();
		if (World.location == 20 && NAEEIFNFBBO.PMEEFNOLAGF(0, 1) == 0)
		{
			HAPFAOIMGOL.OMOGPIJGMKO[0].NJDGEELLAKG = HAPFAOIMGOL.OMOGPIJGMKO[1].NJDGEELLAKG;
			HAPFAOIMGOL.OMOGPIJGMKO[1].NJDGEELLAKG = HAPFAOIMGOL.OMOGPIJGMKO[2].NJDGEELLAKG;
			HAPFAOIMGOL.OMOGPIJGMKO[2].NJDGEELLAKG = HAPFAOIMGOL.OMOGPIJGMKO[0].NJDGEELLAKG;
		}
		Character character = Characters.c[Characters.star];
		if (NAEEIFNFBBO.CBMHGKFFHJE == 2 || NEGAFEHECNL.GOEACIHJCCJ == 1343)
		{
			character = Characters.c[NEGAFEHECNL.FEAIGHFCIBK];
		}
		Characters.c[0].ABLOPFIHKAL(character);
		Characters.c[0].KDLENDDFLKJ(character, 1, 1);
		if (NEGAFEHECNL.GOEACIHJCCJ == 1305 || NEGAFEHECNL.GOEACIHJCCJ == 1306 || NEGAFEHECNL.GOEACIHJCCJ == 1339 || NEGAFEHECNL.GOEACIHJCCJ == 1405 || NEGAFEHECNL.GOEACIHJCCJ == 1406 || NEGAFEHECNL.GOEACIHJCCJ == 1423)
		{
			int num = character.EMADICAHCBN();
			if (NEGAFEHECNL.GOEACIHJCCJ == 1305 || NEGAFEHECNL.GOEACIHJCCJ == 1405)
			{
				character.KDLENDDFLKJ(Characters.c[num], 1);
				NEGAFEHECNL.MKEBAFANECN = num;
			}
			if (NEGAFEHECNL.GOEACIHJCCJ == 1306 || NEGAFEHECNL.GOEACIHJCCJ == 1406)
			{
				character.KFCCIPFNPBF(Characters.c[num]);
				NEGAFEHECNL.MKEBAFANECN = num;
			}
			if (NEGAFEHECNL.GOEACIHJCCJ == 1339 || NEGAFEHECNL.GOEACIHJCCJ == 1423)
			{
				character.ABLOPFIHKAL(Characters.c[num], NAEEIFNFBBO.PMEEFNOLAGF(0, 1));
				NEGAFEHECNL.MKEBAFANECN = num;
			}
		}
		if (NEGAFEHECNL.GOEACIHJCCJ == 1342 || NEGAFEHECNL.GOEACIHJCCJ == 1343 || NEGAFEHECNL.GOEACIHJCCJ == 1435)
		{
			character.costume[1].EOEMJCJAJNP(character.id);
		}
		float num2 = Random.Range(World.camWest, World.camEast) / 2f;
		float num3 = Random.Range(World.camSouth, World.camNorth) / 2f;
		if (World.location == 9)
		{
			num3 = Random.Range(-37f, 35f) / 2f;
		}
		if (World.location == 17)
		{
			num3 = Random.Range(28, 72) / 2;
		}
		if (World.location == 19)
		{
			int num4 = NAEEIFNFBBO.PMEEFNOLAGF(1, 4);
			if (num4 == 1)
			{
				num2 = Random.Range(-50f, 50f);
				num3 = (40f + World.farNorth) / 2f;
			}
			if (num4 == 2)
			{
				num2 = (50f + World.farEast) / 2f;
				num3 = Random.Range(World.farSouth, World.farNorth) / 2f;
			}
			if (num4 == 3)
			{
				num2 = Random.Range(-50f, 50f);
				num3 = (World.farSouth - 40f) / 2f;
			}
			if (num4 == 4)
			{
				num2 = (World.farWest - 50f) / 2f;
				num3 = Random.Range(World.farSouth, World.farNorth) / 2f;
			}
		}
		float num5 = NAEEIFNFBBO.IBHAGKMAKLE(num2, num3, 0f, 0f) + (float)NAEEIFNFBBO.PMEEFNOLAGF(-45, 45);
		NJBJIIIACEP.PIMGMPBCODM(2);
		int iMDNPIKCPMD = NEGAFEHECNL.FEAIGHFCIBK;
		int iMDNPIKCPMD2 = Characters.star;
		if ((NEGAFEHECNL.GOEACIHJCCJ >= 1520 && NEGAFEHECNL.GOEACIHJCCJ <= 1539) || (NEGAFEHECNL.GOEACIHJCCJ >= 1591 && NEGAFEHECNL.GOEACIHJCCJ <= 1593) || NEGAFEHECNL.GOEACIHJCCJ == 1601 || NEGAFEHECNL.GOEACIHJCCJ == 1602 || NEGAFEHECNL.GOEACIHJCCJ == 1611 || NEGAFEHECNL.GOEACIHJCCJ == 1612 || NEGAFEHECNL.GOEACIHJCCJ == 1650 || NEGAFEHECNL.GOEACIHJCCJ == 1660)
		{
			iMDNPIKCPMD = Characters.star;
			iMDNPIKCPMD2 = NEGAFEHECNL.FEAIGHFCIBK;
		}
		if (NEGAFEHECNL.GOEACIHJCCJ >= 801 && NEGAFEHECNL.GOEACIHJCCJ < 850)
		{
			iMDNPIKCPMD = Characters.star;
			iMDNPIKCPMD2 = NEGAFEHECNL.FEAIGHFCIBK;
		}
		if (NEGAFEHECNL.GOEACIHJCCJ == 980 && NAEEIFNFBBO.PMEEFNOLAGF(0, 1) == 0)
		{
			iMDNPIKCPMD = Characters.star;
			iMDNPIKCPMD2 = NEGAFEHECNL.FEAIGHFCIBK;
		}
		DFOGOCNBECG dFOGOCNBECG = NJBJIIIACEP.OAAMGFLINOB[1];
		dFOGOCNBECG.ICGNAJFLAHL(1, iMDNPIKCPMD, 2);
		dFOGOCNBECG.MPFFANIIEDG = num5 + 60f;
		dFOGOCNBECG.NJDGEELLAKG = num2;
		dFOGOCNBECG.BMFDFFLPBOJ = num3;
		dFOGOCNBECG.IPDDNOLDFLE(dFOGOCNBECG.MPFFANIIEDG, -10f);
		dFOGOCNBECG.FNNBCDPJBIO = World.KJOEBADBOME(dFOGOCNBECG.NJDGEELLAKG, 0f, dFOGOCNBECG.BMFDFFLPBOJ);
		dFOGOCNBECG.EKOHAKPAOGN = dFOGOCNBECG.FNNBCDPJBIO;
		if (World.location == 3 || World.location == 4 || World.location == 7 || World.location == 20 || World.location == 21 || World.location == 27)
		{
			dFOGOCNBECG.FIDCADJOFOD();
		}
		else
		{
			dFOGOCNBECG.FIDCADJOFOD(10f);
		}
		dFOGOCNBECG = NJBJIIIACEP.OAAMGFLINOB[2];
		dFOGOCNBECG.ICGNAJFLAHL(2, iMDNPIKCPMD2, 2);
		dFOGOCNBECG.MPFFANIIEDG = num5 - 60f;
		dFOGOCNBECG.NJDGEELLAKG = num2;
		dFOGOCNBECG.BMFDFFLPBOJ = num3;
		dFOGOCNBECG.IPDDNOLDFLE(dFOGOCNBECG.MPFFANIIEDG, -10f);
		dFOGOCNBECG.FNNBCDPJBIO = World.KJOEBADBOME(dFOGOCNBECG.NJDGEELLAKG, 0f, dFOGOCNBECG.BMFDFFLPBOJ);
		dFOGOCNBECG.EKOHAKPAOGN = dFOGOCNBECG.FNNBCDPJBIO;
		if (World.location == 3 || World.location == 4 || World.location == 7 || World.location == 20 || World.location == 21 || World.location == 27)
		{
			dFOGOCNBECG.FIDCADJOFOD();
		}
		else
		{
			dFOGOCNBECG.FIDCADJOFOD(10f);
		}
		NJBJIIIACEP.OAAMGFLINOB[1].NNMDEFLLNBF = 2;
		NJBJIIIACEP.OAAMGFLINOB[2].NNMDEFLLNBF = 1;
		if (World.location == 21)
		{
			NJBJIIIACEP.DFLLBNMHHIH(Characters.GGOKEJGINPJ(), 2);
			dFOGOCNBECG = NJBJIIIACEP.OAAMGFLINOB[3];
			dFOGOCNBECG.NJDGEELLAKG = 0f;
			dFOGOCNBECG.BMFDFFLPBOJ = 40f;
			dFOGOCNBECG.MPFFANIIEDG = 180f;
			dFOGOCNBECG.FNNBCDPJBIO = World.KJOEBADBOME(dFOGOCNBECG.NJDGEELLAKG, 0f, dFOGOCNBECG.BMFDFFLPBOJ);
			dFOGOCNBECG.EKOHAKPAOGN = dFOGOCNBECG.FNNBCDPJBIO;
		}
		if (Mathf.Abs(NEGAFEHECNL.GOEACIHJCCJ) >= 800 && Mathf.Abs(NEGAFEHECNL.GOEACIHJCCJ) < 900)
		{
			NJBJIIIACEP.DFLLBNMHHIH(Characters.GGOKEJGINPJ(), 2);
			dFOGOCNBECG = NJBJIIIACEP.OAAMGFLINOB[3];
			dFOGOCNBECG.NJDGEELLAKG = 3f;
			dFOGOCNBECG.BMFDFFLPBOJ = 55f;
			dFOGOCNBECG.MPFFANIIEDG = 180f;
			dFOGOCNBECG.FNNBCDPJBIO = World.KJOEBADBOME(dFOGOCNBECG.NJDGEELLAKG, 0f, dFOGOCNBECG.BMFDFFLPBOJ);
			dFOGOCNBECG.EKOHAKPAOGN = dFOGOCNBECG.FNNBCDPJBIO;
			dFOGOCNBECG.FIDCADJOFOD();
		}
		if (NAEEIFNFBBO.CCHJELGOHLG > 0)
		{
			NJBJIIIACEP.LACGAAEHEOL();
		}
		for (int i = 3; i <= NJBJIIIACEP.NBBBLJDBLNM; i++)
		{
			dFOGOCNBECG = NJBJIIIACEP.OAAMGFLINOB[i];
			if (World.location == 4)
			{
				dFOGOCNBECG.FIDCADJOFOD();
			}
			else
			{
				dFOGOCNBECG.FIDCADJOFOD(5f);
			}
			if (World.location == 21 && i > 3)
			{
				dFOGOCNBECG.FIDCADJOFOD(15f);
			}
		}
		if (World.location == 20)
		{
			while (NJBJIIIACEP.NBBBLJDBLNM < 10 && NJBJIIIACEP.NBBBLJDBLNM < NAEEIFNFBBO.ILLMCDIFFON)
			{
				int num6 = NAEEIFNFBBO.PMEEFNOLAGF(1, Characters.no_chars);
				if (Characters.c[num6].fed <= 0 || Characters.c[num6].dead != 0)
				{
					continue;
				}
				int num7 = NJBJIIIACEP.DFLLBNMHHIH(num6);
				if (num7 > 0)
				{
					NJBJIIIACEP.OAAMGFLINOB[num7].NJDGEELLAKG = Random.Range(-41f, 43f);
					NJBJIIIACEP.OAAMGFLINOB[num7].BMFDFFLPBOJ = Random.Range(-48f, -13f);
					NJBJIIIACEP.OAAMGFLINOB[num7].FIDCADJOFOD(10f);
					if (NJBJIIIACEP.OAAMGFLINOB[num7].NELODEMHJHN == 0)
					{
						NJBJIIIACEP.OAAMGFLINOB[num7].FIDCADJOFOD();
					}
				}
			}
		}
		for (int j = 1; j <= NJBJIIIACEP.NBBBLJDBLNM; j++)
		{
			dFOGOCNBECG = NJBJIIIACEP.OAAMGFLINOB[j];
			if (dFOGOCNBECG.BMFDFFLPBOJ > World.farNorth)
			{
				dFOGOCNBECG.BMFDFFLPBOJ = World.farNorth;
			}
			if (dFOGOCNBECG.NJDGEELLAKG > World.farEast)
			{
				dFOGOCNBECG.NJDGEELLAKG = World.farEast;
			}
			if (dFOGOCNBECG.BMFDFFLPBOJ < World.farSouth)
			{
				dFOGOCNBECG.BMFDFFLPBOJ = World.farSouth;
			}
			if (dFOGOCNBECG.NJDGEELLAKG < World.farWest)
			{
				dFOGOCNBECG.NJDGEELLAKG = World.farWest;
			}
			dFOGOCNBECG.EILHAANBNDF = -NAEEIFNFBBO.PMEEFNOLAGF(0, 3);
		}
		if (NAEEIFNFBBO.CBMHGKFFHJE == 1 && NAEEIFNFBBO.EPNLHPHFEOB >= 0 && NEGAFEHECNL.GOEACIHJCCJ != 1601 && NEGAFEHECNL.GOEACIHJCCJ != 1602 && NEGAFEHECNL.GOEACIHJCCJ != 1611 && NEGAFEHECNL.GOEACIHJCCJ != 1612 && NEGAFEHECNL.GOEACIHJCCJ != 1660)
		{
			for (int k = 1; k <= Characters.no_chars; k++)
			{
				if (Characters.c[k].location == World.location)
				{
					Characters.c[k].IBPHHBIPICL(0);
				}
			}
			for (int l = 1; l <= NJBJIIIACEP.NBBBLJDBLNM; l++)
			{
				NJBJIIIACEP.OAAMGFLINOB[l].EMDMDLNJFKP.ELAJAIDPJAD(NJBJIIIACEP.OAAMGFLINOB[l]);
			}
		}
		if (World.location == 21)
		{
			World.BELKHFPFEHC();
		}
		JFLEBEBCGFA.GBENKOEOEGF();
		if (NEGAFEHECNL.GOEACIHJCCJ < 0)
		{
			NEGAFEHECNL.GOEACIHJCCJ = Mathf.Abs(NEGAFEHECNL.GOEACIHJCCJ);
		}
		if (NEGAFEHECNL.GOEACIHJCCJ > 0 && NEGAFEHECNL.LODPJDDLEKI == 0)
		{
			if ((NEGAFEHECNL.GOEACIHJCCJ >= 800 && NEGAFEHECNL.GOEACIHJCCJ < 900) || NEGAFEHECNL.GOEACIHJCCJ == 980)
			{
				NEGAFEHECNL.BLJNNEDCMEI(NEGAFEHECNL.GOEACIHJCCJ, 1, 2, 3);
				NEGAFEHECNL.NNMDEFLLNBF = 3;
			}
			else
			{
				NEGAFEHECNL.BLJNNEDCMEI(NEGAFEHECNL.GOEACIHJCCJ, 1, 2);
			}
			NEGAFEHECNL.IMJHCHECCED -= 30f;
			NEGAFEHECNL.GOEACIHJCCJ = -NEGAFEHECNL.GOEACIHJCCJ;
		}
		BLNKDHIGFAN.ICGNAJFLAHL();
		BLNKDHIGFAN.EJAPALGEFCL = GameObject.Find("Overlay");
		BLNKDHIGFAN.EJAPALGEFCL.SetActive(false);
		BLNKDHIGFAN.PFIJGMNAIAE = GameObject.Find("Overlay Camera");
		BLNKDHIGFAN.PFIJGMNAIAE.SetActive(false);
		if (LIPNHOMGGHF.JAKMHECDDBI() == 0 || NAEEIFNFBBO.JAGLANAHLMB == 0)
		{
			textLeftPrompt.text = "";
			textRightPrompt.text = "";
		}
		else if (HKJOAJOKOIJ.NAADDLFFIHG[HKJOAJOKOIJ.EMLDNFEIKCK].BPJFLJPKKJK == 11 || HKJOAJOKOIJ.NAADDLFFIHG[HKJOAJOKOIJ.EMLDNFEIKCK].BPJFLJPKKJK == 12)
		{
			textLeftPrompt.text = "SL";
			textRightPrompt.text = "SR";
		}
		leftPreview = NEGAFEHECNL.DINHHKKDJFK(-1);
		Characters.BGGLAOEGEAH(leftPreview);
		if (NAEEIFNFBBO.DOFPCPKMACA != 1f)
		{
			MCDCDEBALPI.AOBLBLNCFMM(Characters.gFedProfile, 1f, NAEEIFNFBBO.DOFPCPKMACA);
		}
		gLeftInfo.SetActive(false);
		Characters.gFedProfile.SetActive(false);
		rightPreview = NEGAFEHECNL.DINHHKKDJFK(1);
		Characters.IDGMJPFGHPA();
		Characters.ACAEDFNBMEP(rightPreview);
		if (NAEEIFNFBBO.DOFPCPKMACA != 1f)
		{
			MCDCDEBALPI.AOBLBLNCFMM(Characters.gProfile, 1f, NAEEIFNFBBO.DOFPCPKMACA);
		}
		gRightInfo.SetActive(false);
		Characters.gProfile.SetActive(false);
		if (gDiagnostics.activeSelf)
		{
			gDiagnostics.SetActive(false);
		}
	}

	private void Update()
	{
		HKJOAJOKOIJ.NCOEPCFFBJA();
		NEGAFEHECNL.GPPKMBAODNL();
		for (int i = 1; i <= NJBJIIIACEP.NBBBLJDBLNM; i++)
		{
			DFOGOCNBECG dFOGOCNBECG = NJBJIIIACEP.OAAMGFLINOB[i];
			if (LIPNHOMGGHF.CMOMBJMMOBK < 0f)
			{
				dFOGOCNBECG.LHFJJPOPIAA = 0f;
			}
			dFOGOCNBECG.NNNNEHCGICG();
			dFOGOCNBECG.BBICLKGGIGB();
		}
		if (HAPFAOIMGOL.HOEGNFNHMOA > 0)
		{
			HAPFAOIMGOL.DIJBHIAAIOF();
		}
		BLNKDHIGFAN.DIJBHIAAIOF();
		World.DIJBHIAAIOF();
		CHLPMKEGJBJ.PAHLOBEIDEA();
		int num = 0;
		if (NEGAFEHECNL.LODPJDDLEKI < 900 || NEGAFEHECNL.LODPJDDLEKI > 999)
		{
			if (NEGAFEHECNL.BOICBPIFBLJ == 1 && NEGAFEHECNL.IMJHCHECCED > 0f && Mathf.Abs(NEGAFEHECNL.PEJALFBEOKC) < 10)
			{
				num = 1;
			}
			if (NEGAFEHECNL.BOICBPIFBLJ == 3 && HJMNFNHBABO.ENHEGKHJLPB > 200f && HJMNFNHBABO.PIEMLEPEDFN == 0)
			{
				num = 1;
			}
		}
		if (num > 0)
		{
			if (leftPreview > 0)
			{
				int num2 = 0;
				if (HKJOAJOKOIJ.NAADDLFFIHG[HKJOAJOKOIJ.EMLDNFEIKCK].IOIJFFLMBCH[1] > 0 || HKJOAJOKOIJ.NAADDLFFIHG[HKJOAJOKOIJ.EMLDNFEIKCK].FHBEOIPFFDA == 1 || HKJOAJOKOIJ.NAADDLFFIHG[HKJOAJOKOIJ.EMLDNFEIKCK].PNGFDALFGLE == 1f)
				{
					num2 = 1;
				}
				if (FindIconClick(gLeftInfo, 50f * NAEEIFNFBBO.IADPBBEPJKF) > 0)
				{
					num2 = 1;
				}
				if (num2 > 0)
				{
					gLeftInfo.SetActive(false);
					Characters.gFedProfile.SetActive(true);
					Characters.gFedProfile.transform.SetAsLastSibling();
				}
				else
				{
					gLeftInfo.SetActive(true);
					Characters.gFedProfile.SetActive(false);
				}
			}
			if (rightPreview > 0)
			{
				int num3 = 0;
				if (HKJOAJOKOIJ.NAADDLFFIHG[HKJOAJOKOIJ.EMLDNFEIKCK].IOIJFFLMBCH[1] > 0 || HKJOAJOKOIJ.NAADDLFFIHG[HKJOAJOKOIJ.EMLDNFEIKCK].OHEIJEDGKLJ == 1 || HKJOAJOKOIJ.NAADDLFFIHG[HKJOAJOKOIJ.EMLDNFEIKCK].EMJMDDNMFFA == 1f)
				{
					num3 = 1;
				}
				if (FindIconClick(gRightInfo, 50f * NAEEIFNFBBO.IADPBBEPJKF) > 0)
				{
					num3 = 1;
				}
				if (num3 > 0)
				{
					gRightInfo.SetActive(false);
					Characters.gProfile.SetActive(true);
					Characters.gProfile.transform.SetAsLastSibling();
				}
				else
				{
					gRightInfo.SetActive(true);
					Characters.gProfile.SetActive(false);
				}
			}
		}
		else
		{
			gLeftInfo.SetActive(false);
			Characters.gFedProfile.SetActive(false);
			gRightInfo.SetActive(false);
			Characters.gProfile.SetActive(false);
		}
		if (NEGAFEHECNL.LODPJDDLEKI == 0 && LIPNHOMGGHF.CMOMBJMMOBK >= 0f)
		{
			LIPNHOMGGHF.CMOMBJMMOBK = -1f;
		}
		if (!(LIPNHOMGGHF.CMOMBJMMOBK < -15f))
		{
			return;
		}
		if (LIPNHOMGGHF.BCKLOCJPIMD == 6)
		{
			LIPNHOMGGHF.KPGECHOBMDG = 11;
		}
		if (LIPNHOMGGHF.KPGECHOBMDG == 0)
		{
			if (Progress.progress >= 10)
			{
				if (NAEEIFNFBBO.CBMHGKFFHJE == 1)
				{
					if (Progress.progress > 10)
					{
						LIPNHOMGGHF.KPGECHOBMDG = 23;
					}
					else
					{
						LIPNHOMGGHF.KPGECHOBMDG = 20;
					}
				}
				else
				{
					LIPNHOMGGHF.KPGECHOBMDG = 12;
				}
				if (NEGAFEHECNL.GOEACIHJCCJ == -980 && Progress.progress == 10)
				{
					if (Progress.hours < Progress.callTime)
					{
						Progress.hours = Progress.callTime;
						Progress.minutes = 0;
					}
					if (NAEEIFNFBBO.EPNLHPHFEOB > 0)
					{
						FFCEGMEAIBP.LOBDMDPMFLK = 0;
						LIPNHOMGGHF.KPGECHOBMDG = 50;
					}
					else
					{
						Progress.MGPKKCMAAGE(Progress.date);
						Progress.EEANPLJLLMA();
						FFCEGMEAIBP.LOBDMDPMFLK = 1;
						LIPNHOMGGHF.KPGECHOBMDG = 50;
						NEGAFEHECNL.DAEPIEPBIBA = World.location;
					}
				}
				if (Progress.show[Progress.date] == -2 && Progress.result[Progress.date] != 0)
				{
					if (Progress.progress < 12)
					{
						LIPNHOMGGHF.KPGECHOBMDG = 22;
					}
					else
					{
						LIPNHOMGGHF.KPGECHOBMDG = 23;
					}
				}
			}
			else if (NEGAFEHECNL.ONMHENKFKEA() > 0)
			{
				LIPNHOMGGHF.KPGECHOBMDG = 70;
			}
			else
			{
				LIPNHOMGGHF.KPGECHOBMDG = 20;
			}
		}
		World.location = NEGAFEHECNL.DAEPIEPBIBA;
		LIPNHOMGGHF.PMIIOCMHEAE(LIPNHOMGGHF.KPGECHOBMDG);
	}

	private void LateUpdate()
	{
		NJBJIIIACEP.MKFMMIPFKKC();
	}

	public static int FindIconClick(GameObject ONDIFGLBIKK, float HAFBGEAMBMI)
	{
		//IL_001e: Unknown result type (might be due to invalid IL or missing references)
		//IL_002e: Unknown result type (might be due to invalid IL or missing references)
		//IL_0068: Unknown result type (might be due to invalid IL or missing references)
		//IL_0078: Unknown result type (might be due to invalid IL or missing references)
		int result = 0;
		if (HKJOAJOKOIJ.EOOBMIDCKIF > 0f && NAEEIFNFBBO.FHPCDHIGILG(HKJOAJOKOIJ.OLGCBGHOKDA, HKJOAJOKOIJ.NAHLPJKCPAO, ONDIFGLBIKK.transform.position.x, ONDIFGLBIKK.transform.position.y) < HAFBGEAMBMI)
		{
			result = 1;
		}
		if (NAEEIFNFBBO.BDLIKACHFDK > 0)
		{
			for (int i = 0; i < HKJOAJOKOIJ.LKCNKOJGIPD; i++)
			{
				if (NAEEIFNFBBO.FHPCDHIGILG(HKJOAJOKOIJ.GMFBPIPOCEH[i], HKJOAJOKOIJ.KIELPDJDKAO[i], ONDIFGLBIKK.transform.position.x, ONDIFGLBIKK.transform.position.y) < HAFBGEAMBMI)
				{
					if (HKJOAJOKOIJ.GMFBPIPOCEH[i] <= (float)(Screen.width / 2) && HKJOAJOKOIJ.CLMFLPKAJKD[i] <= (float)(Screen.width / 2))
					{
						result = 1;
					}
					if (HKJOAJOKOIJ.GMFBPIPOCEH[i] > (float)(Screen.width / 2) && HKJOAJOKOIJ.CLMFLPKAJKD[i] > (float)(Screen.width / 2))
					{
						result = 1;
					}
				}
			}
		}
		return result;
	}
}

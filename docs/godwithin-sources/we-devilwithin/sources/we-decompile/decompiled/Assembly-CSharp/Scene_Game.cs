using System.Collections;
using UnityEngine;
using UnityEngine.UI;

public class Scene_Game : MonoBehaviour
{
	public GameObject gDiagnostics;

	public Text textDiagnostics;

	public int gotim;

	private IEnumerator PAABNEIKBLH()
	{
		yield return (object)new WaitForEndOfFrame();
		if (LIPNHOMGGHF.CMOMBJMMOBK > 0f)
		{
			MCDCDEBALPI.PAABNEIKBLH();
		}
	}

	private void Update()
	{
		int num = 0;
		BJMGCKGNCHO bJMGCKGNCHO = HKJOAJOKOIJ.NAADDLFFIHG[HKJOAJOKOIJ.EMLDNFEIKCK];
		if (NEGAFEHECNL.LODPJDDLEKI == 0 || NEGAFEHECNL.EJFHLGMHAHB == 0)
		{
			if (HKJOAJOKOIJ.EOOBMIDCKIF == 1f && HKJOAJOKOIJ.GMCCPOAIBHC > (float)Screen.width * 0.44f && HKJOAJOKOIJ.GMCCPOAIBHC < (float)Screen.width * 0.56f && HKJOAJOKOIJ.MINFPCEENFN < (float)Screen.height * 0.14f && LIPNHOMGGHF.GCJKOBOBIGA == 0)
			{
				num = 1;
			}
			if ((bJMGCKGNCHO.DHBFOHLEFOD[1] > 0 || (bJMGCKGNCHO.DHBFOHLEFOD[2] > 0 && (FFCEGMEAIBP.LOBDMDPMFLK != 1 || NEGAFEHECNL.LODPJDDLEKI != 0))) && (bJMGCKGNCHO.NAIJAHOFCLC > 30 || bJMGCKGNCHO.FOAPDJMIFGP == 0))
			{
				num = 1;
			}
		}
		if (num > 0 && NAEEIFNFBBO.CBMHGKFFHJE == 1 && FFCEGMEAIBP.LOBDMDPMFLK < 0 && LIPNHOMGGHF.GCJKOBOBIGA == 0 && NEGAFEHECNL.LODPJDDLEKI == 0)
		{
			CHLPMKEGJBJ.DNNPEAOCDOG(CHLPMKEGJBJ.AKLKPBJBEBK, 1f);
			num = 0;
			FFCEGMEAIBP.GEGCMDLMJAJ();
		}
		if (Input.GetKeyDown((KeyCode)112))
		{
			num = 1;
		}
		if (LIPNHOMGGHF.GCJKOBOBIGA == 0 && FFCEGMEAIBP.LOBDMDPMFLK == 0 && NJBJIIIACEP.OAAMGFLINOB[NJBJIIIACEP.MLLALIOOPEP].DMEDPMIPBAO > 0)
		{
			num = 0;
		}
		if (LIPNHOMGGHF.CMOMBJMMOBK > 10f && num != 0 && HKJOAJOKOIJ.LMADDGDMBGB == 0f)
		{
			if (LIPNHOMGGHF.GCJKOBOBIGA == 0)
			{
				CHLPMKEGJBJ.DNNPEAOCDOG(CHLPMKEGJBJ.AKLKPBJBEBK, 1f);
				LIPNHOMGGHF.FIIAPDCOMBN(1);
				HKJOAJOKOIJ.LMADDGDMBGB = 10f;
			}
			else
			{
				CHLPMKEGJBJ.DNNPEAOCDOG(CHLPMKEGJBJ.PAJJMPLBDPL, 1f);
				HKJOAJOKOIJ.LMADDGDMBGB = 10f;
				LIPNHOMGGHF.FIIAPDCOMBN(0);
			}
		}
		if (LPCGIBCKCLO.DMEPNPKLGFG < 2)
		{
			if (NAEEIFNFBBO.GAABAPFHBPM == 0 && Input.GetKey((KeyCode)102))
			{
				if (Time.timeScale != 0.25f)
				{
					Time.timeScale = 0.25f;
					Application.targetFrameRate = Mathf.RoundToInt(30f * Time.timeScale);
				}
			}
			else
			{
				float num2 = NAEEIFNFBBO.NAIJHIHKJOP;
				if (num2 > 2f)
				{
					num2 = 2f;
				}
				if (Time.timeScale != num2)
				{
					Time.timeScale = num2;
					Application.targetFrameRate = Mathf.RoundToInt(30f * num2);
					if (NAEEIFNFBBO.GAABAPFHBPM == 1 && NAEEIFNFBBO.FMAFNEMAJDO > 0)
					{
						if (num2 > 1f && num2 < 2f)
						{
							QualitySettings.vSyncCount = 0;
						}
						else
						{
							QualitySettings.vSyncCount = 3 - (int)num2;
						}
					}
					else if (QualitySettings.vSyncCount > 0)
					{
						if (num2 > 1f)
						{
							QualitySettings.vSyncCount = 1;
						}
						else
						{
							QualitySettings.vSyncCount = 2;
						}
					}
				}
			}
		}
		if (LIPNHOMGGHF.GCJKOBOBIGA != 0)
		{
			Time.timeScale = 0f;
		}
		HKJOAJOKOIJ.NCOEPCFFBJA();
		if (LIPNHOMGGHF.GCJKOBOBIGA > 0)
		{
			LIPNHOMGGHF.OPBBKBAJJHA();
		}
		if (LIPNHOMGGHF.GCJKOBOBIGA == 0)
		{
			LPCGIBCKCLO.FIADAAKMPNI += 1f * MBLIOKEDHHB.MCJHGEHEPMD;
			CHLPMKEGJBJ.LEIGPJIFJJL();
			if (FFCEGMEAIBP.LOBDMDPMFLK >= 2 && FFCEGMEAIBP.AEKLGCEFIHM > 0)
			{
				FFCEGMEAIBP.FLOHFJIGHNK();
			}
			if (FFCEGMEAIBP.LOBDMDPMFLK != 0 && NEGAFEHECNL.LODPJDDLEKI == 0)
			{
				FFCEGMEAIBP.FGFMHFNMLMA();
			}
			if (FFCEGMEAIBP.LOBDMDPMFLK == 0)
			{
				Progress.HIKKPDLNGNA();
			}
			if (NAEEIFNFBBO.BDLIKACHFDK >= 2)
			{
				HKJOAJOKOIJ.CHCPOJNMDPO();
			}
			NJBJIIIACEP.PEKFEEFCGKK();
			if (NAEEIFNFBBO.HJDAFAKMJAP >= 2)
			{
				NJBJIIIACEP.PGOCNBKINLO();
			}
			if (NJBJIIIACEP.MLLALIOOPEP > 0)
			{
				NJBJIIIACEP.OAAMGFLINOB[NJBJIIIACEP.MLLALIOOPEP].KDCJHCFGGBG = 0f;
			}
			if (HAPFAOIMGOL.HOEGNFNHMOA > 0)
			{
				HAPFAOIMGOL.DIJBHIAAIOF();
			}
			if (JFLEBEBCGFA.LLODPDKEEJG > 0)
			{
				JFLEBEBCGFA.DIJBHIAAIOF();
			}
			if (World.ringShape > 0)
			{
				World.HLNLHDOIBIC();
			}
			if (ALIGLHEIAGO.AABNMPIJODF > 0)
			{
				ALIGLHEIAGO.DIJBHIAAIOF();
			}
			for (int i = 1; i <= ALIGLHEIAGO.GGEDPKLMLDG; i++)
			{
				ALIGLHEIAGO.FKKJCLGIGIM[i].DIJBHIAAIOF();
			}
			World.DIJBHIAAIOF();
			CHLPMKEGJBJ.PAHLOBEIDEA();
			if (BLNKDHIGFAN.BPJFLJPKKJK != 6)
			{
				BLNKDHIGFAN.DIJBHIAAIOF();
			}
			if (NAEEIFNFBBO.HJDAFAKMJAP > 0)
			{
				FFCEGMEAIBP.HLEDBJJDLIA();
			}
			FFCEGMEAIBP.JJEJCPLOLLI();
			if (FFCEGMEAIBP.OHBEGHIIHJB > 0 && FFCEGMEAIBP.NJPKCMBLMLG <= 0)
			{
				NEGAFEHECNL.NBDLOOHFCMJ();
			}
			NEGAFEHECNL.GPPKMBAODNL();
			LIPNHOMGGHF.ALEIJFDLIHO();
			if ((NAEEIFNFBBO.CBMHGKFFHJE > 0 || World.arenaShape >= 5) && FFCEGMEAIBP.LOBDMDPMFLK != 0 && NAEEIFNFBBO.FBIOCJBMOPD != 0)
			{
				int kLDJKHPCDHM = MCDCDEBALPI.EGKAHAEMFPH * 1000;
				if (NAEEIFNFBBO.PMEEFNOLAGF(0, kLDJKHPCDHM, 1) == 0 || MCDCDEBALPI.HAPKMEAJPIP < 0)
				{
					((MonoBehaviour)this).StartCoroutine(PAABNEIKBLH());
				}
			}
			FFCEGMEAIBP.IDMOJGKKEBL();
		}
		if (LIPNHOMGGHF.KPGECHOBMDG != 0)
		{
			LIPNHOMGGHF.PMIIOCMHEAE(LIPNHOMGGHF.KPGECHOBMDG);
		}
		if (((Component)textDiagnostics).gameObject.activeSelf)
		{
			DFOGOCNBECG dFOGOCNBECG = NJBJIIIACEP.OAAMGFLINOB[NJBJIIIACEP.MLLALIOOPEP];
			textDiagnostics.text = "X=" + dFOGOCNBECG.NJDGEELLAKG.ToString("0.0") + " Y=" + dFOGOCNBECG.FNNBCDPJBIO.ToString("0.0") + " Z=" + dFOGOCNBECG.BMFDFFLPBOJ.ToString("0.0");
		}
	}

	private void Start()
	{
		LIPNHOMGGHF.NMGIGLPKPCM(50);
		if (NAEEIFNFBBO.GAABAPFHBPM >= 0)
		{
			gDiagnostics.SetActive(false);
		}
		if ((NAEEIFNFBBO.CBMHGKFFHJE > 0 || World.arenaShape >= 5) && FFCEGMEAIBP.LOBDMDPMFLK != 0 && NAEEIFNFBBO.FBIOCJBMOPD != 0)
		{
			MCDCDEBALPI.AHENIAIBEJO();
		}
		if (FFCEGMEAIBP.LOBDMDPMFLK == 0)
		{
			FFCEGMEAIBP.NNLFGGNEOEJ = NAEEIFNFBBO.LPNCPCPAIAF;
			NAEEIFNFBBO.LPNCPCPAIAF = 1;
		}
		if (FFCEGMEAIBP.LOBDMDPMFLK != 0)
		{
			FFCEGMEAIBP.PIMGMPBCODM();
			FFCEGMEAIBP.APHBIDDCMGP();
		}
		FFCEGMEAIBP.PEDMDKBFPOM();
		if (FFCEGMEAIBP.LOBDMDPMFLK == 0)
		{
			Characters.IBPHHBIPICL();
			World.location = Characters.c[Characters.star].location;
			World.oldLocation = World.location;
			if (World.location > 1 && World.ringShape > 0)
			{
				World.ringShape = -World.ringShape;
			}
			if (World.location <= 1 && World.ringShape < 0)
			{
				World.ringShape = -World.ringShape;
			}
		}
		if (NAEEIFNFBBO.CBMHGKFFHJE == 2 && Progress.show[Progress.date] <= 2)
		{
			World.FIPPFDFLBLL(Progress.fed);
		}
		World.ICGNAJFLAHL();
		ALIGLHEIAGO.ICGNAJFLAHL();
		if (FFCEGMEAIBP.LOBDMDPMFLK == 0)
		{
			HAPFAOIMGOL.OBNLOCICEEO();
			NJBJIIIACEP.OBNLOCICEEO();
			JFLEBEBCGFA.OBNLOCICEEO();
		}
		else
		{
			HAPFAOIMGOL.AKELNADFCNN();
			NJBJIIIACEP.BGIDMGILIEG();
			JFLEBEBCGFA.HHCPHNIJDKG();
		}
		if (FFCEGMEAIBP.LOBDMDPMFLK != 0 && FFCEGMEAIBP.AEKLGCEFIHM > 0)
		{
			FFCEGMEAIBP.MFIOAPKFAEF();
		}
		NEGAFEHECNL.IKIGLHLNOEO();
		if (NAEEIFNFBBO.HJDAFAKMJAP >= 2)
		{
			NJBJIIIACEP.HHLFNLLNKPP();
		}
		if (NAEEIFNFBBO.BDLIKACHFDK >= 2)
		{
			HKJOAJOKOIJ.PNOKPKFDMAJ();
		}
		for (int i = 0; i <= HKJOAJOKOIJ.NGCNKGDDKGF; i++)
		{
			if (HKJOAJOKOIJ.NAADDLFFIHG[i].AHBNKMMMGFI > 0)
			{
				HKJOAJOKOIJ.NAADDLFFIHG[i].KHPMNKFNJHJ();
			}
		}
		BLNKDHIGFAN.ICGNAJFLAHL();
		BLNKDHIGFAN.EJAPALGEFCL = GameObject.Find("Overlay");
		BLNKDHIGFAN.EJAPALGEFCL.SetActive(false);
		BLNKDHIGFAN.PFIJGMNAIAE = GameObject.Find("Overlay Camera");
		BLNKDHIGFAN.PFIJGMNAIAE.SetActive(false);
		if (FFCEGMEAIBP.LOBDMDPMFLK == 1 && FFCEGMEAIBP.CPIENHFFDCN > 0f && FFCEGMEAIBP.EBMPAEBEMNE != -3)
		{
			FFCEGMEAIBP.CDKIEOBHCKE(FFCEGMEAIBP.ANMHOOBBIPL(), FFCEGMEAIBP.IHGGIEKCDCB());
		}
		LIPNHOMGGHF.EBLNPCLEMLC = ((Component)LIPNHOMGGHF.JPABICKOAEO.transform.Find("Blackout")).gameObject;
		LIPNHOMGGHF.EBLNPCLEMLC.transform.SetAsLastSibling();
		LIPNHOMGGHF.EBLNPCLEMLC.SetActive(false);
		LIPNHOMGGHF.JGPLEOJECIN = 0f;
		LIPNHOMGGHF.NJMCKLKCCAG = 0f;
	}

	private void LateUpdate()
	{
		NJBJIIIACEP.MKFMMIPFKKC();
		HAPFAOIMGOL.MKFMMIPFKKC();
		if (BLNKDHIGFAN.BPJFLJPKKJK == 6)
		{
			BLNKDHIGFAN.DIJBHIAAIOF();
		}
	}
}

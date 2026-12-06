using UnityEngine;

public class Scene_Loading : MonoBehaviour
{
	public GameObject gLoader;

	public GameObject gLoadMeter;

	public float loadProgress;

	public float loadTarget;

	public float fakeProgress;

	private void FGLPFLOJFHP()
	{
		//IL_016d: Unknown result type (might be due to invalid IL or missing references)
		loadTarget = 0f;
		if (NAEEIFNFBBO.GLOMEBMODKM >= 2)
		{
			loadTarget += 0.15f;
		}
		if (NAEEIFNFBBO.OBFIKKAHNMO[0] < 0f)
		{
			loadTarget += 0.15f;
		}
		if (NAEEIFNFBBO.OBFIKKAHNMO[1] < 0f)
		{
			loadTarget += 0.15f;
		}
		if (NAEEIFNFBBO.OBFIKKAHNMO[2] < 0f)
		{
			loadTarget += 0.15f;
		}
		if (NAEEIFNFBBO.OBFIKKAHNMO[3] < 0f)
		{
			loadTarget += 0.15f;
		}
		if (NAEEIFNFBBO.OBFIKKAHNMO[4] < 0f)
		{
			loadTarget += 0.15f;
		}
		if (NAEEIFNFBBO.ALGNLFLPMHI == 1 && loadTarget < 0.9f)
		{
			if (fakeProgress < 0.1f)
			{
				fakeProgress += 0.01f;
			}
		}
		else
		{
			fakeProgress = 0.1f;
		}
		loadTarget += fakeProgress;
		if (loadTarget > 1f)
		{
			loadTarget = 1f;
		}
		loadProgress = NAEEIFNFBBO.IFDOICDHAFC(loadProgress, loadTarget, 0.2f, 0.01f);
		gLoadMeter.transform.localScale = new Vector3(loadProgress, 1f, 1f);
		if (LIPNHOMGGHF.CMOMBJMMOBK > 10f || NAEEIFNFBBO.GAABAPFHBPM != 10)
		{
			gLoader.SetActive(true);
		}
	}

	private void Update()
	{
		LIPNHOMGGHF.CMOMBJMMOBK += 1f;
		FGLPFLOJFHP();
		if (NAEEIFNFBBO.GLOMEBMODKM < 2 && LIPNHOMGGHF.CMOMBJMMOBK >= 2f)
		{
			NAEEIFNFBBO.GLOMEBMODKM = 2;
			GLPGLJAJJOP.NBKINICNEMG();
		}
		if (NAEEIFNFBBO.ALGNLFLPMHI < 0 && LIPNHOMGGHF.CMOMBJMMOBK >= 3f)
		{
			if (NAEEIFNFBBO.OBFIKKAHNMO[0] == 0f)
			{
				CHLPMKEGJBJ.ICGNAJFLAHL();
				NAEEIFNFBBO.OBFIKKAHNMO[0] = -1f;
			}
			if (NAEEIFNFBBO.OBFIKKAHNMO[1] == 0f)
			{
				CHLPMKEGJBJ.GOLIDGCCCPC();
				NAEEIFNFBBO.OBFIKKAHNMO[1] = -1f;
			}
			if (NAEEIFNFBBO.OBFIKKAHNMO[2] == 0f)
			{
				MCDCDEBALPI.ICGNAJFLAHL();
				NAEEIFNFBBO.OBFIKKAHNMO[2] = -1f;
			}
			if (NAEEIFNFBBO.OBFIKKAHNMO[3] == 0f)
			{
				PFKAPGFJKHH.LHCPFLNOCNC();
				NAEEIFNFBBO.OBFIKKAHNMO[3] = -1f;
			}
			if (NAEEIFNFBBO.OBFIKKAHNMO[4] == 0f)
			{
				PFKAPGFJKHH.OGKINFCMNKM();
				NAEEIFNFBBO.OBFIKKAHNMO[4] = -1f;
			}
		}
		if (NAEEIFNFBBO.ALGNLFLPMHI == 0)
		{
			if (LIPNHOMGGHF.CMOMBJMMOBK >= 3f && NAEEIFNFBBO.OBFIKKAHNMO[0] == 0f)
			{
				CHLPMKEGJBJ.ICGNAJFLAHL();
				NAEEIFNFBBO.OBFIKKAHNMO[0] = -1f;
			}
			if (LIPNHOMGGHF.CMOMBJMMOBK >= 8f && NAEEIFNFBBO.OBFIKKAHNMO[2] == 0f)
			{
				MCDCDEBALPI.ICGNAJFLAHL();
				NAEEIFNFBBO.OBFIKKAHNMO[2] = -1f;
			}
			if (LIPNHOMGGHF.CMOMBJMMOBK >= 13f && NAEEIFNFBBO.OBFIKKAHNMO[4] == 0f)
			{
				PFKAPGFJKHH.OGKINFCMNKM();
				NAEEIFNFBBO.OBFIKKAHNMO[4] = -1f;
			}
			if (LIPNHOMGGHF.CMOMBJMMOBK >= 18f && NAEEIFNFBBO.OBFIKKAHNMO[1] == 0f)
			{
				CHLPMKEGJBJ.GOLIDGCCCPC();
				NAEEIFNFBBO.OBFIKKAHNMO[1] = -1f;
			}
			if (LIPNHOMGGHF.CMOMBJMMOBK >= 23f && NAEEIFNFBBO.OBFIKKAHNMO[3] == 0f)
			{
				PFKAPGFJKHH.LHCPFLNOCNC();
				NAEEIFNFBBO.OBFIKKAHNMO[3] = -1f;
			}
		}
		if (NAEEIFNFBBO.ALGNLFLPMHI == 1 && LIPNHOMGGHF.CMOMBJMMOBK >= 3f)
		{
			if (LIPNHOMGGHF.CMOMBJMMOBK == 3f)
			{
				Debug.Log((object)"Requesting gradual loading of asset bundles");
				NAEEIFNFBBO.FGCELHNNLBM[0] = NAEEIFNFBBO.KIIIGAMJGCG("sound");
				NAEEIFNFBBO.FGCELHNNLBM[1] = NAEEIFNFBBO.KIIIGAMJGCG("music");
				NAEEIFNFBBO.FGCELHNNLBM[2] = NAEEIFNFBBO.KIIIGAMJGCG("sprites");
				NAEEIFNFBBO.FGCELHNNLBM[3] = NAEEIFNFBBO.KIIIGAMJGCG("costumes");
				NAEEIFNFBBO.FGCELHNNLBM[4] = NAEEIFNFBBO.KIIIGAMJGCG("world");
			}
			for (int i = 0; i <= NAEEIFNFBBO.MCJNONPFBPK; i++)
			{
				if (NAEEIFNFBBO.OBFIKKAHNMO[i] >= 0f)
				{
					NAEEIFNFBBO.OBFIKKAHNMO[i] = ((AsyncOperation)NAEEIFNFBBO.FGCELHNNLBM[i]).progress;
				}
				if (NAEEIFNFBBO.OBFIKKAHNMO[i] >= 1f)
				{
					if (i == 0)
					{
						CHLPMKEGJBJ.HNMGDHBNPMH = NAEEIFNFBBO.FGCELHNNLBM[i].assetBundle;
						CHLPMKEGJBJ.ICGNAJFLAHL();
					}
					if (i == 1)
					{
						CHLPMKEGJBJ.INOBGCHNAAL = NAEEIFNFBBO.FGCELHNNLBM[i].assetBundle;
						CHLPMKEGJBJ.GOLIDGCCCPC();
					}
					if (i == 2)
					{
						MCDCDEBALPI.JPJABHCDPNA = NAEEIFNFBBO.FGCELHNNLBM[i].assetBundle;
						MCDCDEBALPI.ICGNAJFLAHL();
					}
					if (i == 3)
					{
						PFKAPGFJKHH.HGKFCNAJFAK = NAEEIFNFBBO.FGCELHNNLBM[i].assetBundle;
						PFKAPGFJKHH.LHCPFLNOCNC();
					}
					if (i == 4)
					{
						PFKAPGFJKHH.MHONLAPDCBI = NAEEIFNFBBO.FGCELHNNLBM[i].assetBundle;
						PFKAPGFJKHH.OGKINFCMNKM();
					}
					NAEEIFNFBBO.OBFIKKAHNMO[i] = -1f;
				}
			}
		}
		if (!(loadProgress >= 1f))
		{
			return;
		}
		int num = 0;
		if (HKJOAJOKOIJ.NGCNKGDDKGF > 0 && HKJOAJOKOIJ.NAADDLFFIHG[HKJOAJOKOIJ.NGCNKGDDKGF].AHBNKMMMGFI > 0 && NAEEIFNFBBO.NFDLLJCEGMO > 0)
		{
			if (HKJOAJOKOIJ.OLJFIDHJALH < 0)
			{
				HKJOAJOKOIJ.OLJFIDHJALH++;
				if (NAEEIFNFBBO.KOJHOLFFKFG > 0)
				{
					HKJOAJOKOIJ.OLJFIDHJALH = 0;
				}
			}
			if (NAEEIFNFBBO.GAABAPFHBPM > 0 && NAEEIFNFBBO.GAABAPFHBPM < 10)
			{
				for (int j = 1; j <= HKJOAJOKOIJ.NGCNKGDDKGF; j++)
				{
					if (HKJOAJOKOIJ.NAADDLFFIHG[j].AHBNKMMMGFI > 0 && HKJOAJOKOIJ.NAADDLFFIHG[j].BPJFLJPKKJK != 2 && (GLPGLJAJJOP.APPDIBENDAH.padName[j] != HKJOAJOKOIJ.NAADDLFFIHG[j].CMECDGMCMLC || GLPGLJAJJOP.APPDIBENDAH.padType[j] == 0))
					{
						Debug.Log((object)("Requesting configuration at port" + j + " because " + GLPGLJAJJOP.APPDIBENDAH.padName[j] + " != " + HKJOAJOKOIJ.NAADDLFFIHG[j].CMECDGMCMLC));
						num = 1;
						GLPGLJAJJOP.CIANHEGIANJ = 1;
					}
				}
			}
			if (NAEEIFNFBBO.ONJGKKGIFDK == 0 && NAEEIFNFBBO.KOJHOLFFKFG <= 0 && NAEEIFNFBBO.GNPGIBKGJOP > 0)
			{
				num = 1;
			}
		}
		if (num > 0)
		{
			LIPNHOMGGHF.PMIIOCMHEAE(7);
		}
		else
		{
			LIPNHOMGGHF.PMIIOCMHEAE(1);
		}
	}

	private void Start()
	{
		//IL_0020: Unknown result type (might be due to invalid IL or missing references)
		LIPNHOMGGHF.NMGIGLPKPCM(0);
		gLoadMeter.transform.localScale = new Vector3(0f, 1f, 1f);
		gLoader.SetActive(false);
	}
}

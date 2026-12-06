using UnityEngine;
using UnityEngine.UI;

public class Scene_Trophies : MonoBehaviour
{
	public GameObject[] gFed = (GameObject[])(object)new GameObject[11];

	private void Start()
	{
		LIPNHOMGGHF.NMGIGLPKPCM(6);
		if (Progress.MLKIHFDCAEE() > 0 || Progress.BNMKOFKMJBI(2) > 0)
		{
			CHLPMKEGJBJ.DNNPEAOCDOG(CHLPMKEGJBJ.JOPLJHCBICG[9], 0f, 0.5f);
		}
		else
		{
			CHLPMKEGJBJ.DNNPEAOCDOG(CHLPMKEGJBJ.JOPLJHCBICG[8], 0f, 0.25f);
		}
		for (int i = 1; i <= 10; i++)
		{
			if (NAEEIFNFBBO.DOFPCPKMACA < 1f)
			{
				MCDCDEBALPI.PKBDPLIFEIL(gFed[i], NAEEIFNFBBO.DOFPCPKMACA, NAEEIFNFBBO.DOFPCPKMACA);
			}
			if ((NAEEIFNFBBO.CBMHGKFFHJE == 0 && Progress.trophies[i, 0] == 0) || (NAEEIFNFBBO.CBMHGKFFHJE == 1 && Characters.c[Characters.star].experience[i] == 0))
			{
				MCDCDEBALPI.MJIGCIEMLHK(gFed[i], 0.2f);
			}
			for (int j = 1; j <= 5; j++)
			{
				GameObject gameObject = ((Component)gFed[i].transform.Find("Belts/Belt0" + j)).gameObject;
				if ((i == 8 && j == 4) || i == 10 || (i >= Characters.school && j == 5))
				{
					gameObject.SetActive(false);
					continue;
				}
				if (j >= 1 && j <= 4)
				{
					MCDCDEBALPI.EINOINHHOJL(gameObject, i, j);
				}
				if (j == 5 && Progress.trophies[i, j] >= 2)
				{
					gameObject.GetComponent<Image>().sprite = MCDCDEBALPI.AILDKPLCGPH;
				}
				if ((NAEEIFNFBBO.CBMHGKFFHJE == 0 && Progress.trophies[i, j] == 0) || (NAEEIFNFBBO.CBMHGKFFHJE == 1 && Progress.titles[i, j] == 0))
				{
					MCDCDEBALPI.MJIGCIEMLHK(gameObject, 0.1f);
					if (j >= 1 && j <= 4)
					{
						MCDCDEBALPI.MJIGCIEMLHK(((Component)gameObject.transform.Find("Design")).gameObject, 0.1f);
					}
				}
			}
		}
	}

	private void Update()
	{
		HKJOAJOKOIJ.NCOEPCFFBJA();
		_ = HKJOAJOKOIJ.NAADDLFFIHG[HKJOAJOKOIJ.EMLDNFEIKCK];
		if (LIPNHOMGGHF.CMOMBJMMOBK > 10f && LIPNHOMGGHF.PIEMLEPEDFN == 0 && (HKJOAJOKOIJ.EOOBMIDCKIF == 1f || HKJOAJOKOIJ.NAADDLFFIHG[HKJOAJOKOIJ.EMLDNFEIKCK].HPOKFBBGEBG() != 0f || Input.GetKeyDown((KeyCode)27)))
		{
			CHLPMKEGJBJ.DNNPEAOCDOG(CHLPMKEGJBJ.AKLKPBJBEBK);
			LIPNHOMGGHF.PIEMLEPEDFN = -1;
		}
		if (LIPNHOMGGHF.PIEMLEPEDFN <= -1)
		{
			LIPNHOMGGHF.PMIIOCMHEAE(LIPNHOMGGHF.ONPMBOMLHJM);
		}
	}
}

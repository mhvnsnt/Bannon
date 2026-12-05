using UnityEngine;
using UnityEngine.UI;

public class Scene_Calibration : MonoBehaviour
{
	public int foc = 1;

	public Text textInstruct;

	public GameObject[] gHighlight = (GameObject[])(object)new GameObject[21];

	private void Start()
	{
		LIPNHOMGGHF.NMGIGLPKPCM(9);
		LIPNHOMGGHF.ICGNAJFLAHL();
		LIPNHOMGGHF.LODNAHGPBED();
		LIPNHOMGGHF.LLOKIKPOBON.SetActive(false);
		gHighlight[0] = GameObject.Find("Controller");
		for (int i = 1; i <= 20; i++)
		{
			gHighlight[i] = ((Component)gHighlight[0].transform.Find("Highlight" + i.ToString("00"))).gameObject;
			gHighlight[i].SetActive(false);
		}
	}

	private void Update()
	{
		//IL_00d7: Unknown result type (might be due to invalid IL or missing references)
		//IL_024f: Unknown result type (might be due to invalid IL or missing references)
		//IL_027b: Unknown result type (might be due to invalid IL or missing references)
		HKJOAJOKOIJ.NCOEPCFFBJA();
		BJMGCKGNCHO bJMGCKGNCHO = HKJOAJOKOIJ.NAADDLFFIHG[HKJOAJOKOIJ.EMLDNFEIKCK];
		if (LIPNHOMGGHF.CMOMBJMMOBK > 10f && HKJOAJOKOIJ.LMADDGDMBGB <= 0f && bJMGCKGNCHO.PLFGKLGCOMD > 0 && foc >= 1 && foc <= 20 && bJMGCKGNCHO.DPGCLLNMAEA(foc) >= 0)
		{
			CHLPMKEGJBJ.DNNPEAOCDOG(CHLPMKEGJBJ.ONLPNAANOAH);
			foc++;
			HKJOAJOKOIJ.LMADDGDMBGB = 10f;
			if (foc > 20)
			{
				CHLPMKEGJBJ.DNNPEAOCDOG(CHLPMKEGJBJ.JOPLJHCBICG[2], 0f, 0.25f);
				textInstruct.text = "Calibration complete! Press any button to exit...";
				((Graphic)textInstruct).color = new Color(0.3f, 0.7f, 0.3f);
				HKJOAJOKOIJ.GLLPCHHBEJH(HKJOAJOKOIJ.EMLDNFEIKCK);
				HKJOAJOKOIJ.GADIFHCKGON = "Calibrated " + bJMGCKGNCHO.CMECDGMCMLC;
				GLPGLJAJJOP.CIANHEGIANJ = 1;
			}
		}
		if (foc <= 6 && bJMGCKGNCHO.PLFGKLGCOMD > 0)
		{
			for (int i = 1; i < HKJOAJOKOIJ.MDMEMGKAOOF.Length; i++)
			{
				HKJOAJOKOIJ.KFKGIODFHPF[i] = 0;
				if (Input.GetAxis(HKJOAJOKOIJ.MDMEMGKAOOF[i] + "_" + bJMGCKGNCHO.PLFGKLGCOMD) <= -1f)
				{
					HKJOAJOKOIJ.KFKGIODFHPF[i] = -1;
					Debug.Log((object)(HKJOAJOKOIJ.MDMEMGKAOOF[i] + " stuck at -1"));
				}
			}
		}
		for (int j = 1; j <= 20; j++)
		{
			if (foc == j)
			{
				gHighlight[j].SetActive(true);
			}
			else
			{
				gHighlight[j].SetActive(false);
			}
		}
		if (LIPNHOMGGHF.CMOMBJMMOBK > 10f && HKJOAJOKOIJ.LMADDGDMBGB <= 0f && LIPNHOMGGHF.PIEMLEPEDFN == 0)
		{
			if (foc > 20 && bJMGCKGNCHO.HPOKFBBGEBG() != 0f)
			{
				CHLPMKEGJBJ.DNNPEAOCDOG(CHLPMKEGJBJ.PAJJMPLBDPL);
				LIPNHOMGGHF.PIEMLEPEDFN = 1;
			}
			if (Input.GetKeyDown((KeyCode)27))
			{
				CHLPMKEGJBJ.DNNPEAOCDOG(CHLPMKEGJBJ.AKLKPBJBEBK);
				LIPNHOMGGHF.PIEMLEPEDFN = -1;
			}
			if (LIPNHOMGGHF.GIBJMFJBELJ.activeSelf && HKJOAJOKOIJ.EOOBMIDCKIF == 1f && Mathf.Abs(HKJOAJOKOIJ.MINFPCEENFN - LIPNHOMGGHF.GIBJMFJBELJ.transform.position.y) < 35f * NAEEIFNFBBO.PNHIGOBEEBB && Mathf.Abs(HKJOAJOKOIJ.GMCCPOAIBHC - LIPNHOMGGHF.GIBJMFJBELJ.transform.position.x) < 70f * NAEEIFNFBBO.IADPBBEPJKF)
			{
				CHLPMKEGJBJ.DNNPEAOCDOG(CHLPMKEGJBJ.AKLKPBJBEBK);
				LIPNHOMGGHF.PIEMLEPEDFN = -1;
			}
		}
		if (LIPNHOMGGHF.PIEMLEPEDFN < 0 && LIPNHOMGGHF.GIBJMFJBELJ.activeSelf)
		{
			MCDCDEBALPI.MJIGCIEMLHK(LIPNHOMGGHF.GIBJMFJBELJ, 1f);
		}
		if (Mathf.Abs(LIPNHOMGGHF.PIEMLEPEDFN) >= 5)
		{
			LIPNHOMGGHF.PMIIOCMHEAE(7);
		}
	}
}

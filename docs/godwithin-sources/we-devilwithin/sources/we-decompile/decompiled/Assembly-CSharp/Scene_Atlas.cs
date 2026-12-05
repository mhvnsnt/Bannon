using UnityEngine;
using UnityEngine.UI;

public class Scene_Atlas : MonoBehaviour
{
	public GameObject gHeader;

	public GameObject gTurnBar;

	public GameObject gFed;

	public Text textCommentary;

	public GameObject gGuide;

	public GameObject gTouchGuide;

	public GameObject gGamepadGuide;

	public GameObject gButtonCompass;

	public GameObject gLeftPrompt;

	public GameObject gRightPrompt;

	private void Start()
	{
		//IL_00e3: Unknown result type (might be due to invalid IL or missing references)
		LIPNHOMGGHF.NMGIGLPKPCM(29);
		LIPNHOMGGHF.LODNAHGPBED(0);
		Atlas.FBIKCFADNII();
		Atlas.CNLEFEDANEA();
		Atlas.oldFoc = Atlas.foc;
		if (Atlas.scale > 1f)
		{
			Atlas.scale = 0.75f;
			Atlas.targetScale = Atlas.scale;
		}
		Atlas.BBICLKGGIGB(1);
		Roster roster = Characters.fedData[Progress.fed];
		MCDCDEBALPI.BBLJCJMDDLO(gTurnBar, roster.colourR, roster.colourG, roster.colourB);
		if (LIPNHOMGGHF.BCKLOCJPIMD == 10 && HKJOAJOKOIJ.MIGGHFEEBMO > 0 && NAEEIFNFBBO.JAGLANAHLMB > 0)
		{
			if (NAEEIFNFBBO.BDLIKACHFDK == 0 || HKJOAJOKOIJ.NAADDLFFIHG[HKJOAJOKOIJ.EMLDNFEIKCK].BPJFLJPKKJK >= 11)
			{
				gTouchGuide.SetActive(false);
			}
			if (LIPNHOMGGHF.JAKMHECDDBI() > 0)
			{
				if (HKJOAJOKOIJ.OKJGPLCBHEO == 2)
				{
					gButtonCompass.transform.eulerAngles = new Vector3(0f, 0f, 180f);
				}
				if (HKJOAJOKOIJ.NAADDLFFIHG[HKJOAJOKOIJ.EMLDNFEIKCK].BPJFLJPKKJK >= 11 && HKJOAJOKOIJ.NAADDLFFIHG[HKJOAJOKOIJ.EMLDNFEIKCK].BPJFLJPKKJK <= 12)
				{
					gLeftPrompt.GetComponent<Image>().sprite = MCDCDEBALPI.CLNPBCHLEDE;
					gRightPrompt.GetComponent<Image>().sprite = MCDCDEBALPI.EBAIPFKGNAH;
				}
			}
			else
			{
				gGamepadGuide.SetActive(false);
			}
		}
		else
		{
			gGuide.SetActive(false);
		}
	}

	private void Update()
	{
		//IL_00e1: Unknown result type (might be due to invalid IL or missing references)
		//IL_010d: Unknown result type (might be due to invalid IL or missing references)
		HKJOAJOKOIJ.NCOEPCFFBJA();
		BJMGCKGNCHO bJMGCKGNCHO = HKJOAJOKOIJ.NAADDLFFIHG[HKJOAJOKOIJ.EMLDNFEIKCK];
		if (LIPNHOMGGHF.BCKLOCJPIMD == 10 && LIPNHOMGGHF.CMOMBJMMOBK > 10f && HKJOAJOKOIJ.MIGGHFEEBMO > 0 && NAEEIFNFBBO.JAGLANAHLMB > 0 && (HKJOAJOKOIJ.EOOBMIDCKIF > 0f || bJMGCKGNCHO.DPGGMLLEEDP() > 0f || bJMGCKGNCHO.HPOKFBBGEBG() != 0f))
		{
			CHLPMKEGJBJ.DNNPEAOCDOG(CHLPMKEGJBJ.ONLPNAANOAH);
			HKJOAJOKOIJ.LMADDGDMBGB = 10f;
			LIPNHOMGGHF.CMOMBJMMOBK = 0f;
			HKJOAJOKOIJ.MIGGHFEEBMO = 0;
			gGuide.SetActive(false);
		}
		if (LIPNHOMGGHF.CMOMBJMMOBK > 10f && LIPNHOMGGHF.PIEMLEPEDFN == 0)
		{
			if (bJMGCKGNCHO.PBCGIACDENG() != 0 || Input.GetKeyDown((KeyCode)27))
			{
				LIPNHOMGGHF.PIEMLEPEDFN = -1;
			}
			if (HKJOAJOKOIJ.EOOBMIDCKIF == 1f && Mathf.Abs(HKJOAJOKOIJ.MINFPCEENFN - LIPNHOMGGHF.GIBJMFJBELJ.transform.position.y) < 30f * NAEEIFNFBBO.PNHIGOBEEBB && Mathf.Abs(HKJOAJOKOIJ.GMCCPOAIBHC - LIPNHOMGGHF.GIBJMFJBELJ.transform.position.x) < 50f * NAEEIFNFBBO.IADPBBEPJKF)
			{
				LIPNHOMGGHF.PIEMLEPEDFN = -1;
			}
			if (LIPNHOMGGHF.PIEMLEPEDFN == -1)
			{
				if (LIPNHOMGGHF.BCKLOCJPIMD == 10)
				{
					CHLPMKEGJBJ.DNNPEAOCDOG(CHLPMKEGJBJ.EKGHMFKIJLP[1]);
				}
				else
				{
					CHLPMKEGJBJ.DNNPEAOCDOG(CHLPMKEGJBJ.AKLKPBJBEBK);
				}
			}
		}
		if (LIPNHOMGGHF.PIEMLEPEDFN < 0)
		{
			MCDCDEBALPI.MJIGCIEMLHK(LIPNHOMGGHF.GIBJMFJBELJ, 1f);
		}
		if (LIPNHOMGGHF.CMOMBJMMOBK > 10f && LIPNHOMGGHF.PIEMLEPEDFN == 0 && Input.touchCount <= 1)
		{
			Atlas.PIELJFKJFKF();
		}
		if (Input.touchCount > 1)
		{
			Atlas.startFoc = 0;
		}
		Atlas.BBICLKGGIGB();
		Atlas.CIHJBPIMGFF();
		textCommentary.text = Progress.CNAMECMHPLK(Progress.date, Progress.year);
		if (Atlas.foc > 0)
		{
			Text obj = textCommentary;
			obj.text = obj.text + " @ " + Atlas.name[Atlas.foc];
		}
		gFed.GetComponent<Image>().sprite = MCDCDEBALPI.HJMMBCFGCKA[Atlas.owner[Atlas.foc]];
		if (LIPNHOMGGHF.BCKLOCJPIMD == 10 && LIPNHOMGGHF.PIEMLEPEDFN <= -5)
		{
			Atlas.launchFoc = Atlas.foc;
			if (Atlas.owner[Atlas.foc] != Progress.fed)
			{
				Atlas.foc = Atlas.IEAIDIKOFGA(Progress.fed);
				Atlas.launchFoc = Atlas.foc;
				if (NAEEIFNFBBO.PMEEFNOLAGF(0, 1) == 0)
				{
					Atlas.foc = Atlas.IEAIDIKOFGA(0, Atlas.foc);
				}
			}
			Progress.territory[Progress.date] = Atlas.foc;
		}
		if (LIPNHOMGGHF.PIEMLEPEDFN <= -5 || LIPNHOMGGHF.PIEMLEPEDFN >= 45)
		{
			Debug.Log((object)("Leaving map with progress=" + Progress.progress));
			if (Progress.progress == 0)
			{
				IMNHOCBFGHJ.PBOFPNBOONL();
			}
			else
			{
				LIPNHOMGGHF.PMIIOCMHEAE(20);
			}
		}
	}
}

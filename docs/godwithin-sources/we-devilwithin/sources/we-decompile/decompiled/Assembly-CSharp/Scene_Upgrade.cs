using UnityEngine;
using UnityEngine.UI;

public class Scene_Upgrade : MonoBehaviour
{
	public GameObject gFeatures;

	public GameObject gPrice;

	public GameObject gDisclaimer;

	public GameObject gSubscription;

	public Text textPrice;

	public Text textDisclaimer;

	public int startedAsPaid;

	private void Start()
	{
		//IL_002a: Unknown result type (might be due to invalid IL or missing references)
		//IL_0034: Unknown result type (might be due to invalid IL or missing references)
		//IL_004a: Unknown result type (might be due to invalid IL or missing references)
		//IL_0054: Unknown result type (might be due to invalid IL or missing references)
		LIPNHOMGGHF.NMGIGLPKPCM(5);
		LIPNHOMGGHF.LODNAHGPBED();
		LIPNHOMGGHF.ICGNAJFLAHL();
		if (NAEEIFNFBBO.DOFPCPKMACA < 1f)
		{
			Transform transform = gFeatures.transform;
			transform.localScale *= NAEEIFNFBBO.DOFPCPKMACA;
			Transform transform2 = gSubscription.transform;
			transform2.localScale *= NAEEIFNFBBO.DOFPCPKMACA;
		}
		if (NAEEIFNFBBO.BMLKLOEHHDG != "")
		{
			textDisclaimer.text = NAEEIFNFBBO.BMLKLOEHHDG;
			gDisclaimer.transform.SetAsLastSibling();
		}
		else
		{
			gDisclaimer.SetActive(false);
		}
	}

	private void Update()
	{
		//IL_0085: Unknown result type (might be due to invalid IL or missing references)
		//IL_00b1: Unknown result type (might be due to invalid IL or missing references)
		HKJOAJOKOIJ.NCOEPCFFBJA();
		_ = HKJOAJOKOIJ.NAADDLFFIHG[HKJOAJOKOIJ.EMLDNFEIKCK];
		LIPNHOMGGHF.PIELJFKJFKF();
		LIPNHOMGGHF.BBICLKGGIGB();
		if (LIPNHOMGGHF.CMOMBJMMOBK > 10f && LIPNHOMGGHF.PIEMLEPEDFN >= 0)
		{
			if (HKJOAJOKOIJ.NAADDLFFIHG[HKJOAJOKOIJ.EMLDNFEIKCK].PBCGIACDENG() != 0 || Input.GetKeyDown((KeyCode)27))
			{
				CHLPMKEGJBJ.DNNPEAOCDOG(CHLPMKEGJBJ.AKLKPBJBEBK);
				LIPNHOMGGHF.PIEMLEPEDFN = -1;
			}
			if (HKJOAJOKOIJ.EOOBMIDCKIF == 1f && Mathf.Abs(HKJOAJOKOIJ.MINFPCEENFN - LIPNHOMGGHF.GIBJMFJBELJ.transform.position.y) < 35f * NAEEIFNFBBO.PNHIGOBEEBB && Mathf.Abs(HKJOAJOKOIJ.GMCCPOAIBHC - LIPNHOMGGHF.GIBJMFJBELJ.transform.position.x) < 70f * NAEEIFNFBBO.IADPBBEPJKF)
			{
				CHLPMKEGJBJ.DNNPEAOCDOG(CHLPMKEGJBJ.AKLKPBJBEBK);
				LIPNHOMGGHF.PIEMLEPEDFN = -1;
			}
		}
		if (LIPNHOMGGHF.PIEMLEPEDFN < 0)
		{
			MCDCDEBALPI.MJIGCIEMLHK(LIPNHOMGGHF.GIBJMFJBELJ, 1f);
		}
		if (LIPNHOMGGHF.PIEMLEPEDFN <= -5 || LIPNHOMGGHF.PIEMLEPEDFN >= 100 || (NAEEIFNFBBO.KOJHOLFFKFG > 0 && startedAsPaid == 0))
		{
			LIPNHOMGGHF.PMIIOCMHEAE(1);
		}
	}
}

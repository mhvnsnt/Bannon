using UnityEngine;
using UnityEngine.UI;

public class Scene_NextWeek : MonoBehaviour
{
	public GameObject gDate;

	public Text textDate;

	public float dateX;

	private void Start()
	{
		//IL_0059: Unknown result type (might be due to invalid IL or missing references)
		//IL_0063: Unknown result type (might be due to invalid IL or missing references)
		LIPNHOMGGHF.NMGIGLPKPCM(23);
		LIPNHOMGGHF.MOKABGFFGLC();
		Progress.IEBJOHGILNF();
		GLPGLJAJJOP.CIANHEGIANJ = 1;
		textDate.text = Progress.CNAMECMHPLK(Progress.date, Progress.year);
		dateX = 1300f;
		gDate.transform.localPosition = new Vector3(dateX, gDate.transform.localPosition.y);
		CHLPMKEGJBJ.DNNPEAOCDOG(CHLPMKEGJBJ.IKONDJPBOGP[NAEEIFNFBBO.PMEEFNOLAGF(1, 4)], -0.1f, 0.5f);
	}

	private void Update()
	{
		//IL_0064: Unknown result type (might be due to invalid IL or missing references)
		//IL_006e: Unknown result type (might be due to invalid IL or missing references)
		HKJOAJOKOIJ.NCOEPCFFBJA();
		BJMGCKGNCHO bJMGCKGNCHO = HKJOAJOKOIJ.NAADDLFFIHG[HKJOAJOKOIJ.EMLDNFEIKCK];
		if (dateX > 0f)
		{
			dateX -= 50f;
		}
		if (dateX < 0f)
		{
			dateX = 0f;
		}
		gDate.transform.localPosition = new Vector3(dateX, gDate.transform.localPosition.y);
		if (!(LIPNHOMGGHF.CMOMBJMMOBK > 10f) || !(dateX <= 0f) || (!(LIPNHOMGGHF.CMOMBJMMOBK > 270f) && HKJOAJOKOIJ.EOOBMIDCKIF == 0f && bJMGCKGNCHO.HPOKFBBGEBG() == 0f && !Input.GetKeyDown((KeyCode)27)))
		{
			return;
		}
		if (NAEEIFNFBBO.CBMHGKFFHJE == 2)
		{
			Debug.Log((object)("Starting new week with atlasFoc=" + Atlas.foc));
		}
		if (NAEEIFNFBBO.CBMHGKFFHJE == 2 && Progress.show[Progress.date] > 0)
		{
			for (int i = 1; i < Progress.date; i++)
			{
				if (Progress.territory[i] > 0)
				{
					Atlas.foc = Progress.territory[i];
					Debug.Log((object)("atlasFoc=" + Atlas.foc + " from date=" + i));
				}
			}
			if (Atlas.owner[Atlas.foc] != Progress.fed && Atlas.launchFoc > 0 && Atlas.owner[Atlas.launchFoc] == Progress.fed)
			{
				Atlas.foc = Atlas.launchFoc;
				Debug.Log((object)("Reverting to launchFoc=" + Atlas.foc));
			}
			Progress.territory[Progress.date] = Atlas.foc;
			LIPNHOMGGHF.BCKLOCJPIMD = 10;
			LIPNHOMGGHF.PMIIOCMHEAE(29);
		}
		else
		{
			IMNHOCBFGHJ.PBOFPNBOONL();
		}
	}
}

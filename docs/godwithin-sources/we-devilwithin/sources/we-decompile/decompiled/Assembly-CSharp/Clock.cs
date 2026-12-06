using UnityEngine;

public class Clock : MonoBehaviour
{
	private GameObject ACIHKDPNPLO;

	private GameObject CHMIEADNEEB;

	private void Start()
	{
		ACIHKDPNPLO = ((Component)((Component)this).transform.Find("Hour")).gameObject;
		CHMIEADNEEB = ((Component)((Component)this).transform.Find("Minute")).gameObject;
	}

	private void Update()
	{
		//IL_0032: Unknown result type (might be due to invalid IL or missing references)
		//IL_006c: Unknown result type (might be due to invalid IL or missing references)
		int num = Progress.hours;
		if (num > 12)
		{
			num -= 12;
		}
		ACIHKDPNPLO.transform.localEulerAngles = new Vector3(0f, 0f, (float)(num * 30 + Progress.minutes / 2));
		CHMIEADNEEB.transform.localEulerAngles = new Vector3(0f, 0f, (float)(Progress.minutes * 6) + (float)Progress.seconds / (5f * MBLIOKEDHHB.GJGFOKOEANG));
	}
}

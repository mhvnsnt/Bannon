using UnityEngine;

public class Clock : MonoBehaviour
{
	private GameObject ACIHKDPNPLO;

	private GameObject CHMIEADNEEB;

	private void Start()
	{
		ACIHKDPNPLO = base.transform.Find("Hour").gameObject;
		CHMIEADNEEB = base.transform.Find("Minute").gameObject;
	}

	private void Update()
	{
		int num = Progress.hours;
		if (num > 12)
		{
			num -= 12;
		}
		ACIHKDPNPLO.transform.localEulerAngles = new Vector3(0f, 0f, num * 30 + Progress.minutes / 2);
		CHMIEADNEEB.transform.localEulerAngles = new Vector3(0f, 0f, (float)(Progress.minutes * 6) + (float)Progress.seconds / (5f * MBLIOKEDHHB.GJGFOKOEANG));
	}
}

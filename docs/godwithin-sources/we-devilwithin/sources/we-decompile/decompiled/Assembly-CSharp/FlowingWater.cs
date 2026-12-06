using UnityEngine;

public class FlowingWater : MonoBehaviour
{
	private SkinnedMeshRenderer IOCIOMAHKOH;

	private Material AFFJPPCGHLN;

	private float JBEGIANDDKJ;

	private float BPCDPEGGLBP;

	private float FACNCMLBDDI = 0.0025f;

	private float LEFGJPKOINO = 0.001f;

	private float LLIJOEAHPIH;

	private float IGDBMDHPFGD = 1f;

	private float KAPEIAPMEFP = 100f;

	private void Start()
	{
		IOCIOMAHKOH = ((Component)this).GetComponent<SkinnedMeshRenderer>();
		AFFJPPCGHLN = ((Renderer)IOCIOMAHKOH).material;
	}

	private void Update()
	{
		//IL_0049: Unknown result type (might be due to invalid IL or missing references)
		JBEGIANDDKJ += FACNCMLBDDI * MBLIOKEDHHB.MCJHGEHEPMD;
		BPCDPEGGLBP += LEFGJPKOINO * MBLIOKEDHHB.MCJHGEHEPMD;
		AFFJPPCGHLN.SetTextureOffset("_MainTex", new Vector2(JBEGIANDDKJ, BPCDPEGGLBP));
		if (LLIJOEAHPIH < KAPEIAPMEFP)
		{
			LLIJOEAHPIH += IGDBMDHPFGD * MBLIOKEDHHB.MCJHGEHEPMD;
			if (LLIJOEAHPIH >= KAPEIAPMEFP)
			{
				KAPEIAPMEFP = 0f - KAPEIAPMEFP;
			}
		}
		if (LLIJOEAHPIH > KAPEIAPMEFP)
		{
			LLIJOEAHPIH -= IGDBMDHPFGD * MBLIOKEDHHB.MCJHGEHEPMD;
			if (LLIJOEAHPIH <= KAPEIAPMEFP)
			{
				KAPEIAPMEFP = 0f - KAPEIAPMEFP;
			}
		}
		IOCIOMAHKOH.SetBlendShapeWeight(0, LLIJOEAHPIH);
		IOCIOMAHKOH.SetBlendShapeWeight(1, 0f - LLIJOEAHPIH);
	}
}

using UnityEngine;

public class JMEDFLEMDAD
{
	public int PLFGKLGCOMD;

	public int BPJFLJPKKJK = 2;

	public int AHBNKMMMGFI = 1;

	public GameObject GMBNIJFILBA;

	public LineRenderer MLLPFEKAONO;

	public Vector3 CGOHGIAFCLJ;

	public Vector3 NEBIOJFNBJO;

	public Vector3 NKGAKKEIIKM;

	public float DGBANPENGKN = 25f;

	public float MJDIGLKACFB;

	public float MDGECEMHFDO;

	public int AJEGCKHIKGP = 5;

	public void ICGNAJFLAHL(int APCLJHNGGFM, int CHMHJJNEMKB = 1)
	{
		PLFGKLGCOMD = APCLJHNGGFM;
		BPJFLJPKKJK = CHMHJJNEMKB;
		if (BPJFLJPKKJK == 1)
		{
			GMBNIJFILBA = Object.Instantiate(Resources.Load("Particles/Rope_x5") as GameObject);
		}
		if (BPJFLJPKKJK == 2)
		{
			GMBNIJFILBA = Object.Instantiate(Resources.Load("Particles/Chain_x5") as GameObject);
		}
		if (GMBNIJFILBA != null)
		{
			MLLPFEKAONO = GMBNIJFILBA.GetComponent<LineRenderer>();
		}
		CGOHGIAFCLJ = new Vector3(0f, 0f, 0f);
		NEBIOJFNBJO = CGOHGIAFCLJ;
		NKGAKKEIIKM = CGOHGIAFCLJ;
	}

	public void DIJBHIAAIOF()
	{
		if (AHBNKMMMGFI <= 0 || !(MLLPFEKAONO != null))
		{
			return;
		}
		MLLPFEKAONO.SetPosition(0, CGOHGIAFCLJ);
		int index = 2;
		if (AJEGCKHIKGP == 5)
		{
			index = 4;
		}
		MLLPFEKAONO.SetPosition(index, NKGAKKEIIKM);
		float num = NAEEIFNFBBO.FHPCDHIGILG(CGOHGIAFCLJ.x, CGOHGIAFCLJ.z, NKGAKKEIIKM.x, NKGAKKEIIKM.z);
		MJDIGLKACFB = num / DGBANPENGKN;
		if (MJDIGLKACFB > 1f)
		{
			MJDIGLKACFB = 1f;
		}
		if (MJDIGLKACFB < 0f)
		{
			MJDIGLKACFB = 0f;
		}
		float num2 = (CGOHGIAFCLJ.x + NKGAKKEIIKM.x) / 2f;
		float num3 = (CGOHGIAFCLJ.z + NKGAKKEIIKM.z) / 2f;
		float num4 = (CGOHGIAFCLJ.y + NKGAKKEIIKM.y) / 2f;
		float num5 = World.KJOEBADBOME(num2, num4, num3);
		num4 = Mathf.Lerp(num5, num4, MJDIGLKACFB);
		if (World.ringShape > 0 && GIMNNPMAKNJ.MDLFHNCMFDO(num2, num3) > 0)
		{
			num5 = World.ringGround;
		}
		int num6 = GIMNNPMAKNJ.GBLDMIAPNEP(num2, num5, num3);
		if (num6 > 0 && num5 < GIMNNPMAKNJ.LCJFMEAFLBH[num6].NALEIJHPOHN)
		{
			num5 = GIMNNPMAKNJ.LCJFMEAFLBH[num6].NALEIJHPOHN;
		}
		int num7 = HAPFAOIMGOL.GBLDMIAPNEP(num2, num5, num3);
		if (num7 > 0)
		{
			float num8 = HAPFAOIMGOL.OMOGPIJGMKO[num7].ECLMADMIKNM(num2, num3);
			if (num5 < num8)
			{
				num5 = num8;
			}
		}
		if (num4 < num5)
		{
			num4 = num5;
		}
		NEBIOJFNBJO = new Vector3(num2, Mathf.Lerp(NEBIOJFNBJO.y, num4, 0.5f * MBLIOKEDHHB.MCJHGEHEPMD), num3);
		int index2 = 1;
		if (AJEGCKHIKGP == 5)
		{
			index2 = 2;
		}
		MLLPFEKAONO.SetPosition(index2, NEBIOJFNBJO);
		if (AJEGCKHIKGP == 5)
		{
			MDGECEMHFDO = 0.95f - MJDIGLKACFB * 0.45f;
			MLLPFEKAONO.SetPosition(1, new Vector3((CGOHGIAFCLJ.x + NEBIOJFNBJO.x) / 2f, Mathf.Lerp(CGOHGIAFCLJ.y, NEBIOJFNBJO.y, MDGECEMHFDO), (CGOHGIAFCLJ.z + NEBIOJFNBJO.z) / 2f));
			MDGECEMHFDO = 0.05f + MJDIGLKACFB * 0.45f;
			MLLPFEKAONO.SetPosition(3, new Vector3((NEBIOJFNBJO.x + NKGAKKEIIKM.x) / 2f, Mathf.Lerp(NEBIOJFNBJO.y, NKGAKKEIIKM.y, MDGECEMHFDO), (NEBIOJFNBJO.z + NKGAKKEIIKM.z) / 2f));
		}
	}
}

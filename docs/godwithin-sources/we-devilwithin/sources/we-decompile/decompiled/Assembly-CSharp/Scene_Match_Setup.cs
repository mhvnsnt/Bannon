using UnityEngine;
using UnityEngine.UI;

public class Scene_Match_Setup : MonoBehaviour
{
	public int n;

	public int cyc;

	public int v;

	public int buttonTim;

	public int addRequest;

	public int castFoc;

	public int oldCastFoc;

	public int moveFoc;

	public int oldMoveFoc;

	public float startX;

	public float startZ;

	public GameObject gAdd;

	public GameObject gSwap;

	public GameObject gRemove;

	public float alphaAdd;

	public float alphaSwap;

	public float alphaRemove;

	public float oldAlphaAdd;

	public float oldAlphaSwap;

	public float oldAlphaRemove;

	public GameObject gSummary;

	public Text[] textSummary = (Text[])(object)new Text[3];

	public int oldArena;

	public GameObject[] gSpeechBubble = (GameObject[])(object)new GameObject[3];

	public Text[] promoText = (Text[])(object)new Text[3];

	public GameObject gTouchPrompt;

	public float camX;

	public float camY;

	public float camZ;

	public float camTX;

	public float camTY;

	public float camTZ;

	private void Start()
	{
		//IL_0283: Unknown result type (might be due to invalid IL or missing references)
		//IL_0307: Unknown result type (might be due to invalid IL or missing references)
		//IL_036d: Unknown result type (might be due to invalid IL or missing references)
		//IL_0490: Unknown result type (might be due to invalid IL or missing references)
		//IL_04aa: Unknown result type (might be due to invalid IL or missing references)
		//IL_04c4: Unknown result type (might be due to invalid IL or missing references)
		LIPNHOMGGHF.NMGIGLPKPCM(14);
		PFKAPGFJKHH.NPNMPPCACLE();
		LIPNHOMGGHF.CHLJMEPFJOK = 3;
		if (NAEEIFNFBBO.CBMHGKFFHJE == 0 && NAEEIFNFBBO.KOJHOLFFKFG <= 0)
		{
			LIPNHOMGGHF.CHLJMEPFJOK = 5;
		}
		LIPNHOMGGHF.LKCDENJNCHL(5);
		LIPNHOMGGHF.ODOAPLMOJPD = 0;
		LIPNHOMGGHF.ICGNAJFLAHL();
		if ((NAEEIFNFBBO.KOJHOLFFKFG <= 0 || NAEEIFNFBBO.EKFJCKLKELN > 0) && World.location > 1)
		{
			World.location = 1;
		}
		if (World.ringShape < 0)
		{
			World.ringShape = -World.ringShape;
		}
		if (NAEEIFNFBBO.CBMHGKFFHJE > 0)
		{
			World.crowdSize = World.HKBDMAKPOML(Progress.attendance[Progress.date]);
		}
		World.ICGNAJFLAHL();
		oldArena = World.location;
		if (World.ringShape > 0 && World.MNCIAPLCFDM() == 0f)
		{
			World.ringShape = -World.ringShape;
			GIMNNPMAKNJ.NALPMNNGKAE();
		}
		World.library = new int[0];
		for (int i = -2; i <= World.no_locations; i++)
		{
			int num = 0;
			if (NAEEIFNFBBO.KOJHOLFFKFG <= 0 && i > 1)
			{
				num = 1;
			}
			if (NAEEIFNFBBO.CBMHGKFFHJE == 2 && i == -2 && Progress.show[Progress.date] <= 1)
			{
				num = 1;
			}
			if (World.COMEDPJDBKM(i) > 0 && num == 0)
			{
				Debug.Log((object)("Expanding array from length=" + World.library.Length + "..."));
				int[] array = new int[World.library.Length + 1];
				World.library.CopyTo(array, 0);
				World.library = array;
				World.library[World.library.Length - 1] = i;
				if (i == World.location)
				{
					World.libraryFoc = World.library.Length - 1;
				}
				Debug.Log((object)("...to add " + i + " at slot " + (World.library.Length - 1)));
			}
		}
		NJBJIIIACEP.BGIDMGILIEG();
		if (LIPNHOMGGHF.CHLJMEPFJOK == 3 && HKJOAJOKOIJ.EOOBMIDCKIF == 0f && LIPNHOMGGHF.JAKMHECDDBI() > 0)
		{
			for (cyc = 1; cyc <= NJBJIIIACEP.NBBBLJDBLNM; cyc++)
			{
				if (FFCEGMEAIBP.NMMABDGIJNC[cyc] == Characters.foc)
				{
					castFoc = cyc;
				}
			}
		}
		Debug.Log((object)("Starting with castFoc=" + castFoc + " from click=" + HKJOAJOKOIJ.EOOBMIDCKIF));
		if (NAEEIFNFBBO.CBMHGKFFHJE == 0 && FFCEGMEAIBP.JMBGHDFADHN >= 0 && FFCEGMEAIBP.JMBGHDFADHN <= 4)
		{
			FFCEGMEAIBP.JMBGHDFADHN = -1;
		}
		gAdd.transform.position = new Vector3(640f * NAEEIFNFBBO.IADPBBEPJKF, 590f * NAEEIFNFBBO.PNHIGOBEEBB, 0f);
		alphaAdd = 0f;
		MCDCDEBALPI.MJIGCIEMLHK(gAdd, alphaAdd);
		alphaSwap = 0f;
		MCDCDEBALPI.MJIGCIEMLHK(gSwap, alphaSwap);
		alphaRemove = 0f;
		MCDCDEBALPI.MJIGCIEMLHK(gRemove, alphaRemove);
		gRemove.transform.position = new Vector3(640f * NAEEIFNFBBO.IADPBBEPJKF, 60f * NAEEIFNFBBO.PNHIGOBEEBB, 0f);
		if (LIPNHOMGGHF.JAKMHECDDBI() > 0 && NAEEIFNFBBO.JAGLANAHLMB > 0)
		{
			gAdd.GetComponent<Image>().sprite = MCDCDEBALPI.ANCKFKCMDGJ;
			if (HKJOAJOKOIJ.OKJGPLCBHEO == 2)
			{
				gRemove.GetComponent<Image>().sprite = MCDCDEBALPI.FIEEDCGHJLL;
				gSwap.transform.eulerAngles = new Vector3(0f, 0f, 270f);
			}
			else
			{
				gRemove.GetComponent<Image>().sprite = MCDCDEBALPI.BEADDBKIDCK;
			}
		}
		for (cyc = 0; cyc <= HKJOAJOKOIJ.NGCNKGDDKGF; cyc++)
		{
			HKJOAJOKOIJ.NAADDLFFIHG[cyc].FOAPDJMIFGP = 0;
		}
		for (v = 0; v <= HKJOAJOKOIJ.NGCNKGDDKGF; v++)
		{
			BJMGCKGNCHO obj = HKJOAJOKOIJ.NAADDLFFIHG[v];
			obj.FOAPDJMIFGP = 0;
			obj.GOOKPABIPBC = 0;
			obj.KNAGBDPGBMB = 0;
			obj.KHPMNKFNJHJ(255 * v + 130, 80f * NAEEIFNFBBO.PNHIGOBEEBB);
		}
		FFCEGMEAIBP.NJPKCMBLMLG = NEGAFEHECNL.KIDIEPFFPOO[NEGAFEHECNL.DLMLPINGCBA, NEGAFEHECNL.AIJGOMAENLO];
		if (NAEEIFNFBBO.EKFJCKLKELN == 1)
		{
			if (NAEEIFNFBBO.PMEEFNOLAGF(0, 3) == 0)
			{
				FFCEGMEAIBP.NJPKCMBLMLG = NAEEIFNFBBO.PMEEFNOLAGF(90, 92);
			}
			else
			{
				FFCEGMEAIBP.NJPKCMBLMLG = 0;
			}
		}
		if (FFCEGMEAIBP.NJPKCMBLMLG > 0)
		{
			NEGAFEHECNL.EEDHBCPCFCH(FFCEGMEAIBP.NJPKCMBLMLG);
		}
		camX = ((Component)Camera.main).transform.position.x;
		camY = ((Component)Camera.main).transform.position.y;
		camZ = ((Component)Camera.main).transform.position.z;
		AdjustCamera(1f);
	}

	private void Update()
	{
		//IL_359f: Unknown result type (might be due to invalid IL or missing references)
		//IL_3665: Unknown result type (might be due to invalid IL or missing references)
		//IL_2552: Unknown result type (might be due to invalid IL or missing references)
		//IL_2561: Unknown result type (might be due to invalid IL or missing references)
		//IL_2518: Unknown result type (might be due to invalid IL or missing references)
		//IL_2527: Unknown result type (might be due to invalid IL or missing references)
		//IL_246d: Unknown result type (might be due to invalid IL or missing references)
		//IL_247c: Unknown result type (might be due to invalid IL or missing references)
		//IL_3dbe: Unknown result type (might be due to invalid IL or missing references)
		//IL_3dd8: Unknown result type (might be due to invalid IL or missing references)
		//IL_24d4: Unknown result type (might be due to invalid IL or missing references)
		//IL_24e3: Unknown result type (might be due to invalid IL or missing references)
		//IL_24b2: Unknown result type (might be due to invalid IL or missing references)
		//IL_25a6: Unknown result type (might be due to invalid IL or missing references)
		//IL_263b: Unknown result type (might be due to invalid IL or missing references)
		//IL_25d3: Unknown result type (might be due to invalid IL or missing references)
		//IL_3d8e: Unknown result type (might be due to invalid IL or missing references)
		//IL_42c8: Unknown result type (might be due to invalid IL or missing references)
		//IL_42cd: Unknown result type (might be due to invalid IL or missing references)
		//IL_2668: Unknown result type (might be due to invalid IL or missing references)
		//IL_4320: Unknown result type (might be due to invalid IL or missing references)
		//IL_4325: Unknown result type (might be due to invalid IL or missing references)
		//IL_44b0: Unknown result type (might be due to invalid IL or missing references)
		//IL_44f4: Unknown result type (might be due to invalid IL or missing references)
		//IL_44ce: Unknown result type (might be due to invalid IL or missing references)
		//IL_4538: Unknown result type (might be due to invalid IL or missing references)
		//IL_4512: Unknown result type (might be due to invalid IL or missing references)
		//IL_457c: Unknown result type (might be due to invalid IL or missing references)
		//IL_4556: Unknown result type (might be due to invalid IL or missing references)
		//IL_459a: Unknown result type (might be due to invalid IL or missing references)
		HKJOAJOKOIJ.NCOEPCFFBJA();
		int cHLJMEPFJOK = LIPNHOMGGHF.CHLJMEPFJOK;
		if (moveFoc == 0)
		{
			LIPNHOMGGHF.KCDNPKLAIEC();
		}
		if (LIPNHOMGGHF.CHLJMEPFJOK == 3 && cHLJMEPFJOK != 3 && HKJOAJOKOIJ.EOOBMIDCKIF != 0f)
		{
			castFoc = 0;
		}
		LIPNHOMGGHF.PIELJFKJFKF();
		if (LIPNHOMGGHF.CHLJMEPFJOK == 1 && LIPNHOMGGHF.ODOAPLMOJPD == 0)
		{
			if (World.location != oldArena)
			{
				Debug.Log((object)"Reloading arena");
				int num = 0;
				if (World.location <= 1 && oldArena <= 1)
				{
					num = 1;
				}
				if (World.location == -2 || oldArena == -2)
				{
					num = 0;
				}
				if (num > 0)
				{
					World.KELMLPGMAPC(1);
				}
				else
				{
					World.ICGNAJFLAHL(1);
				}
				World.EFNENMKELIA();
				World.CJMBGNBDOFI();
				if (NAEEIFNFBBO.CBMHGKFFHJE > 0)
				{
					Progress.arenaFog = World.fog;
				}
				if (HAPFAOIMGOL.OOKPLJBLDBG == 0)
				{
					HAPFAOIMGOL.CCFGHKNBOEL = HAPFAOIMGOL.KFKFKMMEFFG(World.location);
				}
				if (JFLEBEBCGFA.OOKPLJBLDBG == 0)
				{
					JFLEBEBCGFA.CCFGHKNBOEL = JFLEBEBCGFA.KFKFKMMEFFG(World.location);
					if (JFLEBEBCGFA.CCFGHKNBOEL < 8)
					{
						JFLEBEBCGFA.CCFGHKNBOEL = 8;
					}
				}
			}
			oldArena = World.location;
			n = 1;
			World.libraryFoc = Mathf.RoundToInt(LIPNHOMGGHF.FKANHDIMMBJ[n].ODONMLDCHHF(World.libraryFoc, 1f, 10f, 0f, World.library.Length - 1, 1));
			World.location = World.library[World.libraryFoc];
			LIPNHOMGGHF.FKANHDIMMBJ[n].FFCNPGPALPD = World.CIHOMEHEECL(World.location);
			n = 2;
			if ((World.location >= 2 && World.location != 21) || NAEEIFNFBBO.CBMHGKFFHJE > 0)
			{
				LIPNHOMGGHF.FKANHDIMMBJ[n].AHBNKMMMGFI = 0;
			}
			else
			{
				LIPNHOMGGHF.FKANHDIMMBJ[n].AHBNKMMMGFI = 1;
			}
			if (NAEEIFNFBBO.CBMHGKFFHJE > 0 && Progress.show[Progress.date] == 4)
			{
				LIPNHOMGGHF.FKANHDIMMBJ[n].AHBNKMMMGFI = 0;
			}
			World.crowdSize = LIPNHOMGGHF.FKANHDIMMBJ[n].ODONMLDCHHF(World.crowdSize, 0.05f, 10f, 0f, 1.05f, 0);
			LIPNHOMGGHF.FKANHDIMMBJ[n].FFCNPGPALPD = Mathf.RoundToInt(World.crowdSize * 100f) + "%";
			if (NAEEIFNFBBO.CBMHGKFFHJE > 0)
			{
				LIPNHOMGGHF.FKANHDIMMBJ[n].FFCNPGPALPD = NAEEIFNFBBO.OHLEIAPHGOH("", Progress.attendance[Progress.date]);
			}
			if (World.crowdSize > 1f)
			{
				LIPNHOMGGHF.FKANHDIMMBJ[n].FFCNPGPALPD = "Virtual";
			}
			if (LIPNHOMGGHF.FKANHDIMMBJ[n].HPHPNJIGCDC != 0)
			{
				World.PFKOJOFJHGB(1);
			}
			n = 3;
			if (World.arenaShape > 0)
			{
				LIPNHOMGGHF.FKANHDIMMBJ[n].AHBNKMMMGFI = 1;
			}
			else
			{
				LIPNHOMGGHF.FKANHDIMMBJ[n].AHBNKMMMGFI = 0;
			}
			if (NAEEIFNFBBO.CBMHGKFFHJE > 0 && Progress.show[Progress.date] == 4)
			{
				LIPNHOMGGHF.FKANHDIMMBJ[n].AHBNKMMMGFI = 0;
			}
			World.arenaBarriers = Mathf.RoundToInt(LIPNHOMGGHF.FKANHDIMMBJ[n].ODONMLDCHHF(World.arenaBarriers, 1f, 10f, -1f, 1f, 1));
			if (LIPNHOMGGHF.FKANHDIMMBJ[n].HPHPNJIGCDC != 0 && World.arenaShape > 0)
			{
				World.KELMLPGMAPC(1);
			}
			if (World.arenaBarriers == -1)
			{
				LIPNHOMGGHF.FKANHDIMMBJ[n].FFCNPGPALPD = "Railings";
			}
			if (World.arenaBarriers == 0)
			{
				LIPNHOMGGHF.FKANHDIMMBJ[n].FFCNPGPALPD = "None";
			}
			if (World.arenaBarriers == 1)
			{
				LIPNHOMGGHF.FKANHDIMMBJ[n].FFCNPGPALPD = "Black";
			}
			n = 4;
			World.lightDefault = Mathf.RoundToInt(LIPNHOMGGHF.FKANHDIMMBJ[n].ODONMLDCHHF(World.lightDefault, 1f, 10f, World.lightsMin, World.lightsMax, 1));
			if (LIPNHOMGGHF.FKANHDIMMBJ[n].HPHPNJIGCDC != 0)
			{
				if (NAEEIFNFBBO.JMIEFJJPFPE < 2)
				{
					NAEEIFNFBBO.JMIEFJJPFPE = 2;
				}
				World.HMIPIPCKMKJ(1);
			}
			LIPNHOMGGHF.FKANHDIMMBJ[n].FFCNPGPALPD = World.AAHLEKMEGKL(World.lightDefault);
			n = 5;
			int num2 = 7;
			World.fog = Mathf.RoundToInt(LIPNHOMGGHF.FKANHDIMMBJ[n].ODONMLDCHHF(World.fog, 1f, 10f, -3f, num2, 1));
			if (LIPNHOMGGHF.FKANHDIMMBJ[n].HPHPNJIGCDC != 0)
			{
				NAEEIFNFBBO.JMIEFJJPFPE = 3;
				World.CJMBGNBDOFI(0);
				if (NAEEIFNFBBO.CBMHGKFFHJE > 0)
				{
					Progress.arenaFog = World.fog;
				}
			}
			if (World.fog == -4)
			{
				LIPNHOMGGHF.FKANHDIMMBJ[n].FFCNPGPALPD = "Extremely Dark";
			}
			if (World.fog == -3)
			{
				LIPNHOMGGHF.FKANHDIMMBJ[n].FFCNPGPALPD = "Very Dark";
			}
			if (World.fog == -2)
			{
				LIPNHOMGGHF.FKANHDIMMBJ[n].FFCNPGPALPD = "Dark";
			}
			if (World.fog == -1)
			{
				LIPNHOMGGHF.FKANHDIMMBJ[n].FFCNPGPALPD = "Slightly Dark";
			}
			if (World.fog == 0)
			{
				LIPNHOMGGHF.FKANHDIMMBJ[n].FFCNPGPALPD = "None";
			}
			if (World.fog == 1)
			{
				LIPNHOMGGHF.FKANHDIMMBJ[n].FFCNPGPALPD = "Smokey";
			}
			if (World.fog == 2)
			{
				LIPNHOMGGHF.FKANHDIMMBJ[n].FFCNPGPALPD = "Bright";
			}
			if (World.fog == 3)
			{
				LIPNHOMGGHF.FKANHDIMMBJ[n].FFCNPGPALPD = "Red";
			}
			if (World.fog == 4)
			{
				LIPNHOMGGHF.FKANHDIMMBJ[n].FFCNPGPALPD = "Blue";
			}
			if (World.fog == 5)
			{
				LIPNHOMGGHF.FKANHDIMMBJ[n].FFCNPGPALPD = "Branded";
			}
			if (World.fog == 6)
			{
				LIPNHOMGGHF.FKANHDIMMBJ[n].FFCNPGPALPD = "Rain";
			}
			if (World.fog == 7)
			{
				LIPNHOMGGHF.FKANHDIMMBJ[n].FFCNPGPALPD = "Snow";
			}
			n = 6;
			if (World.MNCIAPLCFDM() == 0f)
			{
				LIPNHOMGGHF.FKANHDIMMBJ[n].AHBNKMMMGFI = 0;
			}
			else
			{
				LIPNHOMGGHF.FKANHDIMMBJ[n].AHBNKMMMGFI = 1;
			}
			if (NAEEIFNFBBO.CBMHGKFFHJE > 0 && Progress.show[Progress.date] == 4)
			{
				LIPNHOMGGHF.FKANHDIMMBJ[n].AHBNKMMMGFI = 0;
			}
			if (LIPNHOMGGHF.FKANHDIMMBJ[n].CLMDCNDEBGD != 0f && LIPNHOMGGHF.PIEMLEPEDFN == 0 && LIPNHOMGGHF.FKANHDIMMBJ[n].LJJINGNDEJN() == 0)
			{
				LIPNHOMGGHF.PIEMLEPEDFN = 1;
				CHLPMKEGJBJ.DNNPEAOCDOG(CHLPMKEGJBJ.AOBGGJFFPIC);
			}
			if (LIPNHOMGGHF.PIEMLEPEDFN >= 5 && LIPNHOMGGHF.NNMDEFLLNBF == n)
			{
				LIPNHOMGGHF.MGMFGCBPODA[LIPNHOMGGHF.CHLJMEPFJOK] = LIPNHOMGGHF.NNMDEFLLNBF;
				LIPNHOMGGHF.ODOAPLMOJPD = 1;
				LIPNHOMGGHF.ICGNAJFLAHL();
			}
			n = 7;
			if (LIPNHOMGGHF.FKANHDIMMBJ[n].CLMDCNDEBGD != 0f && LIPNHOMGGHF.PIEMLEPEDFN == 0)
			{
				LIPNHOMGGHF.PIEMLEPEDFN = 1;
				CHLPMKEGJBJ.DNNPEAOCDOG(CHLPMKEGJBJ.AOBGGJFFPIC);
			}
			if (LIPNHOMGGHF.PIEMLEPEDFN >= 5 && LIPNHOMGGHF.NNMDEFLLNBF == n)
			{
				LIPNHOMGGHF.MGMFGCBPODA[LIPNHOMGGHF.CHLJMEPFJOK] = LIPNHOMGGHF.NNMDEFLLNBF;
				LIPNHOMGGHF.ODOAPLMOJPD = 2;
				LIPNHOMGGHF.ICGNAJFLAHL();
			}
			if (LIPNHOMGGHF.HOAOLPGEBKJ >= 8)
			{
				n = 8;
				World.waterOffset = LIPNHOMGGHF.FKANHDIMMBJ[n].ODONMLDCHHF(World.waterOffset, 1f, 10f, -20f, 20f, 0);
				int num3 = Mathf.RoundToInt(World.waterOffset / 20f * 100f);
				if (num3 > 0)
				{
					LIPNHOMGGHF.FKANHDIMMBJ[n].FFCNPGPALPD = "+" + num3 + "%";
				}
				else
				{
					LIPNHOMGGHF.FKANHDIMMBJ[n].FFCNPGPALPD = num3 + "%";
				}
				if (Mathf.Abs(World.waterOffset) < 1f)
				{
					LIPNHOMGGHF.FKANHDIMMBJ[n].FFCNPGPALPD = "Default";
				}
				World.waterLevel = World.waterDefault + World.waterOffset;
				if (LIPNHOMGGHF.FKANHDIMMBJ[n].HPHPNJIGCDC != 0)
				{
					World.CJDEKIFNCPI();
				}
			}
		}
		if (World.lightDefault > 0)
		{
			World.HMIPIPCKMKJ();
		}
		if (LIPNHOMGGHF.CHLJMEPFJOK == 1 && LIPNHOMGGHF.ODOAPLMOJPD == 1)
		{
			if (LIPNHOMGGHF.NNMDEFLLNBF >= 1 && LIPNHOMGGHF.NNMDEFLLNBF <= 4 && LIPNHOMGGHF.ODNKDLGIBCI != LIPNHOMGGHF.NNMDEFLLNBF)
			{
				LIPNHOMGGHF.ODNKDLGIBCI = LIPNHOMGGHF.NNMDEFLLNBF;
				if (LIPNHOMGGHF.FKANHDIMMBJ[LIPNHOMGGHF.NNMDEFLLNBF].CLMDCNDEBGD != 0f && HKJOAJOKOIJ.LMADDGDMBGB == 0f)
				{
					CHLPMKEGJBJ.DNNPEAOCDOG(CHLPMKEGJBJ.IKONDJPBOGP[0]);
					HKJOAJOKOIJ.LMADDGDMBGB = 10f;
				}
			}
			if (LIPNHOMGGHF.NNMDEFLLNBF == 6 && LIPNHOMGGHF.ODNKDLGIBCI != 5)
			{
				LIPNHOMGGHF.ODNKDLGIBCI = 5;
				if (LIPNHOMGGHF.FKANHDIMMBJ[LIPNHOMGGHF.NNMDEFLLNBF].CLMDCNDEBGD != 0f && HKJOAJOKOIJ.LMADDGDMBGB == 0f)
				{
					CHLPMKEGJBJ.DNNPEAOCDOG(CHLPMKEGJBJ.IKONDJPBOGP[0]);
					HKJOAJOKOIJ.LMADDGDMBGB = 10f;
				}
			}
			n = 1;
			World.ringCanvas = Mathf.RoundToInt(LIPNHOMGGHF.FKANHDIMMBJ[n].ODONMLDCHHF(World.ringCanvas, 1f, 10f, -11f, 6f, 1));
			if (World.ringCanvas == 0)
			{
				LIPNHOMGGHF.FKANHDIMMBJ[n].FFCNPGPALPD = "White";
			}
			if (World.ringCanvas == 1)
			{
				LIPNHOMGGHF.FKANHDIMMBJ[n].FFCNPGPALPD = "Black";
			}
			if (World.ringCanvas == 2)
			{
				LIPNHOMGGHF.FKANHDIMMBJ[n].FFCNPGPALPD = "Blue";
			}
			if (World.ringCanvas == 3)
			{
				LIPNHOMGGHF.FKANHDIMMBJ[n].FFCNPGPALPD = "Cream";
			}
			if (World.ringCanvas == 4)
			{
				LIPNHOMGGHF.FKANHDIMMBJ[n].FFCNPGPALPD = "Green";
			}
			if (World.ringCanvas == 5)
			{
				LIPNHOMGGHF.FKANHDIMMBJ[n].FFCNPGPALPD = "Exposed Wood";
			}
			if (World.ringCanvas == 6)
			{
				LIPNHOMGGHF.FKANHDIMMBJ[n].FFCNPGPALPD = "Exposed Metal";
			}
			if (World.ringCanvas < 0 && World.ringCanvas >= -8)
			{
				LIPNHOMGGHF.FKANHDIMMBJ[n].FFCNPGPALPD = Characters.fedData[Mathf.Abs(World.ringCanvas)].name;
			}
			if (World.ringCanvas == -9)
			{
				LIPNHOMGGHF.FKANHDIMMBJ[n].FFCNPGPALPD = "Wrestling Empire";
			}
			if (World.ringCanvas == -10)
			{
				LIPNHOMGGHF.FKANHDIMMBJ[n].FFCNPGPALPD = "Sponsored (Square)";
			}
			if (World.ringCanvas == -11)
			{
				LIPNHOMGGHF.FKANHDIMMBJ[n].FFCNPGPALPD = "Sponsored (Hexagon)";
			}
			if (LIPNHOMGGHF.FKANHDIMMBJ[n].HPHPNJIGCDC != 0)
			{
				World.EJEOJKPCNCJ(1);
			}
			n = 2;
			World.ringApron = Mathf.RoundToInt(LIPNHOMGGHF.FKANHDIMMBJ[n].ODONMLDCHHF(World.ringApron, 1f, 10f, -11f, 11f, 1));
			if (World.ringApron == 0)
			{
				LIPNHOMGGHF.FKANHDIMMBJ[n].FFCNPGPALPD = "Standard";
			}
			if (Mathf.Abs(World.ringApron) == 1)
			{
				LIPNHOMGGHF.FKANHDIMMBJ[n].FFCNPGPALPD = "Plain";
			}
			if (Mathf.Abs(World.ringApron) >= 2 && Mathf.Abs(World.ringApron) <= 10)
			{
				LIPNHOMGGHF.FKANHDIMMBJ[n].FFCNPGPALPD = Characters.fedData[Mathf.Abs(World.ringApron) - 1].name;
			}
			if (Mathf.Abs(World.ringApron) == 11)
			{
				LIPNHOMGGHF.FKANHDIMMBJ[n].FFCNPGPALPD = "Wrestling Empire";
			}
			if (World.ringApron < 0)
			{
				LIPNHOMGGHF.FKANHDIMMBJ[n].FFCNPGPALPD += " (Light)";
			}
			if (World.ringApron > 0)
			{
				LIPNHOMGGHF.FKANHDIMMBJ[n].FFCNPGPALPD += " (Dark)";
			}
			if (LIPNHOMGGHF.FKANHDIMMBJ[n].HPHPNJIGCDC != 0)
			{
				World.EJEOJKPCNCJ(2);
			}
			n = 3;
			World.ringPosts = Mathf.RoundToInt(LIPNHOMGGHF.FKANHDIMMBJ[n].ODONMLDCHHF(World.ringPosts, 1f, 10f, 1f, 2f, 1));
			if (LIPNHOMGGHF.FKANHDIMMBJ[n].HPHPNJIGCDC != 0)
			{
				World.EJEOJKPCNCJ(3);
			}
			if (World.ringPosts == 1)
			{
				LIPNHOMGGHF.FKANHDIMMBJ[n].FFCNPGPALPD = "Dark";
			}
			if (World.ringPosts == 2)
			{
				LIPNHOMGGHF.FKANHDIMMBJ[n].FFCNPGPALPD = "Light";
			}
			n = 4;
			World.ringPads = Mathf.RoundToInt(LIPNHOMGGHF.FKANHDIMMBJ[n].ODONMLDCHHF(World.ringPads, 1f, 10f, 1f, 4f, 1));
			if (LIPNHOMGGHF.FKANHDIMMBJ[n].HPHPNJIGCDC != 0)
			{
				World.EJEOJKPCNCJ(4);
			}
			if (World.ringPads == 1)
			{
				LIPNHOMGGHF.FKANHDIMMBJ[n].FFCNPGPALPD = "Plain (Dark)";
			}
			if (World.ringPads == 2)
			{
				LIPNHOMGGHF.FKANHDIMMBJ[n].FFCNPGPALPD = "Plain (Light)";
			}
			if (World.ringPads == 3)
			{
				LIPNHOMGGHF.FKANHDIMMBJ[n].FFCNPGPALPD = "Logo (Dark)";
			}
			if (World.ringPads == 4)
			{
				LIPNHOMGGHF.FKANHDIMMBJ[n].FFCNPGPALPD = "Logo (Light)";
			}
			n = 5;
			World.ringRopes = Mathf.RoundToInt(LIPNHOMGGHF.FKANHDIMMBJ[n].ODONMLDCHHF(World.ringRopes, 1f, 10f, -2f, 16f, 1));
			if (LIPNHOMGGHF.FKANHDIMMBJ[n].HPHPNJIGCDC != 0 && World.ringRopes != 0)
			{
				World.JELAPBNNBHK();
			}
			if (World.ringRopes == -2)
			{
				LIPNHOMGGHF.FKANHDIMMBJ[n].FFCNPGPALPD = "Exploding Barbed Wire";
			}
			if (World.ringRopes == -1)
			{
				LIPNHOMGGHF.FKANHDIMMBJ[n].FFCNPGPALPD = "Barbed Wire";
			}
			if (World.ringRopes == 1)
			{
				LIPNHOMGGHF.FKANHDIMMBJ[n].FFCNPGPALPD = "White";
			}
			if (World.ringRopes == 2)
			{
				LIPNHOMGGHF.FKANHDIMMBJ[n].FFCNPGPALPD = "Red";
			}
			if (World.ringRopes == 3)
			{
				LIPNHOMGGHF.FKANHDIMMBJ[n].FFCNPGPALPD = "Blue";
			}
			if (World.ringRopes == 4)
			{
				LIPNHOMGGHF.FKANHDIMMBJ[n].FFCNPGPALPD = "Black";
			}
			if (World.ringRopes == 5)
			{
				LIPNHOMGGHF.FKANHDIMMBJ[n].FFCNPGPALPD = "Yellow";
			}
			if (World.ringRopes == 6)
			{
				LIPNHOMGGHF.FKANHDIMMBJ[n].FFCNPGPALPD = "Cream";
			}
			if (World.ringRopes == 7)
			{
				LIPNHOMGGHF.FKANHDIMMBJ[n].FFCNPGPALPD = "Orange";
			}
			if (World.ringRopes == 8)
			{
				LIPNHOMGGHF.FKANHDIMMBJ[n].FFCNPGPALPD = "Pink";
			}
			if (World.ringRopes == 9)
			{
				LIPNHOMGGHF.FKANHDIMMBJ[n].FFCNPGPALPD = "Green";
			}
			if (World.ringRopes == 10)
			{
				LIPNHOMGGHF.FKANHDIMMBJ[n].FFCNPGPALPD = "Red / White / Blue";
			}
			if (World.ringRopes == 11)
			{
				LIPNHOMGGHF.FKANHDIMMBJ[n].FFCNPGPALPD = "Yellow / Orange / Red";
			}
			if (World.ringRopes == 12)
			{
				LIPNHOMGGHF.FKANHDIMMBJ[n].FFCNPGPALPD = "Red / Orange / Yellow";
			}
			if (World.ringRopes == 13)
			{
				LIPNHOMGGHF.FKANHDIMMBJ[n].FFCNPGPALPD = "Blue / Black / Yellow";
			}
			if (World.ringRopes == 14)
			{
				LIPNHOMGGHF.FKANHDIMMBJ[n].FFCNPGPALPD = "Blue / White / Yellow";
			}
			if (World.ringRopes == 15)
			{
				LIPNHOMGGHF.FKANHDIMMBJ[n].FFCNPGPALPD = "Green / White / Red";
			}
			if (World.ringRopes == 16)
			{
				LIPNHOMGGHF.FKANHDIMMBJ[n].FFCNPGPALPD = "Red / Orange / White";
			}
			n = 6;
			World.ringMat = Mathf.RoundToInt(LIPNHOMGGHF.FKANHDIMMBJ[n].ODONMLDCHHF(World.ringMat, 1f, 10f, 0f, 4f, 1));
			if (LIPNHOMGGHF.FKANHDIMMBJ[n].HPHPNJIGCDC != 0)
			{
				World.EJEOJKPCNCJ(5);
			}
			if (World.ringMat == 1)
			{
				LIPNHOMGGHF.FKANHDIMMBJ[n].FFCNPGPALPD = "Black";
			}
			if (World.ringMat == 2)
			{
				LIPNHOMGGHF.FKANHDIMMBJ[n].FFCNPGPALPD = "Blue";
			}
			if (World.ringMat == 3)
			{
				LIPNHOMGGHF.FKANHDIMMBJ[n].FFCNPGPALPD = "Brown";
			}
			if (World.ringMat == 4)
			{
				LIPNHOMGGHF.FKANHDIMMBJ[n].FFCNPGPALPD = "White";
			}
			PFKAPGFJKHH.MMONDGGIMFP[0].SetActive(true);
			PFKAPGFJKHH.ANBOFIFKLFC[1] = 1f;
			PFKAPGFJKHH.ANBOFIFKLFC[2] = 1f;
			PFKAPGFJKHH.ANBOFIFKLFC[3] = 1f;
			if (LIPNHOMGGHF.ODNKDLGIBCI >= 1 && LIPNHOMGGHF.ODNKDLGIBCI <= 5)
			{
				PFKAPGFJKHH.ANBOFIFKLFC[1] = World.ringColourR[LIPNHOMGGHF.ODNKDLGIBCI];
				PFKAPGFJKHH.ANBOFIFKLFC[2] = World.ringColourG[LIPNHOMGGHF.ODNKDLGIBCI];
				PFKAPGFJKHH.ANBOFIFKLFC[3] = World.ringColourB[LIPNHOMGGHF.ODNKDLGIBCI];
			}
			PFKAPGFJKHH.DLJJHDHDKGC(0);
			n = 7;
			World.ringShape = Mathf.RoundToInt(LIPNHOMGGHF.FKANHDIMMBJ[n].ODONMLDCHHF(World.ringShape, 1f, 10f, 0f, 2f, 1));
			if (World.ringShape == 1 && (World.no_sides != 4 || (Object)(object)World.gRing == (Object)null))
			{
				World.DBKOAJKLBIF(1);
			}
			if (World.ringShape == 2 && (World.no_sides != 6 || (Object)(object)World.gRing == (Object)null))
			{
				World.DBKOAJKLBIF(1);
			}
			if (LIPNHOMGGHF.FKANHDIMMBJ[n].HPHPNJIGCDC != 0)
			{
				GIMNNPMAKNJ.NALPMNNGKAE();
			}
			if (World.ringShape == 1)
			{
				LIPNHOMGGHF.FKANHDIMMBJ[n].FFCNPGPALPD = "Square";
			}
			if (World.ringShape == 2)
			{
				LIPNHOMGGHF.FKANHDIMMBJ[n].FFCNPGPALPD = "Hexagon";
			}
			n = 8;
			World.ringSize = LIPNHOMGGHF.FKANHDIMMBJ[n].ODONMLDCHHF(World.ringSize, 0.01f, 10f, 0.7f, World.MNCIAPLCFDM(), 0);
			LIPNHOMGGHF.FKANHDIMMBJ[n].FFCNPGPALPD = Mathf.RoundToInt(World.ringSize * 100f) + "%";
			if (LIPNHOMGGHF.FKANHDIMMBJ[n].HPHPNJIGCDC != 0 && (Object)(object)World.gRing != (Object)null)
			{
				World.KJKAGJNFCEG();
				GIMNNPMAKNJ.NALPMNNGKAE();
			}
			n = 9;
			World.arenaCage = Mathf.RoundToInt(LIPNHOMGGHF.FKANHDIMMBJ[n].ODONMLDCHHF(World.arenaCage, 1f, 10f, 0f, 3f, 1));
			if (LIPNHOMGGHF.FKANHDIMMBJ[n].HPHPNJIGCDC != 0 && World.arenaCage > 0)
			{
				World.MDJMMGCBBFM(1);
				CHLPMKEGJBJ.DNNPEAOCDOG(CHLPMKEGJBJ.FNANBIEFHNB[NAEEIFNFBBO.PMEEFNOLAGF(1, CHLPMKEGJBJ.FNANBIEFHNB.Length - 1)], -0.1f, 0.5f);
			}
			if (World.arenaCage == 1)
			{
				LIPNHOMGGHF.FKANHDIMMBJ[n].FFCNPGPALPD = "Wire";
			}
			if (World.arenaCage == 2)
			{
				LIPNHOMGGHF.FKANHDIMMBJ[n].FFCNPGPALPD = "Blue Steel";
			}
			if (World.arenaCage == 3)
			{
				LIPNHOMGGHF.FKANHDIMMBJ[n].FFCNPGPALPD = "Black";
			}
			n = 10;
			World.ringPreset = Mathf.RoundToInt(LIPNHOMGGHF.FKANHDIMMBJ[n].ODONMLDCHHF(World.ringPreset, 1f, 10f, 0f, World.no_rings, 1));
			if (LIPNHOMGGHF.FKANHDIMMBJ[n].HPHPNJIGCDC != 0)
			{
				World.KINBPOGFAML(Characters.fed);
				if (World.ringPreset > 0)
				{
					World.DBKOAJKLBIF(1);
				}
			}
		}
		else
		{
			PFKAPGFJKHH.MMONDGGIMFP[0].SetActive(false);
		}
		if (World.location == oldArena)
		{
			if (World.MNCIAPLCFDM() > 0f)
			{
				if (World.ringShape < 0)
				{
					World.ringShape = -World.ringShape;
					GIMNNPMAKNJ.NALPMNNGKAE();
				}
				if (World.ringShape > 0 && (Object)(object)World.gRing != (Object)null && World.ringSize < 0.7f)
				{
					World.ringSize = 0.7f;
					World.KJKAGJNFCEG();
					GIMNNPMAKNJ.NALPMNNGKAE();
				}
				if (World.ringShape > 0 && (Object)(object)World.gRing != (Object)null && World.ringSize > World.MNCIAPLCFDM())
				{
					World.ringSize = World.MNCIAPLCFDM();
					World.KJKAGJNFCEG();
					GIMNNPMAKNJ.NALPMNNGKAE();
				}
			}
			else if (World.ringShape > 0)
			{
				World.ringShape = -World.ringShape;
				GIMNNPMAKNJ.NALPMNNGKAE();
			}
		}
		if ((Object)(object)World.gRing != (Object)null)
		{
			if (World.ringShape <= 0)
			{
				World.gRing.SetActive(false);
			}
			else
			{
				World.gRing.SetActive(true);
			}
			if (World.ringShape <= 0 || World.ringRopes == 0)
			{
				World.LFOCKJJLFLI(AHBNKMMMGFI: false);
			}
			else
			{
				World.LFOCKJJLFLI(AHBNKMMMGFI: true);
			}
			if (World.gRope != null)
			{
				for (cyc = 1; cyc <= World.no_ropes; cyc++)
				{
					if ((Object)(object)World.gRope[cyc] != (Object)null)
					{
						if (World.ringRopes == 0 || World.ringShape <= 0)
						{
							World.gRope[cyc].SetActive(false);
						}
						else
						{
							World.gRope[cyc].SetActive(true);
						}
					}
				}
			}
			if (World.gCage != null)
			{
				for (cyc = 1; cyc <= World.no_sides; cyc++)
				{
					if (cyc < World.gCage.Length && (Object)(object)World.gCage[cyc] != (Object)null)
					{
						if (World.arenaCage == 0 || World.ringShape <= 0)
						{
							World.gCage[cyc].SetActive(false);
						}
						else
						{
							World.gCage[cyc].SetActive(true);
						}
					}
				}
			}
		}
		if (LIPNHOMGGHF.CHLJMEPFJOK == 1 && LIPNHOMGGHF.ODOAPLMOJPD == 2)
		{
			int num4 = NAEEIFNFBBO.ILLMCDIFFON * 2;
			if (num4 > HAPFAOIMGOL.KLDJKHPCDHM)
			{
				num4 = HAPFAOIMGOL.KLDJKHPCDHM;
			}
			n = 1;
			HAPFAOIMGOL.CCFGHKNBOEL = Mathf.RoundToInt(LIPNHOMGGHF.FKANHDIMMBJ[n].ODONMLDCHHF(HAPFAOIMGOL.CCFGHKNBOEL, 1f, 10f, 0f, num4, 0));
			n = 2;
			LIPNHOMGGHF.FKANHDIMMBJ[n].NNMDEFLLNBF = Mathf.RoundToInt(LIPNHOMGGHF.FKANHDIMMBJ[n].ODONMLDCHHF(LIPNHOMGGHF.FKANHDIMMBJ[n].NNMDEFLLNBF, 1f, 10f, 0f, LIPNHOMGGHF.FKANHDIMMBJ[n].BLCPKGPIJAI.Length - 1, 1));
			LIPNHOMGGHF.FKANHDIMMBJ[n].FFCNPGPALPD = LIPNHOMGGHF.FKANHDIMMBJ[n].LAHOEGFGONO[LIPNHOMGGHF.FKANHDIMMBJ[n].NNMDEFLLNBF];
			HAPFAOIMGOL.OOKPLJBLDBG = LIPNHOMGGHF.FKANHDIMMBJ[n].BLCPKGPIJAI[LIPNHOMGGHF.FKANHDIMMBJ[n].NNMDEFLLNBF];
			n = 3;
			HAPFAOIMGOL.LGPEMCGEEPN = Mathf.RoundToInt(LIPNHOMGGHF.FKANHDIMMBJ[n].ODONMLDCHHF(HAPFAOIMGOL.LGPEMCGEEPN, 1f, 10f, -1f, 1f, 1));
			LIPNHOMGGHF.FKANHDIMMBJ[n].FFCNPGPALPD = DescribeLayout(HAPFAOIMGOL.LGPEMCGEEPN);
			num4 = NAEEIFNFBBO.ILLMCDIFFON * 3;
			if (num4 > JFLEBEBCGFA.KLDJKHPCDHM)
			{
				num4 = JFLEBEBCGFA.KLDJKHPCDHM;
			}
			n = 4;
			JFLEBEBCGFA.CCFGHKNBOEL = Mathf.RoundToInt(LIPNHOMGGHF.FKANHDIMMBJ[n].ODONMLDCHHF(JFLEBEBCGFA.CCFGHKNBOEL, 1f, 10f, 0f, num4, 0));
			n = 5;
			LIPNHOMGGHF.FKANHDIMMBJ[n].NNMDEFLLNBF = Mathf.RoundToInt(LIPNHOMGGHF.FKANHDIMMBJ[n].ODONMLDCHHF(LIPNHOMGGHF.FKANHDIMMBJ[n].NNMDEFLLNBF, 1f, 10f, 0f, LIPNHOMGGHF.FKANHDIMMBJ[n].BLCPKGPIJAI.Length - 1, 1));
			LIPNHOMGGHF.FKANHDIMMBJ[n].FFCNPGPALPD = LIPNHOMGGHF.FKANHDIMMBJ[n].LAHOEGFGONO[LIPNHOMGGHF.FKANHDIMMBJ[n].NNMDEFLLNBF];
			JFLEBEBCGFA.OOKPLJBLDBG = LIPNHOMGGHF.FKANHDIMMBJ[n].BLCPKGPIJAI[LIPNHOMGGHF.FKANHDIMMBJ[n].NNMDEFLLNBF];
			n = 6;
			JFLEBEBCGFA.LGPEMCGEEPN = Mathf.RoundToInt(LIPNHOMGGHF.FKANHDIMMBJ[n].ODONMLDCHHF(JFLEBEBCGFA.LGPEMCGEEPN, 1f, 10f, -1f, 1f, 1));
			LIPNHOMGGHF.FKANHDIMMBJ[n].FFCNPGPALPD = DescribeLayout(JFLEBEBCGFA.LGPEMCGEEPN);
			n = 7;
			FFCEGMEAIBP.PDNEOPFBGJF = Mathf.RoundToInt(LIPNHOMGGHF.FKANHDIMMBJ[n].ODONMLDCHHF(FFCEGMEAIBP.PDNEOPFBGJF, 1f, 10f, 0f, 2f, 1));
			LIPNHOMGGHF.FKANHDIMMBJ[n].FFCNPGPALPD = "Mixed";
			if (FFCEGMEAIBP.PDNEOPFBGJF == 1)
			{
				LIPNHOMGGHF.FKANHDIMMBJ[n].FFCNPGPALPD = "Striking";
			}
			if (FFCEGMEAIBP.PDNEOPFBGJF == 2)
			{
				LIPNHOMGGHF.FKANHDIMMBJ[n].FFCNPGPALPD = "Grappling";
			}
			n = 8;
			FFCEGMEAIBP.OHHMCBFAEMC = Mathf.RoundToInt(LIPNHOMGGHF.FKANHDIMMBJ[n].ODONMLDCHHF(FFCEGMEAIBP.OHHMCBFAEMC, 1f, 10f, 0f, 2f, 1));
			LIPNHOMGGHF.FKANHDIMMBJ[n].FFCNPGPALPD = "None";
			if (FFCEGMEAIBP.OHHMCBFAEMC == 1)
			{
				LIPNHOMGGHF.FKANHDIMMBJ[n].FFCNPGPALPD = "Bull Rope";
			}
			if (FFCEGMEAIBP.OHHMCBFAEMC == 2)
			{
				LIPNHOMGGHF.FKANHDIMMBJ[n].FFCNPGPALPD = "Dog Collar";
			}
		}
		if (LIPNHOMGGHF.CHLJMEPFJOK == 2)
		{
			n = 1;
			FFCEGMEAIBP.CBIPLGLDCAG = Mathf.RoundToInt(LIPNHOMGGHF.FKANHDIMMBJ[n].ODONMLDCHHF(FFCEGMEAIBP.CBIPLGLDCAG, 1f, 10f, 0f, FFCEGMEAIBP.LNIJFKCLNBI, 1));
			if (LIPNHOMGGHF.FKANHDIMMBJ[n].HPHPNJIGCDC != 0)
			{
				FFCEGMEAIBP.JELMGJMKKEK(FFCEGMEAIBP.CBIPLGLDCAG);
			}
			LIPNHOMGGHF.FKANHDIMMBJ[n].FFCNPGPALPD = FFCEGMEAIBP.CMECDGMCMLC;
			n = 2;
			FFCEGMEAIBP.OLJFOJOLLOM = Mathf.RoundToInt(LIPNHOMGGHF.FKANHDIMMBJ[n].ODONMLDCHHF(FFCEGMEAIBP.OLJFOJOLLOM, 1f, 10f, -2f, 2f, 1));
			if (FFCEGMEAIBP.OLJFOJOLLOM == -2)
			{
				LIPNHOMGGHF.FKANHDIMMBJ[n].FFCNPGPALPD = "Surprise Intervals";
			}
			if (FFCEGMEAIBP.OLJFOJOLLOM == -1)
			{
				LIPNHOMGGHF.FKANHDIMMBJ[n].FFCNPGPALPD = "Planned Intervals";
			}
			if (FFCEGMEAIBP.OLJFOJOLLOM == 0)
			{
				LIPNHOMGGHF.FKANHDIMMBJ[n].FFCNPGPALPD = "Individuals";
			}
			if (FFCEGMEAIBP.OLJFOJOLLOM == 1)
			{
				LIPNHOMGGHF.FKANHDIMMBJ[n].FFCNPGPALPD = "Teams";
			}
			if (FFCEGMEAIBP.OLJFOJOLLOM == 2)
			{
				LIPNHOMGGHF.FKANHDIMMBJ[n].FFCNPGPALPD = "Tag Teams";
			}
			n = 3;
			FFCEGMEAIBP.BPJFLJPKKJK = Mathf.RoundToInt(LIPNHOMGGHF.FKANHDIMMBJ[n].ODONMLDCHHF(FFCEGMEAIBP.BPJFLJPKKJK, 1f, 10f, 0f, 5f, 1));
			if (FFCEGMEAIBP.BPJFLJPKKJK == 0)
			{
				LIPNHOMGGHF.FKANHDIMMBJ[n].FFCNPGPALPD = "Aimless";
			}
			if (FFCEGMEAIBP.BPJFLJPKKJK == 1)
			{
				LIPNHOMGGHF.FKANHDIMMBJ[n].FFCNPGPALPD = "First Fall Wins";
			}
			if (FFCEGMEAIBP.BPJFLJPKKJK == 2)
			{
				LIPNHOMGGHF.FKANHDIMMBJ[n].FFCNPGPALPD = "Best Of Three";
			}
			if (FFCEGMEAIBP.BPJFLJPKKJK == 3)
			{
				LIPNHOMGGHF.FKANHDIMMBJ[n].FFCNPGPALPD = "Most Falls Wins";
			}
			if (FFCEGMEAIBP.BPJFLJPKKJK == 4)
			{
				LIPNHOMGGHF.FKANHDIMMBJ[n].FFCNPGPALPD = "Last Fall Wins";
			}
			if (FFCEGMEAIBP.BPJFLJPKKJK == 5)
			{
				LIPNHOMGGHF.FKANHDIMMBJ[n].FFCNPGPALPD = "Elimination";
			}
			n = 4;
			FFCEGMEAIBP.NBAFIEALMHN = Mathf.RoundToInt(LIPNHOMGGHF.FKANHDIMMBJ[n].ODONMLDCHHF(FFCEGMEAIBP.NBAFIEALMHN, 1f, 10f, 0f, 30f, 0));
			if (FFCEGMEAIBP.OLJFOJOLLOM < 0)
			{
				LIPNHOMGGHF.FKANHDIMMBJ[n].NKEDCLBOOMJ = "Intervals";
			}
			else
			{
				LIPNHOMGGHF.FKANHDIMMBJ[n].NKEDCLBOOMJ = "Time Limit";
			}
			LIPNHOMGGHF.FKANHDIMMBJ[n].FFCNPGPALPD = FFCEGMEAIBP.NBAFIEALMHN + " minutes";
			if (FFCEGMEAIBP.NBAFIEALMHN == 0)
			{
				LIPNHOMGGHF.FKANHDIMMBJ[n].FFCNPGPALPD = "None";
			}
			if (FFCEGMEAIBP.OLJFOJOLLOM < 0 && FFCEGMEAIBP.NBAFIEALMHN == 0)
			{
				LIPNHOMGGHF.FKANHDIMMBJ[n].FFCNPGPALPD = "Gauntlet";
			}
			n = 5;
			if (NAEEIFNFBBO.CBMHGKFFHJE == 0 && (NAEEIFNFBBO.GGKDOJFJLDA == 0 || Characters.fed == 0))
			{
				FFCEGMEAIBP.JMBGHDFADHN = -1;
				LIPNHOMGGHF.FKANHDIMMBJ[n].AHBNKMMMGFI = 0;
			}
			FFCEGMEAIBP.JMBGHDFADHN = Mathf.RoundToInt(LIPNHOMGGHF.FKANHDIMMBJ[n].ODONMLDCHHF(FFCEGMEAIBP.JMBGHDFADHN, 1f, 10f, -1f, 7f, 1));
			if (FFCEGMEAIBP.JMBGHDFADHN == -1)
			{
				LIPNHOMGGHF.FKANHDIMMBJ[n].FFCNPGPALPD = "Non Title";
			}
			if (FFCEGMEAIBP.JMBGHDFADHN == 0)
			{
				LIPNHOMGGHF.FKANHDIMMBJ[n].FFCNPGPALPD = "Defend Titles";
			}
			if (FFCEGMEAIBP.JMBGHDFADHN >= 1 && FFCEGMEAIBP.JMBGHDFADHN <= 4)
			{
				LIPNHOMGGHF.FKANHDIMMBJ[n].FFCNPGPALPD = "Crown New " + Characters.fedData[Characters.fed].beltName[FFCEGMEAIBP.JMBGHDFADHN];
			}
			if (FFCEGMEAIBP.JMBGHDFADHN == 5)
			{
				LIPNHOMGGHF.FKANHDIMMBJ[n].FFCNPGPALPD = "Hair Vs Hair";
			}
			if (FFCEGMEAIBP.JMBGHDFADHN == 6)
			{
				LIPNHOMGGHF.FKANHDIMMBJ[n].FFCNPGPALPD = "Loser Leaves";
			}
			if (FFCEGMEAIBP.JMBGHDFADHN == 7)
			{
				LIPNHOMGGHF.FKANHDIMMBJ[n].FFCNPGPALPD = "Mask Vs Mask";
			}
			n = 6;
			FFCEGMEAIBP.CADLONHABMC = Mathf.RoundToInt(LIPNHOMGGHF.FKANHDIMMBJ[n].ODONMLDCHHF(FFCEGMEAIBP.CADLONHABMC, 1f, 10f, 0f, 2f, 0));
			if (FFCEGMEAIBP.CADLONHABMC == 0)
			{
				LIPNHOMGGHF.FKANHDIMMBJ[n].FFCNPGPALPD = "Hardcore";
			}
			if (FFCEGMEAIBP.CADLONHABMC == 1)
			{
				LIPNHOMGGHF.FKANHDIMMBJ[n].FFCNPGPALPD = "Lenient";
			}
			if (FFCEGMEAIBP.CADLONHABMC == 2)
			{
				LIPNHOMGGHF.FKANHDIMMBJ[n].FFCNPGPALPD = "Strict";
			}
			n = 7;
			FFCEGMEAIBP.LGHMLHICAFL = Mathf.RoundToInt(LIPNHOMGGHF.FKANHDIMMBJ[n].ODONMLDCHHF(FFCEGMEAIBP.LGHMLHICAFL, 1f, 10f, 0f, 3f, 1));
			if (FFCEGMEAIBP.LGHMLHICAFL == 0)
			{
				LIPNHOMGGHF.FKANHDIMMBJ[n].FFCNPGPALPD = "None";
			}
			if (FFCEGMEAIBP.LGHMLHICAFL == 1)
			{
				LIPNHOMGGHF.FKANHDIMMBJ[n].FFCNPGPALPD = "Pins";
			}
			if (FFCEGMEAIBP.LGHMLHICAFL == 2)
			{
				LIPNHOMGGHF.FKANHDIMMBJ[n].FFCNPGPALPD = "Pins & Submissions";
			}
			if (FFCEGMEAIBP.LGHMLHICAFL == 3)
			{
				LIPNHOMGGHF.FKANHDIMMBJ[n].FFCNPGPALPD = "Submissions";
			}
			n = 8;
			FFCEGMEAIBP.DOLNEDHNKMM = Mathf.RoundToInt(LIPNHOMGGHF.FKANHDIMMBJ[n].ODONMLDCHHF(FFCEGMEAIBP.DOLNEDHNKMM, 1f, 10f, -1f, 3f, 1));
			if (FFCEGMEAIBP.DOLNEDHNKMM == -1)
			{
				LIPNHOMGGHF.FKANHDIMMBJ[n].FFCNPGPALPD = "Smashes";
			}
			if (FFCEGMEAIBP.DOLNEDHNKMM == 0)
			{
				LIPNHOMGGHF.FKANHDIMMBJ[n].FFCNPGPALPD = "None";
			}
			if (FFCEGMEAIBP.DOLNEDHNKMM == 1)
			{
				LIPNHOMGGHF.FKANHDIMMBJ[n].FFCNPGPALPD = "No Health";
			}
			if (FFCEGMEAIBP.DOLNEDHNKMM == 2)
			{
				LIPNHOMGGHF.FKANHDIMMBJ[n].FFCNPGPALPD = "10 Count";
			}
			if (FFCEGMEAIBP.DOLNEDHNKMM == 3)
			{
				LIPNHOMGGHF.FKANHDIMMBJ[n].FFCNPGPALPD = "Blood";
			}
			n = 9;
			FFCEGMEAIBP.GDKCEGBINCM = Mathf.RoundToInt(LIPNHOMGGHF.FKANHDIMMBJ[n].ODONMLDCHHF(FFCEGMEAIBP.GDKCEGBINCM, 1f, 10f, 0f, 4f, 1));
			if (FFCEGMEAIBP.GDKCEGBINCM == 0)
			{
				LIPNHOMGGHF.FKANHDIMMBJ[n].FFCNPGPALPD = "None";
			}
			if (FFCEGMEAIBP.GDKCEGBINCM == 1)
			{
				LIPNHOMGGHF.FKANHDIMMBJ[n].FFCNPGPALPD = "Fast Count";
			}
			if (FFCEGMEAIBP.GDKCEGBINCM == 2)
			{
				LIPNHOMGGHF.FKANHDIMMBJ[n].FFCNPGPALPD = "Slow Count";
			}
			if (FFCEGMEAIBP.GDKCEGBINCM == 3)
			{
				LIPNHOMGGHF.FKANHDIMMBJ[n].FFCNPGPALPD = "Elimination";
			}
			if (FFCEGMEAIBP.GDKCEGBINCM == 4)
			{
				LIPNHOMGGHF.FKANHDIMMBJ[n].FFCNPGPALPD = "Victory";
			}
			gSummary.SetActive(true);
			textSummary[1].text = FFCEGMEAIBP.PINELIAMNBN(1);
			textSummary[2].text = FFCEGMEAIBP.PINELIAMNBN(2);
		}
		else
		{
			gSummary.SetActive(false);
		}
		if (LIPNHOMGGHF.CHLJMEPFJOK == 3)
		{
			BJMGCKGNCHO bJMGCKGNCHO = HKJOAJOKOIJ.NAADDLFFIHG[HKJOAJOKOIJ.EMLDNFEIKCK];
			oldMoveFoc = moveFoc;
			moveFoc = 0;
			oldCastFoc = castFoc;
			if (HKJOAJOKOIJ.EOOBMIDCKIF <= 0f && bJMGCKGNCHO.IOIJFFLMBCH[1] == 0 && bJMGCKGNCHO.DHBFOHLEFOD[2] == 0 && addRequest > 0)
			{
				addRequest = 0;
			}
			if (HKJOAJOKOIJ.EOOBMIDCKIF <= 0f && bJMGCKGNCHO.PBCGIACDENG() == 0 && bJMGCKGNCHO.DHBFOHLEFOD[1] == 0 && addRequest < 0)
			{
				addRequest = 0;
			}
			if (alphaAdd > 0.5f)
			{
				alphaAdd = Mathf.MoveTowards(alphaAdd, 0.5f, 0.01f);
			}
			if (alphaAdd < 0.5f)
			{
				alphaAdd = Mathf.MoveTowards(alphaAdd, 0.5f, 0.1f);
			}
			if (FFCEGMEAIBP.MJNCOHDHJKB >= NAEEIFNFBBO.ILLMCDIFFON || Booked(0) > 0)
			{
				alphaAdd = 0f;
			}
			if (FFCEGMEAIBP.MJNCOHDHJKB > 0 && LIPNHOMGGHF.JAKMHECDDBI() > 0 && NAEEIFNFBBO.JAGLANAHLMB > 0)
			{
				if (alphaSwap > 0.5f)
				{
					alphaSwap = Mathf.MoveTowards(alphaSwap, 0.5f, 0.05f);
				}
				if (alphaSwap < 0.5f)
				{
					alphaSwap = Mathf.MoveTowards(alphaSwap, 0.5f, 0.1f);
				}
			}
			if (FFCEGMEAIBP.MJNCOHDHJKB <= 0 || castFoc == 0 || Booked(castFoc) > 0)
			{
				alphaSwap = 0f;
			}
			if (alphaRemove > 0.5f)
			{
				alphaRemove = Mathf.MoveTowards(alphaRemove, 0.5f, 0.1f);
			}
			if (alphaRemove < 0.5f)
			{
				alphaRemove = Mathf.MoveTowards(alphaRemove, 0.5f, 0.1f);
			}
			if (FFCEGMEAIBP.MJNCOHDHJKB <= 0 || Booked(0) > 0)
			{
				alphaRemove = 0f;
			}
			if (castFoc > 0 && LIPNHOMGGHF.JAKMHECDDBI() == 0)
			{
				alphaRemove = 0f;
			}
			if (castFoc > 0)
			{
				float num5 = NJBJIIIACEP.OAAMGFLINOB[castFoc].JIAEBDELEFH(1);
				if (num5 < 50f)
				{
					num5 = 50f;
				}
				if (num5 > (float)(Screen.width - 50))
				{
					num5 = Screen.width - 50;
				}
				if (LIPNHOMGGHF.JAKMHECDDBI() > 0)
				{
					gAdd.transform.position = new Vector3(num5, gAdd.transform.position.y, 0f);
				}
				if (LIPNHOMGGHF.JAKMHECDDBI() > 0)
				{
					gSwap.transform.position = new Vector3(num5, NJBJIIIACEP.OAAMGFLINOB[castFoc].PEKBCFNOMML(1), 0f);
				}
				gRemove.transform.position = new Vector3(num5, gRemove.transform.position.y, 0f);
			}
			else
			{
				if (LIPNHOMGGHF.JAKMHECDDBI() > 0)
				{
					gAdd.transform.position = new Vector3(640f * NAEEIFNFBBO.IADPBBEPJKF, gAdd.transform.position.y, 0f);
				}
				gRemove.transform.position = new Vector3(640f * NAEEIFNFBBO.IADPBBEPJKF, gRemove.transform.position.y, 0f);
			}
			if (HKJOAJOKOIJ.EOOBMIDCKIF > 0f && LIPNHOMGGHF.ANFMAHGLGJN > 10)
			{
				if (alphaAdd > 0f && Mathf.Abs(HKJOAJOKOIJ.OLGCBGHOKDA - gAdd.transform.position.x) < 40f * NAEEIFNFBBO.IADPBBEPJKF && Mathf.Abs(HKJOAJOKOIJ.NAHLPJKCPAO - gAdd.transform.position.y) < 40f * NAEEIFNFBBO.PNHIGOBEEBB)
				{
					addRequest++;
					if (HKJOAJOKOIJ.EOOBMIDCKIF == 1f)
					{
						AddRandom();
						alphaAdd = 1f;
					}
				}
				if (alphaRemove > 0f && Mathf.Abs(HKJOAJOKOIJ.OLGCBGHOKDA - gRemove.transform.position.x) < 40f * NAEEIFNFBBO.IADPBBEPJKF && Mathf.Abs(HKJOAJOKOIJ.NAHLPJKCPAO - gRemove.transform.position.y) < 40f * NAEEIFNFBBO.PNHIGOBEEBB)
				{
					addRequest--;
					if (HKJOAJOKOIJ.EOOBMIDCKIF == 1f)
					{
						RemoveCast(castFoc);
						alphaRemove = 1f;
					}
				}
			}
			if (HKJOAJOKOIJ.FOLLJNEILME < 0f && alphaRemove > 0f)
			{
				Debug.Log((object)("Removing with rightClick = " + HKJOAJOKOIJ.IIBEHPPGPBA + " x " + HKJOAJOKOIJ.DNIILDMMLPC));
				castFoc = ClosestToClick(HKJOAJOKOIJ.IIBEHPPGPBA, HKJOAJOKOIJ.DNIILDMMLPC);
				RemoveCast(castFoc);
				alphaRemove = 1f;
			}
			if (LIPNHOMGGHF.JAKMHECDDBI() > 0)
			{
				if (buttonTim < 0)
				{
					buttonTim = 0;
				}
				if (castFoc > 0 && Booked(castFoc) == 0 && bJMGCKGNCHO.IOIJFFLMBCH[2] + bJMGCKGNCHO.IOIJFFLMBCH[3] + bJMGCKGNCHO.IOIJFFLMBCH[4] > 0 && bJMGCKGNCHO.PBCGIACDENG() == 0)
				{
					buttonTim++;
					NJBJIIIACEP.OAAMGFLINOB[castFoc].NJDGEELLAKG += bJMGCKGNCHO.IMBKMMOCBBF;
					NJBJIIIACEP.OAAMGFLINOB[castFoc].BMFDFFLPBOJ += bJMGCKGNCHO.PNLIFOBMMGG;
					moveFoc = castFoc;
					if (oldMoveFoc != moveFoc)
					{
						CHLPMKEGJBJ.DNNPEAOCDOG(CHLPMKEGJBJ.DOIEFBGOCPA);
						startX = NJBJIIIACEP.OAAMGFLINOB[moveFoc].NJDGEELLAKG;
						startZ = NJBJIIIACEP.OAAMGFLINOB[moveFoc].BMFDFFLPBOJ;
					}
				}
				else
				{
					if (buttonTim > 0)
					{
						buttonTim = -buttonTim;
					}
					if (buttonTim < 0 && buttonTim > -10 && oldCastFoc > 0 && Booked(oldCastFoc) == 0 && bJMGCKGNCHO.DPGGMLLEEDP() == 0f)
					{
						CHLPMKEGJBJ.DNNPEAOCDOG(CHLPMKEGJBJ.PAJJMPLBDPL, 1f);
						LIPNHOMGGHF.PIEMLEPEDFN = 1;
						FFCEGMEAIBP.JAJNDBDHNGH = oldCastFoc;
					}
					if (Mathf.Abs(bJMGCKGNCHO.IMBKMMOCBBF) >= 0.1f && bJMGCKGNCHO.LMADDGDMBGB == 0f)
					{
						castFoc = BrowseCast(bJMGCKGNCHO);
						bJMGCKGNCHO.LMADDGDMBGB = 12f * (1.5f - Mathf.Abs(bJMGCKGNCHO.IMBKMMOCBBF));
					}
				}
				if (bJMGCKGNCHO.PBCGIACDENG() > 0 || bJMGCKGNCHO.DHBFOHLEFOD[1] > 0)
				{
					if (addRequest >= 0 && FFCEGMEAIBP.MJNCOHDHJKB > 0 && Booked(0) == 0)
					{
						RemoveCast(castFoc);
						alphaRemove = 1f;
					}
					addRequest--;
				}
				if (bJMGCKGNCHO.IOIJFFLMBCH[1] > 0 || bJMGCKGNCHO.DHBFOHLEFOD[2] > 0)
				{
					if (addRequest <= 0 && FFCEGMEAIBP.MJNCOHDHJKB < NAEEIFNFBBO.ILLMCDIFFON && Booked(0) == 0)
					{
						AddRandom();
						alphaAdd = 1f;
					}
					addRequest++;
				}
			}
			else if (HKJOAJOKOIJ.EOOBMIDCKIF == 0f)
			{
				castFoc = 0;
			}
			if (HKJOAJOKOIJ.EOOBMIDCKIF == 1f && HKJOAJOKOIJ.LMADDGDMBGB == 0f)
			{
				castFoc = ClosestToClick(HKJOAJOKOIJ.GMCCPOAIBHC, HKJOAJOKOIJ.MINFPCEENFN);
				if (Booked(castFoc) > 0)
				{
					castFoc = 0;
				}
			}
			if (HKJOAJOKOIJ.EOOBMIDCKIF > 1f && castFoc > 0 && Booked(castFoc) == 0 && HKJOAJOKOIJ.NAHLPJKCPAO < (float)Screen.height * 0.85f)
			{
				float num6 = (100f - Mathf.Abs(camZ - NJBJIIIACEP.OAAMGFLINOB[castFoc].BMFDFFLPBOJ)) / 100f;
				if (num6 < 0.25f)
				{
					num6 = 0.25f;
				}
				if (num6 > 0.75f)
				{
					num6 = 0.75f;
				}
				Debug.Log((object)("Setting moveFoc to castFoc=" + castFoc + " from click=" + HKJOAJOKOIJ.EOOBMIDCKIF + " at zDepth=" + num6));
				moveFoc = castFoc;
				if (oldMoveFoc != moveFoc)
				{
					CHLPMKEGJBJ.DNNPEAOCDOG(CHLPMKEGJBJ.DOIEFBGOCPA);
					startX = NJBJIIIACEP.OAAMGFLINOB[moveFoc].NJDGEELLAKG;
					startZ = NJBJIIIACEP.OAAMGFLINOB[moveFoc].BMFDFFLPBOJ;
				}
				NJBJIIIACEP.OAAMGFLINOB[castFoc].NJDGEELLAKG += (HKJOAJOKOIJ.GMCCPOAIBHC - HKJOAJOKOIJ.AOLDBFNCPBD) / (32f * num6) * (1f / NAEEIFNFBBO.IADPBBEPJKF);
				NJBJIIIACEP.OAAMGFLINOB[castFoc].BMFDFFLPBOJ += (HKJOAJOKOIJ.MINFPCEENFN - HKJOAJOKOIJ.HCGLOIAMCKL) / (16f * num6) * (1f / NAEEIFNFBBO.PNHIGOBEEBB);
			}
			if (HKJOAJOKOIJ.EOOBMIDCKIF < 0f && HKJOAJOKOIJ.EOOBMIDCKIF > -10f && oldCastFoc > 0 && Booked(oldCastFoc) == 0 && NAEEIFNFBBO.FHPCDHIGILG(NJBJIIIACEP.OAAMGFLINOB[oldCastFoc].NJDGEELLAKG, NJBJIIIACEP.OAAMGFLINOB[oldCastFoc].BMFDFFLPBOJ, startX, startZ) < 2f)
			{
				CHLPMKEGJBJ.DNNPEAOCDOG(CHLPMKEGJBJ.PAJJMPLBDPL, 1f);
				LIPNHOMGGHF.PIEMLEPEDFN = 1;
				FFCEGMEAIBP.JAJNDBDHNGH = oldCastFoc;
			}
			if (castFoc > 0 && castFoc != oldCastFoc)
			{
				CHLPMKEGJBJ.DNNPEAOCDOG(CHLPMKEGJBJ.ONLPNAANOAH, 1f);
			}
			if (moveFoc > 0 && alphaSwap > 0f)
			{
				if (HKJOAJOKOIJ.EOOBMIDCKIF > 0f)
				{
					alphaSwap = 0f;
				}
				else
				{
					alphaSwap = 1f;
				}
			}
			if (oldMoveFoc > 0 && Booked(oldMoveFoc) == 0)
			{
				DFOGOCNBECG dFOGOCNBECG = NJBJIIIACEP.OAAMGFLINOB[oldMoveFoc];
				if (dFOGOCNBECG.JIAEBDELEFH(1) < (float)Screen.width * 0.01f || dFOGOCNBECG.JIAEBDELEFH(1) > (float)Screen.width * 0.99f || dFOGOCNBECG.PEKBCFNOMML(1) < (float)Screen.height * 0.01f)
				{
					alphaRemove = 1f;
				}
			}
			if (oldMoveFoc > 0 && oldMoveFoc != moveFoc && Booked(oldMoveFoc) == 0)
			{
				DFOGOCNBECG dFOGOCNBECG2 = NJBJIIIACEP.OAAMGFLINOB[oldMoveFoc];
				if (dFOGOCNBECG2.AHBNKMMMGFI > 0f)
				{
					Debug.Log((object)("Dropping at screen cords " + dFOGOCNBECG2.JIAEBDELEFH(1) + " x " + dFOGOCNBECG2.PEKBCFNOMML(1)));
					if (dFOGOCNBECG2.JIAEBDELEFH(1) < (float)Screen.width * 0.02f || dFOGOCNBECG2.JIAEBDELEFH(1) > (float)Screen.width * 0.98f || dFOGOCNBECG2.PEKBCFNOMML(1) < (float)Screen.height * 0.02f)
					{
						RemoveCast(dFOGOCNBECG2.PLFGKLGCOMD);
					}
					else
					{
						CHLPMKEGJBJ.DNNPEAOCDOG(CHLPMKEGJBJ.CINGOENMHPP[NAEEIFNFBBO.PMEEFNOLAGF(1, 2)], 1f);
						for (v = 1; v <= NJBJIIIACEP.NBBBLJDBLNM; v++)
						{
							DFOGOCNBECG dFOGOCNBECG3 = NJBJIIIACEP.OAAMGFLINOB[v];
							if (dFOGOCNBECG3.AHBNKMMMGFI > 0f && dFOGOCNBECG3.PLFGKLGCOMD != dFOGOCNBECG2.PLFGKLGCOMD && NAEEIFNFBBO.FHPCDHIGILG(dFOGOCNBECG2.NJDGEELLAKG, dFOGOCNBECG2.BMFDFFLPBOJ, dFOGOCNBECG3.NJDGEELLAKG, dFOGOCNBECG3.BMFDFFLPBOJ) <= 3f && NAEEIFNFBBO.FHPCDHIGILG(dFOGOCNBECG3.NJDGEELLAKG, dFOGOCNBECG3.BMFDFFLPBOJ, startX, startZ) > 3f)
							{
								if (Booked(v) > 0)
								{
									CHLPMKEGJBJ.DNNPEAOCDOG(CHLPMKEGJBJ.LCJFMEAFLBH, 1f);
									dFOGOCNBECG2.NJDGEELLAKG = startX;
									dFOGOCNBECG2.BMFDFFLPBOJ = startZ;
									break;
								}
								CHLPMKEGJBJ.DNNPEAOCDOG(CHLPMKEGJBJ.IKONDJPBOGP[NAEEIFNFBBO.PMEEFNOLAGF(1, 4)], 1f);
								dFOGOCNBECG3.NJDGEELLAKG = startX;
								dFOGOCNBECG3.BMFDFFLPBOJ = startZ;
								FFCEGMEAIBP.DJCDPNPLICD[0] = FFCEGMEAIBP.DJCDPNPLICD[v];
								FFCEGMEAIBP.DJCDPNPLICD[v] = FFCEGMEAIBP.DJCDPNPLICD[dFOGOCNBECG2.PLFGKLGCOMD];
								if (dFOGOCNBECG3.FIEMGOLBHIO != FFCEGMEAIBP.DJCDPNPLICD[v])
								{
									dFOGOCNBECG3.FIEMGOLBHIO = FFCEGMEAIBP.DJCDPNPLICD[v];
									dFOGOCNBECG3.IIAHHOIOBMF(dFOGOCNBECG3.GOOKPABIPBC);
								}
								FFCEGMEAIBP.DJCDPNPLICD[dFOGOCNBECG2.PLFGKLGCOMD] = FFCEGMEAIBP.DJCDPNPLICD[0];
								break;
							}
						}
						FFCEGMEAIBP.DJCDPNPLICD[dFOGOCNBECG2.PLFGKLGCOMD] = 1;
						if (NAEEIFNFBBO.BNCCMMLOIML > 0 && (GIMNNPMAKNJ.MDLFHNCMFDO(dFOGOCNBECG2.NJDGEELLAKG, dFOGOCNBECG2.BMFDFFLPBOJ, -5f) > 0 || (World.ringShape <= 0 && dFOGOCNBECG2.BMFDFFLPBOJ < 25f)) && dFOGOCNBECG2.BMFDFFLPBOJ > 0f && dFOGOCNBECG2.NJDGEELLAKG > -5f && dFOGOCNBECG2.NJDGEELLAKG < 5f)
						{
							FFCEGMEAIBP.DJCDPNPLICD[dFOGOCNBECG2.PLFGKLGCOMD] = 3;
						}
						if (World.ringShape > 0 && GIMNNPMAKNJ.MDLFHNCMFDO(dFOGOCNBECG2.NJDGEELLAKG, dFOGOCNBECG2.BMFDFFLPBOJ, -5f) == 0)
						{
							if (dFOGOCNBECG2.BMFDFFLPBOJ > 30f * World.ringSize)
							{
								FFCEGMEAIBP.DJCDPNPLICD[dFOGOCNBECG2.PLFGKLGCOMD] = 0;
							}
							else
							{
								FFCEGMEAIBP.DJCDPNPLICD[dFOGOCNBECG2.PLFGKLGCOMD] = 2;
							}
						}
						if (World.ringShape <= 0 && NAEEIFNFBBO.FHPCDHIGILG(dFOGOCNBECG2.NJDGEELLAKG, dFOGOCNBECG2.BMFDFFLPBOJ, 0f, 0f) > 25f)
						{
							if (dFOGOCNBECG2.BMFDFFLPBOJ > 25f)
							{
								FFCEGMEAIBP.DJCDPNPLICD[dFOGOCNBECG2.PLFGKLGCOMD] = 0;
							}
							else
							{
								FFCEGMEAIBP.DJCDPNPLICD[dFOGOCNBECG2.PLFGKLGCOMD] = 2;
							}
						}
						if (dFOGOCNBECG2.FIEMGOLBHIO != FFCEGMEAIBP.DJCDPNPLICD[dFOGOCNBECG2.PLFGKLGCOMD])
						{
							dFOGOCNBECG2.FIEMGOLBHIO = FFCEGMEAIBP.DJCDPNPLICD[dFOGOCNBECG2.PLFGKLGCOMD];
							dFOGOCNBECG2.IIAHHOIOBMF(dFOGOCNBECG2.GOOKPABIPBC);
						}
					}
				}
				bJMGCKGNCHO.LMADDGDMBGB = 10f;
				HKJOAJOKOIJ.LMADDGDMBGB = 10f;
			}
		}
		else
		{
			alphaAdd = 0f;
			alphaSwap = 0f;
			alphaRemove = 0f;
		}
		if (alphaAdd != oldAlphaAdd)
		{
			MCDCDEBALPI.MJIGCIEMLHK(gAdd, alphaAdd);
			oldAlphaAdd = alphaAdd;
		}
		if (alphaSwap != oldAlphaSwap)
		{
			MCDCDEBALPI.MJIGCIEMLHK(gSwap, alphaSwap);
			oldAlphaSwap = alphaSwap;
		}
		if (alphaRemove != oldAlphaRemove)
		{
			MCDCDEBALPI.MJIGCIEMLHK(gRemove, alphaRemove);
			oldAlphaRemove = alphaRemove;
		}
		if (LIPNHOMGGHF.CHLJMEPFJOK == 4)
		{
			int mLLALIOOPEP = NEGAFEHECNL.MLLALIOOPEP;
			int hJDMCALMAOC = NEGAFEHECNL.HJDMCALMAOC;
			int num7 = 0;
			if (LIPNHOMGGHF.JAKMHECDDBI() > 0 && FFCEGMEAIBP.NJPKCMBLMLG != 0)
			{
				BJMGCKGNCHO bJMGCKGNCHO2 = HKJOAJOKOIJ.NAADDLFFIHG[HKJOAJOKOIJ.EMLDNFEIKCK];
				if (bJMGCKGNCHO2.IOIJFFLMBCH[1] != 0 && bJMGCKGNCHO2.LMADDGDMBGB == 0f)
				{
					if (NEGAFEHECNL.MLLALIOOPEP > 0)
					{
						castFoc = Characters.c[NEGAFEHECNL.MLLALIOOPEP].player;
					}
					else
					{
						castFoc = 0;
					}
					bJMGCKGNCHO2.IMBKMMOCBBF = 0.5f;
					castFoc = BrowseCast(bJMGCKGNCHO2);
					bJMGCKGNCHO2.IMBKMMOCBBF = 0f;
					bJMGCKGNCHO2.LMADDGDMBGB = 8f;
					if (castFoc > 0 && NEGAFEHECNL.MLLALIOOPEP != NJBJIIIACEP.OAAMGFLINOB[castFoc].GOOKPABIPBC)
					{
						NEGAFEHECNL.MLLALIOOPEP = NJBJIIIACEP.OAAMGFLINOB[castFoc].GOOKPABIPBC;
						CHLPMKEGJBJ.DNNPEAOCDOG(CHLPMKEGJBJ.DOIEFBGOCPA);
					}
				}
				if (bJMGCKGNCHO2.PBCGIACDENG() != 0 && bJMGCKGNCHO2.LMADDGDMBGB == 0f)
				{
					if (NEGAFEHECNL.HJDMCALMAOC > 0)
					{
						castFoc = Characters.c[NEGAFEHECNL.HJDMCALMAOC].player;
					}
					else
					{
						castFoc = 0;
					}
					bJMGCKGNCHO2.IMBKMMOCBBF = 0.5f;
					castFoc = BrowseCast(bJMGCKGNCHO2);
					bJMGCKGNCHO2.IMBKMMOCBBF = 0f;
					bJMGCKGNCHO2.LMADDGDMBGB = 8f;
					if (castFoc > 0 && NEGAFEHECNL.HJDMCALMAOC != NJBJIIIACEP.OAAMGFLINOB[castFoc].GOOKPABIPBC)
					{
						NEGAFEHECNL.HJDMCALMAOC = NJBJIIIACEP.OAAMGFLINOB[castFoc].GOOKPABIPBC;
						CHLPMKEGJBJ.DNNPEAOCDOG(CHLPMKEGJBJ.DOIEFBGOCPA);
					}
				}
			}
			if (FFCEGMEAIBP.NJPKCMBLMLG != 0 && LIPNHOMGGHF.FKANHDIMMBJ[1].CLMDCNDEBGD == 0f && LIPNHOMGGHF.FKANHDIMMBJ[2].CLMDCNDEBGD == 0f)
			{
				if (HKJOAJOKOIJ.EOOBMIDCKIF == 1f)
				{
					castFoc = ClosestToClick(HKJOAJOKOIJ.GMCCPOAIBHC, HKJOAJOKOIJ.MINFPCEENFN);
					if (castFoc > 0 && (NJBJIIIACEP.OAAMGFLINOB[castFoc].FIEMGOLBHIO != 3 || NEGAFEHECNL.IONLCIFFFKC() == 0))
					{
						NEGAFEHECNL.MLLALIOOPEP = NJBJIIIACEP.OAAMGFLINOB[castFoc].GOOKPABIPBC;
						CHLPMKEGJBJ.DNNPEAOCDOG(CHLPMKEGJBJ.DOIEFBGOCPA);
					}
				}
				if (HKJOAJOKOIJ.EOOBMIDCKIF > 0f && castFoc > 0 && NEGAFEHECNL.MLLALIOOPEP > 0)
				{
					num7 = ClosestToClick(HKJOAJOKOIJ.GMCCPOAIBHC, HKJOAJOKOIJ.MINFPCEENFN);
					if (num7 > 0 && num7 != Characters.c[NEGAFEHECNL.MLLALIOOPEP].player && (NJBJIIIACEP.OAAMGFLINOB[num7].FIEMGOLBHIO != 3 || NEGAFEHECNL.IONLCIFFFKC() == 0))
					{
						if (NEGAFEHECNL.HJDMCALMAOC != NJBJIIIACEP.OAAMGFLINOB[num7].GOOKPABIPBC)
						{
							CHLPMKEGJBJ.DNNPEAOCDOG(CHLPMKEGJBJ.DOIEFBGOCPA);
						}
						NEGAFEHECNL.HJDMCALMAOC = NJBJIIIACEP.OAAMGFLINOB[num7].GOOKPABIPBC;
					}
					else
					{
						NEGAFEHECNL.HJDMCALMAOC = 0;
					}
				}
			}
			gSpeechBubble[0].SetActive(true);
			for (int i = 1; i <= 2; i++)
			{
				gSpeechBubble[i].SetActive(false);
			}
			if (FFCEGMEAIBP.NJPKCMBLMLG != 0 && NEGAFEHECNL.MLLALIOOPEP > 0 && NEGAFEHECNL.CADGOLBBAEC(NEGAFEHECNL.MLLALIOOPEP) > 0 && NJBJIIIACEP.OCHONNCHPEK(NEGAFEHECNL.MLLALIOOPEP) > 0)
			{
				float num8 = NJBJIIIACEP.OAAMGFLINOB[Characters.c[NEGAFEHECNL.MLLALIOOPEP].player].JIAEBDELEFH(3) + -45f * NAEEIFNFBBO.IADPBBEPJKF;
				float num9 = NJBJIIIACEP.OAAMGFLINOB[Characters.c[NEGAFEHECNL.MLLALIOOPEP].player].PEKBCFNOMML(3) + 90f * NAEEIFNFBBO.PNHIGOBEEBB;
				gSpeechBubble[1].transform.position = new Vector3(num8, num9, 0f);
				gSpeechBubble[1].SetActive(true);
			}
			if (FFCEGMEAIBP.NJPKCMBLMLG != 0 && NEGAFEHECNL.HJDMCALMAOC > 0 && NEGAFEHECNL.HJDMCALMAOC != NEGAFEHECNL.MLLALIOOPEP && NEGAFEHECNL.CADGOLBBAEC(NEGAFEHECNL.HJDMCALMAOC) > 0 && NJBJIIIACEP.OCHONNCHPEK(NEGAFEHECNL.HJDMCALMAOC) > 0)
			{
				float num10 = NJBJIIIACEP.OAAMGFLINOB[Characters.c[NEGAFEHECNL.HJDMCALMAOC].player].JIAEBDELEFH(3) + 45f * NAEEIFNFBBO.IADPBBEPJKF;
				float num11 = NJBJIIIACEP.OAAMGFLINOB[Characters.c[NEGAFEHECNL.HJDMCALMAOC].player].PEKBCFNOMML(3) + 90f * NAEEIFNFBBO.PNHIGOBEEBB;
				gSpeechBubble[2].transform.position = new Vector3(num10, num11, 0f);
				gSpeechBubble[2].SetActive(true);
			}
			n = 1;
			NEGAFEHECNL.DLMLPINGCBA = Mathf.RoundToInt(LIPNHOMGGHF.FKANHDIMMBJ[n].ODONMLDCHHF(NEGAFEHECNL.DLMLPINGCBA, 1f, 10f, 0f, NEGAFEHECNL.LOKLOANCDPO, 1));
			LIPNHOMGGHF.FKANHDIMMBJ[n].FFCNPGPALPD = NEGAFEHECNL.ALPFKHEBGII[NEGAFEHECNL.DLMLPINGCBA];
			n = 2;
			NEGAFEHECNL.AIJGOMAENLO = Mathf.RoundToInt(LIPNHOMGGHF.FKANHDIMMBJ[n].ODONMLDCHHF(NEGAFEHECNL.AIJGOMAENLO, 1f, 10f, 0f, NEGAFEHECNL.FNMHOMDBCJE[NEGAFEHECNL.DLMLPINGCBA], 1));
			if (LIPNHOMGGHF.FKANHDIMMBJ[n].AHBNKMMMGFI > 0 && LIPNHOMGGHF.FKANHDIMMBJ[n].CLMDCNDEBGD != 0f && NEGAFEHECNL.DLMLPINGCBA == 0)
			{
				NEGAFEHECNL.DLMLPINGCBA = 1;
				NEGAFEHECNL.AIJGOMAENLO = 1;
				CHLPMKEGJBJ.DNNPEAOCDOG(CHLPMKEGJBJ.AOBGGJFFPIC);
			}
			FFCEGMEAIBP.NJPKCMBLMLG = NEGAFEHECNL.KIDIEPFFPOO[NEGAFEHECNL.DLMLPINGCBA, NEGAFEHECNL.AIJGOMAENLO];
			if ((LIPNHOMGGHF.FKANHDIMMBJ[1].CLMDCNDEBGD != 0f || LIPNHOMGGHF.FKANHDIMMBJ[2].CLMDCNDEBGD != 0f || (NEGAFEHECNL.MLLALIOOPEP > 0 && mLLALIOOPEP != NEGAFEHECNL.MLLALIOOPEP) || (NEGAFEHECNL.HJDMCALMAOC > 0 && hJDMCALMAOC != NEGAFEHECNL.HJDMCALMAOC)) && FFCEGMEAIBP.NJPKCMBLMLG > 0)
			{
				NEGAFEHECNL.EEDHBCPCFCH(FFCEGMEAIBP.NJPKCMBLMLG);
			}
			if (FFCEGMEAIBP.NJPKCMBLMLG > 0)
			{
				LIPNHOMGGHF.FKANHDIMMBJ[n].FFCNPGPALPD = NEGAFEHECNL.NKEDCLBOOMJ;
				promoText[1].text = NEGAFEHECNL.ENNKEIIMFOG();
				promoText[2].text = "Swipe from one character to another to change roles.";
				if (NAEEIFNFBBO.GAABAPFHBPM <= 1)
				{
					promoText[2].text = "Click from one character to another to change roles.";
				}
				if (HKJOAJOKOIJ.NAADDLFFIHG[HKJOAJOKOIJ.EMLDNFEIKCK].BPJFLJPKKJK == 5 && HKJOAJOKOIJ.OKJGPLCBHEO == 2)
				{
					promoText[2].text = "Press the Y or B buttons to switch roles.";
				}
				if (HKJOAJOKOIJ.NAADDLFFIHG[HKJOAJOKOIJ.EMLDNFEIKCK].BPJFLJPKKJK == 5 && HKJOAJOKOIJ.OKJGPLCBHEO == 3)
				{
					promoText[2].text = "Press the Y or A buttons to switch roles.";
				}
				if (HKJOAJOKOIJ.NAADDLFFIHG[HKJOAJOKOIJ.EMLDNFEIKCK].BPJFLJPKKJK == 6 && HKJOAJOKOIJ.OKJGPLCBHEO == 2)
				{
					promoText[2].text = "Press the TRIANGLE or O buttons to switch roles.";
				}
				if (HKJOAJOKOIJ.NAADDLFFIHG[HKJOAJOKOIJ.EMLDNFEIKCK].BPJFLJPKKJK == 6 && HKJOAJOKOIJ.OKJGPLCBHEO == 3)
				{
					promoText[2].text = "Press the TRIANGLE or X buttons to switch roles.";
				}
				if (HKJOAJOKOIJ.NAADDLFFIHG[HKJOAJOKOIJ.EMLDNFEIKCK].BPJFLJPKKJK >= 13)
				{
					promoText[2].text = "Press the X or B buttons to switch roles.";
				}
				if (HKJOAJOKOIJ.NAADDLFFIHG[HKJOAJOKOIJ.EMLDNFEIKCK].BPJFLJPKKJK == 11)
				{
					promoText[2].text = "Press the UP or DOWN buttons to switch roles.";
				}
				if (HKJOAJOKOIJ.NAADDLFFIHG[HKJOAJOKOIJ.EMLDNFEIKCK].BPJFLJPKKJK == 12)
				{
					promoText[2].text = "Press the Y or A buttons to switch roles.";
				}
			}
			else
			{
				LIPNHOMGGHF.FKANHDIMMBJ[n].FFCNPGPALPD = "None";
				promoText[1].text = "Please choose a category and a script";
				promoText[2].text = "that will be performed before the match.";
			}
			LIPNHOMGGHF.JPFJOHGHHDL(promoText[1], 40, 45);
			LIPNHOMGGHF.JPFJOHGHHDL(promoText[2], 40, 45);
		}
		else
		{
			for (int j = 0; j <= 2; j++)
			{
				gSpeechBubble[j].SetActive(false);
			}
		}
		int num12 = 0;
		int num13 = 0;
		int num14 = 0;
		for (cyc = 0; cyc <= HKJOAJOKOIJ.NGCNKGDDKGF; cyc++)
		{
			BJMGCKGNCHO bJMGCKGNCHO3 = HKJOAJOKOIJ.NAADDLFFIHG[cyc];
			if (LIPNHOMGGHF.CHLJMEPFJOK == 5 && bJMGCKGNCHO3.AHBNKMMMGFI > 0)
			{
				if (bJMGCKGNCHO3.BPJFLJPKKJK > 0)
				{
					bJMGCKGNCHO3.AGEGHJOCFHG.SetActive(true);
				}
				bJMGCKGNCHO3.ALPPFEDGGKA = bJMGCKGNCHO3.FOAPDJMIFGP;
				if (cyc == 0 && HKJOAJOKOIJ.EOOBMIDCKIF == 1f && HKJOAJOKOIJ.LMADDGDMBGB == 0f && LIPNHOMGGHF.PIEMLEPEDFN == 0)
				{
					if (bJMGCKGNCHO3.KNAGBDPGBMB > 0)
					{
						bJMGCKGNCHO3.KNAGBDPGBMB = 0;
					}
					bJMGCKGNCHO3.FOAPDJMIFGP = ClosestToClick(HKJOAJOKOIJ.GMCCPOAIBHC, HKJOAJOKOIJ.MINFPCEENFN);
					if (bJMGCKGNCHO3.FOAPDJMIFGP > 0)
					{
						if (HKJOAJOKOIJ.OKJGPLCBHEO == 3)
						{
							bJMGCKGNCHO3.IOIJFFLMBCH[2] = 1;
						}
						else
						{
							bJMGCKGNCHO3.IOIJFFLMBCH[3] = 1;
						}
					}
				}
				if (bJMGCKGNCHO3.KNAGBDPGBMB == 0 && Mathf.Abs(bJMGCKGNCHO3.IMBKMMOCBBF) >= 0.1f && bJMGCKGNCHO3.LMADDGDMBGB == 0f && LIPNHOMGGHF.PIEMLEPEDFN == 0)
				{
					bJMGCKGNCHO3.FOAPDJMIFGP = BrowseCast(bJMGCKGNCHO3);
					bJMGCKGNCHO3.LMADDGDMBGB = 12f * (1.5f - Mathf.Abs(bJMGCKGNCHO3.IMBKMMOCBBF));
				}
				if ((bJMGCKGNCHO3.PBCGIACDENG() > 0 || bJMGCKGNCHO3.DHBFOHLEFOD[1] > 0) && bJMGCKGNCHO3.LMADDGDMBGB == 0f && LIPNHOMGGHF.PIEMLEPEDFN == 0)
				{
					CHLPMKEGJBJ.DNNPEAOCDOG(CHLPMKEGJBJ.DOIEFBGOCPA, 1f);
					bJMGCKGNCHO3.LMADDGDMBGB = 10f;
					if (bJMGCKGNCHO3.FOAPDJMIFGP > 0)
					{
						if (bJMGCKGNCHO3.KNAGBDPGBMB > 0)
						{
							bJMGCKGNCHO3.KNAGBDPGBMB = 0;
						}
						else if (bJMGCKGNCHO3.FOAPDJMIFGP > 0)
						{
							NJBJIIIACEP.OAAMGFLINOB[bJMGCKGNCHO3.FOAPDJMIFGP].NLOOBNDGIKO = HKJOAJOKOIJ.IPDFOJEMPMM;
							bJMGCKGNCHO3.FOAPDJMIFGP = 0;
						}
					}
					else if (HKJOAJOKOIJ.EMLDNFEIKCK == cyc)
					{
						num14 = 1;
					}
				}
				if (bJMGCKGNCHO3.FOAPDJMIFGP > 0 && Playable(bJMGCKGNCHO3.FOAPDJMIFGP) > 0 && bJMGCKGNCHO3.KNAGBDPGBMB == 0 && LIPNHOMGGHF.PIEMLEPEDFN == 0 && bJMGCKGNCHO3.PBCGIACDENG() == 0 && (bJMGCKGNCHO3.IOIJFFLMBCH[1] + bJMGCKGNCHO3.IOIJFFLMBCH[2] + bJMGCKGNCHO3.IOIJFFLMBCH[3] + bJMGCKGNCHO3.IOIJFFLMBCH[4] > 0 || bJMGCKGNCHO3.DHBFOHLEFOD[2] > 0))
				{
					bJMGCKGNCHO3.KNAGBDPGBMB = 1;
					CHLPMKEGJBJ.DNNPEAOCDOG(CHLPMKEGJBJ.IKONDJPBOGP[5], 1f);
					DFOGOCNBECG obj = NJBJIIIACEP.OAAMGFLINOB[bJMGCKGNCHO3.FOAPDJMIFGP];
					obj.HKCCGBAOELE(obj.EMDMDLNJFKP.taunt[3]);
				}
				if (bJMGCKGNCHO3.FOAPDJMIFGP != bJMGCKGNCHO3.ALPPFEDGGKA)
				{
					CHLPMKEGJBJ.DNNPEAOCDOG(CHLPMKEGJBJ.CINGOENMHPP[NAEEIFNFBBO.PMEEFNOLAGF(1, 2)], 1f);
					if (bJMGCKGNCHO3.ALPPFEDGGKA > 0)
					{
						NJBJIIIACEP.OAAMGFLINOB[bJMGCKGNCHO3.ALPPFEDGGKA].NLOOBNDGIKO = HKJOAJOKOIJ.IPDFOJEMPMM;
					}
				}
				bJMGCKGNCHO3.IKONMOHNADC();
				if (bJMGCKGNCHO3.FOAPDJMIFGP > 0)
				{
					DFOGOCNBECG dFOGOCNBECG4 = NJBJIIIACEP.OAAMGFLINOB[bJMGCKGNCHO3.FOAPDJMIFGP];
					dFOGOCNBECG4.NLOOBNDGIKO = bJMGCKGNCHO3;
					if (bJMGCKGNCHO3.KNAGBDPGBMB > 0 && dFOGOCNBECG4.AHBNKMMMGFI > 0f)
					{
						num12++;
					}
					if (dFOGOCNBECG4.NLOOBNDGIKO.KNAGBDPGBMB == 0)
					{
						dFOGOCNBECG4.LHFJJPOPIAA = 2f;
						dFOGOCNBECG4.MDFJLOLDJOJ = 23;
					}
					if (dFOGOCNBECG4.NLOOBNDGIKO.KNAGBDPGBMB > 0 && dFOGOCNBECG4.LHFJJPOPIAA == 0f)
					{
						dFOGOCNBECG4.LHFJJPOPIAA = 2f;
						dFOGOCNBECG4.MDFJLOLDJOJ = 94;
					}
					dFOGOCNBECG4.LINDGCPHJGF = 1;
					dFOGOCNBECG4.GJIMPDDOGID = 100f;
					bJMGCKGNCHO3.AGEGHJOCFHG.transform.position = new Vector3(dFOGOCNBECG4.JIAEBDELEFH(1), dFOGOCNBECG4.PEKBCFNOMML(1), 0f);
					bJMGCKGNCHO3.OCKMLNNIJCO(1f);
				}
				else
				{
					bJMGCKGNCHO3.AGEGHJOCFHG.transform.position = new Vector3(bJMGCKGNCHO3.AGEGHJOCFHG.transform.position.x, 80f * NAEEIFNFBBO.PNHIGOBEEBB, 0f);
					bJMGCKGNCHO3.OCKMLNNIJCO(0.75f);
					if (LIPNHOMGGHF.PIEMLEPEDFN > 0)
					{
						bJMGCKGNCHO3.AGEGHJOCFHG.SetActive(false);
					}
					num13++;
				}
			}
			else
			{
				bJMGCKGNCHO3.AGEGHJOCFHG.SetActive(false);
			}
		}
		if (LIPNHOMGGHF.CHLJMEPFJOK == 5 && LIPNHOMGGHF.PIEMLEPEDFN < 1)
		{
			if (num12 > 0 && num12 + num13 >= HKJOAJOKOIJ.NJANKAIAGEI() && num12 + num13 > 0)
			{
				LIPNHOMGGHF.PIEMLEPEDFN = 1;
				Debug.Log((object)("Proceeding with readyCount=" + num12 + " watchCount=" + num13 + " / " + HKJOAJOKOIJ.NJANKAIAGEI()));
			}
			if (num14 > 0 && FFCEGMEAIBP.MJNCOHDHJKB > 0)
			{
				LIPNHOMGGHF.OJCFNIBGICE[LIPNHOMGGHF.CHLJMEPFJOK].FHOEKMHCCEM.text = "Watch";
				CHLPMKEGJBJ.DNNPEAOCDOG(CHLPMKEGJBJ.IKONDJPBOGP[5], 1f);
				LIPNHOMGGHF.PIEMLEPEDFN = 1;
			}
		}
		if (NAEEIFNFBBO.JAGLANAHLMB > 0 && LIPNHOMGGHF.CHLJMEPFJOK == 5 && LIPNHOMGGHF.JAKMHECDDBI() == 0 && HKJOAJOKOIJ.NAADDLFFIHG[0].BPJFLJPKKJK == 0 && HKJOAJOKOIJ.NAADDLFFIHG[0].KNAGBDPGBMB == 0 && LIPNHOMGGHF.PIEMLEPEDFN == 0)
		{
			gTouchPrompt.SetActive(true);
		}
		else
		{
			gTouchPrompt.SetActive(false);
		}
		LIPNHOMGGHF.BBICLKGGIGB();
		if (castFoc > 0)
		{
			Characters.foc = NJBJIIIACEP.OAAMGFLINOB[castFoc].GOOKPABIPBC;
		}
		Characters.fed = -1;
		FFCEGMEAIBP.MJNCOHDHJKB = 0;
		FFCEGMEAIBP.LCCCCENGFOK = 0;
		FFCEGMEAIBP.JPBHIEOKODO = 0;
		FFCEGMEAIBP.HDOIPEAMDHL[1] = 0;
		FFCEGMEAIBP.HDOIPEAMDHL[2] = 0;
		FFCEGMEAIBP.BKOPNNGLDNC[1] = 0;
		FFCEGMEAIBP.BKOPNNGLDNC[2] = 0;
		for (cyc = 1; cyc <= NJBJIIIACEP.NBBBLJDBLNM; cyc++)
		{
			DFOGOCNBECG dFOGOCNBECG5 = NJBJIIIACEP.OAAMGFLINOB[cyc];
			if (dFOGOCNBECG5.AHBNKMMMGFI > 0f)
			{
				FFCEGMEAIBP.MJNCOHDHJKB++;
				if (dFOGOCNBECG5.FIEMGOLBHIO == 1)
				{
					FFCEGMEAIBP.LCCCCENGFOK++;
				}
				if (dFOGOCNBECG5.FIEMGOLBHIO == 3)
				{
					FFCEGMEAIBP.JPBHIEOKODO++;
				}
			}
			dFOGOCNBECG5.EKOHAKPAOGN = World.KJOEBADBOME(dFOGOCNBECG5.NJDGEELLAKG, dFOGOCNBECG5.FNNBCDPJBIO, dFOGOCNBECG5.BMFDFFLPBOJ);
			if (GIMNNPMAKNJ.MDLFHNCMFDO(dFOGOCNBECG5.NJDGEELLAKG, dFOGOCNBECG5.BMFDFFLPBOJ, -5f) > 0)
			{
				dFOGOCNBECG5.EKOHAKPAOGN = World.ringGround;
			}
			dFOGOCNBECG5.APLKKJCBPBN = dFOGOCNBECG5.EKOHAKPAOGN;
			dFOGOCNBECG5.FNNBCDPJBIO = NAEEIFNFBBO.IFDOICDHAFC(dFOGOCNBECG5.FNNBCDPJBIO, dFOGOCNBECG5.EKOHAKPAOGN, 0.5f, 0.1f);
			if (LIPNHOMGGHF.CHLJMEPFJOK == 3)
			{
				if (cyc == castFoc)
				{
					dFOGOCNBECG5.LHFJJPOPIAA = 2f;
					dFOGOCNBECG5.MDFJLOLDJOJ = 23;
				}
				if (cyc == moveFoc)
				{
					if (dFOGOCNBECG5.NLDPMDNKGIC != 2)
					{
						dFOGOCNBECG5.PDECNBJMEIL(2);
					}
				}
				else if (dFOGOCNBECG5.NLDPMDNKGIC == 2)
				{
					dFOGOCNBECG5.PDECNBJMEIL(0);
				}
				if (World.ringShape > 0 && dFOGOCNBECG5.NLDPMDNKGIC != 2)
				{
					if (dFOGOCNBECG5.EKOHAKPAOGN == World.ringGround && GIMNNPMAKNJ.MDLFHNCMFDO(dFOGOCNBECG5.NJDGEELLAKG, dFOGOCNBECG5.BMFDFFLPBOJ, -10f) == 0)
					{
						dFOGOCNBECG5.PJJFOALHEPF = NAEEIFNFBBO.IBHAGKMAKLE(dFOGOCNBECG5.NJDGEELLAKG, dFOGOCNBECG5.BMFDFFLPBOJ, 0f, 0f);
						dFOGOCNBECG5.JCGBPCMJLJD = 1f;
					}
					if (dFOGOCNBECG5.EKOHAKPAOGN < World.ringGround && GIMNNPMAKNJ.MDLFHNCMFDO(dFOGOCNBECG5.NJDGEELLAKG, dFOGOCNBECG5.BMFDFFLPBOJ) > 0)
					{
						dFOGOCNBECG5.PJJFOALHEPF = NAEEIFNFBBO.IBHAGKMAKLE(0f, -30f, dFOGOCNBECG5.NJDGEELLAKG, dFOGOCNBECG5.BMFDFFLPBOJ);
						dFOGOCNBECG5.JCGBPCMJLJD = 1f;
					}
				}
				FFCEGMEAIBP.COIGEGPKLCP[cyc] = -1;
			}
			if (LIPNHOMGGHF.CHLJMEPFJOK == 4 && FFCEGMEAIBP.NJPKCMBLMLG != 0 && NEGAFEHECNL.CADGOLBBAEC(dFOGOCNBECG5.GOOKPABIPBC) > 0)
			{
				dFOGOCNBECG5.LHFJJPOPIAA = 2f;
				dFOGOCNBECG5.MDFJLOLDJOJ = 98;
			}
			if (LIPNHOMGGHF.CHLJMEPFJOK == 5 && LIPNHOMGGHF.PIEMLEPEDFN > 0 && (dFOGOCNBECG5.NLOOBNDGIKO.KNAGBDPGBMB == 0 || dFOGOCNBECG5.NLOOBNDGIKO.PLFGKLGCOMD < 0))
			{
				dFOGOCNBECG5.LHFJJPOPIAA = 2f;
				dFOGOCNBECG5.MDFJLOLDJOJ = 85;
				dFOGOCNBECG5.GJIMPDDOGID = 100f;
			}
			if ((LIPNHOMGGHF.CHLJMEPFJOK == 3 && cyc == castFoc) || (LIPNHOMGGHF.CHLJMEPFJOK == 3 && cyc == moveFoc) || (LIPNHOMGGHF.CHLJMEPFJOK == 4 && dFOGOCNBECG5.LHFJJPOPIAA == 2f) || (LIPNHOMGGHF.CHLJMEPFJOK == 5 && dFOGOCNBECG5.NLOOBNDGIKO.FOAPDJMIFGP == cyc))
			{
				dFOGOCNBECG5.FCPNKICILOI = 1f;
				dFOGOCNBECG5.FHCNAHNOMGD = new Color(1f, 0.9f, 0.1f, 0f);
				if (LIPNHOMGGHF.CHLJMEPFJOK == 5)
				{
					if (dFOGOCNBECG5.NLOOBNDGIKO.KNAGBDPGBMB <= 0)
					{
						dFOGOCNBECG5.FCPNKICILOI = 0.5f;
					}
					dFOGOCNBECG5.FHCNAHNOMGD = new Color(dFOGOCNBECG5.NLOOBNDGIKO.IFOCGIBKGJC, dFOGOCNBECG5.NLOOBNDGIKO.FDBJENDELHF, dFOGOCNBECG5.NLOOBNDGIKO.JIPGPNEFOEI, 0f);
				}
			}
			FFCEGMEAIBP.EKKIPMFPMEE[cyc] = 0;
			if (FFCEGMEAIBP.OLJFOJOLLOM > 0 && FFCEGMEAIBP.DJCDPNPLICD[cyc] >= 1 && FFCEGMEAIBP.DJCDPNPLICD[cyc] <= 2)
			{
				if (dFOGOCNBECG5.NJDGEELLAKG < 0f)
				{
					FFCEGMEAIBP.EKKIPMFPMEE[cyc] = 1;
				}
				else
				{
					FFCEGMEAIBP.EKKIPMFPMEE[cyc] = 2;
				}
				if (FFCEGMEAIBP.DJCDPNPLICD[cyc] == 1 && dFOGOCNBECG5.AHBNKMMMGFI > 0f)
				{
					FFCEGMEAIBP.HDOIPEAMDHL[FFCEGMEAIBP.EKKIPMFPMEE[cyc]]++;
					if (FFCEGMEAIBP.BKOPNNGLDNC[FFCEGMEAIBP.EKKIPMFPMEE[cyc]] == 0)
					{
						FFCEGMEAIBP.BKOPNNGLDNC[FFCEGMEAIBP.EKKIPMFPMEE[cyc]] = dFOGOCNBECG5.GOOKPABIPBC;
					}
				}
			}
			dFOGOCNBECG5.FIEMGOLBHIO = FFCEGMEAIBP.DJCDPNPLICD[cyc];
			dFOGOCNBECG5.LBCFAJGDKJP = FFCEGMEAIBP.EKKIPMFPMEE[cyc];
			dFOGOCNBECG5.NNNNEHCGICG();
			if (World.arenaShape > 0)
			{
				if (dFOGOCNBECG5.NJDGEELLAKG < -51f)
				{
					dFOGOCNBECG5.NJDGEELLAKG = -51f;
				}
				if (dFOGOCNBECG5.NJDGEELLAKG > 51f)
				{
					dFOGOCNBECG5.NJDGEELLAKG = 51f;
				}
				if (dFOGOCNBECG5.BMFDFFLPBOJ < -51f)
				{
					dFOGOCNBECG5.BMFDFFLPBOJ = -51f;
				}
				if (dFOGOCNBECG5.BMFDFFLPBOJ > 51f)
				{
					dFOGOCNBECG5.BMFDFFLPBOJ = 51f;
				}
			}
			else
			{
				if (dFOGOCNBECG5.NJDGEELLAKG < World.farWest + World.gArena.transform.position.x)
				{
					dFOGOCNBECG5.NJDGEELLAKG = World.farWest + World.gArena.transform.position.x;
				}
				if (dFOGOCNBECG5.NJDGEELLAKG > World.farEast + World.gArena.transform.position.x)
				{
					dFOGOCNBECG5.NJDGEELLAKG = World.farEast + World.gArena.transform.position.x;
				}
				if (dFOGOCNBECG5.BMFDFFLPBOJ < World.farSouth + World.gArena.transform.position.z)
				{
					dFOGOCNBECG5.BMFDFFLPBOJ = World.farSouth + World.gArena.transform.position.z;
				}
				if (dFOGOCNBECG5.BMFDFFLPBOJ > World.farNorth + World.gArena.transform.position.z)
				{
					dFOGOCNBECG5.BMFDFFLPBOJ = World.farNorth + World.gArena.transform.position.z;
				}
			}
			dFOGOCNBECG5.MOIMCJOBJME = dFOGOCNBECG5.NJDGEELLAKG;
			dFOGOCNBECG5.CEKNDFGOILP = dFOGOCNBECG5.BMFDFFLPBOJ;
			dFOGOCNBECG5.LMIBEICJNNC = NAEEIFNFBBO.IBHAGKMAKLE(dFOGOCNBECG5.NJDGEELLAKG, dFOGOCNBECG5.BMFDFFLPBOJ, 0f, -20f);
			dFOGOCNBECG5.GCDFHFMNGID = 0.1f;
			if (LIPNHOMGGHF.CHLJMEPFJOK == 4 && FFCEGMEAIBP.NJPKCMBLMLG != 0)
			{
				if (dFOGOCNBECG5.GOOKPABIPBC == NEGAFEHECNL.MLLALIOOPEP && NEGAFEHECNL.HJDMCALMAOC > 0)
				{
					DFOGOCNBECG dFOGOCNBECG6 = NJBJIIIACEP.OAAMGFLINOB[Characters.c[NEGAFEHECNL.HJDMCALMAOC].player];
					dFOGOCNBECG5.LMIBEICJNNC = NAEEIFNFBBO.IBHAGKMAKLE(dFOGOCNBECG5.NJDGEELLAKG, dFOGOCNBECG5.BMFDFFLPBOJ, dFOGOCNBECG6.NJDGEELLAKG, dFOGOCNBECG6.BMFDFFLPBOJ);
				}
				if (dFOGOCNBECG5.GOOKPABIPBC == NEGAFEHECNL.HJDMCALMAOC && NEGAFEHECNL.MLLALIOOPEP > 0)
				{
					DFOGOCNBECG dFOGOCNBECG6 = NJBJIIIACEP.OAAMGFLINOB[Characters.c[NEGAFEHECNL.MLLALIOOPEP].player];
					dFOGOCNBECG5.LMIBEICJNNC = NAEEIFNFBBO.IBHAGKMAKLE(dFOGOCNBECG5.NJDGEELLAKG, dFOGOCNBECG5.BMFDFFLPBOJ, dFOGOCNBECG6.NJDGEELLAKG, dFOGOCNBECG6.BMFDFFLPBOJ);
				}
			}
			if (dFOGOCNBECG5.NLDPMDNKGIC == 0 && Mathf.Abs(Mathf.DeltaAngle(dFOGOCNBECG5.MPFFANIIEDG, dFOGOCNBECG5.LMIBEICJNNC)) > 25f)
			{
				dFOGOCNBECG5.PDECNBJMEIL(10);
			}
			dFOGOCNBECG5.BBICLKGGIGB();
			FFCEGMEAIBP.AJMAFHIBCGJ[cyc] = dFOGOCNBECG5.NJDGEELLAKG;
			FFCEGMEAIBP.MHHLHMDOFBP[cyc] = dFOGOCNBECG5.BMFDFFLPBOJ;
			if (dFOGOCNBECG5.AHBNKMMMGFI > 0f && dFOGOCNBECG5.FIEMGOLBHIO == 1)
			{
				if (Characters.fed < 0)
				{
					Characters.fed = dFOGOCNBECG5.EMDMDLNJFKP.fed;
				}
				if (Characters.fed > 0 && Characters.fed != dFOGOCNBECG5.EMDMDLNJFKP.fed)
				{
					Characters.fed = 0;
				}
			}
		}
		if (Characters.fed < 0)
		{
			Characters.fed = 0;
		}
		if (NAEEIFNFBBO.CBMHGKFFHJE > 0)
		{
			Characters.fed = Progress.fed;
		}
		FFCEGMEAIBP.FFABCMJINFF = FFCEGMEAIBP.LCCCCENGFOK;
		if (LIPNHOMGGHF.CHLJMEPFJOK > 0)
		{
			AdjustCamera(0.1f);
		}
		int num15 = 0;
		if (LIPNHOMGGHF.CHLJMEPFJOK == 3 && LIPNHOMGGHF.ANFMAHGLGJN > 10 && LIPNHOMGGHF.PIEMLEPEDFN == 0 && (Input.GetMouseButton(2) || Mathf.Abs(addRequest) >= 45))
		{
			num15 = 1;
		}
		if (num15 > 0)
		{
			CHLPMKEGJBJ.DNNPEAOCDOG(CHLPMKEGJBJ.IKONDJPBOGP[5]);
			FFCEGMEAIBP.JAJNDBDHNGH = castFoc;
			FFCEGMEAIBP.DCFJDGFOKAO = new int[Characters.no_chars + 1];
			for (int k = 1; k <= Characters.no_chars; k++)
			{
				int num16 = FFCEGMEAIBP.CADGOLBBAEC(k);
				if (num16 > 0)
				{
					FFCEGMEAIBP.DCFJDGFOKAO[k] = num16;
					Characters.foc = k;
					Characters.fed = Characters.c[k].fed;
				}
			}
			LIPNHOMGGHF.BCKLOCJPIMD = 12;
			LIPNHOMGGHF.PMIIOCMHEAE(11);
			if (FFCEGMEAIBP.JAJNDBDHNGH > 0 && FFCEGMEAIBP.NMMABDGIJNC[FFCEGMEAIBP.JAJNDBDHNGH] > 0)
			{
				Characters.foc = FFCEGMEAIBP.NMMABDGIJNC[FFCEGMEAIBP.JAJNDBDHNGH];
				Characters.fed = Characters.c[Characters.foc].fed;
			}
			if (NAEEIFNFBBO.CBMHGKFFHJE > 0)
			{
				Characters.fed = Progress.fed;
			}
		}
		if (LIPNHOMGGHF.CHLJMEPFJOK == 0 && LIPNHOMGGHF.PIEMLEPEDFN <= -5)
		{
			if (NAEEIFNFBBO.CBMHGKFFHJE > 0)
			{
				LIPNHOMGGHF.PMIIOCMHEAE(12);
			}
			else
			{
				LIPNHOMGGHF.PMIIOCMHEAE(1);
			}
		}
		if (LIPNHOMGGHF.CHLJMEPFJOK == 3 && LIPNHOMGGHF.PIEMLEPEDFN >= 1)
		{
			LIPNHOMGGHF.BCKLOCJPIMD = 2;
			LIPNHOMGGHF.PMIIOCMHEAE(11);
			if (FFCEGMEAIBP.NMMABDGIJNC[FFCEGMEAIBP.JAJNDBDHNGH] > 0)
			{
				Characters.foc = FFCEGMEAIBP.NMMABDGIJNC[FFCEGMEAIBP.JAJNDBDHNGH];
				Characters.fed = Characters.c[Characters.foc].fed;
			}
		}
		if (LIPNHOMGGHF.CHLJMEPFJOK != 5 || LIPNHOMGGHF.PIEMLEPEDFN < 15)
		{
			return;
		}
		if (FFCEGMEAIBP.OLJFOJOLLOM > 0 && (FFCEGMEAIBP.HDOIPEAMDHL[1] == 0 || FFCEGMEAIBP.HDOIPEAMDHL[2] == 0))
		{
			FFCEGMEAIBP.OLJFOJOLLOM = 0;
			Debug.Log((object)"Cancelling empty teams!");
		}
		for (cyc = 0; cyc <= FFCEGMEAIBP.EHIDHAPMAKG; cyc++)
		{
			FFCEGMEAIBP.COIGEGPKLCP[cyc] = -1;
		}
		for (cyc = 0; cyc <= HKJOAJOKOIJ.NGCNKGDDKGF; cyc++)
		{
			if (HKJOAJOKOIJ.NAADDLFFIHG[cyc].FOAPDJMIFGP > 0 && HKJOAJOKOIJ.NAADDLFFIHG[cyc].AHBNKMMMGFI <= 0)
			{
				HKJOAJOKOIJ.NAADDLFFIHG[cyc].FOAPDJMIFGP = 0;
			}
			if (HKJOAJOKOIJ.NAADDLFFIHG[cyc].AHBNKMMMGFI > 0 && HKJOAJOKOIJ.NAADDLFFIHG[cyc].FOAPDJMIFGP > 0)
			{
				FFCEGMEAIBP.COIGEGPKLCP[HKJOAJOKOIJ.NAADDLFFIHG[cyc].FOAPDJMIFGP] = cyc;
				if (HKJOAJOKOIJ.EMLDNFEIKCK == 0)
				{
					HKJOAJOKOIJ.EMLDNFEIKCK = cyc;
				}
				Debug.Log((object)("Assigning controller " + cyc + " to cast member " + HKJOAJOKOIJ.NAADDLFFIHG[cyc].FOAPDJMIFGP));
			}
		}
		FFCEGMEAIBP.EBMPAEBEMNE = NAEEIFNFBBO.CBMHGKFFHJE;
		FFCEGMEAIBP.AEKLGCEFIHM = 0;
		if (FFCEGMEAIBP.EBMPAEBEMNE == 2)
		{
			if (Progress.show[Progress.date] != 4)
			{
				FFCEGMEAIBP.AEKLGCEFIHM = 1;
			}
			if (Progress.show[Progress.date] == 4)
			{
				FFCEGMEAIBP.NJPKCMBLMLG = 1007;
				NEGAFEHECNL.MLLALIOOPEP = 0;
				NEGAFEHECNL.HJDMCALMAOC = 0;
			}
			if (Progress.show[Progress.date] == 5 && FFCEGMEAIBP.CPAEBBDOGNN == 1 && FFCEGMEAIBP.NJPKCMBLMLG == 0)
			{
				FFCEGMEAIBP.NJPKCMBLMLG = 1008;
				NEGAFEHECNL.MLLALIOOPEP = 0;
				NEGAFEHECNL.HJDMCALMAOC = 0;
			}
			if (Progress.show[Progress.date] == 6 && FFCEGMEAIBP.CPAEBBDOGNN == 1 && FFCEGMEAIBP.NJPKCMBLMLG == 0)
			{
				FFCEGMEAIBP.NJPKCMBLMLG = 1009;
				NEGAFEHECNL.MLLALIOOPEP = 0;
				NEGAFEHECNL.HJDMCALMAOC = 0;
			}
			FFCEGMEAIBP.AJFCEPDFIDE();
			FFCEGMEAIBP.DNNJODCDOOE = FFCEGMEAIBP.ALHAKGBJIAA(FFCEGMEAIBP.JGLIPHAECEJ * 50f);
			Progress.attendance[Progress.date] += FFCEGMEAIBP.DNNJODCDOOE;
			World.KKJICBHPPEL();
		}
		FFCEGMEAIBP.OHBEGHIIHJB = 0;
		FFCEGMEAIBP.LOBDMDPMFLK = 1;
		LIPNHOMGGHF.PMIIOCMHEAE(50);
	}

	public void AdjustCamera(float APGBHKEPNMJ)
	{
		//IL_0192: Unknown result type (might be due to invalid IL or missing references)
		//IL_01a6: Unknown result type (might be due to invalid IL or missing references)
		//IL_01cd: Unknown result type (might be due to invalid IL or missing references)
		float num = 20f;
		if (LIPNHOMGGHF.CHLJMEPFJOK == 1 || World.ringShape <= 0)
		{
			num = 15f;
		}
		camTX = 0f;
		camTY = 32f;
		camTZ = -75f;
		if (World.ringShape <= 0)
		{
			camTY = 20f;
			camTZ = -50f;
		}
		if (World.location == 21 && World.crowdSize > 0.5f && camTY < 30f)
		{
			camTY = 25f;
			camTZ = -40f;
			num = 20f;
		}
		if (LIPNHOMGGHF.CHLJMEPFJOK == 1 && LIPNHOMGGHF.ODOAPLMOJPD == 1 && World.arenaShape > 0)
		{
			camTX = -25f;
		}
		if (LIPNHOMGGHF.CHLJMEPFJOK >= 3 && LIPNHOMGGHF.CHLJMEPFJOK <= 5 && (World.ringShape > 0 || World.arenaShape > 0))
		{
			camTZ = -50f;
		}
		if (LIPNHOMGGHF.CHLJMEPFJOK > 0)
		{
			camX = NAEEIFNFBBO.IFDOICDHAFC(camX, camTX, APGBHKEPNMJ, 0.1f);
			camY = NAEEIFNFBBO.IFDOICDHAFC(camY, camTY, APGBHKEPNMJ, 0.1f);
			camZ = NAEEIFNFBBO.IFDOICDHAFC(camZ, camTZ, APGBHKEPNMJ, 0.1f);
		}
		if (camZ < World.camSouth)
		{
			camZ = World.camSouth;
		}
		if (camY > World.ceiling)
		{
			camY = World.ceiling;
		}
		((Component)Camera.main).transform.position = new Vector3(camX, camY, camZ);
		float num2 = Mathf.LerpAngle(((Component)Camera.main).transform.eulerAngles.x, num, APGBHKEPNMJ);
		((Component)Camera.main).transform.eulerAngles = new Vector3(num2, 0f, 0f);
	}

	public int BrowseCast(BJMGCKGNCHO NLOOBNDGIKO)
	{
		float num = Screen.width / 2;
		int fOAPDJMIFGP = castFoc;
		if (LIPNHOMGGHF.CHLJMEPFJOK == 5)
		{
			fOAPDJMIFGP = NLOOBNDGIKO.FOAPDJMIFGP;
		}
		if (fOAPDJMIFGP > 0)
		{
			num = NJBJIIIACEP.OAAMGFLINOB[fOAPDJMIFGP].JIAEBDELEFH(1);
		}
		int num2 = fOAPDJMIFGP;
		float num3 = num;
		float num4 = 0f;
		num4 = 5f * NAEEIFNFBBO.IADPBBEPJKF;
		if (NLOOBNDGIKO.IMBKMMOCBBF < 0f)
		{
			num4 = -5f * NAEEIFNFBBO.IADPBBEPJKF;
		}
		while (num4 != 0f)
		{
			float num5 = num3;
			num3 += num4;
			if (num3 > (float)Screen.width)
			{
				num3 = 0f;
			}
			if (num3 < 0f)
			{
				num3 = Screen.width;
			}
			if (num4 > 0f && num5 < num && num3 >= num)
			{
				num4 = 0f;
				Debug.Log((object)"Cancelling search after full loop");
			}
			if (num4 < 0f && num5 > num && num3 <= num)
			{
				num4 = 0f;
				Debug.Log((object)"Cancelling search after full loop");
			}
			int num6 = ClosestToX(num3);
			if (num6 > 0 && num6 != fOAPDJMIFGP && num6 != num2 && AlreadyTaken(num6) == 0)
			{
				num2 = num6;
				num4 = 0f;
				Debug.Log((object)("Cancelling search because found newbie=" + num6));
			}
			if (num6 == 0)
			{
				num4 = 0f;
				Debug.Log((object)"Cancelling search because newbie=0");
			}
		}
		return num2;
	}

	public int ClosestToX(float MMBJPONJJGM)
	{
		int result = 0;
		float num = 99999f;
		for (int i = 1; i <= NJBJIIIACEP.NBBBLJDBLNM; i++)
		{
			DFOGOCNBECG dFOGOCNBECG = NJBJIIIACEP.OAAMGFLINOB[i];
			if (dFOGOCNBECG.AHBNKMMMGFI > 0f)
			{
				float num2 = Mathf.Abs(MMBJPONJJGM - dFOGOCNBECG.JIAEBDELEFH(1));
				if (num2 < num)
				{
					result = i;
					num = num2;
				}
			}
		}
		return result;
	}

	public int ClosestToClick(float MMBJPONJJGM, float EJOKLBHLEEJ)
	{
		int result = 0;
		float num = 99999f;
		for (int i = 1; i <= NJBJIIIACEP.NBBBLJDBLNM; i++)
		{
			DFOGOCNBECG dFOGOCNBECG = NJBJIIIACEP.OAAMGFLINOB[i];
			if (!(dFOGOCNBECG.AHBNKMMMGFI > 0f) || !(EJOKLBHLEEJ > dFOGOCNBECG.PEKBCFNOMML(14)) || !(EJOKLBHLEEJ < dFOGOCNBECG.PEKBCFNOMML(3)))
			{
				continue;
			}
			float num2 = Mathf.Min(dFOGOCNBECG.JIAEBDELEFH(9), dFOGOCNBECG.JIAEBDELEFH(12));
			float num3 = Mathf.Max(dFOGOCNBECG.JIAEBDELEFH(9), dFOGOCNBECG.JIAEBDELEFH(12));
			float num4 = 35f * NAEEIFNFBBO.IADPBBEPJKF;
			if (num2 > dFOGOCNBECG.JIAEBDELEFH(1) - num4)
			{
				num2 = dFOGOCNBECG.JIAEBDELEFH(1) - num4;
			}
			if (num3 < dFOGOCNBECG.JIAEBDELEFH(1) + num4)
			{
				num3 = dFOGOCNBECG.JIAEBDELEFH(1) + num4;
			}
			if (i == 1)
			{
				Debug.Log((object)("minX=" + num2 + " maxX=" + num3 + " from hipX=" + dFOGOCNBECG.JIAEBDELEFH(1)));
			}
			if (MMBJPONJJGM > num2 && MMBJPONJJGM < num3)
			{
				float num5 = NAEEIFNFBBO.FHPCDHIGILG(MMBJPONJJGM, EJOKLBHLEEJ, dFOGOCNBECG.JIAEBDELEFH(1), dFOGOCNBECG.PEKBCFNOMML(1));
				if (num5 < num && AlreadyTaken(i) == 0)
				{
					result = i;
					num = num5;
				}
			}
		}
		return result;
	}

	public int AlreadyTaken(int GKNIAFAOLJK)
	{
		int result = 0;
		if (NAEEIFNFBBO.CBMHGKFFHJE > 0)
		{
			if (LIPNHOMGGHF.CHLJMEPFJOK == 3 && Booked(GKNIAFAOLJK) > 0)
			{
				result = 1;
			}
			if (LIPNHOMGGHF.CHLJMEPFJOK >= 3 && NJBJIIIACEP.OAAMGFLINOB[GKNIAFAOLJK].EMDMDLNJFKP.fed != Progress.fed)
			{
				result = 1;
			}
		}
		if (LIPNHOMGGHF.CHLJMEPFJOK == 4)
		{
			if (HKJOAJOKOIJ.NAADDLFFIHG[HKJOAJOKOIJ.EMLDNFEIKCK].PBCGIACDENG() != 0 && NJBJIIIACEP.OAAMGFLINOB[GKNIAFAOLJK].GOOKPABIPBC == NEGAFEHECNL.MLLALIOOPEP)
			{
				result = 1;
			}
			if (NJBJIIIACEP.OAAMGFLINOB[GKNIAFAOLJK].FIEMGOLBHIO == 3 && NEGAFEHECNL.IONLCIFFFKC() > 0)
			{
				result = 1;
			}
		}
		if (LIPNHOMGGHF.CHLJMEPFJOK == 5)
		{
			for (int i = 0; i <= HKJOAJOKOIJ.NGCNKGDDKGF; i++)
			{
				if (HKJOAJOKOIJ.NAADDLFFIHG[i].AHBNKMMMGFI > 0 && HKJOAJOKOIJ.NAADDLFFIHG[i].FOAPDJMIFGP == GKNIAFAOLJK)
				{
					result = 1;
				}
			}
		}
		return result;
	}

	public int Playable(int GKNIAFAOLJK)
	{
		int result = 0;
		if (GKNIAFAOLJK > 0)
		{
			result = 1;
			if (NAEEIFNFBBO.CBMHGKFFHJE > 0 && NJBJIIIACEP.OAAMGFLINOB[GKNIAFAOLJK].EMDMDLNJFKP.fed != Progress.fed)
			{
				result = 0;
			}
		}
		return result;
	}

	public void AddRandom()
	{
		n = 0;
		for (v = 1; v <= NJBJIIIACEP.NBBBLJDBLNM; v++)
		{
			if (NJBJIIIACEP.OAAMGFLINOB[v].AHBNKMMMGFI <= 0f)
			{
				Debug.Log((object)("Overwriting slot " + v + " to add new"));
				n = v;
				break;
			}
		}
		if (n == 0 && FFCEGMEAIBP.EHIDHAPMAKG < NAEEIFNFBBO.ILLMCDIFFON && FFCEGMEAIBP.EHIDHAPMAKG < NJBJIIIACEP.BOLKAGBPGAG)
		{
			n = FFCEGMEAIBP.EHIDHAPMAKG + 1;
			Debug.Log((object)("Increasing cast to " + FFCEGMEAIBP.EHIDHAPMAKG + " to add new"));
		}
		if (n == 0)
		{
			Debug.Log((object)"No room for new participants!");
		}
		int num = 0;
		int num2 = 1;
		int num3 = 0;
		if (NAEEIFNFBBO.BNCCMMLOIML > 0 && FFCEGMEAIBP.MJNCOHDHJKB >= 2 && FFCEGMEAIBP.JPBHIEOKODO == 0 && FFCEGMEAIBP.GDKCEGBINCM <= 2 && FFCEGMEAIBP.DOLNEDHNKMM >= 0 && FFCEGMEAIBP.CBIPLGLDCAG != 1)
		{
			num2 = 3;
		}
		if (FFCEGMEAIBP.OLJFOJOLLOM > 0 && num2 == 1)
		{
			num3 = ((FFCEGMEAIBP.HDOIPEAMDHL[1] <= FFCEGMEAIBP.HDOIPEAMDHL[2]) ? 1 : 2);
			Debug.Log((object)("Adding new person to team " + num3 + " because " + FFCEGMEAIBP.HDOIPEAMDHL[1] + " vs " + FFCEGMEAIBP.HDOIPEAMDHL[2]));
		}
		int num4 = 0;
		int num5 = 0;
		if (n > 0)
		{
			do
			{
				num4 = 1;
				num5++;
				num = ((Characters.fed <= 0 || num5 >= 90) ? NAEEIFNFBBO.PMEEFNOLAGF(1, Characters.no_chars) : Characters.fedData[Characters.fed].LNODBEMGJCD());
				if (NJBJIIIACEP.NBBBLJDBLNM > 0)
				{
					int num6 = NAEEIFNFBBO.PMEEFNOLAGF(1, NJBJIIIACEP.NBBBLJDBLNM);
					if (NJBJIIIACEP.OAAMGFLINOB[num6].AHBNKMMMGFI > 0f && NJBJIIIACEP.OAAMGFLINOB[num6].FIEMGOLBHIO == 1 && (FFCEGMEAIBP.OLJFOJOLLOM == 0 || NJBJIIIACEP.OAAMGFLINOB[num6].LBCFAJGDKJP != num3))
					{
						num = NJBJIIIACEP.OAAMGFLINOB[num6].EMDMDLNJFKP.KJMGEOPAOKK(0);
					}
				}
				if (FFCEGMEAIBP.OLJFOJOLLOM > 0 && num3 >= 1 && num3 <= 2 && FFCEGMEAIBP.BKOPNNGLDNC[num3] > 0)
				{
					num = Characters.c[FFCEGMEAIBP.BKOPNNGLDNC[num3]].OOGMADLJNFA();
				}
				if (num2 == 3 && Characters.fed > 0)
				{
					int num7 = Characters.fedData[Characters.fed].GEEEKGNBGKD(3);
					if (num7 > 0 && NJBJIIIACEP.OCHONNCHPEK(num7) == 0)
					{
						num = num7;
					}
				}
				if ((num5 < 90 || NAEEIFNFBBO.CBMHGKFFHJE > 0) && Characters.fed > 0 && Characters.c[num].fed != Characters.fed)
				{
					num4 = 0;
				}
				if (NAEEIFNFBBO.CBMHGKFFHJE == 2)
				{
					if (Characters.c[num].absent != 0 || Characters.c[num].fed != Progress.fed)
					{
						num4 = 0;
					}
					if ((Characters.c[num].injury != 0 || Characters.c[num].health < 50f || Characters.c[num].role != 1) && NAEEIFNFBBO.PMEEFNOLAGF(0, 1) == 0)
					{
						num4 = 0;
					}
				}
				if (Progress.charUnlock[num] == 0)
				{
					num4 = 0;
				}
				if (NJBJIIIACEP.OCHONNCHPEK(num) > 0)
				{
					num4 = 0;
				}
				if (num5 > 100)
				{
					num = 0;
				}
			}
			while (num > 0 && num4 == 0);
			if (num == 0)
			{
				Debug.Log((object)"No more characters available!");
			}
		}
		if (n <= 0 || num <= 0 || num2 <= 0)
		{
			return;
		}
		CHLPMKEGJBJ.DNNPEAOCDOG(CHLPMKEGJBJ.DOIEFBGOCPA, 1f);
		CHLPMKEGJBJ.DNNPEAOCDOG(CHLPMKEGJBJ.JMBMELDCIDA[1], 1f, 0.75f);
		if (FFCEGMEAIBP.EHIDHAPMAKG < 1)
		{
			FFCEGMEAIBP.EHIDHAPMAKG = 1;
			Debug.Log((object)"Increasing castSize from 0 to 1");
		}
		if (n > FFCEGMEAIBP.EHIDHAPMAKG)
		{
			FFCEGMEAIBP.EHIDHAPMAKG = n;
			Debug.Log((object)("Increasing castSize to " + n));
		}
		FFCEGMEAIBP.NMMABDGIJNC[n] = num;
		FFCEGMEAIBP.DJCDPNPLICD[n] = num2;
		FFCEGMEAIBP.EKKIPMFPMEE[n] = num3;
		num5 = 0;
		do
		{
			FFCEGMEAIBP.AJMAFHIBCGJ[n] = (float)Random.Range(-20, 20) * World.ringSize;
			if (num3 == 1)
			{
				FFCEGMEAIBP.AJMAFHIBCGJ[n] = (float)Random.Range(-20, -5) * World.ringSize;
			}
			if (num3 == 2)
			{
				FFCEGMEAIBP.AJMAFHIBCGJ[n] = (float)Random.Range(5, 20) * World.ringSize;
			}
			FFCEGMEAIBP.MHHLHMDOFBP[n] = (float)Random.Range(-20, 20) * World.ringSize;
			num5++;
			num4 = 1;
			if (Mathf.Abs(FFCEGMEAIBP.AJMAFHIBCGJ[n]) < 5f && FFCEGMEAIBP.MHHLHMDOFBP[n] > 0f && NAEEIFNFBBO.BNCCMMLOIML > 0)
			{
				if (num2 != 3)
				{
					num4 = 0;
				}
			}
			else if (num2 == 3)
			{
				num4 = 0;
			}
			for (int i = 1; i <= NJBJIIIACEP.NBBBLJDBLNM; i++)
			{
				if (NJBJIIIACEP.OAAMGFLINOB[i].AHBNKMMMGFI > 0f && NAEEIFNFBBO.FHPCDHIGILG(FFCEGMEAIBP.AJMAFHIBCGJ[n], FFCEGMEAIBP.MHHLHMDOFBP[n], NJBJIIIACEP.OAAMGFLINOB[i].NJDGEELLAKG, NJBJIIIACEP.OAAMGFLINOB[i].BMFDFFLPBOJ) < 5f)
				{
					num4 = 0;
				}
			}
		}
		while (num5 < 100 && num4 == 0);
		Debug.Log((object)("Assigning character " + FFCEGMEAIBP.NMMABDGIJNC[n] + " to slot " + n));
		if (n <= NJBJIIIACEP.NBBBLJDBLNM)
		{
			NJBJIIIACEP.IIACAIINEKD(n, num, num2);
		}
		else
		{
			NJBJIIIACEP.DFLLBNMHHIH(num, num2);
		}
		if (HKJOAJOKOIJ.EOOBMIDCKIF == 0f)
		{
			castFoc = n;
		}
		else
		{
			castFoc = 0;
		}
	}

	public void RemoveCast(int GKNIAFAOLJK)
	{
		Debug.Log((object)("Attempting to remove P" + GKNIAFAOLJK));
		if (GKNIAFAOLJK == 0)
		{
			for (int i = 1; i <= NJBJIIIACEP.NBBBLJDBLNM; i++)
			{
				if (NJBJIIIACEP.OAAMGFLINOB[i].AHBNKMMMGFI > 0f)
				{
					GKNIAFAOLJK = i;
				}
			}
		}
		if (GKNIAFAOLJK <= 0)
		{
			return;
		}
		Debug.Log((object)("Deactivating P" + GKNIAFAOLJK));
		CHLPMKEGJBJ.DNNPEAOCDOG(CHLPMKEGJBJ.AKLKPBJBEBK, 1f);
		DFOGOCNBECG dFOGOCNBECG = NJBJIIIACEP.OAAMGFLINOB[GKNIAFAOLJK];
		dFOGOCNBECG.AHBNKMMMGFI = -1f;
		dFOGOCNBECG.PCNHIIPBNEK[0].SetActive(false);
		if ((Object)(object)dFOGOCNBECG.IFOCOECLBAF != (Object)null)
		{
			dFOGOCNBECG.IFOCOECLBAF.SetActive(false);
		}
		FFCEGMEAIBP.NMMABDGIJNC[GKNIAFAOLJK] = -GKNIAFAOLJK;
		if (castFoc == GKNIAFAOLJK)
		{
			castFoc = 0;
		}
		if (moveFoc == GKNIAFAOLJK)
		{
			moveFoc = 0;
		}
		for (int j = 0; j <= HKJOAJOKOIJ.NGCNKGDDKGF; j++)
		{
			if (HKJOAJOKOIJ.NAADDLFFIHG[j].AHBNKMMMGFI > 0 && HKJOAJOKOIJ.NAADDLFFIHG[j].FOAPDJMIFGP == GKNIAFAOLJK)
			{
				HKJOAJOKOIJ.NAADDLFFIHG[j].FOAPDJMIFGP = 0;
			}
		}
	}

	public string DescribeLayout(int LGPEMCGEEPN)
	{
		string result = "Random";
		if (LGPEMCGEEPN < 0)
		{
			result = "Outside Ring";
		}
		if (LGPEMCGEEPN > 0)
		{
			result = "Inside Ring";
		}
		return result;
	}

	public int Booked(int DPBNNCANKKL)
	{
		int num = 0;
		if (NAEEIFNFBBO.CBMHGKFFHJE == 2)
		{
			if (DPBNNCANKKL > 0)
			{
				if (FFCEGMEAIBP.IOBFNECDOIH.segment[FFCEGMEAIBP.CPAEBBDOGNN].leftChar == NJBJIIIACEP.OAAMGFLINOB[DPBNNCANKKL].GOOKPABIPBC)
				{
					num = 1;
				}
				if (FFCEGMEAIBP.IOBFNECDOIH.segment[FFCEGMEAIBP.CPAEBBDOGNN].rightChar == NJBJIIIACEP.OAAMGFLINOB[DPBNNCANKKL].GOOKPABIPBC)
				{
					num = 1;
				}
				if (NJBJIIIACEP.OAAMGFLINOB[DPBNNCANKKL].EMDMDLNJFKP.fed != Progress.fed)
				{
					num = 1;
				}
			}
			else
			{
				if (FFCEGMEAIBP.IOBFNECDOIH.segment[FFCEGMEAIBP.CPAEBBDOGNN].leftChar > 0)
				{
					num++;
				}
				if (FFCEGMEAIBP.IOBFNECDOIH.segment[FFCEGMEAIBP.CPAEBBDOGNN].rightChar > 0)
				{
					num++;
				}
			}
		}
		return num;
	}
}

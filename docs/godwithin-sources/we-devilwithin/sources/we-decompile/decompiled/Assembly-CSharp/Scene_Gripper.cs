using UnityEngine;

public class Scene_Gripper : MonoBehaviour
{
	public int holdLimb = 13;

	public float offsetX;

	public float offsetY;

	public float offsetZ;

	public float orientX;

	public float orientY;

	public float orientZ;

	private void Start()
	{
		//IL_0072: Unknown result type (might be due to invalid IL or missing references)
		//IL_0094: Unknown result type (might be due to invalid IL or missing references)
		//IL_00b6: Unknown result type (might be due to invalid IL or missing references)
		//IL_00d8: Unknown result type (might be due to invalid IL or missing references)
		LIPNHOMGGHF.NMGIGLPKPCM(-2);
		if (NAEEIFNFBBO.GLOMEBMODKM == 0)
		{
			NAEEIFNFBBO.HPBKLENFKBN();
		}
		JFLEBEBCGFA.LLODPDKEEJG = 0;
		JFLEBEBCGFA.HLLBCKILNNG = new GDFKEAMIOAG[JFLEBEBCGFA.LLODPDKEEJG + 1];
		JFLEBEBCGFA.HLLBCKILNNG[0] = new GDFKEAMIOAG();
		JFLEBEBCGFA.DFLLBNMHHIH(JFLEBEBCGFA.JECOJHEMKFP);
		JFLEBEBCGFA.DFLLBNMHHIH(JFLEBEBCGFA.JECOJHEMKFP);
		JFLEBEBCGFA.DFLLBNMHHIH(JFLEBEBCGFA.JECOJHEMKFP);
		JFLEBEBCGFA.HLLBCKILNNG[1].PCNHIIPBNEK.transform.localPosition = JFLEBEBCGFA.HLLBCKILNNG[1].IPEFDKPLIAA;
		JFLEBEBCGFA.HLLBCKILNNG[1].PCNHIIPBNEK.transform.localEulerAngles = JFLEBEBCGFA.HLLBCKILNNG[1].AGNNECLKOCH;
		JFLEBEBCGFA.HLLBCKILNNG[2].PCNHIIPBNEK.transform.localPosition = JFLEBEBCGFA.HLLBCKILNNG[2].JFNOICCHGMO;
		JFLEBEBCGFA.HLLBCKILNNG[2].PCNHIIPBNEK.transform.localEulerAngles = JFLEBEBCGFA.HLLBCKILNNG[2].IONAHCBOOIJ;
		NJBJIIIACEP.PIMGMPBCODM(1);
		DFOGOCNBECG obj = NJBJIIIACEP.OAAMGFLINOB[1];
		obj.ICGNAJFLAHL(1, 1, 1);
		obj.NLDPMDNKGIC = 0;
		obj.NJDGEELLAKG = 0f;
		obj.BMFDFFLPBOJ = 0f;
		obj.EKOHAKPAOGN = 0f;
		obj.FNNBCDPJBIO = 0f;
		BLNKDHIGFAN.ICGNAJFLAHL();
	}

	private void Update()
	{
		HKJOAJOKOIJ.NCOEPCFFBJA();
		for (int i = 1; i <= NJBJIIIACEP.NBBBLJDBLNM; i++)
		{
			NJBJIIIACEP.OAAMGFLINOB[i].NNNNEHCGICG();
			NJBJIIIACEP.OAAMGFLINOB[i].BBICLKGGIGB();
		}
		BLNKDHIGFAN.DIJBHIAAIOF();
		if (Input.GetKeyDown((KeyCode)27))
		{
			CHLPMKEGJBJ.DNNPEAOCDOG(CHLPMKEGJBJ.ONLPNAANOAH);
			LIPNHOMGGHF.PMIIOCMHEAE(1);
		}
	}

	public void LateUpdate()
	{
		//IL_002f: Unknown result type (might be due to invalid IL or missing references)
		//IL_0049: Unknown result type (might be due to invalid IL or missing references)
		//IL_0075: Unknown result type (might be due to invalid IL or missing references)
		//IL_008f: Unknown result type (might be due to invalid IL or missing references)
		//IL_00b9: Unknown result type (might be due to invalid IL or missing references)
		//IL_00d3: Unknown result type (might be due to invalid IL or missing references)
		DFOGOCNBECG obj = NJBJIIIACEP.OAAMGFLINOB[1];
		obj.GBAGKMOOPFA();
		GameObject val = obj.PCNHIIPBNEK[10];
		GDFKEAMIOAG obj2 = JFLEBEBCGFA.HLLBCKILNNG[1];
		obj2.BHKGKKLDDBC.transform.position = val.transform.position;
		obj2.BHKGKKLDDBC.transform.eulerAngles = val.transform.eulerAngles;
		val = obj.PCNHIIPBNEK[13];
		GDFKEAMIOAG obj3 = JFLEBEBCGFA.HLLBCKILNNG[2];
		obj3.BHKGKKLDDBC.transform.position = val.transform.position;
		obj3.BHKGKKLDDBC.transform.eulerAngles = val.transform.eulerAngles;
		val = obj.PCNHIIPBNEK[2];
		GDFKEAMIOAG obj4 = JFLEBEBCGFA.HLLBCKILNNG[3];
		obj4.BHKGKKLDDBC.transform.position = val.transform.position;
		obj4.BHKGKKLDDBC.transform.eulerAngles = val.transform.eulerAngles;
	}
}

using System;
using UnityEngine;

[Serializable]
public class Stock
{
	public int id;

	public int type;

	public float colourR = 1f;

	public float colourG = 1f;

	public float colourB = 1f;

	public float scale = 1f;

	public int location;

	public float x;

	public float y;

	public float z;

	public float angle;

	public int origin;

	public float originX;

	public float originY;

	public float originZ;

	public float originAngle;

	public int holder;

	public int wear;

	public int owner;

	public int familiar;

	public int stacked;

	public float health;

	public int content;

	public int fireTim;

	public void APKKFDFPKCK(int CHMHJJNEMKB = 0, int MCDKJCCBGMC = 0, float DPBNKMPJJOJ = 0f, float KLNFFHLCNKF = 0f, float JKKMMEBBDDH = -1f)
	{
		//IL_00df: Unknown result type (might be due to invalid IL or missing references)
		//IL_00e4: Unknown result type (might be due to invalid IL or missing references)
		//IL_00e6: Unknown result type (might be due to invalid IL or missing references)
		//IL_00f2: Unknown result type (might be due to invalid IL or missing references)
		//IL_00fe: Unknown result type (might be due to invalid IL or missing references)
		//IL_0177: Unknown result type (might be due to invalid IL or missing references)
		//IL_017c: Unknown result type (might be due to invalid IL or missing references)
		//IL_017e: Unknown result type (might be due to invalid IL or missing references)
		//IL_018a: Unknown result type (might be due to invalid IL or missing references)
		type = CHMHJJNEMKB;
		if (type == 0)
		{
			type = JFLEBEBCGFA.AGPMGEKLILB();
			if ((type == 41 || type == 42) && NAEEIFNFBBO.PMEEFNOLAGF(0, 1) > 0)
			{
				type = JFLEBEBCGFA.AGPMGEKLILB();
			}
			if (((type >= 23 && type <= 25) || (type >= 44 && type <= 49) || (type >= 87 && type <= 94)) && NAEEIFNFBBO.PMEEFNOLAGF(0, 4) > 0)
			{
				type = NAEEIFNFBBO.PMEEFNOLAGF(1, 43);
			}
			if (type == 102)
			{
				type = 40;
			}
		}
		scale = 1f;
		if (type == 65)
		{
			scale = Random.Range(1f, 1.5f);
		}
		Color val = JFLEBEBCGFA.EGJMHPEKPBO(type);
		colourR = val.r;
		colourG = val.g;
		colourB = val.b;
		location = MCDKJCCBGMC;
		if (location == 0)
		{
			location = World.FMPMHDDNGNK();
			if (location == 13 && NAEEIFNFBBO.PMEEFNOLAGF(0, 1) > 0)
			{
				location = World.FMPMHDDNGNK();
			}
		}
		x = DPBNKMPJJOJ;
		z = KLNFFHLCNKF;
		y = 0f;
		if (DPBNKMPJJOJ == 0f && KLNFFHLCNKF == 0f)
		{
			Vector3 val2 = World.DIHKHJLKFNC(location, 2);
			x = val2.x;
			z = val2.z;
		}
		if (JKKMMEBBDDH == -1f)
		{
			JKKMMEBBDDH = NAEEIFNFBBO.PMEEFNOLAGF(1, 360);
		}
		angle = JKKMMEBBDDH;
		origin = location;
		originX = x;
		originY = y;
		originZ = z;
		originAngle = angle;
		stacked = 0;
		holder = 0;
		wear = 0;
		owner = 0;
		familiar = 0;
		health = 100f;
		content = 0;
		fireTim = 0;
	}

	public void DINAKNAEJGB()
	{
		//IL_0245: Unknown result type (might be due to invalid IL or missing references)
		//IL_024a: Unknown result type (might be due to invalid IL or missing references)
		//IL_024d: Unknown result type (might be due to invalid IL or missing references)
		//IL_025a: Unknown result type (might be due to invalid IL or missing references)
		//IL_0267: Unknown result type (might be due to invalid IL or missing references)
		if (origin == 0 || holder == Characters.star || id == Characters.c[Characters.star].platform)
		{
			return;
		}
		int num = 0;
		if (location == Characters.c[Characters.star].location && location != origin)
		{
			num = 1;
		}
		if (num != 0)
		{
			return;
		}
		if (location != origin)
		{
			for (int i = 1; i <= Characters.no_chars; i++)
			{
				if (Characters.c[i].platform == id)
				{
					Characters.c[i].platform = 0;
				}
			}
		}
		location = origin;
		stacked = 0;
		if (originX != 0f || originZ != 0f)
		{
			x = originX;
			z = originZ;
			angle = originAngle;
		}
		if (health <= 0f)
		{
			health = 100f;
		}
		fireTim = 0;
		if (HAPFAOIMGOL.GCGECNOGEJP(type) <= 0 || NAEEIFNFBBO.PMEEFNOLAGF(0, 1) != 0)
		{
			return;
		}
		int num2 = World.FMPMHDDNGNK();
		if (HAPFAOIMGOL.GCGECNOGEJP(type) == 4 && World.EAEBFCBBMCN(num2) < 2)
		{
			if (NAEEIFNFBBO.PMEEFNOLAGF(0, 1) == 0)
			{
				do
				{
					num2 = World.FMPMHDDNGNK();
				}
				while (World.EAEBFCBBMCN(num2) < 2);
			}
			if (NAEEIFNFBBO.PMEEFNOLAGF(0, 5) == 0)
			{
				num2 = 22;
			}
		}
		int num3 = HAPFAOIMGOL.NBHIGELKAPL(num2);
		Debug.Log((object)("Counting " + num3 + " wheels in proposed location=" + num2));
		if (num3 < 16 && num2 != 63)
		{
			if (World.EAEBFCBBMCN(num2) > 0 && HAPFAOIMGOL.GCGECNOGEJP(type) == 2)
			{
				location = num2;
			}
			if (World.EAEBFCBBMCN(num2) >= 2 && HAPFAOIMGOL.GCGECNOGEJP(type) == 4)
			{
				location = num2;
			}
		}
		Debug.Log((object)("Parking vehicle " + id + " of type=" + type + " in location=" + location));
		Vector3 val = HAPFAOIMGOL.OEHJMCFNEHJ(location, type);
		x = val.x;
		z = val.z;
		angle = val.y;
	}

	public void EGGPOIPPDPM(int CHMHJJNEMKB = 0, int MCDKJCCBGMC = 0, float DPBNKMPJJOJ = 0f, float KLNFFHLCNKF = 0f, float JKKMMEBBDDH = -1f, float JCPCBMOMLBD = 1f)
	{
		//IL_0028: Unknown result type (might be due to invalid IL or missing references)
		//IL_002d: Unknown result type (might be due to invalid IL or missing references)
		//IL_002f: Unknown result type (might be due to invalid IL or missing references)
		//IL_003b: Unknown result type (might be due to invalid IL or missing references)
		//IL_0047: Unknown result type (might be due to invalid IL or missing references)
		//IL_00e1: Unknown result type (might be due to invalid IL or missing references)
		//IL_00e6: Unknown result type (might be due to invalid IL or missing references)
		//IL_00e8: Unknown result type (might be due to invalid IL or missing references)
		//IL_00f4: Unknown result type (might be due to invalid IL or missing references)
		//IL_00b2: Unknown result type (might be due to invalid IL or missing references)
		//IL_00b7: Unknown result type (might be due to invalid IL or missing references)
		//IL_00b9: Unknown result type (might be due to invalid IL or missing references)
		//IL_00c5: Unknown result type (might be due to invalid IL or missing references)
		//IL_00d0: Unknown result type (might be due to invalid IL or missing references)
		type = CHMHJJNEMKB;
		if (type == 0)
		{
			type = HAPFAOIMGOL.AGPMGEKLILB();
		}
		scale = JCPCBMOMLBD;
		Color val = HAPFAOIMGOL.EGJMHPEKPBO(type);
		colourR = val.r;
		colourG = val.g;
		colourB = val.b;
		location = MCDKJCCBGMC;
		if (location == 0)
		{
			location = World.FMPMHDDNGNK();
		}
		x = DPBNKMPJJOJ;
		z = KLNFFHLCNKF;
		y = 0f;
		if (DPBNKMPJJOJ == 0f && KLNFFHLCNKF == 0f)
		{
			if (HAPFAOIMGOL.GCGECNOGEJP(type) > 0)
			{
				Vector3 val2 = HAPFAOIMGOL.OEHJMCFNEHJ(location, type);
				x = val2.x;
				z = val2.z;
				JKKMMEBBDDH = val2.y;
			}
			else
			{
				Vector3 val3 = World.DIHKHJLKFNC(location, 1);
				x = val3.x;
				z = val3.z;
			}
		}
		if (JKKMMEBBDDH == -1f)
		{
			JKKMMEBBDDH = NAEEIFNFBBO.PMEEFNOLAGF(1, 360);
		}
		angle = JKKMMEBBDDH;
		origin = location;
		originX = x;
		originY = y;
		originZ = z;
		originAngle = angle;
		stacked = 0;
		holder = 0;
		wear = 0;
		owner = 0;
		familiar = 0;
		health = 100f;
		content = 0;
		if ((type >= 8 && type <= 10) || type == 16 || type == 17)
		{
			content = JFLEBEBCGFA.AGPMGEKLILB();
		}
		if (type == 24)
		{
			content = NAEEIFNFBBO.PMEEFNOLAGF(44, 49);
		}
		fireTim = 0;
	}

	public void EPHLNIOFDNI(GDFKEAMIOAG IJPJAKELHHI)
	{
		type = IJPJAKELHHI.BPJFLJPKKJK;
		scale = IJPJAKELHHI.JNLAJNFCDHA;
		health = 100f - IJPJAKELHHI.KKKBHNKBGIA;
		if (IJPJAKELHHI.AHBNKMMMGFI >= 0)
		{
			location = World.location;
		}
		else
		{
			location = 0;
			if (IJPJAKELHHI.BGPEKDFJGII == 0)
			{
				health = 0f;
				if (origin == 0)
				{
					type = 0;
				}
			}
		}
		x = IJPJAKELHHI.NJDGEELLAKG;
		y = IJPJAKELHHI.FNNBCDPJBIO;
		z = IJPJAKELHHI.BMFDFFLPBOJ;
		angle = IJPJAKELHHI.AAPMLHAGBGF;
		stacked = IJPJAKELHHI.PJBDPHENJAD;
		if (IJPJAKELHHI.PJBDPHENJAD > 0)
		{
			stacked = HAPFAOIMGOL.OMOGPIJGMKO[IJPJAKELHHI.PJBDPHENJAD].LDMGKMEGLIN;
		}
		holder = 0;
		wear = 0;
		content = 0;
		if (IJPJAKELHHI.LPGGDECCCKL > 0)
		{
			content = JFLEBEBCGFA.HLLBCKILNNG[IJPJAKELHHI.LPGGDECCCKL].LDMGKMEGLIN;
		}
		if (IJPJAKELHHI.BGPEKDFJGII > 0 && IJPJAKELHHI.NONJIHAJAKC != "Pay Phone")
		{
			DFOGOCNBECG dFOGOCNBECG = NJBJIIIACEP.OAAMGFLINOB[IJPJAKELHHI.BGPEKDFJGII];
			holder = dFOGOCNBECG.GOOKPABIPBC;
			wear = IJPJAKELHHI.KDFCBHGKOKE;
			if (IJPJAKELHHI.AHBNKMMMGFI > 0 && dFOGOCNBECG.JIFMEHIKLDI[0] == IJPJAKELHHI.PLFGKLGCOMD)
			{
				wear = 13;
			}
			if (IJPJAKELHHI.AHBNKMMMGFI > 0 && dFOGOCNBECG.JIFMEHIKLDI[1] == IJPJAKELHHI.PLFGKLGCOMD)
			{
				wear = 10;
			}
			Debug.Log((object)("Weapon " + IJPJAKELHHI.PLFGKLGCOMD + " (" + IJPJAKELHHI.CMECDGMCMLC + ") preserved as being held by " + dFOGOCNBECG.EMDMDLNJFKP.name + " with wear=" + wear));
		}
		fireTim = IJPJAKELHHI.HBCKJOKMGFN;
	}

	public void ANDONAAHMGH(GGKBLABCJFN OMPPPILGNBL)
	{
		type = OMPPPILGNBL.BPJFLJPKKJK;
		scale = OMPPPILGNBL.JNLAJNFCDHA;
		if (OMPPPILGNBL.LOBDMDPMFLK != 0)
		{
			location = World.location;
		}
		else
		{
			location = 0;
		}
		x = OMPPPILGNBL.NJDGEELLAKG;
		y = OMPPPILGNBL.FNNBCDPJBIO;
		z = OMPPPILGNBL.BMFDFFLPBOJ;
		angle = OMPPPILGNBL.AAPMLHAGBGF;
		for (int i = 1; i <= HAPFAOIMGOL.HOEGNFNHMOA; i++)
		{
			if (i != OMPPPILGNBL.PLFGKLGCOMD && OMPPPILGNBL.PJBDPHENJAD == 0 && OMPPPILGNBL.EKOHAKPAOGN == HAPFAOIMGOL.OMOGPIJGMKO[i].FNNBCDPJBIO + HAPFAOIMGOL.OMOGPIJGMKO[i].NALEIJHPOHN && HAPFAOIMGOL.OMOGPIJGMKO[i].GBLDMIAPNEP(OMPPPILGNBL.NJDGEELLAKG, HAPFAOIMGOL.OMOGPIJGMKO[i].FNNBCDPJBIO, OMPPPILGNBL.BMFDFFLPBOJ) > 0)
			{
				OMPPPILGNBL.PJBDPHENJAD = i;
			}
		}
		if (OMPPPILGNBL.PJBDPHENJAD > 0)
		{
			stacked = HAPFAOIMGOL.OMOGPIJGMKO[OMPPPILGNBL.PJBDPHENJAD].LDMGKMEGLIN;
		}
		else
		{
			stacked = 0;
		}
		if (OMPPPILGNBL.GOCLLOCALEO > 0)
		{
			holder = NJBJIIIACEP.OAAMGFLINOB[OMPPPILGNBL.GOCLLOCALEO].GOOKPABIPBC;
		}
		else
		{
			holder = 0;
		}
		health = OMPPPILGNBL.HLGALFAGDGC / OMPPPILGNBL.IIEOCOEAAKK * 100f;
		if (OMPPPILGNBL.LOBDMDPMFLK < 0)
		{
			health = OMPPPILGNBL.LOBDMDPMFLK;
		}
		content = OMPPPILGNBL.LPGGDECCCKL;
		fireTim = OMPPPILGNBL.HBCKJOKMGFN;
	}

	public void EKDAJCBKOPC()
	{
		//IL_00c6: Unknown result type (might be due to invalid IL or missing references)
		//IL_00cb: Unknown result type (might be due to invalid IL or missing references)
		//IL_00d9: Unknown result type (might be due to invalid IL or missing references)
		//IL_00df: Unknown result type (might be due to invalid IL or missing references)
		//IL_0169: Unknown result type (might be due to invalid IL or missing references)
		//IL_016e: Unknown result type (might be due to invalid IL or missing references)
		//IL_0170: Unknown result type (might be due to invalid IL or missing references)
		//IL_017c: Unknown result type (might be due to invalid IL or missing references)
		if (holder == 0)
		{
			if (origin == 0 && NAEEIFNFBBO.PMEEFNOLAGF(0, 1) == 0)
			{
				Debug.Log((object)(id + ". Removing debris of type " + type + " at location=" + location));
				location = 0;
				type = 0;
				health = 0f;
			}
			if (type > 0 && health <= 0f && origin > 0 && NAEEIFNFBBO.PMEEFNOLAGF(0, 1) == 0)
			{
				if (World.HGDGBEPEKEB(origin) > 0)
				{
					Vector3 val = World.KDBMGNBHPGP(type, origin);
					APKKFDFPKCK(type, origin, val.x, val.z);
				}
				if (location == 0)
				{
					APKKFDFPKCK(type);
				}
			}
			if (type > 0 && location > 0 && origin > 0 && location != origin && owner != Characters.star && NAEEIFNFBBO.PMEEFNOLAGF(0, 1) == 0)
			{
				location = origin;
				Vector3 val2 = World.DIHKHJLKFNC(location, 2);
				originX = val2.x;
				originZ = val2.z;
				x = originX;
				z = originZ;
			}
			if (type != 0)
			{
				health = Mathf.MoveTowards(health, 100f, 25f);
			}
		}
		fireTim = 0;
	}

	public int GGJOBPHDNFA(int MIHOPOFMDBL = 0)
	{
		int result = 0;
		for (int i = 1; i <= Characters.no_chars; i++)
		{
			if (Characters.c[i].platform == id && (Characters.c[i].seat == MIHOPOFMDBL || MIHOPOFMDBL == 0))
			{
				result = i;
			}
		}
		return result;
	}
}

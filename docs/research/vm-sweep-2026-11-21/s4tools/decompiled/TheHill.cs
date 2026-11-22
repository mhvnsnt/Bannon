using System;
using System.Collections.Generic;
using System.Runtime.CompilerServices;
using System.Runtime.InteropServices;
using Cpp2IlInjected;
using Femur;
using GB.Game;
using TMPro;
using UnityEngine;
using UnityEngine.Networking;

[Cpp2IlInjected.Token(Token = "0x2000145")]
public class TheHill : NetworkBehaviour, IKillTriggered
{
	[Cpp2IlInjected.Token(Token = "0x2000146")]
	public delegate void HillTickHandler(TheHill hill, Actor hillOwner);

	[Cpp2IlInjected.FieldOffset(Offset = "0x30")]
	[Cpp2IlInjected.Token(Token = "0x400052D")]
	public TextMeshPro countText;

	[Cpp2IlInjected.FieldOffset(Offset = "0x38")]
	[Cpp2IlInjected.Token(Token = "0x400052E")]
	public Action<TheHill> OnKilled;

	[Cpp2IlInjected.FieldOffset(Offset = "0x40")]
	[Cpp2IlInjected.Token(Token = "0x400052F")]
	private Dictionary<Actor, int> playersInTheHill;

	[Cpp2IlInjected.FieldOffset(Offset = "0x48")]
	[Cpp2IlInjected.Token(Token = "0x4000530")]
	private float tickTimer;

	[Cpp2IlInjected.FieldOffset(Offset = "0x4C")]
	[Cpp2IlInjected.Token(Token = "0x4000531")]
	private bool _captureable;

	[Cpp2IlInjected.FieldOffset(Offset = "0x50")]
	[Cpp2IlInjected.Token(Token = "0x4000532")]
	private Actor currentOwner;

	[Cpp2IlInjected.FieldOffset(Offset = "0x58")]
	[Cpp2IlInjected.Token(Token = "0x4000533")]
	private Material targetMaterial;

	[Cpp2IlInjected.FieldOffset(Offset = "0x60")]
	[Cpp2IlInjected.Token(Token = "0x4000534")]
	[SyncVar]
	private Color targetColor;

	[Cpp2IlInjected.FieldOffset(Offset = "0x70")]
	[Cpp2IlInjected.Token(Token = "0x4000535")]
	[SyncVar]
	private int hillCount;

	[Cpp2IlInjected.Token(Token = "0x170000A2")]
	public bool Captureable
	{
		[Cpp2IlInjected.Token(Token = "0x60006C4")]
		[Cpp2IlInjected.Address(RVA = "0x59F710", Offset = "0x59E710", VA = "0x18059F710")]
		get
		{
			return default(bool);
		}
		[Cpp2IlInjected.Token(Token = "0x60006C5")]
		[Cpp2IlInjected.Address(RVA = "0x6B47D0", Offset = "0x6B37D0", VA = "0x1806B47D0")]
		set
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x170000A3")]
	public Color NetworktargetColor
	{
		[Cpp2IlInjected.Token(Token = "0x60006D0")]
		[Cpp2IlInjected.Address(RVA = "0x6B5A80", Offset = "0x6B4A80", VA = "0x1806B5A80")]
		get
		{
			return default(Color);
		}
		[Cpp2IlInjected.Token(Token = "0x60006D1")]
		[Cpp2IlInjected.Address(RVA = "0x6B5A90", Offset = "0x6B4A90", VA = "0x1806B5A90")]
		[param: In]
		set
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x170000A4")]
	public int NetworkhillCount
	{
		[Cpp2IlInjected.Token(Token = "0x60006D2")]
		[Cpp2IlInjected.Address(RVA = "0x59C480", Offset = "0x59B480", VA = "0x18059C480")]
		get
		{
			return default(int);
		}
		[Cpp2IlInjected.Token(Token = "0x60006D3")]
		[Cpp2IlInjected.Address(RVA = "0x6B5310", Offset = "0x6B4310", VA = "0x1806B5310")]
		[param: In]
		set
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x14000011")]
	public static event HillTickHandler OnHillTick
	{
		[Cpp2IlInjected.Token(Token = "0x60006C1")]
		[Cpp2IlInjected.Address(RVA = "0x6B4630", Offset = "0x6B3630", VA = "0x1806B4630")]
		[CompilerGenerated]
		add
		{
		}
		[Cpp2IlInjected.Token(Token = "0x60006C2")]
		[Cpp2IlInjected.Address(RVA = "0x6B46E0", Offset = "0x6B36E0", VA = "0x1806B46E0")]
		[CompilerGenerated]
		remove
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x60006C3")]
	[Cpp2IlInjected.Address(RVA = "0x6B4790", Offset = "0x6B3790", VA = "0x1806B4790")]
	[RuntimeInitializeOnLoadMethod(RuntimeInitializeLoadType.SubsystemRegistration)]
	private static void ResetStatics()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60006C6")]
	[Cpp2IlInjected.Address(RVA = "0x6B47E0", Offset = "0x6B37E0", VA = "0x1806B47E0")]
	private void Awake()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60006C7")]
	[Cpp2IlInjected.Address(RVA = "0x6B48D0", Offset = "0x6B38D0", VA = "0x1806B48D0")]
	public void OnTriggerEnter(Collider col)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60006C8")]
	[Cpp2IlInjected.Address(RVA = "0x6B4BF0", Offset = "0x6B3BF0", VA = "0x1806B4BF0")]
	public void OnTriggerExit(Collider col)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60006C9")]
	[Cpp2IlInjected.Address(RVA = "0x6B4F00", Offset = "0x6B3F00", VA = "0x1806B4F00")]
	private void UpdateOwner()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60006CA")]
	[Cpp2IlInjected.Address(RVA = "0x6B5310", Offset = "0x6B4310", VA = "0x1806B5310")]
	public void UpdateCount(int newCount)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60006CB")]
	[Cpp2IlInjected.Address(RVA = "0x6B5370", Offset = "0x6B4370", VA = "0x1806B5370")]
	private void Update()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60006CC")]
	[Cpp2IlInjected.Address(RVA = "0x6B5780", Offset = "0x6B4780", VA = "0x1806B5780", Slot = "22")]
	public void Kill(KillVolumeEvent trigger)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60006CD")]
	[Cpp2IlInjected.Address(RVA = "0x6B59A0", Offset = "0x6B49A0", VA = "0x1806B59A0")]
	public TheHill()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60006CF")]
	[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40")]
	private void UNetVersion()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60006D4")]
	[Cpp2IlInjected.Address(RVA = "0x6B5B00", Offset = "0x6B4B00", VA = "0x1806B5B00", Slot = "8")]
	public override bool OnSerialize(NetworkWriter writer, bool forceAll)
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x60006D5")]
	[Cpp2IlInjected.Address(RVA = "0x6B5C70", Offset = "0x6B4C70", VA = "0x1806B5C70", Slot = "9")]
	public override void OnDeserialize(NetworkReader reader, bool initialState)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60006D6")]
	[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40", Slot = "10")]
	public override void PreStartClient()
	{
	}
}

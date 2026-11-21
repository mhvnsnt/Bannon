using CoreNet.Pooling;
using Cpp2IlInjected;
using UnityEngine;
using UnityEngine.Networking;

[Cpp2IlInjected.Token(Token = "0x2000107")]
public class Train : PooledSyncItem
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x50")]
	[Cpp2IlInjected.Token(Token = "0x40003FF")]
	private bool _wasPooled;

	[Cpp2IlInjected.FieldOffset(Offset = "0x58")]
	[Cpp2IlInjected.Token(Token = "0x4000400")]
	private Rigidbody _CachedRigidbody;

	[Cpp2IlInjected.FieldOffset(Offset = "0x60")]
	[Cpp2IlInjected.Token(Token = "0x4000401")]
	public Vector3 moveAmount;

	[Cpp2IlInjected.FieldOffset(Offset = "0x70")]
	[Cpp2IlInjected.Token(Token = "0x4000402")]
	private AudioSource trainLoop;

	[Cpp2IlInjected.Token(Token = "0x600054F")]
	[Cpp2IlInjected.Address(RVA = "0x54CE10", Offset = "0x54BE10", VA = "0x18054CE10")]
	private void Awake()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000550")]
	[Cpp2IlInjected.Address(RVA = "0x54CE50", Offset = "0x54BE50", VA = "0x18054CE50", Slot = "30")]
	public override void OnSpawn()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000551")]
	[Cpp2IlInjected.Address(RVA = "0x54CF80", Offset = "0x54BF80", VA = "0x18054CF80")]
	public void Update()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000552")]
	[Cpp2IlInjected.Address(RVA = "0x54D140", Offset = "0x54C140", VA = "0x18054D140")]
	[ServerCallback]
	public void FixedUpdate()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000553")]
	[Cpp2IlInjected.Address(RVA = "0x54D330", Offset = "0x54C330", VA = "0x18054D330")]
	public void RepoolNow()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000554")]
	[Cpp2IlInjected.Address(RVA = "0x54D4C0", Offset = "0x54C4C0", VA = "0x18054D4C0")]
	public Train()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000555")]
	[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40")]
	private void UNetVersion()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000556")]
	[Cpp2IlInjected.Address(RVA = "0x4672A0", Offset = "0x4662A0", VA = "0x1804672A0", Slot = "8")]
	public override bool OnSerialize(NetworkWriter writer, bool forceAll)
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x6000557")]
	[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40", Slot = "9")]
	public override void OnDeserialize(NetworkReader reader, bool initialState)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000558")]
	[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40", Slot = "10")]
	public override void PreStartClient()
	{
	}
}

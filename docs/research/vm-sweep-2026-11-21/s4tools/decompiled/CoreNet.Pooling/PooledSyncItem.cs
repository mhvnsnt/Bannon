using System.Runtime.CompilerServices;
using Cpp2IlInjected;
using GB.Networking.Router;
using UnityEngine;
using UnityEngine.Networking;

namespace CoreNet.Pooling;

[Cpp2IlInjected.Token(Token = "0x2000394")]
public abstract class PooledSyncItem : NetworkBehaviour, IPooledItem
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x30")]
	[Cpp2IlInjected.Token(Token = "0x4001499")]
	protected bool _Active;

	[Cpp2IlInjected.FieldOffset(Offset = "0x38")]
	[Cpp2IlInjected.Token(Token = "0x400149A")]
	private string _Name;

	[Cpp2IlInjected.FieldOffset(Offset = "0x48")]
	[Cpp2IlInjected.Token(Token = "0x400149C")]
	private BlitzBufferTrigger _blitzBufferTrigger;

	[Cpp2IlInjected.Token(Token = "0x1700018F")]
	public bool Pooled
	{
		[Cpp2IlInjected.Token(Token = "0x600131F")]
		[Cpp2IlInjected.Address(RVA = "0x485580", Offset = "0x484580", VA = "0x180485580", Slot = "22")]
		get
		{
			return default(bool);
		}
	}

	[Cpp2IlInjected.Token(Token = "0x14000031")]
	public event RepoolHandler OnRepool
	{
		[Cpp2IlInjected.Token(Token = "0x6001320")]
		[Cpp2IlInjected.Address(RVA = "0x485590", Offset = "0x484590", VA = "0x180485590", Slot = "23")]
		[CompilerGenerated]
		add
		{
		}
		[Cpp2IlInjected.Token(Token = "0x6001321")]
		[Cpp2IlInjected.Address(RVA = "0x485620", Offset = "0x484620", VA = "0x180485620", Slot = "24")]
		[CompilerGenerated]
		remove
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x6001322")]
	[Cpp2IlInjected.Address(RVA = "0x4856B0", Offset = "0x4846B0", VA = "0x1804856B0")]
	private void Awake()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001323")]
	[Cpp2IlInjected.Address(RVA = "0x485700", Offset = "0x484700", VA = "0x180485700")]
	private void OnEnable()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001324")]
	[Cpp2IlInjected.Address(RVA = "0x485750", Offset = "0x484750", VA = "0x180485750", Slot = "30")]
	public virtual void OnSpawn()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001325")]
	[Cpp2IlInjected.Address(RVA = "0x485760", Offset = "0x484760", VA = "0x180485760", Slot = "27")]
	public void Repool()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001326")]
	[Cpp2IlInjected.Address(RVA = "0x4858E0", Offset = "0x4848E0", VA = "0x1804858E0", Slot = "31")]
	public virtual void PostSpawn()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001327")]
	[Cpp2IlInjected.Address(RVA = "0x485A40", Offset = "0x484A40", VA = "0x180485A40", Slot = "28")]
	public void SetNamePrefix(string prefix)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001328")]
	[Cpp2IlInjected.Address(RVA = "0x485530", Offset = "0x484530", VA = "0x180485530", Slot = "25")]
	public GameObject GetGameObject()
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x6001329")]
	[Cpp2IlInjected.Address(RVA = "0x485AA0", Offset = "0x484AA0", VA = "0x180485AA0")]
	protected PooledSyncItem()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600132A")]
	[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40")]
	private void UNetVersion()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600132B")]
	[Cpp2IlInjected.Address(RVA = "0x4672A0", Offset = "0x4662A0", VA = "0x1804672A0", Slot = "8")]
	public override bool OnSerialize(NetworkWriter writer, bool forceAll)
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x600132C")]
	[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40", Slot = "9")]
	public override void OnDeserialize(NetworkReader reader, bool initialState)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600132D")]
	[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40", Slot = "10")]
	public override void PreStartClient()
	{
	}
}

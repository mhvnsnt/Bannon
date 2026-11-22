using System.Runtime.InteropServices;
using CoreNet.StateSync.Routers;
using Cpp2IlInjected;
using UnityEngine.Networking;

namespace GB.Networking.Router;

[Cpp2IlInjected.Token(Token = "0x2000894")]
public class PooledObjectSyncRouter : RigidbodySyncRouter
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x110")]
	[Cpp2IlInjected.Token(Token = "0x4002A68")]
	[SyncVar(hook = "SetTriggerSync")]
	private ushort _triggerSyncs;

	[Cpp2IlInjected.Token(Token = "0x17000539")]
	public ushort Network_triggerSyncs
	{
		[Cpp2IlInjected.Token(Token = "0x6003464")]
		[Cpp2IlInjected.Address(RVA = "0x719430", Offset = "0x718430", VA = "0x180719430")]
		get
		{
			return default(ushort);
		}
		[Cpp2IlInjected.Token(Token = "0x6003465")]
		[Cpp2IlInjected.Address(RVA = "0x719440", Offset = "0x718440", VA = "0x180719440")]
		[param: In]
		set
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x600345B")]
	[Cpp2IlInjected.Address(RVA = "0x718EE0", Offset = "0x717EE0", VA = "0x180718EE0")]
	public bool GetState(int index)
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x600345C")]
	[Cpp2IlInjected.Address(RVA = "0x718F10", Offset = "0x717F10", VA = "0x180718F10")]
	private void SetTriggerSync(ushort syncing)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600345D")]
	[Cpp2IlInjected.Address(RVA = "0x718F90", Offset = "0x717F90", VA = "0x180718F90")]
	private void UpdateTriggerSync(int i, bool value)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600345E")]
	[Cpp2IlInjected.Address(RVA = "0x718FE0", Offset = "0x717FE0", VA = "0x180718FE0", Slot = "22")]
	protected override void Awake()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600345F")]
	[Cpp2IlInjected.Address(RVA = "0x719090", Offset = "0x718090", VA = "0x180719090", Slot = "32")]
	protected override void LoadSyncTrigger()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6003460")]
	[Cpp2IlInjected.Address(RVA = "0x719210", Offset = "0x718210", VA = "0x180719210", Slot = "25")]
	protected override void OnStartSync()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6003461")]
	[Cpp2IlInjected.Address(RVA = "0x719320", Offset = "0x718320", VA = "0x180719320", Slot = "26")]
	protected override void OnStopSync()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6003462")]
	[Cpp2IlInjected.Address(RVA = "0x4B2B70", Offset = "0x4B1B70", VA = "0x1804B2B70")]
	public PooledObjectSyncRouter()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6003463")]
	[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40")]
	private void UNetVersion()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6003466")]
	[Cpp2IlInjected.Address(RVA = "0x719530", Offset = "0x718530", VA = "0x180719530", Slot = "8")]
	public override bool OnSerialize(NetworkWriter writer, bool forceAll)
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x6003467")]
	[Cpp2IlInjected.Address(RVA = "0x719890", Offset = "0x718890", VA = "0x180719890", Slot = "9")]
	public override void OnDeserialize(NetworkReader reader, bool initialState)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6003468")]
	[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40", Slot = "10")]
	public override void PreStartClient()
	{
	}
}

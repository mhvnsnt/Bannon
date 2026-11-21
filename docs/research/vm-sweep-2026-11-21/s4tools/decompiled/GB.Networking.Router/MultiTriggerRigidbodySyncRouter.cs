using System.Runtime.InteropServices;
using CoreNet.StateSync.Routers;
using Cpp2IlInjected;
using UnityEngine.Networking;

namespace GB.Networking.Router;

[Cpp2IlInjected.Token(Token = "0x200089A")]
public class MultiTriggerRigidbodySyncRouter : RigidbodySyncRouter
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x110")]
	[Cpp2IlInjected.Token(Token = "0x4002A74")]
	[SyncVar(hook = "SetTriggerSync")]
	private ushort _triggerSyncs;

	[Cpp2IlInjected.Token(Token = "0x1700053C")]
	public ushort Network_triggerSyncs
	{
		[Cpp2IlInjected.Token(Token = "0x60034A4")]
		[Cpp2IlInjected.Address(RVA = "0x719430", Offset = "0x718430", VA = "0x180719430")]
		get
		{
			return default(ushort);
		}
		[Cpp2IlInjected.Token(Token = "0x60034A5")]
		[Cpp2IlInjected.Address(RVA = "0x71C0F0", Offset = "0x71B0F0", VA = "0x18071C0F0")]
		[param: In]
		set
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x600349B")]
	[Cpp2IlInjected.Address(RVA = "0x718EE0", Offset = "0x717EE0", VA = "0x180718EE0")]
	public bool GetState(int index)
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x600349C")]
	[Cpp2IlInjected.Address(RVA = "0x71BBD0", Offset = "0x71ABD0", VA = "0x18071BBD0")]
	private void SetTriggerSync(ushort syncing)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600349D")]
	[Cpp2IlInjected.Address(RVA = "0x71BC50", Offset = "0x71AC50", VA = "0x18071BC50")]
	private void UpdateTriggerSync(int i, bool value)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600349E")]
	[Cpp2IlInjected.Address(RVA = "0x71BCA0", Offset = "0x71ACA0", VA = "0x18071BCA0", Slot = "22")]
	protected override void Awake()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600349F")]
	[Cpp2IlInjected.Address(RVA = "0x71BD50", Offset = "0x71AD50", VA = "0x18071BD50", Slot = "32")]
	protected override void LoadSyncTrigger()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60034A0")]
	[Cpp2IlInjected.Address(RVA = "0x71BED0", Offset = "0x71AED0", VA = "0x18071BED0", Slot = "25")]
	protected override void OnStartSync()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60034A1")]
	[Cpp2IlInjected.Address(RVA = "0x71BFE0", Offset = "0x71AFE0", VA = "0x18071BFE0", Slot = "26")]
	protected override void OnStopSync()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60034A2")]
	[Cpp2IlInjected.Address(RVA = "0x4B2B70", Offset = "0x4B1B70", VA = "0x1804B2B70")]
	public MultiTriggerRigidbodySyncRouter()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60034A3")]
	[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40")]
	private void UNetVersion()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60034A6")]
	[Cpp2IlInjected.Address(RVA = "0x719530", Offset = "0x718530", VA = "0x180719530", Slot = "8")]
	public override bool OnSerialize(NetworkWriter writer, bool forceAll)
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x60034A7")]
	[Cpp2IlInjected.Address(RVA = "0x71C1E0", Offset = "0x71B1E0", VA = "0x18071C1E0", Slot = "9")]
	public override void OnDeserialize(NetworkReader reader, bool initialState)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60034A8")]
	[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40", Slot = "10")]
	public override void PreStartClient()
	{
	}
}

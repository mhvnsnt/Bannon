using System.Runtime.InteropServices;
using CoreNet.StateSync.Routers;
using CoreNet.StateSync.Syncs;
using Cpp2IlInjected;
using UnityEngine.Networking;

namespace GB.Stages.Train;

[Cpp2IlInjected.Token(Token = "0x200053A")]
public class TrackSyncRouter : RigidbodySyncRouter
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x110")]
	[Cpp2IlInjected.Token(Token = "0x4001B1B")]
	private TrackSync _syncTrack;

	[Cpp2IlInjected.FieldOffset(Offset = "0x118")]
	[Cpp2IlInjected.Token(Token = "0x4001B1C")]
	[SyncVar]
	private byte _targetSync;

	[Cpp2IlInjected.FieldOffset(Offset = "0x120")]
	[Cpp2IlInjected.Token(Token = "0x4001B1D")]
	private TrackSyncState xformStageStorage;

	[Cpp2IlInjected.Token(Token = "0x1700028F")]
	public byte TargetSync
	{
		[Cpp2IlInjected.Token(Token = "0x6001DEB")]
		[Cpp2IlInjected.Address(RVA = "0x55C470", Offset = "0x55B470", VA = "0x18055C470")]
		get
		{
			return default(byte);
		}
		[Cpp2IlInjected.Token(Token = "0x6001DEC")]
		[Cpp2IlInjected.Address(RVA = "0x55C480", Offset = "0x55B480", VA = "0x18055C480")]
		set
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x17000290")]
	public byte Network_targetSync
	{
		[Cpp2IlInjected.Token(Token = "0x6001DF3")]
		[Cpp2IlInjected.Address(RVA = "0x55C470", Offset = "0x55B470", VA = "0x18055C470")]
		get
		{
			return default(byte);
		}
		[Cpp2IlInjected.Token(Token = "0x6001DF4")]
		[Cpp2IlInjected.Address(RVA = "0x55D020", Offset = "0x55C020", VA = "0x18055D020")]
		[param: In]
		set
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x6001DED")]
	[Cpp2IlInjected.Address(RVA = "0x55C4F0", Offset = "0x55B4F0", VA = "0x18055C4F0", Slot = "28")]
	protected override BaseSync GetSync()
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x6001DEE")]
	[Cpp2IlInjected.Address(RVA = "0x55C5E0", Offset = "0x55B5E0", VA = "0x18055C5E0", Slot = "30")]
	[Server]
	protected override void CalculateMappings()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001DEF")]
	[Cpp2IlInjected.Address(RVA = "0x55CC30", Offset = "0x55BC30", VA = "0x18055CC30", Slot = "29")]
	[Client]
	protected override void UpdateState()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001DF0")]
	[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40", Slot = "31")]
	protected override void PostSyncSet(bool syncing)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001DF1")]
	[Cpp2IlInjected.Address(RVA = "0x55CF80", Offset = "0x55BF80", VA = "0x18055CF80")]
	public TrackSyncRouter()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001DF2")]
	[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40")]
	private void UNetVersion()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001DF5")]
	[Cpp2IlInjected.Address(RVA = "0x55D080", Offset = "0x55C080", VA = "0x18055D080", Slot = "8")]
	public override bool OnSerialize(NetworkWriter writer, bool forceAll)
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x6001DF6")]
	[Cpp2IlInjected.Address(RVA = "0x55D3E0", Offset = "0x55C3E0", VA = "0x18055D3E0", Slot = "9")]
	public override void OnDeserialize(NetworkReader reader, bool initialState)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001DF7")]
	[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40", Slot = "10")]
	public override void PreStartClient()
	{
	}
}

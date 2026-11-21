using System.Runtime.InteropServices;
using CoreNet.StateSync.Routers.Mappings;
using CoreNet.StateSync.Syncs;
using CoreNet.StateSync.Triggers;
using Cpp2IlInjected;
using UnityEngine;
using UnityEngine.Networking;

namespace CoreNet.StateSync.Routers;

[Cpp2IlInjected.Token(Token = "0x2000425")]
[NetworkSettings(channel = 1, sendInterval = 0f)]
public abstract class BaseSyncRouter : NetworkBehaviour
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x30")]
	[Cpp2IlInjected.Token(Token = "0x4001663")]
	public bool Lazy;

	[Cpp2IlInjected.FieldOffset(Offset = "0x38")]
	[Cpp2IlInjected.Token(Token = "0x4001664")]
	public GameObject TargetChild;

	[Cpp2IlInjected.FieldOffset(Offset = "0x40")]
	[Cpp2IlInjected.Token(Token = "0x4001665")]
	[Range(0f, 1f)]
	public float DeltaThreshold;

	[Cpp2IlInjected.FieldOffset(Offset = "0x44")]
	[Cpp2IlInjected.Token(Token = "0x4001666")]
	private float time;

	[Cpp2IlInjected.FieldOffset(Offset = "0x48")]
	[Cpp2IlInjected.Token(Token = "0x4001667")]
	private BaseSync _sync;

	[Cpp2IlInjected.FieldOffset(Offset = "0x50")]
	[Cpp2IlInjected.Token(Token = "0x4001668")]
	private bool syncValid;

	[Cpp2IlInjected.FieldOffset(Offset = "0x58")]
	[Cpp2IlInjected.Token(Token = "0x4001669")]
	protected BaseSyncTrigger[] _Triggers;

	[Cpp2IlInjected.FieldOffset(Offset = "0x60")]
	[Cpp2IlInjected.Token(Token = "0x400166A")]
	private float _LastCheck;

	[Cpp2IlInjected.FieldOffset(Offset = "0x64")]
	[Cpp2IlInjected.Token(Token = "0x400166B")]
	private bool _Lock;

	[Cpp2IlInjected.FieldOffset(Offset = "0x65")]
	[Cpp2IlInjected.Token(Token = "0x400166C")]
	[SyncVar(hook = "SetSyncing")]
	private bool _Syncing;

	[Cpp2IlInjected.FieldOffset(Offset = "0x66")]
	[Cpp2IlInjected.Token(Token = "0x400166D")]
	[SerializeField]
	private bool _SyncImmediately;

	[Cpp2IlInjected.FieldOffset(Offset = "0x67")]
	[Cpp2IlInjected.Token(Token = "0x400166E")]
	private bool _StartSync;

	[Cpp2IlInjected.Token(Token = "0x170001D6")]
	protected BaseSync _Sync
	{
		[Cpp2IlInjected.Token(Token = "0x60016CA")]
		[Cpp2IlInjected.Address(RVA = "0x4B0040", Offset = "0x4AF040", VA = "0x1804B0040")]
		get
		{
			return null;
		}
		[Cpp2IlInjected.Token(Token = "0x60016CB")]
		[Cpp2IlInjected.Address(RVA = "0x4B0050", Offset = "0x4AF050", VA = "0x1804B0050")]
		set
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x170001D7")]
	public BaseSync SyncTarget
	{
		[Cpp2IlInjected.Token(Token = "0x60016CC")]
		[Cpp2IlInjected.Address(RVA = "0x4B0040", Offset = "0x4AF040", VA = "0x1804B0040")]
		get
		{
			return null;
		}
	}

	[Cpp2IlInjected.Token(Token = "0x170001D8")]
	public bool Syncing
	{
		[Cpp2IlInjected.Token(Token = "0x60016CD")]
		[Cpp2IlInjected.Address(RVA = "0x4B0150", Offset = "0x4AF150", VA = "0x1804B0150")]
		get
		{
			return default(bool);
		}
	}

	[Cpp2IlInjected.Token(Token = "0x170001D9")]
	public bool Network_Syncing
	{
		[Cpp2IlInjected.Token(Token = "0x60016EC")]
		[Cpp2IlInjected.Address(RVA = "0x4B0150", Offset = "0x4AF150", VA = "0x1804B0150")]
		get
		{
			return default(bool);
		}
		[Cpp2IlInjected.Token(Token = "0x60016ED")]
		[Cpp2IlInjected.Address(RVA = "0x4B1AE0", Offset = "0x4B0AE0", VA = "0x1804B1AE0")]
		[param: In]
		set
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x60016CE")]
	[Cpp2IlInjected.Address(RVA = "0x4B0160", Offset = "0x4AF160", VA = "0x1804B0160", Slot = "22")]
	protected virtual void Awake()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60016CF")]
	[Cpp2IlInjected.Address(RVA = "0x4B0300", Offset = "0x4AF300", VA = "0x1804B0300")]
	private void OnEnable()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60016D0")]
	[Cpp2IlInjected.Address(RVA = "0x4B04D0", Offset = "0x4AF4D0", VA = "0x1804B04D0")]
	private void OnDisable()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60016D1")]
	[Cpp2IlInjected.Address(RVA = "0x4B0650", Offset = "0x4AF650", VA = "0x1804B0650")]
	public void UpdateImpl()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60016D2")]
	[Cpp2IlInjected.Address(RVA = "0x4B0670", Offset = "0x4AF670", VA = "0x1804B0670", Slot = "23")]
	protected virtual void OnDestroy()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60016D3")]
	[Cpp2IlInjected.Address(RVA = "0x4B08A0", Offset = "0x4AF8A0", VA = "0x1804B08A0")]
	public void LoadLazySync()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60016D4")]
	[Cpp2IlInjected.Address(RVA = "0x4B08D0", Offset = "0x4AF8D0", VA = "0x1804B08D0", Slot = "24")]
	protected virtual void InitSync()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60016D5")]
	[Cpp2IlInjected.Address(RVA = "0x4B09E0", Offset = "0x4AF9E0", VA = "0x1804B09E0")]
	private void LoadSync()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60016D6")]
	[Cpp2IlInjected.Address(RVA = "0x4B0B50", Offset = "0x4AFB50", VA = "0x1804B0B50", Slot = "13")]
	public override void OnStartClient()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60016D7")]
	[Cpp2IlInjected.Address(RVA = "0x4B0B50", Offset = "0x4AFB50", VA = "0x1804B0B50", Slot = "12")]
	public override void OnStartServer()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60016D8")]
	[Cpp2IlInjected.Address(RVA = "0x4B0B70", Offset = "0x4AFB70", VA = "0x1804B0B70", Slot = "25")]
	[ServerCallback]
	protected virtual void OnStartSync()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60016D9")]
	[Cpp2IlInjected.Address(RVA = "0x4B0C70", Offset = "0x4AFC70", VA = "0x1804B0C70", Slot = "26")]
	[ServerCallback]
	protected virtual void OnStopSync()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60016DA")]
	[Cpp2IlInjected.Address(Slot = "27")]
	protected abstract void InitMappings();

	[Cpp2IlInjected.Token(Token = "0x60016DB")]
	[Cpp2IlInjected.Address(Slot = "28")]
	protected abstract BaseSync GetSync();

	[Cpp2IlInjected.Token(Token = "0x60016DC")]
	[Cpp2IlInjected.Address(Slot = "29")]
	[Client]
	protected abstract void UpdateState();

	[Cpp2IlInjected.Token(Token = "0x60016DD")]
	[Cpp2IlInjected.Address(Slot = "30")]
	[Server]
	protected abstract void CalculateMappings();

	[Cpp2IlInjected.Token(Token = "0x60016DE")]
	[Cpp2IlInjected.Address(RVA = "0x4B0D70", Offset = "0x4AFD70", VA = "0x1804B0D70")]
	[Server]
	protected void TryCalculateMappings()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60016DF")]
	[Cpp2IlInjected.Address(RVA = "0x4B0F60", Offset = "0x4AFF60", VA = "0x1804B0F60")]
	[Server]
	protected short CalculateMapping(short syncVar, float current, float prev, SyncMapping mapping)
	{
		return default(short);
	}

	[Cpp2IlInjected.Token(Token = "0x60016E0")]
	[Cpp2IlInjected.Address(RVA = "0xB35700", Offset = "0xB34700", VA = "0x180B35700")]
	protected BaseSync GetSyncOfType<T>() where T : BaseSync
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x60016E1")]
	[Cpp2IlInjected.Address(RVA = "0xB35380", Offset = "0xB34380", VA = "0x180B35380")]
	private BaseSync GetLazySync<T>() where T : BaseSync
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x60016E2")]
	[Cpp2IlInjected.Address(RVA = "0xB353F0", Offset = "0xB343F0", VA = "0x180B353F0")]
	private BaseSync GetPredefinedSync<T>() where T : BaseSync
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x60016E3")]
	[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40", Slot = "31")]
	protected virtual void PostSyncSet(bool syncing)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60016E4")]
	[Cpp2IlInjected.Address(RVA = "0x4B10A0", Offset = "0x4B00A0", VA = "0x1804B10A0")]
	private void SetSyncing(bool syncing)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60016E5")]
	[Cpp2IlInjected.Address(RVA = "0x4B1240", Offset = "0x4B0240", VA = "0x1804B1240")]
	private void Sync()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60016E6")]
	[Cpp2IlInjected.Address(RVA = "0x4B1310", Offset = "0x4B0310", VA = "0x1804B1310")]
	private void SetupServerSync()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60016E7")]
	[Cpp2IlInjected.Address(RVA = "0x4B1370", Offset = "0x4B0370", VA = "0x1804B1370", Slot = "32")]
	protected virtual void LoadSyncTrigger()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60016E8")]
	[Cpp2IlInjected.Address(RVA = "0x4B1950", Offset = "0x4B0950", VA = "0x1804B1950")]
	private bool TimeToCheck()
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x60016E9")]
	[Cpp2IlInjected.Address(RVA = "0x4B1A30", Offset = "0x4B0A30", VA = "0x1804B1A30")]
	protected bool DeltaOverThreshold(float current, float prev)
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x60016EA")]
	[Cpp2IlInjected.Address(RVA = "0x4B1A50", Offset = "0x4B0A50", VA = "0x1804B1A50")]
	protected BaseSyncRouter()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60016EB")]
	[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40")]
	private void UNetVersion()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60016EE")]
	[Cpp2IlInjected.Address(RVA = "0x4AF8A0", Offset = "0x4AE8A0", VA = "0x1804AF8A0", Slot = "20")]
	public override int GetNetworkChannel()
	{
		return default(int);
	}

	[Cpp2IlInjected.Token(Token = "0x60016EF")]
	[Cpp2IlInjected.Address(RVA = "0x425CC0", Offset = "0x424CC0", VA = "0x180425CC0", Slot = "21")]
	public override float GetNetworkSendInterval()
	{
		return default(float);
	}

	[Cpp2IlInjected.Token(Token = "0x60016F0")]
	[Cpp2IlInjected.Address(RVA = "0x4B1BD0", Offset = "0x4B0BD0", VA = "0x1804B1BD0", Slot = "8")]
	public override bool OnSerialize(NetworkWriter writer, bool forceAll)
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x60016F1")]
	[Cpp2IlInjected.Address(RVA = "0x4B1C80", Offset = "0x4B0C80", VA = "0x1804B1C80", Slot = "9")]
	public override void OnDeserialize(NetworkReader reader, bool initialState)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60016F2")]
	[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40", Slot = "10")]
	public override void PreStartClient()
	{
	}
}

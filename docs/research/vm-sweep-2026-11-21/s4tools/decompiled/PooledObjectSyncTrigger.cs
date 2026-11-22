using CoreNet.StateSync.Syncs;
using CoreNet.StateSync.Triggers;
using Cpp2IlInjected;

[Cpp2IlInjected.Token(Token = "0x20000A6")]
public class PooledObjectSyncTrigger : BaseSyncTrigger
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x30")]
	[Cpp2IlInjected.Token(Token = "0x4000226")]
	private TransformSync _syncTarget;

	[Cpp2IlInjected.Token(Token = "0x6000303")]
	[Cpp2IlInjected.Address(RVA = "0x3E5000", Offset = "0x3E4000", VA = "0x1803E5000")]
	private void Awake()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000304")]
	[Cpp2IlInjected.Address(RVA = "0x3E5040", Offset = "0x3E4040", VA = "0x1803E5040")]
	public void StartSync()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000305")]
	[Cpp2IlInjected.Address(RVA = "0x3E50F0", Offset = "0x3E40F0", VA = "0x1803E50F0")]
	public void StopSync()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000306")]
	[Cpp2IlInjected.Address(RVA = "0x3E51A0", Offset = "0x3E41A0", VA = "0x1803E51A0", Slot = "4")]
	public override void OverrideSync(bool state)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000307")]
	[Cpp2IlInjected.Address(RVA = "0x368500", Offset = "0x367500", VA = "0x180368500")]
	public PooledObjectSyncTrigger()
	{
	}
}

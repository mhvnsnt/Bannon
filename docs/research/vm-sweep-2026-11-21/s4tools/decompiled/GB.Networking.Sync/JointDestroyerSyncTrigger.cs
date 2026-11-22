using CoreNet.StateSync.Triggers;
using Cpp2IlInjected;
using UnityEngine;

namespace GB.Networking.Sync;

[Cpp2IlInjected.Token(Token = "0x2000847")]
public class JointDestroyerSyncTrigger : BaseSyncTrigger
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x30")]
	[Cpp2IlInjected.Token(Token = "0x4002997")]
	[SerializeField]
	private Joint[] Joints;

	[Cpp2IlInjected.FieldOffset(Offset = "0x38")]
	[Cpp2IlInjected.Token(Token = "0x4002998")]
	[SerializeField]
	private bool instantSync;

	[Cpp2IlInjected.Token(Token = "0x6003295")]
	[Cpp2IlInjected.Address(RVA = "0x6F9D00", Offset = "0x6F8D00", VA = "0x1806F9D00")]
	private void Awake()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6003296")]
	[Cpp2IlInjected.Address(RVA = "0x6F9D50", Offset = "0x6F8D50", VA = "0x1806F9D50")]
	private void Start()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6003297")]
	[Cpp2IlInjected.Address(RVA = "0x6F9D80", Offset = "0x6F8D80", VA = "0x1806F9D80", Slot = "4")]
	public override void OverrideSync(bool state)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6003298")]
	[Cpp2IlInjected.Address(RVA = "0x368500", Offset = "0x367500", VA = "0x180368500")]
	public JointDestroyerSyncTrigger()
	{
	}
}

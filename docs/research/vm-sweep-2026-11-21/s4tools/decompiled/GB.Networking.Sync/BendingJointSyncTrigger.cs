using Cpp2IlInjected;
using UnityEngine;

namespace GB.Networking.Sync;

[Cpp2IlInjected.Token(Token = "0x2000844")]
public class BendingJointSyncTrigger : ReconnectableJointSyncTrigger
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x90")]
	[Cpp2IlInjected.Token(Token = "0x4002988")]
	[SerializeField]
	private Joint _bendJointLink;

	[Cpp2IlInjected.Token(Token = "0x6003277")]
	[Cpp2IlInjected.Address(RVA = "0x6F7EC0", Offset = "0x6F6EC0", VA = "0x1806F7EC0", Slot = "6")]
	protected override void OnEnable()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6003278")]
	[Cpp2IlInjected.Address(RVA = "0x6F7F90", Offset = "0x6F6F90", VA = "0x1806F7F90", Slot = "9")]
	public override void RecreateJoint()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6003279")]
	[Cpp2IlInjected.Address(RVA = "0x6F81F0", Offset = "0x6F71F0", VA = "0x1806F81F0")]
	public BendingJointSyncTrigger()
	{
	}
}

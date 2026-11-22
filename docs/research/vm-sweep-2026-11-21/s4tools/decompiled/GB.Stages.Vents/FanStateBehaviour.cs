using Cpp2IlInjected;
using UnityEngine;

namespace GB.Stages.Vents;

[Cpp2IlInjected.Token(Token = "0x2000541")]
public class FanStateBehaviour : StateMachineBehaviour
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x4001B62")]
	private FanController _cachedControllerRef;

	[Cpp2IlInjected.Token(Token = "0x6001E40")]
	[Cpp2IlInjected.Address(RVA = "0x5630F0", Offset = "0x5620F0", VA = "0x1805630F0", Slot = "4")]
	public override void OnStateEnter(Animator animator, AnimatorStateInfo stateInfo, int layerIndex)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001E41")]
	[Cpp2IlInjected.Address(RVA = "0x563310", Offset = "0x562310", VA = "0x180563310")]
	private FanController GetControllerRef(Animator animator)
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x6001E42")]
	[Cpp2IlInjected.Address(RVA = "0x3E2700", Offset = "0x3E1700", VA = "0x1803E2700")]
	public FanStateBehaviour()
	{
	}
}

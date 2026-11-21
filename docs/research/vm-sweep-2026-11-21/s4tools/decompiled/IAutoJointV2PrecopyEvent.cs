using Cpp2IlInjected;
using UnityEngine;

[Cpp2IlInjected.Token(Token = "0x20000AA")]
public interface IAutoJointV2PrecopyEvent
{
	[Cpp2IlInjected.Token(Token = "0x6000311")]
	[Cpp2IlInjected.Address(Slot = "0")]
	void OnAutoJointV2Precopy(Joint newJoint);
}

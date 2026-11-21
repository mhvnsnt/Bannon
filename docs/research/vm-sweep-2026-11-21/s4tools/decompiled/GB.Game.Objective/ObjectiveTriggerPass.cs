using Cpp2IlInjected;
using UnityEngine;

namespace GB.Game.Objective;

[Cpp2IlInjected.Token(Token = "0x2000679")]
public class ObjectiveTriggerPass : MonoBehaviour
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x400216F")]
	[SerializeField]
	private ObjectivePartTrigger _passOn;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x4002170")]
	[SerializeField]
	private ObjectivePartInArea _exitOn;

	[Cpp2IlInjected.Token(Token = "0x600270E")]
	[Cpp2IlInjected.Address(RVA = "0x6063D0", Offset = "0x6053D0", VA = "0x1806063D0")]
	private void OnEnable()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600270F")]
	[Cpp2IlInjected.Address(RVA = "0x606500", Offset = "0x605500", VA = "0x180606500")]
	private void OnTriggerEnter(Collider other)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002710")]
	[Cpp2IlInjected.Address(RVA = "0x606610", Offset = "0x605610", VA = "0x180606610")]
	private void OnTriggerExit(Collider other)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002711")]
	[Cpp2IlInjected.Address(RVA = "0x368500", Offset = "0x367500", VA = "0x180368500")]
	public ObjectiveTriggerPass()
	{
	}
}

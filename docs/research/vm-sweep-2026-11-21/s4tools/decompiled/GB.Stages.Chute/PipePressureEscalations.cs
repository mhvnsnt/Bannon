using System.Collections.Generic;
using Cpp2IlInjected;
using UnityEngine;

namespace GB.Stages.Chute;

[Cpp2IlInjected.Token(Token = "0x200053B")]
public class PipePressureEscalations : MonoBehaviour
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x4001B1E")]
	public List<PipePressureGuageController> GuageControllers;

	[Cpp2IlInjected.Token(Token = "0x6001DF8")]
	[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40")]
	private void Start()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001DF9")]
	[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40")]
	private void Update()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001DFA")]
	[Cpp2IlInjected.Address(RVA = "0x368500", Offset = "0x367500", VA = "0x180368500")]
	public PipePressureEscalations()
	{
	}
}

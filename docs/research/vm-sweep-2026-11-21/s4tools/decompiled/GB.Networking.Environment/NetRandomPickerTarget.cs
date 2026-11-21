using System.Collections.Generic;
using Cpp2IlInjected;
using UnityEngine;
using UnityEngine.Networking;

namespace GB.Networking.Environment;

[Cpp2IlInjected.Token(Token = "0x2000863")]
public class NetRandomPickerTarget : MonoBehaviour
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x4002A03")]
	[SerializeField]
	private List<NetworkIdentity> ChildrenToDestroy;

	[Cpp2IlInjected.Token(Token = "0x6003317")]
	[Cpp2IlInjected.Address(RVA = "0x7011D0", Offset = "0x7001D0", VA = "0x1807011D0")]
	public void TriggerDestroy()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6003318")]
	[Cpp2IlInjected.Address(RVA = "0x701420", Offset = "0x700420", VA = "0x180701420")]
	public void TriggerSubDestroy()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6003319")]
	[Cpp2IlInjected.Address(RVA = "0x368500", Offset = "0x367500", VA = "0x180368500")]
	public NetRandomPickerTarget()
	{
	}
}

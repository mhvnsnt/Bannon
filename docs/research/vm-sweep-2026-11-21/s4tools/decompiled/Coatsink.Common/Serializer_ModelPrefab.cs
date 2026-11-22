using Cpp2IlInjected;
using UnityEngine;

namespace Coatsink.Common;

[Cpp2IlInjected.Token(Token = "0x2000495")]
public class Serializer_ModelPrefab : MonoBehaviour
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x4001808")]
	[ReadOnly]
	public string path;

	[Cpp2IlInjected.Token(Token = "0x6001993")]
	[Cpp2IlInjected.Address(RVA = "0x4DC2C0", Offset = "0x4DB2C0", VA = "0x1804DC2C0")]
	private void Awake()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001994")]
	[Cpp2IlInjected.Address(RVA = "0x368500", Offset = "0x367500", VA = "0x180368500")]
	public Serializer_ModelPrefab()
	{
	}
}

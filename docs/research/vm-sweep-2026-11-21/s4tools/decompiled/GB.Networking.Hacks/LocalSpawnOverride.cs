using Cpp2IlInjected;
using UnityEngine;

namespace GB.Networking.Hacks;

[Cpp2IlInjected.Token(Token = "0x200085D")]
public class LocalSpawnOverride : MonoBehaviour
{
	[Cpp2IlInjected.Token(Token = "0x6003302")]
	[Cpp2IlInjected.Address(RVA = "0x6FFE20", Offset = "0x6FEE20", VA = "0x1806FFE20")]
	private void Start()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6003303")]
	[Cpp2IlInjected.Address(RVA = "0x6FFE80", Offset = "0x6FEE80", VA = "0x1806FFE80")]
	private void OnDisable()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6003304")]
	[Cpp2IlInjected.Address(RVA = "0x3D30F0", Offset = "0x3D20F0", VA = "0x1803D30F0")]
	private void SetActive()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6003305")]
	[Cpp2IlInjected.Address(RVA = "0x368500", Offset = "0x367500", VA = "0x180368500")]
	public LocalSpawnOverride()
	{
	}
}

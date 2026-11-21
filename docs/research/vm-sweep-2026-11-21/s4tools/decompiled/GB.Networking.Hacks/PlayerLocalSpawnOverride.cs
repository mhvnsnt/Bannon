using Cpp2IlInjected;
using UnityEngine;

namespace GB.Networking.Hacks;

[Cpp2IlInjected.Token(Token = "0x200085E")]
public class PlayerLocalSpawnOverride : MonoBehaviour
{
	[Cpp2IlInjected.Token(Token = "0x6003306")]
	[Cpp2IlInjected.Address(RVA = "0x6FFED0", Offset = "0x6FEED0", VA = "0x1806FFED0")]
	private void Start()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6003307")]
	[Cpp2IlInjected.Address(RVA = "0x6FFFB0", Offset = "0x6FEFB0", VA = "0x1806FFFB0")]
	private void OnDisable()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6003308")]
	[Cpp2IlInjected.Address(RVA = "0x3D30F0", Offset = "0x3D20F0", VA = "0x1803D30F0")]
	private void SetActive()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6003309")]
	[Cpp2IlInjected.Address(RVA = "0x368500", Offset = "0x367500", VA = "0x180368500")]
	public PlayerLocalSpawnOverride()
	{
	}
}

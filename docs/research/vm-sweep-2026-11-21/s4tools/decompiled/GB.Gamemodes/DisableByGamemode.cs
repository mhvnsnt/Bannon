using Cpp2IlInjected;
using UnityEngine;
using UnityEngine.Networking;

namespace GB.Gamemodes;

[Cpp2IlInjected.Token(Token = "0x20005D1")]
[RequireComponent(typeof(NetworkIdentity))]
public class DisableByGamemode : MonoBehaviour
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x4001E26")]
	[SerializeField]
	public GameModeEnum ActiveModes;

	[Cpp2IlInjected.FieldOffset(Offset = "0x1C")]
	[Cpp2IlInjected.Token(Token = "0x4001E27")]
	private bool _activeState;

	[Cpp2IlInjected.Token(Token = "0x600227E")]
	[Cpp2IlInjected.Address(RVA = "0x5B20A0", Offset = "0x5B10A0", VA = "0x1805B20A0")]
	public void Start()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600227F")]
	[Cpp2IlInjected.Address(RVA = "0x5B21F0", Offset = "0x5B11F0", VA = "0x1805B21F0")]
	private void OnEnable()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002280")]
	[Cpp2IlInjected.Address(RVA = "0x5B22A0", Offset = "0x5B12A0", VA = "0x1805B22A0")]
	public DisableByGamemode()
	{
	}
}

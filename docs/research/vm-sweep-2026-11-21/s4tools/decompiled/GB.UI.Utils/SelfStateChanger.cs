using Cpp2IlInjected;
using GB.Platform.Lobby;
using UnityEngine;

namespace GB.UI.Utils;

[Cpp2IlInjected.Token(Token = "0x200073C")]
public class SelfStateChanger : MonoBehaviour
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x40024FD")]
	[SerializeField]
	private LobbyState.Game _setTo;

	[Cpp2IlInjected.Token(Token = "0x6002C3D")]
	[Cpp2IlInjected.Address(RVA = "0x664000", Offset = "0x663000", VA = "0x180664000")]
	private void OnEnable()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002C3E")]
	[Cpp2IlInjected.Address(RVA = "0x5FB2F0", Offset = "0x5FA2F0", VA = "0x1805FB2F0")]
	public SelfStateChanger()
	{
	}
}

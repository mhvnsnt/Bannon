using Cpp2IlInjected;
using UnityEngine;

namespace GB.Platform.Lobby;

[Cpp2IlInjected.Token(Token = "0x2000567")]
public class LobbyPart : MonoBehaviour
{
	[Cpp2IlInjected.Token(Token = "0x6001F6C")]
	[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40", Slot = "4")]
	public virtual void ClearData()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001F6D")]
	[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40", Slot = "5")]
	public virtual void DrawInspector()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001F6E")]
	[Cpp2IlInjected.Address(RVA = "0x368500", Offset = "0x367500", VA = "0x180368500")]
	public LobbyPart()
	{
	}
}

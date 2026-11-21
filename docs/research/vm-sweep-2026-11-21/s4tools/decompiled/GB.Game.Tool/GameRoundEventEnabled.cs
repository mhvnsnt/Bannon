using Cpp2IlInjected;
using UnityEngine;

namespace GB.Game.Tool;

[Cpp2IlInjected.Token(Token = "0x2000640")]
public class GameRoundEventEnabled : MonoBehaviour
{
	[Cpp2IlInjected.Token(Token = "0x2000641")]
	private enum Event
	{
		[Cpp2IlInjected.Token(Token = "0x40020A9")]
		Setup,
		[Cpp2IlInjected.Token(Token = "0x40020AA")]
		Start,
		[Cpp2IlInjected.Token(Token = "0x40020AB")]
		End,
		[Cpp2IlInjected.Token(Token = "0x40020AC")]
		PostEnd
	}

	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x40020A5")]
	[SerializeField]
	private Event _OnEvent;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x40020A6")]
	[SerializeField]
	private GameObject[] _enabled;

	[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
	[Cpp2IlInjected.Token(Token = "0x40020A7")]
	[SerializeField]
	private GameObject[] _disabled;

	[Cpp2IlInjected.Token(Token = "0x6002626")]
	[Cpp2IlInjected.Address(RVA = "0x5FABD0", Offset = "0x5F9BD0", VA = "0x1805FABD0")]
	private void OnEnable()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002627")]
	[Cpp2IlInjected.Address(RVA = "0x5FAEF0", Offset = "0x5F9EF0", VA = "0x1805FAEF0")]
	private void OnDisable()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002628")]
	[Cpp2IlInjected.Address(RVA = "0x5FB210", Offset = "0x5FA210", VA = "0x1805FB210")]
	private void OnEvent()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002629")]
	[Cpp2IlInjected.Address(RVA = "0x5FB2F0", Offset = "0x5FA2F0", VA = "0x1805FB2F0")]
	public GameRoundEventEnabled()
	{
	}
}

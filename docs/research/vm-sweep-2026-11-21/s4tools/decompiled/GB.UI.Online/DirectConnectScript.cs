using Cpp2IlInjected;
using GB.UI.Lobby;
using UnityEngine;
using UnityEngine.UI;

namespace GB.UI.Online;

[Cpp2IlInjected.Token(Token = "0x2000714")]
public class DirectConnectScript : MonoBehaviour
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x400240C")]
	public Text ConnectIPInputField;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x400240D")]
	public Text ConnectPortInputField;

	[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
	[Cpp2IlInjected.Token(Token = "0x400240E")]
	[SerializeField]
	private LobbyCountdown _countdown;

	[Cpp2IlInjected.Token(Token = "0x6002B1C")]
	[Cpp2IlInjected.Address(RVA = "0x64D630", Offset = "0x64C630", VA = "0x18064D630")]
	public void Awake()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002B1D")]
	[Cpp2IlInjected.Address(RVA = "0x64D720", Offset = "0x64C720", VA = "0x18064D720")]
	private void OnDestroy()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002B1E")]
	[Cpp2IlInjected.Address(RVA = "0x64D800", Offset = "0x64C800", VA = "0x18064D800")]
	public void StartDirectConnecting()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002B1F")]
	[Cpp2IlInjected.Address(RVA = "0x64D8A0", Offset = "0x64C8A0", VA = "0x18064D8A0")]
	public void DirectConnect()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002B20")]
	[Cpp2IlInjected.Address(RVA = "0x368500", Offset = "0x367500", VA = "0x180368500")]
	public DirectConnectScript()
	{
	}
}

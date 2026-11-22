using Cpp2IlInjected;
using UnityEngine;

[Cpp2IlInjected.Token(Token = "0x20001EC")]
public class ClientSearchingIcon : MonoBehaviour
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x4000859")]
	private SpriteRenderer loadingSprite;

	[Cpp2IlInjected.Token(Token = "0x60009FA")]
	[Cpp2IlInjected.Address(RVA = "0x757C30", Offset = "0x756C30", VA = "0x180757C30")]
	private void Start()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60009FB")]
	[Cpp2IlInjected.Address(RVA = "0x757D20", Offset = "0x756D20", VA = "0x180757D20")]
	private void OnDestroy()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60009FC")]
	[Cpp2IlInjected.Address(RVA = "0x757DA0", Offset = "0x756DA0", VA = "0x180757DA0")]
	private void OnLobbyStateChange()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60009FD")]
	[Cpp2IlInjected.Address(RVA = "0x368500", Offset = "0x367500", VA = "0x180368500")]
	public ClientSearchingIcon()
	{
	}
}

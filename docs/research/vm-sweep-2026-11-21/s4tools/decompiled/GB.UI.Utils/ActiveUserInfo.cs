using Cpp2IlInjected;
using UnityEngine;
using UnityEngine.UI;

namespace GB.UI.Utils;

[Cpp2IlInjected.Token(Token = "0x200073F")]
public class ActiveUserInfo : MonoBehaviour
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x4002504")]
	[SerializeField]
	private RawImage _userIconPlace;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x4002505")]
	[SerializeField]
	private Text _userName;

	[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
	[Cpp2IlInjected.Token(Token = "0x4002506")]
	private Texture2D _userIcon;

	[Cpp2IlInjected.Token(Token = "0x6002C4C")]
	[Cpp2IlInjected.Address(RVA = "0x6655C0", Offset = "0x6645C0", VA = "0x1806655C0")]
	private void OnEnable()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002C4D")]
	[Cpp2IlInjected.Address(RVA = "0x6657F0", Offset = "0x6647F0", VA = "0x1806657F0")]
	private void CheckMainUser()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002C4E")]
	[Cpp2IlInjected.Address(RVA = "0x665930", Offset = "0x664930", VA = "0x180665930")]
	private void OnDisable()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002C4F")]
	[Cpp2IlInjected.Address(RVA = "0x665A30", Offset = "0x664A30", VA = "0x180665A30")]
	private void OnMainUserStated(bool effect)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002C50")]
	[Cpp2IlInjected.Address(RVA = "0x368500", Offset = "0x367500", VA = "0x180368500")]
	public ActiveUserInfo()
	{
	}
}

using System.Collections.Generic;
using Cpp2IlInjected;
using UnityEngine;
using UnityEngine.UI;

namespace GB.Core.UI;

[Cpp2IlInjected.Token(Token = "0x2000797")]
public class ModalPasswordInput : ModalHandler
{
	[Cpp2IlInjected.Token(Token = "0x2000798")]
	public delegate void UsePasswordDel(string password);

	[Cpp2IlInjected.FieldOffset(Offset = "0x60")]
	[Cpp2IlInjected.Token(Token = "0x40026B7")]
	[SerializeField]
	private Button SelfDenyReference;

	[Cpp2IlInjected.FieldOffset(Offset = "0x68")]
	[Cpp2IlInjected.Token(Token = "0x40026B8")]
	private UsePasswordDel passwordAction;

	[Cpp2IlInjected.FieldOffset(Offset = "0x70")]
	[Cpp2IlInjected.Token(Token = "0x40026B9")]
	[SerializeField]
	private InputField passwordField;

	[Cpp2IlInjected.Token(Token = "0x6002E87")]
	[Cpp2IlInjected.Address(RVA = "0x6922B0", Offset = "0x6912B0", VA = "0x1806922B0", Slot = "5")]
	public override void PreInitialise(List<object> parameters)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002E88")]
	[Cpp2IlInjected.Address(RVA = "0x6929C0", Offset = "0x6919C0", VA = "0x1806929C0")]
	public void UsePassword()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002E89")]
	[Cpp2IlInjected.Address(RVA = "0x692AE0", Offset = "0x691AE0", VA = "0x180692AE0")]
	public void AddText(string character)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002E8A")]
	[Cpp2IlInjected.Address(RVA = "0x692C30", Offset = "0x691C30", VA = "0x180692C30")]
	public void RemoveCharacter()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002E8B")]
	[Cpp2IlInjected.Address(RVA = "0x6903E0", Offset = "0x68F3E0", VA = "0x1806903E0")]
	public ModalPasswordInput()
	{
	}
}

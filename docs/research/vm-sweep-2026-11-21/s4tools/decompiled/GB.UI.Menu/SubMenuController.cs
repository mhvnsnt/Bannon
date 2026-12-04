using Cpp2IlInjected;
using UnityEngine;

namespace GB.UI.Menu;

[Cpp2IlInjected.Token(Token = "0x200072E")]
public class SubMenuController : MenuController
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x48")]
	[Cpp2IlInjected.Token(Token = "0x40024C5")]
	[SerializeField]
	private MenuController _headMenuController;

	[Cpp2IlInjected.Token(Token = "0x6002BE0")]
	[Cpp2IlInjected.Address(RVA = "0x65DD00", Offset = "0x65CD00", VA = "0x18065DD00")]
	public new void OnEnable()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002BE1")]
	[Cpp2IlInjected.Address(RVA = "0x65DD10", Offset = "0x65CD10", VA = "0x18065DD10")]
	public void GoToRoot()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002BE2")]
	[Cpp2IlInjected.Address(RVA = "0x65DFB0", Offset = "0x65CFB0", VA = "0x18065DFB0")]
	public new void Start()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002BE3")]
	[Cpp2IlInjected.Address(RVA = "0x65E010", Offset = "0x65D010", VA = "0x18065E010")]
	public void Close()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002BE4")]
	[Cpp2IlInjected.Address(RVA = "0x65E040", Offset = "0x65D040", VA = "0x18065E040")]
	public SubMenuController()
	{
	}
}

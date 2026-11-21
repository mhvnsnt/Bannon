using Cpp2IlInjected;
using UnityEngine;

namespace GB.Core.UI.Menu;

[Cpp2IlInjected.Token(Token = "0x20007AF")]
public class SubMenuForceSelector : MonoBehaviour
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x400271B")]
	[SerializeField]
	private RectTransform RootMenuTransform;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x400271C")]
	[SerializeField]
	private RectTransform RootStartScreenTransform;

	[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
	[Cpp2IlInjected.Token(Token = "0x400271D")]
	[SerializeField]
	private SelectLastSelectable RootLocalMenuTransform;

	[Cpp2IlInjected.Token(Token = "0x6002F1C")]
	[Cpp2IlInjected.Address(RVA = "0x6BCC20", Offset = "0x6BBC20", VA = "0x1806BCC20")]
	public void SetMenuState(SubMenu menu)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002F1D")]
	[Cpp2IlInjected.Address(RVA = "0x386A00", Offset = "0x385A00", VA = "0x180386A00")]
	public RectTransform GetRootMenuCanvas()
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x6002F1E")]
	[Cpp2IlInjected.Address(RVA = "0x368500", Offset = "0x367500", VA = "0x180368500")]
	public SubMenuForceSelector()
	{
	}
}

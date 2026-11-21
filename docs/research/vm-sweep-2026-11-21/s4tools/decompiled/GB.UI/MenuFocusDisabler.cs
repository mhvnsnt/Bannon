using Cpp2IlInjected;
using UnityEngine;

namespace GB.UI;

[Cpp2IlInjected.Token(Token = "0x20006ED")]
public class MenuFocusDisabler : MonoBehaviour
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x4002326")]
	[SerializeField]
	private CanvasGroup[] menuGroupRefs;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x4002327")]
	private bool gamePrepped;

	[Cpp2IlInjected.Token(Token = "0x60029B1")]
	[Cpp2IlInjected.Address(RVA = "0x62C270", Offset = "0x62B270", VA = "0x18062C270")]
	private void Start()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60029B2")]
	[Cpp2IlInjected.Address(RVA = "0x62C280", Offset = "0x62B280", VA = "0x18062C280")]
	private void OnApplicationFocus(bool active)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60029B3")]
	[Cpp2IlInjected.Address(RVA = "0x368500", Offset = "0x367500", VA = "0x180368500")]
	public MenuFocusDisabler()
	{
	}
}

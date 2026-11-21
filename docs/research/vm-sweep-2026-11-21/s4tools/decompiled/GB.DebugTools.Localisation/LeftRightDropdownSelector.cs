using Cpp2IlInjected;
using TMPro;
using UnityEngine;
using UnityEngine.EventSystems;

namespace GB.DebugTools.Localisation;

[Cpp2IlInjected.Token(Token = "0x2000809")]
[RequireComponent(typeof(TMP_Dropdown))]
public class LeftRightDropdownSelector : MonoBehaviour, IMoveHandler, IEventSystemHandler
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x40028E3")]
	private TMP_Dropdown _dropdown;

	[Cpp2IlInjected.Token(Token = "0x6003164")]
	[Cpp2IlInjected.Address(RVA = "0x6E8B70", Offset = "0x6E7B70", VA = "0x1806E8B70")]
	private void Awake()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6003165")]
	[Cpp2IlInjected.Address(RVA = "0x6E8BB0", Offset = "0x6E7BB0", VA = "0x1806E8BB0", Slot = "4")]
	public void OnMove(AxisEventData eventData)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6003166")]
	[Cpp2IlInjected.Address(RVA = "0x368500", Offset = "0x367500", VA = "0x180368500")]
	public LeftRightDropdownSelector()
	{
	}
}

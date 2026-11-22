using System.Collections.Generic;
using System.Runtime.InteropServices;
using Cpp2IlInjected;
using TMPro;
using UnityEngine.EventSystems;
using UnityEngine.UI;

namespace GB.UI;

[Cpp2IlInjected.Token(Token = "0x20006F4")]
public class MenuHandlerMaps : Selectable, ISubmitHandler, IEventSystemHandler, IPointerClickHandler
{
	[Cpp2IlInjected.FieldOffset(Offset = "0xF8")]
	[Cpp2IlInjected.Token(Token = "0x4002352")]
	private List<string> mapList;

	[Cpp2IlInjected.FieldOffset(Offset = "0x100")]
	[Cpp2IlInjected.Token(Token = "0x4002353")]
	public TextMeshProUGUI mapValueText;

	[Cpp2IlInjected.FieldOffset(Offset = "0x108")]
	[Cpp2IlInjected.Token(Token = "0x4002354")]
	public bool AllowChange;

	[Cpp2IlInjected.FieldOffset(Offset = "0x10C")]
	[Cpp2IlInjected.Token(Token = "0x4002355")]
	private int currentMapIndex;

	[Cpp2IlInjected.Token(Token = "0x1700044D")]
	public int MapIndex
	{
		[Cpp2IlInjected.Token(Token = "0x6002A03")]
		[Cpp2IlInjected.Address(RVA = "0x6373D0", Offset = "0x6363D0", VA = "0x1806373D0")]
		get
		{
			return default(int);
		}
		[Cpp2IlInjected.Token(Token = "0x6002A04")]
		[Cpp2IlInjected.Address(RVA = "0x6373E0", Offset = "0x6363E0", VA = "0x1806373E0")]
		set
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x6002A05")]
	[Cpp2IlInjected.Address(RVA = "0x3BEAB0", Offset = "0x3BDAB0", VA = "0x1803BEAB0", Slot = "6")]
	protected override void Start()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002A06")]
	[Cpp2IlInjected.Address(RVA = "0x6374A0", Offset = "0x6364A0", VA = "0x1806374A0")]
	public void UpdateMapList(List<string> maps)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002A07")]
	[Cpp2IlInjected.Address(RVA = "0x6375E0", Offset = "0x6365E0", VA = "0x1806375E0", Slot = "31")]
	public override void OnMove(AxisEventData eventData)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002A08")]
	[Cpp2IlInjected.Address(RVA = "0x637830", Offset = "0x636830", VA = "0x180637830")]
	public void ChangeValue(int value)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002A09")]
	[Cpp2IlInjected.Address(RVA = "0x637AB0", Offset = "0x636AB0", VA = "0x180637AB0")]
	public List<string> GetCurrentSelectedLevels([Out] bool random)
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x6002A0A")]
	[Cpp2IlInjected.Address(RVA = "0x637E90", Offset = "0x636E90", VA = "0x180637E90")]
	private void UpdateText()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002A0B")]
	[Cpp2IlInjected.Address(RVA = "0x636A40", Offset = "0x635A40", VA = "0x180636A40", Slot = "34")]
	public override void OnPointerEnter(PointerEventData eventData)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002A0C")]
	[Cpp2IlInjected.Address(RVA = "0x637FE0", Offset = "0x636FE0", VA = "0x180637FE0", Slot = "39")]
	public void OnSubmit(BaseEventData eventData)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002A0D")]
	[Cpp2IlInjected.Address(RVA = "0x638000", Offset = "0x637000", VA = "0x180638000", Slot = "40")]
	public void OnPointerClick(PointerEventData eventData)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002A0E")]
	[Cpp2IlInjected.Address(RVA = "0x638050", Offset = "0x637050", VA = "0x180638050")]
	public MenuHandlerMaps()
	{
	}
}

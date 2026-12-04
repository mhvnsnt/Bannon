using Cpp2IlInjected;
using TMPro;
using UnityEngine;
using UnityEngine.EventSystems;
using UnityEngine.Localization;
using UnityEngine.UI;

namespace GB.UI;

[Cpp2IlInjected.Token(Token = "0x20006F3")]
public class MenuHandlerLanguage : Selectable, ISubmitHandler, IEventSystemHandler, IPointerClickHandler
{
	[Cpp2IlInjected.FieldOffset(Offset = "0xF8")]
	[Cpp2IlInjected.Token(Token = "0x400234F")]
	public TextMeshProUGUI languageText;

	[Cpp2IlInjected.FieldOffset(Offset = "0x100")]
	[Cpp2IlInjected.Token(Token = "0x4002350")]
	private int activeLanguage;

	[Cpp2IlInjected.FieldOffset(Offset = "0x108")]
	[Cpp2IlInjected.Token(Token = "0x4002351")]
	private TMP_Text[] m_ChildTexts;

	[Cpp2IlInjected.Token(Token = "0x1700044C")]
	private Color CurrentStateColor
	{
		[Cpp2IlInjected.Token(Token = "0x60029F4")]
		[Cpp2IlInjected.Address(RVA = "0x635D70", Offset = "0x634D70", VA = "0x180635D70")]
		get
		{
			return default(Color);
		}
	}

	[Cpp2IlInjected.Token(Token = "0x60029F5")]
	[Cpp2IlInjected.Address(RVA = "0x635E40", Offset = "0x634E40", VA = "0x180635E40", Slot = "6")]
	protected override void Start()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60029F6")]
	[Cpp2IlInjected.Address(RVA = "0x635EF0", Offset = "0x634EF0", VA = "0x180635EF0", Slot = "31")]
	public override void OnMove(AxisEventData eventData)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60029F7")]
	[Cpp2IlInjected.Address(RVA = "0x636140", Offset = "0x635140", VA = "0x180636140")]
	public void ChangeValue(int value)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60029F8")]
	[Cpp2IlInjected.Address(RVA = "0x636480", Offset = "0x635480", VA = "0x180636480")]
	public void UpdateValue(int value)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60029F9")]
	[Cpp2IlInjected.Address(RVA = "0x636740", Offset = "0x635740", VA = "0x180636740", Slot = "39")]
	public void OnSubmit(BaseEventData eventData)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60029FA")]
	[Cpp2IlInjected.Address(RVA = "0x636750", Offset = "0x635750", VA = "0x180636750", Slot = "40")]
	public void OnPointerClick(PointerEventData eventData)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60029FB")]
	[Cpp2IlInjected.Address(RVA = "0x6367A0", Offset = "0x6357A0", VA = "0x1806367A0")]
	private void UpdateText(Locale locale)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60029FC")]
	[Cpp2IlInjected.Address(RVA = "0x636A40", Offset = "0x635A40", VA = "0x180636A40", Slot = "34")]
	public override void OnPointerEnter(PointerEventData eventData)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60029FD")]
	[Cpp2IlInjected.Address(RVA = "0x636A60", Offset = "0x635A60", VA = "0x180636A60", Slot = "5")]
	protected override void OnEnable()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60029FE")]
	[Cpp2IlInjected.Address(RVA = "0x636BA0", Offset = "0x635BA0", VA = "0x180636BA0", Slot = "7")]
	protected override void OnDisable()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60029FF")]
	[Cpp2IlInjected.Address(RVA = "0x636C60", Offset = "0x635C60", VA = "0x180636C60")]
	public static int GetSelectedLocaleIndex()
	{
		return default(int);
	}

	[Cpp2IlInjected.Token(Token = "0x6002A00")]
	[Cpp2IlInjected.Address(RVA = "0x636CA0", Offset = "0x635CA0", VA = "0x180636CA0")]
	public static int GetLocaleIndex(Locale locale)
	{
		return default(int);
	}

	[Cpp2IlInjected.Token(Token = "0x6002A01")]
	[Cpp2IlInjected.Address(RVA = "0x636F30", Offset = "0x635F30", VA = "0x180636F30")]
	private string GetLanguageKey(Locale locale)
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x6002A02")]
	[Cpp2IlInjected.Address(RVA = "0x6370E0", Offset = "0x6360E0", VA = "0x1806370E0")]
	public MenuHandlerLanguage()
	{
	}
}

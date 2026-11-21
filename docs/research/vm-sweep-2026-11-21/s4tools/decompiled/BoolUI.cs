using System.Runtime.CompilerServices;
using System.Runtime.InteropServices;
using Cpp2IlInjected;
using GB.Gamemodes;
using TMPro;
using UnityEngine.EventSystems;
using UnityEngine.UI;

[Cpp2IlInjected.Token(Token = "0x2000135")]
public class BoolUI : MonoModeOption<bool>, ISubmitHandler, IEventSystemHandler, IPointerClickHandler
{
	[Cpp2IlInjected.Token(Token = "0x2000136")]
	public delegate void OptionChanged(bool optionState);

	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x40004D1")]
	public string BoolTrue;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x40004D2")]
	public string BoolFalse;

	[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
	[Cpp2IlInjected.Token(Token = "0x40004D3")]
	public string Title;

	[Cpp2IlInjected.FieldOffset(Offset = "0x30")]
	[Cpp2IlInjected.Token(Token = "0x40004D4")]
	public Button ThisButton;

	[Cpp2IlInjected.FieldOffset(Offset = "0x38")]
	[Cpp2IlInjected.Token(Token = "0x40004D5")]
	public TextMeshProUGUI TitleGraphic;

	[Cpp2IlInjected.FieldOffset(Offset = "0x40")]
	[Cpp2IlInjected.Token(Token = "0x40004D6")]
	public TextMeshProUGUI BoolGraphic;

	[Cpp2IlInjected.FieldOffset(Offset = "0x48")]
	[Cpp2IlInjected.Token(Token = "0x40004D7")]
	public bool InitialState;

	[Cpp2IlInjected.FieldOffset(Offset = "0x58")]
	[Cpp2IlInjected.Token(Token = "0x40004D9")]
	private bool _optionState;

	[Cpp2IlInjected.Token(Token = "0x17000098")]
	public bool OptionsState
	{
		[Cpp2IlInjected.Token(Token = "0x6000644")]
		[Cpp2IlInjected.Address(RVA = "0x48ED60", Offset = "0x48DD60", VA = "0x18048ED60")]
		get
		{
			return default(bool);
		}
		[Cpp2IlInjected.Token(Token = "0x6000645")]
		[Cpp2IlInjected.Address(RVA = "0x6ACBC0", Offset = "0x6ABBC0", VA = "0x1806ACBC0")]
		set
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x1400000D")]
	public event OptionChanged OnChange
	{
		[Cpp2IlInjected.Token(Token = "0x600063F")]
		[Cpp2IlInjected.Address(RVA = "0x6AC9E0", Offset = "0x6AB9E0", VA = "0x1806AC9E0")]
		[CompilerGenerated]
		add
		{
		}
		[Cpp2IlInjected.Token(Token = "0x6000640")]
		[Cpp2IlInjected.Address(RVA = "0x6ACA70", Offset = "0x6ABA70", VA = "0x1806ACA70")]
		[CompilerGenerated]
		remove
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x6000641")]
	[Cpp2IlInjected.Address(RVA = "0x3D5DE0", Offset = "0x3D4DE0", VA = "0x1803D5DE0", Slot = "4")]
	public override string GetOptionName()
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x6000642")]
	[Cpp2IlInjected.Address(RVA = "0x48ED60", Offset = "0x48DD60", VA = "0x18048ED60", Slot = "5")]
	public override bool GetOptionValue()
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x6000643")]
	[Cpp2IlInjected.Address(RVA = "0x6ACB00", Offset = "0x6ABB00", VA = "0x1806ACB00")]
	public void OnEnable()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000646")]
	[Cpp2IlInjected.Address(RVA = "0x6ACC30", Offset = "0x6ABC30", VA = "0x1806ACC30")]
	public void Awake()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000647")]
	[Cpp2IlInjected.Address(RVA = "0x6ACCD0", Offset = "0x6ABCD0", VA = "0x1806ACCD0", Slot = "6")]
	public void OnSubmit(BaseEventData eventData)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000648")]
	[Cpp2IlInjected.Address(RVA = "0x6ACCD0", Offset = "0x6ABCD0", VA = "0x1806ACCD0", Slot = "7")]
	public void OnPointerClick(PointerEventData eventData)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000649")]
	[Cpp2IlInjected.Address(RVA = "0x6ACD40", Offset = "0x6ABD40", VA = "0x1806ACD40")]
	public void Activate([Optional] string title, bool optionState = false)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600064A")]
	[Cpp2IlInjected.Address(RVA = "0x6ACCD0", Offset = "0x6ABCD0", VA = "0x1806ACCD0")]
	public void ChangeState()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600064B")]
	[Cpp2IlInjected.Address(RVA = "0x6ACDD0", Offset = "0x6ABDD0", VA = "0x1806ACDD0")]
	public void SetBool(bool state)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600064C")]
	[Cpp2IlInjected.Address(RVA = "0x6ACE30", Offset = "0x6ABE30", VA = "0x1806ACE30")]
	private void SetBoolGraphic()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600064D")]
	[Cpp2IlInjected.Address(RVA = "0x6ACE90", Offset = "0x6ABE90", VA = "0x1806ACE90")]
	private void SendEvents()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600064E")]
	[Cpp2IlInjected.Address(RVA = "0x6ACEB0", Offset = "0x6ABEB0", VA = "0x1806ACEB0")]
	public BoolUI()
	{
	}
}

using System.Runtime.CompilerServices;
using System.Runtime.InteropServices;
using Cpp2IlInjected;
using UnityEngine;
using UnityEngine.EventSystems;
using UnityEngine.UI;

[Cpp2IlInjected.Token(Token = "0x200013A")]
public class LevelOption : MonoBehaviour, ISubmitHandler, IEventSystemHandler
{
	[Cpp2IlInjected.Token(Token = "0x200013B")]
	public delegate void OptionChanged(bool optionState);

	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x40004E8")]
	public string BoolTrue;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x40004E9")]
	public string BoolFalse;

	[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
	[Cpp2IlInjected.Token(Token = "0x40004EA")]
	public string Title;

	[Cpp2IlInjected.FieldOffset(Offset = "0x30")]
	[Cpp2IlInjected.Token(Token = "0x40004EB")]
	public Button ThisButton;

	[Cpp2IlInjected.FieldOffset(Offset = "0x38")]
	[Cpp2IlInjected.Token(Token = "0x40004EC")]
	public Text TitleText;

	[Cpp2IlInjected.FieldOffset(Offset = "0x40")]
	[Cpp2IlInjected.Token(Token = "0x40004ED")]
	public Text BoolText;

	[Cpp2IlInjected.FieldOffset(Offset = "0x50")]
	[Cpp2IlInjected.Token(Token = "0x40004EF")]
	private bool _optionState;

	[Cpp2IlInjected.Token(Token = "0x1700009A")]
	public bool OptionsState
	{
		[Cpp2IlInjected.Token(Token = "0x600066F")]
		[Cpp2IlInjected.Address(RVA = "0x6AD960", Offset = "0x6AC960", VA = "0x1806AD960")]
		get
		{
			return default(bool);
		}
		[Cpp2IlInjected.Token(Token = "0x6000670")]
		[Cpp2IlInjected.Address(RVA = "0x6AD970", Offset = "0x6AC970", VA = "0x1806AD970")]
		set
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x1400000F")]
	public event OptionChanged OnChange
	{
		[Cpp2IlInjected.Token(Token = "0x600066C")]
		[Cpp2IlInjected.Address(RVA = "0x6AD780", Offset = "0x6AC780", VA = "0x1806AD780")]
		[CompilerGenerated]
		add
		{
		}
		[Cpp2IlInjected.Token(Token = "0x600066D")]
		[Cpp2IlInjected.Address(RVA = "0x6AD810", Offset = "0x6AC810", VA = "0x1806AD810")]
		[CompilerGenerated]
		remove
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x600066E")]
	[Cpp2IlInjected.Address(RVA = "0x6AD8A0", Offset = "0x6AC8A0", VA = "0x1806AD8A0")]
	public void OnEnable()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000671")]
	[Cpp2IlInjected.Address(RVA = "0x6AD9E0", Offset = "0x6AC9E0", VA = "0x1806AD9E0")]
	public void Activate([Optional] string title, bool optionState = false)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000672")]
	[Cpp2IlInjected.Address(RVA = "0x6ADA70", Offset = "0x6ACA70", VA = "0x1806ADA70", Slot = "4")]
	public void OnSubmit(BaseEventData eventData)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000673")]
	[Cpp2IlInjected.Address(RVA = "0x6ADAE0", Offset = "0x6ACAE0", VA = "0x1806ADAE0")]
	public void SetBool(bool state)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000674")]
	[Cpp2IlInjected.Address(RVA = "0x6ADB40", Offset = "0x6ACB40", VA = "0x1806ADB40")]
	private void SetBoolGraphic()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000675")]
	[Cpp2IlInjected.Address(RVA = "0x6ADBA0", Offset = "0x6ACBA0", VA = "0x1806ADBA0")]
	private void SendEvents()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000676")]
	[Cpp2IlInjected.Address(RVA = "0x6ADBC0", Offset = "0x6ACBC0", VA = "0x1806ADBC0")]
	public LevelOption()
	{
	}
}

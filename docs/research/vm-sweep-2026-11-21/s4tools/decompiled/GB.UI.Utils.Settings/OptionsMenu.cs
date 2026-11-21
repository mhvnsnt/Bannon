using Cpp2IlInjected;
using UnityEngine;
using UnityEngine.Events;

namespace GB.UI.Utils.Settings;

[Cpp2IlInjected.Token(Token = "0x2000755")]
public abstract class OptionsMenu : MonoBehaviour
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x400259B")]
	protected bool _preventReset;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x400259C")]
	[SerializeField]
	private UnityEvent OnAttemptedQuitNewSettings;

	[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
	[Cpp2IlInjected.Token(Token = "0x400259D")]
	[SerializeField]
	private UnityEvent OnAttemptQuitOldSettings;

	[Cpp2IlInjected.Token(Token = "0x6002CB3")]
	[Cpp2IlInjected.Address(RVA = "0x66E6D0", Offset = "0x66D6D0", VA = "0x18066E6D0")]
	public void OnEnable()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002CB4")]
	[Cpp2IlInjected.Address(RVA = "0x66E700", Offset = "0x66D700", VA = "0x18066E700")]
	public void QuitCheck()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002CB5")]
	[Cpp2IlInjected.Address(RVA = "0x66E750", Offset = "0x66D750", VA = "0x18066E750")]
	public void OnDisable()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002CB6")]
	[Cpp2IlInjected.Address(RVA = "0x3F90D0", Offset = "0x3F80D0", VA = "0x1803F90D0")]
	public void PreventReset()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002CB7")]
	[Cpp2IlInjected.Address(Slot = "4")]
	public abstract void SetupSettings();

	[Cpp2IlInjected.Token(Token = "0x6002CB8")]
	[Cpp2IlInjected.Address(Slot = "5")]
	public abstract void ApplySettings();

	[Cpp2IlInjected.Token(Token = "0x6002CB9")]
	[Cpp2IlInjected.Address(Slot = "6")]
	public abstract void RejectSettings();

	[Cpp2IlInjected.Token(Token = "0x6002CBA")]
	[Cpp2IlInjected.Address(Slot = "7")]
	public abstract bool HaveSettingsChanged();

	[Cpp2IlInjected.Token(Token = "0x6002CBB")]
	[Cpp2IlInjected.Address(RVA = "0x368500", Offset = "0x367500", VA = "0x180368500")]
	protected OptionsMenu()
	{
	}
}

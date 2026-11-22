using System;
using Cpp2IlInjected;
using UnityEngine;

namespace GB.Core.UI;

[Cpp2IlInjected.Token(Token = "0x20007AB")]
public class UIManager : MonoBehaviour
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x400270E")]
	private bool _spectatingUI;

	[Cpp2IlInjected.Token(Token = "0x400270F")]
	public static Action<bool> OnSpectatingUIChanged;

	[Cpp2IlInjected.FieldOffset(Offset = "0x19")]
	[Cpp2IlInjected.Token(Token = "0x4002710")]
	private bool _voipUI;

	[Cpp2IlInjected.Token(Token = "0x4002711")]
	public static Action<bool> OnVoipUIChanged;

	[Cpp2IlInjected.FieldOffset(Offset = "0x1C")]
	[Cpp2IlInjected.Token(Token = "0x4002712")]
	private int _pingUISetting;

	[Cpp2IlInjected.Token(Token = "0x4002713")]
	public static Action<int> OnPingUISettingChanged;

	[Cpp2IlInjected.Token(Token = "0x170004B6")]
	public bool SpectatingUI
	{
		[Cpp2IlInjected.Token(Token = "0x6002F07")]
		[Cpp2IlInjected.Address(RVA = "0x3B5280", Offset = "0x3B4280", VA = "0x1803B5280")]
		get
		{
			return default(bool);
		}
		[Cpp2IlInjected.Token(Token = "0x6002F08")]
		[Cpp2IlInjected.Address(RVA = "0x69D8C0", Offset = "0x69C8C0", VA = "0x18069D8C0")]
		set
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x170004B7")]
	public bool VoipUI
	{
		[Cpp2IlInjected.Token(Token = "0x6002F09")]
		[Cpp2IlInjected.Address(RVA = "0x375BE0", Offset = "0x374BE0", VA = "0x180375BE0")]
		get
		{
			return default(bool);
		}
		[Cpp2IlInjected.Token(Token = "0x6002F0A")]
		[Cpp2IlInjected.Address(RVA = "0x69D930", Offset = "0x69C930", VA = "0x18069D930")]
		set
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x170004B8")]
	public int PingUISetting
	{
		[Cpp2IlInjected.Token(Token = "0x6002F0B")]
		[Cpp2IlInjected.Address(RVA = "0x566E40", Offset = "0x565E40", VA = "0x180566E40")]
		get
		{
			return default(int);
		}
		[Cpp2IlInjected.Token(Token = "0x6002F0C")]
		[Cpp2IlInjected.Address(RVA = "0x69D9A0", Offset = "0x69C9A0", VA = "0x18069D9A0")]
		set
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x6002F06")]
	[Cpp2IlInjected.Address(RVA = "0x69D860", Offset = "0x69C860", VA = "0x18069D860")]
	[RuntimeInitializeOnLoadMethod(RuntimeInitializeLoadType.SubsystemRegistration)]
	private static void ResetStatics()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002F0D")]
	[Cpp2IlInjected.Address(RVA = "0x69DA20", Offset = "0x69CA20", VA = "0x18069DA20")]
	private void Awake()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002F0E")]
	[Cpp2IlInjected.Address(RVA = "0x69DB20", Offset = "0x69CB20", VA = "0x18069DB20")]
	private void OnDestroy()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002F0F")]
	[Cpp2IlInjected.Address(RVA = "0x69DBC0", Offset = "0x69CBC0", VA = "0x18069DBC0")]
	public void ResetSettings()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002F10")]
	[Cpp2IlInjected.Address(RVA = "0x69DC80", Offset = "0x69CC80", VA = "0x18069DC80")]
	public void LoadUISettings()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002F11")]
	[Cpp2IlInjected.Address(RVA = "0x69DE30", Offset = "0x69CE30", VA = "0x18069DE30")]
	public void SaveUISettings()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002F12")]
	[Cpp2IlInjected.Address(RVA = "0x69DF60", Offset = "0x69CF60", VA = "0x18069DF60")]
	public UIManager()
	{
	}
}

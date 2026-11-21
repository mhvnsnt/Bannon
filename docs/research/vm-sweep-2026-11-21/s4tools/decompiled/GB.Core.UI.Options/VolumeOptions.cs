using System;
using System.Runtime.CompilerServices;
using Cpp2IlInjected;
using TMPro;
using UnityEngine;
using UnityEngine.UI;

namespace GB.Core.UI.Options;

[Cpp2IlInjected.Token(Token = "0x20007B5")]
public class VolumeOptions : MonoBehaviour
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x400272C")]
	[SerializeField]
	private Selectable[] _voipSelectableSettings;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x400272D")]
	public TextMeshProUGUI textMaster;

	[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
	[Cpp2IlInjected.Token(Token = "0x400272E")]
	public TextMeshProUGUI textMusic;

	[Cpp2IlInjected.FieldOffset(Offset = "0x30")]
	[Cpp2IlInjected.Token(Token = "0x400272F")]
	public TextMeshProUGUI textInterface;

	[Cpp2IlInjected.FieldOffset(Offset = "0x38")]
	[Cpp2IlInjected.Token(Token = "0x4002730")]
	public TextMeshProUGUI textVocal;

	[Cpp2IlInjected.FieldOffset(Offset = "0x40")]
	[Cpp2IlInjected.Token(Token = "0x4002731")]
	public TextMeshProUGUI textSFX;

	[Cpp2IlInjected.FieldOffset(Offset = "0x48")]
	[Cpp2IlInjected.Token(Token = "0x4002732")]
	public TextMeshProUGUI textAmbiance;

	[Cpp2IlInjected.FieldOffset(Offset = "0x50")]
	[Cpp2IlInjected.Token(Token = "0x4002733")]
	public TextMeshProUGUI textVoipEnabled;

	[Cpp2IlInjected.FieldOffset(Offset = "0x58")]
	[Cpp2IlInjected.Token(Token = "0x4002734")]
	public TextMeshProUGUI textVoipLevels;

	[Cpp2IlInjected.FieldOffset(Offset = "0x60")]
	[Cpp2IlInjected.Token(Token = "0x4002735")]
	public TextMeshProUGUI textVoipGlobalMute;

	[Cpp2IlInjected.FieldOffset(Offset = "0x68")]
	[Cpp2IlInjected.Token(Token = "0x4002736")]
	public TextMeshProUGUI textVoipStyle;

	[Cpp2IlInjected.FieldOffset(Offset = "0x70")]
	[Cpp2IlInjected.Token(Token = "0x4002737")]
	public TextMeshProUGUI textVoipMic;

	[Cpp2IlInjected.FieldOffset(Offset = "0x78")]
	[Cpp2IlInjected.Token(Token = "0x4002738")]
	private float _masterVolume;

	[Cpp2IlInjected.FieldOffset(Offset = "0x7C")]
	[Cpp2IlInjected.Token(Token = "0x4002739")]
	private float _musicVolume;

	[Cpp2IlInjected.FieldOffset(Offset = "0x80")]
	[Cpp2IlInjected.Token(Token = "0x400273A")]
	private float _interfaceVolume;

	[Cpp2IlInjected.FieldOffset(Offset = "0x84")]
	[Cpp2IlInjected.Token(Token = "0x400273B")]
	private float _vocalVolume;

	[Cpp2IlInjected.FieldOffset(Offset = "0x88")]
	[Cpp2IlInjected.Token(Token = "0x400273C")]
	private float _sfxVolume;

	[Cpp2IlInjected.FieldOffset(Offset = "0x8C")]
	[Cpp2IlInjected.Token(Token = "0x400273D")]
	private float _ambianceVolume;

	[Cpp2IlInjected.FieldOffset(Offset = "0x90")]
	[Cpp2IlInjected.Token(Token = "0x400273E")]
	private bool _VoipEnabled;

	[Cpp2IlInjected.FieldOffset(Offset = "0x94")]
	[Cpp2IlInjected.Token(Token = "0x400273F")]
	private float _VoipVolume;

	[Cpp2IlInjected.FieldOffset(Offset = "0x98")]
	[Cpp2IlInjected.Token(Token = "0x4002740")]
	private bool _VoipMuteAll;

	[Cpp2IlInjected.FieldOffset(Offset = "0xA0")]
	[Cpp2IlInjected.Token(Token = "0x4002741")]
	private GlobalManager globalManager;

	[Cpp2IlInjected.FieldOffset(Offset = "0xA8")]
	[Cpp2IlInjected.Token(Token = "0x4002743")]
	private string[] _cachedTextSetting;

	[Cpp2IlInjected.Token(Token = "0x1400008C")]
	public static event Action OnVolumeSettingsChanged
	{
		[Cpp2IlInjected.Token(Token = "0x6002F2A")]
		[Cpp2IlInjected.Address(RVA = "0x6BDA40", Offset = "0x6BCA40", VA = "0x1806BDA40")]
		[CompilerGenerated]
		add
		{
		}
		[Cpp2IlInjected.Token(Token = "0x6002F2B")]
		[Cpp2IlInjected.Address(RVA = "0x6BDAF0", Offset = "0x6BCAF0", VA = "0x1806BDAF0")]
		[CompilerGenerated]
		remove
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x6002F29")]
	[Cpp2IlInjected.Address(RVA = "0x6BDA00", Offset = "0x6BCA00", VA = "0x1806BDA00")]
	[RuntimeInitializeOnLoadMethod(RuntimeInitializeLoadType.SubsystemRegistration)]
	private static void ResetStatics()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002F2C")]
	[Cpp2IlInjected.Address(RVA = "0x6BDBA0", Offset = "0x6BCBA0", VA = "0x1806BDBA0")]
	private void Awake()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002F2D")]
	[Cpp2IlInjected.Address(RVA = "0x6BDF70", Offset = "0x6BCF70", VA = "0x1806BDF70")]
	public void OnEnable()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002F2E")]
	[Cpp2IlInjected.Address(RVA = "0x6BDFE0", Offset = "0x6BCFE0", VA = "0x1806BDFE0")]
	public void RefreshButtons()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002F2F")]
	[Cpp2IlInjected.Address(RVA = "0x6BE820", Offset = "0x6BD820", VA = "0x1806BE820")]
	public void ChangeMaster(float amount)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002F30")]
	[Cpp2IlInjected.Address(RVA = "0x6BE990", Offset = "0x6BD990", VA = "0x1806BE990")]
	public void ChangeMusic(float amount)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002F31")]
	[Cpp2IlInjected.Address(RVA = "0x6BEB00", Offset = "0x6BDB00", VA = "0x1806BEB00")]
	public void ChangeInterface(float amount)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002F32")]
	[Cpp2IlInjected.Address(RVA = "0x6BEC70", Offset = "0x6BDC70", VA = "0x1806BEC70")]
	public void ChangeVocal(float amount)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002F33")]
	[Cpp2IlInjected.Address(RVA = "0x6BEDE0", Offset = "0x6BDDE0", VA = "0x1806BEDE0")]
	public void ChangeSFX(float amount)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002F34")]
	[Cpp2IlInjected.Address(RVA = "0x6BEF50", Offset = "0x6BDF50", VA = "0x1806BEF50")]
	public void ChangeAmbiance(float amount)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002F35")]
	[Cpp2IlInjected.Address(RVA = "0x6BF0C0", Offset = "0x6BE0C0", VA = "0x1806BF0C0")]
	public void ChangeVoipToggle()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002F36")]
	[Cpp2IlInjected.Address(RVA = "0x6BF320", Offset = "0x6BE320", VA = "0x1806BF320")]
	public void ChangeVoipVolume(float amount)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002F37")]
	[Cpp2IlInjected.Address(RVA = "0x6BF580", Offset = "0x6BE580", VA = "0x1806BF580")]
	public void ChangeVoipMuteToggle()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002F38")]
	[Cpp2IlInjected.Address(RVA = "0x6BF740", Offset = "0x6BE740", VA = "0x1806BF740")]
	public void StoreOld()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002F39")]
	[Cpp2IlInjected.Address(RVA = "0x6BF960", Offset = "0x6BE960", VA = "0x1806BF960")]
	public void Cancel()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002F3A")]
	[Cpp2IlInjected.Address(RVA = "0x6BFB90", Offset = "0x6BEB90", VA = "0x1806BFB90")]
	public void Save()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002F3B")]
	[Cpp2IlInjected.Address(RVA = "0x6BFC00", Offset = "0x6BEC00", VA = "0x1806BFC00")]
	public void SetVoipButtons(bool interactable)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002F3C")]
	[Cpp2IlInjected.Address(RVA = "0x368500", Offset = "0x367500", VA = "0x180368500")]
	public VolumeOptions()
	{
	}
}

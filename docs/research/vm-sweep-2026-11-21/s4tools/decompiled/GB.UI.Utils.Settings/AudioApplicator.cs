using Cpp2IlInjected;
using UnityEngine;

namespace GB.UI.Utils.Settings;

[Cpp2IlInjected.Token(Token = "0x2000751")]
public class AudioApplicator : OptionsMenu
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x30")]
	[Cpp2IlInjected.Token(Token = "0x400255E")]
	[SerializeField]
	private IntSliderOptionHandler masterVolumeRef;

	[Cpp2IlInjected.FieldOffset(Offset = "0x38")]
	[Cpp2IlInjected.Token(Token = "0x400255F")]
	[SerializeField]
	private IntSliderOptionHandler musicVolumeRef;

	[Cpp2IlInjected.FieldOffset(Offset = "0x40")]
	[Cpp2IlInjected.Token(Token = "0x4002560")]
	[SerializeField]
	private IntSliderOptionHandler interfaceVolumeRef;

	[Cpp2IlInjected.FieldOffset(Offset = "0x48")]
	[Cpp2IlInjected.Token(Token = "0x4002561")]
	[SerializeField]
	private IntSliderOptionHandler charactersVolumeRef;

	[Cpp2IlInjected.FieldOffset(Offset = "0x50")]
	[Cpp2IlInjected.Token(Token = "0x4002562")]
	[SerializeField]
	private IntSliderOptionHandler physicsVolumeRef;

	[Cpp2IlInjected.FieldOffset(Offset = "0x58")]
	[Cpp2IlInjected.Token(Token = "0x4002563")]
	[SerializeField]
	private IntSliderOptionHandler ambienceVolumeRef;

	[Cpp2IlInjected.FieldOffset(Offset = "0x60")]
	[Cpp2IlInjected.Token(Token = "0x4002564")]
	[SerializeField]
	private BoolOptionHandler voipEnabledRef;

	[Cpp2IlInjected.FieldOffset(Offset = "0x68")]
	[Cpp2IlInjected.Token(Token = "0x4002565")]
	[SerializeField]
	private IntSliderOptionHandler incomingVoipVolumeRef;

	[Cpp2IlInjected.FieldOffset(Offset = "0x70")]
	[Cpp2IlInjected.Token(Token = "0x4002566")]
	[SerializeField]
	private IntOptionHandler broadcastStyleRef;

	[Cpp2IlInjected.FieldOffset(Offset = "0x78")]
	[Cpp2IlInjected.Token(Token = "0x4002567")]
	[SerializeField]
	private BoolOptionHandler voipMuteRef;

	[Cpp2IlInjected.FieldOffset(Offset = "0x80")]
	[Cpp2IlInjected.Token(Token = "0x4002568")]
	private float tempMasterVolume;

	[Cpp2IlInjected.FieldOffset(Offset = "0x84")]
	[Cpp2IlInjected.Token(Token = "0x4002569")]
	private float tempMusicVolume;

	[Cpp2IlInjected.FieldOffset(Offset = "0x88")]
	[Cpp2IlInjected.Token(Token = "0x400256A")]
	private float tempInterfaceVolume;

	[Cpp2IlInjected.FieldOffset(Offset = "0x8C")]
	[Cpp2IlInjected.Token(Token = "0x400256B")]
	private float tempCharactersVolume;

	[Cpp2IlInjected.FieldOffset(Offset = "0x90")]
	[Cpp2IlInjected.Token(Token = "0x400256C")]
	private float tempPhysicsVolume;

	[Cpp2IlInjected.FieldOffset(Offset = "0x94")]
	[Cpp2IlInjected.Token(Token = "0x400256D")]
	private float tempAmbienceVolume;

	[Cpp2IlInjected.FieldOffset(Offset = "0x98")]
	[Cpp2IlInjected.Token(Token = "0x400256E")]
	private bool tempVoipEnabled;

	[Cpp2IlInjected.FieldOffset(Offset = "0x9C")]
	[Cpp2IlInjected.Token(Token = "0x400256F")]
	private float tempVoipVolume;

	[Cpp2IlInjected.FieldOffset(Offset = "0xA0")]
	[Cpp2IlInjected.Token(Token = "0x4002570")]
	private bool tempVoipMute;

	[Cpp2IlInjected.FieldOffset(Offset = "0xA1")]
	[Cpp2IlInjected.Token(Token = "0x4002571")]
	private bool _setup;

	[Cpp2IlInjected.Token(Token = "0x6002C8D")]
	[Cpp2IlInjected.Address(RVA = "0x66B320", Offset = "0x66A320", VA = "0x18066B320")]
	public void UpdateMasterVolume(int volume)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002C8E")]
	[Cpp2IlInjected.Address(RVA = "0x66B4A0", Offset = "0x66A4A0", VA = "0x18066B4A0")]
	public void UpdateMusicVolume(int volume)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002C8F")]
	[Cpp2IlInjected.Address(RVA = "0x66B620", Offset = "0x66A620", VA = "0x18066B620")]
	public void UpdateInterfaceVolume(int volume)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002C90")]
	[Cpp2IlInjected.Address(RVA = "0x66B7A0", Offset = "0x66A7A0", VA = "0x18066B7A0")]
	public void UpdateCharactersVolume(int volume)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002C91")]
	[Cpp2IlInjected.Address(RVA = "0x66B920", Offset = "0x66A920", VA = "0x18066B920")]
	public void UpdatePhysicsVolume(int volume)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002C92")]
	[Cpp2IlInjected.Address(RVA = "0x66BAA0", Offset = "0x66AAA0", VA = "0x18066BAA0")]
	public void UpdateAmbienceVolume(int volume)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002C93")]
	[Cpp2IlInjected.Address(RVA = "0x66BC20", Offset = "0x66AC20", VA = "0x18066BC20")]
	public void UpdateVoipEnabled(bool enabled)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002C94")]
	[Cpp2IlInjected.Address(RVA = "0x66BCC0", Offset = "0x66ACC0", VA = "0x18066BCC0")]
	public void UpdateUpdateVoipVolume(int volume)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002C95")]
	[Cpp2IlInjected.Address(RVA = "0x66BE90", Offset = "0x66AE90", VA = "0x18066BE90")]
	public void UpdateConnectionMute(bool enabled)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002C96")]
	[Cpp2IlInjected.Address(RVA = "0x66BF30", Offset = "0x66AF30", VA = "0x18066BF30", Slot = "4")]
	public override void SetupSettings()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002C97")]
	[Cpp2IlInjected.Address(RVA = "0x66C550", Offset = "0x66B550", VA = "0x18066C550", Slot = "5")]
	public override void ApplySettings()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002C98")]
	[Cpp2IlInjected.Address(RVA = "0x66C760", Offset = "0x66B760", VA = "0x18066C760", Slot = "6")]
	public override void RejectSettings()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002C99")]
	[Cpp2IlInjected.Address(RVA = "0x66C990", Offset = "0x66B990", VA = "0x18066C990", Slot = "7")]
	public override bool HaveSettingsChanged()
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x6002C9A")]
	[Cpp2IlInjected.Address(RVA = "0x368500", Offset = "0x367500", VA = "0x180368500")]
	public AudioApplicator()
	{
	}
}

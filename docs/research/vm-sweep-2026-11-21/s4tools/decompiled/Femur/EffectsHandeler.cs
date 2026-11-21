using Cpp2IlInjected;
using UnityEngine;
using UnityEngine.Audio;
using UnityEngine.Networking;

namespace Femur;

[Cpp2IlInjected.Token(Token = "0x200034E")]
public class EffectsHandeler : NetworkBehaviour
{
	[Cpp2IlInjected.Token(Token = "0x200034F")]
	public enum SoundType
	{
		[Cpp2IlInjected.Token(Token = "0x40012EF")]
		Hurt,
		[Cpp2IlInjected.Token(Token = "0x40012F0")]
		KO,
		[Cpp2IlInjected.Token(Token = "0x40012F1")]
		Death,
		[Cpp2IlInjected.Token(Token = "0x40012F2")]
		LightImpactFoot,
		[Cpp2IlInjected.Token(Token = "0x40012F3")]
		HeavyImpactFoot,
		[Cpp2IlInjected.Token(Token = "0x40012F4")]
		LightImpactLimb,
		[Cpp2IlInjected.Token(Token = "0x40012F5")]
		HeavyImpactLimb,
		[Cpp2IlInjected.Token(Token = "0x40012F6")]
		LightImpactBody,
		[Cpp2IlInjected.Token(Token = "0x40012F7")]
		HeavyImpactBody,
		[Cpp2IlInjected.Token(Token = "0x40012F8")]
		LightImpactHead,
		[Cpp2IlInjected.Token(Token = "0x40012F9")]
		HeavyImpactHead,
		[Cpp2IlInjected.Token(Token = "0x40012FA")]
		Drag,
		[Cpp2IlInjected.Token(Token = "0x40012FB")]
		GrabEnter,
		[Cpp2IlInjected.Token(Token = "0x40012FC")]
		GrabExit,
		[Cpp2IlInjected.Token(Token = "0x40012FD")]
		HitGround,
		[Cpp2IlInjected.Token(Token = "0x40012FE")]
		ArmSwing,
		[Cpp2IlInjected.Token(Token = "0x40012FF")]
		Jump
	}

	[Cpp2IlInjected.Token(Token = "0x2000350")]
	public enum VoiceType
	{
		[Cpp2IlInjected.Token(Token = "0x4001301")]
		DeathDefault,
		[Cpp2IlInjected.Token(Token = "0x4001302")]
		DeathFalling,
		[Cpp2IlInjected.Token(Token = "0x4001303")]
		Knockout,
		[Cpp2IlInjected.Token(Token = "0x4001304")]
		Laugh,
		[Cpp2IlInjected.Token(Token = "0x4001305")]
		NieNie,
		[Cpp2IlInjected.Token(Token = "0x4001306")]
		UU,
		[Cpp2IlInjected.Token(Token = "0x4001307")]
		Mungy,
		[Cpp2IlInjected.Token(Token = "0x4001308")]
		BudBud,
		[Cpp2IlInjected.Token(Token = "0x4001309")]
		Meh,
		[Cpp2IlInjected.Token(Token = "0x400130A")]
		Exert,
		[Cpp2IlInjected.Token(Token = "0x400130B")]
		Victory,
		[Cpp2IlInjected.Token(Token = "0x400130C")]
		Vert,
		[Cpp2IlInjected.Token(Token = "0x400130D")]
		Da,
		[Cpp2IlInjected.Token(Token = "0x400130E")]
		Dee,
		[Cpp2IlInjected.Token(Token = "0x400130F")]
		Doh
	}

	[Cpp2IlInjected.FieldOffset(Offset = "0x30")]
	[Cpp2IlInjected.Token(Token = "0x40012D3")]
	[HideInInspector]
	public Transform localTransform;

	[Cpp2IlInjected.FieldOffset(Offset = "0x38")]
	[Cpp2IlInjected.Token(Token = "0x40012D4")]
	[HideInInspector]
	public Actor actor;

	[Cpp2IlInjected.FieldOffset(Offset = "0x40")]
	[Cpp2IlInjected.Token(Token = "0x40012D5")]
	[HideInInspector]
	public float blink;

	[Cpp2IlInjected.FieldOffset(Offset = "0x44")]
	[Cpp2IlInjected.Token(Token = "0x40012D6")]
	[HideInInspector]
	public float blinkDelay;

	[Cpp2IlInjected.FieldOffset(Offset = "0x48")]
	[Cpp2IlInjected.Token(Token = "0x40012D7")]
	[HideInInspector]
	public SkinnedMeshRenderer headMesh;

	[Cpp2IlInjected.FieldOffset(Offset = "0x50")]
	[Cpp2IlInjected.Token(Token = "0x40012D8")]
	public AudioClip[] lightImpactFootSound;

	[Cpp2IlInjected.FieldOffset(Offset = "0x58")]
	[Cpp2IlInjected.Token(Token = "0x40012D9")]
	public AudioClip[] heavyImpactFootSound;

	[Cpp2IlInjected.FieldOffset(Offset = "0x60")]
	[Cpp2IlInjected.Token(Token = "0x40012DA")]
	public AudioClip[] lightImpactLimbSound;

	[Cpp2IlInjected.FieldOffset(Offset = "0x68")]
	[Cpp2IlInjected.Token(Token = "0x40012DB")]
	public AudioClip[] heavyImpactLimbSound;

	[Cpp2IlInjected.FieldOffset(Offset = "0x70")]
	[Cpp2IlInjected.Token(Token = "0x40012DC")]
	public AudioClip[] lightImpactBodySound;

	[Cpp2IlInjected.FieldOffset(Offset = "0x78")]
	[Cpp2IlInjected.Token(Token = "0x40012DD")]
	public AudioClip[] heavyImpactBodySound;

	[Cpp2IlInjected.FieldOffset(Offset = "0x80")]
	[Cpp2IlInjected.Token(Token = "0x40012DE")]
	public AudioClip[] lightImpactHeadSound;

	[Cpp2IlInjected.FieldOffset(Offset = "0x88")]
	[Cpp2IlInjected.Token(Token = "0x40012DF")]
	public AudioClip[] heavyImpactHeadSound;

	[Cpp2IlInjected.FieldOffset(Offset = "0x90")]
	[Cpp2IlInjected.Token(Token = "0x40012E0")]
	public AudioClip[] hitGroundSound;

	[Cpp2IlInjected.FieldOffset(Offset = "0x98")]
	[Cpp2IlInjected.Token(Token = "0x40012E1")]
	public AudioClip[] grabEnterSound;

	[Cpp2IlInjected.FieldOffset(Offset = "0xA0")]
	[Cpp2IlInjected.Token(Token = "0x40012E2")]
	public AudioClip[] grabExitSound;

	[Cpp2IlInjected.FieldOffset(Offset = "0xA8")]
	[Cpp2IlInjected.Token(Token = "0x40012E3")]
	public AudioClip jumpSound;

	[Cpp2IlInjected.FieldOffset(Offset = "0xB0")]
	[Cpp2IlInjected.Token(Token = "0x40012E4")]
	public AudioClip[] dragSound;

	[Cpp2IlInjected.FieldOffset(Offset = "0xB8")]
	[Cpp2IlInjected.Token(Token = "0x40012E5")]
	private float audioDelay;

	[Cpp2IlInjected.FieldOffset(Offset = "0xC0")]
	[Cpp2IlInjected.Token(Token = "0x40012E6")]
	public AudioClip[] armSwingSound;

	[Cpp2IlInjected.FieldOffset(Offset = "0xC8")]
	[Cpp2IlInjected.Token(Token = "0x40012E7")]
	public AudioClip[] koSound;

	[Cpp2IlInjected.FieldOffset(Offset = "0xD0")]
	[Cpp2IlInjected.Token(Token = "0x40012E8")]
	public AudioClip[] deathSound;

	[Cpp2IlInjected.FieldOffset(Offset = "0xD8")]
	[Cpp2IlInjected.Token(Token = "0x40012E9")]
	private bool talking;

	[Cpp2IlInjected.FieldOffset(Offset = "0xE0")]
	[Cpp2IlInjected.Token(Token = "0x40012EA")]
	public AudioMixerGroup physicalAudioMixerGroup;

	[Cpp2IlInjected.FieldOffset(Offset = "0xE8")]
	[Cpp2IlInjected.Token(Token = "0x40012EB")]
	public AudioMixerGroup vocalsAudioMixerGroup;

	[Cpp2IlInjected.Token(Token = "0x40012EC")]
	private static int kRpcRpcClientAudioEvent;

	[Cpp2IlInjected.Token(Token = "0x40012ED")]
	private static int kRpcRpcVoiceBox;

	[Cpp2IlInjected.Token(Token = "0x6001161")]
	[Cpp2IlInjected.Address(RVA = "0x462FD0", Offset = "0x461FD0", VA = "0x180462FD0")]
	private void Update()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001162")]
	[Cpp2IlInjected.Address(RVA = "0x463050", Offset = "0x462050", VA = "0x180463050")]
	private void Start()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001163")]
	[Cpp2IlInjected.Address(RVA = "0x4631F0", Offset = "0x4621F0", VA = "0x1804631F0")]
	public void UpdateFaceState()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001164")]
	[Cpp2IlInjected.Address(RVA = "0x463610", Offset = "0x462610", VA = "0x180463610")]
	[ClientRpc(channel = 0)]
	public void RpcClientAudioEvent(SoundType soundType, Vector3 position, float pitch, float volume)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001165")]
	[Cpp2IlInjected.Address(RVA = "0x463650", Offset = "0x462650", VA = "0x180463650")]
	public void AudioEvent(SoundType soundType, Vector3 position, float pitch, float volume)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001166")]
	[Cpp2IlInjected.Address(RVA = "0x463F00", Offset = "0x462F00", VA = "0x180463F00")]
	public void Laugh()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001167")]
	[Cpp2IlInjected.Address(RVA = "0x463F10", Offset = "0x462F10", VA = "0x180463F10")]
	public void NieNie()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001168")]
	[Cpp2IlInjected.Address(RVA = "0x463F20", Offset = "0x462F20", VA = "0x180463F20")]
	public void UU()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001169")]
	[Cpp2IlInjected.Address(RVA = "0x463F30", Offset = "0x462F30", VA = "0x180463F30")]
	public void Meh()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600116A")]
	[Cpp2IlInjected.Address(RVA = "0x463F40", Offset = "0x462F40", VA = "0x180463F40")]
	public void Mungy()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600116B")]
	[Cpp2IlInjected.Address(RVA = "0x463F50", Offset = "0x462F50", VA = "0x180463F50")]
	public void Vert()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600116C")]
	[Cpp2IlInjected.Address(RVA = "0x463F60", Offset = "0x462F60", VA = "0x180463F60")]
	public void Da()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600116D")]
	[Cpp2IlInjected.Address(RVA = "0x463F70", Offset = "0x462F70", VA = "0x180463F70")]
	public void Dee()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600116E")]
	[Cpp2IlInjected.Address(RVA = "0x463F80", Offset = "0x462F80", VA = "0x180463F80")]
	public void Doh()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600116F")]
	[Cpp2IlInjected.Address(RVA = "0x463F90", Offset = "0x462F90", VA = "0x180463F90")]
	public void BudBud()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001170")]
	[Cpp2IlInjected.Address(RVA = "0x463FA0", Offset = "0x462FA0", VA = "0x180463FA0")]
	[ClientRpc]
	private void RpcVoiceBox(VoiceType voiceType, bool force)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001171")]
	[Cpp2IlInjected.Address(RVA = "0x463FB0", Offset = "0x462FB0", VA = "0x180463FB0")]
	public void VoiceBox(VoiceType voiceType, bool force = false)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001172")]
	[Cpp2IlInjected.Address(RVA = "0x466610", Offset = "0x465610", VA = "0x180466610")]
	public void ResetVoiceBoxTag()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001173")]
	[Cpp2IlInjected.Address(RVA = "0x4666A0", Offset = "0x4656A0", VA = "0x1804666A0")]
	private void OnDisable()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001174")]
	[Cpp2IlInjected.Address(RVA = "0x466730", Offset = "0x465730", VA = "0x180466730")]
	public void UnlockVoiceBox()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001175")]
	[Cpp2IlInjected.Address(RVA = "0x466740", Offset = "0x465740", VA = "0x180466740")]
	public EffectsHandeler()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001176")]
	[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40")]
	private void UNetVersion()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001177")]
	[Cpp2IlInjected.Address(RVA = "0x4667B0", Offset = "0x4657B0", VA = "0x1804667B0")]
	protected static void InvokeRpcRpcClientAudioEvent(NetworkBehaviour obj, NetworkReader reader)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001178")]
	[Cpp2IlInjected.Address(RVA = "0x4669B0", Offset = "0x4659B0", VA = "0x1804669B0")]
	protected static void InvokeRpcRpcVoiceBox(NetworkBehaviour obj, NetworkReader reader)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001179")]
	[Cpp2IlInjected.Address(RVA = "0x466B20", Offset = "0x465B20", VA = "0x180466B20")]
	public void CallRpcClientAudioEvent(SoundType soundType, Vector3 position, float pitch, float volume)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600117A")]
	[Cpp2IlInjected.Address(RVA = "0x466E00", Offset = "0x465E00", VA = "0x180466E00")]
	public void CallRpcVoiceBox(VoiceType voiceType, bool force)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600117B")]
	[Cpp2IlInjected.Address(RVA = "0x467080", Offset = "0x466080", VA = "0x180467080")]
	static EffectsHandeler()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600117C")]
	[Cpp2IlInjected.Address(RVA = "0x4672A0", Offset = "0x4662A0", VA = "0x1804672A0", Slot = "8")]
	public override bool OnSerialize(NetworkWriter writer, bool forceAll)
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x600117D")]
	[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40", Slot = "9")]
	public override void OnDeserialize(NetworkReader reader, bool initialState)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600117E")]
	[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40", Slot = "10")]
	public override void PreStartClient()
	{
	}
}

using Audio;
using CoreNet.Messaging.Messages;
using Cpp2IlInjected;
using UnityEngine;
using UnityEngine.Networking;

[Cpp2IlInjected.Token(Token = "0x20000C4")]
public class ActorDeathAudio : MonoBehaviour
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x4000295")]
	private AudioMixerController.MixerSnapshot[] mSnapshots;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x4000296")]
	private float lastWarpTime;

	[Cpp2IlInjected.FieldOffset(Offset = "0x24")]
	[Cpp2IlInjected.Token(Token = "0x4000297")]
	private int currentKOSound;

	[Cpp2IlInjected.Token(Token = "0x60003EA")]
	[Cpp2IlInjected.Address(RVA = "0x3F75D0", Offset = "0x3F65D0", VA = "0x1803F75D0")]
	private void Start()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60003EB")]
	[Cpp2IlInjected.Address(RVA = "0x3F78A0", Offset = "0x3F68A0", VA = "0x1803F78A0")]
	public void RegisterForNetworkEvents()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60003EC")]
	[Cpp2IlInjected.Address(RVA = "0x3F7950", Offset = "0x3F6950", VA = "0x1803F7950")]
	private void OnDestroy()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60003ED")]
	[Cpp2IlInjected.Address(RVA = "0x3F7A80", Offset = "0x3F6A80", VA = "0x1803F7A80")]
	private void OnClientStarted()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60003EE")]
	[Cpp2IlInjected.Address(RVA = "0x3F7B30", Offset = "0x3F6B30", VA = "0x1803F7B30")]
	private void OnBeastDeath(NetBoolMessage message, NetworkConnection conn)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60003EF")]
	[Cpp2IlInjected.Address(RVA = "0x3F8130", Offset = "0x3F7130", VA = "0x1803F8130")]
	public ActorDeathAudio()
	{
	}
}

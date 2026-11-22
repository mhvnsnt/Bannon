using Audio;
using CS.CorePlatform;
using Cpp2IlInjected;
using GB.Platform.Lobby.Messages;
using UnityEngine;

[Cpp2IlInjected.Token(Token = "0x20001EF")]
public class LobbyAudio : MonoBehaviour
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x400085D")]
	public AudioMixerController.MixerGroup mixerGroup;

	[Cpp2IlInjected.Token(Token = "0x400085E")]
	private static LobbyAudio instance;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x400085F")]
	private AudioMessage _messageData;

	[Cpp2IlInjected.Token(Token = "0x170000EC")]
	public static LobbyAudio Instance
	{
		[Cpp2IlInjected.Token(Token = "0x6000A04")]
		[Cpp2IlInjected.Address(RVA = "0x758550", Offset = "0x757550", VA = "0x180758550")]
		get
		{
			return null;
		}
	}

	[Cpp2IlInjected.Token(Token = "0x6000A03")]
	[Cpp2IlInjected.Address(RVA = "0x758510", Offset = "0x757510", VA = "0x180758510")]
	[RuntimeInitializeOnLoadMethod(RuntimeInitializeLoadType.SubsystemRegistration)]
	private static void ResetStatics()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000A05")]
	[Cpp2IlInjected.Address(RVA = "0x758590", Offset = "0x757590", VA = "0x180758590")]
	private void Awake()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000A06")]
	[Cpp2IlInjected.Address(RVA = "0x758660", Offset = "0x757660", VA = "0x180758660")]
	private void RecievedNotification(BaseUserInfo arg1, AudioMessage arg2)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000A07")]
	[Cpp2IlInjected.Address(RVA = "0x7587B0", Offset = "0x7577B0", VA = "0x1807587B0")]
	private void OnDestroy()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000A08")]
	[Cpp2IlInjected.Address(RVA = "0x758860", Offset = "0x757860", VA = "0x180758860")]
	public void PlayAudioClip(string clipName, bool broadcastToLobby)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000A09")]
	[Cpp2IlInjected.Address(RVA = "0x758BB0", Offset = "0x757BB0", VA = "0x180758BB0")]
	public LobbyAudio()
	{
	}
}

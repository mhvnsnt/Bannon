using System.Runtime.CompilerServices;
using CoreNet.Components;
using CoreNet.Messaging;
using Cpp2IlInjected;
using GB.Networking.Messaging.Messages;

namespace GB.Networking.Components.Client;

[Cpp2IlInjected.Token(Token = "0x2000867")]
internal class GBClientAudioTrigger : NetComponent
{
	[Cpp2IlInjected.Token(Token = "0x2000868")]
	public delegate void MessageEventDel(NetServerMessage message);

	[Cpp2IlInjected.Token(Token = "0x140000A0")]
	public static event MessageEventDel OnMessageReceived
	{
		[Cpp2IlInjected.Token(Token = "0x6003322")]
		[Cpp2IlInjected.Address(RVA = "0x702050", Offset = "0x701050", VA = "0x180702050")]
		[CompilerGenerated]
		add
		{
		}
		[Cpp2IlInjected.Token(Token = "0x6003323")]
		[Cpp2IlInjected.Address(RVA = "0x702100", Offset = "0x701100", VA = "0x180702100")]
		[CompilerGenerated]
		remove
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x6003324")]
	[Cpp2IlInjected.Address(RVA = "0x7021B0", Offset = "0x7011B0", VA = "0x1807021B0")]
	private void Start()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6003325")]
	[Cpp2IlInjected.Address(RVA = "0x7022E0", Offset = "0x7012E0", VA = "0x1807022E0")]
	public static void FlushEvents()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6003326")]
	[Cpp2IlInjected.Address(RVA = "0x702320", Offset = "0x701320", VA = "0x180702320")]
	private NetMessenger.MessageCallback<NetServerMessage> OnServerMessageReceived()
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x6003327")]
	[Cpp2IlInjected.Address(RVA = "0x368500", Offset = "0x367500", VA = "0x180368500")]
	public GBClientAudioTrigger()
	{
	}
}

using System.Runtime.CompilerServices;
using CoreNet.Components;
using CoreNet.Messaging;
using Cpp2IlInjected;
using GB.Networking.Messaging.Messages;

namespace GB.Networking.Components.Client;

[Cpp2IlInjected.Token(Token = "0x200087B")]
internal class GBClientTextMessage : NetComponent
{
	[Cpp2IlInjected.Token(Token = "0x200087C")]
	public delegate void MessageEventDel(NetServerMessage message);

	[Cpp2IlInjected.Token(Token = "0x140000A8")]
	public static event MessageEventDel OnMessageReceived
	{
		[Cpp2IlInjected.Token(Token = "0x60033B9")]
		[Cpp2IlInjected.Address(RVA = "0x70C090", Offset = "0x70B090", VA = "0x18070C090")]
		[CompilerGenerated]
		add
		{
		}
		[Cpp2IlInjected.Token(Token = "0x60033BA")]
		[Cpp2IlInjected.Address(RVA = "0x70C140", Offset = "0x70B140", VA = "0x18070C140")]
		[CompilerGenerated]
		remove
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x60033BB")]
	[Cpp2IlInjected.Address(RVA = "0x70C1F0", Offset = "0x70B1F0", VA = "0x18070C1F0")]
	private void Start()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60033BC")]
	[Cpp2IlInjected.Address(RVA = "0x70C320", Offset = "0x70B320", VA = "0x18070C320")]
	public static void FlushEvents()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60033BD")]
	[Cpp2IlInjected.Address(RVA = "0x70C360", Offset = "0x70B360", VA = "0x18070C360")]
	private NetMessenger.MessageCallback<NetServerMessage> OnServerMessageReceived()
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x60033BE")]
	[Cpp2IlInjected.Address(RVA = "0x368500", Offset = "0x367500", VA = "0x180368500")]
	public GBClientTextMessage()
	{
	}
}

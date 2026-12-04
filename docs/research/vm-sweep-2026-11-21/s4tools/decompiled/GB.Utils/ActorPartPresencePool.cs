using Cpp2IlInjected;

namespace GB.Utils;

[Cpp2IlInjected.Token(Token = "0x20007D7")]
internal static class ActorPartPresencePool
{
	[Cpp2IlInjected.Token(Token = "0x40027F0")]
	private static readonly Pool<ActorPartPresence> Pool;

	[Cpp2IlInjected.Token(Token = "0x6003037")]
	[Cpp2IlInjected.Address(RVA = "0x6D5970", Offset = "0x6D4970", VA = "0x1806D5970")]
	public static ActorPartPresence GetActorPartPresence()
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x6003038")]
	[Cpp2IlInjected.Address(RVA = "0x6D5AB0", Offset = "0x6D4AB0", VA = "0x1806D5AB0")]
	public static void Recycle(ActorPartPresence writer)
	{
	}
}

using Cpp2IlInjected;
using UnityEngine.Networking;

namespace CoreNet.Messaging.Messages;

[Cpp2IlInjected.Token(Token = "0x20003ED")]
public class NetSceneMessage : MessageBase
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x10")]
	[Cpp2IlInjected.Token(Token = "0x40015A9")]
	public string SceneName;

	[Cpp2IlInjected.Token(Token = "0x6001506")]
	[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40")]
	public NetSceneMessage()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001507")]
	[Cpp2IlInjected.Address(RVA = "0x385220", Offset = "0x384220", VA = "0x180385220")]
	public NetSceneMessage(string sceneName)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001508")]
	[Cpp2IlInjected.Address(RVA = "0x492360", Offset = "0x491360", VA = "0x180492360", Slot = "5")]
	public override void Serialize(NetworkWriter writer)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001509")]
	[Cpp2IlInjected.Address(RVA = "0x492390", Offset = "0x491390", VA = "0x180492390", Slot = "4")]
	public override void Deserialize(NetworkReader reader)
	{
	}
}

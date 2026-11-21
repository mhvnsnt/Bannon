using System.Collections.Generic;
using CS.CorePlatform;
using Cpp2IlInjected;
using UnityEngine.Networking;

namespace GB.Networking.Messages;

[Cpp2IlInjected.Token(Token = "0x2000856")]
public class NetAchievementMessage : MessageBase
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x10")]
	[Cpp2IlInjected.Token(Token = "0x40029C9")]
	public List<BaseUserInfo> users;

	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x40029CA")]
	public string achievementCode;

	[Cpp2IlInjected.Token(Token = "0x17000531")]
	public bool WorthSending
	{
		[Cpp2IlInjected.Token(Token = "0x60032EC")]
		[Cpp2IlInjected.Address(RVA = "0x6FF670", Offset = "0x6FE670", VA = "0x1806FF670")]
		get
		{
			return default(bool);
		}
	}

	[Cpp2IlInjected.Token(Token = "0x60032E6")]
	[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40")]
	public NetAchievementMessage()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60032E7")]
	[Cpp2IlInjected.Address(RVA = "0x3C7170", Offset = "0x3C6170", VA = "0x1803C7170")]
	public NetAchievementMessage(string achievement)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60032E8")]
	[Cpp2IlInjected.Address(RVA = "0x6FEDD0", Offset = "0x6FDDD0", VA = "0x1806FEDD0", Slot = "5")]
	public override void Serialize(NetworkWriter writer)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60032E9")]
	[Cpp2IlInjected.Address(RVA = "0x6FF130", Offset = "0x6FE130", VA = "0x1806FF130", Slot = "4")]
	public override void Deserialize(NetworkReader reader)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60032EA")]
	[Cpp2IlInjected.Address(RVA = "0x6FF4B0", Offset = "0x6FE4B0", VA = "0x1806FF4B0")]
	public void AddUser(BaseUserInfo user)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60032EB")]
	[Cpp2IlInjected.Address(RVA = "0x6FF5D0", Offset = "0x6FE5D0", VA = "0x1806FF5D0")]
	public bool ContainsPlatform(BaseUserInfo user)
	{
		return default(bool);
	}
}

using System.Collections.Generic;
using CS.CorePlatform;
using Coatsink.Platform.Systems.Online;
using Coatsink.Platform.Systems.User;
using CoreNet.Objects;
using Cpp2IlInjected;
using UnityEngine.Networking;

namespace GB.Networking.Objects;

[Cpp2IlInjected.Token(Token = "0x2000853")]
public class NetPlatform : NetConnectionAssociation
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x40029BB")]
	public int mainController;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x40029BC")]
	public BaseUserInfo UserInfo;

	[Cpp2IlInjected.FieldOffset(Offset = "0x50")]
	[Cpp2IlInjected.Token(Token = "0x40029BD")]
	public ILobbyID CurrentLobbyID;

	[Cpp2IlInjected.FieldOffset(Offset = "0x58")]
	[Cpp2IlInjected.Token(Token = "0x40029BE")]
	public Dictionary<int, BaseUserInfo> overrideNames;

	[Cpp2IlInjected.Token(Token = "0x60032D5")]
	[Cpp2IlInjected.Address(RVA = "0x6FD050", Offset = "0x6FC050", VA = "0x1806FD050")]
	public void CopyFrom(NetPlatform data)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60032D6")]
	[Cpp2IlInjected.Address(RVA = "0x6FD2D0", Offset = "0x6FC2D0", VA = "0x1806FD2D0", Slot = "5")]
	public override void Serialize(NetworkWriter writer)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60032D7")]
	[Cpp2IlInjected.Address(RVA = "0x6FD6C0", Offset = "0x6FC6C0", VA = "0x1806FD6C0", Slot = "4")]
	public override void Deserialize(NetworkReader reader)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60032D8")]
	[Cpp2IlInjected.Address(RVA = "0x6FD9C0", Offset = "0x6FC9C0", VA = "0x1806FD9C0")]
	public void SetPlatformData(string userID, PlatformKeys platform, string name, int main = -1)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60032D9")]
	[Cpp2IlInjected.Address(RVA = "0x6FDAA0", Offset = "0x6FCAA0", VA = "0x1806FDAA0")]
	public void SetPlatformData(string userID, int platform, string name, int main = -1)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60032DA")]
	[Cpp2IlInjected.Address(RVA = "0x6FDB90", Offset = "0x6FCB90", VA = "0x1806FDB90")]
	public void SetPlatformData(BaseUserInfo newValue, int main = -1)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60032DB")]
	[Cpp2IlInjected.Address(RVA = "0x6FDCB0", Offset = "0x6FCCB0", VA = "0x1806FDCB0", Slot = "0")]
	public override bool Equals(object obj)
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x60032DC")]
	[Cpp2IlInjected.Address(RVA = "0x491ED0", Offset = "0x490ED0", VA = "0x180491ED0")]
	public bool Equals(NetPlatform platform)
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x60032DD")]
	[Cpp2IlInjected.Address(RVA = "0x3DE4C0", Offset = "0x3DD4C0", VA = "0x1803DE4C0", Slot = "2")]
	public override int GetHashCode()
	{
		return default(int);
	}

	[Cpp2IlInjected.Token(Token = "0x60032DE")]
	[Cpp2IlInjected.Address(RVA = "0x6FDD30", Offset = "0x6FCD30", VA = "0x1806FDD30", Slot = "6")]
	public override string ToString()
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x60032DF")]
	[Cpp2IlInjected.Address(RVA = "0x6FE570", Offset = "0x6FD570", VA = "0x1806FE570")]
	public string GetName(int controllerID)
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x60032E0")]
	[Cpp2IlInjected.Address(RVA = "0x6FE6E0", Offset = "0x6FD6E0", VA = "0x1806FE6E0")]
	public OnlineID GetID(int controllerID)
	{
		return default(OnlineID);
	}

	[Cpp2IlInjected.Token(Token = "0x60032E1")]
	[Cpp2IlInjected.Address(RVA = "0x6FE8C0", Offset = "0x6FD8C0", VA = "0x1806FE8C0")]
	public BaseUserInfo GetUserInfo(int controllerID)
	{
		return default(BaseUserInfo);
	}

	[Cpp2IlInjected.Token(Token = "0x60032E2")]
	[Cpp2IlInjected.Address(RVA = "0x6FE9A0", Offset = "0x6FD9A0", VA = "0x1806FE9A0")]
	public bool HasRawUserInfo(BaseUserInfo controllerID)
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x60032E3")]
	[Cpp2IlInjected.Address(RVA = "0x6FEBC0", Offset = "0x6FDBC0", VA = "0x1806FEBC0")]
	public NetPlatform()
	{
	}
}

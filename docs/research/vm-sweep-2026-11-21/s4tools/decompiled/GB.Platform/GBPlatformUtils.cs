using System.Collections.Generic;
using CS.CorePlatform;
using Cpp2IlInjected;
using Femur;
using GB.Networking.Objects;

namespace GB.Platform;

[Cpp2IlInjected.Token(Token = "0x2000548")]
internal class GBPlatformUtils
{
	[Cpp2IlInjected.Token(Token = "0x6001E6B")]
	[Cpp2IlInjected.Address(RVA = "0x565C60", Offset = "0x564C60", VA = "0x180565C60")]
	public static bool IsMainController(int playerID)
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x6001E6C")]
	[Cpp2IlInjected.Address(RVA = "0x565D10", Offset = "0x564D10", VA = "0x180565D10")]
	public static void ClearOnlineState()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001E6D")]
	[Cpp2IlInjected.Address(RVA = "0x565EB0", Offset = "0x564EB0", VA = "0x180565EB0")]
	public static string ErrorCodeToKey(ErrorCode error)
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x6001E6E")]
	[Cpp2IlInjected.Address(RVA = "0x565FF0", Offset = "0x564FF0", VA = "0x180565FF0")]
	public static void ServerSendAchievements(string achievement, List<NetBeast> players)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001E6F")]
	[Cpp2IlInjected.Address(RVA = "0x566230", Offset = "0x565230", VA = "0x180566230")]
	public static void ServerSendAchievements(string achievement, NetBeast players)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001E70")]
	[Cpp2IlInjected.Address(RVA = "0x566340", Offset = "0x565340", VA = "0x180566340")]
	public static void ServerSendAchievements(string achievement, Actor actor)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001E71")]
	[Cpp2IlInjected.Address(RVA = "0x5664A0", Offset = "0x5654A0", VA = "0x1805664A0")]
	public static float GetScreenSafeRatio()
	{
		return default(float);
	}

	[Cpp2IlInjected.Token(Token = "0x6001E72")]
	[Cpp2IlInjected.Address(RVA = "0x5664B0", Offset = "0x5654B0", VA = "0x1805664B0")]
	public static void SignoutAll()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001E73")]
	[Cpp2IlInjected.Address(RVA = "0x566590", Offset = "0x565590", VA = "0x180566590")]
	public static void SignoutNoneMain()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001E74")]
	[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40")]
	public GBPlatformUtils()
	{
	}
}

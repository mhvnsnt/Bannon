using System.Collections.Generic;
using CS.CorePlatform.Server;
using Cpp2IlInjected;

namespace CS.CorePlatform;

[Cpp2IlInjected.Token(Token = "0x20004E5")]
public class CSPlayWith
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x10")]
	[Cpp2IlInjected.Token(Token = "0x400197D")]
	private ServerInfo _lastInfo;

	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x400197E")]
	private List<BaseUserInfo> _oldUsers;

	[Cpp2IlInjected.Token(Token = "0x17000247")]
	public List<BaseUserInfo> PlayingWith
	{
		[Cpp2IlInjected.Token(Token = "0x6001BA3")]
		[Cpp2IlInjected.Address(RVA = "0x386A00", Offset = "0x385A00", VA = "0x180386A00")]
		get
		{
			return null;
		}
	}

	[Cpp2IlInjected.Token(Token = "0x6001BA4")]
	[Cpp2IlInjected.Address(RVA = "0x5033E0", Offset = "0x5023E0", VA = "0x1805033E0")]
	public void JoinedServer(ServerInfo info)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001BA5")]
	[Cpp2IlInjected.Address(RVA = "0x503600", Offset = "0x502600", VA = "0x180503600")]
	public void UpdateInfo(ServerInfo newInfo, bool versionOverride)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001BA6")]
	[Cpp2IlInjected.Address(RVA = "0x503BE0", Offset = "0x502BE0", VA = "0x180503BE0")]
	public void LeaveServer()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001BA7")]
	[Cpp2IlInjected.Address(RVA = "0x503C70", Offset = "0x502C70", VA = "0x180503C70")]
	public string DebugDataInfo()
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x6001BA8")]
	[Cpp2IlInjected.Address(RVA = "0x5044D0", Offset = "0x5034D0", VA = "0x1805044D0")]
	public CSPlayWith()
	{
	}
}

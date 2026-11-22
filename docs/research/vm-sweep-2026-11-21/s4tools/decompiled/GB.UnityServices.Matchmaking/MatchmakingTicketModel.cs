using System.Collections.Generic;
using System.Runtime.CompilerServices;
using Cpp2IlInjected;

namespace GB.UnityServices.Matchmaking;

[Cpp2IlInjected.Token(Token = "0x20005BC")]
public class MatchmakingTicketModel
{
	[Cpp2IlInjected.Token(Token = "0x17000326")]
	public MatchmakingFilters matchmakingFilters
	{
		[Cpp2IlInjected.Token(Token = "0x600222B")]
		[Cpp2IlInjected.Address(RVA = "0x3B51D0", Offset = "0x3B41D0", VA = "0x1803B51D0")]
		[CompilerGenerated]
		get
		{
			return null;
		}
		[Cpp2IlInjected.Token(Token = "0x600222C")]
		[Cpp2IlInjected.Address(RVA = "0x385220", Offset = "0x384220", VA = "0x180385220")]
		[CompilerGenerated]
		set
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x17000327")]
	public List<MatchmakingPlayerModel> Players
	{
		[Cpp2IlInjected.Token(Token = "0x600222D")]
		[Cpp2IlInjected.Address(RVA = "0x386A00", Offset = "0x385A00", VA = "0x180386A00")]
		[CompilerGenerated]
		get
		{
			return null;
		}
		[Cpp2IlInjected.Token(Token = "0x600222E")]
		[Cpp2IlInjected.Address(RVA = "0x3C7170", Offset = "0x3C6170", VA = "0x1803C7170")]
		[CompilerGenerated]
		set
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x600222F")]
	[Cpp2IlInjected.Address(RVA = "0x5AE7C0", Offset = "0x5AD7C0", VA = "0x1805AE7C0")]
	public MatchmakingTicketModel()
	{
	}
}

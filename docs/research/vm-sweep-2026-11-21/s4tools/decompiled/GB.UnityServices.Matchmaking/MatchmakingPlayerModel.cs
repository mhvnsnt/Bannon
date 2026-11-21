using System.Runtime.CompilerServices;
using Cpp2IlInjected;
using Newtonsoft.Json;

namespace GB.UnityServices.Matchmaking;

[Cpp2IlInjected.Token(Token = "0x20005BF")]
public class MatchmakingPlayerModel
{
	[Cpp2IlInjected.Token(Token = "0x1700032E")]
	[JsonProperty("id")]
	public string Id
	{
		[Cpp2IlInjected.Token(Token = "0x600223E")]
		[Cpp2IlInjected.Address(RVA = "0x3B51D0", Offset = "0x3B41D0", VA = "0x1803B51D0")]
		[CompilerGenerated]
		get
		{
			return null;
		}
		[Cpp2IlInjected.Token(Token = "0x600223F")]
		[Cpp2IlInjected.Address(RVA = "0x385220", Offset = "0x384220", VA = "0x180385220")]
		[CompilerGenerated]
		set
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x1700032F")]
	public GBGameData Data
	{
		[Cpp2IlInjected.Token(Token = "0x6002240")]
		[Cpp2IlInjected.Address(RVA = "0x386A00", Offset = "0x385A00", VA = "0x180386A00")]
		[CompilerGenerated]
		get
		{
			return null;
		}
		[Cpp2IlInjected.Token(Token = "0x6002241")]
		[Cpp2IlInjected.Address(RVA = "0x3C7170", Offset = "0x3C6170", VA = "0x1803C7170")]
		[CompilerGenerated]
		set
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x6002242")]
	[Cpp2IlInjected.Address(RVA = "0x5AE8F0", Offset = "0x5AD8F0", VA = "0x1805AE8F0")]
	public MatchmakingPlayerModel()
	{
	}
}

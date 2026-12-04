using Cpp2IlInjected;
using GB.UnityServices.Matchmaking;
using UnityEngine;

namespace GB.Config;

[Cpp2IlInjected.Token(Token = "0x20007D0")]
[CreateAssetMenu(fileName = "GangBeastsConfig", menuName = "Gang Beasts/Data/Generate Config File", order = 999)]
public class GBConfigData : ScriptableObject
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x40027D3")]
	public string RawGameVersion;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x40027D4")]
	public MatchmakingUtils.MatchmakingPool MatchmakingPool;

	[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
	[Cpp2IlInjected.Token(Token = "0x40027D5")]
	public double NetworkVersion;

	[Cpp2IlInjected.FieldOffset(Offset = "0x30")]
	[Cpp2IlInjected.Token(Token = "0x40027D6")]
	public int InputVersion;

	[Cpp2IlInjected.FieldOffset(Offset = "0x38")]
	[Cpp2IlInjected.Token(Token = "0x40027D7")]
	public long AppIDSteam;

	[Cpp2IlInjected.FieldOffset(Offset = "0x40")]
	[Cpp2IlInjected.Token(Token = "0x40027D8")]
	public long AppIDSteamServer;

	[Cpp2IlInjected.FieldOffset(Offset = "0x48")]
	[Cpp2IlInjected.Token(Token = "0x40027D9")]
	public long AppIDOculus;

	[Cpp2IlInjected.FieldOffset(Offset = "0x50")]
	[Cpp2IlInjected.Token(Token = "0x40027DA")]
	[SerializeField]
	private string _buildVersion;

	[Cpp2IlInjected.FieldOffset(Offset = "0x58")]
	[Cpp2IlInjected.Token(Token = "0x40027DB")]
	[SerializeField]
	private string _commitVersion;

	[Cpp2IlInjected.FieldOffset(Offset = "0x60")]
	[Cpp2IlInjected.Token(Token = "0x40027DC")]
	[SerializeField]
	private string _lastMainVersion;

	[Cpp2IlInjected.FieldOffset(Offset = "0x68")]
	[Cpp2IlInjected.Token(Token = "0x40027DD")]
	[SerializeField]
	private string _mainDevBranch;

	[Cpp2IlInjected.FieldOffset(Offset = "0x70")]
	[Cpp2IlInjected.Token(Token = "0x40027DE")]
	[SerializeField]
	public string DemoEvent;

	[Cpp2IlInjected.FieldOffset(Offset = "0x78")]
	[Cpp2IlInjected.Token(Token = "0x40027DF")]
	[SerializeField]
	public bool AutoUpdateVersion;

	[Cpp2IlInjected.Token(Token = "0x170004DD")]
	public string GameVersion
	{
		[Cpp2IlInjected.Token(Token = "0x6003019")]
		[Cpp2IlInjected.Address(RVA = "0x6D3E40", Offset = "0x6D2E40", VA = "0x1806D3E40")]
		get
		{
			return null;
		}
	}

	[Cpp2IlInjected.Token(Token = "0x170004DE")]
	public string CommitVersion
	{
		[Cpp2IlInjected.Token(Token = "0x600301A")]
		[Cpp2IlInjected.Address(RVA = "0x4EF3D0", Offset = "0x4EE3D0", VA = "0x1804EF3D0")]
		get
		{
			return null;
		}
	}

	[Cpp2IlInjected.Token(Token = "0x170004DF")]
	public string BuildVersion
	{
		[Cpp2IlInjected.Token(Token = "0x600301B")]
		[Cpp2IlInjected.Address(RVA = "0x4EF3C0", Offset = "0x4EE3C0", VA = "0x1804EF3C0")]
		get
		{
			return null;
		}
	}

	[Cpp2IlInjected.Token(Token = "0x170004E0")]
	public string CommitVersionShort
	{
		[Cpp2IlInjected.Token(Token = "0x600301C")]
		[Cpp2IlInjected.Address(RVA = "0x6D3EA0", Offset = "0x6D2EA0", VA = "0x1806D3EA0")]
		get
		{
			return null;
		}
	}

	[Cpp2IlInjected.Token(Token = "0x170004E1")]
	public double UsedNetworkVersion
	{
		[Cpp2IlInjected.Token(Token = "0x600301D")]
		[Cpp2IlInjected.Address(RVA = "0x6D3ED0", Offset = "0x6D2ED0", VA = "0x1806D3ED0")]
		get
		{
			return default(double);
		}
	}

	[Cpp2IlInjected.Token(Token = "0x170004E2")]
	public string LastMain
	{
		[Cpp2IlInjected.Token(Token = "0x600301E")]
		[Cpp2IlInjected.Address(RVA = "0x5772C0", Offset = "0x5762C0", VA = "0x1805772C0")]
		get
		{
			return null;
		}
	}

	[Cpp2IlInjected.Token(Token = "0x170004E3")]
	public string MainDevBranch
	{
		[Cpp2IlInjected.Token(Token = "0x600301F")]
		[Cpp2IlInjected.Address(RVA = "0x517F00", Offset = "0x516F00", VA = "0x180517F00")]
		get
		{
			return null;
		}
	}

	[Cpp2IlInjected.Token(Token = "0x6003020")]
	[Cpp2IlInjected.Address(RVA = "0x6D3EE0", Offset = "0x6D2EE0", VA = "0x1806D3EE0")]
	public void SetGitInfo(string buildVersion, string commitNumber)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6003021")]
	[Cpp2IlInjected.Address(RVA = "0x582F40", Offset = "0x581F40", VA = "0x180582F40")]
	public void SetGitLastMain(string master)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6003022")]
	[Cpp2IlInjected.Address(RVA = "0x6D3EF0", Offset = "0x6D2EF0", VA = "0x1806D3EF0")]
	public void SetMainDevBranch(string mainDev)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6003023")]
	[Cpp2IlInjected.Address(RVA = "0x6D3F00", Offset = "0x6D2F00", VA = "0x1806D3F00")]
	public string GetVersion()
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x6003024")]
	[Cpp2IlInjected.Address(RVA = "0x6D4300", Offset = "0x6D3300", VA = "0x1806D4300")]
	public GBConfigData()
	{
	}
}

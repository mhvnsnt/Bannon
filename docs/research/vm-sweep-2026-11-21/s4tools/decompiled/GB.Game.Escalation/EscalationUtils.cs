using Cpp2IlInjected;

namespace GB.Game.Escalation;

[Cpp2IlInjected.Token(Token = "0x200066B")]
public static class EscalationUtils
{
	[Cpp2IlInjected.Token(Token = "0x400213E")]
	public const string ESCALATION_ASSET_PATH = "Assets/Resources";

	[Cpp2IlInjected.Token(Token = "0x400213F")]
	public const string ESCALATION_ASSET_FOLDER = "Escalation";

	[Cpp2IlInjected.Token(Token = "0x4002140")]
	public const string ESCALATION_SCRIPTS_PATH = "Assets/SCripts/Stage/Escalation";

	[Cpp2IlInjected.Token(Token = "0x170003D5")]
	public static string ESCALATION_ASSET_FULL_PATH
	{
		[Cpp2IlInjected.Token(Token = "0x60026D1")]
		[Cpp2IlInjected.Address(RVA = "0x603280", Offset = "0x602280", VA = "0x180603280")]
		get
		{
			return null;
		}
	}

	[Cpp2IlInjected.Token(Token = "0x60026D2")]
	[Cpp2IlInjected.Address(RVA = "0x6032F0", Offset = "0x6022F0", VA = "0x1806032F0")]
	public static EscalationData[] FindAllEscalationDataAssets()
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x60026D3")]
	[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40")]
	public static void EscalationLog(string body, LogCS.LogType t)
	{
	}
}

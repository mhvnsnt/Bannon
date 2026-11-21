using Cpp2IlInjected;
using UnityEngine;

namespace GB.Config;

[Cpp2IlInjected.Token(Token = "0x20007D1")]
public class GBConfigResourceLoader : MonoBehaviour
{
	[Cpp2IlInjected.Token(Token = "0x40027E0")]
	public const string CONFIG_TAG = "GBConfig";

	[Cpp2IlInjected.Token(Token = "0x40027E1")]
	public static GBConfigData _configData;

	[Cpp2IlInjected.Token(Token = "0x40027E2")]
	public static string RegionVersion;

	[Cpp2IlInjected.Token(Token = "0x170004E4")]
	public static GBConfigData ConfigData
	{
		[Cpp2IlInjected.Token(Token = "0x6003026")]
		[Cpp2IlInjected.Address(RVA = "0x6D43A0", Offset = "0x6D33A0", VA = "0x1806D43A0")]
		get
		{
			return null;
		}
	}

	[Cpp2IlInjected.Token(Token = "0x6003025")]
	[Cpp2IlInjected.Address(RVA = "0x6D4350", Offset = "0x6D3350", VA = "0x1806D4350")]
	[RuntimeInitializeOnLoadMethod(RuntimeInitializeLoadType.SubsystemRegistration)]
	private static void ResetStatics()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6003027")]
	[Cpp2IlInjected.Address(RVA = "0x6D44B0", Offset = "0x6D34B0", VA = "0x1806D44B0")]
	public void Awake()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6003028")]
	[Cpp2IlInjected.Address(RVA = "0x6D44C0", Offset = "0x6D34C0", VA = "0x1806D44C0")]
	private static void LoadData()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6003029")]
	[Cpp2IlInjected.Address(RVA = "0x6D4690", Offset = "0x6D3690", VA = "0x1806D4690")]
	public static string GetVersion()
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x600302A")]
	[Cpp2IlInjected.Address(RVA = "0x368500", Offset = "0x367500", VA = "0x180368500")]
	public GBConfigResourceLoader()
	{
	}
}

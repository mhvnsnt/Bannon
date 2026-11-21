using System.Runtime.InteropServices;
using Bootstrap;
using CS.CorePlatform;
using Cpp2IlInjected;
using GB.Data.Loading;
using UnityEngine;
using UnityEngine.AddressableAssets;
using UnityEngine.Localization;
using UnityEngine.ResourceManagement.AsyncOperations;

namespace GB.Core.Bootstrappers;

[Cpp2IlInjected.Token(Token = "0x20007CF")]
public class PlatformBootstrapper : Bootstrapper
{
	[Cpp2IlInjected.Token(Token = "0x40027CD")]
	public const string PLATFORM_CACHE = "Platform";

	[Cpp2IlInjected.Token(Token = "0x40027CE")]
	private static bool _startActive;

	[Cpp2IlInjected.Token(Token = "0x40027CF")]
	private static ICompleteTracker _loadingTracker;

	[Cpp2IlInjected.Token(Token = "0x40027D0")]
	private static GameObject platformCarrier;

	[Cpp2IlInjected.Token(Token = "0x40027D1")]
	private static BasePlatformManager newplatform;

	[Cpp2IlInjected.Token(Token = "0x40027D2")]
	private static bool _dataSetup;

	[Cpp2IlInjected.Token(Token = "0x600300A")]
	[Cpp2IlInjected.Address(RVA = "0x6D0C00", Offset = "0x6CFC00", VA = "0x1806D0C00")]
	[RuntimeInitializeOnLoadMethod(RuntimeInitializeLoadType.SubsystemRegistration)]
	private static void ResetStatics()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600300B")]
	[Cpp2IlInjected.Address(RVA = "0x6D0C80", Offset = "0x6CFC80", VA = "0x1806D0C80")]
	public static void ForceStart(bool disable)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600300C")]
	[Cpp2IlInjected.Address(RVA = "0x6D1330", Offset = "0x6D0330", VA = "0x1806D1330")]
	private static void OnResourceLoaded(AsyncOperationStatus status, AssetReference item, object data)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600300D")]
	[Cpp2IlInjected.Address(RVA = "0x6D1340", Offset = "0x6D0340", VA = "0x1806D1340")]
	private static object LoadData(string arg)
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x600300E")]
	[Cpp2IlInjected.Address(RVA = "0x6D1610", Offset = "0x6D0610", VA = "0x1806D1610", Slot = "4")]
	protected override void Bootstrap()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600300F")]
	[Cpp2IlInjected.Address(RVA = "0x6D1620", Offset = "0x6D0620", VA = "0x1806D1620")]
	private static bool LoadAssets()
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x6003010")]
	[Cpp2IlInjected.Address(RVA = "0x6D1C40", Offset = "0x6D0C40", VA = "0x1806D1C40")]
	private static void SetupDataInformation()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6003011")]
	[Cpp2IlInjected.Address(RVA = "0x6D2500", Offset = "0x6D1500", VA = "0x1806D2500")]
	private static void SetupObject()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6003012")]
	[Cpp2IlInjected.Address(RVA = "0x6D29B0", Offset = "0x6D19B0", VA = "0x1806D29B0")]
	private static void SetupCSPlatform()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6003013")]
	[Cpp2IlInjected.Address(RVA = "0x6D2AE0", Offset = "0x6D1AE0", VA = "0x1806D2AE0")]
	private static void SetupNone()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6003014")]
	[Cpp2IlInjected.Address(RVA = "0x6D2B90", Offset = "0x6D1B90", VA = "0x1806D2B90")]
	private static void OnOnlineConnectionLost()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6003015")]
	[Cpp2IlInjected.Address(RVA = "0x6D3310", Offset = "0x6D2310", VA = "0x1806D3310")]
	private static void OnLanguageChanged([Optional] Locale locale)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6003016")]
	[Cpp2IlInjected.Address(RVA = "0x6D35D0", Offset = "0x6D25D0", VA = "0x1806D35D0")]
	public static void PauseGame(bool on)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6003017")]
	[Cpp2IlInjected.Address(RVA = "0x6D36C0", Offset = "0x6D26C0", VA = "0x1806D36C0")]
	public static void OnSystemAwaken()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6003018")]
	[Cpp2IlInjected.Address(RVA = "0x368500", Offset = "0x367500", VA = "0x180368500")]
	public PlatformBootstrapper()
	{
	}
}

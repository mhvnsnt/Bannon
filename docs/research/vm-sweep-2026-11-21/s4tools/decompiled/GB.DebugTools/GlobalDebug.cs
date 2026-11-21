using Cpp2IlInjected;
using GB.Data.Loading;
using UnityEngine;
using UnityEngine.AddressableAssets;
using UnityEngine.ResourceManagement.AsyncOperations;

namespace GB.DebugTools;

[Cpp2IlInjected.Token(Token = "0x2000808")]
public class GlobalDebug : MonoBehaviour
{
	[Cpp2IlInjected.Token(Token = "0x40028E0")]
	public static GlobalDebug instance;

	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x40028E1")]
	private IDataCache _resources;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x40028E2")]
	private AssetReference _resourceRef;

	[Cpp2IlInjected.Token(Token = "0x1700050D")]
	public IDataCache Resources
	{
		[Cpp2IlInjected.Token(Token = "0x600315E")]
		[Cpp2IlInjected.Address(RVA = "0x386A00", Offset = "0x385A00", VA = "0x180386A00")]
		get
		{
			return null;
		}
	}

	[Cpp2IlInjected.Token(Token = "0x600315D")]
	[Cpp2IlInjected.Address(RVA = "0x6E8500", Offset = "0x6E7500", VA = "0x1806E8500")]
	[RuntimeInitializeOnLoadMethod(RuntimeInitializeLoadType.SubsystemRegistration)]
	private static void ResetStatics()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600315F")]
	[Cpp2IlInjected.Address(RVA = "0x6E8540", Offset = "0x6E7540", VA = "0x1806E8540")]
	public static void CreateDebugManager()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6003160")]
	[Cpp2IlInjected.Address(RVA = "0x6E8720", Offset = "0x6E7720", VA = "0x1806E8720")]
	private void Awake()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6003161")]
	[Cpp2IlInjected.Address(RVA = "0x6E8A20", Offset = "0x6E7A20", VA = "0x1806E8A20")]
	private void OnDataLoaded(AsyncOperationStatus status, AssetReference item, object data)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6003162")]
	[Cpp2IlInjected.Address(RVA = "0x6E8B10", Offset = "0x6E7B10", VA = "0x1806E8B10")]
	private void OnDestroy()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6003163")]
	[Cpp2IlInjected.Address(RVA = "0x368500", Offset = "0x367500", VA = "0x180368500")]
	public GlobalDebug()
	{
	}
}

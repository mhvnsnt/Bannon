using System.Collections;
using System.Collections.Generic;
using System.Runtime.InteropServices;
using Cpp2IlInjected;
using GB.Data.Loading;
using UnityEngine;
using UnityEngine.AddressableAssets;
using UnityEngine.ResourceManagement.AsyncOperations;

namespace GB.Core;

[Cpp2IlInjected.Token(Token = "0x2000789")]
public static class Resources
{
	[Cpp2IlInjected.Token(Token = "0x200078A")]
	public delegate void OnLoaded(AsyncOperationStatus status, AssetReference item, object data);

	[Cpp2IlInjected.Token(Token = "0x200078B")]
	public abstract class LoadItem : ICompleteTracker
	{
		[Cpp2IlInjected.FieldOffset(Offset = "0x10")]
		[Cpp2IlInjected.Token(Token = "0x4002696")]
		public string Key;

		[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
		[Cpp2IlInjected.Token(Token = "0x4002697")]
		private int _references;

		[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
		[Cpp2IlInjected.Token(Token = "0x4002698")]
		public AssetReference Reference;

		[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
		[Cpp2IlInjected.Token(Token = "0x4002699")]
		public OnLoaded itemLoaded;

		[Cpp2IlInjected.FieldOffset(Offset = "0x30")]
		[Cpp2IlInjected.Token(Token = "0x400269A")]
		public object Result;

		[Cpp2IlInjected.FieldOffset(Offset = "0x38")]
		[Cpp2IlInjected.Token(Token = "0x400269B")]
		protected AsyncOperationStatus _finishedLoading;

		[Cpp2IlInjected.FieldOffset(Offset = "0x40")]
		[Cpp2IlInjected.Token(Token = "0x400269C")]
		protected AsyncOperationHandle _loadHandle;

		[Cpp2IlInjected.Token(Token = "0x170004A9")]
		public int References
		{
			[Cpp2IlInjected.Token(Token = "0x6002E4A")]
			[Cpp2IlInjected.Address(RVA = "0x3C0460", Offset = "0x3BF460", VA = "0x1803C0460")]
			get
			{
				return default(int);
			}
			[Cpp2IlInjected.Token(Token = "0x6002E4B")]
			[Cpp2IlInjected.Address(RVA = "0x68DBF0", Offset = "0x68CBF0", VA = "0x18068DBF0")]
			set
			{
			}
		}

		[Cpp2IlInjected.Token(Token = "0x170004AA")]
		public AsyncOperationStatus Status
		{
			[Cpp2IlInjected.Token(Token = "0x6002E4C")]
			[Cpp2IlInjected.Address(RVA = "0x3CF580", Offset = "0x3CE580", VA = "0x1803CF580", Slot = "6")]
			get
			{
				return default(AsyncOperationStatus);
			}
		}

		[Cpp2IlInjected.Token(Token = "0x170004AB")]
		public bool IsDone
		{
			[Cpp2IlInjected.Token(Token = "0x6002E4D")]
			[Cpp2IlInjected.Address(RVA = "0x618C10", Offset = "0x617C10", VA = "0x180618C10", Slot = "5")]
			get
			{
				return default(bool);
			}
		}

		[Cpp2IlInjected.Token(Token = "0x6002E4E")]
		[Cpp2IlInjected.Address(RVA = "0x68DD70", Offset = "0x68CD70", VA = "0x18068DD70")]
		internal LoadItem(AssetReference reference)
		{
		}

		[Cpp2IlInjected.Token(Token = "0x6002E4F")]
		[Cpp2IlInjected.Address(RVA = "0x68DD80", Offset = "0x68CD80", VA = "0x18068DD80")]
		internal LoadItem()
		{
		}

		[Cpp2IlInjected.Token(Token = "0x6002E50")]
		[Cpp2IlInjected.Address(Slot = "7")]
		protected abstract AsyncOperationHandle Load();

		[Cpp2IlInjected.Token(Token = "0x6002E51")]
		[Cpp2IlInjected.Address(RVA = "0x68DD90", Offset = "0x68CD90", VA = "0x18068DD90", Slot = "8")]
		protected virtual void Unload()
		{
		}

		[Cpp2IlInjected.Token(Token = "0x6002E52")]
		[Cpp2IlInjected.Address(RVA = "0x68E100", Offset = "0x68D100", VA = "0x18068E100", Slot = "9")]
		protected virtual void OnLoadedFinished(AsyncOperationHandle obj)
		{
		}

		[Cpp2IlInjected.Token(Token = "0x6002E53")]
		[Cpp2IlInjected.Address(Slot = "10")]
		public abstract float PercentComplete();
	}

	[Cpp2IlInjected.Token(Token = "0x200078C")]
	private class LoadObject<T> : LoadItem
	{
		[Cpp2IlInjected.Token(Token = "0x6002E54")]
		[Cpp2IlInjected.Address(RVA = "0x68DD70", Offset = "0x68CD70", VA = "0x18068DD70")]
		internal LoadObject(AssetReference reference)
		{
		}

		[Cpp2IlInjected.Token(Token = "0x6002E55")]
		[Cpp2IlInjected.Address(RVA = "0x12E6700", Offset = "0x12E5700", VA = "0x1812E6700", Slot = "7")]
		protected override AsyncOperationHandle Load()
		{
			return default(AsyncOperationHandle);
		}

		[Cpp2IlInjected.Token(Token = "0x6002E56")]
		[Cpp2IlInjected.Address(RVA = "0x12E69C0", Offset = "0x12E59C0", VA = "0x1812E69C0", Slot = "10")]
		public override float PercentComplete()
		{
			return default(float);
		}
	}

	[Cpp2IlInjected.Token(Token = "0x200078D")]
	private class LoadLoadedItem : LoadItem
	{
		[Cpp2IlInjected.Token(Token = "0x6002E57")]
		[Cpp2IlInjected.Address(RVA = "0x68DD70", Offset = "0x68CD70", VA = "0x18068DD70")]
		internal LoadLoadedItem(AssetReference reference)
		{
		}

		[Cpp2IlInjected.Token(Token = "0x6002E58")]
		[Cpp2IlInjected.Address(RVA = "0x68E520", Offset = "0x68D520", VA = "0x18068E520", Slot = "7")]
		protected override AsyncOperationHandle Load()
		{
			return default(AsyncOperationHandle);
		}

		[Cpp2IlInjected.Token(Token = "0x6002E59")]
		[Cpp2IlInjected.Address(RVA = "0x68E7A0", Offset = "0x68D7A0", VA = "0x18068E7A0", Slot = "9")]
		protected override void OnLoadedFinished(AsyncOperationHandle obj)
		{
		}

		[Cpp2IlInjected.Token(Token = "0x6002E5A")]
		[Cpp2IlInjected.Address(RVA = "0x68EF30", Offset = "0x68DF30", VA = "0x18068EF30", Slot = "8")]
		protected override void Unload()
		{
		}

		[Cpp2IlInjected.Token(Token = "0x6002E5B")]
		[Cpp2IlInjected.Address(RVA = "0x68F130", Offset = "0x68E130", VA = "0x18068F130", Slot = "10")]
		public override float PercentComplete()
		{
			return default(float);
		}
	}

	[Cpp2IlInjected.Token(Token = "0x4002694")]
	private static int _loading;

	[Cpp2IlInjected.Token(Token = "0x4002695")]
	private static List<LoadItem> _assetList;

	[Cpp2IlInjected.Token(Token = "0x170004A8")]
	public static IReadOnlyList<LoadItem> DebugRawAssets
	{
		[Cpp2IlInjected.Token(Token = "0x6002E36")]
		[Cpp2IlInjected.Address(RVA = "0x68B000", Offset = "0x68A000", VA = "0x18068B000")]
		get
		{
			return null;
		}
	}

	[Cpp2IlInjected.Token(Token = "0x6002E35")]
	[Cpp2IlInjected.Address(RVA = "0x68AF50", Offset = "0x689F50", VA = "0x18068AF50")]
	[RuntimeInitializeOnLoadMethod(RuntimeInitializeLoadType.SubsystemRegistration)]
	private static void ResetStatics()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002E37")]
	[Cpp2IlInjected.Address(RVA = "0x68B050", Offset = "0x68A050", VA = "0x18068B050")]
	public static object Get(string key)
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x6002E38")]
	[Cpp2IlInjected.Address(RVA = "0x68B1E0", Offset = "0x68A1E0", VA = "0x18068B1E0")]
	public static AssetReference GetRef(string key)
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x6002E39")]
	[Cpp2IlInjected.Address(RVA = "0x68B370", Offset = "0x68A370", VA = "0x18068B370")]
	public static IDataCache GetCache(string key)
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x6002E3A")]
	[Cpp2IlInjected.Address(RVA = "0xBAE310", Offset = "0xBAD310", VA = "0x180BAE310")]
	public static ICompleteTracker Load<T>(AssetReference reference, string key, [Out] object data, [Optional] OnLoaded onLoaded)
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x6002E3B")]
	[Cpp2IlInjected.Address(RVA = "0x68B540", Offset = "0x68A540", VA = "0x18068B540")]
	public static ICompleteTracker LoadLoadedAsset(AssetReference reference, string key, [Out] object data, [Optional] OnLoaded onLoaded)
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x6002E3C")]
	[Cpp2IlInjected.Address(RVA = "0x68C140", Offset = "0x68B140", VA = "0x18068C140")]
	public static ICompleteTracker LoadLoadedAsset(string key, [Out] object data, [Optional] OnLoaded onLoaded)
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x6002E3D")]
	[Cpp2IlInjected.Address(RVA = "0xBAD9B0", Offset = "0xBAC9B0", VA = "0x180BAD9B0")]
	public static ICompleteTracker Load<T>(string key, [Out] object data, [Optional] OnLoaded onLoaded)
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x6002E3E")]
	[Cpp2IlInjected.Address(RVA = "0x68CA80", Offset = "0x68BA80", VA = "0x18068CA80")]
	private static void OnItemLoaded(AsyncOperationStatus status, AssetReference item, object data)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002E3F")]
	[Cpp2IlInjected.Address(RVA = "0x68CC70", Offset = "0x68BC70", VA = "0x18068CC70")]
	public static float LoadPercent()
	{
		return default(float);
	}

	[Cpp2IlInjected.Token(Token = "0x6002E40")]
	[Cpp2IlInjected.Address(RVA = "0x68CE90", Offset = "0x68BE90", VA = "0x18068CE90")]
	public static void Release(AssetReference reference)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002E41")]
	[Cpp2IlInjected.Address(RVA = "0x68D2C0", Offset = "0x68C2C0", VA = "0x18068D2C0")]
	public static void Release(string key)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002E42")]
	[Cpp2IlInjected.Address(RVA = "0x68D660", Offset = "0x68C660", VA = "0x18068D660")]
	public static bool Loading()
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x6002E43")]
	[Cpp2IlInjected.Address(RVA = "0x68D6C0", Offset = "0x68C6C0", VA = "0x18068D6C0")]
	private static IEnumerator WaitForLoad()
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x6002E44")]
	[Cpp2IlInjected.Address(RVA = "0x68D740", Offset = "0x68C740", VA = "0x18068D740")]
	public static void Purge()
	{
	}
}

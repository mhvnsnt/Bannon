using System;
using System.Runtime.InteropServices;
using Cpp2IlInjected;
using UnityEngine;
using UnityEngine.AddressableAssets;
using UnityEngine.ResourceManagement.AsyncOperations;

namespace GB.Data.Loading;

[Serializable]
[Cpp2IlInjected.Token(Token = "0x20006BA")]
public class StringResourceCache : IDataCache, ILoadedAsset, ICompleteTracker
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x10")]
	[Cpp2IlInjected.Token(Token = "0x400224E")]
	[SerializeField]
	private string _key;

	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x400224F")]
	private bool _loading;

	[NonSerialized]
	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x4002250")]
	private IDataCache _cache;

	[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
	[Cpp2IlInjected.Token(Token = "0x4002251")]
	private ICompleteTracker _loadProgress;

	[Cpp2IlInjected.FieldOffset(Offset = "0x30")]
	[Cpp2IlInjected.Token(Token = "0x4002252")]
	private AsyncOperationStatus _status;

	[Cpp2IlInjected.FieldOffset(Offset = "0x38")]
	[Cpp2IlInjected.Token(Token = "0x4002253")]
	private Action OnLoadedFinished;

	[Cpp2IlInjected.Token(Token = "0x17000419")]
	public string Key
	{
		[Cpp2IlInjected.Token(Token = "0x600286F")]
		[Cpp2IlInjected.Address(RVA = "0x3B51D0", Offset = "0x3B41D0", VA = "0x1803B51D0")]
		get
		{
			return null;
		}
		[Cpp2IlInjected.Token(Token = "0x6002870")]
		[Cpp2IlInjected.Address(RVA = "0x6191C0", Offset = "0x6181C0", VA = "0x1806191C0")]
		set
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x1700041A")]
	public IDataCache Cache
	{
		[Cpp2IlInjected.Token(Token = "0x6002871")]
		[Cpp2IlInjected.Address(RVA = "0x3D5DC0", Offset = "0x3D4DC0", VA = "0x1803D5DC0")]
		get
		{
			return null;
		}
	}

	[Cpp2IlInjected.Token(Token = "0x1700041B")]
	public int Count
	{
		[Cpp2IlInjected.Token(Token = "0x6002872")]
		[Cpp2IlInjected.Address(RVA = "0x6191E0", Offset = "0x6181E0", VA = "0x1806191E0", Slot = "8")]
		get
		{
			return default(int);
		}
	}

	[Cpp2IlInjected.Token(Token = "0x1700041C")]
	public AsyncOperationStatus Status
	{
		[Cpp2IlInjected.Token(Token = "0x6002873")]
		[Cpp2IlInjected.Address(RVA = "0x482C30", Offset = "0x481C30", VA = "0x180482C30", Slot = "14")]
		get
		{
			return default(AsyncOperationStatus);
		}
	}

	[Cpp2IlInjected.Token(Token = "0x1700041D")]
	public bool IsDone
	{
		[Cpp2IlInjected.Token(Token = "0x6002874")]
		[Cpp2IlInjected.Address(RVA = "0x619230", Offset = "0x618230", VA = "0x180619230", Slot = "13")]
		get
		{
			return default(bool);
		}
	}

	[Cpp2IlInjected.Token(Token = "0x1700041E")]
	public AssetReference this[int index]
	{
		[Cpp2IlInjected.Token(Token = "0x6002876")]
		[Cpp2IlInjected.Address(RVA = "0x619240", Offset = "0x618240", VA = "0x180619240", Slot = "6")]
		get
		{
			return null;
		}
	}

	[Cpp2IlInjected.Token(Token = "0x1700041F")]
	public AssetReference this[string key]
	{
		[Cpp2IlInjected.Token(Token = "0x6002877")]
		[Cpp2IlInjected.Address(RVA = "0x6192B0", Offset = "0x6182B0", VA = "0x1806192B0", Slot = "4")]
		get
		{
			return null;
		}
	}

	[Cpp2IlInjected.Token(Token = "0x6002875")]
	[Cpp2IlInjected.Address(RVA = "0x3B5280", Offset = "0x3B4280", VA = "0x1803B5280", Slot = "9")]
	public bool Loading()
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x6002878")]
	[Cpp2IlInjected.Address(RVA = "0x619320", Offset = "0x618320", VA = "0x180619320")]
	private void OnLoaded(AsyncOperationStatus status, AssetReference item, object data)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002879")]
	[Cpp2IlInjected.Address(RVA = "0x6193E0", Offset = "0x6183E0", VA = "0x1806193E0")]
	public void Release()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600287A")]
	[Cpp2IlInjected.Address(RVA = "0xBCD1E0", Offset = "0xBCC1E0", VA = "0x180BCD1E0", Slot = "5")]
	public T GetData<T>(string key) where T : class
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x600287B")]
	[Cpp2IlInjected.Address(RVA = "0xBCD180", Offset = "0xBCC180", VA = "0x180BCD180", Slot = "7")]
	public T GetData<T>(int index) where T : class
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x600287C")]
	[Cpp2IlInjected.Address(RVA = "0x619430", Offset = "0x618430", VA = "0x180619430", Slot = "10")]
	public void LoadData([Optional] Action OnComplete)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600287D")]
	[Cpp2IlInjected.Address(RVA = "0x619730", Offset = "0x618730", VA = "0x180619730", Slot = "11")]
	public void Unload()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600287E")]
	[Cpp2IlInjected.Address(RVA = "0x619780", Offset = "0x618780", VA = "0x180619780", Slot = "12")]
	public float PercentComplete()
	{
		return default(float);
	}

	[Cpp2IlInjected.Token(Token = "0x600287F")]
	[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40")]
	public StringResourceCache()
	{
	}
}

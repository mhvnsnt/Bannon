using System;
using System.Runtime.InteropServices;
using Cpp2IlInjected;
using UnityEngine;
using UnityEngine.AddressableAssets;
using UnityEngine.ResourceManagement.AsyncOperations;

namespace GB.Data.Loading;

[Serializable]
[Cpp2IlInjected.Token(Token = "0x20006B9")]
public class ResourceCache : IDataCache, ILoadedAsset, ICompleteTracker
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x10")]
	[Cpp2IlInjected.Token(Token = "0x4002247")]
	[SerializeField]
	private string Key;

	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x4002248")]
	[SerializeField]
	private AssetReference _assetsCache;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x4002249")]
	private bool _loading;

	[NonSerialized]
	[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
	[Cpp2IlInjected.Token(Token = "0x400224A")]
	private IDataCache _cache;

	[Cpp2IlInjected.FieldOffset(Offset = "0x30")]
	[Cpp2IlInjected.Token(Token = "0x400224B")]
	private ICompleteTracker _loadProgress;

	[Cpp2IlInjected.FieldOffset(Offset = "0x38")]
	[Cpp2IlInjected.Token(Token = "0x400224C")]
	private AsyncOperationStatus _status;

	[Cpp2IlInjected.FieldOffset(Offset = "0x40")]
	[Cpp2IlInjected.Token(Token = "0x400224D")]
	private Action OnLoadedFinished;

	[Cpp2IlInjected.Token(Token = "0x17000412")]
	public AssetReference AssetsCache
	{
		[Cpp2IlInjected.Token(Token = "0x600285F")]
		[Cpp2IlInjected.Address(RVA = "0x386A00", Offset = "0x385A00", VA = "0x180386A00")]
		get
		{
			return null;
		}
	}

	[Cpp2IlInjected.Token(Token = "0x17000413")]
	public IDataCache Cache
	{
		[Cpp2IlInjected.Token(Token = "0x6002860")]
		[Cpp2IlInjected.Address(RVA = "0x3D5DE0", Offset = "0x3D4DE0", VA = "0x1803D5DE0")]
		get
		{
			return null;
		}
	}

	[Cpp2IlInjected.Token(Token = "0x17000414")]
	public int Count
	{
		[Cpp2IlInjected.Token(Token = "0x6002861")]
		[Cpp2IlInjected.Address(RVA = "0x618BC0", Offset = "0x617BC0", VA = "0x180618BC0", Slot = "8")]
		get
		{
			return default(int);
		}
	}

	[Cpp2IlInjected.Token(Token = "0x17000415")]
	public AsyncOperationStatus Status
	{
		[Cpp2IlInjected.Token(Token = "0x6002862")]
		[Cpp2IlInjected.Address(RVA = "0x3CF580", Offset = "0x3CE580", VA = "0x1803CF580", Slot = "14")]
		get
		{
			return default(AsyncOperationStatus);
		}
	}

	[Cpp2IlInjected.Token(Token = "0x17000416")]
	public bool IsDone
	{
		[Cpp2IlInjected.Token(Token = "0x6002863")]
		[Cpp2IlInjected.Address(RVA = "0x618C10", Offset = "0x617C10", VA = "0x180618C10", Slot = "13")]
		get
		{
			return default(bool);
		}
	}

	[Cpp2IlInjected.Token(Token = "0x17000417")]
	public AssetReference this[int index]
	{
		[Cpp2IlInjected.Token(Token = "0x6002865")]
		[Cpp2IlInjected.Address(RVA = "0x618C20", Offset = "0x617C20", VA = "0x180618C20", Slot = "6")]
		get
		{
			return null;
		}
	}

	[Cpp2IlInjected.Token(Token = "0x17000418")]
	public AssetReference this[string key]
	{
		[Cpp2IlInjected.Token(Token = "0x6002866")]
		[Cpp2IlInjected.Address(RVA = "0x618C90", Offset = "0x617C90", VA = "0x180618C90", Slot = "4")]
		get
		{
			return null;
		}
	}

	[Cpp2IlInjected.Token(Token = "0x6002864")]
	[Cpp2IlInjected.Address(RVA = "0x497900", Offset = "0x496900", VA = "0x180497900", Slot = "9")]
	public bool Loading()
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x6002867")]
	[Cpp2IlInjected.Address(RVA = "0x618D00", Offset = "0x617D00", VA = "0x180618D00")]
	private void OnLoaded(AsyncOperationStatus status, AssetReference item, object data)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002868")]
	[Cpp2IlInjected.Address(RVA = "0x618DC0", Offset = "0x617DC0", VA = "0x180618DC0")]
	public void Release()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002869")]
	[Cpp2IlInjected.Address(RVA = "0xBAB1F0", Offset = "0xBAA1F0", VA = "0x180BAB1F0", Slot = "5")]
	public T GetData<T>(string key) where T : class
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x600286A")]
	[Cpp2IlInjected.Address(RVA = "0xBAB190", Offset = "0xBAA190", VA = "0x180BAB190", Slot = "7")]
	public T GetData<T>(int index) where T : class
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x600286B")]
	[Cpp2IlInjected.Address(RVA = "0x618E10", Offset = "0x617E10", VA = "0x180618E10", Slot = "10")]
	public void LoadData([Optional] Action OnComplete)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600286C")]
	[Cpp2IlInjected.Address(RVA = "0x619110", Offset = "0x618110", VA = "0x180619110", Slot = "11")]
	public void Unload()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600286D")]
	[Cpp2IlInjected.Address(RVA = "0x619160", Offset = "0x618160", VA = "0x180619160", Slot = "12")]
	public float PercentComplete()
	{
		return default(float);
	}

	[Cpp2IlInjected.Token(Token = "0x600286E")]
	[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40")]
	public ResourceCache()
	{
	}
}

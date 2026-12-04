using System;
using System.Collections.Generic;
using System.Runtime.InteropServices;
using Cpp2IlInjected;
using UnityEngine;
using UnityEngine.AddressableAssets;
using UnityEngine.ResourceManagement.AsyncOperations;

namespace GB.Data.Loading;

[Cpp2IlInjected.Token(Token = "0x20006AC")]
[CreateAssetMenu(fileName = "AddressableDataCache", menuName = "Gang Beasts/Data/Addressable Data Cache", order = 1)]
public class AddressableDataCache : ScriptableObject, IDataCache, ILoadedAsset, ICompleteTracker
{
	[Serializable]
	[Cpp2IlInjected.Token(Token = "0x20006AD")]
	private class AssetData
	{
		[Cpp2IlInjected.FieldOffset(Offset = "0x10")]
		[Cpp2IlInjected.Token(Token = "0x4002225")]
		public AssetReference Asset;

		[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
		[Cpp2IlInjected.Token(Token = "0x4002226")]
		public string Key;

		[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
		[Cpp2IlInjected.Token(Token = "0x4002227")]
		[SerializeField]
		private ResourceLoadType _loadType;

		[NonSerialized]
		[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
		[Cpp2IlInjected.Token(Token = "0x4002228")]
		public object Cache;

		[Cpp2IlInjected.FieldOffset(Offset = "0x30")]
		[Cpp2IlInjected.Token(Token = "0x4002229")]
		private bool _loadStarted;

		[Cpp2IlInjected.FieldOffset(Offset = "0x38")]
		[Cpp2IlInjected.Token(Token = "0x400222A")]
		private AsyncOperationHandle _process;

		[Cpp2IlInjected.FieldOffset(Offset = "0x50")]
		[Cpp2IlInjected.Token(Token = "0x400222B")]
		private Action<AssetData> _onComplete;

		[Cpp2IlInjected.Token(Token = "0x170003FF")]
		public bool NeedsLoading
		{
			[Cpp2IlInjected.Token(Token = "0x6002821")]
			[Cpp2IlInjected.Address(RVA = "0x616DC0", Offset = "0x615DC0", VA = "0x180616DC0")]
			get
			{
				return default(bool);
			}
		}

		[Cpp2IlInjected.Token(Token = "0x17000400")]
		internal float PercentComplete
		{
			[Cpp2IlInjected.Token(Token = "0x6002822")]
			[Cpp2IlInjected.Address(RVA = "0x616DD0", Offset = "0x615DD0", VA = "0x180616DD0")]
			get
			{
				return default(float);
			}
		}

		[Cpp2IlInjected.Token(Token = "0x6002823")]
		[Cpp2IlInjected.Address(RVA = "0x616E00", Offset = "0x615E00", VA = "0x180616E00")]
		public bool StartLoad(Action<AssetData> onComplete)
		{
			return default(bool);
		}

		[Cpp2IlInjected.Token(Token = "0x6002824")]
		[Cpp2IlInjected.Address(RVA = "0x617050", Offset = "0x616050", VA = "0x180617050")]
		public void Unload()
		{
		}

		[Cpp2IlInjected.Token(Token = "0x6002825")]
		[Cpp2IlInjected.Address(RVA = "0x6170D0", Offset = "0x6160D0", VA = "0x1806170D0")]
		private void Completed(AsyncOperationHandle obj)
		{
		}

		[Cpp2IlInjected.Token(Token = "0x6002826")]
		[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40")]
		public AssetData()
		{
		}
	}

	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x400221F")]
	[SerializeField]
	private List<AssetData> _assets;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x4002220")]
	private float _loadTotal;

	[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
	[Cpp2IlInjected.Token(Token = "0x4002221")]
	private List<AssetData> _loading;

	[Cpp2IlInjected.FieldOffset(Offset = "0x30")]
	[Cpp2IlInjected.Token(Token = "0x4002222")]
	private bool _unload;

	[Cpp2IlInjected.FieldOffset(Offset = "0x31")]
	[Cpp2IlInjected.Token(Token = "0x4002223")]
	private bool _unloaded;

	[Cpp2IlInjected.FieldOffset(Offset = "0x38")]
	[Cpp2IlInjected.Token(Token = "0x4002224")]
	private Action _onCompleteLoading;

	[Cpp2IlInjected.Token(Token = "0x170003FA")]
	public int Count
	{
		[Cpp2IlInjected.Token(Token = "0x6002813")]
		[Cpp2IlInjected.Address(RVA = "0x6157C0", Offset = "0x6147C0", VA = "0x1806157C0", Slot = "8")]
		get
		{
			return default(int);
		}
	}

	[Cpp2IlInjected.Token(Token = "0x170003FB")]
	public AssetReference this[string key]
	{
		[Cpp2IlInjected.Token(Token = "0x6002814")]
		[Cpp2IlInjected.Address(RVA = "0x615800", Offset = "0x614800", VA = "0x180615800", Slot = "4")]
		get
		{
			return null;
		}
	}

	[Cpp2IlInjected.Token(Token = "0x170003FC")]
	public AssetReference this[int index]
	{
		[Cpp2IlInjected.Token(Token = "0x6002816")]
		[Cpp2IlInjected.Address(RVA = "0x615960", Offset = "0x614960", VA = "0x180615960", Slot = "6")]
		get
		{
			return null;
		}
	}

	[Cpp2IlInjected.Token(Token = "0x170003FD")]
	public bool IsDone
	{
		[Cpp2IlInjected.Token(Token = "0x6002819")]
		[Cpp2IlInjected.Address(RVA = "0x615B90", Offset = "0x614B90", VA = "0x180615B90", Slot = "13")]
		get
		{
			return default(bool);
		}
	}

	[Cpp2IlInjected.Token(Token = "0x170003FE")]
	public AsyncOperationStatus Status
	{
		[Cpp2IlInjected.Token(Token = "0x600281A")]
		[Cpp2IlInjected.Address(RVA = "0x615BA0", Offset = "0x614BA0", VA = "0x180615BA0", Slot = "14")]
		get
		{
			return default(AsyncOperationStatus);
		}
	}

	[Cpp2IlInjected.Token(Token = "0x6002815")]
	[Cpp2IlInjected.Address(RVA = "0x9987B0", Offset = "0x9977B0", VA = "0x1809987B0", Slot = "5")]
	public T GetData<T>(string key) where T : class
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x6002817")]
	[Cpp2IlInjected.Address(RVA = "0x998690", Offset = "0x997690", VA = "0x180998690", Slot = "7")]
	public T GetData<T>(int index) where T : class
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x6002818")]
	[Cpp2IlInjected.Address(RVA = "0x615A00", Offset = "0x614A00", VA = "0x180615A00", Slot = "12")]
	public float PercentComplete()
	{
		return default(float);
	}

	[Cpp2IlInjected.Token(Token = "0x600281B")]
	[Cpp2IlInjected.Address(RVA = "0x615BB0", Offset = "0x614BB0", VA = "0x180615BB0", Slot = "9")]
	public bool Loading()
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x600281C")]
	[Cpp2IlInjected.Address(RVA = "0x615BC0", Offset = "0x614BC0", VA = "0x180615BC0", Slot = "11")]
	public void Unload()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600281D")]
	[Cpp2IlInjected.Address(RVA = "0x615E90", Offset = "0x614E90", VA = "0x180615E90", Slot = "10")]
	public void LoadData([Optional] Action OnComplete)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600281E")]
	[Cpp2IlInjected.Address(RVA = "0x616430", Offset = "0x615430", VA = "0x180616430")]
	private void LoadCompleteMark(AssetData obj)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600281F")]
	[Cpp2IlInjected.Address(RVA = "0x616AC0", Offset = "0x615AC0", VA = "0x180616AC0", Slot = "3")]
	public override string ToString()
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x6002820")]
	[Cpp2IlInjected.Address(RVA = "0x616D20", Offset = "0x615D20", VA = "0x180616D20")]
	public AddressableDataCache()
	{
	}
}

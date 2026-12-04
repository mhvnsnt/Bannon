using System.Collections;
using System.Runtime.InteropServices;
using Cpp2IlInjected;
using GB.Data.Loading;
using UnityEngine.AddressableAssets;
using UnityEngine.ResourceManagement.AsyncOperations;

namespace GB.Core;

[Cpp2IlInjected.Token(Token = "0x2000788")]
public class LoadResourceTask<T> : IEnumerator, ICompleteTracker
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x0")]
	[Cpp2IlInjected.Token(Token = "0x400268E")]
	private bool _started;

	[Cpp2IlInjected.FieldOffset(Offset = "0x0")]
	[Cpp2IlInjected.Token(Token = "0x400268F")]
	private T _data;

	[Cpp2IlInjected.FieldOffset(Offset = "0x0")]
	[Cpp2IlInjected.Token(Token = "0x4002690")]
	private ICompleteTracker _loadProgress;

	[Cpp2IlInjected.FieldOffset(Offset = "0x0")]
	[Cpp2IlInjected.Token(Token = "0x4002691")]
	private AsyncOperationStatus _status;

	[Cpp2IlInjected.FieldOffset(Offset = "0x0")]
	[Cpp2IlInjected.Token(Token = "0x4002692")]
	private AssetReference _reference;

	[Cpp2IlInjected.FieldOffset(Offset = "0x0")]
	[Cpp2IlInjected.Token(Token = "0x4002693")]
	private string _key;

	[Cpp2IlInjected.Token(Token = "0x170004A2")]
	public T Result
	{
		[Cpp2IlInjected.Token(Token = "0x6002E28")]
		[Cpp2IlInjected.Address(RVA = "0x386A00", Offset = "0x385A00", VA = "0x180386A00")]
		get
		{
			return (T)null;
		}
	}

	[Cpp2IlInjected.Token(Token = "0x170004A3")]
	public AsyncOperationStatus Status
	{
		[Cpp2IlInjected.Token(Token = "0x6002E29")]
		[Cpp2IlInjected.Address(RVA = "0x529950", Offset = "0x528950", VA = "0x180529950", Slot = "9")]
		get
		{
			return default(AsyncOperationStatus);
		}
	}

	[Cpp2IlInjected.Token(Token = "0x170004A4")]
	public AssetReference AssetRef
	{
		[Cpp2IlInjected.Token(Token = "0x6002E2A")]
		[Cpp2IlInjected.Address(RVA = "0x5777F0", Offset = "0x5767F0", VA = "0x1805777F0")]
		get
		{
			return null;
		}
	}

	[Cpp2IlInjected.Token(Token = "0x170004A5")]
	public string Key
	{
		[Cpp2IlInjected.Token(Token = "0x6002E2B")]
		[Cpp2IlInjected.Address(RVA = "0x4B6AD0", Offset = "0x4B5AD0", VA = "0x1804B6AD0")]
		get
		{
			return null;
		}
	}

	[Cpp2IlInjected.Token(Token = "0x170004A6")]
	public object Current
	{
		[Cpp2IlInjected.Token(Token = "0x6002E2E")]
		[Cpp2IlInjected.Address(RVA = "0x12E6A90", Offset = "0x12E5A90", VA = "0x1812E6A90", Slot = "5")]
		get
		{
			return null;
		}
	}

	[Cpp2IlInjected.Token(Token = "0x170004A7")]
	public bool IsDone
	{
		[Cpp2IlInjected.Token(Token = "0x6002E2F")]
		[Cpp2IlInjected.Address(RVA = "0x12E6AE0", Offset = "0x12E5AE0", VA = "0x1812E6AE0", Slot = "8")]
		get
		{
			return default(bool);
		}
	}

	[Cpp2IlInjected.Token(Token = "0x6002E2C")]
	[Cpp2IlInjected.Address(RVA = "0x12E6A30", Offset = "0x12E5A30", VA = "0x1812E6A30")]
	public LoadResourceTask(AssetReference reference, [Optional] string key, bool startNow = true)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002E2D")]
	[Cpp2IlInjected.Address(RVA = "0x12E6A60", Offset = "0x12E5A60", VA = "0x1812E6A60")]
	public LoadResourceTask(string key, bool startNow = true)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002E30")]
	[Cpp2IlInjected.Address(RVA = "0x12E6B00", Offset = "0x12E5B00", VA = "0x1812E6B00", Slot = "4")]
	public bool MoveNext()
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x6002E31")]
	[Cpp2IlInjected.Address(RVA = "0x12E6B30", Offset = "0x12E5B30", VA = "0x1812E6B30", Slot = "6")]
	public void Reset()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002E32")]
	[Cpp2IlInjected.Address(RVA = "0x12E6B50", Offset = "0x12E5B50", VA = "0x1812E6B50")]
	private void Start()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002E33")]
	[Cpp2IlInjected.Address(RVA = "0x12E6E40", Offset = "0x12E5E40", VA = "0x1812E6E40")]
	private void OnLoaded(AsyncOperationStatus status, AssetReference item, object data)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002E34")]
	[Cpp2IlInjected.Address(RVA = "0x12E6F20", Offset = "0x12E5F20", VA = "0x1812E6F20", Slot = "7")]
	public float PercentComplete()
	{
		return default(float);
	}
}

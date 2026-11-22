using System;
using System.Runtime.CompilerServices;
using System.Runtime.InteropServices;
using Cpp2IlInjected;
using UnityEngine;
using UnityEngine.AddressableAssets;
using UnityEngine.ResourceManagement.AsyncOperations;

namespace GB.Data.Loading;

[Serializable]
[Cpp2IlInjected.Token(Token = "0x20006B8")]
public class ResourceObject
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x10")]
	[Cpp2IlInjected.Token(Token = "0x4002241")]
	[SerializeField]
	private string Key;

	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x4002242")]
	[SerializeField]
	private AssetReference _assetsCache;

	[Cpp2IlInjected.FieldOffset(Offset = "0x24")]
	[Cpp2IlInjected.Token(Token = "0x4002244")]
	[SerializeField]
	private ResourceLoadType _loadType;

	[NonSerialized]
	[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
	[Cpp2IlInjected.Token(Token = "0x4002245")]
	private object _data;

	[Cpp2IlInjected.FieldOffset(Offset = "0x30")]
	[Cpp2IlInjected.Token(Token = "0x4002246")]
	private Action OnLoadedFinished;

	[Cpp2IlInjected.Token(Token = "0x1700040E")]
	public AssetReference AssetsCache
	{
		[Cpp2IlInjected.Token(Token = "0x6002855")]
		[Cpp2IlInjected.Address(RVA = "0x386A00", Offset = "0x385A00", VA = "0x180386A00")]
		get
		{
			return null;
		}
	}

	[Cpp2IlInjected.Token(Token = "0x1700040F")]
	public AsyncOperationStatus Status
	{
		[Cpp2IlInjected.Token(Token = "0x6002856")]
		[Cpp2IlInjected.Address(RVA = "0x3CBD50", Offset = "0x3CAD50", VA = "0x1803CBD50")]
		[CompilerGenerated]
		get
		{
			return default(AsyncOperationStatus);
		}
		[Cpp2IlInjected.Token(Token = "0x6002857")]
		[Cpp2IlInjected.Address(RVA = "0x3E4B90", Offset = "0x3E3B90", VA = "0x1803E4B90")]
		[CompilerGenerated]
		private set
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x17000410")]
	public object Data
	{
		[Cpp2IlInjected.Token(Token = "0x6002858")]
		[Cpp2IlInjected.Address(RVA = "0x3D5DE0", Offset = "0x3D4DE0", VA = "0x1803D5DE0")]
		get
		{
			return null;
		}
	}

	[Cpp2IlInjected.Token(Token = "0x17000411")]
	public bool Loaded
	{
		[Cpp2IlInjected.Token(Token = "0x6002859")]
		[Cpp2IlInjected.Address(RVA = "0x615BB0", Offset = "0x614BB0", VA = "0x180615BB0")]
		get
		{
			return default(bool);
		}
	}

	[Cpp2IlInjected.Token(Token = "0x600285A")]
	[Cpp2IlInjected.Address(RVA = "0x618880", Offset = "0x617880", VA = "0x180618880")]
	private void OnLoaded(AsyncOperationStatus status, AssetReference item, object data)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600285B")]
	[Cpp2IlInjected.Address(RVA = "0x6188C0", Offset = "0x6178C0", VA = "0x1806188C0")]
	public void Release()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600285C")]
	[Cpp2IlInjected.Address(RVA = "0x618910", Offset = "0x617910", VA = "0x180618910")]
	public void LoadData([Optional] Action OnComplete)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600285D")]
	[Cpp2IlInjected.Address(RVA = "0x618B60", Offset = "0x617B60", VA = "0x180618B60")]
	public void Unload()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600285E")]
	[Cpp2IlInjected.Address(RVA = "0x618BB0", Offset = "0x617BB0", VA = "0x180618BB0")]
	public ResourceObject()
	{
	}
}

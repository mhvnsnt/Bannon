using Cpp2IlInjected;
using GB.Data.Loading;
using UnityEngine;
using UnityEngine.AddressableAssets;
using UnityEngine.ResourceManagement.AsyncOperations;
using UnityEngine.ResourceManagement.ResourceProviders;
using UnityEngine.SceneManagement;

namespace GB.Core.Loading;

[Cpp2IlInjected.Token(Token = "0x20007C5")]
public class SceneLoadTask : ICompleteTracker
{
	[Cpp2IlInjected.Token(Token = "0x20007C6")]
	public delegate void OnLoaded(SceneLoadTask sceneLoaded);

	[Cpp2IlInjected.FieldOffset(Offset = "0x10")]
	[Cpp2IlInjected.Token(Token = "0x40027A1")]
	private LoadSceneMode _loadMode;

	[Cpp2IlInjected.FieldOffset(Offset = "0x14")]
	[Cpp2IlInjected.Token(Token = "0x40027A2")]
	private bool _activateOnLoad;

	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x40027A3")]
	private int _priority;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x40027A4")]
	private OnLoaded _onComplete;

	[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
	[Cpp2IlInjected.Token(Token = "0x40027A5")]
	private AssetReference _sceneDataRef;

	[Cpp2IlInjected.FieldOffset(Offset = "0x30")]
	[Cpp2IlInjected.Token(Token = "0x40027A6")]
	private AssetReference _sceneLoadRef;

	[Cpp2IlInjected.FieldOffset(Offset = "0x38")]
	[Cpp2IlInjected.Token(Token = "0x40027A7")]
	private SceneData _sceneData;

	[Cpp2IlInjected.FieldOffset(Offset = "0x40")]
	[Cpp2IlInjected.Token(Token = "0x40027A8")]
	private SceneInstance _sceneInstance;

	[Cpp2IlInjected.FieldOffset(Offset = "0x50")]
	[Cpp2IlInjected.Token(Token = "0x40027A9")]
	private AsyncOperationStatus _status;

	[Cpp2IlInjected.FieldOffset(Offset = "0x58")]
	[Cpp2IlInjected.Token(Token = "0x40027AA")]
	private ICompleteTracker _dataLoading;

	[Cpp2IlInjected.FieldOffset(Offset = "0x60")]
	[Cpp2IlInjected.Token(Token = "0x40027AB")]
	private AsyncOperationHandle<SceneInstance> _sceneLoading;

	[Cpp2IlInjected.FieldOffset(Offset = "0x80")]
	[Cpp2IlInjected.Token(Token = "0x40027AC")]
	private AsyncOperation _activateLoading;

	[Cpp2IlInjected.Token(Token = "0x170004C1")]
	public SceneData SceneData
	{
		[Cpp2IlInjected.Token(Token = "0x6002FA1")]
		[Cpp2IlInjected.Address(RVA = "0x4B6AD0", Offset = "0x4B5AD0", VA = "0x1804B6AD0")]
		get
		{
			return null;
		}
	}

	[Cpp2IlInjected.Token(Token = "0x170004C2")]
	public AsyncOperationStatus Status
	{
		[Cpp2IlInjected.Token(Token = "0x6002FA2")]
		[Cpp2IlInjected.Address(RVA = "0x566F50", Offset = "0x565F50", VA = "0x180566F50", Slot = "6")]
		get
		{
			return default(AsyncOperationStatus);
		}
	}

	[Cpp2IlInjected.Token(Token = "0x170004C3")]
	public bool IsDone
	{
		[Cpp2IlInjected.Token(Token = "0x6002FA3")]
		[Cpp2IlInjected.Address(RVA = "0x6CA930", Offset = "0x6C9930", VA = "0x1806CA930", Slot = "5")]
		get
		{
			return default(bool);
		}
	}

	[Cpp2IlInjected.Token(Token = "0x170004C4")]
	public bool Loading
	{
		[Cpp2IlInjected.Token(Token = "0x6002FAC")]
		[Cpp2IlInjected.Address(RVA = "0x6CB8E0", Offset = "0x6CA8E0", VA = "0x1806CB8E0")]
		get
		{
			return default(bool);
		}
	}

	[Cpp2IlInjected.Token(Token = "0x170004C5")]
	public bool Activated
	{
		[Cpp2IlInjected.Token(Token = "0x6002FAD")]
		[Cpp2IlInjected.Address(RVA = "0x6CBA10", Offset = "0x6CAA10", VA = "0x1806CBA10")]
		get
		{
			return default(bool);
		}
	}

	[Cpp2IlInjected.Token(Token = "0x170004C6")]
	public bool NeedsActivated
	{
		[Cpp2IlInjected.Token(Token = "0x6002FAE")]
		[Cpp2IlInjected.Address(RVA = "0x6CBA90", Offset = "0x6CAA90", VA = "0x1806CBA90")]
		get
		{
			return default(bool);
		}
	}

	[Cpp2IlInjected.Token(Token = "0x6002FA4")]
	[Cpp2IlInjected.Address(RVA = "0x6CA940", Offset = "0x6C9940", VA = "0x1806CA940")]
	internal SceneLoadTask(OnLoaded onComplete, LoadSceneMode loadMode = LoadSceneMode.Single, bool activateOnLoad = true, int priority = 100)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002FA5")]
	[Cpp2IlInjected.Address(RVA = "0x6CA960", Offset = "0x6C9960", VA = "0x1806CA960")]
	internal void LoadSceneWithData(AssetReference sceneDataRef, string key)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002FA6")]
	[Cpp2IlInjected.Address(RVA = "0x6CAB30", Offset = "0x6C9B30", VA = "0x1806CAB30")]
	internal void LoadScene(AssetReference sceneRef, string key)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002FA7")]
	[Cpp2IlInjected.Address(RVA = "0x6CACE0", Offset = "0x6C9CE0", VA = "0x1806CACE0")]
	private void OnDataLoaded(AsyncOperationStatus status, AssetReference item, object data)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002FA8")]
	[Cpp2IlInjected.Address(RVA = "0x6CB060", Offset = "0x6CA060", VA = "0x1806CB060")]
	private void OnSceneLoadCompleted(AsyncOperationHandle<SceneInstance> obj)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002FA9")]
	[Cpp2IlInjected.Address(RVA = "0x6CB200", Offset = "0x6CA200", VA = "0x1806CB200")]
	public void ActivateScene()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002FAA")]
	[Cpp2IlInjected.Address(RVA = "0x6CB5F0", Offset = "0x6CA5F0", VA = "0x1806CB5F0")]
	private void OnActivated(AsyncOperation obj)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002FAB")]
	[Cpp2IlInjected.Address(RVA = "0x6CB600", Offset = "0x6CA600", VA = "0x1806CB600", Slot = "4")]
	public float PercentComplete()
	{
		return default(float);
	}
}

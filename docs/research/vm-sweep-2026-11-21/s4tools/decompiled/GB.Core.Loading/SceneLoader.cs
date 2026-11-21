using System;
using System.Collections;
using System.Collections.Generic;
using System.Diagnostics;
using System.Runtime.CompilerServices;
using Audio;
using Cpp2IlInjected;
using GB.Data.Loading;
using GB.Game.Data;
using GB.Networking.Utils.Spawn;
using GB.Setup;
using GB.UI.Utils;
using UnityEngine;
using UnityEngine.AddressableAssets;
using UnityEngine.Networking;
using UnityEngine.ResourceManagement.AsyncOperations;
using UnityEngine.SceneManagement;

namespace GB.Core.Loading;

[Cpp2IlInjected.Token(Token = "0x20007C7")]
public class SceneLoader : MonoBehaviour, IAsyncResourceLoader
{
	[Cpp2IlInjected.Token(Token = "0x20007C8")]
	private class NetworkLoading : ILoadingSystem
	{
		[Cpp2IlInjected.FieldOffset(Offset = "0x10")]
		[Cpp2IlInjected.Token(Token = "0x40027B8")]
		private SceneLoader _sceneLoader;

		[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
		[Cpp2IlInjected.Token(Token = "0x40027B9")]
		private SceneLoadTask _loadingLevel;

		[Cpp2IlInjected.Token(Token = "0x170004D4")]
		public bool IsDone
		{
			[Cpp2IlInjected.Token(Token = "0x6002FD6")]
			[Cpp2IlInjected.Address(RVA = "0x6CD740", Offset = "0x6CC740", VA = "0x1806CD740", Slot = "11")]
			get
			{
				return default(bool);
			}
		}

		[Cpp2IlInjected.Token(Token = "0x170004D5")]
		public bool IsLoading
		{
			[Cpp2IlInjected.Token(Token = "0x6002FD7")]
			[Cpp2IlInjected.Address(RVA = "0x3D85B0", Offset = "0x3D75B0", VA = "0x1803D85B0", Slot = "4")]
			get
			{
				return default(bool);
			}
		}

		[Cpp2IlInjected.Token(Token = "0x170004D6")]
		public bool IsWaitingActivation
		{
			[Cpp2IlInjected.Token(Token = "0x6002FD8")]
			[Cpp2IlInjected.Address(RVA = "0x6CD750", Offset = "0x6CC750", VA = "0x1806CD750", Slot = "5")]
			get
			{
				return default(bool);
			}
		}

		[Cpp2IlInjected.Token(Token = "0x170004D7")]
		public bool IsActivated
		{
			[Cpp2IlInjected.Token(Token = "0x6002FD9")]
			[Cpp2IlInjected.Address(RVA = "0x6CD790", Offset = "0x6CC790", VA = "0x1806CD790", Slot = "7")]
			get
			{
				return default(bool);
			}
		}

		[Cpp2IlInjected.Token(Token = "0x170004D8")]
		public float Progression
		{
			[Cpp2IlInjected.Token(Token = "0x6002FDA")]
			[Cpp2IlInjected.Address(RVA = "0x6CD7B0", Offset = "0x6CC7B0", VA = "0x1806CD7B0", Slot = "10")]
			get
			{
				return default(float);
			}
		}

		[Cpp2IlInjected.Token(Token = "0x6002FD2")]
		[Cpp2IlInjected.Address(RVA = "0x385220", Offset = "0x384220", VA = "0x180385220")]
		internal NetworkLoading(SceneLoader loader)
		{
		}

		[Cpp2IlInjected.Token(Token = "0x6002FD3")]
		[Cpp2IlInjected.Address(RVA = "0x6CD5E0", Offset = "0x6CC5E0", VA = "0x1806CD5E0", Slot = "6")]
		public void ActivateScene()
		{
		}

		[Cpp2IlInjected.Token(Token = "0x6002FD4")]
		[Cpp2IlInjected.Address(RVA = "0x3E4FF0", Offset = "0x3E3FF0", VA = "0x1803E4FF0", Slot = "8")]
		public void CompleteLoad()
		{
		}

		[Cpp2IlInjected.Token(Token = "0x6002FD5")]
		[Cpp2IlInjected.Address(RVA = "0x6CD600", Offset = "0x6CC600", VA = "0x1806CD600", Slot = "9")]
		public void LoadScene(string map, LoadSceneMode mode)
		{
		}

		[Cpp2IlInjected.Token(Token = "0x6002FDB")]
		[Cpp2IlInjected.Address(RVA = "0x6CD7D0", Offset = "0x6CC7D0", VA = "0x1806CD7D0")]
		public void OnGUI()
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x20007C9")]
	[CompilerGenerated]
	private sealed class _003CDownloadScenes_003Ed__46 : IEnumerator<object>, IEnumerator, IDisposable
	{
		[Cpp2IlInjected.FieldOffset(Offset = "0x10")]
		[Cpp2IlInjected.Token(Token = "0x40027BA")]
		private int _003C_003E1__state;

		[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
		[Cpp2IlInjected.Token(Token = "0x40027BB")]
		private object _003C_003E2__current;

		[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
		[Cpp2IlInjected.Token(Token = "0x40027BC")]
		public SceneLoader _003C_003E4__this;

		[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
		[Cpp2IlInjected.Token(Token = "0x40027BD")]
		public AssetsDownloader downloader;

		[Cpp2IlInjected.FieldOffset(Offset = "0x30")]
		[Cpp2IlInjected.Token(Token = "0x40027BE")]
		public int endLoad;

		[Cpp2IlInjected.FieldOffset(Offset = "0x34")]
		[Cpp2IlInjected.Token(Token = "0x40027BF")]
		public int startLoad;

		[Cpp2IlInjected.FieldOffset(Offset = "0x38")]
		[Cpp2IlInjected.Token(Token = "0x40027C0")]
		private ICompleteTracker _003Cresult_003E5__2;

		[Cpp2IlInjected.FieldOffset(Offset = "0x40")]
		[Cpp2IlInjected.Token(Token = "0x40027C1")]
		private int _003Cstep_003E5__3;

		[Cpp2IlInjected.FieldOffset(Offset = "0x44")]
		[Cpp2IlInjected.Token(Token = "0x40027C2")]
		private int _003Cj_003E5__4;

		[Cpp2IlInjected.FieldOffset(Offset = "0x48")]
		[Cpp2IlInjected.Token(Token = "0x40027C3")]
		private AsyncOperationHandle<SceneData> _003CsceneDataResult_003E5__5;

		[Cpp2IlInjected.Token(Token = "0x170004D9")]
		object IEnumerator<object>.Current
		{
			[Cpp2IlInjected.Token(Token = "0x6002FDF")]
			[Cpp2IlInjected.Address(RVA = "0x386A00", Offset = "0x385A00", VA = "0x180386A00", Slot = "4")]
			[DebuggerHidden]
			get
			{
				return null;
			}
		}

		[Cpp2IlInjected.Token(Token = "0x170004DA")]
		object IEnumerator.Current
		{
			[Cpp2IlInjected.Token(Token = "0x6002FE1")]
			[Cpp2IlInjected.Address(RVA = "0x386A00", Offset = "0x385A00", VA = "0x180386A00", Slot = "7")]
			[DebuggerHidden]
			get
			{
				return null;
			}
		}

		[Cpp2IlInjected.Token(Token = "0x6002FDC")]
		[Cpp2IlInjected.Address(RVA = "0x3862D0", Offset = "0x3852D0", VA = "0x1803862D0")]
		[DebuggerHidden]
		public _003CDownloadScenes_003Ed__46(int _003C_003E1__state)
		{
		}

		[Cpp2IlInjected.Token(Token = "0x6002FDD")]
		[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40", Slot = "5")]
		[DebuggerHidden]
		void IDisposable.Dispose()
		{
		}

		[Cpp2IlInjected.Token(Token = "0x6002FDE")]
		[Cpp2IlInjected.Address(RVA = "0x6CDCF0", Offset = "0x6CCCF0", VA = "0x1806CDCF0", Slot = "6")]
		private bool MoveNext()
		{
			return default(bool);
		}

		[Cpp2IlInjected.Token(Token = "0x6002FE0")]
		[Cpp2IlInjected.Address(RVA = "0x6CE560", Offset = "0x6CD560", VA = "0x1806CE560", Slot = "8")]
		[DebuggerHidden]
		void IEnumerator.Reset()
		{
		}
	}

	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x40027AE")]
	[SerializeField]
	private AssetReference _sceneDataRef;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x40027AF")]
	[SerializeField]
	private AssetReference _defaultSceneRef;

	[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
	[Cpp2IlInjected.Token(Token = "0x40027B0")]
	private string _currentScene;

	[Cpp2IlInjected.FieldOffset(Offset = "0x30")]
	[Cpp2IlInjected.Token(Token = "0x40027B1")]
	private string _currentKey;

	[Cpp2IlInjected.FieldOffset(Offset = "0x38")]
	[Cpp2IlInjected.Token(Token = "0x40027B2")]
	private IDataCache _sceneList;

	[Cpp2IlInjected.FieldOffset(Offset = "0x40")]
	[Cpp2IlInjected.Token(Token = "0x40027B3")]
	private SceneData _defaultSceneData;

	[Cpp2IlInjected.FieldOffset(Offset = "0x48")]
	[Cpp2IlInjected.Token(Token = "0x40027B4")]
	private SceneData _sceneData;

	[Cpp2IlInjected.FieldOffset(Offset = "0x50")]
	[Cpp2IlInjected.Token(Token = "0x40027B5")]
	private NetworkLoading _networkLoader;

	[Cpp2IlInjected.FieldOffset(Offset = "0x58")]
	[Cpp2IlInjected.Token(Token = "0x40027B6")]
	private bool _isSceneListLoading;

	[Cpp2IlInjected.FieldOffset(Offset = "0x59")]
	[Cpp2IlInjected.Token(Token = "0x40027B7")]
	private bool _isDefaultSceneLoading;

	[Cpp2IlInjected.Token(Token = "0x170004C7")]
	public string CurrentScene
	{
		[Cpp2IlInjected.Token(Token = "0x6002FB6")]
		[Cpp2IlInjected.Address(RVA = "0x3D5DE0", Offset = "0x3D4DE0", VA = "0x1803D5DE0")]
		get
		{
			return null;
		}
	}

	[Cpp2IlInjected.Token(Token = "0x170004C8")]
	public string CurrentKey
	{
		[Cpp2IlInjected.Token(Token = "0x6002FB7")]
		[Cpp2IlInjected.Address(RVA = "0x5777F0", Offset = "0x5767F0", VA = "0x1805777F0")]
		get
		{
			return null;
		}
	}

	[Cpp2IlInjected.Token(Token = "0x170004C9")]
	public AssetReference SceneRef
	{
		[Cpp2IlInjected.Token(Token = "0x6002FB8")]
		[Cpp2IlInjected.Address(RVA = "0x6CBC70", Offset = "0x6CAC70", VA = "0x1806CBC70")]
		get
		{
			return null;
		}
	}

	[Cpp2IlInjected.Token(Token = "0x170004CA")]
	public SpawnList SpawnList
	{
		[Cpp2IlInjected.Token(Token = "0x6002FB9")]
		[Cpp2IlInjected.Address(RVA = "0x6CBC80", Offset = "0x6CAC80", VA = "0x1806CBC80")]
		get
		{
			return null;
		}
	}

	[Cpp2IlInjected.Token(Token = "0x170004CB")]
	public SpawnPatternCarrier SpawnPattern
	{
		[Cpp2IlInjected.Token(Token = "0x6002FBA")]
		[Cpp2IlInjected.Address(RVA = "0x6CBCB0", Offset = "0x6CACB0", VA = "0x1806CBCB0")]
		get
		{
			return null;
		}
	}

	[Cpp2IlInjected.Token(Token = "0x170004CC")]
	public WavesData WavesData
	{
		[Cpp2IlInjected.Token(Token = "0x6002FBB")]
		[Cpp2IlInjected.Address(RVA = "0x6CBCE0", Offset = "0x6CACE0", VA = "0x1806CBCE0")]
		get
		{
			return null;
		}
	}

	[Cpp2IlInjected.Token(Token = "0x170004CD")]
	public RumbleData RumbleData
	{
		[Cpp2IlInjected.Token(Token = "0x6002FBC")]
		[Cpp2IlInjected.Address(RVA = "0x6CBD10", Offset = "0x6CAD10", VA = "0x1806CBD10")]
		get
		{
			return null;
		}
	}

	[Cpp2IlInjected.Token(Token = "0x170004CE")]
	public FootballData FootballData
	{
		[Cpp2IlInjected.Token(Token = "0x6002FBD")]
		[Cpp2IlInjected.Address(RVA = "0x6CBD40", Offset = "0x6CAD40", VA = "0x1806CBD40")]
		get
		{
			return null;
		}
	}

	[Cpp2IlInjected.Token(Token = "0x170004CF")]
	public CaptureTheFlagData CaptureTheFlagData
	{
		[Cpp2IlInjected.Token(Token = "0x6002FBE")]
		[Cpp2IlInjected.Address(RVA = "0x6CBD70", Offset = "0x6CAD70", VA = "0x1806CBD70")]
		get
		{
			return null;
		}
	}

	[Cpp2IlInjected.Token(Token = "0x170004D0")]
	public KingOfTheHillData KingOfTheHillData
	{
		[Cpp2IlInjected.Token(Token = "0x6002FBF")]
		[Cpp2IlInjected.Address(RVA = "0x6CBDA0", Offset = "0x6CADA0", VA = "0x1806CBDA0")]
		get
		{
			return null;
		}
	}

	[Cpp2IlInjected.Token(Token = "0x170004D1")]
	public IDataCache ModeOverrides
	{
		[Cpp2IlInjected.Token(Token = "0x6002FC0")]
		[Cpp2IlInjected.Address(RVA = "0x6CBDD0", Offset = "0x6CADD0", VA = "0x1806CBDD0")]
		get
		{
			return null;
		}
	}

	[Cpp2IlInjected.Token(Token = "0x170004D2")]
	public SceneAudioConfig SceneAudioConfig
	{
		[Cpp2IlInjected.Token(Token = "0x6002FC1")]
		[Cpp2IlInjected.Address(RVA = "0x6CBE00", Offset = "0x6CAE00", VA = "0x1806CBE00")]
		get
		{
			return null;
		}
	}

	[Cpp2IlInjected.Token(Token = "0x170004D3")]
	public SceneAudioConfig DefaultSceneAudioConfig
	{
		[Cpp2IlInjected.Token(Token = "0x6002FC2")]
		[Cpp2IlInjected.Address(RVA = "0x6CBE30", Offset = "0x6CAE30", VA = "0x1806CBE30")]
		get
		{
			return null;
		}
	}

	[Cpp2IlInjected.Token(Token = "0x14000090")]
	public static event Action OnSceneDataLoaded
	{
		[Cpp2IlInjected.Token(Token = "0x6002FB4")]
		[Cpp2IlInjected.Address(RVA = "0x6CBB10", Offset = "0x6CAB10", VA = "0x1806CBB10")]
		[CompilerGenerated]
		add
		{
		}
		[Cpp2IlInjected.Token(Token = "0x6002FB5")]
		[Cpp2IlInjected.Address(RVA = "0x6CBBC0", Offset = "0x6CABC0", VA = "0x1806CBBC0")]
		[CompilerGenerated]
		remove
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x6002FB3")]
	[Cpp2IlInjected.Address(RVA = "0x6CBAD0", Offset = "0x6CAAD0", VA = "0x1806CBAD0")]
	[RuntimeInitializeOnLoadMethod(RuntimeInitializeLoadType.SubsystemRegistration)]
	private static void ResetStatics()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002FC3")]
	[Cpp2IlInjected.Address(RVA = "0x6CBE40", Offset = "0x6CAE40", VA = "0x1806CBE40")]
	private void Awake()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002FC4")]
	[Cpp2IlInjected.Address(RVA = "0x6CBF40", Offset = "0x6CAF40", VA = "0x1806CBF40")]
	private void OnSceneUnloaded(Scene arg0)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002FC5")]
	[Cpp2IlInjected.Address(RVA = "0x6CC130", Offset = "0x6CB130", VA = "0x1806CC130")]
	private void OnDestroy()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002FC6")]
	[Cpp2IlInjected.Address(RVA = "0x6CC260", Offset = "0x6CB260", VA = "0x1806CC260")]
	public void LoadMainMenuWithLoadingScreen(bool setupMenu = true, bool disconnectNetwork = true)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002FC7")]
	[Cpp2IlInjected.Address(RVA = "0x6CC540", Offset = "0x6CB540", VA = "0x1806CC540")]
	public SceneLoadTask LoadScene(string key, LoadSceneMode loadMode = LoadSceneMode.Single, bool activateOnLoad = true, int priority = 100)
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x6002FC8")]
	[Cpp2IlInjected.Address(RVA = "0x6CC9F0", Offset = "0x6CB9F0", VA = "0x1806CC9F0")]
	private void OnSceneLoaded(SceneLoadTask task)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002FC9")]
	[Cpp2IlInjected.Address(RVA = "0x6CCAF0", Offset = "0x6CBAF0", VA = "0x1806CCAF0")]
	[IteratorStateMachine(typeof(_003CDownloadScenes_003Ed__46))]
	public IEnumerator DownloadScenes(AssetsDownloader downloader, LoadingBar loadBar, int startLoad, int endLoad)
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x6002FCA")]
	[Cpp2IlInjected.Address(RVA = "0x6CCB70", Offset = "0x6CBB70", VA = "0x1806CCB70", Slot = "4")]
	public void BeginAsyncLoading()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002FCB")]
	[Cpp2IlInjected.Address(RVA = "0x6CCF10", Offset = "0x6CBF10", VA = "0x1806CCF10", Slot = "5")]
	public IList<object> GetAssetKeys()
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x6002FCC")]
	[Cpp2IlInjected.Address(RVA = "0x6CCFA0", Offset = "0x6CBFA0", VA = "0x1806CCFA0")]
	private void OnSceneListComplete(AsyncOperationStatus result, AssetReference assetRef, object data)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002FCD")]
	[Cpp2IlInjected.Address(RVA = "0x6CD060", Offset = "0x6CC060", VA = "0x1806CD060")]
	private void OnDefaultSceneComplete(AsyncOperationStatus result, AssetReference assetRef, object data)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002FCE")]
	[Cpp2IlInjected.Address(RVA = "0x6CD120", Offset = "0x6CC120", VA = "0x1806CD120", Slot = "6")]
	public bool HasFinishedAsyncLoading()
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x6002FCF")]
	[Cpp2IlInjected.Address(RVA = "0x6CD240", Offset = "0x6CC240", VA = "0x1806CD240", Slot = "7")]
	public bool HasErrors()
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x6002FD0")]
	[Cpp2IlInjected.Address(RVA = "0x6CD450", Offset = "0x6CC450", VA = "0x1806CD450")]
	public SceneLoader()
	{
	}
}

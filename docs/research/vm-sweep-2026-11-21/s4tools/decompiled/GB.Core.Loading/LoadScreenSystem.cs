using System;
using System.Collections;
using System.Collections.Generic;
using System.Diagnostics;
using System.Runtime.CompilerServices;
using System.Runtime.InteropServices;
using Cpp2IlInjected;
using GB.Setup;
using UnityEngine;

namespace GB.Core.Loading;

[Cpp2IlInjected.Token(Token = "0x20007C1")]
public class LoadScreenSystem : MonoBehaviour, IAsyncResourceLoader
{
	[Cpp2IlInjected.Token(Token = "0x20007C4")]
	[CompilerGenerated]
	private sealed class _003CAwaitPrepPipeCompletion_003Ed__51 : IEnumerator<object>, IEnumerator, IDisposable
	{
		[Cpp2IlInjected.FieldOffset(Offset = "0x10")]
		[Cpp2IlInjected.Token(Token = "0x400279C")]
		private int _003C_003E1__state;

		[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
		[Cpp2IlInjected.Token(Token = "0x400279D")]
		private object _003C_003E2__current;

		[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
		[Cpp2IlInjected.Token(Token = "0x400279E")]
		public LoadScreenSystem _003C_003E4__this;

		[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
		[Cpp2IlInjected.Token(Token = "0x400279F")]
		public Action onComplete;

		[Cpp2IlInjected.FieldOffset(Offset = "0x30")]
		[Cpp2IlInjected.Token(Token = "0x40027A0")]
		private bool _003Ccomplete_003E5__2;

		[Cpp2IlInjected.Token(Token = "0x170004BF")]
		object IEnumerator<object>.Current
		{
			[Cpp2IlInjected.Token(Token = "0x6002F9E")]
			[Cpp2IlInjected.Address(RVA = "0x386A00", Offset = "0x385A00", VA = "0x180386A00", Slot = "4")]
			[DebuggerHidden]
			get
			{
				return null;
			}
		}

		[Cpp2IlInjected.Token(Token = "0x170004C0")]
		object IEnumerator.Current
		{
			[Cpp2IlInjected.Token(Token = "0x6002FA0")]
			[Cpp2IlInjected.Address(RVA = "0x386A00", Offset = "0x385A00", VA = "0x180386A00", Slot = "7")]
			[DebuggerHidden]
			get
			{
				return null;
			}
		}

		[Cpp2IlInjected.Token(Token = "0x6002F9B")]
		[Cpp2IlInjected.Address(RVA = "0x3862D0", Offset = "0x3852D0", VA = "0x1803862D0")]
		[DebuggerHidden]
		public _003CAwaitPrepPipeCompletion_003Ed__51(int _003C_003E1__state)
		{
		}

		[Cpp2IlInjected.Token(Token = "0x6002F9C")]
		[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40", Slot = "5")]
		[DebuggerHidden]
		void IDisposable.Dispose()
		{
		}

		[Cpp2IlInjected.Token(Token = "0x6002F9D")]
		[Cpp2IlInjected.Address(RVA = "0x6CA710", Offset = "0x6C9710", VA = "0x1806CA710", Slot = "6")]
		private bool MoveNext()
		{
			return default(bool);
		}

		[Cpp2IlInjected.Token(Token = "0x6002F9F")]
		[Cpp2IlInjected.Address(RVA = "0x6CA8E0", Offset = "0x6C98E0", VA = "0x1806CA8E0", Slot = "8")]
		[DebuggerHidden]
		void IEnumerator.Reset()
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x400277D")]
	private const string LOADING_ADDRESSABLE_LABEL = "Loading";

	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x400277E")]
	private float LoadScreenFadeTime;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x4002782")]
	private List<IEnumerator> _showPrepPipePrimedActions;

	[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
	[Cpp2IlInjected.Token(Token = "0x4002783")]
	private float minimumLoadScreenTime;

	[Cpp2IlInjected.FieldOffset(Offset = "0x2C")]
	[Cpp2IlInjected.Token(Token = "0x4002784")]
	private float timeOnLoadScreen;

	[Cpp2IlInjected.FieldOffset(Offset = "0x30")]
	[Cpp2IlInjected.Token(Token = "0x4002785")]
	private bool HideFadeActive;

	[Cpp2IlInjected.FieldOffset(Offset = "0x31")]
	[Cpp2IlInjected.Token(Token = "0x4002786")]
	private bool ShowFadeActive;

	[Cpp2IlInjected.FieldOffset(Offset = "0x38")]
	[Cpp2IlInjected.Token(Token = "0x4002787")]
	private Action internalOnHideCompleted;

	[Cpp2IlInjected.FieldOffset(Offset = "0x40")]
	[Cpp2IlInjected.Token(Token = "0x4002788")]
	private Action internalOnShowCompleted;

	[Cpp2IlInjected.FieldOffset(Offset = "0x48")]
	[Cpp2IlInjected.Token(Token = "0x4002789")]
	private bool loadScreenActive;

	[Cpp2IlInjected.FieldOffset(Offset = "0x4C")]
	[Cpp2IlInjected.Token(Token = "0x400278A")]
	private CameraClearFlags loadScreenClearFlags;

	[Cpp2IlInjected.FieldOffset(Offset = "0x50")]
	[Cpp2IlInjected.Token(Token = "0x400278B")]
	private Color loadScreenBackgroundColour;

	[Cpp2IlInjected.FieldOffset(Offset = "0x60")]
	[Cpp2IlInjected.Token(Token = "0x400278C")]
	private LayerMask loadScreenCullMask;

	[Cpp2IlInjected.FieldOffset(Offset = "0x64")]
	[Cpp2IlInjected.Token(Token = "0x400278D")]
	private CameraClearFlags inGameClearFlags;

	[Cpp2IlInjected.FieldOffset(Offset = "0x68")]
	[Cpp2IlInjected.Token(Token = "0x400278E")]
	private Color inGameClearColour;

	[Cpp2IlInjected.FieldOffset(Offset = "0x78")]
	[Cpp2IlInjected.Token(Token = "0x400278F")]
	private LayerMask inGameCullMask;

	[Cpp2IlInjected.FieldOffset(Offset = "0x80")]
	[Cpp2IlInjected.Token(Token = "0x4002790")]
	private LoadScreenDisplayHandler _displayHandlerRef;

	[Cpp2IlInjected.Token(Token = "0x170004BD")]
	public bool LoadScreenActive
	{
		[Cpp2IlInjected.Token(Token = "0x6002F7A")]
		[Cpp2IlInjected.Address(RVA = "0x508C30", Offset = "0x507C30", VA = "0x180508C30")]
		get
		{
			return default(bool);
		}
	}

	[Cpp2IlInjected.Token(Token = "0x170004BE")]
	public LoadScreenDisplayHandler LoadingScreen
	{
		[Cpp2IlInjected.Token(Token = "0x6002F7B")]
		[Cpp2IlInjected.Address(RVA = "0x6C7AF0", Offset = "0x6C6AF0", VA = "0x1806C7AF0")]
		get
		{
			return null;
		}
	}

	[Cpp2IlInjected.Token(Token = "0x1400008D")]
	public static event Action PreLoadingScreenShown
	{
		[Cpp2IlInjected.Token(Token = "0x6002F73")]
		[Cpp2IlInjected.Address(RVA = "0x6C7670", Offset = "0x6C6670", VA = "0x1806C7670")]
		[CompilerGenerated]
		add
		{
		}
		[Cpp2IlInjected.Token(Token = "0x6002F74")]
		[Cpp2IlInjected.Address(RVA = "0x6C7720", Offset = "0x6C6720", VA = "0x1806C7720")]
		[CompilerGenerated]
		remove
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x1400008E")]
	public static event Action OnLoadingScreenShown
	{
		[Cpp2IlInjected.Token(Token = "0x6002F75")]
		[Cpp2IlInjected.Address(RVA = "0x6C77D0", Offset = "0x6C67D0", VA = "0x1806C77D0")]
		[CompilerGenerated]
		add
		{
		}
		[Cpp2IlInjected.Token(Token = "0x6002F76")]
		[Cpp2IlInjected.Address(RVA = "0x6C7880", Offset = "0x6C6880", VA = "0x1806C7880")]
		[CompilerGenerated]
		remove
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x1400008F")]
	public static event Action OnLoadingScreenHidden
	{
		[Cpp2IlInjected.Token(Token = "0x6002F77")]
		[Cpp2IlInjected.Address(RVA = "0x6C7930", Offset = "0x6C6930", VA = "0x1806C7930")]
		[CompilerGenerated]
		add
		{
		}
		[Cpp2IlInjected.Token(Token = "0x6002F78")]
		[Cpp2IlInjected.Address(RVA = "0x6C79E0", Offset = "0x6C69E0", VA = "0x1806C79E0")]
		[CompilerGenerated]
		remove
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x6002F79")]
	[Cpp2IlInjected.Address(RVA = "0x6C7A90", Offset = "0x6C6A90", VA = "0x1806C7A90")]
	[RuntimeInitializeOnLoadMethod(RuntimeInitializeLoadType.SubsystemRegistration)]
	private static void ResetStatics()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002F7C")]
	[Cpp2IlInjected.Address(RVA = "0x6C7C10", Offset = "0x6C6C10", VA = "0x1806C7C10")]
	private void Awake()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002F7D")]
	[Cpp2IlInjected.Address(RVA = "0x6C7E10", Offset = "0x6C6E10", VA = "0x1806C7E10", Slot = "4")]
	public void BeginAsyncLoading()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002F7E")]
	[Cpp2IlInjected.Address(RVA = "0x6C7E40", Offset = "0x6C6E40", VA = "0x1806C7E40", Slot = "5")]
	public IList<object> GetAssetKeys()
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x6002F7F")]
	[Cpp2IlInjected.Address(RVA = "0x6C7ED0", Offset = "0x6C6ED0", VA = "0x1806C7ED0", Slot = "6")]
	public bool HasFinishedAsyncLoading()
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x6002F80")]
	[Cpp2IlInjected.Address(RVA = "0x6C7F00", Offset = "0x6C6F00", VA = "0x1806C7F00", Slot = "7")]
	public bool HasErrors()
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x6002F81")]
	[Cpp2IlInjected.Address(RVA = "0x6C7F50", Offset = "0x6C6F50", VA = "0x1806C7F50")]
	private void Start()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002F82")]
	[Cpp2IlInjected.Address(RVA = "0x6C82C0", Offset = "0x6C72C0", VA = "0x1806C82C0")]
	private void OnDestroy()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002F83")]
	[Cpp2IlInjected.Address(RVA = "0x6C8660", Offset = "0x6C7660", VA = "0x1806C8660")]
	public void RepositionImage()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002F84")]
	[Cpp2IlInjected.Address(RVA = "0x6C8690", Offset = "0x6C7690", VA = "0x1806C8690")]
	private void Update()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002F85")]
	[Cpp2IlInjected.Address(RVA = "0x6C8710", Offset = "0x6C7710", VA = "0x1806C8710")]
	public void PrepareEventResponses()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002F86")]
	[Cpp2IlInjected.Address(RVA = "0x6C87D0", Offset = "0x6C77D0", VA = "0x1806C87D0")]
	private void RegisterEventResponsesClient()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002F87")]
	[Cpp2IlInjected.Address(RVA = "0x6C8980", Offset = "0x6C7980", VA = "0x1806C8980")]
	private void RegisterEventResponsesServer()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002F88")]
	[Cpp2IlInjected.Address(RVA = "0x6C8A80", Offset = "0x6C7A80", VA = "0x1806C8A80")]
	private void OnJoinedGame()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002F89")]
	[Cpp2IlInjected.Address(RVA = "0x6C8AD0", Offset = "0x6C7AD0", VA = "0x1806C8AD0")]
	private void PrepareLoadScreen()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002F8A")]
	[Cpp2IlInjected.Address(RVA = "0x6C8BD0", Offset = "0x6C7BD0", VA = "0x1806C8BD0")]
	private void OnNewLevelLoad()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002F8B")]
	[Cpp2IlInjected.Address(RVA = "0x6C8D30", Offset = "0x6C7D30", VA = "0x1806C8D30")]
	private void HidePersistantUI()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002F8C")]
	[Cpp2IlInjected.Address(RVA = "0x6C8D90", Offset = "0x6C7D90", VA = "0x1806C8D90")]
	public void OverrideStoredCameraDetails(LayerMask newMask, CameraClearFlags clearFlags)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002F8D")]
	[Cpp2IlInjected.Address(RVA = "0x6C8DA0", Offset = "0x6C7DA0", VA = "0x1806C8DA0")]
	public void RegisterPrepPipeRequirement(IEnumerator coroutine)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002F8E")]
	[Cpp2IlInjected.Address(RVA = "0x6C8E90", Offset = "0x6C7E90", VA = "0x1806C8E90")]
	public void ShowLoadingScreen(float minimumDisplayTime, [Optional] Action onCompleteResponse, float fadeTimeOverride = -1f, bool overridePrepPipe = false)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002F8F")]
	[Cpp2IlInjected.Address(RVA = "0x6C92E0", Offset = "0x6C82E0", VA = "0x1806C92E0")]
	public void HideLoadingScreen([Optional] Action onCompleteResponse, float fadeTimeOverride = -1f, bool forceOverride = false)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002F90")]
	[Cpp2IlInjected.Address(RVA = "0x6C96C0", Offset = "0x6C86C0", VA = "0x1806C96C0")]
	[IteratorStateMachine(typeof(_003CAwaitPrepPipeCompletion_003Ed__51))]
	private IEnumerator AwaitPrepPipeCompletion(Action onComplete)
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x6002F91")]
	[Cpp2IlInjected.Address(RVA = "0x6C9720", Offset = "0x6C8720", VA = "0x1806C9720")]
	public LoadScreenSystem()
	{
	}
}

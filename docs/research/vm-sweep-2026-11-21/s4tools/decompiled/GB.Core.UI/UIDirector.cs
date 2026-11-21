using System;
using System.Collections;
using System.Collections.Generic;
using System.Diagnostics;
using System.Runtime.CompilerServices;
using Cpp2IlInjected;
using GB.Data.Loading;
using GB.Networking.Messaging.Messages;
using UnityEngine;
using UnityEngine.SceneManagement;
using UnityEngine.UI;

namespace GB.Core.UI;

[Cpp2IlInjected.Token(Token = "0x20007A7")]
public class UIDirector : MonoBehaviour
{
	[Cpp2IlInjected.Token(Token = "0x20007A9")]
	[CompilerGenerated]
	private sealed class _003CReselectHack_003Ed__53 : IEnumerator<object>, IEnumerator, IDisposable
	{
		[Cpp2IlInjected.FieldOffset(Offset = "0x10")]
		[Cpp2IlInjected.Token(Token = "0x4002709")]
		private int _003C_003E1__state;

		[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
		[Cpp2IlInjected.Token(Token = "0x400270A")]
		private object _003C_003E2__current;

		[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
		[Cpp2IlInjected.Token(Token = "0x400270B")]
		public UIDirector _003C_003E4__this;

		[Cpp2IlInjected.Token(Token = "0x170004B4")]
		object IEnumerator<object>.Current
		{
			[Cpp2IlInjected.Token(Token = "0x6002F00")]
			[Cpp2IlInjected.Address(RVA = "0x386A00", Offset = "0x385A00", VA = "0x180386A00", Slot = "4")]
			[DebuggerHidden]
			get
			{
				return null;
			}
		}

		[Cpp2IlInjected.Token(Token = "0x170004B5")]
		object IEnumerator.Current
		{
			[Cpp2IlInjected.Token(Token = "0x6002F02")]
			[Cpp2IlInjected.Address(RVA = "0x386A00", Offset = "0x385A00", VA = "0x180386A00", Slot = "7")]
			[DebuggerHidden]
			get
			{
				return null;
			}
		}

		[Cpp2IlInjected.Token(Token = "0x6002EFD")]
		[Cpp2IlInjected.Address(RVA = "0x3862D0", Offset = "0x3852D0", VA = "0x1803862D0")]
		[DebuggerHidden]
		public _003CReselectHack_003Ed__53(int _003C_003E1__state)
		{
		}

		[Cpp2IlInjected.Token(Token = "0x6002EFE")]
		[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40", Slot = "5")]
		[DebuggerHidden]
		void IDisposable.Dispose()
		{
		}

		[Cpp2IlInjected.Token(Token = "0x6002EFF")]
		[Cpp2IlInjected.Address(RVA = "0x69D430", Offset = "0x69C430", VA = "0x18069D430", Slot = "6")]
		private bool MoveNext()
		{
			return default(bool);
		}

		[Cpp2IlInjected.Token(Token = "0x6002F01")]
		[Cpp2IlInjected.Address(RVA = "0x69D760", Offset = "0x69C760", VA = "0x18069D760", Slot = "8")]
		[DebuggerHidden]
		void IEnumerator.Reset()
		{
		}
	}

	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x40026F7")]
	[SerializeField]
	private Canvas LevelLoadingCanvas;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x40026F8")]
	[SerializeField]
	private GameObject DefaultModalPrefab;

	[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
	[Cpp2IlInjected.Token(Token = "0x40026F9")]
	[SerializeField]
	private ResourceCache _resources;

	[Cpp2IlInjected.FieldOffset(Offset = "0x30")]
	[Cpp2IlInjected.Token(Token = "0x40026FA")]
	public float blurTime;

	[Cpp2IlInjected.FieldOffset(Offset = "0x38")]
	[Cpp2IlInjected.Token(Token = "0x40026FB")]
	public string currentSceneName;

	[Cpp2IlInjected.FieldOffset(Offset = "0x40")]
	[Cpp2IlInjected.Token(Token = "0x40026FC")]
	private bool _showNameBars;

	[Cpp2IlInjected.FieldOffset(Offset = "0x41")]
	[Cpp2IlInjected.Token(Token = "0x40026FD")]
	private bool isMessageAllowed;

	[Cpp2IlInjected.FieldOffset(Offset = "0x42")]
	[Cpp2IlInjected.Token(Token = "0x40026FE")]
	private bool ShowModalBlocked;

	[Cpp2IlInjected.FieldOffset(Offset = "0x58")]
	[Cpp2IlInjected.Token(Token = "0x4002701")]
	private string _onLoadscreenHidden_disconnectReason;

	[Cpp2IlInjected.FieldOffset(Offset = "0x60")]
	[Cpp2IlInjected.Token(Token = "0x4002702")]
	private string _sceneChanged_disconnectReason;

	[Cpp2IlInjected.FieldOffset(Offset = "0x68")]
	[Cpp2IlInjected.Token(Token = "0x4002703")]
	private List<ModalHandler> _currentModals;

	[Cpp2IlInjected.FieldOffset(Offset = "0x70")]
	[Cpp2IlInjected.Token(Token = "0x4002704")]
	private Selectable _previousSelected;

	[Cpp2IlInjected.FieldOffset(Offset = "0x78")]
	[Cpp2IlInjected.Token(Token = "0x4002705")]
	private Coroutine _ReselectorHack;

	[Cpp2IlInjected.FieldOffset(Offset = "0x80")]
	[Cpp2IlInjected.Token(Token = "0x4002706")]
	private Canvas[] _previousCanvases;

	[Cpp2IlInjected.Token(Token = "0x170004B1")]
	public ResourceCache Resources
	{
		[Cpp2IlInjected.Token(Token = "0x6002ECD")]
		[Cpp2IlInjected.Address(RVA = "0x3D5DE0", Offset = "0x3D4DE0", VA = "0x1803D5DE0")]
		get
		{
			return null;
		}
	}

	[Cpp2IlInjected.Token(Token = "0x170004B2")]
	public bool ShowingModal
	{
		[Cpp2IlInjected.Token(Token = "0x6002ECE")]
		[Cpp2IlInjected.Address(RVA = "0x697CE0", Offset = "0x696CE0", VA = "0x180697CE0")]
		get
		{
			return default(bool);
		}
	}

	[Cpp2IlInjected.Token(Token = "0x170004B3")]
	public bool ShowNameBars
	{
		[Cpp2IlInjected.Token(Token = "0x6002EF5")]
		[Cpp2IlInjected.Address(RVA = "0x59BA00", Offset = "0x59AA00", VA = "0x18059BA00")]
		get
		{
			return default(bool);
		}
		[Cpp2IlInjected.Token(Token = "0x6002EF6")]
		[Cpp2IlInjected.Address(RVA = "0x69CF70", Offset = "0x69BF70", VA = "0x18069CF70")]
		set
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x1400008A")]
	public event Action OnDisconnectUIClosed
	{
		[Cpp2IlInjected.Token(Token = "0x6002ECF")]
		[Cpp2IlInjected.Address(RVA = "0x697D30", Offset = "0x696D30", VA = "0x180697D30")]
		[CompilerGenerated]
		add
		{
		}
		[Cpp2IlInjected.Token(Token = "0x6002ED0")]
		[Cpp2IlInjected.Address(RVA = "0x697DC0", Offset = "0x696DC0", VA = "0x180697DC0")]
		[CompilerGenerated]
		remove
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x1400008B")]
	public event Action<string> OnDisconnectUIOverride
	{
		[Cpp2IlInjected.Token(Token = "0x6002ED1")]
		[Cpp2IlInjected.Address(RVA = "0x697E50", Offset = "0x696E50", VA = "0x180697E50")]
		[CompilerGenerated]
		add
		{
		}
		[Cpp2IlInjected.Token(Token = "0x6002ED2")]
		[Cpp2IlInjected.Address(RVA = "0x697F60", Offset = "0x696F60", VA = "0x180697F60")]
		[CompilerGenerated]
		remove
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x6002ED3")]
	[Cpp2IlInjected.Address(RVA = "0x698070", Offset = "0x697070", VA = "0x180698070")]
	private void Start()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002ED4")]
	[Cpp2IlInjected.Address(RVA = "0x698510", Offset = "0x697510", VA = "0x180698510")]
	private void Update()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002ED5")]
	[Cpp2IlInjected.Address(RVA = "0x6988B0", Offset = "0x6978B0", VA = "0x1806988B0")]
	private void OnEnable()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002ED6")]
	[Cpp2IlInjected.Address(RVA = "0x6989F0", Offset = "0x6979F0", VA = "0x1806989F0")]
	private void OnDisable()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002ED7")]
	[Cpp2IlInjected.Address(RVA = "0x698C30", Offset = "0x697C30", VA = "0x180698C30")]
	private void OnDestroy()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002ED8")]
	[Cpp2IlInjected.Address(RVA = "0x699040", Offset = "0x698040", VA = "0x180699040")]
	public void RegisterWithNetworkManager()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002ED9")]
	[Cpp2IlInjected.Address(RVA = "0x699140", Offset = "0x698140", VA = "0x180699140")]
	private void OnLoadingScreenShown()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002EDA")]
	[Cpp2IlInjected.Address(RVA = "0x699160", Offset = "0x698160", VA = "0x180699160")]
	private void OnLoadingScreenHidden()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002EDB")]
	[Cpp2IlInjected.Address(RVA = "0x6991B0", Offset = "0x6981B0", VA = "0x1806991B0")]
	private void OnPauseToggled()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002EDC")]
	[Cpp2IlInjected.Address(RVA = "0x699290", Offset = "0x698290", VA = "0x180699290")]
	private void OnClientDisconnected(string message)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002EDD")]
	[Cpp2IlInjected.Address(RVA = "0x699320", Offset = "0x698320", VA = "0x180699320")]
	private void SpawnDegradingMessage(NetServerMessage message)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002EDE")]
	[Cpp2IlInjected.Address(RVA = "0x699530", Offset = "0x698530", VA = "0x180699530")]
	private void PlatformSystemMessenger_OnMessageChange(bool active)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002EDF")]
	[Cpp2IlInjected.Address(RVA = "0x6995F0", Offset = "0x6985F0", VA = "0x1806995F0")]
	private void SceneManager_sceneLoaded(Scene arg0, LoadSceneMode arg1)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002EE0")]
	[Cpp2IlInjected.Address(RVA = "0x699AA0", Offset = "0x698AA0", VA = "0x180699AA0")]
	public void HideCurrentModal()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002EE1")]
	[Cpp2IlInjected.Address(RVA = "0x699C30", Offset = "0x698C30", VA = "0x180699C30")]
	public void ShowCurrentModal()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002EE2")]
	[Cpp2IlInjected.Address(RVA = "0x699EE0", Offset = "0x698EE0", VA = "0x180699EE0")]
	public void SetPreviousCanvasesActive(bool active)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002EE3")]
	[Cpp2IlInjected.Address(RVA = "0x69A170", Offset = "0x699170", VA = "0x18069A170")]
	private void HandleFailedConnection()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002EE4")]
	[Cpp2IlInjected.Address(RVA = "0x69A200", Offset = "0x699200", VA = "0x18069A200")]
	private void ForceBackToMenu()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002EE5")]
	[Cpp2IlInjected.Address(RVA = "0x69A2F0", Offset = "0x6992F0", VA = "0x18069A2F0")]
	public void DisplayDisconnectModal(string reason)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002EE6")]
	[Cpp2IlInjected.Address(RVA = "0x69A630", Offset = "0x699630", VA = "0x18069A630")]
	private void CreateDisconnectModal(string reason)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002EE7")]
	[Cpp2IlInjected.Address(RVA = "0x69A9C0", Offset = "0x6999C0", VA = "0x18069A9C0")]
	private void CleanGameUI()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002EE8")]
	[Cpp2IlInjected.Address(RVA = "0x69AA70", Offset = "0x699A70", VA = "0x18069AA70")]
	public void CheckMenuForce()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002EE9")]
	[Cpp2IlInjected.Address(RVA = "0x69AF30", Offset = "0x699F30", VA = "0x18069AF30")]
	public void CreateYesNoModal(string title, string body, string yes, string no, Action yesAct, Action noAct, bool overrideLoad)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002EEA")]
	[Cpp2IlInjected.Address(RVA = "0x69B230", Offset = "0x69A230", VA = "0x18069B230")]
	private void ShowModalPreStep(Transform modalParent, bool showBlur)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002EEB")]
	[Cpp2IlInjected.Address(RVA = "0x69BC90", Offset = "0x69AC90", VA = "0x18069BC90")]
	public void CreateNewModal(bool overrideLoading, params ModalSpawnParameters[] parameters)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002EEC")]
	[Cpp2IlInjected.Address(RVA = "0x4E5150", Offset = "0x4E4150", VA = "0x1804E5150")]
	public void ForceModalCanvasReturn(Canvas[] newPreviousCanvases)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002EED")]
	[Cpp2IlInjected.Address(RVA = "0x69C590", Offset = "0x69B590", VA = "0x18069C590")]
	public void ForceClearModal(ModalType type)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002EEE")]
	[Cpp2IlInjected.Address(RVA = "0x69C6C0", Offset = "0x69B6C0", VA = "0x18069C6C0")]
	public void AlertModalEnded(ModalHandler endedModal)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002EEF")]
	[Cpp2IlInjected.Address(RVA = "0x69CBF0", Offset = "0x69BBF0", VA = "0x18069CBF0")]
	private void StopReselectHack()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002EF0")]
	[Cpp2IlInjected.Address(RVA = "0x69CC30", Offset = "0x69BC30", VA = "0x18069CC30")]
	[IteratorStateMachine(typeof(_003CReselectHack_003Ed__53))]
	private IEnumerator ReselectHack()
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x6002EF1")]
	[Cpp2IlInjected.Address(RVA = "0x69CC80", Offset = "0x69BC80", VA = "0x18069CC80")]
	public void FlushModals()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002EF2")]
	[Cpp2IlInjected.Address(RVA = "0x69CF20", Offset = "0x69BF20", VA = "0x18069CF20")]
	public bool AnyModalActive()
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x6002EF3")]
	[Cpp2IlInjected.Address(RVA = "0xBDB320", Offset = "0xBDA320", VA = "0x180BDB320")]
	public T GetCurrentModalOfType<T>() where T : class
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x6002EF4")]
	[Cpp2IlInjected.Address(RVA = "0x683610", Offset = "0x682610", VA = "0x180683610")]
	public void OverridePreviousSelected(Selectable newSelectable)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002EF7")]
	[Cpp2IlInjected.Address(RVA = "0x69CF80", Offset = "0x69BF80", VA = "0x18069CF80")]
	public void ShowVROrientationModal()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002EF8")]
	[Cpp2IlInjected.Address(RVA = "0x69D210", Offset = "0x69C210", VA = "0x18069D210")]
	public void PlayTriggeredAudio(NetServerMessage message)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002EF9")]
	[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40")]
	public static void UILog(string message)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002EFA")]
	[Cpp2IlInjected.Address(RVA = "0x69D340", Offset = "0x69C340", VA = "0x18069D340")]
	public UIDirector()
	{
	}
}

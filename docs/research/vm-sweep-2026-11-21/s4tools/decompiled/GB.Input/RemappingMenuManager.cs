using System;
using System.Collections.Generic;
using System.Runtime.CompilerServices;
using System.Runtime.InteropServices;
using Cpp2IlInjected;
using GB.Platform.Utils;
using UnityEngine;
using UnityEngine.Events;
using UnityEngine.InputSystem;
using UnityEngine.InputSystem.Users;

namespace GB.Input;

[Cpp2IlInjected.Token(Token = "0x20005F0")]
public class RemappingMenuManager : MonoBehaviour
{
	[Serializable]
	[Cpp2IlInjected.Token(Token = "0x20005F1")]
	public struct ActionToStringEntry
	{
		[Cpp2IlInjected.FieldOffset(Offset = "0x0")]
		[Cpp2IlInjected.Token(Token = "0x4001ECE")]
		public string ActionPath;

		[Cpp2IlInjected.FieldOffset(Offset = "0x8")]
		[Cpp2IlInjected.Token(Token = "0x4001ECF")]
		public string StringKey;

		[Cpp2IlInjected.FieldOffset(Offset = "0x10")]
		[Cpp2IlInjected.Token(Token = "0x4001ED0")]
		public List<string> CompositeParts;

		[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
		[Cpp2IlInjected.Token(Token = "0x4001ED1")]
		public PlatformBools shouldSkip;

		[Cpp2IlInjected.FieldOffset(Offset = "0x30")]
		[Cpp2IlInjected.Token(Token = "0x4001ED2")]
		public List<string> AllowedMatchingInputActionPaths;

		[Cpp2IlInjected.FieldOffset(Offset = "0x38")]
		[Cpp2IlInjected.Token(Token = "0x4001ED3")]
		public List<string> DisallowedInputs;
	}

	[Cpp2IlInjected.Token(Token = "0x20005F2")]
	public delegate void OnRebindComplete();

	[Cpp2IlInjected.Token(Token = "0x20005F3")]
	public delegate void OnRebindCancelled();

	[Cpp2IlInjected.Token(Token = "0x20005F4")]
	public class ModalManager
	{
		[Cpp2IlInjected.FieldOffset(Offset = "0x10")]
		[Cpp2IlInjected.Token(Token = "0x4001ED4")]
		private Action<bool> onOpen;

		[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
		[Cpp2IlInjected.Token(Token = "0x4001ED5")]
		private Action onClose;

		[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
		[Cpp2IlInjected.Token(Token = "0x4001ED6")]
		private Dictionary<int, GameObject> modalPrefabs;

		[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
		[Cpp2IlInjected.Token(Token = "0x4001ED7")]
		private Transform parentTransform;

		[Cpp2IlInjected.FieldOffset(Offset = "0x38")]
		[Cpp2IlInjected.Token(Token = "0x4001ED9")]
		private ModalWindow currentModal;

		[Cpp2IlInjected.FieldOffset(Offset = "0x40")]
		[Cpp2IlInjected.Token(Token = "0x4001EDA")]
		private CanvasGroup backgroundFader;

		[Cpp2IlInjected.Token(Token = "0x17000381")]
		public bool isOpen
		{
			[Cpp2IlInjected.Token(Token = "0x60023DB")]
			[Cpp2IlInjected.Address(RVA = "0x4B6A70", Offset = "0x4B5A70", VA = "0x1804B6A70")]
			[CompilerGenerated]
			get
			{
				return default(bool);
			}
			[Cpp2IlInjected.Token(Token = "0x60023DC")]
			[Cpp2IlInjected.Address(RVA = "0x4B6A80", Offset = "0x4B5A80", VA = "0x1804B6A80")]
			[CompilerGenerated]
			private set
			{
			}
		}

		[Cpp2IlInjected.Token(Token = "0x60023DD")]
		[Cpp2IlInjected.Address(RVA = "0x5CC130", Offset = "0x5CB130", VA = "0x1805CC130")]
		public ModalManager(Transform parentTransform, CanvasGroup backgroundFaderGroup, KeyValuePair<int, GameObject>[] modalPrefabs, Action<bool> onOpen, Action onClose)
		{
		}

		[Cpp2IlInjected.Token(Token = "0x60023DE")]
		[Cpp2IlInjected.Address(RVA = "0x5CC350", Offset = "0x5CB350", VA = "0x1805CC350")]
		public void AddPrefab(ModalType type, GameObject prefab)
		{
		}

		[Cpp2IlInjected.Token(Token = "0x60023DF")]
		[Cpp2IlInjected.Address(RVA = "0x5CC3D0", Offset = "0x5CB3D0", VA = "0x1805CC3D0")]
		public void OpenModal(ModalType type, string message, Action<UserResponse> userResponseCallback, [Optional] Transform parent, [Optional] CanvasGroup hider)
		{
		}

		[Cpp2IlInjected.Token(Token = "0x60023E0")]
		[Cpp2IlInjected.Address(RVA = "0x5CCC40", Offset = "0x5CBC40", VA = "0x1805CCC40")]
		public void CloseModal()
		{
		}

		[Cpp2IlInjected.Token(Token = "0x60023E1")]
		[Cpp2IlInjected.Address(RVA = "0x5CCEC0", Offset = "0x5CBEC0", VA = "0x1805CCEC0")]
		public void UserCancelPressed()
		{
		}

		[Cpp2IlInjected.Token(Token = "0x60023E2")]
		[Cpp2IlInjected.Address(RVA = "0x5CCFE0", Offset = "0x5CBFE0", VA = "0x1805CCFE0")]
		public void Reset()
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x20005F5")]
	public enum ModalType
	{
		[Cpp2IlInjected.Token(Token = "0x4001EDC")]
		NoButtons,
		[Cpp2IlInjected.Token(Token = "0x4001EDD")]
		Okay,
		[Cpp2IlInjected.Token(Token = "0x4001EDE")]
		ConfirmCancel
	}

	[Cpp2IlInjected.Token(Token = "0x20005F6")]
	public enum ControllerSetType
	{
		[Cpp2IlInjected.Token(Token = "0x4001EE0")]
		None,
		[Cpp2IlInjected.Token(Token = "0x4001EE1")]
		Joystick,
		[Cpp2IlInjected.Token(Token = "0x4001EE2")]
		Keyboard,
		[Cpp2IlInjected.Token(Token = "0x4001EE3")]
		KeyboardAndMouse
	}

	[Cpp2IlInjected.Token(Token = "0x4001EB1")]
	private const string remappingActionCategory = "Default";

	[Cpp2IlInjected.Token(Token = "0x4001EB2")]
	private const string remappingMapCategory = "Default";

	[Cpp2IlInjected.Token(Token = "0x4001EB3")]
	private const string remappingJoystickMapLayout = "Default";

	[Cpp2IlInjected.Token(Token = "0x4001EB4")]
	private const string remappingKeyboardMapLayout = "Default";

	[Cpp2IlInjected.Token(Token = "0x4001EB5")]
	private const string remappingMouseMapLayout = "Default";

	[Cpp2IlInjected.Token(Token = "0x4001EB6")]
	private const int userPauseMenuActionId = 16;

	[Cpp2IlInjected.Token(Token = "0x4001EB7")]
	private const int userConfirmActionId = 3;

	[Cpp2IlInjected.Token(Token = "0x4001EB8")]
	private const int userCancelActionId = 4;

	[Cpp2IlInjected.Token(Token = "0x4001EB9")]
	private const float inputDelayTime = 0.1f;

	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x4001EBA")]
	public List<ActionToStringEntry> ActionToStringList;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x4001EBB")]
	private InputActionRebindingExtensions.RebindingOperation m_RebindOperation;

	[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
	[Cpp2IlInjected.Token(Token = "0x4001EBC")]
	private List<InputBinding> m_CachedActionBindings;

	[Cpp2IlInjected.FieldOffset(Offset = "0x30")]
	[Cpp2IlInjected.Token(Token = "0x4001EBD")]
	public float pollingDelayTime;

	[Cpp2IlInjected.FieldOffset(Offset = "0x38")]
	[Cpp2IlInjected.Token(Token = "0x4001EBE")]
	[SerializeField]
	public CanvasGroup _uiGroup;

	[Cpp2IlInjected.FieldOffset(Offset = "0x40")]
	[Cpp2IlInjected.Token(Token = "0x4001EBF")]
	[SerializeField]
	private Transform _modalParent;

	[Cpp2IlInjected.FieldOffset(Offset = "0x48")]
	[Cpp2IlInjected.Token(Token = "0x4001EC0")]
	private ModalManager modalManager;

	[Cpp2IlInjected.FieldOffset(Offset = "0x50")]
	[Cpp2IlInjected.Token(Token = "0x4001EC1")]
	private bool m_JustEnteredMenu;

	[Cpp2IlInjected.FieldOffset(Offset = "0x58")]
	[Cpp2IlInjected.Token(Token = "0x4001EC2")]
	public GameObject defaultUIElement;

	[Cpp2IlInjected.FieldOffset(Offset = "0x60")]
	[Cpp2IlInjected.Token(Token = "0x4001EC3")]
	public GameObject modalWindow_NoButtons_Prefab;

	[Cpp2IlInjected.FieldOffset(Offset = "0x68")]
	[Cpp2IlInjected.Token(Token = "0x4001EC4")]
	public GameObject modalWindow_Okay_Prefab;

	[Cpp2IlInjected.FieldOffset(Offset = "0x70")]
	[Cpp2IlInjected.Token(Token = "0x4001EC5")]
	public GameObject modalWindow_ConfirmCancel_Prefab;

	[Cpp2IlInjected.FieldOffset(Offset = "0x78")]
	[Cpp2IlInjected.Token(Token = "0x4001EC6")]
	[SerializeField]
	private CanvasGroup _hideOnModle;

	[Cpp2IlInjected.FieldOffset(Offset = "0x80")]
	[Cpp2IlInjected.Token(Token = "0x4001EC7")]
	[SerializeField]
	private UnityEvent OnCancelEvent;

	[Cpp2IlInjected.FieldOffset(Offset = "0x88")]
	[Cpp2IlInjected.Token(Token = "0x4001EC8")]
	private bool initialized;

	[Cpp2IlInjected.FieldOffset(Offset = "0x89")]
	[Cpp2IlInjected.Token(Token = "0x4001EC9")]
	private bool isMenuEnabled;

	[Cpp2IlInjected.FieldOffset(Offset = "0x90")]
	[Cpp2IlInjected.Token(Token = "0x4001ECA")]
	private GameObject lastSelection;

	[Cpp2IlInjected.FieldOffset(Offset = "0x98")]
	[Cpp2IlInjected.Token(Token = "0x4001ECB")]
	private Action onCompleteAction;

	[Cpp2IlInjected.FieldOffset(Offset = "0xA0")]
	[Cpp2IlInjected.Token(Token = "0x4001ECC")]
	private int m_CurrentEntry;

	[Cpp2IlInjected.FieldOffset(Offset = "0xA4")]
	[Cpp2IlInjected.Token(Token = "0x4001ECD")]
	private int m_CurrentPlayerID;

	[Cpp2IlInjected.Token(Token = "0x17000380")]
	public ModalManager Modal
	{
		[Cpp2IlInjected.Token(Token = "0x60023BA")]
		[Cpp2IlInjected.Address(RVA = "0x4B0040", Offset = "0x4AF040", VA = "0x1804B0040")]
		get
		{
			return null;
		}
	}

	[Cpp2IlInjected.Token(Token = "0x60023BB")]
	[Cpp2IlInjected.Address(RVA = "0x5C83D0", Offset = "0x5C73D0", VA = "0x1805C83D0")]
	private void Start()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60023BC")]
	[Cpp2IlInjected.Address(RVA = "0x5C8C00", Offset = "0x5C7C00", VA = "0x1805C8C00")]
	private void Update()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60023BD")]
	[Cpp2IlInjected.Address(RVA = "0x5C8D40", Offset = "0x5C7D40", VA = "0x1805C8D40")]
	private void OnControllerDisconnected([In] InputDevice device, int userIndex)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60023BE")]
	[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40")]
	private void OnControllerConnected([In] InputDevice device, int userIndex)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60023BF")]
	[Cpp2IlInjected.Address(RVA = "0x5C8DB0", Offset = "0x5C7DB0", VA = "0x1805C8DB0")]
	public void BeginInteractiveRebind(int playerID, InputUser user, InputAction action, ActionToStringEntry entry, int bindingIndex, int compositeIndex, bool allCompositeParts, OnRebindComplete completedDelegate, OnRebindCancelled cancelledDelegate)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60023C0")]
	[Cpp2IlInjected.Address(RVA = "0x5C8FA0", Offset = "0x5C7FA0", VA = "0x1805C8FA0")]
	public void PerformInteractiveRebind(int playerID, InputUser user, InputAction action, ActionToStringEntry entry, int bindingIndex, int compositeIndex, bool allCompositeParts, OnRebindComplete completedDelegate, OnRebindCancelled cancelledDelegate, string compositeIgnore = "")
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60023C1")]
	[Cpp2IlInjected.Address(RVA = "0x5C9770", Offset = "0x5C8770", VA = "0x1805C9770")]
	private void CorrectOtherAssignedBindings(int playerID, InputAction assignedAction, int bindingIndex, int compositeIndex)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60023C2")]
	[Cpp2IlInjected.Address(RVA = "0x5CA7A0", Offset = "0x5C97A0", VA = "0x1805CA7A0")]
	public void OpenModalWithMessage(string device, string action)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60023C3")]
	[Cpp2IlInjected.Address(RVA = "0x5CA9C0", Offset = "0x5C99C0", VA = "0x1805CA9C0")]
	public void CloseModal()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60023C4")]
	[Cpp2IlInjected.Address(RVA = "0x5CA9E0", Offset = "0x5C99E0", VA = "0x1805CA9E0")]
	public void ShowUI(bool hidebuttons)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60023C5")]
	[Cpp2IlInjected.Address(RVA = "0x5CACD0", Offset = "0x5C9CD0", VA = "0x1805CACD0")]
	public void HideUI()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60023C6")]
	[Cpp2IlInjected.Address(RVA = "0x5CAF80", Offset = "0x5C9F80", VA = "0x1805CAF80")]
	public void CloseMenu()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60023C7")]
	[Cpp2IlInjected.Address(RVA = "0x5CAFC0", Offset = "0x5C9FC0", VA = "0x1805CAFC0")]
	public void SetSelectedPlayer(int playerId)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60023C8")]
	[Cpp2IlInjected.Address(RVA = "0x5CAFD0", Offset = "0x5C9FD0", VA = "0x1805CAFD0")]
	public void SetSelectedPlayer(int playerId, [Optional] Action callback)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60023C9")]
	[Cpp2IlInjected.Address(RVA = "0x5CB0F0", Offset = "0x5CA0F0", VA = "0x1805CB0F0")]
	public void OnCancel()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60023CA")]
	[Cpp2IlInjected.Address(RVA = "0x5CB1E0", Offset = "0x5CA1E0", VA = "0x1805CB1E0")]
	private void OnRemappingFinished()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60023CB")]
	[Cpp2IlInjected.Address(RVA = "0x5CB340", Offset = "0x5CA340", VA = "0x1805CB340")]
	public void OnMenuEntered()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60023CC")]
	[Cpp2IlInjected.Address(RVA = "0x5CB470", Offset = "0x5CA470", VA = "0x1805CB470")]
	public void SetMenuState(bool state)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60023CD")]
	[Cpp2IlInjected.Address(RVA = "0x5CB4B0", Offset = "0x5CA4B0", VA = "0x1805CB4B0")]
	private void SetUISelectionOnMenuStateChange(bool state)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60023CE")]
	[Cpp2IlInjected.Address(RVA = "0x5CB700", Offset = "0x5CA700", VA = "0x1805CB700")]
	private void BeginInputAssignment(int playerID)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60023CF")]
	[Cpp2IlInjected.Address(RVA = "0x5CB7B0", Offset = "0x5CA7B0", VA = "0x1805CB7B0")]
	private void RebindEntry([In] ActionToStringEntry entry, int playerID)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60023D0")]
	[Cpp2IlInjected.Address(RVA = "0x5CBD60", Offset = "0x5CAD60", VA = "0x1805CBD60")]
	public void OnRebindCompleteCallback()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60023D1")]
	[Cpp2IlInjected.Address(RVA = "0x5CBF40", Offset = "0x5CAF40", VA = "0x1805CBF40")]
	public void OnRebindCancelledCallback()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60023D2")]
	[Cpp2IlInjected.Address(RVA = "0x5CBFE0", Offset = "0x5CAFE0", VA = "0x1805CBFE0")]
	public RemappingMenuManager()
	{
	}
}

using System;
using System.Collections;
using System.Collections.Generic;
using System.Diagnostics;
using System.Runtime.CompilerServices;
using Cpp2IlInjected;
using GB.Core;
using GB.Setup;
using UnityEngine;
using UnityEngine.AddressableAssets;
using UnityEngine.InputSystem;
using UnityEngine.Localization;
using UnityEngine.ResourceManagement.AsyncOperations;

namespace GB.Menu;

[Cpp2IlInjected.Token(Token = "0x20005AD")]
public class PersistantButtonController : MonoBehaviour, IAsyncResourceLoader
{
	[Cpp2IlInjected.Token(Token = "0x20005AE")]
	public enum ButtonHorizontalAlignment
	{
		[Cpp2IlInjected.Token(Token = "0x4001D8A")]
		Right,
		[Cpp2IlInjected.Token(Token = "0x4001D8B")]
		Left
	}

	[Cpp2IlInjected.Token(Token = "0x20005AF")]
	private struct ControllerGUIDContainer
	{
		[Cpp2IlInjected.FieldOffset(Offset = "0x0")]
		[Cpp2IlInjected.Token(Token = "0x4001D8C")]
		public ControllerType action;

		[Cpp2IlInjected.FieldOffset(Offset = "0x8")]
		[Cpp2IlInjected.Token(Token = "0x4001D8D")]
		public string[] guids;

		[Cpp2IlInjected.Token(Token = "0x60021FD")]
		[Cpp2IlInjected.Address(RVA = "0x596EA0", Offset = "0x595EA0", VA = "0x180596EA0")]
		public ControllerGUIDContainer(ControllerType type, string[] guidList)
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x20005B0")]
	public enum ControllerType
	{
		[Cpp2IlInjected.Token(Token = "0x4001D8F")]
		None,
		[Cpp2IlInjected.Token(Token = "0x4001D90")]
		Xbox,
		[Cpp2IlInjected.Token(Token = "0x4001D91")]
		PS4,
		[Cpp2IlInjected.Token(Token = "0x4001D92")]
		KBM,
		[Cpp2IlInjected.Token(Token = "0x4001D93")]
		Switch,
		[Cpp2IlInjected.Token(Token = "0x4001D94")]
		Switch_Horizontal
	}

	[Cpp2IlInjected.Token(Token = "0x20005B1")]
	private struct ElementContainer
	{
		[Cpp2IlInjected.FieldOffset(Offset = "0x0")]
		[Cpp2IlInjected.Token(Token = "0x4001D95")]
		public InputMapActions action;

		[Cpp2IlInjected.FieldOffset(Offset = "0x8")]
		[Cpp2IlInjected.Token(Token = "0x4001D96")]
		public PersistantButtonElement element;

		[Cpp2IlInjected.Token(Token = "0x60021FE")]
		[Cpp2IlInjected.Address(RVA = "0x596EA0", Offset = "0x595EA0", VA = "0x180596EA0")]
		public ElementContainer(InputMapActions ac, PersistantButtonElement elem)
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x20005B2")]
	[CompilerGenerated]
	private sealed class _003CLoadConfigs_003Ed__32 : IEnumerator<object>, IEnumerator, IDisposable
	{
		[Cpp2IlInjected.FieldOffset(Offset = "0x10")]
		[Cpp2IlInjected.Token(Token = "0x4001D97")]
		private int _003C_003E1__state;

		[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
		[Cpp2IlInjected.Token(Token = "0x4001D98")]
		private object _003C_003E2__current;

		[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
		[Cpp2IlInjected.Token(Token = "0x4001D99")]
		public PersistantButtonController _003C_003E4__this;

		[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
		[Cpp2IlInjected.Token(Token = "0x4001D9A")]
		private LoadResourceTask<MenuInputConfig> _003CmenuInputConfigAsyncLoadRequest_003E5__2;

		[Cpp2IlInjected.FieldOffset(Offset = "0x30")]
		[Cpp2IlInjected.Token(Token = "0x4001D9B")]
		private LoadResourceTask<GameObject> _003CprefabRightAsyncLoadRequest_003E5__3;

		[Cpp2IlInjected.FieldOffset(Offset = "0x38")]
		[Cpp2IlInjected.Token(Token = "0x4001D9C")]
		private LoadResourceTask<GameObject> _003CprefabLeftAsyncLoadRequest_003E5__4;

		[Cpp2IlInjected.Token(Token = "0x17000320")]
		object IEnumerator<object>.Current
		{
			[Cpp2IlInjected.Token(Token = "0x6002202")]
			[Cpp2IlInjected.Address(RVA = "0x386A00", Offset = "0x385A00", VA = "0x180386A00", Slot = "4")]
			[DebuggerHidden]
			get
			{
				return null;
			}
		}

		[Cpp2IlInjected.Token(Token = "0x17000321")]
		object IEnumerator.Current
		{
			[Cpp2IlInjected.Token(Token = "0x6002204")]
			[Cpp2IlInjected.Address(RVA = "0x386A00", Offset = "0x385A00", VA = "0x180386A00", Slot = "7")]
			[DebuggerHidden]
			get
			{
				return null;
			}
		}

		[Cpp2IlInjected.Token(Token = "0x60021FF")]
		[Cpp2IlInjected.Address(RVA = "0x3862D0", Offset = "0x3852D0", VA = "0x1803862D0")]
		[DebuggerHidden]
		public _003CLoadConfigs_003Ed__32(int _003C_003E1__state)
		{
		}

		[Cpp2IlInjected.Token(Token = "0x6002200")]
		[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40", Slot = "5")]
		[DebuggerHidden]
		void IDisposable.Dispose()
		{
		}

		[Cpp2IlInjected.Token(Token = "0x6002201")]
		[Cpp2IlInjected.Address(RVA = "0x5AA070", Offset = "0x5A9070", VA = "0x1805AA070", Slot = "6")]
		private bool MoveNext()
		{
			return default(bool);
		}

		[Cpp2IlInjected.Token(Token = "0x6002203")]
		[Cpp2IlInjected.Address(RVA = "0x5AAB40", Offset = "0x5A9B40", VA = "0x1805AAB40", Slot = "8")]
		[DebuggerHidden]
		void IEnumerator.Reset()
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x20005B3")]
	[CompilerGenerated]
	private sealed class _003CGenerateEC_003Ed__55 : IEnumerator<object>, IEnumerator, IDisposable
	{
		[Cpp2IlInjected.FieldOffset(Offset = "0x10")]
		[Cpp2IlInjected.Token(Token = "0x4001D9D")]
		private int _003C_003E1__state;

		[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
		[Cpp2IlInjected.Token(Token = "0x4001D9E")]
		private object _003C_003E2__current;

		[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
		[Cpp2IlInjected.Token(Token = "0x4001D9F")]
		public ButtonHorizontalAlignment buttonHorizontalAlignment;

		[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
		[Cpp2IlInjected.Token(Token = "0x4001DA0")]
		public PersistantButtonController _003C_003E4__this;

		[Cpp2IlInjected.FieldOffset(Offset = "0x30")]
		[Cpp2IlInjected.Token(Token = "0x4001DA1")]
		public Transform parent;

		[Cpp2IlInjected.FieldOffset(Offset = "0x38")]
		[Cpp2IlInjected.Token(Token = "0x4001DA2")]
		public InputMapActions action;

		[Cpp2IlInjected.FieldOffset(Offset = "0x40")]
		[Cpp2IlInjected.Token(Token = "0x4001DA3")]
		private AsyncOperationHandle<GameObject> _003CcreateTask_003E5__2;

		[Cpp2IlInjected.Token(Token = "0x17000322")]
		object IEnumerator<object>.Current
		{
			[Cpp2IlInjected.Token(Token = "0x6002208")]
			[Cpp2IlInjected.Address(RVA = "0x386A00", Offset = "0x385A00", VA = "0x180386A00", Slot = "4")]
			[DebuggerHidden]
			get
			{
				return null;
			}
		}

		[Cpp2IlInjected.Token(Token = "0x17000323")]
		object IEnumerator.Current
		{
			[Cpp2IlInjected.Token(Token = "0x600220A")]
			[Cpp2IlInjected.Address(RVA = "0x386A00", Offset = "0x385A00", VA = "0x180386A00", Slot = "7")]
			[DebuggerHidden]
			get
			{
				return null;
			}
		}

		[Cpp2IlInjected.Token(Token = "0x6002205")]
		[Cpp2IlInjected.Address(RVA = "0x3862D0", Offset = "0x3852D0", VA = "0x1803862D0")]
		[DebuggerHidden]
		public _003CGenerateEC_003Ed__55(int _003C_003E1__state)
		{
		}

		[Cpp2IlInjected.Token(Token = "0x6002206")]
		[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40", Slot = "5")]
		[DebuggerHidden]
		void IDisposable.Dispose()
		{
		}

		[Cpp2IlInjected.Token(Token = "0x6002207")]
		[Cpp2IlInjected.Address(RVA = "0x5AAB90", Offset = "0x5A9B90", VA = "0x1805AAB90", Slot = "6")]
		private bool MoveNext()
		{
			return default(bool);
		}

		[Cpp2IlInjected.Token(Token = "0x6002209")]
		[Cpp2IlInjected.Address(RVA = "0x5AAE40", Offset = "0x5A9E40", VA = "0x1805AAE40", Slot = "8")]
		[DebuggerHidden]
		void IEnumerator.Reset()
		{
		}
	}

	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x4001D78")]
	[SerializeField]
	private AssetReference rightAlignedPrefabPath;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x4001D79")]
	[SerializeField]
	private AssetReference leftAlignedPrefabPath;

	[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
	[Cpp2IlInjected.Token(Token = "0x4001D7A")]
	[SerializeField]
	private AssetReference uiConfigPath;

	[Cpp2IlInjected.Token(Token = "0x4001D7B")]
	private const float k_SwitchButtonVerticalSpacing = 40f;

	[Cpp2IlInjected.FieldOffset(Offset = "0x30")]
	[Cpp2IlInjected.Token(Token = "0x4001D7C")]
	[SerializeField]
	private Canvas _uiCanvas;

	[Cpp2IlInjected.FieldOffset(Offset = "0x38")]
	[Cpp2IlInjected.Token(Token = "0x4001D7D")]
	private InputDevice m_LastDetectedDevice;

	[Cpp2IlInjected.FieldOffset(Offset = "0x40")]
	[Cpp2IlInjected.Token(Token = "0x4001D7E")]
	private ControllerType _controllerType;

	[Cpp2IlInjected.FieldOffset(Offset = "0x48")]
	[Cpp2IlInjected.Token(Token = "0x4001D7F")]
	public GameObject standardButtonParent;

	[Cpp2IlInjected.FieldOffset(Offset = "0x50")]
	[Cpp2IlInjected.Token(Token = "0x4001D80")]
	public GameObject customButtonParent;

	[Cpp2IlInjected.FieldOffset(Offset = "0x58")]
	[Cpp2IlInjected.Token(Token = "0x4001D81")]
	public GameObject systemButtonParent;

	[Cpp2IlInjected.FieldOffset(Offset = "0x60")]
	[Cpp2IlInjected.Token(Token = "0x4001D82")]
	public GameObject customButtonParentLeft;

	[Cpp2IlInjected.FieldOffset(Offset = "0x68")]
	[Cpp2IlInjected.Token(Token = "0x4001D83")]
	private List<ElementContainer> buttons;

	[Cpp2IlInjected.FieldOffset(Offset = "0x70")]
	[Cpp2IlInjected.Token(Token = "0x4001D84")]
	private MenuInputConfig tracker;

	[Cpp2IlInjected.FieldOffset(Offset = "0x78")]
	[Cpp2IlInjected.Token(Token = "0x4001D85")]
	private ControllerGUIDContainer[] overridingcontroller;

	[Cpp2IlInjected.FieldOffset(Offset = "0x80")]
	[Cpp2IlInjected.Token(Token = "0x4001D86")]
	private bool _showingSystemButtons;

	[Cpp2IlInjected.FieldOffset(Offset = "0x88")]
	[Cpp2IlInjected.Token(Token = "0x4001D87")]
	private Coroutine _loadRoutine;

	[Cpp2IlInjected.FieldOffset(Offset = "0x90")]
	[Cpp2IlInjected.Token(Token = "0x4001D88")]
	private bool _hasErrors;

	[Cpp2IlInjected.Token(Token = "0x1700031E")]
	public ControllerType ShownController
	{
		[Cpp2IlInjected.Token(Token = "0x60021DB")]
		[Cpp2IlInjected.Address(RVA = "0x4BC950", Offset = "0x4BB950", VA = "0x1804BC950")]
		get
		{
			return default(ControllerType);
		}
		[Cpp2IlInjected.Token(Token = "0x60021DC")]
		[Cpp2IlInjected.Address(RVA = "0x5A81D0", Offset = "0x5A71D0", VA = "0x1805A81D0")]
		set
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x1700031F")]
	public bool ShowSystemButtons
	{
		[Cpp2IlInjected.Token(Token = "0x60021DD")]
		[Cpp2IlInjected.Address(RVA = "0x41D630", Offset = "0x41C630", VA = "0x18041D630")]
		get
		{
			return default(bool);
		}
		[Cpp2IlInjected.Token(Token = "0x60021DE")]
		[Cpp2IlInjected.Address(RVA = "0x5A82A0", Offset = "0x5A72A0", VA = "0x1805A82A0")]
		set
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x60021DF")]
	[Cpp2IlInjected.Address(RVA = "0x5A8450", Offset = "0x5A7450", VA = "0x1805A8450")]
	private void Awake()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60021E0")]
	[Cpp2IlInjected.Address(RVA = "0x5A84A0", Offset = "0x5A74A0", VA = "0x1805A84A0", Slot = "4")]
	public void BeginAsyncLoading()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60021E1")]
	[Cpp2IlInjected.Address(RVA = "0x5A8510", Offset = "0x5A7510", VA = "0x1805A8510", Slot = "5")]
	public IList<object> GetAssetKeys()
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x60021E2")]
	[Cpp2IlInjected.Address(RVA = "0x5A85B0", Offset = "0x5A75B0", VA = "0x1805A85B0", Slot = "6")]
	public bool HasFinishedAsyncLoading()
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x60021E3")]
	[Cpp2IlInjected.Address(RVA = "0x5A85C0", Offset = "0x5A75C0", VA = "0x1805A85C0", Slot = "7")]
	public bool HasErrors()
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x60021E4")]
	[Cpp2IlInjected.Address(RVA = "0x5A85E0", Offset = "0x5A75E0", VA = "0x1805A85E0")]
	[IteratorStateMachine(typeof(_003CLoadConfigs_003Ed__32))]
	private IEnumerator LoadConfigs()
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x60021E5")]
	[Cpp2IlInjected.Address(RVA = "0x5A8630", Offset = "0x5A7630", VA = "0x1805A8630")]
	private void Start()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60021E6")]
	[Cpp2IlInjected.Address(RVA = "0x5A8640", Offset = "0x5A7640", VA = "0x1805A8640")]
	private void OnDestroy()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60021E7")]
	[Cpp2IlInjected.Address(RVA = "0x5A8790", Offset = "0x5A7790", VA = "0x1805A8790")]
	private void Update()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60021E8")]
	[Cpp2IlInjected.Address(RVA = "0x5A8900", Offset = "0x5A7900", VA = "0x1805A8900")]
	private void OnLanguageChanged(Locale locale)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60021E9")]
	[Cpp2IlInjected.Address(RVA = "0x5A8AC0", Offset = "0x5A7AC0", VA = "0x1805A8AC0")]
	public void UpdateButtonText(InputMapActions action, string text, bool upperCase = true, bool shouldLocalise = true)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60021EA")]
	[Cpp2IlInjected.Address(RVA = "0x5A8BE0", Offset = "0x5A7BE0", VA = "0x1805A8BE0")]
	public Action GetCallbackForAction(InputMapActions action)
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x60021EB")]
	[Cpp2IlInjected.Address(RVA = "0x5A8CD0", Offset = "0x5A7CD0", VA = "0x1805A8CD0")]
	public void SetButtonCallback(InputMapActions action)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60021EC")]
	[Cpp2IlInjected.Address(RVA = "0x5A8DE0", Offset = "0x5A7DE0", VA = "0x1805A8DE0")]
	public void SetButtonCallback(InputMapActions action, Action callback)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60021ED")]
	[Cpp2IlInjected.Address(RVA = "0x5A8EC0", Offset = "0x5A7EC0", VA = "0x1805A8EC0")]
	public void RemoveButtonCallback(InputMapActions action, Action callback)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60021EE")]
	[Cpp2IlInjected.Address(RVA = "0x5A8FB0", Offset = "0x5A7FB0", VA = "0x1805A8FB0")]
	public void RemoveButtonCallbacks(InputMapActions action)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60021EF")]
	[Cpp2IlInjected.Address(RVA = "0x5A8790", Offset = "0x5A7790", VA = "0x1805A8790")]
	private void CheckActiveController()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60021F0")]
	[Cpp2IlInjected.Address(RVA = "0x5A9090", Offset = "0x5A8090", VA = "0x1805A9090")]
	private void UpdateControllerType()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60021F1")]
	[Cpp2IlInjected.Address(RVA = "0x5A9150", Offset = "0x5A8150", VA = "0x1805A9150")]
	public InputMapActions[] CurrentlyShownInputs()
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x60021F2")]
	[Cpp2IlInjected.Address(RVA = "0x5A9440", Offset = "0x5A8440", VA = "0x1805A9440")]
	public void ShowButton(InputMapActions action)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60021F3")]
	[Cpp2IlInjected.Address(RVA = "0x5A9530", Offset = "0x5A8530", VA = "0x1805A9530")]
	public void HideButton(InputMapActions action)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60021F4")]
	[Cpp2IlInjected.Address(RVA = "0x5A9640", Offset = "0x5A8640", VA = "0x1805A9640")]
	public void UnuseButton(InputMapActions action)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60021F5")]
	[Cpp2IlInjected.Address(RVA = "0x5A9720", Offset = "0x5A8720", VA = "0x1805A9720")]
	public void ShowAllButtons()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60021F6")]
	[Cpp2IlInjected.Address(RVA = "0x5A97F0", Offset = "0x5A87F0", VA = "0x1805A97F0")]
	public void HideAllButtons(bool clearActives = true)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60021F7")]
	[Cpp2IlInjected.Address(RVA = "0x5A9930", Offset = "0x5A8930", VA = "0x1805A9930")]
	public void RefreshHiddenButtons()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60021F8")]
	[Cpp2IlInjected.Address(RVA = "0x5A99F0", Offset = "0x5A89F0", VA = "0x1805A99F0")]
	public void ShowMainButtons()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60021F9")]
	[Cpp2IlInjected.Address(RVA = "0x5A9AE0", Offset = "0x5A8AE0", VA = "0x1805A9AE0")]
	public void HideMainButtons()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60021FA")]
	[Cpp2IlInjected.Address(RVA = "0x5A9C10", Offset = "0x5A8C10", VA = "0x1805A9C10")]
	public void HideAllCustomButtons()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60021FB")]
	[Cpp2IlInjected.Address(RVA = "0x5A9D20", Offset = "0x5A8D20", VA = "0x1805A9D20")]
	[IteratorStateMachine(typeof(_003CGenerateEC_003Ed__55))]
	private IEnumerator GenerateEC(InputMapActions action, Transform parent, ButtonHorizontalAlignment buttonHorizontalAlignment = ButtonHorizontalAlignment.Right)
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x60021FC")]
	[Cpp2IlInjected.Address(RVA = "0x5A9DA0", Offset = "0x5A8DA0", VA = "0x1805A9DA0")]
	public PersistantButtonController()
	{
	}
}

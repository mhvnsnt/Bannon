using System;
using System.Runtime.CompilerServices;
using System.Runtime.InteropServices;
using Cpp2IlInjected;
using UnityEngine;
using UnityEngine.EventSystems;

namespace GB.UI;

[Cpp2IlInjected.Token(Token = "0x20006E4")]
public class GBUIInputHandler : PointerInputModule
{
	[Cpp2IlInjected.Token(Token = "0x40022E1")]
	public const int k_MouseKeyboardPlayerIndex = 0;

	[Cpp2IlInjected.Token(Token = "0x40022E6")]
	public static bool OverrideUIInput;

	[Cpp2IlInjected.FieldOffset(Offset = "0x60")]
	[Cpp2IlInjected.Token(Token = "0x40022E7")]
	private int[] _defaultInputs;

	[Cpp2IlInjected.FieldOffset(Offset = "0x68")]
	[Cpp2IlInjected.Token(Token = "0x40022E8")]
	[SerializeField]
	private int[] _allowInputPlayers;

	[Cpp2IlInjected.FieldOffset(Offset = "0x70")]
	[Cpp2IlInjected.Token(Token = "0x40022E9")]
	private int _lastActiveUIPlayer;

	[Cpp2IlInjected.FieldOffset(Offset = "0x74")]
	[Cpp2IlInjected.Token(Token = "0x40022EA")]
	private bool moveOncePerAxisPress;

	[Cpp2IlInjected.FieldOffset(Offset = "0x78")]
	[Cpp2IlInjected.Token(Token = "0x40022EB")]
	private float movementRepeatDelayX;

	[Cpp2IlInjected.FieldOffset(Offset = "0x7C")]
	[Cpp2IlInjected.Token(Token = "0x40022EC")]
	private float movementRepeatDelayY;

	[Cpp2IlInjected.FieldOffset(Offset = "0x80")]
	[Cpp2IlInjected.Token(Token = "0x40022ED")]
	private float thumbstickDeadzone;

	[Cpp2IlInjected.FieldOffset(Offset = "0x84")]
	[Cpp2IlInjected.Token(Token = "0x40022EE")]
	private float lastMovePropagateTimeX;

	[Cpp2IlInjected.FieldOffset(Offset = "0x88")]
	[Cpp2IlInjected.Token(Token = "0x40022EF")]
	private float lastMovePropagateTimeY;

	[Cpp2IlInjected.FieldOffset(Offset = "0x8C")]
	[Cpp2IlInjected.Token(Token = "0x40022F0")]
	public bool isMouseControlEnabled;

	[Cpp2IlInjected.FieldOffset(Offset = "0x90")]
	[Cpp2IlInjected.Token(Token = "0x40022F1")]
	private Vector2 previousMousePos;

	[Cpp2IlInjected.FieldOffset(Offset = "0x98")]
	[Cpp2IlInjected.Token(Token = "0x40022F2")]
	private Vector2 currentMousePos;

	[Cpp2IlInjected.FieldOffset(Offset = "0xA0")]
	[Cpp2IlInjected.Token(Token = "0x40022F3")]
	private bool _hasLostFocus;

	[Cpp2IlInjected.Token(Token = "0x1700043D")]
	public int[] AllowedInputPlayerID
	{
		[Cpp2IlInjected.Token(Token = "0x600294E")]
		[Cpp2IlInjected.Address(RVA = "0x517F00", Offset = "0x516F00", VA = "0x180517F00")]
		get
		{
			return null;
		}
		[Cpp2IlInjected.Token(Token = "0x600294F")]
		[Cpp2IlInjected.Address(RVA = "0x624200", Offset = "0x623200", VA = "0x180624200")]
		set
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x1700043E")]
	public int LastActiveUIPlayer
	{
		[Cpp2IlInjected.Token(Token = "0x6002950")]
		[Cpp2IlInjected.Address(RVA = "0x59C480", Offset = "0x59B480", VA = "0x18059C480")]
		get
		{
			return default(int);
		}
		[Cpp2IlInjected.Token(Token = "0x6002951")]
		[Cpp2IlInjected.Address(RVA = "0x624290", Offset = "0x623290", VA = "0x180624290")]
		set
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x14000079")]
	public static event Action<GBUIInputHandler, BaseEventData> OnCancel
	{
		[Cpp2IlInjected.Token(Token = "0x6002945")]
		[Cpp2IlInjected.Address(RVA = "0x6238A0", Offset = "0x6228A0", VA = "0x1806238A0")]
		[CompilerGenerated]
		add
		{
		}
		[Cpp2IlInjected.Token(Token = "0x6002946")]
		[Cpp2IlInjected.Address(RVA = "0x6239E0", Offset = "0x6229E0", VA = "0x1806239E0")]
		[CompilerGenerated]
		remove
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x1400007A")]
	public static event Action<GBUIInputHandler, BaseEventData> OnSubmit
	{
		[Cpp2IlInjected.Token(Token = "0x6002947")]
		[Cpp2IlInjected.Address(RVA = "0x623B20", Offset = "0x622B20", VA = "0x180623B20")]
		[CompilerGenerated]
		add
		{
		}
		[Cpp2IlInjected.Token(Token = "0x6002948")]
		[Cpp2IlInjected.Address(RVA = "0x623C60", Offset = "0x622C60", VA = "0x180623C60")]
		[CompilerGenerated]
		remove
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x1400007B")]
	public static event Action OnAllowedInputChanged
	{
		[Cpp2IlInjected.Token(Token = "0x6002949")]
		[Cpp2IlInjected.Address(RVA = "0x623DA0", Offset = "0x622DA0", VA = "0x180623DA0")]
		[CompilerGenerated]
		add
		{
		}
		[Cpp2IlInjected.Token(Token = "0x600294A")]
		[Cpp2IlInjected.Address(RVA = "0x623E50", Offset = "0x622E50", VA = "0x180623E50")]
		[CompilerGenerated]
		remove
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x1400007C")]
	public static event Action<int> OnLastInputChanged
	{
		[Cpp2IlInjected.Token(Token = "0x600294B")]
		[Cpp2IlInjected.Address(RVA = "0x623F00", Offset = "0x622F00", VA = "0x180623F00")]
		[CompilerGenerated]
		add
		{
		}
		[Cpp2IlInjected.Token(Token = "0x600294C")]
		[Cpp2IlInjected.Address(RVA = "0x624040", Offset = "0x623040", VA = "0x180624040")]
		[CompilerGenerated]
		remove
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x600294D")]
	[Cpp2IlInjected.Address(RVA = "0x624180", Offset = "0x623180", VA = "0x180624180")]
	[RuntimeInitializeOnLoadMethod(RuntimeInitializeLoadType.SubsystemRegistration)]
	private static void ResetStatics()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002952")]
	[Cpp2IlInjected.Address(RVA = "0x624300", Offset = "0x623300", VA = "0x180624300", Slot = "4")]
	protected override void Awake()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002953")]
	[Cpp2IlInjected.Address(RVA = "0x6243E0", Offset = "0x6233E0", VA = "0x1806243E0")]
	public static void ClearButtons()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002954")]
	[Cpp2IlInjected.Address(RVA = "0x3E26F0", Offset = "0x3E16F0", VA = "0x1803E26F0", Slot = "25")]
	public override bool IsModuleSupported()
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x6002955")]
	[Cpp2IlInjected.Address(RVA = "0x624430", Offset = "0x623430", VA = "0x180624430", Slot = "17")]
	public override void Process()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002956")]
	[Cpp2IlInjected.Address(RVA = "0x624800", Offset = "0x623800", VA = "0x180624800")]
	private void ProcessUnityMouse()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002957")]
	[Cpp2IlInjected.Address(RVA = "0x624F50", Offset = "0x623F50", VA = "0x180624F50")]
	private new PointerEventData GetMousePointerEventData()
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x6002958")]
	[Cpp2IlInjected.Address(RVA = "0x625220", Offset = "0x624220", VA = "0x180625220")]
	private void ProcessMousePress(bool wasPressedThisFrame, bool wasReleasedThisFrame, [In] PointerEventData pointerData)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002959")]
	[Cpp2IlInjected.Address(RVA = "0x625B90", Offset = "0x624B90", VA = "0x180625B90")]
	private Vector2 GetNonMouseMove()
	{
		return default(Vector2);
	}

	[Cpp2IlInjected.Token(Token = "0x600295A")]
	[Cpp2IlInjected.Address(RVA = "0x625EB0", Offset = "0x624EB0", VA = "0x180625EB0")]
	private float CheckMovePropagation(float value, float timer, float waitTime)
	{
		return default(float);
	}

	[Cpp2IlInjected.Token(Token = "0x600295B")]
	[Cpp2IlInjected.Address(RVA = "0x625FE0", Offset = "0x624FE0", VA = "0x180625FE0")]
	private bool ProcessNonMouseMoveEvent()
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x600295C")]
	[Cpp2IlInjected.Address(RVA = "0x626100", Offset = "0x625100", VA = "0x180626100")]
	private void ProcessNonMouseSubmitEvent()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600295D")]
	[Cpp2IlInjected.Address(RVA = "0x626330", Offset = "0x625330", VA = "0x180626330")]
	private void TriggerCancelEvent(BaseEventData data)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600295E")]
	[Cpp2IlInjected.Address(RVA = "0x626460", Offset = "0x625460", VA = "0x180626460")]
	private void TriggerSubmitEvent(BaseEventData data)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600295F")]
	[Cpp2IlInjected.Address(RVA = "0x626590", Offset = "0x625590", VA = "0x180626590")]
	public void ForceClick()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002960")]
	[Cpp2IlInjected.Address(RVA = "0x6266D0", Offset = "0x6256D0", VA = "0x1806266D0")]
	public void ForceCancel()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002961")]
	[Cpp2IlInjected.Address(RVA = "0x626700", Offset = "0x625700", VA = "0x180626700")]
	public void ForceDeselect()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002962")]
	[Cpp2IlInjected.Address(RVA = "0x626760", Offset = "0x625760", VA = "0x180626760")]
	public void ForceSelect(GameObject target)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002963")]
	[Cpp2IlInjected.Address(RVA = "0x6267C0", Offset = "0x6257C0", VA = "0x1806267C0", Slot = "23")]
	public override void ActivateModule()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002964")]
	[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40", Slot = "22")]
	public override void DeactivateModule()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002965")]
	[Cpp2IlInjected.Address(RVA = "0x626810", Offset = "0x625810", VA = "0x180626810", Slot = "24")]
	public override void UpdateModule()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002966")]
	[Cpp2IlInjected.Address(RVA = "0x626870", Offset = "0x625870", VA = "0x180626870")]
	protected bool UpdateSelectedObject()
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x6002967")]
	[Cpp2IlInjected.Address(RVA = "0x626A10", Offset = "0x625A10", VA = "0x180626A10")]
	private Vector2 GetMousePosition()
	{
		return default(Vector2);
	}

	[Cpp2IlInjected.Token(Token = "0x6002968")]
	[Cpp2IlInjected.Address(RVA = "0x626B20", Offset = "0x625B20", VA = "0x180626B20")]
	public void ResetActivePlayersToDefault()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002969")]
	[Cpp2IlInjected.Address(RVA = "0x626BA0", Offset = "0x625BA0", VA = "0x180626BA0")]
	public bool PlayerHasUIControl(int playerID)
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x600296A")]
	[Cpp2IlInjected.Address(RVA = "0x626BF0", Offset = "0x625BF0", VA = "0x180626BF0")]
	public GBUIInputHandler()
	{
	}
}

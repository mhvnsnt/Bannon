using System;
using CS.CorePlatform.Utils;
using Cpp2IlInjected;
using GB.Menu;
using TMPro;
using UnityEngine;
using UnityEngine.SceneManagement;

namespace GB.Platform.Utils;

[Cpp2IlInjected.Token(Token = "0x200055D")]
public class SystemMessenger : PlatformSystemMessenger
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x30")]
	[Cpp2IlInjected.Token(Token = "0x4001BDA")]
	[SerializeField]
	private Canvas _messageCanvas;

	[Cpp2IlInjected.FieldOffset(Offset = "0x38")]
	[Cpp2IlInjected.Token(Token = "0x4001BDB")]
	[SerializeField]
	private TextMeshProUGUI _messageBody;

	[Cpp2IlInjected.FieldOffset(Offset = "0x40")]
	[Cpp2IlInjected.Token(Token = "0x4001BDC")]
	[SerializeField]
	private InputMapActions _optionAButton;

	[Cpp2IlInjected.FieldOffset(Offset = "0x44")]
	[Cpp2IlInjected.Token(Token = "0x4001BDD")]
	[SerializeField]
	private InputMapActions _optionBButton;

	[Cpp2IlInjected.FieldOffset(Offset = "0x48")]
	[Cpp2IlInjected.Token(Token = "0x4001BDE")]
	private bool _firstPass;

	[Cpp2IlInjected.FieldOffset(Offset = "0x50")]
	[Cpp2IlInjected.Token(Token = "0x4001BDF")]
	private Action _doThisOne;

	[Cpp2IlInjected.Token(Token = "0x4001BE0")]
	private static SystemMessenger _instance;

	[Cpp2IlInjected.FieldOffset(Offset = "0x58")]
	[Cpp2IlInjected.Token(Token = "0x4001BE1")]
	private int _lastInputController;

	[Cpp2IlInjected.Token(Token = "0x170002AB")]
	public static SystemMessenger Instance
	{
		[Cpp2IlInjected.Token(Token = "0x6001EF5")]
		[Cpp2IlInjected.Address(RVA = "0x56D830", Offset = "0x56C830", VA = "0x18056D830")]
		get
		{
			return null;
		}
	}

	[Cpp2IlInjected.Token(Token = "0x170002AC")]
	public int LastControllerInput
	{
		[Cpp2IlInjected.Token(Token = "0x6001EF6")]
		[Cpp2IlInjected.Address(RVA = "0x56D870", Offset = "0x56C870", VA = "0x18056D870")]
		get
		{
			return default(int);
		}
	}

	[Cpp2IlInjected.Token(Token = "0x6001EF4")]
	[Cpp2IlInjected.Address(RVA = "0x56D7F0", Offset = "0x56C7F0", VA = "0x18056D7F0")]
	[RuntimeInitializeOnLoadMethod(RuntimeInitializeLoadType.SubsystemRegistration)]
	private static void ResetStatics()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001EF7")]
	[Cpp2IlInjected.Address(RVA = "0x56D880", Offset = "0x56C880", VA = "0x18056D880")]
	private void Awake()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001EF8")]
	[Cpp2IlInjected.Address(RVA = "0x56DA90", Offset = "0x56CA90", VA = "0x18056DA90")]
	private void OnDestroy()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001EF9")]
	[Cpp2IlInjected.Address(RVA = "0x56DCE0", Offset = "0x56CCE0", VA = "0x18056DCE0")]
	private void OnEnable()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001EFA")]
	[Cpp2IlInjected.Address(RVA = "0x56DE30", Offset = "0x56CE30", VA = "0x18056DE30")]
	private void SceneManager_activeSceneChanged(Scene arg0, Scene arg1)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001EFB")]
	[Cpp2IlInjected.Address(RVA = "0x56DE40", Offset = "0x56CE40", VA = "0x18056DE40", Slot = "6")]
	protected override void DiscardMessage()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001EFC")]
	[Cpp2IlInjected.Address(RVA = "0x56E1A0", Offset = "0x56D1A0", VA = "0x18056E1A0", Slot = "7")]
	protected override void ShowMessage()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001EFD")]
	[Cpp2IlInjected.Address(RVA = "0x56E1D0", Offset = "0x56D1D0", VA = "0x18056E1D0")]
	private void ShowActiveMessage()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001EFE")]
	[Cpp2IlInjected.Address(RVA = "0x56E560", Offset = "0x56D560", VA = "0x18056E560")]
	private void TriggerOptionA()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001EFF")]
	[Cpp2IlInjected.Address(RVA = "0x56E570", Offset = "0x56D570", VA = "0x18056E570")]
	private void TriggerOptionB()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001F00")]
	[Cpp2IlInjected.Address(RVA = "0x56E580", Offset = "0x56D580", VA = "0x18056E580")]
	private void Update()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001F01")]
	[Cpp2IlInjected.Address(RVA = "0x56E9B0", Offset = "0x56D9B0", VA = "0x18056E9B0")]
	public SystemMessenger()
	{
	}
}

using CS.CorePlatform;
using Cpp2IlInjected;
using GB.Input;
using UnityEngine;

namespace GB.DebugTools.Localisation;

[Cpp2IlInjected.Token(Token = "0x2000813")]
public class LocalisationTesting : MonoBehaviour
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x40028FF")]
	[Header("ModelManager")]
	private RemappingMenuManager.ModalManager modelManager;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x4002900")]
	public Transform _modelParent;

	[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
	[Cpp2IlInjected.Token(Token = "0x4002901")]
	public CanvasGroup _modelBackgroundFaderGroup;

	[Cpp2IlInjected.FieldOffset(Offset = "0x30")]
	[Cpp2IlInjected.Token(Token = "0x4002902")]
	public GameObject modalWindow_NoButtons_Prefab;

	[Cpp2IlInjected.FieldOffset(Offset = "0x38")]
	[Cpp2IlInjected.Token(Token = "0x4002903")]
	public GameObject modalWindow_Okay_Prefab;

	[Cpp2IlInjected.FieldOffset(Offset = "0x40")]
	[Cpp2IlInjected.Token(Token = "0x4002904")]
	public GameObject modalWindow_ConfirmCancel_Prefab;

	[Cpp2IlInjected.Token(Token = "0x4002905")]
	private const int MODAL_TYPE_DISCONNECTED = 1;

	[Cpp2IlInjected.FieldOffset(Offset = "0x48")]
	[Cpp2IlInjected.Token(Token = "0x4002906")]
	private BasePlatformManager _manager;

	[Cpp2IlInjected.Token(Token = "0x1700050F")]
	private BasePlatformManager Manager
	{
		[Cpp2IlInjected.Token(Token = "0x6003187")]
		[Cpp2IlInjected.Address(RVA = "0x6EA2F0", Offset = "0x6E92F0", VA = "0x1806EA2F0")]
		get
		{
			return null;
		}
	}

	[Cpp2IlInjected.Token(Token = "0x6003188")]
	[Cpp2IlInjected.Address(RVA = "0x6EA450", Offset = "0x6E9450", VA = "0x1806EA450")]
	public void TestPlatformFailed(string s)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6003189")]
	[Cpp2IlInjected.Address(RVA = "0x6EA4A0", Offset = "0x6E94A0", VA = "0x1806EA4A0")]
	public void TestCreateDisconnectModal(string s)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600318A")]
	[Cpp2IlInjected.Address(RVA = "0x6EA760", Offset = "0x6E9760", VA = "0x1806EA760")]
	public void TestNotificationTicker(string s, bool isError = false)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600318B")]
	[Cpp2IlInjected.Address(RVA = "0x6EA7E0", Offset = "0x6E97E0", VA = "0x1806EA7E0")]
	public void TestRemapOpenModal(string s, RemappingMenuManager.ModalType type = RemappingMenuManager.ModalType.Okay)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600318C")]
	[Cpp2IlInjected.Address(RVA = "0x6EA8D0", Offset = "0x6E98D0", VA = "0x1806EA8D0")]
	public void TestShowSystemMessageOK(string s)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600318D")]
	[Cpp2IlInjected.Address(RVA = "0x6EAA30", Offset = "0x6E9A30", VA = "0x1806EAA30")]
	public void TestShowSystemMessageYesNo(string s)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600318E")]
	[Cpp2IlInjected.Address(RVA = "0x6EAC40", Offset = "0x6E9C40", VA = "0x1806EAC40")]
	private void Start()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600318F")]
	[Cpp2IlInjected.Address(RVA = "0x368500", Offset = "0x367500", VA = "0x180368500")]
	public LocalisationTesting()
	{
	}
}

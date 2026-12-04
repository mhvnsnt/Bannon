using CS.CorePlatform;
using Cpp2IlInjected;
using GB.Networking.Objects;
using UnityEngine;
using UnityEngine.SceneManagement;
using UnityEngine.UI;

namespace GB.Platform.UI;

[Cpp2IlInjected.Token(Token = "0x200054D")]
public class MicActiveIconHandler : MonoBehaviour
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x4001B89")]
	private bool _voipActive;

	[Cpp2IlInjected.FieldOffset(Offset = "0x1C")]
	[Cpp2IlInjected.Token(Token = "0x4001B8A")]
	private int _controllerID;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x4001B8B")]
	private BaseUserInfo targetUser;

	[Cpp2IlInjected.FieldOffset(Offset = "0x50")]
	[Cpp2IlInjected.Token(Token = "0x4001B8C")]
	private int _connectionID;

	[Cpp2IlInjected.FieldOffset(Offset = "0x58")]
	[Cpp2IlInjected.Token(Token = "0x4001B8D")]
	private BaseUserInfo _trueTarget;

	[Cpp2IlInjected.FieldOffset(Offset = "0x88")]
	[Cpp2IlInjected.Token(Token = "0x4001B8E")]
	[SerializeField]
	private RawImage imageTarget;

	[Cpp2IlInjected.FieldOffset(Offset = "0x90")]
	[Cpp2IlInjected.Token(Token = "0x4001B8F")]
	[SerializeField]
	private Texture2D imageActive;

	[Cpp2IlInjected.FieldOffset(Offset = "0x98")]
	[Cpp2IlInjected.Token(Token = "0x4001B90")]
	[SerializeField]
	private Texture2D imageMuted;

	[Cpp2IlInjected.FieldOffset(Offset = "0xA0")]
	[Cpp2IlInjected.Token(Token = "0x4001B91")]
	[SerializeField]
	private bool lobbyPlatformVoip;

	[Cpp2IlInjected.Token(Token = "0x1700029B")]
	public bool VoIPActive
	{
		[Cpp2IlInjected.Token(Token = "0x6001E87")]
		[Cpp2IlInjected.Address(RVA = "0x3B5280", Offset = "0x3B4280", VA = "0x1803B5280")]
		get
		{
			return default(bool);
		}
	}

	[Cpp2IlInjected.Token(Token = "0x1700029C")]
	public int Controller
	{
		[Cpp2IlInjected.Token(Token = "0x6001E88")]
		[Cpp2IlInjected.Address(RVA = "0x566E40", Offset = "0x565E40", VA = "0x180566E40")]
		get
		{
			return default(int);
		}
		[Cpp2IlInjected.Token(Token = "0x6001E89")]
		[Cpp2IlInjected.Address(RVA = "0x566E50", Offset = "0x565E50", VA = "0x180566E50")]
		set
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x1700029D")]
	public BaseUserInfo TargetUser
	{
		[Cpp2IlInjected.Token(Token = "0x6001E8A")]
		[Cpp2IlInjected.Address(RVA = "0x566E60", Offset = "0x565E60", VA = "0x180566E60")]
		set
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x1700029E")]
	public int ConnectionID
	{
		[Cpp2IlInjected.Token(Token = "0x6001E8C")]
		[Cpp2IlInjected.Address(RVA = "0x566F50", Offset = "0x565F50", VA = "0x180566F50")]
		get
		{
			return default(int);
		}
		[Cpp2IlInjected.Token(Token = "0x6001E8B")]
		[Cpp2IlInjected.Address(RVA = "0x566F20", Offset = "0x565F20", VA = "0x180566F20")]
		set
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x6001E8D")]
	[Cpp2IlInjected.Address(RVA = "0x566F60", Offset = "0x565F60", VA = "0x180566F60")]
	private void ForceUpdate()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001E8E")]
	[Cpp2IlInjected.Address(RVA = "0x5671A0", Offset = "0x5661A0", VA = "0x1805671A0")]
	private bool GetUserActive()
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x6001E8F")]
	[Cpp2IlInjected.Address(RVA = "0x567740", Offset = "0x566740", VA = "0x180567740")]
	public void Awake()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001E90")]
	[Cpp2IlInjected.Address(RVA = "0x567CD0", Offset = "0x566CD0", VA = "0x180567CD0")]
	private void SceneManager_sceneLoaded(Scene arg0, LoadSceneMode arg1)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001E91")]
	[Cpp2IlInjected.Address(RVA = "0x567CE0", Offset = "0x566CE0", VA = "0x180567CE0")]
	private void PlatformEvents_OnVoiceEnabledStateChangedEvent(bool active)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001E92")]
	[Cpp2IlInjected.Address(RVA = "0x567DC0", Offset = "0x566DC0", VA = "0x180567DC0")]
	public void OnDestroy()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001E93")]
	[Cpp2IlInjected.Address(RVA = "0x568300", Offset = "0x567300", VA = "0x180568300")]
	public void BlankTarget()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001E94")]
	[Cpp2IlInjected.Address(RVA = "0x568350", Offset = "0x567350", VA = "0x180568350")]
	private void PlatformEvents_OnVoiceMuteStateChangedEvent(BaseUserInfo info, bool effect)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001E95")]
	[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40")]
	private void NothingChat(NetChat chat)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001E96")]
	[Cpp2IlInjected.Address(RVA = "0x568430", Offset = "0x567430", VA = "0x180568430")]
	private void OnNetChatUpdate(NetChat chat)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001E97")]
	[Cpp2IlInjected.Address(RVA = "0x568520", Offset = "0x567520", VA = "0x180568520")]
	private void ChangeIcon(Texture2D image)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001E98")]
	[Cpp2IlInjected.Address(RVA = "0x568640", Offset = "0x567640", VA = "0x180568640")]
	private void PlatformLobbyManager_OnLobbyVoipChange(BaseUserInfo user, int controller, bool value)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001E99")]
	[Cpp2IlInjected.Address(RVA = "0x568760", Offset = "0x567760", VA = "0x180568760")]
	private void SetMicImageEnabled(bool enabled)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001E9A")]
	[Cpp2IlInjected.Address(RVA = "0x568940", Offset = "0x567940", VA = "0x180568940")]
	public MicActiveIconHandler()
	{
	}
}

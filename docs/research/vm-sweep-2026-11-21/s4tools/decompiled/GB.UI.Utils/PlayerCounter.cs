using CS.CorePlatform;
using Coatsink.Platform.Systems.User;
using Cpp2IlInjected;
using GB.Platform.Lobby;
using GB.UI.Beasts;
using TMPro;
using UnityEngine;

namespace GB.UI.Utils;

[Cpp2IlInjected.Token(Token = "0x200073B")]
public class PlayerCounter : MonoBehaviour
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x40024FB")]
	[SerializeField]
	private TextMeshProUGUI _textField;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x40024FC")]
	private LobbyManager _lobbyCache;

	[Cpp2IlInjected.Token(Token = "0x17000482")]
	private LobbyManager Lobby
	{
		[Cpp2IlInjected.Token(Token = "0x6002C36")]
		[Cpp2IlInjected.Address(RVA = "0x6639B0", Offset = "0x6629B0", VA = "0x1806639B0")]
		get
		{
			return null;
		}
	}

	[Cpp2IlInjected.Token(Token = "0x6002C37")]
	[Cpp2IlInjected.Address(RVA = "0x663AD0", Offset = "0x662AD0", VA = "0x180663AD0")]
	private void OnEnable()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002C38")]
	[Cpp2IlInjected.Address(RVA = "0x663BA0", Offset = "0x662BA0", VA = "0x180663BA0")]
	private void OnDisable()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002C39")]
	[Cpp2IlInjected.Address(RVA = "0x663C60", Offset = "0x662C60", VA = "0x180663C60")]
	private void UpdateInfo()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002C3A")]
	[Cpp2IlInjected.Address(RVA = "0x663FF0", Offset = "0x662FF0", VA = "0x180663FF0")]
	private void LocalBeastSetupTracker_OnStateChange(LocalPlayerInfomationCache arg1, BeastUtils.PlayerState arg2)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002C3B")]
	[Cpp2IlInjected.Address(RVA = "0x663FF0", Offset = "0x662FF0", VA = "0x180663FF0")]
	private void LobbyPlayerManager_OnAllawanceChange(BaseUserInfo arg1, int arg2, bool arg3, OnlineID id)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002C3C")]
	[Cpp2IlInjected.Address(RVA = "0x368500", Offset = "0x367500", VA = "0x180368500")]
	public PlayerCounter()
	{
	}
}

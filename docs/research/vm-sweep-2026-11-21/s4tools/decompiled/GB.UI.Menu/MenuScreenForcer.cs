using System.Collections.Generic;
using Cpp2IlInjected;
using UnityEngine;

namespace GB.UI.Menu;

[Cpp2IlInjected.Token(Token = "0x2000728")]
public class MenuScreenForcer : MonoBehaviour
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x4002493")]
	[SerializeField]
	private MenuController _menuController;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x4002494")]
	[SerializeField]
	[Tooltip("Screen shown when entitlement fails")]
	private BaseMenuScreen _failedEntitlement;

	[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
	[Cpp2IlInjected.Token(Token = "0x4002495")]
	[SerializeField]
	[Tooltip("Startup splash/ loading screen")]
	private BaseMenuScreen _startupScreen;

	[Cpp2IlInjected.FieldOffset(Offset = "0x30")]
	[Cpp2IlInjected.Token(Token = "0x4002496")]
	[SerializeField]
	[Tooltip("Screen with the main settings")]
	private BaseMenuScreen _mainScreen;

	[Cpp2IlInjected.FieldOffset(Offset = "0x38")]
	[Cpp2IlInjected.Token(Token = "0x4002497")]
	[SerializeField]
	[Tooltip("Screen with the online menu controller on")]
	private BaseMenuScreen _lobbyScreen;

	[Cpp2IlInjected.FieldOffset(Offset = "0x40")]
	[Cpp2IlInjected.Token(Token = "0x4002498")]
	[SerializeField]
	[Tooltip("The online menu controller")]
	private OnlineMenuController _lobbyMenu;

	[Cpp2IlInjected.FieldOffset(Offset = "0x48")]
	[Cpp2IlInjected.Token(Token = "0x4002499")]
	[Tooltip("Screen with the wireless menu controller on")]
	[SerializeField]
	private BaseMenuScreen _wirelessLobbyScreen;

	[Cpp2IlInjected.FieldOffset(Offset = "0x50")]
	[Cpp2IlInjected.Token(Token = "0x400249A")]
	[Tooltip("The wireless menu controller")]
	[SerializeField]
	private WirelessMenuController _wirelessLobbyMenu;

	[Cpp2IlInjected.FieldOffset(Offset = "0x58")]
	[Cpp2IlInjected.Token(Token = "0x400249B")]
	[Tooltip("Screen for chekcing has online needs")]
	[SerializeField]
	private BaseMenuScreen _onlineChecking;

	[Cpp2IlInjected.FieldOffset(Offset = "0x60")]
	[Cpp2IlInjected.Token(Token = "0x400249C")]
	[SerializeField]
	[Tooltip("Screen for creating an online lobby")]
	private BaseMenuScreen _onlineCreate;

	[Cpp2IlInjected.FieldOffset(Offset = "0x68")]
	[Cpp2IlInjected.Token(Token = "0x400249D")]
	[SerializeField]
	[Tooltip("Screen for joining an online lobby")]
	private BaseMenuScreen _onlineJoining;

	[Cpp2IlInjected.FieldOffset(Offset = "0x70")]
	[Cpp2IlInjected.Token(Token = "0x400249E")]
	[Tooltip("Screen for leaving an online lobby")]
	[SerializeField]
	private BaseMenuScreen _onlineLeaving;

	[Cpp2IlInjected.FieldOffset(Offset = "0x78")]
	[Cpp2IlInjected.Token(Token = "0x400249F")]
	[Tooltip("Screen for demo game")]
	[SerializeField]
	private BaseMenuScreen _demo;

	[Cpp2IlInjected.FieldOffset(Offset = "0x80")]
	[Cpp2IlInjected.Token(Token = "0x40024A0")]
	[SerializeField]
	[Tooltip("Menu stack for local play returning")]
	private List<BaseMenuScreen> _localReturn;

	[Cpp2IlInjected.FieldOffset(Offset = "0x88")]
	[Cpp2IlInjected.Token(Token = "0x40024A1")]
	[Tooltip("Menu stack for demo local play returning")]
	[SerializeField]
	private List<BaseMenuScreen> _demoReturn;

	[Cpp2IlInjected.Token(Token = "0x6002BAB")]
	[Cpp2IlInjected.Address(RVA = "0x65A170", Offset = "0x659170", VA = "0x18065A170")]
	private void Awake()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002BAC")]
	[Cpp2IlInjected.Address(RVA = "0x65A650", Offset = "0x659650", VA = "0x18065A650")]
	private void OnDestroy()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002BAD")]
	[Cpp2IlInjected.Address(RVA = "0x65A9D0", Offset = "0x6599D0", VA = "0x18065A9D0")]
	private bool IsWirelessGame()
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x6002BAE")]
	[Cpp2IlInjected.Address(RVA = "0x65AA30", Offset = "0x659A30", VA = "0x18065AA30")]
	private void OnOnlineCheckStarted(int obj)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002BAF")]
	[Cpp2IlInjected.Address(RVA = "0x65AAC0", Offset = "0x659AC0", VA = "0x18065AAC0")]
	private void OnLobbyCreatingEvent()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002BB0")]
	[Cpp2IlInjected.Address(RVA = "0x65AB00", Offset = "0x659B00", VA = "0x18065AB00")]
	private void OnLobbyJoining()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002BB1")]
	[Cpp2IlInjected.Address(RVA = "0x65AB40", Offset = "0x659B40", VA = "0x18065AB40")]
	private void OnJoined(int controller)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002BB2")]
	[Cpp2IlInjected.Address(RVA = "0x65ABE0", Offset = "0x659BE0", VA = "0x18065ABE0")]
	private void OnLobbyLeaving()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002BB3")]
	[Cpp2IlInjected.Address(RVA = "0x65ACA0", Offset = "0x659CA0", VA = "0x18065ACA0")]
	private void OnLobbyLeft()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002BB4")]
	[Cpp2IlInjected.Address(RVA = "0x65AD30", Offset = "0x659D30", VA = "0x18065AD30")]
	private void OnEntitlementChangedEvent(bool effect)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002BB5")]
	[Cpp2IlInjected.Address(RVA = "0x65AD70", Offset = "0x659D70", VA = "0x18065AD70")]
	private void Start()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002BB6")]
	[Cpp2IlInjected.Address(RVA = "0x368500", Offset = "0x367500", VA = "0x180368500")]
	public MenuScreenForcer()
	{
	}
}

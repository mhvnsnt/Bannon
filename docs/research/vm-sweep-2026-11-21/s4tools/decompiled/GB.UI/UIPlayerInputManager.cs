using System.Collections.Generic;
using Cpp2IlInjected;
using GB.Platform.Lobby;
using GB.UI.Beasts;
using UnityEngine;
using UnityEngine.Events;

namespace GB.UI;

[Cpp2IlInjected.Token(Token = "0x20006EC")]
public class UIPlayerInputManager : MonoBehaviour
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x4002321")]
	[SerializeField]
	private UnityEvent OnReady;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x4002322")]
	[SerializeField]
	private UnityEvent OnUnready;

	[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
	[Cpp2IlInjected.Token(Token = "0x4002323")]
	[SerializeField]
	private bool _multiMasters;

	[Cpp2IlInjected.FieldOffset(Offset = "0x2C")]
	[Cpp2IlInjected.Token(Token = "0x4002324")]
	private int _uiMaster;

	[Cpp2IlInjected.FieldOffset(Offset = "0x30")]
	[Cpp2IlInjected.Token(Token = "0x4002325")]
	private List<int> _uiMasterList;

	[Cpp2IlInjected.Token(Token = "0x60029AB")]
	[Cpp2IlInjected.Address(RVA = "0x62B9A0", Offset = "0x62A9A0", VA = "0x18062B9A0")]
	private void OnEnable()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60029AC")]
	[Cpp2IlInjected.Address(RVA = "0x62BA30", Offset = "0x62AA30", VA = "0x18062BA30")]
	private void OnDisable()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60029AD")]
	[Cpp2IlInjected.Address(RVA = "0x62BAE0", Offset = "0x62AAE0", VA = "0x18062BAE0")]
	private void StateChanged(LocalPlayerInfomationCache player, BeastUtils.PlayerState state)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60029AE")]
	[Cpp2IlInjected.Address(RVA = "0x62BAF0", Offset = "0x62AAF0", VA = "0x18062BAF0")]
	public void CheckUIInputAllowed(bool forceEvent = false)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60029AF")]
	[Cpp2IlInjected.Address(RVA = "0x62C160", Offset = "0x62B160", VA = "0x18062C160")]
	public void ResendOnReady()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60029B0")]
	[Cpp2IlInjected.Address(RVA = "0x62C1C0", Offset = "0x62B1C0", VA = "0x18062C1C0")]
	public UIPlayerInputManager()
	{
	}
}

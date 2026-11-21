using System;
using CS.CorePlatform;
using Cpp2IlInjected;
using TMPro;
using UnityEngine;
using UnityEngine.EventSystems;
using UnityEngine.Events;

namespace GB.UI.Lobby;

[Cpp2IlInjected.Token(Token = "0x20006F9")]
public class LobbyMovementHandler : MonoBehaviour
{
	[Cpp2IlInjected.Token(Token = "0x20006FA")]
	private enum Blocker
	{
		[Cpp2IlInjected.Token(Token = "0x4002379")]
		Checking,
		[Cpp2IlInjected.Token(Token = "0x400237A")]
		Joined,
		[Cpp2IlInjected.Token(Token = "0x400237B")]
		Created,
		[Cpp2IlInjected.Token(Token = "0x400237C")]
		Leave,
		[Cpp2IlInjected.Token(Token = "0x400237D")]
		None
	}

	[Serializable]
	[Cpp2IlInjected.Token(Token = "0x20006FB")]
	public class StringEvent : UnityEvent
	{
		[Cpp2IlInjected.Token(Token = "0x6002A59")]
		[Cpp2IlInjected.Address(RVA = "0x600F10", Offset = "0x5FFF10", VA = "0x180600F10")]
		public StringEvent()
		{
		}
	}

	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x400236B")]
	[SerializeField]
	private Blocker _type;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x400236C")]
	public StringEvent Start;

	[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
	[Cpp2IlInjected.Token(Token = "0x400236D")]
	public StringEvent Fail;

	[Cpp2IlInjected.FieldOffset(Offset = "0x30")]
	[Cpp2IlInjected.Token(Token = "0x400236E")]
	private bool _alreadyFailed;

	[Cpp2IlInjected.FieldOffset(Offset = "0x38")]
	[Cpp2IlInjected.Token(Token = "0x400236F")]
	[SerializeField]
	private TextMeshProUGUI _infoText;

	[Cpp2IlInjected.FieldOffset(Offset = "0x40")]
	[Cpp2IlInjected.Token(Token = "0x4002370")]
	[SerializeField]
	private bool _showAction;

	[Cpp2IlInjected.FieldOffset(Offset = "0x41")]
	[Cpp2IlInjected.Token(Token = "0x4002371")]
	[SerializeField]
	private bool _showActionForWireless;

	[Cpp2IlInjected.FieldOffset(Offset = "0x48")]
	[Cpp2IlInjected.Token(Token = "0x4002372")]
	[SerializeField]
	private string _actionCode;

	[Cpp2IlInjected.FieldOffset(Offset = "0x50")]
	[Cpp2IlInjected.Token(Token = "0x4002373")]
	public StringEvent _actionEvents;

	[Cpp2IlInjected.FieldOffset(Offset = "0x58")]
	[Cpp2IlInjected.Token(Token = "0x4002374")]
	[SerializeField]
	private bool _showCancel;

	[Cpp2IlInjected.FieldOffset(Offset = "0x60")]
	[Cpp2IlInjected.Token(Token = "0x4002375")]
	[SerializeField]
	private string _cancelString;

	[Cpp2IlInjected.FieldOffset(Offset = "0x68")]
	[Cpp2IlInjected.Token(Token = "0x4002376")]
	public StringEvent _cancelEvents;

	[Cpp2IlInjected.FieldOffset(Offset = "0x70")]
	[Cpp2IlInjected.Token(Token = "0x4002377")]
	[SerializeField]
	private GameObject _loader;

	[Cpp2IlInjected.Token(Token = "0x6002A4C")]
	[Cpp2IlInjected.Address(RVA = "0x63C9D0", Offset = "0x63B9D0", VA = "0x18063C9D0")]
	private void OnEnable()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002A4D")]
	[Cpp2IlInjected.Address(RVA = "0x63D030", Offset = "0x63C030", VA = "0x18063D030")]
	private void OnLobbyLeft()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002A4E")]
	[Cpp2IlInjected.Address(RVA = "0x63D040", Offset = "0x63C040", VA = "0x18063D040")]
	private void OnNoRoomForMe()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002A4F")]
	[Cpp2IlInjected.Address(RVA = "0x63D1A0", Offset = "0x63C1A0", VA = "0x18063D1A0")]
	private void PlatformFailedEvent(ErrorCode value)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002A50")]
	[Cpp2IlInjected.Address(RVA = "0x63D320", Offset = "0x63C320", VA = "0x18063D320")]
	private void OnlineCheckComplete(int arg1, TryOnlineResult arg2)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002A51")]
	[Cpp2IlInjected.Address(RVA = "0x63D590", Offset = "0x63C590", VA = "0x18063D590")]
	private bool ShowActionButton()
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x6002A52")]
	[Cpp2IlInjected.Address(RVA = "0x63D6D0", Offset = "0x63C6D0", VA = "0x18063D6D0")]
	private void OnDisable()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002A53")]
	[Cpp2IlInjected.Address(RVA = "0x63DCB0", Offset = "0x63CCB0", VA = "0x18063DCB0")]
	private void RunFail()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002A54")]
	[Cpp2IlInjected.Address(RVA = "0x63E1F0", Offset = "0x63D1F0", VA = "0x18063E1F0")]
	private void OnSubmit(GBUIInputHandler arg1, BaseEventData arg2)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002A55")]
	[Cpp2IlInjected.Address(RVA = "0x63E320", Offset = "0x63D320", VA = "0x18063E320")]
	private void OnCancel(GBUIInputHandler arg1, BaseEventData arg2)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002A56")]
	[Cpp2IlInjected.Address(RVA = "0x4B6A80", Offset = "0x4B5A80", VA = "0x1804B6A80")]
	public void SetFailedFlag(bool value)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002A57")]
	[Cpp2IlInjected.Address(RVA = "0x63E340", Offset = "0x63D340", VA = "0x18063E340")]
	public LobbyMovementHandler()
	{
	}
}

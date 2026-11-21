using System;
using System.Collections.Generic;
using System.Runtime.CompilerServices;
using CS.CorePlatform;
using Cpp2IlInjected;
using GB.Platform.Lobby.Messages;

namespace GB.Platform.Lobby;

[Cpp2IlInjected.Token(Token = "0x2000574")]
public class LobbyVoiceStates : LobbyPart
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x4001C59")]
	private Dictionary<BaseUserInfo, List<bool>> _activeMics;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x4001C5A")]
	private BoolListMessage _voipMessage;

	[Cpp2IlInjected.Token(Token = "0x14000054")]
	public static event Action<BaseUserInfo, int, bool> OnStateChange
	{
		[Cpp2IlInjected.Token(Token = "0x6001FE9")]
		[Cpp2IlInjected.Address(RVA = "0x586450", Offset = "0x585450", VA = "0x180586450")]
		[CompilerGenerated]
		add
		{
		}
		[Cpp2IlInjected.Token(Token = "0x6001FEA")]
		[Cpp2IlInjected.Address(RVA = "0x586590", Offset = "0x585590", VA = "0x180586590")]
		[CompilerGenerated]
		remove
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x6001FEB")]
	[Cpp2IlInjected.Address(RVA = "0x5866D0", Offset = "0x5856D0", VA = "0x1805866D0")]
	private void Awake()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001FEC")]
	[Cpp2IlInjected.Address(RVA = "0x586A90", Offset = "0x585A90", VA = "0x180586A90")]
	private void OnDestroy()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001FED")]
	[Cpp2IlInjected.Address(RVA = "0x586DC0", Offset = "0x585DC0", VA = "0x180586DC0", Slot = "4")]
	public override void ClearData()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001FEE")]
	[Cpp2IlInjected.Address(RVA = "0x586F00", Offset = "0x585F00", VA = "0x180586F00")]
	private void OnPlayerJoined(BaseUserInfo arg1, int arg2)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001FEF")]
	[Cpp2IlInjected.Address(RVA = "0x587030", Offset = "0x586030", VA = "0x180587030")]
	private void OnPlayerLeft(BaseUserInfo user)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001FF0")]
	[Cpp2IlInjected.Address(RVA = "0x5872E0", Offset = "0x5862E0", VA = "0x1805872E0")]
	public bool GetVoiceState(BaseUserInfo user, int controller)
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x6001FF1")]
	[Cpp2IlInjected.Address(RVA = "0x587460", Offset = "0x586460", VA = "0x180587460")]
	private void OnVoiceRecieved(BaseUserInfo arg1, BoolListMessage arg2)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001FF2")]
	[Cpp2IlInjected.Address(RVA = "0x5877B0", Offset = "0x5867B0", VA = "0x1805877B0")]
	private void OnVoiceRequested(BaseUserInfo arg1, LobbyMessage arg2)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001FF3")]
	[Cpp2IlInjected.Address(RVA = "0x587880", Offset = "0x586880", VA = "0x180587880")]
	private void PlatformEvents_OnVoiceMicChangeEvent(bool arg1, int arg2)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001FF4")]
	[Cpp2IlInjected.Address(RVA = "0x587890", Offset = "0x586890", VA = "0x180587890")]
	public void SendVoice()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001FF5")]
	[Cpp2IlInjected.Address(RVA = "0x587AA0", Offset = "0x586AA0", VA = "0x180587AA0", Slot = "5")]
	public override void DrawInspector()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001FF6")]
	[Cpp2IlInjected.Address(RVA = "0x5881F0", Offset = "0x5871F0", VA = "0x1805881F0")]
	public LobbyVoiceStates()
	{
	}
}

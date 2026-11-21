using System;
using System.Collections.Generic;
using CS.CorePlatform;
using CS.CorePlatform.Utils.Data;
using Cpp2IlInjected;
using GB.Platform.Lobby.Messages;

namespace GB.Platform.Lobby;

[Cpp2IlInjected.Token(Token = "0x200056B")]
public static class LobbyPostBox
{
	[Cpp2IlInjected.Token(Token = "0x200056C")]
	private abstract class carrierBase
	{
		[Cpp2IlInjected.FieldOffset(Offset = "0x10")]
		[Cpp2IlInjected.Token(Token = "0x4001C33")]
		public Type Type;

		[Cpp2IlInjected.Token(Token = "0x6001FBA")]
		[Cpp2IlInjected.Address(Slot = "4")]
		public abstract void Run(BaseUserInfo user, DataReader data);

		[Cpp2IlInjected.Token(Token = "0x6001FBB")]
		[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40")]
		protected carrierBase()
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x200056D")]
	private class carrierUser<T> : carrierBase where T : LobbyMessage, new()
	{
		[Cpp2IlInjected.FieldOffset(Offset = "0x0")]
		[Cpp2IlInjected.Token(Token = "0x4001C34")]
		public Action<BaseUserInfo, T> Action;

		[Cpp2IlInjected.FieldOffset(Offset = "0x0")]
		[Cpp2IlInjected.Token(Token = "0x4001C35")]
		private T reader;

		[Cpp2IlInjected.Token(Token = "0x6001FBC")]
		[Cpp2IlInjected.Address(RVA = "0xE4D900", Offset = "0xE4C900", VA = "0x180E4D900")]
		public carrierUser()
		{
		}

		[Cpp2IlInjected.Token(Token = "0x6001FBD")]
		[Cpp2IlInjected.Address(RVA = "0xE4D990", Offset = "0xE4C990", VA = "0x180E4D990", Slot = "4")]
		public override void Run(BaseUserInfo user, DataReader data)
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x4001C30")]
	private static Dictionary<byte, carrierBase> _pigeonHolesClient;

	[Cpp2IlInjected.Token(Token = "0x4001C31")]
	private static Dictionary<byte, carrierBase> _pigeonHolesHost;

	[Cpp2IlInjected.Token(Token = "0x4001C32")]
	private static Dictionary<byte, carrierBase> _pigeonHolesUser;

	[Cpp2IlInjected.Token(Token = "0x6001FAF")]
	[Cpp2IlInjected.Address(RVA = "0x581D00", Offset = "0x580D00", VA = "0x180581D00")]
	static LobbyPostBox()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001FB0")]
	[Cpp2IlInjected.Address(RVA = "0x581E40", Offset = "0x580E40", VA = "0x180581E40")]
	public static void SetupListeners()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001FB1")]
	[Cpp2IlInjected.Address(RVA = "0x582380", Offset = "0x581380", VA = "0x180582380")]
	private static void PlatformEvents_OnReceivedLobbyClientMessageEvent(BaseUserInfo user, DataReader message)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001FB2")]
	[Cpp2IlInjected.Address(RVA = "0xB88B90", Offset = "0xB87B90", VA = "0x180B88B90")]
	public static void AddClientEvent<T>(byte target, Action<BaseUserInfo, T> trigger) where T : LobbyMessage, new()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001FB3")]
	[Cpp2IlInjected.Address(RVA = "0xB89760", Offset = "0xB88760", VA = "0x180B89760")]
	public static void RemoveClientEvent<T>(byte target, Action<BaseUserInfo, T> trigger) where T : LobbyMessage, new()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001FB4")]
	[Cpp2IlInjected.Address(RVA = "0x582530", Offset = "0x581530", VA = "0x180582530")]
	private static void PlatformEvents_OnReceivedLobbyHostMessageEvent(DataReader message)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001FB5")]
	[Cpp2IlInjected.Address(RVA = "0xB88F80", Offset = "0xB87F80", VA = "0x180B88F80")]
	public static void AddHostEvent<T>(byte target, Action<BaseUserInfo, T> trigger) where T : LobbyMessage, new()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001FB6")]
	[Cpp2IlInjected.Address(RVA = "0xB899A0", Offset = "0xB889A0", VA = "0x180B899A0")]
	public static void RemoveHostEvent<T>(byte target, Action<BaseUserInfo, T> trigger) where T : LobbyMessage, new()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001FB7")]
	[Cpp2IlInjected.Address(RVA = "0x582770", Offset = "0x581770", VA = "0x180582770")]
	private static void PlatformEvents_OnReceivedLobbyUserMessageEvent(BaseUserInfo user, DataReader message)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001FB8")]
	[Cpp2IlInjected.Address(RVA = "0xB89370", Offset = "0xB88370", VA = "0x180B89370")]
	public static void AddUserEvent<T>(byte target, Action<BaseUserInfo, T> trigger) where T : LobbyMessage, new()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001FB9")]
	[Cpp2IlInjected.Address(RVA = "0xB89BE0", Offset = "0xB88BE0", VA = "0x180B89BE0")]
	public static void RemoveUserEvent<T>(byte target, Action<BaseUserInfo, T> trigger) where T : LobbyMessage, new()
	{
	}
}

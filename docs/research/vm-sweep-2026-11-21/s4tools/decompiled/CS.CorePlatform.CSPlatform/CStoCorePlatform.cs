using System;
using System.Runtime.InteropServices;
using CS.CorePlatform.Server;
using CS.CorePlatform.Utils;
using CS.CorePlatform.Utils.Data;
using Coatsink.Platform;
using Coatsink.Platform.Systems.Online;
using Coatsink.Platform.Systems.User;
using Coatsink.Platform.Utils;
using Cpp2IlInjected;
using UnityEngine;

namespace CS.CorePlatform.CSPlatform;

[Cpp2IlInjected.Token(Token = "0x20004FF")]
public class CStoCorePlatform : BasePlatformManager
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x50")]
	[Cpp2IlInjected.Token(Token = "0x40019C3")]
	public SystemFileLocker _lockFile;

	[Cpp2IlInjected.FieldOffset(Offset = "0x58")]
	[Cpp2IlInjected.Token(Token = "0x40019C4")]
	private PlatformSystemMessenger _dialogUI;

	[Cpp2IlInjected.FieldOffset(Offset = "0x60")]
	[Cpp2IlInjected.Token(Token = "0x40019C5")]
	private bool _lastPopup;

	[Cpp2IlInjected.FieldOffset(Offset = "0x68")]
	[Cpp2IlInjected.Token(Token = "0x40019C6")]
	private CSUserEvents _users;

	[Cpp2IlInjected.FieldOffset(Offset = "0x70")]
	[Cpp2IlInjected.Token(Token = "0x40019C7")]
	private CSOnline _online;

	[Cpp2IlInjected.FieldOffset(Offset = "0x78")]
	[Cpp2IlInjected.Token(Token = "0x40019C8")]
	private CSLoadCarrier _storage;

	[Cpp2IlInjected.FieldOffset(Offset = "0x80")]
	[Cpp2IlInjected.Token(Token = "0x40019C9")]
	public CSNetworkStatus _network;

	[Cpp2IlInjected.FieldOffset(Offset = "0x88")]
	[Cpp2IlInjected.Token(Token = "0x40019CA")]
	public CSPlayWith _playWith;

	[Cpp2IlInjected.FieldOffset(Offset = "0x90")]
	[Cpp2IlInjected.Token(Token = "0x40019CB")]
	private CSLocConverter _loc;

	[Cpp2IlInjected.Token(Token = "0x17000253")]
	public PlatformSystemMessenger Dialog
	{
		[Cpp2IlInjected.Token(Token = "0x6001C2F")]
		[Cpp2IlInjected.Address(RVA = "0x4EF3D0", Offset = "0x4EE3D0", VA = "0x1804EF3D0")]
		get
		{
			return null;
		}
	}

	[Cpp2IlInjected.Token(Token = "0x17000254")]
	public CSUserEvents Users
	{
		[Cpp2IlInjected.Token(Token = "0x6001C30")]
		[Cpp2IlInjected.Address(RVA = "0x517F00", Offset = "0x516F00", VA = "0x180517F00")]
		get
		{
			return null;
		}
	}

	[Cpp2IlInjected.Token(Token = "0x17000255")]
	public CSOnline Online
	{
		[Cpp2IlInjected.Token(Token = "0x6001C31")]
		[Cpp2IlInjected.Address(RVA = "0x517F10", Offset = "0x516F10", VA = "0x180517F10")]
		get
		{
			return null;
		}
	}

	[Cpp2IlInjected.Token(Token = "0x17000256")]
	public CSLoadCarrier Storage
	{
		[Cpp2IlInjected.Token(Token = "0x6001C32")]
		[Cpp2IlInjected.Address(RVA = "0x517F20", Offset = "0x516F20", VA = "0x180517F20")]
		get
		{
			return null;
		}
	}

	[Cpp2IlInjected.Token(Token = "0x17000257")]
	public CSNetworkStatus Network
	{
		[Cpp2IlInjected.Token(Token = "0x6001C33")]
		[Cpp2IlInjected.Address(RVA = "0x517F30", Offset = "0x516F30", VA = "0x180517F30")]
		get
		{
			return null;
		}
	}

	[Cpp2IlInjected.Token(Token = "0x17000258")]
	public CSPlayWith PlayWith
	{
		[Cpp2IlInjected.Token(Token = "0x6001C34")]
		[Cpp2IlInjected.Address(RVA = "0x46B3A0", Offset = "0x46A3A0", VA = "0x18046B3A0")]
		get
		{
			return null;
		}
	}

	[Cpp2IlInjected.Token(Token = "0x17000259")]
	public override int MainUserID
	{
		[Cpp2IlInjected.Token(Token = "0x6001C35")]
		[Cpp2IlInjected.Address(RVA = "0x517F40", Offset = "0x516F40", VA = "0x180517F40", Slot = "6")]
		get
		{
			return default(int);
		}
	}

	[Cpp2IlInjected.Token(Token = "0x1700025A")]
	public override bool MainUserSignedIn
	{
		[Cpp2IlInjected.Token(Token = "0x6001C36")]
		[Cpp2IlInjected.Address(RVA = "0x518060", Offset = "0x517060", VA = "0x180518060", Slot = "96")]
		get
		{
			return default(bool);
		}
	}

	[Cpp2IlInjected.Token(Token = "0x1700025B")]
	public override int MainController
	{
		[Cpp2IlInjected.Token(Token = "0x6001C37")]
		[Cpp2IlInjected.Address(RVA = "0x5181D0", Offset = "0x5171D0", VA = "0x1805181D0", Slot = "119")]
		get
		{
			return default(int);
		}
	}

	[Cpp2IlInjected.Token(Token = "0x1700025C")]
	public override OnlineID GetUserID
	{
		[Cpp2IlInjected.Token(Token = "0x6001C38")]
		[Cpp2IlInjected.Address(RVA = "0x5181E0", Offset = "0x5171E0", VA = "0x1805181E0", Slot = "24")]
		get
		{
			return default(OnlineID);
		}
	}

	[Cpp2IlInjected.Token(Token = "0x1700025D")]
	public override bool DynamicUsers
	{
		[Cpp2IlInjected.Token(Token = "0x6001C39")]
		[Cpp2IlInjected.Address(RVA = "0x4672A0", Offset = "0x4662A0", VA = "0x1804672A0", Slot = "29")]
		get
		{
			return default(bool);
		}
	}

	[Cpp2IlInjected.Token(Token = "0x1700025E")]
	public override bool IsOnlineAllowed
	{
		[Cpp2IlInjected.Token(Token = "0x6001C3A")]
		[Cpp2IlInjected.Address(RVA = "0x518250", Offset = "0x517250", VA = "0x180518250", Slot = "113")]
		get
		{
			return default(bool);
		}
	}

	[Cpp2IlInjected.Token(Token = "0x1700025F")]
	public override bool StorageDisabled
	{
		[Cpp2IlInjected.Token(Token = "0x6001C3B")]
		[Cpp2IlInjected.Address(RVA = "0x518300", Offset = "0x517300", VA = "0x180518300", Slot = "9")]
		get
		{
			return default(bool);
		}
		[Cpp2IlInjected.Token(Token = "0x6001C3C")]
		[Cpp2IlInjected.Address(RVA = "0x518330", Offset = "0x517330", VA = "0x180518330", Slot = "10")]
		set
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x17000260")]
	public override bool IsLocalSaving
	{
		[Cpp2IlInjected.Token(Token = "0x6001C3D")]
		[Cpp2IlInjected.Address(RVA = "0x518360", Offset = "0x517360", VA = "0x180518360", Slot = "11")]
		get
		{
			return default(bool);
		}
	}

	[Cpp2IlInjected.Token(Token = "0x17000261")]
	public override bool IsLocalLoading
	{
		[Cpp2IlInjected.Token(Token = "0x6001C3E")]
		[Cpp2IlInjected.Address(RVA = "0x518390", Offset = "0x517390", VA = "0x180518390", Slot = "12")]
		get
		{
			return default(bool);
		}
	}

	[Cpp2IlInjected.Token(Token = "0x17000262")]
	public override bool GUIActive
	{
		[Cpp2IlInjected.Token(Token = "0x6001C3F")]
		[Cpp2IlInjected.Address(RVA = "0x4EF7D0", Offset = "0x4EE7D0", VA = "0x1804EF7D0", Slot = "110")]
		get
		{
			return default(bool);
		}
	}

	[Cpp2IlInjected.Token(Token = "0x17000263")]
	public override int MaxLocalPlayers
	{
		[Cpp2IlInjected.Token(Token = "0x6001C41")]
		[Cpp2IlInjected.Address(RVA = "0x5183C0", Offset = "0x5173C0", VA = "0x1805183C0", Slot = "108")]
		get
		{
			return default(int);
		}
	}

	[Cpp2IlInjected.Token(Token = "0x17000264")]
	public override ILobbyID CurrentLobbyID
	{
		[Cpp2IlInjected.Token(Token = "0x6001C42")]
		[Cpp2IlInjected.Address(RVA = "0x518410", Offset = "0x517410", VA = "0x180518410", Slot = "47")]
		get
		{
			return null;
		}
	}

	[Cpp2IlInjected.Token(Token = "0x17000265")]
	public override bool IsInLobby
	{
		[Cpp2IlInjected.Token(Token = "0x6001C43")]
		[Cpp2IlInjected.Address(RVA = "0x518470", Offset = "0x517470", VA = "0x180518470", Slot = "48")]
		get
		{
			return default(bool);
		}
	}

	[Cpp2IlInjected.Token(Token = "0x17000266")]
	public override bool IsLobbyHost
	{
		[Cpp2IlInjected.Token(Token = "0x6001C44")]
		[Cpp2IlInjected.Address(RVA = "0x5184D0", Offset = "0x5174D0", VA = "0x1805184D0", Slot = "49")]
		get
		{
			return default(bool);
		}
	}

	[Cpp2IlInjected.Token(Token = "0x17000267")]
	public override bool IsJoiningLobby
	{
		[Cpp2IlInjected.Token(Token = "0x6001C45")]
		[Cpp2IlInjected.Address(RVA = "0x518530", Offset = "0x517530", VA = "0x180518530", Slot = "50")]
		get
		{
			return default(bool);
		}
	}

	[Cpp2IlInjected.Token(Token = "0x17000268")]
	public override int TotalInLobby
	{
		[Cpp2IlInjected.Token(Token = "0x6001C46")]
		[Cpp2IlInjected.Address(RVA = "0x5185D0", Offset = "0x5175D0", VA = "0x1805185D0", Slot = "65")]
		get
		{
			return default(int);
		}
	}

	[Cpp2IlInjected.Token(Token = "0x17000269")]
	public override bool HasLobbyInvite
	{
		[Cpp2IlInjected.Token(Token = "0x6001C47")]
		[Cpp2IlInjected.Address(RVA = "0x518630", Offset = "0x517630", VA = "0x180518630", Slot = "68")]
		get
		{
			return default(bool);
		}
	}

	[Cpp2IlInjected.Token(Token = "0x6001C40")]
	[Cpp2IlInjected.Address(RVA = "0x4672A0", Offset = "0x4662A0", VA = "0x1804672A0", Slot = "98")]
	public override bool SetToUserImage(BaseUserInfo userInfo, Texture2D terxtureSetting)
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x6001C48")]
	[Cpp2IlInjected.Address(RVA = "0x518660", Offset = "0x517660", VA = "0x180518660")]
	public void Awake()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001C49")]
	[Cpp2IlInjected.Address(RVA = "0x518F00", Offset = "0x517F00", VA = "0x180518F00")]
	public void OnDisable()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001C4A")]
	[Cpp2IlInjected.Address(RVA = "0x518F60", Offset = "0x517F60", VA = "0x180518F60", Slot = "7")]
	public override void Shutdown()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001C4B")]
	[Cpp2IlInjected.Address(RVA = "0x519130", Offset = "0x518130", VA = "0x180519130")]
	private void OnInitializeComplete(TaskResult<bool> obj)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001C4C")]
	[Cpp2IlInjected.Address(RVA = "0x519700", Offset = "0x518700", VA = "0x180519700", Slot = "8")]
	public override void PlatformUpdate()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001C4D")]
	[Cpp2IlInjected.Address(RVA = "0x519800", Offset = "0x518800", VA = "0x180519800", Slot = "4")]
	public override PlatformKeys GetKey()
	{
		return default(PlatformKeys);
	}

	[Cpp2IlInjected.Token(Token = "0x6001C4E")]
	[Cpp2IlInjected.Address(RVA = "0x519890", Offset = "0x518890", VA = "0x180519890", Slot = "5")]
	public override BaseUserInfo GetUserBaseInfo()
	{
		return default(BaseUserInfo);
	}

	[Cpp2IlInjected.Token(Token = "0x6001C4F")]
	[Cpp2IlInjected.Address(RVA = "0x5199D0", Offset = "0x5189D0", VA = "0x1805199D0", Slot = "25")]
	public override string GetUserName()
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x6001C50")]
	[Cpp2IlInjected.Address(RVA = "0x519A20", Offset = "0x518A20", VA = "0x180519A20", Slot = "26")]
	public override string GetUserName(int controller)
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x6001C51")]
	[Cpp2IlInjected.Address(RVA = "0x519B00", Offset = "0x518B00", VA = "0x180519B00", Slot = "28")]
	public override void OpenUserProfile(BaseUserInfo userInfo)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001C52")]
	[Cpp2IlInjected.Address(RVA = "0x519C10", Offset = "0x518C10", VA = "0x180519C10", Slot = "109")]
	public override int UserLocalID(int controller)
	{
		return default(int);
	}

	[Cpp2IlInjected.Token(Token = "0x6001C53")]
	[Cpp2IlInjected.Address(RVA = "0x519C80", Offset = "0x518C80", VA = "0x180519C80", Slot = "30")]
	public override bool UserJoined(int controller)
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x6001C54")]
	[Cpp2IlInjected.Address(RVA = "0x519E00", Offset = "0x518E00", VA = "0x180519E00", Slot = "31")]
	public override void UserLeave(int controller)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001C55")]
	[Cpp2IlInjected.Address(RVA = "0x519E30", Offset = "0x518E30", VA = "0x180519E30", Slot = "32")]
	public override void ClearMainUser()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001C56")]
	[Cpp2IlInjected.Address(RVA = "0x519F90", Offset = "0x518F90", VA = "0x180519F90", Slot = "27")]
	public override OnlineID GetUserOnlineID(int controller)
	{
		return default(OnlineID);
	}

	[Cpp2IlInjected.Token(Token = "0x6001C57")]
	[Cpp2IlInjected.Address(RVA = "0x51A010", Offset = "0x519010", VA = "0x18051A010", Slot = "114")]
	public override void UpdateOnlinePermistion(int controller = -1)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001C58")]
	[Cpp2IlInjected.Address(RVA = "0x51A040", Offset = "0x519040", VA = "0x18051A040", Slot = "115")]
	public override TryOnlineResult TryToGoOnline(bool showMessage)
	{
		return default(TryOnlineResult);
	}

	[Cpp2IlInjected.Token(Token = "0x6001C59")]
	[Cpp2IlInjected.Address(RVA = "0x51A070", Offset = "0x519070", VA = "0x18051A070", Slot = "116")]
	public override TryOnlineResult TryToGoOnline(int controller, bool showMessage)
	{
		return default(TryOnlineResult);
	}

	[Cpp2IlInjected.Token(Token = "0x6001C5A")]
	[Cpp2IlInjected.Address(RVA = "0x51A0A0", Offset = "0x5190A0", VA = "0x18051A0A0", Slot = "117")]
	public override bool ShowOnlineFailReason(int controller)
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x6001C5B")]
	[Cpp2IlInjected.Address(RVA = "0x51A0D0", Offset = "0x5190D0", VA = "0x18051A0D0", Slot = "38")]
	public override void UnlockAchievement(string achievementName)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001C5C")]
	[Cpp2IlInjected.Address(RVA = "0x51A160", Offset = "0x519160", VA = "0x18051A160", Slot = "39")]
	public override bool IsAchievementUnlocked(string achievementName)
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x6001C5D")]
	[Cpp2IlInjected.Address(RVA = "0x51A1E0", Offset = "0x5191E0", VA = "0x18051A1E0", Slot = "13")]
	public override string[] Loaded()
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x6001C5E")]
	[Cpp2IlInjected.Address(RVA = "0x51A200", Offset = "0x519200", VA = "0x18051A200", Slot = "14")]
	public override int Loaded(string file)
	{
		return default(int);
	}

	[Cpp2IlInjected.Token(Token = "0x6001C5F")]
	[Cpp2IlInjected.Address(RVA = "0x51A220", Offset = "0x519220", VA = "0x18051A220", Slot = "15")]
	public override int Load(string file, byte[] data, bool copy = true, bool safe = true)
	{
		return default(int);
	}

	[Cpp2IlInjected.Token(Token = "0x6001C60")]
	[Cpp2IlInjected.Address(RVA = "0x51A250", Offset = "0x519250", VA = "0x18051A250", Slot = "16")]
	public override int Load(string file, string data, bool safe = true)
	{
		return default(int);
	}

	[Cpp2IlInjected.Token(Token = "0x6001C61")]
	[Cpp2IlInjected.Address(RVA = "0x51A280", Offset = "0x519280", VA = "0x18051A280", Slot = "17")]
	public override bool Save(string file, byte[] data, int size, bool copy = false, bool safe = true)
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x6001C62")]
	[Cpp2IlInjected.Address(RVA = "0x51A2C0", Offset = "0x5192C0", VA = "0x18051A2C0", Slot = "18")]
	public override bool Save(string file, string data, bool safe = true)
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x6001C63")]
	[Cpp2IlInjected.Address(RVA = "0x51A2F0", Offset = "0x5192F0", VA = "0x18051A2F0", Slot = "19")]
	public override void SendSavedData()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001C64")]
	[Cpp2IlInjected.Address(RVA = "0x51A310", Offset = "0x519310", VA = "0x18051A310", Slot = "20")]
	public override void LoadSavedData(string[] load)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001C65")]
	[Cpp2IlInjected.Address(RVA = "0x51A330", Offset = "0x519330", VA = "0x18051A330", Slot = "21")]
	public override void ForgetFile(string file)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001C66")]
	[Cpp2IlInjected.Address(RVA = "0x51A350", Offset = "0x519350", VA = "0x18051A350")]
	private void CheckUIEvent(bool obj)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001C67")]
	[Cpp2IlInjected.Address(RVA = "0x51A610", Offset = "0x519610", VA = "0x18051A610", Slot = "111")]
	public override bool ShowSystemMessageYESNO(string body, Action yesAction, Action noAction, [Optional] string yesMessage, [Optional] string noMessage)
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x6001C68")]
	[Cpp2IlInjected.Address(RVA = "0x51A8F0", Offset = "0x5198F0", VA = "0x18051A8F0", Slot = "112")]
	public override bool ShowSystemMessageOK(string body, Action action, [Optional] string okMessage)
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x6001C69")]
	[Cpp2IlInjected.Address(RVA = "0x51ABA0", Offset = "0x519BA0", VA = "0x18051ABA0", Slot = "103")]
	public override bool SendMessage(BaseUserInfo userInfo, PlatformMessageBase message, bool reliable)
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x6001C6A")]
	[Cpp2IlInjected.Address(RVA = "0x51ABF0", Offset = "0x519BF0", VA = "0x18051ABF0", Slot = "55")]
	public override void CreateLobby(LOBBY_TYPE lobbyType, uint maxSlots)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001C6B")]
	[Cpp2IlInjected.Address(RVA = "0x51AC10", Offset = "0x519C10", VA = "0x18051AC10", Slot = "56")]
	public override void LeaveLobby()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001C6C")]
	[Cpp2IlInjected.Address(RVA = "0x51AC30", Offset = "0x519C30", VA = "0x18051AC30", Slot = "57")]
	public override void JoinLobby(ILobbyID id)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001C6D")]
	[Cpp2IlInjected.Address(RVA = "0x51AC60", Offset = "0x519C60", VA = "0x18051AC60", Slot = "58")]
	public override void JoinLobbyViaCode(string joinCode)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001C6E")]
	[Cpp2IlInjected.Address(RVA = "0x51ACD0", Offset = "0x519CD0", VA = "0x18051ACD0", Slot = "64")]
	public override bool GetLobbyInfo(LobbyInformation lobbyInfo)
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x6001C6F")]
	[Cpp2IlInjected.Address(RVA = "0x51ADC0", Offset = "0x519DC0", VA = "0x18051ADC0", Slot = "66")]
	public override bool GetLobbyUser(OnlineID userID, BaseUserInfo userData)
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x6001C70")]
	[Cpp2IlInjected.Address(RVA = "0x51AF40", Offset = "0x519F40", VA = "0x18051AF40", Slot = "67")]
	public override bool LobbyKickUser(BaseUserInfo info)
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x6001C71")]
	[Cpp2IlInjected.Address(RVA = "0x51AF80", Offset = "0x519F80", VA = "0x18051AF80", Slot = "71")]
	public override bool ShowPlatformLobbyMenu()
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x6001C72")]
	[Cpp2IlInjected.Address(RVA = "0x51B0D0", Offset = "0x51A0D0", VA = "0x18051B0D0", Slot = "72")]
	public override bool SendLobbyMessage(BaseUserInfo userInfo, PlatformMessageBase message)
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x6001C73")]
	[Cpp2IlInjected.Address(RVA = "0x51B110", Offset = "0x51A110", VA = "0x18051B110", Slot = "73")]
	public override bool SendLobbyMessage(PlatformMessageBase message)
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x6001C74")]
	[Cpp2IlInjected.Address(RVA = "0x51B130", Offset = "0x51A130", VA = "0x18051B130", Slot = "74")]
	public override bool UserIsInLobby(BaseUserInfo user)
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x6001C75")]
	[Cpp2IlInjected.Address(RVA = "0x51B170", Offset = "0x51A170", VA = "0x18051B170", Slot = "75")]
	public override bool UserIsLobbyHost(BaseUserInfo user)
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x6001C76")]
	[Cpp2IlInjected.Address(RVA = "0x51B2E0", Offset = "0x51A2E0", VA = "0x18051B2E0", Slot = "63")]
	public override BaseUserInfo LobbyHost()
	{
		return default(BaseUserInfo);
	}

	[Cpp2IlInjected.Token(Token = "0x6001C77")]
	[Cpp2IlInjected.Address(RVA = "0x51B320", Offset = "0x51A320", VA = "0x18051B320", Slot = "124")]
	public override bool IsNetworkAvailable()
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x6001C78")]
	[Cpp2IlInjected.Address(RVA = "0x51B390", Offset = "0x51A390", VA = "0x18051B390", Slot = "99")]
	public override void JoinGameServer(ServerInfo info)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001C79")]
	[Cpp2IlInjected.Address(RVA = "0x51B3C0", Offset = "0x51A3C0", VA = "0x18051B3C0", Slot = "100")]
	public override void UpdateGameServer(ServerInfo info)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001C7A")]
	[Cpp2IlInjected.Address(RVA = "0x51B3F0", Offset = "0x51A3F0", VA = "0x18051B3F0", Slot = "101")]
	public override void SetPlayedWith(BaseUserInfo userInfo)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001C7B")]
	[Cpp2IlInjected.Address(RVA = "0x51B4B0", Offset = "0x51A4B0", VA = "0x18051B4B0")]
	public CStoCorePlatform()
	{
	}
}

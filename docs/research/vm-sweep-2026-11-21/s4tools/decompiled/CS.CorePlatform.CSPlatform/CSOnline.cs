using System.Collections.Generic;
using System.Runtime.InteropServices;
using CS.CorePlatform.Utils.Data;
using Coatsink.Platform;
using Coatsink.Platform.Systems.Online;
using Coatsink.Platform.Systems.User;
using Coatsink.Platform.Utils;
using Cpp2IlInjected;

namespace CS.CorePlatform.CSPlatform;

[Cpp2IlInjected.Token(Token = "0x20004EE")]
public class CSOnline
{
	[Cpp2IlInjected.Token(Token = "0x20004EF")]
	private struct MessageQueue
	{
		[Cpp2IlInjected.FieldOffset(Offset = "0x0")]
		[Cpp2IlInjected.Token(Token = "0x40019A6")]
		public UserInfo target;

		[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
		[Cpp2IlInjected.Token(Token = "0x40019A7")]
		public byte[] message;

		[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
		[Cpp2IlInjected.Token(Token = "0x40019A8")]
		public uint size;

		[Cpp2IlInjected.Token(Token = "0x6001C00")]
		[Cpp2IlInjected.Address(RVA = "0x513470", Offset = "0x512470", VA = "0x180513470")]
		public MessageQueue(UserInfo target, byte[] message, uint size)
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x400198E")]
	private static int MAX_RECONNECTS;

	[Cpp2IlInjected.Token(Token = "0x400198F")]
	private static int MAX_RESEND_TRY;

	[Cpp2IlInjected.Token(Token = "0x4001990")]
	public static string JOINED_FOR_NONE_INITIAL_USERID;

	[Cpp2IlInjected.Token(Token = "0x4001991")]
	private const Debug.Level MESSAGE_LOG_LEVEL_INFO = Debug.Level.INFO | Debug.Level.SPAM;

	[Cpp2IlInjected.Token(Token = "0x4001992")]
	private const Debug.Level MESSAGE_LOG_LEVEL_WARN = Debug.Level.WARNING | Debug.Level.SPAM;

	[Cpp2IlInjected.Token(Token = "0x4001993")]
	private const Debug.Level MESSAGE_LOG_LEVEL_ERRO = Debug.Level.ERROR | Debug.Level.SPAM;

	[Cpp2IlInjected.Token(Token = "0x4001994")]
	private const Debug.Level MESSAGE_LOG_LEVEL_ERRO_RETRYFAIL = Debug.Level.ERROR | Debug.Level.DEEP;

	[Cpp2IlInjected.FieldOffset(Offset = "0x10")]
	[Cpp2IlInjected.Token(Token = "0x4001995")]
	private int _connectionTrys;

	[Cpp2IlInjected.FieldOffset(Offset = "0x14")]
	[Cpp2IlInjected.Token(Token = "0x4001996")]
	private int _sendTry;

	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x4001997")]
	private int skipCounter;

	[Cpp2IlInjected.FieldOffset(Offset = "0x1C")]
	[Cpp2IlInjected.Token(Token = "0x4001998")]
	private int eventCounter;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x4001999")]
	private List<UserInfo> lobbyStatusCache;

	[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
	[Cpp2IlInjected.Token(Token = "0x400199A")]
	private List<BaseUserInfo> _lobbyUsers;

	[Cpp2IlInjected.FieldOffset(Offset = "0x30")]
	[Cpp2IlInjected.Token(Token = "0x400199B")]
	private BaseUserInfo _host;

	[Cpp2IlInjected.FieldOffset(Offset = "0x60")]
	[Cpp2IlInjected.Token(Token = "0x400199C")]
	private BaseUserInfo _localInfo;

	[Cpp2IlInjected.FieldOffset(Offset = "0x90")]
	[Cpp2IlInjected.Token(Token = "0x400199D")]
	private PlatformMessageBase _kickMessage;

	[Cpp2IlInjected.FieldOffset(Offset = "0x98")]
	[Cpp2IlInjected.Token(Token = "0x400199E")]
	private LocalID _wantedUser;

	[Cpp2IlInjected.FieldOffset(Offset = "0xA0")]
	[Cpp2IlInjected.Token(Token = "0x400199F")]
	private ILobbyID _wantedLobby;

	[Cpp2IlInjected.FieldOffset(Offset = "0xA8")]
	[Cpp2IlInjected.Token(Token = "0x40019A0")]
	private TaskResult<ILobby> _inviteQueue;

	[Cpp2IlInjected.FieldOffset(Offset = "0xB0")]
	[Cpp2IlInjected.Token(Token = "0x40019A1")]
	private CSUserEvents _userEvents;

	[Cpp2IlInjected.FieldOffset(Offset = "0xB8")]
	[Cpp2IlInjected.Token(Token = "0x40019A2")]
	private ITaskResult _currentTask;

	[Cpp2IlInjected.FieldOffset(Offset = "0xC0")]
	[Cpp2IlInjected.Token(Token = "0x40019A3")]
	private ILobby _currentLobby;

	[Cpp2IlInjected.FieldOffset(Offset = "0xC8")]
	[Cpp2IlInjected.Token(Token = "0x40019A4")]
	private object _sendLocker;

	[Cpp2IlInjected.FieldOffset(Offset = "0xD0")]
	[Cpp2IlInjected.Token(Token = "0x40019A5")]
	private Queue<MessageQueue> _waitingMessages;

	[Cpp2IlInjected.Token(Token = "0x1700024C")]
	public ILobbyID CurrentLobbyID
	{
		[Cpp2IlInjected.Token(Token = "0x6001BD5")]
		[Cpp2IlInjected.Address(RVA = "0x50AD90", Offset = "0x509D90", VA = "0x18050AD90")]
		get
		{
			return null;
		}
	}

	[Cpp2IlInjected.Token(Token = "0x1700024D")]
	public bool IsInLobby
	{
		[Cpp2IlInjected.Token(Token = "0x6001BD6")]
		[Cpp2IlInjected.Address(RVA = "0x50ADE0", Offset = "0x509DE0", VA = "0x18050ADE0")]
		get
		{
			return default(bool);
		}
	}

	[Cpp2IlInjected.Token(Token = "0x1700024E")]
	public bool IsLobbyHost
	{
		[Cpp2IlInjected.Token(Token = "0x6001BD7")]
		[Cpp2IlInjected.Address(RVA = "0x50AE30", Offset = "0x509E30", VA = "0x18050AE30")]
		get
		{
			return default(bool);
		}
	}

	[Cpp2IlInjected.Token(Token = "0x1700024F")]
	public bool IsJoiningLobby
	{
		[Cpp2IlInjected.Token(Token = "0x6001BD8")]
		[Cpp2IlInjected.Address(RVA = "0x50AE80", Offset = "0x509E80", VA = "0x18050AE80")]
		get
		{
			return default(bool);
		}
	}

	[Cpp2IlInjected.Token(Token = "0x17000250")]
	public bool HasLobbyInvite
	{
		[Cpp2IlInjected.Token(Token = "0x6001BD9")]
		[Cpp2IlInjected.Address(RVA = "0x50AF10", Offset = "0x509F10", VA = "0x18050AF10")]
		get
		{
			return default(bool);
		}
	}

	[Cpp2IlInjected.Token(Token = "0x17000251")]
	public int TotalInLobby
	{
		[Cpp2IlInjected.Token(Token = "0x6001BDA")]
		[Cpp2IlInjected.Address(RVA = "0x50AF20", Offset = "0x509F20", VA = "0x18050AF20")]
		get
		{
			return default(int);
		}
	}

	[Cpp2IlInjected.Token(Token = "0x17000252")]
	private ILobby CurrentLobby
	{
		[Cpp2IlInjected.Token(Token = "0x6001BDB")]
		[Cpp2IlInjected.Address(RVA = "0x50AF70", Offset = "0x509F70", VA = "0x18050AF70")]
		get
		{
			return null;
		}
		[Cpp2IlInjected.Token(Token = "0x6001BDC")]
		[Cpp2IlInjected.Address(RVA = "0x50AF80", Offset = "0x509F80", VA = "0x18050AF80")]
		set
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x6001BDD")]
	[Cpp2IlInjected.Address(RVA = "0x50BA10", Offset = "0x50AA10", VA = "0x18050BA10")]
	public CSOnline(CSUserEvents userEvents)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001BDE")]
	[Cpp2IlInjected.Address(RVA = "0x50BFC0", Offset = "0x50AFC0", VA = "0x18050BFC0", Slot = "1")]
	~CSOnline()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001BDF")]
	[Cpp2IlInjected.Address(RVA = "0x50C460", Offset = "0x50B460", VA = "0x18050C460")]
	public void OnlineUpdate()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001BE0")]
	[Cpp2IlInjected.Address(RVA = "0x50C4B0", Offset = "0x50B4B0", VA = "0x18050C4B0")]
	private void OnUserLeft(ILobby lobby, UserInfo user)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001BE1")]
	[Cpp2IlInjected.Address(RVA = "0x50C900", Offset = "0x50B900", VA = "0x18050C900")]
	private void OnUserJoin(ILobby lobby, UserInfo user)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001BE2")]
	[Cpp2IlInjected.Address(RVA = "0x50CBD0", Offset = "0x50BBD0", VA = "0x18050CBD0")]
	private void OnLobbyClosed(ILobby lobby, ILobbyID lobbyId)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001BE3")]
	[Cpp2IlInjected.Address(RVA = "0x50CD90", Offset = "0x50BD90", VA = "0x18050CD90")]
	private void OnHostChanged(ILobby lobby, UserInfo user)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001BE4")]
	[Cpp2IlInjected.Address(RVA = "0x50D220", Offset = "0x50C220", VA = "0x18050D220")]
	public void CheckForStartupInvite()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001BE5")]
	[Cpp2IlInjected.Address(RVA = "0x50D580", Offset = "0x50C580", VA = "0x18050D580")]
	public void CheckSetup()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001BE6")]
	[Cpp2IlInjected.Address(RVA = "0x50DE60", Offset = "0x50CE60", VA = "0x18050DE60")]
	private void OnInviteAccepted(LocalID wantedUser, ILobbyID lobbyId)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001BE7")]
	[Cpp2IlInjected.Address(RVA = "0x50DFB0", Offset = "0x50CFB0", VA = "0x18050DFB0")]
	private void OnPlatformWantsLobbyCreated(LocalID arg1, TaskResult<ILobby> arg2)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001BE8")]
	[Cpp2IlInjected.Address(RVA = "0x50E100", Offset = "0x50D100", VA = "0x18050E100")]
	public void CreateLobby(LOBBY_TYPE lobbyType, uint maxSlots)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001BE9")]
	[Cpp2IlInjected.Address(RVA = "0x50E460", Offset = "0x50D460", VA = "0x18050E460")]
	private void OnCreatedLobby(TaskResult<ILobby> obj)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001BEA")]
	[Cpp2IlInjected.Address(RVA = "0x50E7E0", Offset = "0x50D7E0", VA = "0x18050E7E0")]
	public void JoinLobby(ILobbyID id, [Optional] string joinCode)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001BEB")]
	[Cpp2IlInjected.Address(RVA = "0x50EAC0", Offset = "0x50DAC0", VA = "0x18050EAC0")]
	private void OnJoinedLobby(TaskResult<ILobby> obj)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001BEC")]
	[Cpp2IlInjected.Address(RVA = "0x50EF50", Offset = "0x50DF50", VA = "0x18050EF50")]
	public void LeaveLobby()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001BED")]
	[Cpp2IlInjected.Address(RVA = "0x50F2F0", Offset = "0x50E2F0", VA = "0x18050F2F0")]
	public bool UserIsInLobby(BaseUserInfo user)
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x6001BEE")]
	[Cpp2IlInjected.Address(RVA = "0x50F3D0", Offset = "0x50E3D0", VA = "0x18050F3D0")]
	public bool UserIsLobbyHost(BaseUserInfo user)
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x6001BEF")]
	[Cpp2IlInjected.Address(RVA = "0x50F550", Offset = "0x50E550", VA = "0x18050F550")]
	public BaseUserInfo LobbyHost()
	{
		return default(BaseUserInfo);
	}

	[Cpp2IlInjected.Token(Token = "0x6001BF0")]
	[Cpp2IlInjected.Address(RVA = "0x50F570", Offset = "0x50E570", VA = "0x18050F570")]
	public bool GetLobbyInfo(LobbyInformation lobbyInfo)
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x6001BF1")]
	[Cpp2IlInjected.Address(RVA = "0x50F660", Offset = "0x50E660", VA = "0x18050F660")]
	public bool GetLobbyUser(int index, BaseUserInfo userData)
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x6001BF2")]
	[Cpp2IlInjected.Address(RVA = "0x50F740", Offset = "0x50E740", VA = "0x18050F740")]
	public bool GetLobbyUser(OnlineID userID, BaseUserInfo userData)
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x6001BF3")]
	[Cpp2IlInjected.Address(RVA = "0x50F8C0", Offset = "0x50E8C0", VA = "0x18050F8C0")]
	public bool LobbyKickUser(BaseUserInfo info)
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x6001BF4")]
	[Cpp2IlInjected.Address(RVA = "0x50FA10", Offset = "0x50EA10", VA = "0x18050FA10")]
	public bool ShowPlatformLobbyMenu()
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x6001BF5")]
	[Cpp2IlInjected.Address(RVA = "0x50FB40", Offset = "0x50EB40", VA = "0x18050FB40")]
	public bool KickUser(BaseUserInfo info)
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x6001BF6")]
	[Cpp2IlInjected.Address(RVA = "0x50FB80", Offset = "0x50EB80", VA = "0x18050FB80")]
	public void UseBeenKickedMessage(UserInfo senderID)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001BF7")]
	[Cpp2IlInjected.Address(RVA = "0x50FDF0", Offset = "0x50EDF0", VA = "0x18050FDF0")]
	public bool UserIsInLobby(UserInfo userID, BaseUserInfo user)
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x6001BF8")]
	[Cpp2IlInjected.Address(RVA = "0x50FF60", Offset = "0x50EF60", VA = "0x18050FF60")]
	public bool SendLobbyMessage(BaseUserInfo userInfo, PlatformMessageBase message)
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x6001BF9")]
	[Cpp2IlInjected.Address(RVA = "0x511180", Offset = "0x510180", VA = "0x180511180")]
	public bool SendLobbyMessage(PlatformMessageBase message)
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x6001BFA")]
	[Cpp2IlInjected.Address(RVA = "0x511D80", Offset = "0x510D80", VA = "0x180511D80")]
	private void SendRawMessage(UserInfo cSInfo, PlatformMessageBase message, bool v)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001BFB")]
	[Cpp2IlInjected.Address(RVA = "0x511EE0", Offset = "0x510EE0", VA = "0x180511EE0")]
	public string LobbyStatus()
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x6001BFC")]
	[Cpp2IlInjected.Address(RVA = "0x512DC0", Offset = "0x511DC0", VA = "0x180512DC0")]
	private BaseUserInfo GetExistingUserDetailsInLobby(UserInfo userInfo)
	{
		return default(BaseUserInfo);
	}

	[Cpp2IlInjected.Token(Token = "0x6001BFD")]
	[Cpp2IlInjected.Address(RVA = "0x512F70", Offset = "0x511F70", VA = "0x180512F70")]
	private BaseUserInfo GetNewUserDetailsInLobby(UserInfo userInfo)
	{
		return default(BaseUserInfo);
	}
}

using System.Collections.Generic;
using CS.CorePlatform;
using Coatsink.Platform.Systems.User;
using Cpp2IlInjected;
using GB.Platform.Lobby.Messages;

namespace GB.Platform.Lobby;

[Cpp2IlInjected.Token(Token = "0x200055F")]
public class LobbyColourLocker : LobbyPart
{
	[Cpp2IlInjected.Token(Token = "0x2000560")]
	public class ColourLock
	{
		[Cpp2IlInjected.FieldOffset(Offset = "0x10")]
		[Cpp2IlInjected.Token(Token = "0x4001BEE")]
		private BaseUserInfo _user;

		[Cpp2IlInjected.FieldOffset(Offset = "0x40")]
		[Cpp2IlInjected.Token(Token = "0x4001BEF")]
		private int _controllerID;

		[Cpp2IlInjected.Token(Token = "0x170002AE")]
		public BaseUserInfo User
		{
			[Cpp2IlInjected.Token(Token = "0x6001F27")]
			[Cpp2IlInjected.Address(RVA = "0x573300", Offset = "0x572300", VA = "0x180573300")]
			get
			{
				return default(BaseUserInfo);
			}
		}

		[Cpp2IlInjected.Token(Token = "0x170002AF")]
		public int Controller
		{
			[Cpp2IlInjected.Token(Token = "0x6001F28")]
			[Cpp2IlInjected.Address(RVA = "0x4BC950", Offset = "0x4BB950", VA = "0x1804BC950")]
			get
			{
				return default(int);
			}
		}

		[Cpp2IlInjected.Token(Token = "0x170002B0")]
		public bool Locked
		{
			[Cpp2IlInjected.Token(Token = "0x6001F29")]
			[Cpp2IlInjected.Address(RVA = "0x573320", Offset = "0x572320", VA = "0x180573320")]
			get
			{
				return default(bool);
			}
		}

		[Cpp2IlInjected.Token(Token = "0x6001F26")]
		[Cpp2IlInjected.Address(RVA = "0x5732D0", Offset = "0x5722D0", VA = "0x1805732D0")]
		public ColourLock()
		{
		}

		[Cpp2IlInjected.Token(Token = "0x6001F2A")]
		[Cpp2IlInjected.Address(RVA = "0x573330", Offset = "0x572330", VA = "0x180573330")]
		public void Lock(BaseUserInfo user, int controller)
		{
		}

		[Cpp2IlInjected.Token(Token = "0x6001F2B")]
		[Cpp2IlInjected.Address(RVA = "0x5732D0", Offset = "0x5722D0", VA = "0x1805732D0")]
		public void Unlock()
		{
		}

		[Cpp2IlInjected.Token(Token = "0x6001F2C")]
		[Cpp2IlInjected.Address(RVA = "0x573350", Offset = "0x572350", VA = "0x180573350")]
		public bool LockedTo(BaseUserInfo user, int controller)
		{
			return default(bool);
		}

		[Cpp2IlInjected.Token(Token = "0x6001F2D")]
		[Cpp2IlInjected.Address(RVA = "0x573410", Offset = "0x572410", VA = "0x180573410")]
		public bool Copy(ColourLock target)
		{
			return default(bool);
		}
	}

	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x4001BE7")]
	private BasePlatformManager _managerCache;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x4001BE8")]
	private List<ColourLock> _colourLocks;

	[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
	[Cpp2IlInjected.Token(Token = "0x4001BE9")]
	private int _totalFreeColours;

	[Cpp2IlInjected.FieldOffset(Offset = "0x30")]
	[Cpp2IlInjected.Token(Token = "0x4001BEA")]
	private ColourChangeRequestMsg _messageRequest;

	[Cpp2IlInjected.FieldOffset(Offset = "0x38")]
	[Cpp2IlInjected.Token(Token = "0x4001BEB")]
	private ColourChangeRequestMsg _messageAssign;

	[Cpp2IlInjected.FieldOffset(Offset = "0x40")]
	[Cpp2IlInjected.Token(Token = "0x4001BEC")]
	private ColourUpdateMessage _messageUpdate;

	[Cpp2IlInjected.FieldOffset(Offset = "0x48")]
	[Cpp2IlInjected.Token(Token = "0x4001BED")]
	private bool _drawInspectorToggleVal;

	[Cpp2IlInjected.Token(Token = "0x6001F0E")]
	[Cpp2IlInjected.Address(RVA = "0x570480", Offset = "0x56F480", VA = "0x180570480")]
	private void Awake()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001F0F")]
	[Cpp2IlInjected.Address(RVA = "0x570780", Offset = "0x56F780", VA = "0x180570780", Slot = "4")]
	public override void ClearData()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001F10")]
	[Cpp2IlInjected.Address(RVA = "0x570790", Offset = "0x56F790", VA = "0x180570790")]
	private void OnDestroy()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001F11")]
	[Cpp2IlInjected.Address(RVA = "0x570A30", Offset = "0x56FA30", VA = "0x180570A30")]
	private void Start()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001F12")]
	[Cpp2IlInjected.Address(RVA = "0x570C00", Offset = "0x56FC00", VA = "0x180570C00")]
	private void CreateColourLocks()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001F13")]
	[Cpp2IlInjected.Address(RVA = "0x570D70", Offset = "0x56FD70", VA = "0x180570D70")]
	private void OnMeJoinSendColorRequest(int controller)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001F14")]
	[Cpp2IlInjected.Address(RVA = "0x570EC0", Offset = "0x56FEC0", VA = "0x180570EC0")]
	private void ClearUserLock(BaseUserInfo info)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001F15")]
	[Cpp2IlInjected.Address(RVA = "0x571120", Offset = "0x570120", VA = "0x180571120")]
	private void ClearLocks()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001F16")]
	[Cpp2IlInjected.Address(RVA = "0x5711F0", Offset = "0x5701F0", VA = "0x1805711F0")]
	private void ColourChanged(BaseUserInfo arg1, ColourChangeRequestMsg arg2)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001F17")]
	[Cpp2IlInjected.Address(RVA = "0x571480", Offset = "0x570480", VA = "0x180571480")]
	private void RecievedColourRequest(BaseUserInfo arg1, ColourChangeRequestMsg arg2)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001F18")]
	[Cpp2IlInjected.Address(RVA = "0x5715E0", Offset = "0x5705E0", VA = "0x1805715E0")]
	public int ManualAssignColour(BaseUserInfo user, int controller, int colour)
	{
		return default(int);
	}

	[Cpp2IlInjected.Token(Token = "0x6001F19")]
	[Cpp2IlInjected.Address(RVA = "0x571790", Offset = "0x570790", VA = "0x180571790")]
	private void OnAllawanceChange(BaseUserInfo user, int arg2, bool arg3, OnlineID id)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001F1A")]
	[Cpp2IlInjected.Address(RVA = "0x571A10", Offset = "0x570A10", VA = "0x180571A10")]
	private void ColourUpdate(BaseUserInfo arg1, ColourUpdateMessage arg2)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001F1B")]
	[Cpp2IlInjected.Address(RVA = "0x571B80", Offset = "0x570B80", VA = "0x180571B80")]
	private void SendAllLocks(BaseUserInfo arg1, int arg2)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001F1C")]
	[Cpp2IlInjected.Address(RVA = "0x571C00", Offset = "0x570C00", VA = "0x180571C00")]
	public int GetCurrentColour(BaseUserInfo user, int controllerID)
	{
		return default(int);
	}

	[Cpp2IlInjected.Token(Token = "0x6001F1D")]
	[Cpp2IlInjected.Address(RVA = "0x571D80", Offset = "0x570D80", VA = "0x180571D80")]
	public int GetRandomColour(bool freeonly, int fallback)
	{
		return default(int);
	}

	[Cpp2IlInjected.Token(Token = "0x6001F1E")]
	[Cpp2IlInjected.Address(RVA = "0x571F50", Offset = "0x570F50", VA = "0x180571F50")]
	public int GetNextColour(int start, int change)
	{
		return default(int);
	}

	[Cpp2IlInjected.Token(Token = "0x6001F1F")]
	[Cpp2IlInjected.Address(RVA = "0x572030", Offset = "0x571030", VA = "0x180572030")]
	public bool RequestColour(int controller, int colourID)
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x6001F20")]
	[Cpp2IlInjected.Address(RVA = "0x572140", Offset = "0x571140", VA = "0x180572140")]
	public void RequestNextColour(int controller, int change)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001F21")]
	[Cpp2IlInjected.Address(RVA = "0x572250", Offset = "0x571250", VA = "0x180572250")]
	public void RequestFree(int controller)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001F22")]
	[Cpp2IlInjected.Address(RVA = "0x572340", Offset = "0x571340", VA = "0x180572340")]
	private void ForceColourChanged(int controllerID, ColourChangeRequestMsg.ColourChange change, int colourIndex)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001F23")]
	[Cpp2IlInjected.Address(RVA = "0x572570", Offset = "0x571570", VA = "0x180572570")]
	public void ForceColourRequest(int controllerID, ColourChangeRequestMsg.ColourChange change, int param1)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001F24")]
	[Cpp2IlInjected.Address(RVA = "0x5726E0", Offset = "0x5716E0", VA = "0x1805726E0", Slot = "5")]
	public override void DrawInspector()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001F25")]
	[Cpp2IlInjected.Address(RVA = "0x573010", Offset = "0x572010", VA = "0x180573010")]
	public LobbyColourLocker()
	{
	}
}

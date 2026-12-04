using System.Collections.Generic;
using Coatsink.Platform;
using Coatsink.Platform.Systems.User;
using Cpp2IlInjected;

namespace CS.CorePlatform.CSPlatform;

[Cpp2IlInjected.Token(Token = "0x2000500")]
public abstract class CSUserEvents
{
	[Cpp2IlInjected.Token(Token = "0x2000501")]
	protected class UserCarrier
	{
		[Cpp2IlInjected.FieldOffset(Offset = "0x10")]
		[Cpp2IlInjected.Token(Token = "0x40019D0")]
		public bool checking;

		[Cpp2IlInjected.FieldOffset(Offset = "0x14")]
		[Cpp2IlInjected.Token(Token = "0x40019D1")]
		public int controller;

		[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
		[Cpp2IlInjected.Token(Token = "0x40019D2")]
		public TryOnlineResult state;

		[Cpp2IlInjected.Token(Token = "0x6001C8C")]
		[Cpp2IlInjected.Address(RVA = "0x51C3D0", Offset = "0x51B3D0", VA = "0x18051C3D0")]
		public UserCarrier()
		{
		}
	}

	[Cpp2IlInjected.FieldOffset(Offset = "0x10")]
	[Cpp2IlInjected.Token(Token = "0x40019CC")]
	protected Dictionary<LocalID, UserCarrier> _users;

	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x40019CD")]
	protected ITaskResult _currentTask;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x40019CE")]
	protected bool _signingIn;

	[Cpp2IlInjected.FieldOffset(Offset = "0x24")]
	[Cpp2IlInjected.Token(Token = "0x40019CF")]
	protected LocalID _cachedMain;

	[Cpp2IlInjected.Token(Token = "0x1700026A")]
	protected bool CurrentlyWorking
	{
		[Cpp2IlInjected.Token(Token = "0x6001C7C")]
		[Cpp2IlInjected.Address(RVA = "0x51B500", Offset = "0x51A500", VA = "0x18051B500")]
		get
		{
			return default(bool);
		}
	}

	[Cpp2IlInjected.Token(Token = "0x6001C7D")]
	[Cpp2IlInjected.Address(RVA = "0x51B520", Offset = "0x51A520", VA = "0x18051B520")]
	public CSUserEvents()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001C7E")]
	[Cpp2IlInjected.Address(RVA = "0x51B7D0", Offset = "0x51A7D0", VA = "0x18051B7D0")]
	protected void OnPrimaryLost(LocalID obj)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001C7F")]
	[Cpp2IlInjected.Address(RVA = "0x51BA00", Offset = "0x51AA00", VA = "0x18051BA00", Slot = "4")]
	protected virtual void OnUserLeft(LocalID obj)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001C80")]
	[Cpp2IlInjected.Address(RVA = "0x51BCB0", Offset = "0x51ACB0", VA = "0x18051BCB0", Slot = "1")]
	~CSUserEvents()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001C81")]
	[Cpp2IlInjected.Address(Slot = "5")]
	public abstract void ClearMain();

	[Cpp2IlInjected.Token(Token = "0x6001C82")]
	[Cpp2IlInjected.Address(Slot = "6")]
	public abstract bool UserJoined(int controller);

	[Cpp2IlInjected.Token(Token = "0x6001C83")]
	[Cpp2IlInjected.Address(Slot = "7")]
	public abstract void UserLeave(int controller);

	[Cpp2IlInjected.Token(Token = "0x6001C84")]
	[Cpp2IlInjected.Address(Slot = "8")]
	public abstract void UpdateOnlinePermistion(int controller = -1);

	[Cpp2IlInjected.Token(Token = "0x6001C85")]
	[Cpp2IlInjected.Address(Slot = "9")]
	public abstract TryOnlineResult TryToGoOnline(bool showMessage);

	[Cpp2IlInjected.Token(Token = "0x6001C86")]
	[Cpp2IlInjected.Address(Slot = "10")]
	public abstract TryOnlineResult TryToGoOnline(int controller, bool showMessage);

	[Cpp2IlInjected.Token(Token = "0x6001C87")]
	[Cpp2IlInjected.Address(Slot = "11")]
	public abstract bool ShowOnlineFailReason(int controller);

	[Cpp2IlInjected.Token(Token = "0x6001C88")]
	[Cpp2IlInjected.Address(Slot = "12")]
	public abstract void OnAllowedComplete(TaskResult<LocalID, bool> obj);

	[Cpp2IlInjected.Token(Token = "0x6001C89")]
	[Cpp2IlInjected.Address(RVA = "0x51BF10", Offset = "0x51AF10", VA = "0x18051BF10")]
	public TaskResult<LocalID, bool> CheckMainUser(bool showmessage = false)
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x6001C8A")]
	[Cpp2IlInjected.Address(RVA = "0x51C1C0", Offset = "0x51B1C0", VA = "0x18051C1C0", Slot = "13")]
	public virtual void SetPlayedWith(UserInfo userInfo)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001C8B")]
	[Cpp2IlInjected.Address(Slot = "14")]
	public abstract string DebugDataInfo();
}

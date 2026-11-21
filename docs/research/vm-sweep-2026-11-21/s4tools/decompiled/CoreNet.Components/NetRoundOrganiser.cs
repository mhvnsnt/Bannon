using System;
using Cpp2IlInjected;
using UnityEngine;

namespace CoreNet.Components;

[Cpp2IlInjected.Token(Token = "0x20003F1")]
public abstract class NetRoundOrganiser : NetComponent
{
	[Cpp2IlInjected.Token(Token = "0x40015B1")]
	protected static NetRoundOrganiser _instance;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x40015B2")]
	protected bool isRestarting;

	[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
	[Cpp2IlInjected.Token(Token = "0x40015B3")]
	public Action OnServerClientsLoaded;

	[Cpp2IlInjected.FieldOffset(Offset = "0x30")]
	[Cpp2IlInjected.Token(Token = "0x40015B4")]
	public Action OnGameSetup;

	[Cpp2IlInjected.FieldOffset(Offset = "0x38")]
	[Cpp2IlInjected.Token(Token = "0x40015B5")]
	public Action OnGameStart;

	[Cpp2IlInjected.FieldOffset(Offset = "0x40")]
	[Cpp2IlInjected.Token(Token = "0x40015B6")]
	public Action OnGameEnded;

	[Cpp2IlInjected.FieldOffset(Offset = "0x48")]
	[Cpp2IlInjected.Token(Token = "0x40015B7")]
	public Action OnPostGameEnded;

	[Cpp2IlInjected.FieldOffset(Offset = "0x50")]
	[Cpp2IlInjected.Token(Token = "0x40015B8")]
	public Action OnPreLevelLoad;

	[Cpp2IlInjected.FieldOffset(Offset = "0x58")]
	[Cpp2IlInjected.Token(Token = "0x40015B9")]
	public Action OnClientJoined;

	[Cpp2IlInjected.Token(Token = "0x170001A8")]
	public static NetRoundOrganiser Instance
	{
		[Cpp2IlInjected.Token(Token = "0x600151A")]
		[Cpp2IlInjected.Address(RVA = "0x4972D0", Offset = "0x4962D0", VA = "0x1804972D0")]
		get
		{
			return null;
		}
	}

	[Cpp2IlInjected.Token(Token = "0x600151B")]
	[Cpp2IlInjected.Address(RVA = "0x4975E0", Offset = "0x4965E0", VA = "0x1804975E0")]
	[RuntimeInitializeOnLoadMethod(RuntimeInitializeLoadType.SubsystemRegistration)]
	private static void ResetStatics()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600151C")]
	[Cpp2IlInjected.Address(RVA = "0x497620", Offset = "0x496620", VA = "0x180497620")]
	protected void FlushAllEvents()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600151D")]
	[Cpp2IlInjected.Address(RVA = "0x497650", Offset = "0x496650", VA = "0x180497650")]
	public void InvokeOnServerClientsLoaded()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600151E")]
	[Cpp2IlInjected.Address(RVA = "0x4976A0", Offset = "0x4966A0", VA = "0x1804976A0")]
	public void InvokeOnGameSetup()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600151F")]
	[Cpp2IlInjected.Address(RVA = "0x4976F0", Offset = "0x4966F0", VA = "0x1804976F0")]
	public void InvokeOnGameStart()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001520")]
	[Cpp2IlInjected.Address(RVA = "0x497740", Offset = "0x496740", VA = "0x180497740")]
	public void InvokeOnGameEnded()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001521")]
	[Cpp2IlInjected.Address(RVA = "0x497790", Offset = "0x496790", VA = "0x180497790")]
	public void InvokeOnPostGameEnded()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001522")]
	[Cpp2IlInjected.Address(RVA = "0x4977E0", Offset = "0x4967E0", VA = "0x1804977E0")]
	public void InvokeOnPreLevelLoad()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001523")]
	[Cpp2IlInjected.Address(RVA = "0x497830", Offset = "0x496830", VA = "0x180497830")]
	public void InvokeOnClientJoined()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001524")]
	[Cpp2IlInjected.Address(RVA = "0x497880", Offset = "0x496880", VA = "0x180497880")]
	public void RestartRound()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001525")]
	[Cpp2IlInjected.Address(RVA = "0x497900", Offset = "0x496900", VA = "0x180497900")]
	public bool IsRestartingRound()
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x6001526")]
	[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40")]
	private void NetLog(string logMessage)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001527")]
	[Cpp2IlInjected.Address(RVA = "0x368500", Offset = "0x367500", VA = "0x180368500")]
	protected NetRoundOrganiser()
	{
	}
}

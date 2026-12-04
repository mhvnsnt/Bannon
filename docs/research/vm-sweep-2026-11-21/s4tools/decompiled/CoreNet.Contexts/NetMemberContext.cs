using System.Collections.Generic;
using CoreNet.Objects;
using Cpp2IlInjected;
using UnityEngine;

namespace CoreNet.Contexts;

[Cpp2IlInjected.Token(Token = "0x20003EE")]
public static class NetMemberContext
{
	[Cpp2IlInjected.Token(Token = "0x40015AA")]
	private static Dictionary<int, NetPlayer> _Players;

	[Cpp2IlInjected.Token(Token = "0x40015AB")]
	private static string _LastConnectedServerPassword;

	[Cpp2IlInjected.Token(Token = "0x40015AC")]
	public static bool UserAwareOfDisconnection;

	[Cpp2IlInjected.Token(Token = "0x40015AD")]
	public static bool LocalHostedGame;

	[Cpp2IlInjected.Token(Token = "0x170001A6")]
	public static int PlayerCount
	{
		[Cpp2IlInjected.Token(Token = "0x600150B")]
		[Cpp2IlInjected.Address(RVA = "0x496D80", Offset = "0x495D80", VA = "0x180496D80")]
		get
		{
			return default(int);
		}
	}

	[Cpp2IlInjected.Token(Token = "0x170001A7")]
	public static string LastConnectedServerPassword
	{
		[Cpp2IlInjected.Token(Token = "0x6001512")]
		[Cpp2IlInjected.Address(RVA = "0x4970D0", Offset = "0x4960D0", VA = "0x1804970D0")]
		get
		{
			return null;
		}
		[Cpp2IlInjected.Token(Token = "0x6001513")]
		[Cpp2IlInjected.Address(RVA = "0x497120", Offset = "0x496120", VA = "0x180497120")]
		set
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x600150A")]
	[Cpp2IlInjected.Address(RVA = "0x496C90", Offset = "0x495C90", VA = "0x180496C90")]
	[RuntimeInitializeOnLoadMethod(RuntimeInitializeLoadType.SubsystemRegistration)]
	private static void ResetStatics()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600150C")]
	[Cpp2IlInjected.Address(RVA = "0xB93830", Offset = "0xB92830", VA = "0x180B93830")]
	public static T[] GetPlayers<T>() where T : NetPlayer
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x600150D")]
	[Cpp2IlInjected.Address(RVA = "0xB93190", Offset = "0xB92190", VA = "0x180B93190")]
	public static T AddPlayer<T>(int id) where T : NetPlayer, new()
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x600150E")]
	[Cpp2IlInjected.Address(RVA = "0xB93400", Offset = "0xB92400", VA = "0x180B93400")]
	public static T AddPlayer<T>(int id, T player) where T : NetPlayer, new()
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x600150F")]
	[Cpp2IlInjected.Address(RVA = "0xB936C0", Offset = "0xB926C0", VA = "0x180B936C0")]
	public static T GetPlayer<T>(int id) where T : NetPlayer, new()
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x6001510")]
	[Cpp2IlInjected.Address(RVA = "0x496DF0", Offset = "0x495DF0", VA = "0x180496DF0")]
	public static bool RemovePlayer(int id)
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x6001511")]
	[Cpp2IlInjected.Address(RVA = "0x496FB0", Offset = "0x495FB0", VA = "0x180496FB0")]
	public static void Clear()
	{
	}
}

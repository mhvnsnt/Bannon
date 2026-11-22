using System;
using System.Runtime.CompilerServices;
using CoreNet.Components;
using Cpp2IlInjected;
using UnityEngine;

namespace GB.Networking.Components.Client;

[Cpp2IlInjected.Token(Token = "0x200086D")]
public class GBClientGameRoundEventHandler : NetComponent
{
	[Cpp2IlInjected.Token(Token = "0x200086E")]
	public delegate void RoundEventDel();

	[Cpp2IlInjected.Token(Token = "0x140000A1")]
	public static event RoundEventDel PreRoundEndEvent
	{
		[Cpp2IlInjected.Token(Token = "0x600333E")]
		[Cpp2IlInjected.Address(RVA = "0x702740", Offset = "0x701740", VA = "0x180702740")]
		[CompilerGenerated]
		add
		{
		}
		[Cpp2IlInjected.Token(Token = "0x600333F")]
		[Cpp2IlInjected.Address(RVA = "0x7027F0", Offset = "0x7017F0", VA = "0x1807027F0")]
		[CompilerGenerated]
		remove
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x140000A2")]
	public static event RoundEventDel RoundStartEvent
	{
		[Cpp2IlInjected.Token(Token = "0x6003340")]
		[Cpp2IlInjected.Address(RVA = "0x7028A0", Offset = "0x7018A0", VA = "0x1807028A0")]
		[CompilerGenerated]
		add
		{
		}
		[Cpp2IlInjected.Token(Token = "0x6003341")]
		[Cpp2IlInjected.Address(RVA = "0x702950", Offset = "0x701950", VA = "0x180702950")]
		[CompilerGenerated]
		remove
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x140000A3")]
	public static event RoundEventDel PreGameEndEvent
	{
		[Cpp2IlInjected.Token(Token = "0x6003342")]
		[Cpp2IlInjected.Address(RVA = "0x702A00", Offset = "0x701A00", VA = "0x180702A00")]
		[CompilerGenerated]
		add
		{
		}
		[Cpp2IlInjected.Token(Token = "0x6003343")]
		[Cpp2IlInjected.Address(RVA = "0x702AB0", Offset = "0x701AB0", VA = "0x180702AB0")]
		[CompilerGenerated]
		remove
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x140000A4")]
	public static event RoundEventDel GameEndEvent
	{
		[Cpp2IlInjected.Token(Token = "0x6003344")]
		[Cpp2IlInjected.Address(RVA = "0x702B60", Offset = "0x701B60", VA = "0x180702B60")]
		[CompilerGenerated]
		add
		{
		}
		[Cpp2IlInjected.Token(Token = "0x6003345")]
		[Cpp2IlInjected.Address(RVA = "0x702C10", Offset = "0x701C10", VA = "0x180702C10")]
		[CompilerGenerated]
		remove
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x600333D")]
	[Cpp2IlInjected.Address(RVA = "0x7026D0", Offset = "0x7016D0", VA = "0x1807026D0")]
	[RuntimeInitializeOnLoadMethod(RuntimeInitializeLoadType.SubsystemRegistration)]
	private static void ResetStatics()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6003346")]
	[Cpp2IlInjected.Address(RVA = "0x702CC0", Offset = "0x701CC0", VA = "0x180702CC0")]
	private void Start()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6003347")]
	[Cpp2IlInjected.Address(RVA = "0x702F60", Offset = "0x701F60", VA = "0x180702F60")]
	private void OnDestroy()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6003348")]
	[Cpp2IlInjected.Address(RVA = "0x7032D0", Offset = "0x7022D0", VA = "0x1807032D0")]
	private Action OnPreRoundEnd()
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x6003349")]
	[Cpp2IlInjected.Address(RVA = "0x7033B0", Offset = "0x7023B0", VA = "0x1807033B0")]
	private Action OnRoundStartEvent()
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x600334A")]
	[Cpp2IlInjected.Address(RVA = "0x703490", Offset = "0x702490", VA = "0x180703490")]
	private Action OnGamePreEndEvent()
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x600334B")]
	[Cpp2IlInjected.Address(RVA = "0x703570", Offset = "0x702570", VA = "0x180703570")]
	private Action OnGameEndEvent()
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x600334C")]
	[Cpp2IlInjected.Address(RVA = "0x703650", Offset = "0x702650", VA = "0x180703650")]
	private void OnClientDisconnected(string reason)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600334D")]
	[Cpp2IlInjected.Address(RVA = "0x368500", Offset = "0x367500", VA = "0x180368500")]
	public GBClientGameRoundEventHandler()
	{
	}
}

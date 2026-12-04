using System;
using System.Collections.Generic;
using CoreNet.Components;
using CoreNet.Messaging;
using Cpp2IlInjected;
using UnityEngine.Networking;

namespace GB.Networking.Components.Client;

[Cpp2IlInjected.Token(Token = "0x200086A")]
public class GBClientGamemodeInfoListener : NetComponent
{
	[Cpp2IlInjected.Token(Token = "0x200086B")]
	private abstract class carrierBase
	{
		[Cpp2IlInjected.FieldOffset(Offset = "0x10")]
		[Cpp2IlInjected.Token(Token = "0x4002A0F")]
		public Type Type;

		[Cpp2IlInjected.Token(Token = "0x6003336")]
		[Cpp2IlInjected.Address(Slot = "4")]
		public abstract void Register();

		[Cpp2IlInjected.Token(Token = "0x6003337")]
		[Cpp2IlInjected.Address(Slot = "5")]
		public abstract bool Empty();

		[Cpp2IlInjected.Token(Token = "0x6003338")]
		[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40")]
		protected carrierBase()
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x200086C")]
	private class carrierUser<T> : carrierBase where T : MessageBase, new()
	{
		[Cpp2IlInjected.FieldOffset(Offset = "0x0")]
		[Cpp2IlInjected.Token(Token = "0x4002A10")]
		public NetMessenger.MessageCallback<T> Action;

		[Cpp2IlInjected.FieldOffset(Offset = "0x0")]
		[Cpp2IlInjected.Token(Token = "0x4002A11")]
		private T reader;

		[Cpp2IlInjected.FieldOffset(Offset = "0x0")]
		[Cpp2IlInjected.Token(Token = "0x4002A12")]
		private short Code;

		[Cpp2IlInjected.Token(Token = "0x6003339")]
		[Cpp2IlInjected.Address(RVA = "0xE4D740", Offset = "0xE4C740", VA = "0x180E4D740")]
		public carrierUser(short code)
		{
		}

		[Cpp2IlInjected.Token(Token = "0x600333A")]
		[Cpp2IlInjected.Address(RVA = "0xE4D7F0", Offset = "0xE4C7F0", VA = "0x180E4D7F0", Slot = "5")]
		public override bool Empty()
		{
			return default(bool);
		}

		[Cpp2IlInjected.Token(Token = "0x600333B")]
		[Cpp2IlInjected.Address(RVA = "0xE4D800", Offset = "0xE4C800", VA = "0x180E4D800", Slot = "4")]
		public override void Register()
		{
		}

		[Cpp2IlInjected.Token(Token = "0x600333C")]
		[Cpp2IlInjected.Address(RVA = "0xE4D8E0", Offset = "0xE4C8E0", VA = "0x180E4D8E0")]
		public void Handler(T message, NetworkConnection conn)
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x4002A0E")]
	private static Dictionary<short, carrierBase> _REGISTERED_NEEDS;

	[Cpp2IlInjected.Token(Token = "0x600332F")]
	[Cpp2IlInjected.Address(RVA = "0x7024B0", Offset = "0x7014B0", VA = "0x1807024B0")]
	private void Start()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6003330")]
	[Cpp2IlInjected.Address(RVA = "0x7024B0", Offset = "0x7014B0", VA = "0x1807024B0")]
	private void RegisterNeeds()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6003331")]
	[Cpp2IlInjected.Address(RVA = "0xB617A0", Offset = "0xB607A0", VA = "0x180B617A0")]
	public static void AddEvent<T>(short code, NetMessenger.MessageCallback<T> handle) where T : MessageBase, new()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6003332")]
	[Cpp2IlInjected.Address(RVA = "0xB61C00", Offset = "0xB60C00", VA = "0x180B61C00")]
	public static void RemoveEvent<T>(short code, NetMessenger.MessageCallback<T> handle) where T : MessageBase, new()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6003333")]
	[Cpp2IlInjected.Address(RVA = "0x7025D0", Offset = "0x7015D0", VA = "0x1807025D0")]
	public static void Flush()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6003334")]
	[Cpp2IlInjected.Address(RVA = "0x368500", Offset = "0x367500", VA = "0x180368500")]
	public GBClientGamemodeInfoListener()
	{
	}
}

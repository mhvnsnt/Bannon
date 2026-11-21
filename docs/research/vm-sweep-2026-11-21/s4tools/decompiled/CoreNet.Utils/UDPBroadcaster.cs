using System;
using System.Net.Sockets;
using Cpp2IlInjected;
using UnityEngine;

namespace CoreNet.Utils;

[Cpp2IlInjected.Token(Token = "0x20003B4")]
public class UDPBroadcaster : MonoSingleton<UDPBroadcaster>
{
	[Cpp2IlInjected.Token(Token = "0x20003B5")]
	public delegate void OnMessageReceived(string message, string serverIP);

	[Cpp2IlInjected.Token(Token = "0x20003B6")]
	private struct RecievedMessage
	{
		[Cpp2IlInjected.FieldOffset(Offset = "0x0")]
		[Cpp2IlInjected.Token(Token = "0x4001513")]
		public string senderIP;

		[Cpp2IlInjected.FieldOffset(Offset = "0x8")]
		[Cpp2IlInjected.Token(Token = "0x4001514")]
		public string message;
	}

	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x4001501")]
	private bool broadcasting;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x4001502")]
	public string broadcastUDPMessage;

	[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
	[Cpp2IlInjected.Token(Token = "0x4001503")]
	public int udpPort;

	[Cpp2IlInjected.FieldOffset(Offset = "0x30")]
	[Cpp2IlInjected.Token(Token = "0x4001504")]
	private UdpClient udpClient;

	[Cpp2IlInjected.FieldOffset(Offset = "0x38")]
	[Cpp2IlInjected.Token(Token = "0x4001505")]
	private float broadcastMessageSendInterval;

	[Cpp2IlInjected.FieldOffset(Offset = "0x3C")]
	[Cpp2IlInjected.Token(Token = "0x4001506")]
	private float broadcastTimeLastMessageSent;

	[Cpp2IlInjected.FieldOffset(Offset = "0x40")]
	[Cpp2IlInjected.Token(Token = "0x4001507")]
	private float broadcastTimeToSearch;

	[Cpp2IlInjected.FieldOffset(Offset = "0x44")]
	[Cpp2IlInjected.Token(Token = "0x4001508")]
	private float broadcastTimerStart;

	[Cpp2IlInjected.FieldOffset(Offset = "0x48")]
	[Cpp2IlInjected.Token(Token = "0x4001509")]
	private bool broadcastActiveIndefinitely;

	[Cpp2IlInjected.FieldOffset(Offset = "0x50")]
	[Cpp2IlInjected.Token(Token = "0x400150A")]
	private OnMessageReceived messageReceivedDelegate;

	[Cpp2IlInjected.FieldOffset(Offset = "0x58")]
	[Cpp2IlInjected.Token(Token = "0x400150B")]
	private bool searching;

	[Cpp2IlInjected.FieldOffset(Offset = "0x5C")]
	[Cpp2IlInjected.Token(Token = "0x400150C")]
	private float searchMessageSendInterval;

	[Cpp2IlInjected.FieldOffset(Offset = "0x60")]
	[Cpp2IlInjected.Token(Token = "0x400150D")]
	private float searchTimeLastMessageSent;

	[Cpp2IlInjected.FieldOffset(Offset = "0x64")]
	[Cpp2IlInjected.Token(Token = "0x400150E")]
	private float searchTimeToSearch;

	[Cpp2IlInjected.FieldOffset(Offset = "0x68")]
	[Cpp2IlInjected.Token(Token = "0x400150F")]
	private float searchTimerStart;

	[Cpp2IlInjected.FieldOffset(Offset = "0x6C")]
	[Cpp2IlInjected.Token(Token = "0x4001510")]
	private bool searchActiveIndefinitely;

	[Cpp2IlInjected.FieldOffset(Offset = "0x70")]
	[Cpp2IlInjected.Token(Token = "0x4001511")]
	private RecievedMessage recievedMessage;

	[Cpp2IlInjected.FieldOffset(Offset = "0x80")]
	[Cpp2IlInjected.Token(Token = "0x4001512")]
	private bool waitingToSendMessage;

	[Cpp2IlInjected.Token(Token = "0x1700019A")]
	public bool IsBroadcasting
	{
		[Cpp2IlInjected.Token(Token = "0x60013EB")]
		[Cpp2IlInjected.Address(RVA = "0x3B5280", Offset = "0x3B4280", VA = "0x1803B5280")]
		get
		{
			return default(bool);
		}
	}

	[Cpp2IlInjected.Token(Token = "0x1700019B")]
	public bool IsSearching
	{
		[Cpp2IlInjected.Token(Token = "0x60013EC")]
		[Cpp2IlInjected.Address(RVA = "0x48ED60", Offset = "0x48DD60", VA = "0x18048ED60")]
		get
		{
			return default(bool);
		}
	}

	[Cpp2IlInjected.Token(Token = "0x60013EA")]
	[Cpp2IlInjected.Address(RVA = "0x48ED20", Offset = "0x48DD20", VA = "0x18048ED20")]
	[RuntimeInitializeOnLoadMethod(RuntimeInitializeLoadType.SubsystemRegistration)]
	private static void ResetStatics()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60013ED")]
	[Cpp2IlInjected.Address(RVA = "0x48ED70", Offset = "0x48DD70", VA = "0x18048ED70")]
	private void Update()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60013EE")]
	[Cpp2IlInjected.Address(RVA = "0x48F130", Offset = "0x48E130", VA = "0x18048F130")]
	public void StartBroadcasting(bool broadcastIndefinitely = false, float messageSendFrequency = 1f, float timeToSearch = 5f)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60013EF")]
	[Cpp2IlInjected.Address(RVA = "0x48F230", Offset = "0x48E230", VA = "0x18048F230")]
	public void StartSearchingForMessages(OnMessageReceived del, bool searchIndefinitely = false, float timeToSearch = 5f)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60013F0")]
	[Cpp2IlInjected.Address(RVA = "0x48F340", Offset = "0x48E340", VA = "0x18048F340")]
	private void BeginAsyncReceive()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60013F1")]
	[Cpp2IlInjected.Address(RVA = "0x48F4F0", Offset = "0x48E4F0", VA = "0x18048F4F0")]
	private void ParseReceivedMessages(IAsyncResult result)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60013F2")]
	[Cpp2IlInjected.Address(RVA = "0x48F6A0", Offset = "0x48E6A0", VA = "0x18048F6A0")]
	public void StopBroadcast()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60013F3")]
	[Cpp2IlInjected.Address(RVA = "0x48F700", Offset = "0x48E700", VA = "0x18048F700")]
	public void StopSearching()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60013F4")]
	[Cpp2IlInjected.Address(RVA = "0x48F750", Offset = "0x48E750", VA = "0x18048F750")]
	public UDPBroadcaster()
	{
	}
}

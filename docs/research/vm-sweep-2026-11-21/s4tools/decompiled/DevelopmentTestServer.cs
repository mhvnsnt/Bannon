using System;
using System.Runtime.InteropServices;
using CoreNet.Config;
using Cpp2IlInjected;
using GB.Config;
using UnityEngine;

[Cpp2IlInjected.Token(Token = "0x2000180")]
public class DevelopmentTestServer : MonoBehaviour
{
	[Serializable]
	[Cpp2IlInjected.Token(Token = "0x2000181")]
	public struct DevelopmentTestServerSimulateNetworkConfig
	{
		[Cpp2IlInjected.FieldOffset(Offset = "0x0")]
		[Cpp2IlInjected.Token(Token = "0x4000627")]
		public bool useNetworkSim;

		[Cpp2IlInjected.FieldOffset(Offset = "0x4")]
		[Cpp2IlInjected.Token(Token = "0x4000628")]
		public int latency;

		[Cpp2IlInjected.FieldOffset(Offset = "0x8")]
		[Cpp2IlInjected.Token(Token = "0x4000629")]
		public float loss;
	}

	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x4000624")]
	public DevelopmentTestServerUI ui;

	[Cpp2IlInjected.Token(Token = "0x4000625")]
	public static string DirectConnectIP;

	[Cpp2IlInjected.Token(Token = "0x4000626")]
	public static int DirectConnectPort;

	[Cpp2IlInjected.Token(Token = "0x170000CB")]
	public static bool Enabled
	{
		[Cpp2IlInjected.Token(Token = "0x6000809")]
		[Cpp2IlInjected.Address(RVA = "0x4672A0", Offset = "0x4662A0", VA = "0x1804672A0")]
		get
		{
			return default(bool);
		}
	}

	[Cpp2IlInjected.Token(Token = "0x600080A")]
	[Cpp2IlInjected.Address(RVA = "0x72C670", Offset = "0x72B670", VA = "0x18072C670")]
	private void Awake()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600080B")]
	[Cpp2IlInjected.Address(RVA = "0x72C790", Offset = "0x72B790", VA = "0x18072C790")]
	private void Update()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600080C")]
	[Cpp2IlInjected.Address(RVA = "0x72CBF0", Offset = "0x72BBF0", VA = "0x18072CBF0")]
	public static void SetupLocalServer([Optional] RotationConfig gameConfig, [Optional] ServerConfig serverConfig)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600080D")]
	[Cpp2IlInjected.Address(RVA = "0x72CCF0", Offset = "0x72BCF0", VA = "0x18072CCF0")]
	public static void ConnectToLocalServer(int playerAmount = 1, string ip = "", int port = -1, [Optional] DevelopmentTestServerSimulateNetworkConfig simulateNetworkConfig)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600080E")]
	[Cpp2IlInjected.Address(RVA = "0x72D2D0", Offset = "0x72C2D0", VA = "0x18072D2D0")]
	private void OnStartServer()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600080F")]
	[Cpp2IlInjected.Address(RVA = "0x72D350", Offset = "0x72C350", VA = "0x18072D350")]
	private void OnStartDCClient()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000810")]
	[Cpp2IlInjected.Address(RVA = "0x368500", Offset = "0x367500", VA = "0x180368500")]
	public DevelopmentTestServer()
	{
	}
}

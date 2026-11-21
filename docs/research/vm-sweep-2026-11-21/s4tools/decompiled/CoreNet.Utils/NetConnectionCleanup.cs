using System.Collections.Generic;
using CoreNet.Components;
using CoreNet.Model;
using CoreNet.Objects;
using Cpp2IlInjected;
using UnityEngine;

namespace CoreNet.Utils;

[Cpp2IlInjected.Token(Token = "0x20003A1")]
[RequireComponent(typeof(NetModel))]
public class NetConnectionCleanup : NetComponent
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x40014DC")]
	public float testInterval;

	[Cpp2IlInjected.FieldOffset(Offset = "0x24")]
	[Cpp2IlInjected.Token(Token = "0x40014DD")]
	private float timer;

	[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
	[Cpp2IlInjected.Token(Token = "0x40014DE")]
	private List<NetConnection> toRemove;

	[Cpp2IlInjected.Token(Token = "0x6001367")]
	[Cpp2IlInjected.Address(RVA = "0x489780", Offset = "0x488780", VA = "0x180489780")]
	private void Update()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001368")]
	[Cpp2IlInjected.Address(RVA = "0x489DA0", Offset = "0x488DA0", VA = "0x180489DA0")]
	public NetConnectionCleanup()
	{
	}
}

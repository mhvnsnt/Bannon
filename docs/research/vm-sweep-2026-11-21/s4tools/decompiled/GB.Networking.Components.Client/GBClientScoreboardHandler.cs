using CoreNet.Components;
using Cpp2IlInjected;
using UnityEngine;

namespace GB.Networking.Components.Client;

[Cpp2IlInjected.Token(Token = "0x200087A")]
public class GBClientScoreboardHandler : NetComponent
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x4002A39")]
	private GameObject _scoreboardRef;

	[Cpp2IlInjected.Token(Token = "0x60033B6")]
	[Cpp2IlInjected.Address(RVA = "0x70BCA0", Offset = "0x70ACA0", VA = "0x18070BCA0")]
	private new void Awake()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60033B7")]
	[Cpp2IlInjected.Address(RVA = "0x70BF80", Offset = "0x70AF80", VA = "0x18070BF80")]
	private void OnDestroy()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60033B8")]
	[Cpp2IlInjected.Address(RVA = "0x368500", Offset = "0x367500", VA = "0x180368500")]
	public GBClientScoreboardHandler()
	{
	}
}

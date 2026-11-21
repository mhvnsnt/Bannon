using CoreNet.Components;
using Cpp2IlInjected;
using UnityEngine;

namespace GB.Networking.Components.Client;

[Cpp2IlInjected.Token(Token = "0x200087E")]
public class GBClientVoipUIHandler : NetComponent
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x4002A3D")]
	private GameObject _uiRef;

	[Cpp2IlInjected.Token(Token = "0x60033C6")]
	[Cpp2IlInjected.Address(RVA = "0x70C4F0", Offset = "0x70B4F0", VA = "0x18070C4F0")]
	private new void Awake()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60033C7")]
	[Cpp2IlInjected.Address(RVA = "0x70C7D0", Offset = "0x70B7D0", VA = "0x18070C7D0")]
	private void OnDestroy()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60033C8")]
	[Cpp2IlInjected.Address(RVA = "0x368500", Offset = "0x367500", VA = "0x180368500")]
	public GBClientVoipUIHandler()
	{
	}
}

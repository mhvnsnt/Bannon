using System.Collections.Generic;
using CoreNet.Model;
using CoreNet.Objects;
using Cpp2IlInjected;
using GB.Networking.Objects;
using UnityEngine;
using UnityEngine.UI;

namespace GB.View.UI;

[Cpp2IlInjected.Token(Token = "0x2000761")]
public class ResultUIController : MonoBehaviour
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x40025E8")]
	private Text _Text;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x40025E9")]
	private NetModel _Model;

	[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
	[Cpp2IlInjected.Token(Token = "0x40025EA")]
	private List<NetBeast> _Beasts;

	[Cpp2IlInjected.Token(Token = "0x6002D20")]
	[Cpp2IlInjected.Address(RVA = "0x6783D0", Offset = "0x6773D0", VA = "0x1806783D0")]
	private void Start()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002D21")]
	[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40")]
	public void OnDestroy()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002D22")]
	[Cpp2IlInjected.Address(RVA = "0x6784C0", Offset = "0x6774C0", VA = "0x1806784C0")]
	private void OnGameResultSet(NetInt netInt)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002D23")]
	[Cpp2IlInjected.Address(RVA = "0x368500", Offset = "0x367500", VA = "0x180368500")]
	public ResultUIController()
	{
	}
}

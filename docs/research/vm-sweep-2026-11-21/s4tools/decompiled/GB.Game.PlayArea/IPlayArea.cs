using Cpp2IlInjected;
using UnityEngine;

namespace GB.Game.PlayArea;

[Cpp2IlInjected.Token(Token = "0x2000635")]
public interface IPlayArea
{
	[Cpp2IlInjected.Token(Token = "0x60025F9")]
	[Cpp2IlInjected.Address(Slot = "0")]
	bool InArea(Vector3 point);
}

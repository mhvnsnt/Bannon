using Cpp2IlInjected;
using UnityEngine;

namespace GB.Game.PlayArea;

[Cpp2IlInjected.Token(Token = "0x200063A")]
public class PlayAreaWorld : MonoBehaviour, IPlayArea
{
	[Cpp2IlInjected.Token(Token = "0x600260C")]
	[Cpp2IlInjected.Address(RVA = "0x5F9270", Offset = "0x5F8270", VA = "0x1805F9270")]
	private void OnEnable()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600260D")]
	[Cpp2IlInjected.Address(RVA = "0x5F92C0", Offset = "0x5F82C0", VA = "0x1805F92C0")]
	private void OnDisable()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600260E")]
	[Cpp2IlInjected.Address(RVA = "0x3E26F0", Offset = "0x3E16F0", VA = "0x1803E26F0", Slot = "4")]
	public bool InArea(Vector3 point)
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x600260F")]
	[Cpp2IlInjected.Address(RVA = "0x368500", Offset = "0x367500", VA = "0x180368500")]
	public PlayAreaWorld()
	{
	}
}

using Cpp2IlInjected;
using UnityEngine;

namespace GB.Game.Objective;

[Cpp2IlInjected.Token(Token = "0x200066F")]
public class ObjectiveObject : MonoBehaviour
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x400214F")]
	[SerializeField]
	private int _id;

	[Cpp2IlInjected.Token(Token = "0x170003D7")]
	public int ID
	{
		[Cpp2IlInjected.Token(Token = "0x60026DF")]
		[Cpp2IlInjected.Address(RVA = "0x3C0460", Offset = "0x3BF460", VA = "0x1803C0460")]
		get
		{
			return default(int);
		}
	}

	[Cpp2IlInjected.Token(Token = "0x60026E0")]
	[Cpp2IlInjected.Address(RVA = "0x368500", Offset = "0x367500", VA = "0x180368500")]
	public ObjectiveObject()
	{
	}
}

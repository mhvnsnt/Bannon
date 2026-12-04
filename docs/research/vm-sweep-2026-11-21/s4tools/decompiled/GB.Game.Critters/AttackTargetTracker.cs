using Cpp2IlInjected;

namespace GB.Game.Critters;

[Cpp2IlInjected.Token(Token = "0x200062D")]
public struct AttackTargetTracker
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x0")]
	[Cpp2IlInjected.Token(Token = "0x4001FF5")]
	public int CrittersAttacking;

	[Cpp2IlInjected.FieldOffset(Offset = "0x8")]
	[Cpp2IlInjected.Token(Token = "0x4001FF6")]
	public MovementNode TargetNode;
}

using Cpp2IlInjected;
using UnityEngine;
using UnityEngine.AI;

[Cpp2IlInjected.Token(Token = "0x20001DD")]
public class OnJointBreakDisableNavmeshObstacle : MonoBehaviour
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x4000819")]
	public NavMeshObstacle obstacle;

	[Cpp2IlInjected.Token(Token = "0x60009B5")]
	[Cpp2IlInjected.Address(RVA = "0x751C10", Offset = "0x750C10", VA = "0x180751C10")]
	private void OnJointBreak()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60009B6")]
	[Cpp2IlInjected.Address(RVA = "0x368500", Offset = "0x367500", VA = "0x180368500")]
	public OnJointBreakDisableNavmeshObstacle()
	{
	}
}

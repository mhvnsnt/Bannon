using Cpp2IlInjected;
using UnityEngine;

[Cpp2IlInjected.Token(Token = "0x2000127")]
[RequireComponent(typeof(SphereCollider))]
public class ForceBeastTarget : MonoBehaviour
{
	[Cpp2IlInjected.Token(Token = "0x400049D")]
	public static ForceBeastTarget activeForceTarget;

	[Cpp2IlInjected.Token(Token = "0x6000611")]
	[Cpp2IlInjected.Address(RVA = "0x6AA090", Offset = "0x6A9090", VA = "0x1806AA090")]
	[RuntimeInitializeOnLoadMethod(RuntimeInitializeLoadType.SubsystemRegistration)]
	private static void ResetStatics()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000612")]
	[Cpp2IlInjected.Address(RVA = "0x6AA0D0", Offset = "0x6A90D0", VA = "0x1806AA0D0")]
	private void OnEnable()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000613")]
	[Cpp2IlInjected.Address(RVA = "0x6AA2B0", Offset = "0x6A92B0", VA = "0x1806AA2B0")]
	private void OnDisable()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000614")]
	[Cpp2IlInjected.Address(RVA = "0x368500", Offset = "0x367500", VA = "0x180368500")]
	public ForceBeastTarget()
	{
	}
}

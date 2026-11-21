using Cpp2IlInjected;
using UnityEngine;

namespace GB.Environment;

[Cpp2IlInjected.Token(Token = "0x2000816")]
public class SetSecondaryMaterialOnBreak : MonoBehaviour
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x400290F")]
	[SerializeField]
	private MeshRenderer rendererRef;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x4002910")]
	[SerializeField]
	private Material materialToSwitchTo;

	[Cpp2IlInjected.Token(Token = "0x600319A")]
	[Cpp2IlInjected.Address(RVA = "0x6EB010", Offset = "0x6EA010", VA = "0x1806EB010")]
	private void OnJointBreak(float force)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600319B")]
	[Cpp2IlInjected.Address(RVA = "0x368500", Offset = "0x367500", VA = "0x180368500")]
	public SetSecondaryMaterialOnBreak()
	{
	}
}

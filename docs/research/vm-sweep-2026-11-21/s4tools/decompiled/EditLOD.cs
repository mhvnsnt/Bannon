using Cpp2IlInjected;
using UnityEngine;

[Cpp2IlInjected.Token(Token = "0x20002BB")]
public class EditLOD : MonoBehaviour
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x4000ED3")]
	public LODGroup group;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x4000ED4")]
	private LOD[] lod;

	[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
	[Cpp2IlInjected.Token(Token = "0x4000ED5")]
	public float[] lodPercentage;

	[Cpp2IlInjected.Token(Token = "0x6000E2F")]
	[Cpp2IlInjected.Address(RVA = "0x7D0720", Offset = "0x7CF720", VA = "0x1807D0720")]
	[ContextMenu("Get LOD Group")]
	private void GetLODGroup()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000E30")]
	[Cpp2IlInjected.Address(RVA = "0x7D09A0", Offset = "0x7CF9A0", VA = "0x1807D09A0")]
	[ContextMenu("Set LOD Group")]
	private void SetLODGroup()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000E31")]
	[Cpp2IlInjected.Address(RVA = "0x368500", Offset = "0x367500", VA = "0x180368500")]
	public EditLOD()
	{
	}
}

using Cpp2IlInjected;
using UnityEngine;

[Cpp2IlInjected.Token(Token = "0x2000086")]
[ExecuteInEditMode]
public class JK3D : MonoBehaviour
{
	[Cpp2IlInjected.Token(Token = "0x40001BD")]
	private const int kMaxMaterials = 8;

	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x40001BE")]
	[SerializeField]
	[ReadOnly]
	private JK3DAtlasMaterials atlasMaterials;

	[Cpp2IlInjected.Token(Token = "0x6000278")]
	[Cpp2IlInjected.Address(RVA = "0x3DFDC0", Offset = "0x3DEDC0", VA = "0x1803DFDC0")]
	public JK3DAtlasMaterial[] GetMaterialsForAtlasContaining(string toContain)
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x6000279")]
	[Cpp2IlInjected.Address(RVA = "0x386A00", Offset = "0x385A00", VA = "0x180386A00")]
	public JK3DAtlasMaterials GetAtlasMaterialsRaw()
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x600027A")]
	[Cpp2IlInjected.Address(RVA = "0x3DFF70", Offset = "0x3DEF70", VA = "0x1803DFF70")]
	public JK3DAtlasMaterial[] GetAllAtlasMaterials()
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x600027B")]
	[Cpp2IlInjected.Address(RVA = "0x3E0040", Offset = "0x3DF040", VA = "0x1803E0040")]
	public void Merge(JK3D jk3d)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600027C")]
	[Cpp2IlInjected.Address(RVA = "0x3E01E0", Offset = "0x3DF1E0", VA = "0x1803E01E0")]
	public void AddMaterials(Material[] materials)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600027D")]
	[Cpp2IlInjected.Address(RVA = "0x3E0470", Offset = "0x3DF470", VA = "0x1803E0470")]
	public JK3DAtlasMaterial GetMaterialsWithName(string toContain)
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x600027E")]
	[Cpp2IlInjected.Address(RVA = "0x368500", Offset = "0x367500", VA = "0x180368500")]
	public JK3D()
	{
	}
}

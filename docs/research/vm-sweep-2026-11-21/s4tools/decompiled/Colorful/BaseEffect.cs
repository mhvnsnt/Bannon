using Cpp2IlInjected;
using UnityEngine;

namespace Colorful;

[Cpp2IlInjected.Token(Token = "0x20004E2")]
[RequireComponent(typeof(Camera))]
[AddComponentMenu(null)]
public class BaseEffect : MonoBehaviour
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x4001972")]
	public Shader Shader;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x4001973")]
	protected Material m_Material;

	[Cpp2IlInjected.Token(Token = "0x17000246")]
	public Material Material
	{
		[Cpp2IlInjected.Token(Token = "0x6001B8E")]
		[Cpp2IlInjected.Address(RVA = "0x5008F0", Offset = "0x4FF8F0", VA = "0x1805008F0")]
		get
		{
			return null;
		}
	}

	[Cpp2IlInjected.Token(Token = "0x6001B8F")]
	[Cpp2IlInjected.Address(RVA = "0x500A70", Offset = "0x4FFA70", VA = "0x180500A70", Slot = "4")]
	protected virtual void Start()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001B90")]
	[Cpp2IlInjected.Address(RVA = "0x500BB0", Offset = "0x4FFBB0", VA = "0x180500BB0", Slot = "5")]
	protected virtual void OnDisable()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001B91")]
	[Cpp2IlInjected.Address(RVA = "0x500C30", Offset = "0x4FFC30", VA = "0x180500C30")]
	public void Apply(Texture source, RenderTexture destination)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001B92")]
	[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40", Slot = "6")]
	protected virtual void OnRenderImage(RenderTexture source, RenderTexture destination)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001B93")]
	[Cpp2IlInjected.Address(RVA = "0x368500", Offset = "0x367500", VA = "0x180368500")]
	public BaseEffect()
	{
	}
}

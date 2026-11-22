using Cpp2IlInjected;
using UnityEngine;
using UnityEngine.Serialization;

[Cpp2IlInjected.Token(Token = "0x20002CF")]
public class Sea : MonoBehaviour
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x4000F7C")]
	public Texture2D[] normals;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x4000F7D")]
	[FormerlySerializedAs("renderer")]
	public Renderer seaRenderer;

	[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
	[Cpp2IlInjected.Token(Token = "0x4000F7E")]
	public float speed;

	[Cpp2IlInjected.FieldOffset(Offset = "0x2C")]
	[Cpp2IlInjected.Token(Token = "0x4000F7F")]
	private int counter;

	[Cpp2IlInjected.Token(Token = "0x6000E8A")]
	[Cpp2IlInjected.Address(RVA = "0x7D9D40", Offset = "0x7D8D40", VA = "0x1807D9D40")]
	private void Start()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000E8B")]
	[Cpp2IlInjected.Address(RVA = "0x7D9D90", Offset = "0x7D8D90", VA = "0x1807D9D90")]
	private void UpdateNormal()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000E8C")]
	[Cpp2IlInjected.Address(RVA = "0x368500", Offset = "0x367500", VA = "0x180368500")]
	public Sea()
	{
	}
}

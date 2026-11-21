using Cpp2IlInjected;
using UnityEngine;

[Cpp2IlInjected.Token(Token = "0x20001FF")]
[RequireComponent(typeof(MeshFilter))]
public class SoftNormalsToVertexColor : MonoBehaviour
{
	[Cpp2IlInjected.Token(Token = "0x2000200")]
	public enum Method
	{
		[Cpp2IlInjected.Token(Token = "0x40008BB")]
		Simple,
		[Cpp2IlInjected.Token(Token = "0x40008BC")]
		AngularDeviation
	}

	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x40008B7")]
	public Method method;

	[Cpp2IlInjected.FieldOffset(Offset = "0x1C")]
	[Cpp2IlInjected.Token(Token = "0x40008B8")]
	public bool generateOnAwake;

	[Cpp2IlInjected.FieldOffset(Offset = "0x1D")]
	[Cpp2IlInjected.Token(Token = "0x40008B9")]
	public bool generateNow;

	[Cpp2IlInjected.Token(Token = "0x6000A4D")]
	[Cpp2IlInjected.Address(RVA = "0x75D6F0", Offset = "0x75C6F0", VA = "0x18075D6F0")]
	private void OnDrawGizmos()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000A4E")]
	[Cpp2IlInjected.Address(RVA = "0x75D710", Offset = "0x75C710", VA = "0x18075D710")]
	private void Awake()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000A4F")]
	[Cpp2IlInjected.Address(RVA = "0x75D720", Offset = "0x75C720", VA = "0x18075D720")]
	private void TryGenerate()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000A50")]
	[Cpp2IlInjected.Address(RVA = "0x75DB20", Offset = "0x75CB20", VA = "0x18075DB20")]
	private void Generate(Mesh m)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000A51")]
	[Cpp2IlInjected.Address(RVA = "0x5FB2F0", Offset = "0x5FA2F0", VA = "0x1805FB2F0")]
	public SoftNormalsToVertexColor()
	{
	}
}

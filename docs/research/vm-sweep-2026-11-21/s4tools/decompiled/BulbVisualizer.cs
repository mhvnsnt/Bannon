using Cpp2IlInjected;
using UnityEngine;

[Cpp2IlInjected.Token(Token = "0x2000281")]
public class BulbVisualizer : MonoBehaviour
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x4000D15")]
	public Material[] bulbMaterials;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x4000D16")]
	public float brightnessMultiplier;

	[Cpp2IlInjected.FieldOffset(Offset = "0x24")]
	[Cpp2IlInjected.Token(Token = "0x4000D17")]
	public float flashTrigger;

	[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
	[Cpp2IlInjected.Token(Token = "0x4000D18")]
	public float colourTrigger;

	[Cpp2IlInjected.FieldOffset(Offset = "0x2C")]
	[Cpp2IlInjected.Token(Token = "0x4000D19")]
	public bool useBuffer;

	[Cpp2IlInjected.FieldOffset(Offset = "0x30")]
	[Cpp2IlInjected.Token(Token = "0x4000D1A")]
	public Color[] colors;

	[Cpp2IlInjected.FieldOffset(Offset = "0x38")]
	[Cpp2IlInjected.Token(Token = "0x4000D1B")]
	private int[] colorIndex;

	[Cpp2IlInjected.Token(Token = "0x6000D0D")]
	[Cpp2IlInjected.Address(RVA = "0x7AF680", Offset = "0x7AE680", VA = "0x1807AF680")]
	private void Start()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000D0E")]
	[Cpp2IlInjected.Address(RVA = "0x7AF6D0", Offset = "0x7AE6D0", VA = "0x1807AF6D0")]
	private void BulbUpdate()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000D0F")]
	[Cpp2IlInjected.Address(RVA = "0x7B01B0", Offset = "0x7AF1B0", VA = "0x1807B01B0")]
	public BulbVisualizer()
	{
	}
}

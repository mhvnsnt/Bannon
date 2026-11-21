using Cpp2IlInjected;
using UnityEngine;

[Cpp2IlInjected.Token(Token = "0x2000278")]
public class wheelLights : MonoBehaviour
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x4000CD8")]
	public float tick;

	[Cpp2IlInjected.FieldOffset(Offset = "0x1C")]
	[Cpp2IlInjected.Token(Token = "0x4000CD9")]
	public float lightsCycleStep;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x4000CDA")]
	public float patternCycleStep;

	[Cpp2IlInjected.FieldOffset(Offset = "0x24")]
	[Cpp2IlInjected.Token(Token = "0x4000CDB")]
	public bool colourCycle;

	[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
	[Cpp2IlInjected.Token(Token = "0x4000CDC")]
	public Color colour;

	[Cpp2IlInjected.FieldOffset(Offset = "0x38")]
	[Cpp2IlInjected.Token(Token = "0x4000CDD")]
	public float colourCycleStep;

	[Cpp2IlInjected.FieldOffset(Offset = "0x3C")]
	[Cpp2IlInjected.Token(Token = "0x4000CDE")]
	public float emission;

	[Cpp2IlInjected.FieldOffset(Offset = "0x40")]
	[Cpp2IlInjected.Token(Token = "0x4000CDF")]
	public Material targetMaterial;

	[Cpp2IlInjected.FieldOffset(Offset = "0x48")]
	[Cpp2IlInjected.Token(Token = "0x4000CE0")]
	private float currentLightsCycleStep;

	[Cpp2IlInjected.FieldOffset(Offset = "0x4C")]
	[Cpp2IlInjected.Token(Token = "0x4000CE1")]
	private float currentPatternCycleStep;

	[Cpp2IlInjected.FieldOffset(Offset = "0x50")]
	[Cpp2IlInjected.Token(Token = "0x4000CE2")]
	private float currentColourCycleStep;

	[Cpp2IlInjected.FieldOffset(Offset = "0x54")]
	[Cpp2IlInjected.Token(Token = "0x4000CE3")]
	private float offsetX;

	[Cpp2IlInjected.FieldOffset(Offset = "0x58")]
	[Cpp2IlInjected.Token(Token = "0x4000CE4")]
	private float offsetY;

	[Cpp2IlInjected.FieldOffset(Offset = "0x5C")]
	[Cpp2IlInjected.Token(Token = "0x4000CE5")]
	private float colourStep;

	[Cpp2IlInjected.FieldOffset(Offset = "0x60")]
	[Cpp2IlInjected.Token(Token = "0x4000CE6")]
	private Color tmpColour;

	[Cpp2IlInjected.FieldOffset(Offset = "0x70")]
	[Cpp2IlInjected.Token(Token = "0x4000CE7")]
	private bool directionFlip;

	[Cpp2IlInjected.FieldOffset(Offset = "0x71")]
	[Cpp2IlInjected.Token(Token = "0x4000CE8")]
	private bool updateMaterial;

	[Cpp2IlInjected.Token(Token = "0x6000CDF")]
	[Cpp2IlInjected.Address(RVA = "0x7AD2B0", Offset = "0x7AC2B0", VA = "0x1807AD2B0")]
	private void Start()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000CE0")]
	[Cpp2IlInjected.Address(RVA = "0x7AD420", Offset = "0x7AC420", VA = "0x1807AD420")]
	private void Tick()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000CE1")]
	[Cpp2IlInjected.Address(RVA = "0x7AD6C0", Offset = "0x7AC6C0", VA = "0x1807AD6C0")]
	private void CyclePattern()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000CE2")]
	[Cpp2IlInjected.Address(RVA = "0x7AD710", Offset = "0x7AC710", VA = "0x1807AD710")]
	private void CycleLights()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000CE3")]
	[Cpp2IlInjected.Address(RVA = "0x7AD790", Offset = "0x7AC790", VA = "0x1807AD790")]
	private void CycleColour()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000CE4")]
	[Cpp2IlInjected.Address(RVA = "0x7AD7D0", Offset = "0x7AC7D0", VA = "0x1807AD7D0")]
	public wheelLights()
	{
	}
}

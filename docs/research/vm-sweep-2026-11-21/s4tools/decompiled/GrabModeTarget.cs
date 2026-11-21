using System.Collections.Generic;
using Cpp2IlInjected;
using Femur;
using UnityEngine;

[Cpp2IlInjected.Token(Token = "0x2000149")]
public class GrabModeTarget : MonoBehaviour
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x400053B")]
	public Dictionary<Actor, List<Collider>> partsInside;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x400053C")]
	public Transform AttentionLocation;

	[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
	[Cpp2IlInjected.Token(Token = "0x400053D")]
	private Material[] materials;

	[Cpp2IlInjected.FieldOffset(Offset = "0x30")]
	[Cpp2IlInjected.Token(Token = "0x400053E")]
	private Color[] materialOriginalColors;

	[Cpp2IlInjected.FieldOffset(Offset = "0x38")]
	[Cpp2IlInjected.Token(Token = "0x400053F")]
	private Color targetColor;

	[Cpp2IlInjected.FieldOffset(Offset = "0x48")]
	[Cpp2IlInjected.Token(Token = "0x4000540")]
	public Color currentColor;

	[Cpp2IlInjected.Token(Token = "0x60006E5")]
	[Cpp2IlInjected.Address(RVA = "0x6B6260", Offset = "0x6B5260", VA = "0x1806B6260")]
	private void Awake()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60006E6")]
	[Cpp2IlInjected.Address(RVA = "0x6B62C0", Offset = "0x6B52C0", VA = "0x1806B62C0")]
	private void Start()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60006E7")]
	[Cpp2IlInjected.Address(RVA = "0x6B6680", Offset = "0x6B5680", VA = "0x1806B6680")]
	public void OnTriggerEnter(Collider col)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60006E8")]
	[Cpp2IlInjected.Address(RVA = "0x6B6A80", Offset = "0x6B5A80", VA = "0x1806B6A80")]
	public void OnTriggerExit(Collider col)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60006E9")]
	[Cpp2IlInjected.Address(RVA = "0x6B6DB0", Offset = "0x6B5DB0", VA = "0x1806B6DB0")]
	private void Update()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60006EA")]
	[Cpp2IlInjected.Address(RVA = "0x6B6F40", Offset = "0x6B5F40", VA = "0x1806B6F40")]
	private void FixedUpdate()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60006EB")]
	[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40")]
	public void Enabled()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60006EC")]
	[Cpp2IlInjected.Address(RVA = "0x6B7210", Offset = "0x6B6210", VA = "0x1806B7210")]
	public Vector3 GetAttentionPosition()
	{
		return default(Vector3);
	}

	[Cpp2IlInjected.Token(Token = "0x60006ED")]
	[Cpp2IlInjected.Address(RVA = "0x6B7410", Offset = "0x6B6410", VA = "0x1806B7410")]
	public GrabModeTarget()
	{
	}
}

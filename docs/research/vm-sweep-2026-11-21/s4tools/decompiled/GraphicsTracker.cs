using System.Collections.Generic;
using Cpp2IlInjected;
using UnityEngine;

[Cpp2IlInjected.Token(Token = "0x20001AC")]
public class GraphicsTracker : ScriptableObject
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x40006E3")]
	[SerializeField]
	public List<GraphicsQualityProfile> Settings;

	[Cpp2IlInjected.Token(Token = "0x60008D6")]
	[Cpp2IlInjected.Address(RVA = "0x73DFD0", Offset = "0x73CFD0", VA = "0x18073DFD0")]
	public GraphicsTracker()
	{
	}
}

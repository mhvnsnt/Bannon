using System;
using System.Collections.Generic;
using Cpp2IlInjected;
using UnityEngine;

[Serializable]
[Cpp2IlInjected.Token(Token = "0x200008D")]
public class JK3DAtlasData : ScriptableObject
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x40001D7")]
	public List<Mesh> meshes;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x40001D8")]
	public Material staticMat;

	[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
	[Cpp2IlInjected.Token(Token = "0x40001D9")]
	public Material dynamicMat;

	[Cpp2IlInjected.Token(Token = "0x6000288")]
	[Cpp2IlInjected.Address(RVA = "0x3E0980", Offset = "0x3DF980", VA = "0x1803E0980")]
	public Mesh GetMeshWithModelName(string name)
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x6000289")]
	[Cpp2IlInjected.Address(RVA = "0x3E0B50", Offset = "0x3DFB50", VA = "0x1803E0B50")]
	public JK3DAtlasData()
	{
	}
}

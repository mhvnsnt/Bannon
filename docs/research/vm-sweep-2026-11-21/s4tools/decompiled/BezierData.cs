using System;
using Cpp2IlInjected;
using UnityEngine;

[Serializable]
[Cpp2IlInjected.Token(Token = "0x2000009")]
public class BezierData
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x10")]
	[Cpp2IlInjected.Token(Token = "0x400002A")]
	public Transform StartNode;

	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x400002B")]
	public Transform EndNode;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x400002C")]
	public Transform StartTangent;

	[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
	[Cpp2IlInjected.Token(Token = "0x400002D")]
	public Transform EndTangent;

	[Cpp2IlInjected.FieldOffset(Offset = "0x30")]
	[Cpp2IlInjected.Token(Token = "0x400002E")]
	public Vector3[] Points;

	[Cpp2IlInjected.FieldOffset(Offset = "0x38")]
	[Cpp2IlInjected.Token(Token = "0x400002F")]
	public AnimationSpline.AnimationSplineClip AnimationClip;

	[Cpp2IlInjected.Token(Token = "0x600002F")]
	[Cpp2IlInjected.Address(RVA = "0x3C0470", Offset = "0x3BF470", VA = "0x1803C0470")]
	private BezierData(Transform _StartNode, Transform _EndNode, Transform _StartTangent, Transform _EndTangent, Vector3[] _Points, AnimationSpline.AnimationSplineClip _AnimationClip)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000030")]
	[Cpp2IlInjected.Address(RVA = "0x3C04A0", Offset = "0x3BF4A0", VA = "0x1803C04A0")]
	public static BezierData CreateInstance(Transform _StartNode, Transform _EndNode, Transform _StartTangent, Transform _EndTangent, Vector3[] _Points, AnimationSpline.AnimationSplineClip _AnimationClip)
	{
		return null;
	}
}

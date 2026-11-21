using System.Collections.Generic;
using Cpp2IlInjected;
using UnityEngine;

namespace GB.View.Utils;

[Cpp2IlInjected.Token(Token = "0x200077D")]
[RequireComponent(typeof(MeshRenderer))]
public class MeshRendererAlphaTweener : MonoBehaviour
{
	[Cpp2IlInjected.Token(Token = "0x200077E")]
	private enum TweenDirection
	{
		[Cpp2IlInjected.Token(Token = "0x4002643")]
		NONE,
		[Cpp2IlInjected.Token(Token = "0x4002644")]
		IN,
		[Cpp2IlInjected.Token(Token = "0x4002645")]
		OUT
	}

	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x400263C")]
	public float TweenSpeed;

	[Cpp2IlInjected.Token(Token = "0x400263D")]
	private const float FULL_ALPHA = 1f;

	[Cpp2IlInjected.Token(Token = "0x400263E")]
	private const float ZERO_ALPHA = 0f;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x400263F")]
	private MeshRenderer _MeshRenderer;

	[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
	[Cpp2IlInjected.Token(Token = "0x4002640")]
	private TweenDirection _Direction;

	[Cpp2IlInjected.FieldOffset(Offset = "0x30")]
	[Cpp2IlInjected.Token(Token = "0x4002641")]
	private Queue<TweenDirection> _DirectionQueue;

	[Cpp2IlInjected.Token(Token = "0x6002DBF")]
	[Cpp2IlInjected.Address(RVA = "0x682FE0", Offset = "0x681FE0", VA = "0x180682FE0")]
	private void Start()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002DC0")]
	[Cpp2IlInjected.Address(RVA = "0x683020", Offset = "0x682020", VA = "0x180683020")]
	private void Update()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002DC1")]
	[Cpp2IlInjected.Address(RVA = "0x53FBD0", Offset = "0x53EBD0", VA = "0x18053FBD0")]
	public void TweenIn()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002DC2")]
	[Cpp2IlInjected.Address(RVA = "0x682BB0", Offset = "0x681BB0", VA = "0x180682BB0")]
	public void TweenOut()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002DC3")]
	[Cpp2IlInjected.Address(RVA = "0x683070", Offset = "0x682070", VA = "0x180683070")]
	public void EnqueueTweenIn()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002DC4")]
	[Cpp2IlInjected.Address(RVA = "0x6830C0", Offset = "0x6820C0", VA = "0x1806830C0")]
	public void EnqueueTweenOut()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002DC5")]
	[Cpp2IlInjected.Address(RVA = "0x683110", Offset = "0x682110", VA = "0x180683110")]
	private bool Tween()
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x6002DC6")]
	[Cpp2IlInjected.Address(RVA = "0x6832D0", Offset = "0x6822D0", VA = "0x1806832D0")]
	private bool CheckQueue()
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x6002DC7")]
	[Cpp2IlInjected.Address(RVA = "0x682E40", Offset = "0x681E40", VA = "0x180682E40")]
	private bool ClampAlpha(float alpha)
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x6002DC8")]
	[Cpp2IlInjected.Address(RVA = "0x683340", Offset = "0x682340", VA = "0x180683340")]
	private void SetAlpha(float alpha)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002DC9")]
	[Cpp2IlInjected.Address(RVA = "0x683560", Offset = "0x682560", VA = "0x180683560")]
	public MeshRendererAlphaTweener()
	{
	}
}

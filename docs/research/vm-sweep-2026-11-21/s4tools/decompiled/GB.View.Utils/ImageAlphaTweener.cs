using System.Collections.Generic;
using Cpp2IlInjected;
using UnityEngine;
using UnityEngine.UI;

namespace GB.View.Utils;

[Cpp2IlInjected.Token(Token = "0x200077B")]
[RequireComponent(typeof(Image))]
public class ImageAlphaTweener : MonoBehaviour
{
	[Cpp2IlInjected.Token(Token = "0x200077C")]
	private enum TweenDirection
	{
		[Cpp2IlInjected.Token(Token = "0x4002639")]
		NONE,
		[Cpp2IlInjected.Token(Token = "0x400263A")]
		IN,
		[Cpp2IlInjected.Token(Token = "0x400263B")]
		OUT
	}

	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x4002632")]
	public float TweenSpeed;

	[Cpp2IlInjected.Token(Token = "0x4002633")]
	private const float FULL_ALPHA = 1f;

	[Cpp2IlInjected.Token(Token = "0x4002634")]
	private const float ZERO_ALPHA = 0f;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x4002635")]
	private Image _Image;

	[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
	[Cpp2IlInjected.Token(Token = "0x4002636")]
	private TweenDirection _Direction;

	[Cpp2IlInjected.FieldOffset(Offset = "0x30")]
	[Cpp2IlInjected.Token(Token = "0x4002637")]
	private Queue<TweenDirection> _DirectionQueue;

	[Cpp2IlInjected.Token(Token = "0x6002DB4")]
	[Cpp2IlInjected.Address(RVA = "0x6829E0", Offset = "0x6819E0", VA = "0x1806829E0")]
	private void Start()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002DB5")]
	[Cpp2IlInjected.Address(RVA = "0x682A20", Offset = "0x681A20", VA = "0x180682A20")]
	private void Update()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002DB6")]
	[Cpp2IlInjected.Address(RVA = "0x53FBD0", Offset = "0x53EBD0", VA = "0x18053FBD0")]
	public void TweenIn()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002DB7")]
	[Cpp2IlInjected.Address(RVA = "0x682BB0", Offset = "0x681BB0", VA = "0x180682BB0")]
	public void TweenOut()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002DB8")]
	[Cpp2IlInjected.Address(RVA = "0x682BC0", Offset = "0x681BC0", VA = "0x180682BC0")]
	public void EnqueueTweenIn()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002DB9")]
	[Cpp2IlInjected.Address(RVA = "0x682C10", Offset = "0x681C10", VA = "0x180682C10")]
	public void EnqueueTweenOut()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002DBA")]
	[Cpp2IlInjected.Address(RVA = "0x682C60", Offset = "0x681C60", VA = "0x180682C60")]
	private bool Tween()
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x6002DBB")]
	[Cpp2IlInjected.Address(RVA = "0x682DD0", Offset = "0x681DD0", VA = "0x180682DD0")]
	private bool CheckQueue()
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x6002DBC")]
	[Cpp2IlInjected.Address(RVA = "0x682E40", Offset = "0x681E40", VA = "0x180682E40")]
	private bool ClampAlpha(float alpha)
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x6002DBD")]
	[Cpp2IlInjected.Address(RVA = "0x682E80", Offset = "0x681E80", VA = "0x180682E80")]
	private void SetAlpha(float alpha)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002DBE")]
	[Cpp2IlInjected.Address(RVA = "0x682F30", Offset = "0x681F30", VA = "0x180682F30")]
	public ImageAlphaTweener()
	{
	}
}

using System;
using Cpp2IlInjected;
using UnityEngine;

namespace GB.View.Effects;

[Cpp2IlInjected.Token(Token = "0x200076B")]
public abstract class Effect : MonoBehaviour
{
	[Cpp2IlInjected.Token(Token = "0x6002D4C")]
	[Cpp2IlInjected.Address(RVA = "0x67B3D0", Offset = "0x67A3D0", VA = "0x18067B3D0")]
	private void Awake()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002D4D")]
	[Cpp2IlInjected.Address(RVA = "0x67B440", Offset = "0x67A440", VA = "0x18067B440")]
	private void OnDestroy()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002D4E")]
	[Cpp2IlInjected.Address(Slot = "4")]
	public abstract void Play(Action callback, params object[] args);

	[Cpp2IlInjected.Token(Token = "0x6002D4F")]
	[Cpp2IlInjected.Address(Slot = "5")]
	protected abstract string GetEffectKey();

	[Cpp2IlInjected.Token(Token = "0x6002D50")]
	[Cpp2IlInjected.Address(RVA = "0x368500", Offset = "0x367500", VA = "0x180368500")]
	protected Effect()
	{
	}
}

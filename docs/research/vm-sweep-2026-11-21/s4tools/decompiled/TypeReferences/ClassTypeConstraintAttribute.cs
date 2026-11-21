using System;
using Cpp2IlInjected;
using UnityEngine;

namespace TypeReferences;

[Cpp2IlInjected.Token(Token = "0x2000324")]
public abstract class ClassTypeConstraintAttribute : PropertyAttribute
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x10")]
	[Cpp2IlInjected.Token(Token = "0x4001155")]
	private ClassGrouping _grouping;

	[Cpp2IlInjected.FieldOffset(Offset = "0x14")]
	[Cpp2IlInjected.Token(Token = "0x4001156")]
	private bool _allowAbstract;

	[Cpp2IlInjected.Token(Token = "0x17000146")]
	public ClassGrouping Grouping
	{
		[Cpp2IlInjected.Token(Token = "0x6000FF1")]
		[Cpp2IlInjected.Address(RVA = "0x3DE4C0", Offset = "0x3DD4C0", VA = "0x1803DE4C0")]
		get
		{
			return default(ClassGrouping);
		}
		[Cpp2IlInjected.Token(Token = "0x6000FF2")]
		[Cpp2IlInjected.Address(RVA = "0x3862D0", Offset = "0x3852D0", VA = "0x1803862D0")]
		set
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x17000147")]
	public bool AllowAbstract
	{
		[Cpp2IlInjected.Token(Token = "0x6000FF3")]
		[Cpp2IlInjected.Address(RVA = "0x41C840", Offset = "0x41B840", VA = "0x18041C840")]
		get
		{
			return default(bool);
		}
		[Cpp2IlInjected.Token(Token = "0x6000FF4")]
		[Cpp2IlInjected.Address(RVA = "0x41C850", Offset = "0x41B850", VA = "0x18041C850")]
		set
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x6000FF5")]
	[Cpp2IlInjected.Address(RVA = "0x41C860", Offset = "0x41B860", VA = "0x18041C860", Slot = "7")]
	public virtual bool IsConstraintSatisfied(Type type)
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x6000FF6")]
	[Cpp2IlInjected.Address(RVA = "0x41C8B0", Offset = "0x41B8B0", VA = "0x18041C8B0")]
	protected ClassTypeConstraintAttribute()
	{
	}
}

using System;
using System.Runtime.CompilerServices;
using Cpp2IlInjected;

namespace TypeReferences;

[Cpp2IlInjected.Token(Token = "0x2000326")]
[AttributeUsage(AttributeTargets.Field, AllowMultiple = false)]
public sealed class ClassImplementsAttribute : ClassTypeConstraintAttribute
{
	[Cpp2IlInjected.Token(Token = "0x17000149")]
	public Type InterfaceType
	{
		[Cpp2IlInjected.Token(Token = "0x6000FFE")]
		[Cpp2IlInjected.Address(RVA = "0x386A00", Offset = "0x385A00", VA = "0x180386A00")]
		[CompilerGenerated]
		get
		{
			return null;
		}
		[Cpp2IlInjected.Token(Token = "0x6000FFF")]
		[Cpp2IlInjected.Address(RVA = "0x3C7170", Offset = "0x3C6170", VA = "0x1803C7170")]
		[CompilerGenerated]
		private set
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x6000FFC")]
	[Cpp2IlInjected.Address(RVA = "0x41C8B0", Offset = "0x41B8B0", VA = "0x18041C8B0")]
	public ClassImplementsAttribute()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000FFD")]
	[Cpp2IlInjected.Address(RVA = "0x41C8C0", Offset = "0x41B8C0", VA = "0x18041C8C0")]
	public ClassImplementsAttribute(Type interfaceType)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001000")]
	[Cpp2IlInjected.Address(RVA = "0x41C990", Offset = "0x41B990", VA = "0x18041C990", Slot = "7")]
	public override bool IsConstraintSatisfied(Type type)
	{
		return default(bool);
	}
}

using System;
using System.Runtime.CompilerServices;
using Cpp2IlInjected;

namespace TypeReferences;

[Cpp2IlInjected.Token(Token = "0x2000325")]
[AttributeUsage(AttributeTargets.Field, AllowMultiple = false)]
public sealed class ClassExtendsAttribute : ClassTypeConstraintAttribute
{
	[Cpp2IlInjected.Token(Token = "0x17000148")]
	public Type BaseType
	{
		[Cpp2IlInjected.Token(Token = "0x6000FF9")]
		[Cpp2IlInjected.Address(RVA = "0x386A00", Offset = "0x385A00", VA = "0x180386A00")]
		[CompilerGenerated]
		get
		{
			return null;
		}
		[Cpp2IlInjected.Token(Token = "0x6000FFA")]
		[Cpp2IlInjected.Address(RVA = "0x3C7170", Offset = "0x3C6170", VA = "0x1803C7170")]
		[CompilerGenerated]
		private set
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x6000FF7")]
	[Cpp2IlInjected.Address(RVA = "0x41C8B0", Offset = "0x41B8B0", VA = "0x18041C8B0")]
	public ClassExtendsAttribute()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000FF8")]
	[Cpp2IlInjected.Address(RVA = "0x41C8C0", Offset = "0x41B8C0", VA = "0x18041C8C0")]
	public ClassExtendsAttribute(Type baseType)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000FFB")]
	[Cpp2IlInjected.Address(RVA = "0x41C8D0", Offset = "0x41B8D0", VA = "0x18041C8D0", Slot = "7")]
	public override bool IsConstraintSatisfied(Type type)
	{
		return default(bool);
	}
}

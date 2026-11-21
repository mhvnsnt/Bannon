using System;
using Cpp2IlInjected;
using UnityEngine;

namespace TypeReferences;

[Serializable]
[Cpp2IlInjected.Token(Token = "0x2000327")]
public sealed class ClassTypeReference : ISerializationCallbackReceiver
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x10")]
	[Cpp2IlInjected.Token(Token = "0x4001159")]
	[SerializeField]
	private string _classRef;

	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x400115A")]
	private Type _type;

	[Cpp2IlInjected.Token(Token = "0x1700014A")]
	public Type Type
	{
		[Cpp2IlInjected.Token(Token = "0x6001007")]
		[Cpp2IlInjected.Address(RVA = "0x386A00", Offset = "0x385A00", VA = "0x180386A00")]
		get
		{
			return null;
		}
		[Cpp2IlInjected.Token(Token = "0x6001008")]
		[Cpp2IlInjected.Address(RVA = "0x41CD10", Offset = "0x41BD10", VA = "0x18041CD10")]
		set
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x6001001")]
	[Cpp2IlInjected.Address(RVA = "0x41CA90", Offset = "0x41BA90", VA = "0x18041CA90")]
	public static string GetClassRef(Type type)
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x6001002")]
	[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40")]
	public ClassTypeReference()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001003")]
	[Cpp2IlInjected.Address(RVA = "0x41CB70", Offset = "0x41BB70", VA = "0x18041CB70")]
	public ClassTypeReference(string assemblyQualifiedClassName)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001004")]
	[Cpp2IlInjected.Address(RVA = "0x41CC10", Offset = "0x41BC10", VA = "0x18041CC10")]
	public ClassTypeReference(Type type)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001005")]
	[Cpp2IlInjected.Address(RVA = "0x41CC20", Offset = "0x41BC20", VA = "0x18041CC20", Slot = "5")]
	void ISerializationCallbackReceiver.OnAfterDeserialize()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001006")]
	[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40", Slot = "4")]
	void ISerializationCallbackReceiver.OnBeforeSerialize()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001009")]
	[Cpp2IlInjected.Address(RVA = "0x41CF10", Offset = "0x41BF10", VA = "0x18041CF10")]
	public static implicit operator string(ClassTypeReference typeReference)
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x600100A")]
	[Cpp2IlInjected.Address(RVA = "0x41CF30", Offset = "0x41BF30", VA = "0x18041CF30")]
	public static implicit operator Type(ClassTypeReference typeReference)
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x600100B")]
	[Cpp2IlInjected.Address(RVA = "0x41CF50", Offset = "0x41BF50", VA = "0x18041CF50")]
	public static implicit operator ClassTypeReference(Type type)
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x600100C")]
	[Cpp2IlInjected.Address(RVA = "0x41CFB0", Offset = "0x41BFB0", VA = "0x18041CFB0", Slot = "3")]
	public override string ToString()
	{
		return null;
	}
}

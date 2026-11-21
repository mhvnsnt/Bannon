using System.Collections.Generic;
using System.Runtime.InteropServices;
using Cpp2IlInjected;
using UnityEngine;

[Cpp2IlInjected.Token(Token = "0x2000176")]
public class TaggedObjectManager
{
	[Cpp2IlInjected.Token(Token = "0x2000177")]
	public enum DamageType
	{
		[Cpp2IlInjected.Token(Token = "0x400060A")]
		None,
		[Cpp2IlInjected.Token(Token = "0x400060B")]
		Default,
		[Cpp2IlInjected.Token(Token = "0x400060C")]
		Harmful,
		[Cpp2IlInjected.Token(Token = "0x400060D")]
		Deadly
	}

	[Cpp2IlInjected.Token(Token = "0x2000178")]
	public enum GrabType
	{
		[Cpp2IlInjected.Token(Token = "0x400060F")]
		None,
		[Cpp2IlInjected.Token(Token = "0x4000610")]
		Gripable,
		[Cpp2IlInjected.Token(Token = "0x4000611")]
		Climbable
	}

	[Cpp2IlInjected.Token(Token = "0x2000179")]
	public enum TargetType
	{
		[Cpp2IlInjected.Token(Token = "0x4000613")]
		None,
		[Cpp2IlInjected.Token(Token = "0x4000614")]
		PropLowPriority,
		[Cpp2IlInjected.Token(Token = "0x4000615")]
		PropMediumPriority,
		[Cpp2IlInjected.Token(Token = "0x4000616")]
		PropHighPriority,
		[Cpp2IlInjected.Token(Token = "0x4000617")]
		BodyLowPriority,
		[Cpp2IlInjected.Token(Token = "0x4000618")]
		BodyMediumPriority,
		[Cpp2IlInjected.Token(Token = "0x4000619")]
		BodyHighPriority
	}

	[Cpp2IlInjected.Token(Token = "0x200017A")]
	private struct TaggedObjectsStruct
	{
		[Cpp2IlInjected.FieldOffset(Offset = "0x0")]
		[Cpp2IlInjected.Token(Token = "0x400061A")]
		public GameObject go;

		[Cpp2IlInjected.FieldOffset(Offset = "0x8")]
		[Cpp2IlInjected.Token(Token = "0x400061B")]
		public GrabType grabType;

		[Cpp2IlInjected.FieldOffset(Offset = "0xC")]
		[Cpp2IlInjected.Token(Token = "0x400061C")]
		public TargetType targetType;

		[Cpp2IlInjected.FieldOffset(Offset = "0x10")]
		[Cpp2IlInjected.Token(Token = "0x400061D")]
		public DamageType damageType;

		[Cpp2IlInjected.Token(Token = "0x60007F9")]
		[Cpp2IlInjected.Address(RVA = "0x72B970", Offset = "0x72A970", VA = "0x18072B970")]
		public TaggedObjectsStruct(GameObject _go, GrabType _grabType, TargetType _targetType, DamageType _damageType)
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x4000608")]
	private static List<TaggedObjectsStruct> taggedObjects;

	[Cpp2IlInjected.Token(Token = "0x60007F3")]
	[Cpp2IlInjected.Address(RVA = "0x72ABF0", Offset = "0x729BF0", VA = "0x18072ABF0")]
	public static void RemoveTaggedObject(GameObject go)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60007F4")]
	[Cpp2IlInjected.Address(RVA = "0x72AE70", Offset = "0x729E70", VA = "0x18072AE70")]
	public static void SetTaggedObject(GameObject go, DamageType damgeType, GrabType grabType, TargetType targetType)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60007F5")]
	[Cpp2IlInjected.Address(RVA = "0x72B230", Offset = "0x72A230", VA = "0x18072B230")]
	public static GameObject GetClosestTarget(Vector3 position, [Out] TargetType outType)
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x60007F6")]
	[Cpp2IlInjected.Address(RVA = "0x72B470", Offset = "0x72A470", VA = "0x18072B470")]
	public static GameObject GetClosestTargetInFov(Transform onlooker, float maxFov, [Out] TargetType outType)
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x60007F7")]
	[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40")]
	public TaggedObjectManager()
	{
	}
}

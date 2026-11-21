using System.Collections.Generic;
using System.Runtime.CompilerServices;
using Cpp2IlInjected;
using UnityEngine;

namespace Femur;

[Cpp2IlInjected.Token(Token = "0x2000338")]
public class ActorManager : MonoBehaviour
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x40011D1")]
	private Dictionary<Transform, Actor> m_ActorTransforms;

	[Cpp2IlInjected.Token(Token = "0x1700016B")]
	public static ActorManager Instance
	{
		[Cpp2IlInjected.Token(Token = "0x60010B4")]
		[Cpp2IlInjected.Address(RVA = "0x427CD0", Offset = "0x426CD0", VA = "0x180427CD0")]
		[CompilerGenerated]
		get
		{
			return null;
		}
		[Cpp2IlInjected.Token(Token = "0x60010B5")]
		[Cpp2IlInjected.Address(RVA = "0x427D10", Offset = "0x426D10", VA = "0x180427D10")]
		[CompilerGenerated]
		private set
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x60010B6")]
	[Cpp2IlInjected.Address(RVA = "0x427D50", Offset = "0x426D50", VA = "0x180427D50")]
	private void Awake()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60010B7")]
	[Cpp2IlInjected.Address(RVA = "0x427F00", Offset = "0x426F00", VA = "0x180427F00")]
	public void AddActorTransform(Transform actorTransform, Actor actor)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60010B8")]
	[Cpp2IlInjected.Address(RVA = "0x427F80", Offset = "0x426F80", VA = "0x180427F80")]
	public void RemoveActorTransform(Transform actorTransform)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60010B9")]
	[Cpp2IlInjected.Address(RVA = "0x427FE0", Offset = "0x426FE0", VA = "0x180427FE0")]
	public bool ContainsActor(Transform actorTransform)
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x60010BA")]
	[Cpp2IlInjected.Address(RVA = "0x428050", Offset = "0x427050", VA = "0x180428050")]
	public Actor GetActor(Transform actorTransform)
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x60010BB")]
	[Cpp2IlInjected.Address(RVA = "0x4280B0", Offset = "0x4270B0", VA = "0x1804280B0")]
	public ActorManager()
	{
	}
}

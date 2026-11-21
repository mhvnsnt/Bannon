using System.Collections.Generic;
using Cpp2IlInjected;
using UnityEngine;

[Cpp2IlInjected.Token(Token = "0x20000A8")]
public class AutoJointV2 : MonoBehaviour
{
	[Cpp2IlInjected.Token(Token = "0x20000A9")]
	private enum State
	{
		[Cpp2IlInjected.Token(Token = "0x400022D")]
		Good,
		[Cpp2IlInjected.Token(Token = "0x400022E")]
		Warning,
		[Cpp2IlInjected.Token(Token = "0x400022F")]
		Failed,
		[Cpp2IlInjected.Token(Token = "0x4000230")]
		Root
	}

	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x4000229")]
	public float searchRadius;

	[Cpp2IlInjected.FieldOffset(Offset = "0x1C")]
	[Cpp2IlInjected.Token(Token = "0x400022A")]
	private State goodState;

	[Cpp2IlInjected.Token(Token = "0x400022B")]
	private static List<Rigidbody> _collidersRigidbody;

	[Cpp2IlInjected.Token(Token = "0x600030A")]
	[Cpp2IlInjected.Address(RVA = "0x3E5330", Offset = "0x3E4330", VA = "0x1803E5330")]
	public Rigidbody GetConnecting()
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x600030B")]
	[Cpp2IlInjected.Address(RVA = "0x3E5470", Offset = "0x3E4470", VA = "0x1803E5470")]
	public List<Rigidbody> FindRigidbodyNear()
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x600030C")]
	[Cpp2IlInjected.Address(RVA = "0x3E5B10", Offset = "0x3E4B10", VA = "0x1803E5B10")]
	public bool BuildJoints()
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x600030D")]
	[Cpp2IlInjected.Address(RVA = "0x3E5C70", Offset = "0x3E4C70", VA = "0x1803E5C70")]
	private void OnValidate()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600030E")]
	[Cpp2IlInjected.Address(RVA = "0x3E6020", Offset = "0x3E5020", VA = "0x1803E6020")]
	private void OnDrawGizmos()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600030F")]
	[Cpp2IlInjected.Address(RVA = "0x3E62A0", Offset = "0x3E52A0", VA = "0x1803E62A0")]
	public AutoJointV2()
	{
	}
}

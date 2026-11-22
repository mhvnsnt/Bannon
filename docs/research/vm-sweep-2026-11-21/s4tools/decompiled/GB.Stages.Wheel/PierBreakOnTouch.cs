using Cpp2IlInjected;
using GB.Environment.Breakable;
using UnityEngine;

namespace GB.Stages.Wheel;

[Cpp2IlInjected.Token(Token = "0x200052D")]
public class PierBreakOnTouch : MonoBehaviour
{
	[Cpp2IlInjected.Token(Token = "0x4001A9E")]
	private const string _actorTag = "Actor";

	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x4001A9F")]
	[SerializeField]
	private MonoBehaviour _iBreakableObjectRaw;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x4001AA0")]
	private IBreakable _iBreakable;

	[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
	[Cpp2IlInjected.Token(Token = "0x4001AA1")]
	private int _neededLayer;

	[Cpp2IlInjected.Token(Token = "0x6001D82")]
	[Cpp2IlInjected.Address(RVA = "0x550EC0", Offset = "0x54FEC0", VA = "0x180550EC0")]
	private void Awake()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001D83")]
	[Cpp2IlInjected.Address(RVA = "0x5510A0", Offset = "0x5500A0", VA = "0x1805510A0")]
	private void OnCollisionEnter(Collision collision)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001D84")]
	[Cpp2IlInjected.Address(RVA = "0x5511C0", Offset = "0x5501C0", VA = "0x1805511C0")]
	private void OnValidate()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001D85")]
	[Cpp2IlInjected.Address(RVA = "0x368500", Offset = "0x367500", VA = "0x180368500")]
	public PierBreakOnTouch()
	{
	}
}

using Cpp2IlInjected;
using UnityEngine;

namespace GB.Game.Health;

[Cpp2IlInjected.Token(Token = "0x200068D")]
public class CollisionDamageTaker : MonoBehaviour
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x40021A7")]
	[SerializeField]
	private HealthTracker _healthTracker;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x40021A8")]
	[SerializeField]
	private bool _serverOnly;

	[Cpp2IlInjected.FieldOffset(Offset = "0x24")]
	[Cpp2IlInjected.Token(Token = "0x40021A9")]
	[SerializeField]
	private float _defaultMass;

	[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
	[Cpp2IlInjected.Token(Token = "0x40021AA")]
	[SerializeField]
	private bool _hasBody;

	[Cpp2IlInjected.FieldOffset(Offset = "0x30")]
	[Cpp2IlInjected.Token(Token = "0x40021AB")]
	[SerializeField]
	private Collider[] _body;

	[Cpp2IlInjected.Token(Token = "0x6002769")]
	[Cpp2IlInjected.Address(RVA = "0x60AB30", Offset = "0x609B30", VA = "0x18060AB30")]
	private void Awake()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600276A")]
	[Cpp2IlInjected.Address(RVA = "0x60AC80", Offset = "0x609C80", VA = "0x18060AC80")]
	private void OnEnable()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600276B")]
	[Cpp2IlInjected.Address(RVA = "0x60AD20", Offset = "0x609D20", VA = "0x18060AD20")]
	private void OnCollisionEnter(Collision collision)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600276C")]
	[Cpp2IlInjected.Address(RVA = "0x60B340", Offset = "0x60A340", VA = "0x18060B340")]
	public CollisionDamageTaker()
	{
	}
}

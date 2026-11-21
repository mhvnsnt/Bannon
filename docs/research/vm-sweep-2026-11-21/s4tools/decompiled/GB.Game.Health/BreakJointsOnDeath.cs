using Cpp2IlInjected;
using GB.Game.Health.Effects;
using GB.Game.Health.Events;
using UnityEngine;

namespace GB.Game.Health;

[Cpp2IlInjected.Token(Token = "0x200068C")]
public class BreakJointsOnDeath : MonoBehaviour, DeathEffect
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x40021A5")]
	[SerializeField]
	private Joint[] _breakJoints;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x40021A6")]
	[SerializeField]
	private bool _serverOnly;

	[Cpp2IlInjected.Token(Token = "0x6002765")]
	[Cpp2IlInjected.Address(RVA = "0x60A780", Offset = "0x609780", VA = "0x18060A780")]
	private void Awake()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002766")]
	[Cpp2IlInjected.Address(RVA = "0x60A7D0", Offset = "0x6097D0", VA = "0x18060A7D0")]
	private void OnEnable()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002767")]
	[Cpp2IlInjected.Address(RVA = "0x60A870", Offset = "0x609870", VA = "0x18060A870", Slot = "4")]
	public void OnDeath(DeathEvent arg)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002768")]
	[Cpp2IlInjected.Address(RVA = "0x60AAE0", Offset = "0x609AE0", VA = "0x18060AAE0")]
	public BreakJointsOnDeath()
	{
	}
}

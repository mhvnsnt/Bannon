using Cpp2IlInjected;
using UnityEngine;

namespace GB.Game.Tool;

[Cpp2IlInjected.Token(Token = "0x200063E")]
public class ExplosionVolume : PhysicsVolumeBase
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x58")]
	[Cpp2IlInjected.Token(Token = "0x400209A")]
	[Header("Explosion")]
	public Vector3 _explosionOrigin;

	[Cpp2IlInjected.FieldOffset(Offset = "0x64")]
	[Cpp2IlInjected.Token(Token = "0x400209B")]
	public float _explosionForce;

	[Cpp2IlInjected.FieldOffset(Offset = "0x68")]
	[Cpp2IlInjected.Token(Token = "0x400209C")]
	public float _explosionRadius;

	[Cpp2IlInjected.FieldOffset(Offset = "0x6C")]
	[Cpp2IlInjected.Token(Token = "0x400209D")]
	public float _explosionUplift;

	[Cpp2IlInjected.Token(Token = "0x600261F")]
	[Cpp2IlInjected.Address(RVA = "0x5F9BA0", Offset = "0x5F8BA0", VA = "0x1805F9BA0", Slot = "5")]
	[ContextMenu("Trigger")]
	public override void TriggerEffect()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002620")]
	[Cpp2IlInjected.Address(RVA = "0x5F9DF0", Offset = "0x5F8DF0", VA = "0x1805F9DF0")]
	private void OnDrawGizmosSelected()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002621")]
	[Cpp2IlInjected.Address(RVA = "0x5FA450", Offset = "0x5F9450", VA = "0x1805FA450")]
	public ExplosionVolume()
	{
	}
}

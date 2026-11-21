using Cpp2IlInjected;
using Femur;
using GB.Gamemodes;
using GB.Utils;
using UnityEngine;

namespace GB.Game;

[Cpp2IlInjected.Token(Token = "0x2000628")]
public class KillVolume : MonoBehaviour
{
	[Cpp2IlInjected.Token(Token = "0x2000629")]
	private enum ControlledTypes
	{
		[Cpp2IlInjected.Token(Token = "0x4001FE8")]
		Animation = 1,
		[Cpp2IlInjected.Token(Token = "0x4001FE9")]
		AI = 2,
		[Cpp2IlInjected.Token(Token = "0x4001FEA")]
		Human = 4
	}

	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x4001FE0")]
	[SerializeField]
	private bool _despawn;

	[Cpp2IlInjected.FieldOffset(Offset = "0x1C")]
	[Cpp2IlInjected.Token(Token = "0x4001FE1")]
	[EnumUtils.EnumFlags]
	[SerializeField]
	private GameModeEnum _neededMode;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x4001FE2")]
	[SerializeField]
	private int _gangID;

	[Cpp2IlInjected.FieldOffset(Offset = "0x24")]
	[Cpp2IlInjected.Token(Token = "0x4001FE3")]
	[EnumUtils.EnumFlags]
	[SerializeField]
	private ControlledTypes _neededController;

	[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
	[Cpp2IlInjected.Token(Token = "0x4001FE4")]
	[SerializeField]
	private Actor.DeathType _deathType;

	[Cpp2IlInjected.FieldOffset(Offset = "0x2C")]
	[Cpp2IlInjected.Token(Token = "0x4001FE5")]
	[SerializeField]
	private bool _killInvulnerable;

	[Cpp2IlInjected.FieldOffset(Offset = "0x2D")]
	[Cpp2IlInjected.Token(Token = "0x4001FE6")]
	[SerializeField]
	private bool _killImmortal;

	[Cpp2IlInjected.Token(Token = "0x170003BC")]
	public bool Despawn
	{
		[Cpp2IlInjected.Token(Token = "0x6002590")]
		[Cpp2IlInjected.Address(RVA = "0x3B5280", Offset = "0x3B4280", VA = "0x1803B5280")]
		get
		{
			return default(bool);
		}
	}

	[Cpp2IlInjected.Token(Token = "0x170003BD")]
	public Actor.DeathType DeathType
	{
		[Cpp2IlInjected.Token(Token = "0x6002591")]
		[Cpp2IlInjected.Address(RVA = "0x529950", Offset = "0x528950", VA = "0x180529950")]
		get
		{
			return default(Actor.DeathType);
		}
	}

	[Cpp2IlInjected.Token(Token = "0x170003BE")]
	public bool CanKillImmortal
	{
		[Cpp2IlInjected.Token(Token = "0x6002592")]
		[Cpp2IlInjected.Address(RVA = "0x5EB0D0", Offset = "0x5EA0D0", VA = "0x1805EB0D0")]
		get
		{
			return default(bool);
		}
	}

	[Cpp2IlInjected.Token(Token = "0x6002593")]
	[Cpp2IlInjected.Address(RVA = "0x5EB0E0", Offset = "0x5EA0E0", VA = "0x1805EB0E0")]
	public bool CanKill(Actor checking)
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x6002594")]
	[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40", Slot = "4")]
	public virtual void ExtraEffect(Actor actor)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002595")]
	[Cpp2IlInjected.Address(RVA = "0x5EB1C0", Offset = "0x5EA1C0", VA = "0x1805EB1C0")]
	public KillVolume()
	{
	}
}

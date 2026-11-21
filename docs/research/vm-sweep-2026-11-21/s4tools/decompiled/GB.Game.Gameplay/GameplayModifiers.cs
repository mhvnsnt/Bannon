using System;
using System.Runtime.CompilerServices;
using Cpp2IlInjected;
using UnityEngine;

namespace GB.Game.Gameplay;

[Cpp2IlInjected.Token(Token = "0x2000683")]
public static class GameplayModifiers
{
	[Cpp2IlInjected.Token(Token = "0x400217C")]
	public static float punchStrengthMul;

	[Cpp2IlInjected.Token(Token = "0x400217D")]
	public static float punchForceMul;

	[Cpp2IlInjected.Token(Token = "0x400217E")]
	public static float grabStrengthMul;

	[Cpp2IlInjected.Token(Token = "0x400217F")]
	public static float headScaleMul;

	[Cpp2IlInjected.Token(Token = "0x4002180")]
	public static float bodyScaleMul;

	[Cpp2IlInjected.Token(Token = "0x4002181")]
	public static float jumpForceMul;

	[Cpp2IlInjected.Token(Token = "0x4002182")]
	public static float moveSpeedMul;

	[Cpp2IlInjected.Token(Token = "0x4002183")]
	public static float damageTakenMul;

	[Cpp2IlInjected.Token(Token = "0x4002184")]
	public static float throwStrengthMul;

	[Cpp2IlInjected.Token(Token = "0x4002185")]
	public static bool isSticky;

	[Cpp2IlInjected.Token(Token = "0x4002186")]
	private static Vector3 _gravity;

	[Cpp2IlInjected.Token(Token = "0x170003E0")]
	public static Vector3 gravity
	{
		[Cpp2IlInjected.Token(Token = "0x600273E")]
		[Cpp2IlInjected.Address(RVA = "0x6084B0", Offset = "0x6074B0", VA = "0x1806084B0")]
		get
		{
			return default(Vector3);
		}
		[Cpp2IlInjected.Token(Token = "0x600273F")]
		[Cpp2IlInjected.Address(RVA = "0x608520", Offset = "0x607520", VA = "0x180608520")]
		set
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x14000072")]
	public static event Action OnModifiersUpdate
	{
		[Cpp2IlInjected.Token(Token = "0x600273C")]
		[Cpp2IlInjected.Address(RVA = "0x6082D0", Offset = "0x6072D0", VA = "0x1806082D0")]
		[CompilerGenerated]
		add
		{
		}
		[Cpp2IlInjected.Token(Token = "0x600273D")]
		[Cpp2IlInjected.Address(RVA = "0x6083C0", Offset = "0x6073C0", VA = "0x1806083C0")]
		[CompilerGenerated]
		remove
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x600273B")]
	[Cpp2IlInjected.Address(RVA = "0x608270", Offset = "0x607270", VA = "0x180608270")]
	[RuntimeInitializeOnLoadMethod(RuntimeInitializeLoadType.SubsystemRegistration)]
	private static void ResetStatics()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002740")]
	[Cpp2IlInjected.Address(RVA = "0x6085E0", Offset = "0x6075E0", VA = "0x1806085E0")]
	public static void ResetModifiers()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002741")]
	[Cpp2IlInjected.Address(RVA = "0x6087D0", Offset = "0x6077D0", VA = "0x1806087D0")]
	public static void ApplyUpdates()
	{
	}
}

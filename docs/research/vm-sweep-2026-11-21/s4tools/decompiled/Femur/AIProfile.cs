using System;
using Cpp2IlInjected;
using UnityEngine;

namespace Femur;

[Cpp2IlInjected.Token(Token = "0x2000344")]
[CreateAssetMenu(fileName = "NewAIProfile", menuName = "Gang Beasts/AI/New Profile")]
public class AIProfile : ScriptableObject
{
	[Serializable]
	[Cpp2IlInjected.Token(Token = "0x2000345")]
	public class DifficultyCurve
	{
		[Cpp2IlInjected.Token(Token = "0x2000346")]
		public enum DifficultyCurveType
		{
			[Cpp2IlInjected.Token(Token = "0x4001257")]
			Constant,
			[Cpp2IlInjected.Token(Token = "0x4001258")]
			Linear,
			[Cpp2IlInjected.Token(Token = "0x4001259")]
			Custom
		}

		[Cpp2IlInjected.FieldOffset(Offset = "0x10")]
		[Cpp2IlInjected.Token(Token = "0x4001254")]
		[SerializeField]
		private DifficultyCurveType _curveType;

		[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
		[Cpp2IlInjected.Token(Token = "0x4001255")]
		[SerializeField]
		private AnimationCurve _curve;

		[Cpp2IlInjected.Token(Token = "0x6001110")]
		[Cpp2IlInjected.Address(RVA = "0x457BD0", Offset = "0x456BD0", VA = "0x180457BD0")]
		public float GetValue(float difficulty)
		{
			return default(float);
		}

		[Cpp2IlInjected.Token(Token = "0x6001111")]
		[Cpp2IlInjected.Address(RVA = "0x457C40", Offset = "0x456C40", VA = "0x180457C40")]
		public DifficultyCurve(float constant)
		{
		}

		[Cpp2IlInjected.Token(Token = "0x6001112")]
		[Cpp2IlInjected.Address(RVA = "0x457C40", Offset = "0x456C40", VA = "0x180457C40")]
		public void SetConstant(float constant)
		{
		}

		[Cpp2IlInjected.Token(Token = "0x6001113")]
		[Cpp2IlInjected.Address(RVA = "0x457C70", Offset = "0x456C70", VA = "0x180457C70")]
		public DifficultyCurve(float beginningDifficulty, float endDifficulty)
		{
		}

		[Cpp2IlInjected.Token(Token = "0x6001114")]
		[Cpp2IlInjected.Address(RVA = "0x457C70", Offset = "0x456C70", VA = "0x180457C70")]
		public void SetLinear(float beginningDifficulty, float endDifficulty)
		{
		}

		[Cpp2IlInjected.Token(Token = "0x6001115")]
		[Cpp2IlInjected.Address(RVA = "0x41C8C0", Offset = "0x41B8C0", VA = "0x18041C8C0")]
		public DifficultyCurve(AnimationCurve curve)
		{
		}

		[Cpp2IlInjected.Token(Token = "0x6001116")]
		[Cpp2IlInjected.Address(RVA = "0x41C8C0", Offset = "0x41B8C0", VA = "0x18041C8C0")]
		public void SetCustom(AnimationCurve curve)
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x4001248")]
	private const int MAX_PLAYER_COUNT = 8;

	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x4001249")]
	public DifficultyCurve _punchDelayModifier;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x400124A")]
	public DifficultyCurve _liftTimerModiferr;

	[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
	[Cpp2IlInjected.Token(Token = "0x400124B")]
	public DifficultyCurve _aiForceFollowDistancer;

	[Cpp2IlInjected.FieldOffset(Offset = "0x30")]
	[Cpp2IlInjected.Token(Token = "0x400124C")]
	public DifficultyCurve _reachDistance;

	[Cpp2IlInjected.FieldOffset(Offset = "0x38")]
	[Cpp2IlInjected.Token(Token = "0x400124D")]
	public DifficultyCurve _punchFollowTime;

	[Cpp2IlInjected.FieldOffset(Offset = "0x40")]
	[Cpp2IlInjected.Token(Token = "0x400124E")]
	public DifficultyCurve _moveSpeedModifer;

	[Cpp2IlInjected.FieldOffset(Offset = "0x48")]
	[Cpp2IlInjected.Token(Token = "0x400124F")]
	public DifficultyCurve _punchForceModifer;

	[Cpp2IlInjected.FieldOffset(Offset = "0x50")]
	[Cpp2IlInjected.Token(Token = "0x4001250")]
	public DifficultyCurve _punchDamageModifer;

	[Cpp2IlInjected.FieldOffset(Offset = "0x58")]
	[Cpp2IlInjected.Token(Token = "0x4001251")]
	public DifficultyCurve _punchWindup;

	[Cpp2IlInjected.FieldOffset(Offset = "0x60")]
	[Cpp2IlInjected.Token(Token = "0x4001252")]
	public DifficultyCurve _revivalStartTime;

	[Cpp2IlInjected.FieldOffset(Offset = "0x68")]
	[Cpp2IlInjected.Token(Token = "0x4001253")]
	public DifficultyCurve _recievedDamageModifer;

	[Cpp2IlInjected.Token(Token = "0x600110C")]
	[Cpp2IlInjected.Address(RVA = "0x457570", Offset = "0x456570", VA = "0x180457570")]
	public void ProcessActor(Actor actor, int playerCount, float difficultyModifer)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600110D")]
	[Cpp2IlInjected.Address(RVA = "0x457850", Offset = "0x456850", VA = "0x180457850")]
	public float CalcuateDifficulty(int playerCount, float difficultyModifer)
	{
		return default(float);
	}

	[Cpp2IlInjected.Token(Token = "0x600110E")]
	[Cpp2IlInjected.Address(RVA = "0x457880", Offset = "0x456880", VA = "0x180457880")]
	public float CalculateDifficultyBasedValue(AnimationCurve value, float difficulty)
	{
		return default(float);
	}

	[Cpp2IlInjected.Token(Token = "0x600110F")]
	[Cpp2IlInjected.Address(RVA = "0x4578F0", Offset = "0x4568F0", VA = "0x1804578F0")]
	public AIProfile()
	{
	}
}

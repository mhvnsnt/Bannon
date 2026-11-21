using Cpp2IlInjected;
using UnityEngine;

namespace GB.Stages.Wheel;

[Cpp2IlInjected.Token(Token = "0x200052A")]
public class PierBreakInfluence : MonoBehaviour
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x4001A95")]
	public float _effect;

	[Cpp2IlInjected.FieldOffset(Offset = "0x1C")]
	[Cpp2IlInjected.Token(Token = "0x4001A96")]
	public float _minimumRange;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x4001A97")]
	public float _maximumRange;

	[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
	[Cpp2IlInjected.Token(Token = "0x4001A98")]
	public AnimationCurve _effectCurve;

	[Cpp2IlInjected.Token(Token = "0x6001D73")]
	[Cpp2IlInjected.Address(RVA = "0x5303D0", Offset = "0x52F3D0", VA = "0x1805303D0")]
	private void OnDrawGizmos()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001D74")]
	[Cpp2IlInjected.Address(RVA = "0x5306B0", Offset = "0x52F6B0", VA = "0x1805306B0")]
	public float GetEffectAtPosition(Vector3 position)
	{
		return default(float);
	}

	[Cpp2IlInjected.Token(Token = "0x6001D75")]
	[Cpp2IlInjected.Address(RVA = "0x530900", Offset = "0x52F900", VA = "0x180530900")]
	public PierBreakInfluence()
	{
	}
}

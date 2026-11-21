using Cpp2IlInjected;
using UnityEngine;

namespace GB.Game.PlayArea;

[Cpp2IlInjected.Token(Token = "0x2000639")]
public class PlayAreaSphere : MonoBehaviour, IPlayArea
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x4002089")]
	[SerializeField]
	private Vector3 _centre;

	[Cpp2IlInjected.FieldOffset(Offset = "0x24")]
	[Cpp2IlInjected.Token(Token = "0x400208A")]
	[SerializeField]
	private float _range;

	[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
	[Cpp2IlInjected.Token(Token = "0x400208B")]
	[SerializeField]
	private bool _updateScale;

	[Cpp2IlInjected.FieldOffset(Offset = "0x2C")]
	[Cpp2IlInjected.Token(Token = "0x400208C")]
	private float _activeRange;

	[Cpp2IlInjected.FieldOffset(Offset = "0x30")]
	[Cpp2IlInjected.Token(Token = "0x400208D")]
	private Vector3 _activeCentre;

	[Cpp2IlInjected.Token(Token = "0x6002607")]
	[Cpp2IlInjected.Address(RVA = "0x5F8C10", Offset = "0x5F7C10", VA = "0x1805F8C10")]
	private void OnEnable()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002608")]
	[Cpp2IlInjected.Address(RVA = "0x5F8C70", Offset = "0x5F7C70", VA = "0x1805F8C70")]
	private void OnDisable()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002609")]
	[Cpp2IlInjected.Address(RVA = "0x5F8CC0", Offset = "0x5F7CC0", VA = "0x1805F8CC0")]
	public void UpdateArea()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600260A")]
	[Cpp2IlInjected.Address(RVA = "0x5F9110", Offset = "0x5F8110", VA = "0x1805F9110", Slot = "4")]
	public bool InArea(Vector3 point)
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x600260B")]
	[Cpp2IlInjected.Address(RVA = "0x5F91A0", Offset = "0x5F81A0", VA = "0x1805F91A0")]
	public PlayAreaSphere()
	{
	}
}

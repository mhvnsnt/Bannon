using Cpp2IlInjected;
using UnityEngine;

namespace GB.Game.PlayArea;

[Cpp2IlInjected.Token(Token = "0x2000638")]
public class PlayAreaCube : MonoBehaviour, IPlayArea
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x4002084")]
	[SerializeField]
	private Vector3 _centre;

	[Cpp2IlInjected.FieldOffset(Offset = "0x24")]
	[Cpp2IlInjected.Token(Token = "0x4002085")]
	[SerializeField]
	private Vector3 _range;

	[Cpp2IlInjected.FieldOffset(Offset = "0x30")]
	[Cpp2IlInjected.Token(Token = "0x4002086")]
	[SerializeField]
	private bool _updateScale;

	[Cpp2IlInjected.FieldOffset(Offset = "0x34")]
	[Cpp2IlInjected.Token(Token = "0x4002087")]
	private Vector3 _activeScale;

	[Cpp2IlInjected.FieldOffset(Offset = "0x40")]
	[Cpp2IlInjected.Token(Token = "0x4002088")]
	private Vector3 _activeCentre;

	[Cpp2IlInjected.Token(Token = "0x6002602")]
	[Cpp2IlInjected.Address(RVA = "0x5F83C0", Offset = "0x5F73C0", VA = "0x1805F83C0")]
	private void OnEnable()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002603")]
	[Cpp2IlInjected.Address(RVA = "0x5F8420", Offset = "0x5F7420", VA = "0x1805F8420")]
	private void OnDisable()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002604")]
	[Cpp2IlInjected.Address(RVA = "0x5F8470", Offset = "0x5F7470", VA = "0x1805F8470")]
	public void UpdateArea()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002605")]
	[Cpp2IlInjected.Address(RVA = "0x5F8A00", Offset = "0x5F7A00", VA = "0x1805F8A00", Slot = "4")]
	public bool InArea(Vector3 point)
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x6002606")]
	[Cpp2IlInjected.Address(RVA = "0x5F8AA0", Offset = "0x5F7AA0", VA = "0x1805F8AA0")]
	public PlayAreaCube()
	{
	}
}

using Cpp2IlInjected;
using UnityEngine;

namespace GB.Stages.Train;

[Cpp2IlInjected.Token(Token = "0x2000531")]
public class NodeFollower : MonoBehaviour
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x4001AD0")]
	public float movementSpeed;

	[Cpp2IlInjected.FieldOffset(Offset = "0x1C")]
	[Cpp2IlInjected.Token(Token = "0x4001AD1")]
	public float alignmentForce;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x4001AD2")]
	public Rigidbody bogie;

	[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
	[Cpp2IlInjected.Token(Token = "0x4001AD3")]
	private Vector3 origin;

	[Cpp2IlInjected.FieldOffset(Offset = "0x38")]
	[Cpp2IlInjected.Token(Token = "0x4001AD4")]
	[SerializeField]
	private TrackNode targetNode;

	[Cpp2IlInjected.FieldOffset(Offset = "0x40")]
	[Cpp2IlInjected.Token(Token = "0x4001AD5")]
	private TrackNode lastNode;

	[Cpp2IlInjected.FieldOffset(Offset = "0x48")]
	[Cpp2IlInjected.Token(Token = "0x4001AD6")]
	[SerializeField]
	private Transform _checkLocation;

	[Cpp2IlInjected.FieldOffset(Offset = "0x50")]
	[Cpp2IlInjected.Token(Token = "0x4001AD7")]
	private float _checkArea;

	[Cpp2IlInjected.FieldOffset(Offset = "0x54")]
	[Cpp2IlInjected.Token(Token = "0x4001AD8")]
	private bool _zBasedCheck;

	[Cpp2IlInjected.FieldOffset(Offset = "0x58")]
	[Cpp2IlInjected.Token(Token = "0x4001AD9")]
	[SerializeField]
	private TrackPool _trackManager;

	[Cpp2IlInjected.FieldOffset(Offset = "0x60")]
	[Cpp2IlInjected.Token(Token = "0x4001ADA")]
	private float forceDelay;

	[Cpp2IlInjected.FieldOffset(Offset = "0x64")]
	[Cpp2IlInjected.Token(Token = "0x4001ADB")]
	private bool _gameStarted;

	[Cpp2IlInjected.Token(Token = "0x6001DA4")]
	[Cpp2IlInjected.Address(RVA = "0x553F20", Offset = "0x552F20", VA = "0x180553F20")]
	private void Start()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001DA5")]
	[Cpp2IlInjected.Address(RVA = "0x554360", Offset = "0x553360", VA = "0x180554360")]
	private void OnDestroy()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001DA6")]
	[Cpp2IlInjected.Address(RVA = "0x5544D0", Offset = "0x5534D0", VA = "0x1805544D0")]
	private void GameStarted()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001DA7")]
	[Cpp2IlInjected.Address(RVA = "0x554790", Offset = "0x553790", VA = "0x180554790")]
	private void FixedUpdate()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001DA8")]
	[Cpp2IlInjected.Address(RVA = "0x5557B0", Offset = "0x5547B0", VA = "0x1805557B0")]
	private void CheckForArrive()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001DA9")]
	[Cpp2IlInjected.Address(RVA = "0x555B70", Offset = "0x554B70", VA = "0x180555B70")]
	public NodeFollower()
	{
	}
}

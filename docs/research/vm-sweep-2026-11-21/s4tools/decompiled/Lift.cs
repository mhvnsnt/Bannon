using Cpp2IlInjected;
using UnityEngine;

[Cpp2IlInjected.Token(Token = "0x20000A1")]
public class Lift : MonoBehaviour
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x4000216")]
	public Transform[] floors;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x4000217")]
	public int targetFloor;

	[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
	[Cpp2IlInjected.Token(Token = "0x4000218")]
	private Transform thisTransform;

	[Cpp2IlInjected.FieldOffset(Offset = "0x30")]
	[Cpp2IlInjected.Token(Token = "0x4000219")]
	private Rigidbody thisRigidbody;

	[Cpp2IlInjected.FieldOffset(Offset = "0x38")]
	[Cpp2IlInjected.Token(Token = "0x400021A")]
	public float speed;

	[Cpp2IlInjected.FieldOffset(Offset = "0x40")]
	[Cpp2IlInjected.Token(Token = "0x400021B")]
	public bool[] broken;

	[Cpp2IlInjected.FieldOffset(Offset = "0x48")]
	[Cpp2IlInjected.Token(Token = "0x400021C")]
	public bool randomFloor;

	[Cpp2IlInjected.Token(Token = "0x60002F0")]
	[Cpp2IlInjected.Address(RVA = "0x3E4410", Offset = "0x3E3410", VA = "0x1803E4410")]
	private void Start()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60002F1")]
	[Cpp2IlInjected.Address(RVA = "0x3E46F0", Offset = "0x3E36F0", VA = "0x1803E46F0")]
	private void FixedUpdate()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60002F2")]
	[Cpp2IlInjected.Address(RVA = "0x3E4B90", Offset = "0x3E3B90", VA = "0x1803E4B90")]
	public void ChangeFloor(int floor)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60002F3")]
	[Cpp2IlInjected.Address(RVA = "0x3E4BA0", Offset = "0x3E3BA0", VA = "0x1803E4BA0")]
	public void UpOneFloor()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60002F4")]
	[Cpp2IlInjected.Address(RVA = "0x3E4BD0", Offset = "0x3E3BD0", VA = "0x1803E4BD0")]
	public void RandomFloor()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60002F5")]
	[Cpp2IlInjected.Address(RVA = "0x3E4CE0", Offset = "0x3E3CE0", VA = "0x1803E4CE0")]
	public void DownOneFloor()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60002F6")]
	[Cpp2IlInjected.Address(RVA = "0x3E4CF0", Offset = "0x3E3CF0", VA = "0x1803E4CF0")]
	public Lift()
	{
	}
}

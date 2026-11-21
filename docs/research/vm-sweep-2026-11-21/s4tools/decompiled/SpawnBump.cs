using Cpp2IlInjected;
using UnityEngine;

[Cpp2IlInjected.Token(Token = "0x20001C6")]
public class SpawnBump : MonoBehaviour
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x4000794")]
	public GameObject spawnObject;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x4000795")]
	public float delayMin;

	[Cpp2IlInjected.FieldOffset(Offset = "0x24")]
	[Cpp2IlInjected.Token(Token = "0x4000796")]
	public float delayMax;

	[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
	[Cpp2IlInjected.Token(Token = "0x4000797")]
	public Vector3 offsetMin;

	[Cpp2IlInjected.FieldOffset(Offset = "0x34")]
	[Cpp2IlInjected.Token(Token = "0x4000798")]
	public Vector3 offsetMax;

	[Cpp2IlInjected.Token(Token = "0x6000935")]
	[Cpp2IlInjected.Address(RVA = "0x747E40", Offset = "0x746E40", VA = "0x180747E40")]
	private void Start()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000936")]
	[Cpp2IlInjected.Address(RVA = "0x747F00", Offset = "0x746F00", VA = "0x180747F00")]
	private void Spawn()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000937")]
	[Cpp2IlInjected.Address(RVA = "0x368500", Offset = "0x367500", VA = "0x180368500")]
	public SpawnBump()
	{
	}
}

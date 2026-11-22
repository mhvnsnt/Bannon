using Cpp2IlInjected;
using UnityEngine;

[Cpp2IlInjected.Token(Token = "0x20002D0")]
public class SetupSceneForVideo : MonoBehaviour
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x4000F80")]
	public Vector3 camPos;

	[Cpp2IlInjected.FieldOffset(Offset = "0x24")]
	[Cpp2IlInjected.Token(Token = "0x4000F81")]
	public Vector3 camRot;

	[Cpp2IlInjected.FieldOffset(Offset = "0x30")]
	[Cpp2IlInjected.Token(Token = "0x4000F82")]
	private Camera cam;

	[Cpp2IlInjected.Token(Token = "0x6000E8D")]
	[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40")]
	private void Start()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000E8E")]
	[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40")]
	private void Update()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000E8F")]
	[Cpp2IlInjected.Address(RVA = "0x7D9F70", Offset = "0x7D8F70", VA = "0x1807D9F70")]
	private void SetupScene()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000E90")]
	[Cpp2IlInjected.Address(RVA = "0x7DA270", Offset = "0x7D9270", VA = "0x1807DA270")]
	private void OnCollisionEnter(Collision col)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000E91")]
	[Cpp2IlInjected.Address(RVA = "0x368500", Offset = "0x367500", VA = "0x180368500")]
	public SetupSceneForVideo()
	{
	}
}

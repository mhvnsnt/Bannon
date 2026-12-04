using Cpp2IlInjected;
using UnityEngine;

[Cpp2IlInjected.Token(Token = "0x20002B9")]
public class DistanceLOD : MonoBehaviour
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x4000EBE")]
	public float[] transitionDistances;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x4000EBF")]
	public float distance;

	[Cpp2IlInjected.FieldOffset(Offset = "0x24")]
	[Cpp2IlInjected.Token(Token = "0x4000EC0")]
	public bool showDebug;

	[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
	[Cpp2IlInjected.Token(Token = "0x4000EC1")]
	private LODGroup group;

	[Cpp2IlInjected.FieldOffset(Offset = "0x30")]
	[Cpp2IlInjected.Token(Token = "0x4000EC2")]
	private float checkRate;

	[Cpp2IlInjected.FieldOffset(Offset = "0x38")]
	[Cpp2IlInjected.Token(Token = "0x4000EC3")]
	private Transform _Camera;

	[Cpp2IlInjected.Token(Token = "0x6000E23")]
	[Cpp2IlInjected.Address(RVA = "0x7CC830", Offset = "0x7CB830", VA = "0x1807CC830")]
	private void Start()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000E24")]
	[Cpp2IlInjected.Address(RVA = "0x7CC8F0", Offset = "0x7CB8F0", VA = "0x1807CC8F0")]
	private void CheckLOD()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000E25")]
	[Cpp2IlInjected.Address(RVA = "0x7CD570", Offset = "0x7CC570", VA = "0x1807CD570")]
	public DistanceLOD()
	{
	}
}

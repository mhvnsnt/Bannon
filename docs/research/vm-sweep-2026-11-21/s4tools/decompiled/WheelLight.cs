using Cpp2IlInjected;
using UnityEngine;
using UnityEngine.Serialization;

[Cpp2IlInjected.Token(Token = "0x2000277")]
public class WheelLight : MonoBehaviour
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x4000CD5")]
	[FormerlySerializedAs("light")]
	public GameObject wheelLight;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x4000CD6")]
	private Material lightMat;

	[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
	[Cpp2IlInjected.Token(Token = "0x4000CD7")]
	private float buttonFlashTime;

	[Cpp2IlInjected.Token(Token = "0x6000CDC")]
	[Cpp2IlInjected.Address(RVA = "0x7AD070", Offset = "0x7AC070", VA = "0x1807AD070")]
	private void Awake()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000CDD")]
	[Cpp2IlInjected.Address(RVA = "0x7AD110", Offset = "0x7AC110", VA = "0x1807AD110")]
	private void Update()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000CDE")]
	[Cpp2IlInjected.Address(RVA = "0x7AD260", Offset = "0x7AC260", VA = "0x1807AD260")]
	public WheelLight()
	{
	}
}

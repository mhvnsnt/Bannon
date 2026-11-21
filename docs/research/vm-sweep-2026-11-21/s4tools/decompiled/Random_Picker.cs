using Cpp2IlInjected;
using UnityEngine;

[Cpp2IlInjected.Token(Token = "0x200023F")]
public class Random_Picker : MonoBehaviour
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x4000B27")]
	public int randomPicker;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x4000B28")]
	public GameObject[] objectsToTurnOff;

	[Cpp2IlInjected.Token(Token = "0x6000BA7")]
	[Cpp2IlInjected.Address(RVA = "0x78CCE0", Offset = "0x78BCE0", VA = "0x18078CCE0")]
	private void Start()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000BA8")]
	[Cpp2IlInjected.Address(RVA = "0x78CE60", Offset = "0x78BE60", VA = "0x18078CE60")]
	private void Update()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000BA9")]
	[Cpp2IlInjected.Address(RVA = "0x5FB2F0", Offset = "0x5FA2F0", VA = "0x1805FB2F0")]
	public Random_Picker()
	{
	}
}

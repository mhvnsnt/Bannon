using Cpp2IlInjected;
using UnityEngine;

[Cpp2IlInjected.Token(Token = "0x20001BE")]
[RequireComponent(typeof(Camera))]
public class UICameraAddToStack : MonoBehaviour
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x4000770")]
	private Camera m_Camera;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x4000771")]
	private Camera m_MainCamera;

	[Cpp2IlInjected.Token(Token = "0x6000909")]
	[Cpp2IlInjected.Address(RVA = "0x7446A0", Offset = "0x7436A0", VA = "0x1807446A0")]
	private void Awake()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600090A")]
	[Cpp2IlInjected.Address(RVA = "0x7446E0", Offset = "0x7436E0", VA = "0x1807446E0")]
	private void OnEnable()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600090B")]
	[Cpp2IlInjected.Address(RVA = "0x744840", Offset = "0x743840", VA = "0x180744840")]
	private void OnDisable()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600090C")]
	[Cpp2IlInjected.Address(RVA = "0x368500", Offset = "0x367500", VA = "0x180368500")]
	public UICameraAddToStack()
	{
	}
}

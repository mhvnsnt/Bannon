using Cpp2IlInjected;
using UnityEngine;
using UnityEngine.UI;

[Cpp2IlInjected.Token(Token = "0x20001E3")]
public class ButtonCameraAdaption : MonoBehaviour
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x400083E")]
	[SerializeField]
	private Button _targetButton;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x400083F")]
	[SerializeField]
	private bool triggersOnClick;

	[Cpp2IlInjected.FieldOffset(Offset = "0x21")]
	[Cpp2IlInjected.Token(Token = "0x4000840")]
	[SerializeField]
	private bool selectOnEnter;

	[Cpp2IlInjected.Token(Token = "0x60009CF")]
	[Cpp2IlInjected.Address(RVA = "0x754670", Offset = "0x753670", VA = "0x180754670")]
	private void Awake()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60009D0")]
	[Cpp2IlInjected.Address(RVA = "0x754840", Offset = "0x753840", VA = "0x180754840")]
	private void OnMouseEnter()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60009D1")]
	[Cpp2IlInjected.Address(RVA = "0x754960", Offset = "0x753960", VA = "0x180754960")]
	private void OnMouseOver()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60009D2")]
	[Cpp2IlInjected.Address(RVA = "0x754AC0", Offset = "0x753AC0", VA = "0x180754AC0")]
	public ButtonCameraAdaption()
	{
	}
}

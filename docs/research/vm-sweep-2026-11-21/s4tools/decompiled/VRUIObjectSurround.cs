using Cpp2IlInjected;
using UnityEngine;

[Cpp2IlInjected.Token(Token = "0x20001FA")]
public class VRUIObjectSurround : MonoBehaviour
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x40008A5")]
	[SerializeField]
	private RectTransform _selfTransform;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x40008A6")]
	[SerializeField]
	private RectTransform _targetObject;

	[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
	[Cpp2IlInjected.Token(Token = "0x40008A7")]
	[SerializeField]
	private Vector2 _targetEffect;

	[Cpp2IlInjected.FieldOffset(Offset = "0x30")]
	[Cpp2IlInjected.Token(Token = "0x40008A8")]
	[SerializeField]
	private Vector3 _targetOffset;

	[Cpp2IlInjected.Token(Token = "0x6000A40")]
	[Cpp2IlInjected.Address(RVA = "0x75BB80", Offset = "0x75AB80", VA = "0x18075BB80")]
	private void Awake()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000A41")]
	[Cpp2IlInjected.Address(RVA = "0x75BD80", Offset = "0x75AD80", VA = "0x18075BD80")]
	private void MatchObject(RectTransform target, Vector2 effect, Vector3 offset)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000A42")]
	[Cpp2IlInjected.Address(RVA = "0x75C750", Offset = "0x75B750", VA = "0x18075C750")]
	private void Update()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000A43")]
	[Cpp2IlInjected.Address(RVA = "0x75C7A0", Offset = "0x75B7A0", VA = "0x18075C7A0")]
	public VRUIObjectSurround()
	{
	}
}

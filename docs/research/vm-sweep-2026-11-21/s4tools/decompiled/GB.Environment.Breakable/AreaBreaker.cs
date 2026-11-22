using System.Collections.Generic;
using Cpp2IlInjected;
using UnityEngine;

namespace GB.Environment.Breakable;

[Cpp2IlInjected.Token(Token = "0x200081C")]
public class AreaBreaker : MonoBehaviour
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x4002921")]
	[SerializeField]
	private bool _onLeave;

	[Cpp2IlInjected.FieldOffset(Offset = "0x19")]
	[Cpp2IlInjected.Token(Token = "0x4002922")]
	[SerializeField]
	private bool _onEnter;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x4002923")]
	[SerializeField]
	private List<MonoBehaviour> _onlySelected;

	[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
	[Cpp2IlInjected.Token(Token = "0x4002924")]
	[HideInInspector]
	[SerializeField]
	private List<Collider> _onlyAccept;

	[Cpp2IlInjected.FieldOffset(Offset = "0x30")]
	[Cpp2IlInjected.Token(Token = "0x4002925")]
	private List<IBreakable> _onlyEffect;

	[Cpp2IlInjected.Token(Token = "0x60031B5")]
	[Cpp2IlInjected.Address(RVA = "0x6EC8E0", Offset = "0x6EB8E0", VA = "0x1806EC8E0")]
	private void Awake()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60031B6")]
	[Cpp2IlInjected.Address(RVA = "0x6ECB10", Offset = "0x6EBB10", VA = "0x1806ECB10")]
	private void OnTriggerEnter(Collider other)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60031B7")]
	[Cpp2IlInjected.Address(RVA = "0x6ECBA0", Offset = "0x6EBBA0", VA = "0x1806ECBA0")]
	private void OnTriggerExit(Collider other)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60031B8")]
	[Cpp2IlInjected.Address(RVA = "0x6ECC30", Offset = "0x6EBC30", VA = "0x1806ECC30")]
	private void TriggerBreak(Collider other)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60031B9")]
	[Cpp2IlInjected.Address(RVA = "0x6ECD00", Offset = "0x6EBD00", VA = "0x1806ECD00")]
	private void OnValidate()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60031BA")]
	[Cpp2IlInjected.Address(RVA = "0x6ECF60", Offset = "0x6EBF60", VA = "0x1806ECF60")]
	[ContextMenu("Register family IBreakables")]
	private void EDITOR_RegisterFamily()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60031BB")]
	[Cpp2IlInjected.Address(RVA = "0x6ED420", Offset = "0x6EC420", VA = "0x1806ED420")]
	public AreaBreaker()
	{
	}
}

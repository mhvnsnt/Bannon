using System.Collections.Generic;
using Cpp2IlInjected;
using UnityEngine;

namespace GB.View.UI;

[Cpp2IlInjected.Token(Token = "0x200075F")]
public class BoundUIController : UIController
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x48")]
	[Cpp2IlInjected.Token(Token = "0x40025D3")]
	private List<RectTransform> registeredUIElements;

	[Cpp2IlInjected.FieldOffset(Offset = "0x50")]
	[Cpp2IlInjected.Token(Token = "0x40025D4")]
	[SerializeField]
	private Vector2 caches;

	[Cpp2IlInjected.FieldOffset(Offset = "0x58")]
	[Cpp2IlInjected.Token(Token = "0x40025D5")]
	[SerializeField]
	private Vector4 debug;

	[Cpp2IlInjected.FieldOffset(Offset = "0x68")]
	[Cpp2IlInjected.Token(Token = "0x40025D6")]
	[SerializeField]
	private int pixelSafeZoneHorizontal;

	[Cpp2IlInjected.FieldOffset(Offset = "0x6C")]
	[Cpp2IlInjected.Token(Token = "0x40025D7")]
	[SerializeField]
	private int pixelSafeZoneVertical;

	[Cpp2IlInjected.FieldOffset(Offset = "0x70")]
	[Cpp2IlInjected.Token(Token = "0x40025D8")]
	[SerializeField]
	private bool snapOnCollision;

	[Cpp2IlInjected.FieldOffset(Offset = "0x74")]
	[Cpp2IlInjected.Token(Token = "0x40025D9")]
	private float cachedRectMaxX;

	[Cpp2IlInjected.FieldOffset(Offset = "0x78")]
	[Cpp2IlInjected.Token(Token = "0x40025DA")]
	private float cachedRectMaxY;

	[Cpp2IlInjected.Token(Token = "0x6002D0A")]
	[Cpp2IlInjected.Address(RVA = "0x675F00", Offset = "0x674F00", VA = "0x180675F00")]
	public new void Awake()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002D0B")]
	[Cpp2IlInjected.Address(RVA = "0x676390", Offset = "0x675390", VA = "0x180676390")]
	public void LateUpdate()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002D0C")]
	[Cpp2IlInjected.Address(RVA = "0x6763C0", Offset = "0x6753C0", VA = "0x1806763C0")]
	public void AddUIElement(RectTransform xform)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002D0D")]
	[Cpp2IlInjected.Address(RVA = "0x676460", Offset = "0x675460", VA = "0x180676460")]
	public void RemoveUIElement(RectTransform xform)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002D0E")]
	[Cpp2IlInjected.Address(RVA = "0x6764C0", Offset = "0x6754C0", VA = "0x1806764C0")]
	private void FlushElements()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002D0F")]
	[Cpp2IlInjected.Address(RVA = "0x676520", Offset = "0x675520", VA = "0x180676520")]
	private void EdgeCheckElements()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002D10")]
	[Cpp2IlInjected.Address(RVA = "0x676EE0", Offset = "0x675EE0", VA = "0x180676EE0")]
	private void InterCheckElements()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002D11")]
	[Cpp2IlInjected.Address(RVA = "0x678340", Offset = "0x677340", VA = "0x180678340")]
	public BoundUIController()
	{
	}
}

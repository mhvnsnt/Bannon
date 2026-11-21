using Cpp2IlInjected;
using Femur;
using UnityEngine;
using UnityEngine.UI;

[Cpp2IlInjected.Token(Token = "0x20001A4")]
[RequireComponent(typeof(CanvasGroup))]
public class PlayerTracker : MonoBehaviour
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x40006B9")]
	private CanvasGroup group;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x40006BA")]
	public Actor player;

	[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
	[Cpp2IlInjected.Token(Token = "0x40006BB")]
	public Transform track;

	[Cpp2IlInjected.FieldOffset(Offset = "0x30")]
	[Cpp2IlInjected.Token(Token = "0x40006BC")]
	public RectTransform CanvasRect;

	[Cpp2IlInjected.FieldOffset(Offset = "0x38")]
	[Cpp2IlInjected.Token(Token = "0x40006BD")]
	private Camera Cam;

	[Cpp2IlInjected.FieldOffset(Offset = "0x40")]
	[Cpp2IlInjected.Token(Token = "0x40006BE")]
	private RectTransform thisRect;

	[Cpp2IlInjected.FieldOffset(Offset = "0x48")]
	[Cpp2IlInjected.Token(Token = "0x40006BF")]
	public Graphic[] ColorThese;

	[Cpp2IlInjected.FieldOffset(Offset = "0x50")]
	[Cpp2IlInjected.Token(Token = "0x40006C0")]
	public Transform spin;

	[Cpp2IlInjected.Token(Token = "0x60008B2")]
	[Cpp2IlInjected.Address(RVA = "0x73AB60", Offset = "0x739B60", VA = "0x18073AB60")]
	private void Start()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60008B3")]
	[Cpp2IlInjected.Address(RVA = "0x73AC00", Offset = "0x739C00", VA = "0x18073AC00")]
	public void Set(Actor bpi, Canvas canvas)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60008B4")]
	[Cpp2IlInjected.Address(RVA = "0x73ACF0", Offset = "0x739CF0", VA = "0x18073ACF0")]
	private void Update()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60008B5")]
	[Cpp2IlInjected.Address(RVA = "0x368500", Offset = "0x367500", VA = "0x180368500")]
	public PlayerTracker()
	{
	}
}

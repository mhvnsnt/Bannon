using Cpp2IlInjected;
using UnityEngine;

[Cpp2IlInjected.Token(Token = "0x2000272")]
public class BurgerBreakController : MonoBehaviour
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x4000CBB")]
	private BurgerBreak[] m_BurgerBreaks;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x4000CBC")]
	private int[] m_BreakOrder;

	[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
	[Cpp2IlInjected.Token(Token = "0x4000CBD")]
	public int BreaksPerStage;

	[Cpp2IlInjected.FieldOffset(Offset = "0x2C")]
	[Cpp2IlInjected.Token(Token = "0x4000CBE")]
	public float MinBreakTime;

	[Cpp2IlInjected.FieldOffset(Offset = "0x30")]
	[Cpp2IlInjected.Token(Token = "0x4000CBF")]
	public float MaxBreakTime;

	[Cpp2IlInjected.FieldOffset(Offset = "0x34")]
	[Cpp2IlInjected.Token(Token = "0x4000CC0")]
	public float BreakTimeMargin;

	[Cpp2IlInjected.FieldOffset(Offset = "0x38")]
	[Cpp2IlInjected.Token(Token = "0x4000CC1")]
	public float MinBreakImpulse;

	[Cpp2IlInjected.FieldOffset(Offset = "0x3C")]
	[Cpp2IlInjected.Token(Token = "0x4000CC2")]
	public float MaxBreakImpulse;

	[Cpp2IlInjected.Token(Token = "0x6000CC2")]
	[Cpp2IlInjected.Address(RVA = "0x7AA650", Offset = "0x7A9650", VA = "0x1807AA650")]
	private void Start()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000CC3")]
	[Cpp2IlInjected.Address(RVA = "0x7AAB30", Offset = "0x7A9B30", VA = "0x1807AAB30")]
	private void ShuffleBreakOrder()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000CC4")]
	[Cpp2IlInjected.Address(RVA = "0x7AAC10", Offset = "0x7A9C10", VA = "0x1807AAC10")]
	public BurgerBreakController()
	{
	}
}

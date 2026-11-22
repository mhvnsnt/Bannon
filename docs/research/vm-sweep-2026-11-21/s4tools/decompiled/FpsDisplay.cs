using Cpp2IlInjected;
using UnityEngine;
using UnityEngine.UI;

[Cpp2IlInjected.Token(Token = "0x200029E")]
[RequireComponent(typeof(Text))]
public class FpsDisplay : MonoBehaviour
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x4000DCE")]
	public float updateInterval;

	[Cpp2IlInjected.FieldOffset(Offset = "0x1C")]
	[Cpp2IlInjected.Token(Token = "0x4000DCF")]
	private int frameCount;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x4000DD0")]
	private float accumTime;

	[Cpp2IlInjected.FieldOffset(Offset = "0x24")]
	[Cpp2IlInjected.Token(Token = "0x4000DD1")]
	private float timeLeft;

	[Cpp2IlInjected.Token(Token = "0x6000DBA")]
	[Cpp2IlInjected.Address(RVA = "0x7B91A0", Offset = "0x7B81A0", VA = "0x1807B91A0")]
	private void Start()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000DBB")]
	[Cpp2IlInjected.Address(RVA = "0x7B91B0", Offset = "0x7B81B0", VA = "0x1807B91B0")]
	private void Update()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000DBC")]
	[Cpp2IlInjected.Address(RVA = "0x7B9450", Offset = "0x7B8450", VA = "0x1807B9450")]
	public FpsDisplay()
	{
	}
}

using Cpp2IlInjected;
using UnityEngine;

[Cpp2IlInjected.Token(Token = "0x20002A9")]
public class TakeGrab : MonoBehaviour
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x4000E07")]
	private GameObject[] targets;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x4000E08")]
	private int current;

	[Cpp2IlInjected.FieldOffset(Offset = "0x24")]
	[Cpp2IlInjected.Token(Token = "0x4000E09")]
	private bool updating;

	[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
	[Cpp2IlInjected.Token(Token = "0x4000E0A")]
	private int totalTimes;

	[Cpp2IlInjected.Token(Token = "0x6000DE2")]
	[Cpp2IlInjected.Address(RVA = "0x7BCBC0", Offset = "0x7BBBC0", VA = "0x1807BCBC0")]
	private void Start()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000DE3")]
	[Cpp2IlInjected.Address(RVA = "0x7BCC50", Offset = "0x7BBC50", VA = "0x1807BCC50")]
	private void Update()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000DE4")]
	[Cpp2IlInjected.Address(RVA = "0x368500", Offset = "0x367500", VA = "0x180368500")]
	public TakeGrab()
	{
	}
}

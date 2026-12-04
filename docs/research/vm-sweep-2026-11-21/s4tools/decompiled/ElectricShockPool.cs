using Cpp2IlInjected;
using UnityEngine;

[Cpp2IlInjected.Token(Token = "0x20002BE")]
public class ElectricShockPool : MonoBehaviour
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x4000EEC")]
	public ElectricShock[] electricShocks;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x4000EED")]
	public bool shock;

	[Cpp2IlInjected.FieldOffset(Offset = "0x24")]
	[Cpp2IlInjected.Token(Token = "0x4000EEE")]
	public float resetDelay;

	[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
	[Cpp2IlInjected.Token(Token = "0x4000EEF")]
	public bool triggered;

	[Cpp2IlInjected.Token(Token = "0x6000E3F")]
	[Cpp2IlInjected.Address(RVA = "0x7D2400", Offset = "0x7D1400", VA = "0x1807D2400")]
	public void NewElectricShock(Vector3 startPosition)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000E40")]
	[Cpp2IlInjected.Address(RVA = "0x7D24A0", Offset = "0x7D14A0", VA = "0x1807D24A0")]
	private void OnTriggerStay()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000E41")]
	[Cpp2IlInjected.Address(RVA = "0x7D2640", Offset = "0x7D1640", VA = "0x1807D2640")]
	private void Reset()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000E42")]
	[Cpp2IlInjected.Address(RVA = "0x368500", Offset = "0x367500", VA = "0x180368500")]
	public ElectricShockPool()
	{
	}
}

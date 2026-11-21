using System.Collections.Generic;
using Cpp2IlInjected;
using UnityEngine;

namespace GB.Game.Escalation;

[Cpp2IlInjected.Token(Token = "0x2000664")]
[AddComponentMenu(null)]
public class EscalationObjectiveAreaTrigger : EscalationObjectivePartTrigger
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x38")]
	[Cpp2IlInjected.Token(Token = "0x4002132")]
	public float areaStayTime;

	[Cpp2IlInjected.FieldOffset(Offset = "0x3C")]
	[Cpp2IlInjected.Token(Token = "0x4002133")]
	public int minNumberOfBeastsToTrigger;

	[Cpp2IlInjected.FieldOffset(Offset = "0x40")]
	[Cpp2IlInjected.Token(Token = "0x4002134")]
	public GameObject[] objectsInAreaToTrigger;

	[Cpp2IlInjected.FieldOffset(Offset = "0x48")]
	[Cpp2IlInjected.Token(Token = "0x4002135")]
	private List<GameObject> objectsInArea;

	[Cpp2IlInjected.Token(Token = "0x60026B5")]
	[Cpp2IlInjected.Address(RVA = "0xB5B7A0", Offset = "0xB5A7A0", VA = "0x180B5B7A0")]
	public new static string GetDisplayName<T>()
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x60026B6")]
	[Cpp2IlInjected.Address(RVA = "0x6026C0", Offset = "0x6016C0", VA = "0x1806026C0", Slot = "4")]
	protected override void OnInitialize()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60026B7")]
	[Cpp2IlInjected.Address(RVA = "0x602710", Offset = "0x601710", VA = "0x180602710", Slot = "8")]
	protected override bool OnAchievedConditions()
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x60026B8")]
	[Cpp2IlInjected.Address(RVA = "0x6029C0", Offset = "0x6019C0", VA = "0x1806029C0")]
	public void OnTriggerEnter(Collider other)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60026B9")]
	[Cpp2IlInjected.Address(RVA = "0x602C20", Offset = "0x601C20", VA = "0x180602C20")]
	public void OnTriggerExit(Collider other)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60026BA")]
	[Cpp2IlInjected.Address(RVA = "0x602EB0", Offset = "0x601EB0", VA = "0x180602EB0")]
	public EscalationObjectiveAreaTrigger()
	{
	}
}

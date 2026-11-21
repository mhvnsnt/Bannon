using System.Collections.Generic;
using Cpp2IlInjected;
using UnityEngine;

namespace GB.Networking.Environment;

[Cpp2IlInjected.Token(Token = "0x2000861")]
public class NetDespawnerIndivCull : MonoBehaviour
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x40029FC")]
	public bool _TriggeredElsewhere;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x40029FD")]
	[SerializeField]
	private List<DespawningChild> ChildrenToDespawn;

	[Cpp2IlInjected.Token(Token = "0x600330F")]
	[Cpp2IlInjected.Address(RVA = "0x7008C0", Offset = "0x6FF8C0", VA = "0x1807008C0")]
	private void Start()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6003310")]
	[Cpp2IlInjected.Address(RVA = "0x700960", Offset = "0x6FF960", VA = "0x180700960")]
	public void EvalDespawn()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6003311")]
	[Cpp2IlInjected.Address(RVA = "0x700B20", Offset = "0x6FFB20", VA = "0x180700B20")]
	public void AddChild(GameObject child, float chance = 0.5f)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6003312")]
	[Cpp2IlInjected.Address(RVA = "0x700BB0", Offset = "0x6FFBB0", VA = "0x180700BB0")]
	public void OverwriteChildDespawnChance(float chance)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6003313")]
	[Cpp2IlInjected.Address(RVA = "0x700C50", Offset = "0x6FFC50", VA = "0x180700C50")]
	public void ClearChildren()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6003314")]
	[Cpp2IlInjected.Address(RVA = "0x700CB0", Offset = "0x6FFCB0", VA = "0x180700CB0")]
	public NetDespawnerIndivCull()
	{
	}
}

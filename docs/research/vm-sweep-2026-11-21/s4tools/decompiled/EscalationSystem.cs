using Cpp2IlInjected;
using UnityEngine;

[Cpp2IlInjected.Token(Token = "0x20002BF")]
public class EscalationSystem : MonoBehaviour
{
	[Cpp2IlInjected.Token(Token = "0x20002C0")]
	public enum Escalation
	{
		[Cpp2IlInjected.Token(Token = "0x4000EFD")]
		none,
		[Cpp2IlInjected.Token(Token = "0x4000EFE")]
		minor,
		[Cpp2IlInjected.Token(Token = "0x4000EFF")]
		major,
		[Cpp2IlInjected.Token(Token = "0x4000F00")]
		final
	}

	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x4000EF0")]
	public bool canEscalate;

	[Cpp2IlInjected.FieldOffset(Offset = "0x1C")]
	[Cpp2IlInjected.Token(Token = "0x4000EF1")]
	[Space]
	public float timer;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x4000EF2")]
	public Escalation status;

	[Cpp2IlInjected.FieldOffset(Offset = "0x24")]
	[Cpp2IlInjected.Token(Token = "0x4000EF3")]
	[Space]
	public float minMinorTriggerTime;

	[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
	[Cpp2IlInjected.Token(Token = "0x4000EF4")]
	public float maxMinorTriggerTime;

	[Cpp2IlInjected.FieldOffset(Offset = "0x2C")]
	[Cpp2IlInjected.Token(Token = "0x4000EF5")]
	[Space]
	public float minMajorTriggerTime;

	[Cpp2IlInjected.FieldOffset(Offset = "0x30")]
	[Cpp2IlInjected.Token(Token = "0x4000EF6")]
	public float maxMajorTriggerTime;

	[Cpp2IlInjected.FieldOffset(Offset = "0x34")]
	[Cpp2IlInjected.Token(Token = "0x4000EF7")]
	[Space]
	public float minFinalTriggerTime;

	[Cpp2IlInjected.FieldOffset(Offset = "0x38")]
	[Cpp2IlInjected.Token(Token = "0x4000EF8")]
	public float maxFinalTriggerTime;

	[Cpp2IlInjected.FieldOffset(Offset = "0x3C")]
	[Cpp2IlInjected.Token(Token = "0x4000EF9")]
	[HideInInspector]
	public float minorTriggerTime;

	[Cpp2IlInjected.FieldOffset(Offset = "0x40")]
	[Cpp2IlInjected.Token(Token = "0x4000EFA")]
	[HideInInspector]
	public float majorTriggerTime;

	[Cpp2IlInjected.FieldOffset(Offset = "0x44")]
	[Cpp2IlInjected.Token(Token = "0x4000EFB")]
	[HideInInspector]
	public float finalTriggerTime;

	[Cpp2IlInjected.Token(Token = "0x6000E43")]
	[Cpp2IlInjected.Address(RVA = "0x7D2650", Offset = "0x7D1650", VA = "0x1807D2650")]
	private void Start()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000E44")]
	[Cpp2IlInjected.Address(RVA = "0x7D26B0", Offset = "0x7D16B0", VA = "0x1807D26B0")]
	private void Update()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000E45")]
	[Cpp2IlInjected.Address(RVA = "0x7D2830", Offset = "0x7D1830", VA = "0x1807D2830")]
	public EscalationSystem()
	{
	}
}

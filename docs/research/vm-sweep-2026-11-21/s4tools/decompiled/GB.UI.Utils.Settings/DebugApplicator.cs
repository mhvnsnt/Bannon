using Cpp2IlInjected;
using UnityEngine;

namespace GB.UI.Utils.Settings;

[Cpp2IlInjected.Token(Token = "0x2000752")]
public class DebugApplicator : OptionsMenu
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x30")]
	[Cpp2IlInjected.Token(Token = "0x4002572")]
	[SerializeField]
	private IntSliderOptionHandler actorSolverIterationsRef;

	[Cpp2IlInjected.FieldOffset(Offset = "0x38")]
	[Cpp2IlInjected.Token(Token = "0x4002573")]
	[SerializeField]
	private IntSliderOptionHandler actorSolverVelocityIterationsRef;

	[Cpp2IlInjected.FieldOffset(Offset = "0x40")]
	[Cpp2IlInjected.Token(Token = "0x4002574")]
	[SerializeField]
	private BoolOptionHandler resetFPSCountersRef;

	[Cpp2IlInjected.FieldOffset(Offset = "0x48")]
	[Cpp2IlInjected.Token(Token = "0x4002575")]
	private int tempActorSolverIterations;

	[Cpp2IlInjected.FieldOffset(Offset = "0x4C")]
	[Cpp2IlInjected.Token(Token = "0x4002576")]
	private int tempActorSolverVelocityIterations;

	[Cpp2IlInjected.FieldOffset(Offset = "0x50")]
	[Cpp2IlInjected.Token(Token = "0x4002577")]
	private bool tempResetFPSCounters;

	[Cpp2IlInjected.FieldOffset(Offset = "0x51")]
	[Cpp2IlInjected.Token(Token = "0x4002578")]
	private bool _setup;

	[Cpp2IlInjected.Token(Token = "0x6002C9B")]
	[Cpp2IlInjected.Address(RVA = "0x66CBE0", Offset = "0x66BBE0", VA = "0x18066CBE0")]
	public void UpdateActorSolverIterations(int actorSolverIterations)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002C9C")]
	[Cpp2IlInjected.Address(RVA = "0x66CC60", Offset = "0x66BC60", VA = "0x18066CC60")]
	public void UpdateActorSolverVelocityIterations(int actorSolverVelocityIterations)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002C9D")]
	[Cpp2IlInjected.Address(RVA = "0x66CCE0", Offset = "0x66BCE0", VA = "0x18066CCE0")]
	public void UpdateResetFPSCounters(bool resetFPSCounters)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002C9E")]
	[Cpp2IlInjected.Address(RVA = "0x66CD70", Offset = "0x66BD70", VA = "0x18066CD70")]
	public void UpdateAllActorSolverIterations()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002C9F")]
	[Cpp2IlInjected.Address(RVA = "0x66CE80", Offset = "0x66BE80", VA = "0x18066CE80", Slot = "4")]
	public override void SetupSettings()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002CA0")]
	[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40", Slot = "5")]
	public override void ApplySettings()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002CA1")]
	[Cpp2IlInjected.Address(RVA = "0x66D040", Offset = "0x66C040", VA = "0x18066D040", Slot = "6")]
	public override void RejectSettings()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002CA2")]
	[Cpp2IlInjected.Address(RVA = "0x66D140", Offset = "0x66C140", VA = "0x18066D140", Slot = "7")]
	public override bool HaveSettingsChanged()
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x6002CA3")]
	[Cpp2IlInjected.Address(RVA = "0x368500", Offset = "0x367500", VA = "0x180368500")]
	public DebugApplicator()
	{
	}
}

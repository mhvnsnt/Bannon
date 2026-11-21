using Cpp2IlInjected;
using GB.Networking.Objects;
using UnityEngine;

namespace GB.Game.Objective;

[Cpp2IlInjected.Token(Token = "0x200066C")]
public class Objective : ObjectivePart
{
	[Cpp2IlInjected.Token(Token = "0x200066D")]
	public enum ObjectiveLevel
	{
		[Cpp2IlInjected.Token(Token = "0x4002149")]
		Solo,
		[Cpp2IlInjected.Token(Token = "0x400214A")]
		Gang,
		[Cpp2IlInjected.Token(Token = "0x400214B")]
		Game,
		[Cpp2IlInjected.Token(Token = "0x400214C")]
		SoloTargeted,
		[Cpp2IlInjected.Token(Token = "0x400214D")]
		GangTargeted,
		[Cpp2IlInjected.Token(Token = "0x400214E")]
		GameTargeted
	}

	[Cpp2IlInjected.FieldOffset(Offset = "0x48")]
	[Cpp2IlInjected.Token(Token = "0x4002141")]
	[SerializeField]
	protected bool _active;

	[Cpp2IlInjected.FieldOffset(Offset = "0x4C")]
	[Cpp2IlInjected.Token(Token = "0x4002142")]
	[SerializeField]
	protected ObjectiveLevel _objectiveLevel;

	[Cpp2IlInjected.FieldOffset(Offset = "0x50")]
	[Cpp2IlInjected.Token(Token = "0x4002143")]
	[SerializeField]
	protected ObjectivePart[] _objectives;

	[Cpp2IlInjected.FieldOffset(Offset = "0x58")]
	[Cpp2IlInjected.Token(Token = "0x4002144")]
	protected CompleteTracker _tracker;

	[Cpp2IlInjected.FieldOffset(Offset = "0x60")]
	[Cpp2IlInjected.Token(Token = "0x4002145")]
	[SerializeField]
	protected int _completeTarget;

	[Cpp2IlInjected.FieldOffset(Offset = "0x64")]
	[Cpp2IlInjected.Token(Token = "0x4002146")]
	[SerializeField]
	protected bool _careOrder;

	[Cpp2IlInjected.FieldOffset(Offset = "0x68")]
	[Cpp2IlInjected.Token(Token = "0x4002147")]
	[SerializeField]
	protected string _achievementOnComplete;

	[Cpp2IlInjected.Token(Token = "0x170003D6")]
	public override bool Active
	{
		[Cpp2IlInjected.Token(Token = "0x60026D5")]
		[Cpp2IlInjected.Address(RVA = "0x603C00", Offset = "0x602C00", VA = "0x180603C00", Slot = "4")]
		get
		{
			return default(bool);
		}
	}

	[Cpp2IlInjected.Token(Token = "0x60026D4")]
	[Cpp2IlInjected.Address(RVA = "0x603920", Offset = "0x602920", VA = "0x180603920")]
	private static CompleteTracker GetCompleteTracker(ObjectiveLevel level)
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x60026D6")]
	[Cpp2IlInjected.Address(RVA = "0x4E3870", Offset = "0x4E2870", VA = "0x1804E3870")]
	public void SetActive(bool value)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60026D7")]
	[Cpp2IlInjected.Address(RVA = "0x603C60", Offset = "0x602C60", VA = "0x180603C60")]
	private void Awake()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60026D8")]
	[Cpp2IlInjected.Address(RVA = "0x6041B0", Offset = "0x6031B0", VA = "0x1806041B0")]
	private bool ObjectiveUnlocked(NetBeast arg1, ObjectivePart arg2)
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x60026D9")]
	[Cpp2IlInjected.Address(RVA = "0x604420", Offset = "0x603420", VA = "0x180604420", Slot = "7")]
	public virtual bool ObjectiveAchieved(NetBeast beast, ObjectivePart complete)
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x60026DA")]
	[Cpp2IlInjected.Address(RVA = "0x604510", Offset = "0x603510", VA = "0x180604510", Slot = "8")]
	public virtual bool ObjectiveRetracted(NetBeast beast, ObjectivePart retract)
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x60026DB")]
	[Cpp2IlInjected.Address(RVA = "0x6045F0", Offset = "0x6035F0", VA = "0x1806045F0", Slot = "9")]
	public virtual bool Completed(NetBeast beast)
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x60026DC")]
	[Cpp2IlInjected.Address(RVA = "0x604630", Offset = "0x603630", VA = "0x180604630")]
	public Objective()
	{
	}
}

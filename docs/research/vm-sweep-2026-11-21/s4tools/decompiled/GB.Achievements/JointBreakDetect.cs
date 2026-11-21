using CoreNet.Environment.Fracturing;
using Cpp2IlInjected;
using Femur;
using GB.Misc;
using UnityEngine;

namespace GB.Achievements;

[Cpp2IlInjected.Token(Token = "0x20007EC")]
public class JointBreakDetect : MonoBehaviour
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x4002856")]
	public bool HasTriggeredBreak;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x4002857")]
	private CompositeBreak ParentHandlerRef;

	[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
	[Cpp2IlInjected.Token(Token = "0x4002858")]
	private BaseCable[] LocalCables;

	[Cpp2IlInjected.FieldOffset(Offset = "0x30")]
	[Cpp2IlInjected.Token(Token = "0x4002859")]
	private NetFractureSync[] LocalFractures;

	[Cpp2IlInjected.FieldOffset(Offset = "0x38")]
	[Cpp2IlInjected.Token(Token = "0x400285A")]
	private Actor _cachedBreakBeastRef;

	[Cpp2IlInjected.Token(Token = "0x60030BA")]
	[Cpp2IlInjected.Address(RVA = "0x6DFB30", Offset = "0x6DEB30", VA = "0x1806DFB30")]
	public void Initialise(CompositeBreak handler)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60030BB")]
	[Cpp2IlInjected.Address(RVA = "0x6DFDC0", Offset = "0x6DEDC0", VA = "0x1806DFDC0")]
	private void OnDestroy()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60030BC")]
	[Cpp2IlInjected.Address(RVA = "0x6DFF90", Offset = "0x6DEF90", VA = "0x1806DFF90")]
	private bool OnFracture(Actor fracturer)
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x60030BD")]
	[Cpp2IlInjected.Address(RVA = "0x6DFFC0", Offset = "0x6DEFC0", VA = "0x1806DFFC0")]
	private void OnJointBreak(float breakForce)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60030BE")]
	[Cpp2IlInjected.Address(RVA = "0x6DFFE0", Offset = "0x6DEFE0", VA = "0x1806DFFE0")]
	public void BreakTriggered(Actor beast)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60030BF")]
	[Cpp2IlInjected.Address(RVA = "0x368500", Offset = "0x367500", VA = "0x180368500")]
	public JointBreakDetect()
	{
	}
}

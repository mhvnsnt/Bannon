using System.Runtime.CompilerServices;
using Cpp2IlInjected;
using Femur;
using UnityEngine;

[Cpp2IlInjected.Token(Token = "0x2000117")]
public class ControlHandler_WavesAI : IControlHandler
{
	[Cpp2IlInjected.Token(Token = "0x17000081")]
	public Vector3 direction
	{
		[Cpp2IlInjected.Token(Token = "0x600058D")]
		[Cpp2IlInjected.Address(RVA = "0x3B6E70", Offset = "0x3B5E70", VA = "0x1803B6E70", Slot = "4")]
		[CompilerGenerated]
		get
		{
			return default(Vector3);
		}
		[Cpp2IlInjected.Token(Token = "0x600058E")]
		[Cpp2IlInjected.Address(RVA = "0x3B6E90", Offset = "0x3B5E90", VA = "0x1803B6E90", Slot = "5")]
		[CompilerGenerated]
		set
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x600058F")]
	[Cpp2IlInjected.Address(RVA = "0x6A1BD0", Offset = "0x6A0BD0", VA = "0x1806A1BD0")]
	public Vector3 GetDesiredDirection(Actor actor)
	{
		return default(Vector3);
	}

	[Cpp2IlInjected.Token(Token = "0x6000590")]
	[Cpp2IlInjected.Address(RVA = "0x6A1C20", Offset = "0x6A0C20", VA = "0x1806A1C20")]
	public void OverrideDesiredDirection(Actor actor, Vector3 direction)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000591")]
	[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40", Slot = "6")]
	public void ProcessControl(Actor actor)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000592")]
	[Cpp2IlInjected.Address(RVA = "0x6A1C70", Offset = "0x6A0C70", VA = "0x1806A1C70", Slot = "8")]
	public void ResetVariables()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000593")]
	[Cpp2IlInjected.Address(RVA = "0x6A1CC0", Offset = "0x6A0CC0", VA = "0x1806A1CC0", Slot = "7")]
	public void SetupControlHandler(Actor actor)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000594")]
	[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40")]
	public ControlHandler_WavesAI()
	{
	}
}

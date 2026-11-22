using Cpp2IlInjected;
using UnityEngine;

namespace Femur;

[Cpp2IlInjected.Token(Token = "0x200034D")]
public interface IControlHandler
{
	[Cpp2IlInjected.Token(Token = "0x1700016E")]
	Vector3 direction
	{
		[Cpp2IlInjected.Token(Token = "0x600115C")]
		[Cpp2IlInjected.Address(Slot = "0")]
		get;
		[Cpp2IlInjected.Token(Token = "0x600115D")]
		[Cpp2IlInjected.Address(Slot = "1")]
		set;
	}

	[Cpp2IlInjected.Token(Token = "0x600115E")]
	[Cpp2IlInjected.Address(Slot = "2")]
	void ProcessControl(Actor actor);

	[Cpp2IlInjected.Token(Token = "0x600115F")]
	[Cpp2IlInjected.Address(Slot = "3")]
	void SetupControlHandler(Actor actor);

	[Cpp2IlInjected.Token(Token = "0x6001160")]
	[Cpp2IlInjected.Address(Slot = "4")]
	void ResetVariables();
}

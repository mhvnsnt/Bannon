using System.Collections;
using Cpp2IlInjected;
using UnityEngine.InputSystem;

namespace GB.Input;

[Cpp2IlInjected.Token(Token = "0x20005E0")]
public interface IControllerAssigner
{
	[Cpp2IlInjected.Token(Token = "0x6002349")]
	[Cpp2IlInjected.Address(Slot = "0")]
	IEnumerator StartupAssignment(UnityInputSystemManager manager);

	[Cpp2IlInjected.Token(Token = "0x600234A")]
	[Cpp2IlInjected.Address(Slot = "1")]
	bool AssignController(UnityInputSystemManager manager, InputDevice device);

	[Cpp2IlInjected.Token(Token = "0x600234B")]
	[Cpp2IlInjected.Address(Slot = "2")]
	bool SwitchDevices(UnityInputSystemManager manager, int from, int target);
}

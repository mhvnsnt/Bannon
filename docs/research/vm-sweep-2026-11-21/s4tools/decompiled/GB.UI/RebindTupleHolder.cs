using Cpp2IlInjected;
using UnityEngine;

namespace GB.UI;

[Cpp2IlInjected.Token(Token = "0x20006CC")]
public class RebindTupleHolder : MonoBehaviour
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x400228E")]
	[SerializeField]
	private RebindTuple[] TupleEntries;

	[Cpp2IlInjected.Token(Token = "0x60028D6")]
	[Cpp2IlInjected.Address(RVA = "0x61EE00", Offset = "0x61DE00", VA = "0x18061EE00")]
	public void SetTuple(int index, string actionName, string controllerBindingName, string keyboardBindingName, string mouseBindingName, RebindScreen.InputBindAction response)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60028D7")]
	[Cpp2IlInjected.Address(RVA = "0x368500", Offset = "0x367500", VA = "0x180368500")]
	public RebindTupleHolder()
	{
	}
}

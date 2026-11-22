using Cpp2IlInjected;
using GB.Networking.Objects;
using UnityEngine;

namespace GB.Core.UI;

[Cpp2IlInjected.Token(Token = "0x20007A2")]
public abstract class BoardEntry : MonoBehaviour
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x40026DC")]
	[HideInInspector]
	public int ConnectionID;

	[Cpp2IlInjected.FieldOffset(Offset = "0x1C")]
	[Cpp2IlInjected.Token(Token = "0x40026DD")]
	[HideInInspector]
	public int ControllerID;

	[Cpp2IlInjected.Token(Token = "0x6002EAF")]
	[Cpp2IlInjected.Address(Slot = "4")]
	public abstract void Initialise(int connectionId, int controllerId);

	[Cpp2IlInjected.Token(Token = "0x6002EB0")]
	[Cpp2IlInjected.Address(Slot = "5")]
	public abstract void UpdateUI(NetBeast beast, NetPlatform platform, bool forceImageReload = false);

	[Cpp2IlInjected.Token(Token = "0x6002EB1")]
	[Cpp2IlInjected.Address(RVA = "0x368500", Offset = "0x367500", VA = "0x180368500")]
	protected BoardEntry()
	{
	}
}

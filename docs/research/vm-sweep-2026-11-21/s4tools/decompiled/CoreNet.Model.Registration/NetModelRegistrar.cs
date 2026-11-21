using CoreNet.Objects;
using Cpp2IlInjected;
using UnityEngine;

namespace CoreNet.Model.Registration;

[Cpp2IlInjected.Token(Token = "0x20003D7")]
[RequireComponent(typeof(NetModel))]
public abstract class NetModelRegistrar : MonoBehaviour
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x4001569")]
	private NetModel _Model;

	[Cpp2IlInjected.Token(Token = "0x60014AD")]
	[Cpp2IlInjected.Address(RVA = "0x493BD0", Offset = "0x492BD0", VA = "0x180493BD0")]
	public void Awake()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60014AE")]
	[Cpp2IlInjected.Address(RVA = "0xB97210", Offset = "0xB96210", VA = "0x180B97210")]
	protected void RegisterItem<T>(short code = -1) where T : NetObject, new()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60014AF")]
	[Cpp2IlInjected.Address(RVA = "0xB97210", Offset = "0xB96210", VA = "0x180B97210")]
	protected void RegisterCollection<T>(short code = -1) where T : NetObject, new()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60014B0")]
	[Cpp2IlInjected.Address(Slot = "4")]
	protected abstract void Registration();

	[Cpp2IlInjected.Token(Token = "0x60014B1")]
	[Cpp2IlInjected.Address(RVA = "0x368500", Offset = "0x367500", VA = "0x180368500")]
	protected NetModelRegistrar()
	{
	}
}

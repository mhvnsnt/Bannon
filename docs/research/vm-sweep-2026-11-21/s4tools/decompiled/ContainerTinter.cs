using System.Runtime.InteropServices;
using Cpp2IlInjected;
using UnityEngine;
using UnityEngine.Networking;

[Cpp2IlInjected.Token(Token = "0x2000248")]
public class ContainerTinter : NetworkBehaviour
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x30")]
	[Cpp2IlInjected.Token(Token = "0x4000B60")]
	public Material materialA;

	[Cpp2IlInjected.FieldOffset(Offset = "0x38")]
	[Cpp2IlInjected.Token(Token = "0x4000B61")]
	public Material materialB;

	[Cpp2IlInjected.FieldOffset(Offset = "0x40")]
	[Cpp2IlInjected.Token(Token = "0x4000B62")]
	public Color[] colors;

	[Cpp2IlInjected.FieldOffset(Offset = "0x48")]
	[Cpp2IlInjected.Token(Token = "0x4000B63")]
	[SyncVar(hook = "SetColour")]
	public Color selectedColour;

	[Cpp2IlInjected.FieldOffset(Offset = "0x58")]
	[Cpp2IlInjected.Token(Token = "0x4000B64")]
	public int seedModifier;

	[Cpp2IlInjected.Token(Token = "0x17000107")]
	public Color NetworkselectedColour
	{
		[Cpp2IlInjected.Token(Token = "0x6000BE0")]
		[Cpp2IlInjected.Address(RVA = "0x791050", Offset = "0x790050", VA = "0x180791050")]
		get
		{
			return default(Color);
		}
		[Cpp2IlInjected.Token(Token = "0x6000BE1")]
		[Cpp2IlInjected.Address(RVA = "0x791060", Offset = "0x790060", VA = "0x180791060")]
		[param: In]
		set
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x6000BDC")]
	[Cpp2IlInjected.Address(RVA = "0x7908F0", Offset = "0x78F8F0", VA = "0x1807908F0")]
	private void Start()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000BDD")]
	[Cpp2IlInjected.Address(RVA = "0x790E30", Offset = "0x78FE30", VA = "0x180790E30")]
	private void SetColour(Color newColour)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000BDE")]
	[Cpp2IlInjected.Address(RVA = "0x790FE0", Offset = "0x78FFE0", VA = "0x180790FE0")]
	public ContainerTinter()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000BDF")]
	[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40")]
	private void UNetVersion()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000BE2")]
	[Cpp2IlInjected.Address(RVA = "0x791170", Offset = "0x790170", VA = "0x180791170", Slot = "8")]
	public override bool OnSerialize(NetworkWriter writer, bool forceAll)
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x6000BE3")]
	[Cpp2IlInjected.Address(RVA = "0x7912A0", Offset = "0x7902A0", VA = "0x1807912A0", Slot = "9")]
	public override void OnDeserialize(NetworkReader reader, bool initialState)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000BE4")]
	[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40", Slot = "10")]
	public override void PreStartClient()
	{
	}
}

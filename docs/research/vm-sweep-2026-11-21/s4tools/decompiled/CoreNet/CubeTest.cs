using System.Runtime.InteropServices;
using Cpp2IlInjected;
using UnityEngine.Networking;

namespace CoreNet;

[Cpp2IlInjected.Token(Token = "0x2000387")]
public class CubeTest : NetworkBehaviour
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x30")]
	[Cpp2IlInjected.Token(Token = "0x4001463")]
	[SyncVar]
	public int Counter;

	[Cpp2IlInjected.Token(Token = "0x17000187")]
	public int NetworkCounter
	{
		[Cpp2IlInjected.Token(Token = "0x60012D9")]
		[Cpp2IlInjected.Address(RVA = "0x482C30", Offset = "0x481C30", VA = "0x180482C30")]
		get
		{
			return default(int);
		}
		[Cpp2IlInjected.Token(Token = "0x60012DA")]
		[Cpp2IlInjected.Address(RVA = "0x482C40", Offset = "0x481C40", VA = "0x180482C40")]
		[param: In]
		set
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x60012D6")]
	[Cpp2IlInjected.Address(RVA = "0x482AE0", Offset = "0x481AE0", VA = "0x180482AE0")]
	[ServerCallback]
	public void Update()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60012D7")]
	[Cpp2IlInjected.Address(RVA = "0x482BC0", Offset = "0x481BC0", VA = "0x180482BC0")]
	public CubeTest()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60012D8")]
	[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40")]
	private void UNetVersion()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60012DB")]
	[Cpp2IlInjected.Address(RVA = "0x482CA0", Offset = "0x481CA0", VA = "0x180482CA0", Slot = "8")]
	public override bool OnSerialize(NetworkWriter writer, bool forceAll)
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x60012DC")]
	[Cpp2IlInjected.Address(RVA = "0x482D30", Offset = "0x481D30", VA = "0x180482D30", Slot = "9")]
	public override void OnDeserialize(NetworkReader reader, bool initialState)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60012DD")]
	[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40", Slot = "10")]
	public override void PreStartClient()
	{
	}
}

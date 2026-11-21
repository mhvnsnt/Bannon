using Cinemachine;
using Cpp2IlInjected;
using UnityEngine;

[Cpp2IlInjected.Token(Token = "0x20000CD")]
public class CMTargetGroup : MonoBehaviour
{
	[Cpp2IlInjected.Token(Token = "0x20000CE")]
	public enum targets
	{
		[Cpp2IlInjected.Token(Token = "0x40002DD")]
		Gang,
		[Cpp2IlInjected.Token(Token = "0x40002DE")]
		AllLiving,
		[Cpp2IlInjected.Token(Token = "0x40002DF")]
		All
	}

	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x40002DA")]
	public CinemachineTargetGroup myTargetGroup;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x40002DB")]
	public targets myTargets;

	[Cpp2IlInjected.Token(Token = "0x6000401")]
	[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40")]
	private void Awake()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000402")]
	[Cpp2IlInjected.Address(RVA = "0x3F9400", Offset = "0x3F8400", VA = "0x1803F9400")]
	private void OnDisable()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000403")]
	[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40")]
	private void Start()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000404")]
	[Cpp2IlInjected.Address(RVA = "0x368500", Offset = "0x367500", VA = "0x180368500")]
	public CMTargetGroup()
	{
	}
}

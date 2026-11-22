using Cpp2IlInjected;
using UnityEngine;

[Cpp2IlInjected.Token(Token = "0x200004F")]
public class PlayerPool : MonoBehaviour
{
	[Cpp2IlInjected.Token(Token = "0x4000111")]
	private static PlayerPool _instance;

	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x4000112")]
	public GameObject ActorStorage;

	[Cpp2IlInjected.Token(Token = "0x17000017")]
	public static PlayerPool Instance
	{
		[Cpp2IlInjected.Token(Token = "0x6000191")]
		[Cpp2IlInjected.Address(RVA = "0x3D31D0", Offset = "0x3D21D0", VA = "0x1803D31D0")]
		get
		{
			return null;
		}
	}

	[Cpp2IlInjected.Token(Token = "0x6000190")]
	[Cpp2IlInjected.Address(RVA = "0x3D3190", Offset = "0x3D2190", VA = "0x1803D3190")]
	[RuntimeInitializeOnLoadMethod(RuntimeInitializeLoadType.SubsystemRegistration)]
	private static void ResetStatics()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000192")]
	[Cpp2IlInjected.Address(RVA = "0x3D35E0", Offset = "0x3D25E0", VA = "0x1803D35E0")]
	public void Awake()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000193")]
	[Cpp2IlInjected.Address(RVA = "0x3D3900", Offset = "0x3D2900", VA = "0x1803D3900")]
	public void Init()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000194")]
	[Cpp2IlInjected.Address(RVA = "0x3D3B20", Offset = "0x3D2B20", VA = "0x1803D3B20")]
	public void ClearActorStorage()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000195")]
	[Cpp2IlInjected.Address(RVA = "0x368500", Offset = "0x367500", VA = "0x180368500")]
	public PlayerPool()
	{
	}
}

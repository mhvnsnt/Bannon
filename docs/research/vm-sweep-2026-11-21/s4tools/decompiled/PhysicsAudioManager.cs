using System.Collections.Generic;
using Cpp2IlInjected;
using UnityEngine;

[Cpp2IlInjected.Token(Token = "0x20000ED")]
public class PhysicsAudioManager : MonoBehaviour
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x40003BA")]
	private List<PhysicAudioEmitter> m_PhysicsAudioEmitters;

	[Cpp2IlInjected.Token(Token = "0x40003BB")]
	private static PhysicsAudioManager m_Instance;

	[Cpp2IlInjected.Token(Token = "0x1700007B")]
	public static PhysicsAudioManager Instance
	{
		[Cpp2IlInjected.Token(Token = "0x60004EA")]
		[Cpp2IlInjected.Address(RVA = "0x544B30", Offset = "0x543B30", VA = "0x180544B30")]
		get
		{
			return null;
		}
	}

	[Cpp2IlInjected.Token(Token = "0x60004E8")]
	[Cpp2IlInjected.Address(RVA = "0x544890", Offset = "0x543890", VA = "0x180544890")]
	[RuntimeInitializeOnLoadMethod(RuntimeInitializeLoadType.SubsystemRegistration)]
	private static void ResetStatics()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60004E9")]
	[Cpp2IlInjected.Address(RVA = "0x5448D0", Offset = "0x5438D0", VA = "0x1805448D0")]
	private void Update()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60004EB")]
	[Cpp2IlInjected.Address(RVA = "0x544B70", Offset = "0x543B70", VA = "0x180544B70")]
	private void Awake()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60004EC")]
	[Cpp2IlInjected.Address(RVA = "0x544D00", Offset = "0x543D00", VA = "0x180544D00")]
	public void AddPhysicsAudioEmitter(PhysicAudioEmitter physicsAudioEmitter)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60004ED")]
	[Cpp2IlInjected.Address(RVA = "0x544DA0", Offset = "0x543DA0", VA = "0x180544DA0")]
	public void RemovePhysicsAudioEmitter(PhysicAudioEmitter physicsAudioEmitter)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60004EE")]
	[Cpp2IlInjected.Address(RVA = "0x544E00", Offset = "0x543E00", VA = "0x180544E00")]
	public PhysicsAudioManager()
	{
	}
}

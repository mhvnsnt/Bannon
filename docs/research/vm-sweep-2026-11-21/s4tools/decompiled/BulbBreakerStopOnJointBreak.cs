using Cpp2IlInjected;
using UnityEngine;
using UnityEngine.Networking;

[Cpp2IlInjected.Token(Token = "0x200027F")]
[NetworkSettings(channel = 1, sendInterval = 0.5f)]
public class BulbBreakerStopOnJointBreak : MonoBehaviour
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x4000D0E")]
	[HideInInspector]
	public int _id;

	[Cpp2IlInjected.FieldOffset(Offset = "0x1C")]
	[Cpp2IlInjected.Token(Token = "0x4000D0F")]
	private int _totalJoints;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x4000D10")]
	private int _brokenJoints;

	[Cpp2IlInjected.FieldOffset(Offset = "0x24")]
	[Cpp2IlInjected.Token(Token = "0x4000D11")]
	public bool _broken;

	[Cpp2IlInjected.Token(Token = "0x6000CFC")]
	[Cpp2IlInjected.Address(RVA = "0x7AEB40", Offset = "0x7ADB40", VA = "0x1807AEB40")]
	private void Start()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000CFD")]
	[Cpp2IlInjected.Address(RVA = "0x7AEB90", Offset = "0x7ADB90", VA = "0x1807AEB90")]
	public void OnJointBreak(float breakforce)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000CFE")]
	[Cpp2IlInjected.Address(RVA = "0x7AECB0", Offset = "0x7ADCB0", VA = "0x1807AECB0")]
	[ContextMenu("Break")]
	public void Break()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000CFF")]
	[Cpp2IlInjected.Address(RVA = "0x7AED50", Offset = "0x7ADD50", VA = "0x1807AED50")]
	public BulbBreakerStopOnJointBreak()
	{
	}
}

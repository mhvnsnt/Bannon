using Cpp2IlInjected;
using UnityEngine;

namespace GB.Networking.Utils;

[Cpp2IlInjected.Token(Token = "0x2000824")]
public class GBJointBreakPreventer : MonoBehaviour
{
	[Cpp2IlInjected.Token(Token = "0x2000825")]
	private struct JointValueCache
	{
		[Cpp2IlInjected.FieldOffset(Offset = "0x0")]
		[Cpp2IlInjected.Token(Token = "0x4002939")]
		public float cachedForce;

		[Cpp2IlInjected.FieldOffset(Offset = "0x4")]
		[Cpp2IlInjected.Token(Token = "0x400293A")]
		public float cachedTorque;
	}

	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x4002935")]
	[SerializeField]
	private bool _preventEarlyBreak;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x4002936")]
	[SerializeField]
	private Joint[] joints;

	[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
	[Cpp2IlInjected.Token(Token = "0x4002937")]
	private bool _invulnerable;

	[Cpp2IlInjected.FieldOffset(Offset = "0x30")]
	[Cpp2IlInjected.Token(Token = "0x4002938")]
	private JointValueCache[] cachedJointValues;

	[Cpp2IlInjected.Token(Token = "0x60031E9")]
	[Cpp2IlInjected.Address(RVA = "0x6EFC20", Offset = "0x6EEC20", VA = "0x1806EFC20")]
	private void Awake()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60031EA")]
	[Cpp2IlInjected.Address(RVA = "0x6F0190", Offset = "0x6EF190", VA = "0x1806F0190")]
	private void GameStarted()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60031EB")]
	[Cpp2IlInjected.Address(RVA = "0x6F03E0", Offset = "0x6EF3E0", VA = "0x1806F03E0")]
	private void OnDestroy()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60031EC")]
	[Cpp2IlInjected.Address(RVA = "0x3D2F10", Offset = "0x3D1F10", VA = "0x1803D2F10")]
	public GBJointBreakPreventer()
	{
	}
}

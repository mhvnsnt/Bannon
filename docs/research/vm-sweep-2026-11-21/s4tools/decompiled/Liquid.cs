using Cpp2IlInjected;
using UnityEngine;
using UnityEngine.Networking;

[Cpp2IlInjected.Token(Token = "0x20002C9")]
[RequireComponent(typeof(Collider))]
public class Liquid : NetworkBehaviour
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x30")]
	[Cpp2IlInjected.Token(Token = "0x4000F41")]
	private bool _isEnabled;

	[Cpp2IlInjected.FieldOffset(Offset = "0x38")]
	[Cpp2IlInjected.Token(Token = "0x4000F42")]
	public LiquidData liquid;

	[Cpp2IlInjected.FieldOffset(Offset = "0x40")]
	[Cpp2IlInjected.Token(Token = "0x4000F43")]
	private ParticleSystem ripple;

	[Cpp2IlInjected.FieldOffset(Offset = "0x48")]
	[Cpp2IlInjected.Token(Token = "0x4000F44")]
	private ParticleSystem smallSplash;

	[Cpp2IlInjected.FieldOffset(Offset = "0x50")]
	[Cpp2IlInjected.Token(Token = "0x4000F45")]
	private ParticleSystem largeSplash;

	[Cpp2IlInjected.FieldOffset(Offset = "0x58")]
	[Cpp2IlInjected.Token(Token = "0x4000F46")]
	private ParticleSystem bubble;

	[Cpp2IlInjected.FieldOffset(Offset = "0x60")]
	[Cpp2IlInjected.Token(Token = "0x4000F47")]
	private float rippleEmitTimer;

	[Cpp2IlInjected.FieldOffset(Offset = "0x64")]
	[Cpp2IlInjected.Token(Token = "0x4000F48")]
	private float splashEmitTimer;

	[Cpp2IlInjected.FieldOffset(Offset = "0x68")]
	[Cpp2IlInjected.Token(Token = "0x4000F49")]
	private float bubbleEmitTimer;

	[Cpp2IlInjected.FieldOffset(Offset = "0x70")]
	[Cpp2IlInjected.Token(Token = "0x4000F4A")]
	private Collider _collider;

	[Cpp2IlInjected.Token(Token = "0x17000130")]
	public bool isEnabled
	{
		[Cpp2IlInjected.Token(Token = "0x6000E6A")]
		[Cpp2IlInjected.Address(RVA = "0x4B6A70", Offset = "0x4B5A70", VA = "0x1804B6A70")]
		get
		{
			return default(bool);
		}
		[Cpp2IlInjected.Token(Token = "0x6000E6B")]
		[Cpp2IlInjected.Address(RVA = "0x7D6EA0", Offset = "0x7D5EA0", VA = "0x1807D6EA0")]
		set
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x6000E6C")]
	[Cpp2IlInjected.Address(RVA = "0x7D6F20", Offset = "0x7D5F20", VA = "0x1807D6F20")]
	private void OnEnable()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000E6D")]
	[Cpp2IlInjected.Address(RVA = "0x7D7040", Offset = "0x7D6040", VA = "0x1807D7040")]
	private void OnDisable()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000E6E")]
	[Cpp2IlInjected.Address(RVA = "0x7D70A0", Offset = "0x7D60A0", VA = "0x1807D70A0")]
	public void Start()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000E6F")]
	[Cpp2IlInjected.Address(RVA = "0x7D7490", Offset = "0x7D6490", VA = "0x1807D7490")]
	public void Update()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000E70")]
	[Cpp2IlInjected.Address(RVA = "0x7D7700", Offset = "0x7D6700", VA = "0x1807D7700")]
	public void EmitRipple(Vector3 position)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000E71")]
	[Cpp2IlInjected.Address(RVA = "0x7D79A0", Offset = "0x7D69A0", VA = "0x1807D79A0")]
	public void EmitSplash(Vector3 position, float magnitude, float angularMagnitude)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000E72")]
	[Cpp2IlInjected.Address(RVA = "0x7D7E90", Offset = "0x7D6E90", VA = "0x1807D7E90")]
	public void EmitBubble(Vector3 position)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000E73")]
	[Cpp2IlInjected.Address(RVA = "0x7D8130", Offset = "0x7D7130", VA = "0x1807D8130")]
	private void OnTriggerEnter(Collider other)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000E74")]
	[Cpp2IlInjected.Address(RVA = "0x7D82D0", Offset = "0x7D72D0", VA = "0x1807D82D0")]
	private void OnTriggerExit(Collider other)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000E75")]
	[Cpp2IlInjected.Address(RVA = "0x7D85A0", Offset = "0x7D75A0", VA = "0x1807D85A0", Slot = "22")]
	public virtual float GetSurfaceHeight(SimpleBuoyancy buoyancy)
	{
		return default(float);
	}

	[Cpp2IlInjected.Token(Token = "0x6000E76")]
	[Cpp2IlInjected.Address(RVA = "0x7A1E00", Offset = "0x7A0E00", VA = "0x1807A1E00")]
	public Liquid()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000E77")]
	[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40")]
	private void UNetVersion()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000E78")]
	[Cpp2IlInjected.Address(RVA = "0x4672A0", Offset = "0x4662A0", VA = "0x1804672A0", Slot = "8")]
	public override bool OnSerialize(NetworkWriter writer, bool forceAll)
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x6000E79")]
	[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40", Slot = "9")]
	public override void OnDeserialize(NetworkReader reader, bool initialState)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000E7A")]
	[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40", Slot = "10")]
	public override void PreStartClient()
	{
	}
}
